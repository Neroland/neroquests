package za.co.neroland.neroquests.client.screen;

import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import za.co.neroland.nerolandcore.client.notify.HudNotification;
import za.co.neroland.nerolandcore.client.notify.NeroNotifications;

import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.client.ClientQuestDefinitions;
import za.co.neroland.neroquests.client.ClientQuestUnlocks;
import za.co.neroland.neroquests.config.NeroQuestsConfig;
import za.co.neroland.neroquests.quest.Quest;
import za.co.neroland.neroquests.quest.QuestText;

/**
 * The "Quest Unlocked" notification: turns the cards {@link ClientQuestUnlocks} queued from a
 * {@link za.co.neroland.neroquests.network.QuestUnlockedPayload} into cards on Neroland Core's shared HUD
 * notification stack ({@link NeroNotifications}, top left by default), so they stack with every other Nero mod's
 * notifications instead of drawing over them. Core places, slides and times the cards, pauses them while the HUD
 * is hidden, and honours the player's {@code hudNotificationsEnabled} and {@code hudNotificationsCorner}
 * settings. Off entirely with this mod's client config key {@code questUnlockToasts}.
 *
 * <p><b>Quests not known yet.</b> A card names its quest by id, and the quest's title and icon come from the
 * synced definitions, which can arrive just after the unlock payload. Rather than posting a card that has to
 * look its quest up while it is drawn, each card waits in {@link ClientQuestUnlocks} and is posted on the first
 * client tick its quest is known. A card whose quest is still unknown after {@link #UNKNOWN_GRACE_MS} (not sent
 * to this client, or gone after a reload) is dropped. Cards are posted in order, so a waiting card holds the
 * ones behind it for at most that long.
 *
 * <p>Each loader calls {@link #tick} at the end of every client tick. Client thread only.
 */
public final class QuestUnlockCards {

    /** How long a card waits for its quest's definition before it is dropped. */
    static final long UNKNOWN_GRACE_MS = 5_000L;

    /** Time a card stays fully on screen. */
    private static final long DURATION_MS = 3_500L;

    /** Unlock cards fold into one "+N more" card while they wait in Core's stack. */
    private static final String COLLAPSE_KEY = "quest_unlocked";

    private QuestUnlockCards() {
    }

    /** End of every client tick. */
    public static void tick() {
        if (!NeroQuestsConfig.QUEST_UNLOCK_TOASTS.get()) {
            ClientQuestUnlocks.clear();
            return;
        }
        if (Minecraft.getInstance().player == null) {
            return;
        }
        long now = System.currentTimeMillis();
        ClientQuestUnlocks.Card card;
        while ((card = ClientQuestUnlocks.peek()) != null) {
            Optional<Quest> quest = ClientQuestDefinitions.quest(card.quest());
            if (quest.isEmpty()) {
                if (now - card.queuedAt() < UNKNOWN_GRACE_MS) {
                    return; // the definitions may still be on their way: try again next tick
                }
                ClientQuestUnlocks.pop();
                continue;
            }
            ClientQuestUnlocks.pop();
            NeroNotifications.post(card(quest.get(), card.more()));
        }
    }

    private static HudNotification card(Quest quest, int more) {
        return HudNotification.builder(NeroQuestsCommon.MOD_ID)
                .title(Component.translatable("hud.neroquests.quest_unlocked"))
                .body(QuestText.title(quest))
                .icon(QuestBookText.icon(quest.icon()))
                .accent(BookPaint.CYAN)
                .duration(DURATION_MS)
                .collapseKey(COLLAPSE_KEY)
                .more(more)
                .build();
    }
}
