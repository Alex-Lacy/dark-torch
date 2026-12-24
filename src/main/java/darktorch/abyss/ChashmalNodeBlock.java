package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A knot of amber crystal that feels you move. It hums, and if you're still moving when it stops, a bolt comes down on you. */
public class ChashmalNodeBlock extends BaseEntityBlock {
    /** Whether it hangs from an underside, and whether it's humming. */
    public static final BooleanProperty HANGING = BlockStateProperties.HANGING, AWAKE = BooleanProperty.create("awake");
    /** How far off it feels you, how long it hums, and how long from one hum to the next. */
    public static final double FEELS = 8;
    public static final int HUMS = 30, AGAIN = 80;
    /** Slower than this is standing still, in blocks a tick, and how lately you must have moved for the bolt to find you. */
    private static final double STILL = 0.02;
    private static final int LATELY = 6, FROM = 26;
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 11, 13), HUNG = Block.box(3, 5, 3, 13, 16, 13);

    public ChashmalNodeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HANGING, false).setValue(AWAKE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HANGING, AWAKE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HANGING, context.getClickedFace() == Direction.DOWN);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HANGING) ? HUNG : SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Node(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, AbyssBlocks.CHASHMAL_NODE_ENTITY.get(), (l, p, s, node) -> node.tick((ServerLevel) l));
    }

    public static class Node extends BlockEntity {
        /** Ticks into its hum, or below nothing while it rests. */
        private int at;
        private long moved;
        private Vec3 who;
        private int struck;

        public Node(BlockPos pos, BlockState state) {
            super(AbyssBlocks.CHASHMAL_NODE_ENTITY.get(), pos, state);
        }

        private void tick(ServerLevel level) {
            if (at < 0) {
                at++;
                return;
            }
            BlockPos pos = getBlockPos();
            long now = level.getGameTime();
            if (at > 0 || (now + pos.asLong()) % 2 == 0) {
                Vec3 middle = Vec3.atCenterOf(pos);
                Player best = null;
                for (Player p : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(FEELS), AbyssRules::canHurt))
                    if (p.position().distanceTo(middle) < FEELS && p.getKnownMovement().lengthSqr() > STILL * STILL && (best == null || p.distanceToSqr(middle) < best.distanceToSqr(middle))) best = p;
                if (best != null) felt(best.position(), now);
            }
            if (at == 0) {
                if (who == null || now - moved > 1) return;
                awake(level, true);
            }
            if (at % 5 == 0) {
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.6f, 0.6f + at / (float) HUMS * 1.2f);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4 + at / 3, 0.3, 0.3, 0.3, 0.1);
            }
            if (++at < HUMS) return;
            awake(level, false);
            at = HUMS - AGAIN;
            // Stood still through the end of it, it loses you.
            if (now - moved > LATELY) return;
            struck++;
            ChesedStorms.call(level, who.x, who.y + FROM, who.z);
        }

        /** How many bolts it's brought down. */
        public int struck() {
            return struck;
        }

        /** Something moved, there and then. */
        public void felt(Vec3 where, long when) {
            who = where;
            moved = when;
        }

        private void awake(ServerLevel level, boolean on) {
            level.setBlock(getBlockPos(), getBlockState().setValue(AWAKE, on), Block.UPDATE_ALL);
        }
    }
}
