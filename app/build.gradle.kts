import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.gms.google-services")
}

// مفتاح التوقيع لا يُحفظ داخل المشروع: يُقرأ من keystore.properties على جهازك،
// أو من متغيرات البيئة في GitHub Actions (أسرار المستودع).
val signingProps = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
fun signingValue(key: String, env: String): String? =
    signingProps.getProperty(key)?.trim()?.takeIf { it.isNotEmpty() } ?: System.getenv(env)?.trim()?.takeIf { it.isNotEmpty() }
val athirStoreFile = signingValue("storeFile", "ATHIR_KEYSTORE_PATH")
val hasAthirKey = athirStoreFile?.let { rootProject.file(it).exists() } == true

android {
    namespace = "com.athir.androidplus"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.athir.androidplus"
        minSdk = 26
        targetSdk = 35
        versionCode = 176
        versionName = "1.0.176"
    }
    signingConfigs {
        create("athir") {
            if (hasAthirKey) {
                storeFile = rootProject.file(athirStoreFile!!)
                storePassword = signingValue("storePassword", "ATHIR_KEYSTORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "ATHIR_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "ATHIR_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        // نسخة Release أسرع بكثير من Debug في Compose، وتوقَّع بنفس مفتاحك فيقبلها الهاتف كتحديث.
        getByName("release") {
            // 1.0.108: R8 (ضغط وتحسين) بدون تشفير الأسماء — حجم أصغر وفتح أسرع. القواعد في proguard-rules.pro.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // يُوقَّع خارج Gradle بمفتاح خاص عند تحويل الـ APK.
            signingConfig = null
        }
        // زر Run أيضًا يستخدم مفتاحك عند توفره، حتى لا يختلف توقيع النسختين.
        getByName("debug") {
            if (hasAthirKey) signingConfig = signingConfigs.getByName("athir")
        }
    }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-messaging")
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-process:2.8.7")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    // In-app barcode scanner: CameraX + bundled ML Kit model (no dependency on Google Play services modules)
    implementation("androidx.camera:camera-core:1.4.1")
    implementation("androidx.camera:camera-camera2:1.4.1")
    implementation("androidx.camera:camera-lifecycle:1.4.1")
    implementation("androidx.camera:camera-view:1.4.1")
    implementation("com.google.mlkit:barcode-scanning:17.3.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}
