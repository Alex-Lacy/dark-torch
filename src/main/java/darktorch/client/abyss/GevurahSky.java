package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Gevurah;
import darktorch.abyss.Slabs;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** Gevurah's air: cinders everywhere, sparks climbing over every pool of lava, and the jets that come out of the ground. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class GevurahSky {
    private GevurahSky() {}

    /** How far off thermals and fumaroles are drawn. */
    private static final double SEEN = 300, NEAR = 40;

    private static List<AbyssMap.Thermal> thermals = List.of();
    private static List<AbyssMap.Fumarole> fumaroles = List.of();
    private static Vec3 lookedAt = new Vec3(0, -1e9, 0);
    private static AbyssMap lookedOn;

    private static void look(AbyssMap map, Vec3 v) {
        if (map == lookedOn && v.distanceToSqr(lookedAt) < 64) return;
        lookedOn = map;
        lookedAt = v;
        thermals = map.thermals(AbyssMap.GEVURAH, v.x, v.y, v.z, SEEN);
        List<AbyssMap.Fumarole> all = new ArrayList<>();
        for (AbyssMap.Island i : map.islands(AbyssMap.GEVURAH, v.x - NEAR, v.z - NEAR, v.x + NEAR, v.z + NEAR, v.y - NEAR, v.y + NEAR)) all.addAll(AbyssMap.fumaroles(i));
        fumaroles = all;
        hatch(map, v);
    }

    static void air(SubmitCustomGeometryEvent event, AbyssMap map, Vec3 v, double time, float veil) {
        look(map, v);
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.GLOW, (pose, out) -> {
            AbyssSky.camps(pose, out, v, veil);
            for (AbyssMap.Thermal t : thermals) thermal(pose, out, t, v, time, veil);
            for (AbyssMap.Fumarole f : fumaroles) {
                if (f.heat(time) != AbyssMap.Heat.JET) continue;
                jet(pose, out, f.x() + 0.5 - v.x, f.y() + 0.9 - v.y, f.z() + 0.5 - v.z, 0.34, AbyssMap.SPIT, time, f.hash(), veil);
            }
            cinders(pose, out, v, time, veil);
            for (Moth m : moths) moth(pose, out, m, v, time, veil);
        });
    }

    /** The glow on the pool, which shows from far off, and sparks winding up the column over it. */
    private static void thermal(PoseStack.Pose pose, VertexConsumer out, AbyssMap.Thermal t, Vec3 v, double time, float veil) {
        double x = t.x() - v.x, y = t.y() - v.y, z = t.z() - v.z, d = Math.sqrt(x * x + y * y + z * z);
        float a = (float) Math.clamp((SEEN - d) / 120, 0, 1) * veil;
        if (a <= 0) return;
        AbyssMap.Heat heat = t.heat(time);
        float stir = heat == AbyssMap.Heat.REST ? 0 : 1;
        // Close to, the pool shows for itself, and it would cut the glow in half.
        AbyssSky.halo(pose, out, x, y + 0.6, z, t.r() * 1.9, 210, 46, 16, a * (float) Math.clamp((d - 35) / 40, 0, 1) * (0.3f + 0.25f * stir * (float) (0.5 + 0.5 * Math.sin(time * 0.9))));
        Random r = new Random(t.hash());
        int n = (int) (t.r() * 7) + (d < 60 ? 24 : 0);
        for (int k = 0; k < n; k++) {
            double speed = 0.0035 + r.nextDouble() * 0.004, up = (time * speed + r.nextDouble()) % 1, q = Math.sqrt(r.nextDouble()) * t.r() * 0.92, turn = r.nextDouble() * Math.PI * 2 + time * 0.012 + up * 5;
            double sx = x + Math.cos(turn) * q, sy = y + up * AbyssMap.LIFT, sz = z + Math.sin(turn) * q, sd = Math.sqrt(sx * sx + sy * sy + sz * sz);
            float own = (float) (a * Math.sin(Math.min(1, up * 8) * Math.PI / 2) * (1 - up) * Math.clamp((sd - 0.6) / 2, 0, 1));
            double big = Math.max(0.045, sd * 0.0013);
            AbyssSky.sprite(pose, out, sx, sy, sz, big, 255, (int) (190 - 110 * up), 70, own);
            AbyssSky.halo(pose, out, sx, sy, sz, big * 5, 230, 70, 20, own * 0.3f);
        }
        if (heat == AbyssMap.Heat.JET) jet(pose, out, x, y - 0.4, z, AbyssMap.JET_R, AbyssMap.JET, time, t.hash(), a);
    }

    /** A column of molten stuff going up fast and falling apart at the top. */
    private static void jet(PoseStack.Pose pose, VertexConsumer out, double x, double y, double z, double wide, double high, double time, long hash, float a) {
        Random r = new Random(hash);
        int n = high > 10 ? 110 : 34;
        for (int k = 0; k < n; k++) {
            double up = (time * (high > 10 ? 0.045 : 0.09) + r.nextDouble()) % 1, turn = r.nextDouble() * Math.PI * 2 + up * 3, q = r.nextDouble() * wide * (0.55 + up * up * 1.1);
            double h = high * (1 - (1 - up) * (1 - up)), px = x + Math.cos(turn) * q, py = y + h, pz = z + Math.sin(turn) * q;
            float own = (float) (a * Math.clamp((1 - up) * 2.2, 0, 1));
            double big = wide * (0.32 + r.nextDouble() * 0.3) * (1 - up * 0.5);
            // Black crust round the edge of it and fire in the middle.
            boolean core = q < wide * 0.55;
            AbyssSky.sprite(pose, out, px, py, pz, big, core ? 255 : 120, core ? 150 - (int) (80 * up) : 22, core ? 50 : 12, own);
            AbyssSky.halo(pose, out, px, py, pz, big * 3, 230, 60, 16, own * 0.28f);
        }
    }

    /** Cinders drifting down past you on a hot wind, in every direction as far as you can make them out. */
    private static void cinders(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double time, float veil) {
        Random r = new Random(71);
        double box = 34;
        for (int k = 0; k < 130; k++) {
            double bx = r.nextDouble() * box, by = r.nextDouble() * box, bz = r.nextDouble() * box, p = r.nextDouble() * 6.28, fall = 0.018 + r.nextDouble() * 0.03;
            double x = wrap(bx + time * 0.035 + Math.sin(time * 0.03 + p) * 0.8 - v.x, box), y = wrap(by - time * fall - v.y, box), z = wrap(bz + time * 0.012 + Math.cos(time * 0.026 + p) * 0.8 - v.z, box);
            double d = Math.sqrt(x * x + y * y + z * z);
            float a = (float) (Math.clamp((d - 1.2) / 2, 0, 1) * Math.clamp((box / 2 - d) / 5, 0, 1) * (0.35 + 0.45 * Math.max(0, Math.sin(time * 0.11 + p * 3)))) * veil;
            if (a > 0.01) AbyssSky.sprite(pose, out, x, y, z, 0.03 + (k % 3) * 0.012, 255, 96 + k % 60, 40, a);
        }
    }

    /** A moth over the ground, or going up in a thermal (rise more than 0): where it keeps to, and how far from it it strays. */
    private record Moth(double x, double y, double z, double stray, double rise, double p) {}

    private static List<Moth> moths = List.of();
    /** Where there are petards nearby. Moths keep off. */
    private static List<Vec3> kegs = List.of();
    private static final double MOTHS = 36, SHY = 7;

    private static void hatch(AbyssMap map, Vec3 v) {
        List<Moth> all = new ArrayList<>();
        for (AbyssMap.Thermal t : thermals) if (Math.hypot(t.x() - v.x, t.z() - v.z) < MOTHS * 2) {
            Random r = new Random(t.hash() ^ 91);
            for (int k = 0; k < 14; k++) all.add(new Moth(t.x(), t.y(), t.z(), t.r() * (0.3 + 0.6 * r.nextDouble()), 34 + r.nextDouble() * 20, r.nextDouble() * 6.28));
        }
        for (AbyssMap.Island i : map.islands(AbyssMap.GEVURAH, v.x - MOTHS, v.z - MOTHS, v.x + MOTHS, v.z + MOTHS, v.y - MOTHS, v.y + MOTHS)) {
            if (i.kind() != AbyssMap.Kind.SCORCHED && i.kind() != AbyssMap.Kind.SLAG && i.kind() != AbyssMap.Kind.CINDER) continue;
            Random r = new Random(i.hash() ^ 92);
            // A slag island's shore has the most, so that a bare stretch of it shows.
            for (int k = 0, n = (int) (i.r() * (i.kind() == AbyssMap.Kind.SLAG ? 2.2 : 0.8)); k < n; k++) {
                double a = r.nextDouble() * Math.PI * 2, d = i.r() * 1.1 * Math.sqrt(r.nextDouble()), high = 0.7 + r.nextDouble() * 2, p = r.nextDouble() * 6.28, x = i.x() + Math.cos(a) * d, z = i.z() + Math.sin(a) * d;
                int[] g = AbyssMap.column(i, x, z);
                if (g != null) all.add(new Moth(x, g[0] + 1 + high, z, 1.4, 0, p));
            }
        }
        moths = all;
    }

    /** Two wings going, and the ember of its body. */
    private static void moth(PoseStack.Pose pose, VertexConsumer out, Moth m, Vec3 v, double time, float veil) {
        double t = time * 0.045 + m.p, x = m.x + (Math.sin(t) + 0.4 * Math.sin(t * 2.7 + m.p)) * m.stray, y = m.y + Math.sin(t * 1.9 + m.p) * 0.45, z = m.z + (Math.cos(t * 0.9 + m.p) + 0.4 * Math.sin(t * 3.1)) * m.stray, own = 1;
        if (m.rise > 0) {
            double up = (time * 0.0016 + m.p) % 1;
            y += up * m.rise;
            own = Math.sin(up * Math.PI);
        }
        x -= v.x;
        y -= v.y;
        z -= v.z;
        double d = Math.sqrt(x * x + y * y + z * z);
        float a = (float) (own * Math.clamp((MOTHS * (m.rise > 0 ? 2 : 1) - d) / 8, 0, 1) * Math.clamp((d - 1.4) / 1.6, 0, 1)) * veil;
        if (a <= 0.01) return;
        for (Vec3 k : kegs) a *= (float) Math.clamp((Math.hypot(x + v.x - k.x, z + v.z - k.z) - SHY) / 2, 0, 1);
        if (a <= 0.01) return;
        double flap = 0.02 + 0.075 * Math.abs(Math.sin(time * 0.75 + m.p * 7)) * 0.8, sx = -z / Math.max(0.1, Math.hypot(x, z)), sz = x / Math.max(0.1, Math.hypot(x, z));
        for (int side = -1; side <= 1; side += 2) AbyssSky.sprite(pose, out, x + sx * flap * side, y + 0.02, z + sz * flap * side, 0.03, 255, 150, 60, a);
        AbyssSky.sprite(pose, out, x, y, z, 0.018, 255, 226, 150, a);
        AbyssSky.halo(pose, out, x, y, z, 0.34, 240, 96, 30, a * 0.4f);
    }

    /** Looks for petards in the chunks round the player. */
    private static void sniff(Minecraft mc, Vec3 v) {
        List<Vec3> all = new ArrayList<>();
        int cx = mc.player.chunkPosition().x(), cz = mc.player.chunkPosition().z();
        double dx = mc.player.getX() - v.x, dz = mc.player.getZ() - v.z;
        for (int x = cx - 3; x <= cx + 3; x++)
            for (int z = cz - 3; z <= cz + 3; z++) {
                if (!mc.level.hasChunk(x, z)) continue;
                for (var e : mc.level.getChunk(x, z).getBlockEntities().values())
                    if (e instanceof darktorch.abyss.PetardBlock.Keg && e.getBlockState().getValue(darktorch.abyss.PetardBlock.LIVE)) all.add(new Vec3(e.getBlockPos().getX() + 0.5 - dx, e.getBlockPos().getY(), e.getBlockPos().getZ() + 0.5 - dz));
            }
        kegs = all;
    }

    private static double wrap(double at, double box) {
        return at - Math.floor(at / box + 0.5) * box;
    }

    /** Hot air lifts whoever's in it. A player's own game moves them, so it's done here. */
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        AbyssMap map = AbyssLight.client();
        if (mc.level == null || mc.isPaused() || map == null || AbyssSight.slab() != AbyssMap.GEVURAH) return;
        Vec3 v = Slabs.virtual(mc.player.position());
        if (!mc.player.isSpectator() && !mc.player.getAbilities().flying)
            for (AbyssMap.Thermal t : map.thermals(AbyssMap.GEVURAH, v.x, v.y, v.z, 1)) if (t.lifts(v.x, v.y, v.z)) {
                Gevurah.lift(mc.player);
                break;
            }
        if (mc.level.getGameTime() % 20 == 0) sniff(mc, v);
        // Whatever's about to go off boils first.
        double time = mc.level.getGameTime(), dx = mc.player.getX() - v.x, dz = mc.player.getZ() - v.z;
        var r = mc.level.getRandom();
        for (AbyssMap.Fumarole f : fumaroles) if (f.heat(time) == AbyssMap.Heat.WARN) mc.level.addParticle(ParticleTypes.LAVA, f.x() + 0.5 + dx, f.y() + 1, f.z() + 0.5 + dz, 0, 0, 0);
        for (AbyssMap.Thermal t : thermals) {
            if (t.heat(time) != AbyssMap.Heat.WARN || Math.hypot(t.x() - v.x, t.z() - v.z) > 60) continue;
            for (int k = 0; k < 5; k++) mc.level.addParticle(ParticleTypes.LAVA, t.x() + dx + (r.nextDouble() - 0.5) * 3, t.y(), t.z() + dz + (r.nextDouble() - 0.5) * 3, 0, 0, 0);
        }
    }
}
