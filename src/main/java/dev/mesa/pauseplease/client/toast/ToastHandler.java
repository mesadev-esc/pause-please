package dev.mesa.pauseplease.client.toast;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

public final class ToastHandler {
    private ToastHandler() {}

    public static void showBreakReminder(long playMillis) {
        Minecraft minecraft = Minecraft.getInstance();

        long timeInHours = Math.max(1L, playMillis / 3_600_000L);

        SystemToast.addOrUpdate(
                minecraft.gui.toastManager(),
                SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                Component.literal("Pause Please"),
                Component.literal("Go stretch, drink water, or touch grass. You've been playing for " + timeInHours + " hours!")
        );
    }
}