package dev.grave.client.modules;

import dev.grave.client.core.BoolSetting;
import dev.grave.client.core.Category;
import dev.grave.client.core.ModeSetting;
import dev.grave.client.core.Module;
import dev.grave.client.core.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Core GRAVE gameplay modules.
 *
 * These use the public Minecraft client API only. A truly silent/server-only
 * rotation requires a packet/mixin integration and is intentionally not
 * misrepresented as implemented here.
 */
public final class CoreGameplayModules {
    private CoreGameplayModules() {}

    public static final class Sprint extends Module {
        public final BoolSetting omni = add(new BoolSetting("Omni", true));
        public Sprint() {
            super("Sprint", "Automatically sprint while a movement key is held", Category.MOVEMENT, 0);
        }
        @Override public void onTick(Minecraft mc) {
            if (mc.player == null || mc.options == null) return;
            boolean forward = mc.options.keyUp.isDown();
            boolean backward = mc.options.keyDown.isDown();
            boolean left = mc.options.keyLeft.isDown();
            boolean right = mc.options.keyRight.isDown();
            boolean moving = omni.get()
                    ? forward || backward || left || right
                    : forward;
            if (moving && !mc.player.isCrouching() && mc.player.getFoodData().getFoodLevel() > 6) {
                mc.player.setSprinting(true);
            }
        }
    }

    public static final class Fullbright extends Module {
        private double previousGamma = 1.0;
        public Fullbright() {
            super("Fullbright", "Raises gamma while enabled and restores it when disabled", Category.VISUALS, 0);
        }
        @Override public void onEnable() {
            Minecraft mc = Minecraft.getInstance();
            previousGamma = mc.options.gamma().get();
            mc.options.gamma().set(16.0);
        }
        @Override public void onDisable() {
            Minecraft.getInstance().options.gamma().set(previousGamma);
        }
    }

    public static final class TriggerBot extends Module {
        public final NumberSetting cooldown = add(new NumberSetting("Attack strength", 0.92, 0.1, 1.0, 0.01));
        public final BoolSetting playersOnly = add(new BoolSetting("Players only", false));
        public TriggerBot() {
            super("TriggerBot", "Attacks a valid living entity under the crosshair", Category.COMBAT, 0);
        }
        @Override public void onTick(Minecraft mc) {
            if (mc.player == null || mc.gameMode == null || mc.screen != null) return;
            if (!(mc.hitResult instanceof EntityHitResult hit)) return;
            if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) return;
            if (playersOnly.get() && !(target instanceof net.minecraft.world.entity.player.Player)) return;
            if (mc.player.distanceTo(target) > 4.5f) return;
            if (mc.player.getAttackStrengthScale(0.5f) >= cooldown.get()) {
                mc.gameMode.attack(mc.player, target);
                mc.player.swing(InteractionHand.MAIN_HAND);
            }
        }
    }

    public static final class KillAura extends Module {
        public final NumberSetting range = add(new NumberSetting("Range", 3.8, 1.0, 6.0, 0.1));
        public final NumberSetting attackStrength = add(new NumberSetting("Attack strength", 0.93, 0.1, 1.0, 0.01));
        public final BoolSetting playersOnly = add(new BoolSetting("Players only", true));
        public final BoolSetting rotate = add(new BoolSetting("Rotate to target", true));
        public final ModeSetting rotation = add(new ModeSetting("Rotation", "Visible", "Visible", "Off"));
        public KillAura() {
            super("KillAura", "Selects the nearest valid target in range and attacks on cooldown", Category.COMBAT, 0);
        }
        @Override public void onTick(Minecraft mc) {
            if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) return;
            LivingEntity target = mc.level.getEntitiesOfClass(
                    LivingEntity.class,
                    mc.player.getBoundingBox().inflate(range.get()),
                    entity -> entity != mc.player
                            && entity.isAlive()
                            && !entity.isRemoved()
                            && entity.distanceTo(mc.player) <= range.get()
                            && (!playersOnly.get()
                                || entity instanceof net.minecraft.world.entity.player.Player)
            ).stream().min(java.util.Comparator.comparingDouble(entity ->
                    entity.distanceToSqr(mc.player))).orElse(null);

            if (target == null) return;

            if (rotate.get() && "Visible".equals(rotation.get())) {
                Vec3 delta = target.getEyePosition().subtract(mc.player.getEyePosition());
                double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
                float yaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
                float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
                mc.player.setYRot(yaw);
                mc.player.setXRot(pitch);
            }

            if (mc.player.getAttackStrengthScale(0.5f) >= attackStrength.get()) {
                mc.gameMode.attack(mc.player, target);
                mc.player.swing(InteractionHand.MAIN_HAND);
            }
        }
    }
}
