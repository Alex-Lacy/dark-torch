package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Blocks;
import org.joml.Vector3f;

/** The Coverer's Pall, lying over something: grey cloth in the shape of what is under it, with the ground's colour round its hem. */
public final class PallCloth {
    private PallCloth() {}

    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/pall.png");
    /** How long it takes to come down, in ticks. */
    public static final float DOWN = 12;
    /** From this age on what is under it shouldn't be drawn, for raised arms would come through. */
    public static final float COVERS = 4;

    /** By size, in tenths of a block. There are only as many as there are sizes of mob. */
    private static final Map<Long, CompletableFuture<PallDrape>> CUT = new ConcurrentHashMap<>();

    /** Works a size out ahead of time, in the background. Safe to call again. */
    public static CompletableFuture<PallDrape> ready(float wide, float high) {
        int w = Mth.clamp(Math.round(wide * 10), 3, 40), h = Mth.clamp(Math.round(high * 10), 3, 50);
        return CUT.computeIfAbsent((long) w << 32 | h, k -> CompletableFuture.supplyAsync(() -> new PallDrape(w / 10f, h / 10f), Util.backgroundExecutor()));
    }

    /** The colour of the ground there, for the hem. */
    public static int ground(ClientLevel level, BlockPos under) {
        // (Grass wears its country's colour, which its map colour doesn't know.)
        if (level.getBlockState(under).is(Blocks.GRASS_BLOCK)) return BiomeColors.getAverageGrassColor(level, under) | 0xFF000000;
        return level.getBlockState(under).getMapColor(level, under).col | 0xFF000000;
    }

    /**
     * Draws it with its middle at the pose, on the ground, facing +z. {@code wide} and {@code high}: what's under it. {@code age}: ticks since it was
     * thrown over. False until its shape is known, which takes about half a second the first time a size is met; until then draw what's under it.
     */
    public static boolean draw(PoseStack stack, SubmitNodeCollector collector, float wide, float high, float age, int light, int ground) {
        PallDrape cloth = ready(wide, high).getNow(null);
        if (cloth == null) return false;
        float at = Mth.clamp(age / DOWN, 0, 1) * (cloth.falls.length - 1);
        int f = Math.min((int) at, cloth.falls.length - 2);
        float part = at - f;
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
