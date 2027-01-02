package darktorch.client.abyss;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import darktorch.DarkTorchMod;
import darktorch.client.Shaders;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/**
 * What hangs in the black, drawn rather than built: Chokmah's stars, which can be seen far past the last loaded chunk,
 * with now and then one falling; and in Keter the broken Crown overhead and the motes that lead you to things.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class AbyssSky {
    private AbyssSky() {}

    /** Light added to whatever is behind it, with no fog, so a star burns through any distance. */
    private static final RenderPipeline GLOW_PIPELINE = Shaders.plain("abyss_glow")
            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING)).build();
    public static final RenderType GLOW = Shaders.type("darktorch_abyss_glow", GLOW_PIPELINE);
    private static final RenderPipeline SOLID_PIPELINE = Shaders.plain("abyss_star")
            .withDepthStencilState(new com.mojang.renderpearl.api.pipeline.DepthStencilState(com.mojang.renderpearl.api.pipeline.CompareOp.GREATER_THAN_OR_EQUAL, true)).build();
    /** Cloud: laid over what's behind it, so it can be darker than the sky it's in. */
    private static final RenderPipeline CLOUD_PIPELINE = Shaders.plain("abyss_cloud")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).build();
    public static final RenderType CLOUD = Shaders.type("darktorch_abyss_cloud", CLOUD_PIPELINE);
    static final RenderType SOLID = Shaders.type("darktorch_abyss_star", SOLID_PIPELINE);

    /** How far off a star is still drawn, and how far off one is a ball of fire and not a point of light. */
    private static final double SEEN = 1200, BALL = 300;
    /** Nothing is drawn past the game's far plane, so what's further is drawn at this distance and scaled to match. */
    private static final double REACH = 400;
    /** How far off a camp's lamp shows. */
    private static final double LAMP = 260;

    @SubscribeEvent
    public static void pipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(GLOW_PIPELINE);
        event.registerPipeline(SOLID_PIPELINE);
        event.registerPipeline(CLOUD_PIPELINE);
        Shaders.glowing(GLOW_PIPELINE, SOLID_PIPELINE, CLOUD_PIPELINE);
    }

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        int slab = AbyssSight.slab();
        AbyssMap map = AbyssLight.client();
        Minecraft mc = Minecraft.getInstance();
        if (slab < 0 || map == null) return;
        Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
        float veil = 1 - Slabs.cloud(slab, cam.y);
        if (veil <= 0) return;
        double time = mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 v = AbyssSight.virtual(cam);
        if (slab == AbyssMap.KETER) {
            event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), GLOW, (pose, out) -> {
                crown(pose, out, veil);
                motes(pose, out, map, v, time, veil);
                edges(pose, out, v, time, veil);
                home(pose, out, v, time, veil);
            });
            return;
        }
        if (slab != AbyssMap.CHOKMAH && darktorch.abyss.mob.FloorAngels.own(slab) != null) event.getSubmitNodeCollector().order(1).submitCustomGeometry(event.getPoseStack(), GLOW, (pose, out) -> wheels(pose, out, mc, cam, veil));
        if (slab == AbyssMap.BINAH) {
            look(map, slab, v);
            event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), GLOW, (pose, out) -> {
                camps(pose, out, v, veil);
                graves(pose, out, v, time, veil);
                lantern(pose, out, map, slab, v, time, veil);
                mist(pose, out, v, time, veil);
            });
            return;
        }
        if (slab == AbyssMap.DAAT) {
            look(map, slab, v);
            // After whatever stands on the Deep, or the skin of its Face would hide what it gives back.
            event.getSubmitNodeCollector().order(2).submitCustomGeometry(event.getPoseStack(), GLOW, (pose, out) -> {
                camps(pose, out, v, veil);
                lantern(pose, out, map, slab, v, time, veil);
                Mirror.draw(pose, out, v, time, veil);
            });
            return;
        }
        if (slab == AbyssMap.CHESED) {
            look(map, slab, v);
            ChesedSky.weather(event, map, v, time, veil);
            return;
        }
        if (slab == AbyssMap.GEVURAH) {
            look(map, slab, v);
            GevurahSky.air(event, map, v, time, veil);
            return;
        }
        if (slab == AbyssMap.TIFERET) {
            look(map, slab, v);
            TiferetSky.air(event, map, v, time, veil);
            return;
        }
        if (slab == AbyssMap.NETZACH) {
            look(map, slab, v);
            NetzachSky.air(event, cam, v, time, veil);
            return;
        }
        if (slab == AbyssMap.YESOD) {
            look(map, slab, v);
            YesodSky.air(event, cam, v, time, veil);
            return;
        }
        if (slab >= AbyssMap.FALL) {
            event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), GLOW, (pose, out) -> {
                MalkuthSky.fires(pose, out, map, slab, v, time);
                if (slab == AbyssMap.FALL) mouth(pose, out, darktorch.abyss.Wells.TOP - v.y);
            });
            return;
        }
        if (slab != AbyssMap.CHOKMAH) return;
        look(map, slab, v);
        // Packs don't let a glowing thing hide what's behind it, so the far side of a star would show through the near one.
        if (Shaders.on()) event.getSubmitNodeCollector().order(-1).submitCustomGeometry(event.getPoseStack(), net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(Shaders.WHITE), (pose, out) -> {
            for (AbyssMap.Star s : stars) StarSky.under(pose, out, map, s, s.x() - v.x, s.y() - v.y, s.z() - v.z, time, veil);
        });
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), SOLID, (pose, out) -> {
            for (AbyssMap.Star s : stars) if (!StarSky.body(pose, out, map, s, s.x() - v.x, s.y() - v.y, s.z() - v.z, time, veil) && Vec3.ZERO.distanceTo(new Vec3(s.x() - v.x, s.y() - v.y, s.z() - v.z)) < BALL) ball(pose, out, s, s.x() - v.x, s.y() - v.y, s.z() - v.z, time, veil);
        });
        // After every star's body, or a far one's would be drawn over the light of a nearer.
        event.getSubmitNodeCollector().order(1).submitCustomGeometry(event.getPoseStack(), GLOW, (pose, out) -> {
            for (AbyssMap.Star s : stars) if (!StarSky.glow(pose, out, map, s, s.x() - v.x, s.y() - v.y, s.z() - v.z, time, veil)) corona(pose, out, s, s.x() - v.x, s.y() - v.y, s.z() - v.z, time, veil);
            camps(pose, out, v, veil);
            wheels(pose, out, mc, cam, veil);
            firmament(pose, out, veil);
            falling(pose, out, time, veil);
        });
    }

    /** The light round every lesser Ophan, in its own colour. */
    private static void wheels(PoseStack.Pose pose, VertexConsumer out, Minecraft mc, Vec3 cam, float veil) {
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for (var e : mc.level.entitiesForRendering()) {
            if (!(e instanceof darktorch.abyss.mob.LesserOphan o) || !o.isAlive()) continue;
            Vec3 p = o.getPosition(part).add(0, o.getBbHeight() / 2, 0).subtract(cam);
            int c = o.colour();
            halo(pose, out, p.x, p.y, p.z, o.acting() ? 2.6 : 1.8, c >> 16 & 255, c >> 8 & 255, c & 255, (o.acting() ? 0.5f : 0.28f) * veil);
        }
    }

    /** The mouth of the well somebody fell down, small and round like a Moon, and smaller. */
    private static void mouth(PoseStack.Pose pose, VertexConsumer out, double up) {
        float a = (float) Math.clamp((340 - up) / 200, 0, 1);
        if (up < 1 || a <= 0) return;
        double off = Math.min(up, 90), size = off * Math.max(0.012, Math.min(0.5, 1.5 / up));
        for (int k = 0; k < 3; k++) halo(pose, out, 0, off, 0, size * 1.7, 206, 204, 236, a);
        halo(pose, out, 0, off, 0, size * 4, 150, 146, 200, a * 0.35f);
    }

    static void camps(PoseStack.Pose pose, VertexConsumer out, Vec3 v, float veil) {
        for (Lamp camp : lamps) {
            Vec3 l = camp.at;
            double d = l.distanceTo(v);
            float a = (float) (Math.clamp((d - 24) / 40, 0, 1) * Math.clamp((LAMP - d) / 60, 0, 1)) * veil;
            if (a <= 0 || !darktorch.abyss.CoveredBlock.shines(Minecraft.getInstance().level, camp.island, l)) continue;
            sprite(pose, out, l.x - v.x, l.y - v.y, l.z - v.z, Math.max(0.2, d * 0.0022), 255, 236, 180, a);
            halo(pose, out, l.x - v.x, l.y - v.y, l.z - v.z, Math.max(1.2, d * 0.016), 255, 206, 120, a * 0.45f);
        }
    }

    /** The Ferryman's lantern, which shows a long way over the water. In Da'at it swings, and no lamp that isn't there does. */
    private static void lantern(PoseStack.Pose pose, VertexConsumer out, AbyssMap map, int slab, Vec3 v, double time, float veil) {
        darktorch.abyss.Daat.Landing l = darktorch.abyss.Daat.nearest(map, slab, v.x, v.z, SEEN);
        if (l == null) return;
        Vec3 at = l.at(darktorch.abyss.Daat.BOAT + 2.6, 3.1);
        double swing = slab == AbyssMap.DAAT ? Math.sin(time * 0.07) * 0.5 : 0, d = at.distanceTo(v);
        float a = (float) (Math.clamp((d - 6) / 20, 0.25, 1) * Math.clamp((700 - d) / 300, 0, 1)) * veil;
        if (a <= 0) return;
        double x = at.x - v.x + l.dz() * swing, y = at.y - v.y, z = at.z - v.z + l.dx() * swing;
        sprite(pose, out, x, y, z, Math.max(0.05, d * 0.0024), 214, 240, 226, a);
        halo(pose, out, x, y, z, Math.max(1.6, d * 0.02), 130, 190, 168, a * 0.5f);
    }

    // ---- Binah ----

    /**
     * The asphodels of a graveyard, too far off to make out: a low patch of cold points, so that the dead can be found from across the sea.
     * Laid to rest, they are warm and don't stir, and close by there is a small light over every headstone.
     */
    private static void graves(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double time, float veil) {
        var level = Minecraft.getInstance().level;
        for (Yard yard : graves) {
            Vec3 g = yard.at;
            double d = g.distanceTo(v);
            long rested = darktorch.abyss.Graves.rested(yard.island, level.getGameTime());
            // They come up one after another, over five seconds or so.
            float warm = rested < 0 ? 0 : (float) Math.clamp(rested / 100.0, 0, 1);
            if (warm > 0 && d < NEARBY) for (int k = 0; k < yard.stones.size(); k++) {
                net.minecraft.core.BlockPos stone = yard.stones.get(k);
                float up = (float) (Math.clamp((rested - k * 3) / 40.0, 0, 1) * Math.clamp((NEARBY - d) / 30, 0, 1)) * veil;
                if (up <= 0 || !darktorch.abyss.Graves.unmarked(yard.island) && !level.getBlockState(stone).is(darktorch.abyss.AbyssBlocks.HEADSTONE.get())) continue;
                Vec3 s = darktorch.abyss.Slabs.virtual(Vec3.atCenterOf(stone));
                double x = s.x - v.x, y = s.y + 0.95 - v.y, z = s.z - v.z;
                sprite(pose, out, x, y, z, 0.07, 255, 214, 140, up);
                halo(pose, out, x, y, z, 0.62, 255, 170, 84, up * 0.42f);
            }
            float a = (float) (Math.clamp((d - 34) / 40, 0, 1) * Math.clamp((LAMP - d) / 80, 0, 1)) * veil;
            // Nothing gives an unmarked one away until it rests.
            if (darktorch.abyss.Graves.unmarked(yard.island)) a *= warm;
            if (a <= 0) continue;
            long h = Double.doubleToLongBits(g.x * 31 + g.z) * 0x9E3779B97F4A7C15L;
            for (int k = 0; k < 14; k++) {
                double t = k * 2.4 + (h >>> 20 & 63), r = 3 + k * 0.95;
                double x = g.x + Math.cos(t) * r - v.x, y = g.y + 0.6 + 1.6 * warm - v.y, z = g.z + Math.sin(t) * r - v.z;
                float own = (float) (a * (0.55 + 0.25 * (1 - warm) * Math.sin(time * 0.03 + k * 1.9) + 0.25 * warm));
                sprite(pose, out, x, y, z, Math.max(0.12, d * 0.0014) * (1 + 0.7 * warm), mix(196, 255, warm), mix(226, 208, warm), mix(214, 130, warm), own);
                halo(pose, out, x, y, z, Math.max(0.8, d * 0.01) * (1 + warm), mix(120, 255, warm), mix(170, 160, warm), mix(156, 76, warm), own * (0.22f + 0.12f * warm));
            }
        }
    }

    private static int mix(int a, int b, float t) {
        return Math.round(a + (b - a) * t);
    }

    /** How far off the lights over the headstones of a graveyard at rest are still drawn, each by itself. */
    private static final double NEARBY = 110;

    /** A graveyard that can be seen from here. */
    private record Yard(Vec3 at, AbyssMap.Island island, List<net.minecraft.core.BlockPos> stones) {}

    /** Slow banks of mist lying on the Great Sea. They thin out as you walk into them. */
    private static void mist(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double time, float veil) {
        double drift = time * 0.012;
        double above = v.y - AbyssMap.SEA_Y;
        if (above < 0 || above > 130) return;
        int cell = 26, cx = (int) Math.floor((v.x - drift) / cell), cz = (int) Math.floor(v.z / cell);
        for (int i = -5; i <= 5; i++)
            for (int j = -5; j <= 5; j++) {
                long h = ((cx + i) * 73856093L ^ (cz + j) * 19349663L) * 0x9E3779B97F4A7C15L;
                if ((h >>> 60) < 5) continue;
                double x = (cx + i + (h >>> 8 & 255) / 255.0) * cell + drift - v.x, z = (cz + j + (h >>> 16 & 255) / 255.0) * cell - v.z, y = AbyssMap.SEA_Y + 1.5 + (h >>> 24 & 3) - v.y;
                double d = Math.sqrt(x * x + y * y + z * z);
                float a = (float) (Math.clamp((d - 16) / 30, 0, 1) * Math.clamp((cell * 5 - d) / 50, 0, 1) * (0.05 + 0.02 * Math.sin(time * 0.01 + (h >>> 32 & 63)))) * veil;
                if (a > 0.003) halo(pose, out, x, y, z, 14 + (h >>> 40 & 7), 118, 134, 146, a);
            }
    }

    private static List<Yard> graves = List.of();
    private static List<AbyssMap.Star> stars = List.of();
    private record Lamp(Vec3 at, AbyssMap.Island island) {}

    private static List<Lamp> lamps = List.of();
    private static AbyssMap lookedOn;
    private static long lookedAt;

    /** What's far off, looked up again only when the camera has moved a little way. */
    static void look(AbyssMap map, int slab, Vec3 v) {
        long cell = net.minecraft.core.BlockPos.asLong((int) Math.floor(v.x / 32), (int) Math.floor(v.y / 32), (int) Math.floor(v.z / 32));
        if (map == lookedOn && cell == lookedAt) return;
        lookedOn = map;
        lookedAt = cell;
        double r = SEEN + 32, l = LAMP + 32;
        stars = map.stars(slab, v.x - r, v.y - r, v.z - r, v.x + r, v.y + r, v.z + r);
        var near = map.islands(slab, v.x - l, v.z - l, v.x + l, v.z + l, v.y - l, v.y + l);
        graves = near.stream().filter(i -> i.kind() == AbyssMap.Kind.GRAVEYARD).map(i -> new Yard(new Vec3(i.x(), i.y(), i.z()), i, darktorch.abyss.Graves.stones(i))).toList();
        lamps = near.stream().filter(i -> i.kind() == AbyssMap.Kind.CAMP || i.kind() == AbyssMap.Kind.DOUBT_CAMP)
                .map(i -> new Lamp(new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + (i.kind() == AbyssMap.Kind.CAMP ? 1.5 : 3.4), Math.floor(i.z()) + 0.5), i)).toList();
    }

    // ---- Stars ----

    static float fade(double d) {
        return (float) Math.clamp((SEEN - d) / 500, 0, 1);
    }

    /** Whether a place on a ball, by turns down from the top and round, is on the side away from you, by more than a little. Shader packs would show it through the near side. Nothing is if you're inside. */
    static boolean behind(double x, double y, double z, double r, double down, double round, double slack) {
        if (x * x + y * y + z * z < r * r * 1.02) return false;
        double nx = Math.sin(down) * Math.cos(round), ny = Math.cos(down), nz = Math.sin(down) * Math.sin(round), ax = x + nx * r, ay = y + ny * r, az = z + nz * r;
        return nx * ax + ny * ay + nz * az > slack * Math.sqrt(ax * ax + ay * ay + az * az);
    }

    /** The star itself: a slowly turning ball of fire in square cells, hot white in the middle of each and orange between. */
    private static void ball(PoseStack.Pose pose, VertexConsumer out, AbyssMap.Star s, double x, double y, double z, double time, float veil) {
        double d = Math.sqrt(x * x + y * y + z * z);
        float a = fade(d) * veil;
        if (a <= 0) return;
        float flare = s.flare(time);
        double r = s.r() * (1 + flare * 0.25 + Math.sin(time * 0.05 + s.hash() % 100) * 0.015), spin = time * 0.004;
        int bands = 18, around = 32;
        for (int i = 0; i < bands; i++) {
            double p0 = Math.PI * i / bands, p1 = Math.PI * (i + 1) / bands;
            for (int j = 0; j < around; j++) {
                double t0 = Math.PI * 2 * j / around + spin, t1 = Math.PI * 2 * (j + 1) / around + spin;
                if (behind(x, y, z, r, (p0 + p1) / 2, (t0 + t1) / 2, 0.2)) continue;
                // Cells of fire that churn: a different heat in each square, drifting through its neighbours'.
                double heat = 0.5 + 0.25 * Math.sin(i * 1.7 + j * 0.9 + time * 0.031 + s.hash() % 7) + 0.25 * Math.sin(i * -0.8 + j * 2.3 - time * 0.047);
                heat = Math.floor(Math.clamp(heat + flare * 0.5, 0, 1) * 5) / 5;
                int cr = 255, cg = (int) (120 + 128 * heat), cb = (int) (24 + 176 * heat * heat);
                quad(pose, out, cr, cg, cb, (int) (255 * a),
                        x + r * Math.sin(p0) * Math.cos(t0), y + r * Math.cos(p0), z + r * Math.sin(p0) * Math.sin(t0),
                        x + r * Math.sin(p0) * Math.cos(t1), y + r * Math.cos(p0), z + r * Math.sin(p0) * Math.sin(t1),
                        x + r * Math.sin(p1) * Math.cos(t1), y + r * Math.cos(p1), z + r * Math.sin(p1) * Math.sin(t1),
                        x + r * Math.sin(p1) * Math.cos(t0), y + r * Math.cos(p1), z + r * Math.sin(p1) * Math.sin(t0));
            }
        }
    }

    /** Its glow, facing you: a tight hot rim, then a wide soft fall-off with slow rays, all of it swelling in a flare. */
    private static void corona(PoseStack.Pose pose, VertexConsumer out, AbyssMap.Star s, double x, double y, double z, double time, float veil) {
        double d = Math.sqrt(x * x + y * y + z * z);
        float a = fade(d) * veil;
        if (a <= 0 || d < 0.01) return;
        float flare = s.flare(time);
        double[] n = {x / d, y / d, z / d}, u = side(n), w = cross(n, u);
        double r = s.r();
        if (d > REACH) {
            double k = REACH / d;
            x *= k;
            y *= k;
            z *= k;
            r *= k;
            d = REACH;
        }
        // Far off, a star keeps a least size on screen, so it's a point of light and not a speck that flickers out.
        double least = d * 0.0045, far = Math.sqrt(x * x + y * y + z * z) >= REACH ? 1 : Math.clamp((d - 160) / (BALL - 160), 0, 1);
        r = Math.max(r, least);
        if (far > 0) {
            // Its heart is white from a long way off; the fire round it is only seen close to.
            halo(pose, out, x, y, z, r * 2.4, 236, 240, 255, (float) (a * far));
            sprite(pose, out, x, y, z, r * 0.7, 255, 252, 244, (float) (a * far));
        }
        if (d >= REACH) {
            halo(pose, out, x, y, z, r * (5 + flare * 8), 255, 170, 90, (0.35f + flare * 0.5f) * a);
            return;
        }
        disc(pose, out, x, y, z, u, w, r * 0.9, r * (1.5 + flare * 0.6), time, s.hash(), 255, 190, 90, 0.75f * a, 0);
        disc(pose, out, x, y, z, u, w, r * 0.9, r * (3.4 + flare * 5), time, s.hash() + 1, 255, 120, 40, (0.45f + flare * 0.4f) * a, 0.35);
        disc(pose, out, x, y, z, u, w, r * 0.9, r * (7 + flare * 9), time, s.hash() + 2, 190, 60, 24, (0.2f + flare * 0.25f) * a, 0.2);
    }

    static void disc(PoseStack.Pose pose, VertexConsumer out, double x, double y, double z, double[] u, double[] w, double r0, double r1, double time, long hash, int cr, int cg, int cb, float a, double rays) {
        int n = 40;
        for (int i = 0; i < n; i++) {
            double t0 = Math.PI * 2 * i / n, t1 = Math.PI * 2 * (i + 1) / n;
            double k0 = r0 + (r1 - r0) * (1 - rays * ray(i, time, hash)), k1 = r0 + (r1 - r0) * (1 - rays * ray((i + 1) % n, time, hash));
            double c0 = Math.cos(t0), s0 = Math.sin(t0), c1 = Math.cos(t1), s1 = Math.sin(t1);
            // Two rings of quads, so the light falls away on a curve and not in a straight line.
            for (int step = 0; step < 2; step++) {
                double in = step == 0 ? 0 : 0.35, to = step == 0 ? 0.35 : 1;
                float ai = step == 0 ? a : a * 0.32f, ao = step == 0 ? a * 0.32f : 0;
                double i0 = r0 + (k0 - r0) * in, o0 = r0 + (k0 - r0) * to, i1 = r0 + (k1 - r0) * in, o1 = r0 + (k1 - r0) * to;
                point(pose, out, x, y, z, u, w, c0 * i0, s0 * i0, cr, cg, cb, ai);
                point(pose, out, x, y, z, u, w, c0 * o0, s0 * o0, cr, cg, cb, ao);
                point(pose, out, x, y, z, u, w, c1 * o1, s1 * o1, cr, cg, cb, ao);
                point(pose, out, x, y, z, u, w, c1 * i1, s1 * i1, cr, cg, cb, ai);
            }
        }
    }

    private static double ray(int i, double time, long hash) {
        return 0.5 + 0.5 * Math.sin(i * 2.4 + time * 0.013 + hash % 13) * Math.sin(i * 0.9 - time * 0.021);
    }

    /** The fixed stars, too far off to burn: small, cold and steady, with a pale river of them across the sky and lines drawn between a few. */
    private static void firmament(PoseStack.Pose pose, VertexConsumer out, float veil) {
        var r = net.minecraft.util.RandomSource.create(7);
        double far = REACH * 0.95;
        for (int k = 0; k < 900; k++) {
            boolean river = k < 520;
            double a = r.nextDouble() * Math.PI * 2, up = river ? r.nextGaussian() * 0.1 : Math.asin(r.nextDouble() * 2 - 1), c = Math.cos(up);
            double x = Math.cos(a) * c, y = Math.sin(up), z = Math.sin(a) * c, big = 0.35 + 0.75 * Math.pow(r.nextDouble(), 6);
            if (river) {
                double t = y * 0.55 + x * 0.83;
                x = x * 0.55 - y * 0.83;
                y = t;
            }
            sprite(pose, out, x * far, y * far, z * far, big, 190 + r.nextInt(60), 208 + r.nextInt(40), 255, (float) (0.25 + 0.6 * r.nextDouble()) * veil);
            if (river && k % 6 == 0) halo(pose, out, x * far, y * far, z * far, 34 + r.nextInt(30), 70, 96, 190, 0.075f * veil);
        }
        // Constellations: long straight lines that turn at sharp corners, as the Tree does here. OddShapes.STARS copies three of them.
        for (int k = 0; k < 9; k++) {
            double a = k * 2.4 + r.nextDouble(), up = 0.15 + r.nextDouble() * 0.9, turn = r.nextDouble() * 6.28;
            double[] was = null;
            for (int n = 0; n < 6; n++) {
                double[] at = {Math.cos(a) * Math.cos(up) * far, Math.sin(up) * far, Math.sin(a) * Math.cos(up) * far};
                sprite(pose, out, at[0], at[1], at[2], 1.5, 226, 236, 255, 0.95f * veil);
                halo(pose, out, at[0], at[1], at[2], 7, 120, 160, 255, 0.4f * veil);
                if (was != null) ChesedSky.line(pose, out, new Vec3(was[0], was[1], was[2]), new Vec3(at[0], at[1], at[2]), 0.22, 130, 160, 235, 0.38f * veil);
                was = at;
                turn += (r.nextDouble() - 0.5) * 3.4;
                double go = 0.08 + r.nextDouble() * 0.1;
                a += Math.cos(turn) * go / Math.max(0.4, Math.cos(up));
                up = Math.clamp(up + Math.sin(turn) * go, -0.2, 1.3);
            }
        }
    }

    /** Every ten seconds or so one falls, far off: a streak that starts bright and dies on the way down. */
    private static void falling(PoseStack.Pose pose, VertexConsumer out, double time, float veil) {
        long when = (long) Math.floor(time / 200);
        double t = (time - when * 200) / 34;
        if (t >= 1) return;
        long h = when * 0x9E3779B97F4A7C15L;
        double a = (h >>> 12 & 0xFFFF) / 65535.0 * Math.PI * 2, up = 60 + (h >>> 30 & 0xFF), across = ((h >>> 40 & 0xFF) / 255.0 - 0.5) * 1.2;
        double[] at = {Math.cos(a) * 330, up - t * 190, Math.sin(a) * 330}, dir = {-Math.sin(a) * across, -1, Math.cos(a) * across};
        at[0] += dir[0] * t * 190;
        at[2] += dir[2] * t * 190;
        double tail = 46, wide = 0.7;
        double[] w = {-Math.sin(a) * wide, 0, Math.cos(a) * wide};
        float k = (float) (Math.sin(Math.min(1, t * 4) * Math.PI / 2) * (1 - t)) * veil;
        vertex(pose, out, at[0] - w[0], at[1], at[2] - w[2], 235, 240, 255, k);
        vertex(pose, out, at[0] + w[0], at[1], at[2] + w[2], 235, 240, 255, k);
        vertex(pose, out, at[0] - dir[0] * tail, at[1] + tail, at[2] - dir[2] * tail, 160, 180, 255, 0);
        vertex(pose, out, at[0] - dir[0] * tail, at[1] + tail, at[2] - dir[2] * tail, 160, 180, 255, 0);
    }

    // ---- Keter ----

    /** The Crown itself: one vast ring, tilted and broken, too far up to ever reach. */
    private static void crown(PoseStack.Pose pose, VertexConsumer out, float veil) {
        double r = 300, tilt = Math.toRadians(24);
        int n = 180;
        for (int band = 0; band < 3; band++) {
            double in = r - 9 + band * 7, to = in + (band == 1 ? 6 : 1.4);
            float a = (band == 1 ? 0.16f : 0.42f) * veil;
            for (int i = 0; i < n; i++) {
                // Three pieces are left of it, each with a crumbled end.
                double g = i / (double) n;
                double keep = g < 0.34 ? 1 : g < 0.42 ? 0 : g < 0.63 ? 1 : g < 0.72 ? 0 : g < 0.93 ? 1 : 0;
                if (keep == 0 || band == 2 && Math.sin(i * 1.3) * Math.sin(i * 0.37) > 0.35) continue;
                double t0 = Math.PI * 2 * i / n, t1 = Math.PI * 2 * (i + 1) / n;
                sky(pose, out, in, t0, tilt, a);
                sky(pose, out, to, t0, tilt, a);
                sky(pose, out, to, t1, tilt, a);
                sky(pose, out, in, t1, tilt, a);
            }
        }
    }

    private static void sky(PoseStack.Pose pose, VertexConsumer out, double r, double t, double tilt, float a) {
        double x = Math.cos(t) * r, z = Math.sin(t) * r;
        vertex(pose, out, x * Math.cos(tilt) + 60, 235 + x * Math.sin(tilt), z - 70, 246, 226, 178, a);
    }

    private static List<AbyssMap.Arc> shards = List.of();
    /** What the motes are drawn to: the middle of each halo shard, and the one place a broken ring closes from. */
    private static List<Vec3> drawn = List.of();
    private static long shardsAt = Long.MIN_VALUE;

    /** Loose groups of dim points, each drifting toward the nearest halo shard, or to where one should stand. They part round you and close up again. */
    private static void motes(PoseStack.Pose pose, VertexConsumer out, AbyssMap map, Vec3 v, double time, float veil) {
        long cell = (long) Math.floor(v.x / 64) * 73856093L ^ (long) Math.floor(v.z / 64) * 19349663L;
        if (cell != shardsAt) {
            shardsAt = cell;
            var near = map.islands(AbyssMap.KETER, v.x - 230, v.z - 230, v.x + 230, v.z + 230, v.y - 200, v.y + 200);
            shards = map.shards(AbyssMap.KETER, v.x - 230, v.z - 230, v.x + 230, v.z + 230, near);
            drawn = java.util.stream.Stream.concat(shards.stream().map(a -> {
                double mid = (a.from() + a.to()) / 2;
                return new Vec3(a.x() + a.r() * (a.u()[0] * Math.cos(mid) + a.v()[0] * Math.sin(mid)), a.y() + a.r() * (a.u()[1] * Math.cos(mid) + a.v()[1] * Math.sin(mid)), a.z() + a.r() * (a.u()[2] * Math.cos(mid) + a.v()[2] * Math.sin(mid)));
            }), near.stream().map(darktorch.abyss.KeterGames::stand).filter(java.util.Objects::nonNull)).toList();
        }
        int size = 28;
        for (long cx = (long) Math.floor(v.x / size) - 2; cx <= (long) Math.floor(v.x / size) + 2; cx++)
            for (long cy = (long) Math.floor(v.y / size) - 1; cy <= (long) Math.floor(v.y / size) + 1; cy++)
                for (long cz = (long) Math.floor(v.z / size) - 2; cz <= (long) Math.floor(v.z / size) + 2; cz++) {
                    long h = (cx * 341873128712L + cy * 132897987541L + cz * 42317861L) * 0x9E3779B97F4A7C15L;
                    h ^= h >>> 31;
                    if ((h & 7) > 2) continue;
                    // A group lives a minute: it gathers, drifts the way it's drawn, and thins out.
                    double life = ((time + (h >>> 8 & 1023)) % 1200) / 1200, show = Math.sin(life * Math.PI);
                    double gx = (cx + 0.5) * size, gy = (cy + 0.5) * size, gz = (cz + 0.5) * size;
                    Vec3 to = null;
                    double least = 180 * 180;
                    for (Vec3 a : drawn) {
                        double d = a.distanceToSqr(gx, gy, gz);
                        if (d < least) {
                            least = d;
                            to = a;
                        }
                    }
                    if (to != null) {
                        double d = Math.sqrt(least) + 0.01, go = Math.min(d, 26) * life / d;
                        gx += (to.x - gx) * go;
                        gy += (to.y - gy) * go;
                        gz += (to.z - gz) * go;
                    }
                    int count = 5 + (int) (h >>> 20 & 7);
                    for (int k = 0; k < count; k++) {
                        double p = k * 2.4 + (h >>> 24 & 63), sp = 0.012 + k % 3 * 0.004;
                        double x = gx + Math.sin(time * sp + p) * (2 + k % 4) - v.x, y = gy + Math.sin(time * sp * 0.7 + p * 1.7) * 2.2 - v.y, z = gz + Math.cos(time * sp * 0.9 + p) * (2 + k % 5) - v.z;
                        double d = Math.sqrt(x * x + y * y + z * z);
                        if (d < 6) {
                            double push = 1 + (6 - d) / Math.max(0.6, d);
                            x *= push;
                            y *= push;
                            z *= push;
                        }
                        float a = (float) (show * (0.55 + 0.35 * Math.sin(time * 0.06 + p))) * veil;
                        sprite(pose, out, x, y, z, 0.05, 250, 244, 225, a);
                        halo(pose, out, x, y, z, 0.3, 230, 214, 170, a * 0.4f);
                    }
                }
    }

    /** A soft round glow facing you. */
    public static void halo(PoseStack.Pose pose, VertexConsumer out, double x, double y, double z, double r, int cr, int cg, int cb, float a) {
        double d = Math.sqrt(x * x + y * y + z * z) + 1e-6;
        double[] n = {x / d, y / d, z / d}, u = side(n), w = cross(n, u);
        for (int i = 0; i < 8; i += 2) {
            double t0 = Math.PI * i / 4, t1 = t0 + Math.PI / 4, t2 = t1 + Math.PI / 4;
            point(pose, out, x, y, z, u, w, 0, 0, cr, cg, cb, a);
            point(pose, out, x, y, z, u, w, Math.cos(t0) * r, Math.sin(t0) * r, cr, cg, cb, 0);
            point(pose, out, x, y, z, u, w, Math.cos(t1) * r, Math.sin(t1) * r, cr, cg, cb, 0);
            point(pose, out, x, y, z, u, w, Math.cos(t2) * r, Math.sin(t2) * r, cr, cg, cb, 0);
        }
    }

    /** How far off the light over a ring can be seen, and how high it stands. */
    private static final double HOME_SEEN = 300, HOME_TALL = 56;

    /** A thin light stands over every ring that leads home, and climbs. It's for whoever is in the dark there; to dark sight it's faint. */
    private static void home(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double time, float veil) {
        for (var ring : darktorch.abyss.AbyssGates.ways) {
            Vec3 at = AbyssSight.virtual(Vec3.atBottomCenterOf(ring.above()));
            double x = at.x - v.x, y = at.y - v.y, z = at.z - v.z, d = Math.hypot(x, z), far = Math.hypot(d, Math.max(0, Math.abs(y + HOME_TALL / 2) - HOME_TALL / 2));
            if (far > HOME_SEEN) continue;
            // From inside the ring it would be a wall across the view.
            double a = veil * Math.clamp((HOME_SEEN - far) / 60, 0, 1) * Math.clamp((d - 3) / 9, 0, 1) * (1 - 0.6 * AbyssSight.sight);
            if (a <= 0) continue;
            double ux = -z / d, uz = x / d;
            for (int k = 0; k < 2; k++) {
                double wide = (k == 0 ? 0.16 : 1.3) + d * (k == 0 ? 0.0016 : 0.006);
                float strong = (float) (a * (k == 0 ? 0.75 : 0.16));
                for (int i = 0; i < 8; i++) {
                    double y0 = HOME_TALL * i / 8, y1 = HOME_TALL * (i + 1) / 8;
                    float s0 = strong * (1 - i / 8f), s1 = strong * (1 - (i + 1) / 8f);
                    for (int side = -1; side <= 1; side += 2) {
                        vertex(pose, out, x, y + y0, z, 255, 236, 190, s0);
                        vertex(pose, out, x + ux * wide * side, y + y0, z + uz * wide * side, 255, 226, 170, 0);
                        vertex(pose, out, x + ux * wide * side, y + y1, z + uz * wide * side, 255, 226, 170, 0);
                        vertex(pose, out, x, y + y1, z, 255, 236, 190, s1);
                    }
                }
            }
            for (int i = 0; i < 6; i++) {
                double up = (time / 160 + i / 6.0) % 1;
                sprite(pose, out, x, y + up * HOME_TALL, z, 0.14 + d * 0.0026, 255, 240, 205, (float) (a * Math.sin(up * Math.PI)));
            }
        }
    }

    /** The gold line along a halo shard's inner edge, which shows long before the shard does. */
    private static void edges(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double time, float veil) {
        for (AbyssMap.Arc s : shards) {
            double r = s.r() - (s.thick() * 0.75 + 0.6) / 2 - 0.12, from = s.from() + 3 / s.r(), to = s.to() - 3 / s.r();
            int n = Math.max(6, (int) ((to - from) * s.r() / 3));
            for (int i = 0; i < n; i++) {
                double t0 = from + (to - from) * i / n, t1 = from + (to - from) * (i + 1) / n, mid = (t0 + t1) / 2;
                double d = Math.sqrt(Math.pow(on(s, 0, r, mid) - v.x, 2) + Math.pow(on(s, 1, r, mid) - v.y, 2) + Math.pow(on(s, 2, r, mid) - v.z, 2));
                // Close to, the script itself is enough.
                float a = (float) (Math.clamp((d - 14) / 40, 0, 1) * Math.clamp((330 - d) / 120, 0, 1) * (0.5 + 0.12 * Math.sin(time * 0.02 + i * 0.35))) * veil;
                if (a <= 0.004) continue;
                double wide = Math.max(0.35, d * 0.0035);
                for (int layer = 0; layer < 2; layer++) {
                    double h = layer == 0 ? wide : wide * 4;
                    float al = layer == 0 ? a : a * 0.12f;
                    for (double[] c : new double[][] {{-h, t0}, {h, t0}, {h, t1}, {-h, t1}})
                        vertex(pose, out, on(s, 0, r, c[1]) + s.n()[0] * c[0] - v.x, on(s, 1, r, c[1]) + s.n()[1] * c[0] - v.y, on(s, 2, r, c[1]) + s.n()[2] * c[0] - v.z, 255, 212, 120, al);
                }
            }
        }
    }

    /** One coordinate of a point on an arc's circle. */
    private static double on(AbyssMap.Arc s, int axis, double r, double t) {
        return (axis == 0 ? s.x() : axis == 1 ? s.y() : s.z()) + r * (s.u()[axis] * Math.cos(t) + s.v()[axis] * Math.sin(t));
    }

    /** A small square facing you. */
    static void sprite(PoseStack.Pose pose, VertexConsumer out, double x, double y, double z, double r, int cr, int cg, int cb, float a) {
        double d = Math.sqrt(x * x + y * y + z * z) + 1e-6;
        double[] n = {x / d, y / d, z / d}, u = side(n), w = cross(n, u);
        for (int[] c : new int[][] {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) point(pose, out, x, y, z, u, w, c[0] * r, c[1] * r, cr, cg, cb, a);
    }

    // ---- Vertices ----

    static double[] side(double[] n) {
        double[] u = Math.abs(n[1]) < 0.95 ? new double[] {-n[2], 0, n[0]} : new double[] {0, n[2], -n[1]};
        double l = Math.sqrt(u[0] * u[0] + u[1] * u[1] + u[2] * u[2]);
        return new double[] {u[0] / l, u[1] / l, u[2] / l};
    }

    static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    static void point(PoseStack.Pose pose, VertexConsumer out, double x, double y, double z, double[] u, double[] w, double p, double q, int r, int g, int b, float a) {
        vertex(pose, out, x + u[0] * p + w[0] * q, y + u[1] * p + w[1] * q, z + u[2] * p + w[2] * q, r, g, b, a);
    }

    public static void vertex(PoseStack.Pose pose, VertexConsumer out, double x, double y, double z, int r, int g, int b, float a) {
        float dim = ShaderPacks.skyDim();
        if (dim != 1) {
            r = (int) (r * dim);
            g = (int) (g * dim);
            b = (int) (b * dim);
        }
        Shaders.finish(out.addVertex(pose, (float) x, (float) y, (float) z).setColor(r, g, b, Math.clamp((int) (a * 255), 0, 255)));
    }

    static void quad(PoseStack.Pose pose, VertexConsumer out, int r, int g, int b, int a, double... p) {
        for (int i = 0; i < 12; i += 3) Shaders.finish(out.addVertex(pose, (float) p[i], (float) p[i + 1], (float) p[i + 2]).setColor(r, g, b, a));
    }
}
