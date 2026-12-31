package darktorch.garden.goat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Coming home: what lets a goat lick again, and what brings somebody their first kid (goat concept, sections 3 and 4). */
final class Homecoming {
    private Homecoming() {}

    /** Blocks: how near the post is home, how far off is away, and how near their bed somebody has to come for a kid to be there. */
    static final int HOME = 12, AWAY = 64, BED = 8;
    /** Blocks: how near where they wake a first kid waits, and how much room it leaves them. */
    private static final int WAITS = 4, CLEAR = 2;
    /** The least light it comes in: day, or a lamp. By moonlight it's four. */
    static final int LIGHT = 8;
    /** How far off a monster that's after them keeps a kid from coming. */
    private static final int HUNTED = 24;

    /** Those who've just come back from the dead, and where. */
    private static final Map<UUID, BlockPos> DIED = new HashMap<>();
    /** Those who've gone a long way from their post, and those who are back, until when their goats say so and which of them have. */
    private static final Set<UUID> OUT = new HashSet<>();
    private static final Map<UUID, Back> BACK = new HashMap<>();
    /** Ticks: how long after somebody's back a goat still greets them, if it was busy. */
    private static final int GREETS = 200;

    private record Back(int until, Set<UUID> greeted) {}

    static void clear() {
        DIED.clear();
        OUT.clear();
        BACK.clear();
    }

    static void left(UUID who) {
        DIED.remove(who);
        OUT.remove(who);
        BACK.remove(who);
    }

    /** They died, or went to another dimension: whichever goats have licked, that's behind them now. */
    static void wasAway(ServerPlayer p) {
        for (UUID g : Kept.of(p).licked().keySet()) Kept.licked(p, g, true);
    }

    static void respawned(ServerPlayer p) {
        wasAway(p);
        DIED.put(p.getUUID(), p.blockPosition());
    }

    /** Every half second. */
    static void pass(ServerPlayer p) {
        if (!p.isAlive() || p.isSpectator()) return;
        Fold fold = Fold.of(p.level().getServer());
        List<GoatRecord> own = fold.of(p.getUUID());
        Map<UUID, Boolean> licked = new HashMap<>(Kept.of(p).licked());
        for (GoatRecord g : own) {
            Boolean away = licked.remove(g.id);
            if (away == null) continue;
            GlobalPos home = g.waits != null ? g.waits : g.post;
            // One that isn't tied yet goes with its owner. Wherever they sleep is home.
            if (home == null) home = bed(p);
            boolean here = home.dimension() == p.level().dimension();
            double far = here ? Math.sqrt(Vec3.atBottomCenterOf(home.pos()).distanceToSqr(p.position())) : Double.MAX_VALUE;
            if (far > AWAY) Kept.licked(p, g.id, true);
            else if (away && far <= HOME) Kept.licked(p, g.id, null);
        }
        greets(p, own);
        // Goats that are nobody's now, or never were.
        for (UUID gone : licked.keySet()) if (fold.get(gone) == null) Kept.licked(p, gone, null);
        // For as long as they're still about where they woke.
        BlockPos woke = DIED.remove(p.getUUID());
        boolean died = woke != null && woke.closerToCenterThan(p.position(), BED);
        if (own.isEmpty() && !Kept.of(p).waiting().isEmpty()) first(p, fold, died ? woke : null);
    }

    /** When their owner comes home the goats at the post greet them, one after another. After a death they do more than that: {@link FlockLife}. */
    private static void greets(ServerPlayer p, List<GoatRecord> own) {
        GlobalPos post = own.stream().filter(g -> g.home() && g.post != null).map(g -> g.post).findFirst().orElse(null);
        if (post == null) return;
        double far = post.dimension() == p.level().dimension() ? Math.sqrt(Vec3.atBottomCenterOf(post.pos()).distanceToSqr(p.position())) : Double.MAX_VALUE;
        int now = p.level().getServer().getTickCount();
        if (far > AWAY) OUT.add(p.getUUID());
        else if (far <= HOME && OUT.remove(p.getUUID()) && !FlockLife.died(p)) BACK.put(p.getUUID(), new Back(now + GREETS, new HashSet<>()));
        Back b = BACK.get(p.getUUID());
        if (b == null) return;
        if (now > b.until || b.greeted.size() >= own.stream().filter(g -> !g.fixed() || g.family.stands).count()) {
            BACK.remove(p.getUUID());
            return;
        }
        for (Kid kid : Lick.bodies(p)) {
            if (b.greeted.contains(kid.of()) || kid.level() != p.level() || kid.busy() || kid.heldBy() != null || kid.idle.going() || !kid.onGround()) continue;
            b.greeted.add(kid.of());
            kid.face(p);
            kid.play(Kid.Act.GREET);
            return;
        }
    }

    /** Where they wake up if they die: their bed, or where the world begins. */
    static GlobalPos bed(ServerPlayer p) {
        ServerPlayer.RespawnConfig c = p.getRespawnConfig();
        var at = c != null ? c.respawnData() : p.level().getServer().getRespawnData();
        return GlobalPos.of(at.dimension(), at.pos());
    }

    private static void first(ServerPlayer p, Fold fold, @org.jspecify.annotations.Nullable BlockPos woke) {
        GlobalPos bed = bed(p);
        if (woke == null && (bed.dimension() != p.level().dimension() || Vec3.atBottomCenterOf(bed.pos()).distanceToSqr(p.position()) > BED * BED || hunted(p))) return;
        // Just back from the dead, the ground round them may not be running yet. It comes as soon as there's somewhere in sight to stand, and light there.
        BlockPos at = p.onGround() ? beside(p) : null;
        if (at == null) {
            if (woke != null) DIED.put(p.getUUID(), woke);
            return;
        }
        fold.arrive(p, at);
        p.sendOverlayMessage(Component.translatable("garden_goat.games.waiting"));
    }

    private static boolean hunted(ServerPlayer p) {
        return !p.level().getEntitiesOfClass(Mob.class, new AABB(p.blockPosition()).inflate(HUNTED), m -> m.isAlive() && m.getTarget() == p).isEmpty();
    }

    /** Somewhere in plain view of them and within four blocks of where they wake, or of them if they woke farther off. Never beside them, as much in front as may be, and never in the dark. Null if there's nowhere. */
    static @org.jspecify.annotations.Nullable BlockPos beside(ServerPlayer p) {
        ServerLevel level = p.level();
        GlobalPos bed = bed(p);
        BlockPos middle = bed.dimension() == level.dimension() && bed.pos().closerToCenterThan(p.position(), BED) ? bed.pos() : p.blockPosition(), best = null;
        double least = Double.MAX_VALUE;
        for (int x = -WAITS; x <= WAITS; x++) for (int z = -WAITS; z <= WAITS; z++) for (int y = 2; y >= -3; y--) {
            BlockPos at = middle.offset(x, y, z);
            double dx = at.getX() + 0.5 - p.getX(), dz = at.getZ() + 0.5 - p.getZ(), far = Math.hypot(dx, dz);
            if (x * x + z * z > WAITS * WAITS || far < CLEAR || !level.getBlockState(at.below()).isFaceSturdy(level, at.below(), net.minecraft.core.Direction.UP) || !Perches.stands(level, at.below()) || level.getMaxLocalRawBrightness(at) < LIGHT) continue;
            double aside = Math.abs(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(Math.atan2(-dx, dz)) - p.getYRot()));
            // Anywhere they can see without turning round is as good.
            double mark = Math.max(0, aside - 30) / 10 + Math.abs(far - 3);
            if (mark >= least || !sees(p, at)) continue;
            least = mark;
            best = at;
        }
        return best;
    }

    private static boolean sees(ServerPlayer p, BlockPos at) {
        return p.level().clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(), Vec3.atCenterOf(at), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p))
                .getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }
}
