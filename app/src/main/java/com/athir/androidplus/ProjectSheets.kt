package com.athir.androidplus
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/*
 * 1.0.176: عناصر اختيار موحّدة بشكل المشروع:
 *  • ProjectSideSheet: لوحة طولية تنزلق من جهة بداية اللغة (يمين بالعربي، يسار بالإنجليزي)،
 *    رأس متدرّج بزخرفة DetailHeaderDecor وجسم على خلفية المعيّنات — بنفس إطار DetailDialogFrame.
 *  • ProjectSheetOption: صف اختيار داخل اللوحة (أيقونة + اسم + علامة الاختيار).
 *  • ProjectPickerRow: سطر مضغوط «العنوان: القيمة ›» يفتح اللوحة أو النافذة — بدل الشرائح الأفقية.
 */
@Composable internal fun ProjectSideSheet(icon: ImageVector, accent: Color, title: String, subtitle: String = "", onDismiss: () -> Unit,
                                          footer: (@Composable RowScope.() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val shown = remember { MutableTransitionState(false).apply { targetState = true } }
    val none = remember { MutableInteractionSource() }
    val inner = remember { MutableInteractionSource() }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .30f)).clickable(interactionSource = none, indication = null, onClick = onDismiss)) {
            AnimatedVisibility(shown, Modifier.align(Alignment.CenterStart), enter = slideInHorizontally { if (rtl) it else -it } + fadeIn()) {
                Surface(Modifier.fillMaxHeight().fillMaxWidth(.84f).widthIn(max = 360.dp).clickable(interactionSource = inner, indication = null) { },
                    shape = RoundedCornerShape(topEnd = 26.dp, bottomEnd = 26.dp), color = dialogSurface(), shadowElevation = 16.dp) {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(lerp(accent, Color.White, .14f), accent, lerp(accent, Color.Black, .22f))))) {
                            DetailHeaderDecor(Modifier.matchParentSize())
                            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(start = 14.dp, end = 10.dp, top = 14.dp, bottom = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .22f)).border(1.dp, Color.White.copy(alpha = .35f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                                Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                                    Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (subtitle.isNotBlank()) Text(subtitle, fontSize = 11.sp, color = Color.White.copy(alpha = .88f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                Box(Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = .18f)).clickable(onClick = onDismiss), contentAlignment = Alignment.Center) {
                                    Icon(SvgIcons.Close, tr("إغلاق", "Close"), tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        DialogNoticeHost();
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            DiamondPatternBackground(dark = isDarkUi(), modifier = Modifier.matchParentSize())
                            val sheetScrollState=rememberScrollState();val sheetScrollFocus=remember{FocusRequester()};val sheetScrollScope=rememberCoroutineScope();LaunchedEffect(Unit){safeRequestScrollFocus(sheetScrollFocus)};Column(Modifier.fillMaxSize().focusRequester(sheetScrollFocus).focusable().windowsSmoothScroll(sheetScrollState,sheetScrollScope).verticalScroll(sheetScrollState).padding(horizontal = 10.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(7.dp), content = content)
                        }
                        if (footer != null) {
                            HorizontalDivider(color = accent.copy(alpha = .12f))
                            Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), content = footer)
                        }
                    }
                }
            }
        }
    }
}

@Composable internal fun ProjectSheetOption(label: String, selected: Boolean, accent: Color, icon: ImageVector, sub: String = "", onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(Modifier.fillMaxWidth().clip(shape).background(if (selected) lerp(MaterialTheme.colorScheme.surface, accent, .12f) else MaterialTheme.colorScheme.surface.copy(alpha = .97f))
        .border(1.dp, accent.copy(alpha = if (selected) .65f else .14f), shape).clickable { uiTick(); onClick() }.padding(horizontal = 11.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(32.dp).clip(CircleShape).background(if (selected) accent else accent.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
            Icon(if (selected) SvgIcons.Check else icon, null, tint = if (selected) Color.White else accent, modifier = Modifier.size(17.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(label, fontSize = 14.sp, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (sub.isNotBlank()) Text(sub, fontSize = 11.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable internal fun ProjectPickerRow(icon: ImageVector, accent: Color, label: String, value: String, placeholder: String, required: Boolean = false, onClick: () -> Unit) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val shape = RoundedCornerShape(16.dp)
    val missing = required && value.isBlank()
    Row(Modifier.fillMaxWidth().clip(shape).background(accent.copy(alpha = .06f)).border(1.dp, (if (missing) Warning else accent).copy(alpha = .32f), shape)
        .clickable { uiTick(); onClick() }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(lerp(accent, Color.White, .12f), lerp(accent, Color.Black, .18f)))), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (missing) Warning else accent)
            Text(value.ifBlank { placeholder }, fontSize = 14.sp, fontWeight = if (value.isBlank()) FontWeight.Medium else FontWeight.ExtraBold,
                color = if (value.isBlank()) Muted else MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Icon(if (rtl) SvgIcons.ChevronLeft else SvgIcons.ChevronRight, null, tint = accent)
    }
}
