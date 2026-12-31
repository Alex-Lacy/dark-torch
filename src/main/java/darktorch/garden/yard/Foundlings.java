package darktorch.garden.yard;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A child from each floor of the Abyss that has a camp, cut from its own stone. She's by the first lit lamp somebody comes to there, still in her
 * block, playing that floor's game, and she's theirs if they lift her. She'll wait as long as it takes. What somebody carries on their back plays
 * too, on the two floors with no camps: see {@link #walks}.
 */
final class Foundlings {
    private Foundlings() {}

    /** A full yard; blocks from a lamp that she's put there, and within which she's put there even in plain sight; and ticks between looks. */
    static final int FULL = 12;
    private static final int LAMP = 28, SURELY = 16, EVERY = 40;

    static void tick(ServerPlayer p) {
        if (p.level().dimension() != Abyss.LEVEL || p.isSpectator()) return;
        int slab = Slabs.slabAt(p.getBlockX(), p.getBlockZ());
        walks(p, slab);
        if (p.tickCount % EVERY == 0) {
            finds(p, slab);
            meets(p);
            if (p.tickCount % 40 == 0) Callings.lamps(p);
        }
    }

    /** Whoever's here to be found by them, if there's somebody and there wasn't yet. */
    static @Nullable Life finds(ServerPlayer p, int slab) {
        String floor = Camps.named(slab);
        if (floor == null) return null;
        ServerLevel level = p.level();
        Lives lives = Lives.of(level.getServer());
        List<Life> has = lives.ofOwner(p.getUUID());
        if (has.size() >= FULL || has.stream().anyMatch(l -> l.stone.equals(floor))) return null;
        BlockPos lamp = Camps.light(level, p.blockPosition(), LAMP, s -> Camps.lamp(s, slab));
        if (lamp == null) return null;
        Vec3 light = Vec3.atBottomCenterOf(lamp);
        boolean near = p.position().distanceTo(light) <= SURELY;
        Vec3 at = place(level, p, light, near);
        if (at == null) return null;
        Vec3 way = light.subtract(at);
        Life l = lives.waits(level, at, Direction.getApproximateNearest(way.x, 0, way.z), p.getUUID(), floor);
        l.tricks.add("camp_" + floor);
        return l;
    }

    /** Whoever's on their back sees her too, once. */
    static void meets(ServerPlayer p) {
        Carry.Carried c = Carry.looks(p);
        Lives lives = Lives.of(p.level().getServer());
        Life on = c == null ? null : lives.get(c.id());
        if (on == null) return;
        for (Life l : lives.ofOwner(p.getUUID())) {
            YardChild there = l.where == Life.Where.WAITS ? lives.body(l) : null;
            if (there == null || there.level() != p.level() || there.distanceTo(p) > MEETS || !there.hasLineOfSight(p) || !on.did("with_" + l.id)) continue;
            on.raised.does(Raising.Tally.AWAY, "with_" + l.id, true);
            lives.setDirty();
            Carry.shows(p, on, Acts.WAVE);
        }
    }

    private static final double MEETS = 8;

    /** By the light, on the flat, and out of sight if they're not at the camp yet. */
    private static @Nullable Vec3 place(ServerLevel level, ServerPlayer p, Vec3 light, boolean seen) {
        Vec3 best = null;
        for (int dy = 3; dy >= -8; dy--) for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
            Vec3 v = light.add(dx, dy, dz);
            double d = Math.hypot(dx, dz);
            if (d < 2 || d > 4.5 || !Hops.stands(level, v) || v.distanceTo(p.position()) < 1.5 || !seen && Arrival.seen(level, v)) continue;
            // Two blocks off is best, where the light falls on her, with room round her.
            if (best == null || score(level, v, light) > score(level, best, light)) best = v;
        }
        return best;
    }

    private static double score(ServerLevel level, Vec3 v, Vec3 light) {
        int room = 0;
        for (Direction d : Direction.Plane.HORIZONTAL) if (Hops.stands(level, v.add(d.getStepX(), 0, d.getStepZ()))) room++;
        return 2 * room - Math.abs(v.subtract(light).horizontalDistance() - 2) - 1.5 * Math.abs(v.y - light.y);
    }

    // ---- From their back, on the two floors that nobody has a camp on ----

    /** Blocks of their own prints to walk in again, how many prints are kept, how long one has to have been there, and how long three crouches may take. */
    static final int FOLLOWS = 64, PRINTS = 512, COLD = 100, CROUCHES = 3, QUICK = 100;

    /** What somebody has done so far. They go back in their own prints, in any order and none twice; or crouch, and she does it too. */
    private static final class Walk {
        final java.util.LinkedHashMap<BlockPos, Integer> prints = new java.util.LinkedHashMap<>();
        final java.util.Set<BlockPos> again = new java.util.HashSet<>();
        @Nullable BlockPos on;
        boolean down;
        int crouched, last;
        UUID who = Util.NIL_UUID;
    }

    private static final java.util.Map<ServerPlayer, Walk> WALKS = new java.util.WeakHashMap<>();

    static void walks(ServerPlayer p, int slab) {
        Carry.Carried c = Carry.looks(p);
        String floor = slab == AbyssMap.KETER ? "keter" : slab == AbyssMap.DAAT ? "daat" : null;
        Life l = c == null || floor == null ? null : Lives.of(p.level().getServer()).get(c.id());
        if (l == null || Tricks.of(p.level().getServer()).knows(l.id, "camp_" + floor) || l.tricks.contains("camp_" + floor)) {
            WALKS.remove(p);
            return;
        }
        Walk w = WALKS.computeIfAbsent(p, x -> new Walk());
        if (!w.who.equals(l.id)) {
            w.who = l.id;
            w.again.clear();
            w.crouched = 0;
        }
        if (slab == AbyssMap.KETER ? steps(p, w) : copies(p, w)) {
            WALKS.remove(p);
            l.tricks.add("camp_" + floor);
            Tricks.of(p.level().getServer()).learns(l.id, "camp_" + floor);
            l.did("trick_camp_" + floor);
            l.raised.does(Raising.Tally.AWAY, "trick_camp_" + floor, true);
            Lives.of(p.level().getServer()).setDirty();
            Carry.shows(p, l, Acts.CHEER);
            Camps.tells(p, floor);
        }
    }

    private static boolean steps(ServerPlayer p, Walk w) {
        BlockPos at = p.blockPosition();
        if (!p.onGround() || at.equals(w.on)) return false;
        w.on = at;
        Integer made = w.prints.get(at);
        if (made == null) {
            // Off her own path: it's a new one, and they begin again.
            w.again.clear();
            w.prints.put(at, p.tickCount);
            if (w.prints.size() > PRINTS) w.prints.remove(w.prints.keySet().iterator().next());
            return false;
        }
        if (p.tickCount - made < COLD || !w.again.add(at)) return false;
        int n = w.again.size();
        if (n == 4 || n % 16 == 0 && n < FOLLOWS) {
            Carry.shows(p, Lives.of(p.level().getServer()).get(w.who), Acts.TRACK);
            Gifts.says(p, "prints", n, FOLLOWS);
        }
        return n >= FOLLOWS;
    }

    private static boolean copies(ServerPlayer p, Walk w) {
        boolean down = p.isShiftKeyDown(), first = down && !w.down;
        w.down = down;
        if (!first) return false;
        w.crouched = p.tickCount - w.last > QUICK ? 1 : w.crouched + 1;
        w.last = p.tickCount;
        Carry.shows(p, Lives.of(p.level().getServer()).get(w.who), Poses.COPY);
        return w.crouched >= CROUCHES;
    }

    static void clear() {
        WALKS.clear();
    }
}
