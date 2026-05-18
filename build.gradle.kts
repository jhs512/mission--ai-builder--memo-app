plugins {
    kotlin("jvm") version "2.3.10"
    id("org.jetbrains.compose") version "1.6.10"
    // Required for Kotlin 2.0.0-RC2 and above with Compose Multiplatform
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.10"
}

group = "com.ll.simpleDb"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    google()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
}

dependencies {
    testImplementation(kotlin("test"))

    // Compose Multiplatform dependencies
    implementation(compose.desktop.currentOs)
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}

compose.desktop {
    application {
        mainClass = "MainKt"
        // This is important for a proper Windows application, not a console app.
        // It hides the console window that typically appears with JVM applications.
        nativeDistributions {
            packageVersion = "1.0.0"
            targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe)
            windows {
                menuGroup = "MemoApp"
                iconFile.set(project.file("src/main/resources/icon.ico")) // Placeholder for an icon file
            }
        }
    }
}