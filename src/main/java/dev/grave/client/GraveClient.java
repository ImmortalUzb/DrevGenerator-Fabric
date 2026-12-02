package dev.grave.client;

import dev.grave.client.config.ConfigManager;
import dev.grave.client.core.ModuleManager;
import dev.grave.client.input.KeybindManager;
import dev.grave.client.render.HudRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GraveClient implements ClientModInitializer {
    public static final String MOD_ID = "grave";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final ModuleManager MODULES = new ModuleManager();

    @Override
    public void onInitializeClient() {
        MODULES.registerDefaults();
        ConfigManager.load();
        KeybindManager.initialize();
        HudRenderer.initialize();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            KeybindManager.tick(client);
            MODULES.tick(client);
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());
        LOGGER.info("GRAVE Client 0.3.0 initialized");
    }
}