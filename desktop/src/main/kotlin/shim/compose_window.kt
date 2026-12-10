@file:Suppress("unused")
package androidx.compose.ui.window

/** في أندرويد تملكه نافذة الحوار؛ في ويندوز الحوارات طبقة داخل النافذة نفسها فلا يوجد مزوّد. */
interface DialogWindowProvider : android.view.ViewParent { val window: android.view.Window }
