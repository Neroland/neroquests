package za.co.neroland.neroquests.network;

import java.util.List;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.platform.Services;
import za.co.neroland.neroquests.quest.QuestScope;
import za.co.neroland.neroquests.quest.engine.QuestCompletion;

/**
 * Server &rarr; client: the recording of this quest was decoded. The text is already in the synced definitions, so only
 * the quest's id travels: to the player who finished it, or to everyone online for a {@code server} scope quest, without
 * a word about who did it.
 */
public record RecordingPayload(Identifier quest) implements CustomPacketPayload {

    //? if >=1.20.5 {
    public static final Type<RecordingPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(NeroQuestsCommon.MOD_ID, "recording"));
    //?} else {
    /*public static final Type<RecordingPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(NeroQuestsCommon.MOD_ID, "recording"), RecordingPayload.class);
    *///?}

    public static final StreamCodec<RegistryFriendlyByteBuf, RecordingPayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> buf.writeUtf(payload.quest.toString()),
                    buf -> new RecordingPayload(Identifier.parse(buf.readUtf())));

    /** Completion listener: sends the card for a quest that carries a recording. */
    public static void onCompletion(QuestCompletion completion) {
        if (completion.quest().story().transmission().isEmpty()) {
            return;
        }
        List<ServerPlayer> listeners;
        if (completion.quest().scope() == QuestScope.SERVER) {
            listeners = List.copyOf(completion.server().getPlayerList().getPlayers());
        } else {
            ServerPlayer player = completion.player() == null ? null
                    : completion.server().getPlayerList().getPlayer(completion.player());
            listeners = player == null ? List.of() : List.of(player);
        }
        RecordingPayload payload = new RecordingPayload(completion.quest().id());
        listeners.forEach(player -> Services.NETWORK.sendToPlayer(player, payload));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
