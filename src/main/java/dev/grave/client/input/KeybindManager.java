package dev.grave.client.input;
import dev.grave.client.GraveClient;import dev.grave.client.core.Module;import dev.grave.client.gui.ClickGuiScreen;
import net.minecraft.client.Minecraft;import org.lwjgl.glfw.GLFW;import java.util.HashSet;import java.util.Set;
public final class KeybindManager {
 private static final Set<Integer> down=new HashSet<>();private static boolean guiWasDown;private static Module bindingModule;
 private KeybindManager(){} public static void initialize(){}
 public static void beginBinding(Module m){bindingModule=m;} public static boolean isBinding(){return bindingModule!=null;}
 public static void tick(Minecraft c){
  if(c.getWindow()==null)return;long w=c.getWindow().handle();
  boolean gui=GLFW.glfwGetKey(w,GLFW.GLFW_KEY_RIGHT_SHIFT)==GLFW.GLFW_PRESS;
  if(gui&&!guiWasDown&&c.screen==null)c.setScreen(new ClickGuiScreen());guiWasDown=gui;
  for(Module m:GraveClient.MODULES.all()){int k=m.keyCode();if(k==0)continue;boolean p=GLFW.glfwGetKey(w,k)==GLFW.GLFW_PRESS;if(p&&down.add(k))m.toggle();if(!p)down.remove(k);}
 }
 public static void acceptBinding(int key){if(bindingModule!=null){bindingModule.keyCode(key==GLFW.GLFW_KEY_ESCAPE?0:key);bindingModule=null;}}
}