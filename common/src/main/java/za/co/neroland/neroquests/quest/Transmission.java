package za.co.neroland.neroquests.quest;

import java.util.List;
import java.util.function.Predicate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * A recording that plays when a quest is completed. It is shown as a notification, and stays readable on the
 * finished quest's page in the quest book.
 *
 * <pre>{@code
 * "transmission": {
 *   "speaker": "speaker.neroquests.mira",
 *   "text": "quest.neroquests.story_1_echo.recorder.signal",
 *   "variants": [ { "requires_mods": "neroruins", "text": "quest....signal.neroruins" } ]
 * }
 * }</pre>
 *
 * <p>Both texts are translation keys. The first variant whose mods are installed replaces {@code text}; that is
 * settled when the definitions load, so a client only ever sees the text that fits its server.
 */
public record Transmission(String speaker, String text, List<TextVariant> variants) {

    public static final Codec<Transmission> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.STRING.fieldOf("speaker").forGetter(Transmission::speaker),
            Codec.STRING.fieldOf("text").forGetter(Transmission::text),
            TextVariant.CODEC.listOf().optionalFieldOf("variants", List.of()).forGetter(Transmission::variants)
    ).apply(inst, Transmission::new));

    public Transmission {
        variants = List.copyOf(variants);
    }

    /** A recording with one text for every installation. */
    public Transmission(String speaker, String text) {
        this(speaker, text, List.of());
    }

    /** The recording as this installation hears it. */
    public Transmission resolve(Predicate<String> installed) {
        return variants.isEmpty() ? this
                : new Transmission(speaker, TextVariant.choose(text, variants, installed), List.of());
    }
}
