package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;

/**
 * A dormant star seed half-buried in the dust. It looks like any star speck, but it glints orange. Come within two
 * blocks and it swells for half a second, then bursts in fire four blocks across. A spent one is only dust.
 */
public class EmberSeedBlock extends Block {
    /** 0 armed, 1 swelling, 2 spent. */
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 2);
    /** Lying in burnt ground, not in dust: only how it looks. */
    public static final BooleanProperty SCORCHED = BooleanProperty.create("scorched");
    private static final int SWELL = 10;
    private static final double BLAST = 2.5;

    public EmberSeedBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STAGE, 0).setValue(SCORCHED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE, SCORCHED);
    }

    /** Called for armed seeds near a player (see AbyssRules). */
    static void wake(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.getValue(STAGE) != 0) return;
        level.setBlock(pos, state.setValue(STAGE, 1), Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, state.getBlock(), SWELL);
        level.playSound(null, pos, SoundEvents.CREEPER_PRIMED, SoundSource.BLOCKS, 0.7f, 1.7f);
        level.sendParticles(ParticleTypes.SMALL_FLAME, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 10, 0.2, 0.1, 0.2, 0.02);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(STAGE) != 1) return;
        level.setBlock(pos, state.setValue(STAGE, 2), Block.UPDATE_CLIENTS);
        double x = pos.getX() + 0.5, y = pos.getY() + 1, z = pos.getZ() + 0.5;
        level.sendParticles(ParticleTypes.FLAME, x, y + 0.4, z, 70, 0.8, 0.6, 0.8, 0.09);
        level.sendParticles(ParticleTypes.LAVA, x, y + 0.2, z, 12, 0.6, 0.2, 0.6, 0);
        level.playSound(null, pos, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 1f, 0.7f);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(BLAST))) {
            if (e.distanceToSqr(x, y, z) > BLAST * BLAST || e.fireImmune()) continue;
            e.igniteForSeconds(4);
            e.hurtServer(level, level.damageSources().inFire(), 4f);
        }
    }

    /** Dug up armed, it goes off in your face. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.player.Player player) {
        if (level instanceof ServerLevel s && state.getValue(STAGE) < 2 && !player.isCreative()) tick(state.setValue(STAGE, 1), s, pos, s.getRandom());
        return super.playerWillDestroy(level, pos, state, player);
    }
}
