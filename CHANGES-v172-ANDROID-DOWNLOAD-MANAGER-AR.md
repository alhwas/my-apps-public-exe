# الإصدار 1.0.172 — توحيد تنزيل وتثبيت تحديث التطبيق مع Android DownloadManager

## ما تغير
- استبدال `UpdateDownloadService` المخصصة بـ Android `DownloadManager` مباشرة.
- تنزيل APK إلى `Download/inventory/inventory.apk` عبر `setDestinationInExternalPublicDir`.
- إظهار إشعار التنزيل الأصلي من Android، واستمرار التنزيل بعد إغلاق التطبيق.
- حفظ معرّف DownloadManager في التفضيلات واستعادة حالة التنزيل والتقدم من صف النظام نفسه.
- الحصول على رابط التثبيت من `getUriForDownloadedFile(downloadId)` بدل بناء مسار ملف أو نسخه بين مجلدات.
- تمرير URI إلى مثبت Android باستخدام `setDataAndType` و`FLAG_GRANT_READ_URI_PERMISSION`.
- إبقاء فحص اسم الحزمة وبصمة التوقيع قبل فتح المثبت.
- الإبقاء على طلب إذن `REQUEST_INSTALL_PACKAGES` من إعدادات Android، ثم استكمال التثبيت عند العودة.
- إزالة خدمة التحديث الأمامية وصلاحيات Foreground Service الخاصة بها، وإزالة صلاحيات التخزين القديمة التي لم تعد لازمة للتنزيل.
- الإبقاء على واجهة التحديث وبقية وظائف المخزون والصيانة وملفات Worker دون تغيير وظيفي.

## اختبارات المصدر
- نجحت اختبارات المشروع: 304 من 304.
- فشل بناء Gradle الفعلي في هذه البيئة لأن `services.gradle.org` غير متاح عبر الشبكة؛ لذلك لم يتم إنتاج APK هنا.

## ملاحظة اختبار الجهاز
بعد بناء APK وتثبيته، اختبر تنزيل تحديث جديد على جهاز Xiaomi. تحقق من ظهور إشعار Android، ووجود `inventory.apk` داخل `Download/inventory`، ثم ظهور مثبت Android الرسمي. لا يمكن تأكيد سلوك جهاز فعلي من اختبارات المصدر وحدها.
