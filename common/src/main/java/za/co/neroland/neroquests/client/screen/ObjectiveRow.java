package za.co.neroland.neroquests.client.screen;

import za.co.neroland.neroquests.client.ClientQuestDefinitions;
import za.co.neroland.neroquests.data.QuestProgress;
import za.co.neroland.neroquests.quest.Quest;

/**
 * How the book draws one objective: its clamped count, its target, and whether the server skips it because the
 * content it names is not installed there.
 *
 * <p>A completed quest shows every objective at its target, since an operator may have granted it without filling
 * the counters. A skipped objective is the exception: it was never asked for, so it is not shown as done. Progress
 * that really reached the target (made before the content went away, say) still wins over the skipped mark.
 */
record ObjectiveRow(int current, int target, boolean skipped) {

    /** Objective {@code index} of {@code quest} as the synced definitions and {@code progress} describe it. */
    static ObjectiveRow of(Quest quest, int index, QuestProgress progress) {
        return of(progress.counter(index), quest.objectives().get(index).target(), progress.isComplete(),
                ClientQuestDefinitions.objectiveSkipped(quest.id(), index));
    }

    /** The rule itself (pure). */
    static ObjectiveRow of(int counter, int specTarget, boolean questComplete, boolean serverSkips) {
        int target = Math.max(1, specTarget);
        int current = Math.min(Math.max(counter, 0), target);
        if (serverSkips && current < target) {
            return new ObjectiveRow(0, target, true);
        }
        return new ObjectiveRow(questComplete ? target : current, target, false);
    }

    boolean done() {
        return !this.skipped && this.current >= this.target;
    }
}
