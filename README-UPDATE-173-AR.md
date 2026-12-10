# تعليمات تحديث المخزون 1.0.173

تم نقل تنزيل تحديث التطبيق إلى Android DownloadManager، بالاستفادة من نفس واجهة Android الرسمية المستخدمة في مشروع AndroidPlus 4.9.16.

- مسار APK: `Download/inventory/inventory.apk`
- اسم الملف ثابت: `inventory.apk`
- التقدم والإشعار يديرهما Android DownloadManager.
- المثبت يُفتح باستخدام URI الذي يعيده DownloadManager، وليس مسار ملف يدويًا.
- إذن التثبيت من هذا المصدر يبقى تحت إدارة Android وموافقة المستخدم.
- فحص الحزمة والتوقيع محفوظ قبل فتح المثبت.

افتح المشروع في Android Studio ثم نفّذ Build APK. تم رفع `versionCode` إلى 173 و`versionName` إلى 1.0.173.

راجع `CHANGES-v173-ANDROID-DOWNLOAD-MANAGER-AR.md` للتفاصيل ونتائج الاختبارات.
