package za.co.neroland.neroquests.signal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;

import org.junit.jupiter.api.Test;

import net.minecraft.resources.Identifier;

/** The world's part of the Long Signal: what it keeps, what it never keeps, and that it only moves forward. */
class SignalStateTest {

    private static Identifier voice(String path) {
        return Identifier.fromNamespaceAndPath("neroquests", path);
    }

    @Test
    void aVoiceCountsOnce() {
        SignalState state = new SignalState();
        assertTrue(state.hear(voice("hearth")));
        assertFalse(state.hear(voice("hearth")));
        assertEquals(Set.of(voice("hearth")), state.voices());
    }

    @Test
    void aRelayNeverGoesBackDown() {
        SignalState state = new SignalState();
        assertTrue(state.reach(SignalState.ARRAY));
        assertFalse(state.reach(SignalState.MAST));
        assertTrue(state.reach(99));
        assertEquals(SignalState.ANSWERED, state.stage());
    }

    @Test
    void savesVoicesAndStageAndNothingElse() {
        SignalState state = new SignalState();
        state.hear(voice("road"));
        state.hear(voice("deep"));
        state.reach(SignalState.MAST);
        JsonElement saved = SignalState.CODEC.encodeStart(JsonOps.INSTANCE, state).getOrThrow();
        assertEquals(Set.of("voices", "stage"), ((JsonObject) saved).keySet());

        SignalState loaded = SignalState.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();
        assertEquals(List.of(voice("road"), voice("deep")), List.copyOf(loaded.voices()));
        assertEquals(SignalState.MAST, loaded.stage());
    }

    @Test
    void aWorldKeepsALimitedNumberOfVoices() {
        SignalState state = new SignalState();
        for (int i = 0; i < SignalState.MAX_VOICES + 20; i++) {
            state.hear(voice("v" + i));
        }
        assertEquals(SignalState.MAX_VOICES, state.voices().size());
    }

    @Test
    void lightsShowWhoWasHeardAndKeepTheirPlace() {
        Set<Identifier> offered = Set.of(voice("wild"), voice("deep"), voice("forge"));
        int[] before = Voices.lights(offered, Set.of());
        int[] after = Voices.lights(offered, Set.of(voice("forge")));
        assertEquals(3, before.length);
        assertEquals(before[0], after[0]);
        assertEquals(0, before[1] >>> 24);
        assertEquals(0xFF, after[1] >>> 24);
        assertEquals(before[1], after[1] & 0xFFFFFF);
    }
}
