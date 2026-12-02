package dev.grave.client.modules.visual;

import dev.grave.client.core.BoolSetting;
import dev.grave.client.core.Category;
import dev.grave.client.core.Module;
import dev.grave.client.core.NumberSetting;
import org.lwjgl.glfw.GLFW;

public final class HudInfoModule extends Module {
    public final BoolSetting watermark = add(new BoolSetting("Watermark", true));
    public final BoolSetting fps = add(new BoolSetting("FPS counter", true));
    public final BoolSetting coordinates = add(new BoolSetting("Coordinates", true));
    public final BoolSetting facing = add(new BoolSetting("Direction", true));
    public final NumberSetting opacity = add(new NumberSetting("Background opacity", 0.65, 0.10, 1.00, 0.05));

    public HudInfoModule() {
        super("HUD Info", "Displays configurable GRAVE, FPS, position and direction overlays.",
              Category.VISUALS, GLFW.GLFW_KEY_H);
    }
}