package dev.grave.client.modules;

import dev.grave.client.core.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Small set of real, client-side gameplay modules. */
public final class CoreGameplayModules {
    private CoreGameplayModules() {}

    public static final class Sprint extends Module {
        public final BoolSetting omni = add(new BoolSetting("Omni", true));
        public Sprint() { super("Sprint", "Automatically sprint while moving", Category.MOVEMENT, 0); }
        @Override public void onTick(Minecraft mc) {
            if (mc.player == null) return;
            if (omni.get()) {
                if (mc.player.input.forwardImpulse != 0 || mc.player.input.leftImpulse != 0)
                    mc.player.setSprinting(true);
            } else if (mc.player.input.forwardImpulse > 0) mc.player.setSprinting(true);
        }
    }

    public static final class Fullbright extends Module {
        private double previous = 1.0;
        public Fullbright() { super("Fullbright", "Raises gamma while enabled", Category.VISUALS, 0); }
        @Override public void onEnable() {
            Minecraft mc = Minecraft.getInstance();
            previous = mc.options.gamma().get();
            mc.options.gamma().set(16.0);
        }
        @Override public void onDisable() { Minecraft.getInstance().options.gamma().set(previous); }
    }

    public static final class TriggerBot extends Module {
        public final NumberSetting delay = add(new NumberSetting("Cooldown", 0.92, 0.1, 1.0, 0.01));
        public final BoolSetting playersOnly = add(new BoolSetting("Players only", false));
        public TriggerBot() { super("TriggerBot", "Attacks a living target under the crosshair", Category.COMBAT, 0); }
        @Override public void onTick(Minecraft mc) {
            if (mc.player == null || mc.gameMode == null || !(mc.hitResult instanceof EntityHitResult hit)) return;
            if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) return;
            if (playersOnly.get() && !(target instanceof net.minecraft.world.entity.player.Player)) return;
            if (mc.player.getAttackStrengthScale(0.5f) >= delay.get()) {
                mc.gameMode.attack(mc.player, target);
                mc.player.swing(InteractionHand.MAIN_HAND);
            }
        }
    }

    public static final class KillAura extends Module {
        public final NumberSetting range = add(new NumberSetting("Range", 4.2, 1.0, 6.0, 0.1));
        public final NumberSetting delay = add(new NumberSetting("Cooldown", 0.93, 0.1, 1.0, 0.01));
        public final BoolSetting playersOnly = add(new BoolSetting("Players only", true));
        public final ModeSetting rotation = add(new ModeSetting("Rotation", "Server", "Server", "Visual"));
        public KillAura() { super("KillAura", "Finds and attacks the nearest valid living target", Category.COMBAT, 0); }
        @Override public void onTick(Minecraft mc) {
            if (mc.player == null || mc.level == null || mc.gameMode == null) return;
            LivingEntity target = mc.level.getEntitiesOfClass(LivingEntity.class,
                    mc.player.getBoundingBox().inflate(range.get()),
                    e -> e != mc.player && e.isAlive() && e.distanceTo(mc.player) <= range.get()
                            && (!playersOnly.get() || e instanceof net.minecraft.world.entity.player.Player))
                    .stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(mc.player))).orElse(null);
            if (target == null) return;
            Vec3 d = target.getEyePosition().subtract(mc.player.getEyePosition());
            float yaw = (float)(Math.toDegrees(Math.atan2(d.z, d.x)) - 90.0);
            float pitch = (float)-Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x*d.x + d.z*d.z)));
            if ("Server".equals(rotation.get())) {
                mc.player.setYRot(yaw);
                mc.player.setXRot(pitch);
            }
            if (mc.player.getAttackStrengthScale(0.5f) >= delay.get()) {
                mc.gameMode.attack(mc.player, target);
                mc.player.swing(InteractionHand.MAIN_HAND);
            }
        }
    }
}
