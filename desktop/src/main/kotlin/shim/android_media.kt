@file:Suppress("unused", "UNUSED_PARAMETER")
package android.media

import android.content.Context
import com.athir.desktop.DesktopRuntime
import java.io.ByteArrayInputStream
import javax.sound.sampled.AudioFormat as JFormat
import javax.sound.sampled.AudioInputStream
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl
import javax.sound.sampled.LineEvent

class AudioAttributes private constructor() {
    class Builder {
        fun setUsage(u: Int): Builder = this
        fun setContentType(c: Int): Builder = this
        fun setFlags(f: Int): Builder = this
        fun setLegacyStreamType(s: Int): Builder = this
        fun build(): AudioAttributes = AudioAttributes()
    }
    companion object {
        const val USAGE_MEDIA = 1; const val USAGE_NOTIFICATION = 5; const val USAGE_ALARM = 4; const val USAGE_ASSISTANCE_SONIFICATION = 13
        const val USAGE_NOTIFICATION_EVENT = 10; const val USAGE_GAME = 14
        const val CONTENT_TYPE_SONIFICATION = 4; const val CONTENT_TYPE_MUSIC = 2; const val CONTENT_TYPE_SPEECH = 1; const val CONTENT_TYPE_UNKNOWN = 0
    }
}

class AudioFormat private constructor(val sampleRate: Int, val encoding: Int, val channelMask: Int) {
    class Builder {
        private var rate = 44100; private var enc = ENCODING_PCM_16BIT; private var mask = CHANNEL_OUT_MONO
        fun setEncoding(e: Int): Builder { enc = e; return this }
        fun setSampleRate(r: Int): Builder { rate = r; return this }
        fun setChannelMask(m: Int): Builder { mask = m; return this }
        fun build(): AudioFormat = AudioFormat(rate, enc, mask)
    }
    companion object { const val ENCODING_PCM_16BIT = 2; const val ENCODING_PCM_8BIT = 3; const val ENCODING_PCM_FLOAT = 4; const val CHANNEL_OUT_MONO = 4; const val CHANNEL_OUT_STEREO = 12 }
}

class AudioManager {
    companion object {
        const val STREAM_MUSIC = 3; const val STREAM_NOTIFICATION = 5; const val STREAM_SYSTEM = 1; const val STREAM_RING = 2; const val STREAM_ALARM = 4
        const val RINGER_MODE_SILENT = 0; const val RINGER_MODE_VIBRATE = 1; const val RINGER_MODE_NORMAL = 2
    }
    val ringerMode: Int get() = RINGER_MODE_NORMAL
    fun getStreamVolume(stream: Int): Int = 10
    fun getStreamMaxVolume(stream: Int): Int = 15
    fun playSoundEffect(effect: Int) {}
}

internal object DesktopAudio {
    private val pool = java.util.concurrent.Executors.newSingleThreadExecutor { r -> Thread(r, "audio").apply { isDaemon = true } }
    fun play(pcm: ByteArray, rate: Float, channels: Int, volume: Float, onDone: (() -> Unit)? = null): Clip? = runCatching {
        val fmt = JFormat(rate, 16, channels, true, false)
        val stream = AudioInputStream(ByteArrayInputStream(pcm), fmt, (pcm.size / (2 * channels)).toLong())
        val clip = AudioSystem.getClip()
        clip.open(stream)
        setVolume(clip, volume)
        clip.addLineListener { e -> if (e.type == LineEvent.Type.STOP) { clip.close(); onDone?.invoke() } }
        clip.start(); clip
    }.getOrNull()
    fun setVolume(clip: Clip, volume: Float) {
        runCatching {
            val c = clip.getControl(FloatControl.Type.MASTER_GAIN) as FloatControl
            val db = if (volume <= 0.0001f) c.minimum else (20.0 * Math.log10(volume.toDouble())).toFloat().coerceIn(c.minimum, c.maximum)
            c.value = db
        }
    }
    fun async(block: () -> Unit) { pool.execute { runCatching(block) } }
}

/** نغمات قصيرة (بديل ToneGenerator) تُولَّد رياضيًا وتُشغَّل من سماعة الكمبيوتر. */
class ToneGenerator(streamType: Int, private val volume: Int) {
    fun startTone(toneType: Int): Boolean = startTone(toneType, 150)
    fun startTone(toneType: Int, durationMs: Int): Boolean {
        val freq = when (toneType) { TONE_PROP_ACK -> 1200.0; TONE_PROP_NACK -> 400.0; TONE_CDMA_ALERT_CALL_GUARD -> 1000.0; TONE_PROP_BEEP2 -> 1000.0; else -> 880.0 }
        val rate = 44100
        val n = (rate * durationMs.coerceIn(20, 2000) / 1000)
        val pcm = ByteArray(n * 2)
        for (i in 0 until n) {
            val env = minOf(1.0, i / 400.0, (n - i) / 400.0)
            val v = (Math.sin(2 * Math.PI * freq * i / rate) * 0.35 * env * Short.MAX_VALUE).toInt()
            pcm[2 * i] = (v and 0xFF).toByte(); pcm[2 * i + 1] = ((v shr 8) and 0xFF).toByte()
        }
        DesktopAudio.async { DesktopAudio.play(pcm, rate.toFloat(), 1, (volume / 100f).coerceIn(0f, 1f)) }
        return true
    }
    fun stopTone() {}
    fun release() {}
    companion object {
        const val MAX_VOLUME = 100; const val MIN_VOLUME = 0
        const val TONE_PROP_BEEP = 24; const val TONE_PROP_BEEP2 = 28; const val TONE_PROP_ACK = 25; const val TONE_PROP_NACK = 26
        const val TONE_PROP_PROMPT = 27; const val TONE_CDMA_ALERT_CALL_GUARD = 93; const val TONE_DTMF_0 = 0; const val TONE_SUP_PIP = 33
    }
}

/** تشغيل ملفات الصوت المضمّنة (R.raw) — نُسخت بصيغة WAV لنسخة ويندوز. */
class MediaPlayer private constructor(private val pcm: ByteArray?, private val rate: Float, private val channels: Int) {
    fun interface OnCompletionListener { fun onCompletion(mp: MediaPlayer) }
    fun interface OnErrorListener { fun onError(mp: MediaPlayer, what: Int, extra: Int): Boolean }
    private var clip: Clip? = null
    private var volume = 1f
    private var completion: OnCompletionListener? = null
    val isPlaying: Boolean get() = clip?.isRunning == true
    fun setAudioAttributes(a: AudioAttributes?) {}
    fun setAudioStreamType(t: Int) {}
    fun setVolume(left: Float, right: Float) { volume = maxOf(left, right); clip?.let { DesktopAudio.setVolume(it, volume) } }
    fun setOnCompletionListener(l: OnCompletionListener?) { completion = l }
    fun setOnErrorListener(l: OnErrorListener?) {}
    fun setLooping(b: Boolean) {}
    fun start() { val data = pcm ?: return; clip = DesktopAudio.play(data, rate, channels, volume) { DesktopRuntime.onMain { completion?.onCompletion(this) } } }
    fun pause() { clip?.stop() }
    fun stop() { clip?.stop() }
    fun release() { runCatching { clip?.close() }; clip = null }
    fun reset() = release()
    fun seekTo(ms: Int) {}
    companion object {
        @JvmStatic fun create(context: Context?, resid: Int): MediaPlayer? {
            val path = DesktopRuntime.resourcePath(resid) ?: return null
            return runCatching {
                MediaPlayer::class.java.getResourceAsStream(path)?.use { raw ->
                    AudioSystem.getAudioInputStream(java.io.BufferedInputStream(raw)).use { ais ->
                        val f = ais.format
                        MediaPlayer(ais.readBytes(), f.sampleRate, f.channels)
                    }
                }
            }.getOrNull()
        }
    }
}

/** AudioTrack بنمط STATIC: نغمات التطبيق المولّدة (حفظ/خطأ) تُشغَّل كما هي. */
class AudioTrack private constructor(private val rate: Int, private val channels: Int) {
    class Builder {
        private var format: AudioFormat? = null
        fun setAudioAttributes(a: AudioAttributes?): Builder = this
        fun setAudioFormat(f: AudioFormat): Builder { format = f; return this }
        fun setBufferSizeInBytes(n: Int): Builder = this
        fun setTransferMode(m: Int): Builder = this
        fun setPerformanceMode(m: Int): Builder = this
        fun setSessionId(id: Int): Builder = this
        fun build(): AudioTrack = AudioTrack(format?.sampleRate ?: 44100, if (format?.channelMask == AudioFormat.CHANNEL_OUT_STEREO) 2 else 1)
    }
    private var data = ByteArray(0)
    private var clip: Clip? = null
    private var volume = 1f
    fun write(audio: ShortArray, offset: Int, size: Int): Int {
        val out = ByteArray(size * 2)
        for (i in 0 until size) { val v = audio[offset + i].toInt(); out[2 * i] = (v and 0xFF).toByte(); out[2 * i + 1] = ((v shr 8) and 0xFF).toByte() }
        data += out; return size
    }
    fun write(audio: ByteArray, offset: Int, size: Int): Int { data += audio.copyOfRange(offset, offset + size); return size }
    fun write(audio: FloatArray, offset: Int, size: Int, mode: Int): Int {
        val s = ShortArray(size) { (audio[offset + it].coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort() }
        return write(s, 0, size)
    }
    fun play() { clip = DesktopAudio.play(data, rate.toFloat(), channels, volume) }
    fun stop() { clip?.stop() }
    fun pause() { clip?.stop() }
    fun flush() {}
    fun release() { runCatching { clip?.close() }; clip = null }
    fun setVolume(gain: Float): Int { volume = gain; clip?.let { DesktopAudio.setVolume(it, gain) }; return 0 }
    @Deprecated("") fun setStereoVolume(l: Float, r: Float): Int = setVolume(maxOf(l, r))
    fun reloadStaticData(): Int = 0
    val playState: Int get() = if (clip?.isRunning == true) PLAYSTATE_PLAYING else PLAYSTATE_STOPPED
    val state: Int get() = STATE_INITIALIZED
    companion object {
        const val MODE_STATIC = 0; const val MODE_STREAM = 1; const val PLAYSTATE_STOPPED = 1; const val PLAYSTATE_PLAYING = 3
        const val STATE_INITIALIZED = 1; const val WRITE_BLOCKING = 0; const val PERFORMANCE_MODE_LOW_LATENCY = 1
        @JvmStatic fun getMinBufferSize(rate: Int, channelConfig: Int, format: Int): Int = 4096
    }
}

class RingtoneManager { companion object { const val TYPE_NOTIFICATION = 2; @JvmStatic fun getDefaultUri(type: Int): android.net.Uri? = null } }

/** قارئ EXIF قديم (android.media.ExifInterface) — يقرأ اتجاه الصورة فقط. */
class ExifInterface(private val path: String) {
    constructor(stream: java.io.InputStream) : this("") { bytes = runCatching { stream.readBytes() }.getOrNull() }
    private var bytes: ByteArray? = null
    fun getAttributeInt(tag: String, defaultValue: Int): Int {
        if (tag != TAG_ORIENTATION) return defaultValue
        val data = bytes ?: runCatching { java.io.File(path).readBytes() }.getOrNull() ?: return defaultValue
        return androidx.exifinterface.media.ExifInterface.readOrientation(data) ?: defaultValue
    }
    fun getAttribute(tag: String): String? = null
    fun setAttribute(tag: String, value: String?) {}
    fun saveAttributes() {}
    companion object {
        const val TAG_ORIENTATION = "Orientation"
        const val ORIENTATION_NORMAL = 1; const val ORIENTATION_ROTATE_90 = 6; const val ORIENTATION_ROTATE_180 = 3; const val ORIENTATION_ROTATE_270 = 8
        const val ORIENTATION_UNDEFINED = 0; const val ORIENTATION_FLIP_HORIZONTAL = 2; const val ORIENTATION_FLIP_VERTICAL = 4
        const val ORIENTATION_TRANSPOSE = 5; const val ORIENTATION_TRANSVERSE = 7
    }
}
