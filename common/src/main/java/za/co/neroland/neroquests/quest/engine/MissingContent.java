package za.co.neroland.neroquests.quest.engine;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.resources.Identifier;

import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.config.NeroQuestsConfig;
import za.co.neroland.neroquests.quest.ObjectiveSpec;
import za.co.neroland.neroquests.quest.Quest;
import za.co.neroland.neroquests.quest.QuestSource;

/**
 * Cross-mod degradation: what to do with an objective that names content this installation does
 * not have — an unregistered item or entity id, a tag nothing fills, a dimension whose mod is
 * absent, a quest that has been removed from the pack.
 *
 * <p>Without this, shipping one modpack quest file to a smaller instance would leave a quest
 * permanently uncompletable. The behaviour is the server-authoritative
 * {@code missingModObjectivePolicy} config key:
 *
 * <ul>
 *   <li><b>{@code skip}</b> (default) — the objective is ignored: it neither blocks the quest nor
 *       shows progress. Effectively a target of zero; the quest book marks it as skipped.</li>
 *   <li><b>{@code autocomplete}</b> — the objective counts as already done and its counter is
 *       written up to its target, so the quest book shows it ticked.</li>
 * </ul>
 *
 * <p>Either way the quest stays completable — <b>provided at least one of its objectives is
 * present</b>. A quest with no present objective is never completable (AUD-02), and a completion
 * that relied on {@code autocomplete} pays its rewards only when {@code degradedCompletionsPay} is
 * on. An id that does not resolve although its owning mod is loaded is a typo, not missing content:
 * {@code QuestDefinitions} drops that quest instead. The offending objective is logged once per
 * server run, with resource ids only — never player data.
 */
public final class MissingContent {

    /** What an unresolvable objective does. */
    public enum Policy {
        /** Ignore the objective entirely (treat it as target 0). */
        SKIP,
        /** Treat the objective as satisfied and write its counter up to target. */
        AUTOCOMPLETE
    }

    /** {@code <quest>#<index>:<label>} keys already warned about, so each is logged only once. */
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private MissingContent() {
    }

    /** The configured policy; anything unrecognised falls back to {@link Policy#SKIP}. */
    public static Policy policy() {
        String configured = NeroQuestsConfig.MISSING_MOD_OBJECTIVE_POLICY.get();
        if (configured != null && "autocomplete".equals(configured.trim().toLowerCase(Locale.ROOT))) {
            return Policy.AUTOCOMPLETE;
        }
        return Policy.SKIP;
    }

    /**
     * The policy that applies to {@code quest}. B3: a pack is only loaded when its mod is, so its objectives
     * never take the autocomplete escape hatch; an absent piece of a pack quest is simply skipped.
     */
    public static Policy policyFor(Quest quest) {
        return quest.source() == QuestSource.SPINE ? policy() : Policy.SKIP;
    }

    /**
     * The indices of the objectives of {@code quest} that {@link Policy#SKIP} leaves out on this server, so the
     * quest book can say so instead of ticking them. Empty when nothing is missing, when the policy fills the
     * counters in, and for a quest that can never complete here (its mod is absent, or no objective is present).
     */
    public static SortedSet<Integer> skipped(Quest quest, ObjectiveContext context) {
        SortedSet<Integer> skipped = new TreeSet<>();
        if (quest.modAbsent() || policyFor(quest) != Policy.SKIP) {
            return skipped;
        }
        List<ObjectiveSpec> objectives = quest.objectives();
        for (int index = 0; index < objectives.size(); index++) {
            if (!objectives.get(index).contentPresent(context)) {
                skipped.add(Integer.valueOf(index));
            }
        }
        if (skipped.size() == objectives.size()) {
            skipped.clear();
        }
        return skipped;
    }

    /**
     * Warn about one unresolvable objective, at most once per server run.
     *
     * @param quest          the owning quest id
     * @param objectiveIndex the objective's position in that quest
     * @param objective      the objective itself (only its type id and content label are logged)
     * @param policy         the policy being applied, named in the message
     */
    public static void warnOnce(Identifier quest, int objectiveIndex, ObjectiveSpec objective, Policy policy) {
        String key = quest + "#" + objectiveIndex + ":" + objective.contentLabel();
        if (!WARNED.add(key)) {
            return;
        }
        NeroQuestsCommon.LOGGER.info(
                "[NeroQuests] Quest {} objective #{} ({}) references '{}', which is not present here; "
                        + "applying missingModObjectivePolicy={}.",
                quest, objectiveIndex, objective.typeId(), objective.contentLabel(),
                policy == Policy.AUTOCOMPLETE ? "autocomplete" : "skip");
    }

    /**
     * Warn, at most once per server run, that a quest has no objective whose content exists here and
     * therefore cannot be completed (AUD-02). Resource ids only.
     */
    public static void warnUncompletable(Identifier quest) {
        if (!WARNED.add(quest + "#uncompletable")) {
            return;
        }
        NeroQuestsCommon.LOGGER.warn(
                "[NeroQuests] Quest {} has no objective whose content is present here, so it cannot be "
                        + "completed under either missingModObjectivePolicy.", quest);
    }

    /** Forget every warning, so a fresh world/datapack load reports its own gaps. */
    public static void reset() {
        WARNED.clear();
    }
}
