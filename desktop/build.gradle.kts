import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(project(":sharedUi"))
    implementation(compose.desktop.currentOs)

    // Network images for Coil 3 on JVM (reuses OkHttp stack from :shared)
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.0.4")

    // Swing Main dispatcher for Compose Desktop coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.10.2")

    // NewPipeExtractor is compileOnly inside :shared; include at runtime on desktop
    implementation("com.github.TeamNewPipe:NewPipeExtractor:v0.26.3")

    // Native bridges: libmpv-2.dll, Win32 DPAPI CredentialVault, DWM window polish, Discord IPC
    implementation("net.java.dev.jna:jna:5.16.0")
    implementation("net.java.dev.jna:jna-platform:5.16.0")


    testImplementation(kotlin("test"))
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
}

compose.desktop {
    application {
        mainClass = "com.music.ochord.desktop.MainKt"
        jvmArgs += listOf(
            "-Dfile.encoding=UTF-8",
            "-Dsun.java2d.uiScale.enabled=true",
        )
        nativeDistributions {
            targetFormats(TargetFormat.Msi)
            packageName = "OCHORD"
            packageVersion = "2.0.0"
            description = "OCHORD Desktop Music Player"
            copyright = "Copyright (c) OCHORD contributors (GNU GPL v3.0)"
            vendor = "OCHORD"
            modules(
                "java.base",
                "java.desktop",
                "java.logging",
                "java.management",
                "java.naming",
                "java.net.http",
                "java.prefs",
                "java.security.jgss",
                "java.sql",
                "jdk.crypto.ec",
                "jdk.unsupported",
            )
            windows {
                iconFile.set(project.file("src/main/resources/ochord.ico"))
                menu = true
                menuGroup = "OCHORD"
                shortcut = true
                perUserInstall = true
                upgradeUuid = "A8F32B7C-4E19-4C81-9B5A-2D7E410C8F20"
            }
        }
    }
}
