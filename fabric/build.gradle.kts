import za.co.neroland.gradle.nerolandNode

// A Fabric node (:fabric:<mc>). Everything shared - Loom (remap on obfuscated lines), the jar name, common/ source,
// Maven publishing, Neroland Core, Fabric API, Sentry, unit tests, fabric.mod.json tokens, the access widener, runs,
// ecjCheck - is za.co.neroland.fabric; this file holds what NeroQuests does differently.
plugins {
    id("za.co.neroland.fabric")
}

val node = nerolandNode
val legacyEconomyApi = node.eval("<1.20.5")

// NeroEconomy - OPTIONAL. The currency reward compiles against its API only; never bundled, never required.
// On obfuscated lines Loom remaps the API jar (modCompileOnly).
node.siblingCompileOnly("neroeconomy", node.prop("neroeconomy_version")!!)

tasks.named<Test>("test") {
    // The suite runs on 26.2; below 1.20.5 only the two suites that cover the legacy payload and item code.
    enabled = node.mc == "26.2" || legacyEconomyApi
    if (legacyEconomyApi) {
        filter {
            includeTestsMatching("za.co.neroland.neroquests.network.EditorPayloadsTest")
            includeTestsMatching("za.co.neroland.neroquests.quest.reward.LegacyOwedItemTest")
        }
    }
    systemProperty("neroquests.commonResources", "${rootProject.projectDir}/common/src/main/resources")
    if (project.hasProperty("neroquestsBench")) {
        systemProperty("neroquests.bench", "true")
    }
    testLogging {
        events("failed")
        setExceptionFormat("full")
    }
}
