package darktorch.abyss;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import darktorch.DarkTorchMod;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jspecify.annotations.Nullable;

/**
 * The keepsakes: one small find on each floor that, broken, gives itself as a block to keep (breakable-finds/spec.md section 4). Their
 * models are the finds themselves, piece for piece and as big, made by tools/keepsakes.py, which also writes where their parts are into
 * keepsakes.json. The wide ones reach over the edge of their block. Each breaks by hand and gives itself back, with whatever it holds.
 */
public final class Keepsakes {
    private Keepsakes() {}

    /** What the script worked out for one of them: its outline and the points and moving parts its code needs, in its model's pixels. What
     * moves is drawn as many blocks lower in its model as its lift. */
    public record Info(String find, String block, boolean tall, int lift, double[] box, Map<String, double[][]> parts, Map<String, double[]> points, java.util.Set<String> takes) {
        public Vec3 point(String name) {
            double[] p = points.get(name);
            return new Vec3(p[0], p[1], p[2]);
        }
    }

    public static final Map<String, Info> BY_BLOCK = read();

    private static Map<String, Info> read() {
        Map<String, Info> out = new HashMap<>();
        try (var in = Keepsakes.class.getResourceAsStream("/data/darktorch/keepsakes.json")) {
            JsonObject all = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (var e : all.entrySet()) {
                JsonObject o = e.getValue().getAsJsonObject();
                Map<String, double[][]> parts = new HashMap<>();
                for (var p : o.getAsJsonObject("parts").entrySet())
                    parts.put(p.getKey(), new double[][] {numbers(p.getValue().getAsJsonObject().get("low")), numbers(p.getValue().getAsJsonObject().get("high"))});
                Map<String, double[]> points = new HashMap<>();
                for (var p : o.getAsJsonObject("points").entrySet()) points.put(p.getKey(), numbers(p.getValue()));
                java.util.Set<String> takes = new java.util.HashSet<>();
                for (JsonElement t : o.getAsJsonArray("takes")) takes.add(t.getAsString());
                String block = o.get("block").getAsString();
                out.put(block, new Info(e.getKey(), block, o.get("tall").getAsBoolean(), o.get("lift").getAsInt(), numbers(o.get("box")), parts, points, takes));
            }
        } catch (Exception ex) {
            throw new IllegalStateException("can't read keepsakes.json", ex);
        }
        return out;
    }

    private static double[] numbers(JsonElement e) {
        var a = e.getAsJsonArray();
        double[] out = new double[a.size()];
        for (int k = 0; k < out.length; k++) out[k] = a.get(k).getAsDouble();
        return out;
    }

    public static Info info(String block) {
        return BY_BLOCK.get(block);
    }

    /** The keepsake a find gives, if it's one of them. */
    public static @Nullable Info ofFind(String find) {
        for (Info i : BY_BLOCK.values()) if (i.find.equals(find)) return i;
        return null;
    }

    /** Whether a real block of a find goes with it when it's broken. */
    public static boolean takes(String find, BlockState b) {
        Info i = ofFind(find);
        return i != null && i.takes.contains(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b.getBlock()).toString());
    }

    // ---- The blocks ----

    public static final DeferredBlock<Hourglass> HOURGLASS = make("hourglass", Hourglass::new, MapColor.COLOR_GRAY, SoundType.GLASS, 0);
    /** Its candle gives what one candle does. */
    public static final DeferredBlock<Headstone> OWN_HEADSTONE = make("own_headstone", Headstone::new, MapColor.COLOR_BLACK, SoundType.STONE, 3);
    public static final DeferredBlock<LoafScale> LOAF_SCALE = make("loaf_scale", LoafScale::new, MapColor.COLOR_LIGHT_BLUE, SoundType.COPPER, 0);
    public static final DeferredBlock<RamsHorn> RAMS_HORN = make("rams_horn", RamsHorn::new, MapColor.COLOR_BLACK, SoundType.BONE_BLOCK, 0);
    public static final DeferredBlock<Lantern> STATUES_LANTERN = make("statues_lantern", Lantern::new, MapColor.SAND, SoundType.STONE, 12);
    public static final DeferredBlock<PottedHelmet> POTTED_HELMET = make("potted_helmet", PottedHelmet::new, MapColor.METAL, SoundType.METAL, 0);
    public static final DeferredBlock<HalfGlobe> HALF_GLOBE = make("half_globe", HalfGlobe::new, MapColor.COLOR_BROWN, SoundType.WOOD, 0);
    public static final DeferredBlock<IvoryHare> IVORY_HARE = make("ivory_hare", IvoryHare::new, MapColor.SNOW, SoundType.CALCITE, 5);
    public static final DeferredBlock<SmallThrone> SMALL_THRONE = make("small_throne", SmallThrone::new, MapColor.COLOR_RED, SoundType.WOOD, 0);
    public static final DeferredBlock<BirdBath> BIRD_BATH = make("bird_bath", BirdBath::new, MapColor.QUARTZ, SoundType.CALCITE, 0);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Held>> HELD = AbyssBlocks.BLOCK_ENTITIES.register("keepsake",
            () -> new BlockEntityType<>(Held::new, HOURGLASS.get(), LOAF_SCALE.get(), POTTED_HELMET.get(), HALF_GLOBE.get(), IVORY_HARE.get(), OWN_HEADSTONE.get()));

    /** The parts that move, each a state of one block that's never placed and gives nothing, so that their renderers can draw them. */
    public enum Part implements net.minecraft.util.StringRepresentable {
        HOURGLASS_FRAME, HOURGLASS_TOP, HOURGLASS_BOTTOM, HOURGLASS_STREAM, LOAF_SCALE_BEAM, LOAF_SCALE_LEFT, LOAF_SCALE_RIGHT, LOAF_SCALE_LOAF, LOAF_SCALE_WEIGHT, POTTED_HELMET_SPRIG, HALF_GLOBE_BALL, IVORY_HARE_HARE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        /** Where it is in its model, in pixels: low corner, then high. */
        public double[][] box(String block) {
            return info(block).parts.get(getSerializedName().substring(block.length() + 1));
        }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    public static class PartBlock extends Block {
        public PartBlock(BlockBehaviour.Properties p) {
            super(p);
            registerDefaultState(stateDefinition.any().setValue(PART, Part.HOURGLASS_FRAME));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(PART);
        }
    }

    public static final DeferredBlock<PartBlock> PART_BLOCK = AbyssBlocks.bare("keepsake_part", PartBlock::new, p -> p.noLootTable().noOcclusion().noCollision().strength(-1, 3600000));

    public static BlockState part(Part p) {
        return PART_BLOCK.get().defaultBlockState().setValue(PART, p);
    }

    /** Makes this class load, and so register its blocks, before the registers are handed in. */
    static void load() {}

    public static List<DeferredBlock<? extends Keepsake>> all() {
        return List.of(HOURGLASS, OWN_HEADSTONE, LOAF_SCALE, RAMS_HORN, STATUES_LANTERN, POTTED_HELMET, HALF_GLOBE, IVORY_HARE, SMALL_THRONE, BIRD_BATH);
    }

    private static <B extends Keepsake> DeferredBlock<B> make(String id, Function<BlockBehaviour.Properties, B> make, MapColor colour, SoundType sound, int light) {
        return AbyssBlocks.block(id, make, p -> p.mapColor(colour).strength(0.5f).sound(sound).noOcclusion().pushReaction(PushReaction.POPPED)
                .lightLevel(s -> s.getValue(LIT) ? light : 0).isRedstoneConductor((s, l, q) -> false).isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, n) -> false));
    }

    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    /** Lit, for those with a light; for the horn, still sounding. */
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    /** One of them: faces whoever put it down, and the tall ones stand two blocks high like a door. */
    public static class Keepsake extends Block {
        private final Map<Direction, VoxelShape[]> shapes = new HashMap<>();

        public Keepsake(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(HALF, DoubleBlockHalf.LOWER).setValue(LIT, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, HALF, LIT);
        }

        public String id() {
            return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this).getPath();
        }

        public Info info() {
            return Keepsakes.info(id());
        }

        public boolean tall() {
            return info().tall;
        }

        @Override
        public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
            BlockPos at = context.getClickedPos();
            if (tall() && (at.getY() >= context.getLevel().getMaxY() || !context.getLevel().getBlockState(at.above()).canBeReplaced(context))) return null;
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        @Override
        public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
            if (tall()) level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
        }

        @Override
        protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            if (state.getValue(HALF) == DoubleBlockHalf.UPPER) return level.getBlockState(pos.below()).is(this);
            return true;
        }

        @Override
        protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction from, BlockPos near, BlockState nearState, RandomSource random) {
            if (tall() && from.getAxis() == Direction.Axis.Y && (state.getValue(HALF) == DoubleBlockHalf.LOWER) == (from == Direction.UP))
                return nearState.is(this) && nearState.getValue(HALF) != state.getValue(HALF) ? state.setValue(LIT, nearState.getValue(LIT)) : Blocks.AIR.defaultBlockState();
            return super.updateShape(state, level, ticks, pos, from, near, nearState, random);
        }

        /** Broken by its top, it gives itself from its foot, as a door does. */
        @Override
        public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
            if (!level.isClientSide() && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
                BlockPos foot = pos.below();
                if (level.getBlockState(foot).is(this)) {
                    if (player.preventsBlockDrops()) level.setBlock(foot, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                    else level.destroyBlock(foot, true, player);
                }
            }
            return super.playerWillDestroy(level, pos, state, player);
        }

        /** Its foot: where its block entity is and what's used. */
        public static BlockPos foot(BlockState state, BlockPos pos) {
            return state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            VoxelShape[] two = shapes.computeIfAbsent(state.getValue(FACING), this::shapes);
            return two[state.getValue(HALF) == DoubleBlockHalf.UPPER ? 1 : 0];
        }

        private VoxelShape[] shapes(Direction facing) {
            double[] b = info().box;
            double[] xz = turn(b[0], b[2], b[3], b[5], facing);
            double top = Math.max(b[4], 1);
            VoxelShape lower = Shapes.box(xz[0] / 16, 0, xz[1] / 16, xz[2] / 16, Math.min(16, top) / 16, xz[3] / 16);
            // One taller than its two blocks is solid half a block over them, as a fence is.
            VoxelShape upper = top > 16 ? Shapes.box(xz[0] / 16, 0, xz[1] / 16, xz[2] / 16, Math.min(24, top - 16) / 16, xz[3] / 16) : Shapes.empty();
            return new VoxelShape[] {lower, upper};
        }

        /** How many quarter turns clockwise, seen from above, the model is turned to face this way: it's drawn facing south. */
        public static int quarters(Direction facing) {
            return switch (facing) { case WEST -> 1; case NORTH -> 2; case EAST -> 3; default -> 0; };
        }

        /** A box on the ground in the model's pixels, as it stands turned. */
        static double[] turn(double x0, double z0, double x1, double z1, Direction facing) {
            for (int q = 0; q < quarters(facing); q++) {
                double nx0 = 16 - z1, nx1 = 16 - z0, nz0 = x0, nz1 = x1;
                x0 = nx0; x1 = nx1; z0 = nz0; z1 = nz1;
            }
            return new double[] {x0, z0, x1, z1};
        }

        /** Where on it, in its own pixels across, somebody's click landed: 0 its left as you face it, 16 its right. */
        static double across(BlockState state, BlockPos pos, Vec3 hit) {
            double x = hit.x - pos.getX() - 0.5, z = hit.z - pos.getZ() - 0.5;
            for (int q = 0; q < quarters(state.getValue(FACING)); q++) {
                double nx = z, nz = -x;
                x = nx; z = nz;
            }
            return (x + 0.5) * 16;
        }

        static @Nullable Held held(Level level, BlockState state, BlockPos pos) {
            return level.getBlockEntity(foot(state, pos)) instanceof Held h ? h : null;
        }
    }

    /** Those with a block entity: a time something started, and what they hold. */
    public static class Kept extends Keepsake implements EntityBlock {
        public Kept(BlockBehaviour.Properties properties) {
            super(properties);
        }

        @Override
        public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new Held(pos, state) : null;
        }
    }

    // ---- Each one's use ----

    /** Turns over, and the sand runs down for a minute. */
    public static class Hourglass extends Kept {
        /** How long the sand takes, and the turn. */
        public static final int RUNS = 1200, TURNS = 20;

        public Hourglass(BlockBehaviour.Properties p) {
            super(p);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            Held h = held(level, state, pos);
            if (h == null) return InteractionResult.PASS;
            if (!level.isClientSide()) {
                long now = level.getGameTime();
                if (h.at != Long.MIN_VALUE && now - h.at < TURNS) return InteractionResult.SUCCESS_SERVER;
                // What has run down is on top now, and runs back.
                h.amount = 1 - run(h, now);
                h.flag = !h.flag;
                h.at = now;
                h.changed();
                level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.6f, 1.3f);
            }
            return InteractionResult.SUCCESS;
        }

        /** How much of the sand has run into the lower end, 0 to 1. Never turned, it's as it was found: half. */
        public static float run(Held h, double now) {
            if (h.at == Long.MIN_VALUE) return 0.5f;
            return (float) Math.min(1, h.amount + Math.max(0, now - h.at - TURNS) / RUNS);
        }
    }

    /** Carries the name of whoever is looking at it; a click lights or puts out its candle. */
    public static class Headstone extends Kept {
        public Headstone(BlockBehaviour.Properties p) {
            super(p);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            return toggle(state, level, pos, SoundEvents.CANDLE_EXTINGUISH, SoundEvents.FLINTANDSTEEL_USE);
        }
    }

    /** Lights or puts out the lantern the statue holds. */
    public static class Lantern extends Keepsake {
        public Lantern(BlockBehaviour.Properties p) {
            super(p);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            return toggle(state, level, pos, SoundEvents.CANDLE_EXTINGUISH, SoundEvents.FLINTANDSTEEL_USE);
        }
    }

    static InteractionResult toggle(BlockState state, Level level, BlockPos pos, net.minecraft.sounds.SoundEvent off, net.minecraft.sounds.SoundEvent on) {
        if (!level.isClientSide()) {
            BlockPos foot = Keepsake.foot(state, pos);
            BlockState now = level.getBlockState(foot).cycle(LIT);
            level.setBlock(foot, now, Block.UPDATE_ALL);
            level.playSound(null, pos, now.getValue(LIT) ? on : off, SoundSource.BLOCKS, 0.8f, 1);
        }
        return InteractionResult.SUCCESS;
    }

    /** As it was found, with its loaf and its little weight, until something is put in their place; the pan with more in it sinks. Empty-handed takes it back. */
    public static class LoafScale extends Kept {
        public LoafScale(BlockBehaviour.Properties p) {
            super(p);
        }

        @Override
        protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            Held h = held(level, state, pos);
            if (h == null || stack.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
            int pan = Keepsake.across(state, pos, hit.getLocation()) < 8 ? 0 : 1;
            if (!h.items.get(pan).isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
            if (!level.isClientSide()) {
                h.items.set(pan, stack.copy());
                if (!player.getAbilities().instabuild) stack.setCount(0);
                h.at = level.getGameTime();
                h.changed();
                level.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.6f, 1.2f);
            }
            return InteractionResult.SUCCESS;
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            Held h = held(level, state, pos);
            if (h == null) return InteractionResult.PASS;
            int pan = Keepsake.across(state, pos, hit.getLocation()) < 8 ? 0 : 1;
            if (h.items.get(pan).isEmpty()) pan = 1 - pan;
            if (h.items.get(pan).isEmpty()) return InteractionResult.PASS;
            if (!level.isClientSide()) {
                ItemStack out = h.items.get(pan);
                h.items.set(pan, ItemStack.EMPTY);
                player.getInventory().placeItemBackInInventory(out, net.minecraft.util.Prediction.SERVER_ONLY);
                h.at = level.getGameTime();
                h.changed();
                level.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.6f, 0.9f);
            }
            return InteractionResult.SUCCESS;
        }

        /** Which way it tips: 1 if the left pan has more in it, -1 the right, 0 level. Its own loaf is one thing, and its weight is nothing much. */
        public static int tips(Held h) {
            return Integer.signum((h.items.get(0).isEmpty() ? 1 : h.items.get(0).getCount()) - h.items.get(1).getCount());
        }
    }

    /** One low note, heard 32 blocks off, once every 7 seconds. */
    public static class RamsHorn extends Keepsake {
        public static final int WAITS = 140;

        public RamsHorn(BlockBehaviour.Properties p) {
            super(p);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (state.getValue(LIT)) return InteractionResult.PASS;
            if (!level.isClientSide()) blow(level, pos, state);
            return InteractionResult.SUCCESS;
        }

        public static void blow(Level level, BlockPos pos, BlockState state) {
            level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, state.getBlock(), WAITS);
            // Heard as far off as sixteen blocks for each of its loudness.
            level.playSound(null, pos, SoundEvents.RAID_HORN.value(), SoundSource.BLOCKS, 2, 0.6f);
        }

        @Override
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (state.getValue(LIT)) level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_CLIENTS);
        }
    }

    /** A flower pot: any plant a flower pot takes, and it gives it back. */
    public static class PottedHelmet extends Kept {
        public PottedHelmet(BlockBehaviour.Properties p) {
            super(p);
        }

        /** Whether Minecraft's own flower pot would take it, mods' plants included. */
        public static boolean takes(ItemStack stack) {
            Block b = Block.byItem(stack.getItem());
            return b != Blocks.AIR && ((FlowerPotBlock) Blocks.FLOWER_POT).getFullPots().containsKey(b);
        }

        @Override
        protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            Held h = held(level, state, pos);
            if (h == null || !h.items.get(0).isEmpty() || !takes(stack)) return InteractionResult.TRY_WITH_EMPTY_HAND;
            if (!level.isClientSide()) {
                h.items.set(0, stack.copyWithCount(1));
                stack.consume(1, player);
                h.changed();
                level.playSound(null, pos, SoundEvents.ROOTED_DIRT_PLACE, SoundSource.BLOCKS, 1, 1.2f);
            }
            return InteractionResult.SUCCESS;
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            Held h = held(level, state, pos);
            if (h == null || h.items.get(0).isEmpty()) return InteractionResult.PASS;
            if (!level.isClientSide()) {
                ItemStack out = h.items.get(0);
                h.items.set(0, ItemStack.EMPTY);
                player.getInventory().placeItemBackInInventory(out, net.minecraft.util.Prediction.SERVER_ONLY);
                h.changed();
                level.playSound(null, pos, SoundEvents.ROOTED_DIRT_PLACE, SoundSource.BLOCKS, 1, 1.2f);
            }
            return InteractionResult.SUCCESS;
        }
    }

    /** Spins, and slows over 3 seconds. */
    public static class HalfGlobe extends Kept {
        public static final int SPINS = 60;
        /** How far it goes round in a spin, in turns. */
        public static final float TURNS = 2.5f;

        public HalfGlobe(BlockBehaviour.Properties p) {
            super(p);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            Held h = held(level, state, pos);
            if (h == null) return InteractionResult.PASS;
            if (!level.isClientSide()) {
                long now = level.getGameTime();
                h.amount = angle(h, now);
                h.at = now;
                h.changed();
                level.playSound(null, pos, SoundEvents.UI_LOOM_SELECT_PATTERN, SoundSource.BLOCKS, 0.7f, 0.8f);
            }
            return InteractionResult.SUCCESS;
        }

        /** How far round it is, in degrees: where it stood, and as much of its spin as is done, slowing to a stop. */
        public static float angle(Held h, double now) {
            if (h.at == Long.MIN_VALUE) return h.amount;
            double t = Math.min(1, (now - h.at) / SPINS);
            return (float) ((h.amount + 360 * TURNS * (1 - (1 - t) * (1 - t))) % 360);
        }
    }

    /** Gives one small hop; at night under a full moon it glows faintly. */
    public static class IvoryHare extends Kept {
        public static final int HOPS = 10;

        public IvoryHare(BlockBehaviour.Properties p) {
            super(p.randomTicks());
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            Held h = held(level, state, pos);
            if (h == null) return InteractionResult.PASS;
            if (!level.isClientSide() && (h.at == Long.MIN_VALUE || level.getGameTime() - h.at >= HOPS)) {
                h.at = level.getGameTime();
                h.changed();
                level.playSound(null, pos, SoundEvents.RABBIT_JUMP, SoundSource.BLOCKS, 0.8f, 1.2f);
            }
            return InteractionResult.SUCCESS;
        }

        @Override
        protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            boolean glows = fullMoonNight(level, pos);
            if (glows != state.getValue(LIT)) level.setBlock(pos, state.setValue(LIT, glows), Block.UPDATE_ALL);
        }

        public static boolean fullMoonNight(Level level, BlockPos pos) {
            if (level.dimension() == Abyss.LEVEL) {
                int slab = Slabs.slabAt(pos.getX(), pos.getZ());
                // Yesod has its own moon, and its own nights.
                return slab >= 0 && AbyssMap.floorKey(slab).equals("yesod") && Moon.phase(Yesod.time(level)) == Moon.FULL;
            }
            return level.isDarkOutside() && level.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.MOON_PHASE, Vec3.atCenterOf(pos)).index() == 0;
        }
    }

    /** You can sit on it. */
    public static class SmallThrone extends Keepsake {
        public SmallThrone(BlockBehaviour.Properties p) {
            super(p);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player.isPassenger() || player.isSecondaryUseActive()) return InteractionResult.PASS;
            if (!level.isClientSide()) {
                BlockPos foot = foot(state, pos);
                if (!KeepsakeSeat.sits(level, foot, player)) return InteractionResult.PASS;
            }
            return InteractionResult.SUCCESS;
        }

        /** Where the seat is, in the world. */
        public Vec3 seat(BlockState state, BlockPos foot) {
            Vec3 p = info().point("seat");
            double[] xz = turn(p.x, p.z, p.x, p.z, state.getValue(FACING));
            return new Vec3(foot.getX() + xz[0] / 16, foot.getY() + p.y / 16, foot.getZ() + xz[1] / 16);
        }
    }

    /** It splashes. */
    public static class BirdBath extends Keepsake {
        public BirdBath(BlockBehaviour.Properties p) {
            super(p);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (level instanceof ServerLevel s) {
                double top = foot(state, pos).getY() + info().box[4] / 16;
                s.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, top, pos.getZ() + 0.5, 14, 0.2, 0.05, 0.2, 0.1);
                s.playSound(null, pos, SoundEvents.PLAYER_SPLASH, SoundSource.BLOCKS, 0.25f, 1.6f);
            }
            return InteractionResult.SUCCESS;
        }
    }

    // ---- What they hold ----

    /** When the thing last moved and how far along it was, a flag, and up to two things held. */
    public static class Held extends BlockEntity {
        public long at = Long.MIN_VALUE;
        public float amount;
        public boolean flag;
        public final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
        /** For the renderer: how far the scale is tipped as drawn, once it has been. */
        public float shown = Float.NaN;

        public Held(BlockPos pos, BlockState state) {
            super(HELD.get(), pos, state);
        }

        void changed() {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }

        @Override
        public void preRemoveSideEffects(BlockPos pos, BlockState state) {
            if (level != null) Containers.dropContents(level, pos, items);
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            out.putLong("At", at);
            out.putFloat("Amount", amount);
            out.putBoolean("Flag", flag);
            net.minecraft.world.ContainerHelper.saveAllItems(out, items);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            at = in.getLongOr("At", Long.MIN_VALUE);
            amount = in.getFloatOr("Amount", 0);
            flag = in.getBooleanOr("Flag", false);
            for (int k = 0; k < items.size(); k++) items.set(k, ItemStack.EMPTY);
            net.minecraft.world.ContainerHelper.loadAllItems(in, items);
        }

        @Override
        public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
            return saveCustomOnly(registries);
        }

        @Override
        public ClientboundBlockEntityDataPacket getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }
    }
}
