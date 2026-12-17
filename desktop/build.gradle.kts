import org.jetbrains.compose.desktop.application.dsl.TargetFormat

// ─────────────────────────────────────────────────────────────────────────────
// نسخة ويندوز من «النظام المتكامل-مخزن وصيانة».
// المبدأ: لا تُنسخ الشاشات يدويًا. ملفات Kotlin الخاصة بتطبيق أندرويد (app/src/main/java)
// تُقرأ كما هي في كل بناء، وتحتها «طبقة توافق» (src/main/kotlin/shim) تنفّذ أوامر أندرويد
// على ويندوز. لذلك أي تعديل في التطبيق ينزل تلقائيًا في نسخة ويندوز مع البناء الجاي.
// الفروق الوحيدة المقصودة: التحديثات (ملف .msi) والإشعارات (إشعارات ويندوز) والكاميرا.
// ─────────────────────────────────────────────────────────────────────────────

plugins {
    kotlin("jvm") version "2.0.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
    id("org.jetbrains.compose") version "1.7.3"
}

repositories {
    mavenCentral()
    google()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
}

val androidApp = rootDir.resolve("../app").normalize()
val appGradle = androidApp.resolve("build.gradle.kts").readText()
val appVersionName: String = Regex("versionName\\s*=\\s*\"([^\"]+)\"").find(appGradle)?.groupValues?.get(1) ?: "1.0.0"
val appVersionCode: String = Regex("versionCode\\s*=\\s*(\\d+)").find(appGradle)?.groupValues?.get(1) ?: "1"

kotlin { jvmToolchain(17) }

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation(compose.foundation)
    implementation(compose.animation)
    implementation("org.jetbrains.androidx.lifecycle:lifecycle-runtime:2.8.4")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.9.0")
    implementation("org.json:json:20240303")
    implementation("org.apache.pdfbox:pdfbox:3.0.3")
    implementation("net.java.dev.jna:jna-platform:5.15.0")
}

// ── ملفات أندرويد التي لها بديل ويندوز كامل داخل src/main/kotlin ─────────────
val excludedSharedFiles = setOf(
    "BarcodeScanner.kt", // كاميرا CameraX + ML Kit → بديل ويندوز: إدخال يدوي/قارئ باركود USB
)

// ── دوال تُحذف من ملفات أندرويد لأن لها بديلًا في نسخة ويندوز (DesktopUpdates.kt) ──
val removedFunctions = mapOf(
    "UpdateDownload.kt" to listOf("updateSignerDigests", "verifyUpdateApk", "startUpdateInstall"),
)

// ── استبدالات نصية صغيرة (الملف، النص القديم، الجديد). إن لم يوجد النص يظهر تحذير في السجل ──
val replacements = listOf(
    // المثبّت يقرأ windowsLink (.msi)، والمحمولة تقرأ windowsPortableLink (.zip).
    Triple("AppUpdates.kt", "json.optString(\"downloadLink\")", "json.optString(com.athir.desktop.DesktopRuntime.updateLinkKey).ifBlank { json.optString(\"downloadLink\") }"),
    Triple("AppUpdates.kt", ".endsWith(\".apk\", true)", ".endsWith(com.athir.desktop.DesktopRuntime.updateExt, true)"),
    Triple("UpdateDownload.kt", ".endsWith(\".apk\", true)", ".endsWith(com.athir.desktop.DesktopRuntime.updateExt, true)"),
    Triple("UpdateDownload.kt", "internal const val UPDATE_FIXED_NAME = \"inventory.apk\"", "internal val UPDATE_FIXED_NAME: String get() = com.athir.desktop.DesktopRuntime.updateFileName"),
    Triple("UpdateDownload.kt", "\"application/vnd.android.package-archive\"", "\"application/octet-stream\""),
    Triple("UpdateDownload.kt", "\"اضغط «تثبيت» في نافذة أندرويد — بياناتك تبقى كما هي.\"", "\"يُثبَّت التحديث الآن ويُعاد فتح البرنامج — بياناتك تبقى كما هي.\""),
    Triple("UpdateDownload.kt", "\"Tap Install in Android's window — your data stays.\"", "\"Installing the update; the app reopens — your data stays.\""),
)

// ── استبدالات بنمط (على كل الملفات): خصائص حوارات خاصة بأندرويد لا توجد في Compose لسطح المكتب ──
val regexReplacements = listOf(
    Regex(",\\s*decorFitsSystemWindows\\s*=\\s*(true|false)") to "",
)

fun stripTopLevelFunction(source: String, name: String): Pair<String, Boolean> {
    val start = Regex("(?m)^(?:@[\\w.]+(?:\\([^)]*\\))?\\s+)*(?:(?:internal|private|public|suspend|inline)\\s+)*fun\\s+(?:<[^>]+>\\s*)?$name\\s*\\(").find(source)
        ?: return source to false
    var i = start.range.last + 1
    var depth = 1
    while (i < source.length && depth > 0) { if (source[i] == '(') depth++ else if (source[i] == ')') depth--; i++ }
    while (i < source.length && source[i] != '{' && source[i] != '=') i++
    if (i >= source.length) return source to false
    if (source[i] == '=') {
        val end = source.indexOf('\n', i).let { if (it < 0) source.length else it }
        return source.removeRange(start.range.first, end) to true
    }
    depth = 0
    var inString = false
    while (i < source.length) {
        val c = source[i]
        if (c == '"' && (i == 0 || source[i - 1] != '\\')) inString = !inString
        if (!inString) {
            if (c == '{') depth++
            if (c == '}') { depth--; if (depth == 0) { i++; break } }
        }
        i++
    }
    return source.removeRange(start.range.first, i) to true
}

val sharedSrcDir = layout.buildDirectory.dir("shared-src")
val sharedResDir = layout.buildDirectory.dir("shared-res")

val syncSharedSources by tasks.registering {
    description = "ينسخ كود تطبيق أندرويد كما هو ويطبّق فروق ويندوز البسيطة"
    val input = androidApp.resolve("src/main/java")
    inputs.dir(input)
    inputs.property("excluded", excludedSharedFiles.toString())
    inputs.property("removed", removedFunctions.toString())
    inputs.property("replacements", replacements.toString())
    outputs.dir(sharedSrcDir)
    doLast {
        val out = sharedSrcDir.get().asFile
        out.deleteRecursively(); out.mkdirs()
        input.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { file ->
            if (file.name in excludedSharedFiles) return@forEach
            var text = file.readText()
            removedFunctions[file.name]?.forEach { fn ->
                val (t, ok) = stripTopLevelFunction(text, fn)
                if (ok) text = t else logger.warn("⚠ desktop: لم أجد الدالة $fn في ${file.name}")
            }
            replacements.filter { it.first == file.name }.forEach { (_, old, new) ->
                if (text.contains(old)) text = text.replace(old, new) else logger.warn("⚠ desktop: لم أجد النص المطلوب استبداله في ${file.name}: $old")
            }
            regexReplacements.forEach { (re, rep) -> text = re.replace(text, rep) }
            val target = out.resolve(file.relativeTo(input).path)
            target.parentFile.mkdirs(); target.writeText(text)
        }
    }
}

val syncSharedResources by tasks.registering {
    description = "ينسخ الشعار والخطوط من تطبيق أندرويد ويكتب رقم الإصدار"
    val res = androidApp.resolve("src/main/res")
    val assets = androidApp.resolve("src/main/assets")
    inputs.dir(res)
    if (assets.exists()) inputs.dir(assets)
    inputs.property("version", "$appVersionName/$appVersionCode")
    outputs.dir(sharedResDir)
    doLast {
        val out = sharedResDir.get().asFile
        out.deleteRecursively(); out.mkdirs()
        listOf("drawable", "drawable-nodpi").forEach { dir ->
            res.resolve(dir).listFiles()?.filter { it.extension in setOf("png", "jpg", "jpeg", "webp") }?.forEach {
                it.copyTo(out.resolve("drawable/${it.name}"), overwrite = true)
            }
        }
        val index = StringBuilder()
        if (assets.exists()) assets.walkTopDown().filter { it.isFile }.forEach {
            val rel = it.relativeTo(assets).invariantSeparatorsPath
            it.copyTo(out.resolve("assets/$rel"), overwrite = true)
            index.append(rel).append('\n')
        }
        out.resolve("assets").mkdirs()
        out.resolve("assets/.index").writeText(index.toString())
        out.resolve("app-version.properties").writeText("versionName=$appVersionName\nversionCode=$appVersionCode\n")
    }
}

kotlin { sourceSets["main"].kotlin.srcDir(syncSharedSources) }
sourceSets["main"].resources.srcDir(syncSharedResources)

compose.desktop {
    application {
        mainClass = "com.athir.desktop.MainKt"
        jvmArgs += listOf("-Dfile.encoding=UTF-8", "-Xmx1536m", "-Dsun.java2d.uiScale.enabled=true")
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe)
            packageName = "AthirSystem"
            packageVersion = appVersionName
            description = "Athir Integrated System"  // نص إنجليزي: مثبّت MSI لا يقبل الحروف العربية هنا
            vendor = "Athir"
            copyright = "Athir"
            includeAllModules = true
            windows {
                iconFile.set(project.file("icon.ico"))
                menu = true
                menuGroup = "Athir"
                shortcut = true
                perUserInstall = true
                dirChooser = false
                // ثابت لا يتغير أبدًا: يجعل كل ملف .msi جديد يحدّث النسخة المثبّتة بدل أن يثبت بجانبها.
                upgradeUuid = "6f0b6c1e-3d8a-4a57-9c2e-2b7f1a4d9e51"
            }
        }
    }
}
