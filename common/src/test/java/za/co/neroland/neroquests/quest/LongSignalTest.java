package za.co.neroland.neroquests.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.resources.Identifier;

import za.co.neroland.neroquests.quest.objective.GateOpenObjective;
import za.co.neroland.neroquests.quest.objective.VoicesObjective;
import za.co.neroland.neroquests.quest.reward.VoiceReward;
import za.co.neroland.neroquests.signal.Voices;

/** Plays the Long Signal through as data: with no other mod, with each mod alone and with all of them. */
class LongSignalTest {

    private static final Identifier FINALE = id("story_4_answer/send_the_answer");
    private static final Identifier LAST = id("story_4_answer/keep_the_light_on");
    private static final Set<String> BUILT_IN = Set.of("minecraft", "neroquests", "nerolandcore");

    private static Map<Identifier, Quest> quests;
    private static Map<Identifier, Chapter> chapters;
    private static JsonObject lang;

    @BeforeAll
    static void load() throws IOException {
        QuestTypes.init();
        String configured = System.getProperty("neroquests.commonResources");
        Path resources = Path.of(configured != null ? configured : "../../../common/src/main/resources");
        Path data = resources.resolve("data/neroquests/neroquests");
        quests = decode(data.resolve("quests"), Quest.DATA_CODEC, Quest::new);
        chapters = decode(data.resolve("chapters"), Chapter.DATA_CODEC, Chapter::new);
        lang = parse(resources.resolve("assets/neroquests/lang/en_us.json")).getAsJsonObject();
    }

    private static JsonElement parse(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
    }

    private static <D, T> Map<Identifier, T> decode(Path dir, Codec<D> codec, BiFunction<Identifier, D, T> build)
            throws IOException {
        Map<Identifier, T> out = new TreeMap<>();
        List<Path> files;
        try (Stream<Path> walk = Files.walk(dir)) {
            files = walk.filter(path -> path.toString().endsWith(".json")).toList();
        }
        for (Path file : files) {
            String name = dir.relativize(file).toString().replace('\\', '/');
            Identifier id = id(name.substring(0, name.length() - ".json".length()));
            out.put(id, build.apply(id, codec.parse(JsonOps.INSTANCE, parse(file)).getOrThrow()));
        }
        return out;
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("neroquests", path);
    }

    private static boolean story(Identifier id) {
        return id.getPath().startsWith("story_");
    }

    /** Every mod some story quest asks for. */
    private static Set<String> storyMods() {
        Set<String> mods = new TreeSet<>();
        quests.forEach((id, quest) -> {
            if (story(id)) {
                mods.addAll(quest.story().requiresMods().all());
                mods.addAll(quest.story().requiresMods().any());
            }
        });
        return mods;
    }

    private static List<Set<String>> installations() {
        List<Set<String>> out = new ArrayList<>();
        out.add(Set.of());
        Set<String> all = storyMods();
        all.forEach(mod -> out.add(Set.of(mod)));
        for (String left : all) {
            Set<String> without = new HashSet<>(all);
            without.remove(left);
            out.add(without);
        }
        out.add(all);
        return out;
    }

    /** Completes whatever can be completed, in any order, until nothing is left to do. */
    private static Set<Identifier> play(Map<Identifier, Quest> here, Set<Identifier> skipped) {
        Set<Identifier> done = new LinkedHashSet<>();
        Set<Identifier> voices = new HashSet<>();
        boolean moved = true;
        while (moved) {
            moved = false;
            for (Quest quest : here.values()) {
                if (done.contains(quest.id()) || skipped.contains(quest.id())
                        || !QuestStates.prerequisitesMet(quest, here, done, done)
                        || quest.objectives().stream().anyMatch(objective ->
                                objective instanceof VoicesObjective needs && needs.needed() > voices.size())) {
                    continue;
                }
                done.add(quest.id());
                moved = true;
                quest.rewards().forEach(reward -> {
                    if (reward instanceof VoiceReward voice) {
                        voices.add(voice.voice());
                    }
                });
            }
        }
        return done;
    }

    @Test
    void everyInstallationCanFinishTheStory() {
        for (Set<String> mods : installations()) {
            ModFilter.Fitted fitted = ModFilter.apply(quests, chapters, mods::contains);
            Set<Identifier> left = new TreeSet<>(fitted.quests().keySet());
            left.removeAll(play(fitted.quests(), Set.of()));
            assertTrue(left.isEmpty(), "never reachable with " + mods + ": " + left);
            assertTrue(fitted.quests().containsKey(LAST), "no ending with " + mods);
        }
    }

    @Test
    void nobodyHasToDoEveryModsPart() {
        ModFilter.Fitted fitted = ModFilter.apply(quests, chapters, storyMods()::contains);
        Set<Identifier> modQuests = new HashSet<>();
        quests.forEach((id, quest) -> {
            if (story(id) && !quest.story().requiresMods().isEmpty()) {
                modQuests.add(id);
            }
        });
        // Three mods' voices beside the five that need no mod are enough for the answer.
        Set<Identifier> skipped = new HashSet<>(modQuests);
        skipped.remove(id("story_2_hands/nerotech"));
        skipped.remove(id("story_2_hands/nerostorage"));
        skipped.remove(id("story_2_hands/nerodecor"));
        assertTrue(play(fitted.quests(), skipped).contains(LAST), "the ending waits for a single mod's quests");
    }

    @Test
    void aSmallerInstallationShowsNothingOfMissingMods() {
        for (Set<String> mods : installations()) {
            ModFilter.Fitted fitted = ModFilter.apply(quests, chapters, mods::contains);
            fitted.quests().forEach((id, quest) -> {
                if (!story(id)) {
                    return;
                }
                assertKnown(mods, quest.icon(), id + " icon");
                quest.prerequisites().forEach(before ->
                        assertTrue(fitted.quests().containsKey(before), id + " waits for missing " + before));
                quest.objectives().forEach(objective -> {
                    if (objective instanceof GateOpenObjective gate) {
                        assertKnown(mods, gate.gate(), id + " gate");
                    }
                });
            });
            fitted.chapters().values().forEach(chapter -> chapter.quests().forEach(entry ->
                    assertTrue(fitted.quests().containsKey(entry.quest()), chapter.id() + " lists " + entry.quest())));
        }
    }

    private static void assertKnown(Set<String> mods, Identifier id, String what) {
        assertTrue(BUILT_IN.contains(id.getNamespace()) || mods.contains(id.getNamespace()), what + ": " + id);
    }

    @Test
    void theAnswerNeedsEightVoicesOrAllThereAre() {
        assertEquals(5, voicesNeeded(Set.of()), "with no other mod");
        assertEquals(6, voicesNeeded(Set.of("nerotech")), "with one mod");
        assertEquals(8, voicesNeeded(storyMods()), "with every mod");
    }

    private static int voicesNeeded(Set<String> mods) {
        return ModFilter.apply(quests, chapters, mods::contains).quests().values().stream()
                .flatMap(quest -> quest.objectives().stream())
                .filter(VoicesObjective.class::isInstance)
                .mapToInt(objective -> ((VoicesObjective) objective).needed()).max().orElse(0);
    }

    @Test
    void theAnswerIsSentOnceForTheWholeWorld() {
        assertEquals(QuestScope.SERVER, quests.get(FINALE).scope());
        assertEquals(QuestScope.PLAYER, quests.get(LAST).scope());
    }

    @Test
    void everyTextAndVoiceHasItsWords() {
        Set<String> missing = new TreeSet<>();
        for (Quest quest : quests.values()) {
            List<String> keys = new ArrayList<>();
            keys.add(quest.title());
            keys.add(quest.description());
            quest.story().descriptionVariants().forEach(variant -> keys.add(variant.text()));
            quest.story().transmission().ifPresent(transmission -> {
                keys.add(transmission.speaker());
                keys.add(transmission.text());
                transmission.variants().forEach(variant -> keys.add(variant.text()));
            });
            keys.stream().filter(key -> !key.isEmpty() && !lang.has(key)).forEach(missing::add);
        }
        Voices.offered(quests.values()).stream().map(Voices::key).filter(key -> !lang.has(key)).forEach(missing::add);
        assertTrue(missing.isEmpty(), "missing texts: " + missing);
    }

    @Test
    void aMissingStepHandsItsPlaceToTheOneBefore() {
        Quest first = quest("a", List.of(), "");
        Quest middle = quest("b", List.of("a"), "\"requires_mods\":\"othermod\",");
        Quest last = quest("c", List.of("b"), "");
        Map<Identifier, Quest> chain = new TreeMap<>(Map.of(first.id(), first, middle.id(), middle, last.id(), last));

        ModFilter.Fitted without = ModFilter.apply(chain, Map.of(), mod -> false);
        assertEquals(List.of(first.id()), without.quests().get(last.id()).prerequisites());
        assertEquals(Set.of(middle.id()), without.leftOut());

        ModFilter.Fitted with = ModFilter.apply(chain, Map.of(), "othermod"::equals);
        assertEquals(List.of(middle.id()), with.quests().get(last.id()).prerequisites());
    }

    private static Quest quest(String path, List<String> before, String extra) {
        String list = String.join(",", before.stream().map(name -> "\"neroquests:test/" + name + "\"").toList());
        String json = "{\"title\":\"t\"," + extra + "\"prerequisites\":[" + list + "],"
                + "\"objectives\":[{\"type\":\"neroquests:use_relay\",\"action\":\"listen\"}]}";
        return new Quest(id("test/" + path),
                Quest.DATA_CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow());
    }
}
