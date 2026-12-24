import java.security.MessageDigest
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("org.jetbrains.compose")
}

// -PtestVersion=0.9.0 builds an "old" app for testing the updater.
val appVersion = providers.gradleProperty("testVersion").getOrElse("1.0.13")

kotlin { compilerOptions { jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17 } }
java { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }

// The sound files keep the same place as in the Android project, so the two can be compared.
sourceSets.main { resources.srcDir("src/main/assets") }

compose.resources { packageOfResClass = "com.reitut.supereartrainer" }

compose.desktop.application {
    mainClass = "com.reitut.supereartrainer.MainKt"
    nativeDistributions {
        targetFormats(TargetFormat.Msi)
        packageName = "Super Ear Trainer"
        packageVersion = appVersion
        description = "Super Ear Trainer"
        vendor = "ReiTut"
        modules("jdk.accessibility") // lets screen readers such as NVDA read the window
        windows {
            iconFile = file("icon.ico")
            menu = true
            shortcut = true
            perUserInstall = true // no administrator password, for the install or for updates
            upgradeUuid = "c3c86ca9-97f5-49a5-8ca2-d9e0a1b8f4f7" // never change: Windows would install updates as a second app
        }
    }
}

dependencies {
    implementation("org.jetbrains.compose.ui:ui:1.13.0")
    implementation("org.jetbrains.compose.foundation:foundation:1.13.0")
    implementation("org.jetbrains.compose.material3:material3:1.13.0")
    implementation("org.jetbrains.compose.components:components-resources:1.13.0")
    implementation("org.jetbrains.androidx.navigationevent:navigationevent-compose:1.1.0") // material3 already brings it; named here to use it for Esc
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.12.0")
    testImplementation("junit:junit:4.13.2")
}

/** The two files a GitHub release needs, in app/build/release. */
tasks.register<Copy>("releaseFiles") {
    val name = "SuperEarTrainer-$appVersion.msi"
    from(tasks.named("packageMsi")) { include("*.msi"); rename { name } }
    into(layout.buildDirectory.dir("release"))
    doLast {
        val msi = destinationDir.resolve(name)
        val hash = MessageDigest.getInstance("SHA-256").digest(msi.readBytes()).joinToString("") { "%02x".format(it) }
        destinationDir.resolve("$name.sha256").writeText("$hash *$name\n")
    }
}
