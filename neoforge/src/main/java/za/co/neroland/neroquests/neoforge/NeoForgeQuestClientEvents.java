package za.co.neroland.neroquests.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
//? if >=1.20.5 {
import net.neoforged.neoforge.client.event.ClientTickEvent;
//?} else {
/*import net.neoforged.neoforge.event.TickEvent;
*///?}
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

import za.co.neroland.neroquests.block.SignalRelayBlockEntity;
import za.co.neroland.neroquests.client.QuestBookKeys;
import za.co.neroland.neroquests.client.QuestBookOpener;
import za.co.neroland.neroquests.client.render.SignalRelayRenderer;
import za.co.neroland.neroquests.client.screen.QuestBookScreen;
import za.co.neroland.neroquests.client.screen.QuestUnlockCards;
import za.co.neroland.neroquests.network.QuestNetwork;
import za.co.neroland.neroquests.registry.ModBlocks;

/**
 * NeoForge client-side quest wiring. Loaded only on the physical client (gated behind
 * {@code Dist.CLIENT} in the entry point), so its client-only references never touch a dedicated
 * server.
 *
 * <p>It drops the synced mirror caches when the player leaves a world or server — so quests from one
 * session can never be shown in the next, or on a server that does not run NeroQuests — and wires
 * the quest book: the screen opener the book item calls into, plus the open-book key binding.
 */
public final class NeoForgeQuestClientEvents {

    private NeoForgeQuestClientEvents() {
    }

    /** Called once from the NeoForge entry point, on the client only. */
    public static void register(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> {
            QuestNetwork.clearClientCaches();
            SignalRelayRenderer.clear();
        });

        //? if >=26.4 {
        // 26.4 keeps block entity renderers in a client registry, filled through RegisterEvent.
        modEventBus.addListener((net.neoforged.neoforge.registries.RegisterEvent event) ->
                event.register(net.minecraft.client.core.registries.ClientRegistries.BLOCK_ENTITY_RENDERER, helper ->
                        helper.register(net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(
                                ModBlocks.SIGNAL_RELAY_ENTITY.get()),
                                (net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<
                                        SignalRelayBlockEntity, SignalRelayRenderer.State>)
                                        context -> new SignalRelayRenderer())));
        //?} else {
        /*modEventBus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) ->
                event.registerBlockEntityRenderer(ModBlocks.SIGNAL_RELAY_ENTITY.get(),
                        context -> new SignalRelayRenderer()));
        *///?}

        // Let the quest book item reach the client-only screen.
        QuestBookOpener.setOpener(QuestBookScreen::open);

        // Key bindings are a mod-bus registration. The category is NOT registered here: on 26.x
        // KeyMapping.Category.register(Identifier) is vanilla and already ran in QuestBookKeys'
        // static initialiser, and registering the same id twice throws.
        modEventBus.addListener((RegisterKeyMappingsEvent event) ->
                event.register(QuestBookKeys.OPEN_QUEST_BOOK));
        // The tick also posts "Quest Unlocked" cards to Neroland Core's shared HUD notification stack.
        //? if >=1.20.5 {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
            QuestBookKeys.tick();
            QuestUnlockCards.tick();
        });
//?} else {
/*        NeoForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                QuestBookKeys.tick();
                QuestUnlockCards.tick();
            }
        });
*///?}
    }
}
