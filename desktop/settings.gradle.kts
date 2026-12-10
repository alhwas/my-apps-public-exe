// نسخة ويندوز — بناء مستقل تمامًا عن بناء أندرويد (لا يلمس app/ ولا إعداداته).
pluginManagement { repositories { gradlePluginPortal(); mavenCentral(); google() } }
dependencyResolutionManagement { repositories { mavenCentral(); google() } }
rootProject.name = "athir-desktop"
