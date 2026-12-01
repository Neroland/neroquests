import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import net.fabricmc.loom.api.LoomGradleExtensionAPI

// fabric: Fabric Loom. De-obfuscated 26.x: NO `mappings` line. Shares the common
// module's source directly (single copy -> no drift).

plugins {
    // Two Loom flavours from the same plugin jar: `fabric-loom` for de-obfuscated 26.x (no mappings, no
    // remap) and `fabric-loom-remap` for obfuscated 1.21.x (Mojang mappings + remapJar to intermediary).
    // Neither is applied here; the node picks one below from its Minecraft version.
    id("net.fabricmc.fabric-loom") apply false
    id("net.fabricmc.fabric-loom-remap") apply false
    id("eclipse")   // for eclipse.synchronizationTasks (VS Code / Buildship import hook)
    id("maven-publish")
}

val stonecutter = extensions.getByType<StonecutterBuildExtension>()
fun rootProp(name: String): String = rootProject.property(name).toString()
fun prop(name: String): String? = findProperty(name)?.toString()?.takeIf { it.isNotEmpty() }

// MC version comes from the Stonecutter node (e.g. :fabric:26.1.2), not a global property.
val mc: String = stonecutter.current.version
val legacyEconomyApi = stonecutter.eval(mc, "<1.20.5")
// NeroEconomy publishes no 1.21.3, 26.1 or 26.1.1 jars: those cells compile against the nearest API line.
val economyApiMc = if (!legacyEconomyApi && mc.startsWith("1.20.")) "1.21.1"
        else if (mc == "1.21.3") "1.21.1" else if (mc in listOf("26.1", "26.1.1")) "26.1.2" else mc
val economyApiVersion = rootProp("neroeconomy_version")
// Minecraft before 26.1 ships obfuscated, so those cells need mappings and a remapped jar.
val obfuscated = mc.startsWith("1.")
apply(plugin = if (obfuscated) "net.fabricmc.fabric-loom-remap" else "net.fabricmc.fabric-loom")
// Loom is applied above (not in the plugins block), so it has no generated accessors: reach it by type.
val loom = extensions.getByType<LoomGradleExtensionAPI>()
val fabricApi = prop("fabric_api_version_$mc")
val jeiVersion = prop("jei_version_$mc")
val emiFile = prop("emi_file_fabric_$mc")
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
// resources live in the BRANCH root (fabric/). Resolve branch-root paths via the parent.
val branchDir = project.parent!!.projectDir

// Distinct, descriptive jar name per cell (the node project is named after the MC version, so the
// default jar would be "<mc>-<version>.jar" and COLLIDE with the neoforge cell of the same version).
base { archivesName = "neroquests-fabric-$mc" }

// Publish this cell's jar as a Maven artifact so other Nero mods can declare NeroQuests a dependency:
// `za.co.neroland.neroquests:neroquests-fabric-<mc>:<version>`. Mirrors Neroland Core's publishing setup.
// `./gradlew publishToMavenLocal` installs all nine cells locally for dev. Dependency-free POM on purpose.
publishing {
    publications {
        register<MavenPublication>("mod") {
            groupId = rootProp("mod_group_id")
            artifactId = "neroquests-fabric-$mc"
            version = rootProp("mod_version")
            // 1.21.x consumers remap NeroQuests with modImplementation, so they need the intermediary jar.
            artifact(tasks.named(if (obfuscated) "remapJar" else "jar"))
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

// Pull in the shared common source + resources.
sourceSets.main.get().java.srcDir(rootProject.extra["commonJava"]!!)
sourceSets.main.get().resources.srcDir(rootProject.extra["commonResources"]!!)

// Compile shared tests on every Fabric cell. Run the full suite on 26.2 and the compatibility tests on Java 17.
sourceSets.test.get().java.srcDir(rootProject.extra["commonTest"]!!)

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    enabled = mc == "26.2" || legacyEconomyApi
    if (legacyEconomyApi) {
        filter {
            includeTestsMatching("za.co.neroland.neroquests.network.EditorPayloadsTest")
            includeTestsMatching("za.co.neroland.neroquests.quest.reward.LegacyOwedItemTest")
        }
    }
    // The bundled-content test reads the shared resources by file path (machine-independent: resolved here).
    systemProperty("neroquests.commonResources", rootProject.extra["commonResources"]!!)
    // K3: the microbenchmark (custom/PerformanceBench) runs only with -PneroquestsBench; never in CI.
    if (project.hasProperty("neroquestsBench")) {
        systemProperty("neroquests.bench", "true")
    }
    testLogging {
        events("failed")
        setExceptionFormat("full")
    }
}

dependencies {
    "minecraft"("com.mojang:minecraft:$mc")
    if (obfuscated) {
        // Obfuscated 1.21.x: Mojang's official names, remapped to intermediary on jar. Mod dependencies
        // (loader, Fabric API, Core) go through modImplementation so Loom remaps them.
        "mappings"(loom.officialMojangMappings())
        "modImplementation"("net.fabricmc:fabric-loader:${rootProp("fabric_loader_version")}")
        if (fabricApi != null) {
            "modImplementation"("net.fabricmc.fabric-api:fabric-api:$fabricApi")
        }
        "modImplementation"("za.co.neroland.nerolandcore:nerolandcore-fabric-$mc:$nerolandcoreVersion")
    } else {
        // NOTE: no `mappings` — de-obfuscated 26.x needs none (Fabric Loom 1.17+).
        implementation("net.fabricmc:fabric-loader:${rootProp("fabric_loader_version")}")
        if (fabricApi != null) {
            implementation("net.fabricmc.fabric-api:fabric-api:$fabricApi")
        }

        // Neroland Core — REQUIRED shared foundation (progression gates, config, currency/reputation,
        // data erasure, link API). Plain `implementation` (NOT `include`) — this de-obf 26.x Loom setup
        // omits `mappings`, so there is no intermediary→named remap and `modImplementation` isn't
        // available. Core ships as its own mod and loads BEFORE NeroQuests (see fabric.mod.json depends).
        implementation("za.co.neroland.nerolandcore:nerolandcore-fabric-$mc:$nerolandcoreVersion")
    }

    // NeroEconomy — OPTIONAL. Compile-time API only (budgeted quest payouts, economy objective events); never
    // bundled, never required. Only common's compat/neroeconomy bridge references it, after isModLoaded.
    if (obfuscated) {
        // 1.21.x: NeroEconomy is an intermediary-named mod jar there, so Loom must remap it.
        "modCompileOnly"("za.co.neroland.neroeconomy:neroeconomy-fabric-$economyApiMc:$economyApiVersion")
    } else {
        compileOnly("za.co.neroland.neroeconomy:neroeconomy-fabric-$economyApiMc:$economyApiVersion")
    }

    // Sentry SDK (telemetry/NeroQuestsTelemetry): compile against it + embed it as a jar-in-jar so the
    // shipped Fabric jar carries it. Counterpart to the NeoForge JarJar bundling.
    implementation("io.sentry:sentry:8.64.0")
    "include"("io.sentry:sentry:8.64.0")


    // JEI (optional recipe-viewer compat). No NeroQuests JEI plugin ships yet (there is no compat/jei
    // package); these lines only put JEI on the dev classpath — common + fabric APIs to compile against,
    // the Fabric JEI mod at dev runtime — for when one is added. JEI is a soft dependency (compile-time API only; the mod
    // is runtime-only). Same per-MC version as NeoForge (jei_version_<mc>, BlameJared maven from the root).
    if (jeiVersion != null) {
        compileOnly("mezz.jei:jei-$mc-common-api:$jeiVersion")
        compileOnly("mezz.jei:jei-$mc-fabric-api:$jeiVersion")
        runtimeOnly("mezz.jei:jei-$mc-fabric:$jeiVersion")
    }

    // EMI (optional recipe-viewer compat). EMI ships one jar per loader with its API inside, so compile
    // against the whole jar; it is never published as a dependency. The dev client loads it only with
    // -PwithEmi, so default runs keep the plain JEI setup.
    if (emiFile != null) {
        compileOnly("curse.maven:emi-unofficial-port-unstable-1544558:$emiFile")
        if (project.hasProperty("withEmi")) {
            runtimeOnly("curse.maven:emi-unofficial-port-unstable-1544558:$emiFile")
        }
    }
}

// Expand fabric.mod.json from src/main/templates into a generated resources dir.
// The template is NOT under src/main/resources, so the IDE never copies a RAW
// (token-laden) fabric.mod.json into bin/main. eclipse.synchronizationTasks runs
// this on VS Code/Buildship import, so bin/main gets the EXPANDED manifest and
// Run & Debug works — while values stay dynamic (sourced from gradle.properties).
val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val props = mapOf(
        "mod_id" to rootProp("mod_id"),
        "mod_version" to rootProp("mod_version"),
        "mod_name" to rootProp("mod_name"),
        "mod_authors" to rootProp("mod_authors"),
        "mod_license" to rootProp("mod_license"),
        "fabric_loader_version" to rootProp("fabric_loader_version"),
        // Pinned to this cell: >=26.2 <26.3 on the 26.2 cell, >=1.21.7 <1.21.9 on the 1.21.8 cell, and so on.
        "neroeconomy_minimum" to economyApiVersion,
        "java_version" to project.extra["javaRelease"],
        "minecraft_version_range" to ">=$mcFloor <$mcCeiling",
        // Floor the required Core version at what we compile against so the loader refuses to
        // run NeroQuests against a Core too old to have the APIs it references.
        "nerolandcore_version" to nerolandcoreVersion,
    )
    inputs.properties(props)
    expand(props)
    from("$branchDir/src/main/templates")
    into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}
sourceSets.main.get().resources.srcDir(generateModMetadata)
eclipse.synchronizationTasks(generateModMetadata)

// The access widener's namespace differs by era: 26.x is `official` (de-obfuscated), 1.21.x is `named`
// (Mojang mappings, remapped in remapJar). The 1.21.x file is swapped into the jar under the same name.
val awFile = if (obfuscated) file("$branchDir/src/main/accesswidener/legacy.accesswidener")
        else file("$branchDir/src/main/resources/neroquests.accesswidener")
if (obfuscated) {
    tasks.named<ProcessResources>("processResources") {
        exclude("neroquests.accesswidener")
        from(awFile) { rename { "neroquests.accesswidener" } }
    }
}

loom.apply {
    accessWidenerPath.set(awFile)

    runs {
        maybeCreate("client").apply {
            client()
            // Do NOT let Loom write Eclipse *.launch files — they embed absolute machine
            // paths. The committed .vscode/launch.json (relative ${workspaceFolder}) is the
            // single source of truth for run/debug.
            ideConfigGenerated(false)
            runDir("runs/client")
        }
        maybeCreate("server").apply {
            server()
            ideConfigGenerated(false)
            runDir("runs/server")
        }
    }
}

// Loom creates each run's `runDir` lazily on first launch, but VS Code opens the
// debug terminal in that cwd BEFORE the program starts — so a never-yet-run config
// fails with "Starting directory (cwd) ... does not exist". Pre-create the dirs so
// the cwd always exists. Wired into (a) the Fabric preLaunchTask `configureLaunch`
// (runs before each launch) and (b) eclipse.synchronizationTasks (fresh IDE import).
val createFabricRunDirs = tasks.register("createFabricRunDirs") {
    description = "Pre-create Loom run directories so the IDE debug-terminal cwd exists before first launch."
    doLast {
        file("runs/client").mkdirs()
        file("runs/server").mkdirs()
    }
}
eclipse.synchronizationTasks(createFabricRunDirs)
tasks.matching { it.name == "configureLaunch" }.configureEach { dependsOn(createFabricRunDirs) }

// ecjCheck: run the Eclipse compiler over common + fabric main sources, with the same prefs as VS Code.
val ecj by configurations.creating
dependencies {
    // Pinned (was '+'): an analyzer upgrade must be a reviewed change, not a surprise on the next build.
    ecj("org.eclipse.jdt:ecj:3.46.100")
}
tasks.register<JavaExec>("ecjCheck") {
    group = "verification"
    description = "Run the Eclipse (IDE) analyzer over common + fabric main sources and report its diagnostics."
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
