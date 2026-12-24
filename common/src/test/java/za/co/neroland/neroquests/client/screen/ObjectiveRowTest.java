package za.co.neroland.neroquests.client.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** How the book draws an objective, and that one the server skips is never drawn as done. */
class ObjectiveRowTest {

    @Test
    void skippedObjectiveOfACompletedQuestIsNotDone() {
        ObjectiveRow row = ObjectiveRow.of(0, 1, true, true);
        assertTrue(row.skipped());
        assertFalse(row.done());
        assertEquals(0, row.current());
    }

    @Test
    void skippedObjectiveOfAnOpenQuestIsMarkedToo() {
        ObjectiveRow row = ObjectiveRow.of(2, 5, false, true);
        assertTrue(row.skipped());
        assertFalse(row.done());
    }

    @Test
    void progressMadeBeforeTheContentWentAwayStaysDone() {
        ObjectiveRow row = ObjectiveRow.of(1, 1, true, true);
        assertFalse(row.skipped());
        assertTrue(row.done());
    }

    @Test
    void grantedQuestShowsItsOtherObjectivesFilledIn() {
        assertEquals(new ObjectiveRow(8, 8, false), ObjectiveRow.of(0, 8, true, false));
        assertTrue(ObjectiveRow.of(0, 8, true, false).done());
    }

    @Test
    void openObjectiveIsClampedToItsTarget() {
        assertEquals(new ObjectiveRow(3, 8, false), ObjectiveRow.of(3, 8, false, false));
        assertEquals(new ObjectiveRow(8, 8, false), ObjectiveRow.of(20, 8, false, false));
        assertEquals(new ObjectiveRow(0, 1, false), ObjectiveRow.of(-4, 0, false, false));
    }
}
