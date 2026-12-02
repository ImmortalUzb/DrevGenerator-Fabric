package dev.grave.client.gui;

import dev.grave.client.GraveClient;
import dev.grave.client.config.ConfigManager;
import dev.grave.client.core.*;
import dev.grave.client.core.Module;
import dev.grave.client.input.KeybindManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import java.util.List;
import java.util.Locale;

public final class ClickGuiScreen extends Screen {
    private Category category = Category.VISUALS;
    private Module selected;
    private String search = "";
    private boolean searchFocused;
    private boolean dragging;
    private int panelX = -1, panelY = -1, dragOffsetX, dragOffsetY;
    private static final int W = 610, H = 360;

    public ClickGuiScreen() { super(Component.literal("GRAVE")); }

    private int left() { return panelX < 0 ? (width - W) / 2 : panelX; }
    private int top() { return panelY < 0 ? (height - H) / 2 : panelY; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0xB8000000);
        int x = left(), y = top();
        g.fill(x, y, x + W, y + H, 0xF0101016);
        g.fill(x, y, x + W, y + 42, 0xFF19151F);
        g.fill(x, y + 41, x + W, y + 43, 0xFF9A58E8);
        g.drawString(font, "GRAVE", x + 18, y + 15, 0xFFF4EFFF, false);
        g.drawString(font, "CLIENT / 1.21.11", x + W - 142, y + 16, 0xFF9C91A8, false);

        g.fill(x + 150, y + 48, x + 365, y + 68, searchFocused ? 0xFF382747 : 0xFF211D28);
        g.drawString(font, search.isEmpty() ? "Search modules..." : search + (searchFocused ? "_" : ""),
                x + 158, y + 54, searchFocused ? 0xFFEAD9FF : 0xFFAAA3B3, false);

        int sideY = y + 84;
        for (Category c : Category.values()) {
            boolean active = c == category;
            if (active) g.fill(x + 10, sideY - 5, x + 132, sideY + 19, 0xFF30223E);
            g.drawString(font, c.title(), x + 20, sideY + 2,
                    active ? 0xFFD7B5FF : 0xFFAAA3B3, false);
            sideY += 31;
        }

        int listX = x + 150, listY = y + 88;
        g.drawString(font, category.title().toUpperCase(Locale.ROOT), listX, listY - 12, 0xFFB77BFA, false);
        List<Module> visible = visibleModules();
        int row = 0;
        for (Module module : visible) {
            int ry = listY + 12 + row * 39;
            if (ry + 32 > y + H - 28) break;
            g.fill(listX, ry, x + 365, ry + 32,
                    module == selected ? 0xFF352541 : (module.enabled() ? 0xFF29212F : 0xFF1D1B23));
            g.drawString(font, module.name(), listX + 10, ry + 5, 0xFFF1ECF7, false);
            g.drawString(font, module.enabled() ? "ON" : "OFF", x + 328, ry + 5,
                    module.enabled() ? 0xFFB77BFA : 0xFF77717F, false);
            g.drawString(font, module.description(), listX + 10, ry + 18, 0xFF91899B, false);
            row++;
        }
        if (visible.isEmpty()) g.drawString(font, "No modules found", listX + 8, listY + 16, 0xFF9991A2, false);

        int settingsX = x + 390, settingsY = y + 84;
        g.drawString(font, "SETTINGS", settingsX, settingsY - 12, 0xFFB77BFA, false);
        if (selected == null) {
            g.drawString(font, "Right-click a module to edit", settingsX, settingsY + 12, 0xFF9991A2, false);
        } else {
            g.drawString(font, selected.name(), settingsX, settingsY + 8, 0xFFF2EAFB, false);
            g.drawString(font, "Keybind: " + keyName(selected.keyCode()), settingsX, settingsY + 27, 0xFFC3B8D0, false);
            g.drawString(font, KeybindManager.isBinding() ? "Press a key..." : "[Click to bind]",
                    settingsX, settingsY + 42, 0xFF9C75C4, false);
            int settingY = settingsY + 70;
            for (Setting<?> setting : selected.settings()) {
                if (settingY + 25 > y + H - 25) break;
                g.fill(settingsX, settingY - 4, x + W - 16, settingY + 25, 0xFF201D27);
                g.drawString(font, setting.name(), settingsX + 8, settingY + 5, 0xFFE5DFEC, false);
                String value = setting instanceof BoolSetting b ? (b.get() ? "ON" : "OFF")
                        : setting instanceof NumberSetting n ? String.format(Locale.ROOT, "%.2f", n.get())
                        : setting instanceof ModeSetting m ? m.get() : "";
                g.drawString(font, value, x + W - 86, settingY + 5, 0xFFB77BFA, false);
                settingY += 34;
            }
        }
        g.drawString(font, "RIGHT SHIFT / ESC  •  CLOSE", x + 16, y + H - 20, 0xFF77717F, false);
        super.render(g, mx, my, delta);
    }

    private List<Module> visibleModules() {
        String query = search.trim().toLowerCase(Locale.ROOT);
        return GraveClient.MODULES.byCategory(category).stream()
                .filter(m -> query.isEmpty() || m.name().toLowerCase(Locale.ROOT).contains(query)
                        || m.description().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    private String keyName(int key) {
        if (key == 0) return "NONE";
        String name = GLFW.glfwGetKeyName(key, 0);
        return name == null ? "KEY " + key : name.toUpperCase(Locale.ROOT);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int button = event.button();
        if (button != 0 && button != 1) return super.mouseClicked(event, doubleClick);
        int x = left(), y = top();
        if (button == 0 && mx >= x && mx <= x + W && my >= y && my <= y + 42) {
            dragging = true; dragOffsetX = (int) mx - x; dragOffsetY = (int) my - y; return true;
        }
        searchFocused = mx >= x + 150 && mx <= x + 365 && my >= y + 48 && my <= y + 68;
        if (searchFocused) return true;

        int sideY = y + 84;
        for (Category c : Category.values()) {
            if (mx >= x + 10 && mx <= x + 132 && my >= sideY - 5 && my <= sideY + 19) {
                category = c; selected = null; return true;
            }
            sideY += 31;
        }
        int listX = x + 150, listY = y + 100, row = 0;
        for (Module module : visibleModules()) {
            int ry = listY + row * 39;
            if (ry + 32 > y + H - 28) break;
            if (mx >= listX && mx <= x + 365 && my >= ry && my <= ry + 32) {
                if (button == 1) selected = module; else module.toggle();
                ConfigManager.save();
                return true;
            }
            row++;
        }
        if (selected != null) {
            int settingsX = x + 390, settingsY = y + 84;
            if (mx >= settingsX && mx <= x + W - 16 && my >= settingsY + 38 && my <= settingsY + 58) {
                KeybindManager.beginBinding(selected); return true;
            }
            int settingY = settingsY + 66;
            for (Setting<?> setting : selected.settings()) {
                if (my >= settingY && my <= settingY + 29 && mx >= settingsX && mx <= x + W - 16) {
                    if (setting instanceof BoolSetting b) b.set(!b.get());
                    else if (setting instanceof NumberSetting n) {
                        if (mx < x + W - 70) n.decrease(); else n.increase();
                    } else if (setting instanceof ModeSetting m) m.cycle();
                    ConfigManager.save();
                    return true;
                }
                settingY += 34;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        double mx = event.x(), my = event.y();
        int button = event.button();
        if (dragging && button == 0) {
            panelX = Math.max(0, Math.min(width - W, (int) mx - dragOffsetX));
            panelY = Math.max(0, Math.min(height - H, (int) my - dragOffsetY));
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        int button = event.button();
        if (button == 0) dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        char character = (char) event.codepoint();
        if (searchFocused && !Character.isISOControl(character) && search.length() < 32) {
            search += character;
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (KeybindManager.isBinding()) {
            KeybindManager.acceptBinding(keyCode);
            return true;
        }
        if (searchFocused && keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            onClose(); return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        ConfigManager.save();
        super.onClose();
    }

    @Override public boolean isPauseScreen() { return false; }
}