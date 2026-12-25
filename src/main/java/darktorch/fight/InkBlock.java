package darktorch.fight;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Ink to stand in: slow, and it gets in the eyes. */
public final class InkBlock extends Block {
    private static final VoxelShape DEEP = Block.box(0, 0, 0, 16, 14, 16);

    public InkBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return DEEP;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity e, InsideBlockEffectApplier applier, boolean precise) {
        if (!(e instanceof Player p) || p.isSpectator() || p.getAbilities().flying) return;
        p.setDeltaMovement(p.getDeltaMovement().multiply(0.7, 1, 0.7));
        if (!level.isClientSide() && p.tickCount % 10 == 0) {
            p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 1, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
        }
    }
}
