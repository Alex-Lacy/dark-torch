package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * What grows in the dead garden: nothing, except where a body has been finished for good. There something green comes up for a few minutes, and
 * there's one bunch of grapes in it. A press makes them into must, a vat makes that into wine, and wine makes you drunk and nothing else.
 */
public final class Vintage {
    private Vintage() {}

    /** How long the green lasts, how long wine takes, and how long a bottle of it is felt, up to a most, in ticks. */
    private static final int GREEN = 20 * 60 * 3, RIPENS = 20 * 60 * 10;
    public static final int FELT = 20 * 75, MOST = 20 * 60 * 5;

    /** A body is ended here, and won't get up. */
    static void ended(ServerLevel level, Vec3 at) {
        RandomSource r = level.getRandom();
        BlockPos middle = BlockPos.containing(at.x, at.y + 0.2, at.z);
        for (int n = 0, up = 0; n < 24 && up < 6; n++) {
            BlockPos p = middle.offset(r.nextInt(5) - 2, 0, r.nextInt(5) - 2);
            for (int dy = 1; dy >= -2; dy--) {
                BlockPos q = p.above(dy);
                BlockState green = AbyssBlocks.BRIEF_GREEN.get().defaultBlockState().setValue(Green.KIND, r.nextInt(4));
                if (!level.getBlockState(q).isAir() || !green.canSurvive(level, q)) continue;
                level.setBlock(q, green, Block.UPDATE_ALL);
                up++;
                break;
            }
        }
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.x, at.y + 0.5, at.z, 14, 1.1, 0.4, 1.1, 0);
        level.playSound(null, middle, SoundEvents.AZALEA_LEAVES_PLACE, SoundSource.BLOCKS, 1, 0.8f);
        level.addFreshEntity(new ItemEntity(level, at.x, at.y + 0.4, at.z, new ItemStack(AbyssBlocks.GRAPES.get())));
    }

    /** The Lord of the Vintage is ended, and what's green for a while is the whole of his floor. */
    public static void over(ServerLevel level, Vec3 at) {
        for (int k = 0; k < 6; k++) ended(level, at.add(Math.cos(k) * 4, 0, Math.sin(k) * 4));
    }

    /** Alive, for as long as it lasts. It gives nothing: it isn't for picking. */
    public static final class Green extends VegetationBlock {
        static final IntegerProperty KIND = IntegerProperty.create("kind", 0, 3);

        public Green(Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(KIND, 0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(KIND);
        }

        @Override
        protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
            return state.isFaceSturdy(level, pos, net.minecraft.core.Direction.UP);
        }

        @Override
        protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState was, boolean moved) {
            if (!was.is(this)) level.scheduleTick(pos, this, GREEN + level.getRandom().nextInt(GREEN / 2));
        }

        @Override
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            level.sendParticles(ParticleTypes.ASH, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 12, 0.25, 0.25, 0.25, 0);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    private static void give(Player p, InteractionHand hand, ItemStack used, ItemStack back) {
        p.setItemInHand(hand, ItemUtils.createFilledResult(used, p, back));
    }

    /** Three bunches fill it, and each time it's worked with an empty hand it goes down a step. Then a bottle takes the must. */
    public static final class Press extends Block {
        /** 0 empty, 1 to 3 bunches in it, 4 and 5 being pressed, 6 must. */
        static final IntegerProperty HOLDS = IntegerProperty.create("holds", 0, 6);
        private static final VoxelShape SHAPE = Block.column(16, 0, 13);

        public Press(Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(HOLDS, 0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(HOLDS);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
            int n = state.getValue(HOLDS);
            if (stack.is(AbyssBlocks.GRAPES.get()) && n < 3) {
                if (level.isClientSide()) return InteractionResult.SUCCESS;
                stack.consume(1, p);
                level.setBlock(pos, state.setValue(HOLDS, n + 1), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1, 0.8f);
                return InteractionResult.SUCCESS_SERVER;
            }
            if (stack.is(Items.GLASS_BOTTLE) && n == 6) {
                if (level.isClientSide()) return InteractionResult.SUCCESS;
                give(p, hand, stack, new ItemStack(AbyssBlocks.MUST.get()));
                level.setBlock(pos, state.setValue(HOLDS, 0), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1, 1);
                return InteractionResult.SUCCESS_SERVER;
            }
            return super.useItemOn(stack, state, level, pos, p, hand, hit);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player p, BlockHitResult hit) {
            int n = state.getValue(HOLDS);
            if (n < 3 || n == 6) return InteractionResult.PASS;
            if (level instanceof ServerLevel server) tread(server, state, pos);
            return InteractionResult.SUCCESS;
        }

        private static void tread(ServerLevel level, BlockState state, BlockPos pos) {
            level.setBlock(pos, state.setValue(HOLDS, state.getValue(HOLDS) + 1), Block.UPDATE_ALL);
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.PURPUR_BLOCK.defaultBlockState()), pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 12, 0.25, 0.05, 0.25, 0.02);
            level.playSound(null, pos, SoundEvents.HONEY_BLOCK_STEP, SoundSource.BLOCKS, 1, 0.7f);
        }

        /** Or jump up and down on it, which is how it was always done. */
        @Override
        public void fallOn(Level level, BlockState state, BlockPos pos, Entity e, double far) {
            super.fallOn(level, state, pos, e, far);
            int n = state.getValue(HOLDS);
            if (level instanceof ServerLevel server && e instanceof Player && far > 0.3 && n >= 3 && n < 6) tread(server, state, pos);
        }
    }

    /** Holds three bottles of must, and gives back three of wine when it has stood for long enough. */
    public static final class Vat extends Block {
        static final IntegerProperty HOLDS = IntegerProperty.create("holds", 0, 3);
        static final BooleanProperty RIPE = BooleanProperty.create("ripe");
        private static final VoxelShape SHAPE = Block.column(16, 0, 15);

        public Vat(Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(HOLDS, 0).setValue(RIPE, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(HOLDS, RIPE);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
            int n = state.getValue(HOLDS);
            boolean ripe = state.getValue(RIPE);
            if (stack.is(AbyssBlocks.MUST.get()) && n < 3 && !ripe) {
                if (level.isClientSide()) return InteractionResult.SUCCESS;
                give(p, hand, stack, new ItemStack(Items.GLASS_BOTTLE));
                level.setBlock(pos, state.setValue(HOLDS, n + 1), Block.UPDATE_ALL);
                level.scheduleTick(pos, this, RIPENS);
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1, 0.9f);
                return InteractionResult.SUCCESS_SERVER;
            }
            if (stack.is(Items.GLASS_BOTTLE) && ripe) {
                if (level.isClientSide()) return InteractionResult.SUCCESS;
                give(p, hand, stack, new ItemStack(AbyssBlocks.WINE.get()));
                level.setBlock(pos, n > 1 ? state.setValue(HOLDS, n - 1) : defaultBlockState(), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1, 0.8f);
                return InteractionResult.SUCCESS_SERVER;
            }
            return super.useItemOn(stack, state, level, pos, p, hand, hit);
        }

        @Override
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (state.getValue(HOLDS) == 0 || state.getValue(RIPE)) return;
            level.setBlock(pos, state.setValue(RIPE, true), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.7f, 0.6f);
        }

        /** It works away to itself until it's done. */
        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (state.getValue(HOLDS) > 0 && !state.getValue(RIPE) && random.nextInt(3) == 0)
                level.addParticle(ParticleTypes.BUBBLE_POP, pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY() + 0.95, pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0, 0.01, 0);
        }
    }

    /** Nothing but drunk. More of it is drunk for longer. */
    public static final class Wine extends Item {
        public Wine(Properties properties) {
            super(properties);
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity e) {
            if (!level.isClientSide()) {
                var had = e.getEffect(Netzach.DRUNK);
                e.addEffect(new net.minecraft.world.effect.MobEffectInstance(Netzach.DRUNK, Math.min(MOST, FELT + (had == null ? 0 : had.getDuration())), 0, false, false, true));
            }
            return super.finishUsingItem(stack, level, e);
        }
    }

    /** Vine that has knitted itself together between the islands, thick enough to walk on. It gives, so nothing that falls into it is hurt. */
    public static final class Mat extends Block {
        public Mat(Properties properties) {
            super(properties);
        }

        @Override
        public void fallOn(Level level, BlockState state, BlockPos pos, Entity e, double far) {
            e.causeFallDamage(far, 0, level.damageSources().fall());
        }
    }
}
