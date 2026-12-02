package dev.grave.client.input;

import dev.grave.client.GraveClient;
import dev.grave.client.core.Module;
import dev.grave.client.gui.ClickGuiScreen;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import java.util.HashSet;
import java.util.Set;

public final class KeybindManager {
    private static final Set<Integer> down = new HashSet<>();
    private static boolean guiWasDown;
    private static Module bindingModule;

    private KeybindManager() {}
    public static void initialize() {}
    public static void beginBinding(Module module) { bindingModule = module; }
    public static boolean isBinding() { return bindingModule != null; }

    public static void tick(Minecraft client) {
        if (client.getWindow() == null) return;
        long window = client.getWindow().handle();
        boolean guiDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (guiDown && !guiWasDown && client.screen == null) client.setScreen(new ClickGuiScreen());
        guiWasDown = guiDown;

        // Never toggle modules while a screen is open; this prevents GUI typing and key capture conflicts.
        if (client.screen != null || bindingModule != null) {
            down.clear();
            return;
        }

        for (Module module : GraveClient.MODULES.all()) {
            int key = module.keyCode();
            if (key == 0) continue;
            boolean pressed = GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
            if (pressed && down.add(key)) module.toggle();
            if (!pressed) down.remove(key);
        }
    }

    public static void acceptBinding(int key) {
        if (bindingModule != null) {
            bindingModule.keyCode(key == GLFW.GLFW_KEY_ESCAPE ? 0 : key);
            bindingModule = null;
            ConfigManagerBridge.save();
        }
    }

    private static final class ConfigManagerBridge {
        static void save() { dev.grave.client.config.ConfigManager.save(); }
    }
}