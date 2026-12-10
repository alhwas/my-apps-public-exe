package com.athir.androidplus

import android.content.Context
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.time.Instant

// سجل الأعطال (1.0.108): يلتقط انهيار التطبيق والأخطاء غير المتوقعة، يحفظها في الهاتف، ثم يرفعها للخادم
// عند توفر الاتصال. الأعطال المتشابهة لها «بصمة» واحدة فتُجمع في بطاقة واحدة في سجل المشرف.
// لا يُرسل أي كلمة مرور أو بيانات مخزون: نوع الخطأ وموضعه في الكود، والجهاز، والإصدار، والقسم فقط.
internal object ErrorReporter {
    /** القسم الذي يعمل فيه المستخدم الآن (يُحدَّث من الواجهة). */
    @Volatile var section: String = "home"
    @Volatile private var installed = false
    private const val MAX_FILES = 40
    private const val BATCH = 20

    private fun dir(ctx: Context) = File(ctx.filesDir, "error_reports").apply { mkdirs() }

    /** يُستدعى مرة عند بدء التطبيق: يلتقط أي انهيار ثم يترك Android يتصرف كالعادة. */
    fun install(ctx: Context) {
        if (installed) return
        installed = true
        val app = ctx.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try { write(app, build(app, "crash", error, section)) } catch (_: Throwable) { }
            previous?.uncaughtException(thread, error)
        }
    }

    /** خطأ لم يُسقط التطبيق لكنه غير متوقع (ليس انقطاع إنترنت ولا رفضًا عاديًا من الخادم). */
    fun record(ctx: Context, error: Throwable, sectionOverride: String? = null) {
        try { write(ctx.applicationContext, build(ctx.applicationContext, "error", error, sectionOverride ?: section)) } catch (_: Throwable) { }
    }

    private fun sha(text: String): String =
        MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

    private fun appVersion(ctx: Context): String =
        runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "" }.getOrDefault("")

    private fun build(ctx: Context, kind: String, error: Throwable, section: String): JSONObject {
        val root = generateSequence(error) { it.cause }.take(6).last()
        val ours = (error.stackTrace + root.stackTrace).filter { it.className.startsWith("com.athir") }
            .take(4).joinToString("|") { it.className.substringAfterLast('.') + "." + it.methodName }
        val message = (root.javaClass.simpleName + (root.message?.takeIf { it.isNotBlank() }?.let { ": $it" } ?: "")).take(300)
        val fingerprint = sha(kind + "|" + root.javaClass.name + "|" + (root.message ?: "").replace(Regex("\\d+"), "#").take(120) + "|" + ours).take(40)
        return JSONObject()
            .put("fingerprint", fingerprint).put("kind", kind).put("section", section)
            .put("message", message).put("stack", android.util.Log.getStackTraceString(error).take(4000))
            .put("device", "${Build.MANUFACTURER} ${Build.MODEL}".trim().take(60)).put("appVersion", appVersion(ctx))
            .put("at", Instant.now().toString())
    }

    private fun write(ctx: Context, report: JSONObject) {
        val d = dir(ctx)
        File(d, "${System.currentTimeMillis()}-${report.optString("fingerprint").take(12)}.json").writeText(report.toString())
        d.listFiles()?.sortedBy { it.name }?.let { files -> if (files.size > MAX_FILES) files.take(files.size - MAX_FILES).forEach { it.delete() } }
    }

    fun pendingCount(ctx: Context): Int = dir(ctx).listFiles()?.size ?: 0

    /** يرفع الأعطال المحفوظة (مجمّعة حسب البصمة). يُستدعى من خيط خلفي؛ الفشل يُبقي الملفات للمرة القادمة. */
    suspend fun upload(ctx: Context, session: Session): Int {
        val files = dir(ctx).listFiles()?.sortedBy { it.name } ?: return 0
        if (files.isEmpty()) return 0
        val groups = LinkedHashMap<String, Pair<JSONObject, MutableList<File>>>()
        for (f in files) {
            val j = runCatching { JSONObject(f.readText()) }.getOrNull()
            if (j == null) { f.delete(); continue }
            val fp = j.optString("fingerprint")
            val g = groups.getOrPut(fp) { j to mutableListOf() }
            g.second.add(f)
        }
        val batch = groups.values.take(BATCH)
        if (batch.isEmpty()) return 0
        val reports = JSONArray().apply { batch.forEach { (j, list) -> put(JSONObject(j.toString()).put("count", list.size)) } }
        Api.request("/errors", "POST", JSONObject().put("reports", reports), session)
        batch.forEach { (_, list) -> list.forEach { it.delete() } }
        return batch.size
    }
}

internal fun errorSectionFor(page: String): String = when {
    page.startsWith("inventory") -> "inventory"
    page.startsWith("maintenance") -> "maintenance"
    page.startsWith("handover") -> "handover"
    page == "accounts" -> "accounts"
    page == "settings" || page.startsWith("admin") || page.startsWith("announcement") -> "settings"
    else -> "home"
}
