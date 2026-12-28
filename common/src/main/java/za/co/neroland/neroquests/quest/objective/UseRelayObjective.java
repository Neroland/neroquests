package za.co.neroland.neroquests.quest.objective;

import java.util.Locale;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;

import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.quest.ObjectiveSpec;

/**
 * Objective {@code neroquests:use_relay}: listen at a Signal Relay, or send with one.
 *
 * <pre>{@code { "type": "neroquests:use_relay", "action": "listen" }}</pre>
 *
 * <p>Any relay will do. Sending takes an item of the tag {@code neroquests:signal_keys} in hand, which is not used up.
 */
public record UseRelayObjective(Action action) implements ObjectiveSpec {

    /** What is done at the relay. */
    public enum Action {
        LISTEN,
        SEND;

        static final Codec<Action> CODEC = Codec.STRING.comapFlatMap(Action::parse, Action::id);

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        private static DataResult<Action> parse(String text) {
            for (Action action : values()) {
                if (action.id().equals(text)) {
                    return DataResult.success(action);
                }
            }
            return DataResult.error(() -> "unknown relay action '" + text + "', expected listen or send");
        }
    }

    public static final Identifier TYPE_ID = Identifier.fromNamespaceAndPath(NeroQuestsCommon.MOD_ID, "use_relay");

    public static final MapCodec<UseRelayObjective> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Action.CODEC.fieldOf("action").forGetter(UseRelayObjective::action)
    ).apply(inst, UseRelayObjective::new));

    @Override
    public Identifier typeId() {
        return TYPE_ID;
    }

    @Override
    public String contentLabel() {
        return action.id();
    }
}
