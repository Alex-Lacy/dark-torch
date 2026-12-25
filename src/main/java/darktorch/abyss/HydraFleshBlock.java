package darktorch.abyss;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/** What there is to walk into of the Hydra's body, which is drawn over it. It's there for as long as the {@link darktorch.abyss.mob.Hydra Hydra} is. */
public final class HydraFleshBlock extends Block {
    public HydraFleshBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }
}
