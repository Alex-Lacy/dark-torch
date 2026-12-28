package darktorch.abyss;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Keter's ground cover: ash in layers, like snow, that falls like sand. Whatever walks on it leaves prints, and
 * falling ash slowly covers them again: fresh, then faint after about an hour, then gone after about three. The
 * generator's own trails are old, and stay until someone walks over them. Ash hanging over an island's edge holds
 * until something steps on it.
 */
public class PaleAshBlock extends FallingBlock {
    public enum Print implements StringRepresentable {
        NONE("none"), FRESH("fresh"), FAINT("faint"), OLD("old"),
        /** A bare foot's, which is never yours: the second trail's. Walking over it doesn't put it out. */
        BARE("bare");

        private final String name;

        Print(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final IntegerProperty LAYERS = SnowLayerBlock.LAYERS;
    public static final EnumProperty<Print> PRINT = EnumProperty.create("print", Print.class);
    /** Which way whoever left the print was going. */
    public static final EnumProperty<Direction> FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape[] SHAPES = Block.boxes(8, height -> Block.column(16.0, 0.0, height * 2));
    /** A block gets a random tick about every 68 seconds: about an hour to go faint, and two more to go. */
    private static final int TICKS_TO_FAINT = 53, TICKS_TO_GO = 106;

    public PaleAshBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LAYERS, 8).setValue(PRINT, Print.NONE).setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAYERS, PRINT, FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(LAYERS)];
    }

    /** You sink a little into loose ash, as into snow. */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int layers = state.getValue(LAYERS);
        return SHAPES[layers == 8 ? 8 : layers - 1];
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        trodden(level, pos, state, entity);
        super.stepOn(level, pos, state, entity);
    }

    /** Leaves a print, and brings down an overhang. Thin layers are stood in rather than on, so AbyssRules calls this too. */
    static void trodden(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof LivingEntity) || entity.isSpectator()) return;
        if (isFree(level.getBlockState(pos.below()))) {
            // A cornice: a moment's warning, then the whole lip goes.
            for (BlockPos p : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1)))
                if (level.getBlockState(p).getBlock() instanceof PaleAshBlock && isFree(level.getBlockState(p.below()))) level.scheduleTick(p, state.getBlock(), 6);
            server.playSound(null, pos, SoundEvents.POWDER_SNOW_BREAK, SoundSource.BLOCKS, 0.8f, 0.5f);
        }
        if (state.getValue(PRINT) == Print.FRESH || state.getValue(PRINT) == Print.BARE) return;
        // Followed Steps: a wearer being carried leaves no prints of their own, not even here.
        if (darktorch.relic.FollowedSteps.carried(entity)) return;
        level.setBlock(pos, printed(state, Print.FRESH, entity.getKnownMovement().x, entity.getKnownMovement().z), Block.UPDATE_CLIENTS);
        puff(server, pos, state, 3);
    }

    /** Ash with a print in it, heading the way that's given. */
    static BlockState printed(BlockState ash, Print print, double dx, double dz) {
        return ash.setValue(PRINT, print).setValue(FACING, dx * dx + dz * dz < 1e-6 ? ash.getValue(FACING) : Direction.getApproximateNearest(dx, 0, dz));
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double distance) {
        if (level instanceof ServerLevel server && distance > 1) puff(server, pos, state, (int) Math.min(40, 8 + distance * 4));
        entity.causeFallDamage(distance, 0.6f, level.damageSources().fall());
    }

    private static void puff(ServerLevel level, BlockPos pos, BlockState state, int count) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, state), pos.getX() + 0.5, pos.getY() + state.getValue(LAYERS) / 8.0 + 0.1, pos.getZ() + 0.5, count, 0.35, 0.08, 0.35, 0.02);
    }

    /** Only ash with a print in it has anything to do at random (fading it); plain ash must not make every Keter section tick. */
    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(PRINT) != Print.NONE;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(PRINT) == Print.FRESH && random.nextInt(TICKS_TO_FAINT) == 0) level.setBlock(pos, state.setValue(PRINT, Print.FAINT), Block.UPDATE_CLIENTS);
        else if ((state.getValue(PRINT) == Print.FAINT || state.getValue(PRINT) == Print.BARE) && random.nextInt(TICKS_TO_GO) == 0) level.setBlock(pos, state.setValue(PRINT, Print.NONE).setValue(FACING, Direction.NORTH), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void falling(FallingBlockEntity entity) {
        entity.dropItem = false;
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        int layers = state.getValue(LAYERS);
        return layers < 8 && context.getItemInHand().is(asItem()) || layers == 1;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState there = context.getLevel().getBlockState(context.getClickedPos());
        if (there.is(this)) return there.setValue(LAYERS, 8).setValue(PRINT, Print.NONE);
        return defaultBlockState();
    }

    @Override
    public int getDustColor(BlockState state, BlockGetter level, BlockPos pos) {
        return 0xFFD8D6D2;
    }
}
