package dev.mesa.pauseplease.client;

import dev.mesa.pauseplease.client.config.PausePleaseConfig;
import dev.mesa.pauseplease.client.screen.ForcedBreakScreen;
import dev.mesa.pauseplease.client.screen.WaitItOutScreen;
import dev.mesa.pauseplease.client.toast.ToastHandler;
import net.minecraft.client.Minecraft;

public class TimeTracker {
    private final PausePleaseConfig config;

    private long lastTickMillis = System.currentTimeMillis();
    private long nextReminderAtMillis;
    private long lastAutosaveMillis = System.currentTimeMillis();

    public TimeTracker(PausePleaseConfig config) {
        this.config = config;
        recalculateReminderTarget();
    }

    public void tick(Minecraft minecraft) {
        long now = System.currentTimeMillis();
        long delta = Math.max(0L, now - lastTickMillis);
        lastTickMillis = now;

        if (config.isLockedOut()) {
            showForcedBreakScreenIfNeeded(minecraft);
            return;
        }

        // if the player waited out the lockout while the game was open unlock them
        if (config.lockoutUntilEpochMillis != 0L && !config.isLockedOut()) {
            config.resetPlaytimeAfterBreak();
            recalculateReminderTarget();
            return;
        }

        // only count playtime while in world
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }

        // Don't count time while the forced screen is already open.
        if (minecraft.gui.screen() instanceof ForcedBreakScreen) {
            return;
        }

        config.accumulatedPlayMillis += delta;

        if (config.remindersEnabled && config.accumulatedPlayMillis >= nextReminderAtMillis) {
            ToastHandler.showBreakReminder(config.accumulatedPlayMillis);
            recalculateReminderTarget();
            config.save();
        }

        long hardLimitMillis = config.getHardLimitMillis();

        if (config.hardLimitEnabled && config.accumulatedPlayMillis >= hardLimitMillis) {
            config.startLockoutNow();
            showForcedBreakScreenIfNeeded(minecraft);
            return;
        }

        // save every 30 seconds so quitting/relaunching cant reset the timer
        if (now - lastAutosaveMillis >= 30_000L) {
            lastAutosaveMillis = now;
            config.save();
        }
    }

    private void recalculateReminderTarget() {
        long intervalMillis = config.getReminderIntervalMillis();

        long completedIntervals = config.accumulatedPlayMillis / intervalMillis;
        nextReminderAtMillis = (completedIntervals + 1L) * intervalMillis;
    }

    private void showForcedBreakScreenIfNeeded(Minecraft minecraft) {
        if (minecraft.gui.screen() instanceof ForcedBreakScreen || minecraft.gui.screen() instanceof WaitItOutScreen) {
            return;
        }

        minecraft.gui.setScreen(new ForcedBreakScreen(config));
    }
}