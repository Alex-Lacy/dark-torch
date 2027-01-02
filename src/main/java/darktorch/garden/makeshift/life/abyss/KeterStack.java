package darktorch.garden.makeshift.life.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.PaleAshBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Three blocks somebody left on top of each other in Keter, with no dots on them. There are only ever these three, and nothing comes of them by itself. */
final class KeterStack {
    private KeterStack() {}

    /** Blocks from the first who stands there, and at least so many from the middle of any ring that sends people home. */
    private static final int LEAST = 4, MOST = 6, RING = 6;
    /** How much higher or lower than them, and how high it is. */
    private static final int UP_OR_DOWN = 2, TALL = 3;
    /** A ring reaches this far from its middle, so nothing of one may be nearer than the rest of the way. */
    private static final int BESIDE = RING - 4;

    /** Whether they have been put there, for good. */
    static final class Kept extends SavedData {
        static final Codec<Kept> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.BOOL.fieldOf("keter").forGetter(k -> k.stands)).apply(i, Kept::new));
        private static final SavedDataType<Kept> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_makeshift_floors"), () -> new Kept(false), CODEC);
        private boolean stands;

        private Kept(boolean stands) {
            this.stands = stands;
        }

        static Kept of(MinecraftServer server) {
            return server.getDataStorage().computeIfAbsent(TYPE);
        }

        boolean stands() {
            return stands;
        }

        void stands(boolean now) {
            stands = now;
            setDirty();
        }
    }

    static void look(ServerPlayer p, AbyssMap map) {
        Kept kept = Kept.of(p.level().getServer());
        if (kept.stands() || !p.onGround()) return;
        BlockPos at = spot(p, map);
        if (at == null) return;
        kept.stands(true);
        BlockState[] blocks = blocks();
        for (int i = 0; i < TALL; i++) p.level().setBlock(at.above(i), blocks[i], Block.UPDATE_ALL);
    }

    /** From the lowest up. */
    static BlockState[] blocks() {
        return new BlockState[] {AbyssBlocks.CROWNSTONE.get().defaultBlockState(), AbyssBlocks.PACKED_ASH.get().defaultBlockState(), AbyssBlocks.PALE_ASH.get().defaultBlockState()};
    }

    /** One of the places where they can be put, that nobody can see just now, or null. */
    static @Nullable BlockPos spot(ServerPlayer p, AbyssMap map) {
        ServerLevel level = p.level();
        BlockPos from = p.blockPosition();
        List<AbyssMap.Island> rings = Lands.near(map, AbyssMap.KETER, p.position(), MOST + RING).stream().filter(i -> i.kind() == AbyssMap.Kind.ARRIVAL).toList();
        List<BlockPos> all = new ArrayList<>();
        for (BlockPos q : BlockPos.betweenClosed(from.offset(-MOST, -UP_OR_DOWN, -MOST), from.offset(MOST, UP_OR_DOWN, MOST))) {
            double far = Vec3.atBottomCenterOf(q).subtract(p.position()).horizontalDistance();
            if (far >= LEAST && far <= MOST && stands(level, q) && !Views.sees(level, Views.three(q)) && clearOfRings(level, rings, q)) all.add(q.immutable());
        }
        return all.isEmpty() ? null : all.get(p.getRandom().nextInt(all.size()));
    }

    private static boolean stands(ServerLevel level, BlockPos q) {
        if (!level.getBlockState(q.below()).isFaceSturdy(level, q.below(), Direction.UP)) return false;
        for (int i = 0; i < TALL; i++) if (!level.getBlockState(q.above(i)).isAir() && !(i == 0 && thin(level.getBlockState(q)))) return false;
        return level.getEntitiesOfClass(LivingEntity.class, Views.three(q)).isEmpty();
    }

    /** Ash too thin to stand on. There is hardly any ground in Keter without it, and the lowest block is pressed down into it. */
    private static boolean thin(BlockState b) {
        return b.getBlock() instanceof PaleAshBlock && b.getValue(PaleAshBlock.LAYERS) < 8;
    }

    /** The map knows of one ring. Every gate has another, on ground that was laid for it, and that is told by what it is made of. */
    private static boolean clearOfRings(ServerLevel level, List<AbyssMap.Island> rings, BlockPos q) {
        Vec3 at = Vec3.atBottomCenterOf(q);
        for (AbyssMap.Island i : rings) if (Lands.middle(i).subtract(at).horizontalDistance() < RING) return false;
        for (BlockPos b : BlockPos.betweenClosed(q.offset(-BESIDE, -UP_OR_DOWN, -BESIDE), q.offset(BESIDE, UP_OR_DOWN, BESIDE))) if (level.getBlockState(b).is(Blocks.CRYING_OBSIDIAN)) return false;
        return true;
    }
}
