import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import net.minecraftforge.gradle.ForgeGradleExtension
import net.minecraftforge.gradle.MinecraftExtensionForProject
import net.minecraftforge.gradle.SlimeLauncherOptions
import net.minecraftforge.jarjar.gradle.JarJarExtension
import net.minecraftforge.renamer.gradle.RenamerExtension

// forge: full MinecraftForge userdev via ForgeGradle 7. Shares the common module's
// source directly (single copy -> no drift).

plugins {
    id("net.minecraftforge.gradle")
    id("net.minecraftforge.jarjar")
    id("net.minecraftforge.renamer") apply false
    id("eclipse")
    id("maven-publish")
}

val stonecutter = extensions.getByType<StonecutterBuildExtension>()
val minecraft = extensions.getByType<MinecraftExtensionForProject>()
val fg = extensions.getByType<ForgeGradleExtension>()
fun rootProp(name: String): String = rootProject.property(name).toString()
fun prop(name: String): String? = findProperty(name)?.toString()?.takeIf { it.isNotEmpty() }

// MC version comes from the Stonecutter node (e.g. :forge:26.1.2), not a global property.
val mc: String = stonecutter.current.version
val legacyForge = stonecutter.eval(mc, "<1.20.5")
if (legacyForge) {
    apply(plugin = "net.minecraftforge.renamer")
}

val legacyEconomyApi = stonecutter.eval(mc, "<1.20.5")
// NeroEconomy publishes no 1.21.3, 26.1 or 26.1.1 jars: those cells compile against the nearest API line.
val economyApiMc = if (!legacyEconomyApi && mc.startsWith("1.20.")) "1.21.1"
        else if (mc == "1.21.3") "1.21.1" else if (mc in listOf("26.1", "26.1.1")) "26.1.2" else mc
val economyApiVersion = rootProp("neroeconomy_version")
val forgeVersion = prop("forge_version_$mc")
        ?: throw GradleException("Missing forge_version_$mc in gradle.properties")
val jeiVersion = prop("jei_version_$mc")
val emiFile = prop("emi_file_neoforge_$mc")
val nerolandcoreVersion = prop("nerolandcore_version")

// Upper bound for this cell's Minecraft range: the next minor release (26.1.2 -> 26.2, 26.2 -> 26.3).
// A cell is compiled against exactly one Minecraft version, so its manifest must not claim later ones.
fun nextMinecraft(version: String): String {
    val parts = version.split('.').filter { it.isNotEmpty() }
    return "${parts[0]}.${parts[1].toInt() + 1}"
}
// 1.21.x cells are bounded to their API line instead (gradle.properties mc_floor_<v> / mc_ceiling_<v>):
// 1.21.8 also accepts 1.21.7, 1.21.10 also accepts 1.21.9.
val mcCeiling = prop("mc_ceiling_$mc") ?: nextMinecraft(mc)
val mcFloor = prop("mc_floor_$mc") ?: mc

// This node's projectDir is <loader>/versions/<v>; the authoritative loader source +
// templates live in the BRANCH root (forge/). Resolve branch-root paths via the parent.
val branchDir = project.parent!!.projectDir
val forgeBuild = forgeVersion.split("-", limit = 2)[1]
val forgeMajor = forgeBuild.split('.')[0]

// Distinct, descriptive jar name per cell.
base { archivesName = "neroquests-forge-$mc" }

// Publish this cell's jar as a Maven artifact so other Nero mods can declare NeroQuests a dependency:
// `za.co.neroland.neroquests:neroquests-forge-<mc>:<version>`. Mirrors Neroland Core's publishing setup.
// `./gradlew publishToMavenLocal` installs all nine cells locally for dev. Dependency-free POM on purpose.
publishing {
    publications {
        register<MavenPublication>("mod") {
            groupId = rootProp("mod_group_id")
            artifactId = "neroquests-forge-$mc"
            version = rootProp("mod_version")
            artifact(tasks.named("jar"))
        }
    }
    // Remote target so a fresh CI runner / clone (empty ~/.m2) can resolve NeroQuests — GitHub Packages
    // Maven for the NeroQuests repo. `publishToMavenLocal` still works for local dev; `publish` (or
    // publishModPublicationToGitHubPackagesRepository) pushes here. Auth: gradle props gpr.user/gpr.key,
    // else env GITHUB_ACTOR/GITHUB_TOKEN (both present in GitHub Actions). Lazy getOrNull() means a
    // build that doesn't touch this repo (e.g. a contributor with no token) won't fail at configuration.
    // Privacy (POPIA/GDPR): publishes only build artifacts + version strings, no personal data.
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/Neroland/neroquests")
            credentials {
                username = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
                password = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN")).orNull
            }
        }
    }
}

// Enable Forge's Jar-in-Jar task for embedded Sentry, mirroring Fabric include and NeoForge JarJar.
extensions.getByType<JarJarExtension>().register()

// Pull in the shared common source + resources.
sourceSets.main.get().java.srcDir(rootProject.extra["commonJava"]!!)
sourceSets.main.get().resources.srcDir(rootProject.extra["commonResources"]!!)

// Forge 26's ModLauncher builds a JPMS layer from the dev runtime classpath. If classes and
// processed resources are separate entries, the mod's classes can be seen as module "main" while
// mods.toml names the resources entry "neroquests", producing split-package startup failures.
sourceSets.main.get().output.setResourcesDir(sourceSets.main.get().java.classesDirectory.get().asFile)

@Suppress("UNCHECKED_CAST")
val forgeRuns = minecraft.runs as NamedDomainObjectContainer<SlimeLauncherOptions>
forgeRuns.configureEach {
    workingDir.set(layout.projectDirectory.dir("runs/client"))
    systemProperty("eventbus.api.strictRuntimeChecks", "true")
    systemProperty("forge.enabledGameTestNamespaces", rootProp("mod_id"))

    if (project.hasProperty("neroquestsDebug")) {
        jvmArgs("-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=*:5005")
    }
}
forgeRuns.register("client")
forgeRuns.register("server") {
    workingDir.set(layout.projectDirectory.dir("runs/server"))
    args("--nogui")
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
    maven { name = "BlameJared"; url = uri("https://maven.blamejared.com/") }
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:$forgeVersion"))
    if (legacyForge) {
        annotationProcessor("org.spongepowered:mixin:0.8.7:processor")
    }
    // EventBus 7's compile-time validator; Forge before 1.21.6 ships EventBus 6, which it cannot validate.
    if (stonecutter.eval(mc, ">=1.21.6")) {
        annotationProcessor("net.minecraftforge:eventbus-validator:7.0.6")
    }

    // Neroland Core — REQUIRED shared foundation (progression gates, config, currency/reputation,
    // data erasure, link API). Compile + dev-runtime classpath; NOT jar-in-jar — Core ships as its
    // own mod and loads BEFORE NeroQuests (see the mods.toml dependency).
    implementation("za.co.neroland.nerolandcore:nerolandcore-forge-$mc:$nerolandcoreVersion")

    // NeroEconomy — OPTIONAL. Compile-time API only (budgeted quest payouts, economy objective events); never
    // bundled, never required. Only common's compat/neroeconomy bridge references it, after isModLoaded.
    compileOnly("za.co.neroland.neroeconomy:neroeconomy-forge-$economyApiMc:$economyApiVersion")

    implementation("io.sentry:sentry:8.64.0")
    "jarJar"("io.sentry:sentry:8.45.0")


    // JEI common API only; Forge 26.x loader artifacts are not yet published on the pinned JEI lines.
    if (jeiVersion != null) {
        compileOnly("mezz.jei:jei-$mc-common-api:$jeiVersion")
    }

    // EMI: compile-only, so any shared compat/emi plugin compiles in the Forge cells. The port publishes no
    // Forge build, so this borrows the NeoForge jar for its loader-agnostic dev.emi.emi.api classes; nothing
    // EMI-related is loaded on Forge.
    if (emiFile != null) {
        compileOnly("curse.maven:emi-unofficial-port-unstable-1544558:$emiFile")
    }
}

if (legacyForge) {
    val renamer = extensions.getByType<RenamerExtension>()
    renamer.mappings.from(minecraft.dependency.toSrgFile)
    renamer.enableMixinRefmaps {
        config("neroquests-common.mixins.json")
        refMap.set("neroquests.refmap.json")
    }
    tasks.named<Jar>("jar") {
        manifest.attributes(mapOf("MixinConfigs" to "neroquests-common.mixins.json"))
    }
    val bundled = tasks.named<Jar>("jarJar") {
        archiveClassifier.set("dev-all")
    }
    renamer.classes("renameReleaseJar", bundled) {
        mappings(renamer.mixin.generatedMappings)
        archiveClassifier.set("all")
    }
    tasks.named("assemble") { dependsOn("renameReleaseJar") }
}

// Expand mods.toml from src/main/templates into generated resources.
val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val props = mapOf(
        "mod_id" to rootProp("mod_id"),
        "mod_version" to rootProp("mod_version"),
        "mod_name" to rootProp("mod_name"),
        "mod_authors" to rootProp("mod_authors"),
        "mod_license" to rootProp("mod_license"),
        "forge_loader_version_range" to "[$forgeMajor,)",
        // Pinned to this cell: [26.2,26.3) on the 26.2 cell, and so on.
        "minecraft_version_range" to "[$mcFloor,$mcCeiling)",
        // Floor the required Core version at what we compile against so Forge refuses to
        // load NeroQuests against a Core too old to have the APIs it references.
        "nerolandcore_version_range" to "[$nerolandcoreVersion,2.0)",
        "neroeconomy_version_range" to "[$economyApiVersion,)",
    )
    inputs.properties(props)
    expand(props)
    from("$branchDir/src/main/templates")
    into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}
sourceSets.main.get().resources.srcDir(generateModMetadata)

// Pre-create run directories so VS Code debug-terminal cwd exists before first launch.
val createForgeRunDirs = tasks.register("createForgeRunDirs") {
    description = "Pre-create Forge run directories so the IDE debug-terminal cwd exists before first launch."
    doLast {
        file("runs/client").mkdirs()
        file("runs/server").mkdirs()
    }
}
tasks.matching { it.name == "configureLaunch" }.configureEach { dependsOn(createForgeRunDirs) }

// ecjCheck: run the Eclipse compiler over common + forge main sources, with the same prefs as VS Code.
val ecj by configurations.creating
dependencies {
    // Pinned (was '+'): an analyzer upgrade must be a reviewed change, not a surprise on the next build.
    ecj("org.eclipse.jdt:ecj:3.46.100")
}
tasks.register<JavaExec>("ecjCheck") {
    group = "verification"
    description = "Run the Eclipse (IDE) analyzer over common + forge main sources and report its diagnostics."
    notCompatibleWithConfigurationCache("assembles the analysis classpath at execution time")
    dependsOn(tasks.named("compileJava"))
    classpath = ecj
    mainClass = "org.eclipse.jdt.internal.compiler.batch.Main"
    val exec = this
    doFirst {
        val main = sourceSets.main.get()
        val analysisCp = (main.compileClasspath.files + main.output.files)
                .filter { it.exists() }
                .joinToString(File.pathSeparator)
        val srcDirs = main.java.srcDirs.filter { it.exists() }.map { it.absolutePath }
        exec.args = listOf(
                "--release", "${project.extra["javaRelease"]}",
                "-proc:none",
                "-d", "none",
                "-properties", rootProject.file("tools/ecj.prefs").absolutePath,
                // No '-warn:' override — tools/ecj.prefs is the single source of truth for severities.
                // A CLI -warn:+token forces a category ON regardless of the prefs `ignore`, so the
                // framework-interop nullness categories would re-appear. nullanalysis=enabled in the
                // prefs already turns annotation-based analysis on for the genuine categories.
                "-annotationpath", "CLASSPATH",
                "-classpath", analysisCp,
        ) + srcDirs
    }
}
