package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * A fire of black flames. It cooks like its twin (vanilla's campfire block entity, which Dark Torch adds
 * these blocks to) but gives no smoke; instead it drinks light and pulls a column of shadow down into itself.
 */
public class DarkCampfireBlock extends CampfireBlock implements DarkSource {
    private final Block twin;

    public DarkCampfireBlock(Block twin, int fireDamage, Properties properties) {
        super(false, fireDamage, properties);
        this.twin = twin;
    }

    @Override
    public Block twin() {
        return twin;
    }

    /** Cooking runs on the server as vanilla's; the client ticker (cooking smoke) is left out: black fire has no smoke. */
    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : super.getTicker(level, state, type);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        for (int i = 0; i < 2; i++) {
            VoidMotes.flame(level, random, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.5 + random.nextDouble() * 0.3, pos.getZ() + 0.3 + random.nextDouble() * 0.4);
        }
        VoidMotes.drift(state, level, pos, random, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5);
    }
}
