package dev.grave.client.modules.visual;
import dev.grave.client.core.*;
import dev.grave.client.core.Module;
import org.lwjgl.glfw.GLFW;
public final class RangeDisplayModule extends Module {
 public final NumberSetting displayRange=add(new NumberSetting("Eye display range",32,1,64,1));
 public final BoolSetting showPlayers=add(new BoolSetting("Players",true));
 public final BoolSetting showMobs=add(new BoolSetting("Mobs",false));
 public RangeDisplayModule(){super("Range Display","Visual-only range indicator; does not extend interaction reach.",Category.VISUALS,GLFW.GLFW_KEY_R);}
}