package dev.grave.client.core;
import net.minecraft.client.Minecraft;
import java.util.ArrayList;import java.util.List;
public abstract class Module {
 private final String name,description;private final Category category;private boolean enabled;private int keyCode;private final List<Setting<?>> settings=new ArrayList<>();
 protected Module(String name,String description,Category category,int keyCode){this.name=name;this.description=description;this.category=category;this.keyCode=keyCode;}
 public final void toggle(){setEnabled(!enabled);} public final void setEnabled(boolean v){if(enabled==v)return;enabled=v;if(v)onEnable();else onDisable();}
 public void onEnable(){} public void onDisable(){} public void onTick(Minecraft client){}
 protected <T extends Setting<?>> T add(T s){settings.add(s);return s;}
 public String name(){return name;} public String description(){return description;} public Category category(){return category;}
 public boolean enabled(){return enabled;} public int keyCode(){return keyCode;} public void keyCode(int v){keyCode=v;}
 public List<Setting<?>> settings(){return List.copyOf(settings);}
}