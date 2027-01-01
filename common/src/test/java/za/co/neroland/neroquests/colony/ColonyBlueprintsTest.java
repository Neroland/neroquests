package za.co.neroland.neroquests.colony;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The Notice Hall NeroQuests ships for NeroColonies: three blueprint levels and the files that give it a job. It is data
 * only (NeroQuests never depends on NeroColonies), so this checks what NeroColonies asks of it when it loads the files,
 * and that only blocks which are safe without an owner are placed. {@code tools/gen_colony_blueprints.py --check} is
 * the fuller check of the structure.
 */
class ColonyBlueprintsTest {

    private static final String MOD = "neroquests";
    private static final Set<String> ALLOWED = Set.of(MOD, "nerolandcore", "nerocolonies");
    private static final List<String> LEVELS = List.of("notice_hall_1", "notice_hall_2", "notice_hall_3");
    private static final List<String> STAGES = List.of("settled", "growing", "thriving");
    /** Every block of this mod and of NeroColonies that the building may place. */
    private static final Set<String> SAFE = Set.of(
            "nerocolonies:needs_board", "nerocolonies:planning_table", "neroquests:answering_light",
            "neroquests:signal_relay");
    /** Blocks that keep their place on every level: an upgrade never replaces one. */
    private static final Set<String> FITTINGS = Set.of(
            "nerocolonies:needs_board", "nerocolonies:planning_table", "neroquests:signal_relay");

    private static Path resources() {
        Path dir = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        for (Path p = dir; p != null; p = p.getParent()) {
            Path candidate = p.resolve("common/src/main/resources");
            if (Files.isDirectory(candidate.resolve("data/" + MOD))) {
                return candidate;
            }
        }
        throw new IllegalStateException("resources not found above " + dir);
    }

    private static JsonObject read(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static Path data() {
        return resources().resolve("data/" + MOD + "/nerocolonies");
    }

    private static JsonObject blueprint(String id) throws IOException {
        return read(data().resolve("blueprints/" + id + ".json"));
    }

    private static String blockId(String state) {
        int bracket = state.indexOf('[');
        return bracket < 0 ? state : state.substring(0, bracket);
    }

    private static boolean air(String state) {
        return "minecraft:air".equals(blockId(state));
    }

    private static String namespace(String id) {
        return id.substring(0, id.indexOf(':'));
    }

    private static int width(JsonObject blueprint) {
        return blueprint.getAsJsonArray("layers").get(0).getAsJsonArray().get(0).getAsString().length();
    }

    private static int depth(JsonObject blueprint) {
        return blueprint.getAsJsonArray("layers").get(0).getAsJsonArray().size();
    }

    /** Every cell the blueprint sets, as "x,y,z" in plot cells: centred on X, flush with the plot's south edge. */
    private static Map<String, String> grid(JsonObject blueprint, JsonObject top) {
        int x0 = (width(top) - width(blueprint)) / 2;
        int z0 = depth(top) - depth(blueprint);
        JsonObject palette = blueprint.getAsJsonObject("palette");
        JsonArray layers = blueprint.getAsJsonArray("layers");
        Map<String, String> out = new HashMap<>();
        for (int y = 0; y < layers.size(); y++) {
            JsonArray rows = layers.get(y).getAsJsonArray();
            for (int z = 0; z < rows.size(); z++) {
                String row = rows.get(z).getAsString();
                for (int x = 0; x < row.length(); x++) {
                    String key = String.valueOf(row.charAt(x));
                    if (palette.has(key)) {
                        out.put((x + x0) + "," + y + "," + (z + z0), palette.get(key).getAsString());
                    }
                }
            }
        }
        return out;
    }

    @Test
    @DisplayName("three levels that keep NeroColonies' rules for mod buildings and place only safe blocks")
    void pure() throws IOException {
        try (var files = Files.list(data().resolve("blueprints"))) {
            assertEquals(LEVELS.size(), files.filter(p -> p.toString().endsWith(".json")).count());
        }
        for (int i = 0; i < LEVELS.size(); i++) {
            String id = LEVELS.get(i);
            JsonObject json = blueprint(id);
            assertEquals(STAGES.get(i), json.get("stage").getAsString(), id + " stage");
            assertEquals(i + 1, json.get("level").getAsInt(), id + " level");
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("palette").entrySet()) {
                String block = blockId(entry.getValue().getAsString());
                assertTrue(air(block) || ALLOWED.contains(namespace(block)), id + " places " + block);
                assertTrue(air(block) || "nerolandcore".equals(namespace(block)) || SAFE.contains(block),
                        id + " places " + block + ", which nobody checked");
            }
            JsonArray materials = json.getAsJsonArray("materials");
            assertTrue(materials.size() > 0, id + " lists no materials");
            for (JsonElement element : materials) {
                JsonObject material = element.getAsJsonObject();
                assertTrue(ALLOWED.contains(namespace(material.get("item").getAsString())), id + " " + material);
                assertTrue(material.get("count").getAsInt() > 0, id + " " + material);
            }
            if (i + 1 < LEVELS.size()) {
                assertEquals(MOD + ":" + LEVELS.get(i + 1), json.get("upgrade_to").getAsString(), id);
            } else {
                assertFalse(json.has("upgrade_to"), id + " is the top level");
            }
        }
    }

    @Test
    @DisplayName("a full floor, NeroColonies' size limits, a bill that rises, fittings that stay, and a name")
    void shapeAndNames() throws IOException {
        JsonObject lang = read(resources().resolve("assets/" + MOD + "/lang/en_us.json"));
        JsonObject top = blueprint(LEVELS.get(LEVELS.size() - 1));
        Map<String, String> below = Map.of();
        int width = 0;
        int depth = 0;
        int bill = 0;
        for (String id : LEVELS) {
            JsonObject json = blueprint(id);
            String name = json.get("name").getAsString();
            assertEquals("blueprint." + MOD + "." + id, name);
            assertTrue(lang.has(name), "en_us has no " + name);
            assertTrue(json.getAsJsonArray("layers").size() <= 40, id + " is too high");
            assertTrue(width(json) <= 32 && depth(json) <= 32, id + " is too large");
            assertTrue(width(json) >= width && depth(json) >= depth, id + " shrinks");
            width = width(json);
            depth = depth(json);
            Map<String, String> cells = grid(json, top);
            long floor = cells.entrySet().stream()
                    .filter(c -> c.getKey().contains(",0,") && !air(c.getValue())).count();
            assertTrue(floor >= (long) width * depth, id + " has a hole in its floor");
            for (Map.Entry<String, String> cell : below.entrySet()) {
                if (FITTINGS.contains(blockId(cell.getValue()))) {
                    assertEquals(cell.getValue(), cells.get(cell.getKey()), id + " moves a fitting");
                }
            }
            assertTrue(cells.values().stream().anyMatch(s -> FITTINGS.contains(blockId(s))), id + " is empty");
            below = cells;
            int total = 0;
            for (JsonElement material : json.getAsJsonArray("materials")) {
                total += material.getAsJsonObject().get("count").getAsInt();
            }
            assertTrue(total > bill, id + "'s bill does not rise");
            bill = total;
        }
    }

    @Test
    @DisplayName("every level has the building's job")
    void duty() throws IOException {
        JsonObject duty = read(data().resolve("duties/notice_hall.json"));
        assertEquals("notices", duty.get("kind").getAsString());
        List<String> buildings = new ArrayList<>();
        duty.getAsJsonArray("buildings").forEach(b -> buildings.add(b.getAsString()));
        assertEquals(LEVELS.stream().map(id -> MOD + ":" + id).toList(), buildings);
    }

    @Test
    @DisplayName("every notice asks for something different and pays with something else, one to four things")
    void notices() throws IOException {
        Set<String> asked = new TreeSet<>();
        for (JsonElement line : read(data().resolve("duties/notice_hall.json")).getAsJsonArray("jobs")) {
            JsonObject job = line.getAsJsonObject();
            String item = job.get("item").getAsString();
            assertTrue(asked.add(item), item);
            assertTrue(job.get("count").getAsInt() > 0 && job.get("count").getAsInt() <= 64, item);
            assertTrue(job.get("weight").getAsInt() > 0, item);
            JsonArray reward = job.getAsJsonArray("reward");
            assertTrue(!reward.isEmpty() && reward.size() <= 4, item);
            for (JsonElement paid : reward) {
                String what = paid.getAsJsonObject().get("item").getAsString();
                assertFalse(what.equals(item), item);
                assertTrue(Set.of("minecraft", "nerolandcore", MOD).contains(namespace(what)), what);
            }
        }
        assertTrue(asked.size() >= 20, () -> "only " + asked.size() + " notices");
    }
}
