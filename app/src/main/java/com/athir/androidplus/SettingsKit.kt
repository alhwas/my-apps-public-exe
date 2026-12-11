package com.athir.androidplus

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

 /*
 * 1.0.147: نمط موحّد لكل الإعدادات.
 * - الصفحة: عنوان قسم بشريط لونه + ورقة واحدة مسطّحة فيها سطور بفواصل (بلا بطاقة داخل بطاقة).
 * - كل سطر: أيقونة SVG بلون الخيار + العنوان + القيمة الحالية + سهم.
 * - الضغط يفتح نافذة عائمة بنفس الشكل: رأس بلون الخيار وأيقونته، المحتوى، وزر «تم».
 */

@Composable internal fun SettingsSectionTitle(title: String, accent: Color, guideTopicId: String = "") {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp, start = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(18.dp).clip(CircleShape).background(accent))
        Text(title, Modifier.padding(horizontal = 8.dp), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = accent)
        Spacer(Modifier.weight(1f))
        if (guideTopicId.isNotBlank()) GuideInfoButton(guideTopicId, alwaysShow = true) // أزرار الإعدادات باقية دائمًا
    }
}

@Composable internal fun SettingsSheet(accent: Color, content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, accent.copy(alpha = .16f)), shadowElevation = 1.dp) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp), content = content)
    }
}

@Composable internal fun SettingsItem(icon: ImageVector, accent: Color, title: String, value: String, first: Boolean = false, valueColor: Color = Color.Unspecified, onClick: () -> Unit) {
    if (!first) HorizontalDivider(color = accent.copy(alpha = .10f))
    Row(Modifier.fillMaxWidth().heightIn(min = 58.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(accent, accent.copy(alpha = .78f)))), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, fontSize = 11.sp, color = if (valueColor == Color.Unspecified) MaterialTheme.colorScheme.onSurfaceVariant else valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Default.ChevronLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .7f), modifier = Modifier.size(20.dp))
    }
}

@Composable internal fun SettingsPopup(icon: ImageVector, accent: Color, title: String, subtitle: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val dlgScrollState = rememberScrollState()
    val dlgScrollFocus = remember { FocusRequester() }
    val dlgScrollScope = rememberCoroutineScope()
    LaunchedEffect(Unit) { safeRequestScrollFocus(dlgScrollFocus) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.padding(horizontal = 20.dp).widthIn(max = 520.dp).fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = dialogSurface(), shadowElevation = 12.dp) {
            Column {
                Box(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(accent, accent.copy(alpha = .80f))))) {
                    Box(Modifier.fillMaxWidth().height(3.dp).background(Brush.horizontalGradient(listOf(Color.White.copy(alpha = .5f), Color.Transparent))))
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .20f)), contentAlignment = Alignment.Center) {
                            Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (subtitle.isNotBlank()) Text(subtitle, fontSize = 11.sp, color = Color.White.copy(alpha = .88f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Box(Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = .18f)).clickable(onClick = onDismiss), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Close, tr("إغلاق", "Close"), tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                DialogNoticeHost();
                Column(Modifier.fillMaxWidth().heightIn(max = 480.dp).focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState, dlgScrollScope).verticalScroll(dlgScrollState).padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 14.dp), horizontalArrangement = Arrangement.End) {
                    Button(onClick = onDismiss, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text(tr("تم", "Done"), fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

/** اختيار واحد من عدة: سطر مسطّح بدائرة اختيار — بلا مربعات بإطارات. */
@Composable internal fun SettingsChoiceRow(label: String, hint: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    val tick: () -> Unit = ::uiTick
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (selected) accent.copy(alpha = .08f) else Color.Transparent).clickable { if (!selected) tick(); onClick() }.padding(horizontal = 10.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            if (hint.isNotBlank()) Text(hint, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(Modifier.size(20.dp).clip(CircleShape).border(2.dp, if (selected) accent else Muted.copy(alpha = .5f), CircleShape), contentAlignment = Alignment.Center) {
            if (selected) Box(Modifier.size(10.dp).clip(CircleShape).background(accent))
        }
    }
}

/** أزرار متلاصقة في سطر واحد. */
@Composable internal fun SettingsSegmented(options: List<Pair<String, String>>, selected: String, accent: Color, enabled: Boolean = true, onSelect: (String) -> Unit) {
    val tick: () -> Unit = ::uiTick
    Row(Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = if (enabled) .08f else .04f)).border(1.dp, accent.copy(alpha = .20f), RoundedCornerShape(14.dp)).padding(3.dp)) {
        options.forEach { (key, label) ->
            val sel = key == selected
            Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(11.dp)).background(if (sel && enabled) accent else Color.Transparent).clickable(enabled = enabled) { if (!sel) tick(); onSelect(key) }, contentAlignment = Alignment.Center) {
                Text(label, fontSize = 12.sp, fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.Medium, maxLines = 1,
                    color = when { sel && enabled -> Color.White; enabled -> MaterialTheme.colorScheme.onSurface; else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .5f) })
            }
        }
    }
}

@Composable internal fun SettingsSwitchLine(title: String, subtitle: String, checked: Boolean, accent: Color, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    val tick: () -> Unit = ::uiTick
    val change: (Boolean) -> Unit = { tick(); onChange(it) }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(enabled = enabled) { change(!checked) }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            if (subtitle.isNotBlank()) Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked, change, enabled = enabled, colors = SwitchDefaults.colors(checkedTrackColor = accent))
    }
}

@Composable internal fun SettingsNote(text: String, accent: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(SvgIcons.Info, null, tint = accent, modifier = Modifier.size(14.dp))
        Text(text, Modifier.padding(horizontal = 6.dp), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ───────── الإشعارات ─────────

internal fun alertModeShort(mode: String, english: Boolean = appEnglish): String = when (mode) {
    AlertModeSoundOnly -> if (english) "Sound only" else "صوت فقط"
    AlertModeInApp -> if (english) "In-app only" else "داخل التطبيق"
    else -> if (english) "Banner + sound" else "شريط وصوت"
}

/** تجربة إشعار من نفس مسار النوع الحقيقي. */
internal fun sendTestAlert(ctx: Context, family: String) {
    val title = tr("تجربة: ", "Test: ") + localAlertFamilyLabel(family)
    val body = localAlertFamilyHint(family)
    val id = 9900 + AllAlertFamilies.indexOf(family).coerceAtLeast(0)
    if (family in LocalScheduledFamilies) RotationReminders.post(ctx, title, body, id, family, "test:$family")
    else routePush(ctx, family, title, body, "test:$family")?.let { ch -> AppAlerts.post(ctx, "upload", title, body, id, timeoutAfter = null, channel = ch) }
}

@Composable internal fun NotificationFamilyPopup(family: String, text: (String, String) -> String, onChanged: () -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val accent = localAlertColor(family)
    var on by remember(family) { mutableStateOf(AlertDisplayStore.enabled(ctx, family)) }
    var mode by remember(family) { mutableStateOf(AlertDisplayStore.mode(ctx, family)) }
    SettingsPopup(localAlertIconVector(family), accent, localAlertFamilyLabel(family), localAlertFamilyHint(family), onDismiss) {
        SettingsSwitchLine(text("الإشعارات", "Notifications"), if (on) text("تصلك إشعارات هذا النوع", "You receive these notifications") else text("لا يصلك شيء من هذا النوع", "Nothing from this type"), on, accent) {
            on = it; AlertDisplayStore.setEnabled(ctx, family, it); onChanged()
        }
        Text(text("طريقة العرض", "Display"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SettingsSegmented(listOf(AlertModeBannerSound to text("شريط وصوت", "Banner"), AlertModeSoundOnly to text("صوت فقط", "Sound"), AlertModeInApp to text("داخل التطبيق", "In-app")), mode, accent, enabled = on) {
            mode = it; AlertDisplayStore.setMode(ctx, family, it); onChanged()
        }
        SettingsNote(if (on) alertDisplayModeHint(mode) else text("موقوف: لا إشعار ولا جرس لهذا النوع.", "Off: no notification and no bell for this type."), accent)
        // 1.0.177: خيارات تنبيهات «جدولتي» داخل نوعها — الدوام والإجازة والمناسبات.
        ScheduleFamilyOptions(family, accent, on, text)
        OutlinedButton(onClick = { sendTestAlert(ctx, family) }, enabled = on, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, accent.copy(alpha = if (on) .5f else .2f))) {
            Icon(SvgIcons.Send, null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(text("تجربة إشعار", "Send a test"), color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

/** 1.0.157: حقل كلمة مرور بعين إظهار/إخفاء — نفس الشكل في إضافة الحساب وتعديله. */
@Composable internal fun PasswordField(value: String, onChange: (String) -> Unit, label: String, text: (String, String) -> String) {
    var show by remember { mutableStateOf(false) }
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        visualTransformation = if (show) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Password),
        trailingIcon = { IconButton(onClick = { show = !show }) { Icon(if (show) SvgIcons.EyeOff else SvgIcons.Eye, if (show) text("إخفاء كلمة المرور", "Hide password") else text("إظهار كلمة المرور", "Show password")) } })
}


/** 1.0.177: خيارات التوقيت لكل نوع من تنبيهات الدوام — تُحفظ وتُعاد الجدولة فورًا. */
@Composable internal fun ScheduleFamilyOptions(family: String, accent: Color, enabled: Boolean, text: (String, String) -> String) {
    val ctx = LocalContext.current
    var rev by remember { mutableIntStateOf(0) }
    fun minsLabel(m: Int) = when (m) { 60 -> text("ساعة", "1 h"); 90 -> text("ساعة ونص", "1.5 h"); else -> text("$m د", "$m m") }
    @Composable fun toggle(key: String, title: String, sub: String, on: Boolean) = SettingsSwitchLine(title, sub, on, accent, enabled) { ScheduleAlertPrefs.set(ctx, key, it); rev++ }
    @Composable fun choice(key: String, options: List<Int>, value: Int, label: (Int) -> String, on: Boolean) = SettingsSegmented(options.map { it.toString() to label(it) }, value.toString(), accent, enabled && on) { v -> v.toIntOrNull()?.let { ScheduleAlertPrefs.set(ctx, key, it); rev++ } }
    key(rev) {
        when (family) {
            FamilyWork -> {
                Text(text("التوقيت", "Timing"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val so = ScheduleAlertPrefs.startOn(ctx); toggle("start", text("قبل بداية الدوام", "Before shift starts"), text("تذكير قبل أن يبدأ دوامك", "A reminder before your shift"), so)
                choice("startMin", ScheduleAlertPrefs.START_OPTIONS, ScheduleAlertPrefs.startMin(ctx), ::minsLabel, so)
                val eo = ScheduleAlertPrefs.endOn(ctx); toggle("end", text("قبل نهاية الدوام", "Before shift ends"), text("لتجهيز التسليم، وآخر ليلة قبل الإجازة", "To prepare the handover, and the last night"), eo)
                choice("endMin", ScheduleAlertPrefs.END_OPTIONS, ScheduleAlertPrefs.endMin(ctx), ::minsLabel, eo)
                toggle("evening", text("حالة الغد", "Tomorrow's shift"), text("كل مساء 8:00 م: دوامك غدًا ووقته", "Every evening at 8 PM: tomorrow's shift"), ScheduleAlertPrefs.eveningOn(ctx))
            }
            FamilyLeave -> {
                Text(text("التوقيت", "Timing"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                toggle("leaveStart", text("بداية الإجازة", "Leave starts"), text("5:30 ص بعد آخر ليلة", "5:30 AM after the last night"), ScheduleAlertPrefs.leaveStartOn(ctx))
                val lo = ScheduleAlertPrefs.leaveEndOn(ctx); toggle("leaveEnd", text("قرب انتهاء الإجازة", "Leave ending"), text("مساءً قبل يوم العودة", "In the evening before your return"), lo)
                choice("leaveEndDays", ScheduleAlertPrefs.LEAVE_END_OPTIONS, ScheduleAlertPrefs.leaveEndDays(ctx), { n -> text(if (n == 1) "قبل يوم" else if (n == 2) "قبل يومين" else "قبل $n أيام", if (n == 1) "1 day" else "$n days") }, lo)
                val go = ScheduleAlertPrefs.goWorkOn(ctx); toggle("goWork", text("الذهاب للعمل يوم العودة", "Head to work on return day"), text("قبل الوصول للسكن 10:00 ص", "Before reaching camp at 10:00 AM"), go)
                choice("goWorkHours", ScheduleAlertPrefs.GO_WORK_OPTIONS, ScheduleAlertPrefs.goWorkHours(ctx), { h -> text(if (h == 1) "ساعة" else if (h == 2) "ساعتين" else "$h س", "$h h") }, go)
            }
            FamilyOccasion -> {
                val at = Occasions.lastFetch(ctx)
                SettingsNote(if (at <= 0L) text("المصدر الحي (Aladhan): بانتظار أول تحديث — تعمل المناسبات المدمجة حتى ذلك.", "Live source (Aladhan): waiting for the first update — built-in dates apply until then.")
                    else text("آخر تحديث من المصدر الحي: ", "Last live update: ") + SchedFmt.greg(java.time.Instant.ofEpochMilli(at).atZone(RotationZone).toLocalDate()), accent)
            }
        }
    }
}
