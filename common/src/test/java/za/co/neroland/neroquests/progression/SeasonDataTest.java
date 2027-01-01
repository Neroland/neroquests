package za.co.neroland.neroquests.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

/** The season challenges for NeroTrophies: every file counts a deed of {@link QuestDeeds} and has its text and icon. */
class SeasonDataTest {

    private static final String ROOT = "/data/neroquests/neroland_seasons/";
    private static final Set<String> DEEDS =
            QuestDeeds.ALL.stream().map(Object::toString).collect(Collectors.toSet());

    @Test
    void everyChallengeCountsOneOfOurDeeds() throws Exception {
        Map<String, JsonObject> files = files("challenges");
        assertFalse(files.isEmpty());
        for (Map.Entry<String, JsonObject> file : files.entrySet()) {
            String name = file.getKey();
            JsonObject challenge = file.getValue();
            check(name, challenge, "season.neroquests." + name);
            JsonArray steps = challenge.getAsJsonArray("steps");
            assertEquals(3, steps.size(), name);
            int bronze = steps.get(0).getAsInt();
            int silver = steps.get(1).getAsInt();
            int gold = steps.get(2).getAsInt();
            assertTrue(0 < bronze && bronze < silver && silver < gold, name);
            int daily = challenge.get("daily").getAsInt();
            assertTrue(daily >= 1 && daily < gold, name);
        }
    }

    private static void check(String name, JsonObject file, String title) throws Exception {
        assertTrue(DEEDS.contains(file.get("deed").getAsString()), name);
        assertTrue(json("/assets/neroquests/lang/en_us.json").has(title), title);
        String icon = file.get("icon").getAsString();
        assertTrue(icon.startsWith("neroquests:"), name);
        json("/assets/neroquests/items/" + icon.substring("neroquests:".length()) + ".json");
    }

    private static Map<String, JsonObject> files(String folder) throws Exception {
        Map<String, JsonObject> out = new TreeMap<>();
        try (Stream<Path> files = Files.list(Path.of(SeasonDataTest.class.getResource(ROOT + folder).toURI()))) {
            for (Path file : files.toList()) {
                String name = file.getFileName().toString();
                out.put(name.substring(0, name.length() - ".json".length()), json(ROOT + folder + "/" + name));
            }
        }
        return out;
    }

    private static JsonObject json(String path) throws Exception {
        try (InputStream in = SeasonDataTest.class.getResourceAsStream(path)) {
            assertNotNull(in, path);
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
