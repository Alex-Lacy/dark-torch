package io.github.alexlacy.darktorch.endgame;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * The Essence Condenser. Right-click it with a stack of essence to feed it: 64 World Essence, 16 Grove
 * Essence, 16 Terra Essence, in any order. Each charge lights it further; when all three are in it
 * condenses them into one Universal Essence. (See EndgameEvents.)
 */
public class CondenserBlock extends Block {
    public static final BooleanProperty WORLD = BooleanProperty.create("world");
    public static final BooleanProperty GROVE = BooleanProperty.create("grove");
    public static final BooleanProperty TERRA = BooleanProperty.create("terra");

    public CondenserBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(WORLD, false).setValue(GROVE, false).setValue(TERRA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WORLD, GROVE, TERRA);
    }

    static int charges(BlockState s) {
        return (s.getValue(WORLD) ? 1 : 0) + (s.getValue(GROVE) ? 1 : 0) + (s.getValue(TERRA) ? 1 : 0);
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
