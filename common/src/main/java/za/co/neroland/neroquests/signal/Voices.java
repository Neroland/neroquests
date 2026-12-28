package za.co.neroland.neroquests.signal;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import za.co.neroland.neroquests.quest.Quest;
import za.co.neroland.neroquests.quest.RewardSpec;
import za.co.neroland.neroquests.quest.reward.VoiceReward;

/** The voices that can answer the Long Signal: their names, their colours and which ones the loaded quests offer. */
public final class Voices {

    /** Most voices a relay draws. */
    public static final int MAX_SHOWN = 32;

    private static final int[] FALLBACK = {
        0x52D9F2, 0xFFC857, 0x9B7BFF, 0x5BE3A1, 0xFF7A6B, 0xF27AC8, 0x7FB2FF, 0xC8E65A
    };

    /** Colours of the voices NeroQuests ships, by path. */
    private static final Map<String, Integer> COLOURS = Map.ofEntries(
            Map.entry("hearth", 0xFFB26B), Map.entry("deep", 0x8FA7C4), Map.entry("wild", 0x7ED36B),
            Map.entry("road", 0xE6D5A8), Map.entry("forge", 0xFF8A4C),
            Map.entry("nerospace", 0x7F8CFF), Map.entry("neroruins", 0xD9B45B), Map.entry("nerotech", 0xE05656),
            Map.entry("neropower", 0xF5E663), Map.entry("nerocolonies", 0x6BD6C0),
            Map.entry("neroagriculture", 0x9BE05A), Map.entry("nerologistics", 0xF29A3D),
            Map.entry("nerocreatures", 0xB4E3B0), Map.entry("nerocompanion", 0x66C7FF),
            Map.entry("neroevents", 0xFF6FA0), Map.entry("nerofactions", 0xB07BE8),
            Map.entry("neroeconomy", 0x4FD08A), Map.entry("nerosecurity", 0x5E8BFF),
            Map.entry("neroships", 0x3FB8E0), Map.entry("neromaps", 0xCFE8A0), Map.entry("neronotes", 0xFF9BE3),
            Map.entry("nerodecor", 0xE8A7FF), Map.entry("neroarcade", 0x4CFFE1),
            Map.entry("nerostorage", 0xC9A27A), Map.entry("nerocoasters", 0xFF5FC4),
            Map.entry("nerotrophies", 0xFFD700));

    private Voices() {
    }

    /** Every voice the given quests can earn, in quest order without repeats. */
    public static Set<Identifier> offered(Collection<Quest> quests) {
        Set<Identifier> voices = new LinkedHashSet<>();
        for (Quest quest : quests) {
            for (RewardSpec reward : quest.rewards()) {
                if (reward instanceof VoiceReward voice) {
                    voices.add(voice.voice());
                }
            }
        }
        return voices;
    }

    /** What a voice is called. */
    public static Component name(Identifier voice) {
        return Component.translatableWithFallback(key(voice), voice.toString());
    }

    /** {@code voice.<namespace>.<path>}, with dots for slashes. */
    public static String key(Identifier voice) {
        return "voice." + voice.getNamespace() + "." + voice.getPath().replace('/', '.');
    }

    /** A voice's colour as {@code 0xRRGGBB}. */
    public static int colour(Identifier voice) {
        Integer own = "neroquests".equals(voice.getNamespace()) ? COLOURS.get(voice.getPath()) : null;
        return own != null ? own.intValue() : FALLBACK[Math.floorMod(voice.hashCode(), FALLBACK.length)];
    }

    /**
     * What a relay shows: one colour for each voice that can be heard here, with a solid alpha once it was heard and
     * none before. Sorted by name so a voice keeps its place.
     */
    public static int[] lights(Set<Identifier> offered, Set<Identifier> heard) {
        List<Identifier> sorted = offered.stream().sorted().limit(MAX_SHOWN).toList();
        int[] lights = new int[sorted.size()];
        for (int i = 0; i < lights.length; i++) {
            Identifier voice = sorted.get(i);
            lights[i] = colour(voice) | (heard.contains(voice) ? 0xFF000000 : 0);
        }
        return lights;
    }
}
