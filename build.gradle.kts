plugins {
    kotlin("jvm") version "2.3.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.21"
    id("org.jetbrains.compose") version "1.10.3"
}

group = "com.memoformac"
version = "1.0.0"

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.materialIconsExtended)
}

compose.desktop {
    application {
        mainClass = "com.memoformac.MainKt"

        nativeDistributions {
            targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Dmg)
            packageName = "MemoForMac"
            packageVersion = project.version.toString()
            description = "A native macOS memo app with autosave."
            copyright = "Copyright 2026 MemoForMac"
            vendor = "MemoForMac"

            macOS {
                bundleID = "com.memoformac.app"
                dockName = "MemoForMac"
                iconFile.set(project.file("src/img/MemoForMac.icns"))
            }
        }
    }
}
