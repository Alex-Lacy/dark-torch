package darktorch.relic;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * The Felt Dark's Wick, form A (relics/round-2026-12-29-a.md section 5, picked by AL): Yetzirah, not unique, placed; about 1 win in
 * 3 from the Felt Dark. Right-click a lantern, lamp or candle with it and the Wick goes into that light: its flame turns white and
 * steady, it can never be put out (water, wind, a mob, a boss or a floor's own dark), and within 8 blocks nothing spawns and the dark
 * does not breed. One at a time. Sneak and right-click the light with an empty hand to take it back; breaking the light gives it back
 * too. Only the one who set it can take it (there are no claims in the build yet, so "anyone on their own land" is not built).
 */
public final class Wick extends RelicItem {
    public static final int REACH = 8;

    public Wick(Properties properties) {
        super(properties, Grade.YETZIRAH, false);
    }

    /** Whether a Wick can go into this: a lantern, a lamp or a candle, the game's own or ours. */
    public static boolean light(BlockState s) {
        Block b = s.getBlock();
        if (b instanceof LanternBlock || b instanceof CandleBlock || b instanceof CandleCakeBlock || b instanceof RedstoneLampBlock) return true;
        String path = BuiltInRegistries.BLOCK.getKey(b).getPath();
        return (path.contains("lantern") || path.contains("lamp") || path.contains("candle")) && (s.getLightEmission() > 0 || s.hasProperty(BlockStateProperties.LIT));
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        if (!(c.getLevel() instanceof ServerLevel level) || !(c.getPlayer() instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        BlockPos at = c.getClickedPos();
        Lights lights = Lights.of(level);
        if (!light(level.getBlockState(at)) || lights.at(level, at) != null) return InteractionResult.PASS;
        if (lights.of(p.getUUID()) != null) {
            p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("item.darktorch.the_wick.one"));
            return InteractionResult.FAIL;
        }
        lights.put(level, at, p.getUUID());
        c.getItemInHand().shrink(1);
        lit(level, at);
        level.playSound(null, at, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.8f, 1.6f);
        level.sendParticles(ParticleTypes.END_ROD, at.getX() + 0.5, at.getY() + 0.6, at.getZ() + 0.5, 12, 0.15, 0.2, 0.15, 0.02);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Film helper: a candle on a post in front, and the Wick put into it. */
    public static void film(ServerPlayer p) {
        ServerLevel level = p.level();
        Lights.of(level).clear();
        var look = p.getLookAngle().multiply(1, 0, 1).normalize();
        BlockPos post = BlockPos.containing(p.getX() + look.x * 3, p.getY(), p.getZ() + look.z * 3);
        level.setBlock(post, net.minecraft.world.level.block.Blocks.STONE_BRICK_WALL.defaultBlockState(), 3);
        level.setBlock(post.above(), net.minecraft.world.level.block.Blocks.CANDLE.defaultBlockState(), 3);
        level.setBlock(post.east(2), net.minecraft.world.level.block.Blocks.STONE_BRICK_WALL.defaultBlockState(), 3);
        level.setBlock(post.east(2).above(), net.minecraft.world.level.block.Blocks.LANTERN.defaultBlockState(), 3);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Relics.THE_WICK.get()));
    }

    /** Film helper: the Wick goes into the candle. */
    public static void filmSet(ServerPlayer p) {
        var look = p.getLookAngle().multiply(1, 0, 1).normalize();
        BlockPos candle = BlockPos.containing(p.getX() + look.x * 3, p.getY(), p.getZ() + look.z * 3).above();
        Relics.THE_WICK.get().useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(candle), net.minecraft.core.Direction.UP, candle, false)));
    }

    /** Film helper: the dark tries both lights; only the one without the Wick goes out. */
    public static void filmDark(ServerPlayer p) {
        var look = p.getLookAngle().multiply(1, 0, 1).normalize();
        BlockPos candle = BlockPos.containing(p.getX() + look.x * 3, p.getY(), p.getZ() + look.z * 3).above();
        darktorch.abyss.Malkuth.out(p.level(), candle, p.level().getBlockState(candle));
        darktorch.abyss.Malkuth.out(p.level(), candle.east(2), p.level().getBlockState(candle.east(2)));
    }

    /** Whether a Wick is in the light here. */
    public static boolean holds(Level level, BlockPos pos) {
        return level instanceof ServerLevel s && Lights.of(s).at(s, pos) != null;
    }

    /** Whether a Wick burns within 8 blocks. */
    public static boolean near(ServerLevel level, BlockPos pos) {
        for (BlockPos w : Lights.of(level).in(level)) if (w.distSqr(pos) <= REACH * REACH) return true;
        return false;
    }

    private static void lit(ServerLevel level, BlockPos at) {
        BlockState s = level.getBlockState(at);
        if (s.hasProperty(BlockStateProperties.LIT) && !s.getValue(BlockStateProperties.LIT)) level.setBlock(at, s.setValue(BlockStateProperties.LIT, true), Block.UPDATE_CLIENTS);
    }

    /** Gives it back: into the setter's pack if they're here, or where the light was. */
    static void back(ServerLevel level, BlockPos at, UUID owner) {
        Lights.of(level).remove(level, at);
        ItemStack w = new ItemStack(Relics.THE_WICK.get());
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(owner);
        if (p != null && p.getInventory().add(w)) return;
        level.addFreshEntity(new ItemEntity(level, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, w));
    }

    // ---- Events ----

    /** Steady: whatever puts it out, it's lit again; and if the light is gone, the Wick comes back. */
    static void tick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) steady(level);
    }

    public static void steady(ServerLevel level) {
        Lights lights = Lights.of(level);
        for (BlockPos at : lights.in(level)) {
            if (!level.isLoaded(at)) continue;
            BlockState s = level.getBlockState(at);
            if (!light(s)) {
                back(level, at, lights.at(level, at));
                continue;
            }
            lit(level, at);
            // The white, smokeless flame. First draft for Visuals.
            if (level.getGameTime() % 10 == Math.floorMod(at.hashCode(), 10))
                level.sendParticles(ParticleTypes.END_ROD, at.getX() + 0.5, at.getY() + 0.55, at.getZ() + 0.5, 1, 0.02, 0.02, 0.02, 0);
        }
    }

    static void broke(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level)) return;
        UUID owner = Lights.of(level).at(level, event.getPos());
        if (owner != null) back(level, event.getPos(), owner);
    }

    /** Sneak and right-click it with an empty hand: the one who set it takes it back. */
    static void taken(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.getHand() != InteractionHand.MAIN_HAND || !event.getEntity().isShiftKeyDown() || !event.getEntity().getMainHandItem().isEmpty()) return;
        UUID owner = Lights.of(level).at(level, event.getPos());
        if (owner == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!owner.equals(event.getEntity().getUUID())) return;
        back(level, event.getPos(), owner);
        level.playSound(null, event.getPos(), SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.4f);
    }

    /** Nothing spawns near it: the world's own spawns, and the floors'. Bosses' own calls (summoned) still come. */
    static void spawns(FinalizeSpawnEvent event) {
        if (!(event.getEntity() instanceof Enemy) || !(event.getLevel().getLevel() instanceof ServerLevel level)) return;
        EntitySpawnReason why = event.getSpawnType();
        if (why != EntitySpawnReason.NATURAL && why != EntitySpawnReason.CHUNK_GENERATION && why != EntitySpawnReason.PATROL && why != EntitySpawnReason.REINFORCEMENT && why != EntitySpawnReason.SPAWNER && why != EntitySpawnReason.TRIAL_SPAWNER) return;
        if (near(level, BlockPos.containing(event.getX(), event.getY(), event.getZ()))) event.setSpawnCancelled(true);
    }

    /** Every Wick that's set, and who set it, kept in the overworld's data. */
    public static final class Lights extends SavedData {
        private static final Codec<Lights> CODEC = Codec.unboundedMap(Codec.STRING, UUIDUtil.STRING_CODEC).xmap(Lights::new, l -> Map.copyOf(l.set));
        private static final SavedDataType<Lights> TYPE = new SavedDataType<>(DarkTorchMod.id("wicks"), () -> new Lights(Map.of()), CODEC);
        private final Map<String, UUID> set = new HashMap<>();

        private Lights(Map<String, UUID> set) {
            this.set.putAll(set);
        }

        public static Lights of(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
        }

        private static String key(ServerLevel level, BlockPos pos) {
            return level.dimension().identifier() + "|" + pos.asLong();
        }

        synchronized UUID at(ServerLevel level, BlockPos pos) {
            return set.get(key(level, pos));
        }

        synchronized String of(UUID owner) {
            for (var e : set.entrySet()) if (e.getValue().equals(owner)) return e.getKey();
            return null;
        }

        synchronized void put(ServerLevel level, BlockPos pos, UUID owner) {
            set.put(key(level, pos), owner);
            setDirty();
        }

        synchronized void remove(ServerLevel level, BlockPos pos) {
            if (set.remove(key(level, pos)) != null) setDirty();
        }

        /** The Wicks in this level. */
        synchronized java.util.List<BlockPos> in(ServerLevel level) {
            String here = level.dimension().identifier() + "|";
            java.util.List<BlockPos> out = new java.util.ArrayList<>();
            for (String k : set.keySet()) if (k.startsWith(here)) out.add(BlockPos.of(Long.parseLong(k.substring(here.length()))));
            return out;
        }

        /** For tests. */
        public synchronized void clear() {
            set.clear();
            setDirty();
        }
    }
}
