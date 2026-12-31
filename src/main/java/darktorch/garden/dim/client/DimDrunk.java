package darktorch.garden.dim.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.block.Absorption;
import darktorch.block.DarkSource;
import darktorch.client.Shaders;
import darktorch.client.abyss.AbyssSky;
import darktorch.garden.dim.Dim;
import darktorch.garden.dim.DimNet.Fx;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.jspecify.annotations.Nullable;

/**
 * An ordinary light in a cell while the Dims drink it (the Dark Room spec, section 16.3): from the top down it turns into its dark twin, with
 * a bright line where the light still stands, a glow that shrinks with it, and a small pop when the last of it goes. First draft art; needs
 * Astra review.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class DimDrunk {
    private DimDrunk() {}

    private static final int FULL = 12, POP = 16;
    /** How far off the light's own faces the dark part lies. */
    private static final float OFF = 0.0035f;

    private static final class Light {
        final Direction front;
        int left, colour, dipped = -100, popped = -1;
        float shown;

        Light(Direction front, int left) {
            this.front = front;
            this.left = left;
            shown = left;
        }
    }

    private static final Map<BlockPos, Light> LIGHTS = new HashMap<>();
    /** The dark block that each ordinary light turns into. */
    private static final Map<Block, Block> DARK = new HashMap<>();
    private static int clock;
    /** Where each Dim, by its number in the level, last had a sip from. */
    static final Map<Integer, BlockPos> SIPS = new HashMap<>();
    private static @Nullable Field everything, group;

    /** What this ordinary light is when it has been drunk, or null for anything else. */
    static @Nullable BlockState dark(BlockState s) {
        if (DARK.isEmpty()) for (var held : ModBlocks.BLOCKS.getEntries())
            if (held.get() instanceof DarkSource d && !Absorption.isAbyssal(held.get().defaultBlockState())) DARK.putIfAbsent(d.twin(), held.get());
        Block b = DARK.get(s.getBlock());
        return b == null ? null : b.withPropertiesOf(s);
    }

    static boolean has(BlockPos cell) {
        return LIGHTS.containsKey(cell);
    }

    static void level(Fx f) {
        Direction front = Direction.from2DDataValue(f.face());
        BlockPos cell = f.pane().relative(front.getOpposite());
        Light l = LIGHTS.computeIfAbsent(cell, c -> new Light(front, f.arg()));
        if (f.arg() < l.left) l.dipped = clock;
        if (f.arg() > l.left) l.shown = f.arg();
        l.left = f.arg();
        if (f.colour() != 0) l.colour = f.colour() & 0xFFFFFF;
        if (l.left <= 0 && l.popped < 0) l.popped = clock;
    }

    /** Whether a stream comes from a light in this Dim's own window, and not from one in the room. */
    static boolean inWindow(ClientLevel level, Dim d, BlockPos cell) {
        BlockPos far = cell.subtract(DimRenderer.cell(d));
        return far.getY() == 0 && far.getX() * d.front().getStepX() + far.getZ() * d.front().getStepZ() == 0;
    }

    /** How high the light still stands, from the floor of its cell. */
    static double height(ClientLevel level, BlockPos cell) {
        BlockState s = level.getBlockState(cell);
        AABB box = box(level, cell, s);
        Light l = LIGHTS.get(cell);
        return Mth.lerp(l == null ? 0.8 : l.shown / FULL, box.minY, box.maxY);
    }

    private static AABB box(ClientLevel level, BlockPos cell, BlockState s) {
        var shape = s.getShape(level, cell);
        AABB box = shape.isEmpty() ? new AABB(0.3, 0, 0.3, 0.7, 0.7, 0.7) : shape.bounds();
        // Its fire stands above its logs.
        return s.getBlock() instanceof CampfireBlock ? box.setMaxY(0.95) : box;
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            LIGHTS.clear();
            SIPS.clear();
        }
        else if (!mc.isPaused()) {
            clock++;
            snuff(mc);
            LIGHTS.entrySet().removeIf(e -> {
                Light l = e.getValue();
                l.shown += (l.left - l.shown) * 0.3f;
                if (l.popped >= 0) return clock - l.popped > POP;
                return !mc.level.isLoaded(e.getKey()) || dark(mc.level.getBlockState(e.getKey())) == null;
            });
        }
    }

    /** The flames and smoke that the light still gives off go too, once the top of it is drunk. */
    private static void snuff(Minecraft mc) {
        if (LIGHTS.values().stream().noneMatch(l -> l.shown < FULL - 1)) return;
        try {
            if (group == null) {
                everything = ObfuscationReflectionHelper.findField(ParticleEngine.class, "particles");
                group = ObfuscationReflectionHelper.findField(ParticleGroup.class, "particles");
            }
            for (Object g : ((Map<?, ?>) everything.get(mc.particleEngine)).values()) for (Object p : (Iterable<?>) group.get(g)) {
                Vec3 at = ((Particle) p).getBoundingBox().getCenter();
                Light l = LIGHTS.get(BlockPos.containing(at));
                if (l != null && l.shown < FULL - 1) ((Particle) p).remove();
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            // Then the flame burns on: it's only a picture.
        }
    }

    private static int colour(Light l, BlockState s) {
        return l.colour != 0 ? l.colour : s.getBlock().toString().contains("soul") ? 0x60D8F0 : 0xFFC060;
    }

    @SubscribeEvent
    static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (LIGHTS.isEmpty() || level == null) return;
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        PoseStack pose = event.getPoseStack();
        for (var e : List.copyOf(LIGHTS.entrySet())) {
            BlockPos cell = e.getKey();
            Light l = e.getValue();
            BlockState s = level.getBlockState(cell);
            float since = l.popped < 0 ? -1 : clock - l.popped + part, dip = clock - l.dipped + part, slosh = DimPose.ring(dip, 7, 18);
            BlockState dark = dark(s);
            AABB box = box(level, cell, s);
            double y = Mth.lerp(l.shown / FULL, box.minY, box.maxY);
            int rgb = colour(l, s);
            if (dark != null && l.shown < FULL - 0.05f) {
                float cut = (float) y;
                List<BakedQuad> over = quads(mc, level, cell, dark), under = quads(mc, level, cell, s);
                int light = LightCoordsUtil.pack(Math.max(7, level.getBrightness(LightLayer.BLOCK, cell)), 0);
                pose.pushPose();
                pose.translate(cell.getX() - eye.x, cell.getY() - eye.y, cell.getZ() - eye.z);
                event.getSubmitNodeCollector().submitCustomGeometry(pose, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (p, vc) -> {
                    for (BakedQuad q : over) part(p, vc, q, cut, true, light, -1);
                });
                // What is left of it is light through and through.
                event.getSubmitNodeCollector().order(1).submitCustomGeometry(pose, RenderTypes.eyes(TextureAtlas.LOCATION_BLOCKS), (p, vc) -> {
                    for (BakedQuad q : under) part(p, vc, q, cut, false, LightCoordsUtil.pack(15, 15), 0x90000000 | rgb);
                });
                pose.popPose();
            }
            Vec3 middle = Vec3.atLowerCornerOf(cell).add(0.5, 0, 0.5), out = Vec3.atLowerCornerOf(l.front.getUnitVec3i()), right = Vec3.atLowerCornerOf(l.front.getCounterClockWise().getUnitVec3i());
            boolean x = l.front.getAxis() == Direction.Axis.Z;
            double wide = (x ? box.getXsize() : box.getZsize()) / 2 + 0.01, deep = (x ? box.getZsize() : box.getXsize()) / 2 + 0.012;
            Vec3 view = middle.add(0, 0.5, 0).subtract(eye).normalize(), side = view.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(view);
            event.getSubmitNodeCollector().order(DimFx.LAST - 2).submitCustomGeometry(pose, AbyssSky.CLOUD, (p, vc) -> {
                DimFx.Ink ink = new DimFx.Ink(p, vc, eye, true);
                if (dark != null && l.popped < 0 && l.shown < FULL - 0.3f) {
                    // The line, in pixels, that slops about after a sip.
                    double half = fire(s, y) ? 0.3 : wide, fore = fire(s, y) ? 0.32 : deep;
                    int n = Math.max(3, (int) Math.round(half * 2 * 32));
                    for (int i = 0; i < n; i++) {
                        double u = (i + 0.5) / n * 2 - 1;
                        Vec3 at = middle.add(right.scale(u * half)).add(out.scale(fore)).add(0, y + 0.03 * slosh * u - 0.02, 0);
                        ink.square(at.subtract(right.scale(half / n)), right.scale(half * 2 / n), new Vec3(0, 0.04, 0), DimFx.pale(rgb, 0.15f), 1);
                    }
                }
                if (since >= 0 && since < POP) for (int i = 0; i < 14; i++) {
                    // It bursts like a soap bubble.
                    double a = i * Math.PI / 7 + 0.2, r = 0.1 + 0.34 * (1 - Math.pow(1 - since / POP, 3)) * (i % 2 == 0 ? 1 : 0.75), big = 0.045 * (1 - since / POP);
                    Vec3 at = middle.add(out.scale(deep + 0.05)).add(0, 0.42 - 0.0009 * since * since, 0).add(side.scale(Math.cos(a) * r)).add(up.scale(Math.sin(a) * r * 0.9));
                    ink.square(at, side.scale(big), up.scale(big), i % 3 == 0 ? 0x9A6CFF : DimFx.pale(rgb, 0.1f + 0.25f * DimPage.flash()), 1);
                }
            });
            Shaders.light(event.getSubmitNodeCollector().order(DimFx.LAST - 2), pose, (p, vc) -> {
                DimFx.Ink ink = new DimFx.Ink(p, vc, eye, false);
                Vec3 at = middle.add(out.scale(deep + 0.02));
                if (dark != null && l.popped < 0) {
                    float full = l.shown / FULL;
                    DimFx.disc(ink, at.add(0, Mth.lerp(0.5, box.minY, y), 0), side, up, 0.14f + 0.4f * full, rgb, 0.18f + 0.3f * full);
                    DimFx.disc(ink, at.add(0, y, 0), side, up, 0.1f + 0.05f * slosh, rgb, 0.45f);
                }
                if (since >= 0 && since < POP) DimFx.disc(ink, at.add(0, 0.42, 0), side, up, 0.2f + 0.035f * since, rgb, (0.12f + 0.8f * DimPage.flash()) * Math.max(0, 1 - since / 9));
            });
        }
    }

    /** Whether a height is in a campfire's flames, which are narrower than its logs. */
    private static boolean fire(BlockState s, double y) {
        return s.getBlock() instanceof CampfireBlock && y > 0.46;
    }

    private static List<BakedQuad> quads(Minecraft mc, ClientLevel level, BlockPos cell, BlockState s) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        mc.getModelManager().getBlockStateModelSet().get(s).collectParts(level, cell, s, RandomSource.create(s.getSeed(cell)), parts);
        List<BakedQuad> out = new ArrayList<>();
        for (BlockStateModelPart q : parts) {
            out.addAll(q.getQuads(null));
            for (Direction d : Direction.values()) out.addAll(q.getQuads(d));
        }
        return out;
    }

    /** The part of one face above or below a height, a little way off the face itself. */
    private static void part(PoseStack.Pose at, VertexConsumer vc, BakedQuad q, float cut, boolean above, int light, int argb) {
        List<float[]> in = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            float[] a = corner(q, i), b = corner(q, (i + 1) % 4);
            boolean ina = above ? a[1] >= cut : a[1] <= cut, inb = above ? b[1] >= cut : b[1] <= cut;
            if (ina) in.add(a);
            if (ina != inb) {
                float f = (cut - a[1]) / (b[1] - a[1]);
                float[] c = new float[5];
                for (int j = 0; j < 5; j++) c[j] = Mth.lerp(f, a[j], b[j]);
                in.add(c);
            }
        }
        if (in.size() < 3) return;
        Direction d = q.direction();
        float x = d.getStepX(), y = d.getStepY(), z = d.getStepZ(), off = above ? OFF : OFF * 0.7f;
        // Quads only: a fan of them, the last point given twice when there's one to spare.
        for (int i = 1; i + 1 < in.size(); i += 2)
            for (float[] c : new float[][] {in.getFirst(), in.get(i), in.get(i + 1), in.get(Math.min(i + 2, in.size() - 1))})
                vc.addVertex(at, c[0] + x * off, c[1] + y * off, c[2] + z * off).setColor(argb).setUv(c[3], c[4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(at, x, y, z);
    }

    private static float[] corner(BakedQuad q, int i) {
        var p = q.position(i);
        long uv = q.packedUV(i);
        return new float[] {p.x(), p.y(), p.z(), net.minecraft.client.model.geom.builders.UVPair.unpackU(uv), net.minecraft.client.model.geom.builders.UVPair.unpackV(uv)};
    }
}
