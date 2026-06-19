package dev.mesa.pauseplease.client;

import dev.mesa.pauseplease.client.config.PausePleaseConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class PausePleaseClient implements ClientModInitializer {
    public static PausePleaseConfig CONFIG;
    private static TimeTracker TIME_TRACKER;

    @Override
    public void onInitializeClient() {
        CONFIG = PausePleaseConfig.load();
        TIME_TRACKER = new TimeTracker(CONFIG);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            TIME_TRACKER.tick(client);
        });
    }
}