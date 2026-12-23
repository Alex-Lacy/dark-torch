package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.abyss.GreatSword;
import darktorch.abyss.GreatSwordBlock;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws a giant's sword in one piece, with edges that come to a line and no steps in them. */
final class GreatSwordRenderer implements BlockEntityRenderer<GreatSwordBlock.Root, GreatSwordRenderer.State> {
    /** One sheet for each skin: steel on the left, 64 pixels across from the edge inwards and 128 along; brass and leather on the right. */
    private static final RenderType[] SKINS = {skin("steel"), skin("bloody"), skin("rusted")};
    private static final float SHEET = 128, PIXELS = 16;
    /** How much steel one sheet covers before it repeats, in blocks. */
    private static final double TILE = 8;
    /** How much of the blade's width the flat middle takes up. */
    private static final double FLAT = 0.42;

    static final class State extends BlockEntityRenderState {
        @Nullable Mesh mesh;
        RenderType skin = SKINS[0];
    }

    private static RenderType skin(String name) {
        return RenderTypes.entityCutoutCull(DarkTorchMod.id("textures/entity/gevurah/great_sword_" + name + ".png"));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(GreatSwordBlock.Root root, State state, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(root, state, partial, camera, breaking);
        GreatSword sword = root.sword();
        state.mesh = sword == null ? null : root.drawn instanceof Mesh m ? m : new Mesh(sword);
        root.drawn = state.mesh;
        if (sword != null) state.skin = SKINS[sword.skin()];
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Mesh mesh = state.mesh;
        int light = state.lightCoords;
        if (mesh != null) collector.submitCustomGeometry(pose, state.skin, (p, out) -> mesh.draw(p, out, light));
    }

    /** A sword's worth of distance for every block it's long, so that nothing visibly pops in. */
    @Override
    public boolean shouldRender(GreatSwordBlock.Root root, Vec3 camera) {
        double far = root.sword() == null ? 0 : 72 + root.sword().blade() * 14;
        return Vec3.atCenterOf(root.getBlockPos()).closerThan(camera, far);
    }

    @Override
    public int getViewDistance() {
        return 512;
    }

    @Override
    public AABB getRenderBoundingBox(GreatSwordBlock.Root root) {
        BlockPos at = root.getBlockPos();
        return root.sword() == null ? new AABB(at) : root.sword().bounds().move(at);
    }

    /** Its corners, worked out once: place, picture and slope for each. */
    private static final class Mesh {
        private float[] v = new float[1024];
        private int n;

        Mesh(GreatSword s) {
            Vec3 side = s.side(), face = s.face();
            double end = Math.min(s.to(), s.blade()), start = s.from(), step = s.wavy() ? Math.max(0.22, s.wide() * (s.style() == GreatSword.Style.SAW ? 0.75 : 0.4)) : TILE, tip = Math.min(end, s.wide() * 2.6);
            boolean broken = s.to() < s.blade();
            // Up the point in one short length, and then as long a length as the shape allows.
            for (double t = start; t < end - 1e-4; ) {
                double next = Math.min(end, t < tip - 1e-4 && !s.wavy() ? tip : Math.min(t + step, (Math.floor(t / TILE + 1e-6) + 1) * TILE));
                length(s, side, face, t, next, broken && next == end);
                t = next;
            }
            if (s.to() < s.whole()) return;
            double b = s.blade(), g = s.guard(), span = s.span(), hand = s.hand(), knob = s.knob(), top = b + g + s.grip();
            int metal = s.brass() ? 0 : 1;
            box(s, side, face, b, b + g, -span, span, g * 0.5, metal);
            // The arms droop a little towards the blade.
            for (int k = -1; k <= 1; k += 2) box(s, side, face, b - g * 0.7, b + g * 0.6, k > 0 ? span - g * 0.2 : -span - g * 0.6, k > 0 ? span + g * 0.6 : -span + g * 0.2, g * 0.62, metal);
            box(s, side, face, b + g, top, -hand, hand, hand, 2);
            box(s, side, face, top, top + knob * 2, -knob, knob, knob * 0.8, metal);
        }

        /** One length of the blade: on each side a dark flat down the middle, and a slope each way to the edge. */
        private void length(GreatSword s, Vec3 side, Vec3 face, double t0, double t1, boolean breaks) {
            double l0 = s.edge(t0 + 1e-6, false), r0 = s.edge(t0 + 1e-6, true), l1 = s.edge(t1 - 1e-6, false), r1 = s.edge(t1 - 1e-6, true), h0 = s.thick() * Math.min(1, t0 / (s.wide() * 2)), h1 = s.thick() * Math.min(1, t1 / (s.wide() * 2));
            // A break runs across in a jagged line.
            double j = breaks ? Math.min(s.wide(), (t1 - t0) * 0.8) : 0, eL = t1 - j * 0.2, iL = t1 - j * 0.95, iR = t1, eR = t1 - j * 0.6;
            double v0 = (t0 / TILE - Math.floor(t0 / TILE + 1e-6)) * SHEET;
            for (int k = -1; k <= 1; k += 2) {
                Vec3 a0 = s.at(t0).subtract(side.scale(l0)), a1 = s.at(eL).subtract(side.scale(l1)), d0 = s.at(t0).add(side.scale(r0)), d1 = s.at(eR).add(side.scale(r1));
                Vec3 b0 = s.at(t0).subtract(side.scale(l0 * FLAT)).add(face.scale(k * h0)), b1 = s.at(iL).subtract(side.scale(l1 * FLAT)).add(face.scale(k * h1)), c0 = s.at(t0).add(side.scale(r0 * FLAT)).add(face.scale(k * h0)), c1 = s.at(iR).add(side.scale(r1 * FLAT)).add(face.scale(k * h1));
                Vec3 out = face.scale(k);
                double inL = Math.min(31, Math.max(3, l1 * (1 - FLAT) * PIXELS)), inR = Math.min(31, Math.max(3, r1 * (1 - FLAT) * PIXELS)), mid = Math.min(31, Math.max(1, (l1 + r1) * FLAT * PIXELS));
                quad(out, a0, a1, b1, b0, 0, v0, inL, v0 + (t1 - t0) * PIXELS);
                quad(out, b0, b1, c1, c0, 32, v0, 32 + mid, v0 + (t1 - t0) * PIXELS);
                quad(out, d0, d1, c1, c0, 0, v0, inR, v0 + (t1 - t0) * PIXELS);
            }
            // What a break shows of the inside.
            if (breaks) {
                Vec3 a = s.at(eL).subtract(side.scale(l1)), d = s.at(eR).add(side.scale(r1)), f = face.scale(h1);
                Vec3 b = s.at(iL).subtract(side.scale(l1 * FLAT)), c = s.at(iR).add(side.scale(r1 * FLAT));
                quad(s.dir(), a, b.add(f), b.subtract(f), a, 0, 0, 3, 3);
                quad(s.dir(), b.add(f), c.add(f), c.subtract(f), b.subtract(f), 0, 0, 3, 3);
                quad(s.dir(), d, c.add(f), c.subtract(f), d, 0, 0, 3, 3);
            }
        }

        /** A block of the hilt from one length to another. of: 0 brass, 1 steel, 2 leather. */
        private void box(GreatSword s, Vec3 side, Vec3 face, double t0, double t1, double s0, double s1, double deep, int of) {
            double u = of == 1 ? 32 : 64, v = of == 2 ? 64 : 0, most = of == 1 ? 31 : 63, w = Math.min(most, Math.max(1, (s1 - s0) * PIXELS)), h = Math.min(63, Math.max(1, (t1 - t0) * PIXELS)), d = Math.min(most, Math.max(1, deep * 2 * PIXELS));
            Vec3[] c = new Vec3[8];
            for (int k = 0; k < 8; k++) c[k] = s.at((k & 2) > 0 ? t1 : t0).add(side.scale((k & 1) > 0 ? s1 : s0)).add(face.scale((k & 4) > 0 ? deep : -deep));
            quad(face, c[4], c[6], c[7], c[5], u, v, u + w, v + h);
            quad(face.scale(-1), c[0], c[2], c[3], c[1], u, v, u + w, v + h);
            quad(side, c[1], c[3], c[7], c[5], u, v, u + d, v + h);
            quad(side.scale(-1), c[0], c[2], c[6], c[4], u, v, u + d, v + h);
            quad(s.dir(), c[2], c[3], c[7], c[6], u, v, u + d, v + w);
            quad(s.dir().scale(-1), c[0], c[1], c[5], c[4], u, v, u + d, v + w);
        }

        /** Four corners in order round, turned if need be to be seen from the side that out points to. The picture's u runs from the first pair to the last. */
        private void quad(Vec3 out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, double u0, double v0, double u1, double v1) {
            Vec3 slope = c.subtract(a).cross(d.subtract(b));
            if (slope.lengthSqr() < 1e-9) return;
            slope = slope.normalize();
            boolean turn = slope.dot(out) < 0;
            if (turn) slope = slope.scale(-1);
            Vec3[] p = turn ? new Vec3[] {d, c, b, a} : new Vec3[] {a, b, c, d};
            double[] u = turn ? new double[] {u1, u1, u0, u0} : new double[] {u0, u0, u1, u1}, w = turn ? new double[] {v0, v1, v1, v0} : new double[] {v0, v1, v1, v0};
            if (n + 32 > v.length) v = java.util.Arrays.copyOf(v, v.length * 2);
            for (int k = 0; k < 4; k++) {
                v[n++] = (float) p[k].x;
                v[n++] = (float) p[k].y;
                v[n++] = (float) p[k].z;
                v[n++] = (float) u[k] / SHEET;
                v[n++] = (float) w[k] / SHEET;
                v[n++] = (float) slope.x;
                v[n++] = (float) slope.y;
                v[n++] = (float) slope.z;
            }
        }

        void draw(PoseStack.Pose pose, VertexConsumer out, int light) {
            for (int k = 0; k < n; k += 8)
                out.addVertex(pose, v[k], v[k + 1], v[k + 2]).setColor(-1).setUv(v[k + 3], v[k + 4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, v[k + 5], v[k + 6], v[k + 7]);
        }
    }
}
