package io.github.alexlacy.darktorch.endgame;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.KelpBlock;
import net.minecraft.world.level.block.KelpPlantBlock;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.SeagrassBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Blasphemous Soil: an automatic harvester. Anything can be planted on it (it counts as dirt, and as wet
 * farmland, soul sand and sand to the plants that want those), and grows in any light. Whatever finishes
 * growing on it is harvested whole the moment it does, drops piled on the soil, and never replanted;
 * trees grown from it come down a layer at a time from the bottom up (see SoilHarvest). No growth,
 * spreading or mob may change the soil. With Dominion, it's in #dominion:ignores_growth_lock.
 */
public class BlasphemousSoilBlock extends Block {
    public BlasphemousSoilBlock(Properties properties) {
        super(properties);
    }

    /**
     * Every plant may stand on it, but water plants (left to their own rules) and sugar cane and bamboo,
     * which the soil already supports by tag, and whose own rules (cane wants water beside it) still apply.
     */
    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPosition, Direction facing, BlockState plant) {
        if (facing != Direction.UP) return TriState.DEFAULT;
        Block b = plant.getBlock();
        if (b instanceof KelpBlock || b instanceof KelpPlantBlock || b instanceof SeagrassBlock || b instanceof TallSeagrassBlock || b instanceof SeaPickleBlock
                || b instanceof SugarCaneBlock || b instanceof BambooStalkBlock || b instanceof BambooSaplingBlock) return TriState.DEFAULT;
        return TriState.TRUE;
    }

    /** Crops on it grow as on fully moist farmland, which never dries out or gets trampled. */
    @Override
    public boolean isFertile(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(6) == 0)
            level.addParticle(ParticleTypes.CRIMSON_SPORE, pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), 0, 0, 0);
    }
}
