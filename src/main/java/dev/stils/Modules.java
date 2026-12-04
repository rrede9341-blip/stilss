package dev.stils;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayDeque;
import java.util.Deque;

final class RotationMath {
    static float[] toTarget(PlayerEntity player, Vec3d point) {
        Vec3d eyes = player.getEyePos();
        double dx = point.x - eyes.x;
        double dy = point.y - eyes.y;
        double dz = point.z - eyes.z;
        double distXZ = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, distXZ)));
        return new float[]{yaw, MathHelper.clamp(pitch, -90f, 90f)};
    }
}

class KillAura extends Module {
    private final NumberSetting range = register(new NumberSetting("Range", 3.4, 2.0, 6.0, 0.1));
    private final NumberSetting fov = register(new NumberSetting("FOV", 110.0, 15.0, 360.0, 5.0));
    private final BoolSetting aimAtTarget = register(new BoolSetting("Aim At Target", true));
    private final BoolSetting playersOnly = register(new BoolSetting("Players Only", true));
    static LivingEntity currentTarget;

    KillAura() { super("KillAura", Category.COMBAT, false); }

    @Override
    public void onTick(MinecraftClient client) {
        currentTarget = null;
        if (client.player == null || client.world == null || client.interactionManager == null) return;

        LivingEntity best = null;
        double bestDist = range.getValue();

        for (Entity e : client.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || e == client.player || !le.isAlive()) continue;
            if (playersOnly.getValue() && !(le instanceof PlayerEntity)) continue;
            double d = client.player.distanceTo(le);
            if (d > range.getValue()) continue;

            float[] rot = RotationMath.toTarget(client.player, le.getBoundingBox().getCenter());
            double diff = Math.abs(MathHelper.wrapDegrees(rot[0] - client.player.getYaw()));
            if (diff <= fov.getValue() / 2.0 && d < bestDist) {
                bestDist = d;
                best = le;
            }
        }

        currentTarget = best;
        if (best == null) return;

        if (aimAtTarget.getValue()) {
            float[] rot = RotationMath.toTarget(client.player, best.getBoundingBox().getCenter());
            client.player.setYaw(rot[0]);
            client.player.setPitch(rot[1]);
        }

        if (client.player.getAttackCooldownProgress(0.5f) >= 1.0f) {
            client.interactionManager.attackEntity(client.player, best);
            client.player.swingHand(Hand.MAIN_HAND);
            if (WorldVisuals.HIT_EFFECTS.getValue()) {
                Vec3d p = best.getBoundingBox().getCenter();
                client.world.addParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, 0.0, 0.08, 0.0);
                client.world.addParticle(ParticleTypes.ENCHANT, p.x, p.y, p.z, 0.0, 0.05, 0.0);
            }
        }
    }
}

class TriggerBot extends Module {
    private final NumberSetting delayMs = register(new NumberSetting("Delay (ms)", 60.0, 0.0, 300.0, 5.0));
    private long lastAttack = 0L;

    TriggerBot() { super("TriggerBot", Category.COMBAT, false); }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null || client.world == null) return;
        if (!(client.crosshairTarget instanceof EntityHitResult ehr)) return;
        if (!(ehr.getEntity() instanceof LivingEntity target) || !target.isAlive()) return;
        if (client.player.getAttackCooldownProgress(0.5f) < 1.0f) return;

        long now = System.currentTimeMillis();
        if (now - lastAttack < delayMs.getValue().longValue()) return;

        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);
        lastAttack = now;
    }
}

class AimAssist extends Module {
    private final NumberSetting smooth = register(new NumberSetting("Smooth", 0.22, 0.02, 1.0, 0.01));
    private final NumberSetting fov = register(new NumberSetting("FOV", 70.0, 10.0, 180.0, 5.0));
    private final NumberSetting range = register(new NumberSetting("Range", 4.5, 2.0, 8.0, 0.1));

    AimAssist() { super("AimAssist", Category.COMBAT, false); }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.currentScreen != null) return;

        LivingEntity target = null;
        double minAngle = fov.getValue() / 2.0;

        for (Entity e : client.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || e == client.player || !le.isAlive()) continue;
            if (client.player.distanceTo(le) > range.getValue()) continue;
            float[] rot = RotationMath.toTarget(client.player, le.getEyePos());
            double deltaYaw = Math.abs(MathHelper.wrapDegrees(rot[0] - client.player.getYaw()));
            if (deltaYaw < minAngle) {
                minAngle = deltaYaw;
                target = le;
            }
        }

        if (target != null) {
            float[] rot = RotationMath.toTarget(client.player, target.getEyePos());
            float dy = MathHelper.wrapDegrees(rot[0] - client.player.getYaw());
            float dp = rot[1] - client.player.getPitch();
            double s = smooth.getValue();
            client.player.setYaw((float) (client.player.getYaw() + dy * s));
            client.player.setPitch((float) (client.player.getPitch() + dp * s));
        }
    }
}

class AntiAim extends Module {
    private final NumberSetting spinSpeed = register(new NumberSetting("Spin Speed", 20.0, 1.0, 60.0, 1.0));
    private final NumberSetting pitchDown = register(new NumberSetting("Pitch Down", 89.0, 45.0, 90.0, 1.0));
    private final BoolSetting thirdPerson = register(new BoolSetting("3rd Person", true));
    private Perspective savedPerspective;

    AntiAim() { super("AntiAim", Category.MOVEMENT, false); }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.player == null) return;

        if (thirdPerson.getValue() && client.options.getPerspective() == Perspective.FIRST_PERSON) {
            savedPerspective = Perspective.FIRST_PERSON;
            client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        }

        float yaw = client.player.getYaw() + spinSpeed.getValue().floatValue();
        if (yaw > 180f) yaw -= 360f;

        client.player.setYaw(yaw);
        client.player.setPitch(pitchDown.getValue().floatValue());
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        MinecraftClient client = MinecraftClient.getInstance();
        if (!enabled && client != null && savedPerspective != null) {
            client.options.setPerspective(savedPerspective);
            savedPerspective = null;
        }
    }
}

class KnifeVisuals extends Module {
    static final ChoiceSetting MODEL = new ChoiceSetting("Knife Model", "Butterfly", "M9 Bayonet", "Karambit");
    static final NumberSetting SCALE = new NumberSetting("Scale", 1.2, 0.5, 2.0, 0.05);
    static final BoolSetting SPIN_INSPECT = new BoolSetting("Spin Inspect", true);

    KnifeVisuals() {
        super("Knife Models", Category.VISUALS, false);
        register(MODEL);
        register(SCALE);
        register(SPIN_INSPECT);
    }
}

class WorldVisuals extends Module {
    static final BoolSetting TARGET_RING = new BoolSetting("Target Ring", true);
    static final BoolSetting TRAILS = new BoolSetting("Trails", true);
    static final BoolSetting HIT_EFFECTS = new BoolSetting("Hit Particles", true);
    static final BoolSetting CUSTOM_FOG = new BoolSetting("Custom Fog", true);
    static final SwatchSetting COLOR = new SwatchSetting("Accent Color", 0xFF38BDF8);

    private final Deque<Vec3d> trailPoints = new ArrayDeque<>();

    WorldVisuals() {
        super("Visuals", Category.VISUALS, true);
        register(TARGET_RING);
        register(TRAILS);
        register(HIT_EFFECTS);
        register(CUSTOM_FOG);
        register(COLOR);
    }

    @Override
    public void onTick(MinecraftClient client) {
        StilsMod.INSTANCE.setThemeColor(COLOR.getValue());
        if (client.player != null && TRAILS.getValue()) {
            trailPoints.addLast(client.player.getPos().add(0, 0.15, 0));
            while (trailPoints.size() > 24) {
                trailPoints.removeFirst();
            }
        }
    }

    @Override
    public void onWorldRender(WorldRenderContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        MatrixStack matrices = ctx.matrixStack();
        if (matrices == null) return;

        Vec3d cam = ctx.camera().getPos();
        int argb = COLOR.getValue();
        float r = ((argb >> 16) & 0xFF) / 255f;
        float g = ((argb >> 8) & 0xFF) / 255f;
        float b = (argb & 0xFF) / 255f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        if (TRAILS.getValue() && trailPoints.size() > 1) {
            matrices.push();
            matrices.translate(-cam.x, -cam.y, -cam.z);
            Matrix4f mat = matrices.peek().getPositionMatrix();
            Tessellator tess = Tessellator.getInstance();
            BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
            for (Vec3d pt : trailPoints) {
                buf.vertex(mat, (float) pt.x, (float) pt.y, (float) pt.z).color(r, g, b, 0.85f);
            }
            BufferRenderer.drawWithGlobalProgram(buf.end());
            matrices.pop();
        }

        if (TARGET_RING.getValue() && KillAura.currentTarget != null) {
            LivingEntity t = KillAura.currentTarget;
            double tx = MathHelper.lerp(ctx.tickDelta(), t.prevX, t.getX()) - cam.x;
            double ty = MathHelper.lerp(ctx.tickDelta(), t.prevY, t.getY()) - cam.y + 0.12;
            double tz = MathHelper.lerp(ctx.tickDelta(), t.prevZ, t.getZ()) - cam.z;

            matrices.push();
            matrices.translate(tx, ty, tz);
            Matrix4f mat = matrices.peek().getPositionMatrix();
            Tessellator tess = Tessellator.getInstance();
            BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);

            int segments = 48;
            float radius = t.getWidth() * 0.9f;
            for (int i = 0; i <= segments; i++) {
                double angle = (i / (double) segments) * Math.PI * 2.0;
                float vx = (float) (Math.cos(angle) * radius);
                float vz = (float) (Math.sin(angle) * radius);
                buf.vertex(mat, vx, 0f, vz).color(r, g, b, 1.0f);
            }
            BufferRenderer.drawWithGlobalProgram(buf.end());
            matrices.pop();
        }

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
