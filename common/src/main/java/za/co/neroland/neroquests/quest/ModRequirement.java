package za.co.neroland.neroquests.quest;

import java.util.List;
import java.util.function.Predicate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Which mods have to be installed for a quest, or for one version of its text.
 *
 * <pre>{@code
 * "requires_mods": "nerotech"
 * "requires_mods": ["nerotech", "neropower"]
 * "requires_mods": { "all": ["nerospace"], "any": ["nerocolonies", "neroruins"], "none": ["neroships"] }
 * }</pre>
 *
 * <p>A bare id or list means "all of these". A requirement is about the installation, never about a player,
 * and is settled once when the definitions load.
 *
 * @param all  every one of these mods must be installed
 * @param any  at least one of these must be installed (an empty list asks for nothing)
 * @param none none of these may be installed
 */
public record ModRequirement(List<String> all, List<String> any, List<String> none) {

    /** Asks for nothing: always met. */
    public static final ModRequirement NONE = new ModRequirement(List.of(), List.of(), List.of());

    private static final Codec<List<String>> IDS = Codec.STRING.listOf();

    private static final Codec<ModRequirement> FULL = RecordCodecBuilder.create(inst -> inst.group(
            IDS.optionalFieldOf("all", List.of()).forGetter(ModRequirement::all),
            IDS.optionalFieldOf("any", List.of()).forGetter(ModRequirement::any),
            IDS.optionalFieldOf("none", List.of()).forGetter(ModRequirement::none)
    ).apply(inst, ModRequirement::new));

    /** A single id, a list of ids, or the full object. */
    public static final Codec<ModRequirement> CODEC = Codec.either(Codec.either(Codec.STRING, IDS), FULL).xmap(
            decoded -> decoded.map(
                    shorthand -> all(shorthand.map(List::of, list -> list)),
                    full -> full),
            com.mojang.datafixers.util.Either::right);

    public ModRequirement {
        all = List.copyOf(all);
        any = List.copyOf(any);
        none = List.copyOf(none);
    }

    /** All of {@code mods} must be installed. */
    public static ModRequirement all(List<String> mods) {
        return new ModRequirement(mods, List.of(), List.of());
    }

    /** Whether nothing is asked. */
    public boolean isEmpty() {
        return all.isEmpty() && any.isEmpty() && none.isEmpty();
    }

    /** Whether the installed mods meet this requirement. */
    public boolean met(Predicate<String> installed) {
        return all.stream().allMatch(installed)
                && (any.isEmpty() || any.stream().anyMatch(installed))
                && none.stream().noneMatch(installed);
    }
}
