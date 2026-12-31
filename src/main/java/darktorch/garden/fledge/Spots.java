package darktorch.garden.fledge;

import darktorch.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The spot near home that a bird likes to sit at by day, which goes by its down (spec 8.2). Those of the Abyss like their perch. */
final class Spots {
    private Spots() {}

    private static final int ROUND = 16, BELOW = 4, ABOVE = 10;
    /** A roof is between these many blocks over the floor. */
    private static final int ROOF_LOW = 2, ROOF_HIGH = 5;
    /** Two birds don't sit nearer than this. */
    private static final double APART = 0.7;
    /** Where it sits on a cauldron's rim and by a campfire: out from the middle, and up. */
    private static final double RIM = 7 / 16.0, LOG = 5 / 16.0, LOG_UP = 4 / 16.0;

    /** The nearest there is to home that nobody has, or null. */
    static Loft.@Nullable Seat of(ServerLevel level, Loft loft, FledgeBird bird) {
        if (loft.home == null || bird.stray()) return null;
        Down down = bird.down();
        if (down == Down.VIOLET) return highest(level, loft, bird);
        BlockPos home = loft.home.pos();
        Loft.Seat best = null;
        double near = Double.MAX_VALUE;
        for (BlockPos at : BlockPos.betweenClosed(home.offset(-ROUND, -BELOW, -ROUND), home.offset(ROUND, ABOVE, ROUND))) {
            double far = at.distSqr(home);
            if (far >= near || far > ROUND * ROUND || !level.isLoaded(at)) continue;
            Loft.Seat seat = at(level, at, down, home);
            if (seat == null || taken(loft, bird, seat.at())) continue;
            best = seat;
            near = far;
        }
        return best;
    }

    /** Whether the spot it's at is still what it likes. */
    static boolean still(ServerLevel level, Loft loft, FledgeBird bird) {
        Loft.Seat has = bird.spot();
        if (has == null || loft.home == null) return false;
        if (bird.down() == Down.VIOLET) return !level.getBlockState(BlockPos.containing(has.at()).below()).isAir();
        for (BlockPos at : new BlockPos[] {BlockPos.containing(has.at()), BlockPos.containing(has.at()).below()}) {
            Loft.Seat seat = at(level, at, bird.down(), loft.home.pos());
            if (seat != null && seat.at().distanceTo(has.at()) < 0.05) return true;
        }
        return false;
    }

    private static boolean taken(Loft loft, FledgeBird bird, Vec3 at) {
        for (FledgeBird b : Lofts.bodies(bird.owner)) if (b != bird && (b.position().distanceTo(at) < APART || b.spot() != null && b.spot().at().distanceTo(at) < APART)) return true;
        return false;
    }

    /** The seat this block gives a bird of that down, or null. */
    private static Loft.@Nullable Seat at(ServerLevel level, BlockPos at, Down down, BlockPos home) {
        BlockState s = level.getBlockState(at);
        return switch (down) {
            case DUN -> s.is(Blocks.HAY_BLOCK) && free(level, at.above()) ? on(at, 1, home) : null;
            case FROST -> (s.is(BlockTags.SNOW) || s.is(BlockTags.ICE)) && free(level, at.above()) ? new Loft.Seat(top(level, at), toward(at, home)) : null;
            // It needn't have water in it.
            case BRINE -> (s.is(Blocks.WATER_CAULDRON) || s.is(Blocks.CAULDRON)) && free(level, at.above()) ? beside(at, home, RIM, 1) : null;
            case SLATE -> level.canSeeSky(at) || !free(level, at) || !floor(level, at) || !roof(level, at) ? null : on(at, 0, home);
            case SOOT -> {
                if (!s.is(ModBlocks.DARK_TORCH.get()) && !s.is(ModBlocks.DARK_WALL_TORCH.get())) yield null;
                for (Direction d : Direction.Plane.HORIZONTAL) if (free(level, at.relative(d)) && floor(level, at.relative(d))) yield on(at.relative(d), 0, home);
                yield null;
            }
            case EMBER -> s.getBlock() instanceof CampfireBlock && s.getValue(CampfireBlock.LIT) && free(level, at.above()) ? beside(at, home, LOG, LOG_UP) : null;
            default -> null;
        };
    }

    private static boolean free(ServerLevel level, BlockPos at) {
        BlockState s = level.getBlockState(at);
        return s.getCollisionShape(level, at).isEmpty() && s.getFluidState().isEmpty();
    }

    private static boolean floor(ServerLevel level, BlockPos at) {
        return level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP);
    }

    private static boolean roof(ServerLevel level, BlockPos at) {
        for (int up = 1; up <= ROOF_HIGH; up++) if (!free(level, at.above(up))) return up >= ROOF_LOW;
        return false;
    }

    private static Vec3 top(ServerLevel level, BlockPos at) {
        var shape = level.getBlockState(at).getCollisionShape(level, at);
        return Vec3.atBottomCenterOf(at).add(0, shape.isEmpty() ? 0 : shape.max(Direction.Axis.Y), 0);
    }

    private static Loft.Seat on(BlockPos at, double up, BlockPos home) {
        return new Loft.Seat(Vec3.atBottomCenterOf(at).add(0, up, 0), toward(at, home));
    }

    /** On the side of a block that's nearer home. */
    private static Loft.Seat beside(BlockPos at, BlockPos home, double out, double up) {
        Direction d = Direction.getApproximateNearest(home.getX() - at.getX(), 0, home.getZ() - at.getZ());
        if (d.getAxis() == Direction.Axis.Y) d = Direction.NORTH;
        return new Loft.Seat(Vec3.atBottomCenterOf(at).add(d.getStepX() * out, up, d.getStepZ() * out), d.toYRot());
    }

    /** Facing home, by quarter turns. */
    private static float toward(BlockPos at, BlockPos home) {
        Direction d = Direction.getApproximateNearest(home.getX() - at.getX(), 0, home.getZ() - at.getZ());
        return d.getAxis() == Direction.Axis.Y ? 0 : d.toYRot();
    }

    /** The top of the highest thing about the loft. */
    private static Loft.@Nullable Seat highest(ServerLevel level, Loft loft, FledgeBird bird) {
        BlockPos home = loft.home.pos(), best = null;
        for (int x = -ROUND; x <= ROUND; x++) for (int z = -ROUND; z <= ROUND; z++) {
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, home.offset(x, 0, z));
            if (best != null && top.getY() <= best.getY() || taken(loft, bird, Vec3.atBottomCenterOf(top))) continue;
            best = top;
        }
        // On flat land no spot is the highest.
        return best == null || best.getY() <= home.getY() + 1 ? null : on(best, 0, home);
    }
}
