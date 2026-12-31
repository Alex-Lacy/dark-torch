package darktorch.garden.makeshift.walk;

import darktorch.garden.makeshift.Makeshift;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.jspecify.annotations.Nullable;

/** Finds its way by what its feet can do: how high they get it, and whether water holds it up. */
public final class Feet extends GroundPathNavigation {
    public Feet(Makeshift m, Level level) {
        super(m, level);
    }

    void shod(Walk walk) {
        stop();
        setCanFloat(walk.floats);
        // Metal goes through a pond as if it weren't there, and stone can't be sure of getting out again.
        float water = walk instanceof MetalStomp ? 0 : walk.floats ? 1 : 8;
        mob.setPathfindingMalus(PathType.WATER, water);
        mob.setPathfindingMalus(PathType.WATER_BORDER, 0);
    }

    @Override
    protected PathFinder createPathFinder(int most) {
        nodeEvaluator = new Ground();
        return new PathFinder(nodeEvaluator, most);
    }

    private static final class Ground extends WalkNodeEvaluator {
        @Override
        protected @Nullable Node findAcceptedNode(int x, int y, int z, int jumps, double from, Direction way, PathType here) {
            Node n = super.findAcceptedNode(x, y, z, jumps, from, way, here);
            if (n == null || n.costMalus < 0) return n;
            Walk walk = ((Makeshift) mob).walk();
            if (!walk.floats && n.type == PathType.WATER) n = bottom(n);
            BlockPos at = new BlockPos(n.x, n.y, n.z);
            double rise = getFloorLevel(at) - from;
            // Stairs, met from the front, are two half steps.
            BlockState under = currentContext.getBlockState(at.below());
            if (under.getBlock() instanceof StairBlock && under.getValue(StairBlock.HALF) == Half.BOTTOM && under.getValue(StairBlock.FACING) == way) rise -= 0.5;
            // Some feet get higher off some things.
            BlockState off = currentContext.getBlockState(BlockPos.containing(x - way.getStepX(), from - 0.01, z - way.getStepZ()));
            return rise > Math.max(walk.climbsOff(off), 0.6) + 0.01 ? null : n;
        }

        private Node bottom(Node n) {
            int y = n.y;
            while (y > mob.level().getMinY() && getCachedPathType(n.x, y - 1, n.z) == PathType.WATER) y--;
            if (y == n.y) return n;
            Node low = getNode(n.x, y, n.z);
            low.type = PathType.WATER;
            low.costMalus = Math.max(low.costMalus, mob.getPathfindingMalus(PathType.WATER));
            return low;
        }
    }
}
