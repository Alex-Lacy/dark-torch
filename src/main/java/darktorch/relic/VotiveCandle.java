package darktorch.relic;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Votive Candle (relics/build-entries/07-tiferet.md): set down, it gives light 12 within 6 blocks for 3 minutes, burning
 * down in four steps, and is then gone. Undead who come within 6 blocks burn. It can't be picked up again, and nobody has more
 * than two burning. In Malkuth, where lights die, it lasts 30 seconds. Its light is real block light, so on Tiferet it wakes
 * any statue it touches. Not yet: beating abyssal darkness as a small Micro Sun does.
 */
public final class VotiveCandle extends Block {
    /** How far burned down (0 to 3), and the seconds into that step. */
    public static final IntegerProperty STEP = IntegerProperty.create("step", 0, 3), SECOND = IntegerProperty.create("second", 0, 44);
    public static final int REACH = 6, MOST = 2, STEP_SECONDS = 45, MALKUTH_PACE = 6;
    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 7, 11);
    /** Who has which candles burning, newest last. Forgotten on a restart, when the candles' own ticks still put them out. */
    private static final Map<UUID, Deque<GlobalPos>> LIT = new HashMap<>();

    public VotiveCandle(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STEP, 0).setValue(SECOND, 0));
    }


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(STEP, SECOND);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!old.is(this)) level.scheduleTick(pos, this, 20);
    }

    /** Every second: the undead near it burn, and it burns down. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(REACH), u -> u.is(EntityTypeTags.UNDEAD) && u.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= REACH * REACH))
            e.igniteForSeconds(4);
        int second = state.getValue(SECOND) + (malkuth(level, pos) ? MALKUTH_PACE : 1), step = state.getValue(STEP);
        if (second >= STEP_SECONDS) {
            second = 0;
            step++;
        }
        if (step > 3) {
            level.removeBlock(pos, false);
            return;
        }
        level.setBlock(pos, state.setValue(STEP, step).setValue(SECOND, second), Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, this, 20);
    }

    static boolean malkuth(ServerLevel level, BlockPos pos) {
        return level.dimension() == darktorch.abyss.Abyss.LEVEL && darktorch.abyss.Slabs.slabAt(pos.getX(), pos.getZ()) == darktorch.abyss.AbyssMap.MALKUTH;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double top = (7 - state.getValue(STEP)) / 16.0 + 0.1;
        level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + 0.5, pos.getY() + top, pos.getZ() + 0.5, 0, 0, 0);
    }

    /** The candle in the hand: set down it lights, and a third set down puts out its owner's oldest. */
    public static final class Candle extends PlacedRelicItem {
        public Candle(Block block, Properties properties) {
            super(block, properties, Grade.ASSIAH);
        }

        @Override
        public InteractionResult place(BlockPlaceContext c) {
            InteractionResult r = super.place(c);
            if (r.consumesAction() && c.getPlayer() != null && c.getLevel() instanceof ServerLevel level) lit(level, c.getPlayer().getUUID(), c.getClickedPos());
            return r;
        }
    }

    /** Records a candle lit by someone; past two, the oldest still burning goes out. */
    public static void lit(ServerLevel level, UUID who, BlockPos at) {
        Deque<GlobalPos> mine = LIT.computeIfAbsent(who, k -> new ArrayDeque<>());
        mine.removeIf(g -> {
            ServerLevel l = level.getServer().getLevel(g.dimension());
            return l == null || !l.getBlockState(g.pos()).is(Relics.VOTIVE_CANDLE_BLOCK.get());
        });
        mine.addLast(GlobalPos.of(level.dimension(), at.immutable()));
        while (mine.size() > MOST) {
            GlobalPos old = mine.removeFirst();
            ServerLevel l = level.getServer().getLevel(old.dimension());
            if (l != null && l.getBlockState(old.pos()).is(Relics.VOTIVE_CANDLE_BLOCK.get())) l.removeBlock(old.pos(), false);
        }
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        LIT.clear();
    }
}
