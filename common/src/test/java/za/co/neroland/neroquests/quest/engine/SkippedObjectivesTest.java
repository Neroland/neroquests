package za.co.neroland.neroquests.quest.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.resources.Identifier;

import za.co.neroland.neroquests.quest.ObjectiveSpec;
import za.co.neroland.neroquests.quest.Quest;
import za.co.neroland.neroquests.quest.QuestScope;
import za.co.neroland.neroquests.quest.QuestTypes;

/** Which objectives the server tells the quest book it skips. A quest target nothing defines stands in for a missing mod. */
class SkippedObjectivesTest {

    private static final String PRESENT = "{\"type\":\"neroquests:manual\",\"label\":\"l\"}";
    private static final String MISSING = "{\"type\":\"neroquests:quest_complete\",\"quest\":\"absentmod:gone\"}";

    @BeforeAll
    static void registerTypes() {
        QuestTypes.init();
    }

    private static Quest quest(String... objectives) {
        String json = "{\"title\":\"t\",\"objectives\":[" + String.join(",", objectives) + "]}";
        Quest.Data data = Quest.DATA_CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
        List<ObjectiveSpec> specs = new ArrayList<>(data.objectives());
        return new Quest(Identifier.fromNamespaceAndPath("neroquests", "test/skipped"), data.title(),
                data.description(), data.icon(), List.of(), specs, data.rewards(), QuestScope.PLAYER, Optional.empty());
    }

    private static Set<Integer> skipped(Quest quest) {
        return MissingContent.skipped(quest,
                new ObjectiveContext(null, null, QuestScope.PLAYER, Set.of(), quest.id()));
    }

    @Test
    void onlyTheMissingObjectiveIsSkipped() {
        assertEquals(Set.of(1), skipped(quest(PRESENT, MISSING)));
        assertEquals(Set.of(0, 2), skipped(quest(MISSING, PRESENT, MISSING)));
    }

    @Test
    void nothingIsSkippedWhenEverythingIsPresent() {
        assertEquals(Set.of(), skipped(quest(PRESENT, PRESENT)));
    }

    /** Such a quest can never complete, so there is nothing to skip past. */
    @Test
    void aQuestWithNothingPresentSkipsNothing() {
        assertEquals(Set.of(), skipped(quest(MISSING)));
    }

    @Test
    void aQuestOfAnAbsentModSkipsNothing() {
        assertEquals(Set.of(), skipped(quest(PRESENT, MISSING).withModAbsent(true)));
    }
}
