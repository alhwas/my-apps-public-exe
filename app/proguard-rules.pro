# 1.0.108 — R8 بالطريقة الآمنة: ضغط وتحسين نسخة Release دون تشفير الأسماء،
# فتبقى رسائل الأعطال في «سجل الأعطال» مقروءة بأسماء الدوال وأرقام الأسطر الحقيقية.
# للإيقاف عند أي مشكلة: في app/build.gradle.kts اجعل isMinifyEnabled = false و isShrinkResources = false.
-dontobfuscate
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod,Exceptions

# مكوّنات يشغّلها Android بالاسم من AndroidManifest (المكتبات تضيف قواعدها أيضًا؛ هذا احتياط إضافي).
-keep class com.athir.androidplus.MainActivity { *; }
-keep class com.athir.androidplus.InventoryFirebaseMessagingService { *; }
-keep class com.athir.androidplus.OfflineOutboxSyncWorker { public <init>(...); }

# org.json جزء من نظام Android نفسه.
-dontwarn org.json.**
