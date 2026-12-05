package za.co.neroland.neroquests.client;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import net.minecraft.resources.Identifier;

import za.co.neroland.neroquests.network.QuestUnlockedPayload;

/**
 * The queue behind the "Quest Unlocked" notification, fed by {@link QuestUnlockedPayload}. Cards wait here only
 * until their quest's definition is known on the client; then the client tick posts them to Neroland Core's
 * shared HUD notification stack ({@code client.screen.QuestUnlockCards}).
 *
 * <p><b>Batching.</b> One payload is one batch (everything a single server sync unlocked). A batch of up to
 * {@value #SPLIT_LIMIT} quests is queued as one card per quest, shown one after another; a larger batch (first
 * join, a datapack reload, a gate that opens a whole chapter) becomes a single card naming the first quest
 * with "+N more". At most {@value #MAX_CARDS} cards wait at once: anything beyond that is folded into the
 * last waiting card's "+N more", so a burst can never keep the corner busy for long. Core's stack folds a burst
 * of posted cards the same way.
 *
 * <p>Pure data with no client-only imports, so it is safe to load on a dedicated server (the payload handler
 * is registered there as a type but never invoked). The client tick reads it.
 */
public final class ClientQuestUnlocks {

    /** Batches up to this size get one card per quest. */
    static final int SPLIT_LIMIT = 3;

    /** Most cards waiting (including the one on screen). */
    static final int MAX_CARDS = 4;

    /**
     * One notification.
     *
     * @param quest    the quest named on the card
     * @param more     how many other quests unlocked with it and are only counted
     * @param queuedAt wall-clock millis when the card was queued, so a card whose quest never becomes known is
     *                 dropped instead of waiting forever
     */
    public record Card(Identifier quest, int more, long queuedAt) {
    }

    private static final Deque<Card> QUEUE = new ArrayDeque<>();

    private ClientQuestUnlocks() {
    }

    /** Payload handler: queue one batch. */
    public static void accept(QuestUnlockedPayload payload) {
        enqueue(payload.quests(), payload.total());
    }

    /** Queue a batch of {@code total} unlocks, of which {@code quests} are named (pure queue logic). */
    public static synchronized void enqueue(List<Identifier> quests, int total) {
        if (quests.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (total <= SPLIT_LIMIT && quests.size() == total) {
            for (Identifier quest : quests) {
                QUEUE.addLast(new Card(quest, 0, now));
            }
        } else {
            QUEUE.addLast(new Card(quests.get(0), Math.max(0, total - 1), now));
        }
        while (QUEUE.size() > MAX_CARDS) {
            Card last = QUEUE.pollLast();
            Card previous = QUEUE.pollLast();
            QUEUE.addLast(new Card(previous.quest(), previous.more() + 1 + last.more(), previous.queuedAt()));
        }
    }

    /** The next card to post, or null. */
    public static synchronized Card peek() {
        return QUEUE.peekFirst();
    }

    /** The first card is posted (or cannot be shown). */
    public static synchronized void pop() {
        QUEUE.pollFirst();
    }

    /** How many cards are waiting. */
    public static synchronized int size() {
        return QUEUE.size();
    }

    /** Leaving a world: forget everything. */
    public static synchronized void clear() {
        QUEUE.clear();
    }
}
