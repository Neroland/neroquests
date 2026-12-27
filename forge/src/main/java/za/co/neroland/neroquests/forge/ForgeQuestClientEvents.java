package za.co.neroland.neroquests.forge;

import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
//? if <1.21.6 {
/*import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
*///?} else {
import net.minecraftforge.eventbus.api.bus.BusGroup;
//?}

import za.co.neroland.neroquests.block.SignalRelayBlockEntity;
import za.co.neroland.neroquests.client.QuestBookKeys;
import za.co.neroland.neroquests.client.QuestBookOpener;
import za.co.neroland.neroquests.client.render.SignalRelayRenderer;
import za.co.neroland.neroquests.client.screen.QuestBookScreen;
import za.co.neroland.neroquests.client.screen.QuestUnlockCards;
import za.co.neroland.neroquests.network.QuestNetwork;
import za.co.neroland.neroquests.registry.ModBlocks;

/**
 * Forge client-side quest wiring. Loaded only on the physical client (gated behind
 * {@code Dist.CLIENT} in the entry point), so its client-only references never touch a dedicated
 * server. Forge 26.x has no single global event bus — each event class owns a static {@code BUS} —
 * so listeners are attached to the event types directly.
 *
 * <p>It drops the synced mirror caches when the player leaves a world or server, and wires the quest
 * book: the screen opener the book item calls into, plus the open-book key binding.
 */
public final class ForgeQuestClientEvents {

    private ForgeQuestClientEvents() {
    }

    /** Called once from the Forge entry point, on the client only. */
    //? if >=1.21.9 {
    public static void register(BusGroup modBusGroup) {
        ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(event -> clear());
    //?} else if >=1.21.6 {
    /*public static void register(BusGroup modBusGroup) {
        ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(event -> clear());
    *///?} else {
    /*public static void register(IEventBus modEventBus) {
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> clear());
    *///?}

        // The Signal Relay's hologram. Forge 26.4 fires no register event for the client registries.
        //? if >=26.4 {
        net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent.getBus(modBusGroup)
                .addListener(event -> event.enqueueWork(ForgeQuestClientEvents::registerRenderer));
        //?} else if >=1.21.9 {
        /*net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers.BUS
                .addListener(ForgeQuestClientEvents::registerRenderer);
        *///?} else if >=1.21.6 {
        /*net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers.getBus(modBusGroup)
                .addListener(ForgeQuestClientEvents::registerRenderer);
        *///?} else {
        /*modEventBus.addListener(ForgeQuestClientEvents::registerRenderer);
        *///?}

        // Let the quest book item reach the client-only screen.
        QuestBookOpener.setOpener(QuestBookScreen::open);

        // The tick also posts "Quest Unlocked" cards to Neroland Core's shared HUD notification stack.
        // The category is NOT registered here: KeyMapping.Category.register(Identifier) is vanilla
        // and already ran in QuestBookKeys' static initialiser (registering an id twice throws).
        //? if >=1.21.9 {
        RegisterKeyMappingsEvent.BUS.addListener(event -> {
            event.register(QuestBookKeys.OPEN_QUEST_BOOK);
        });
        TickEvent.ClientTickEvent.Post.BUS.addListener(event -> {
            QuestBookKeys.tick();
            QuestUnlockCards.tick();
        });
        //?} else if >=1.21.6 {
        /*// Forge 1.21.6 - 1.21.8: key mappings are a mod-bus event, reached through the mod's bus group.
        RegisterKeyMappingsEvent.getBus(modBusGroup).addListener(event -> event.register(QuestBookKeys.OPEN_QUEST_BOOK));
        TickEvent.ClientTickEvent.Post.BUS.addListener(event -> {
            QuestBookKeys.tick();
            QuestUnlockCards.tick();
        });
        *///?} else if >=1.20.5 {
        /*modEventBus.addListener((RegisterKeyMappingsEvent event) -> event.register(QuestBookKeys.OPEN_QUEST_BOOK));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent.Post event) -> {
            QuestBookKeys.tick();
            QuestUnlockCards.tick();
        });
        *///?} else {
        /*modEventBus.addListener((RegisterKeyMappingsEvent event) -> event.register(QuestBookKeys.OPEN_QUEST_BOOK));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                QuestBookKeys.tick();
                QuestUnlockCards.tick();
            }
        });
        *///?}
    }

    private static void clear() {
        QuestNetwork.clearClientCaches();
        SignalRelayRenderer.clear();
    }

    //? if >=26.4 {
    // Forge 26.4 freezes the client registries before mods load, so this one is opened just long enough to add ours.
    private static void registerRenderer() {
        var registry = (net.minecraft.core.MappedRegistry<
                net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<?, ?>>)
                net.minecraft.client.core.registries.BuiltInClientRegistries.BLOCK_ENTITY_RENDERER;
        synchronized (registry) {
            registry.unfreeze();
            try {
                net.minecraft.core.Registry.register(registry,
                        net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(
                                ModBlocks.SIGNAL_RELAY_ENTITY.get()),
                        (net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<
                                SignalRelayBlockEntity, SignalRelayRenderer.State>)
                                context -> new SignalRelayRenderer());
            } finally {
                registry.freeze();
            }
        }
    }
    //?} else {
    /*private static void registerRenderer(
            net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlocks.SIGNAL_RELAY_ENTITY.get(), context -> new SignalRelayRenderer());
    }
    *///?}
}
