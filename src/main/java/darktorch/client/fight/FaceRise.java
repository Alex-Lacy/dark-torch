package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import darktorch.client.abyss.AbyssSky;
import darktorch.fight.Countenance;
import darktorch.fight.FaceOfTheDeep;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The Face of the Deep as it first comes: a head as big as a hill, out of the Deep brow first with the dark running off it, turned to whoever it
 * has come for. Its eyes open, it looks at them, and it lies back until it's the ground. No light falls on it, so it's drawn as bright as it's to be.
 */
final class FaceRise {
    private FaceRise() {}

    private static final int ACROSS = Countenance.ACROSS + 1, DOWN = Countenance.DOWN, HALF = ACROSS / 2, TALL = DOWN / 2;
    private static final float[] HIGH = new float[ACROSS * DOWN], SHOWN = new float[ACROSS * DOWN], BRIGHT = new float[ACROSS * DOWN];
    private static final boolean[] BALL = new boolean[ACROSS * DOWN], IN = new boolean[ACROSS * DOWN];
    /** How far back its head goes from the edge of its face. */
    private static final float BACK = -7;

    private static float bump(float x, float z, float wide, float high) {
        return (float) Math.exp(-Mth.square(x / wide) - Mth.square(z / high));
    }

    /** How far it stands out as a head, before the sculpted skin on it. */
    private static float head(float x, float z) {
        float r = Mth.square(x / 36.5f) + Mth.square(z / 48.5f), side = Math.abs(x);
        float nose = Mth.clamp((z + 17) / 19, 0, 1) * Mth.clamp((7 - z) / 3, 0, 1);
        return 19 * Mth.sqrt(Math.max(0, 1 - r)) - 6
                + 6.8f * nose * (float) Math.exp(-Mth.square(x / (2.8f + 2.4f * nose)))
                + 3.2f * bump(side - 15, z + 23, 11, 3.6f)
                - 5 * bump(side - 15.5f, z + 14, 9.5f, 6)
                + 2.6f * bump(side - 23, z - 3, 8, 8)
                + 2.4f * bump(x, z - FaceOfTheDeep.MOUTH_Z, 13, 4.5f)
                + 3.4f * bump(x, z - 33, 9, 6);
    }

    private static float ease(float t, float from, float to) {
        return (float) Mth.smoothstep(Mth.clamp((t - from) / (to - from), 0, 1));
    }

    static void draw(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || s.at == null || s.age >= FaceOfTheDeep.RISE + 2) return;
        float t = s.age, lies = ease(t, FaceOfTheDeep.LIES, FaceOfTheDeep.RISE - 6), up = 1 - lies;
        float tilt = (56 + 26 * ease(t, 10, FaceOfTheDeep.STANDS)) * up, lean = tilt * Mth.DEG_TO_RAD, turned = -s.yaw * up;
        // Its chin rests on the Deep once it's out.
        float over = (44 * Mth.sin(lean) - 3 * up) - 104 * (1 - ease(t, -10, FaceOfTheDeep.STANDS)) * up;
        // It breathes, once.
        over += 1.2f * Mth.sin(ease(t, FaceOfTheDeep.STANDS, FaceOfTheDeep.LIES) * Mth.PI) * up;
        float opens = ease(t, FaceOfTheDeep.LOOKS, FaceOfTheDeep.LOOKS + 14) * (1 - ease(t, FaceOfTheDeep.LIES + 25, FaceOfTheDeep.LIES + 45));
        // A blink while it looks.
        float blinks = (t - FaceOfTheDeep.LOOKS - 48) / 5;
        if (Math.abs(blinks) < 1) opens *= Math.abs(blinks);
        Vec3 eye = mc.gameRenderer.mainCamera().position().subtract(s.at);
        float shows = Mth.lerp(lies, 2.7f, FaceSkin.shows(eye.y));
        // Where whoever's at this screen is, from in front of it: that's where it looks.
        double a = Math.toRadians(s.yaw), ahead = -Math.sin(a) * eye.x + Math.cos(a) * eye.z, aside = Math.cos(a) * eye.x + Math.sin(a) * eye.z;
        float looksX = Math.round(Math.clamp(aside / Math.max(20, ahead) * 5, -3, 3)), looksZ = Math.round(Math.clamp((30 - eye.y) / 30, -1, 1));

        for (int z = -TALL; z < TALL; z++) for (int x = -HALF; x <= HALF; x++) {
            int c = cell(x, z);
            IN[c] = Countenance.pale(x, z, 0, 1) >= 0;
            BALL[c] = false;
            if (!IN[c]) continue;
            // On a head that's round its mouth would turn up at the ends, so they're drawn down.
            int from = z - Math.round(4.5f * up * Mth.square(Math.min(1, Math.abs(x) / 14f)) * (float) Math.exp(-Mth.square((z - FaceOfTheDeep.MOUTH_Z - 2) / 8f)));
            float pale = Math.max(0.2f, Countenance.pale(x, from, 0, 1)), high = head(x, z) + 1.25f * Math.max(-1, Countenance.lifted(x, from)), b = 0.2f + 0.8f * pale;
            if (Math.abs(x) <= 12 && from == FaceOfTheDeep.MOUTH_Z) {
                high -= 3;
                b = 0.05f;
            }
            int side = x < 0 ? -1 : 1, ex = x - side * FaceOfTheDeep.EYES, ez = z - FaceOfTheDeep.EYE_Z;
            float across = 1 - Mth.square(ex / 6.6f), rim = across <= 0 ? -1 : 3.9f * Mth.sqrt(across);
            if (Math.abs(ez) <= rim) {
                // Shut, its lids are one swelling with a line across it.
                high += 3 * Mth.sqrt(Math.max(0, across - Mth.square(ez / 3.6f)));
                if (Math.abs(ez) < rim * opens) {
                    float d = Mth.square(ex - looksX) + Mth.square(ez - looksZ);
                    BALL[c] = true;
                    high -= 1;
                    b = d < 2.6f ? 0.01f : d < 6.5f ? 0.3f : 1.3f;
                } else b = ez == 0 ? 0.12f : 0.62f;
            } else if (across > 0 && Math.abs(ez) <= rim + 1.2f) b *= 0.45f;
            HIGH[c] = high * up;
            BRIGHT[c] = b;
        }
        TextureAtlasSprite skin = Rig.sprite("darktorch:abyss/deep_skin"), ball = Rig.sprite("darktorch:abyss/deep_eye");
        float sin = Mth.sin(lean), cos = Mth.cos(lean), base = over;
        pose.pushPose();
        pose.rotate(Axis.YP.rotationDegrees(turned));
        rings(pose, collector, t, up, cos);
        pose.translate(0, over + 0.02f, 0);
        pose.rotate(Axis.XP.rotation(lean));
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (at, to) -> {
            for (int z = -TALL; z < TALL; z++) for (int x = -HALF; x <= HALF; x++) {
                int c = cell(x, z);
                SHOWN[c] = 0;
                if (!IN[c]) continue;
                float h = HIGH[c], above = base + h * cos - z * sin;
                if (above < -3 && up > 0.05f) continue;
                // The dark runs off it in threads, for longer the lower down it is.
                float own = Mth.sin(x * 12.99f) * 43.7f, thread = own - Mth.floor(own), dry = up < 0.05f ? 1 : Mth.clamp((above - 1 - 13 * thread) / 9 + ease(t, 40 + 60 * thread, 150 + 30 * thread) * 2, 0.06f, 1);
                // Lit from over its brow and a little to one side, whichever way each part of it faces.
                float dx = high(x + 1, z, h) - high(x - 1, z, h), dz = high(x, z + 1, h) - high(x, z - 1, h);
                float light = Mth.clamp(0.74f + 0.17f * dz + 0.07f * dx, 0.22f, 1.25f), b = shows * dry * BRIGHT[c] * Mth.lerp(up, 1, BALL[c] ? 1 : light * light * 1.35f);
                if (b < 0.008f) b = 0.008f;
                SHOWN[c] = Math.min(1, b) * up;
                float x0 = x - 0.5f, x1 = x + 0.5f, z0 = z - 0.5f, z1 = z + 0.5f;
                FaceSkin.quad(at, to, BALL[c] ? ball : skin, b, (x * 31 + z * 17) & 3, x0, h, z1, x1, h, z1, x1, h, z0, x0, h, z0);
                if (up < 0.02f) continue;
                float lip = b * 0.72f, s1 = side(x, z + 1), n = side(x, z - 1), e = side(x + 1, z), w = side(x - 1, z);
                if (s1 < h) FaceSkin.quad(at, to, skin, lip * 0.7f, 0, x0, s1, z1, x1, s1, z1, x1, h, z1, x0, h, z1);
                if (n < h) FaceSkin.quad(at, to, skin, Math.min(1, b * 1.05f), 0, x1, n, z0, x0, n, z0, x0, h, z0, x1, h, z0);
                if (e < h) FaceSkin.quad(at, to, skin, lip * 0.85f, 0, x1, e, z1, x1, e, z0, x1, h, z0, x1, h, z1);
                if (w < h) FaceSkin.quad(at, to, skin, lip, 0, x0, w, z0, x0, w, z1, x0, h, z1, x0, h, z0);
                // The back of it, for whoever's behind.
                float back = BACK * up;
                FaceSkin.quad(at, to, skin, 0.05f, 0, x0, back, z0, x1, back, z0, x1, back, z1, x0, back, z1);
            }
        });
        // The haze greys whatever's as far off as this, so what's pale in it has a little light of its own on top, and the whites of its eyes have most.
        collector.order(1).submitCustomGeometry(pose, AbyssSky.GLOW, (at, to) -> {
            for (int z = -TALL; z < TALL; z++) for (int x = -HALF; x <= HALF; x++) {
                int c = cell(x, z);
                if (SHOWN[c] < 0.1f) continue;
                float b = Mth.square(SHOWN[c]) * (BALL[c] ? 0.75f : 0.3f), y = HIGH[c] + 0.012f;
                AbyssSky.vertex(at, to, x - 0.5, y, z + 0.47, 225, 228, 235, b);
                AbyssSky.vertex(at, to, x + 0.5, y, z + 0.47, 225, 228, 235, b);
                AbyssSky.vertex(at, to, x + 0.5, y, z - 0.47, 225, 228, 235, b);
                AbyssSky.vertex(at, to, x - 0.5, y, z - 0.47, 225, 228, 235, b);
            }
        });
        pose.popPose();
    }

    private static int cell(int x, int z) {
        return (z + TALL) * ACROSS + x + HALF;
    }

    private static float high(int x, int z, float none) {
        return x < -HALF || x > HALF || z < -TALL || z >= TALL || !IN[cell(x, z)] ? none - 1.5f : HIGH[cell(x, z)];
    }

    private static float side(int x, int z) {
        return x < -HALF || x > HALF || z < -TALL || z >= TALL || !IN[cell(x, z)] ? BACK : HIGH[cell(x, z)];
    }

    /** Pale rings going out over the Deep from where it has come through. */
    private static void rings(PoseStack pose, SubmitNodeCollector collector, float t, float up, float cos) {
        TextureAtlasSprite skin = Rig.sprite("darktorch:abyss/deep_skin");
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (at, to) -> {
            for (int n = 0; n < 9; n++) {
                float age = t - n * 16;
                if (age < 0 || age > 95) continue;
                float wide = 6 + age * 0.75f, b = 0.5f * (1 - age / 95) * Mth.clamp(age / 8, 0, 1) * up, thick = 0.5f + age * 0.012f, high = 0.05f + n * 0.004f;
                if (b < 0.02f) continue;
                for (int k = 0; k < 72; k++) {
                    float own = Mth.sin(k * 7.3f + n * 3.1f) * 43.7f;
                    if (own - Mth.floor(own) < 0.12f) continue;
                    float a = k * Mth.TWO_PI / 72, a1 = (k + 1) * Mth.TWO_PI / 72, in = wide - thick, z = 18 * cos;
                    FaceSkin.quad(at, to, skin, b, 0, in * Mth.cos(a), high, z + in * 0.8f * Mth.sin(a), in * Mth.cos(a1), high, z + in * 0.8f * Mth.sin(a1), wide * Mth.cos(a1), high, z + wide * 0.8f * Mth.sin(a1), wide * Mth.cos(a), high, z + wide * 0.8f * Mth.sin(a));
                }
            }
        });
    }
}
