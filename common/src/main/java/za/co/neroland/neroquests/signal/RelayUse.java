package za.co.neroland.neroquests.signal;

import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.compat.PlayerMessages;
import za.co.neroland.neroquests.quest.QuestDefinitions;
import za.co.neroland.neroquests.quest.engine.QuestEngine;
import za.co.neroland.neroquests.quest.engine.QuestEngine.OpenObjective;
import za.co.neroland.neroquests.quest.objective.SupplyRelayObjective;
import za.co.neroland.neroquests.quest.objective.UseRelayObjective;
import za.co.neroland.neroquests.quest.objective.UseRelayObjective.Action;

/**
 * What using a Signal Relay does, on the server: bring what a quest asks for, send with a key in hand, or else listen.
 * Nothing about who used it is kept or logged.
 */
public final class RelayUse {

    /** What a relay sends with: held, not used up. */
    public static final TagKey<Item> SIGNAL_KEYS = TagKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(NeroQuestsCommon.MOD_ID, "signal_keys"));

    private static final String KEY = "message.neroquests.relay.";

    private RelayUse() {
    }

    public static void use(ServerLevel level, BlockPos pos, ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        if (!held.isEmpty() && (supply(level, pos, player, held) || send(level, pos, player, held))) {
            return;
        }
        listen(level, pos, player);
    }

    /** A relay that is only for show says what a real one does. */
    public static void exhibit(ServerPlayer player) {
        PlayerMessages.overlay(player, Component.translatable(KEY + "exhibit"));
    }

    private static boolean supply(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack held) {
        List<OpenObjective> wanted = QuestEngine.openObjectives(player,
                spec -> spec instanceof SupplyRelayObjective supply && supply.selector().matches(held));
        if (wanted.isEmpty()) {
            return false;
        }
        OpenObjective open = wanted.get(0);
        int amount = Math.min(held.getCount(), open.remaining());
        Component name = held.getHoverName();
        if (!player.getAbilities().instabuild) {
            held.shrink(amount);
        }
        level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8F, 1.2F);
        QuestEngine.evaluate(player, QuestEngine.creditOne(open, amount));
        int left = open.remaining() - amount;
        PlayerMessages.overlay(player, left > 0
                ? Component.translatable(KEY + "supplied", Integer.valueOf(amount), name, Integer.valueOf(left))
                : Component.translatable(KEY + "supplied_last", Integer.valueOf(amount), name));
        return true;
    }

    private static boolean send(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack held) {
        if (!held.is(SIGNAL_KEYS)) {
            return false;
        }
        List<OpenObjective> open = open(player, Action.SEND);
        if (open.isEmpty()) {
            if (SignalState.get(level.getServer()).stage() >= SignalState.ANSWERED) {
                return false;
            }
            PlayerMessages.overlay(player, Component.translatable(KEY + "not_ready"));
            return true;
        }
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 2F, 1F);
        open.forEach(objective -> QuestEngine.evaluate(player, QuestEngine.creditOne(objective, 1)));
        return true;
    }

    private static void listen(ServerLevel level, BlockPos pos, ServerPlayer player) {
        open(player, Action.LISTEN).forEach(objective ->
                QuestEngine.evaluate(player, QuestEngine.creditOne(objective, 1)));
        SignalState signal = SignalState.get(level.getServer());
        Set<Identifier> offered = Voices.offered(QuestDefinitions.questsForServer(level.getServer()).values());
        long heard = offered.stream().filter(signal.voices()::contains).count();
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1F, 0.8F);
        PlayerMessages.overlay(player, Component.translatable(
                KEY + (signal.stage() >= SignalState.ANSWERED ? "answered" : "listening"),
                Long.valueOf(heard), Integer.valueOf(offered.size())));
    }

    private static List<OpenObjective> open(ServerPlayer player, Action action) {
        return QuestEngine.openObjectives(player,
                spec -> spec instanceof UseRelayObjective use && use.action() == action);
    }
}
