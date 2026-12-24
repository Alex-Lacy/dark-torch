package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Pale, brittle blades that crumble when anything walks through, so a path through them stays to be seen. */
public class GhostGrassBlock extends AbyssPlantBlock {
    public GhostGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean past) {
        if (!level.isClientSide() && entity instanceof LivingEntity && !entity.isSpectator()) level.destroyBlock(pos, false, entity);
    }
}
