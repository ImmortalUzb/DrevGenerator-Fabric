package dev.grave.client.render;

import dev.grave.client.GraveClient;
import dev.grave.client.modules.visual.HudInfoModule;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class HudRenderer {
    private HudRenderer() {}

    public static void initialize() {
        HudRenderCallback.EVENT.register((graphics, tickCounter) -> render(graphics));
    }

    private static void render(GuiGraphics graphics) {
        HudInfoModule hud = GraveClient.MODULES.hudInfo();
        if (hud == null || !hud.enabled()) return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;

        int alpha = (int) (Math.max(0.10, Math.min(1.0, hud.opacity.get())) * 210);
        int background = (alpha << 24) | 0x101018;
        int white = 0xFFF1ECF7;
        int purple = 0xFFD0A0FF;
        int x = 8;
        int y = 8;
        int lineHeight = 12;
        int line = 0;

        if (hud.watermark.get()) {
            drawLine(graphics, client, x, y + line++ * lineHeight, "GRAVE", purple, background);
        }
        if (hud.fps.get()) {
            drawLine(graphics, client, x, y + line++ * lineHeight,
                    "FPS: " + client.getFps(), white, background);
        }
        if (hud.coordinates.get()) {
            var p = client.player;
            String coords = String.format(java.util.Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                    p.getX(), p.getY(), p.getZ());
            drawLine(graphics, client, x, y + line++ * lineHeight, coords, white, background);
        }
        if (hud.facing.get()) {
            String direction = client.player.getDirection().getName().toUpperCase(java.util.Locale.ROOT);
            drawLine(graphics, client, x, y + line * lineHeight, "FACING: " + direction, white, background);
        }
    }

    private static void drawLine(GuiGraphics graphics, Minecraft client, int x, int y,
                                 String text, int color, int background) {
        int width = client.font.width(text) + 10;
        graphics.fill(x, y, x + width, y + 11, background);
        graphics.drawString(client.font, text, x + 5, y + 2, color, false);
    }
}