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
            SHORES.clear();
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
        if (cam.y - tide < 150 && cam.y > tide - 40) {
            Minecraft mc = Minecraft.getInstance();
            look(mc.level, net.minecraft.util.Mth.floor(cam.x) >> 4, net.minecraft.util.Mth.floor(cam.z) >> 4, net.minecraft.util.Mth.floor(tide), (int) Math.round(v.x - cam.x), (int) Math.round(v.z - cam.z));
            if (!under) event.getSubmitNodeCollector().order(3).submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (pose, out) -> shores(pose, out, v, tide - cam.y, time, light, veil));
        }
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

    /** How big a piece of the face is close by and far off, and how many of them there are each way. The one gives way to the other between NEAR and SEEN. */
    private static final int CELL = 5, REACH = 28, WIDE = 20, WIDER = 17;
    private static final double NEAR = 95, SEEN = 135;

    private static double swell(double x, double z, double time) {
        return Math.sin(x * 0.045 + time * 0.021) * 0.45 + Math.sin(z * 0.06 - time * 0.017 + x * 0.02) * 0.4;
    }

    /** How high the face is drawn at a point: flat between the corners of its pieces, as they are. */
    private static double face(double x, double z, double time) {
        double gx = Math.floor(x / CELL) * CELL, gz = Math.floor(z / CELL) * CELL, fx = (x - gx) / CELL, fz = (z - gz) / CELL;
        double a = swell(gx, gz, time), c = swell(gx + CELL, gz + CELL, time);
        if (fx > fz) {
            double b = swell(gx + CELL, gz, time);
            return a + fx * (b - a) + fz * (c - b);
        }
        double d = swell(gx, gz + CELL, time);
        return a + fz * (d - a) + fx * (c - d);
    }

    /** Silver, darker in the troughs and bright on the side of a swell that's turned to the Moon, thinning out into the haze. */
    private static void sea(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double y, double time, float light, float veil, double[] moon) {
        if (Math.abs(y) > 260) return;
        sheet(pose, out, v, y, time, light, veil, CELL, REACH);
        if (y < 0) sheet(pose, out, v, y - 0.3, time, light, veil, WIDE, WIDER);
    }

    private static void sheet(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double y, double time, float light, float veil, int cell, int reach) {
        long cx = (long) Math.floor(v.x / cell), cz = (long) Math.floor(v.z / cell);
        boolean under = y > 0, near = cell == CELL;
        double end = cell * (reach - 1);
        for (int i = -reach; i < reach; i++) for (int j = -reach; j < reach; j++) {
            double mx = (cx + i + 0.5) * cell - v.x, mz = (cz + j + 0.5) * cell - v.z, m = Math.sqrt(mx * mx + mz * mz);
            if (m > end + cell || !near && m < NEAR - cell) continue;
            for (int c = 0; c < 4; c++) {
                long gx = cx + i + (under ? c == 1 || c == 2 ? 0 : 1 : c == 1 || c == 2 ? 1 : 0), gz = cz + j + (c >= 2 ? 1 : 0);
                double wx = gx * (double) cell, wz = gz * (double) cell, x = wx - v.x, z = wz - v.z, d = Math.sqrt(x * x + z * z);
                double shown = near ? Math.clamp((SEEN - d) / (SEEN - NEAR), 0, 1) : Math.clamp((d - NEAR) / (SEEN - NEAR), 0, 1) * Math.clamp((end - d) / 170, 0, 1);
                float a = (float) shown * (under ? 0.5f : 0.92f) * veil;
                double here = swell(wx, wz, time), to = swell(wx + Math.sin(TURN) * 3, wz + Math.cos(TURN) * 3, time);
                double shade = 0.36 + 0.46 * light + here * 0.13 + (here - to) * (0.5 + 0.9 * light) + (AbyssNoise.at(wx / 34 + time * 0.0016, wz / 34) - 0.5) * 0.24;
                AbyssSky.vertex(pose, out, x, y + here, z, (int) Math.clamp(142 * shade, 0, 255), (int) Math.clamp(152 * shade, 0, 255), (int) Math.clamp(194 * shade, 0, 255), a);
            }
        }
    }

    /** Where the sea stops against something, in one chunk at one height: x, z and which side of the stone is open, four numbers apart. */
    private record Shore(int y, int[] edges) {}

    private static final java.util.Map<Long, Shore> SHORES = new java.util.HashMap<>();
    private static final int COAST = 7, LOOKS = 14;
    private static int looked;

    private static void look(ClientLevel level, int px, int pz, int y, int shiftX, int shiftZ) {
        int across = COAST * 2 + 1;
        if (SHORES.size() > across * across * 3) SHORES.clear();
        // A few chunks a frame, round and round.
        for (int k = 0; k < LOOKS; k++, looked = (looked + 1) % (across * across)) {
            int cx = px + looked % across - COAST, cz = pz + looked / across - COAST;
            LevelChunk chunk = level.getChunkSource().getChunk(cx, cz, false);
            if (chunk == null) continue;
            var edges = new it.unimi.dsi.fastutil.ints.IntArrayList();
            LevelChunkSection in = chunk.getSection(chunk.getSectionIndex(y));
            if (!in.hasOnlyAir()) {
                var at = new net.minecraft.core.BlockPos.MutableBlockPos();
                for (int x = cx * 16; x < cx * 16 + 16; x++) for (int z = cz * 16; z < cz * 16 + 16; z++) {
                    if (in.getBlockState(x & 15, y & 15, z & 15).isAir() || !stands(level, at.set(x, y, z))) continue;
                    for (int side = 0; side < 4; side++) if (level.hasChunk(x + (side == 0 ? 1 : side == 1 ? -1 : 0) >> 4, z + (side == 2 ? 1 : side == 3 ? -1 : 0) >> 4) && !stands(level, at.set(x + (side == 0 ? 1 : side == 1 ? -1 : 0), y, z + (side == 2 ? 1 : side == 3 ? -1 : 0)))) {
                        edges.add(x + shiftX);
                        edges.add(z + shiftZ);
                        edges.add(side);
                    }
                }
            }
            SHORES.put(net.minecraft.world.level.ChunkPos.pack(cx, cz), new Shore(y, edges.toIntArray()));
        }
    }

    private static boolean stands(ClientLevel level, net.minecraft.core.BlockPos at) {
        return !level.getBlockState(at).getCollisionShape(level, at).isEmpty();
    }

    /** A bright line where it meets each island, that draws out and in, and a fainter one behind it on its way. */
    private static void shores(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double y, double time, float light, float veil) {
        double bright = 0.55 + 0.45 * light;
        int red = (int) (214 * bright), green = (int) (226 * bright), blue = (int) (255 * bright);
        for (Shore shore : SHORES.values()) for (int k = 0; k < shore.edges.length; k += 3) {
            int bx = shore.edges[k], bz = shore.edges[k + 1], side = shore.edges[k + 2];
            double mx = bx + 0.5 - v.x, mz = bz + 0.5 - v.z, d = Math.sqrt(mx * mx + mz * mz);
            float a = (float) (Math.clamp((112 - d) / 30, 0, 1) * veil);
            if (a <= 0) continue;
            int ox = side == 0 ? 1 : side == 1 ? -1 : 0, oz = side == 2 ? 1 : side == 3 ? -1 : 0;
            double ex = bx + 0.5 + ox * 0.5, ez = bz + 0.5 + oz * 0.5, tx = oz == 0 ? 0 : 0.5, tz = oz == 0 ? 0.5 : 0;
            double breath = Math.sin(time * 0.045 + bx * 0.21 + bz * 0.17), wide = 0.75 + 0.35 * breath + 0.35 * AbyssNoise.at(bx / 2.3, bz / 2.3);
            strip(pose, out, v, y, time, ex, ez, tx, tz, ox, oz, -0.25, wide * 0.45, 0.95f * a, 0.9f * a, red, green, blue);
            strip(pose, out, v, y, time, ex, ez, tx, tz, ox, oz, wide * 0.45, wide * 1.5, 0.55f * a, 0, red, green, blue);
            double come = (time * 0.011 + AbyssNoise.at(bx / 9.0, bz / 9.0) * 0.6) % 1, from = 1.3 + (1 - come) * 2.4;
            float faint = (float) (Math.sin(come * Math.PI) * 0.5) * a;
            strip(pose, out, v, y, time, ex, ez, tx, tz, ox, oz, from, from + 0.3, faint, faint * 0.4f, red, green, blue);
        }
    }

    private static void strip(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double y, double time, double ex, double ez, double tx, double tz, int ox, int oz, double in, double to, float a, float b, int red, int green, int blue) {
        double[][] c = {{ex - tx + ox * in, ez - tz + oz * in}, {ex + tx + ox * in, ez + tz + oz * in}, {ex + tx + ox * to, ez + tz + oz * to}, {ex - tx + ox * to, ez - tz + oz * to}};
        // Its top is up whichever way it runs.
        boolean turned = ox > 0 || oz < 0;
        for (int n = 0; n < 4; n++) {
            int m = turned ? 3 - n : n;
            AbyssSky.vertex(pose, out, c[m][0] - v.x, y + face(c[m][0], c[m][1], time) + 0.07, c[m][1] - v.z, red, green, blue, m < 2 ? a : b);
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
        for (int k = 0; k < 420; k++) {
            double d = 14 + r.nextDouble() * 150, off = (r.nextDouble() - 0.5) * (4 + d * 0.2), own = r.nextDouble() * 60;
            double x = Math.sin(TURN) * d + Math.cos(TURN) * off, z = Math.cos(TURN) * d - Math.sin(TURN) * off;
            float on = (float) Math.pow(0.5 + 0.5 * Math.sin(time * (0.05 + 0.04 * r.nextDouble()) + own), 3) * Math.min(1, a * 1.7f) * (float) Math.clamp((165 - d) / 60, 0, 1);
            if (on < 0.02f) continue;
            double w = 0.5 + r.nextDouble() * 1.3, h = y + face(x + v.x, z + v.z, time) + 0.1;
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
