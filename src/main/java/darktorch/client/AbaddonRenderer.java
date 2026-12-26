package darktorch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.endgame.Abaddon;
import darktorch.endgame.OphanimWheels;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.vex.VexModel;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.VexRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Abaddon on screen: a floating head with four faces (a man, a lion, an ox and an eagle), one always
 * turned on its foe and every so often wheeling round to the next, borne on two pairs of glowing wings,
 * inside three burning wheels covered in eyes. (The vex model underneath is kept only for its render
 * state and is never drawn.) The wheels are drawn as custom geometry each frame rather than
 * a model: bright bands that turn on tilted, precessing planes, and eyes that blink, turn to face you,
 * and burn red when they are about to fire. Every tell the fight has is shown here: the wheels fold
 * flat before a dive, stop when it is exhausted, cool to violet in the Eclipse, go white-hot in
 * Judgement, and fly apart as it dies.
 *
 * <p>Its light is additive, which a bright sky washes out. Under open daylight a darker copy of the wings,
 * wheels and halo is drawn first, so the gold has something to stand on; at night and in the dark nothing changes.
 */
final class AbaddonRenderer extends MobRenderer<Abaddon, AbaddonRenderer.State, VexModel> {
    private static final Identifier ANGEL = DarkTorchMod.id("textures/entity/abaddon/angel.png");
    static final Identifier EYE = DarkTorchMod.id("textures/entity/abaddon/eye.png");
    private static final Identifier HEAD = DarkTorchMod.id("textures/entity/abaddon/head.png");
    /** Everything drawn round the centre is this much bigger than when it was first made. */
    private static final float SIZE = 1.2f;
    private static final float SCALE = 3.2f * SIZE;
    /** Half the head's width, in blocks (before {@link #SIZE}). */
    private static final float HEAD_HALF = 1.08f;
    /** How strong the daylight underlay is under a full noon sky. */
    private static final float UNDERLAY = 0.55f;
    private static final int SEGMENTS = 64;

    static final class State extends VexRenderState {
        int phase, action, gazeEye;
        float actionAge, spin, align, eclipse, heat, unfold = 1f, shatter, daylight;
        boolean shielded, enraged;
    }

    AbaddonRenderer(EntityRendererProvider.Context context) {
        super(context, new VexModel(context.bakeLayer(ModelLayers.VEX)), 0f);
        this.model.root().visible = false;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return ANGEL;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Abaddon boss, State s, float partial) {
        super.extractRenderState(boss, s, partial);
        ArmedEntityRenderState.extractArmedEntityRenderState(boss, s, itemModelResolver, partial);
        s.phase = boss.phase();
        s.action = boss.action();
        s.actionAge = boss.actionAge(partial);
        s.gazeEye = boss.gazeEye();
        s.shielded = boss.shielded();
        s.enraged = boss.enraged();
        s.spin = Mth.lerp(partial, boss.spinO, boss.spin);
        s.align = Mth.lerp(partial, boss.alignO, boss.align);
        s.eclipse = Mth.lerp(partial, boss.eclipseO, boss.eclipse);
        s.heat = Mth.lerp(partial, boss.heatO, boss.heat);
        s.unfold = s.phase == Abaddon.AWAKENING ? Mth.clamp(s.actionAge / (Abaddon.AWAKEN_TICKS * 0.8f), 0.05f, 1f) : 1f;
        s.shatter = boss.isDeadOrDying() ? Mth.clamp((boss.deathTime + partial) / Abaddon.DEATH_TICKS, 0f, 1f) : 0f;
        // Open sky by day behind it: 0 at night, under a roof, or in darkness.
        int sky = boss.level().getBrightness(LightLayer.SKY, boss.blockPosition()) - boss.level().getSkyDarken();
        s.daylight = Mth.clamp((sky - 7) / 6f, 0f, 1f) * (1f - s.eclipse);
        // Arms raised while it casts.
        s.isCharging = s.action == Abaddon.GAZE || s.action == Abaddon.SUNFALL || s.action == Abaddon.PULL || s.action == Abaddon.TRANSITION;
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        pose.scale(SCALE, SCALE, SCALE);
    }

    @Override
    protected int getBlockLightLevel(Abaddon boss, BlockPos pos) {
        return 15;
    }

    @Override
    protected AABB getBoundingBoxForCulling(Abaddon boss, float partial) {
        return super.getBoundingBoxForCulling(boss, partial).inflate(6);
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(s, pose, collector, camera);
        pose.pushPose();
        pose.translate(0, s.boundingBoxHeight * 0.58f, 0);
        pose.scale(SIZE, SIZE, SIZE);
        // By day the underlay goes down first, then the light over it. Shader packs would add the underlay's light up to
        // white instead of darkening with it, so it is left out with one on.
        if (Shaders.on()) s.daylight = 0f;
        OrderedSubmitNodeCollector glow = s.daylight > 0.01f ? collector.order(1) : collector;
        head(s, pose, collector);
        wings(s, pose, collector, glow);
        Vector3f right = camera.orientation.transform(new Vector3f(1, 0, 0));
        Vector3f up = camera.orientation.transform(new Vector3f(0, 1, 0));
        for (int i = 0; i < OphanimWheels.COUNT; i++) wheel(s, i, pose, collector, glow, right, up);
        if (s.shielded) shield(s, pose, collector, right, up);
        pose.popPose();
        halo(s, pose, collector, glow);
    }

    // ---- the head ----

    /**
     * Extra turn of the head, in degrees: it holds a face on you for eight seconds, then wheels a quarter
     * turn round to the next (man, lion, ox, eagle) over about a second.
     */
    private static float faceTurn(State s) {
        float cycle = 160f, turn = 22f;
        int k = Mth.floor(s.ageInTicks / cycle);
        float f = Mth.clamp((s.ageInTicks - k * cycle - (cycle - turn)) / turn, 0f, 1f);
        return 90f * (k + f * f * (3 - 2 * f));
    }

    private static void head(State s, PoseStack pose, SubmitNodeCollector collector) {
        float fade = 1f - s.shatter;
        if (fade <= 0f) return;
        pose.pushPose();
        pose.translate(0, 0.08f * Mth.sin(s.ageInTicks * 0.07f), 0);
        // The face at local -Z looks along the head's yaw, at whoever it is fighting.
        float yaw = (180f - (s.bodyRot + s.yRot + faceTurn(s))) * Mth.DEG_TO_RAD;
        pose.last().pose().rotateY(yaw);
        pose.last().normal().rotateY(yaw);
        float h = HEAD_HALF * s.unfold * (1f - 0.6f * s.shatter);
        int argb = ((int) (255 * fade) << 24) | 0xFFFFFF;
        Shaders.solid(collector, pose, HEAD, fade, (p, vc) -> {
            // Faces round the sides, in turning order: man (front), lion, ox, eagle, each standing out in relief.
            Vector3f[] normals = {new Vector3f(0, 0, -1), new Vector3f(1, 0, 0), new Vector3f(0, 0, 1), new Vector3f(-1, 0, 0)};
            for (int k = 0; k < 4; k++) {
                face(p, vc, h, normals[k], new Vector3f(0, 1, 0), k, 0, argb);
                relief(p, vc, h, normals[k], new Vector3f(0, 1, 0), k, fade);
            }
            face(p, vc, h, new Vector3f(0, 1, 0), new Vector3f(0, 0, -1), 0, 1, argb);
            face(p, vc, h, new Vector3f(0, -1, 0), new Vector3f(0, 0, 1), 1, 1, argb);
        });
        pose.popPose();
    }

    /**
     * Three pairs of wings stacked one above another behind the head. They follow the way it faces as a
     * whole, not the face it has turned to you, so they stay at its back while the faces wheel round.
     */
    private static void wings(State s, PoseStack pose, SubmitNodeCollector collector, OrderedSubmitNodeCollector glow) {
        float fade = 1f - s.shatter;
        if (fade <= 0f) return;
        float h = HEAD_HALF * s.unfold * (1f - 0.6f * s.shatter);
        float t = s.ageInTicks, spread = s.unfold * fade;
        // Shut against its back all through a Stoop, and as wide as they go on the way up to a Fall.
        float shut = s.action == Abaddon.STOOP_RISE ? Math.min(1f, s.actionAge / 6f) : s.action == Abaddon.STOOP ? 1f : 0f;
        float wide = s.action == Abaddon.RISE ? Math.min(1f, s.actionAge / 8f) : 0f;
        pose.pushPose();
        pose.translate(0, 0.08f * Mth.sin(t * 0.07f), 0);
        float yaw = (180f - (s.bodyRot + s.yRot)) * Mth.DEG_TO_RAD;
        pose.last().pose().rotateY(yaw);
        pose.last().normal().rotateY(yaw);
        float[] height = {0.95f, 0f, -0.95f}, size = {2.3f, 2.2f, 2.0f}, baseSweep = {0.18f, 0.27f, 0.36f};
        for (int k = 0; k < 3; k++) {
            float phase = t + k * 14f, z = size[k] * spread;
            float sweep = (baseSweep[k] + 0.12f * Mth.sin(phase * 0.08f)) * (1 - shut) * (1 - wide * 0.8f) + 1.25f * shut, lift = 0.05f * Mth.sin(phase * 0.08f + 0.6f) + (1 - k) * 0.06f;
            pose.pushPose();
            pose.translate(0, height[k] * h, h * 0.5f + 0.04f * k);
            pose.scale(z, -z, z);
            float under = UNDERLAY * s.daylight * fade;
            if (under > 0.01f) collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(Shaders.WHITE), (p, vc) -> {
                for (int side = -1; side <= 1; side += 2) AngelGearLayer.wing(p, vc, side, sweep, lift, 0.4f, phase, under);
            });
            Shaders.light(glow, pose, (p, vc) -> {
                for (int side = -1; side <= 1; side += 2) AngelGearLayer.wing(p, vc, side, sweep, lift, 0.4f, phase);
            });
            pose.popPose();
        }
        pose.popPose();
    }

    /**
     * A face's features standing out from the head as little columns of the face's own pixels: tops in full
     * colour, sides shaded darker, so noses, brows, beak and horns show by their shape even while it glows.
     */
    private static void relief(PoseStack.Pose p, VertexConsumer vc, float h, Vector3f normal, Vector3f up, int col, float fade) {
        String heights = AbaddonRelief.FACES[col];
        Vector3f right = new Vector3f(normal).negate().cross(up);
        float px = 2 * h / 16, step = px * 0.75f;
        int alpha = (int) (255 * fade) << 24;
        int top = alpha | 0xFFFFFF, lit = alpha | 0xC8C8C8, shade = alpha | 0x8A8A8A;
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int ht = heights.charAt(y * 16 + x) - '0';
                if (ht <= 0) continue;
                float u = (col * 16 + x + 0.5f) / 64f, v = (y + 0.5f) / 32f;
                float x0 = -h + x * px, x1 = x0 + px, y1 = h - y * px, y0 = y1 - px, out = h + ht * step;
                // The top of the column.
                quad(p, vc, at(normal, right, up, out, x0, y1), at(normal, right, up, out, x0, y0), at(normal, right, up, out, x1, y0),
                        at(normal, right, up, out, x1, y1), u, v, top, normal);
                // Sides, wherever the neighbour stands lower (the head's edge counts as the head's surface).
                int left = x > 0 ? heights.charAt(y * 16 + x - 1) - '0' : 0, rightH = x < 15 ? heights.charAt(y * 16 + x + 1) - '0' : 0;
                int above = y > 0 ? heights.charAt((y - 1) * 16 + x) - '0' : 0, below = y < 15 ? heights.charAt((y + 1) * 16 + x) - '0' : 0;
                if (left < ht) side(p, vc, normal, right, up, h + left * step, out, x0, y0, x0, y1, u, v, lit, new Vector3f(right).negate());
                if (rightH < ht) side(p, vc, normal, right, up, h + rightH * step, out, x1, y0, x1, y1, u, v, lit, right);
                if (above < ht) side(p, vc, normal, right, up, h + above * step, out, x0, y1, x1, y1, u, v, top, up);
                if (below < ht) side(p, vc, normal, right, up, h + below * step, out, x0, y0, x1, y0, u, v, shade, new Vector3f(up).negate());
            }
        }
    }

    private static Vector3f at(Vector3f normal, Vector3f right, Vector3f up, float out, float x, float y) {
        return new Vector3f(normal).mul(out).add(new Vector3f(right).mul(x)).add(new Vector3f(up).mul(y));
    }

    private static void side(PoseStack.Pose p, VertexConsumer vc, Vector3f normal, Vector3f right, Vector3f up, float in, float out,
                             float ax, float ay, float bx, float by, float u, float v, int argb, Vector3f outward) {
        quad(p, vc, at(normal, right, up, in, ax, ay), at(normal, right, up, out, ax, ay), at(normal, right, up, out, bx, by),
                at(normal, right, up, in, bx, by), u, v, argb, outward);
    }

    /**
     * A quad filled with one texel's colour, turned to face outward. There's one of it only: the type draws both sides of
     * every quad and lights them differently, so a second one the other way round would flicker through the first.
     */
    private static void quad(PoseStack.Pose p, VertexConsumer vc, Vector3f a, Vector3f b, Vector3f c, Vector3f d, float u, float v, int argb, Vector3f outward) {
        boolean turned = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a)).dot(outward) < 0;
        vertex(p, vc, turned ? d : a, u, v, argb); vertex(p, vc, turned ? c : b, u, v, argb); vertex(p, vc, turned ? b : c, u, v, argb); vertex(p, vc, turned ? a : d, u, v, argb);
    }

    /** The same both ways round, for what writes no depth and so can't flicker. */
    private static void quad(PoseStack.Pose p, VertexConsumer vc, Vector3f a, Vector3f b, Vector3f c, Vector3f d, float u, float v, int argb) {
        vertex(p, vc, a, u, v, argb); vertex(p, vc, b, u, v, argb); vertex(p, vc, c, u, v, argb); vertex(p, vc, d, u, v, argb);
        vertex(p, vc, d, u, v, argb); vertex(p, vc, c, u, v, argb); vertex(p, vc, b, u, v, argb); vertex(p, vc, a, u, v, argb);
    }

    /** One face of the head: tile (col, row) of the 64x32 texture, seen upright from outside along -normal. */
    private static void face(PoseStack.Pose p, VertexConsumer vc, float h, Vector3f normal, Vector3f up, int col, int row, int argb) {
        Vector3f right = new Vector3f(normal).negate().cross(up);
        Vector3f c = new Vector3f(normal).mul(h), r = new Vector3f(right).mul(h), u = new Vector3f(up).mul(h);
        Vector3f tl = new Vector3f(c).sub(r).add(u), tr = new Vector3f(c).add(r).add(u);
        Vector3f br = new Vector3f(c).add(r).sub(u), bl = new Vector3f(c).sub(r).sub(u);
        float u0 = col * 0.25f, u1 = u0 + 0.25f, v0 = row * 0.5f, v1 = v0 + 0.5f;
        vertex(p, vc, tl, u0, v0, argb); vertex(p, vc, bl, u0, v1, argb); vertex(p, vc, br, u1, v1, argb); vertex(p, vc, tr, u1, v0, argb);
    }

    // ---- colours ----

    /** The wheel's core and glow colours (r, g, b) for this moment of the fight. */
    private static float[] colours(State s) {
        float[] gold = {1.0f, 0.78f, 0.28f, 1.0f, 0.42f, 0.06f};
        float[] dark = {0.62f, 0.30f, 1.0f, 0.24f, 0.02f, 0.45f};
        float[] white = {1.0f, 0.98f, 0.92f, 1.0f, 0.80f, 0.48f};
        float[] out = new float[6];
        for (int k = 0; k < 6; k++) {
            float c = gold[k] + (dark[k] - gold[k]) * s.eclipse;
            out[k] = c + (white[k] - c) * s.heat;
        }
        if (s.enraged) { out[1] *= 0.6f; out[2] *= 0.4f; out[4] *= 0.4f; out[5] *= 0.3f; }
        return out;
    }

    // ---- the wheels ----

    private static void wheel(State s, int i, PoseStack pose, SubmitNodeCollector collector, OrderedSubmitNodeCollector glow,
                              Vector3f right, Vector3f up) {
        float wobble = s.heat + (s.action == Abaddon.TRANSITION ? 0.6f : 0f);
        Quaternionf plane = OphanimWheels.plane(i, s.spin, s.align, wobble);
        float radius = OphanimWheels.RADIUS[i] * s.unfold * (1f + s.shatter * (0.8f + 0.6f * i));
        float fade = 1f - s.shatter * s.shatter;
        float turn = OphanimWheels.turn(i, s.spin);
        float[] c = colours(s);
        // Flicker like fire.
        float flicker = 0.85f + 0.15f * Mth.sin(s.ageInTicks * 0.9f + i * 2.1f);
        // In the dying sequence the wheels drift apart along their own axes.
        Vector3f drift = plane.transform(new Vector3f(0, s.shatter * (i - 1) * 2.5f, 0));

        float under = UNDERLAY * s.daylight;
        if (under > 0.01f) collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(Shaders.WHITE), (p, vc) -> {
            band(p, vc, plane, drift, radius, 0.10f, true, c[0] * 0.45f, c[1] * 0.45f, c[2] * 0.45f, 0.9f * fade * flicker * under, true);
            band(p, vc, plane, drift, radius, 0.10f, false, c[0] * 0.45f, c[1] * 0.45f, c[2] * 0.45f, 0.9f * fade * flicker * under, true);
            band(p, vc, plane, drift, radius, 0.34f, true, c[3] * 0.45f, c[4] * 0.45f, c[5] * 0.45f, 0.32f * fade * flicker * under, true);
            band(p, vc, plane, drift, radius, 0.34f, false, c[3] * 0.45f, c[4] * 0.45f, c[5] * 0.45f, 0.32f * fade * flicker * under, true);
        });
        Shaders.light(glow, pose, (p, vc) -> {
            for (boolean flat : new boolean[] {true, false}) lit(p, vc, plane, drift, radius, 0.10f, 0.34f, flat, c, 0.9f, 0.32f, fade * flicker);
        });

        // Just clear of the wheel's glow, on your side of it, so the glow never cuts an eye in half.
        Vector3f forward = new Vector3f(right).cross(up).mul(0.35f);
        int eyes = OphanimWheels.EYES[i];
        int side = s.action == Abaddon.SWEEP && i == 2 ? sideEye(s, plane, turn) : -1;
        int first = i == 0 ? 0 : i == 1 ? OphanimWheels.EYES[0] : OphanimWheels.EYES[0] + OphanimWheels.EYES[1];
        Shaders.solid(collector, pose, EYE, fade, (p, vc) -> {
            for (int j = 0; j < eyes; j++) {
                int id = first + j;
                float a = turn + j * Mth.TWO_PI / eyes;
                Vector3f at = OphanimWheels.rim(plane, radius, a).add(drift);
                // Scatter as it dies.
                if (s.shatter > 0) at.mul(1f + s.shatter * (0.5f + ((id * 37) % 11) / 10f));
                at.add(forward);
                boolean red = (s.action == Abaddon.GAZE && (id == s.gazeEye || (s.phase == Abaddon.JUDGEMENT && (id == (s.gazeEye + 12) % 36 || id == (s.gazeEye + 24) % 36))));
                red |= j == side;
                float open = blink(s, id);
                float size = (j == side ? 0.75f : red ? 0.5f : 0.3f) * s.unfold * (s.shatter > 0 ? 1f - s.shatter * 0.7f : 1f);
                eye(p, vc, at, right, up, size, open, red, fade);
            }
        });
    }

    /** The eye of the outer wheel that's farthest round to the side a Sweep comes from. */
    private static int sideEye(State s, Quaternionf plane, float turn) {
        // Its own left or right, by the way it faces.
        float yaw = s.bodyRot * Mth.DEG_TO_RAD, way = s.gazeEye == 0 ? 1 : -1;
        Vector3f to = new Vector3f(Mth.cos(yaw) * way, 0, Mth.sin(yaw) * way);
        int best = 0;
        float most = -9;
        for (int j = 0; j < OphanimWheels.EYES[2]; j++) {
            float d = OphanimWheels.rim(plane, 1, turn + j * Mth.TWO_PI / OphanimWheels.EYES[2]).dot(to);
            if (d > most) {
                most = d;
                best = j;
            }
        }
        return best;
    }

    /** How open eye {@code id} is (1 wide open, ~0.08 a slit). Each blinks on its own beat; all stay open in Judgement. */
    private static float blink(State s, int id) {
        if (s.phase == Abaddon.JUDGEMENT || s.action == Abaddon.GAZE || s.action == Abaddon.SWEEP) return 1f;
        if (s.action == Abaddon.EXHAUSTED || s.action == Abaddon.GROUNDED) return 0.15f;
        float period = 70 + (id * 53) % 50;
        float t = (s.ageInTicks + id * 17.3f) % period;
        if (t > 6) return 1f;
        return Math.max(0.08f, Math.abs(t - 3) / 3f);
    }

    /**
     * A band of fire with a brighter middle, in light. The middle and the glow never lie over each other: light writes
     * depth, so two of them in one plane would flicker. {@code c} is the middle's colour and then the glow's.
     */
    static void lit(PoseStack.Pose p, VertexConsumer vc, Quaternionf plane, Vector3f drift, float radius, float core, float wide, boolean flat, float[] c, float coreAlpha, float glowAlpha, float fade) {
        strip(p, vc, plane, drift, radius, -core, core, flat, Math.min(1, c[0] * coreAlpha + c[3] * glowAlpha), Math.min(1, c[1] * coreAlpha + c[4] * glowAlpha), Math.min(1, c[2] * coreAlpha + c[5] * glowAlpha), fade, false);
        strip(p, vc, plane, drift, radius, -wide, -core, flat, c[3], c[4], c[5], glowAlpha * fade, false);
        strip(p, vc, plane, drift, radius, core, wide, flat, c[3], c[4], c[5], glowAlpha * fade, false);
    }

    /**
     * A ring of quads round a wheel: {@code flat} lies in the wheel's plane (seen face-on), otherwise it
     * stands across it (seen edge-on), so the wheel never thins to nothing from any side.
     */
    static void band(PoseStack.Pose p, VertexConsumer vc, Quaternionf plane, Vector3f drift, float radius, float half,
                             boolean flat, float r, float g, float b, float alpha) {
        strip(p, vc, plane, drift, radius, -half, half, flat, r, g, b, alpha, false);
    }

    /** {@code textured}: for a textured render type (the daylight underlay, on a plain white texture) instead of the additive light. */
    static void band(PoseStack.Pose p, VertexConsumer vc, Quaternionf plane, Vector3f drift, float radius, float half,
                             boolean flat, float r, float g, float b, float alpha, boolean textured) {
        strip(p, vc, plane, drift, radius, -half, half, flat, r, g, b, alpha, textured);
    }

    /** The part of a band that's between {@code from} and {@code to} of its middle. */
    private static void strip(PoseStack.Pose p, VertexConsumer vc, Quaternionf plane, Vector3f drift, float radius, float from, float to,
                             boolean flat, float r, float g, float b, float alpha, boolean textured) {
        int ir = (int) (r * 255), ig = (int) (g * 255), ib = (int) (b * 255), ia = (int) (Mth.clamp(alpha, 0f, 1f) * 255);
        if (ia <= 0) return;
        for (int k = 0; k < SEGMENTS; k++) {
            float a0 = k * Mth.TWO_PI / SEGMENTS, a1 = (k + 1) * Mth.TWO_PI / SEGMENTS;
            Vector3f p0, p1, p2, p3;
            if (flat) {
                p0 = OphanimWheels.rim(plane, radius + from, a0);
                p1 = OphanimWheels.rim(plane, radius + to, a0);
                p2 = OphanimWheels.rim(plane, radius + to, a1);
                p3 = OphanimWheels.rim(plane, radius + from, a1);
            } else {
                Vector3f low = plane.transform(new Vector3f(0, from, 0)), high = plane.transform(new Vector3f(0, to, 0));
                Vector3f q0 = OphanimWheels.rim(plane, radius, a0), q1 = OphanimWheels.rim(plane, radius, a1);
                p0 = new Vector3f(q0).add(low);
                p1 = new Vector3f(q0).add(high);
                p2 = new Vector3f(q1).add(high);
                p3 = new Vector3f(q1).add(low);
            }
            p0.add(drift); p1.add(drift); p2.add(drift); p3.add(drift);
            if (textured) {
                quad(p, vc, p0, p1, p2, p3, 0.5f, 0.5f, (ia << 24) | (ir << 16) | (ig << 8) | ib);
            } else {
                colourQuad(p, vc, p0, p1, p2, p3, ir, ig, ib, ia);
                colourQuad(p, vc, p3, p2, p1, p0, ir, ig, ib, ia);
            }
        }
    }

    private static void colourQuad(PoseStack.Pose p, VertexConsumer vc, Vector3f a, Vector3f b, Vector3f c, Vector3f d, int r, int g, int bl, int al) {
        vc.addVertex(p, a.x, a.y, a.z).setColor(r, g, bl, al);
        vc.addVertex(p, b.x, b.y, b.z).setColor(r, g, bl, al);
        vc.addVertex(p, c.x, c.y, c.z).setColor(r, g, bl, al);
        vc.addVertex(p, d.x, d.y, d.z).setColor(r, g, bl, al);
    }

    /** One eye, turned to face the camera (so every eye on the wheels watches you). */
    static void eye(PoseStack.Pose p, VertexConsumer vc, Vector3f at, Vector3f right, Vector3f up, float size, float open, boolean red, float alpha) {
        float u0 = red ? 0.5f : 0f, u1 = red ? 1f : 0.5f;
        Vector3f rx = new Vector3f(right).mul(size), uy = new Vector3f(up).mul(size * open);
        Vector3f a = new Vector3f(at).sub(rx).sub(uy), b = new Vector3f(at).add(rx).sub(uy);
        Vector3f c = new Vector3f(at).add(rx).add(uy), d = new Vector3f(at).sub(rx).add(uy);
        int argb = ((int) (Mth.clamp(alpha, 0f, 1f) * 255) << 24) | 0xFFFFFF;
        float vt = 0.5f - 0.5f * open, vb = 0.5f + 0.5f * open;
        texQuad(p, vc, a, b, c, d, u0, u1, vb, vt, argb);
    }

    private static void texQuad(PoseStack.Pose p, VertexConsumer vc, Vector3f a, Vector3f b, Vector3f c, Vector3f d,
                                float u0, float u1, float vA, float vD, int argb) {
        vertex(p, vc, a, u0, vA, argb);
        vertex(p, vc, b, u1, vA, argb);
        vertex(p, vc, c, u1, vD, argb);
        vertex(p, vc, d, u0, vD, argb);
    }

    static void vertex(PoseStack.Pose p, VertexConsumer vc, Vector3f v, float u, float t, int argb) {
        vc.addVertex(p, v.x, v.y, v.z).setColor(argb).setUv(u, t).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(p, 0, 1, 0);
    }

    /** The Watching Eyes' ward: a violet ring that always faces you, pulsing round the angel. */
    private static void shield(State s, PoseStack pose, SubmitNodeCollector collector, Vector3f right, Vector3f up) {
        float pulse = 0.5f + 0.5f * Mth.sin(s.ageInTicks * 0.25f);
        float radius = 1.7f + 0.1f * pulse;
        Shaders.light(collector, pose, (p, vc) -> {
            for (int k = 0; k < SEGMENTS; k++) {
                float a0 = k * Mth.TWO_PI / SEGMENTS, a1 = (k + 1) * Mth.TWO_PI / SEGMENTS;
                Vector3f i0 = disc(right, up, radius - 0.15f, a0), o0 = disc(right, up, radius + 0.15f, a0);
                Vector3f i1 = disc(right, up, radius - 0.15f, a1), o1 = disc(right, up, radius + 0.15f, a1);
                int al = (int) (90 + 80 * pulse);
                colourQuad(p, vc, i0, o0, o1, i1, 150, 70, 255, al);
                colourQuad(p, vc, i1, o1, o0, i0, 150, 70, 255, al);
            }
        });
    }

    private static Vector3f disc(Vector3f right, Vector3f up, float r, float a) {
        return new Vector3f(right).mul(r * Mth.cos(a)).add(new Vector3f(up).mul(r * Mth.sin(a)));
    }

    /** A gold halo over the head, as wide as the head itself: tarnished, tilted, still burning. */
    private static void halo(State s, PoseStack pose, SubmitNodeCollector collector, OrderedSubmitNodeCollector glow) {
        if (s.shatter >= 1f) return;
        pose.pushPose();
        pose.translate(0, s.boundingBoxHeight * 0.58f + (HEAD_HALF + 0.6f) * SIZE, 0);
        pose.scale(SIZE, SIZE, SIZE);
        Quaternionf tilt = new Quaternionf().rotateY(-s.bodyRot * Mth.DEG_TO_RAD).rotateX(0.35f);
        float[] c = colours(s);
        float fade = 1f - s.shatter;
        float under = UNDERLAY * s.daylight;
        if (under > 0.01f) collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(Shaders.WHITE), (p, vc) -> {
            band(p, vc, tilt, new Vector3f(), 1.0f, 0.12f, true, c[0] * 0.45f, c[1] * 0.45f, c[2] * 0.45f, 0.9f * fade * under, true);
            band(p, vc, tilt, new Vector3f(), 1.0f, 0.33f, true, c[3] * 0.45f, c[4] * 0.45f, c[5] * 0.45f, 0.35f * fade * under, true);
        });
        Shaders.light(glow, pose, (p, vc) -> {
            lit(p, vc, tilt, new Vector3f(), 1.0f, 0.12f, 0.33f, true, c, 0.9f, 0.35f, fade);
        });
        pose.popPose();
    }
}
