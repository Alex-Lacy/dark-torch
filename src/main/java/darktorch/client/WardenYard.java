package darktorch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.warden.GraveWarden;
import darktorch.warden.StandingScythe;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What the Grave Warden lays over its graveyard: the crescent its gathering will cross, the pale curtain on the fence, and at the end its scythe. */
final class WardenYard {
    private WardenYard() {}

    private static final Identifier CRESCENT = DarkTorchMod.id("textures/entity/binah/warden_crescent.png"), CURTAIN = DarkTorchMod.id("textures/entity/binah/warden_curtain.png");
    private static final float LIFT = 0.05f;
    private static final int ARC = 14;
    /** The curtain's picture covers this many blocks each way. */
    private static final float TILE = 4;

    /** The crescent out past you, from which the blade will be drawn back. It is drawn round where he stands, in front of him. */
    static void crescent(PoseStack pose, SubmitNodeCollector collector, float yaw, float age) {
        if (age >= GraveWarden.GATHER_WARN + 2) return;
        float near = Math.min(1, age / GraveWarden.GATHER_WARN), alpha = Math.min(1, age / 4) * (0.55f + 0.45f * near * near) * Math.clamp((GraveWarden.GATHER_WARN + 2 - age) / 2, 0, 1);
        Vec3 f = Vec3.directionFromRotation(0, yaw);
        float in = (float) GraveWarden.GATHER_INNER, out = (float) GraveWarden.GATHER_REACH, spread = (float) GraveWarden.GATHER_SPREAD;
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(CRESCENT), (p, to) -> {
            for (int k = 0; k < ARC; k++) {
                float u0 = (float) k / ARC, u1 = (k + 1f) / ARC;
                Vec3 a = f.yRot((u0 * 2 - 1) * spread), b = f.yRot((u1 * 2 - 1) * spread);
                corner(p, to, a.x * out, LIFT, a.z * out, u0, 0, alpha);
                corner(p, to, a.x * in, LIFT, a.z * in, u0, 1, alpha);
                corner(p, to, b.x * in, LIFT, b.z * in, u1, 1, alpha);
                corner(p, to, b.x * out, LIFT, b.z * out, u1, 0, alpha);
            }
        });
    }

    /** From the fence to the height past which you're outside it. {@code yard} is measured from where the pose stands. */
    static void curtain(PoseStack pose, SubmitNodeCollector collector, AABB yard, float age, float alpha) {
        if (alpha <= 0) return;
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(CURTAIN), (p, out) -> {
            side(p, out, yard, yard.minX, yard.minZ, 1, 0, yard.getXsize(), age, alpha);
            side(p, out, yard, yard.minX, yard.maxZ, 1, 0, yard.getXsize(), age, alpha);
            side(p, out, yard, yard.minX, yard.minZ, 0, 1, yard.getZsize(), age, alpha);
            side(p, out, yard, yard.maxX, yard.minZ, 0, 1, yard.getZsize(), age, alpha);
        });
    }

    private static void side(PoseStack.Pose p, VertexConsumer out, AABB yard, double x, double z, int dx, int dz, double length, float age, float alpha) {
        double high = yard.getYsize();
        for (double at = 0; at < length; at += TILE) {
            double run = Math.min(TILE, length - at);
            // It hangs, and sways a little.
            double sway0 = 0.12 * Mth.sin((float) (at * 0.5 + age * 0.05)), sway1 = 0.12 * Mth.sin((float) ((at + run) * 0.5 + age * 0.05));
            double x0 = x + dx * at + dz * sway0, z0 = z + dz * at + dx * sway0, x1 = x + dx * (at + run) + dz * sway1, z1 = z + dz * (at + run) + dx * sway1;
            float u = (float) (run / TILE);
            corner(p, out, x0, yard.minY, z0, 0, 1, alpha);
            corner(p, out, x0, yard.minY + high, z0, 0, 0, alpha);
            corner(p, out, x1, yard.minY + high, z1, u, 0, alpha);
            corner(p, out, x1, yard.minY, z1, u, 1, alpha);
        }
    }

    private static void corner(PoseStack.Pose p, VertexConsumer out, double x, double y, double z, float u, float v, float alpha) {
        out.addVertex(p, (float) x, (float) y, (float) z).setColor(1f, 1f, 1f, alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0);
    }

    // ---- The scythe left standing ----

    static final class StandingState extends BlockEntityRenderState {
        float up, turn;
    }

    /** The Warden's own scythe, its blade sunk in the earth and its pole leaning up out of it. */
    static final class Standing implements BlockEntityRenderer<StandingScythe.Standing, StandingState> {
        /** How far the pole leans, and how high its head stands over the ground, in pixels. */
        private static final float LEAN = -50, HEAD = 10;
        private final ModelPart scythe;

        Standing(ModelPart warden) {
            scythe = warden.createPartLookup().apply("scythe");
            scythe.setPos(0, 0, 0);
            scythe.setRotation(0, 0, 0);
        }

        @Override public StandingState createRenderState() { return new StandingState(); }

        @Override
        public void extractRenderState(StandingScythe.Standing s, StandingState state, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
            BlockEntityRenderer.super.extractRenderState(s, state, partial, camera, breaking);
            float left = StandingScythe.FALL - (s.getLevel().getGameTime() - s.fell + partial);
            state.up = left > 0 ? left * 2.5f : 0;
            // It quivers where it struck.
            state.turn = left <= 0 && left > -16 ? Mth.sin(left * 2) * 3 * (1 + left / 16) : 0;
        }

        @Override
        public void submit(StandingState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            pose.translate(0.5, state.up + HEAD / 16, 0.5);
            // The pole's head is down, and the blade with it.
            pose.rotateDegrees(Axis.XP, LEAN + state.turn);
            pose.translate(0, 46 / 16f, 0);
            collector.submitModelPart(scythe, pose, RenderTypes.entityCutout(GraveWardenRenderer.SKIN), state.lightCoords, OverlayTexture.NO_OVERLAY, null);
            collector.order(1).submitModelPart(scythe, pose, RenderTypes.entityTranslucentEmissive(GraveWardenRenderer.GLOW), state.lightCoords, OverlayTexture.NO_OVERLAY, null);
            pose.popPose();
        }

        /** To be seen from a long way off. */
        @Override public int getViewDistance() { return 192; }
        @Override public AABB getRenderBoundingBox(StandingScythe.Standing s) { return new AABB(s.getBlockPos()).inflate(3, 4, 3).expandTowards(0, StandingScythe.FALL * 2.5, 0); }
    }
}
