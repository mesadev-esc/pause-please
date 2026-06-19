package dev.mesa.pauseplease.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class PausePleaseConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("pause-please.json");

    public int reminderIntervalMinutes = 120; // default 2 hours
    public int hardLimitMinutes = 240;        // default 4 hours
    public int lockoutMinutes = 15;           // wait it out duration

    public boolean remindersEnabled = true;
    public boolean hardLimitEnabled = true;

    // persisted anti bypass state
    public long accumulatedPlayMillis = 0L;
    public long lockoutUntilEpochMillis = 0L;

    // debug settings
    public boolean debugFastTimers = false;

    public int debugReminderSeconds = 10;
    public int debugHardLimitSeconds = 20;
    public int debugLockoutSeconds = 10;

    public static PausePleaseConfig load() {
        if (!Files.exists(CONFIG_PATH)) {
            PausePleaseConfig config = new PausePleaseConfig();
            config.save();
            return config;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            PausePleaseConfig config = GSON.fromJson(reader, PausePleaseConfig.class);

            if (config == null) {
                config = new PausePleaseConfig();
            }

            config.sanitize();
            return config;
        } catch (Exception e) {
            System.err.println("[Pause Please] Failed to load config, using defaults.");
            e.printStackTrace();

            PausePleaseConfig config = new PausePleaseConfig();
            config.save();
            return config;
        }
    }

    public void save() {
        sanitize();

        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            System.err.println("[Pause Please] Failed to save config.");
            e.printStackTrace();
        }
    }

    public void resetPlaytimeAfterBreak() {
        accumulatedPlayMillis = 0L;
        lockoutUntilEpochMillis = 0L;
        save();
    }

    public boolean isLockedOut() {
        return System.currentTimeMillis() < lockoutUntilEpochMillis;
    }

    public long getRemainingLockoutMillis() {
        return Math.max(0L, lockoutUntilEpochMillis - System.currentTimeMillis());
    }

    public void startLockoutNow() {
        lockoutUntilEpochMillis = System.currentTimeMillis() + getLockoutMillis();
        save();
    }

    private void sanitize() {
        reminderIntervalMinutes = Math.max(1, reminderIntervalMinutes);
        hardLimitMinutes = Math.max(1, hardLimitMinutes);
        lockoutMinutes = Math.max(1, lockoutMinutes);

        if (hardLimitMinutes < reminderIntervalMinutes) {
            hardLimitMinutes = reminderIntervalMinutes;
        }

        accumulatedPlayMillis = Math.max(0L, accumulatedPlayMillis);
        lockoutUntilEpochMillis = Math.max(0L, lockoutUntilEpochMillis);

        if (!FabricLoader.getInstance().isDevelopmentEnvironment()) {
            debugFastTimers = false;
            debugReminderSeconds = 10;
            debugHardLimitSeconds = 20;
            debugLockoutSeconds = 10;
        }
    }

    public long getReminderIntervalMillis() {
        if (canUseDebugTimers()) {
            return Math.max(1, debugReminderSeconds) * 1000L;
        }

        return Math.max(1, reminderIntervalMinutes) * 60_000L;
    }

    public long getHardLimitMillis() {
        if (canUseDebugTimers()) {
            return Math.max(1, debugHardLimitSeconds) * 1000L;
        }

        return Math.max(1, hardLimitMinutes) * 60_000L;
    }

    public long getLockoutMillis() {
        if (canUseDebugTimers()) {
            return Math.max(1, debugLockoutSeconds) * 1000L;
        }

        return Math.max(1, lockoutMinutes) * 60_000L;
    }

    private boolean canUseDebugTimers() {
        return FabricLoader.getInstance().isDevelopmentEnvironment() && debugFastTimers;
    }
}