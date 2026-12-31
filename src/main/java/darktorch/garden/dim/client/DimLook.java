package darktorch.garden.dim.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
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
    private static final String[] BUILDS = {"long2", "long1", "plain", "round1", "round2"};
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
    private static final int[] FLOORS = {0xFFFFFF, 0xB8C4FF, 0x8A6CFF, 0xB060FF, 0x58A8FF, 0xFF4838, 0xFFC840, 0x48E078, 0xFF9038, 0xC8B8FF, 0xB89058};

    private static final Identifier BODY = skin("body"), SPILL = skin("spill");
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
    private record Piece(ModelPart part, PoseStack.Pose at, float roll, float wide, float high, int colour) {}

    /** The pieces drawn with one texture in one way. */
    private static final class Pile {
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
                    q.part.render(own, vc, light, OverlayTexture.NO_OVERLAY, tint == -1 ? q.colour : tint);
                }
            });
        }
    }

    /** Everything one Dim is made of this time round. */
    private final class Work {
        final PoseStack pose;
        /** The front of the belly, where a pattern goes. */
        PoseStack.Pose front;
        final Pile skin = new Pile(), glow = new Pile(), spill = new Pile(), drawn = new Pile(), waiting = new Pile(), warm = new Pile();

        Work(PoseStack pose) {
            this.pose = pose;
        }

        void add(Pile pile, String part, float roll, float wide, float high, int colour) {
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

    void submit(DimRenderer.State s, PoseStack pose, SubmitNodeCollector collector) {
        DimPose p = s.p;
        Kind kind = s.of.kind;
        int k = kind.ordinal();
        float wide = size(s.stage, WIDE), deep = size(s.stage, DEEP), torso = size(s.stage, TORSO), top = size(s.stage, TOP), bellyWide = size(s.stage, BELLY_WIDE), bellyHigh = size(s.stage, BELLY_HIGH);
        if (s.of.act == darktorch.garden.dim.Dim.HEAP && s.of.arg >= DimPose.LONG_ONE) {
            sleeper(s, pose, collector);
            return;
        }
        // Its tuft is the same size at every build. Where a tall body leaves too little room for it, the body gives way.
        float reach = REACH[k], fit = Math.min(1, (ROOM - reach) / top), high = p.high, up = p.up;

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
        across = Math.min(across, 31.5f / Math.max(wide, 20));
        if (p.heap > 0) {
            high = Mth.lerp(p.heap, Math.min(high, 1), BRICK_HIGH / (top * fit) * p.high);
            across = Mth.lerp(p.heap, 1, BRICK_WIDE / Math.max(wide, HEADS[k]));
        }
        // Hanging, its top is at the ceiling and it swings from there.
        float hang = p.hung * Math.max(0, room - tall * high);
        float front = (deep / 2 + 1) / 32 * p.deep, out = Mth.lerp(p.touch, p.out, 0.47f - front);

        Work w = new Work(pose);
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

        boolean body = !s.eyesOnly && !s.hiding, drawn = s.outline || s.filling, tuftLit = !drawn || s.filling && s.fill >= DimRenderer.TUFT_LIGHTS;
        String build = BUILDS[Mth.clamp(Math.round(s.stage) + 2, 0, 4)];
        float[] mesh = SIZES[Mth.clamp(Math.round(s.stage) + 2, 0, 4)];
        int spill = Math.clamp((int) (230 * Math.min(1.1f, s.bright * s.halo) * s.iris), 0, 255) << 24 | s.belly;
        if (body) {
            pose.pushPose();
            pose.scale(wide / mesh[WIDE], torso / mesh[TORSO], deep / mesh[DEEP]);
            w.add(w.skin, "torso_" + build, -1);
            w.add(w.drawn, "torso_" + build, -1);
            if (!s.outline) w.add(w.spill, "torso_" + build, spill);
            pose.popPose();

            pose.pushPose();
            float bw = bellyWide / mesh[BELLY_WIDE] * p.belly, bh = bellyHigh / mesh[BELLY_HIGH] * p.belly, bd = deep / mesh[DEEP];
            pose.scale(bw, bh, bd);
            if (s.outline) w.add(w.waiting, "belly_" + build, -1);
            else {
                if (s.socket > 0) {
                    // The empty place behind a belly that is closing or filling.
                    pose.pushPose();
                    pose.translate(0, 0, 0.012f);
                    if (s.filling) w.add(w.waiting, "belly_" + build, -1);
                    else w.add(w.glow, "belly_" + build, 0xFF000000 | EMPTY);
                    pose.popPose();
                }
                if (s.iris > 0.03f) {
                    // It closes on its own middle, which is the middle of the round part and not of the floor.
                    float middle = mesh[BELLY_HIGH] * 0.5f / 16;
                    pose.translate(0, -middle, 0);
                    float iw = s.iris, ih = s.iris;
                    if (s.iris < 0.99f) { float even = mesh[BELLY_WIDE] / mesh[BELLY_HIGH]; iw *= Mth.lerp(s.iris, 1 / Math.max(1, even), 1); ih *= Mth.lerp(s.iris, Math.min(1, even), 1); }
                    pose.scale(iw, ih, 1.02f);
                    pose.translate(0, middle, 0);
                    w.add(w.glow, "belly_" + build, lit(s.belly, s.bright));
                    if (s.pattern > 0) w.front = pose.last().copy();
                }
            }
            pose.popPose();

            for (int i = 0; i < 2; i++) paw(w, p, i, wide, deep, torso, bellyWide, bellyHigh, drawn, s.half == (i == DimPose.R ? 1 : -1));
        }

        if (body && s.guest) ribbon(w, wide, deep, torso);

        // The head, turning about its neck.
        // Pressed on the glass, the face comes as far forward as the belly.
        w.move(p.headSide * 32, -(top - 11) - p.headUp * 32, -0.2f - Math.max(0, deep / 2 + 0.4f - 8) * p.touch);
        pose.rotate(Axis.ZP.rotationDegrees(p.headRoll));
        w.move(0, -11, 0);
        String name = kind.name().toLowerCase(Locale.ROOT);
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
            for (int i = 0; i < DimPose.PIECES; i++) bit(w, s, kind, name, i, pop * (s.eyesOnly ? 0.6f : 1), taller, tuftLit);
            if (s.yours && kind != Kind.STUB) bit(w, s, Kind.STUB, "stub", 0, pop, taller, tuftLit);
            eyes(w, p, kind);
            mouth(w, p, deep);
        }
        if (p.balance > 0) {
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
            w.add(w.glow, "mote", 0, 0.9f, 0.9f, 0xFF000000 | FLOORS[i]);
            pose.popPose();
        }
        pose.popPose();
        loose(w, s, top);

        int full = LightCoordsUtil.pack(15, 15);
        w.skin.draw(collector, 0, pose, RenderTypes.entityCutout(BODY), s.lightCoords);
        // Some of its own colour shows whatever the light, or torchlight turns violet to brown.
        if (!s.outline) w.skin.draw(collector, 1, pose, RenderTypes.eyes(BODY), full, (s.half != 0 ? OWN / 2 : OWN) << 24 | 0xFFFFFF);
        if (s.half != 0) {
            // The side toward the light, warm, over a body that is otherwise the dark's.
            w.skin.draw(collector, 1, pose, RenderTypes.entityCutout(HALF[s.half > 0 ? 1 : 0]), Math.max(s.lightCoords, LightCoordsUtil.pack(12, 0)));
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
        w.glow.draw(collector, 4, pose, RenderTypes.eyes(BODY), full);
        if (w.front != null) DimBelly.draw(collector, pose, w.front, s, (int) mesh[BELLY_WIDE], (int) mesh[BELLY_HIGH], mesh[DEEP] / 2 + 1);
    }

    /** A guest's ribbon, round the top of its body under its chin. */
    private void ribbon(Work w, float wide, float deep, float torso) {
        w.pose.pushPose();
        w.move(0, 3 - torso, 0);
        w.pose.scale((Math.min(wide, 24) + 1) / 18, 1, (deep + 1.4f) / 17);
        w.add(w.glow, "ribbon", 0xFFD8C8D0);
        w.pose.popPose();
    }

    /** One cell's length of the long sleeper that a whole household becomes (section 9): flank and belly light, its sleeping head at one end and a tail at the other. */
    private void sleeper(DimRenderer.State s, PoseStack pose, SubmitNodeCollector collector) {
        DimPose p = s.p;
        int part = s.of.arg & 3, row = s.of.arg >> 2 & 3;
        Work w = new Work(pose);
        pose.pushPose();
        pose.scale(-0.5f, -0.5f, 0.5f);
        float high = (part == 2 ? 20 : 27) / SIZES[4][TORSO] * p.high;
        if (row == 0) {
            pose.pushPose();
            // Each length is a little nearer the glass than the one behind it, so that they overlap as folds do.
            pose.scale(34f / SIZES[4][WIDE], high, 1 - 0.03f * part);
            w.add(w.skin, "torso_round2", -1);
            pose.popPose();
        }
        pose.pushPose();
        w.move((row & 1) * 9 - (part == 0 ? -7 : 4.5f), -2 - row * 8.2f * p.high, 0);
        pose.scale(p.belly, p.belly, 1.02f);
        w.add(w.glow, "belly_round2", lit(s.belly, s.bright));
        pose.popPose();
        if (row == 0 && part < 2) {
            pose.pushPose();
            if (part == 0) {
                w.move(-6, -13 - 0.6f * p.high, -5);
                w.add(w.skin, "head_stub", -1);
                bit(w, s, s.of.kind, s.of.kind.name().toLowerCase(Locale.ROOT), 0, 1, 1, true);
                eyes(w, p, Kind.STUB);
            }
            pose.popPose();
        }
        pose.popPose();
        int full = LightCoordsUtil.pack(15, 15);
        w.skin.draw(collector, 0, pose, RenderTypes.entityCutout(BODY), s.lightCoords);
        w.skin.draw(collector, 1, pose, RenderTypes.eyes(BODY), full, OWN << 24 | 0xFFFFFF);
        w.glow.draw(collector, 0, pose, RenderTypes.entityCutout(BODY), full);
        w.glow.draw(collector, 4, pose, RenderTypes.eyes(BODY), full);
    }

    private void paw(Work w, DimPose p, int i, float wide, float deep, float torso, float bellyWide, float bellyHigh, boolean drawn, boolean lit) {
        int side = i == DimPose.R ? 1 : -1;
        float raise = p.raise[i], out = Mth.clamp((raise - 0.2f) / 0.35f, 0, 1);
        w.pose.pushPose();
        // Folded over the belly's edge at rest, and from the shoulder when raised.
        float narrow = bellyWide < 9 ? 4 : 2.5f;
        w.move(side * Mth.lerp(out, bellyWide / 2 + narrow, wide / 2 - 3.5f), -Mth.lerp(out, bellyHigh + 2.5f, torso * 0.62f), -deep / 2 - Mth.lerp(out, 0.6f, 0.2f));
        w.pose.rotate(Axis.ZP.rotationDegrees(side * (38 - 190 * raise)));
        w.pose.rotate(Axis.XP.rotationDegrees(-80 * p.reach[i]));
        // A raised paw may not go through the ceiling.
        float room = (31 - torso * 0.62f) / 7, high = p.longer[i];
        if (raise > 0.6f) high = Math.min(high, room);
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
        float roll = p.wick * SWINGS[kind.ordinal()] + p.bit[at], high = p.bitHigh[at] * size * taller, wide = p.bitWide[at] * size;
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
            float much = (s.eyesOnly ? 0.5f : 1) * p.bitLight[at] * (s.asleep ? 0.55f : 0.72f + 0.28f * Math.min(1, s.bright));
            if (much > 0.02f) w.add(w.glow, glow, roll, wide, high, lit(colour, much));
        } else w.add(w.waiting, glow, roll, wide, high, -1);
        w.pose.popPose();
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
