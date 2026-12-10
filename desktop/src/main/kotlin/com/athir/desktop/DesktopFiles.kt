package com.athir.desktop

import android.net.Uri
import java.awt.FileDialog
import java.io.File

/** نوافذ اختيار الملفات (بديل معرض الصور ومستعرض الملفات في أندرويد). */
object DesktopFiles {
    private fun filterFor(mime: String?): ((String) -> Boolean)? {
        val m = mime?.lowercase()?.trim() ?: return null
        val exts = when {
            m.startsWith("image/") -> listOf("jpg", "jpeg", "png", "webp", "bmp", "gif", "heic")
            m == "application/pdf" -> listOf("pdf")
            m.contains("json") -> listOf("json")
            m.contains("csv") || m.contains("comma") -> listOf("csv")
            m.contains("sheet") || m.contains("excel") -> listOf("xlsx", "xls", "csv")
            m.startsWith("text/") -> listOf("txt", "csv", "json")
            else -> return null
        }
        return { name -> name.substringAfterLast('.', "").lowercase() in exts }
    }

    private fun dialog(title: String, mode: Int, mime: String?, multiple: Boolean): FileDialog =
        FileDialog(DesktopRuntime.frame, title, mode).apply {
            isMultipleMode = multiple
            filterFor(mime)?.let { f -> setFilenameFilter { _, name -> f(name) } }
            if (mime?.startsWith("image/") == true) { file = "*.jpg;*.jpeg;*.png;*.webp;*.bmp"; directory = DesktopRuntime.picturesDir.absolutePath }
        }

    fun pickOne(mime: String?): Uri? {
        val d = dialog("اختيار ملف", FileDialog.LOAD, mime, false)
        d.isVisible = true
        val f = d.files.firstOrNull() ?: return null
        return Uri.fromFile(f)
    }

    fun pickMany(mime: String?): List<Uri> {
        val d = dialog("اختيار ملفات", FileDialog.LOAD, mime, true)
        d.isVisible = true
        return d.files.map { Uri.fromFile(it) }
    }

    /** لا توجد كاميرا افتراضية: يختار المستخدم صورة موجودة وتُنسخ إلى المكان المطلوب. */
    fun takePictureInto(target: Uri): Boolean {
        val picked = pickOne("image/*") ?: return false
        return runCatching {
            val src = File(java.net.URI(picked.toString()))
            val dst = File(java.net.URI(target.toString()))
            dst.parentFile?.mkdirs(); src.copyTo(dst, overwrite = true); true
        }.getOrDefault(false)
    }

    fun saveAs(suggestedName: String?): Uri? {
        val d = FileDialog(DesktopRuntime.frame, "حفظ باسم", FileDialog.SAVE).apply { file = suggestedName ?: "file"; directory = DesktopRuntime.downloadsDir.absolutePath }
        d.isVisible = true
        val name = d.file ?: return null
        return Uri.fromFile(File(d.directory, name))
    }
}
