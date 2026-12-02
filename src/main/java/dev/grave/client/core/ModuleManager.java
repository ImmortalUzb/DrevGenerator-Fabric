package dev.grave.client.core;
import dev.grave.client.modules.visual.RangeDisplayModule;import dev.grave.client.modules.visual.TargetInfoModule;
import net.minecraft.client.Minecraft;import java.util.ArrayList;import java.util.List;
public final class ModuleManager {
 private final List<Module> modules=new ArrayList<>();
 public void register(Module m){modules.add(m);}
 public void registerDefaults(){register(new RangeDisplayModule());register(new TargetInfoModule());}
 public void tick(Minecraft c){for(Module m:modules)if(m.enabled())m.onTick(c);}
 public List<Module> all(){return List.copyOf(modules);}
 public List<Module> byCategory(Category c){return modules.stream().filter(m->m.category()==c).toList();}
}