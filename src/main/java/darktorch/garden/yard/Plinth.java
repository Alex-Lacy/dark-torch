package darktorch.garden.yard;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/** The block a child came out of, with a notch for each gift: twelve on the front, and then on round its sides. It has no item: only her owner can lift it, with her, and nothing breaks it. */
public final class Plinth extends Block {
    public static final int MOST = 48;
    public static final IntegerProperty NOTCHES = IntegerProperty.create("notches", 0, MOST);
    /** The way her toes pointed. */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 8, 14);

    Plinth(BlockBehaviour.Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(NOTCHES, 0).setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NOTCHES, FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return false;
    }

    /** Sneaking, it's lifted with her. Otherwise its top changes what's on her head, the upper half of a side what she holds, and the lower who rides on her. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        Lives lives = Lives.of(server.getServer());
        Life l = lives.at(server, pos);
        if (l == null) return InteractionResult.PASS;
        if (!l.owner.equals(p.getUUID())) return Gifts.says(p, "not_yours");
        if (l.where() == Life.Where.SCHOOL) {
            Pupils.called(p, l);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (p.isSecondaryUseActive()) {
            Carry.lift(lives, p, l, true);
            return InteractionResult.SUCCESS_SERVER;
        }
        double up = hit.getLocation().y - pos.getY();
        Gifts.changes(lives, p, l, hit.getDirection() == Direction.UP ? Part.Place.HEAD : up > 4 / 16.0 ? Part.Place.HANDS : Part.Place.RIDER);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Not even in creative mode, while it's somebody's. */
    static void broken(BreakBlockEvent event) {
        if (event.getState().getBlock() instanceof Plinth && event.getLevel() instanceof ServerLevel level && Lives.of(level.getServer()).at(level, event.getPos()) != null) event.setCanceled(true);
    }
}
