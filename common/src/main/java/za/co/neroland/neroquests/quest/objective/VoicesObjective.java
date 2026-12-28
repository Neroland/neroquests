package za.co.neroland.neroquests.quest.objective;

import java.util.OptionalInt;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;

import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.quest.ObjectiveSpec;
import za.co.neroland.neroquests.quest.engine.ObjectiveContext;
import za.co.neroland.neroquests.signal.SignalState;

/**
 * Objective {@code neroquests:voices}: this many different voices were heard in the world.
 *
 * <pre>{@code { "type": "neroquests:voices", "needed": 8 }}</pre>
 *
 * <p>Where the installed mods offer fewer voices than that, all of them are enough: the number is lowered while the
 * quests load ({@link #atMost}).
 */
public record VoicesObjective(int needed) implements ObjectiveSpec {

    public static final Identifier TYPE_ID = Identifier.fromNamespaceAndPath(NeroQuestsCommon.MOD_ID, "voices");

    public static final MapCodec<VoicesObjective> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.intRange(1, 256).fieldOf("needed").forGetter(VoicesObjective::needed)
    ).apply(inst, needed -> new VoicesObjective(needed.intValue())));

    /** This objective where only {@code offered} voices exist. */
    public VoicesObjective atMost(int offered) {
        return offered >= needed ? this : new VoicesObjective(Math.max(1, offered));
    }

    @Override
    public Identifier typeId() {
        return TYPE_ID;
    }

    @Override
    public int target() {
        return needed;
    }

    @Override
    public OptionalInt measure(ObjectiveContext context) {
        return OptionalInt.of(SignalState.get(context.server()).voices().size());
    }

    @Override
    public String contentLabel() {
        return "voices";
    }
}
