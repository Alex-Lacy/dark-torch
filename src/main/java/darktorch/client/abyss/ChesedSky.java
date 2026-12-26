package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssNet;
import darktorch.abyss.AbyssWeather;
import darktorch.abyss.Slabs;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** Chesed's weather as you see and hear it: rain off the islands' undersides, thunderheads drifting between them, and every bolt. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ChesedSky {
    private ChesedSky() {}

    /** How far off storms and curtains of rain are drawn, and how far off rain is drawn drop by drop. */
    private static final double STORMS = 230, NEAR = 13;

    // ---- Bolts ----

    private record Flash(AbyssNet.Bolt bolt, long at, long seed) {}

    private static final int LASTS = 9;
    private static final List<Flash> BOLTS = new ArrayList<>();

    static {
        AbyssNet.draw = b -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) BOLTS.add(new Flash(b, mc.level.getGameTime(), Double.doubleToLongBits(b.x() * 31 + b.tz()) ^ mc.level.getGameTime()));
        };
    }

    /** How strongly the newest bolts light the land, 0 to 1. Bolts far off light it less, and arcs between things barely do. */
    static float flash() {
        if (BOLTS.isEmpty()) return 0;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return 0;
        double now = mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float best = 0;
        for (Flash f : BOLTS) {
            double t = (now - f.at) / LASTS, d = Math.hypot(f.bolt.tx() - mc.player.getX(), f.bolt.tz() - mc.player.getZ()), long_ = Math.abs(f.bolt.y() - f.bolt.ty());
            if (t < 0 || t >= 1 || long_ < 12) continue;
            best = Math.max(best, (float) ((1 - t) * (1 - t) * Math.clamp(1.1 - d / 110, 0, 1)));
        }
        return best * mc.options.screenEffectScale().get().floatValue();
    }

    @SubscribeEvent
    public static void bolts(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (BOLTS.isEmpty() || mc.level == null) return;
        long tick = mc.level.getGameTime();
        BOLTS.removeIf(f -> tick - f.at > LASTS || tick < f.at);
        double now = tick + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
        List<Flash> all = List.copyOf(BOLTS);
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.GLOW, (pose, out) -> {
            for (Flash f : all) {
                double t = (now - f.at) / LASTS;
                if (t >= 1) continue;
                // It flickers once on its way out.
                float a = (float) Math.clamp((1 - t) * (t > 0.3 && t < 0.45 ? 0.35 : 1.15), 0, 1);
                Vec3 from = new Vec3(f.bolt.x(), f.bolt.y(), f.bolt.z()).subtract(cam), to = new Vec3(f.bolt.tx(), f.bolt.ty(), f.bolt.tz()).subtract(cam);
                double length = from.distanceTo(to), wide = length > 12 ? 0.16 : 0.045;
                Random r = new Random(f.seed);
                fork(pose, out, r, from, to, wide, a, length > 12 ? 2 : 0);
                if (length > 12 && from.y - to.y > 8) AbyssSky.halo(pose, out, to.x, to.y + 0.5, to.z, 6, 150, 190, 255, a * 0.7f);
            }
        });
    }

    /** One jagged line, with smaller ones breaking from it. */
    private static void fork(PoseStack.Pose pose, VertexConsumer out, Random r, Vec3 from, Vec3 to, double wide, float a, int deeper) {
        double length = from.distanceTo(to);
        int n = Math.max(3, (int) (length / (length > 12 ? 3.2 : 0.8)));
        Vec3 was = from;
        for (int i = 1; i <= n; i++) {
            double sway = i == n ? 0 : Math.min(1.7, length * 0.09);
            Vec3 at = from.lerp(to, i / (double) n).add((r.nextDouble() - 0.5) * 2 * sway, (r.nextDouble() - 0.5) * sway * 0.6, (r.nextDouble() - 0.5) * 2 * sway);
            line(pose, out, was, at, wide, 235, 244, 255, a);
            line(pose, out, was, at, wide * 4.5, 90, 140, 255, a * 0.35f);
            if (deeper > 0 && i > 1 && r.nextInt(4) == 0) {
                Vec3 off = at.add((r.nextDouble() - 0.5) * 16, -4 - r.nextDouble() * 9, (r.nextDouble() - 0.5) * 16);
                fork(pose, out, r, at, off, wide * 0.5, a * 0.6f, deeper - 1);
            }
            was = at;
        }
    }

    /** A ribbon between two points, turned to face the camera at the origin. */
    static void line(PoseStack.Pose pose, VertexConsumer out, Vec3 a, Vec3 b, double wide, int cr, int cg, int cb, float alpha) {
        Vec3 side = b.subtract(a).cross(a.add(b)).normalize();
        double least = Math.max(wide, a.add(b).length() * 0.5 * 0.0011);
        for (int k = -1; k <= 1; k += 2) {
            AbyssSky.vertex(pose, out, a.x, a.y, a.z, cr, cg, cb, alpha);
            AbyssSky.vertex(pose, out, b.x, b.y, b.z, cr, cg, cb, alpha);
            AbyssSky.vertex(pose, out, b.x + side.x * least * k, b.y + side.y * least * k, b.z + side.z * least * k, cr, cg, cb, 0);
            AbyssSky.vertex(pose, out, a.x + side.x * least * k, a.y + side.y * least * k, a.z + side.z * least * k, cr, cg, cb, 0);
        }
    }

    // ---- Rain and clouds ----

    /** Everything overhead that isn't built, for one frame. */
    static void weather(SubmitCustomGeometryEvent event, AbyssMap map, Vec3 v, double time, float veil) {
        float seen = (0.12f + 0.88f * AbyssSight.sight) * veil;
        List<AbyssMap.Storm> storms = map.storms(AbyssMap.CHESED, time, v.x, v.y, v.z, STORMS);
        near(map, storms, v, time);
        float flash = flash();
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (pose, out) -> {
            for (AbyssMap.Storm s : storms) cloud(pose, out, s, v, time, seen, flash);
        });
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.GLOW, (pose, out) -> {
            AbyssSky.camps(pose, out, v, veil);
            for (AbyssMap.Storm s : storms) {
                flicker(pose, out, s, v, time, veil);
                if (s.eye() > 0) shaft(pose, out, s, v, time, seen);
                curtain(pose, out, v, s.x(), s.y() - 6, s.z(), s.eye(), s.r() * 0.92, 74, s.eye() > 0 ? 130 : 34, s.hash(), time, seen * 0.75f);
            }
            for (AbyssMap.Island i : weeping) {
                if (AbyssWeather.oily(i)) oil(pose, out, i, storms, v, time, seen);
                else curtain(pose, out, v, i.x(), i.y() - 5, i.z(), 0, i.r() * 0.8, 60, 16, i.hash(), time, seen * 0.5f);
            }
            drops(pose, out, v, time, seen);
        });
    }

    /** A bank of dark cloud, thick in the middle and torn at the edges, lit from inside when it's about to strike. */
    private static void cloud(PoseStack.Pose pose, VertexConsumer out, AbyssMap.Storm s, Vec3 v, double time, float seen, float flash) {
        double dx = s.x() - v.x, dy = s.y() - v.y, dz = s.z() - v.z, far = Math.sqrt(dx * dx + dy * dy + dz * dz);
        float a = (float) Math.clamp((STORMS + 40 - far) / 90, 0, 1) * seen;
        if (a <= 0) return;
        Random r = new Random(s.hash());
        int lit = (int) (60 * flash);
        // One with an eye is a bank all round it, highest at its inner edge, and turns.
        double hole = s.eye() / s.r();
        for (int k = 0, n = hole > 0 ? 150 : 46; k < n; k++) {
            double t = r.nextDouble() * Math.PI * 2 + time * (hole > 0 ? 0.0016 : 0.0006), q = Math.sqrt(hole * hole + (1 - hole * hole) * r.nextDouble()), out_ = q * s.r() * 0.95 + (hole > 0 ? (1 - q) * 14 : 0);
            double up = hole > 0 ? (1 - q) / (1 - hole) * 1.6 : 1 - q * q;
            double x = dx + Math.cos(t) * out_, z = dz + Math.sin(t) * out_, y = dy + up * r.nextDouble() * 17 + r.nextDouble() * 4 - 2 + Math.sin(time * 0.01 + k) * 0.6;
            double big = 13 + r.nextDouble() * 12 * (1.2 - q * 0.5), d = Math.sqrt(x * x + y * y + z * z);
            // Puffs you're inside of thin out, or the screen would be one flat colour.
            float own = (float) (a * (0.42 - 0.16 * q) * Math.clamp((d - 3) / 16, 0.15, 1));
            int shade = r.nextInt(20) + (int) Math.clamp((y - dy) * 1.6, 0, 26) + lit;
            AbyssSky.halo(pose, out, x, y, z, big, 34 + shade, 44 + shade, 62 + shade, own);
        }
    }

    /** Lightning that stays inside the cloud. */
    private static void flicker(PoseStack.Pose pose, VertexConsumer out, AbyssMap.Storm s, Vec3 v, double time, float veil) {
        long beat = (long) Math.floor(time / 11) + s.hash() % 1000;
        Random r = new Random(beat * 0x9E3779B97F4A7C15L ^ s.hash());
        if (r.nextInt(4) != 0) return;
        double t = (time / 11) % 1, a = Math.sin(t * Math.PI) * (0.5 + 0.5 * Math.sin(t * 25));
        double angle = r.nextDouble() * Math.PI * 2, far = s.eye() > 0 ? s.eye() + (0.2 + 0.6 * r.nextDouble()) * (s.r() - s.eye()) : Math.sqrt(r.nextDouble()) * s.r() * 0.7;
        double x = s.x() + Math.cos(angle) * far - v.x, y = s.y() + 4 + r.nextDouble() * 8 - v.y, z = s.z() + Math.sin(angle) * far - v.z, d = Math.sqrt(x * x + y * y + z * z);
        a *= Math.clamp((STORMS + 40 - d) / 90, 0, 1) * veil;
        AbyssSky.halo(pose, out, x, y, z, 22, 110, 150, 255, (float) (a * 0.55));
        AbyssSky.halo(pose, out, x, y, z, 8, 220, 234, 255, (float) (a * 0.5));
    }

    /** The light that comes down through a storm's eye, on what's in the middle of it. */
    private static void shaft(PoseStack.Pose pose, VertexConsumer out, AbyssMap.Storm s, Vec3 v, double time, float seen) {
        for (int k = 0; k < 7; k++) {
            double t = k * 2.4 + time * 0.0007, q = k == 0 ? 0 : 3 + k * 1.1, x = s.x() + Math.cos(t) * q - v.x, z = s.z() + Math.sin(t) * q - v.z, d = Math.hypot(x, z);
            float a = (float) (Math.clamp((d - 6) / 26, 0, 1) * Math.clamp((STORMS + 40 - d) / 90, 0, 1) * (0.17 + 0.05 * Math.sin(time * 0.013 + k * 1.9))) * seen;
            if (a < 0.004) continue;
            double wide = 4 + k % 3 * 2, sx = -z / d * wide, sz = x / d * wide, high = s.y() + 26 - v.y, low = s.y() - 45 - v.y;
            for (int half = -1; half <= 1; half += 2) {
                AbyssSky.vertex(pose, out, x, high, z, 255, 232, 184, 0);
                AbyssSky.vertex(pose, out, x + sx * half * 0.6, high, z + sz * half * 0.6, 255, 232, 184, 0);
                AbyssSky.vertex(pose, out, x + sx * half, low, z + sz * half, 255, 232, 184, 0);
                AbyssSky.vertex(pose, out, x, low, z, 255, 232, 184, a);
            }
        }
    }

    /** Rain seen from a way off: long faint streaks under whatever it's falling from. */
    private static void curtain(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double cx, double cy, double cz, double in, double r, double deep, int n, long hash, double time, float seen) {
        double flat = Math.hypot(cx - v.x, cz - v.z);
        if (flat > STORMS + r) return;
        Random random = new Random(hash);
        for (int k = 0; k < n; k++) {
            double t = random.nextDouble() * Math.PI * 2, q = Math.sqrt(in * in + (r * r - in * in) * random.nextDouble());
            double x = cx + Math.cos(t) * q - v.x, z = cz + Math.sin(t) * q - v.z, d = Math.hypot(x, z);
            double run = (time * 0.03 + random.nextDouble() * 7) % 1, long_ = deep * (0.6 + random.nextDouble() * 0.4), wide = 1.2 + random.nextDouble() * 2.6;
            float a = (float) (Math.clamp((d - 9) / 22, 0, 1) * Math.clamp((STORMS - d) / 100, 0, 1) * (0.10 + 0.05 * Math.sin(run * Math.PI * 2))) * seen;
            if (a < 0.004) continue;
            double sx = -z / d * wide, sz = x / d * wide, y = cy - v.y;
            for (int half = -1; half <= 1; half += 2) {
                AbyssSky.vertex(pose, out, x, y, z, 120, 160, 205, a);
                AbyssSky.vertex(pose, out, x + sx * half, y, z + sz * half, 120, 160, 205, 0);
                AbyssSky.vertex(pose, out, x + sx * half, y - long_, z + sz * half, 120, 160, 205, 0);
                AbyssSky.vertex(pose, out, x, y - long_, z, 120, 160, 205, 0);
            }
        }
    }

    /** Oil, seen from a way off: slow gold ropes that swing a little, each with a bright bead going down it. Nothing like rain. */
    private static void oil(PoseStack.Pose pose, VertexConsumer out, AbyssMap.Island i, List<AbyssMap.Storm> storms, Vec3 v, double time, float seen) {
        double flat = Math.hypot(i.x() - v.x, i.z() - v.z);
        if (flat > STORMS + i.r()) return;
        // It thins as a storm comes up to the island, and comes back as slowly once it's gone: a few seconds either way.
        seen *= (float) Math.clamp(AbyssWeather.clear(i, storms) / 4, 0, 1);
        if (seen < 0.01f) return;
        Random random = new Random(i.hash() ^ 77);
        for (int k = 0, n = (int) (i.r() * 1.8); k < n; k++) {
            double t = random.nextDouble() * Math.PI * 2, q = Math.sqrt(random.nextDouble()) * i.r() * 0.82, long_ = 34 + random.nextDouble() * 46, slow = random.nextDouble(), wide = 0.06 + random.nextDouble() * random.nextDouble() * 0.3;
            double x = i.x() + Math.cos(t) * q, z = i.z() + Math.sin(t) * q;
            int[] c = AbyssMap.column(i, x, z);
            if (c == null) continue;
            x -= v.x;
            z -= v.z;
            double d = Math.hypot(x, z), y = c[1] - v.y;
            float a = (float) (Math.clamp((d - 1.5) / 3, 0, 1) * Math.clamp((STORMS - d) / 100, 0, 1)) * seen;
            if (a < 0.01) continue;
            Vec3 was = new Vec3(x, y, z);
            double thickWas = wide * 1.6;
            for (int step = 1; step <= 14; step++) {
                // Thick where it leaves the stone, thin and swinging by the end, with slow swellings going down it.
                double down = step / 14.0, thick = (wide * (1.6 - down * 1.2) * (0.7 + 0.3 * Math.sin(down * 11 - time * 0.03 + slow * 30))) + 0.015;
                Vec3 at = new Vec3(x + swing(time, slow, down), y - long_ * down, z + swing(time, slow + 0.37, down));
                float up = a * (float) (1 - (step - 1) / 14.0), low = a * (float) (1 - down);
                rope(pose, out, was, at, thickWas * 2.2, thick * 2.2, 120, 66, 10, up * 0.6f, low * 0.6f);
                rope(pose, out, was, at, thickWas * 0.8, thick * 0.8, 216, 150, 44, up * 0.6f, low * 0.6f);
                was = at;
                thickWas = thick;
            }
            double run = (time * 0.004 + slow) % 1, fell = run * run;
            AbyssSky.halo(pose, out, x + swing(time, slow, fell), y - long_ * fell, z + swing(time, slow + 0.37, fell), 0.3 + d * 0.002, 246, 196, 90, a * 0.45f * (float) (1 - fell));
        }
    }

    /** Like a line, but its width and brightness run on from one piece to the next. */
    private static void rope(PoseStack.Pose pose, VertexConsumer out, Vec3 a, Vec3 b, double wa, double wb, int cr, int cg, int cb, float fa, float fb) {
        Vec3 side = b.subtract(a).cross(a.add(b)).normalize();
        for (int k = -1; k <= 1; k += 2) {
            AbyssSky.vertex(pose, out, a.x, a.y, a.z, cr, cg, cb, fa);
            AbyssSky.vertex(pose, out, b.x, b.y, b.z, cr, cg, cb, fb);
            AbyssSky.vertex(pose, out, b.x + side.x * wb * k, b.y + side.y * wb * k, b.z + side.z * wb * k, cr, cg, cb, 0);
            AbyssSky.vertex(pose, out, a.x + side.x * wa * k, a.y + side.y * wa * k, a.z + side.z * wa * k, cr, cg, cb, 0);
        }
    }

    private static double swing(double time, double own, double down) {
        return (Math.sin(time * 0.017 + own * 20 + down * 4) + 0.5 * Math.sin(time * 0.041 + own * 47 + down * 9)) * 0.7 * down * down;
    }

    /** One column near you that rain is falling in, in virtual coordinates. */
    private record Column(double x, double z, AbyssWeather.Fall fall) {}

    private static List<Column> columns = List.of();
    private static List<AbyssMap.Island> weeping = List.of();
    private static Vec3 columnsAt = Vec3.ZERO;
    private static double columnsWhen;
    private static AbyssWeather.Fall here = new AbyssWeather.Fall(AbyssWeather.Rain.NONE, 0, 0);

    /** Works out again which columns near you it's raining in, when you've moved or half a second has gone by. */
    private static void near(AbyssMap map, List<AbyssMap.Storm> storms, Vec3 v, double time) {
        if (v.distanceToSqr(columnsAt) < 1.5 && Math.abs(time - columnsWhen) < 10) return;
        columnsAt = v;
        columnsWhen = time;
        weeping = map.islands(AbyssMap.CHESED, v.x - STORMS, v.z - STORMS, v.x + STORMS, v.z + STORMS, v.y - 120, v.y + 170).stream().filter(i -> i.kind() == AbyssMap.Kind.RAIN).toList();
        var islands = map.islands(AbyssMap.CHESED, v.x - NEAR, v.z - NEAR, v.x + NEAR, v.z + NEAR, v.y - 120, v.y + 170);
        List<Column> all = new ArrayList<>();
        int cx = (int) Math.floor(v.x), cz = (int) Math.floor(v.z), n = (int) NEAR;
        for (int x = cx - n; x <= cx + n; x++)
            for (int z = cz - n; z <= cz + n; z++) {
                if ((x + z & 1) != 0 || Math.hypot(x - cx, z - cz) > NEAR) continue;
                AbyssWeather.Fall f = AbyssWeather.at(islands, storms, x + 0.5, v.y, z + 0.5);
                if (f.rain() != AbyssWeather.Rain.NONE) all.add(new Column(x + 0.5, z + 0.5, stopped(f, x, v.y, z)));
            }
        columns = all;
        here = AbyssWeather.at(islands, storms, v.x, v.y, v.z);
        under = here.rain() != AbyssWeather.Rain.NONE && stopped(here, cx, v.y, cz).to() > v.y;
    }

    /** True if there's a roof between you and the rain. */
    private static boolean under;
    /** How far overhead a roof is looked for. */
    private static final int ROOF = 60;

    /** The map knows about land and not about what's built on it, so what's really there is asked. A cloud can drift right into a building, so it looks a little over the cloud too. */
    private static AbyssWeather.Fall stopped(AbyssWeather.Fall f, int x, double y, int z) {
        var level = Minecraft.getInstance().level;
        if (level == null) return f;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos((int) Slabs.realX(AbyssMap.CHESED, x), 0, (int) Slabs.realZ(AbyssMap.CHESED, z));
        for (int k = (int) Math.floor(Math.min(f.from() + 14, y + ROOF)), low = (int) Math.max(f.to(), y - 12); k > low; k--)
            if (level.getBlockState(at.setY(k)).isSolid()) return new AbyssWeather.Fall(f.rain(), f.from(), k + 1);
        return f;
    }

    private static void drops(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double time, float seen) {
        for (Column c : columns) {
            if (c.fall.rain() == AbyssWeather.Rain.OIL) {
                gold(pose, out, c, v, time, seen);
                continue;
            }
            boolean hard = c.fall.rain() == AbyssWeather.Rain.DOWNPOUR;
            long h = ((long) c.x * 341873128712L + (long) c.z * 132897987541L) * 0x9E3779B97F4A7C15L;
            double speed = hard ? 1.25 : 0.7, span = hard ? 7 : 11, long_ = hard ? 1.5 : 0.8;
            for (int k = 0; k < (hard ? 3 : 1); k++) {
                double x = c.x + ((h >>> k * 9 & 255) / 255.0 - 0.5) * 1.8 - v.x, z = c.z + ((h >>> k * 9 + 20 & 255) / 255.0 - 0.5) * 1.8 - v.z, d = Math.hypot(x, z);
                if (d < 1.4) continue;
                float a = (float) (Math.clamp((NEAR - d) / 6, 0, 1) * (hard ? 0.34 : 0.26) * Math.clamp((d - 0.4) / 2.6, 0.25, 1)) * seen;
                double phase = Math.floorMod(h >>> k * 11 & 1023, 100) / 100.0 * span - time * speed;
                double sx = -z / d * (0.012 + d * 0.0011), sz = x / d * (0.012 + d * 0.0011);
                for (double y = Math.floor((v.y - 10 - phase) / span) * span + phase; y < v.y + 12; y += span) {
                    if (y < c.fall.to() || y + long_ > c.fall.from()) continue;
                    double at = y - v.y;
                    AbyssSky.vertex(pose, out, x - sx, at, z - sz, 170, 205, 240, a);
                    AbyssSky.vertex(pose, out, x + sx, at, z + sz, 170, 205, 240, a);
                    AbyssSky.vertex(pose, out, x + sx, at + long_, z + sz, 130, 170, 215, 0);
                    AbyssSky.vertex(pose, out, x - sx, at + long_, z - sz, 130, 170, 215, 0);
                }
            }
        }
    }

    /** Fat drops, a long way apart and in no hurry. */
    private static void gold(PoseStack.Pose pose, VertexConsumer out, Column c, Vec3 v, double time, float seen) {
        long h = ((long) c.x * 341873128712L + (long) c.z * 132897987541L) * 0x9E3779B97F4A7C15L;
        double x = c.x + ((h & 255) / 255.0 - 0.5) * 1.6 - v.x, z = c.z + ((h >>> 20 & 255) / 255.0 - 0.5) * 1.6 - v.z, d = Math.hypot(x, z);
        if (d < 1) return;
        float a = (float) (Math.clamp((NEAR - d) / 5, 0, 1) * 0.9) * seen;
        double span = 9, phase = Math.floorMod(h >>> 11 & 1023, 100) / 100.0 * span - time * 0.32;
        for (double y = Math.floor((v.y - 10 - phase) / span) * span + phase; y < v.y + 12; y += span) {
            if (y < c.fall.to() || y + 0.6 > c.fall.from()) continue;
            AbyssSky.sprite(pose, out, x, y - v.y, z, 0.05, 255, 204, 92, a);
            line(pose, out, new Vec3(x, y - v.y, z), new Vec3(x, y - v.y + 0.55, z), 0.022, 226, 160, 44, a * 0.7f);
            AbyssSky.halo(pose, out, x, y - v.y, z, 0.24, 214, 140, 30, a * 0.35f);
        }
    }

    /** Splashes on the ground, and the sound of it. */
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused() || AbyssSight.slab() != AbyssMap.CHESED || AbyssLight.client() == null) return;
        var r = mc.level.getRandom();
        for (int k = 0; k < 7 && !columns.isEmpty(); k++) {
            Column c = columns.get(r.nextInt(columns.size()));
            if (Math.abs(c.fall.to() - columnsAt.y) > 12) continue;
            boolean oil = c.fall.rain() == AbyssWeather.Rain.OIL;
            if (oil && k > 1) continue;
            mc.level.addParticle(oil ? ParticleTypes.LANDING_HONEY : ParticleTypes.RAIN, c.x + r.nextDouble() - 0.5 + Slabs.realX(AbyssMap.CHESED, 0), c.fall.to() + 0.05, c.z + r.nextDouble() - 0.5 + Slabs.realZ(AbyssMap.CHESED, 0), 0, 0, 0);
        }
        long t = mc.level.getGameTime();
        // Running is done by a player's own game, so it's stopped here.
        if (mc.player.hasEffect(darktorch.abyss.ChesedStorms.HEAVY_AIR) && !mc.player.isCreative()) mc.player.setSprinting(false);
        if (here.rain() == AbyssWeather.Rain.OIL) {
            if (t % 9 == 0) mc.level.playLocalSound(mc.player.getX() + r.nextInt(7) - 3, mc.player.getY(), mc.player.getZ() + r.nextInt(7) - 3, SoundEvents.HONEY_BLOCK_STEP, SoundSource.WEATHER, 0.22f, 0.5f + r.nextFloat() * 0.3f, false);
            return;
        }
        if (here.rain() != AbyssWeather.Rain.NONE && t % 6 == 0) {
            boolean hard = here.rain() == AbyssWeather.Rain.DOWNPOUR;
            var p = mc.player.blockPosition().offset(r.nextInt(9) - 4, 1, r.nextInt(9) - 4);
            mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, (hard ? 0.35f : 0.14f) * (under ? 0.45f : 1), hard ? 0.9f : 1.15f, false);
        }
    }
}
