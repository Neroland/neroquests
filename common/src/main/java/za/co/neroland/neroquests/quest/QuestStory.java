package za.co.neroland.neroquests.quest;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * The optional campaign fields of a quest file. They sit next to the other fields of the file and every one of
 * them may be left out.
 *
 * <ul>
 *   <li>{@code requires_mods} - the quest exists only when these mods are installed. Otherwise it is left out
 *       without a warning, and the quests that waited for it wait for its own prerequisites instead, so a chain
 *       never breaks.</li>
 *   <li>{@code prerequisites_needed} - how many of the {@code prerequisites} have to be complete. 0, the default,
 *       means all of them. If fewer are left on this installation, all that are left are needed.</li>
 *   <li>{@code transmission} - a recording that plays when the quest is completed.</li>
 *   <li>{@code description_variants} - other versions of the description for certain mods.</li>
 * </ul>
 */
public record QuestStory(ModRequirement requiresMods, int prerequisitesNeeded, Optional<Transmission> transmission,
                         List<TextVariant> descriptionVariants) {

    /** A quest that uses none of these fields. */
    public static final QuestStory NONE = new QuestStory(ModRequirement.NONE, 0, Optional.empty(), List.of());

    public static final MapCodec<QuestStory> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            ModRequirement.CODEC.optionalFieldOf("requires_mods", ModRequirement.NONE)
                    .forGetter(QuestStory::requiresMods),
            Codec.intRange(0, 1024).optionalFieldOf("prerequisites_needed", 0)
                    .forGetter(QuestStory::prerequisitesNeeded),
            Transmission.CODEC.optionalFieldOf("transmission").forGetter(QuestStory::transmission),
            TextVariant.CODEC.listOf().optionalFieldOf("description_variants", List.of())
                    .forGetter(QuestStory::descriptionVariants)
    ).apply(inst, QuestStory::new));

    public QuestStory {
        descriptionVariants = List.copyOf(descriptionVariants);
    }

    /**
     * What is left of these fields once the installation is known: the requirement is met and the texts are
     * chosen, so neither has to be looked at (or sent to a client) again.
     */
    public QuestStory resolve(Predicate<String> installed) {
        return new QuestStory(ModRequirement.NONE, prerequisitesNeeded,
                transmission.map(recording -> recording.resolve(installed)), List.of());
    }
}
