package dev.grave.client.modules.visual;

import dev.grave.client.core.BoolSetting;
import dev.grave.client.core.Category;
import dev.grave.client.core.ModeSetting;
import dev.grave.client.core.Module;
import dev.grave.client.core.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/**
 * Eye-range diagnostic scanner.
 *
 * This module measures target-point distance from the player's eyes and previews
 * the yaw/pitch delta and a bounded smooth step. It does not rotate the camera,
 * send rotation packets, attack entities, or extend interaction reach.
 */
public final class EyeRangeModule extends Module {
    public final NumberSetting eyeRange = add(new NumberSetting("Eye range", 64.0, 1.0, 64.0, 1.0));
    public final ModeSetting targetPoint = add(new ModeSetting("Target point", "Body", "Head", "Body", "Feet"));
    public final NumberSetting maxTurnPerTick = add(new NumberSetting("Preview turn / tick", 8.0, 0.1, 45.0, 0.1));
    public final BoolSetting playersOnly = add(new BoolSetting("Players only", true));
    public final BoolSetting showRotation = add(new BoolSetting("Show rotation preview", true));

    private String targetName = "None";
    private String targetPointName = "Body";
    private double eyeDistance = -1.0;
    private float yawDelta;
    private float pitchDelta;
    private float yawStep;
    private float pitchStep;

    public EyeRangeModule() {
        super("Eye Range", "Scans up to 64 blocks from your eyes and previews target-point rotation; diagnostic only.",
                Category.VISUALS, GLFW.GLFW_KEY_O);
    }

    @Override
    public void onTick(Minecraft client) {
        targetName = "None";
        eyeDistance = -1.0;
        yawDelta = pitchDelta = yawStep = pitchStep = 0.0f;
        if (client.player == null || client.level == null) return;

        Vec3 eyes = client.player.getEyePosition();
        LivingEntity best = null;
        Vec3 bestPoint = null;
        double bestDistance = eyeRange.get();

        for (LivingEntity entity : client.level.getEntitiesOfClass(
                LivingEntity.class,
                client.player.getBoundingBox().inflate(eyeRange.get()),
                e -> e != client.player && e.isAlive() && !e.isRemoved()
                        && (!playersOnly.get() || e instanceof Player))) {
            Vec3 point = pointFor(entity);
            double distance = eyes.distanceTo(point);
            if (distance <= bestDistance) {
                bestDistance = distance;
                best = entity;
                bestPoint = point;
            }
        }

        if (best == null || bestPoint == null) return;
        targetName = best.getName().getString();
        targetPointName = targetPoint.get();
        eyeDistance = bestDistance;

        Vec3 delta = bestPoint.subtract(eyes);
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float desiredYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float desiredPitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
        yawDelta = (float) Mth.wrapDegrees((double) desiredYaw - client.player.getYRot());
        pitchDelta = desiredPitch - client.player.getXRot();

        float maxStep = (float) maxTurnPerTick.get();
        yawStep = clamp(yawDelta, maxStep);
        pitchStep = clamp(pitchDelta, maxStep);
    }

    private Vec3 pointFor(LivingEntity entity) {
        return switch (targetPoint.get()) {
            case "Head" -> entity.getEyePosition();
            case "Feet" -> new Vec3(entity.getX(), entity.getY() + 0.1, entity.getZ());
            default -> entity.getBoundingBox().getCenter();
        };
    }

    private static float clamp(float value, float max) {
        return Math.max(-max, Math.min(max, value));
    }

    public String targetName() { return targetName; }
    public String targetPointName() { return targetPointName; }
    public double eyeDistance() { return eyeDistance; }
    public float yawDelta() { return yawDelta; }
    public float pitchDelta() { return pitchDelta; }
    public float yawStep() { return yawStep; }
    public float pitchStep() { return pitchStep; }
}
