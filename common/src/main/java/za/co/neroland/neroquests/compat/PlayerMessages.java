package za.co.neroland.neroquests.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Version seam for the action bar: 26.1 replaced {@code displayClientMessage} with {@code sendOverlayMessage}. */
public final class PlayerMessages {

    private PlayerMessages() {
    }

    /** Shows {@code message} on {@code player}'s action bar. */
    public static void overlay(ServerPlayer player, Component message) {
        //? if >=26.1 {
        player.sendOverlayMessage(message);
        //?} else {
        /*player.displayClientMessage(message, true);
        *///?}
    }
}
