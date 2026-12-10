# 1.0.158 — فحص شامل وتنظيف الكود الميت

## حذف كود غير مستخدم (لا يظهر في أي شاشة ولا يُستدعى من أي مكان) — 24 تعريفًا، ~280 سطرًا
- الإعدادات القديمة: SettingsDisclosureGroup, SettingsToggleAction, SettingsRow, sectionLabel (خيار «القسم»).
- الرئيسية القديمة: SystemCard, HomeStrip, CountPill, LowStockBadge، ومعالجات إعلانات HTML/PDF القديمة
  (announcementHtmlBlocks, AnnHtmlBlock, announcementPdfPages) — العرض الحالي يستخدم صفحة الرابط/WebView.
- التقارير القديمة: printSummary (طباعة ملخص بدائي، استبدله التقرير الاحترافي) و homeShareReport.
- الصيانة: MaintenanceSettingSection, MaintenanceSettingsOptionCard, MaintenanceInfoChip, MetaPill,
  optionLines/optionsFromLines (محرر الخيارات النصي القديم), OptionListEditor, MiniPill.
- مكرر: alertDisplayModeLabel (التسميات الحالية في alertModeShort)، HandoverInfoLine، لون EmeraldDeep.
- اختبار حارس جديد يفشل إذا بقي تعريف علوي غير مستخدم مستقبلًا.

## إصلاح
- تسجيل إشعارات السيرفر في قائمة الجرس كان يحدّث حالة الواجهة من خيط Firebase؛ صار التحديث على
  الخيط الرئيسي دائمًا (يمنع تعليقًا نادرًا عند وصول إشعار والتطبيق مفتوح).

## تم التحقق
- كل الفئات المذكورة في AndroidManifest موجودة، وملف الصوت notif_shine موجود.
- 257 اختبارًا ناجحًا. لا تغيير في الواجهة ولا في الـ Worker.
