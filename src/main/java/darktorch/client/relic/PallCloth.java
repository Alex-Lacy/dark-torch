package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.mixin.client.LivingEntityRendererAccessor;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import org.joml.Vector3f;

/**
 * The Coverer's Pall, thrown over something: grey cloth in the shape of what is under it, with the ground's colour round its hem. Make one with
 * {@link #over} at the throw and keep it for as long as it lies there.
 */
public final class PallCloth {
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/pall.png");
    /** How long it takes to come down, in ticks. */
    public static final float DOWN = 12;

    private final PallDrape cloth;

    private PallCloth(float wide, float high, float[] tops) {
        cloth = new PallDrape(wide, high, tops);
        // It falls faster than it's shown, so it can be drawn from the next frame on.
        CompletableFuture.runAsync(cloth::fall, Util.backgroundExecutor());
    }

    /** Thrown over this creature, as it stands now. */
    public static PallCloth over(LivingEntity under) {
        float wide = Mth.clamp(under.getBbWidth(), 0.3f, 4), high = Mth.clamp(under.getBbHeight(), 0.3f, 5);
        float[] tops = new float[PallDrape.CELLS * PallDrape.CELLS];
        if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(under) instanceof LivingEntityRenderer<?, ?, ?> r) measure(r, under, tops);
        else for (float x = -wide / 2; x <= wide / 2; x += PallDrape.CELL) for (float z = -wide / 2; z <= wide / 2; z += PallDrape.CELL) top(tops, new Vector3f(x, high, z));
        return new PallCloth(wide, high, tops);
    }

    /** From this age on what is under it shouldn't be drawn. It's all covered by then, and the cloth sinks in where its arms were. */
    public boolean hides(float age) {
        return cloth.done > PallDrape.HID && age >= PallDrape.WHEN[PallDrape.HID];
    }

    /** Its height square by square, from its own model in the pose it's in, with what it holds. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void measure(LivingEntityRenderer renderer, LivingEntity under, float[] tops) {
        LivingEntityRenderState state = (LivingEntityRenderState) renderer.createRenderState(under, 1);
        PoseStack stack = new PoseStack();
        // As it's drawn, but with its body facing +z.
        stack.scale(state.scale, state.scale, state.scale);
        stack.rotate(Axis.YP.rotationDegrees(180));
        stack.scale(-1, -1, 1);
        ((LivingEntityRendererAccessor) renderer).darktorch$scale(state, stack);
        stack.translate(0, -1.501f, 0);
        EntityModel model = renderer.getModel();
        model.setupAnim(state);
        model.root().visit(stack, (pose, path, n, cube) -> block(tops, pose, cube.minX / 16, cube.minY / 16, cube.minZ / 16, cube.maxX / 16, cube.maxY / 16, cube.maxZ / 16));
        if (state instanceof ArmedEntityRenderState armed && model instanceof ArmedModel hands) for (HumanoidArm arm : HumanoidArm.values()) {
            var item = arm == HumanoidArm.RIGHT ? armed.rightHandItemState : armed.leftHandItemState;
            if (item.isEmpty()) continue;
            stack.pushPose();
            hands.translateToHand(armed, arm, stack);
            stack.rotate(Axis.XP.rotationDegrees(-90));
            stack.rotate(Axis.YP.rotationDegrees(180));
            stack.translate((arm == HumanoidArm.RIGHT ? 1 : -1) / 16f, 0.125f, -0.625f);
            var b = item.getModelBoundingBox();
            block(tops, stack.last(), (float) b.minX, (float) b.minY, (float) b.minZ, (float) b.maxX, (float) b.maxY, (float) b.maxZ);
            stack.popPose();
        }
    }

    private static void block(float[] tops, PoseStack.Pose pose, float x, float y, float z, float ex, float ey, float ez) {
        int nx = steps(ex - x), ny = steps(ey - y), nz = steps(ez - z);
        for (int i = 0; i <= nx; i++) for (int j = 0; j <= ny; j++) for (int k = 0; k <= nz; k++) {
            if (i % nx != 0 && j % ny != 0 && k % nz != 0) continue;
            top(tops, pose.pose().transformPosition(new Vector3f(Mth.lerp((float) i / nx, x, ex), Mth.lerp((float) j / ny, y, ey), Mth.lerp((float) k / nz, z, ez))));
        }
    }

    private static int steps(float far) {
        return Math.clamp((int) Math.ceil(far / 0.08f), 1, 60);
    }

    private static void top(float[] tops, Vector3f p) {
        int c = Math.round(p.x / PallDrape.CELL) + PallDrape.CELLS / 2, r = Math.round(p.z / PallDrape.CELL) + PallDrape.CELLS / 2;
        if (c >= 0 && r >= 0 && c < PallDrape.CELLS && r < PallDrape.CELLS) tops[r * PallDrape.CELLS + c] = Math.max(tops[r * PallDrape.CELLS + c], p.y);
    }

    /** The colour of the ground there, for the hem. */
    public static int ground(ClientLevel level, BlockPos under) {
        // (Grass wears its country's colour, which its map colour doesn't know.)
        if (level.getBlockState(under).is(Blocks.GRASS_BLOCK)) return BiomeColors.getAverageGrassColor(level, under) | 0xFF000000;
        return level.getBlockState(under).getMapColor(level, under).col | 0xFF000000;
    }

    /**
     * Draws it with its middle at the pose, on the ground, facing +z the way the creature's body did when it was thrown. {@code age}: ticks since
     * then. False in the first moment, before there is anything to draw.
     */
    public boolean draw(PoseStack stack, SubmitNodeCollector collector, float age, int light, int ground) {
        int done = cloth.done;
        if (done < 2) return false;
        age = Mth.clamp(age, 0, DOWN);
        int f = 0;
        while (f < done - 2 && PallDrape.WHEN[f + 1] <= age) f++;
        float part = Math.min(1, (age - PallDrape.WHEN[f]) / (PallDrape.WHEN[f + 1] - PallDrape.WHEN[f]));
        float[] a = cloth.falls[f], b = cloth.falls[f + 1];
        int n = PallDrape.N;
        Vector3f[] p = new Vector3f[n * n];
        int[] tint = new int[n * n];
        for (int i = 0; i < p.length; i++) {
            p[i] = new Vector3f(Mth.lerp(part, a[i * 3], b[i * 3]), Mth.lerp(part, a[i * 3 + 1], b[i * 3 + 1]), Mth.lerp(part, a[i * 3 + 2], b[i * 3 + 2]));
            int hem = Math.min(Math.min(i % n, n - 1 - i % n), Math.min(i / n, n - 1 - i / n));
            // Damp along the hem, and with the ground's dirt on whatever lies on it.
            int cloths = ARGB.colorFromFloat(1, 0.9f - 0.13f * Math.max(0, 3 - hem), 0.9f - 0.12f * Math.max(0, 3 - hem), 0.92f - 0.09f * Math.max(0, 3 - hem));
            tint[i] = ARGB.srgbLerp(0.55f * Mth.clamp(1 - (p[i].y - 0.02f) / 0.2f, 0, 1), cloths, ground);
        }
        collector.submitCustomGeometry(stack, RenderTypes.entityCutout(SKIN), (pose, out) -> {
            for (int r = 0; r < n - 1; r++) for (int c = 0; c < n - 1; c++) {
                int i = r * n + c;
                int[] four = {i, i + n, i + n + 1, i + 1};
                Vector3f normal = new Vector3f(p[four[2]]).sub(p[four[0]]).cross(new Vector3f(p[four[3]]).sub(p[four[1]]));
                if (normal.lengthSquared() < 1e-10f) continue;
                normal.normalize();
                // One flat shade a piece, like everything else in the game.
                int shade = tint[i];
                for (int face = 1; face >= -1; face -= 2) for (int k = 0; k < 4; k++) {
                    int q = four[face > 0 ? k : 3 - k];
                    corner(pose, out, p[q], shade, (q % n) / (float) (n - 1), (q / n) / (float) (n - 1), normal, face, light);
                }
            }
        });
        return true;
    }

    private static void corner(PoseStack.Pose pose, VertexConsumer out, Vector3f at, int colour, float u, float v, Vector3f n, int face, int light) {
        out.addVertex(pose, at.x + n.x * face * 0.002f, at.y + n.y * face * 0.002f, at.z + n.z * face * 0.002f).setColor(colour).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, n.x * face, n.y * face, n.z * face);
    }
}
