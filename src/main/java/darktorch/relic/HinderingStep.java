package darktorch.relic;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Hindering Step (relics/build-entries/02-chokmah.md; relics/round-2026-12-28-c.md section 5: the Hinderer's relic, won by fooling it a
 * third time, once for each player, and found nowhere else). While you sprint on solid ground, a wall 3 wide and 2 high rises behind you
 * every 5 blocks, across your path, of Chokmah's wheel stone. Each stands 8 seconds and crumbles; at most four stand at once. It stops
 * everyone, you too. Broken by hand in a second, it drops nothing. It needs solid ground under all three columns, never replaces a block,
 * never rises where a creature stands or where its wearer may not build, and leaves nothing behind (its blocks are scheduled to go, and
 * the schedule is saved with them). Provisional, for AL's review.
 */
public final class HinderingStep {
    private HinderingStep() {}

    public static final double EVERY = 5;
    public static final int STANDS = 8 * 20, AT_ONCE = 4, WIDE = 3, HIGH = 2;
    /** How far behind the wearer the wall rises, in blocks. */
    static final double BEHIND = 2;

    private static final Map<UUID, Vec3> LAST = new HashMap<>();
    private static final Map<UUID, Deque<Long>> STANDING = new HashMap<>();

    static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        LAST.clear();
        STANDING.clear();
    }

    /** Every tick for every player. */
    static void tick(ServerPlayer p) {
        if (!p.isSprinting() || !p.onGround() || p.isPassenger() || !Relics.isWorn(p, Relics.HINDERING_STEP.get())) {
            LAST.remove(p.getUUID());
            return;
        }
        Vec3 last = LAST.get(p.getUUID());
        if (last == null) {
            LAST.put(p.getUUID(), p.position());
            return;
        }
        if (last.distanceToSqr(p.position().x, last.y, p.position().z) < EVERY * EVERY) return;
        Vec3 way = p.position().subtract(last).multiply(1, 0, 1);
        LAST.put(p.getUUID(), p.position());
        raise(p.level(), p, way);
    }

    /** A wall behind the wearer, across the way they're going. Returns whether it rose. */
    public static boolean raise(ServerLevel level, ServerPlayer p, Vec3 way) {
        long now = level.getGameTime();
        Deque<Long> up = STANDING.computeIfAbsent(p.getUUID(), k -> new ArrayDeque<>());
        while (!up.isEmpty() && up.peekFirst() <= now) up.pollFirst();
        if (up.size() >= AT_ONCE || way.lengthSqr() < 1e-6) return false;
        Direction going = Direction.getApproximateNearest(way.x, 0, way.z);
        Direction across = going.getClockWise();
        BlockPos middle = BlockPos.containing(p.position().subtract(going.getStepX() * BEHIND, 0, going.getStepZ() * BEHIND));
        List<BlockPos> wall = new ArrayList<>();
        for (int i = -WIDE / 2; i <= WIDE / 2; i++) {
            BlockPos foot = middle.relative(across, i);
            // Solid ground under every column, so it never bridges the void.
            if (!level.getBlockState(foot.below()).isFaceSturdy(level, foot.below(), Direction.UP)) return false;
            for (int dy = 0; dy < HIGH; dy++) {
                BlockPos at = foot.above(dy);
                if (!level.getBlockState(at).isAir() || !level.mayInteract(p, at) || !p.mayBuild()) return false;
                wall.add(at);
            }
        }
        AABB box = new AABB(wall.getFirst()).minmax(new AABB(wall.getLast()));
        if (!level.getEntities((net.minecraft.world.entity.Entity) null, box, e -> e.isAlive() && !e.isSpectator()).isEmpty()) return false;
        BlockState stone = Relics.HINDERING_WALL.get().defaultBlockState();
        for (BlockPos at : wall) {
            level.setBlock(at, stone, 3);
            level.scheduleTick(at, stone.getBlock(), STANDS);
        }
        up.addLast(now + STANDS);
        level.playSound(null, middle, SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 1, 0.6f);
        return true;
    }

    /** For tests. */
    public static void forget(ServerPlayer p) {
        LAST.remove(p.getUUID());
        STANDING.remove(p.getUUID());
    }
}
