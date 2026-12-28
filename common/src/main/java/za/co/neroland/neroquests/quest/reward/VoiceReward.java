package za.co.neroland.neroquests.quest.reward;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;

import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.quest.QuestScope;
import za.co.neroland.neroquests.quest.RewardSpec;
import za.co.neroland.neroquests.signal.SignalState;

/**
 * Reward {@code neroquests:voice}: the world's Signal Relays hear one more voice.
 *
 * <pre>{@code { "type": "neroquests:voice", "voice": "mypack:miners" }}</pre>
 *
 * <p>A voice belongs to the world and counts once, whoever earned it. A quest pack may only use voices of its own
 * namespace.
 */
public record VoiceReward(Identifier voice) implements RewardSpec {

    public static final Identifier TYPE_ID = Identifier.fromNamespaceAndPath(NeroQuestsCommon.MOD_ID, "voice");

    public static final MapCodec<VoiceReward> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Identifier.CODEC.fieldOf("voice").forGetter(VoiceReward::voice)
    ).apply(inst, VoiceReward::new));

    @Override
    public Identifier typeId() {
        return TYPE_ID;
    }

    @Override
    public void grant(RewardContext context) {
        SignalState.get(context.server()).hear(voice);
    }

    @Override
    public boolean worldLevel(RewardContext context) {
        return context.scope() == QuestScope.SERVER;
    }
}
