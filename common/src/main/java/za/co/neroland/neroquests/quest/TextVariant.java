package za.co.neroland.neroquests.quest;

import java.util.List;
import java.util.function.Predicate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Another version of a text for an installation that has (or lacks) certain mods.
 *
 * <p>Variants are tried in the order they are written and the first one that fits wins, so put the most
 * particular one first.
 */
public record TextVariant(ModRequirement requiresMods, String text) {

    public static final Codec<TextVariant> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            ModRequirement.CODEC.fieldOf("requires_mods").forGetter(TextVariant::requiresMods),
            Codec.STRING.fieldOf("text").forGetter(TextVariant::text)
    ).apply(inst, TextVariant::new));

    /** The first variant that fits the installed mods, or {@code fallback}. */
    public static String choose(String fallback, List<TextVariant> variants, Predicate<String> installed) {
        for (TextVariant variant : variants) {
            if (variant.requiresMods().met(installed)) {
                return variant.text();
            }
        }
        return fallback;
    }
}
