@file:Suppress("unused", "UNUSED_PARAMETER")
package android.widget

import android.content.Context
import com.athir.desktop.DesktopRuntime

class Toast private constructor(private val text: CharSequence?, private val duration: Int) {
    fun show() { DesktopRuntime.toast(text, duration == LENGTH_LONG) }
    fun cancel() {}
    fun setText(s: CharSequence?) {}
    fun setGravity(gravity: Int, xOffset: Int, yOffset: Int) {}
    companion object {
        const val LENGTH_SHORT = 0
        const val LENGTH_LONG = 1
        @JvmStatic fun makeText(context: Context?, text: CharSequence?, duration: Int): Toast = Toast(text, duration)
        @JvmStatic fun makeText(context: Context?, resId: Int, duration: Int): Toast = Toast("", duration)
    }
}

class DatePicker {
    var year: Int = 2026; private set
    var month: Int = 0; private set
    var dayOfMonth: Int = 1; private set
    var minDate: Long = Long.MIN_VALUE
    var maxDate: Long = Long.MAX_VALUE
    var firstDayOfWeek: Int = 7
    fun updateDate(year: Int, month: Int, dayOfMonth: Int) { this.year = year; this.month = month; this.dayOfMonth = dayOfMonth }
}

class TimePicker(val hour: Int = 0, val minute: Int = 0) {
    @Suppress("DEPRECATION") val currentHour: Int get() = hour
    @Suppress("DEPRECATION") val currentMinute: Int get() = minute
}
