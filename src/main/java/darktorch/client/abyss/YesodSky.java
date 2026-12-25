package darktorch.client.abyss;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Moon;
import darktorch.abyss.MoonBlock;
import darktorch.abyss.Slabs;
import darktorch.abyss.Yesod;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterBlockStateModels;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** Yesod's sky: the Moon, the tide's face, and having the ground drawn again as the Moon changes it. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class YesodSky {
    private YesodSky() {}

    @SubscribeEvent
    public static void models(RegisterBlockStateModels event) {
        MoonModel.register(event);
        Yesod.drawn = l -> l instanceof BlockAndTintGetter;
    }

    // ---- The ground, drawn again ----

    private static long was = Long.MIN_VALUE;

    /** What the clock said last tick, for everything that isn't a moment on it. */
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || AbyssSight.slab() != AbyssMap.YESOD) {
            was = Long.MIN_VALUE;
            wrong = 0;
            ivory = false;
            return;
        }
        long now = Yesod.time(mc.level), before = was;
        was = now;
        lanterns(mc.level);
        if (mc.player.tickCount % 10 == 0) ivory = Yesod.ivory(mc.level, mc.player.blockPosition());
        wrong = Math.clamp(wrong + (ivory ? 0.02f : -0.02f), 0, 1);
        if (before == now) return;
        // Someone set the clock, or this client has only just come.
        if (now < before || now > before + 40) {
            again(mc.level, mc.player.blockPosition().getX(), mc.player.blockPosition().getZ(), Integer.MIN_VALUE, 0);
            return;
        }
        int r = mc.options.getEffectiveRenderDistance() * 16 + 16, x = mc.player.getBlockX(), z = mc.player.getBlockZ();
        for (long t = before + 1; t <= now; t++) for (int cx = Math.floorDiv(x - r, Moon.COUNTRY); cx <= Math.floorDiv(x + r, Moon.COUNTRY); cx++) for (int cz = Math.floorDiv(z - r, Moon.COUNTRY); cz <= Math.floorDiv(z + r, Moon.COUNTRY); cz++)
            if (Moon.changes(t, cx, cz)) again(mc.level, x, z, cx, cz);
    }

    /** Marks everything with the Moon's stone in it to be drawn again: in one country, or in all of them. */
    private static void again(ClientLevel level, int x, int z, int cx, int cz) {
        int r = Minecraft.getInstance().options.getEffectiveRenderDistance() + 1, px = x >> 4, pz = z >> 4;
        boolean all = cx == Integer.MIN_VALUE;
        int side = Moon.COUNTRY / 16;
        for (int i = all ? px - r : Math.max(px - r, cx * side); i <= (all ? px + r : Math.min(px + r, cx * side + side - 1)); i++) for (int k = all ? pz - r : Math.max(pz - r, cz * side); k <= (all ? pz + r : Math.min(pz + r, cz * side + side - 1)); k++) {
            LevelChunk chunk = level.getChunkSource().getChunk(i, k, false);
            if (chunk == null) continue;
            LevelChunkSection[] sections = chunk.getSections();
            for (int n = 0; n < sections.length; n++) if (!sections[n].hasOnlyAir() && sections[n].maybeHas(s -> s.getBlock() instanceof MoonBlock)) {
                int y = level.getSectionYFromSectionIndex(n);
                level.setSectionRangeDirty(i, y, k, i, y, k);
            }
        }
    }

    /** Draws the ground round a point again, for a dew lantern that has moved, been lit or gone out. */
    private static Yesod.Lamp[] lit = {};

    private static void lanterns(ClientLevel level) {
        Yesod.Lamp[] now = Yesod.lamps(level);
        if (now == lit) return;
        for (Yesod.Lamp[] all : new Yesod.Lamp[][] {lit, now}) for (Yesod.Lamp l : all) round(level, new Vec3(l.x(), l.y(), l.z()));
        lit = now;
    }

    static void round(ClientLevel level, Vec3 at) {
        int r = (int) Yesod.Lamp.REACH + 1;
        level.setSectionRangeDirty(SectionPos.blockToSectionCoord(at.x - r), SectionPos.blockToSectionCoord(at.y - r), SectionPos.blockToSectionCoord(at.z - r), SectionPos.blockToSectionCoord(at.x + r), SectionPos.blockToSectionCoord(at.y + r), SectionPos.blockToSectionCoord(at.z + r));
    }

    // ---- The Moon ----

    /** Where it hangs: low, and always in the same place. */
    private static final double TURN = Math.toRadians(35), UP = Math.toRadians(25), FAR = 390, BIG = 88;
    private static final String[] FACES = {"full_moon", "waning_gibbous", "third_quarter", "waning_crescent", "new_moon", "waxing_crescent", "first_quarter", "waxing_gibbous"};

    /** A stretch of one colour across a row of the picture. */
    private record Run(int x0, int x1, int y, int colour) {}

    private static final List<?>[] RUNS = new List<?>[8];

    @SuppressWarnings("unchecked")
    private static List<Run> face(int phase) {
        if (RUNS[phase] == null) {
            List<Run> out = new ArrayList<>();
            try (var in = Minecraft.getInstance().getResourceManager().open(DarkTorchMod.id("textures/environment/yesod_moon/" + FACES[phase] + ".png")); NativeImage im = NativeImage.read(in)) {
                for (int y = 0; y < im.getHeight(); y++) for (int x = 0; x < im.getWidth(); ) {
                    int c = im.getPixel(x, y), end = x + 1;
                    while (end < im.getWidth() && im.getPixel(end, y) == c) end++;
                    if ((c >>> 24) > 127) out.add(new Run(x, end, y, c));
                    x = end;
                }
            } catch (java.io.IOException e) {
                DarkTorchMod.LOGGER.warn("Yesod has no Moon", e);
            }
            RUNS[phase] = out;
        }
        return (List<Run>) RUNS[phase];
    }

    /** In the ivory gate's country the Moon is too large and there's nothing on it. Whether it's that Moon, and how far it has turned into it. */
    private static boolean ivory;
    private static float wrong;
    private static final double LARGER = 1.3;
    private static final List<?>[] BLANKS = new List<?>[8];

    private static int lum(int c) {
        return (c >> 16 & 255) + (c >> 8 & 255) + (c & 255);
    }

    /** The same phase with its seas gone: each part as bright against the full Moon as it was, in one colour. */
    @SuppressWarnings("unchecked")
    private static List<Run> blank(int phase) {
        if (BLANKS[phase] == null) {
            int[][] full = new int[64][64];
            for (Run r : face(Moon.FULL)) for (int x = r.x0; x < r.x1; x++) full[r.y][x] = r.colour;
            List<Run> out = new ArrayList<>();
            for (Run r : face(phase)) for (int x = r.x0; x < r.x1; x++) {
                float lit = full[r.y][x] == 0 ? 1 : Math.clamp(lum(r.colour) / (float) Math.max(1, lum(full[r.y][x])), 0, 1);
                out.add(new Run(x, x + 1, r.y, net.minecraft.util.ARGB.srgbLerp(lit, 0xFF14121E, 0xFFDEDCEC)));
            }
            BLANKS[phase] = out;
        }
        return (List<Run>) BLANKS[phase];
    }

    /** How much light the Moon gives now, 0 to 1. */
    static float light() {
        Minecraft mc = Minecraft.getInstance();
        return (float) Moon.light(Yesod.time(mc.level) + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
    }

    static double tide() {
        Minecraft mc = Minecraft.getInstance();
        return Moon.tide(Yesod.time(mc.level) + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
    }

    /** The underside of the tide. */
    static double bed() {
        Minecraft mc = Minecraft.getInstance();
        return Moon.bed(Yesod.time(mc.level) + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
    }

    static void air(SubmitCustomGeometryEvent event, Vec3 cam, Vec3 v, double time, float veil) {
        float light = light();
        long now = Yesod.time(Minecraft.getInstance().level);
        double tide = tide(), bed = bed();
        boolean under = cam.y < tide;
        double[] n = {Math.sin(TURN) * Math.cos(UP), Math.sin(UP), Math.cos(TURN) * Math.cos(UP)}, side = {Math.cos(TURN), 0, -Math.sin(TURN)}, up = {-Math.sin(TURN) * Math.sin(UP), Math.cos(UP), -Math.cos(TURN) * Math.sin(UP)};
        if (!under) {
            event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.GLOW, (pose, out) -> {
                Random r = new Random(9);
                for (int k = 0; k < 420; k++) {
                    double a = r.nextDouble() * Math.PI * 2, h = Math.asin(r.nextDouble() * 1.25 - 0.25), big = 0.3 + 0.7 * Math.pow(r.nextDouble(), 5);
                    float own = (float) ((0.25 + 0.5 * r.nextDouble()) * (1.1 - light * 0.75)) * veil;
                    AbyssSky.sprite(pose, out, Math.cos(a) * Math.cos(h) * FAR * 1.01, Math.sin(h) * FAR * 1.01, Math.sin(a) * Math.cos(h) * FAR * 1.01, big, 206, 204, 255, own);
                }
                AbyssSky.halo(pose, out, n[0] * FAR, n[1] * FAR, n[2] * FAR, BIG * 3.4, 116, 112, 190, (0.05f + 0.3f * light) * veil);
                AbyssSky.halo(pose, out, n[0] * FAR, n[1] * FAR, n[2] * FAR, BIG * 1.7, 170, 170, 230, (0.05f + 0.3f * light) * veil);
            });
            // After its own light, or that would wash the seas out of it.
            event.getSubmitNodeCollector().order(1).submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (pose, out) -> {
                int phase = Moon.phase(now);
                float turning = Math.clamp(1 - Moon.left(now) / (float) Moon.TURNING, 0, 1);
                double big = BIG * (1 + (LARGER - 1) * wrong);
                for (int k = 0; k < 2; k++) {
                    float a = k == 0 ? veil : veil * turning;
                    if (a <= 0) continue;
                    if (wrong < 1) disc(pose, out, face(phase + k & 7), big, n, side, up, a);
                    if (wrong > 0) disc(pose, out, blank(phase + k & 7), big, n, side, up, a * wrong);
                }
            });
        }
        event.getSubmitNodeCollector().order(2).submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (pose, out) -> sea(pose, out, v, (cam.y < bed ? bed : tide) - cam.y, time, light, veil, n));
        if (!under && light > 0.6f) event.getSubmitNodeCollector().order(2).submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (pose, out) -> humps(pose, out, tide - cam.y, now + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false), veil * Math.clamp((light - 0.6f) * 5, 0, 1)));
        event.getSubmitNodeCollector().order(2).submitCustomGeometry(event.getPoseStack(), AbyssSky.GLOW, (pose, out) -> {
            AbyssSky.camps(pose, out, v, veil);
            if (!under) glitter(pose, out, v, tide - cam.y, time, light * veil);
        });
    }

    private static void disc(PoseStack.Pose pose, VertexConsumer out, List<Run> runs, double big, double[] n, double[] side, double[] up, float a) {
        double s = big * 2 / 64;
        for (Run r : runs) {
            double x0 = r.x0 * s - big, x1 = r.x1 * s - big, y0 = big - r.y * s, y1 = y0 - s;
            for (double[] c : new double[][] {{x0, y0}, {x0, y1}, {x1, y1}, {x1, y0}})
                AbyssSky.vertex(pose, out, n[0] * FAR + side[0] * -c[0] + up[0] * c[1], n[1] * FAR + side[1] * -c[0] + up[1] * c[1], n[2] * FAR + side[2] * -c[0] + up[2] * c[1], r.colour >> 16 & 255, r.colour >> 8 & 255, r.colour & 255, a);
        }
    }

    // ---- The tide ----

    private static final int CELL = 10, REACH = 15;

    private static double swell(double x, double z, double time) {
        return Math.sin(x * 0.045 + time * 0.021) * 0.45 + Math.sin(z * 0.06 - time * 0.017 + x * 0.02) * 0.4;
    }

    /** Flat silver, a little uneven, that thins out into the haze. */
    private static void sea(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double y, double time, float light, float veil, double[] moon) {
        if (Math.abs(y) > 260) return;
        long cx = (long) Math.floor(v.x / CELL), cz = (long) Math.floor(v.z / CELL);
        boolean under = y > 0;
        for (int i = -REACH; i < REACH; i++) for (int j = -REACH; j < REACH; j++) {
            for (int c = 0; c < 4; c++) {
                long gx = cx + i + (under ? c == 1 || c == 2 ? 0 : 1 : c == 1 || c == 2 ? 1 : 0), gz = cz + j + (c >= 2 ? 1 : 0);
                double wx = gx * (double) CELL, wz = gz * (double) CELL, x = wx - v.x, z = wz - v.z, d = Math.sqrt(x * x + z * z);
                float a = (float) Math.clamp((CELL * (REACH - 1) - d) / 60, 0, 1) * (under ? 0.5f : 0.9f) * veil;
                double shade = 0.42 + 0.5 * light + swell(wx + 40, wz - 13, time * 1.3) * 0.07 + (AbyssNoise.at(wx / 34 + time * 0.0016, wz / 34) - 0.5) * 0.2;
                AbyssSky.vertex(pose, out, x, y + swell(wx, wz, time), z, (int) Math.clamp(148 * shade, 0, 255), (int) Math.clamp(152 * shade, 0, 255), (int) Math.clamp(190 * shade, 0, 255), a);
            }
        }
    }

    /** How often it goes by, how long it takes, and how far off it always is. */
    private static final double PASSES = 1500, TAKES = 620, OFF = 128;

    /** Something out there, when the tide's up. It never comes nearer. */
    private static void humps(PoseStack.Pose pose, VertexConsumer out, double y, double time, float a) {
        long pass = (long) Math.floor(time / PASSES);
        double t = (time - pass * PASSES) / TAKES;
        if (t > 1.25 || a <= 0) return;
        double turn = (pass * 2.399963) % (Math.PI * 2), dx = Math.cos(turn), dz = Math.sin(turn), along = (t - 0.5) * 150;
        for (int k = 0; k < 6; k++) {
            // Each comes up, goes over and goes under, where the one before it did.
            double s = along - k * 17, rise = Math.sin(time * 0.02 - k * 1.1), high = (9 - k * 0.9) * rise, wide = 9.5 - k * 0.8, shown = Math.clamp(1.6 - Math.abs(s) / 60, 0, 1);
            if (high <= 0 || shown <= 0) continue;
            int n = 14;
            for (int i = 0; i < n; i++) {
                double p = i / (double) n * 2 - 1, q = (i + 1) / (double) n * 2 - 1, h0 = Math.sqrt(1 - p * p) * high, h1 = Math.sqrt(1 - q * q) * high, w0 = Math.sqrt(1 - p * p) * 3, w1 = Math.sqrt(1 - q * q) * 3;
                for (int side = -1; side <= 1; side += 2) {
                    double[][] c = {{s + p * wide, 0, OFF + side * w0}, {s + p * wide, h0, OFF}, {s + q * wide, h1, OFF}, {s + q * wide, 0, OFF + side * w1}};
                    for (int f = 0; f < 2; f++) for (int m = 0; m < 4; m++) {
                        double[] v = c[f == 0 ? m : 3 - m];
                        AbyssSky.vertex(pose, out, dx * v[2] - dz * v[0], y - 0.5 + v[1], dz * v[2] + dx * v[0], v[1] > 0 ? 62 : 26, v[1] > 0 ? 60 : 24, v[1] > 0 ? 92 : 40, (float) (a * shown));
                    }
                }
            }
        }
    }

    /** The Moon's road on it. */
    private static void glitter(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double y, double time, float a) {
        if (y > -2 || y < -160 || a <= 0) return;
        Random r = new Random(31);
        for (int k = 0; k < 220; k++) {
            double d = 14 + r.nextDouble() * 150, off = (r.nextDouble() - 0.5) * (6 + d * 0.22), own = r.nextDouble() * 60;
            double x = Math.sin(TURN) * d + Math.cos(TURN) * off, z = Math.cos(TURN) * d - Math.sin(TURN) * off;
            float on = (float) Math.pow(0.5 + 0.5 * Math.sin(time * (0.05 + 0.04 * r.nextDouble()) + own), 5) * a * (float) Math.clamp((165 - d) / 60, 0, 1);
            if (on < 0.02f) continue;
            double w = 0.5 + r.nextDouble() * 1.3, h = y + swell(x + v.x, z + v.z, time) + 0.08;
            AbyssSky.vertex(pose, out, x - Math.cos(TURN) * w, h, z + Math.sin(TURN) * w, 214, 218, 255, on);
            AbyssSky.vertex(pose, out, x - Math.sin(TURN) * 0.22, h, z - Math.cos(TURN) * 0.22, 214, 218, 255, on);
            AbyssSky.vertex(pose, out, x + Math.cos(TURN) * w, h, z - Math.sin(TURN) * w, 214, 218, 255, on);
            AbyssSky.vertex(pose, out, x + Math.sin(TURN) * 0.22, h, z + Math.cos(TURN) * 0.22, 214, 218, 255, on);
        }
    }

    /** Smooth noise for the sea's shading. */
    private static final class AbyssNoise {
        static double at(double x, double z) {
            double ix = Math.floor(x), iz = Math.floor(z), fx = x - ix, fz = z - iz;
            fx = fx * fx * (3 - 2 * fx);
            fz = fz * fz * (3 - 2 * fz);
            double a = p(ix, iz), b = p(ix + 1, iz), c = p(ix, iz + 1), d = p(ix + 1, iz + 1);
            return (a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz;
        }

        private static double p(double x, double z) {
            long h = ((long) x * 73856093L ^ (long) z * 19349663L) * 0x9E3779B97F4A7C15L;
            return (h >>> 40 & 0xFFFF) / 65535.0;
        }
    }
}
