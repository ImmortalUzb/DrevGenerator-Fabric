package dev.grave.client.modules.visual;
import dev.grave.client.core.*;
import dev.grave.client.core.Module;
import org.lwjgl.glfw.GLFW;
public final class TargetInfoModule extends Module {
 public final ModeSetting anchor=add(new ModeSetting("Panel position","Right","Left","Right","Top"));
 public final BoolSetting showDistance=add(new BoolSetting("Show distance",true));
 public final BoolSetting showHealth=add(new BoolSetting("Show health",true));
 public TargetInfoModule(){super("Target Info","Configurable target information HUD component.",Category.VISUALS,GLFW.GLFW_KEY_I);}
}