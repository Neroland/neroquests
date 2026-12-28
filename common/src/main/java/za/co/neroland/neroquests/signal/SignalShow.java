package za.co.neroland.neroquests.signal;

import net.minecraft.server.MinecraftServer;

/** The light show after the answer went out: which half minute it is, for every relay at once. In memory only. */
public final class SignalShow {

    /** How long it lasts, in ticks. */
    public static final int LENGTH = 600;

    private static long startedAt = Long.MIN_VALUE;

    private SignalShow() {
    }

    public static void start(MinecraftServer server) {
        startedAt = server.overworld().getGameTime();
    }

    /** Ticks since the show began, or -1 when there is none. */
    public static int age(MinecraftServer server) {
        if (startedAt == Long.MIN_VALUE) {
            return -1;
        }
        long age = server.overworld().getGameTime() - startedAt;
        return age >= 0 && age < LENGTH ? (int) age : -1;
    }

    /** Called when the server stops. */
    public static void serverStopped() {
        startedAt = Long.MIN_VALUE;
    }
}
