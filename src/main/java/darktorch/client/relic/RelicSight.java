package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import darktorch.DarkTorchMod;
import darktorch.client.Shaders;
import darktorch.abyss.Abyss;
import darktorch.abyss.Slabs;
import darktorch.relic.RelicNet;
import darktorch.relic.Relics;
import darktorch.relic.StarChartItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** What relics let you see: the Astrolabe's needle, Ariadne's Thread, chests through walls, and the flares they throw. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class RelicSight {
    private RelicSight() {}

    /** Light laid over everything, walls and all. */
    private static final RenderPipeline OVER_PIPELINE = Shaders.plain("relic_over")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false)).build();
    private static final RenderType OVER = Shaders.type("darktorch_relic_over", OVER_PIPELINE);
    private static final RenderPipeline GLOW_PIPELINE = Shaders.plain("relic_glow")
            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING)).build();
    private static final RenderType GLOW = Shaders.type("darktorch_relic_glow", GLOW_PIPELINE);

    private record Flare(Vec3 at, int kind, double from) {}

    private static final List<Flare> FLARES = new ArrayList<>();
    private static List<BlockPos> chests = List.of();
    private static long chestsAt;

    @SubscribeEvent
    public static void pipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(OVER_PIPELINE);
        event.registerPipeline(GLOW_PIPELINE);
        Shaders.glowing(OVER_PIPELINE, GLOW_PIPELINE);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        RelicNet.chests = at -> {
            chests = at;
            chestsAt = Minecraft.getInstance().level.getGameTime();
        };
        RelicNet.burst = b -> FLARES.add(new Flare(b.at(), b.kind(), now()));
        StarChartItem.open = p -> Minecraft.getInstance().gui.setScreen(new StarChartScreen(p));
    }

    private static double now() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
    }

    /** Where a relic points, if that's somewhere on this floor and it hasn't run out. */
    private static Vec3 aim(LocalPlayer p, ItemStack stack) {
        Relics.Aim a = stack.get(Relics.AIM);
        if (a == null || !a.dimension().equals(p.level().dimension().identifier()) || a.until() < p.level().getGameTime()) return null;
        if (p.level().dimension() == Abyss.LEVEL && Slabs.slabAt(a.pos().getX(), a.pos().getZ()) != Slabs.slabAt(p.getBlockX(), p.getBlockZ())) return null;
        return Vec3.atCenterOf(a.pos());
    }

    private static Vec3 astrolabe(LocalPlayer p) {
        for (ItemStack s : new ItemStack[] {p.getMainHandItem(), p.getOffhandItem()})
            if (s.is(Relics.MAZZAROTH_ASTROLABE.get())) return aim(p, s);
        return null;
    }

    private static boolean holdsAstrolabe(LocalPlayer p) {
        return p.getMainHandItem().is(Relics.MAZZAROTH_ASTROLABE.get()) || p.getOffhandItem().is(Relics.MAZZAROTH_ASTROLABE.get());
    }

    private static Vec3 thread(LocalPlayer p) {
        for (ItemStack s : Relics.worn(p)) if (s.is(Relics.ARIADNES_THREAD.get()) && aim(p, s) != null) return aim(p, s);
        for (ItemStack s : new ItemStack[] {p.getMainHandItem(), p.getOffhandItem()}) if (s.is(Relics.ARIADNES_THREAD.get()) && aim(p, s) != null) return aim(p, s);
        return null;
    }

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) return;
        var camera = event.getLevelRenderState().cameraRenderState;
        Vec3 cam = camera.pos;
        double time = now();
        FLARES.removeIf(f -> time - f.from > 30 || time < f.from - 1);
        boolean first = mc.options.getCameraType().isFirstPerson();
        Vec3 look = p.getViewVector(1), right = Vec3.directionFromRotation(0, p.getViewYRot(1) + 90), up = right.cross(look);
        var out = event.getSubmitNodeCollector();
        if (holdsAstrolabe(p) && first && !p.isSpectator()) {
            Vec3 at = look.scale(0.85).add(up.scale(-0.17));
            Vec3 camp = astrolabe(p);
            // With nothing to find (outside the Abyss, or no camp in reach) the needle spins, like a compass in the Nether.
            Vec3 to = camp != null ? camp.subtract(cam) : at.add(Math.cos(time * 0.37), Math.sin(time * 0.11) * 0.6, Math.sin(time * 0.37));
            out.submitCustomGeometry(event.getPoseStack(), OVER, (pose, v) -> needle(pose, v, at, to, time));
        }
        Vec3 tied = thread(p);
        if (tied != null) {
            Vec3 wrist = first ? look.scale(0.55).add(right.scale(-0.42)).add(up.scale(-0.36)) : p.position().add(0, 0.85, 0).add(right.scale(-0.35)).subtract(cam);
            out.submitCustomGeometry(event.getPoseStack(), OVER, (pose, v) -> strand(pose, v, wrist, tied.subtract(cam), time));
        }
        if (Relics.isWorn(p, Relics.GRAEAES_EYE.get()) && mc.level.getGameTime() - chestsAt < 60 && !chests.isEmpty())
            out.submitCustomGeometry(event.getPoseStack(), OVER, (pose, v) -> {
                for (BlockPos c : chests) chest(pose, v, new Vec3(c.getX() - cam.x, c.getY() - cam.y, c.getZ() - cam.z), time);
            });
        if (!FLARES.isEmpty())
            out.submitCustomGeometry(event.getPoseStack(), GLOW, (pose, v) -> {
                for (Flare f : FLARES) {
                    if (f.kind == RelicNet.Burst.STAR) star(pose, v, f.at.subtract(cam), time - f.from);
                    else sand(pose, v, f.at.subtract(cam), time - f.from);
                }
            });
    }

    // ---- The Astrolabe ----

    /** Two bronze rings, one level and one standing the way it points, and a gold needle through them aimed straight at the camp. */
    private static void needle(PoseStack.Pose pose, VertexConsumer out, Vec3 at, Vec3 to, double time) {
        Vec3 dir = to.subtract(at).normalize();
        Vec3 flat = Math.abs(dir.y) > 0.999 ? new Vec3(1, 0, 0) : new Vec3(dir.x, 0, dir.z).normalize();
        double r = 0.15;
        ring(pose, out, at, new Vec3(1, 0, 0), new Vec3(0, 0, 1), r, 0.008, 0xFFA8793A, 12);
        ring(pose, out, at, flat, new Vec3(0, 1, 0), r * 0.86, 0.007, 0xFFC99A4E, 0);
        Vec3 tremble = new Vec3(Math.sin(time * 0.31), Math.sin(time * 0.23 + 1), Math.cos(time * 0.27)).scale(0.012);
        Vec3 d = dir.add(tremble).normalize(), side = d.cross(new Vec3(0, 1, 0)).lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : d.cross(new Vec3(0, 1, 0)).normalize(), other = side.cross(d);
        Vec3 tip = at.add(d.scale(r * 1.45)), mid = at.add(d.scale(r * 0.55)), tail = at.subtract(d.scale(r * 0.75));
        for (Vec3 s : new Vec3[] {side, other}) {
            quad(pose, out, 0xFFFFE9A6, tip, tip, mid.add(s.scale(0.026)), mid.subtract(s.scale(0.026)));
            quad(pose, out, 0xFFE0A93A, mid.add(s.scale(0.012)), mid.subtract(s.scale(0.012)), at.subtract(s.scale(0.008)), at.add(s.scale(0.008)));
            quad(pose, out, 0xFF6B4A20, at.add(s.scale(0.008)), at.subtract(s.scale(0.008)), tail.subtract(s.scale(0.016)), tail.add(s.scale(0.016)));
        }
    }

    private static void ring(PoseStack.Pose pose, VertexConsumer out, Vec3 at, Vec3 u, Vec3 v, double r, double wide, int colour, int ticks) {
        int n = 32;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + 1) / n;
            Vec3 p = u.scale(Math.cos(a)).add(v.scale(Math.sin(a))), q = u.scale(Math.cos(b)).add(v.scale(Math.sin(b)));
            strip(pose, out, at.add(p.scale(r)), at.add(q.scale(r)), wide, colour, colour);
        }
        for (int i = 0; i < ticks; i++) {
            double a = Math.PI * 2 * i / ticks;
            Vec3 p = u.scale(Math.cos(a)).add(v.scale(Math.sin(a)));
            strip(pose, out, at.add(p.scale(r)), at.add(p.scale(r * (i % 3 == 0 ? 0.78 : 0.88))), wide * 0.7, colour, colour);
        }
    }

    // ---- The Thread ----

    /** A red line from the wrist toward where it's tied, slack near you, drawn tight and thinning out ahead. */
    private static void strand(PoseStack.Pose pose, VertexConsumer out, Vec3 from, Vec3 to, double time) {
        Vec3 way = to.subtract(from);
        double far = way.length(), length = Math.min(far, 16);
        Vec3 dir = way.scale(1 / Math.max(0.01, far)), side = dir.cross(new Vec3(0, 1, 0));
        side = side.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : side.normalize();
        int n = 40;
        Vec3 was = from;
        for (int i = 1; i <= n; i++) {
            double k = (double) i / n, d = length * k * k, loose = Math.sin(Math.min(1, k) * Math.PI);
            Vec3 p = from.add(dir.scale(d)).add(side.scale(Math.sin(k * 9 - time * 0.05) * 0.05 * loose)).add(0, -0.18 * loose * (1 - k) + Math.sin(k * 7 + time * 0.04) * 0.03 * loose, 0);
            float a = far <= 16 ? 1 : (float) (1 - k * k), b = far <= 16 ? 1 : (float) (1 - (k - 1.0 / n) * (k - 1.0 / n));
            strip(pose, out, was, p, 0.004 + 0.02 * k, alpha(0xD8263A, b * 0.95f), alpha(0xD8263A, a * 0.95f));
            was = p;
        }
        if (far > 16) return;
        // The knot itself.
        double s = 0.07 + 0.01 * Math.sin(time * 0.1);
        for (int i = 0; i < 3; i++) {
            Vec3 w = new Vec3(i == 0 ? s : 0, i == 1 ? s : 0, i == 2 ? s : 0);
            strip(pose, out, to.subtract(w), to.add(w), s, 0xFFB01C30, 0xFFE8485A);
        }
    }

    // ---- The Graeae's Eye ----

    private static void chest(PoseStack.Pose pose, VertexConsumer out, Vec3 at, double time) {
        double lo = 0.05, hi = 0.95, top = 0.9;
        float a = 0.65f + 0.25f * (float) Math.sin(time * 0.12);
        int c = alpha(0xF2D27A, a);
        double wide = 0.012 + at.length() * 0.0012;
        Vec3[] p = new Vec3[8];
        for (int i = 0; i < 8; i++) p[i] = at.add((i & 1) == 0 ? lo : hi, (i & 2) == 0 ? 0.02 : top, (i & 4) == 0 ? lo : hi);
        for (int i = 0; i < 8; i++)
            for (int bit = 1; bit < 8; bit <<= 1) if ((i & bit) == 0) strip(pose, out, p[i], p[i | bit], wide, c, c);
        int fill = alpha(0xF2C14E, a * 0.14f);
        for (int axis = 1; axis < 8; axis <<= 1) {
            int u = axis == 1 ? 2 : 1, v = axis == 4 ? 2 : 4;
            for (int side = 0; side <= axis; side += axis) quad(pose, out, fill, p[side], p[side | u], p[side | u | v], p[side | v]);
        }
    }

    // ---- Bursts ----

    /** The Caught Star: a white heart, a shell of fire racing out to where it burns, and rays. */
    private static void star(PoseStack.Pose pose, VertexConsumer out, Vec3 at, double age) {
        if (age > 16) return;
        double k = Math.clamp(age / 16, 0, 1), grow = 1 - Math.pow(1 - k, 3), r = 0.6 + 7.4 * grow;
        float a = (float) Math.pow(1 - k, 1.5);
        int bands = 10, around = 20;
        for (int i = 0; i < bands; i++)
            for (int j = 0; j < around; j++) {
                double heat = 0.5 + 0.5 * Math.sin(i * 1.7 + j * 2.3 + age * 0.4);
                int c = alpha((255 << 16) | ((int) (90 + 120 * heat) << 8) | (int) (20 + 70 * heat), a * (float) (0.2 + 0.35 * heat));
                Vec3[] q = new Vec3[4];
                for (int v = 0; v < 4; v++) {
                    double p = Math.PI * (i + (v == 1 || v == 2 ? 1 : 0)) / bands, t = Math.PI * 2 * (j + (v > 1 ? 1 : 0)) / around;
                    q[v] = at.add(Math.sin(p) * Math.cos(t) * r, Math.cos(p) * r, Math.sin(p) * Math.sin(t) * r);
                }
                quad(pose, out, c, q[0], q[1], q[2], q[3]);
            }
        // From inside your own flare the rays would only be a white floor.
        if (at.lengthSqr() < 9) return;
        Vec3 n = at.normalize(), u = n.cross(new Vec3(0, 1, 0));
        u = u.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : u.normalize();
        Vec3 w = u.cross(n);
        for (int i = 0; i < 24; i++) {
            double t = i * Math.PI / 12, long_ = r * (0.7 + 0.5 * Math.abs(Math.sin(i * 2.4)));
            Vec3 d = u.scale(Math.cos(t)).add(w.scale(Math.sin(t))), s = u.scale(-Math.sin(t)).add(w.scale(Math.cos(t)));
            Vec3 tip = at.add(d.scale(long_));
            vertex(pose, out, at.add(s.scale(0.12 * r)), alpha(0xFFE2A0, a * 0.5f));
            vertex(pose, out, at.subtract(s.scale(0.12 * r)), alpha(0xFFE2A0, a * 0.5f));
            vertex(pose, out, tip, alpha(0xFF7A20, 0));
            vertex(pose, out, tip, alpha(0xFF7A20, 0));
        }
    }

    /** The Hourglass: rings of pale sand running out along the ground to where its hold ends. */
    private static void sand(PoseStack.Pose pose, VertexConsumer out, Vec3 at, double age) {
        for (int ring = 0; ring < 3; ring++) {
            double k = (age - ring * 4) / 20;
            if (k <= 0 || k >= 1) continue;
            double r = 16 * (1 - Math.pow(1 - k, 2));
            float a = (float) (1 - k) * 0.6f;
            int n = 64;
            for (int i = 0; i < n; i++) {
                double t0 = Math.PI * 2 * i / n, t1 = Math.PI * 2 * (i + 1) / n, in = Math.max(0, r - 1.4);
                Vec3 p0 = at.add(Math.cos(t0) * r, 0.12, Math.sin(t0) * r), p1 = at.add(Math.cos(t1) * r, 0.12, Math.sin(t1) * r);
                Vec3 q0 = at.add(Math.cos(t0) * in, 0.12, Math.sin(t0) * in), q1 = at.add(Math.cos(t1) * in, 0.12, Math.sin(t1) * in);
                int c = alpha(0xE8CF96, a * (float) (0.6 + 0.4 * Math.sin(i * 2.1)));
                vertex(pose, out, p0, c);
                vertex(pose, out, p1, c);
                vertex(pose, out, q1, alpha(0xE8CF96, 0));
                vertex(pose, out, q0, alpha(0xE8CF96, 0));
                Vec3 high = new Vec3(0, 0.7 * (1 - k), 0);
                vertex(pose, out, p0, c);
                vertex(pose, out, p1, c);
                vertex(pose, out, p1.add(high), alpha(0xE8CF96, 0));
                vertex(pose, out, p0.add(high), alpha(0xE8CF96, 0));
            }
        }
    }

    // ---- Shapes: everything is relative to the camera ----

    private static int alpha(int rgb, float a) {
        return Math.clamp((int) (a * 255), 0, 255) << 24 | rgb & 0xFFFFFF;
    }

    /** A line turned to face the eye. */
    private static void strip(PoseStack.Pose pose, VertexConsumer out, Vec3 a, Vec3 b, double wide, int ca, int cb) {
        Vec3 s = b.subtract(a).cross(a.add(b));
        s = s.lengthSqr() < 1e-12 ? new Vec3(0, wide / 2, 0) : s.normalize().scale(wide / 2);
        vertex(pose, out, a.add(s), ca);
        vertex(pose, out, a.subtract(s), ca);
        vertex(pose, out, b.subtract(s), cb);
        vertex(pose, out, b.add(s), cb);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer out, int colour, Vec3... p) {
        for (Vec3 v : p) vertex(pose, out, v, colour);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, Vec3 p, int colour) {
        Shaders.finish(out.addVertex(pose, (float) p.x, (float) p.y, (float) p.z).setColor(colour));
    }

    // ---- How far ----

    @SubscribeEvent
    public static void layer(RegisterGuiLayersEvent event) {
        // The Halo of Flame's heat gauge: a thin ember line over the hotbar while it's worn and not full.
        event.registerAbove(VanillaGuiLayers.HOTBAR, DarkTorchMod.id("heat_gauge"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer p = mc.player;
            float left = darktorch.endgame.HeatGauge.client;
            if (p == null || p.isSpectator() || left >= 1f || !darktorch.endgame.Worn.has(p, darktorch.endgame.Endgame.HALO_OF_FLAME.get(), net.minecraft.world.entity.EquipmentSlot.HEAD)) return;
            int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - 33;
            g.fill(x, y, x + 182, y + 1, 0x80301008);
            g.fill(x, y, x + Math.round(182 * left), y + 1, left < 0.2f && (p.tickCount / 4) % 2 == 0 ? 0xFFFFF0B0 : 0xFFFF8A1E);
        });
        event.registerAbove(VanillaGuiLayers.HOTBAR, DarkTorchMod.id("astrolabe"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer p = mc.player;
            if (p == null || p.isSpectator() || !mc.options.getCameraType().isFirstPerson()) return;
            Vec3 to = astrolabe(p);
            if (to == null) return;
            Vec3 way = to.subtract(p.position());
            int across = (int) Math.round(Math.hypot(way.x, way.z) / 10) * 10, high = (int) Math.round(way.y / 10) * 10;
            Component text = way.length() < 16 ? Component.translatable("relic.darktorch.astrolabe.here")
                    : Component.translatable(high > 0 ? "relic.darktorch.astrolabe.up" : high < 0 ? "relic.darktorch.astrolabe.down" : "relic.darktorch.astrolabe.level", across, Math.abs(high));
            g.centeredText(mc.font, text, g.guiWidth() / 2, g.guiHeight() - 72, 0xFFE8C67A);
        });
    }
}
