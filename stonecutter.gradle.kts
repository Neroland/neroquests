// Stonecutter controller: the root project's build script (Stonecutter repoints rootProject.buildFileName here).
// The shared node configuration (Java release per line, repositories, common/ processing and renames, resource
// overlays, legacy datapack rewrites, Eclipse projects, syncModels/genAssets) is za.co.neroland.controller; this
// file holds what NeroQuests does differently.
plugins {
    id("za.co.neroland.controller")
}

// The version checked out in the IDE / used by a plain `build`. Switch with the generated
// `stonecutterSwitchTo<v>` tasks (or the IDE button). A string LITERAL: Stonecutter rewrites it in place on switch.
stonecutter active "26.4.1"

neroland {
    dependsOnCore = true
    // NeroEconomy (optional, compileOnly): mavenLocal() or its GitHub Packages repository. Cells NeroEconomy has
    // no build for compile against a neighbouring line (neroeconomy_mc_* in gradle.properties).
    sibling("neroeconomy")
    // The unit tests run on the Fabric nodes (see fabric/build.gradle.kts).
    testLoaders = setOf("fabric")
    // NeoForge mods.toml uses `mandatory` below 1.20.5.
    legacyDependencyBelow = "1.20.5"
    forgeJarJarMetadataSplit = false
    fabricLegacyAccessWidener = { "legacy.accesswidener" }
    legacyItemModels = false
    legacyLootMatchTool = false
    // NeroEconomy is optional; the manifests only refuse a NeroEconomy older than the API this jar compiles against.
    val neroeconomyVersion = property("neroeconomy_version").toString()
    metadataTokens["neroeconomy_version_range"] = "[$neroeconomyVersion,)"
    metadataTokens["neroeconomy_minimum"] = neroeconomyVersion

    // Mechanical renames for older lines, applied after Neroland Core's baseline.
    rename("1.20.5", """\.getOrThrow\(\)""", ".result().orElseThrow()")
    rename("1.21", """\bResourceLocation::parse\b""", "ResourceLocation::new")
    rename("1.21", """\bResourceLocation\.parse\(""", "new ResourceLocation(")
    rename("1.20.5", """(Type<(\w+)> TYPE = payloadType\("[^"]+")\);""", "\$1, \$2.class);")
    // --- NeroQuests additions (pure renames) ---
    // 26.1 renamed the GuiGraphics item / decoration / centred-text / outline drawers and the widget hooks.
    rename("26.1", """\b(g|graphics|guiGraphics)\.item\(""", "\$1.renderItem(")
    rename("26.1", """\b(g|graphics|guiGraphics)\.itemDecorations\(""", "\$1.renderItemDecorations(")
    rename("26.1", """\b(g|graphics|guiGraphics)\.centeredText\(""", "\$1.drawCenteredString(")
    rename("26.1", """\bextractRenderState\((?=\s*(?:GuiGraphics(?:Extractor)?\b|(?:g|graphics|guiGraphics)\s*[,)]))""", "render(")
    // 26.1 renamed ItemStack.getItemHolder() -> typeHolder().
    rename("26.1", """\.typeHolder\(\)""", ".getItemHolder()")
    // Fabric API 26.1 renamed the key-binding module (keybinding.v1 KeyBindingHelper -> keymapping.v1 KeyMappingHelper).
    rename("26.1", """net\.fabricmc\.fabric\.api\.client\.keymapping\.v1\.KeyMappingHelper""", "net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper")
    rename("26.1", """\bKeyMappingHelper\.registerKeyMapping\(""", "KeyBindingHelper.registerKeyBinding(")
    // 1.21.11 renamed ResourceLocationArgument -> IdentifierArgument (with ResourceLocation -> Identifier).
    rename("1.21.11", """\bIdentifierArgument\b""", "ResourceLocationArgument")
    // 1.21.9 added Minecraft.setScreenAndShow(..); before it setScreen(..) did the same.
    rename("1.21.9", """\.setScreenAndShow\(""", ".setScreen(")
    // 1.21.2 renamed the registry tag / lookup accessors (same arguments, same results).
    // The Signal Relay: block properties, block hooks and its renderer.
    rename("1.21.2", """\.setId\(key\)""", "")
    rename("1.21.2", """\.useBlockDescriptionPrefix\(\)""", "")
    rename("1.20.5", """\bprotected (RenderShape getRenderShape|VoxelShape getShape)\(""", "public \$1(")
    rename("26.3", """\.rotateDegrees\(Axis\.(\w+), (.+)\);""", ".mulPose(Axis.\$1.rotationDegrees(\$2));")
    rename("1.21.2", """\.get\(TagKey\.create\(""", ".getTag(TagKey.create(")
    rename("1.21.2", """\.listTagIds\(\)""", ".getTagNames()")
    rename("1.21.2", """registryAccess\(\)\.lookupOrThrow\(""", "registryAccess().registryOrThrow(")
}
