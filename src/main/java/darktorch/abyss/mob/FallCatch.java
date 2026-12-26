package darktorch.abyss.mob;

import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Slabs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * What a long fast fall through Chokmah draws: Lift Ophanim set ahead of the faller, where they're heading, with Pull Ophanim beside them. It's
 * speed that does it, so nobody who walks or glides about with care ever sees it. The faster the fall, the more wheels; and each catch in one
 * fall brings one more to pull.
 */
public final class FallCatch {
    private FallCatch() {}

    /** The speeds that draw one, two and three wheels, in blocks a tick, and for how long, in ticks. For Balance, all of these. */
    static final double FAST = 1.5, FASTER = 2.5, FASTEST = 3.45;
    static final int FOR = 40, AGAIN = 160;
    /** How far ahead they're set, in ticks of the present fall, and in blocks at most; how far apart; how near the others are; and how many of those at most. */
    private static final double AHEAD = 50, FURTHEST = 200, APART = 15, BESIDE_NEAR = 9, BESIDE_FAR = 19;
    private static final int MOST_PULLS = 4;

    private static final class Fall {
        @Nullable Vec3 was;
        /** Evened out over a few ticks, since a player's moves don't come in one to a tick. */
        Vec3 going = Vec3.ZERO;
        int fast, catches;
        long next = Long.MIN_VALUE;
    }

    private static final Map<UUID, Fall> FALLS = new HashMap<>();

    static void forget() {
        FALLS.clear();
    }

    static void caught(ServerPlayer p) {
        Fall f = FALLS.computeIfAbsent(p.getUUID(), u -> new Fall());
        f.catches++;
        f.fast = 0;
        f.going = Vec3.ZERO;
    }

    /** How somebody's moving, in blocks a tick. */
    static Vec3 going(ServerPlayer p) {
        Fall f = FALLS.get(p.getUUID());
        return f == null ? Vec3.ZERO : f.going;
    }

    static void tick(ServerLevel level, AbyssMap map, ServerPlayer p) {
        Fall f = FALLS.computeIfAbsent(p.getUUID(), u -> new Fall());
        Vec3 now = p.position(), step = f.was == null ? Vec3.ZERO : now.subtract(f.was);
        f.was = now;
        if (step.length() > 20) {
            // Further than anything falls is being put somewhere else: a new fall, if it is one.
            f.going = Vec3.ZERO;
            f.catches = 0;
            f.next = Long.MIN_VALUE;
        } else f.going = f.going.lerp(step, 0.2);
        Vec3 going = f.going;
        if (p.onGround() || p.isInWater()) f.catches = 0;
        if (-going.y < FAST || p.onGround() || p.isPassenger() || p.getAbilities().flying || !AbyssRules.canHurt(p)) {
            f.fast = 0;
            return;
        }
        if (++f.fast < (f.catches > 0 ? AGAIN : FOR) || level.getGameTime() < f.next) return;
        if (Slabs.slabAt((long) Math.floor(now.x), (long) Math.floor(now.z)) != AbyssMap.CHOKMAH || now.y > Slabs.LAND_MAX_Y - Slabs.floorDepth(AbyssMap.CHOKMAH) / 4.0) return;
        if (!set(level, map, p, going, f.catches).isEmpty()) f.next = level.getGameTime() + AGAIN;
    }

    /** Sets the wheels for somebody going so, and what goes with them. Empty if there's no room ahead, as where there's land to stop them anyway. */
    public static List<LiftOphan> set(ServerLevel level, @Nullable AbyssMap map, ServerPlayer p, Vec3 going, int catches) {
        List<LiftOphan> out = new ArrayList<>();
        RandomSource r = level.getRandom();
        double ticks = Math.min(AHEAD, FURTHEST / Math.max(0.1, -going.y));
        Vec3 at = p.position().add(going.scale(ticks));
        if (at.y < Slabs.landMinY(AbyssMap.CHOKMAH) || !open(level, map, at)) return out;
        int wheels = -going.y >= FASTEST ? 3 : -going.y >= FASTER ? 2 : 1;
        double turn = r.nextDouble() * Math.PI * 2;
        for (int k = 0; k < wheels; k++) {
            double a = turn + (k - 1) * Math.PI;
            Vec3 to = k == 0 ? at : at.add(Math.cos(a) * APART, (r.nextDouble() - 0.5) * 8, Math.sin(a) * APART);
            if (!open(level, map, to)) continue;
            LiftOphan o = ChokmahMobs.LIFT_OPHAN.get().spawn(level, BlockPos.containing(to), EntitySpawnReason.EVENT);
            if (o == null) continue;
            // Only the one straight under them slides. The others lie to either side.
            o.follow(k == 0 ? p : null);
            out.add(o);
        }
        if (out.isEmpty()) return out;
        for (int k = 0, n = Math.min(MOST_PULLS, out.size() + catches); k < n; k++) for (int tries = 0; tries < 5; tries++) {
            double a = r.nextDouble() * Math.PI * 2, d = BESIDE_NEAR + r.nextDouble() * (BESIDE_FAR - BESIDE_NEAR);
            Vec3 to = out.get(k % out.size()).position().add(Math.cos(a) * d, r.nextDouble() * 6 - 2, Math.sin(a) * d);
            if (!open(level, map, to)) continue;
            LesserOphan o = ChokmahMobs.LESSER_OPHAN.get().spawn(level, BlockPos.containing(to), EntitySpawnReason.EVENT);
            if (o == null) continue;
            o.setKind(LesserOphan.Kind.PULL);
            o.waits();
            break;
        }
        return out;
    }

    /** Clear air with a little room round it, and not in a star's fire, where nothing follows. */
    static boolean open(ServerLevel level, @Nullable AbyssMap map, Vec3 at) {
        BlockPos p = BlockPos.containing(at);
        for (int dx = -5; dx <= 5; dx += 5) for (int dz = -5; dz <= 5; dz += 5) {
            BlockPos q = p.offset(dx, 0, dz);
            if (!AbyssRules.ready(level, q) || !AbyssSpawner.open(level, q) || !AbyssSpawner.open(level, q.above())) return false;
        }
        return map == null || map.nearestStar(AbyssMap.CHOKMAH, Slabs.virtualX(p.getX()), p.getY(), Slabs.virtualZ(p.getZ()), AbyssMap.BURN + 4) == null;
    }
}
