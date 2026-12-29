package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import darktorch.abyss.StarLife;
import darktorch.abyss.StarLife.Stage;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.SectionPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.joml.Vector3f;

/**
 * How a star of Chokmah looks as it dies and is born again ({@link StarLife}), and what each player's own game does about it: draws the land again
 * when the star's light on it changes, pulls the player in, and makes the noise. A star at rest is drawn by {@link AbyssSky}. First-draft art by
 * Opus: needs Astra review.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class StarSky {
    private StarSky() {}

    /** What's further than this is drawn at this distance, and as much smaller. */
    private static final double REACH = 380;

    /** Where a star is from the camera, drawn to scale. */
    private record Place(PoseStack.Pose pose, VertexConsumer out, double x, double y, double z, double k, double d, float veil) {
        static Place of(PoseStack.Pose pose, VertexConsumer out, double x, double y, double z, float veil) {
            double d = Math.sqrt(x * x + y * y + z * z), k = d > REACH ? REACH / d : 1;
            return new Place(pose, out, x * k, y * k, z * k, k, d, veil * AbyssSky.fade(d));
        }

        void at(double px, double py, double pz, int c, double a) {
            AbyssSky.vertex(pose, out, x + px * k, y + py * k, z + pz * k, c >> 16 & 255, c >> 8 & 255, c & 255, (float) (a * veil));
        }

        void halo(double px, double py, double pz, double r, int c, double a) {
            AbyssSky.halo(pose, out, x + px * k, y + py * k, z + pz * k, r * k, c >> 16 & 255, c >> 8 & 255, c & 255, (float) (a * veil));
        }

        /** A glow round its middle that's a true circle, for one so large that a halo's corners would show. */
        void round(double r, int c, double a) {
            double[] v = {x / (d * k), y / (d * k), z / (d * k)}, u = AbyssSky.side(v);
            AbyssSky.disc(pose, out, x, y, z, u, AbyssSky.cross(v, u), 0, r * k, 0, 0, c >> 16 & 255, c >> 8 & 255, c & 255, (float) (a * veil), 0);
        }

        /** A line of light from one place to another, turned to face you, with its own width and strength at each end. */
        void streak(double[] a, double[] b, double wa, double wb, int c, double aa, double ab) {
            double[] way = {b[0] - a[0], b[1] - a[1], b[2] - a[2]}, side = AbyssSky.cross(way, new double[] {x / k + a[0], y / k + a[1], z / k + a[2]});
            double l = Math.sqrt(side[0] * side[0] + side[1] * side[1] + side[2] * side[2]);
            if (l < 1e-6) return;
            for (int n = 0; n < 3; n++) side[n] /= l;
            at(a[0] - side[0] * wa, a[1] - side[1] * wa, a[2] - side[2] * wa, c, aa);
            at(a[0] + side[0] * wa, a[1] + side[1] * wa, a[2] + side[2] * wa, c, aa);
            at(b[0] + side[0] * wb, b[1] + side[1] * wb, b[2] + side[2] * wb, c, ab);
            at(b[0] - side[0] * wb, b[1] - side[1] * wb, b[2] - side[2] * wb, c, ab);
        }

        /** A streak that's brightest down its middle and has no edge. */
        void beam(double[] a, double[] b, double wa, double wb, int c, double aa, double ab) {
            double[] way = {b[0] - a[0], b[1] - a[1], b[2] - a[2]}, side = AbyssSky.cross(way, new double[] {x / k + a[0], y / k + a[1], z / k + a[2]});
            double l = Math.sqrt(side[0] * side[0] + side[1] * side[1] + side[2] * side[2]);
            if (l < 1e-6) return;
            for (int to = -1; to <= 1; to += 2) {
                double p = wa * to / l, q = wb * to / l;
                at(a[0], a[1], a[2], c, aa);
                at(a[0] + side[0] * p, a[1] + side[1] * p, a[2] + side[2] * p, c, 0);
                at(b[0] + side[0] * q, b[1] + side[1] * q, b[2] + side[2] * q, c, 0);
                at(b[0], b[1], b[2], c, ab);
            }
        }

        /** A corona round a body of a size, which shows past its edge however near you are. */
        void corona(double r, double from, double to, double time, long hash, int c, double a, double rays) {
            if (d <= r * 1.04) return;
            double n = Math.min(4, 1 / Math.sqrt(1 - r * r / (d * d)));
            double[] v = {x / (d * k), y / (d * k), z / (d * k)}, u = AbyssSky.side(v), w = AbyssSky.cross(v, u);
            AbyssSky.disc(pose, out, x, y, z, u, w, r * from * n * k, r * to * n * k, time, hash, c >> 16 & 255, c >> 8 & 255, c & 255, (float) (a * veil), rays);
        }
    }

    // ---- Small sums ----

    private static double unit(long h, int n) {
        long x = h * 0x9E3779B97F4A7C15L + n * 0xBF58476D1CE4E5B9L;
        x = (x ^ x >>> 30) * 0x94D049BB133111EBL;
        return ((x ^ x >>> 31) >>> 11) * 0x1.0p-53;
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double part(double v, double from, double to) {
        return Math.clamp((v - from) / (to - from), 0, 1);
    }

    private static int mix(int a, int b, double t) {
        t = Math.clamp(t, 0, 1);
        return (int) lerp(a >> 16 & 255, b >> 16 & 255, t) << 16 | (int) lerp(a >> 8 & 255, b >> 8 & 255, t) << 8 | (int) lerp(a & 255, b & 255, t);
    }

    /** Black, red, orange, yellow, white. */
    private static int fire(double heat) {
        heat = Math.clamp(heat, 0, 1);
        return heat < 0.25 ? mix(0x1A0402, 0x9E1808, heat * 4) : heat < 0.5 ? mix(0x9E1808, 0xF05A18, heat * 4 - 1) : heat < 0.75 ? mix(0xF05A18, 0xFFC45A, heat * 4 - 2) : mix(0xFFC45A, 0xFFFCF0, heat * 4 - 3);
    }

    /** A point on a ball, by turns down from the top and round. */
    private static double[] on(double down, double round, double r) {
        return new double[] {r * Math.sin(down) * Math.cos(round), r * Math.cos(down), r * Math.sin(down) * Math.sin(round)};
    }

    /** Two directions square to an axis chosen by a star, and the axis. */
    private static double[][] axes(long hash) {
        double[] n = on(0.25 + unit(hash, 1) * 0.5, unit(hash, 2) * Math.PI * 2, 1), u = AbyssSky.side(n);
        return new double[][] {u, AbyssSky.cross(n, u), n};
    }

    private static double[] on(double[][] axes, double p, double q, double up) {
        double[] at = new double[3];
        for (int n = 0; n < 3; n++) at[n] = axes[0][n] * p + axes[1][n] * q + axes[2][n] * up;
        return at;
    }

    // ---- What's solid of it ----

    /** Draws its body. False if it's a star at rest, which isn't drawn here. */
    static boolean body(PoseStack.Pose pose, VertexConsumer out, AbyssMap map, AbyssMap.Star s, double x, double y, double z, double time, float veil) {
        StarLife.Now n = StarLife.now(map, s, time);
        if (n.is(Stage.STAR)) return false;
        Place p = Place.of(pose, out, x, y, z, veil);
        if (p.veil <= 0) return true;
        double r = StarLife.radius(s, n);
        switch (n.stage()) {
            case SWELLING -> giant(p, s, r, n.part(), time);
            case GIANT -> giant(p, s, r * beat(n, time), 1, time);
            case COLLAPSE -> {
                if (n.in() < StarLife.FALLS) plates(p, s, n.in(), time);
                double core = n.in() < StarLife.FALLS ? lerp(1, 3, n.in() / StarLife.FALLS) : r;
                ball(p, core, 14, 24, time * 0.05, (i, j) -> 0.9 + 0.1 * Math.sin(i * 1.7 + j * 2.3 + time * 0.6), 0xFFFFFF);
            }
            case NEUTRON -> ball(p, r, 12, 20, time * 0.004, (i, j) -> 1, mix(0xDCEBFF, 0xFFB452, StarLife.failing(n)));
            case INERT, DUST -> {
                cinder(p, s, r, n, time);
                grains(p, s, r, n, time);
            }
            default -> {}
        }
        return true;
    }

    /** A giant swells and shrinks a little, and more as its end comes. */
    private static double beat(StarLife.Now n, double time) {
        return n.is(Stage.GIANT) ? 1 + 0.012 * Math.sin(time * 0.11) * (1 + 2 * part(n.part(), 0.8, 1)) : 1;
    }

    /** A plain ball a little inside its body, which hides what's behind it when a pack is on. */
    static void under(PoseStack.Pose pose, VertexConsumer out, AbyssMap map, AbyssMap.Star s, double x, double y, double z, double time, float veil) {
        StarLife.Now n = StarLife.now(map, s, time);
        if (n.is(Stage.COLLAPSE)) return;
        boolean cinder = n.is(Stage.INERT) || n.is(Stage.DUST);
        Place p = Place.of(pose, out, x, y, z, veil);
        double r = StarLife.radius(s, n) * 0.97 * beat(n, time);
        if (p.veil < 0.99 || p.d < r + 1 || r / p.d < 0.004) return;
        ball(p, r, 24, 48, 0, (i, j) -> 1, cinder ? mix(0x1A0805, 0xFFB040, warmth(gathered(n))) : n.is(Stage.NEUTRON) ? mix(0xDCEBFF, 0xFFB452, StarLife.failing(n)) : n.is(Stage.STAR) ? 0xFFB040 : 0xD04A18);
    }

    private interface Heat {
        double of(int band, int round);
    }

    /** A ball of square cells, each as hot as it's said to be, or all of one colour. */
    private static void ball(Place p, double r, int bands, int around, double spin, Heat heat, int only) {
        for (int i = 0; i < bands; i++) for (int j = 0; j < around; j++) {
            if (AbyssSky.behind(p.x, p.y, p.z, r * p.k, Math.PI * (i + 0.5) / bands, Math.PI * 2 * (j + 0.5) / around + spin, 0.2)) continue;
            double h = heat.of(i, j), d0 = Math.PI * i / bands, d1 = Math.PI * (i + 1) / bands, t0 = Math.PI * 2 * j / around + spin, t1 = Math.PI * 2 * (j + 1) / around + spin;
            int c = only != 0 ? mix(0, only, h) : fire(h);
            for (double[] q : new double[][] {on(d0, t0, r), on(d0, t1, r), on(d1, t1, r), on(d1, t0, r)}) p.at(q[0], q[1], q[2], c, 1);
        }
    }

    /** The colour of one cell of a dying star's skin, which boils and is darker at its edge. */
    private static int skin(Place p, AbyssMap.Star s, int i, int j, int bands, int around, double down, double round, double spin, double r, double red, double time) {
        double[] q = on(down, round, 1);
        // The cells keep their size on its face as it grows, so there come to be more and more of them.
        double f = lerp(2.4, 5.5, red), wide = Math.sin(q[0] * f + time * 0.006) + Math.sin(q[1] * f * 1.3 - time * 0.005 + s.hash() % 7) + Math.sin(q[2] * f * 1.1 + time * 0.007) + Math.sin((q[0] + q[1] - q[2]) * f * 1.9 - time * 0.009);
        double fine = Math.sin(i * 1.7 + j * 0.9 + time * 0.031) + Math.sin(i * -0.8 + j * 2.3 - time * 0.047);
        double heat = 0.5 + 0.13 * wide + 0.09 * fine;
        heat = Math.floor(Math.clamp(heat, 0, 1) * 7) / 7;
        // A star at rest has cells that churn each by itself, and hasn't begun to boil.
        double rest = 0.5 + 0.25 * Math.sin(i * 1.7 + j * 0.9 + time * 0.031 + s.hash() % 7) + 0.25 * Math.sin(i * -0.8 + j * 2.3 - time * 0.047);
        heat = lerp(Math.floor(Math.clamp(rest, 0, 1) * 5) / 5, heat, part(red, 0, 0.15));
        double mid = round + spin;
        // How squarely this cell faces you.
        q = on(down, mid, 1);
        double cx = -(p.x + q[0] * r * p.k), cy = -(p.y + q[1] * r * p.k), cz = -(p.z + q[2] * r * p.k), cl = Math.sqrt(cx * cx + cy * cy + cz * cz) + 1e-6;
        double faces = Math.abs(q[0] * cx + q[1] * cy + q[2] * cz) / cl;
        int young = (255 << 16) | (int) (120 + 128 * heat) << 8 | (int) (24 + 176 * heat * heat);
        int c = mix(young, fire(0.2 + 0.42 * heat), red);
        return mix(0x3A0603, c, lerp(1, 0.35 + 0.65 * Math.sqrt(faces), red));
    }

    /** From a small bright sun to a huge dull red one, that boils in great slow cells and is darker at its edge. */
    private static void giant(Place p, AbyssMap.Star s, double r, double old, double time) {
        double seen = r / Math.max(p.d, r);
        int bands = (int) lerp(18, 54, part(seen * old, 0.02, 0.45)) / 3 * 3, around = bands == 18 ? 32 : bands * 2;
        double red = part(old, 0, 0.6), spin = time * lerp(0.004, 0.0006, red);
        for (int i = 0; i < bands; i++) for (int j = 0; j < around; j++) {
            double down = Math.PI * (i + 0.5) / bands, round = Math.PI * 2 * (j + 0.5) / around;
            if (AbyssSky.behind(p.x, p.y, p.z, r * p.k, down, round + spin, 0.12)) continue;
            int c = skin(p, s, i, j, bands, around, down, round, spin, r, red, time);
            double a = Math.PI * 2 * j / around + spin, b = Math.PI * 2 * (j + 1) / around + spin;
            double d0 = Math.PI * i / bands, d1 = Math.PI * (i + 1) / bands;
            for (double[] v : new double[][] {on(d0, a, r), on(d0, b, r), on(d1, b, r), on(d1, a, r)}) p.at(v[0], v[1], v[2], c, 1);
        }
    }

    /** What's left of a neutron star: it cools until only its cracks glow, and is warmed again by the dust that falls on it, until it has a new star's skin. */
    private static void cinder(Place p, AbyssMap.Star s, double r, StarLife.Now n, double time) {
        double g = gathered(n), lit = caught(n), cool = part(g, 0, 0.16), warm = warmth(g), spin = time * 0.004;
        int bands = 18, around = 32;
        for (int i = 0; i < bands; i++) for (int j = 0; j < around; j++) {
            double down = Math.PI * (i + 0.5) / bands, round = Math.PI * 2 * (j + 0.5) / around;
            if (AbyssSky.behind(p.x, p.y, p.z, r * p.k, down, round + spin, 0.12)) continue;
            // The cracks are the last to go cold and the first to glow again.
            double crack = unit(s.hash() + i / 2 * 31L + j / 2, 3), own = crack > 0.72 ? 1 : 0.35 * crack;
            double heat = Math.max(lerp(0.7, 0.05 + 0.32 * own * (1 - part(g, 0.1, 0.6)), Math.min(1, cool * (1.6 - own))), warm * (0.6 + 0.3 * own));
            int c = mix(fire(heat), skin(p, s, i, j, bands, around, down, round, spin, r, 0, time), part(lit, 0, 0.35));
            double a = Math.PI * 2 * j / around + spin, b = Math.PI * 2 * (j + 1) / around + spin, d0 = Math.PI * i / bands, d1 = Math.PI * (i + 1) / bands;
            for (double[] v : new double[][] {on(d0, a, r), on(d0, b, r), on(d1, b, r), on(d1, a, r)}) p.at(v[0], v[1], v[2], c, 1);
        }
    }

    /** How often a grain sets out for the cinder, how long it takes to get there, and how many times the cinder's own size away it begins. */
    private static final double SETS_OUT = 80, WINDS = 400, OFF = 12;

    /** Square grains that wind in on the cinder one after another, from when it begins to cool until it catches: something's always still happening there. */
    private static void grains(Place p, AbyssMap.Star s, double r, StarLife.Now n, double time) {
        double lit = caught(n), left = 1 - part(lit, 0, 0.3), since = n.in() + (n.is(Stage.DUST) ? Stage.INERT.length : 0);
        if (left <= 0) return;
        double[][] axes = axes(s.hash());
        // As big as a piece of the cinder's own skin, and never too small to see as a square.
        double size = Math.max(r * 0.5, p.d * 0.017) * left;
        // Darker to begin with once there's bright dust behind them.
        int cold = mix(0xBC6047, 0x5E2014, part(gathered(n), 0.3, 0.6));
        for (long k = (long) Math.floor(time / SETS_OUT); k * SETS_OUT > time - WINDS; k--) {
            double gone = time - k * SETS_OUT, t = gone / WINDS;
            if (gone > since) break;
            long h = s.hash() + 9000 + k * 131;
            double far = lerp(r, r * OFF, Math.pow(1 - t, 1.3)) * (1 + 2.5 * lit), round = unit(h, 1) * Math.PI * 2 + Math.PI * 2 * (0.5 * t + 1.6 * t * t * t);
            double[] at = on(axes, Math.cos(round) * far, Math.sin(round) * far, (unit(h, 2) - 0.5) * 0.35 * far);
            // Square to the disc, and tumbling slowly.
            double turn = time * 0.03 + unit(h, 3) * 6;
            double[][] own = {on(axes, Math.cos(turn), Math.sin(turn), 0), on(axes, -Math.sin(turn), Math.cos(turn), 0), axes[2]};
            cube(p, at, own, size * 0.5 * part(t, 0, 0.08), mix(cold, 0xFFBC68, t), 1);
        }
    }

    /** A cube, by its middle, its own three directions and half its width, with the sides that are turned from you left out. */
    private static void cube(Place p, double[] at, double[][] own, double half, int c, double a) {
        double[] eye = {p.x / p.k, p.y / p.k, p.z / p.k};
        for (int n = 0; n < 3; n++) for (int side = -1; side <= 1; side += 2) {
            double[] out = own[n], u = own[(n + 1) % 3], w = own[(n + 2) % 3], mid = new double[3];
            double faces = 0;
            for (int j = 0; j < 3; j++) faces += ((mid[j] = at[j] + out[j] * half * side) + eye[j]) * out[j] * side;
            if (faces >= 0) continue;
            int shade = mix(0, c, n == 0 ? 0.8 : n == 1 ? 0.68 : 1);
            for (int[] q : new int[][] {{-1, -1}, {-1, 1}, {1, 1}, {1, -1}}) p.at(mid[0] + (u[0] * q[0] + w[0] * q[1]) * half, mid[1] + (u[1] * q[0] + w[1] * q[1]) * half, mid[2] + (u[2] * q[0] + w[2] * q[1]) * half, shade, a);
        }
    }

    /** How far what's left has come together, from the end of the neutron star, 0, to when it catches fire, 1. */
    private static double gathered(StarLife.Now n) {
        double whole = Stage.INERT.length + Stage.DUST.length * 0.9;
        return Math.min(1, (n.is(Stage.DUST) ? Stage.INERT.length + n.in() : n.in()) / whole);
    }

    /** How far the dust that falls on it has warmed the cinder. */
    private static double warmth(double g) {
        return Math.pow(part(g, 0.35, 1), 1.2);
    }

    /** How long ago it caught, 0 to 1 by when it's a star. */
    private static double caught(StarLife.Now n) {
        return n.is(Stage.DUST) ? part(n.part(), 0.9, 1) : 0;
    }

    /** Its skin, just as it was, breaks into plates, and they go in, one here and one there and then all of them, getting hotter as they fall. */
    private static void plates(Place p, AbyssMap.Star s, double in, double time) {
        int bands = (int) lerp(18, 54, part(StarLife.GIANT / Math.max(p.d, StarLife.GIANT), 0.02, 0.45)) / 3 * 3, around = bands == 18 ? 32 : bands * 2;
        double spin = time * 0.0006;
        // The far side first, for packs, which let it show through the near one.
        for (int side = 0; side < 2; side++) for (int i = 0; i < bands; i++) for (int j = 0; j < around; j++) {
            // Pieces of three cells by three go together, whole, and leave a crack of light round them. Each row is laid across the joints of the last.
            int pi = i / 3, over = pi * 2 % 3, pj = (j + over) / 3 % (around / 3);
            double wait = 40 * unit(s.hash() + pi * 97L + pj, 5), t = part(in, wait, Math.min(StarLife.FALLS, wait + 46)), gone = Math.pow(t, 2.2);
            if (t >= 1) continue;
            double r = lerp(StarLife.GIANT, 2.6, gone), open = lerp(0.12 * part(in, wait * 0.4, wait * 0.4 + 12), 0.5, gone);
            double down = Math.PI * (i + 0.5) / bands, round = Math.PI * 2 * (j + 0.5) / around;
            double[] mid = on(down, round + spin + gone * 0.9, r * p.k);
            if (mid[0] * (p.x + mid[0]) + mid[1] * (p.y + mid[1]) + mid[2] * (p.z + mid[2]) > 0 != (side == 0)) continue;
            int c = mix(skin(p, s, i, j, bands, around, down, round, spin, r, 1, time), fire(0.55 + 0.45 * gone), Math.min(1, t * 1.5));
            double tip = t * 0.4 * (unit(s.hash() + pi * 7L + pj, 7) - 0.5), turn = spin + gone * 0.9;
            double[] d = new double[2], a = new double[2];
            for (int k = 0; k < 2; k++) {
                // Each piece shrinks about its own middle.
                d[k] = Math.PI * lerp(i + k, pi * 3 + 1.5, open) / bands;
                a[k] = Math.PI * 2 * lerp(j + k, (j + over) / 3 * 3 + 1.5 - over, open) / around + turn;
            }
            double r0 = r * (1 + tip * ((i - pi * 3) / 1.5 - 1) * 0.3), r1 = r * (1 + tip * ((i + 1 - pi * 3) / 1.5 - 1) * 0.3);
            for (double[] v : new double[][] {on(d[0], a[0], r0), on(d[0], a[1], r0), on(d[1], a[1], r1), on(d[1], a[0], r1)}) p.at(v[0], v[1], v[2], c, 1);
        }
    }

    // ---- What's only light ----

    /** Draws its light. False if it's a star at rest, which isn't drawn here. */
    static boolean glow(PoseStack.Pose pose, VertexConsumer out, AbyssMap map, AbyssMap.Star s, double x, double y, double z, double time, float veil) {
        StarLife.Now n = StarLife.now(map, s, time);
        if (n.is(Stage.STAR)) return false;
        Place p = Place.of(pose, out, x, y, z, veil);
        if (p.veil <= 0 || p.d < 0.01) return true;
        double r = StarLife.radius(s, n);
        // Far off, whatever burns keeps a least size, as a star at rest does.
        double least = p.d * 0.0045;
        switch (n.stage()) {
            case SWELLING, GIANT -> {
                double old = n.is(Stage.GIANT) ? 1 : n.part(), wide = 1 / Math.sqrt(r / s.r());
                p.corona(r, 0.96, 1 + 0.5 * wide, time, s.hash(), mix(0xFFBE5A, 0xFF5A20, old), 0.7, 0);
                p.corona(r, 0.96, 1 + 2.4 * wide, time, s.hash() + 1, mix(0xFF7828, 0xC02A10, old), 0.45, 0.35);
                p.corona(r, 0.96, 1 + 6 * wide, time, s.hash() + 2, mix(0xBE3C18, 0x5A0E08, old), 0.24, 0.2);
                if (r < least) p.halo(0, 0, 0, least * 2.4, 0xFFC8A0, 1);
                if (old > 0.4) loops(p, s, r, part(old, 0.4, 0.8), time);
            }
            case COLLAPSE -> collapse(p, s, n.in(), r, least, time);
            case NEUTRON -> neutron(p, s, n, least, time);
            case INERT, DUST -> gathering(p, s, n, r, least, time);
            default -> {}
        }
        return true;
    }

    /** Arches of fire that stand up from its edge and sink back. */
    private static void loops(Place p, AbyssMap.Star s, double r, double much, double time) {
        for (int k = 0; k < 9; k++) {
            double own = time / 900 + unit(s.hash(), 20 + k);
            long round = (long) Math.floor(own);
            double t = own - round, up = Math.sin(Math.PI * t);
            long h = s.hash() + k * 131L + round * 977;
            double down = 0.4 + unit(h, 1) * 2.3, turn = unit(h, 2) * Math.PI * 2, wide = 0.10 + 0.12 * unit(h, 3), lean = unit(h, 4) * Math.PI, high = (0.10 + 0.16 * unit(h, 5)) * up;
            double[] last = null;
            for (int i = 0; i <= 10; i++) {
                double a = i / 10.0, off = (a - 0.5) * 2 * wide;
                double[] at = on(down + off * Math.sin(lean), turn + off * Math.cos(lean) / Math.max(0.3, Math.sin(down)), r * (0.99 + high * Math.sin(Math.PI * a)));
                if (last != null) {
                    p.streak(last, at, r * 0.012, r * 0.012, 0xFFA040, 0.7 * up * much, 0.7 * up * much);
                    p.streak(last, at, r * 0.045, r * 0.045, 0xE03810, 0.22 * up * much, 0.22 * up * much);
                }
                last = at;
            }
        }
    }

    private static void collapse(Place p, AbyssMap.Star s, double in, double r, double least, double time) {
        double[][] axes = axes(s.hash());
        double fallen = part(in, 0, StarLife.FALLS), end = part(in, StarLife.CORE, StarLife.CORE + 8);
        // What's left at the middle is always in sight.
        double core = in < StarLife.FALLS ? lerp(1, 3, fallen) : r, bright = 0.3 + 0.7 * fallen;
        p.halo(0, 0, 0, Math.max(core * 5, least * 3), 0xFFD9A0, 0.55 * bright);
        p.halo(0, 0, 0, Math.max(core * 2.2, least * 2), 0xFFFFFF, bright);
        if (in < StarLife.FALLS) {
            // The light round it goes in with the skin.
            double left = 1 - part(in, 0, 50), rim = lerp(StarLife.GIANT, 24, Math.pow(part(in, 10, 60), 2)), wide = 1 / Math.sqrt(StarLife.GIANT / s.r());
            p.corona(rim, 0.96, 1 + 0.5 * wide, time, s.hash(), 0xFF5A20, 0.7 * left, 0);
            p.corona(rim, 0.96, 1 + 2.4 * wide, time, s.hash() + 1, 0xC02A10, 0.45 * left, 0.35);
            p.corona(rim, 0.96, 1 + 6 * wide, time, s.hash() + 2, 0x5A0E08, 0.24 * left, 0.2);
            if (in < 24) loops(p, s, StarLife.GIANT, 1 - part(in, 0, 24), time);
            // The dull glow it leaves behind, going out.
            p.halo(0, 0, 0, StarLife.GIANT * lerp(1.6, 0.6, fallen), 0xD03A12, 0.3 * (1 - fallen));
        }
        // Everything goes in after it, along with the light.
        // From further off than it ever reached, so it's plain that something's going in even when land hides the middle; ever more of it, and all of it in by the end.
        if (in < StarLife.CORE) for (int k = 0; k < 260; k++) {
            double by = lerp(34, StarLife.CORE, Math.sqrt(unit(s.hash(), 100 + k))), t = 1 - (by - in) / lerp(46, 30, part(by, 40, StarLife.CORE));
            if (t <= 0 || t >= 1) continue;
            double from = StarLife.GIANT * lerp(1.1, 2.1, unit(s.hash(), 700 + k)), far = from * Math.pow(1 - t, 1.7), near = from * Math.pow(Math.max(0, 1 - t - 0.1), 1.7);
            double[] way = on(Math.acos(2 * unit(s.hash(), 300 + k) - 1), unit(s.hash(), 500 + k) * Math.PI * 2, 1);
            p.beam(new double[] {way[0] * far, way[1] * far, way[2] * far}, new double[] {way[0] * near, way[1] * near, way[2] * near}, 0.1, lerp(1, 0.5, t), mix(0xFF6A28, 0xFFF4E0, t), 0, Math.min(1, t * 5));
        }
        // A ring of what missed it, drawing tighter, that snaps shut at the end.
        double shut = lerp(StarLife.GIANT * 1.15, 9, 1 - Math.pow(1 - part(in, 30, StarLife.CORE), 1.35)) * (1 - end) + 0.6 * end, show = part(in, 30, 60) * (1 - 0.6 * end);
        // Never seen edge on, or there would be no ring to see.
        double[] v = {p.x / (p.d * p.k), p.y / (p.d * p.k), p.z / (p.d * p.k)}, m = new double[3];
        double toward = axes[2][0] * v[0] + axes[2][1] * v[1] + axes[2][2] * v[2] < 0 ? -0.8 : 0.8, l = 0;
        for (int k = 0; k < 3; k++) l += Math.pow(m[k] = axes[2][k] * 0.8 + v[k] * toward, 2);
        for (int k = 0; k < 3; k++) m[k] /= Math.sqrt(l);
        double[] u = AbyssSky.side(m);
        axes = new double[][] {u, AbyssSky.cross(m, u), m};
        ring(p, axes, shut * lerp(0.93, 0.8, part(in, 60, StarLife.CORE)), shut, 0xFFE8C0, 0xFF7A30, 0.75 * show, time * 0.16, 48);
        ring(p, axes, shut, shut * lerp(1.15, 1.35, part(in, 60, StarLife.CORE)), 0xE0501C, 0x501008, 0.4 * show, time * 0.11, 48);
        if (in >= StarLife.CORE) {
            // One beat of nothing but this: a hard white point with four long rays.
            double beat = 1 + 0.25 * Math.sin((in - StarLife.CORE) * 0.9), a = part(in, StarLife.CORE, StarLife.CORE + 6);
            rays(p, Math.max(20, least * 14) * beat, Math.max(0.12, least * 0.18), 0xEAF2FF, a);
            p.halo(0, 0, 0, Math.max(4.5, least * 4), 0xFFFFFF, 1);
        }
    }

    /** Four rays, up and down and to either side as you see it. */
    private static void rays(Place p, double l, double w, int c, double a) {
        double[] v = {p.x / (p.d * p.k), p.y / (p.d * p.k), p.z / (p.d * p.k)}, u = AbyssSky.side(v), q = AbyssSky.cross(v, u);
        for (double[] way : new double[][] {u, q}) for (int side = -1; side <= 1; side += 2) p.streak(new double[3], new double[] {way[0] * l * side, way[1] * l * side, way[2] * l * side}, w, 0, c, a, 0);
    }

    /** A flat ring round its axis, one colour within and another without, brighter in some places than others and turning. */
    private static void ring(Place p, double[][] axes, double r0, double r1, int in, int out, double a, double turn, int n) {
        if (a <= 0.004) return;
        for (int i = 0; i < n; i++) {
            double t0 = Math.PI * 2 * i / n, t1 = Math.PI * 2 * (i + 1) / n;
            double a0 = a * (0.7 + 0.3 * Math.sin(t0 * 3 - turn) * Math.sin(t0 * 5 - turn * 1.7)), a1 = a * (0.7 + 0.3 * Math.sin(t1 * 3 - turn) * Math.sin(t1 * 5 - turn * 1.7));
            double[] q0 = on(axes, Math.cos(t0) * r0, Math.sin(t0) * r0, 0), q1 = on(axes, Math.cos(t0) * r1, Math.sin(t0) * r1, 0), q2 = on(axes, Math.cos(t1) * r1, Math.sin(t1) * r1, 0), q3 = on(axes, Math.cos(t1) * r0, Math.sin(t1) * r0, 0);
            p.at(q0[0], q0[1], q0[2], in, a0);
            p.at(q1[0], q1[1], q1[2], out, a0 * 0.25);
            p.at(q2[0], q2[1], q2[2], out, a1 * 0.25);
            p.at(q3[0], q3[1], q3[2], in, a1);
        }
    }

    private static void neutron(Place p, AbyssMap.Star s, StarLife.Now n, double least, double time) {
        double in = n.in();
        if (in < 900) blast(p, s, in, least);
        nebula(p, s, in < 400 ? 0.24 * part(in, 30, 200) : lerp(0.24, 0.1, part(n.part(), 0.03, 1)), 1 - Math.exp(-in / 160), time);
        double born = part(in, 100, 240);
        if (born <= 0) return;
        double[][] axes = axes(s.hash());
        // Towards its end it slows, its light goes from blue to amber, and its beams draw in, gutter and go out.
        double fails = StarLife.failing(n), since = fails * StarLife.FAILS, beams = born * Math.pow(1 - part(fails, 0.1, 0.92), 0.8);
        if (fails > 0.3) beams *= 1 - part(fails, 0.3, 0.8) * (0.5 + 0.5 * Math.sin(time * 0.31) * Math.sin(time * 0.137 + 2));
        p.halo(0, 0, 0, Math.max(7, least * 3 * (1 - fails)), mix(0x5A8CFF, 0xD06A28, fails), born * lerp(0.6, 0.4, fails));
        p.halo(0, 0, 0, Math.max(2.6, least * 1.8 * (1 - fails)), mix(0xF0F6FF, 0xFFB868, fails), born * lerp(1, 0.55, fails));
        // Two beams, set off from what it turns round, sweeping once in three seconds or so.
        double turn = (time - since) * 0.11 + 0.11 * since * (1 - 0.46 * fails), off = 0.55;
        for (int side = -1; side <= 1; side += 2) {
            double[] way = on(axes, Math.cos(turn) * Math.sin(off) * side, Math.sin(turn) * Math.sin(off) * side, Math.cos(off) * side);
            double l = lerp(70, 16, fails), near = lerp(6, 3, fails);
            if (beams <= 0.004) break;
            double[] a = {way[0] * 0.8, way[1] * 0.8, way[2] * 0.8}, b = {way[0] * near, way[1] * near, way[2] * near}, c = {way[0] * l, way[1] * l, way[2] * l};
            p.beam(a, b, 0.4, 1.4, 0xF4F8FF, beams, 0.8 * beams);
            p.beam(b, c, 1.4, 9, mix(0xC0D8FF, 0xFFD0A0, fails), 0.8 * beams, 0);
            p.beam(a, b, 0.8, 3, mix(0x4878FF, 0xE06A30, fails), 0.6 * beams, 0.45 * beams);
            p.beam(b, c, 3, 20, mix(0x3058E0, 0xA04018, fails), 0.45 * beams, 0);
        }
        disc(p, axes, born, fails, 0, 0, time);
        falling(p, s, axes, born, time);
    }

    /** What it has caught, going round it: white-hot at the inside and dull red at the edge, and then cooling, spreading and turning to dust, which draws in and warms again round the new star. */
    private static void disc(Place p, double[][] axes, double a, double fails, double g, double lit, double time) {
        double wide = Math.sin(Math.PI * 0.5 * part(g, 0, 0.4)) * (1 - 0.72 * part(g, 0.45, 1)), cold = part(g, 0, 0.22), warm = Math.pow(part(g, 0.5, 1), 1.5) * (1 - lit), blown = 1 + 2.2 * lit, turn = time * 0.17;
        ring(p, axes, 2, lerp(4.2, 5, cold), mix(mix(0xF2F6FF, 0xFFB868, fails), 0x9A5A34, cold), mix(mix(0xFFD890, 0xE07030, fails), 0x6A4430, cold), a * (0.95 - 0.25 * fails) * (1 - cold), time * 0.3, 40);
        int in = mix(mix(mix(0xFFC070, 0xF08A40, fails), 0x927056, cold), 0xFFA850, warm), out = mix(mix(0x8A2010, 0x5E4636, cold), 0x9A3C14, warm);
        ring(p, axes, lerp(3.4, 2.2, cold) * blown, lerp(9, 24, wide) * blown, in, out, a * lerp(0.6, 0.3, cold) * (1 + 0.9 * warm) * Math.pow(1 - lit, 1.5), turn, 48);
    }

    /** And what's on its way, winding in from as far as it pulls: anyone can see where that begins. */
    private static void falling(Place p, AbyssMap.Star s, double[][] axes, double much, double time) {
        for (int k = 0; k < 110; k++) {
            // As its pull goes there's less and less of it.
            double born = part(much * 1.3 - 0.3 * unit(s.hash(), 1500 + k), 0, 1);
            if (born <= 0) continue;
            double long_ = 150 + 90 * unit(s.hash(), 700 + k), t = (time / long_ + unit(s.hash(), 900 + k)) % 1;
            double[] last = null;
            double lift = (unit(s.hash(), 1100 + k) - 0.5) * 2;
            for (int j = 0; j < 4; j++) {
                double u = Math.min(1, t + j * 0.012), r = 2 + (StarLife.PULL - 2) * Math.pow(1 - u, 0.62), round = unit(s.hash(), 1300 + k) * Math.PI * 2 + 5.5 * Math.pow(u, 2.2) + time * 0.002;
                double flat = Math.sqrt(1 - Math.pow(lift * 0.85 * (1 - u), 2));
                double[] at = on(axes, Math.cos(round) * r * flat, Math.sin(round) * r * flat, r * lift * 0.85 * (1 - u));
                double a = born * 0.75 * part(t, 0, 0.1) * (1 - part(t, 0.94, 1));
                if (last != null) p.streak(last, at, 0.03 + 0.03 * j, 0.06 + 0.03 * j, mix(0x6E8CC8, 0xFFF0D8, u), a * (j - 1) / 3.0, a * j / 3.0);
                last = at;
            }
        }
    }

    /** The flash, a shell of light going out from it, and threads of fire flung through that. */
    private static void blast(Place p, AbyssMap.Star s, double in, double least) {
        double flash = Math.pow(1 - part(in, 2, 70), 2);
        if (flash > 0) {
            p.round(Math.max(260, least * 70) * part(in + 2, 0, 8), 0xFFF6E6, flash);
            p.round(Math.max(80, least * 20), 0xFFFFFF, flash);
            rays(p, Math.max(260, least * 80), Math.max(3, least), 0xE8F0FF, flash);
        }
        // As fast as it does harm, and then slower, and it thins as it goes.
        double r = in < StarLife.BLOWN ? StarLife.BLAST * in / StarLife.BLOWN : StarLife.BLAST + 70 * (1 - Math.exp(-(in - StarLife.BLOWN) / 200)), left = Math.pow(1 - part(in, 0, 700), 2);
        int bands = 40, around = 80;
        double torn = part(in, 20, 400), thin = left * (in < StarLife.BLOWN ? 1 : 0.8);
        double[][] was = new double[around + 1][], now = new double[around + 1][];
        for (int i = 0; i <= bands; i++) {
            for (int j = 0; j <= around; j++) {
                double[] q = on(Math.PI * i / bands, Math.PI * 2 * j / around, 1);
                // A web of threads where three waves cross, which is all that's left of it in the end.
                double h = s.hash() % 11, web = Math.sin(q[0] * 7 + 3 * Math.sin(q[1] * 4 + h)) + Math.sin(q[1] * 8 + 3 * Math.sin(q[2] * 5 - h)) + Math.sin(q[2] * 7 + 3 * Math.sin(q[0] * 5 + h * 2)), thread = Math.pow(1 - Math.min(1, Math.abs(web) * 0.8), 2);
                double facing = Math.abs(q[0] * p.x + q[1] * p.y + q[2] * p.z) / Math.max(1e-6, p.d * p.k), rr = r * (1 + 0.05 * torn * web);
                now[j] = new double[] {q[0] * rr, q[1] * rr, q[2] * rr, thin * lerp(0.4, 0.05 + 0.75 * thread, 0.35 + 0.65 * torn) * (p.d > r ? 1.2 - 0.9 * facing : 0.8), web};
            }
            if (i > 0) for (int j = 0; j < around; j++) for (double[] v : new double[][] {was[j], was[j + 1], now[j + 1], now[j]})
                p.at(v[0], v[1], v[2], mix(mix(0xFFF0D0, 0xFF8038, part(in, 0, 40)), v[4] > 0 ? 0x3AA0B0 : 0xC03058, part(in, 40, 260)), v[3]);
            double[][] spare = was;
            was = now;
            now = spare;
        }
        edge(p, s, r, 1 - part(in, StarLife.BLOWN, StarLife.BLOWN + 120));
        for (int k = 0; k < 70; k++) {
            double[] way = on(Math.acos(2 * unit(s.hash(), 1500 + k) - 1), unit(s.hash(), 1700 + k) * Math.PI * 2, 1);
            double far = r * (0.75 + 0.35 * unit(s.hash(), 1900 + k)), near = far * lerp(0.15, 0.7, part(in, 0, 200));
            double neck = lerp(near, far, 0.86), wide = 0.8 + 1.1 * unit(s.hash(), 2100 + k);
            double[] head = {way[0] * neck, way[1] * neck, way[2] * neck};
            int c = mix(0xFFE0A8, k % 3 == 0 ? 0x48B8C0 : 0xE04848, part(in, 20, 260));
            // Soft-edged, and drawn out to a point.
            p.beam(new double[] {way[0] * near, way[1] * near, way[2] * near}, head, 0.1, wide, c, 0, left);
            p.beam(head, new double[] {way[0] * far, way[1] * far, way[2] * far}, wide, 0.05, c, left, 0.7 * left);
        }
    }

    /** Where the blast has got to: broken arcs of square cells that ride on the front of its shell, one cell deep. */
    private static void edge(Place p, AbyssMap.Star s, double r, double left) {
        if (left <= 0) return;
        double cell = Math.PI / 80;
        double[][] axes = axes(s.hash());
        // Along rows round its axis, so that no two cross and it's plainly one ball.
        for (int row = 1; row < 12; row++) for (int k = 0; k < 3; k++) {
            long h = s.hash() + 11000 + row * 131 + k * 977;
            double down = Math.PI * (row + 0.5 * (unit(h, 1) - 0.5)) / 12, step = cell / Math.sin(down);
            int cells = 5 + (int) (unit(h, 2) * 11 * Math.sin(down));
            for (int i = 0; i < cells; i++) {
                if (unit(h, 10 + i) < 0.18) continue;
                double turn = (k + 0.7 * unit(h, 3)) * Math.PI * 2 / 3 + i * step;
                double[] out = on(axes, Math.sin(down) * Math.cos(turn), Math.sin(down) * Math.sin(turn), Math.cos(down)), on = on(axes, -Math.sin(turn), Math.cos(turn), 0);
                double dx = p.x / p.k + out[0] * r, dy = p.y / p.k + out[1] * r, dz = p.z / p.k + out[2] * r;
                // Not a wall of light across the eyes of whoever it goes past.
                double near = part(Math.sqrt(dx * dx + dy * dy + dz * dz), 10, 50);
                cube(p, new double[] {out[0] * r, out[1] * r, out[2] * r}, new double[][] {on, AbyssSky.cross(out, on), out}, r * cell * 0.46, 0xBFEAFF, 0.5 * left * near);
            }
        }
    }

    private static final int[] GAS = {0x2A8C98, 0x8C3458, 0x5A4098, 0xB46428};

    private static final int GASES = 34;

    /** Where one cloud of gas hangs, and how big it is. */
    private static double[] gas(long h, double spread, double time) {
        double[] way = on(Math.acos(2 * unit(h, 1) - 1), unit(h, 2) * Math.PI * 2, 1);
        double r = lerp(20, 58 + 60 * unit(h, 3), spread) * (1 + 0.03 * Math.sin(time * 0.003 + unit(h, 5) * 6));
        return new double[] {way[0] * r, way[1] * r * 0.7, way[2] * r, lerp(12, 22 + 26 * unit(h, 4), spread)};
    }

    /** The cloud the blast leaves, in the colours of its gases, that takes most of a neutron star's time to fade. */
    private static void nebula(Place p, AbyssMap.Star s, double a, double spread, double time) {
        if (a <= 0.004) return;
        for (int k = 0; k < GASES; k++) {
            long h = s.hash() + 4000 + k;
            double[] q = gas(h, spread, time);
            double px = q[0], py = q[1], pz = q[2], size = q[3];
            // Not a wall of fog to whoever is in it.
            double dx = p.x / p.k + px, dy = p.y / p.k + py, dz = p.z / p.k + pz, near = part(Math.sqrt(dx * dx + dy * dy + dz * dz), 6, size * 1.6);
            p.halo(px, py, pz, size, GAS[k % 4], a * near);
            p.halo(px + size * 0.2, py + size * 0.15, pz, size * 0.45, mix(GAS[k % 4], 0xFFFFFF, 0.35), a * 0.5 * near);
        }
    }

    /**
     * What the blast threw out comes back. The gas that still hangs about goes dark and draws in, breaking up into grains that take up the turning of
     * the disc, and they wind in on the cinder, thicker and warmer, until it catches and blows away what's left.
     */
    private static void gathering(Place p, AbyssMap.Star s, StarLife.Now n, double r, double least, double time) {
        double[][] axes = axes(s.hash());
        double g = gathered(n), lit = caught(n), blown = 1 + 2.5 * lit, left = Math.pow(1 - lit, 1.5);
        disc(p, axes, 1, 1, g, lit, time);
        double pulls = n.is(Stage.INERT) ? Math.clamp(1 - n.part() * 3, 0, 1) : 0;
        if (pulls > 0) falling(p, s, axes, pulls, time);
        for (int k = 0; k < GASES + 90; k++) {
            boolean cloud = k < GASES;
            long h = s.hash() + (cloud ? 4000 : 6000) + k;
            int of = k % GASES;
            double[] at = gas(s.hash() + 4000 + of, 1, time);
            double u = unit(h, 6), size = at[3];
            // A grain begins somewhere in one of the clouds.
            if (!cloud) for (int j = 0; j < 3; j++) at[j] += (unit(h, 7 + j) - 0.5) * size * 1.2;
            double e = part(g, 0.02 + 0.14 * u, 0.5 + 0.2 * u);
            e = e * e * (3 - 2 * e);
            double close = Math.pow(part(g, 0.3, 1), 1.4), far = lerp(14 + 30 * u, 2.4 + 9 * u, close) * blown, round = unit(h, 2) * Math.PI * 2 + Math.PI * 2 * (1.2 * g + 8 * Math.pow(g, 4)) * (1.25 - 0.5 * u) + lit * 2;
            double up = (unit(h, 3) - 0.5) * far * lerp(0.8, 0.22, close);
            double[] to = on(axes, Math.cos(round) * far, Math.sin(round) * far, up);
            for (int j = 0; j < 3; j++) at[j] = lerp(at[j], to[j], e);
            double hot = part(13 - far, 0, 11) * part(g, 0.4, 1), wide = cloud ? lerp(size, 5.5 + 2 * unit(h, 4), e) : lerp(5, 2.2, close) * (0.6 + 0.8 * unit(h, 4));
            double dx = p.x / p.k + at[0], dy = p.y / p.k + at[1], dz = p.z / p.k + at[2], near = part(Math.sqrt(dx * dx + dy * dy + dz * dz), 2, wide * 1.6);
            int c = mix(mix(GAS[of % 4], 0x8E6A50, part(e, 0, 0.7)), 0xFF9A48, hot);
            double a = left * near * (cloud ? lerp(0.1, 0.2, e) * (1 - 0.78 * close) : lerp(0.3, 0.2, close) * part(e, 0.12, 0.6));
            p.halo(at[0], at[1], at[2], wide * (1 + lit), c, a);
            if (cloud) p.halo(at[0] + wide * 0.2, at[1] + wide * 0.15, at[2], wide * 0.45, mix(c, 0xFFFFFF, 0.35 * (1 - e)), a * 0.5);
            else if (k % 2 == 0 && e > 0.7) {
                double b = round - 0.12;
                double[] was = on(axes, Math.cos(b) * far * 1.02, Math.sin(b) * far * 1.02, up);
                for (int j = 0; j < 3; j++) was[j] += at[j] - to[j];
                p.streak(was, at, 0.03, 0.14, mix(0xD0A888, 0xFFE0B0, hot), 0, part(e, 0.7, 1) * left * lerp(0.5, 1, hot));
            }
        }
        // The last of its own glow, and then the new one's.
        double old = Math.pow(1 - part(g, 0, 0.3), 2), warm = Math.pow(part(g, 0.45, 1), 2);
        if (old > 0) {
            p.halo(0, 0, 0, lerp(5, 7, old), mix(0x8A2C10, 0xD06A28, old), 0.4 * old);
            p.halo(0, 0, 0, 2.6, mix(0xC04818, 0xFFB868, old), 0.55 * old);
        }
        if (warm > 0) p.halo(0, 0, 0, lerp(4, 9, warm), mix(0x903818, 0xFFB060, warm), 0.75 * warm * (1 - lit));
        if (lit > 0) {
            // It catches all at once, and settles into what a star at rest looks like.
            double in = n.in() - Stage.DUST.length * 0.9, flash = part(in, 0, 7) * Math.pow(1 - part(in, 7, 90), 2), on = part(in, 0, 50);
            p.halo(0, 0, 0, Math.max(30, least * 9), 0xFFC080, flash * 0.9);
            p.corona(r, 0.96, 1.5, time, s.hash(), 0xFFBE5A, 0.7 * on, 0);
            p.corona(r, 0.96, 3.4, time, s.hash() + 1, 0xFF7828, 0.45 * on, 0.35);
            p.corona(r, 0.96, 7, time, s.hash() + 2, 0xBE3C18, 0.24 * on, 0.2);
            if (r < least) p.halo(0, 0, 0, least * 2.4, 0xFFC8A0, on);
        }
    }

    // ---- What it does to the light you see by ----

    private static double clock() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
    }

    /** How far inside a giant the camera is, 0 to 1. */
    static float inside() {
        AbyssMap map = AbyssLight.client();
        if (map == null) return 0;
        Vec3 v = Slabs.virtual(Minecraft.getInstance().gameRenderer.mainCamera().position());
        AbyssMap.Star s = map.nearestStar(AbyssMap.CHOKMAH, v.x, v.y, v.z, StarLife.GIANT);
        if (s == null) return 0;
        StarLife.Now n = StarLife.now(map, s, clock());
        if (n.stage().ordinal() > Stage.COLLAPSE.ordinal()) return 0;
        return (float) Math.clamp((StarLife.radius(s, n) - v.distanceTo(new Vec3(s.x(), s.y(), s.z()))) / 3, 0, 1);
    }

    /** How much is left of the air's own light, 0 to 1: it goes with a star that's falling in, and the blast brings it back. */
    static float dark() {
        AbyssMap map = AbyssLight.client();
        Minecraft mc = Minecraft.getInstance();
        if (map == null || mc.level == null) return 1;
        Vec3 v = Slabs.virtual(mc.gameRenderer.mainCamera().position());
        AbyssMap.Star s = map.nearestStar(AbyssMap.CHOKMAH, v.x, v.y, v.z, 250);
        if (s == null) return 1;
        StarLife.Now n = StarLife.now(map, s, clock());
        if (!n.is(Stage.COLLAPSE)) return 1;
        return (float) lerp(1, lerp(1, 0.15, part(n.in(), 30, StarLife.CORE)), part(250 - v.distanceTo(new Vec3(s.x(), s.y(), s.z())), 0, 90));
    }

    /** Red near a giant, failing by steps as it goes in, and at the blast everything is lit, for a while, by what's left of it. */
    static void lightmap(LightmapRenderState state) {
        AbyssMap map = AbyssLight.client();
        Minecraft mc = Minecraft.getInstance();
        if (map == null || mc.player == null) return;
        Vec3 v = Slabs.virtual(mc.gameRenderer.mainCamera().position());
        double time = clock(), far = 700;
        for (AbyssMap.Star s : map.stars(AbyssMap.CHOKMAH, v.x - far, v.y - far, v.z - far, v.x + far, v.y + far, v.z + far)) {
            StarLife.Now n = StarLife.now(map, s, time);
            double d = v.distanceTo(new Vec3(s.x(), s.y(), s.z())), lit = part(250 - d, 0, 90);
            switch (n.stage()) {
                case SWELLING, GIANT -> {
                    double old = lit * (n.is(Stage.GIANT) ? 1 : part(n.part(), 0, 0.6));
                    state.blockLightTint = new Vector3f(state.blockLightTint).lerp(RED, (float) old);
                    state.blockFactor *= (float) lerp(1, 1.8, old);
                    // Even to dark sight it's the star that shows the land.
                    dim(state, lerp(1, 0.62, old), lerp(1, 0.32, old), lerp(1, 0.26, old));
                }
                case COLLAPSE -> {
                    double in = n.in(), left = in < StarLife.FALLS ? 1 - 0.4 * part(in, 0, StarLife.FALLS) : in < StarLife.CORE ? 0.5 - 0.1 * Math.floor((in - StarLife.FALLS) / 20) : 0.05;
                    state.blockLightTint = new Vector3f(state.blockLightTint).lerp(RED, (float) (lit * (1 - part(in, 60, 100))));
                    double red = 1 - part(in, 20, 100), grey = in < StarLife.CORE ? 0.3 + 0.3 * left : 0.16;
                    dim(state, lerp(1, lerp(grey, 0.62, red), lit), lerp(1, lerp(grey, 0.32, red), lit), lerp(1, lerp(grey, 0.26, red), lit));
                    state.blockFactor *= (float) lerp(1, left * (in < StarLife.CORE ? 1.8 : 1), lit);
                }
                case NEUTRON -> {
                    double flash = Math.pow(1 - part(n.in(), 4, 110), 2) * (1 - part(d, 250, far)), after = 0.26 * part(n.in(), 0, 40) * (1 - part(n.in(), 200, 3000)) * part(260 - d, 0, 120);
                    if (flash > 0) state.ambientColor = new Vector3f(state.ambientColor).add((float) (1.1 * flash), (float) flash, (float) (0.9 * flash));
                    if (after > 0) state.ambientColor = new Vector3f(state.ambientColor).add((float) (after * 1.1), (float) (after * 0.75), (float) after);
                }
                default -> {}
            }
        }
    }

    private static void dim(LightmapRenderState state, double r, double g, double b) {
        state.ambientColor = new Vector3f(state.ambientColor).mul((float) r, (float) g, (float) b);
    }

    private static final Vector3f RED = new Vector3f(1.05f, 0.3f, 0.12f);

    // ---- Every tick ----

    /** What light each star near was drawn with, and the pieces of land waiting to be drawn again. */
    private static final Map<AbyssMap.Star, double[]> DRAWN = new HashMap<>();
    private static final LongArrayFIFOQueue AGAIN = new LongArrayFIFOQueue();
    private static AbyssMap known;
    private static ClientLevel in;

    /** A sound on its way. */
    private record Heard(SoundEvent sound, float volume, float pitch, long when) {}

    private static final List<Heard> COMING = new ArrayList<>();
    private static long last;

    /** Out of the world: nothing of it is held on to. */
    private static void forgetWorld() {
        known = null;
        in = null;
        DRAWN.clear();
        AGAIN.clear();
        COMING.clear();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        AbyssMap map = AbyssLight.client();
        if (mc.level == null && in != null) forgetWorld();
        if (mc.level == null || map == null || mc.isPaused()) return;
        long time = map.clock = mc.level.getGameTime();
        if (AbyssSight.slab() != AbyssMap.CHOKMAH || map != known || mc.level != in) {
            known = map;
            in = mc.level;
            DRAWN.clear();
            AGAIN.clear();
            COMING.clear();
            last = time;
            if (AbyssSight.slab() != AbyssMap.CHOKMAH) return;
        }
        Vec3 v = Slabs.virtual(mc.player.position());
        double sees = mc.options.getEffectiveRenderDistance() * 16 + StarLife.LIGHT;
        List<AbyssMap.Star> near = map.stars(AbyssMap.CHOKMAH, v.x - sees, v.y - sees, v.z - sees, v.x + sees, v.y + sees, v.z + sees);
        for (AbyssMap.Star s : near) {
            StarLife.Now n = StarLife.now(map, s, time);
            double[] now = StarLife.light(s, n), was = DRAWN.put(s, now);
            if (was != null && (was[0] != now[0] || was[1] != now[1] || was[2] != now[2])) again(mc.level, s, Math.max(was[1], now[1]));
            sounds(s, n, v.distanceTo(new Vec3(s.x(), s.y(), s.z())), time);
        }
        if (DRAWN.size() > near.size()) DRAWN.keySet().retainAll(near);
        for (int k = 0; k < 160 && !AGAIN.isEmpty(); k++) {
            long at = AGAIN.dequeueLong();
            int x = SectionPos.x(at), y = SectionPos.y(at), z = SectionPos.z(at);
            mc.level.setSectionRangeDirty(x, y, z, x, y, z);
        }
        COMING.removeIf(h -> {
            if (time < h.when) return false;
            mc.getSoundManager().play(new SimpleSoundInstance(h.sound.location(), SoundSource.AMBIENT, h.volume, h.pitch, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
            return true;
        });
        last = time;
        var p = mc.player;
        if (p.isSpectator() || p.getAbilities().flying || p.isPassenger() || !p.isAlive()) return;
        Vec3 at = v.add(0, p.getBbHeight() / 2, 0);
        AbyssMap.Star s = StarLife.pulling(map, at.x, at.y, at.z, time);
        if (s == null) return;
        Vec3 way = new Vec3(s.x(), s.y(), s.z()).subtract(at);
        double d = way.length();
        if (d > StarLife.FIRM && p.onGround()) return;
        p.setDeltaMovement(p.getDeltaMovement().add(way.scale(StarLife.pull(StarLife.now(map, s, time), d) / Math.max(0.5, d))));
    }

    /** Has the land in a star's reach drawn again with its new light, the nearest of it first. */
    private static void again(ClientLevel level, AbyssMap.Star s, double reach) {
        int mx = (int) Math.floor(Slabs.realX(AbyssMap.CHOKMAH, 0) + s.x()) >> 4, my = (int) Math.floor(s.y()) >> 4, mz = (int) Math.floor(Slabs.realZ(AbyssMap.CHOKMAH, 0) + s.z()) >> 4, r = (int) (reach / 16) + 1;
        List<long[]> all = new ArrayList<>();
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(mx + x, mz + z);
            if (chunk == null) continue;
            for (int y = -r; y <= r; y++) {
                int i = level.getSectionIndexFromSectionY(my + y), far = x * x + y * y + z * z;
                if (far <= (r + 1) * (r + 1) && i >= 0 && i < chunk.getSectionsCount() && !chunk.getSection(i).hasOnlyAir()) all.add(new long[] {far, SectionPos.asLong(mx + x, my + y, mz + z)});
            }
        }
        all.sort((a, b) -> Long.compare(a[0], b[0]));
        for (long[] a : all) AGAIN.enqueue(a[1]);
    }

    /** The game's own sounds for now, for the Sound work to replace. Sound comes later than light. */
    private static void sounds(AbyssMap.Star s, StarLife.Now n, double d, long time) {
        if (time == last) return;
        long late = time + (long) (d / 12);
        float near = (float) (1 - part(d, 60, 420));
        if (near <= 0) return;
        boolean falls = n.is(Stage.COLLAPSE);
        if (falls && n.in() < 1) {
            COMING.add(new Heard(SoundEvents.BEACON_DEACTIVATE, near * 2, 0.5f, late));
            COMING.add(new Heard(SoundEvents.WARDEN_HEARTBEAT, near * 2, 0.5f, late + 60));
            COMING.add(new Heard(SoundEvents.WARDEN_HEARTBEAT, near * 2, 0.6f, late + 95));
            COMING.add(new Heard(SoundEvents.WARDEN_HEARTBEAT, near * 2, 0.7f, late + 125));
            COMING.add(new Heard(SoundEvents.CONDUIT_DEACTIVATE, near * 2, 0.6f, late + StarLife.CORE));
        }
        if (n.is(Stage.NEUTRON) && n.in() < 1) {
            COMING.add(new Heard(SoundEvents.GENERIC_EXPLODE.value(), near * 3, 0.5f, late));
            COMING.add(new Heard(SoundEvents.LIGHTNING_BOLT_THUNDER, near * 3, 0.5f, late + 3));
            COMING.add(new Heard(SoundEvents.END_PORTAL_SPAWN, near * 1.5f, 0.6f, late + 8));
        }
        if (n.is(Stage.DUST) && n.in() == Stage.DUST.length * 0.9) COMING.add(new Heard(SoundEvents.FIRECHARGE_USE, near * 2, 0.5f, late));
        if (n.is(Stage.NEUTRON) && d < 90 && n.in() > 200 && time % 70 == 0) COMING.add(new Heard(SoundEvents.BEACON_AMBIENT, (float) ((1 - d / 90) * (1 - StarLife.failing(n))), (float) (1.8 - 0.9 * StarLife.failing(n)), time));
    }
}
