import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "1.9.22"
    id("org.jetbrains.compose") version "1.6.1"
}

group = "com.mynotepad"
version = "1.0.0"

repositories {
    google()
    mavenCentral()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.7.3")
}

compose.desktop {
    application {
        mainClass = "com.mynotepad.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg)
            packageName = "mynotepad"
            packageVersion = "1.0.0"
            description = "A modern text editor"
            vendor = "mynotepad"

            macOS {
                bundleID = "com.mynotepad.app"
            }
        }
    }
}

kotlin {
    jvmToolchain(17)
}
