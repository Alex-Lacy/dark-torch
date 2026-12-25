package darktorch.abyss;

import darktorch.abyss.mob.ChesedBeasts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** What a dew frog leaves when it's eaten a spark. It stings any creature that touches it, and storms are drawn to it. */
public class StormlightBlock extends Block {
    /** How far off it draws one bolt of each volley from. */
    public static final int LURES = 12;
    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 7, 12);

    public StormlightBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.isFaceFull(level.getBlockState(pos.below()).getCollisionShape(level, pos.below()), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos other, BlockState now, RandomSource random) {
        return side == Direction.DOWN && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, ticks, pos, side, other, now, random);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof Mob m) || m instanceof ChesedBeasts.DewFrog || m.hasEffect(MobEffects.SLOWNESS) || !m.isAlive()) return;
        m.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 10, 9, false, false));
        m.hurtServer(server, server.damageSources().lightningBolt(), 2);
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, m.getX(), m.getY(0.4), m.getZ(), 12, 0.3, 0.4, 0.3, 0.2);
        server.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 0.4f, 1.9f);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (int k = 0; k < 2; k++) level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.45, pos.getZ() + 0.3 + random.nextDouble() * 0.4, (random.nextDouble() - 0.5) * 1.2, random.nextDouble() * 1.2, (random.nextDouble() - 0.5) * 1.2);
    }
}
