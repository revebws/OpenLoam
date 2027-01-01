plugins {
    java
    id("gg.essential.loom") version "0.10.0.5"
    id("com.github.johnrengelman.shadow") version "7.1.2"
}

group = "wtf.loam"
base.archivesName.set("loam")

java.toolchain.languageVersion.set(JavaLanguageVersion.of(8))

repositories {
    mavenCentral()
    maven("https://repo.hypixel.net/repository/Hypixel/")
}

/** Compile-only signatures of Lunar Client classes (never shipped). */
val lunarStubs: SourceSet by sourceSets.creating

// Forge finds mcmod.info in the development client only if it is next to the classes
sourceSets.main { output.setResourcesDir(java.classesDirectory) }

/** Libraries bundled (and relocated) in the final jar. */
val bundled: Configuration by configurations.creating
configurations.implementation.get().extendsFrom(bundled)

/**
 * ASM is only added to the final jar, where it is relocated. The development client has a single, unrelocated ASM:
 * the version 5 of Forge, which would crash next to this one. So the code must compile against ASM 5.
 */
val bundledAsm: Configuration by configurations.creating

/** SRG to MCP names, for the hooks in the development client (see SrgNames). */
val mcpTables: Configuration by configurations.creating
val mcpTablesDir = layout.buildDirectory.dir("mcp")

loom {
    forge {
        pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter())
    }
    launchConfigs.named("client") {
        arg("--tweakClass", "net.minecraftforge.fml.common.launcher.FMLTweaker")
        property("fml.coreMods.load", "wtf.loam.mod.forge.LoamLoadingPlugin")
        property("loam.dev.mcp", mcpTablesDir.get().asFile.path)
        // ./gradlew runClient -PtestHome=<dir>: start without touching the real ~/.loam
        findProperty("testHome")?.let { property("user.home", it.toString()) }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings("de.oceanlabs.mcp:mcp_stable:22-1.8.9")
    forge("net.minecraftforge:forge:1.8.9-11.15.1.2318-1.8.9")

    compileOnly(lunarStubs.output)

    bundled("org.jetbrains.kotlin:kotlin-stdlib:2.2.21")
    bundled("org.jetbrains.kotlinx:kotlinx-serialization-json-jvm:1.9.0")
    bundled("org.antlr:antlr4-runtime:4.13.2")
    bundled("net.hypixel:mod-api:1.0.1")
    bundledAsm("org.ow2.asm:asm-tree:9.8")
    bundledAsm("org.ow2.asm:asm-analysis:9.8")
    bundledAsm("org.ow2.asm:asm-util:9.8")

    mcpTables("de.oceanlabs.mcp:mcp_stable:22-1.8.9@zip")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-parameters", "-Xlint:none", "-nowarn"))
}

tasks.processResources {
    val values = mapOf("version" to project.version.toString(), "debug" to "false")
    inputs.properties(values)
    filesMatching(listOf("mcmod.info", "assets/loam/build-info.properties")) { expand(values) }
}

val extractMcpTables by tasks.registering(Copy::class) {
    from({ mcpTables.map { zipTree(it) } }) { include("methods.csv", "fields.csv") }
    into(mcpTablesDir)
}

tasks.matching { it.name == "runClient" }.configureEach { dependsOn(extractMcpTables) }

tasks.jar {
    archiveClassifier.set("dev")
    manifest.attributes(
        "FMLCorePlugin" to "wtf.loam.mod.forge.LoamLoadingPlugin",
        "FMLCorePluginContainsFMLMod" to "true",
    )
}

tasks.shadowJar {
    archiveClassifier.set("all-dev")
    configurations = listOf(bundled, bundledAsm)
    // Forge 1.8.9 scans every class with ASM 5: Java 9+ classes would crash it
    exclude("META-INF/versions/**", "**/module-info.class", "META-INF/maven/**", "META-INF/*.kotlin_module")
    exclude("org/intellij/**", "org/jetbrains/annotations/**")
    listOf("kotlin", "kotlinx", "org.antlr", "org.objectweb.asm", "net.hypixel").forEach {
        relocate(it, "wtf.loam.libs.$it")
    }
    mergeServiceFiles()
}

/** The jar for players: build/libs/loam-<version>.jar */
tasks.named<net.fabricmc.loom.task.RemapJarTask>("remapJar") {
    archiveClassifier.set("")
    dependsOn(tasks.shadowJar)
    input.set(tasks.shadowJar.flatMap { it.archiveFile })
}

tasks.assemble { dependsOn(tasks.named("remapJar")) }

tasks.register("printClasspath") {
    val cp = configurations.compileClasspath
    doLast { println("CP=" + cp.get().asPath) }
}

// Minecraft 1.8.9 only starts on Java 8, whatever JDK runs Gradle
tasks.withType<JavaExec>().configureEach {
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(8)) })
}
