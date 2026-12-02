package dev.grave.client.core;

import dev.grave.client.modules.CoreGameplayModules;
import dev.grave.client.modules.visual.HudInfoModule;
import dev.grave.client.modules.visual.EyeRangeModule;
import dev.grave.client.modules.visual.RangeDisplayModule;
import dev.grave.client.modules.visual.TargetInfoModule;
import net.minecraft.client.Minecraft;
import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private HudInfoModule hudInfo;
    private EyeRangeModule eyeRange;
    public void register(Module module) { modules.add(module); }
    public void registerDefaults() {
        hudInfo = new HudInfoModule();
        register(hudInfo);
        register(new RangeDisplayModule());
        register(new TargetInfoModule());
        eyeRange = new EyeRangeModule();
        register(eyeRange);
        register(new CoreGameplayModules.KillAura());
        register(new CoreGameplayModules.TriggerBot());
        register(new CoreGameplayModules.Sprint());
        register(new CoreGameplayModules.Fullbright());
    }
    public void tick(Minecraft client) {
        for (Module module : modules) if (module.enabled()) module.onTick(client);
    }
    public List<Module> all() { return List.copyOf(modules); }
    public List<Module> byCategory(Category category) {
        return modules.stream().filter(m -> m.category() == category).toList();
    }
    public HudInfoModule hudInfo() { return hudInfo; }
    public EyeRangeModule eyeRange() { return eyeRange; }
}