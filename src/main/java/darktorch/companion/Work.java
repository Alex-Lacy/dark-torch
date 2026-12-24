package darktorch.companion;

import darktorch.compat.Claims;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.Tags.BlockItems;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import org.jspecify.annotations.Nullable;

/** Finding things to work on, and touching the world in the owner's name. Every change asks claims first. */
final class Work {
    private Work() {}

    /** Block look-ups all the companions on a server may make between them in a tick. */
    private static final int READS_PER_TICK = 2000;
    private static long readsTick = -1;
    private static int reads;

    private static boolean spend(ServerLevel level) {
        long now = level.getServer().getTickCount();
        if (now != readsTick) {
            readsTick = now;
            reads = 0;
        }
        return reads++ < READS_PER_TICK;
    }

    /** Every offset within reach, nearest first. */
    static final int REACH = 32, UP = 14, DOWN = 8;
    static final BlockPos[] OFFSETS;

    static {
        List<BlockPos> all = new ArrayList<>();
        for (int x = -REACH; x <= REACH; x++) for (int z = -REACH; z <= REACH; z++) for (int y = -DOWN; y <= UP; y++)
            if (x * x + z * z <= REACH * REACH) all.add(new BlockPos(x, y, z));
        all.sort(Comparator.comparingInt(p -> p.getX() * p.getX() + p.getY() * p.getY() + p.getZ() * p.getZ()));
        OFFSETS = all.toArray(new BlockPos[0]);
    }

    /** A search outward from a spot, a few blocks each tick, that never loads a chunk. */
    static final class Search {
        final Skill skill;
        final Predicate<BlockState> wanted;
        private final BlockPos centre;
        private final int reach;
        private int next;
        /** Asked for a torch, it puts one up whether or not it's dark. */
        private final boolean asked;
        /** Where it or its owner last cut a log: a tree left hanging there is theirs to finish together. */
        private final Collection<BlockPos> begun;
        /** Logs already looked at as part of a tree that wouldn't do. */
        private final LongOpenHashSet dismissed = new LongOpenHashSet();
        List<BlockPos> found = List.of();
        /** Whether there was something that it had to leave, because of whose land it's on. */
        boolean barred;

        Search(Skill skill, Predicate<BlockState> wanted, BlockPos centre, int reach, @Nullable BlockPos begun, boolean asked) {
            this.asked = asked;
            this.begun = begun == null ? List.of() : List.of(begun);
            this.skill = skill;
            this.wanted = wanted;
            this.centre = centre;
            this.reach = Math.min(reach, REACH);
        }

        /** Looks a little further. True once it is over, with whatever it found in {@link #found}. */
        boolean step(ServerLevel level, int most, ServerPlayer owner) {
            while (next < OFFSETS.length) {
                if (!spend(level)) return false;
                BlockPos off = OFFSETS[next++];
                if (off.distSqr(BlockPos.ZERO) > reach * reach) return true;
                BlockPos pos = centre.offset(off);
                // Never the ground its owner is standing on.
                if (skill == Skill.GATHER && off.getX() * off.getX() + off.getZ() * off.getZ() < 36) continue;
                if (!level.isLoaded(pos) || level.isOutsideBuildHeight(pos)) continue;
                BlockState state = level.getBlockState(pos);
                if (state.isAir() && skill != Skill.LIGHT || !wanted.test(state)) continue;
                found = switch (skill) {
                    case CHOP -> dismissed.contains(pos.asLong()) ? List.of() : tree(level, pos, most, dismissed, begun);
                    case DIG -> vein(level, pos, most);
                    case HARVEST -> field(level, pos, most);
                    case GATHER -> patch(level, pos, most);
                    case FISH -> pond(level, pos) ? Collections.nCopies(most, pos.immutable()) : List.of();
                    case LIGHT -> asked && off.distSqr(BlockPos.ZERO) >= 4 && stands(level, pos) || dark(level, pos) ? List.of(pos.immutable()) : List.of();
                    default -> List.of();
                };
                if (found.isEmpty()) continue;
                BlockPos first = found.getFirst();
                // A torch may go up, and a line be cast, where nothing may be broken.
                if (skill == Skill.LIGHT || skill == Skill.FISH ? allowedToPut(level, first, owner) : allowed(level, first, owner)) return true;
                // Somebody else's. There may be another further off that isn't.
                barred = true;
                for (BlockPos p : found) dismissed.add(p.asLong());
                found = List.of();
            }
            return true;
        }
    }

    /** The nearest loaded block that will do, within a few blocks, or null. */
    static @Nullable BlockPos nearest(ServerLevel level, BlockPos centre, int reach, Predicate<BlockPos> wanted) {
        for (BlockPos off : OFFSETS) {
            if (off.distSqr(BlockPos.ZERO) > reach * reach) return null;
            BlockPos pos = centre.offset(off);
            if (level.isLoaded(pos) && wanted.test(pos)) return pos;
        }
        return null;
    }

    /** A log's neighbours in a tree may only be these; anything else might be somebody's house. */
    private static boolean wild(BlockGetter level, BlockPos pos, BlockState s) {
        if (s.is(BlockTags.LEAVES)) return s.hasProperty(LeavesBlock.PERSISTENT) && !s.getValue(LeavesBlock.PERSISTENT);
        if (s.hasBlockEntity()) return false;
        return s.isAir() || s.is(BlockTags.LOGS) || s.is(BlockTags.SUBSTRATE_OVERWORLD) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.SAND)
                || s.is(Blocks.GRAVEL) || s.is(BlockTags.SNOW) || abyssal(s) || s.getCollisionShape(level, pos).isEmpty();
    }

    /** Rock and soil of the Abyss, as it was made. */
    static boolean abyssal(BlockState s) {
        return s.is(Companion.ABYSS_STONE) || s.is(Companion.ABYSS_EARTH);
    }

    /** Rock and soil that nobody had to make. */
    private static boolean natural(BlockState s) {
        return s.is(BlockTags.SUBSTRATE_OVERWORLD) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.BASE_STONE_NETHER) || s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL) || s.is(Blocks.CLAY) || abyssal(s);
    }

    private static boolean loaded(BlockGetter level, BlockPos pos) {
        return !(level instanceof ServerLevel l) || l.isLoaded(pos);
    }

    private static final int BIGGEST_TREE = 128, LEAVES_NEEDED = 5, GIANT = 40;

    /** The top logs of the tree this log belongs to, or nothing unless it is plainly a tree that grew. */
    static List<BlockPos> tree(BlockGetter level, BlockPos start, int most, LongOpenHashSet seen, Collection<BlockPos> begun) {
        Block kind = level.getBlockState(start).getBlock();
        // What grows in the Abyss has no leaves, and boughs as thick as houses, hung in the air. Its own rule is below.
        boolean giant = level.getBlockState(start).is(Companion.ABYSS_WOOD);
        List<BlockPos> logs = new ArrayList<>();
        LongArrayFIFOQueue open = new LongArrayFIFOQueue();
        open.enqueue(start.asLong());
        seen.add(start.asLong());
        LongOpenHashSet leaves = new LongOpenHashSet();
        boolean good = true, rooted = false, ours = false;
        while (!open.isEmpty()) {
            BlockPos at = BlockPos.of(open.dequeueLong());
            logs.add(at);
            if (logs.size() > BIGGEST_TREE) {
                if (giant) break;
                return List.of();
            }
            for (BlockPos b : begun) if (at.distSqr(b) <= 3) ours = true;
            for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dy == 0 && dz == 0) continue;
                BlockPos n = at.offset(dx, dy, dz);
                if (!loaded(level, n)) return List.of();
                BlockState s = level.getBlockState(n);
                if (s.is(kind)) {
                    if (seen.add(n.asLong())) open.enqueue(n.asLong());
                    continue;
                }
                if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) != 1) continue;
                if (!wild(level, n, s)) good = false;
                if (s.is(BlockTags.LEAVES)) leaves.add(n.asLong());
                if (dy == -1 && s.is(BlockTags.SUBSTRATE_OVERWORLD)) rooted = true;
            }
        }
        if (giant) {
            // So much of it grown together, with nothing made anywhere near, is no cabin. It's cut from the side it's open on.
            if (!good || !ours && logs.size() < GIANT) return List.of();
            logs.removeIf(p -> !open(level, p));
            logs.sort(Comparator.comparingDouble(p -> p.distSqr(start)));
            return List.copyOf(logs.subList(0, Math.min(most, logs.size())));
        }
        if (!good || !ours && (!rooted || leaves.size() < LEAVES_NEEDED)) return List.of();
        logs.sort(Comparator.comparingInt((BlockPos p) -> -p.getY()));
        return List.copyOf(logs.subList(0, Math.min(most, logs.size())));
    }

    /** Ore that is already open to the air, and what joins it. */
    private static List<BlockPos> vein(ServerLevel level, BlockPos start, int most) {
        List<BlockPos> out = new ArrayList<>();
        Block kind = level.getBlockState(start).getBlock();
        for (BlockPos p : BlockPos.betweenClosed(start.offset(-2, -2, -2), start.offset(2, 2, 2)))
            if (out.size() < most && level.isLoaded(p) && level.getBlockState(p).is(kind) && open(level, p)) out.add(p.immutable());
        out.sort(Comparator.comparingDouble(p -> p.distSqr(start)));
        return out;
    }

    /** The top of open ground, and what lies level with it: never a wall, a floor over a room, or the edge of a pool. */
    private static List<BlockPos> patch(ServerLevel level, BlockPos start, int most) {
        List<BlockPos> out = new ArrayList<>();
        Block kind = level.getBlockState(start).getBlock();
        for (BlockPos p : BlockPos.betweenClosed(start.offset(-3, 0, -3), start.offset(3, 0, 3)))
            if (level.isLoaded(p) && level.getBlockState(p).is(kind) && ground(level, p)) out.add(p.immutable());
        out.sort(Comparator.comparingDouble(p -> p.distSqr(start)));
        return List.copyOf(out.subList(0, Math.min(most, out.size())));
    }

    private static boolean ground(BlockGetter level, BlockPos pos) {
        BlockState over = level.getBlockState(pos.above());
        if (!over.getCollisionShape(level, pos.above()).isEmpty() || over.hasBlockEntity() || !over.isAir() && !over.canBeReplaced()) return false;
        int firm = 0;
        for (Direction d : Direction.values()) {
            BlockPos n = pos.relative(d);
            if (!loaded(level, n) || !level.getFluidState(n).isEmpty() || !wild(level, n, level.getBlockState(n))) return false;
            if (d.getAxis().isHorizontal() && !level.getBlockState(n).getCollisionShape(level, n).isEmpty()) firm++;
        }
        for (int k = 1; k <= 3; k++) {
            BlockState s = level.getBlockState(pos.below(k));
            if (s.getCollisionShape(level, pos.below(k)).isEmpty() || !wild(level, pos.below(k), s)) return false;
        }
        return firm >= 3;
    }

    /** How many of the 125 blocks about it have to be rock and soil for it to be the side of a hill, and not somebody's wall. */
    private static final int HILLSIDE = 45;

    /** Rock or soil with a side open, in the thick of more of the same. */
    private static boolean hillside(BlockGetter level, BlockPos pos) {
        for (Direction d : Direction.values()) {
            BlockPos n = pos.relative(d);
            if (!loaded(level, n) || !level.getFluidState(n).isEmpty() || !wild(level, n, level.getBlockState(n)) && !ore(level.getBlockState(n))) return false;
        }
        if (!open(level, pos)) return false;
        int much = 0;
        for (BlockPos n : BlockPos.betweenClosed(pos.offset(-2, -2, -2), pos.offset(2, 2, 2))) {
            if (!loaded(level, n)) return false;
            if (natural(level.getBlockState(n)) || ore(level.getBlockState(n))) much++;
        }
        return much >= HILLSIDE;
    }

    static boolean water(BlockState s) {
        return s.is(Blocks.WATER) && s.getFluidState().isSource();
    }

    /** Open water, two deep, with room round it to dive. */
    private static boolean pond(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos.offset(-1, 0, -1)) || !level.isLoaded(pos.offset(1, 0, 1)) || !level.getBlockState(pos.above()).isAir() || !water(level.getBlockState(pos.below()))) return false;
        for (Direction d : Direction.Plane.HORIZONTAL) if (!water(level.getBlockState(pos.relative(d)))) return false;
        return true;
    }

    /** One fish, of whatever kind lives in that water. */
    static List<ItemStack> fish(ServerLevel level, BlockPos pos, Entity by) {
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, new ItemStack(Items.FISHING_ROD)).withParameter(LootContextParams.THIS_ENTITY, by).create(LootContextParamSets.FISHING);
        return level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING_FISH).getRandomItems(params);
    }

    static boolean open(BlockGetter level, BlockPos pos) {
        for (Direction d : Direction.values()) {
            BlockPos n = pos.relative(d);
            if (loaded(level, n) && level.getBlockState(n).getCollisionShape(level, n).isEmpty() && level.getFluidState(n).isEmpty()) return true;
        }
        return false;
    }

    private static List<BlockPos> field(ServerLevel level, BlockPos start, int most) {
        List<BlockPos> out = new ArrayList<>();
        Block kind = level.getBlockState(start).getBlock();
        for (BlockPos p : BlockPos.betweenClosed(start.offset(-3, 0, -3), start.offset(3, 0, 3)))
            if (level.isLoaded(p) && level.getBlockState(p).is(kind) && ripe(level.getBlockState(p))) out.add(p.immutable());
        out.sort(Comparator.comparingDouble(p -> p.distSqr(start)));
        return List.copyOf(out.subList(0, Math.min(most, out.size())));
    }

    static boolean ripe(BlockState s) {
        return s.getBlock() instanceof CropBlock crop && crop.isMaxAge(s);
    }

    private static boolean dark(ServerLevel level, BlockPos pos) {
        return level.getBrightness(LightLayer.BLOCK, pos) == 0 && (level.getBrightness(LightLayer.SKY, pos) < 4 || level.isDarkOutside()) && stands(level, pos);
    }

    private static boolean stands(ServerLevel level, BlockPos pos) {
        return Blocks.TORCH.defaultBlockState().canSurvive(level, pos) && level.getFluidState(pos).isEmpty();
    }

    /** True while the Eleventh itself is breaking something, so it doesn't learn from its own work. */
    static boolean itself;

    /** Whether its owner may take the block there, or open a chest, by the land's rules. In a Dominion world nobody breaks the wilderness. */
    static boolean allowed(ServerLevel level, BlockPos pos, ServerPlayer owner) {
        // Quietly first: Dominion tells the owner off for every refused break, and lets a creative owner in anywhere.
        return works(level, pos, owner) && mayTake(level, pos, owner.getUUID());
    }

    /** The same for putting a block down, which the wilderness allows. */
    static boolean allowedToPut(ServerLevel level, BlockPos pos, ServerPlayer owner) {
        return works(level, pos, owner) && Claims.mayTake(level, pos, owner.getUUID());
    }

    static boolean mayTake(ServerLevel level, BlockPos pos, java.util.UUID who) {
        return !Claims.present() || Claims.summonerMayBreak(level, pos, who);
    }

    private static boolean works(ServerLevel level, BlockPos pos, ServerPlayer owner) {
        return CompanionEvents.MAY_WORK.getAsBoolean() && !owner.isSpectator() && owner.mayBuild() && owner.level() == level && level.isLoaded(pos);
    }

    /** Breaks a block as the owner's guest. Returns its drops, or null if somebody's rules said no. */
    static List<ItemStack> take(ServerLevel level, BlockPos pos, ServerPlayer owner, Entity by) {
        if (!allowed(level, pos, owner)) return null;
        BlockState state = level.getBlockState(pos);
        itself = true;
        try {
            if (CommonHooks.fireBlockBreak(level, owner.gameMode.getGameModeForPlayer(), owner, pos, state).isCanceled()) return null;
        } finally {
            itself = false;
        }
        List<ItemStack> drops = new ArrayList<>(Block.getDrops(state, level, pos, level.getBlockEntity(pos), by, ItemStack.EMPTY));
        level.destroyBlock(pos, false, by);
        if (state.getBlock() instanceof CropBlock crop) replant(level, pos, owner, crop, drops);
        return drops;
    }

    /** Puts one seed back where the crop stood. */
    private static void replant(ServerLevel level, BlockPos pos, ServerPlayer owner, CropBlock crop, List<ItemStack> drops) {
        BlockState young = crop.getStateForAge(0);
        ItemStack seed = young.getCloneItemStack(level, pos, false);
        for (ItemStack drop : drops) {
            if (!drop.is(seed.getItem()) || drop.isEmpty()) continue;
            if (place(level, pos, young, owner)) drop.shrink(1);
            return;
        }
    }

    static boolean place(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer owner) {
        if (!allowedToPut(level, pos, owner) || !state.canSurvive(level, pos)) return false;
        BlockSnapshot before = BlockSnapshot.create(level.dimension(), level, pos);
        level.setBlockAndUpdate(pos, state);
        if (EventHooks.onBlockPlace(owner, before, Direction.UP)) {
            before.restore();
            return false;
        }
        return true;
    }

    /** Takes a torch from the owner's pack and sets it down. */
    static boolean light(ServerLevel level, BlockPos pos, ServerPlayer owner) {
        var inv = owner.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (!inv.getItem(i).is(Items.TORCH)) continue;
            if (!level.getBlockState(pos).canBeReplaced() || !place(level, pos, Blocks.TORCH.defaultBlockState(), owner)) return false;
            if (!owner.hasInfiniteMaterials()) inv.getItem(i).shrink(1);
            return true;
        }
        return false;
    }

    static boolean common(BlockState s) {
        return s.is(BlockItems.ORES_COAL.block()) || s.is(BlockTags.IRON_ORES) || s.is(BlockTags.COPPER_ORES);
    }

    static boolean ore(BlockState s) {
        return s.is(BlockItems.ORES.block());
    }

    /** Growing things that anybody may pick, and that stand on more of themselves if there is any left. */
    private static final Set<Block> STALKS = Set.of(Blocks.SUGAR_CANE, Blocks.CACTUS, Blocks.BAMBOO, Blocks.KELP_PLANT, Blocks.KELP);
    private static final Set<Block> PICKED = Set.of(Blocks.PUMPKIN, Blocks.MELON, Blocks.BROWN_MUSHROOM, Blocks.RED_MUSHROOM, Blocks.COBWEB, Blocks.SNOW, Blocks.VINE);

    /**
     * Why a skill it wrote for itself may not break this, or null if it may. Only what grew or was always there: anything
     * that might be somebody's work is left alone, claimed or not. {@code own} is what it has put down itself, and
     * {@code begun} where it has cut into a tree already.
     */
    static @Nullable String leaveAlone(BlockGetter level, BlockPos pos, Predicate<BlockPos> own, Collection<BlockPos> begun) {
        if (!loaded(level, pos)) return "too far away";
        BlockState s = level.getBlockState(pos);
        if (s.isAir()) return "nothing is there";
        if (!s.getFluidState().isEmpty() && s.getCollisionShape(level, pos).isEmpty() && !STALKS.contains(s.getBlock())) return "that is " + path(s.getBlock());
        if (own.test(pos)) return null;
        if (s.getDestroySpeed(level, pos) < 0) return "it can't be broken";
        if (s.is(BlockTags.LOGS)) return tree(level, pos, 1, new LongOpenHashSet(), begun).isEmpty() ? "that log isn't part of a wild tree, so it may be somebody's building" : null;
        if (ore(s)) return open(level, pos) ? null : "that ore is closed in on every side";
        if (s.getBlock() instanceof CropBlock) return ripe(s) ? null : "it isn't ripe";
        if (STALKS.contains(s.getBlock())) return level.getBlockState(pos.below()).is(s.getBlock()) ? null : "leave the lowest one, so it grows back";
        if (s.is(BlockTags.LEAVES) && s.hasProperty(LeavesBlock.PERSISTENT) && !s.getValue(LeavesBlock.PERSISTENT) || s.is(BlockTags.FLOWERS) || s.canBeReplaced() || PICKED.contains(s.getBlock())) return null;
        if (natural(s)) return ground(level, pos) || hillside(level, pos) ? null : !open(level, pos) ? "that is closed in on every side: dig what is in front of it first" : "only natural ground and hillsides may be dug, away from water and buildings";
        return "that may be somebody's, so leave it";
    }

    static String path(Block b) {
        return BuiltInRegistries.BLOCK.getKey(b).getPath();
    }
}
