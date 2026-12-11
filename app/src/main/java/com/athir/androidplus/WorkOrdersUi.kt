package com.athir.androidplus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.json.JSONObject

/*
 * 1.0.155: أوامر العمل بشكل احترافي موحّد:
 * - نافذة بإطار واحد: رأس بلون الحالة/الأولوية + أقسام مسطّحة بعناوين ملونة + أزرار ثابتة في الأسفل.
 * - الأولوية أربع درجات ملونة، والحالة خط مراحل (مفتوح ← قيد التنفيذ ← معلّق ← مكتمل).
 * - التعبئة المهمة أولًا: ما المشكلة؟ أين؟ ما أهميتها؟ من المسؤول؟ ثم التشخيص (اختياري).
 */

internal val OrderAccent = Color(0xFF2563EB)
internal val OrderProblemChips = listOf(
    "تسريب" to "Leak", "اهتزاز" to "Vibration", "حرارة مرتفعة" to "Overheating", "ضغط" to "Pressure",
    "صوت غير طبيعي" to "Abnormal noise", "كهرباء" to "Electrical", "توقف" to "Stopped", "فحص" to "Inspection"
)

@Composable internal fun DetailDialogFrame(
    icon: ImageVector, accent: Color, title: String, subtitle: String, onDismiss: () -> Unit,
    headerExtra: @Composable RowScope.() -> Unit = {}, footer: @Composable RowScope.() -> Unit, content: @Composable ColumnScope.() -> Unit
) {
    // 1.0.166: إطار واحد لكل نوافذ التفاصيل في الصيانة — رأس متدرّج بزخرفة DetailHeaderDecor،
    // وجسم على خلفية المعيّنات بورقة مسطحة واحدة (نفس شكل تفاصيل السجل).
    // 1.0.176/W: حدّ لارتفاع النافذة (760.dp) ومحتوى قابل للتمرير بتركيز كيبورد فوري.
    val dlgScrollState = rememberScrollState()
    val dlgScrollFocus = remember { FocusRequester() }
    val dlgScrollScope = rememberCoroutineScope()
    LaunchedEffect(Unit) { safeRequestScrollFocus(dlgScrollFocus) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.padding(horizontal = 14.dp, vertical = 24.dp).widthIn(max = 560.dp).fillMaxWidth().heightIn(max = 760.dp), shape = RoundedCornerShape(24.dp), color = dialogSurface(), shadowElevation = 12.dp) {
            Column(Modifier.fillMaxWidth().heightIn(max = 760.dp)) {
                Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(androidx.compose.ui.graphics.lerp(accent, Color.White, .14f), accent, androidx.compose.ui.graphics.lerp(accent, Color.Black, .22f))))) {
                    DetailHeaderDecor(Modifier.matchParentSize())
                    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(Color.White.copy(alpha = .22f)).border(1.dp, Color.White.copy(alpha = .35f), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp)) }
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (subtitle.isNotBlank()) Text(subtitle, fontSize = 11.sp, color = Color.White.copy(alpha = .88f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            Box(Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = .18f)).clickable(onClick = onDismiss), contentAlignment = Alignment.Center) { Icon(Icons.Default.Close, tr("إغلاق", "Close"), tint = Color.White, modifier = Modifier.size(18.dp)) }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), content = headerExtra)
                    }
                }
                DialogNoticeHost();
                Box(Modifier.fillMaxWidth().weight(1f)) {
                    DiamondPatternBackground(dark = isDarkUi(), modifier = Modifier.matchParentSize())
                    Column(Modifier.fillMaxWidth().fillMaxHeight().focusRequester(dlgScrollFocus).focusable().windowsSmoothScroll(dlgScrollState, dlgScrollScope).verticalScroll(dlgScrollState).padding(10.dp).clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surface.copy(alpha = .97f)).padding(horizontal = 13.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
                }
                HorizontalDivider(color = accent.copy(alpha = .12f))
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), content = footer)
            }
        }
    }
}

/** شارة صغيرة على الرأس الملون. */
@Composable internal fun OrderHeaderPill(label: String) {
    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = .20f)).padding(horizontal = 10.dp, vertical = 4.dp))
}

/** قسم مسطّح: شريط لون + عنوان + محتوى (بلا بطاقة داخل بطاقة). */
// 1.0.166: عنوان القسم بنفس شكل أقسام تفاصيل السجل: دائرة بلون القسم فيها أيقونة SVG + عنوان ملون.
// في نوافذ التفاصيل يُمرَّر number فيصير القسم مطابقًا للسجل تمامًا (فاصل + رقم + أيقونة + محتوى مزاح).
@Composable internal fun OrderSection(title: String, accent: Color, hint: String = "", icon: ImageVector = SvgIcons.Document, number: Int = 0, content: @Composable ColumnScope.() -> Unit) {
    if (number > 0) {
        Column(Modifier.fillMaxWidth()) {
            if (number > 1) HorizontalDivider(Modifier.padding(bottom = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { DetailSectionHeader(number, title, accent, icon) }
                if (hint.isNotBlank()) Text(hint, Modifier.padding(top = 6.dp), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Column(Modifier.fillMaxWidth().padding(start = 33.dp, top = 2.dp, bottom = 2.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
        }
        return
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(24.dp).clip(CircleShape).background(accent), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
            Text(title, Modifier.padding(horizontal = 7.dp), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = accent)
            if (hint.isNotBlank()) Text(hint, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        content()
    }
}

@Composable internal fun OrderInfoRow(icon: ImageVector, label: String, value: String, accent: Color = OrderAccent, first: Boolean = false) {
    if (value.isBlank()) return
    if (!first) HorizontalDivider(color = accent.copy(alpha = .08f))
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(16.dp))
        Text(label, Modifier.padding(horizontal = 8.dp).widthIn(min = 70.dp), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** الأولوية: أربع درجات ملونة في سطر واحد. */
@Composable internal fun OrderPriorityPicker(priority: String, text: (String, String) -> String, onChange: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("low", "medium", "high", "urgent").forEach { p ->
            val c = orderPriorityColor(p); val sel = priority.equals(p, true)
            Box(Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(12.dp)).background(if (sel) c else c.copy(alpha = .08f)).border(1.dp, c.copy(alpha = if (sel) 1f else .30f), RoundedCornerShape(12.dp)).clickable { if (!sel) { uiTick(); onChange(p) } }, contentAlignment = Alignment.Center) {
                Text(maintenancePriorityLabel(p, text), fontSize = 12.sp, fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.SemiBold, color = if (sel) Color.White else c, maxLines = 1)
            }
        }
    }
}

/** الحالة: خط مراحل ملون؛ المرحلة الحالية ممتلئة والسابقة مؤشَّرة. */
@Composable internal fun OrderStatusStepper(status: String, text: (String, String) -> String, enabled: Boolean = true, onChange: (String) -> Unit) {
    val current = maintenanceStatusGroup(status)
    val idx = MaintenanceLifecycleChoices.indexOf(current)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Top) {
        MaintenanceLifecycleChoices.forEachIndexed { i, s ->
            val c = orderStatusColor(s); val sel = i == idx; val passed = idx >= 0 && i < idx && s != "pending"
            Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable(enabled = enabled && !sel) { uiTick(); onChange(s) }.padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(when { sel -> c; passed -> c.copy(alpha = .45f); else -> c.copy(alpha = .12f) }))
                Spacer(Modifier.height(6.dp))
                Box(Modifier.size(24.dp).clip(CircleShape).background(if (sel) c else c.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                    if (sel || passed) Icon(Icons.Default.Check, null, tint = if (sel) Color.White else c, modifier = Modifier.size(14.dp))
                    else Text("${i + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = c)
                }
                Text(maintenanceStatusLabel(s, text), fontSize = 11.sp, fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.Medium, color = if (sel) c else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** اختيار من قائمة (المسؤول/القطعة) بشكل حقل واحد يفتح قائمة — بدون مكونات تجريبية. */
@Composable internal fun OrderPickerField(label: String, value: String, placeholder: String, icon: ImageVector, accent: Color, options: List<Pair<String, String>>, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).border(1.dp, accent.copy(alpha = .28f), RoundedCornerShape(14.dp)).clickable { open = true }.padding(horizontal = 12.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
            Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value.ifBlank { placeholder }, fontSize = 14.sp, fontWeight = if (value.isBlank()) FontWeight.Normal else FontWeight.SemiBold, color = if (value.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Default.ArrowDropDown, null, tint = accent)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, modifier = Modifier.heightIn(max = 320.dp)) {
            options.forEach { (key, shown) -> DropdownMenuItem(text = { Text(shown, maxLines = 1, overflow = TextOverflow.Ellipsis) }, onClick = { open = false; uiTick(); onPick(key) }) }
        }
    }
}

@Composable internal fun orderTextField(value: String, onChange: (String) -> Unit, label: String, placeholder: String = "", minLines: Int = 1, accent: Color = OrderAccent) {
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), label = { Text(label) }, placeholder = { if (placeholder.isNotBlank()) Text(placeholder, fontSize = 12.sp) }, minLines = minLines, maxLines = maxOf(minLines, 5), shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, focusedLabelColor = accent))
}

/** المعدة: شرائح أفقية بالرمز والاسم (الأصول قليلة عادة). */
@Composable internal fun OrderAssetChips(assets: List<JSONObject>, selectedId: Long, text: (String, String) -> String, onPick: (Long) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        (listOf<JSONObject?>(null) + assets).forEach { a ->
            val id = a?.optLong("id") ?: 0L; val sel = id == selectedId
            val label = a?.let { listOf(it.optString("asset_code"), it.optString("name")).filter(String::isNotBlank).distinct().joinToString(" · ") } ?: text("بدون معدة", "No asset")
            Row(Modifier.clip(RoundedCornerShape(12.dp)).background(if (sel) TealPrimary else TealPrimary.copy(alpha = .07f)).border(1.dp, TealPrimary.copy(alpha = if (sel) 1f else .25f), RoundedCornerShape(12.dp)).clickable { if (!sel) { uiTick(); onPick(id) } }.padding(horizontal = 11.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(SvgIcons.Wrench, null, tint = if (sel) Color.White else TealPrimary, modifier = Modifier.size(14.dp))
                Text(label, Modifier.padding(start = 5.dp), fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, maxLines = 1)
            }
        }
    }
}

@Composable internal fun OrderProblemQuickChips(current: String, text: (String, String) -> String, onPick: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OrderProblemChips.forEach { (ar, en) ->
            val label = text(ar, en); val sel = current.trim().equals(label, true)
            Text(label, fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, color = if (sel) Color.White else Warning, maxLines = 1,
                modifier = Modifier.clip(CircleShape).background(if (sel) Warning else Warning.copy(alpha = .09f)).clickable { uiTick(); onPick(if (sel) "" else label) }.padding(horizontal = 11.dp, vertical = 6.dp))
        }
    }
}

// ───────── أمر عمل جديد ─────────
@Composable internal fun WorkOrderDialog(text: (String, String) -> String, assets: List<JSONObject>, onDismiss: () -> Unit, onSave: (JSONObject) -> Unit, employees: List<String> = emptyList()) {
    var desc by remember { mutableStateOf("") }
    var problem by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("medium") }
    var assigned by remember { mutableStateOf("") }
    var assetId by remember { mutableStateOf(0L) }
    val selected = assets.firstOrNull { it.optLong("id") == assetId }
    val accent = orderPriorityColor(priority).takeIf { priority == "urgent" || priority == "high" } ?: OrderAccent
    DetailDialogFrame(SvgIcons.Clipboard, accent, text("أمر عمل جديد", "New work order"), text("صِف المشكلة، حدّد المعدة والأولوية والمسؤول", "Describe the problem, then equipment, priority and assignee"), onDismiss,
        footer = {
            TextButton(onClick = onDismiss) { Text(text("إلغاء", "Cancel")) }
            Spacer(Modifier.weight(1f))
            Button(onClick = {
                if (desc.isNotBlank()) onSave(JSONObject().put("description", desc.trim()).put("problem_type", problem.trim()).put("priority", priority).put("assigned_to", assigned.trim())
                    .put("asset_id", selected?.optLong("id") ?: JSONObject.NULL).put("asset_code", selected?.optString("asset_code").orEmpty()).put("site", selected?.optString("site").orEmpty()).put("status", "open"))
            }, enabled = desc.isNotBlank(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                Icon(SvgIcons.Send, null, modifier = Modifier.size(16.dp)); Text(text("إنشاء الأمر", "Create order"), Modifier.padding(start = 6.dp), fontWeight = FontWeight.ExtraBold)
            }
        }) {
        OrderSection(text("1. ما المشكلة؟", "1. What is the problem?"), Warning, icon = SvgIcons.Info) {
            OrderProblemQuickChips(problem, text) { problem = it }
            orderTextField(desc, { desc = it.take(1100) }, text("وصف العمل المطلوب *", "Work description *"), text("مثال: تسريب زيت من الجهة اليمنى بعد التشغيل", "e.g. oil leak on the right side after start-up"), minLines = 3, accent = Warning)
        }
        if (assets.isNotEmpty()) OrderSection(text("2. المعدة", "2. Equipment"), TealPrimary, icon = SvgIcons.Excavator) { OrderAssetChips(assets, assetId, text) { assetId = it } }
        OrderSection(text("3. الأولوية", "3. Priority"), orderPriorityColor(priority), icon = SvgIcons.Bell) {
            OrderPriorityPicker(priority, text) { priority = it }
            if (priority == "urgent") Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(SvgIcons.Clock, null, tint = Danger, modifier = Modifier.size(14.dp))
                Text(text("إشعار العاجل يصل للمناوبين الآن والمسؤول والمشرفين فقط", "Urgent alerts go only to who is on duty now, the assignee and admins"), Modifier.padding(start = 5.dp), fontSize = 11.sp, color = Danger)
            }
        }
        OrderSection(text("4. المسؤول", "4. Assignee"), Color(0xFF7C3AED), text("اختياري", "Optional"), icon = SvgIcons.Person) {
            if (employees.isNotEmpty()) OrderPickerField(text("المسؤول عن التنفيذ", "Responsible"), assigned, text("بدون تحديد — أي موظف", "Unassigned — anyone"), SvgIcons.Users, Color(0xFF7C3AED),
                listOf("" to text("بدون تحديد", "Unassigned")) + employees.map { it to it }) { assigned = it }
            else orderTextField(assigned, { assigned = it.take(120) }, text("المسؤول عن التنفيذ", "Responsible"), accent = Color(0xFF7C3AED))
        }
    }
}

// ───────── تعديل أمر عمل ─────────
@Composable internal fun WorkOrderEditDialog(order: WorkOrder, isAdmin: Boolean, text: (String, String) -> String, onDismiss: () -> Unit, onSave: (JSONObject) -> Unit, employees: List<String> = emptyList()) {
    val raw = order.raw
    var description by remember(order.id) { mutableStateOf(raw.optString("description", order.description)) }
    var assigned by remember(order.id) { mutableStateOf(raw.optString("assigned_to", order.assigned)) }
    var site by remember(order.id) { mutableStateOf(raw.optString("site")) }
    var problem by remember(order.id) { mutableStateOf(raw.optString("problem_type")) }
    var rootCause by remember(order.id) { mutableStateOf(raw.optString("root_cause")) }
    var solution by remember(order.id) { mutableStateOf(raw.optString("solution")) }
    var priority by remember(order.id) { mutableStateOf(order.priority.trim().lowercase().takeIf { it in setOf("low", "medium", "high", "urgent") } ?: "medium") }
    var status by remember(order.id) { mutableStateOf(maintenanceStatusGroup(order.status).takeIf { it in MaintenanceLifecycleChoices } ?: "open") }
    val owner = workOrderOwner(order).ifBlank { text("غير معروف", "Unknown") }
    DetailDialogFrame(SvgIcons.Clipboard, orderStatusColor(status), text("تعديل ${displayWorkOrderNumber(order.id, order.number)}", "Edit ${displayWorkOrderNumber(order.id, order.number)}"),
        if (isAdmin) text("وضع المشرف · منشئ الأمر: $owner", "Admin mode · created by $owner") else text("منشئ الأمر: $owner", "Created by $owner"), onDismiss,
        footer = {
            TextButton(onClick = onDismiss) { Text(text("إلغاء", "Cancel")) }
            Spacer(Modifier.weight(1f))
            Button(onClick = {
                if (description.isNotBlank()) onSave(JSONObject().put("description", description.trim()).put("assigned_to", assigned.trim()).put("site", site.trim()).put("problem_type", problem.trim())
                    .put("root_cause", rootCause.trim()).put("solution", solution.trim()).put("priority", priority).put("status", workOrderApiStatus(status)))
            }, enabled = description.isNotBlank(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = orderStatusColor(status))) { Text(text("حفظ التعديل", "Save changes"), fontWeight = FontWeight.ExtraBold) }
        }) {
        OrderSection(text("الحالة", "Status"), orderStatusColor(status), icon = SvgIcons.Check) { OrderStatusStepper(status, text) { status = it } }
        OrderSection(text("المشكلة", "Problem"), Warning, icon = SvgIcons.Info) {
            OrderProblemQuickChips(problem, text) { problem = it }
            orderTextField(description, { description = it.take(1100) }, text("وصف العمل *", "Description *"), minLines = 2, accent = Warning)
        }
        OrderSection(text("الأولوية", "Priority"), orderPriorityColor(priority), icon = SvgIcons.Bell) { OrderPriorityPicker(priority, text) { priority = it } }
        OrderSection(text("المسؤول والموقع", "Assignee & site"), Color(0xFF7C3AED), icon = SvgIcons.Person) {
            if (employees.isNotEmpty()) OrderPickerField(text("المسؤول", "Assignee"), assigned, text("بدون تحديد", "Unassigned"), SvgIcons.Users, Color(0xFF7C3AED), listOf("" to text("بدون تحديد", "Unassigned")) + (employees + listOfNotNull(assigned.takeIf { it.isNotBlank() })).distinct().map { it to it }) { assigned = it }
            else orderTextField(assigned, { assigned = it.take(120) }, text("المسؤول", "Assignee"), accent = Color(0xFF7C3AED))
            orderTextField(site, { site = it.take(160) }, text("الموقع", "Site"), accent = Color(0xFF7C3AED))
        }
        OrderSection(text("التشخيص والحل", "Diagnosis & fix"), Success, text("يُعبّأ عند الإنجاز", "Fill when done"), icon = SvgIcons.Search) {
            orderTextField(rootCause, { rootCause = it.take(1100) }, text("السبب الجذري", "Root cause"), accent = Success)
            orderTextField(solution, { solution = it.take(1100) }, text("ما تم عمله (الحل)", "What was done (fix)"), minLines = 2, accent = Success)
        }
    }
}

// ───────── تفاصيل أمر عمل ─────────
@Composable internal fun WorkOrderDetailsDialog(
    order: WorkOrder, inventory: List<Item>, comments: List<JSONObject>, parts: List<JSONObject>, session: Session,
    text: (String, String) -> String, canEdit: Boolean, onDismiss: () -> Unit, onEdit: () -> Unit, onStatus: (String) -> Unit,
    onComment: (String) -> Unit, onIssuePart: (Item, Int) -> Unit
) {
    var comment by remember(order.id) { mutableStateOf("") }
    var itemId by remember(order.id) { mutableStateOf(0L) }
    var qty by remember(order.id) { mutableStateOf("1") }
    val selectedItem = inventory.firstOrNull { it.id == itemId }
    val statusColor = orderStatusColor(order.status)
    val age = if (isActiveOrder(order)) orderAgeDays(order.date) else null
    val raw = order.raw
    DetailDialogFrame(SvgIcons.Clipboard, statusColor, displayWorkOrderNumber(order.id, order.number), maintenanceOrderStatusLabel(order.status, text), onDismiss,
        headerExtra = {
            OrderHeaderPill(text("الأولوية: ", "Priority: ") + maintenancePriorityLabel(order.priority, text))
            if (age != null && age >= 1L) OrderHeaderPill(text("مفتوح منذ $age يوم", "Open $age d"))
        },
        footer = {
            if (canEdit) OutlinedButton(onClick = onEdit, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, statusColor.copy(alpha = .5f))) { Icon(SvgIcons.Edit, null, tint = statusColor, modifier = Modifier.size(16.dp)); Text(text("تعديل", "Edit"), Modifier.padding(start = 5.dp), color = statusColor, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.weight(1f))
            Button(onClick = onDismiss, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = statusColor)) { Text(text("إغلاق", "Close"), fontWeight = FontWeight.Bold) }
        }) {
        // 1.0.166: نفس ترتيب تفاصيل السجل: ماذا ← على أي معدة ← من ← الحالة ← التشخيص ← القطع ← الملاحظات.
        var no = 1
        OrderSection(text("تفاصيل العمل", "Work details"), HeadingDetails, icon = SvgIcons.Document, number = no++) {
            Text(order.description.ifBlank { text("بدون وصف", "No description") }, Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(HeadingDetails.copy(alpha = .07f)).padding(horizontal = 12.dp, vertical = 10.dp), fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            raw.optString("problem_type").takeIf(String::isNotBlank)?.let { DetailInlineLine(SvgIcons.Info, text("نوع المشكلة: ", "Problem: ") + it, Warning) }
        }
        OrderSection(text("المعدة", "Equipment"), HeadingEquipment, icon = SvgIcons.Excavator, number = no++) {
            Text(order.asset.ifBlank { "—" }, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = HeadingEquipment)
            raw.optString("site").takeIf(String::isNotBlank)?.let { DetailInlineLine(SvgIcons.Home, it, HeadingLocation) }
            DetailInlineLine(SvgIcons.History, formatLocalTimestamp(order.date), HeadingDate)
        }
        OrderSection(text("فريق العمل", "Work team"), HeadingResponsible, icon = SvgIcons.Users, number = no++) {
            TeamMemberRow(order.assigned.ifBlank { text("بدون تحديد", "Unassigned") }, text("المسؤول", "Assignee"), HeadingResponsible, lead = true)
            workOrderOwner(order).takeIf(String::isNotBlank)?.let { DetailInlineLine(SvgIcons.Person, text("أنشأه: ", "Created by: ") + it, HeadingCreator) }
        }
        val writable = Access.rules.canEdit // 1.0.172: المراقب يرى الأمر فقط
        OrderSection(text("الحالة", "Status"), statusColor, if (writable) text("اضغط المرحلة لتغييرها", "Tap a stage to change it") else "", icon = SvgIcons.Check, number = no++) {
            OrderStatusStepper(order.status, text) { if (writable) onStatus(workOrderApiStatus(it)) }
        }
        if (raw.optString("root_cause").isNotBlank() || raw.optString("solution").isNotBlank()) OrderSection(text("التشخيص والحل", "Diagnosis & fix"), Success, icon = SvgIcons.Search, number = no++) {
            Column(Modifier.fillMaxWidth()) {
                OrderInfoRow(SvgIcons.Search, text("السبب", "Cause"), raw.optString("root_cause"), Success, first = true)
                OrderInfoRow(SvgIcons.Check, text("الحل", "Fix"), raw.optString("solution"), Success)
            }
        }
        OrderSection(text("قطع الغيار المصروفة (${parts.size})", "Parts issued (${parts.size})"), HeadingParts, icon = SvgIcons.Inventory, number = no++) {
            if (parts.isEmpty()) Text(text("لا توجد قطع مصروفة بعد", "No parts issued yet"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            parts.forEachIndexed { i, p ->
                if (i > 0) HorizontalDivider(color = Color(0xFFDB2777).copy(alpha = .08f))
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(SvgIcons.Inventory, null, tint = Color(0xFFDB2777), modifier = Modifier.size(15.dp))
                    Text(p.optString("item_name"), Modifier.weight(1f).padding(horizontal = 8.dp), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("× ${p.optString("quantity")}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFDB2777))
                    Text("  ·  " + maintenanceOrderStatusLabel(p.optString("status"), text), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (writable && inventory.isNotEmpty()) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.weight(1f)) {
                    OrderPickerField(text("صرف قطعة", "Issue a part"), selectedItem?.let { "${it.ar.ifBlank { it.en }} · ${text("المتوفر", "stock")} ${it.qty}" }.orEmpty(), text("اختر من المخزون", "Choose from inventory"), SvgIcons.Inventory, Color(0xFFDB2777),
                        inventory.map { it.id.toString() to "${it.ar.ifBlank { it.en }} · ${it.qty}" }) { itemId = it.toLongOrNull() ?: 0L }
                }
                OutlinedTextField(qty, { v -> qty = v.filter(Char::isDigit).take(4) }, Modifier.width(70.dp), singleLine = true, label = { Text(text("الكمية", "Qty"), fontSize = 10.sp) }, shape = RoundedCornerShape(14.dp))
            }
            if (writable && selectedItem != null) Button(onClick = { onIssuePart(selectedItem, qty.toIntOrNull() ?: 1) }, enabled = (qty.toIntOrNull() ?: 0) > 0, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDB2777))) {
                Text(text("صرف من المخزون", "Issue from inventory"), fontWeight = FontWeight.Bold)
            }
        }
        OrderSection(text("ملاحظات العمل (${comments.size})", "Work notes (${comments.size})"), TealPrimary, icon = SvgIcons.Chat, number = no++) {
            if (comments.isEmpty()) Text(text("لا توجد ملاحظات بعد — سجّل ما أُنجز أو ما لاحظته.", "No notes yet — record what was done or observed."), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            comments.forEach { note ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Box(Modifier.padding(top = 5.dp).size(8.dp).clip(CircleShape).background(TealPrimary))
                    Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                        Text(note.optString("comment"), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(listOf(note.optString("user_name").ifBlank { text("موظف", "Employee") }, note.optString("created_at").take(16).replace('T', ' ')).filter(String::isNotBlank).joinToString(" · "), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = TealPrimary)
                    }
                }
            }
            if (writable) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(comment, { comment = it.take(1000) }, Modifier.weight(1f), placeholder = { Text(text("أضف ملاحظة عن العمل…", "Add a work note…"), fontSize = 12.sp) }, maxLines = 4, shape = RoundedCornerShape(14.dp))
                IconButton(onClick = { if (comment.isNotBlank()) { onComment(comment.trim()); comment = "" } }, enabled = comment.isNotBlank(), modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(TealPrimary.copy(alpha = if (comment.isNotBlank()) .15f else .05f))) {
                    Icon(SvgIcons.Send, text("إضافة", "Add"), tint = TealPrimary)
                }
            }
        }
    }
}
