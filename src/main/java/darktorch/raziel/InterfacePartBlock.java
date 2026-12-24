package darktorch.raziel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.CommonHooks;
import org.jspecify.annotations.Nullable;

/**
 * One part of the Angelic Interface. Seventeen of them, three wide, three deep and two tall with the top back middle left
 * empty for the Book, become one machine, whose screen faces away from the empty place. When any part goes, the rest are
 * loose parts again and a seated Book drops.
 */
public class InterfacePartBlock extends Block implements EntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    /** 0 while it is loose. In the machine 1 to 18: left to right as you face the screen, then back to front, then bottom to top. */
    public static final IntegerProperty SPOT = IntegerProperty.create("spot", 0, 18);
    /** Whether a Book is in the machine. Only the parts between the Book and the two that draw the machine know. */
    public static final BooleanProperty SEATED = BooleanProperty.create("seated");

    /** Under the Book, the middle of each layer (which draw the machine), and the empty place for the Book. */
    static final int UNDER = 2, LOW = 5, SOCKET = 11, DESK = 14;

    /** The machine's bulk, in sixteenths from the middle of its floor, with the screen towards +z. */
    private static final int[][] BULK = {{-24, 0, -24, 24, 10, 24}, {-24, 10, -24, -9, 33, 2}, {9, 10, -24, 24, 33, 2}, {-9, 10, -24, 9, 16, -7}, {-9, 16, -24, 9, 33, -22},
            {-12, 10, -7, 12, 25, 17}, {-11, 10, 17, 11, 12, 24}};
    /** By spot, then by the facing's 2D value. */
    private static final VoxelShape[][] SHAPES = new VoxelShape[19][4];

    static {
        for (int spot = 1; spot <= 18; spot++) for (Direction f : Direction.Plane.HORIZONTAL) {
            int x = side(spot) * 16, y = up(spot) * 16, z = front(spot) * 16;
            VoxelShape s = Shapes.empty();
            for (int[] b : BULK) {
                int x0 = Math.max(b[0] - x, -8), x1 = Math.min(b[3] - x, 8), y0 = Math.max(b[1] - y, 0), y1 = Math.min(b[4] - y, y == 0 ? 16 : 17), z0 = Math.max(b[2] - z, -8), z1 = Math.min(b[5] - z, 8);
                if (x0 < x1 && y0 < y1 && z0 < z1) s = Shapes.joinUnoptimized(s, turned(f, x0, y0, z0, x1, y1, z1), BooleanOp.OR);
            }
            SHAPES[spot][f.get2DDataValue()] = s.optimize();
        }
    }

    private static VoxelShape turned(Direction f, int x0, int y0, int z0, int x1, int y1, int z1) {
        Direction r = f.getCounterClockWise();
        int ax = r.getStepX() * x0 + f.getStepX() * z0, bx = r.getStepX() * x1 + f.getStepX() * z1, az = r.getStepZ() * x0 + f.getStepZ() * z0, bz = r.getStepZ() * x1 + f.getStepZ() * z1;
        return Block.box(8 + Math.min(ax, bx), y0, 8 + Math.min(az, bz), 8 + Math.max(ax, bx), y1, 8 + Math.max(az, bz));
    }

    public InterfacePartBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SPOT, 0).setValue(SEATED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SPOT, SEATED);
    }

    // ---- Where a part is ----

    private static int side(int spot) {
        return (spot - 1) % 3 - 1;
    }

    private static int front(int spot) {
        return (spot - 1) / 3 % 3 - 1;
    }

    private static int up(int spot) {
        return (spot - 1) / 9;
    }

    /** The place of one spot in a machine that faces {@code f}, given the place of another. */
    static BlockPos to(BlockPos from, int spot, int wanted, Direction f) {
        return from.relative(f.getCounterClockWise(), side(wanted) - side(spot)).relative(f, front(wanted) - front(spot)).above(up(wanted) - up(spot));
    }

    /** The spot next to this one that way, or 0 if that is outside the machine. */
    private static int beside(int spot, Direction f, Direction to) {
        Direction r = f.getCounterClockWise();
        int x = side(spot) + (to == r ? 1 : to == r.getOpposite() ? -1 : 0), z = front(spot) + (to == f ? 1 : to == f.getOpposite() ? -1 : 0), y = up(spot) + to.getStepY();
        return Math.abs(x) > 1 || Math.abs(z) > 1 || y < 0 || y > 1 ? 0 : 1 + y * 9 + (z + 1) * 3 + x + 1;
    }

    static boolean is(BlockState s, int spot, Direction f) {
        return s.getBlock() instanceof InterfacePartBlock && s.getValue(SPOT) == spot && (spot == 0 || s.getValue(FACING) == f);
    }

    static boolean loose(BlockState s) {
        return is(s, 0, null);
    }

    /** Which way the machine faces that has its place for the Book here, or null if there is none. */
    static @Nullable Direction socketAt(BlockGetter level, BlockPos pos) {
        BlockState under = level.getBlockState(pos.below());
        return under.getBlock() instanceof InterfacePartBlock && under.getValue(SPOT) == UNDER ? under.getValue(FACING) : null;
    }

    // ---- Becoming a machine, and coming apart ----

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!loose(state)) return;
        level.removeBlockEntity(pos); // It is still the same block, so the game would keep it.
        level.scheduleTick(pos, this, 1);
    }

    /** So that a full block of eighteen becomes a machine when the place for the Book is cleared. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation from, boolean moved) {
        if (loose(state)) level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!loose(state)) return;
        for (Direction f : Direction.Plane.HORIZONTAL) for (int spot = 1; spot <= 18; spot++) if (spot != SOCKET && whole(level, to(pos, spot, SOCKET, f), f)) {
            form(level, to(pos, spot, SOCKET, f), f);
            return;
        }
    }

    private static boolean whole(Level level, BlockPos socket, Direction f) {
        for (int spot = 1; spot <= 18; spot++) if (spot != SOCKET) {
            BlockPos at = to(socket, SOCKET, spot, f);
            if (!level.isLoaded(at) || !loose(level.getBlockState(at))) return false;
        }
        BlockState in = level.getBlockState(socket);
        return in.canBeReplaced() || in.is(Raziel.BLOCK.get()) && RazielBlock.foot(in, socket).equals(socket);
    }

    private void form(ServerLevel level, BlockPos socket, Direction f) {
        BlockState book = level.getBlockState(socket);
        boolean seated = book.is(Raziel.BLOCK.get());
        // Nobody is told until all are in place, or each would find the next still loose and fall out again.
        for (int spot = 1; spot <= 18; spot++) if (spot != SOCKET)
            level.setBlock(to(socket, SOCKET, spot, f), defaultBlockState().setValue(FACING, f).setValue(SPOT, spot).setValue(SEATED, seated && (spot == LOW || spot == DESK)), UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
        if (seated) RazielBlock.seat(level, socket, f);
        Vec3 middle = Vec3.atCenterOf(to(socket, SOCKET, DESK, f));
        level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1f, 0.6f);
        level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.7f, 0.6f);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, middle.x, middle.y, middle.z, 30, 1, 0.6, 1, 0.01);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction to, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
        int spot = state.getValue(SPOT);
        Direction f = state.getValue(FACING);
        int there = spot == 0 ? 0 : beside(spot, f, to);
        if (there == 0) return state;
        if (there == SOCKET) return spot == DESK ? state.setValue(SEATED, RazielBlock.seated(neighbour)) : state;
        if (!is(neighbour, there, f)) return defaultBlockState();
        return spot == LOW && there == DESK ? state.setValue(SEATED, neighbour.getValue(SEATED)) : state;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    /** Left and right change places. */
    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        int spot = state.getValue(SPOT);
        if (mirror == Mirror.NONE || spot == 0) return state;
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING))).setValue(SPOT, spot - 2 * side(spot));
    }

    // ---- Using it ----

    /** The Book goes to its place from whichever part you use it on, asking leave as if you had placed it there by hand. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int spot = state.getValue(SPOT);
        if (spot == 0 || !stack.is(Raziel.ITEM.get())) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        BlockPos under = to(pos, spot, UNDER, state.getValue(FACING));
        if (level.getBlockState(under.above()).is(Raziel.BLOCK.get())) return InteractionResult.TRY_WITH_EMPTY_HAND;
        return stack.useOn(new UseOnContext(player, hand, new BlockHitResult(Vec3.upFromBottomCenterOf(under, 1), Direction.UP, under, false)));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        int spot = state.getValue(SPOT);
        if (spot == 0) return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        Direction f = state.getValue(FACING);
        BlockPos socket = to(pos, spot, SOCKET, f);
        if (level.getBlockEntity(socket) instanceof RazielBlockEntity book) book.use(p);
        else if (level.getBlockEntity(to(pos, spot, DESK, f)) instanceof InterfaceBlockEntity desk) desk.open(p);
        return InteractionResult.SUCCESS;
    }

    /** Lifts a seated Book out into an empty hand, if they may break it. */
    static void lift(ServerPlayer p, BlockPos foot, BlockState book) {
        if (CommonHooks.fireBlockBreak(p.level(), p.gameMode.getGameModeForPlayer(), p, foot, book).isCanceled()) return;
        p.level().setBlock(foot, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), UPDATE_ALL | UPDATE_SUPPRESS_DROPS);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Raziel.ITEM.get()));
        p.level().playSound(null, foot, SoundEvents.LODESTONE_BREAK, SoundSource.BLOCKS, 1f, 0.8f);
    }

    // ---- What it is ----

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(SPOT) == DESK ? new InterfaceBlockEntity(pos, state) : null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return !level.isClientSide() && type == Raziel.INTERFACE_TYPE.get() ? (BlockEntityTicker<T>) (BlockEntityTicker<InterfaceBlockEntity>) InterfaceBlockEntity::serverTick : null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int spot = state.getValue(SPOT);
        return spot == 0 ? Shapes.block() : SHAPES[spot][state.getValue(FACING).get2DDataValue()];
    }

    /** The middle parts draw the machine, so light must reach them through the others. */
    @Override
    protected int getLightDampening(BlockState state) {
        return state.getValue(SPOT) == 0 ? 15 : 0;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return state.getValue(SPOT) != 0;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(SPOT) == 0 ? 0.2f : 1f;
    }

    /** Loose parts are whole blocks, though the block can't say so for every state, so hide the faces between two of them. */
    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbour, Direction to) {
        return loose(state) && loose(neighbour) || super.skipRendering(state, neighbour, to);
    }
}
