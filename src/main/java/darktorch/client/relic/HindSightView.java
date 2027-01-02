package darktorch.client.relic;

import com.mojang.blaze3d.platform.NativeImage;
import darktorch.DarkTorchMod;
import darktorch.relic.HindSight;
import darktorch.relic.RelicShow;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * The Hind Sight's picture: small, round and dim at the side of the screen, of what is behind you for 24 blocks, as a mirror shows
 * it. The world isn't drawn a second time, which packs and other mods don't bear: a line of sight goes out behind for each point of
 * the picture, and the point takes the colour of what it meets. Every third row is looked at again each tick, which gives it its
 * shiver. Shut by music: then the lids come together over it.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class HindSightView {
    private HindSightView() {}

    static final int R = 26, SIZE = 2 * R, FRAME = 64;
    /** How wide it sees: half the picture, at one block away. */
    private static final double WIDE = 1.0;
    private static final Identifier PICTURE = DarkTorchMod.id("hind_sight_picture"), RIM = DarkTorchMod.id("textures/gui/relic/hind_sight_rim.png");
    private static final Identifier[] LIDS = {DarkTorchMod.id("textures/gui/relic/hind_sight_lid_0.png"), DarkTorchMod.id("textures/gui/relic/hind_sight_lid_1.png"), DarkTorchMod.id("textures/gui/relic/hind_sight_lid_2.png")};

    private static DynamicTexture picture;
    private static int row, lids;

    /** A creature behind, as the picture needs it. */
    private record Seen(AABB box, Vec3 eyes, int colour, boolean foe) {}

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.isPaused() || !HindSight.worn(p)) return;
        lids = Mth.clamp(lids + (RelicShows.playing(p, RelicShow.Kind.HIND_SHUT) ? 1 : -1), 0, 6);
        if (lids == 6) return;
        boolean first = picture == null;
        if (first) {
            picture = new DynamicTexture("darktorch hind sight", SIZE, SIZE, true);
            mc.getTextureManager().register(PICTURE, picture);
        }
        look(mc.level, p, picture.getPixels(), first);
        picture.upload();
    }

    private static void look(ClientLevel level, LocalPlayer p, NativeImage to, boolean all) {
        Vec3 eye = p.getEyePosition(), ahead = Vec3.directionFromRotation(0, p.getYHeadRot()), right = new Vec3(-ahead.z, 0, ahead.x);
        List<Seen> seen = new ArrayList<>();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(eye, eye).inflate(HindSight.SEES), e -> e != p && e.isAlive() && !e.isInvisible()))
            if (e.getBoundingBox().getCenter().subtract(eye).dot(ahead) < 0)
                seen.add(new Seen(e.getBoundingBox(), e.getEyePosition(), e instanceof Enemy ? 0x6E4A44 : e instanceof Player ? 0xB49A80 : 0x8C7C68, e instanceof Enemy));
        row = (row + 1) % 3;
        for (int y = 0; y < SIZE; y++) {
            if (!all && y % 3 != row) continue;
            for (int x = 0; x < SIZE; x++) {
                double sx = (x + 0.5) / R - 1, sy = 1 - (y + 0.5) / R;
                if (sx * sx + sy * sy > 1) continue;
                // What's on your right is on the right, as in a mirror. It looks a little down.
                Vec3 way = ahead.scale(-1).add(right.scale(sx * WIDE)).add(0, sy * WIDE - 0.1, 0).normalize();
                to.setPixel(x, y, 0xFF000000 | grain(point(level, eye, way, seen), sx * sx + sy * sy, x, y, p.tickCount));
            }
        }
    }

    /** Old bronze's own colour over everything, darker at the edge, and never quite still. */
    private static int grain(int c, double edge, int x, int y, int tick) {
        int n = (x * 7349 ^ y * 9151 ^ tick * 3571) * 0x45d9f3b >>> 24;
        double k = (1 - 0.55 * edge * edge) * (0.9 + n / 255.0 * 0.2);
        double r = BRIGHT[c >> 16 & 255], g = BRIGHT[c >> 8 & 255], b = BRIGHT[c & 255], grey = r * 0.3 + g * 0.55 + b * 0.15;
        return tone((r * 0.65 + grey * 0.35) * k) << 16 | tone((g * 0.65 + grey * 0.35) * k) << 8 | tone((b * 0.65 + grey * 0.3) * k);
    }

    /** The Abyss is dark, and an eye that never shuts has got used to it. */
    private static final int[] BRIGHT = new int[256];
    static {
        for (int i = 0; i < 256; i++) BRIGHT[i] = (int) (255 * Math.pow(i / 255.0, 0.46));
    }

    private static int tone(double v) {
        return Mth.clamp((int) v, 0, 255);
    }

    /** What one line of sight meets. */
    private static int point(ClientLevel level, Vec3 from, Vec3 way, List<Seen> seen) {
        double far = HindSight.SEES;
        Vec3 end = from.add(way.scale(far));
        int colour = 0x14181C;
        // From block to block along the line.
        int x = Mth.floor(from.x), y = Mth.floor(from.y), z = Mth.floor(from.z), dx = way.x > 0 ? 1 : -1, dy = way.y > 0 ? 1 : -1, dz = way.z > 0 ? 1 : -1;
        double ex = Math.abs(1 / way.x), ey = Math.abs(1 / way.y), ez = Math.abs(1 / way.z);
        double tx = (dx > 0 ? x + 1 - from.x : from.x - x) * ex, ty = (dy > 0 ? y + 1 - from.y : from.y - y) * ey, tz = (dz > 0 ? z + 1 - from.z : from.z - z) * ez, t = 0;
        Direction side = Direction.UP;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        while (t < far) {
            if (tx < ty && tx < tz) {
                t = tx;
                tx += ex;
                x += dx;
                side = dx > 0 ? Direction.WEST : Direction.EAST;
            } else if (ty < tz) {
                t = ty;
                ty += ey;
                y += dy;
                side = dy > 0 ? Direction.DOWN : Direction.UP;
            } else {
                t = tz;
                tz += ez;
                z += dz;
                side = dz > 0 ? Direction.NORTH : Direction.SOUTH;
            }
            if (t >= far) break;
            BlockState s = level.getBlockState(at.set(x, y, z));
            if (s.isAir()) continue;
            int c = s.getMapColor(level, at).col;
            if (c == 0) continue;
            double hit = t;
            if (!s.isSolidRender() && s.getFluidState().isEmpty()) {
                VoxelShape shape = s.getShape(level, at);
                BlockHitResult r = shape.isEmpty() ? null : shape.clip(from, end, at);
                if (r == null) continue;
                hit = r.getLocation().distanceTo(from);
                side = r.getDirection();
            }
            Vec3 where = from.add(way.scale(hit));
            // Four small squares to a block's side, so that a wall isn't one flat colour.
            int spot = (Mth.floor(where.x * 4 + 0.01) * 73 ^ Mth.floor(where.y * 4 + 0.01) * 151 ^ Mth.floor(where.z * 4 + 0.01) * 317) * 0x45d9f3b >>> 28;
            double shade = side == Direction.UP ? 1 : side == Direction.DOWN ? 0.5 : side.getAxis() == Direction.Axis.Z ? 0.8 : 0.65;
            colour = lit(c, shade * (0.9 + spot * 0.013), s.getLightEmission() > 7 ? 15 : level.getMaxLocalRawBrightness(at.relative(side)), hit);
            far = hit;
            break;
        }
        for (Seen e : seen) {
            var in = e.box.clip(from, from.add(way.scale(far)));
            if (in.isEmpty()) continue;
            Vec3 where = in.get();
            double high = (where.y - e.box.minY) / e.box.getYsize(), out = Math.abs(where.subtract(e.eyes).cross(new Vec3(0, 1, 0)).dot(way.cross(new Vec3(0, 1, 0)).cross(new Vec3(0, 1, 0)).normalize())), wide = e.box.getXsize();
            // Standing things have a head, and legs that part.
            if (e.box.getYsize() > wide * 1.6 && (high > 0.78 && out > wide * 0.42 || high < 0.38 && out < wide * 0.07)) continue;
            double d = where.distanceTo(from);
            far = d;
            boolean stare = e.foe && Math.abs(where.y - e.eyes.y) < Math.max(0.07, d * 0.022) && out > wide * 0.1 && out < wide * 0.1 + Math.max(0.14, d * 0.04);
            colour = stare ? 0xFF5A30 : lit(e.colour, high > 0.78 ? 1.15 : high < 0.38 ? 0.7 : 0.9, level.getMaxLocalRawBrightness(at.set(Mth.floor(where.x), Mth.floor(where.y), Mth.floor(where.z))), d);
        }
        return colour;
    }

    private static int lit(int c, double shade, int light, double far) {
        double k = shade * (0.3 + 0.7 * light / 15) * (1 - 0.6 * far / HindSight.SEES);
        return tone((c >> 16 & 255) * k) << 16 | tone((c >> 8 & 255) * k) << 8 | tone((c & 255) * k + 6);
    }

    @SubscribeEvent
    public static void layer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, DarkTorchMod.id("hind_sight"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer p = mc.player;
            if (p == null || mc.level == null || picture == null || !HindSight.worn(p)) return;
            int cx = g.guiWidth() - R - 12, cy = g.guiHeight() / 2 - 40;
            if (lids < 6) g.blit(PICTURE, cx - R, cy - R, cx + R, cy + R, 0, 1, 0, 1);
            if (lids > 0) over(g, LIDS[(lids - 1) / 2], cx, cy);
            over(g, RIM, cx, cy);
        });
    }

    private static void over(GuiGraphicsExtractor g, Identifier what, int cx, int cy) {
        g.blit(what, cx - FRAME / 2, cy - FRAME / 2, cx + FRAME / 2, cy + FRAME / 2, 0, 1, 0, 1);
    }
}
