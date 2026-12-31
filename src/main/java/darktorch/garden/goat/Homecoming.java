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
    /** How far off a monster that's after them keeps a kid from coming. */
    private static final int HUNTED = 24;

    /** Those who've just come back from the dead. */
    private static final Set<UUID> DIED = new HashSet<>();

    static void clear() {
        DIED.clear();
    }

    static void left(UUID who) {
        DIED.remove(who);
    }

    /** They died, or went to another dimension: whichever goats have licked, that's behind them now. */
    static void wasAway(ServerPlayer p) {
        for (UUID g : Kept.of(p).licked().keySet()) Kept.licked(p, g, true);
    }

    static void respawned(ServerPlayer p) {
        wasAway(p);
        DIED.add(p.getUUID());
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
        // Goats that are nobody's now, or never were.
        for (UUID gone : licked.keySet()) if (fold.get(gone) == null) Kept.licked(p, gone, null);
        boolean died = DIED.remove(p.getUUID());
        if (own.isEmpty() && !Kept.of(p).waiting().isEmpty()) first(p, fold, died);
    }

    /** Where they wake up if they die: their bed, or where the world begins. */
    static GlobalPos bed(ServerPlayer p) {
        ServerPlayer.RespawnConfig c = p.getRespawnConfig();
        var at = c != null ? c.respawnData() : p.level().getServer().getRespawnData();
        return GlobalPos.of(at.dimension(), at.pos());
    }

    private static void first(ServerPlayer p, Fold fold, boolean died) {
        GlobalPos bed = bed(p);
        if (!died && (bed.dimension() != p.level().dimension() || Vec3.atBottomCenterOf(bed.pos()).distanceToSqr(p.position()) > BED * BED || hunted(p))) return;
        // Just back from the dead, the ground round them may not be running yet. It comes as soon as there's somewhere in sight to stand.
        BlockPos at = p.onGround() ? beside(p) : null;
        if (at == null) {
            if (died) DIED.add(p.getUUID());
            return;
        }
        fold.arrive(p, at);
        p.sendOverlayMessage(Component.translatable("garden_goat.games.waiting"));
    }

    private static boolean hunted(ServerPlayer p) {
        return !p.level().getEntitiesOfClass(Mob.class, new AABB(p.blockPosition()).inflate(HUNTED), m -> m.isAlive() && m.getTarget() == p).isEmpty();
    }

    /** Somewhere in plain view of them, two to four blocks in front, or null. */
    static @org.jspecify.annotations.Nullable BlockPos beside(ServerPlayer p) {
        ServerLevel level = p.level();
        for (int far = 3; far >= 1; far--) for (int turn : new int[] {0, 30, -30, 60, -60, 100, -100, 150, -150}) {
            double a = Math.toRadians(p.getYRot() + turn);
            BlockPos at = BlockPos.containing(p.getX() - Math.sin(a) * far, p.getY() + 1, p.getZ() + Math.cos(a) * far);
            for (int k = 0; k < 4; k++, at = at.below()) if (level.getBlockState(at.below()).isFaceSturdy(level, at.below(), net.minecraft.core.Direction.UP) && Perches.stands(level, at.below())) {
                if (sees(p, at)) return at;
                break;
            }
        }
        return null;
    }

    private static boolean sees(ServerPlayer p, BlockPos at) {
        return p.level().clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(), Vec3.atCenterOf(at), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p))
                .getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }
}
