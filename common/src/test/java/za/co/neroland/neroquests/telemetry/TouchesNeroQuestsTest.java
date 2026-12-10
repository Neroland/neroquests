package za.co.neroland.neroquests.telemetry;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * The telemetry filter walks a throwable's cause and suppressed graph. Such graphs can be cyclic (an
 * exception suppressed by its own cause); the walk must end instead of overflowing the stack.
 */
class TouchesNeroQuestsTest {

    private static RuntimeException foreign(String message) {
        RuntimeException e = new RuntimeException(message);
        e.setStackTrace(new StackTraceElement[] {
                new StackTraceElement("com.example.Other", "run", "Other.java", 1) });
        return e;
    }

    @Test
    void cyclicSuppressedGraphEnds() {
        RuntimeException outer = foreign("outer");
        RuntimeException cause = foreign("cause");
        outer.initCause(cause);
        cause.addSuppressed(outer);
        assertFalse(NeroQuestsTelemetry.touchesNeroQuests(outer));
    }

    @Test
    void findsOwnFrameBehindACycle() {
        RuntimeException outer = foreign("outer");
        RuntimeException cause = foreign("cause");
        RuntimeException ours = new RuntimeException("ours");
        ours.setStackTrace(new StackTraceElement[] {
                new StackTraceElement("za.co.neroland.neroquests.Example", "run", "Example.java", 1) });
        outer.initCause(cause);
        cause.addSuppressed(outer);
        cause.addSuppressed(ours);
        assertTrue(NeroQuestsTelemetry.touchesNeroQuests(outer));
    }

    @Test
    void wideGraphIsBounded() {
        RuntimeException root = foreign("root");
        for (int i = 0; i < NeroQuestsTelemetry.MAX_THROWABLES * 4; i++) {
            RuntimeException child = foreign("child");
            child.addSuppressed(root);
            root.addSuppressed(child);
        }
        assertFalse(NeroQuestsTelemetry.touchesNeroQuests(root));
    }
}
