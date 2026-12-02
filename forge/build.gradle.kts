import za.co.neroland.gradle.nerolandNode

// A MinecraftForge node (:forge:<mc>). Everything shared - ForgeGradle, JarJar, the legacy renamer and mixin refmap,
// common/ source, Maven publishing, Neroland Core, Sentry, mods.toml tokens, runs, ecjCheck - is
// za.co.neroland.forge; this file holds what NeroQuests does differently.
plugins {
    id("za.co.neroland.forge")
}

val node = nerolandNode

// NeroEconomy - OPTIONAL. The currency reward compiles against its API only; never bundled, never required.
node.siblingCompileOnly("neroeconomy", node.prop("neroeconomy_version")!!)
