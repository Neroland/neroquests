package za.co.neroland.neroquests.quest;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.resources.Identifier;
import za.co.neroland.neroquests.quest.objective.VoicesObjective;
import za.co.neroland.neroquests.signal.Voices;

/**
 * Fits the loaded definitions to the installed mods.
 *
 * <p>A quest whose {@code requires_mods} is not met is left out, and the chain closes over the gap: a quest that
 * waited for it waits for its prerequisites instead. Chapters lose the entry, and a chapter that loses all of its
 * quests is left out too. None of this is reported as a mistake, because a smaller installation is normal.
 *
 * <p>A quest that needs only some of its prerequisites ({@code prerequisites_needed}) just loses the missing ones.
 * Were it to take over what those waited for, the early steps of missing chains would count towards its number.
 *
 * <p>Pure: no game state, so tests can try any set of mods.
 */
final class ModFilter {

    /**
     * @param quests   the quests that stay, with their texts chosen
     * @param chapters the chapters that stay
     * @param leftOut  the quests that need a mod which is not installed
     */
    record Fitted(Map<Identifier, Quest> quests, Map<Identifier, Chapter> chapters, Set<Identifier> leftOut) {
    }

    private ModFilter() {
    }

    static Fitted apply(Map<Identifier, Quest> quests, Map<Identifier, Chapter> chapters,
                        Predicate<String> installed) {
        Set<Identifier> leftOut = new LinkedHashSet<>();
        for (Quest quest : quests.values()) {
            // A quest shown with a "mod not installed" badge is there on purpose.
            if (!quest.modAbsent() && !quest.story().requiresMods().met(installed)) {
                leftOut.add(quest.id());
            }
        }

        Map<Identifier, Quest> keptQuests = new LinkedHashMap<>();
        for (Quest quest : quests.values()) {
            if (!leftOut.contains(quest.id())) {
                keptQuests.put(quest.id(), closeGaps(quest, quests, leftOut).resolve(installed));
            }
        }
        int voices = Voices.offered(keptQuests.values()).size();
        keptQuests.replaceAll((id, quest) -> withVoices(quest, voices));
        Map<Identifier, Chapter> keptChapters = new LinkedHashMap<>();
        for (Chapter chapter : chapters.values()) {
            List<Chapter.Entry> entries = chapter.quests().stream()
                    .filter(entry -> !leftOut.contains(entry.quest())).toList();
            if (entries.size() == chapter.quests().size()) {
                keptChapters.put(chapter.id(), chapter);
            } else if (!entries.isEmpty()) {
                keptChapters.put(chapter.id(), chapter.withQuests(entries));
            }
        }
        return new Fitted(keptQuests, keptChapters, Collections.unmodifiableSet(leftOut));
    }

    /** Lowers every {@code voices} objective to what the kept quests can offer. */
    private static Quest withVoices(Quest quest, int offered) {
        if (quest.objectives().stream().noneMatch(VoicesObjective.class::isInstance)) {
            return quest;
        }
        return quest.withObjectives(quest.objectives().stream()
                .map(spec -> spec instanceof VoicesObjective voices ? voices.atMost(offered) : spec).toList());
    }

    private static Quest closeGaps(Quest quest, Map<Identifier, Quest> all, Set<Identifier> leftOut) {
        if (quest.prerequisites().stream().noneMatch(leftOut::contains)) {
            return quest;
        }
        if (quest.story().prerequisitesNeeded() > 0) {
            List<Identifier> here = quest.prerequisites().stream().filter(id -> !leftOut.contains(id)).toList();
            if (!here.isEmpty()) {
                return quest.withPrerequisites(here);
            }
        }
        Set<Identifier> closed = new LinkedHashSet<>();
        Set<Identifier> seen = new HashSet<>();
        for (Identifier prerequisite : quest.prerequisites()) {
            collect(prerequisite, all, leftOut, closed, seen);
        }
        closed.remove(quest.id());
        return quest.withPrerequisites(List.copyOf(closed));
    }

    /** {@code id} itself when it stays, otherwise whatever it waited for. */
    private static void collect(Identifier id, Map<Identifier, Quest> all, Set<Identifier> leftOut,
                                Set<Identifier> into, Set<Identifier> seen) {
        if (!leftOut.contains(id)) {
            into.add(id);
        } else if (seen.add(id)) {
            for (Identifier earlier : all.get(id).prerequisites()) {
                collect(earlier, all, leftOut, into, seen);
            }
        }
    }
}
