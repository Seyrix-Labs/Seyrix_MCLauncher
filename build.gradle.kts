import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.0.21"
    kotlin("plugin.compose") version "2.0.21"
    kotlin("plugin.serialization") version "2.0.21"
    id("org.jetbrains.compose") version "1.7.3"
}

group = "dev.launcher"
version = "0.1.0"

repositories {
    mavenCentral()
    google()
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation("org.jetbrains.compose.material:material-icons-extended:1.7.3")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    implementation("io.ktor:ktor-client-core:2.3.12")
    implementation("io.ktor:ktor-client-cio:2.3.12")
    implementation("io.ktor:ktor-client-content-negotiation:2.3.12")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.12")
}

tasks.register<JavaExec>("fetchCheck") {
    group = "verification"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("dev.launcher.FetchCheckKt")
}

tasks.register<JavaExec>("launchCheck") {
    group = "verification"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("dev.launcher.LaunchCheckKt")
}


compose.desktop {
    application {
        mainClass = "dev.launcher.MainKt"
        jvmArgs += listOf(
            "-Xms64m",
            "-Xmx640m",
            "-XX:+UseSerialGC",
            "-XX:MaxMetaspaceSize=256m",
        )
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe)
            packageName = "SeyrixMCLauncher"
            packageVersion = "0.1.0"
            description = "Seyrix MC Launcher"
            copyright = "dev.launcher"
            windows {
                menuGroup = "Seyrix MC Launcher"
                iconFile.set(project.file("src/main/resources/seyrix.ico"))
                upgradeUuid = "a1b2c3d4-1111-4abc-9def-000000000001"
            }
        }
    }
}

kotlin {
    jvmToolchain(17)
}
