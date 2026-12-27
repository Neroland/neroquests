package za.co.neroland.neroquests.quest.reward;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;

import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.quest.QuestScope;
import za.co.neroland.neroquests.quest.RewardSpec;
import za.co.neroland.neroquests.signal.SignalShow;
import za.co.neroland.neroquests.signal.SignalState;

/**
 * Reward {@code neroquests:relay_stage}: every Signal Relay in the world grows to this stage. Only the built-in story
 * may use it. Reaching the last stage starts the light show.
 */
public record RelayStageReward(int stage) implements RewardSpec {

    public static final Identifier TYPE_ID = Identifier.fromNamespaceAndPath(NeroQuestsCommon.MOD_ID, "relay_stage");

    public static final MapCodec<RelayStageReward> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.intRange(SignalState.MAST, SignalState.ANSWERED).fieldOf("stage").forGetter(RelayStageReward::stage)
    ).apply(inst, stage -> new RelayStageReward(stage.intValue())));

    @Override
    public Identifier typeId() {
        return TYPE_ID;
    }

    @Override
    public void grant(RewardContext context) {
        if (SignalState.get(context.server()).reach(stage) && stage == SignalState.ANSWERED) {
            SignalShow.start(context.server());
        }
    }

    @Override
    public boolean worldLevel(RewardContext context) {
        return context.scope() == QuestScope.SERVER;
    }
}
