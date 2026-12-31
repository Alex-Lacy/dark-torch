package darktorch.garden.makeshift.life;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import org.jspecify.annotations.Nullable;

/** The first morning: three blocks with two shut dots, standing by the bed where there was nothing the night before. Then one for each other kind of country. */
public final class Arrivals {
    private Arrivals() {}

    /** How far from the bed, in blocks, and how much room the stack needs. */
    private static final int LEAST = 2, MOST = 4, TALL = 3;
    /** Any nearer, and it would be awake before they had looked round. So only if there is nowhere else. */
    private static final double BETTER = 3.2;
    /** How much higher or lower than what it stands by it can be. */
    private static final int UP_OR_DOWN = 2;
    /** Blocks farther that a place counts as when it will only do if there is no other, and when it won't do. */
    public static final double RATHER_NOT = 100, NEVER = Double.POSITIVE_INFINITY;

    public static void morning(PlayerWakeUpEvent e) {
        // Only a night slept through, and not getting up from one that wasn't.
        if (!(e.getEntity() instanceof ServerPlayer p) || e.wakeImmediately() || e.updateLevel() || p.level().dimension() != Level.OVERWORLD) return;
        BlockPos bed = p.getSleepingPos().orElse(p.blockPosition());
        Country here = Country.at(p.level(), bed);
        // Whoever comes first comes wherever that is, in what is worn there.
        if (!came(p, Country.HOME)) comes(p, Country.HOME, here, bed);
        else if (!came(p, here)) comes(p, here, here, bed);
    }

    public static @Nullable Record from(ServerPlayer p, Country c) {
        for (Record r : Records.book(p.level().getServer()).everybody()) if (r.from == c.ordinal() && p.getUUID().equals(r.meant)) return r;
        return null;
    }

    private static boolean came(ServerPlayer p, Country c) {
        return from(p, c) != null;
    }

    /** Null, and there is another chance next time, if there's no room for it. */
    public static @Nullable Makeshift comes(ServerPlayer p, Country who, Country wears, BlockPos by) {
        BlockPos at = spot(p.level(), by, LEAST, MOST, q -> flat(q, by) < BETTER ? RATHER_NOT : 0);
        return at == null ? null : comes(p, who, wears, at, Vec3.atCenterOf(by));
    }

    /** Stands just here, turned to something. */
    public static @Nullable Makeshift comes(ServerPlayer p, Country who, Country wears, BlockPos at, Vec3 faces) {
        ServerLevel level = p.level();
        Record r = new Record();
        r.meant = p.getUUID();
        r.from = who.ordinal();
        r.dots = who.ordinal();
        r.habit = habit(p.getUUID(), who.ordinal());
        r.woken = false;
        r.home = GlobalPos.of(level.dimension(), at);
        for (int i = 0; i < 3; i++) r.wear(i, wears.wears(i));
        Records.add(level.getServer(), r);
        Vec3 stands = Vec3.atBottomCenterOf(at);
        // Full-size blocks stand square with the world.
        return Bodies.make(level, r, stands, Living.squarely(stands, faces));
    }

    /** Each player's twelve have the twelve habits among them, dealt differently for each player. */
    public static int habit(UUID player, int who) {
        List<Integer> all = new ArrayList<>();
        for (int i = 0; i < Makeshift.HABITS; i++) all.add(i);
        java.util.Collections.shuffle(all, new java.util.Random(player.getMostSignificantBits() ^ player.getLeastSignificantBits()));
        return all.get(who % all.size());
    }

    public static double flat(BlockPos a, BlockPos b) {
        return Math.hypot(a.getX() - b.getX(), a.getZ() - b.getZ());
    }

    /** The nearest place to something, so many blocks from it, with room for three blocks. Whoever asks may think some places worse than others: they are so many blocks farther, and {@link #NEVER} is no place at all. */
    public static @Nullable BlockPos spot(ServerLevel level, BlockPos by, double least, double most, ToDoubleFunction<BlockPos> worse) {
        BlockPos best = null;
        double nearest = NEVER;
        int wide = (int) Math.ceil(most);
        for (BlockPos q : BlockPos.betweenClosed(by.offset(-wide, -UP_OR_DOWN, -wide), by.offset(wide, UP_OR_DOWN, wide))) {
            double flat = flat(q, by), d = flat + 2 * Math.abs(q.getY() - by.getY());
            if (flat < least || flat > most || d >= nearest || !stands(level, q)) continue;
            d += worse.applyAsDouble(q);
            if (d >= nearest) continue;
            nearest = d;
            best = q.immutable();
        }
        return best;
    }

    private static boolean stands(ServerLevel level, BlockPos q) {
        if (!level.getBlockState(q.below()).isFaceSturdy(level, q.below(), net.minecraft.core.Direction.UP)) return false;
        for (int i = 0; i < TALL; i++) if (!Bodies.open(level, q.above(i))) return false;
        // Nor in anybody, least of all another one that nobody has woken yet.
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(q).expandTowards(0, TALL - 1, 0)).isEmpty();
    }
}
