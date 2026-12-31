package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Hearsay;
import darktorch.abyss.HearsayRules;
import darktorch.abyss.HearsayRules.Band;
import darktorch.abyss.Slabs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Finds where a line of Hearsay goes, and when ({@link HearsaySight} draws it): anywhere round somebody, and seldom right in front (AL, 31 December:
 * "it's more 'about' you, scattered"), with nothing in the way. It stays where it is in the world.
 * Beside whoever falls, if they've far enough still to fall; if not, it waits until they've stood a while.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class HearsayPlace {
    private HearsayPlace() {}

    /** How long it looks for a place before it lets the line go, and how fast is falling, in ticks and blocks a tick. */
    private static final int LOOKS = 100;
    private static final double FALLS = 0.4;

    private static Hearsay.Heard wanted;
    private static Band band;
    private static int looked, stood;
    /** Whether it's to wait until they've stood. */
    private static boolean held;
    /** Whether it's one of the few before their eyes. */
    private static boolean front;

    static {
        Hearsay.heard = h -> {
            wanted = h;
            band = HearsayRules.band(h.line().length(), h.roll());
            looked = 0;
            held = false;
        };
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (mc.level == null || p == null || mc.level.dimension() != Abyss.LEVEL || Slabs.slabAt(p.getBlockX(), p.getBlockZ()) != AbyssMap.DAAT) {
            wanted = null;
            stood = 0;
            return;
        }
        if (mc.isPaused()) return;
        Vec3 moves = p.position().subtract(p.xo, p.yo, p.zo), eye = p.getEyePosition();
        boolean falls = moves.y < -FALLS;
        stood = falls ? 0 : stood + 1;
        if (wanted == null) return;
        if (falls && !clear(mc.level, p, moves)) held = true;
        if (held && stood < HearsayRules.STANDS) return;
        held = false;
        if (looked++ >= LOOKS || hangs(mc.level, p, eye, falls ? Vec3.ZERO : moves, mc.font.width(wanted.line()), mc.level.getRandom())) wanted = null;
    }

    /** Whether they've far enough to fall yet for a line to be read on the way. */
    private static boolean clear(ClientLevel level, LocalPlayer p, Vec3 moves) {
        double down = 0, speed = moves.y;
        for (int t = 0; t < HearsayRules.CLEAR; t++) down += speed = (speed - 0.08) * 0.98;
        Vec3 from = p.position(), to = from.add(moves.x * HearsayRules.CLEAR, down, moves.z * HearsayRules.CLEAR);
        return to.y > Slabs.landMinY(AbyssMap.DAAT) && open(level, p, from, to);
    }

    private static boolean open(ClientLevel level, LocalPlayer p, Vec3 from, Vec3 to) {
        return level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.ANY, p)).getType() == HitResult.Type.MISS;
    }

    /** Tries one place. False if there's something in the way, or somebody on foot would have no time to read it. */
    private static boolean hangs(ClientLevel level, LocalPlayer p, Vec3 eye, Vec3 moves, int wide, RandomSource random) {
        if (looked == 1) front = random.nextDouble() < HearsayRules.IN_SIGHT;
        // Up or down it's never so far that nobody would think to look there.
        Vec3 look = front ? Vec3.directionFromRotation(Mth.clamp(p.getXRot() + (random.nextFloat() * 2 - 1) * (float) HearsayRules.SIGHT, -80, 80), p.getYRot() + (random.nextFloat() * 2 - 1) * (float) HearsayRules.SIGHT)
                : Vec3.directionFromRotation(-25 + random.nextFloat() * 45, random.nextFloat() * 360);
        if (look.dot(p.getLookAngle()) > Math.cos(Math.toRadians(HearsayRules.SIGHT)) != front) return false;
        double far = Mth.lerp(random.nextDouble(), band.from(), band.to());
        Vec3 at = eye.add(look.scale(far));
        for (int t = HearsayRules.ARRIVES; t <= HearsayRules.ARRIVES + HearsayRules.READS; t += 5) {
            Vec3 to = at.subtract(eye.add(moves.scale(t)));
            double d = to.length();
            if (d < HearsayRules.WITHIN + 1 || d > band.to() + 10) return false;
        }
        // As it looks from here, in blocks a pixel. A letter is eight.
        double pixel = Math.toRadians(Math.min(band.pixel(), HearsayRules.WIDEST / Math.max(1, wide))) * far;
        Vec3 along = look.cross(new Vec3(0, 1, 0)).normalize().scale(wide * pixel / 2 + 1);
        for (double k = -1; k <= 1; k += 0.25) {
            // Past the farthest that any letter hangs.
            Vec3 end = at.add(along.scale(k)).add(look.scale(4));
            if (!open(level, p, eye, end) || !level.getBlockState(BlockPos.containing(end)).isAir()) return false;
        }
        HearsaySight.show(wanted.line(), eye, look, far, (float) (pixel * 8), random.nextLong());
        return true;
    }
}
