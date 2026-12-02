import za.co.neroland.gradle.nerolandNode

// A NeoForge node (:neoforge:<mc>). Everything shared - ModDevGradle, the jar name, common/ source, Maven publishing,
// Neroland Core, Sentry JarJar, neoforge.mods.toml tokens, runs, ecjCheck - is za.co.neroland.neoforge; this file
// holds what NeroQuests does differently.
//
// 26.2 note: until NeoForge 26.2 is on the public Maven, self-build the 26.2.x branch
// (`./gradlew :neoforge:publishToMavenLocal`) and set neo_version_26.2 to the version it prints.
plugins {
    id("za.co.neroland.neoforge")
}

val node = nerolandNode

// NeroEconomy - OPTIONAL. The currency reward compiles against its API only; never bundled, never required.
node.siblingCompileOnly("neroeconomy", node.prop("neroeconomy_version")!!)
