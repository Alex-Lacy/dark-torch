package darktorch.garden.fledge;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A box to nest in: a tray of straw in front, and the box with its roof behind, taller than a block. Its owner, with an empty hand, takes the egg out of it and sets one down in it. */
public final class NestBoxBlock extends LoftBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** The tray, the box, and its roof in steps, no wider than it's drawn: past its corners there may be a bird to look at. */
    private static final VoxelShape WOOD = Shapes.or(Block.box(0, 0, 0, 16, 6, 16), Block.box(2, 6, 10, 14, 13, 16), Block.box(0.5, 13, 10, 15.5, 15, 16), Block.box(2, 15, 10, 14, 17, 16), Block.box(4, 17, 10, 12, 19, 16), Block.box(6, 19, 10, 10, 21, 16));
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(WOOD);
    /** Half as wide as the egg, and as tall, a little small, so that there's wood to look at all round it. */
    private static final double EGG_WIDE = 4 / 16.0, EGG_TALL = 10.5 / 16;
    /** The same with an egg in the straw. */
    private static final Map<Direction, VoxelShape> WITH_EGG = Shapes.rotateHorizontal(Shapes.or(WOOD, Block.box(4, 4.5, 1, 12, 15, 9)));
    /** The middle of the egg's foot and of the ridge board, for a box that faces north: how high, and how far toward the front from the block's middle. */
    private static final double EGG_UP = 4.5 / 16, EGG_OUT = 3 / 16.0, ROOF_UP = 22 / 16.0, ROOF_OUT = -4.4 / 16;

    NestBoxBlock(Properties properties) {
        super(properties);
    }

    @Override
    EnumProperty<Direction> way() {
        return FACING;
    }

    private static Vec3 spot(BlockPos pos, BlockState state, double up, double out) {
        Direction front = state.getValue(FACING);
        return Vec3.atBottomCenterOf(pos).add(front.getStepX() * out, up, front.getStepZ() * out);
    }

    /** Where the egg stands, and a chick as it hatches. */
    static Vec3 egg(BlockPos pos, BlockState state) {
        return spot(pos, state, EGG_UP, EGG_OUT);
    }

    /** Where a bird's feet go on its roof. */
    static Vec3 roof(BlockPos pos, BlockState state) {
        return spot(pos, state, ROOF_UP, ROOF_OUT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape wood = SHAPES.get(state.getValue(FACING));
        // An egg that's there can be looked at by itself, and everything round it is the box.
        return level.getBlockEntity(pos) instanceof NestBox box && box.hasEgg() && box.hatchStart() < 0 ? WITH_EGG.get(state.getValue(FACING)) : wood;
    }

    /** Nobody bumps into the egg. */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NestBox(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        boolean mine = owns(level, pos, player), low = player.isSecondaryUseActive();
        if (!player.getMainHandItem().isEmpty() || !mine && !low) return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        Lofts lofts = Lofts.of(p.level().getServer());
        // The wood itself does nothing for an empty back.
        if (!low) {
            if (lofts.loft(p.getUUID()).carried(Stage.EGG) != null || atEgg(state, pos, player, hit)) lofts.useBox(p, pos);
        }
        // Anywhere but at an egg, it's the page, and anybody may read it.
        // A plain egg only rocks, so the page opens over that too.
        else if (!mine || !atEgg(state, pos, player, hit) || !lofts.turn(p, pos) || level.getBlockEntity(pos) instanceof NestBox box && box.rockedAt() == level.getGameTime())
            FledgePage.open(p, level.getBlockEntity(pos) instanceof Owned o ? o.owner() : null);
        return InteractionResult.SUCCESS;
    }

    /** Whether somebody looks at the egg, or the place for one, and not at the wood. With no egg there the box has no shape there, so it's by where they look. */
    static boolean atEgg(BlockState state, BlockPos pos, Player player, BlockHitResult hit) {
        Vec3 foot = egg(pos, state), eye = player.getEyePosition(), end = hit.getLocation();
        AABB egg = new AABB(foot.x - EGG_WIDE, foot.y, foot.z - EGG_WIDE, foot.x + EGG_WIDE, foot.y + EGG_TALL, foot.z + EGG_WIDE);
        // On its skin counts.
        egg = egg.inflate(0.01);
        return egg.contains(end) || egg.clip(eye, end.add(end.subtract(eye).normalize().scale(0.05))).isPresent();
    }
}
