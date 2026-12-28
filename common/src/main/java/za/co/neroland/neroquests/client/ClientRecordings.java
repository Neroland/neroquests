package za.co.neroland.neroquests.client;

import java.util.ArrayDeque;
import java.util.Deque;

import net.minecraft.resources.Identifier;

import za.co.neroland.neroquests.network.RecordingPayload;

/**
 * Quests whose recording was just decoded, waiting for the client tick to show a card. Memory only. Pure data with no
 * client-only imports, so a dedicated server may load it.
 */
public final class ClientRecordings {

    /** Most recordings waiting at once; the quest book keeps every one anyway. */
    static final int MAX = 6;

    /** One recording and when it came in. */
    public record Waiting(Identifier quest, long queuedAt) {
    }

    private static final Deque<Waiting> QUEUE = new ArrayDeque<>();

    private ClientRecordings() {
    }

    public static synchronized void accept(RecordingPayload payload) {
        if (QUEUE.size() < MAX) {
            QUEUE.addLast(new Waiting(payload.quest(), System.currentTimeMillis()));
        }
    }

    public static synchronized Waiting peek() {
        return QUEUE.peekFirst();
    }

    public static synchronized void pop() {
        QUEUE.pollFirst();
    }

    /** Leaving a world: forget everything. */
    public static synchronized void clear() {
        QUEUE.clear();
    }
}
