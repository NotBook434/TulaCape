plugins {
    id("net.fabricmc.fabric-loom") version "1.17.21"
}

val mcVersion = stonecutter.current.version
val modVersion = project.property("mod_version").toString()
val modId = project.property("mod_id").toString()
val modName = project.property("mod_name").toString()
val loaderVersion = project.property("loader_version").toString()
val archivesBaseName = project.property("archives_base_name").toString()
val mcCompat = project.property("mc_compat").toString()
val javaVersion = project.property("java_version").toString()

version = "$modVersion+$mcVersion"
group = project.property("maven_group").toString()

base {
    archivesName.set(archivesBaseName)
}

repositories {
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    implementation("net.fabricmc:fabric-loader:$loaderVersion")
}

tasks.processResources {
    val props = mapOf(
        "version" to project.version.toString(),
        "mod_id" to modId,
        "mod_name" to modName,
        "loader_version" to loaderVersion,
        "mc_compat" to mcCompat,
        "java_version" to javaVersion
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") {
        expand(props)
    }
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
}

tasks.jar {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_$archivesBaseName" }
    }
}

tasks.register<Copy>("collectJar") {
    dependsOn(tasks.jar)
    from(tasks.jar.flatMap { it.archiveFile })
    into(rootProject.layout.buildDirectory.dir("libs"))
}

tasks.named("build") {
    finalizedBy("collectJar")
}