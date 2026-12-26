package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Hearts;
import darktorch.abyss.Hearts.Heart;
import darktorch.abyss.Slabs;
import darktorch.abyss.Tiferet;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** Tiferet's air: the glow of living Hearts through the haze, the black where a dead one is, the beat, and the gold dust in the light. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class TiferetSky {
    private TiferetSky() {}

    /** How far off a Heart shows, how far off it's heard, and how long its beat is. */
    private static final double SEEN = 2600, HEARD = 700, BEAT = 60;

    private static List<Heart> hearts = List.of();
    private static Vec3 lookedAt = new Vec3(0, -1e9, 0);
    private static AbyssMap lookedOn;
    /** How far into a living Heart's light the player is, how deep in a dead one's country, and how much a light in the hand helps there; all 0 to 1 and eased. */
    static float lit, black, torch;
    /** How much of the light the Doorkeeper has put out here, 0 to 1. */
    static float out;

    private static void look(AbyssMap map, Vec3 v) {
        if (map == lookedOn && v.distanceToSqr(lookedAt) < 1024) return;
        lookedOn = map;
        lookedAt = v;
        List<Heart> all = new ArrayList<>();
        long cx = (long) Math.floor(v.x / Hearts.CELL), cz = (long) Math.floor(v.z / Hearts.CELL);
        for (long x = cx - 2; x <= cx + 2; x++) for (long z = cz - 2; z <= cz + 2; z++) {
            Heart h = map.hearts.at(x, z);
            if (h.distance(v.x, v.y, v.z) < SEEN) all.add(h);
        }
        hearts = all;
    }

    /** A beat, 0 to 1: two slow swells and a rest. */
    private static float beat(Heart h, double time) {
        double t = ((time + Math.floorMod(h.hash(), 60)) % BEAT) / BEAT;
        return (float) (Math.exp(-Math.pow((t - 0.16) / 0.09, 2)) + 0.6 * Math.exp(-Math.pow((t - 0.42) / 0.11, 2)));
    }

    static void air(SubmitCustomGeometryEvent event, AbyssMap map, Vec3 v, double time, float veil) {
        look(map, v);
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.GLOW, (pose, out) -> {
            AbyssSky.camps(pose, out, v, veil);
            float haze = veil * (1 - black) * (1 - 0.85f * lit);
            for (Heart h : hearts) if (h.alive()) glow(pose, out, h, v, time, haze);
            if (lit > 0.02f) dust(pose, out, v, time, veil * lit);
        });
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (pose, out) -> {
            for (Heart h : hearts) if (!h.alive()) hole(pose, out, h, v, veil * (1 - black) * (1 - lit));
        });
    }

    /** A living Heart from outside its country: warmth in the haze, low and wide, that swells with each beat. */
    private static void glow(PoseStack.Pose pose, VertexConsumer out, Heart h, Vec3 v, double time, float veil) {
        double x = h.x() - v.x, y = h.y() + h.r() * 0.4 - v.y, z = h.z() - v.z, d = Math.sqrt(x * x + y * y + z * z);
        float a = (float) (Math.clamp((SEEN - d) / 1400, 0, 1) * Math.clamp((d - 190) / 160, 0, 1)) * veil * (0.8f + 0.2f * beat(h, time));
        if (a <= 0.005f) return;
        // Drawn within the game's far plane and scaled to look the right size.
        double k = Math.min(1, 400 / d);
        soft(pose, out, x * k, y * k, z * k, (h.r() * 5 + d * 0.16) * k, 200, 122, 44, a * 0.5f);
        soft(pose, out, x * k, y * k, z * k, (h.r() * 1.8 + d * 0.03) * k, 255, 190, 96, a * 0.5f);
    }

    /** A dead one: a place where the haze stops. */
    private static void hole(PoseStack.Pose pose, VertexConsumer out, Heart h, Vec3 v, float veil) {
        double x = h.x() - v.x, y = h.y() - v.y, z = h.z() - v.z, d = Math.sqrt(x * x + y * y + z * z), k = Math.min(1, 400 / d);
        float a = (float) (Math.clamp((SEEN - d) / 1200, 0, 1) * Math.clamp((d - 330) / 120, 0, 1)) * veil * AbyssSight.sight;
        if (a > 0.005f) soft(pose, out, x * k, y * k, z * k, 420 * k, 3, 2, 2, a);
    }

    /** A wide round glow with a soft shoulder, which the plain halo is too coarse for at this size. */
    private static void soft(PoseStack.Pose pose, VertexConsumer out, double x, double y, double z, double r, int cr, int cg, int cb, float a) {
        double d = Math.sqrt(x * x + y * y + z * z) + 1e-6, flat = Math.hypot(x, z) + 1e-6;
        double[] u = {-z / flat, 0, x / flat}, w = {-x * y / d / flat, flat / d, -z * y / d / flat};
        int rings = 7, sides = 28;
        for (int k = 0; k < rings; k++) {
            double q0 = (double) k / rings, q1 = (k + 1.0) / rings;
            float a0 = (float) (a * Math.pow(1 - q0, 2.2)), a1 = (float) (a * Math.pow(1 - q1, 2.2));
            for (int i = 0; i < sides; i++) {
                double t0 = Math.PI * 2 * i / sides, t1 = Math.PI * 2 * (i + 1) / sides;
                AbyssSky.point(pose, out, x, y, z, u, w, Math.cos(t0) * q0 * r, Math.sin(t0) * q0 * r, cr, cg, cb, a0);
                AbyssSky.point(pose, out, x, y, z, u, w, Math.cos(t0) * q1 * r, Math.sin(t0) * q1 * r, cr, cg, cb, a1);
                AbyssSky.point(pose, out, x, y, z, u, w, Math.cos(t1) * q1 * r, Math.sin(t1) * q1 * r, cr, cg, cb, a1);
                AbyssSky.point(pose, out, x, y, z, u, w, Math.cos(t1) * q0 * r, Math.sin(t1) * q0 * r, cr, cg, cb, a0);
            }
        }
    }

    /** Gold dust hanging in the light. */
    private static void dust(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double time, float veil) {
        Random r = new Random(83);
        double box = 40;
        for (int k = 0; k < 110; k++) {
            double bx = r.nextDouble() * box, by = r.nextDouble() * box, bz = r.nextDouble() * box, p = r.nextDouble() * 6.28;
            double x = wrap(bx + Math.sin(time * 0.011 + p) * 1.4 - v.x, box), y = wrap(by + time * (0.004 + r.nextDouble() * 0.008) - v.y, box), z = wrap(bz + Math.cos(time * 0.009 + p) * 1.4 - v.z, box), d = Math.sqrt(x * x + y * y + z * z);
            float a = (float) (Math.clamp((d - 1.5) / 2, 0, 1) * Math.clamp((box / 2 - d) / 6, 0, 1) * (0.2 + 0.5 * Math.max(0, Math.sin(time * 0.05 + p * 5)))) * veil;
            if (a > 0.01) AbyssSky.sprite(pose, out, x, y, z, 0.025 + (k % 3) * 0.01, 255, 214, 130, a);
        }
    }

    private static double wrap(double at, double box) {
        return at - Math.floor(at / box + 0.5) * box;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        AbyssMap map = AbyssLight.client();
        if (mc.isPaused()) return;
        if (mc.level == null || map == null || AbyssSight.slab() != AbyssMap.TIFERET) {
            lit = black = torch = out = 0;
            HallRenderers.light = 0;
            return;
        }
        HallRenderers.tick(mc);
        Vec3 v = Slabs.virtual(mc.player.getEyePosition());
        Heart near = map.hearts.nearest(v.x, v.y, v.z, HEARD);
        double d = near == null ? 1e9 : near.distance(v.x, v.y, v.z);
        float in = near == null ? 0 : (float) Math.clamp((Hearts.COUNTRY - d) / 60, 0, 1), light = near != null && near.alive() ? in * (float) (0.62 + 0.38 * Math.clamp((Hearts.COUNTRY - d) / 250, 0, 1)) : 0;
        lit += Math.clamp(light - lit, -0.03f, 0.03f);
        black += Math.clamp((near != null && !near.alive() ? in : 0) - black, -0.03f, 0.03f);
        out += Math.clamp(Tiferet.gone(mc.level.getGameTime(), mc.player.getEyePosition()) - out, -0.05f, 0.14f);
        torch += Math.clamp((Tiferet.carriesLight(mc.player) ? 1 : 0) - torch, -0.08f, 0.08f);
        if (near == null || !near.alive()) return;
        double t = (mc.level.getGameTime() + Math.floorMod(near.hash(), 60)) % BEAT;
        if (t == 7 || t == 22) {
            float loud = (float) Math.pow(Math.clamp(1 - d / HEARD, 0, 1), 1.4) * 0.55f;
            // From a little way off toward the Heart, so that you can tell which way it is.
            Vec3 way = new Vec3(near.x() - v.x, near.y() - v.y, near.z() - v.z), from = mc.player.getEyePosition().add(way.normalize().scale(Math.min(6, way.length())));
            if (loud > 0.01f) mc.level.playLocalSound(from.x, from.y, from.z, darktorch.abyss.mob.Voices.HEART_BEATS.get(), SoundSource.AMBIENT, loud * (t == 7 ? 1 : 0.7f), 0.55f, false);
        }
    }
}
