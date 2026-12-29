package darktorch.abyss.mob;

import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Slabs;
import darktorch.abyss.WideGaps;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Where the Lift Ophanim hang: in a few of Chokmah's widest gaps and nowhere else, always the same ones, each with a Pull Ophan beside it. They used
 * to be set under anyone who dived; AL took that out (28 December: "keep them rarely in some of the widest gaps").
 */
public final class LiftOphans {
    private LiftOphans() {}

    /** Looked for this often, so many of {@link WideGaps}' cubes round somebody, up, and down, which is where they'd be falling to. */
    private static final int EVERY = 10, ROUND = 1, UP = 1, DOWN = 3;
    /** How long a place stays empty after its wheel is killed, in ticks. */
    public static final int EMPTY = 24000;
    /** A wheel goes, and its place is free for it again, when nobody is this near. */
    static final double GOES = 300;

    private record Cell(int x, int y, int z) {}

    private static final Map<Cell, Optional<double[]>> PLACES = new HashMap<>();
    private static final Map<Cell, LiftOphan> THERE = new HashMap<>();
    private static final Map<Cell, Long> KILLED = new HashMap<>();
    private static @Nullable AbyssMap of;

    static void forget() {
        PLACES.clear();
        THERE.clear();
        KILLED.clear();
        of = null;
        swept = 0;
    }

    static void tick(ServerLevel level, AbyssMap map, ServerPlayer p) {
        if ((level.getGameTime() + p.getId()) % EVERY != 0) return;
        if (level.getGameTime() - swept >= SWEEP) sweep(level.getGameTime());
        if (Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ())) != AbyssMap.CHOKMAH) return;
        if (of != map || PLACES.size() > 8192) {
            PLACES.clear();
            of = map;
        }
        Vec3 v = Slabs.virtual(p.position()), off = p.position().subtract(v);
        int cx = Math.floorDiv((int) Math.floor(v.x), WideGaps.CELL), cy = Math.floorDiv((int) Math.floor(v.y), WideGaps.CELL), cz = Math.floorDiv((int) Math.floor(v.z), WideGaps.CELL);
        for (int x = -ROUND; x <= ROUND; x++) for (int z = -ROUND; z <= ROUND; z++) for (int y = -DOWN; y <= UP; y++) {
            Cell c = new Cell(cx + x, cy + y, cz + z);
            double[] at = PLACES.computeIfAbsent(c, k -> Optional.ofNullable(WideGaps.in(map, k.x, k.y, k.z))).orElse(null);
            if (at != null) hang(level, map, c, new Vec3(at[0], at[1], at[2]).add(off));
        }
    }

    /** How often wheels that have gone, and places empty long enough, are forgotten, in ticks. */
    private static final int SWEEP = 1200;
    private static long swept;

    /** Forgets each wheel that has gone (noting when a killed one died) and each kill whose place is free again, so neither piles up while the server runs. */
    public static void sweep(long now) {
        swept = now;
        THERE.entrySet().removeIf(e -> {
            LiftOphan o = e.getValue();
            if (o.isAlive()) return false;
            if (o.isDeadOrDying()) KILLED.putIfAbsent(e.getKey(), now);
            return true;
        });
        KILLED.values().removeIf(t -> now - t >= EMPTY);
    }

    /** For the tests: how many wheels and kills are remembered. */
    public static int remembered() {
        return THERE.size() + KILLED.size();
    }

    /** For the tests: as if this wheel had been hung somewhere nobody is. */
    public static void hung(LiftOphan o) {
        THERE.put(new Cell(Integer.MIN_VALUE + THERE.size(), o.getId(), 0), o);
    }

    private static void hang(ServerLevel level, AbyssMap map, Cell c, Vec3 at) {
        LiftOphan was = THERE.get(c);
        if (was != null) {
            if (was.isAlive()) return;
            THERE.remove(c);
            if (was.isDeadOrDying()) KILLED.put(c, level.getGameTime());
        }
        Long killed = KILLED.get(c);
        if (killed != null && level.getGameTime() - killed < EMPTY) return;
        KILLED.remove(c);
        // What somebody has built there, or a star's fire, keeps it away.
        if (!level.isPositionEntityTicking(BlockPos.containing(at)) || !open(level, map, at) || !AbyssSpawner.clear(map, BlockPos.containing(at))) return;
        LiftOphan o = ChokmahMobs.LIFT_OPHAN.get().spawn(level, BlockPos.containing(at), EntitySpawnReason.NATURAL);
        if (o == null) return;
        o.hangs();
        THERE.put(c, o);
        double a = level.getRandom().nextDouble() * Math.PI * 2;
        Vec3 beside = at.add(Math.cos(a) * 11, 2, Math.sin(a) * 11);
        if (!AbyssRules.ready(level, BlockPos.containing(beside)) || !AbyssSpawner.open(level, BlockPos.containing(beside))) return;
        // Its Pull Ophan is saved with the world and may still be here from before: one, not one more each time it comes back.
        if (!level.getEntitiesOfClass(LesserOphan.class, new net.minecraft.world.phys.AABB(at, at).inflate(16), l -> l.kind() == LesserOphan.Kind.PULL).isEmpty()) return;
        LesserOphan pull = ChokmahMobs.LESSER_OPHAN.get().spawn(level, BlockPos.containing(beside), EntitySpawnReason.NATURAL);
        if (pull == null) return;
        pull.setKind(LesserOphan.Kind.PULL);
        pull.waits();
    }

    /** Clear air with a little room round it, and not in a star's fire, where nothing follows. */
    static boolean open(ServerLevel level, @Nullable AbyssMap map, Vec3 at) {
        BlockPos p = BlockPos.containing(at);
        for (int dx = -5; dx <= 5; dx += 5) for (int dz = -5; dz <= 5; dz += 5) {
            BlockPos q = p.offset(dx, 0, dz);
            if (!AbyssRules.ready(level, q) || !AbyssSpawner.open(level, q) || !AbyssSpawner.open(level, q.above())) return false;
        }
        return map == null || !darktorch.abyss.StarLife.burns(map, Slabs.virtualX(p.getX()), p.getY(), Slabs.virtualZ(p.getZ()), 4);
    }
}
