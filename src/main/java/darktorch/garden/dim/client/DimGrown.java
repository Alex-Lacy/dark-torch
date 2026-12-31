package darktorch.garden.dim.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.client.Shaders;
import darktorch.garden.dim.Dim;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/**
 * What a raised Dim looks like (the Dark Room spec, sections 17.1, 17.3 and 17.4): the eight grown bodies, the three flames, the rings and the wax of a line, the shadow
 * of what it would become, and the six callers. The parts are written by tools/creatures/garden_dim_dim.py. First draft art; needs Astra review.
 */
final class DimGrown {
    private DimGrown() {}

    static final int NONE = Dim.YOUNG;
    private static final String[] NAMES = {"", "leaper", "beacon", "cowl", "cask", "flicker", "geyser", "lighthouse", "corona"};
    /** By body and build, as in the drawing script: how wide its belly is, how high, and how far off the floor. */
    private static final int[][][] BELLIES = {{},
            {{6, 12, 0}, {6, 11, 0}, {10, 8, 0}, {13, 9, 0}, {14, 11, 0}},
            {{8, 8, 2}, {8, 6, 2}, {12, 4, 2}, {12, 5, 2}, {12, 7, 2}},
            {{6, 12, 0}, {6, 10, 0}, {10, 8, 0}, {14, 9, 0}, {16, 11, 0}},
            {{6, 12, 0}, {8, 11, 0}, {12, 8, 0}, {14, 10, 0}, {16, 12, 0}},
            {{6, 12, 0}, {6, 11, 0}, {8, 8, 0}, {10, 10, 0}, {12, 12, 0}},
            {{6, 7, 7}, {8, 7, 5}, {12, 5, 4}, {16, 6, 5}, {18, 7, 6}},
            {{6, 10, 0}, {6, 8, 0}, {8, 6, 0}, {10, 7, 0}, {10, 9, 0}},
            {{10, 11, 1}, {10, 9, 1}, {12, 8, 0}, {14, 10, 0}, {16, 12, 0}}};
    /** By build: the bottom of the head, how wide the chest is and how deep. */
    static final int[][] FRAMES = {{14, 12, 12}, {12, 14, 14}, {9, 18, 17}, {11, 21, 19}, {13, 23, 20}};
    /** Which of a body's moving pieces burn in its tuft's colour, and which in its belly's, as bits. */
    private static final int[] TUFTS = {0, 2, 0, 0, 0, 0, 0, 0, 63}, BELLIED = {0, 0, 0, 0, 0, 0, 6, 0, 0};
    private static final int BRASS_DROP = 0x9CE8FF;

    static int[] belly(int body, int build) {
        return BELLIES[body][build];
    }

    static String name(int body) {
        return NAMES[body];
    }

    /** Its body below the head, standing in the middle of its floor. */
    static void body(DimLook.Work w, DimRenderer.State s, int body, String build) {
        DimPose p = s.p;
        float t = s.of.now + s.of.id * 13 % 89, breath = DimPose.wave(t, 46);
        String name = NAMES[body];
        w.add(w.skin, "grown_" + name + "_" + build, -1);
        // The Corona keeps its light to its rim.
        if (body != Dim.CORONA) w.add(w.spill, "grown_" + name + "_" + build, s.spill);
        for (int i = 0; i < 6; i++) {
            float roll = 0, wide = 1, high = 1, x = 0, y = 0, light = 1;
            switch (body) {
                case Dim.LEAPER -> {
                    // The spring is pushed together as the body is, and is late in everything.
                    roll = 0.22f * p.wick + 3 * DimPose.wave(t - 8, 58);
                    high = Mth.clamp(1 + 0.05f * DimPose.wave(t, 29) + 0.9f * (p.high - 1) + 0.35f * p.up, 0.4f, 1.3f);
                }
                case Dim.COWL -> roll = (i == 0 ? -1 : 1) * (3 * breath + 0.12f * Math.abs(p.wick)) + 0.1f * p.wick;
                case Dim.CASK -> roll = 0.05f * p.wick;
                case Dim.FLICKER -> {
                    // Each slice of it is where it was a moment ago, and now and then all of them are on the other side.
                    int n = (int) (t / 7);
                    x = (DimPose.chance(s.of.id + i, n) - 0.5f) * 2.4f;
                    if (DimPose.chance(s.of.id, n / 2) < 0.16f) x -= (i % 2 == 0 ? 1 : -1) * 9;
                }
                case Dim.GEYSER -> {
                    if (i == 0) wide = 1 + 0.06f * DimPose.wave(t, 22);
                    else {
                        high = 1 + 0.16f * DimPose.wave(t + i * 5, 15) + 0.5f * Math.max(0, s.bright - 1);
                        light = 0.9f + 0.2f * DimPose.wave(t, 11);
                    }
                }
                case Dim.CORONA -> {
                    wide = 1 + 0.16f * DimPose.wave(t + i * 17, 54) + 0.35f * Math.max(0, s.bright - 1);
                    roll = (i % 2 == 0 ? -1 : 1) * 4 * DimPose.wave(t + i * 9, 70);
                    light = 0.85f + 0.2f * DimPose.wave(t + i * 17, 54);
                }
                default -> { }
            }
            String limb = "limb_" + name + "_" + build + "_" + i;
            if (!w.has(limb)) break;
            w.pose.pushPose();
            w.move(x, -y, 0);
            if ((TUFTS[body] >> i & 1) != 0) w.add(w.glow, limb, roll, wide, high, DimLook.lit(s.tuft, light * gutter(s) * (0.72f + 0.28f * Math.min(1, s.bright))));
            else if ((BELLIED[body] >> i & 1) != 0) w.add(w.glow, limb, roll, wide, high, DimLook.lit(s.belly, light * Math.min(1.2f, s.bright)));
            else w.add(w.skin, limb, roll, wide, high, -1);
            w.pose.popPose();
        }
        if (body == Dim.CASK) {
            // A drop swells at the spout, and falls.
            float c = t % 74 / 74, fall = Math.max(0, c - 0.6f) / 0.4f;
            int[] f = FRAMES[build(build)];
            float x = Math.min(f[1] + 2, 22) / 2f + (f[1] + 2 > 21 ? 3.5f : 5), y = Math.round(Math.max(5, (f[0] + 2) * 0.45f)) - 4;
            w.pose.pushPose();
            w.move(x, -Math.max(0.5f, y * (1 - fall * fall)), 0);
            float big = Mth.clamp(c / 0.5f, 0.1f, 1);
            w.add(w.glow, "mote", 45, big, big, DimLook.lit(s.belly, Math.min(1.3f, s.bright + 0.3f)));
            w.pose.popPose();
        }
        if (body == Dim.GEYSER) for (int i = 0; i < 4; i++) {
            float c = (t / 26 + i * 0.25f) % 1, side = i % 2 == 0 ? -1 : 1;
            w.pose.pushPose();
            w.move(side * (12.5f + 2.5f * c), -FRAMES[build(build)][0] + 1 - 5 * Mth.sin(Mth.PI * c) + 9 * c * c, -1);
            w.add(w.glow, "mote", 45, 0.7f, 0.7f, DimLook.lit(BRASS_DROP, 0.7f + 0.3f * s.bright));
            w.pose.popPose();
        }
        if (body == Dim.LIGHTHOUSE) {
            // A lamp goes round behind the rail.
            float a = t * Mth.TWO_PI / 90, z = Mth.cos(a);
            w.pose.pushPose();
            w.move(13 * Mth.sin(a), -FRAMES[build(build)][0] - 1.5f, -9 * z);
            w.add(w.glow, "mote", 0, 1.5f, 1.5f, DimLook.lit(s.belly, 0.75f + 0.4f * Math.max(0, z)));
            w.pose.popPose();
        }
    }

    private static int build(String name) {
        for (int i = 0; i < DimLook.BUILDS.length; i++) if (DimLook.BUILDS[i].equals(name)) return i;
        return 2;
    }

    /** How much of its tuft's light there is, less what it has put out itself. */
    static float gutter(DimRenderer.State s) {
        return s.p.gutter;
    }

    /** The bent wick and the flame on it. The pose is at the top of the head. */
    static void flame(DimLook.Work w, DimRenderer.State s, int flame, float pop, float taller, int colour) {
        DimPose p = s.p;
        float t = s.of.now + s.of.id * 7 % 61, light = p.bitLight[0] * gutter(s) * (s.asleep ? 0.6f : 0.8f + 0.3f * Math.min(1.4f, s.bright)), roll = 0.45f * p.wick, high = p.bitHigh[0] * p.wickHigh * pop * taller;
        // Not lit yet, it still has its shape.
        w.add(w.skin, "horn_wick_0", roll, 1, 1, -1);
        if (light < 0.03f && p.shade < 0.3f || pop < 0.03f) return;
        w.pose.pushPose();
        w.pose.rotate(Axis.ZP.rotationDegrees(roll));
        w.move(1.4f, -4.6f, 0);
        switch (flame) {
            case Dim.WARM -> w.add(w.glow, "flame_warm_0", 0.25f * p.wick, pop * (1 - 0.05f * DimPose.wave(t, 19)), 1.12f * high * (1 + 0.07f * DimPose.wave(t, 19) + 0.04f * DimPose.wave(t, 7)), DimLook.lit(colour, light));
            case Dim.COLD -> {
                int pale = mix(colour, 0xFFFFFF, 0.42f);
                for (int i = 0; i < 2; i++) w.add(w.glow, "flame_cold_" + i, 0.35f * p.wick + (i == 0 ? -1 : 1) * 5 * DimPose.wave(t + i * 5, 17), pop, high * (1 + 0.2f * DimPose.wave(t + i * 9, 13)), DimLook.lit(pale, light));
            }
            default -> {
                for (int i = 0; i < 7; i++) {
                    float a = t * 0.075f + i * Mth.TWO_PI / 7, z = Mth.sin(a), near = 0.8f - 0.25f * z;
                    w.pose.pushPose();
                    w.move(0.05f * p.wick + 7.2f * Mth.cos(a) * pop, (-3.6f - 1.6f * z * (1 + 0.02f * p.wick)) * high, 5 * z);
                    float big = (0.8f + 0.25f * DimPose.wave(t + i * 11, 21)) * (0.75f + near) * 0.75f;
                    w.add(w.glow, "flame_strange_0", 45, big, big, DimLook.lit(colour, light * (0.65f + near * 0.5f)));
                    w.pose.popPose();
                }
                w.pose.pushPose();
                w.move(0, -0.6f, 0);
                w.add(w.glow, "flame_strange_0", 0, 1.2f, 1.2f, DimLook.lit(colour, light));
                w.pose.popPose();
            }
        }
        w.pose.popPose();
    }

    /** What its line shows at the top of its head: a gold ring for each life before, its elder's colour in its tuft, and wax run down over the brow of one that has passed its flame on. */
    static void line(DimLook.Work w, DimRenderer.State s, float taller) {
        for (int i = 0; i < Math.min(6, s.lives); i++) {
            w.pose.pushPose();
            w.move(0.05f * i * (s.flame > 0 ? 0.45f : 1) * Mth.clamp(s.p.wick, -20, 20) * 0.1f, 0.4f - 1.45f * i * taller, 0);
            float wide = 1.08f - 0.05f * i;
            w.add(w.glow, "wick_ring", 0, wide, 1, DimLook.lit(0xFFFFFF, 0.62f + 0.3f * Math.min(1, s.bright)));
            w.pose.popPose();
        }
        if (s.elder) w.add(w.glow, "wax", 0, 1, 1, DimLook.lit(0xFFFFFF, 0.5f + 0.32f * Math.min(1, s.bright)));
    }

    static int mix(int a, int b, float k) {
        int out = 0;
        for (int i = 16; i >= 0; i -= 8) out = out << 8 | (int) Mth.lerp(k, a >> i & 255, b >> i & 255);
        return out;
    }

    // ---- The shadow on the back wall ----

    /** Where the back wall of a cell is, from its middle. */
    private static final float WALL = 0.485f;

    /**
     * A shape thrown on the back wall beside it, with light round it: the body it would become (17.3). x: how far to the viewer's right of the middle of its cell, in blocks;
     * much: how plain it is, 0 to 1.
     */
    static void shadow(DimLook look, DimRenderer.State s, int as, float x, float much, PoseStack pose, SubmitNodeCollector collector) {
        if (much < 0.03f) return;
        int build = Mth.clamp(Math.round(s.stage) + 2, 0, 4), body = as & 15, rgb = s.belly;
        float grow = 0.86f + 0.1f * much, sway = 0.02f * DimPose.wave(s.of.now, 31);
        // The light it stands in.
        Shaders.light(collector.order(1), pose, (p, vc) -> {
            float[] at = {0, 0.36f, 0.6f, 0.86f};
            int[] a = {(int) (225 * much), (int) (190 * much), (int) (80 * much), 0};
            for (int i = 0; i < 24; i++) for (int k = 0; k < 3; k++) {
                float c = i * Mth.TWO_PI / 24, d = (i + 1) * Mth.TWO_PI / 24;
                float[][] q = {{c, at[k]}, {d, at[k]}, {d, at[k + 1]}, {c, at[k + 1]}};
                for (int v = 0; v < 8; v++) {
                    int j = v < 4 ? v : 7 - v;
                    float up = Mth.clamp(0.5f + Mth.sin(q[j][0]) * q[j][1], 0.01f, 0.99f);
                    vc.addVertex(p, -(x + Mth.cos(q[j][0]) * q[j][1]), up, WALL).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, a[j < 2 ? k : k + 1]);
                }
            }
        });
        DimLook.Work w = look.new Work(pose);
        w.shade = 1;
        pose.pushPose();
        pose.translate(-x, 0, WALL - 0.012f);
        pose.rotate(Axis.ZP.rotationDegrees(3 * DimPose.wave(s.of.now, 31)));
        pose.scale(-0.5f * grow * (1 + sway), -0.5f * grow, 0.012f);
        float was = s.p.gutter;
        s.p.gutter = 1;
        if (body == NONE) w.add(w.skin, "torso_" + DimLook.BUILDS[build], -1);
        else body(w, s, body, DimLook.BUILDS[build]);
        w.move(0, -DimLook.top(build), 0);
        w.add(w.skin, "head_stub", -1);
        flame(w, s, Math.max(1, as >> 4 & 3), 1, 1, 0);
        s.p.gutter = was;
        pose.popPose();
        w.skin.pieces.addAll(w.glow.pieces);
        w.skin.draw(collector, 2, pose, RenderTypes.entityCutout(DimLook.BODY), 0, 0xFF000000);
    }

    /** A light close behind a body gone black, so that its outline is all there is of it. */
    static void behind(DimRenderer.State s, float much, PoseStack pose, SubmitNodeCollector collector) {
        int rgb = mix(s.belly, 0xFFFFFF, 0.2f);
        float grow = 1 + 0.04f * DimPose.wave(s.of.now, 26);
        Shaders.light(collector.order(1), pose, (p, vc) -> {
            float[] at = {0, 0.44f, 0.62f, 0.95f};
            int[] a = {(int) (215 * much), (int) (190 * much), (int) (70 * much), 0};
            for (int i = 0; i < 24; i++) for (int k = 0; k < 3; k++) for (int v = 0; v < 8; v++) {
                int j = v < 4 ? v : 7 - v;
                float c = (i + (j == 1 || j == 2 ? 1 : 0)) * Mth.TWO_PI / 24, r = at[j < 2 ? k : k + 1] * grow;
                vc.addVertex(p, Mth.cos(c) * r, Mth.clamp(0.46f + Mth.sin(c) * r, 0.01f, 0.99f), 0.42f).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, a[j < 2 ? k : k + 1]);
            }
        });
    }

    /** The flame on the candle beside it, which isn't a Dim yet: both flames are to be seen at once. way: -1 the viewer's left, 1 the right. */
    static void caught(DimRenderer.State s, int way, float much, PoseStack pose, SubmitNodeCollector collector, DimLook look) {
        DimLook.Work w = look.new Work(pose);
        float t = s.of.now;
        pose.pushPose();
        pose.translate(-way, 0.43f, 0);
        pose.scale(-0.5f, -0.5f, 0.5f);
        w.add(w.glow, "flame_warm_0", 8 * DimPose.wave(t, 9), 0.75f * much, much * (0.95f + 0.2f * DimPose.wave(t, 7)), DimLook.lit(s.tuft, 1.3f));
        pose.popPose();
        int full = LightCoordsUtil.pack(15, 15), rgb = s.tuft;
        w.glow.draw(collector, 0, pose, RenderTypes.entityCutout(DimLook.BODY), full);
        w.glow.draw(collector, 4, pose, RenderTypes.eyes(DimLook.BODY), full);
        Shaders.light(collector.order(3), pose, (p, vc) -> {
            float r = 0.42f * much;
            for (int i = 0; i < 20; i++) for (int v = 0; v < 8; v++) {
                int j = v < 4 ? v : 7 - v;
                float c = (i + (j == 1 || j == 2 ? 1 : 0)) * Mth.TWO_PI / 20, d = j < 2 ? 0 : r;
                vc.addVertex(p, -way + Mth.cos(c) * d, 0.5f + Mth.sin(c) * d, 0.1f).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, j < 2 ? (int) (150 * much) : 0);
            }
        });
    }

    /** The Lighthouse's flare: one beam that goes along the row and back past whoever is watching. {@code f}: how far through the flare, 0 to 1. */
    static void beam(DimRenderer.State s, float f, float high, PoseStack pose, SubmitNodeCollector collector) {
        float a = f * Mth.TWO_PI * 1.25f, along = -Mth.cos(a) * 3.4f, near = Math.max(0, Mth.sin(a)), much = DimPose.during(f, 0, 1, 0.12f) * (0.35f + 0.65f * DimPage.flash());
        int rgb = mix(s.belly, 0xFFFFFF, 0.25f), one = (int) (200 * much);
        Shaders.light(collector.order(5), pose, (p, vc) -> {
            float z = -0.56f, end = 0.12f + 0.3f * Math.abs(along) / 3.4f;
            float[][] q = {{0, -0.07f, one}, {0, 0.07f, one}, {along, end, 0}, {along, -end, 0}};
            for (int v = 0; v < 8; v++) {
                float[] c = q[v < 4 ? v : 7 - v];
                vc.addVertex(p, -c[0], high + c[1], z).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, (int) c[2]);
            }
            // Full in the face as it comes round.
            float r = 0.12f + 0.5f * near;
            for (int i = 0; i < 16; i++) for (int v = 0; v < 8; v++) {
                int j = v < 4 ? v : 7 - v;
                float c = (i + (j == 1 || j == 2 ? 1 : 0)) * Mth.TWO_PI / 16, d = j < 2 ? 0 : r;
                vc.addVertex(p, Mth.cos(c) * d, high + Mth.sin(c) * d, z - 0.01f).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, j < 2 ? (int) (230 * much * (0.3f + 0.7f * near)) : 0);
            }
        });
    }

    // ---- The callers (section 17.2) ----

    private static final String[] CALLERS = {"c_hopper", "c_bright", "c_shy", "c_sponge", "c_pair", "c_unlit"};
    /** What each one's fur is tinted with: nobody from outside is quite the violet of a household. */
    private static final int[] FUR = {0xC4E08A, 0xFFE2A0, 0x9CB8E8, 0xFFE070, 0xF0A8E0, 0x584C5C};
    /** How far each reaches over the top of its head, and how wide its head is. */
    static final float[] REACH = {8, 7, 7, 3, 10, 9}, WIDE = {17, 24, 24, 25, 18, 20};

    static String caller(DimRenderer.State s) {
        return CALLERS[s.caller] + (s.caller == Dim.PAIR ? s.of.id % 2 == 0 ? "_a" : "_b" : "");
    }

    static int fur(int caller) {
        return 0xFF000000 | FUR[caller];
    }

    /** What one of them has on its body. The pose is on its floor. */
    static void outside(DimLook.Work w, DimRenderer.State s, float wide, float deep, float torso) {
        DimPose p = s.p;
        if (s.caller == Dim.HOPPER) for (int side = -1; side <= 1; side += 2) {
            // Its knees go up past its shoulders as it gathers, and straight out behind it as it goes.
            w.pose.pushPose();
            w.move(side * (wide / 2 + 0.5f), 0, -1);
            w.pose.scale(side, 1, 1);
            w.add(w.skin, "hind", 8 - 10 * (p.high - 1) * 3 + 2 * DimPose.wave(s.of.now, 23), 1, Mth.clamp(1.25f - 1.1f * (p.high - 0.8f) + 0.4f * p.up, 0.7f, 1.3f), 0xFFFFF0C0);
            w.pose.popPose();
        }
        if (s.caller == Dim.SPONGE) for (int i = 0; i < 4; i++) {
            float c = (s.of.now / 38 + i * 0.37f) % 1, x = new float[] {-11, 9, -3, 13}[i];
            w.pose.pushPose();
            w.move(x, -(torso + 6) * (1 - c * c), -deep / 2 - 1);
            w.add(w.glow, "drop", 0, 1, 1, DimLook.lit(0xFFFFFF, 0.9f));
            w.pose.popPose();
        }
        w.pose.pushPose();
        w.move(0, 2.4f - torso, 0);
        w.pose.scale((Math.min(wide, 24) + 1) / 18, 1, (deep + 1.6f) / 18);
        w.add(w.glow, "scarf", DimLook.lit(s.tuft, 0.95f));
        w.pose.popPose();
        // Its end flies out behind as it runs.
        w.pose.pushPose();
        int behind = s.of.way > 0 ? -1 : 1;
        w.move(behind * (Math.min(wide, 24) / 2 - 1), 1.5f - torso, -deep / 2 - 0.6f);
        w.pose.scale(-behind, 1, 1);
        float fly = p.flies;
        w.add(w.glow, "scarf_tail", Mth.lerp(fly, -68, 12) + (4 + 9 * fly) * DimPose.wave(s.of.now, Mth.lerp(fly, 37, 8)), 1, 1, DimLook.lit(s.tuft, 0.82f));
        w.pose.popPose();
    }

    /** What the Shy One hides under. The pose is at the top of its head. */
    static void pot(DimLook.Work w, DimRenderer.State s) {
        if (s.caller != Dim.SHY_ONE) return;
        w.pose.pushPose();
        w.move(0, 3.4f * s.p.shy - 0.6f, 0);
        w.add(w.glow, "pot", 0.2f * s.p.wick, 1, 1, DimLook.lit(0xFFFFFF, 0.72f));
        w.pose.popPose();
    }

    static int light(int packed, int least) {
        return LightCoordsUtil.pack(Math.max(least, LightCoordsUtil.block(packed)), 0);
    }
}
