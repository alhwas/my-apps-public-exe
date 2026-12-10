# الإصدار 1.0.102 — إصلاح صلاحية الكاميرا

- كان Android يرفض فتح الكاميرا (Permission Denial … revoked permission CAMERA) لأن التطبيق يعلن صلاحية الكاميرا ولم تكن ممنوحة.
- الآن يُطلب إذن الكاميرا أولًا قبل فتحها، في: صور المخزون، صور الصيانة، وصور تسليم الشفت.
- إذا رُفض الإذن تظهر نافذة توضيحية مع زر «فتح الإعدادات».
- لا تغيير في Worker (يبقى 1.0.101).

## إصلاحات البناء (Kotlin)
- `discardHandoverOp` نُقلت قبل `handoverAction` (الدوال المحلية يجب تعريفها قبل استدعائها).
- `openHandoverCreate` نُقلت بعد `loadTeamUsers`.
- قراءة `LocalReduceMotion.current` أُخرجت من داخل `graphicsLayer` إلى متغير قبله.
