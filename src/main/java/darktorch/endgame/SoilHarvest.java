package darktorch.endgame;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.NetherFungusBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Blasphemous Soil's harvest. Whatever finishes growing on the soil (from a random tick or bone meal) is
 * broken whole, with plain no-tool loot, and its drops piled on top of the soil; nothing is replanted.
 * Trees grown from saplings on the soil are recorded as they grow (exactly the blocks the growth placed)
 * and taken down a layer at a time from the bottom up. And no growth anywhere may change a soil block.
 */
public final class SoilHarvest {
    private SoilHarvest() {}

    /** Ticks a grown tree stands before it comes down, and ticks between its layers. */
    public static final int TREE_WAIT = 20, LAYER_TICKS = 2;

    public static void register(IEventBus gameBus) {
        gameBus.addListener(SoilHarvest::cropGrown);
        gameBus.addListener(SoilHarvest::bonemeal);
        gameBus.addListener(SoilHarvest::levelTick);
        gameBus.addListener(SoilHarvest::chunkUnload);
        gameBus.addListener(SoilHarvest::levelUnload);
        gameBus.addListener(SoilHarvest::serverStopping);
    }

    public static boolean isSoil(BlockState state) {
        return state.is(Endgame.BLASPHEMOUS_SOIL.get());
    }

    /** True if this is the soil, being asked to stand in for crimson or warped nylium (a fungus's ground). */
    public static boolean soilStandsIn(BlockState state, Object required) {
        return isSoil(state) && (required == Blocks.CRIMSON_NYLIUM || required == Blocks.WARPED_NYLIUM);
    }

    /** True if the plant at this position stands directly on Blasphemous Soil. */
    public static boolean onSoil(BlockGetter level, BlockPos plant) {
        return isSoil(level.getBlockState(plant.below()));
    }

    /** True if the column of this block (bamboo, cane, cactus) starting at or below plant stands on the soil. */
    public static boolean columnOnSoil(BlockGetter level, BlockPos plant) {
        Block block = level.getBlockState(plant).getBlock();
        BlockPos p = plant;
        for (int i = 0; i < 32 && level.getBlockState(p.below()).is(block); i++) p = p.below();
        return onSoil(level, p);
    }

    // ---- Growth triggers ----

    private static void cropGrown(CropGrowEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        // A cactus fires this on every age step, not only when it grows: CactusBlockMixin catches its real growth.
        if (event.getOriginalState().getBlock() instanceof CactusBlock) return;
        // Chorus is looked at once the tick is over, when the flower has finished growing or dying.
        if (isChorus(event.getOriginalState()) || isChorus(event.getState())) {
            later(level, event.getPos(), event.getOriginalState());
            return;
        }
        // Cane, cactus and bamboo aren't done when this fires (cane resets its old top's age just after), so their
        // columns are all looked at once the tick is over, re-reading every block.
        if (isColumn(event.getState()) || isColumn(event.getOriginalState()) || isColumn(level.getBlockState(event.getPos())))
            later(level, event.getPos(), event.getOriginalState());
        else afterGrowth(level, event.getPos(), event.getOriginalState());
    }

    private static boolean isColumn(BlockState state) {
        Block b = state.getBlock();
        return b instanceof SugarCaneBlock || b instanceof CactusBlock || b instanceof BambooStalkBlock;
    }

    private record Pending(ServerLevel level, BlockPos pos, BlockState before) {}

    private static final List<Pending> BONEMEALED = new ArrayList<>();

    /** Bone meal works after this event: look again once the tick is done. */
    private static void bonemeal(BonemealEvent event) {
        // Bone meal fires this on any block, but doesn't grow cane or cactus: a placed column isn't harvested by a click.
        Block clicked = event.getState().getBlock();
        if (clicked instanceof SugarCaneBlock || clicked instanceof CactusBlock) return;
        if (event.getLevel() instanceof ServerLevel level && onSoilNear(level, event.getPos())) {
            BONEMEALED.add(new Pending(level, event.getPos().immutable(), event.getState()));
        }
    }

    /** Looks at a plant once this tick is over (when the growth that's under way has finished). */
    public static void later(ServerLevel level, BlockPos pos, BlockState before) {
        BONEMEALED.add(new Pending(level, pos.immutable(), before));
    }

    private static boolean onSoilNear(ServerLevel level, BlockPos pos) {
        return onSoil(level, pos) || onSoil(level, pos.below()) || columnOnSoil(level, pos);
    }

    /** A plant at pos just grew (it was before). Harvests it if it stands on the soil and has finished. */
    public static void afterGrowth(ServerLevel level, BlockPos pos, BlockState before) {
        BlockState now = level.getBlockState(pos);
        Block block = now.getBlock();
        if (now.isAir()) return;
        if (block instanceof SugarCaneBlock || block instanceof CactusBlock || block instanceof BambooStalkBlock) {
            column(level, pos, now);
            return;
        }
        if (block instanceof AttachedStemBlock) {
            if (!onSoil(level, pos)) return;
            BlockPos fruit = pos.relative(now.getValue(AttachedStemBlock.FACING));
            harvest(level, pos.below(), List.of(fruit, pos), false);
            return;
        }
        if (block instanceof PitcherCropBlock) {
            BlockPos lower = now.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
            BlockState low = level.getBlockState(lower);
            if (!onSoil(level, lower) || !maxAge(low)) return;
            harvest(level, lower.below(), List.of(lower, lower.above()), false);
            return;
        }
        if (isChorus(now)) {
            chorus(level, pos);
            return;
        }
        if (now.is(Blocks.TORCHFLOWER) && before.is(Blocks.TORCHFLOWER_CROP)) {
            if (onSoil(level, pos)) harvest(level, pos.below(), List.of(pos), false);
            return;
        }
        // Saplings and propagules (a placed propagule is already at its top age) come down as trees, never by age;
        // vines and kelp heads aren't crops.
        if (block instanceof StemBlock || block instanceof ChorusFlowerBlock || block instanceof BaseFireBlock
                || block instanceof SaplingBlock || block instanceof GrowingPlantBlock || block instanceof NetherFungusBlock) return;
        if (maxAge(now) && onSoil(level, pos)) harvest(level, pos.below(), List.of(pos), false);
    }

    private static boolean isChorus(BlockState s) {
        return s.is(Blocks.CHORUS_PLANT) || s.is(Blocks.CHORUS_FLOWER);
    }

    /** Most blocks a chorus plant may have before the harvest gives up on it (a natural one is well under 100). */
    private static final int CHORUS_MAX = 512;

    /**
     * A chorus plant rooted in the soil is done once no living flower is left anywhere in it (every flower at
     * age 5). It comes down from the top, so nothing pops off and scatters, and all its fruit and dead
     * flowers go on the soil.
     */
    private static void chorus(ServerLevel level, BlockPos start) {
        java.util.Set<BlockPos> seen = new java.util.HashSet<>();
        Deque<BlockPos> todo = new ArrayDeque<>();
        todo.add(start.immutable());
        seen.add(start.immutable());
        BlockPos root = null;
        while (!todo.isEmpty()) {
            BlockPos p = todo.poll();
            BlockState s = level.getBlockState(p);
            if (s.is(Blocks.CHORUS_FLOWER) && s.getValue(ChorusFlowerBlock.AGE) < ChorusFlowerBlock.DEAD_AGE) return;
            if (onSoil(level, p)) root = p;
            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
                BlockPos n = p.relative(d);
                if (seen.contains(n) || !level.isLoaded(n) || !isChorus(level.getBlockState(n))) continue;
                if (seen.size() >= CHORUS_MAX) return;
                seen.add(n);
                todo.add(n);
            }
        }
        if (root == null) return;
        List<BlockPos> order = new ArrayList<>(seen);
        order.sort((a, b) -> Integer.compare(b.getY(), a.getY()));
        harvest(level, root.below(), order, true);
    }

    /** True if a block has an age property at its top value (crops, nether wart, berries, modded crops). */
    static boolean maxAge(BlockState state) {
        for (Property<?> p : state.getProperties()) {
            if (p instanceof IntegerProperty ip && ip.getName().equals("age")) {
                int max = ip.getPossibleValues().stream().mapToInt(Integer::intValue).max().orElse(0);
                return max > 0 && state.getValue(ip) == max;
            }
        }
        return false;
    }

    /** Cane and cactus are done at 3 tall, bamboo once its top is marked fully grown: the whole column goes. */
    private static void column(ServerLevel level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        BlockPos base = pos;
        while (level.getBlockState(base.below()).is(block)) base = base.below();
        if (!onSoil(level, base)) return;
        List<BlockPos> blocks = new ArrayList<>();
        BlockPos p = base;
        while (level.getBlockState(p).is(block)) {
            blocks.add(p);
            p = p.above();
        }
        BlockState top = level.getBlockState(blocks.get(blocks.size() - 1));
        // A cactus that has flowered can't grow taller: it's done too, flower and all.
        boolean flowered = block instanceof CactusBlock && level.getBlockState(p).is(Blocks.CACTUS_FLOWER);
        if (flowered) blocks.add(p);
        boolean done = block instanceof BambooStalkBlock ? top.getValue(BambooStalkBlock.STAGE) == BambooStalkBlock.STAGE_DONE_GROWING
                : blocks.size() >= 3 || flowered;
        if (!done) return;
        // Top down, so nothing pops off by itself and scatters: every block's loot goes to the one pile.
        List<BlockPos> order = new ArrayList<>(blocks);
        java.util.Collections.reverse(order);
        harvest(level, base.below(), order, false);
    }

    /**
     * Breaks the blocks (in order) with plain no-tool loot and piles the drops on the soil. Tree blocks are
     * removed without updating their neighbours, so leaves, vines and cocoa don't pop off and scatter before
     * their own layer comes.
     */
    static void harvest(ServerLevel level, BlockPos soil, List<BlockPos> blocks, boolean quiet) {
        List<ItemStack> drops = new ArrayList<>();
        for (BlockPos p : blocks) {
            BlockState s = level.getBlockState(p);
            if (s.isAir() || isSoil(s)) continue;
            drops.addAll(loot(level, p, s));
            // Whatever liquid the block held stays (a waterlogged root, a log grown into a pond), as vanilla's breaking does.
            level.setBlock(p, level.getFluidState(p).createLegacyBlock(), quiet ? Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE : Block.UPDATE_ALL);
        }
        pile(level, soil, drops);
    }

    /** A block's no-tool loot; a bee nest keeps its bees, as if mined with Silk Touch. */
    private static List<ItemStack> loot(ServerLevel level, BlockPos p, BlockState s) {
        BlockEntity be = level.getBlockEntity(p);
        if (s.getBlock() instanceof BeehiveBlock && be != null) {
            ItemStack nest = new ItemStack(s.getBlock());
            nest.applyComponents(be.collectComponents());
            return List.of(nest);
        }
        return Block.getDrops(s, level, p, be);
    }

    /** Merges the drops into full stacks and lays them, still, on top of the soil. */
    static void pile(ServerLevel level, BlockPos soil, List<ItemStack> drops) {
        List<ItemStack> merged = new ArrayList<>();
        for (ItemStack d : drops) {
            if (d.isEmpty()) continue;
            ItemStack rest = d.copy();
            for (ItemStack m : merged) {
                if (rest.isEmpty()) break;
                if (ItemStack.isSameItemSameComponents(m, rest) && m.getCount() < m.getMaxStackSize()) {
                    int move = Math.min(rest.getCount(), m.getMaxStackSize() - m.getCount());
                    m.grow(move);
                    rest.shrink(move);
                }
            }
            if (!rest.isEmpty()) merged.add(rest);
        }
        double x = soil.getX() + 0.5, y = soil.getY() + 1.0, z = soil.getZ() + 0.5;
        for (ItemStack m : merged) {
            ItemEntity item = new ItemEntity(level, x, y, z, m);
            item.setDeltaMovement(0, 0, 0);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }
        level.sendParticles(ParticleTypes.SOUL, x, y + 0.2, z, 6, 0.3, 0.2, 0.3, 0.01);
        level.playSound(null, soil.above(), SoundEvents.SOUL_SOIL_BREAK, SoundSource.BLOCKS, 0.6f, 0.8f);
    }

    // ---- Trees: recording what a growth places, and guarding the soil ----

    /** What one growth (a tree or huge mushroom) placed: each position's state before, in order. */
    private static final class Recording {
        final ServerLevel level;
        final BlockPos origin;
        final LinkedHashMap<BlockPos, BlockState> before = new LinkedHashMap<>();

        Recording(ServerLevel level, BlockPos origin) {
            this.level = level;
            this.origin = origin;
        }
    }

    private static final Deque<Recording> RECORDING = new ArrayDeque<>();

    /** A tree, huge mushroom or huge fungus is about to grow at origin (TreeGrowerMixin, MushroomBlockMixin, NetherFungusBlockMixin). */
    public static void beginGrowth(ServerLevel level, BlockPos origin) {
        RECORDING.push(new Recording(level, origin.immutable()));
    }

    /**
     * Every block set while a growth runs comes through here (LevelMixin). Records the old state, and
     * refuses any change to a soil block: nothing a tree does may turn the soil into dirt, podzol or roots.
     * Returns false to cancel the change.
     */
    public static boolean allowSet(Level level, BlockPos pos, BlockState next) {
        if (level.isClientSide() || RECORDING.isEmpty()) return true;
        Recording r = RECORDING.peek();
        if (r == null || r.level != level) return true;
        BlockState old = level.getBlockState(pos);
        if (isSoil(old) && !isSoil(next)) return false;
        r.before.putIfAbsent(pos.immutable(), old);
        return true;
    }

    public static boolean recording() {
        return !RECORDING.isEmpty();
    }

    /** The growth is over: if it grew from saplings that all stood on soil, queue the tree to come down. */
    public static void endGrowth(boolean grew) {
        Recording r = RECORDING.poll();
        if (r == null || !grew) return;
        List<BlockPos> saplings = new ArrayList<>();
        for (Map.Entry<BlockPos, BlockState> e : r.before.entrySet()) {
            // Only the grower's own saplings: the origin, or the rest of a 2x2 beside it. A mangrove growing
            // through another propagule, or a huge mushroom over a small one, doesn't make that one a sapling.
            BlockPos p = e.getKey();
            if (p.getY() != r.origin.getY() || Math.abs(p.getX() - r.origin.getX()) > 1 || Math.abs(p.getZ() - r.origin.getZ()) > 1) continue;
            if (isSapling(e.getValue())) saplings.add(p);
        }
        if (saplings.isEmpty()) saplings.add(r.origin);
        for (BlockPos s : saplings) if (!onSoil(r.level, s)) return;
        int soilY = Integer.MAX_VALUE;
        BlockPos corner = saplings.get(0);
        for (BlockPos s : saplings) {
            soilY = Math.min(soilY, s.getY() - 1);
            if (s.getX() < corner.getX() || s.getX() == corner.getX() && s.getZ() < corner.getZ()) corner = s;
        }
        TreeMap<Integer, List<Placed>> layers = new TreeMap<>();
        for (Map.Entry<BlockPos, BlockState> e : r.before.entrySet()) {
            BlockPos p = e.getKey();
            if (p.getY() <= soilY) continue;   // the ground: podzol, rooted dirt, roots dug in
            BlockState now = r.level.getBlockState(p);
            if (now.isAir() || isSoil(now) || !grewInto(e.getValue(), now)) continue;
            layers.computeIfAbsent(p.getY(), k -> new ArrayList<>()).add(new Placed(p, now.getBlock()));
        }
        if (!layers.isEmpty()) JOBS.add(new TreeJob(r.level, corner.below(), layers));
    }

    private static boolean isSapling(BlockState s) {
        return s.is(BlockTags.SAPLINGS) || s.getBlock() instanceof MushroomBlock || s.is(Blocks.AZALEA) || s.is(Blocks.FLOWERING_AZALEA)
                || s.is(Blocks.MANGROVE_PROPAGULE) || s.getBlock() instanceof NetherFungusBlock;
    }

    /**
     * True if the growth put this block here, rather than just touching one that was there: it changed to a
     * different block, and what was there before is something a tree may grow into (air, liquid, the
     * sapling, or the replaceable plants). Fences and panes reshaped beside a new log, another tree's
     * leaves re-set for their distance, and grass turned to podzol all stay. The one exception is mud a
     * mangrove turned into its muddy roots, which is part of the tree.
     */
    static boolean grewInto(BlockState before, BlockState now) {
        if (before.is(now.getBlock())) return false;
        if (before.is(BlockTags.MUD) && now.is(Blocks.MUDDY_MANGROVE_ROOTS)) return true;
        return before.isAir() || before.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock || isSapling(before)
                || before.is(BlockTags.REPLACEABLE_BY_TREES) || before.is(BlockTags.REPLACEABLE_BY_MUSHROOMS);
    }

    private record Placed(BlockPos pos, Block block) {}

    private static final class TreeJob {
        final ServerLevel level;
        final BlockPos soil;
        final TreeMap<Integer, List<Placed>> layers;
        int wait = TREE_WAIT;
        /** Every position cleared so far, told of the change once the tree is down. */
        final List<BlockPos> cleared = new ArrayList<>();

        TreeJob(ServerLevel level, BlockPos soil, TreeMap<Integer, List<Placed>> layers) {
            this.level = level;
            this.soil = soil;
            this.layers = layers;
        }

        /** Breaks the lowest layer left. Returns true when the tree is gone. */
        boolean layer() {
            var lowest = layers.pollFirstEntry();
            if (lowest == null) return true;
            List<BlockPos> ours = new ArrayList<>();
            // Only blocks the tree placed and that are still the tree's: a player's build is never touched.
            // A part in a chunk that has already unloaded is left, rather than loading the chunk to take it.
            for (Placed p : lowest.getValue()) if (level.isLoaded(p.pos) && level.getBlockState(p.pos).is(p.block)) ours.add(p.pos);
            if (!ours.isEmpty()) {
                harvest(level, soil, ours, true);
                cleared.addAll(ours);
            }
            if (!layers.isEmpty()) return false;
            done();
            return true;
        }

        /**
         * The tree is down: vines (and weeping vines) that crept on from the tree's own while it stood go too, then every cleared
         * spot tells its neighbours, so water flows back in and anything hung on the tree drops.
         */
        private void done() {
            List<BlockPos> vines = new ArrayList<>();
            java.util.Set<BlockPos> seen = new java.util.HashSet<>(cleared);
            Deque<BlockPos> todo = new ArrayDeque<>(cleared);
            while (!todo.isEmpty() && vines.size() < VINE_MAX) {
                BlockPos p = todo.poll();
                for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
                    BlockPos n = p.relative(d);
                    if (!seen.add(n) || !level.isLoaded(n) || !isVine(level.getBlockState(n))) continue;
                    vines.add(n);
                    todo.add(n);
                }
            }
            if (!vines.isEmpty()) {
                vines.sort(java.util.Comparator.comparingInt(BlockPos::getY));
                harvest(level, soil, vines, true);
                cleared.addAll(vines);
            }
            for (BlockPos p : cleared) if (level.isLoaded(p)) level.updateNeighborsAt(p, level.getBlockState(p).getBlock());
        }

        void finish() {
            while (!layer()) {}
        }
    }

    /**
     * Vines that may have grown on from a tree's own while it stood: vines, and a huge crimson fungus's weeping
     * vines, whose tip grows down on its own and turns the old tip into vine plant, so neither matches what was placed.
     */
    private static boolean isVine(BlockState s) {
        return s.is(Blocks.VINE) || s.is(Blocks.WEEPING_VINES) || s.is(Blocks.WEEPING_VINES_PLANT);
    }

    /** Most vines swept up after a tree, as a guard against walking a whole jungle's worth. */
    private static final int VINE_MAX = 256;

    private static final List<TreeJob> JOBS = new ArrayList<>();

    private static void levelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        // Every growth ends within the tick it started. One still open means it never got to its end (another
        // mod cancelled it, or it threw): drop it, or the soil would stay locked and the recording grow forever.
        if (!RECORDING.isEmpty()) {
            darktorch.DarkTorchMod.LOGGER.warn("Blasphemous Soil: {} tree growth(s) never finished; clearing", RECORDING.size());
            RECORDING.clear();
        }
        if (!BONEMEALED.isEmpty()) {
            List<Pending> now = new ArrayList<>();
            BONEMEALED.removeIf(p -> p.level == level && now.add(p));
            for (Pending p : now) afterGrowth(level, p.pos, p.before);
        }
        if (JOBS.isEmpty()) return;
        long time = level.getGameTime();
        Iterator<TreeJob> it = JOBS.iterator();
        List<TreeJob> snapshot = new ArrayList<>();
        while (it.hasNext()) {
            TreeJob j = it.next();
            if (j.level == level) snapshot.add(j);
        }
        for (TreeJob j : snapshot) {
            // The soil's chunk is leaving simulation (its player went away): finish now, while the chunk is
            // still loaded, rather than in its unload, which would load it again from inside its own unload.
            if (!level.isPositionEntityTicking(j.soil)) {
                JOBS.remove(j);
                j.finish();
                continue;
            }
            if (j.wait > 0) {
                j.wait--;
                continue;
            }
            if (time % LAYER_TICKS != 0) continue;
            if (j.layer()) JOBS.remove(j);
        }
    }

    /**
     * Pending harvests aren't saved. A tree normally comes down as its chunk leaves simulation (levelTick); one
     * still pending when the chunk unloads is dropped and left standing, since touching the world here would
     * load the chunk again from inside its own unload.
     */
    private static void chunkUnload(ChunkEvent.Unload event) {
        if (JOBS.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) return;
        int cx = event.getChunk().getPos().x(), cz = event.getChunk().getPos().z();
        JOBS.removeIf(j -> j.level == level && (j.soil.getX() >> 4) == cx && (j.soil.getZ() >> 4) == cz);
    }

    private static void levelUnload(LevelEvent.Unload event) {
        if (!JOBS.isEmpty()) finishWhere(j -> j.level == event.getLevel());
        BONEMEALED.removeIf(p -> p.level == event.getLevel());
    }

    private static void serverStopping(ServerStoppingEvent event) {
        finishWhere(j -> true);
        BONEMEALED.clear();
        RECORDING.clear();
    }

    private static void finishWhere(java.util.function.Predicate<TreeJob> which) {
        List<TreeJob> done = new ArrayList<>();
        for (TreeJob j : JOBS) if (which.test(j)) done.add(j);
        JOBS.removeAll(done);
        for (TreeJob j : done) j.finish();
    }

    /** Trees waiting to come down or coming down (for tests). */
    public static int pendingTrees() {
        return JOBS.size();
    }
}
