package darktorch.abyss;

import darktorch.abyss.mob.Blows;
import darktorch.abyss.mob.Voices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The one that won't burn. It was never dead. It bites whatever touches it, and shuts its mouth again. */
public class HydrasHeadBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 10, 14);
    private static final double HEARTS = 1.5;
    private static final int SHUTS = 7;

    public HydrasHeadBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity e) {
        snap(level, pos, state, e);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity e, net.minecraft.world.entity.InsideBlockEffectApplier effects, boolean inside) {
        snap(level, pos, state, e);
    }

    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
        snap(level, pos, state, player);
    }

    private static void snap(Level in, BlockPos pos, BlockState state, Entity e) {
        if (!(in instanceof ServerLevel level) || state.getValue(OPEN) || !(e instanceof LivingEntity to) || !to.isAlive() || to instanceof Player p && !Blows.fair(p)) return;
        Vec3 off = to.position().subtract(Vec3.atBottomCenterOf(pos));
        level.setBlock(pos, state.setValue(OPEN, true).setValue(FACING, off.horizontalDistanceSqr() < 0.01 ? state.getValue(FACING) : Direction.getApproximateNearest(off.x, 0, off.z)), Block.UPDATE_ALL);
        level.scheduleTick(pos, state.getBlock(), SHUTS);
        level.playSound(null, pos, Voices.HYDRA_SNAPS.get(), SoundSource.BLOCKS, 0.9f, 1.3f);
        Blows.hit(level, level.damageSources().cactus(), to, HEARTS);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, state.setValue(OPEN, false), Block.UPDATE_ALL);
    }
}
