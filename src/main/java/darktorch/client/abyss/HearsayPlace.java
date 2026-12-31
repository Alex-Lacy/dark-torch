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
import org.jspecify.annotations.Nullable;

/**
 * Finds where a line of Hearsay goes, and when ({@link HearsaySight} draws it): anywhere round somebody, and seldom right in front (AL, 31 December:
 * "it's more 'about' you, scattered"), with nothing in the way. It stays where it is in the world.
 * Whoever falls has only moments to find it, so there it's a little to one side of where they look. With too little still to fall, it waits until they've stood a while.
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
        if (looked >= LOOKS) {
            // There's no room for it in the air here, so it comes the other way.
            p.sendSystemMessage(Hearsay.echo(wanted.line()));
            wanted = null;
            return;
        }
        looked++;
        if (hangs(mc.level, p, eye, falls ? null : moves, mc.font.width(wanted.line()), mc.level.getRandom())) wanted = null;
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

    /** Tries one place; {@code moves} is null for whoever falls, as the line falls too. False if there's something in the way, or somebody on foot would have no time to read it. */
    private static boolean hangs(ClientLevel level, LocalPlayer p, Vec3 eye, @Nullable Vec3 moves, int wide, RandomSource random) {
        if (looked == 1) front = random.nextDouble() < HearsayRules.IN_SIGHT;
        Vec3 look = moves == null ? aside(p, random) : around(p, random);
        if (look == null) return false;
        double far = Mth.lerp(random.nextDouble(), band.from(), band.to());
        Vec3 at = eye.add(look.scale(far));
        for (int t = HearsayRules.ARRIVES; moves != null && t <= HearsayRules.ARRIVES + HearsayRules.READS; t += 5) {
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

    /** Which way a line hangs from somebody on foot: any way round them, or for a few before their eyes. Null to try again. */
    private static @Nullable Vec3 around(LocalPlayer p, RandomSource random) {
        float sight = (float) HearsayRules.SIGHT;
        // Up or down it's never so far that nobody would think to look there.
        Vec3 look = front ? Vec3.directionFromRotation(Mth.clamp(p.getXRot() + (random.nextFloat() * 2 - 1) * sight, -80, 80), p.getYRot() + (random.nextFloat() * 2 - 1) * sight)
                : Vec3.directionFromRotation(-25 + random.nextFloat() * 45, random.nextFloat() * 360);
        return look.dot(p.getLookAngle()) > Math.cos(Math.toRadians(sight)) == front ? look : null;
    }

    /** Which way it hangs from somebody falling: to the left or right as they see it, however far down they look. */
    private static Vec3 aside(LocalPlayer p, RandomSource random) {
        double a = Math.toRadians(HearsayRules.aside(random.nextDouble()));
        return p.getLookAngle().scale(Math.cos(a)).add(Vec3.directionFromRotation(0, p.getYRot() + 90).scale(Math.sin(a)));
    }
}
