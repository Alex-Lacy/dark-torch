package io.github.alexlacy.darktorch.endgame;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * The Essence Condenser. Right-click it with a stack to feed it the ingredients of a condensing recipe
 * (darktorch:condensing, see CondensingRecipe), in any order; universal essence is 64 World, 16 Grove and
 * 16 Terra Essence. It glows brighter the further along it is, and when every ingredient is in it condenses
 * them. What it has been fed is kept in its block entity, and given back if it is broken. (See Condensing.)
 */
public class CondenserBlock extends Block implements net.minecraft.world.level.block.EntityBlock {
    /** How far along it is, 0 (empty) to 3 (one ingredient short of done, for a three-part recipe). */
    public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 3);

    public CondenserBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CHARGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGE);
    }

    @Override
    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CondenserBlockEntity(pos, state);
    }

    static int charges(BlockState s) {
        return s.getValue(CHARGE);
    }

    static int light(BlockState s) {
        return 3 + charges(s) * 4;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int n = charges(state);
        // Enchanting glyphs drawn in from around it, faster the fuller it is.
        for (int i = 0; i < 1 + n * 2; i++) {
            double a = random.nextDouble() * Math.PI * 2, r = 1.2 + random.nextDouble();
            level.addParticle(ParticleTypes.ENCHANT, pos.getX() + 0.5 + Math.cos(a) * r, pos.getY() + 1.6 + random.nextDouble(), pos.getZ() + 0.5 + Math.sin(a) * r,
                    -Math.cos(a) * r, -0.8, -Math.sin(a) * r);
        }
        if (n > 0 && random.nextInt(4 - n) == 0)
            level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, (random.nextDouble() - 0.5) * 0.02, 0.04, (random.nextDouble() - 0.5) * 0.02);
    }
}
