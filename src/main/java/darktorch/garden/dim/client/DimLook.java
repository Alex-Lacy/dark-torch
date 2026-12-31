package darktorch.garden.dim.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.Shaders;
import darktorch.garden.dim.Dim;
import darktorch.garden.dim.Kind;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/**
 * Puts a Dim together from its parts (the Dark Room spec, section 2): a torso and belly for its build, a head and tuft for its kind, eyes
 * and paws, each placed by a {@link DimPose}. The parts are written by tools/creatures/garden_dim_dim.py, at 32 units to a block with y
 * pointing down. First draft art; needs Astra review.
 */
final class DimLook {
    static final String[] BUILDS = {"long2", "long1", "plain", "round1", "round2"};
    /** By build, as in the drawing script: body width and depth, torso height, top of the head, belly width and height. */
    private static final float[][] SIZES = {{12, 12, 16, 26, 6, 13}, {14, 14, 14, 24, 6, 11}, {20, 18, 11, 21, 12, 8}, {26, 20, 13, 23, 18, 10}, {28, 22, 15, 25, 20, 12}};
    private static final int WIDE = 0, DEEP = 1, TORSO = 2, TOP = 3, BELLY_WIDE = 4, BELLY_HIGH = 5;
    /** By kind, in the order of {@link Kind}: how far above the top of its head it reaches with its tuft, how wide its head is, and how much its tuft answers the swing of the wick. */
    private static final float[] REACH = {8, 11.5f, 7, 10, 8, 9, 10, 11, 11, 7, 6, 6, 6, 6, 5, 7, 9,
            10, 8, 9, 5, 9, 10, 10, 9, 10, 8, 8, 9, 8, 10, 9, 8, 10, 9, 9, 9, 9, 9, 9};
    private static final float[] HEADS = {18, 20, 30, 16, 20, 20, 22, 14, 20, 18, 14, 27, 26, 24, 27, 22, 16, 20, 21, 30, 24, 28, 15, 18, 28, 16, 18, 16, 29, 24, 18, 16, 26, 16, 20, 20, 20, 18, 18, 16};
    private static final float[] SWINGS = {1, 0.6f, 0.4f, 0.5f, 0.45f, 0.5f, 0.5f, 0.5f, 0.15f, 0.25f, 0.2f, 1, 0, 0.35f, 0.4f, 0.8f, 0.3f,
            0.25f, 0.5f, 0.8f, 0.3f, 0.5f, 0.15f, 0.25f, 0.3f, 0.35f, 0.3f, 0.3f, 0.25f, 0.35f, 0.8f, 0.15f, 0.1f, 0.35f, 0.25f, 0.12f, 0.7f, 0.12f, 0.3f, 0.12f};
    /** The most room there is under the ceiling of a one-block cell, in pixels. */
    private static final float ROOM = 31.4f;
    /** How wide and high a brick of the heap is, in pixels. */
    private static final float BRICK_WIDE = 30.5f, BRICK_HIGH = 10.2f;
    /** How much of its own colour the skin keeps in the dark, of 255. */
    private static final int OWN = 104;
    private static final int EMPTY = 0x5C5070, SHUT = 0xD8C49C;
    /** Each floor's spark, Keter to Malkuth. */
    private static final int[] FLOORS = {0xFFFFFF, 0xB8C4FF, 0x8494A8, 0xF0FAFF, 0x58A8FF, 0xFF4838, 0xFFC840, 0x48E078, 0xF2EAD6, 0xC8B8FF, 0xB89058};

    private static final int CLEAR = 3;

    static final Identifier BODY = skin("body");
    private static final Identifier SPILL = skin("spill");
    /** The skin of only the viewer's left half, or right half, for a Dim at the edge of a light. */
    private static final Identifier[] HALF = {skin("half_0"), skin("half_1")};
    private static final Identifier[] DRAWN = new Identifier[9];

    static {
        for (int i = 0; i < DRAWN.length; i++) DRAWN[i] = skin("outline_" + i);
    }

    private final ModelPart root;

    DimLook(ModelPart root) {
        this.root = root;
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/garden/dim/" + name + ".png");
    }

    /** One part, where it stands and how it's coloured. */
    record Piece(ModelPart part, PoseStack.Pose at, float roll, float wide, float high, int colour) {}

    /** The pieces drawn with one texture in one way. */
    static final class Pile {
        final List<Piece> pieces = new ArrayList<>();

        void draw(SubmitNodeCollector collector, int order, PoseStack pose, RenderType type, int light) {
            draw(collector, order, pose, type, light, -1);
        }

        /** tint: -1 for each piece's own colour, or one for all. */
        void draw(SubmitNodeCollector collector, int order, PoseStack pose, RenderType type, int light, int tint) {
            if (pieces.isEmpty()) return;
            collector.order(order).submitCustomGeometry(pose, type, (p, vc) -> {
                for (Piece q : pieces) {
                    PoseStack own = new PoseStack();
                    own.last().set(q.at);
                    q.part.resetPose();
                    q.part.zRot += q.roll;
                    q.part.xScale = q.wide;
                    q.part.yScale = q.high;
                    q.part.render(own, vc, light, OverlayTexture.NO_OVERLAY, tint == -1 ? q.colour : times(q.colour, tint));
                }
            });
        }
    }

    /** One colour through another. */
    static int times(int a, int b) {
        int out = 0;
        for (int i = 24; i >= 0; i -= 8) out = out << 8 | (a >>> i & 255) * (b >>> i & 255) / 255;
        return out;
    }

    static float top(int build) {
        return SIZES[build][TOP];
    }

    /** Everything one Dim is made of this time round. */
    final class Work {
        /** How far everything is gone to a black shape, 0 to 1. */
        float shade;
        /** What the fur is seen through. */
        int fur = -1;
        final PoseStack pose;
        /** The front of the belly, where a pattern goes. */
        PoseStack.Pose front;
        final Pile skin = new Pile(), glow = new Pile(), spill = new Pile(), drawn = new Pile(), waiting = new Pile(), warm = new Pile();

        Work(PoseStack pose) {
            this.pose = pose;
        }

        boolean has(String part) {
            return root.hasChild(part);
        }

        void add(Pile pile, String part, float roll, float wide, float high, int colour) {
            if (pile == skin && fur != -1) colour = times(colour, fur);
            if (shade > 0) {
                int left = (int) (255 * (1 - shade));
                colour = times(colour, pile == spill ? left << 24 | 0xFFFFFF : 0xFF000000 | left << 16 | left << 8 | left);
            }
            if (root.hasChild(part)) pile.pieces.add(new Piece(root.getChild(part), pose.last().copy(), roll * Mth.DEG_TO_RAD, wide, high, colour));
        }

        void add(Pile pile, String part, int colour) {
            add(pile, part, 0, 1, 1, colour);
        }

        void move(float x, float y, float z) {
            pose.translate(x / 16, y / 16, z / 16);
        }
    }

    private static float size(float stage, int what) {
        float at = Mth.clamp(stage, -2, 2) + 2;
        int i = Math.min(3, (int) at);
        // Past the ends it goes on a little further, as a swelling body does.
        float beyond = stage - Mth.clamp(stage, -2, 2), v = Mth.lerp(at - i, SIZES[i][what], SIZES[i + 1][what]);
        if (beyond > 0) v += Math.min(1.2f, beyond) * (what == WIDE ? 2 : what == BELLY_WIDE ? 3 : 0.6f);
        if (beyond < 0) v += Math.max(-1.2f, beyond) * (what == WIDE || what == DEEP ? 1.6f : what == BELLY_WIDE ? 1 : -0.9f);
        return v;
    }

    /** A colour at a brightness. Past 1 it goes a little toward white, and in a flare halfway, never all the way. */
    static int lit(int rgb, float much) {
        float pale = Math.clamp((much - 1) * 0.25f, 0, 0.16f) + Math.clamp((much - 1.5f) * 0.6f, 0, 0.4f), k = Math.min(1, much);
        int out = 0xFF;
        for (int i = 16; i >= 0; i -= 8) {
            float c = (rgb >> i & 255) * k;
            out = out << 8 | Math.clamp((int) (c + (255 - c) * pale), 0, 255);
        }
        return out;
    }

    /** How much of a Dim there is in the pane it is not in. */
    private float ghostly;

    void ghost(DimRenderer.State s, float much, PoseStack pose, SubmitNodeCollector collector) {
        ghostly = much;
        submit(s, pose, collector);
    }

    void submit(DimRenderer.State s, PoseStack pose, SubmitNodeCollector collector) {
        DimPose p = s.p;
        Kind kind = s.of.kind;
        int k = kind.ordinal();
        float wide = size(s.stage, WIDE), deep = size(s.stage, DEEP), torso = size(s.stage, TORSO), top = size(s.stage, TOP), bellyWide = size(s.stage, BELLY_WIDE), bellyHigh = size(s.stage, BELLY_HIGH);
        boolean caller = s.caller >= 0;
        int raised = caller || s.body == DimGrown.NONE || s.outline || s.filling ? DimGrown.NONE : s.body;
        // Its tuft is the same size at every build. Where a tall body leaves too little room for it, the body gives way.
        float reach = caller ? DimGrown.REACH[s.caller] : s.flame > 0 ? 11 : REACH[k], fit = Math.min(1, (ROOM - reach) / top), high = p.high, up = p.up;

        // Nothing goes through the ceiling of a one-block cell.
        float room = ROOM / 32, tall = (top * fit + reach) / 32;
        if (p.heap <= 0 && !s.loose) {
            room /= p.size;
            up /= p.size;
            up = Math.min(up, Math.max(0, room - tall * high * 0.94f));
            if (tall * high + Math.max(0, up) > room) high = (room - Math.max(0, up)) / tall;
            room *= p.size;
            up *= p.size;
        }
        float across = p.wide / Mth.sqrt(Math.max(0.3f, high));
        across = Math.min(across, raised != DimGrown.NONE ? 0.95f : 31.5f / Math.max(wide, 20));
        if (p.heap > 0) {
            high = Mth.lerp(p.heap, Math.min(high, 1), BRICK_HIGH / (top * fit) * p.high);
            across = Mth.lerp(p.heap, 1, BRICK_WIDE / Math.max(wide, HEADS[k]));
        }
        // Hanging, its top is at the ceiling and it swings from there.
        float hang = p.hung * Math.max(0, room - tall * high);
        float front = (deep / 2 + 1) / 32 * p.deep, out = Mth.lerp(p.touch, p.out, 0.47f - front);

        Work w = new Work(pose);
        w.shade = p.shade;
        if (caller) w.fur = DimGrown.fur(s.caller);
        pose.pushPose();
        pose.translate(-p.side, up + hang, p.size < 0.98f ? -out : -Math.min(out, 0.48f - front));
        pose.scale(p.size, p.size, p.size);
        // It leans over the edge of its base, so the low side never goes through the floor.
        float lift = (1 - p.hung) * (wide / 64 * across * Mth.abs(Mth.sin(p.roll * Mth.DEG_TO_RAD)) + (p.pivot > 0 ? 0 : deep / 64 * Mth.abs(Mth.sin(p.bow * Mth.DEG_TO_RAD)))) * 0.85f;
        pose.translate(0, lift + p.hung * room, 0);
        pose.rotate(Axis.ZP.rotationDegrees(p.roll));
        pose.translate(0, p.pivot - p.hung * room, 0);
        pose.rotate(Axis.XP.rotationDegrees(-p.bow));
        pose.translate(0, -p.pivot, 0);
        pose.rotate(Axis.YP.rotationDegrees(p.turn));
        pose.scale(-0.5f * across, -0.5f * high * fit, 0.5f * p.deep * Mth.sqrt(Math.min(1.2f, across)));

        if (p.candle > 0.02f) {
            // Still the candle it was, with somebody waking up in it.
            float t = s.of.into, small = p.candle;
            w.add(w.glow, "candle", 0, small, small, lit(0xFFFFFF, 0.85f));
            w.add(w.glow, "candle_wick", 0, small, small, lit(0xFFFFFF, 0.85f));
            pose.pushPose();
            w.move(0, -14 * small, 0);
            w.add(w.glow, "flame_warm_0", 6 * DimPose.wave(t, 9), 0.8f * small, small * (0.9f + 0.2f * DimPose.wave(t, 7)), lit(s.streak != 0 ? s.streak : s.tuft, 1.2f));
            pose.popPose();
            if (p.lid > 0.05f) for (int side = -1; side <= 1; side += 2) {
                pose.pushPose();
                w.move(side * 1.9f * small, -7 * small, -4.6f);
                w.add(w.glow, "eye", 0, 0.62f, 0.62f * p.lid, -1);
                w.move(0.2f, 0.3f, -0.7f);
                w.add(w.glow, "pupil", 0, 0.62f, 0.62f * p.lid, -1);
                pose.popPose();
            }
            pose.popPose();
            int full = LightCoordsUtil.pack(15, 15);
            w.glow.draw(collector, 0, pose, RenderTypes.entityCutout(BODY), full);
            w.glow.draw(collector, 4, pose, RenderTypes.eyes(BODY), full);
            return;
        }
        boolean body = !s.eyesOnly && !s.hiding, drawn = s.outline || s.filling, tuftLit = !drawn || s.filling && s.fill >= DimRenderer.TUFT_LIGHTS;
        String build = BUILDS[Mth.clamp(Math.round(s.stage) + 2, 0, 4)];
        float[] mesh = SIZES[Mth.clamp(Math.round(s.stage) + 2, 0, 4)];
        int at = Mth.clamp(Math.round(s.stage) + 2, 0, 4), low = 0;
        if (raised != DimGrown.NONE) {
            // A grown body has a belly of its own, and shoulders.
            int[] own = DimGrown.belly(raised, at), frame = DimGrown.FRAMES[at];
            float w0 = wide / mesh[WIDE], d0 = deep / mesh[DEEP], h0 = bellyHigh / mesh[BELLY_HIGH];
            mesh = new float[] {frame[1], frame[2], mesh[TORSO], mesh[TOP], own[0], own[1]};
            low = own[2];
            wide = frame[1] * w0;
            deep = frame[2] * d0;
            bellyWide = own[0] * w0;
            bellyHigh = own[1] * h0;
        }
        int spill = s.spill = Math.clamp((int) (230 * Math.min(1.1f, s.bright * s.halo) * s.iris), 0, 255) << 24 | s.belly;
        if (body) {
            pose.pushPose();
            pose.scale(wide / mesh[WIDE], torso / mesh[TORSO], deep / mesh[DEEP]);
            if (raised != DimGrown.NONE) DimGrown.body(w, s, raised, build);
            else {
                w.add(w.skin, "torso_" + build, -1);
                w.add(w.drawn, "torso_" + build, -1);
                if (!s.outline) w.add(w.spill, "torso_" + build, spill);
            }
            pose.popPose();

            pose.pushPose();
            String glass = raised == DimGrown.NONE ? "belly_" + build : "belly_" + DimGrown.name(raised) + "_" + build;
            float bw = bellyWide / mesh[BELLY_WIDE] * p.belly, bh = bellyHigh / mesh[BELLY_HIGH] * p.belly, bd = deep / mesh[DEEP];
            pose.scale(bw, bh, bd);
            if (s.outline) w.add(w.waiting, glass, -1);
            else {
                if (s.socket > 0) {
                    // The empty place behind a belly that is closing or filling.
                    pose.pushPose();
                    pose.translate(0, 0, 0.012f);
                    if (s.filling) w.add(w.waiting, glass, -1);
                    else w.add(w.glow, glass, 0xFF000000 | EMPTY);
                    pose.popPose();
                }
                if (s.iris > 0.03f) {
                    // It closes on its own middle, which is the middle of the round part and not of the floor.
                    float middle = (low + mesh[BELLY_HIGH] * 0.5f) / 16;
                    pose.translate(0, -middle, 0);
                    float iw = s.iris, ih = s.iris;
                    if (s.iris < 0.99f) { float even = mesh[BELLY_WIDE] / mesh[BELLY_HIGH]; iw *= Mth.lerp(s.iris, 1 / Math.max(1, even), 1); ih *= Mth.lerp(s.iris, Math.min(1, even), 1); }
                    pose.scale(iw, ih, 1.02f);
                    pose.translate(0, middle, 0);
                    w.add(w.glow, glass, lit(s.belly, s.bright));
                    if ((s.pattern > 0 || s.level >= 0) && raised != Dim.CORONA && p.shade <= 0) {
                        pose.translate(0, -low / 16f, 0);
                        w.front = pose.last().copy();
                    }
                }
            }
            pose.popPose();

            for (int i = 0; i < 2; i++) paw(w, p, i, wide, deep, torso, top, bellyWide, Math.min(bellyHigh + low, top - 14), drawn, s.half == (i == DimPose.R ? 1 : -1));
        }

        if (body && s.guest) ribbon(w, wide, deep, torso);
        if (body && caller) DimGrown.outside(w, s, wide, deep, torso);

        // The head, turning about its neck.
        // Pressed on the glass, the face comes as far forward as the belly.
        w.move(p.headSide * 32, -(top - 11) - p.headUp * 32, -0.2f - Math.max(0, deep / 2 + 0.4f - 8) * p.touch);
        pose.rotate(Axis.ZP.rotationDegrees(p.headRoll));
        w.move(0, -11, 0);
        String name = caller ? DimGrown.caller(s) : kind.name().toLowerCase(Locale.ROOT);
        if (body) {
            w.add(w.skin, "head_" + name, -1);
            w.add(w.drawn, "head_" + name, -1);
            if (!s.outline) w.add(w.spill, "head_" + name, spill);
        }
        float pop = s.filling && tuftLit ? DimPose.keys(s.fill, 30, 0.7f, 32, 1.22f, 34, 0.95f, 36, 1) : 1, taller = Math.min(1.35f, 1 / fit);
        if (s.hiding) {
            // Gone dark. Only the tip of its wick still glows, and gives it away.
            w.move(0.12f * p.wick, 0, 0);
            w.add(w.glow, "glow_tip_0", 0.4f * p.wick, 1, taller, lit(s.tuft, 0.62f + 0.16f * DimPose.wave(s.of.now, 37)));
        } else {
            // Of one that has stepped back, only the eyes; in an abyssal light's blackout, the tip of its tuft too (section 5, rule 7).
            boolean plain = kind == Kind.STUB && !caller;
            if (!s.eyesOnly && s.flame > 0 && !drawn) {
                DimGrown.flame(w, s, s.flame, pop, taller, s.tuft);
                if (!plain) for (int i = 0; i < DimPose.PIECES; i++) bit(w, s, kind, name, i, pop, taller, tuftLit);
            } else if (!s.eyesOnly && plain && p.bend < 1) bent(w, s, taller);
            else if (!s.eyesOnly) for (int i = 0; i < DimPose.PIECES; i++) bit(w, s, kind, name, i, pop, taller, tuftLit);
            else if (s.blackout) w.add(w.glow, "glow_tip_0", 0.4f * p.wick, 1, taller, lit(s.tuft, 0.6f));
            if (s.yours && !s.eyesOnly && kind != Kind.STUB && s.flame == 0) bit(w, s, Kind.STUB, "stub", 0, pop, taller, tuftLit);
            if (!s.eyesOnly && !drawn) {
                if (s.streak != 0 && !caller && p.bend >= 1) {
                    pose.pushPose();
                    if (s.flame > 0) w.move(0.6f, -4, -0.8f);
                    w.add(w.glow, "glow_streak_0", p.wick, 1.1f, taller * p.wickHigh, lit(s.streak, 1.05f * p.gutter));
                    pose.popPose();
                }
                if (!caller) DimGrown.line(w, s, taller);
                DimGrown.pot(w, s);
            }
            if (p.shade < 0.6f) eyes(w, p, kind);
            if (!s.eyesOnly) mouth(w, p, deep);
        }
        if (p.balance > 0 && !s.eyesOnly) {
            pose.pushPose();
            w.move(p.headRoll * 0.1f, -10.5f - 2 * p.balance * Mth.abs(Mth.sin(s.of.into * 0.35f)), 0);
            w.add(w.glow, "mote", 0, p.balance * 1.3f, p.balance * 1.3f, 0xFFFFFFFF);
            pose.popPose();
        }
        if (!s.hiding && !s.eyesOnly) for (int i = 0, n = 0, all = Integer.bitCount(s.sparks & 0x7FF); i < 11; i++) {
            if ((s.sparks >> i & 1) == 0) continue;
            float a = s.of.now * 0.09f + n++ * Mth.TWO_PI / all;
            pose.pushPose();
            w.move(Mth.cos(a) * 10, -4 + 1.5f * Mth.sin(a * 2 + i), Mth.sin(a) * 8);
            // Da'at's has no colour: nothing is there but a glint now and then. The one the star-counter points at swells.
            float glint = i == CLEAR ? Math.max(0, DimPose.wave(s.of.now + 9, 26)) : 1, much = i == CLEAR ? 0.3f + 0.7f * glint * glint * glint : 1, big = 0.9f * (i == CLEAR ? 0.55f + 0.75f * glint * glint * glint : 1) * (n - 1 == s.counted ? 1.9f : 1);
            w.add(w.glow, "mote", i == CLEAR ? 45 : 0, big, big, lit(FLOORS[i], much));
            pose.popPose();
        }
        pose.popPose();
        if (!s.eyesOnly) loose(w, s, top);
        if (p.ladder > 0.05f && s.outline && !s.eyesOnly) {
            pose.pushPose();
            ladder(p, pose, collector);
            pose.popPose();
        }
        if (p.drawn > 0 && p.drawnLit > 0.05f && s.outline && !s.eyesOnly) {
            pose.pushPose();
            drawing(p, pose, collector);
            pose.popPose();
        }

        int full = LightCoordsUtil.pack(15, 15);
        if (s.ghost) {
            // Only its light is in the other pane.
            int pale = (int) (150 * ghostly) << 24 | 0xFFFFFF;
            w.skin.draw(collector, 3, pose, RenderTypes.eyes(BODY), full, pale);
            w.glow.draw(collector, 4, pose, RenderTypes.eyes(BODY), full, pale);
            return;
        }
        w.skin.draw(collector, 0, pose, RenderTypes.entityCutout(BODY), s.lightCoords);
        // Some of its own colour shows whatever the light, or torchlight turns violet to brown.
        if (!s.outline) w.skin.draw(collector, 1, pose, RenderTypes.eyes(BODY), full, (s.half != 0 ? OWN / 2 : (int) (OWN * (1 - p.shade))) << 24 | 0xFFFFFF);
        if (s.half != 0) {
            // The side toward the light, warm, over a body that is otherwise the dark's.
            w.skin.draw(collector, 1, pose, RenderTypes.entityTranslucent(HALF[s.half > 0 ? 1 : 0]), Math.max(s.lightCoords, LightCoordsUtil.pack(12, 0)));
            w.skin.draw(collector, 2, pose, RenderTypes.eyes(HALF[s.half > 0 ? 1 : 0]), full, 0x96FFC48C);
            w.warm.draw(collector, 2, pose, RenderTypes.eyes(BODY), full, 0xC0FFC48C);
        }
        w.glow.draw(collector, 0, pose, RenderTypes.entityCutout(BODY), full);
        w.spill.draw(collector, 2, pose, RenderTypes.eyes(SPILL), full);
        if (drawn) {
            int step = s.outline ? 0 : Mth.clamp(1 + (int) ((s.fill - 7) / 21 * 8), 0, 8);
            w.drawn.draw(collector, 0, pose, RenderTypes.entityCutout(DRAWN[step]), full);
            w.drawn.draw(collector, 3, pose, RenderTypes.eyes(DRAWN[step]), full);
            // The belly's ring and the tuft stay chalk until their own turn comes.
            w.waiting.draw(collector, 0, pose, RenderTypes.entityCutout(DRAWN[0]), full);
            w.waiting.draw(collector, 3, pose, RenderTypes.eyes(DRAWN[0]), full);
        }
        if (p.shade < 0.5f) w.glow.draw(collector, 4, pose, RenderTypes.eyes(BODY), full);
        if (w.front != null) DimBelly.draw(collector, pose, w.front, s, (int) mesh[BELLY_WIDE], (int) mesh[BELLY_HIGH], mesh[DEEP] / 2 + (raised != DimGrown.NONE ? 2.4f : 1));
    }

    /** A guest's ribbon, round the top of its body under its chin. */
    private void ribbon(Work w, float wide, float deep, float torso) {
        w.pose.pushPose();
        w.move(0, 3 - torso, 0);
        w.pose.scale((Math.min(wide, 24) + 1) / 18, 1, (deep + 1.4f) / 17);
        w.add(w.glow, "ribbon", 0xFFD8C8D0);
        w.pose.popPose();
    }

    /**
     * The one long sleeper that a whole household becomes (section 9), drawn at once by whoever is its head: a body lying along the window, its
     * breath running from one end to the other, everyone's belly light in its flank and everyone's tuft along its back.
     */
    void sleeper(DimRenderer.State s, PoseStack pose, SubmitNodeCollector collector) {
        Work w = new Work(pose);
        float t = s.of.now, all = 0;
        for (DimSleeper.Length l : s.sleeper) if (l.layer() == 0) all += CELL * l.come();
        float come = Mth.clamp(s.of.into / 9, 0, 1), grown = DimPose.keys(s.of.into, 0, 0.5f, 7, 1.08f, 11, 0.98f, 15, 1), body = Math.max(all, 46) * grown;
        pose.pushPose();
        pose.scale(-0.5f, -0.5f, 0.5f);
        // From the viewer's left end of its cell.
        w.move(-CELL / 2, 0, 0);
        float from = 18, to = body - 15;
        w.move(from, 0, 0);
        lie(w, "sleeper_chest", 1, back(t, from, body) * grown);
        w.move(-from, 0, 0);
        int slices = Math.max(1, Math.round((to - from) / 8));
        float each = (to - from) / slices;
        for (int i = 0; i < slices; i++) {
            pose.pushPose();
            w.move(from + i * each, 0, 0);
            lie(w, "sleeper_flank_" + i % 4, each / 8 + 0.002f, back(t, from + (i + 0.5f) * each, body) * grown);
            pose.popPose();
        }
        pose.pushPose();
        w.move(to, 0, 0);
        lie(w, "sleeper_rump", 1, back(t, to, body) * grown);
        w.add(w.skin, "sleeper_tail", -1);
        w.move(-4.5f, -2.6f, -13);
        w.add(w.glow, "glow_tip_0", 8 * DimPose.wave(t, 70), 1.2f, 1.3f, lit(s.tuft, 1));
        pose.popPose();

        // Everyone's own light, where each lay down, and over it on its back everyone's own tuft.
        int tuft = s.tuft;
        List<float[]> glows = new ArrayList<>();
        for (DimSleeper.Length l : s.sleeper) {
            float in = Mth.clamp((l.into() - 5) / 8, 0, 1), at = l.along() * CELL + CELL / 2, x = 38 + (at - CELL / 2 + 4) / Math.max(1, all) * (body - 38 - 8), tall = back(t, x, body) * grown;
            if (in <= 0 || x > body - 6) continue;
            float pop = in * (2.1f - 1.1f * in);
            pose.pushPose();
            w.move(x, -(4.2f + l.layer() * 5.9f) * tall, -11.1f + (l.layer() == 2 ? 0.1f : 0));
            float glow = l.bright() * (0.82f + 0.25f * DimPose.wave(t - x * 0.16f, 84));
            // The rounder they are, the bigger their light.
            float big = pop * (0.98f + 0.11f * Math.max(0, l.stage()));
            pose.scale(big, big * (l.stage() < 0 ? 1.08f : 0.94f), 1);
            w.add(w.glow, "sleeper_light", lit(l.belly(), 0.35f + 0.75f * glow));
            glows.add(new float[] {x, (4.2f + l.layer() * 5.9f) * tall, 11.5f * big, l.belly(), glow * in});
            pose.popPose();
            pose.pushPose();
            w.move(x + (l.layer() == 2 ? 5.5f : l.layer() == 0 ? -5 : 0), -22.9f * tall, l.layer() == 1 ? 1 : -4);
            pose.scale(0.72f * pop, 0.72f * pop, 0.72f);
            s.tuft = l.tuft();
            for (int i = 0; i < DimPose.PIECES; i++) bit(w, s, l.kind(), l.kind().name().toLowerCase(Locale.ROOT), i, 1, 1, true);
            pose.popPose();
        }
        s.tuft = tuft;

        // Its head, on its paws, with a bubble at its nose.
        float rise = DimPose.wave(t, 84);
        pose.pushPose();
        w.move(16, 0, -8.6f);
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            w.move(side * 8.5f, 0, -2.9f);
            w.add(w.skin, "sleeper_paw", -1);
            pose.popPose();
        }
        w.move(0, -2.6f - 0.7f * rise, 0);
        pose.rotate(Axis.ZP.rotationDegrees(3 + rise));
        pose.scale(come, come * (1 + 0.02f * rise), 1);
        w.add(w.skin, "sleeper_head", -1);
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            w.move(side * 7.5f, -8, -6.9f);
            w.add(w.glow, "happy", 180, 1.35f, 1.35f, 0xFF000000 | SHUT);
            pose.popPose();
        }
        pose.pushPose();
        w.move(0, -3.4f, -7.8f);
        float puff = 0.45f + 0.75f * (0.5f + 0.5f * rise);
        w.move(1.2f * puff, -0.6f * puff, 0);
        w.add(w.glow, "bubble", 0, puff, puff, -1);
        pose.popPose();
        w.move(0, -17.4f, -1);
        pose.scale(1.2f, 1.2f, 1.2f);
        for (int i = 0; i < DimPose.PIECES; i++) bit(w, s, s.of.kind, s.of.kind.name().toLowerCase(Locale.ROOT), i, 1, 1, true);
        pose.popPose();
        pose.popPose();

        int full = LightCoordsUtil.pack(15, 15);
        w.skin.draw(collector, 0, pose, RenderTypes.entityCutout(BODY), s.lightCoords);
        w.skin.draw(collector, 1, pose, RenderTypes.eyes(BODY), full, OWN << 24 | 0xFFFFFF);
        w.glow.draw(collector, 0, pose, RenderTypes.entityCutout(BODY), full);
        w.glow.draw(collector, 4, pose, RenderTypes.eyes(BODY), full);
        // Each light on the fur round it.
        collector.order(3).submitCustomGeometry(pose, RenderTypes.eyes(Shaders.WHITE), (at, vc) -> {
            for (float[] g : glows) for (int ring = 0; ring < 3; ring++) for (int i = 0; i < 12; i++) {
                float a = i * Mth.TWO_PI / 12, b = (i + 1) * Mth.TWO_PI / 12, near = g[2] * RINGS[ring], far = g[2] * RINGS[ring + 1];
                int in = Math.clamp((int) (SHINE[ring] * g[4]), 0, 255) << 24 | (int) g[3], out = Math.clamp((int) (SHINE[ring + 1] * g[4]), 0, 255) << 24 | (int) g[3];
                shine(at, vc, g, a, near, in);
                shine(at, vc, g, a, far, out);
                shine(at, vc, g, b, far, out);
                shine(at, vc, g, b, near, in);
            }
        });
    }

    private static final float CELL = 32;
    /** How far out the light of one belly on the long sleeper's flank reaches, and how strong it is there. */
    private static final float[] RINGS = {0, 0.45f, 0.72f, 1.05f}, SHINE = {150, 130, 55, 0};

    private static void shine(PoseStack.Pose at, com.mojang.blaze3d.vertex.VertexConsumer vc, float[] g, float a, float far, int argb) {
        vc.addVertex(at, -(g[0] - CELL / 2 + Mth.cos(a) * far) / 32, Math.max(0.01f, (g[1] + 0.8f * Mth.sin(a) * far) / 32), -11.06f / 32).setColor(argb).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.pack(15, 15)).setNormal(at, 0, 0, -1);
    }

    /** How high the long sleeper's back stands so far along, as its breath goes by. */
    private static float back(float t, float x, float body) {
        return 0.84f + 0.3f * (float) Math.pow(Mth.sin(Mth.PI * Mth.clamp((x - 6) / (body - 6), 0, 1)), 0.75) + 0.05f * DimPose.wave(t - x * 0.16f, 84);
    }

    private static void lie(Work w, String part, float wide, float high) {
        w.pose.pushPose();
        w.pose.scale(wide, high, 1);
        w.add(w.skin, part, -1);
        w.pose.popPose();
    }

    /** The build it wants beside it, in one line of chalk in the air: body, head and tuft, and the belly in its own colour. */
    private static void drawing(DimPose p, PoseStack pose, SubmitNodeCollector collector) {
        float[] size = SIZES[p.drawnAs + 2];
        List<int[]> line = new ArrayList<>(), left = new ArrayList<>();
        int last = 0;
        for (int y = 0; y <= size[TOP]; y++) {
            int in = y == 0 || y >= size[TORSO] - 1 && y < size[TORSO] ? 1 : 0, half = y < size[TORSO] ? (int) size[WIDE] / 2 - in : y >= size[TOP] - 1 ? 7 : 9;
            if (y == size[TOP]) half = 1;
            for (int x = last; ; x += Integer.signum(half - last)) {
                line.add(new int[] {x, y});
                left.addFirst(new int[] {-x, y});
                if (x == half) break;
            }
            last = half;
        }
        // The tuft goes on at the top, and then down the other side.
        int top = (int) size[TOP];
        for (int[] q : new int[][] {{2, top + 1}, {2, top + 2}, {3, top + 3}, {3, top + 4}, {2, top + 5}, {1, top + 5}, {0, top + 4}, {-1, top + 3}, {-2, top + 2}, {-2, top + 1}}) line.add(q);
        line.addAll(left);
        int many = Math.round(line.size() * p.drawn);
        float wide = size[BELLY_WIDE] / 2, high = size[BELLY_HIGH];
        for (int pass = 0; pass < 2; pass++) {
            RenderType type = pass == 0 ? RenderTypes.entityCutout(Shaders.WHITE) : RenderTypes.eyes(Shaders.WHITE);
            collector.order(pass * 5).submitCustomGeometry(pose, type, (at, vc) -> {
                for (int i = 0; i < many; i++) {
                    int[] q = line.get(i);
                    boolean tuft = q[1] > top;
                    // The end it's drawing now is a little brighter.
                    ink(at, vc, p.drawnX + q[0], q[1], 1.5f, lit(tuft ? Kind.STUB.tuft : 0xFFE2B2, p.drawnLit * (many - i < 5 && p.drawn < 1 ? 1.4f : 1)));
                }
                if (p.drawn >= 1) for (float x = -wide; x < wide; x++) for (float y = 1; y < high; y++) if ((x > -wide + 1 && x < wide - 2 || y < high - 2)) ink(at, vc, p.drawnX + x + 0.5f, y, 1, lit(0xFFA028, p.drawnLit * 0.85f));
            });
        }
    }

    /** The ladder of one that wants to be high up, in chalk behind it, and the clouds it leaves below. */
    private static void ladder(DimPose p, PoseStack pose, SubmitNodeCollector collector) {
        String[] cloud = {"...###....", ".#######..", "##########", ".########."};
        for (int pass = 0; pass < 2; pass++) {
            RenderType type = pass == 0 ? RenderTypes.entityCutout(Shaders.WHITE) : RenderTypes.eyes(Shaders.WHITE);
            collector.order(pass * 5).submitCustomGeometry(pose, type, (at, vc) -> {
                int chalk = lit(0xFFE2B2, 0.62f * p.ladder), white = lit(0xE8F0FF, 0.85f * p.ladder);
                for (int side = -1; side <= 1; side += 2) for (float y = 1; y < 31; y++) ink(at, vc, side * 13, y, 1.4f, chalk, 0.2f);
                for (float y = 8 - p.climbed % 8; y < 31; y += 8) if (y > 0.7f) for (float x = -12; x <= 12; x++) ink(at, vc, x, y, 1.4f, chalk, 0.2f);
                // One to each side, and one that ends under its feet.
                for (int i = 0; i < 4; i++) {
                    float x0 = new float[] {-17, 5, -15, 4}[i], y0 = new float[] {34, 48, 66, 69}[i] - p.climbed;
                    for (int r = 0; r < cloud.length; r++) for (int c = 0; c < cloud[r].length(); c++) {
                        float y = y0 - r, x = x0 + c * 1.1f;
                        if (cloud[r].charAt(c) == '#' && y > 0.6f && y < 31) ink(at, vc, Math.clamp(x, -15.5f, 15.5f), y, 1.15f, white, -0.44f);
                    }
                }
            });
        }
    }

    /** One square of a drawing in the air, in pixels to the viewer's right of the middle of the cell and up from its floor. */
    private static void ink(PoseStack.Pose at, com.mojang.blaze3d.vertex.VertexConsumer vc, float x, float y, float big, int argb) {
        ink(at, vc, x, y, big, argb, -0.43f);
    }

    private static void ink(PoseStack.Pose at, com.mojang.blaze3d.vertex.VertexConsumer vc, float x, float y, float big, int argb, float z) {
        float h = big / 2;
        for (int i = 0; i < 4; i++) {
            float cx = x + (i == 0 || i == 1 ? -h : h), cy = y + (i == 1 || i == 2 ? h : -h);
            vc.addVertex(at, -cx / 32, cy / 32, z).setColor(argb).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.pack(15, 15)).setNormal(at, 0, 0, -1);
        }
    }

    private void paw(Work w, DimPose p, int i, float wide, float deep, float torso, float top, float bellyWide, float bellyHigh, boolean drawn, boolean lit) {
        int side = i == DimPose.R ? 1 : -1;
        float raise = p.raise[i], out = Mth.clamp((raise - 0.2f) / 0.35f, 0, 1);
        w.pose.pushPose();
        // Folded over the belly's edge at rest, and from the shoulder when raised.
        float narrow = bellyWide < 9 ? 4 : 2.5f, hide = p.hide[i];
        if (hide > 0) raise = Mth.lerp(hide, raise, 1.2f);
        if (hide > 0.02f) w.move(side * Mth.lerp(hide, 0, 4.8f - Mth.lerp(out, bellyWide / 2 + narrow, wide / 2 - 3.5f)), Mth.lerp(hide, 0, Mth.lerp(out, bellyHigh + 2.5f, torso * 0.62f) - top + 11.5f), Mth.lerp(hide, 0, deep / 2 - 10));
        w.move(side * Mth.lerp(out, bellyWide / 2 + narrow, wide / 2 - 3.5f), -Mth.lerp(out, bellyHigh + 2.5f, torso * 0.62f), -deep / 2 - Mth.lerp(out, 0.6f, 0.2f));
        w.pose.rotate(Axis.ZP.rotationDegrees(side * (38 - 190 * raise)));
        w.pose.rotate(Axis.XP.rotationDegrees(-80 * p.reach[i]));
        // A raised paw may not go through the ceiling.
        float room = (31 - torso * 0.62f) / 7, high = p.longer[i];
        if (hide > 0) high = Mth.lerp(hide, high, 1.45f);
        else if (raise > 0.6f) high = Math.min(high, room);
        w.add(w.skin, "paw", 0, 1, high, -1);
        if (lit) w.add(w.warm, "paw", 0, 1, high, -1);
        if (drawn) w.add(w.drawn, "paw", 0, 1, high, -1);
        w.pose.popPose();
    }

    /** Pieces that lie flat on a face, or hang in the air, and don't swing or stretch with the wick. */
    private static boolean flat(Kind kind, int i) {
        return switch (kind) {
            case GRIN -> i > 0;
            case COAL -> i < 3;
            case SMOULDER, BELL, LUMP -> i == 1;
            case BLOT, CINDER -> i == 3;
            default -> false;
        };
    }

    /** What colour each piece burns: a between-kind burns in the colours of both its lights (section 14). */
    private static int colour(Kind kind, int i, int own) {
        Kind of = switch (kind) {
            case TWIN -> i == 1 ? Kind.FORK : null;
            case GLINT -> i == 0 ? Kind.CROWN : Kind.FIN;
            case SOOT -> i == 0 ? Kind.PLUME : Kind.STAIR;
            case BELL -> i == 0 ? Kind.HOOP : Kind.FAN;
            case MOSS -> i == 0 ? Kind.CAP : null;
            case SMOULDER -> i == 0 ? Kind.PLUME : Kind.COAL;
            case FROST -> i == 0 ? Kind.SPIRE : Kind.FIN;
            case ECHO_EAR -> i == 0 ? Kind.VEE : Kind.FAN;
            case LUMP -> i == 0 ? Kind.CAP : Kind.GRIN;
            case NEEDLE -> i == 0 ? Kind.SPIRE : Kind.STAIR;
            case WEEP -> i == 0 ? Kind.TEAR : Kind.FORK;
            default -> null;
        };
        return of == null ? own : of.tuft;
    }

    /** One piece of a head or a tuft. taller makes up for a body that had to give way to it. */
    private void bit(Work w, DimRenderer.State s, Kind kind, String name, int i, float size, float taller, boolean lit) {
        DimPose p = s.p;
        String horn = "horn_" + name + "_" + i, glow = "glow_" + name + "_" + i;
        if (!root.hasChild(glow) && !root.hasChild(horn)) return;
        // The fish's eye goes wherever the fish does.
        int at = kind == Kind.SITTER ? 0 : i;
        float roll = p.wick * (s.caller >= 0 ? 0.35f : SWINGS[kind.ordinal()]) + p.bit[at], high = p.bitHigh[at] * size * taller, wide = p.bitWide[at] * size;
        w.pose.pushPose();
        w.move(p.bitX[at], -p.bitY[at], 0);
        if (flat(kind, i)) roll = p.bit[at];
        else switch (kind) {
            case PLUME -> {
                w.move(p.bit[i] + p.wick * 0.05f * i, 0, 0);
                roll = 0;
                high *= p.wickHigh;
            }
            case TEAR -> { if (i == 1) { w.move(p.wick * 0.02f, p.bit[1], -9.5f * Math.min(1, p.bit[1])); roll = 0; wide = p.bitHigh[1] * size; } }
            case DRIFT -> {
                if (i > 0) {
                    float a = (p.bit[i] + i * 80) * Mth.DEG_TO_RAD;
                    w.move(2 * Mth.sin(a), 2 * Mth.cos(a * 0.7f), 0);
                    roll = p.bit[i];
                }
            }
            case FIN -> roll = p.bit[i] + (i == 0 ? -1 : i == 1 ? 1 : 0) * 0.1f * p.wick;
            default -> high *= p.wickHigh;
        }
        if (root.hasChild(horn) && !s.eyesOnly) {
            w.add(w.skin, horn, roll, wide, high, -1);
            w.add(w.drawn, horn, roll, wide, high, -1);
        }
        if (lit) {
            int colour = kind == Kind.STUB && s.of.kind != Kind.STUB ? Kind.STUB.tuft : colour(kind, i, s.tuft);
            float much = (s.eyesOnly ? 0.5f : 1) * p.bitLight[at] * p.gutter * (s.asleep ? 0.55f : 0.72f + 0.28f * Math.min(1, s.bright));
            if (much > 0.02f || p.shade > 0.3f) w.add(w.glow, glow, roll, wide, high, lit(colour, much));
        } else w.add(w.waiting, glow, roll, wide, high, -1);
        w.pose.popPose();
    }

    /** The wick of one that has only just caught, in three pieces: straight, and then bent as everybody's is. */
    private void bent(Work w, DimRenderer.State s, float taller) {
        float b = s.p.bend;
        for (int i = 0; i < 3; i++) {
            w.pose.pushPose();
            w.move(i * i * 0.5f * b + i * 0.5f * b, i == 2 ? -3 * (1 - b) : 0, 0);
            w.add(w.glow, "glow_bend_" + i, s.p.wick * b, 1, taller, lit(s.tuft, 0.9f));
            w.pose.popPose();
        }
    }

    private void eyes(Work w, DimPose p, Kind kind) {
        boolean bumps = DimRenderer.high(kind);
        for (int side = -1; side <= 1; side += 2) {
            w.pose.pushPose();
            w.move(side * (bumps ? 7 : 4), bumps ? -2 : 6, -8.6f);
            w.pose.rotate(Axis.ZP.rotationDegrees(side * p.eyeRoll));
            if (p.happy > 0.5f && p.page <= 0) {
                w.move(0, -0.4f, 0);
                w.add(w.glow, "happy", 0, big(p), 1.15f, -1);
                w.pose.popPose();
                continue;
            }
            float open = Math.max(0.16f, p.lid), big = p.eyeWide;
            w.add(w.glow, "eye", 0, big, big * open, p.lid < 0.2f ? 0xFF000000 | SHUT : -1);
            if (p.lid > 0.25f) {
                // Kept inside the eye.
                w.move(0.78f * Mth.clamp(p.eyeX, -1, 1) * big, 0.8f * Mth.clamp(p.eyeY, -1, 1) * open * big, -0.7f);
                float dot = 1 + (big - 1) * 0.5f;
                w.add(w.glow, "pupil", 0, dot, dot * Math.min(1, open * 1.1f), -1);
            }
            w.pose.popPose();
        }
    }

    private static float big(DimPose p) {
        return Math.min(1.2f, p.eyeWide);
    }

    private void mouth(Work w, DimPose p, float deep) {
        if (p.mouth <= 0.05f && p.tongue <= 0.05f) return;
        w.pose.pushPose();
        w.move(0, 10.6f, -Math.max(8, deep / 2) - 0.7f);
        float open = Math.max(Math.min(1, p.mouth), p.tongue > 0.05f ? 0.8f : 0);
        w.add(w.glow, "mouth", 0, 0.6f + 0.4f * open, open, -1);
        if (p.tongue > 0.05f) {
            w.move(0, 0.4f, -0.8f);
            w.add(w.glow, "tongue", 0, 1, p.tongue, -1);
        }
        w.pose.popPose();
    }

    /** Bubbles, snow and smoke, which belong to the cell and not to the body. */
    private void loose(Work w, DimRenderer.State s, float top) {
        DimPose p = s.p;
        if (s.hiding || p.bubbles <= 0 && p.snow <= 0 && p.smoke <= 0 && p.speck <= 0 && p.page <= 0) return;
        w.pose.pushPose();
        w.pose.translate(-p.side, 0, 0);
        w.pose.scale(-0.5f, -0.5f, 0.5f);
        if (p.speck > 0) {
            w.pose.pushPose();
            w.move(p.speckX, -p.speckY, -13.4f);
            w.add(w.glow, "mote", 45, p.speckBig, p.speckBig, lit(p.speckColour, p.speck));
            w.pose.popPose();
        }
        if (p.page > 0.05f) {
            // Held up beside its face, clear of both eyes.
            w.pose.pushPose();
            w.move(-12.5f, -9.5f, -13.6f);
            w.add(w.glow, "page", -7 + 2.5f * DimPose.wave(s.of.now, 50), p.page, p.page, -1);
            w.pose.popPose();
        }
        if (p.bubbles > 0 && p.bubbles < 1) for (int i = 0; i < 6; i++) {
            float f = p.bubbles * 1.75f - i * 0.15f;
            if (f <= 0 || f >= 1) continue;
            w.pose.pushPose();
            w.move((i % 2 == 0 ? 1 : -1) * (3 + i) + 2 * Mth.sin(f * 9 + i), -9 - 19 * f, -10);
            float big = (0.5f + 0.7f * f + 0.12f * (i % 3)) * (f > 0.92f ? 1.35f : 1);
            w.add(w.glow, "bubble", 0, big, big, -1);
            w.pose.popPose();
        }
        if (p.snow > 0 && p.snow < 1) for (int i = 0; i < 9; i++) {
            float fall = Mth.clamp((p.snow - i * 0.022f) / 0.2f, 0, 1), fly = Mth.clamp((p.snow - 0.42f - i % 3 * 0.05f) / 0.28f, 0, 1);
            if (fall <= 0 || fly >= 1) continue;
            float x = (i - 4) * 1.9f, away = i < 4 ? -1 : 1, rest = -top - 1 - (i % 2) * 1.6f;
            w.pose.pushPose();
            w.move(x + away * 13 * fly, Mth.lerp(fall, -31, rest * 0.94f) + (-10 * fly + 32 * fly * fly), -3 - i % 3 * 2);
            w.add(w.glow, "mote", 0, 1.3f, 1.3f, -1);
            w.pose.popPose();
        }
        if (p.smoke > 0 && p.smoke < 1) {
            w.pose.pushPose();
            float big = 0.5f + 0.9f * p.smoke;
            // From its mouth, or off the top of a head that burns.
            w.move(2 * Mth.sin(p.smoke * 5), p.smokeHigh ? -23 - 5 * p.smoke : -12 - 14 * p.smoke, p.smokeHigh ? -9 : -13);
            w.add(w.glow, "smoke", 8 * Mth.sin(p.smoke * 6), big, big * (1 - 0.3f * p.smoke), lit(s.tuft, 1.2f - 0.7f * p.smoke));
            w.pose.popPose();
        }
        w.pose.popPose();
    }
}
