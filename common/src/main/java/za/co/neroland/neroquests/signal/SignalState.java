package za.co.neroland.neroquests.signal;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import za.co.neroland.nerolandcore.data.SavedDataCompat;
import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.data.SavedDataRecovery;

/**
 * How far this world has come with the Long Signal: the voices heard and the stage every Signal Relay stands at.
 *
 * <p><b>World data only.</b> It never holds who earned a voice, who brought materials or who sent the answer, so
 * erasing a player has nothing to remove here. Server thread only.
 */
public final class SignalState extends SavedData {

    /** A relay that only listens. */
    public static final int LISTENING = 0;
    /** The mast stands. */
    public static final int MAST = 1;
    /** The array is charged. */
    public static final int ARRAY = 2;
    /** The answer is sent. */
    public static final int ANSWERED = 3;

    /** Most voices one world keeps, a guard against a runaway quest pack. */
    static final int MAX_VOICES = 256;

    private static final Identifier ID = Identifier.fromNamespaceAndPath(NeroQuestsCommon.MOD_ID, "signal");

    static final Codec<SignalState> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Identifier.CODEC.listOf().optionalFieldOf("voices", List.of()).forGetter(s -> List.copyOf(s.voices)),
            Codec.intRange(LISTENING, ANSWERED).optionalFieldOf("stage", Integer.valueOf(LISTENING))
                    .forGetter(s -> Integer.valueOf(s.stage))
    ).apply(inst, (voices, stage) -> new SignalState(voices, stage.intValue())));

    private static final SavedDataType<SignalState> TYPE = SavedDataCompat.type(ID, SignalState::new, CODEC);

    private final Set<Identifier> voices = new LinkedHashSet<>();
    private int stage;

    public SignalState() {
    }

    private SignalState(Collection<Identifier> voices, int stage) {
        voices.stream().limit(MAX_VOICES).forEach(this.voices::add);
        this.stage = stage;
    }

    /** This world's state. */
    public static SignalState get(MinecraftServer server) {
        return SavedDataRecovery.get(server.overworld(), TYPE, SignalState::new, "signal");
    }

    /** The voices heard so far, in the order they were heard. */
    public Set<Identifier> voices() {
        return Collections.unmodifiableSet(voices);
    }

    /** One of {@link #LISTENING}, {@link #MAST}, {@link #ARRAY} and {@link #ANSWERED}. */
    public int stage() {
        return stage;
    }

    /** Adds a voice. Returns whether it is new to this world. */
    public boolean hear(Identifier voice) {
        if (voices.size() >= MAX_VOICES || !voices.add(voice)) {
            return false;
        }
        setDirty();
        return true;
    }

    /** Raises every relay to {@code reached}; a relay never goes back down. Returns whether anything changed. */
    public boolean reach(int reached) {
        int capped = Math.min(reached, ANSWERED);
        if (capped <= stage) {
            return false;
        }
        stage = capped;
        setDirty();
        return true;
    }
}
