# التوقيع وبناء Release وGitHub Actions

## مهم قبل أي شيء
يجب استخدام **نفس المفتاح** الموقّع به التطبيق المثبت الآن على هواتف الموظفين. المفتاح المختلف يجعل Android يرفض التحديث، فيضطر كل موظف لحذف التطبيق، وتضيع العمليات المحفوظة في الانتظار على هاتفه.
- إذا كنت تبني بزر Run ▶ أو كان اسم الملف `app-debug.apk`، فمفتاحك هو `debug.keystore` الموجود على كمبيوترك.
- إذا كنت تستخدم «Generate Signed APK» بملف `.jks`، فمفتاحك هو هذا الملف.

## أولًا: في Android Studio
1. انسخ الملف `keystore.properties.example` باسم `keystore.properties` في مجلد المشروع الرئيسي، بجانب `settings.gradle.kts`.
2. اكتب مسار المفتاح وكلماته في الملف. لمفتاح debug الافتراضي:
   - `storeFile=C:/Users/اسمك/.android/debug.keystore`
   - `storePassword=android`
   - `keyAlias=androiddebugkey`
   - `keyPassword=android`
3. اختر Build Variants ← `release`، ثم Build ← Build APK(s). الملف الناتج: `app/build/outputs/apk/release/app-release.apk`.
4. **جرّبه أولًا على هاتف واحد** فوق التطبيق المثبت.
   - إذا ثُبّت كتحديث عادي، فالمفتاح صحيح.
   - إذا ظهرت رسالة «التطبيق غير مثبت» أو «تعارض الحزمة»، **لا تحذف التطبيق**؛ المفتاح مختلف، أخبرني.

## ثانيًا: GitHub Actions (البناء من الهاتف)
1. أنشئ مستودعًا **خاصًا (Private)** وارفع المشروع إليه. الملف `.github/workflows/build.yml` موجود ضمن المشروع.
2. حوّل ملف المفتاح إلى نص Base64. من الكمبيوتر، في PowerShell:
   `[Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\Users\اسمك\.android\debug.keystore")) | Set-Clipboard`
3. في المستودع: Settings ← Secrets and variables ← Actions ← New repository secret. أضف أربعة أسرار:
   - `KEYSTORE_BASE64`: النص المنسوخ.
   - `KEYSTORE_PASSWORD`
   - `KEY_ALIAS`
   - `KEY_PASSWORD`
4. كل رفع إلى الفرع `main` يبني التطبيق تلقائيًا. يمكنك أيضًا تشغيله يدويًا من Actions ← «بناء APK» ← Run workflow.
5. نزّل ملف APK من صفحة التشغيل، من قسم Artifacts.
6. إذا فشل البناء، افتح الخطوة الحمراء وانسخ أسطر الخطأ.

**الأمان:** المفتاح وكلماته لا تُكتب داخل المشروع أبدًا. `keystore.properties` وملفات `*.jks` و`*.keystore` مستبعدة من الرفع في `.gitignore`.
