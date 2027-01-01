package za.co.neroland.neroquests.progression;

import java.util.List;
import java.util.UUID;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

import za.co.neroland.nerolandcore.deed.Deed;
import za.co.neroland.nerolandcore.deed.Deeds;
import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.quest.QuestSource;
import za.co.neroland.neroquests.quest.engine.QuestCompletion;

/**
 * What NeroQuests tells Neroland Core's deeds each time a player does it, so that another mod (NeroTrophies' Trophy
 * Seasons) can count it. Nothing is stored here and no player is logged. The ids are a public contract: never rename one.
 */
public final class QuestDeeds {

    /** Finished a quest of the story or of a quest pack. */
    public static final Identifier QUEST_COMPLETED = id("quest_completed");
    /** Handed in a daily contract. */
    public static final Identifier DAILY_CONTRACT = id("daily_contract");

    public static final List<Identifier> ALL = List.of(QUEST_COMPLETED, DAILY_CONTRACT);

    private QuestDeeds() {
    }

    /**
     * A player finished a quest by playing (an operator's grant never comes here). Quests made in game do not count,
     * because their author decides how easy they are, and neither does a completion that pays nothing.
     */
    public static void questCompleted(QuestCompletion completion) {
        if (completion.paysRewards() && completion.quest().source() != QuestSource.CUSTOM) {
            report(completion.server(), completion.player(), QUEST_COMPLETED);
        }
    }

    /** {@code player} did {@code deed} once. */
    public static void report(MinecraftServer server, UUID player, Identifier deed) {
        Deeds.report(server, player, deed, 1, Deed.UNTIMED);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(NeroQuestsCommon.MOD_ID, path);
    }
}
