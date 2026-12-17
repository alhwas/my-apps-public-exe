package com.athir.androidplus

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import kotlin.math.floor

// ════════════════════════════════════════════════════════════════════
// 1.0.177: «جدولتي» داخل النظام المتكامل — المنطق (بلا واجهة).
// المحرّك الوحيد هو دورة النظام (حرف الشفت + تاريخ البداية في إعدادات الصيانة،
// وأوقات hitchBlocks). هنا فقط: نوع كل يوم، ألوان أشرطة الأسابيع، الهجري،
// المناسبات، وخيارات تنبيهات الدوام.
// ════════════════════════════════════════════════════════════════════

/** نوع اليوم في الدورة (28 يومًا تبدأ الأحد). */
internal enum class SchedKind { ARRIVAL, DAY, SWITCH, NIGHT, DEPART, OFF }

internal fun schedKindOf(cd: Int): SchedKind = when (cd) {
    0 -> SchedKind.ARRIVAL
    in 1..6 -> SchedKind.DAY
    7 -> SchedKind.SWITCH
    in 8..13 -> SchedKind.NIGHT
    14 -> SchedKind.DEPART
    else -> SchedKind.OFF
}

/** يوم الدورة 0..27 لهذا الحرف (null إن لم يُحدَّد حرف). */
internal fun schedCycleDay(code: String, anchor: LocalDate, date: LocalDate): Int? = if (normalizeShiftCode(code).isBlank()) null else rotationDayIndex(code, anchor, date)

internal fun schedKindLabel(kind: SchedKind, english: Boolean = appEnglish): String = when (kind) {
    SchedKind.ARRIVAL -> if (english) "Arrival day" else "يوم الوصول"
    SchedKind.DAY -> if (english) "Day shift" else "دوام نهار"
    SchedKind.SWITCH -> if (english) "Switch to nights" else "التحويل إلى الليل"
    SchedKind.NIGHT -> if (english) "Night shift" else "دوام ليل"
    SchedKind.DEPART -> if (english) "Leave begins" else "بداية الإجازة"
    SchedKind.OFF -> if (english) "On leave" else "إجازة"
}

/** كل دوامات الحرف بين تاريخين (للتنبيهات). */
internal fun schedWindowsBetween(code: String, anchor: LocalDate, from: LocalDate, to: LocalDate): List<RotationBlock> {
    val s = hitchStartFor(code, anchor, from) ?: return emptyList()
    val out = ArrayList<RotationBlock>()
    var h = s.minusDays(28)
    while (!h.isAfter(to)) { out += hitchBlocks(h); h = h.plusDays(28) }
    return out.filter { !it.start.toLocalDate().isBefore(from) && !it.start.toLocalDate().isAfter(to) }.sortedBy { it.start }
}

internal data class SchedMonthStats(val work: Int, val off: Int, val day: Int, val night: Int)

/** إحصائيات فترة [first]..[last] — الشهر الميلادي أو الهجري المعروض. */
internal fun schedRangeStats(first: LocalDate, last: LocalDate, code: String, anchor: LocalDate): SchedMonthStats {
    var work = 0; var off = 0; var day = 0; var night = 0
    var d = first
    while (!d.isAfter(last)) {
        val cd = schedCycleDay(code, anchor, d)
        if (cd != null) when { cd <= 6 -> { work++; day++ }; cd <= 13 -> { work++; night++ }; else -> off++ }
        d = d.plusDays(1)
    }
    return SchedMonthStats(work, off, day, night)
}

internal fun schedWeekStart(date: LocalDate): LocalDate = date.minusDays((date.dayOfWeek.value % 7).toLong())

// ───────── الألوان (نفس جدولتي) ─────────
internal val SchedArrival = Color(0xFF0FA89A)
internal val SchedDay = Color(0xFFF59E0B)
internal val SchedNight = Color(0xFF4F46E5)
internal val SchedOff = Color(0xFF0EA5E9)
internal val SchedApptDot = Color(0xFF059669)
internal val SchedEventDot = Color(0xFFC026D3)
internal val cellDayLight = Color(0xFFFBBF24); internal val cellDayDark = Color(0xFFEA580C)
internal val cellSwitch = Color(0xFFF59E0B)
internal val cellNightLight = Color(0xFF818CF8); internal val cellNightDark = Color(0xFF3730A3)
internal val cellDepart = Color(0xFF4F46E5)
internal val cellLeaveLight = Color(0xFF38BDF8); internal val cellLeaveDark = Color(0xFF0284C7)
internal val cellReturnNear = Color(0xFF0D9488)

/** لون خلية اليوم: كل صف أسبوع = مرحلة واحدة، يتدرّج من الأحد إلى السبت. */
internal fun schedCellColor(cd: Int): Color {
    val w = cd % 7
    val t = if (w == 0) 0f else (w - 1) / 5f
    return when (cd / 7) {
        0 -> if (w == 0) SchedArrival else lerp(cellDayLight, cellDayDark, t)
        1 -> if (w == 0) cellSwitch else lerp(cellNightLight, cellNightDark, t)
        2 -> if (w == 0) cellDepart else lerp(cellLeaveLight, cellLeaveDark, t)
        else -> lerp(cellLeaveDark, cellReturnNear, w / 6f)
    }
}

internal fun schedKindColor(kind: SchedKind): Color = when (kind) {
    SchedKind.ARRIVAL -> SchedArrival
    SchedKind.DAY -> SchedDay
    SchedKind.SWITCH -> Color(0xFFC2410C)
    SchedKind.NIGHT -> SchedNight
    SchedKind.DEPART -> Color(0xFF6366F1)
    SchedKind.OFF -> SchedOff
}

internal fun schedKindGradient(kind: SchedKind, onLeave: Boolean): List<Color> = when {
    onLeave -> listOf(Color(0xFF0369A1), Color(0xFF38BDF8))
    kind == SchedKind.ARRIVAL -> listOf(Color(0xFF0B7F75), Color(0xFF22C3B2))
    kind == SchedKind.DAY -> listOf(Color(0xFFE8730C), Color(0xFFFBBF24))
    kind == SchedKind.SWITCH -> listOf(Color(0xFF4338CA), Color(0xFFF59E0B))
    kind == SchedKind.NIGHT -> listOf(Color(0xFF2E2A8C), Color(0xFF6366F1))
    kind == SchedKind.DEPART -> listOf(Color(0xFF4F46E5), Color(0xFF0EA5E9))
    else -> listOf(Color(0xFF0369A1), Color(0xFF38BDF8))
}

/** رسمة البطاقة: سفر، عمل، أو شاطئ. */
internal fun schedIllustration(kind: SchedKind, onLeave: Boolean): Int = when {
    onLeave -> R.drawable.jad_beach
    kind == SchedKind.ARRIVAL -> R.drawable.jad_travel
    kind == SchedKind.DAY || kind == SchedKind.SWITCH || kind == SchedKind.NIGHT -> R.drawable.jad_work
    else -> R.drawable.jad_beach
}

// ───────── الهجري: أم القرى (والحساب الجدولي احتياط) ─────────
internal object HijriCalendar {
    data class HijriDate(val year: Int, val month: Int, val day: Int)

    private val monthNamesAr = listOf("محرم", "صفر", "ربيع الأول", "ربيع الثاني", "جمادى الأولى", "جمادى الثانية", "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة")
    private val monthNamesEn = listOf("Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani", "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qadah", "Dhu al-Hijjah")
    fun monthName(month: Int, english: Boolean = appEnglish): String = (if (english) monthNamesEn else monthNamesAr).getOrElse(month - 1) { month.toString() }

    private fun gregorianToJulian(yearIn: Int, monthIn: Int, day: Int): Double {
        var year = yearIn; var month = monthIn
        if (month < 3) { year -= 1; month += 12 }
        val a = floor(year / 100.0)
        val b = if (year < 1583) 0.0 else 2 - a + floor(a / 4.0)
        return floor(365.25 * (year + 4716)) + floor(30.6001 * (month + 1)) + day + b - 1524
    }
    private fun julianToHijri(julianDayIn: Double): HijriDate {
        val y = 10631.0 / 30.0; val epochAstro = 1948084.0; val shift1 = 8.01 / 60.0
        var z = julianDayIn - epochAstro
        val cyc = floor(z / 10631.0)
        z -= 10631 * cyc
        val j = floor((z - shift1) / y)
        z -= floor(j * y + shift1)
        val year = 30 * cyc + j
        var month = floor((z + 28.5001) / 29.5)
        if (month == 13.0) month = 12.0
        val day = z - floor(29.5001 * month - 29)
        return HijriDate(year.toInt(), month.toInt(), day.toInt())
    }
    private fun julianToGregorian(julianDate: Double): LocalDate {
        var b = 0.0
        if (julianDate > 2299160) { val a = floor((julianDate - 1867216.25) / 36524.25); b = 1 + a - floor(a / 4.0) }
        val bb = julianDate + b + 1524
        var cc = floor((bb - 122.1) / 365.25)
        val dd = floor(365.25 * cc)
        val ee = floor((bb - dd) / 30.6001)
        val day = bb - dd - floor(30.6001 * ee)
        var month = ee - 1
        if (ee > 13) { cc += 1; month = ee - 13 }
        return LocalDate.of((cc - 4716).toInt(), month.toInt(), day.toInt())
    }
    private fun hijriToJulian(year: Int, month: Int, day: Int): Double =
        floor((11 * year + 3) / 30.0) + floor(354.0 * year) + floor(30.0 * month) - floor((month - 1) / 2.0) + day + 1948440 - 386

    // 1.0.177: التاريخ اليومي من تقويم أم القرى المدمج في النظام (java.time HijrahDate) — بلا إنترنت.
    // التصحيح (±2) يزيح اليوم لموافقة رؤية الهلال في عُمان. خارج مدى أم القرى (1300–1600 هـ) يُستخدم الحساب الجدولي.
    fun fromGregorian(date: LocalDate, offset: Int = SchedHijri.offset): HijriDate = runCatching {
        val h = java.time.chrono.HijrahDate.from(date.plusDays(offset.toLong()))
        HijriDate(h.get(java.time.temporal.ChronoField.YEAR), h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR), h.get(java.time.temporal.ChronoField.DAY_OF_MONTH))
    }.getOrElse { julianToHijri(gregorianToJulian(date.year, date.monthValue, date.dayOfMonth) + offset) }
    fun toGregorian(year: Int, month: Int, day: Int, offset: Int = SchedHijri.offset): LocalDate = runCatching {
        LocalDate.from(java.time.chrono.HijrahDate.of(year, month, day)).minusDays(offset.toLong())
    }.getOrElse { julianToGregorian(hijriToJulian(year, month, day) - offset) }
    fun monthLength(year: Int, month: Int, offset: Int = SchedHijri.offset): Int = runCatching {
        java.time.chrono.HijrahDate.of(year, month, 1).lengthOfMonth()
    }.getOrElse {
        val start = hijriToJulian(year, month, 1) - offset
        val next = (if (month >= 12) hijriToJulian(year + 1, 1, 1) else hijriToJulian(year, month + 1, 1)) - offset
        (next - start).toInt()
    }
}

/** تصحيح التاريخ الهجري (−2..+2) — يُضبط من التقويم نفسه. */
internal object SchedHijri {
    private const val PREFS = "schedule_prefs"
    @Volatile var offset: Int = 0
        private set
    fun load(ctx: Context) { offset = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("hijriOffset", 0).coerceIn(-2, 2) }
    fun set(ctx: Context, v: Int) { offset = v.coerceIn(-2, 2); ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("hijriOffset", offset).apply(); Occasions.invalidate(); RotationReminders.scheduleAll(ctx) }
}

// ───────── نصوص التاريخ ─────────
internal object SchedFmt {
    private val gregAr = listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")
    private val gregEn = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
    private val wdAr = listOf("الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد")
    private val wdEn = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val sunWeekShortAr = listOf("أحد", "اثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة", "سبت")
    val sunWeekShortEn = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    fun weekday(d: LocalDate, en: Boolean = appEnglish) = (if (en) wdEn else wdAr)[d.dayOfWeek.value - 1]
    fun monthName(m: Int, en: Boolean = appEnglish) = (if (en) gregEn else gregAr)[m - 1]
    fun greg(d: LocalDate, en: Boolean = appEnglish) = "${d.dayOfMonth} ${monthName(d.monthValue, en)} ${d.year}"
    fun gregLong(d: LocalDate, en: Boolean = appEnglish) = if (en) "${weekday(d, true)}, ${greg(d, true)}" else "${weekday(d)}، ${greg(d)}"
    fun hijri(d: LocalDate, en: Boolean = appEnglish): String { val h = HijriCalendar.fromGregorian(d); return "${h.day} ${HijriCalendar.monthName(h.month, en)} ${h.year}" + if (en) " AH" else " هـ" }
    fun hijriLong(d: LocalDate, en: Boolean = appEnglish) = if (en) "${weekday(d, true)}, ${hijri(d, true)}" else "${weekday(d)}، ${hijri(d)}"
    fun short(d: LocalDate, en: Boolean = appEnglish) = if (en) "${monthName(d.monthValue, true).take(3)} ${d.dayOfMonth}" else "${d.dayOfMonth} ${monthName(d.monthValue)}"
    fun dayShort(d: LocalDate, en: Boolean = appEnglish) = if (en) "${weekday(d, true).take(3)}, ${short(d, true)}" else "${weekday(d)} ${short(d)}"
    fun monthTitle(ym: YearMonth, en: Boolean = appEnglish) = "${monthName(ym.monthValue, en)} ${ym.year}"
    fun time(t: LocalTime, en: Boolean = appEnglish): String {
        val h = if (t.hour % 12 == 0) 12 else t.hour % 12
        val mm = t.minute.toString().padStart(2, '0')
        return if (en) "$h:$mm ${if (t.hour < 12) "AM" else "PM"}" else "$h:$mm ${if (t.hour < 12) "ص" else "م"}"
    }
    fun daysUntil(days: Int, en: Boolean = appEnglish): String = when {
        days <= 0 -> if (en) "Today" else "اليوم"
        en -> if (days == 1) "In 1 day" else "In $days days"
        days == 1 -> "بعد يوم واحد"; days == 2 -> "بعد يومين"; days in 3..10 -> "بعد $days أيام"; else -> "بعد $days يومًا"
    }
    fun remaining(days: Int, en: Boolean = appEnglish): String = when {
        days <= 0 -> if (en) "Today" else "اليوم"
        en -> if (days == 1) "1 day left" else "$days days left"
        days == 1 -> "يوم واحد متبقٍ"; days == 2 -> "يومان متبقيان"; days in 3..10 -> "$days أيام متبقية"; else -> "$days يومًا متبقيًا"
    }
}

// ───────── المناسبات (مدمجة + المصدر الحي Aladhan) ─────────
internal enum class OccasionType { ISLAMIC_NEW_YEAR, ASHURA, MAWLID, ISRA_MIRAJ, RAMADAN_START, EID_FITR, ARAFAH, EID_ADHA,
    ACCESSION_DAY, RENAISSANCE_DAY, WOMEN_DAY, NATIONAL_DAY, NATIONAL_DAY_2 }

internal data class Occasion(val date: LocalDate, val type: OccasionType, val hijriYear: Int?, val live: Boolean) {
    fun title(en: Boolean = appEnglish): String = when (type) {
        OccasionType.RAMADAN_START -> if (en) "Start of Ramadan" else "بداية رمضان"
        OccasionType.EID_FITR -> if (en) "Eid al-Fitr" else "عيد الفطر"
        OccasionType.ARAFAH -> if (en) "Day of Arafah" else "يوم عرفة"
        OccasionType.EID_ADHA -> if (en) "Eid al-Adha" else "عيد الأضحى"
        OccasionType.MAWLID -> if (en) "Mawlid al-Nabi" else "المولد النبوي"
        OccasionType.ISLAMIC_NEW_YEAR -> if (en) "Islamic New Year" else "رأس السنة الهجرية"
        OccasionType.ASHURA -> if (en) "Day of Ashura" else "يوم عاشوراء"
        OccasionType.ISRA_MIRAJ -> if (en) "Al-Isra wal-Mi'raj" else "الإسراء والمعراج"
        OccasionType.ACCESSION_DAY -> if (en) "Accession Day of His Majesty the Sultan" else "يوم تولّي السلطان مقاليد الحكم"
        OccasionType.RENAISSANCE_DAY -> if (en) "Renaissance Day" else "يوم النهضة"
        OccasionType.WOMEN_DAY -> if (en) "Omani Women's Day" else "يوم المرأة العُمانية"
        OccasionType.NATIONAL_DAY -> if (en) "National Day (day 1)" else "اليوم الوطني (اليوم الأول)"
        OccasionType.NATIONAL_DAY_2 -> if (en) "National Day (day 2)" else "اليوم الوطني (اليوم الثاني)"
    }
    /** إجازة رسمية في عُمان (المرسوم 88/2022 وتعديله 15/2025) — قد يُنقل موعدها بقرار. */
    val holiday: Boolean get() = type in setOf(OccasionType.ISLAMIC_NEW_YEAR, OccasionType.MAWLID, OccasionType.ISRA_MIRAJ, OccasionType.EID_FITR, OccasionType.EID_ADHA, OccasionType.ACCESSION_DAY, OccasionType.NATIONAL_DAY, OccasionType.NATIONAL_DAY_2)
    val omani: Boolean get() = type in setOf(OccasionType.ACCESSION_DAY, OccasionType.RENAISSANCE_DAY, OccasionType.WOMEN_DAY, OccasionType.NATIONAL_DAY, OccasionType.NATIONAL_DAY_2)
    fun art(): Int = when (type) {
        OccasionType.RAMADAN_START -> R.drawable.jad_lantern
        OccasionType.ISLAMIC_NEW_YEAR, OccasionType.ASHURA -> R.drawable.jad_crescent
        OccasionType.MAWLID, OccasionType.ARAFAH, OccasionType.ISRA_MIRAJ -> R.drawable.jad_mosque
        OccasionType.EID_FITR, OccasionType.EID_ADHA -> R.drawable.jad_gift
        OccasionType.WOMEN_DAY -> R.drawable.jad_star
        OccasionType.NATIONAL_DAY, OccasionType.NATIONAL_DAY_2, OccasionType.ACCESSION_DAY, OccasionType.RENAISSANCE_DAY -> R.drawable.jad_flag
    }
    fun key(): Pair<OccasionType, Int> = type to (hijriYear ?: date.year)
}

internal object Occasions {
    private const val PREFS = "schedule_occasions"
    private const val WEEK_MS = 7L * 24 * 60 * 60 * 1000
    @Volatile private var cache: List<Occasion>? = null
    @Volatile private var fetching = false

    fun builtin(ref: LocalDate = LocalDate.now()): List<Occasion> {
        val out = ArrayList<Occasion>()
        val cur = HijriCalendar.fromGregorian(ref, 0).year
        for (hy in (cur - 1)..(cur + 2)) {
            fun add(m: Int, d: Int, t: OccasionType) { out += Occasion(HijriCalendar.toGregorian(hy, m, d), t, hy, false) }
            add(1, 1, OccasionType.ISLAMIC_NEW_YEAR); add(1, 10, OccasionType.ASHURA); add(3, 12, OccasionType.MAWLID); add(7, 27, OccasionType.ISRA_MIRAJ); add(9, 1, OccasionType.RAMADAN_START)
            add(10, 1, OccasionType.EID_FITR); add(12, 9, OccasionType.ARAFAH); add(12, 10, OccasionType.EID_ADHA)
        }
        for (gy in (ref.year - 1)..(ref.year + 2)) {
            // المناسبات العُمانية بتواريخها الثابتة (الإجازة الفعلية قد تُنقل بقرار رسمي كل سنة)
            out += Occasion(LocalDate.of(gy, 1, 11), OccasionType.ACCESSION_DAY, null, false)
            out += Occasion(LocalDate.of(gy, 7, 23), OccasionType.RENAISSANCE_DAY, null, false)
            out += Occasion(LocalDate.of(gy, 10, 17), OccasionType.WOMEN_DAY, null, false)
            out += Occasion(LocalDate.of(gy, 11, 20), OccasionType.NATIONAL_DAY, null, false)
            out += Occasion(LocalDate.of(gy, 11, 21), OccasionType.NATIONAL_DAY_2, null, false)
        }
        return out.distinctBy { it.key() }.sortedBy { it.date }
    }

    private fun classify(raw: String): OccasionType? {
        val t = raw.trim()
        return when {
            t.contains("1st Day of Ramadan", true) -> OccasionType.RAMADAN_START
            t.contains("Eid-ul-Fitr", true) || t.contains("Eid al-Fitr", true) -> OccasionType.EID_FITR
            t.contains("Eid-ul-Adha", true) || t.contains("Eid al-Adha", true) -> OccasionType.EID_ADHA
            t.startsWith("Arafa", true) -> OccasionType.ARAFAH
            t.contains("Mawlid", true) && t.contains("Nabi", true) -> OccasionType.MAWLID
            t.contains("Ashura", true) -> OccasionType.ASHURA
            t.contains("Miraj", true) || t.contains("Mi'raj", true) || t.contains("Isra", true) -> OccasionType.ISRA_MIRAJ
            t.contains("Islamic New Year", true) || t.contains("1st Day of Muharram", true) -> OccasionType.ISLAMIC_NEW_YEAR
            else -> null
        }
    }

    private fun parseMonth(json: String, hy: Int): List<Occasion> {
        val out = ArrayList<Occasion>()
        val data = JSONObject(json).optJSONArray("data") ?: return out
        for (i in 0 until data.length()) {
            val item = data.optJSONObject(i) ?: continue
            val p = item.optJSONObject("gregorian")?.optString("date").orEmpty().split("-")
            if (p.size != 3) continue
            val date = runCatching { LocalDate.of(p[2].toInt(), p[1].toInt(), p[0].toInt()) }.getOrNull() ?: continue
            val hol = item.optJSONObject("hijri")?.optJSONArray("holidays") ?: item.optJSONArray("holidays") ?: continue
            for (k in 0 until hol.length()) classify(hol.optString(k))?.let { out += Occasion(date, it, hy, true) }
        }
        return out
    }

    /** جلب حي من Aladhan (مجاني بلا مفتاح): الأشهر 1 و3 و7 و9 و10 و12 للسنة الهجرية الحالية والقادمة. */
    private fun fetchLive(): List<Occasion> {
        val cur = HijriCalendar.fromGregorian(LocalDate.now(), 0).year
        val out = ArrayList<Occasion>(); var ok = 0
        for (hy in listOf(cur, cur + 1)) for (m in listOf(1, 3, 7, 9, 10, 12)) {
            val conn = (URL("https://api.aladhan.com/v1/hToGCalendar/$m/$hy").openConnection() as HttpURLConnection).apply { connectTimeout = 8000; readTimeout = 12000; setRequestProperty("User-Agent", "AthirSystem/1.0") }
            try { if (conn.responseCode in 200..299) { out += parseMonth(conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }, hy); ok++ } } catch (_: Exception) {} finally { conn.disconnect() }
        }
        if (ok == 0) throw IllegalStateException("live fetch failed")
        return out.distinctBy { it.key() }
    }

    private fun merge(builtin: List<Occasion>, live: List<Occasion>): List<Occasion> {
        val byKey = live.associateBy { it.key() }
        val res = builtin.map { b -> byKey[b.key()] ?: b }.toMutableList()
        val keys = builtin.map { it.key() }.toSet()
        live.filter { it.key() !in keys }.forEach { res += it }
        return res.distinctBy { it.key() }.sortedBy { it.date }
    }

    private fun cachedLive(ctx: Context): List<Occasion> = runCatching {
        val arr = JSONArray(ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("live2", "[]") ?: "[]")
        (0 until arr.length()).mapNotNull { i -> arr.optJSONObject(i)?.let { o -> runCatching { Occasion(LocalDate.parse(o.getString("d")), OccasionType.valueOf(o.getString("t")), o.getInt("hy"), true) }.getOrNull() } }
    }.getOrDefault(emptyList())

    fun invalidate() { cache = null }
    fun all(ctx: Context): List<Occasion> = cache ?: merge(builtin(), cachedLive(ctx)).also { cache = it }
    fun on(ctx: Context, date: LocalDate): Occasion? = all(ctx).firstOrNull { it.date == date }
    fun upcoming(ctx: Context, from: LocalDate, days: Long = 370): List<Occasion> = all(ctx).filter { !it.date.isBefore(from) && !it.date.isAfter(from.plusDays(days)) }
    fun lastFetch(ctx: Context): Long = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong("at2", 0L)

    /** يُحدَّث أسبوعيًا في الخلفية؛ عند النجاح تُعاد جدولة التنبيهات. لا يعطّل شيئًا عند انقطاع الإنترنت. */
    fun refreshIfStale(ctx: Context, onDone: () -> Unit = {}) {
        val app = ctx.applicationContext
        if (fetching || System.currentTimeMillis() - lastFetch(app) < WEEK_MS) return
        fetching = true
        Thread {
            try {
                val live = fetchLive()
                val arr = JSONArray(live.map { JSONObject().put("d", it.date.toString()).put("t", it.type.name).put("hy", it.hijriYear ?: 0) })
                app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("live2", arr.toString()).putLong("at2", System.currentTimeMillis()).apply()
                cache = null
                RotationReminders.scheduleAll(app)
                android.os.Handler(android.os.Looper.getMainLooper()).post { onDone() }
            } catch (_: Throwable) {} finally { fetching = false }
        }.apply { isDaemon = true }.start()
    }
}

// ───────── خيارات تنبيهات الدوام (من إعدادات النظام ← الإشعارات) ─────────
internal object ScheduleAlertPrefs {
    private const val PREFS = "schedule_alerts"
    val START_OPTIONS = listOf(15, 30, 60, 90)
    val END_OPTIONS = listOf(10, 15, 30, 60)
    val LEAVE_END_OPTIONS = listOf(1, 2, 3)
    val GO_WORK_OPTIONS = listOf(1, 2, 3, 4)
    private fun p(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    fun bool(ctx: Context, key: String) = p(ctx).getBoolean(key, true)
    fun int(ctx: Context, key: String, def: Int, allowed: List<Int>) = p(ctx).getInt(key, def).takeIf { it in allowed } ?: def
    fun startOn(ctx: Context) = bool(ctx, "start"); fun startMin(ctx: Context) = int(ctx, "startMin", 30, START_OPTIONS)
    fun endOn(ctx: Context) = bool(ctx, "end"); fun endMin(ctx: Context) = int(ctx, "endMin", 15, END_OPTIONS)
    fun eveningOn(ctx: Context) = bool(ctx, "evening")
    fun leaveStartOn(ctx: Context) = bool(ctx, "leaveStart")
    fun leaveEndOn(ctx: Context) = bool(ctx, "leaveEnd"); fun leaveEndDays(ctx: Context) = int(ctx, "leaveEndDays", 1, LEAVE_END_OPTIONS)
    fun goWorkOn(ctx: Context) = bool(ctx, "goWork"); fun goWorkHours(ctx: Context) = int(ctx, "goWorkHours", 2, GO_WORK_OPTIONS)
    fun set(ctx: Context, key: String, v: Boolean) { p(ctx).edit().putBoolean(key, v).apply(); RotationReminders.scheduleAll(ctx) }
    fun set(ctx: Context, key: String, v: Int) { p(ctx).edit().putInt(key, v).apply(); RotationReminders.scheduleAll(ctx) }
}
