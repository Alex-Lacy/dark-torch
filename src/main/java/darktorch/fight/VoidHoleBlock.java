package darktorch.fight;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A hole a block wide that's only there from above: from any other side it's the stone it was made in. Whatever drops into it is under the
 * bottom of the world.
 */
public class VoidHoleBlock extends Block {
    /** How far down it something has to be before it's gone, so that it's seen to fall. */
    private static final double IN = 0.4;
    /** On whatever has gone down one, while it's under the world. */
    public static final String FELL = "darktorch_void_hole";

    public VoidHoleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity e, InsideBlockEffectApplier effects, boolean precise) {
        if (level.isClientSide() || e.isSpectator() || e instanceof Fight<?> || e instanceof Prop || e instanceof net.minecraft.world.entity.ExperienceOrb || e.isPassenger() || e.getY() > pos.getY() + IN) return;
        // Where the void starts to hurt; and marked, so that falling on below the world doesn't carry it down to the next floor.
        e.addTag(FELL);
        e.teleportTo(pos.getX() + 0.5, level.getMinY() - 66, pos.getZ() + 0.5);
    }

    /** Opens one in the floor, and moves whoever's standing there off it. */
    public static void opens(ServerLevel level, BlockPos at) {
        Vec3 safe = beside(level, at);
        for (Entity e : level.getEntities((Entity) null, new AABB(at).move(0, 1, 0), e -> !(e instanceof Fight<?>) && !(e instanceof Prop) && !e.isSpectator())) e.teleportTo(safe.x, safe.y, safe.z);
        level.setBlock(at, FightMobs.VOID_HOLE.get().defaultBlockState(), 3);
    }

    /** Somewhere to stand, or to put something down, two blocks from a hole. */
    static Vec3 beside(ServerLevel level, BlockPos hole) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos q = hole.relative(d, 2);
            if (level.getBlockState(q).isCollisionShapeFullBlock(level, q) && level.getBlockState(q.above()).getCollisionShape(level, q.above()).isEmpty()) return Vec3.atBottomCenterOf(q.above());
        }
        return Vec3.atBottomCenterOf(hole.above()).add(2, 0, 0);
    }
}
