pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") {
            name = "Fabric"
        }
        maven("https://maven.kikugie.dev/releases") {
            name = "KikuGie Releases"
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    id("dev.kikugie.stonecutter") version "0.9.8"
}

stonecutter {
    create(rootProject) {
        fun ver(mc: String, script: String) {
            version(mc, mc).buildscript = script
        }

        ver("1.21.1", "build.remap.gradle.kts")
        ver("1.21.4", "build.remap.gradle.kts")
        ver("1.21.8", "build.remap.gradle.kts")
        ver("1.21.11", "build.remap.gradle.kts")
        ver("26.1", "build.unobf.gradle.kts")
        ver("26.2", "build.unobf.gradle.kts")
        ver("26.3", "build.unobf.gradle.kts")

        vcsVersion = "1.21.11"
    }
}

rootProject.name = "TulaCape"