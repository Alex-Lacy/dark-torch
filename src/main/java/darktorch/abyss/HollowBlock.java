package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The mist at the back of a hollow in the foot of the Tree. Walk into it and you're in Chesed. */
public class HollowBlock extends Block {
    public HollowBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState beside, net.minecraft.core.Direction side) {
        return beside.is(this) || super.skipRendering(state, beside, side);
    }

    @Override
    protected VoxelShape getEntityInsideCollisionShape(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return Shapes.block();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity e, InsideBlockEffectApplier effects, boolean intersects) {
        if (!(level instanceof ServerLevel server) || level.dimension() != Abyss.LEVEL || !(e instanceof Player || e instanceof ItemEntity) || e.isPassenger() || e.isRemoved()) return;
        if (AbyssRules.slab(e) == AbyssMap.DAAT) server.getServer().schedule(new net.minecraft.server.TickTask(server.getServer().getTickCount(), () -> {
            if (!e.isRemoved() && AbyssRules.slab(e) == AbyssMap.DAAT) Daat.through(server, e);
        }));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) level.addParticle(ParticleTypes.WHITE_ASH, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), 0, 0.02, 0);
    }
}
