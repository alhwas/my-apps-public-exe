package com.athir.androidplus

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * 1.0.171: نافذة «ما الجديد» — تظهر مرة واحدة بعد كل تحديث حسب رقم الإصدار، ثم لا تظهر حتى التحديث التالي (ولا تظهر عند أول تثبيت).
 * المحتوى للمستخدم فقط: ما يراه ويستعمله، بلا تفاصيل تقنية ولا أمور الإدارة.
 * عند كل إصدار جديد: حدّث WhatsNewLatest فقط؛ الملخص منذ التحول الكبير يبقى كما هو ويُضاف إليه عند الحاجة.
 */
internal data class WhatsNewGroup(val arTitle: String, val enTitle: String, val accent: Color, val icon: ImageVector, val items: List<Pair<String, String>>)

/** الجديد في التحديثات الأخيرة — الأهم فقط. */
internal val WhatsNewLatest: List<Pair<String, String>> = listOf(
    "إصلاح التبديل بين الميلادي والهجري في التقويم، وإحصائيات الشهر صارت للشهر المعروض." to "Fixed switching between Gregorian and Hijri in the calendar; month stats now follow the shown month.",
    "«جدول دوامي» بتصميم جديد: بطاقة يومك برسمة وعدّاد، وشريط الدورة، ومن على الدوام الآن." to "A redesigned «My schedule»: today's card with a picture and countdown, the cycle strip, and who's on duty now.",
    "التقويم بأشرطة أسابيع ملوّنة، مع التاريخ الهجري والمناسبات، وإحصائيات الشهر." to "The calendar with coloured week ribbons, Hijri dates and occasions, and month stats.",
    "تنبيهات دوام تختار توقيتها: قبل البداية والنهاية، حالة الغد مساءً، بداية الإجازة، قبل العودة، ووقت الذهاب للعمل." to "Shift alerts with your own timing: before start and end, tomorrow's shift each evening, leave start, before return, and time to head to work.",
    "نوع إشعار جديد «المناسبات»: رمضان والعيدان وعرفة والعيد الوطني." to "A new «Occasions» notification type: Ramadan, the Eids, Arafah and National Day.",
    "تقرير المخزون للطباعة والصورة بجدول مرتب: مؤشرات، ترقيم، والحالة لكل صنف." to "The inventory print and image report as a clean table: summary, numbering and status for each item.",
)

/** أبرز ما أُضيف منذ التحول الكبير — مختصر. */
internal val WhatsNewSince: List<WhatsNewGroup> = listOf(
    WhatsNewGroup("التسليم والشفت", "Handover & shift", SectionHandovers, SvgIcons.Handover, listOf(
        "تسليم الشفت الجديد: ما أنجزته وما بقي للشفت التالي." to "The new shift handover: what you did and what's left for the next shift.",
        "ملخص شفتك يُضاف تلقائيًا، ويعمل بدون إنترنت." to "Your shift summary is added automatically and works offline.")),
    WhatsNewGroup("الصيانة وأوامر العمل", "Maintenance & work orders", SectionRecord, SvgIcons.Wrench, listOf(
        "طاقم المساعدين ومسماك الوظيفي مع كل عمل." to "The helper crew and your job title on every job.",
        "أوامر عمل بمراحل، والعاجل يصل لمن في الدوام الآن." to "Work orders with stages; urgent ones reach whoever is on duty now.")),
    WhatsNewGroup("الدوام والتقويم", "Duty & calendar", Color(0xFF7652B5), SvgIcons.Calendar, listOf(
        "دورة الشفتات وتقويم بمواعيدك وملاحظاتك." to "The shift rotation and a calendar with your appointments and notes.",
        "تنبيهات قبل الدوام والإجازة، وقبل انتهاء عمر الأجزاء." to "Alerts before duty and leave, and before a part's life ends.")),
    WhatsNewGroup("التطبيق", "The app", Teal, SvgIcons.Settings, listOf(
        "دخول آمن دون إعادة كتابة كلمة المرور." to "Secure sign-in without retyping your password.",
        "إشعارات تختار أنواعها، ومزامنة أسرع بدون إنترنت." to "Notifications by type you choose, and faster offline-ready sync."))
)

internal const val WHATS_NEW_PREFS = "whats_new"

/** يظهر مرة بعد كل تحديث؛ أول تثبيت يُسجَّل كمشاهَد بصمت (المستخدم الجديد عنده الدليل). */
@Composable internal fun WhatsNewAutoShow() {
    val ctx = LocalContext.current
    var show by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val info = runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0) }.getOrNull() ?: return@LaunchedEffect
        @Suppress("DEPRECATION") val code = if (android.os.Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()
        val p = ctx.getSharedPreferences(WHATS_NEW_PREFS, Context.MODE_PRIVATE)
        val seen = p.getLong("seen", -1L)
        if (seen >= code) return@LaunchedEffect
        if (seen < 0 && info.firstInstallTime == info.lastUpdateTime) { p.edit().putLong("seen", code).apply(); return@LaunchedEffect }
        p.edit().putLong("seen", code).apply()
        show = true
    }
    if (show) WhatsNewDialog { show = false }
}

@Composable internal fun WhatsNewDialog(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val version = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull().orEmpty() }
    DetailDialogFrame(
        icon = SvgIcons.Star, accent = BlueDeep,
        title = tr("ما الجديد", "What's new") + if (version.isNotBlank()) " · $version" else "",
        subtitle = tr("أهم ما يخصك في التحديثات", "What matters to you in the updates"),
        onDismiss = onDismiss,
        footer = {
            Button(onClick = onDismiss, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = BlueDeep), modifier = Modifier.weight(1f)) {
                Text(tr("إغلاق", "Close"), fontWeight = FontWeight.Bold)
            }
        }
    ) {
        var no = 1
        OrderSection(tr("الجديد في هذا التحديث", "New in this update"), BlueDeep, icon = SvgIcons.Star, number = no++) {
            WhatsNewLatest.forEach { WhatsNewLine(tr(it.first, it.second), BlueDeep) }
        }
        Text(tr("أبرز ما أُضيف منذ التحول الكبير", "Highlights since the big upgrade"), Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Muted.copy(alpha = .08f)).padding(horizontal = 10.dp, vertical = 7.dp), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        WhatsNewSince.forEach { g ->
            OrderSection(tr(g.arTitle, g.enTitle), g.accent, icon = g.icon, number = no++) {
                g.items.forEach { WhatsNewLine(tr(it.first, it.second), g.accent) }
            }
        }
    }
}

@Composable internal fun WhatsNewLine(line: String, accent: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(Modifier.padding(top = 3.dp).size(18.dp).clip(CircleShape).background(accent.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
            Icon(SvgIcons.Check, null, tint = accent, modifier = Modifier.size(11.dp))
        }
        Text(line, Modifier.weight(1f).padding(start = 8.dp), fontSize = 13.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}
