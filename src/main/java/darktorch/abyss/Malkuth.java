package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** The one rule of Malkuth: only real light shows anything there. A flame in the hand lights the ground round you, and the dark puts out whatever you set down. */
public final class Malkuth {
    private Malkuth() {}

    /** How long the dark takes over a light, in ticks: three to five minutes. How long it gutters first. */
    public static final int LASTS = 3600, SPREAD = 2400, GUTTERS = 300;
    /** Nothing goes out this near a temple's own fire. */
    private static final double KEPT = 9;

    /** Whether real light works at a real position: in Malkuth, and all the way down to it. */
    public static boolean real(int slab) {
        return slab >= AbyssMap.FALL && slab <= AbyssMap.MALKUTH;
    }

    /** Whether someone is on their way up the last root. */
    static boolean climbing(ServerPlayer p, int slab) {
        return real(slab) && !p.isSpectator() && !p.onGround() && !p.isFallFlying() && !p.getAbilities().flying && p.getKnownMovement().y > 0.02 && AbyssRules.onVeilbark(p);
    }

    /** Whether a place is up where the last root's light ends. From there on there's only the fall, and nobody is made to climb that. */
    static boolean inTheDark(int slab, double y) {
        return slab < AbyssMap.MALKUTH || y > Kingdom.DARK;
    }

    // ---- A light in the hand ----

    private static final Map<UUID, BlockPos> CARRIED = new HashMap<>();

    private static boolean carries(Player p) {
        return p.isAlive() && !p.isSpectator() && real(AbyssRules.slab(p)) && (Tiferet.carriesLight(p) || darktorch.relic.PilgrimsBadge.shines(p)) && !darktorch.fight.Lilith.snuffed(p) && p.level().getGameTime() >= DIMMED.getOrDefault(p.getUUID(), 0L);
    }

    /** Until when what somebody carries gives no light. */
    private static final Map<UUID, Long> DIMMED = new HashMap<>();

    /** Puts out what somebody carries, for so many ticks. It's still in their hand. */
    public static void dim(Player p, int ticks) {
        DIMMED.put(p.getUUID(), p.level().getGameTime() + ticks);
    }

    /** Whether somebody has a light with them that shines here. */
    public static boolean carriesLight(Entity e) {
        return e instanceof Player p && carries(p);
    }

    /** Whether whoever this light belongs to is still standing by it. */
    static boolean carriedHere(ServerLevel level, BlockPos pos) {
        for (Player p : level.players()) if (pos.equals(CARRIED.get(p.getUUID())) && carries(p) && p.getEyePosition().distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) < 9) return true;
        return false;
    }

    private static boolean takes(BlockState s) {
        return s.isAir() || s.is(AbyssBlocks.CARRIED_LIGHT.get());
    }

    private static void carry(ServerLevel level, ServerPlayer p) {
        BlockPos was = CARRIED.get(p.getUUID()), now = null;
        if (carries(p)) {
            BlockPos eye = BlockPos.containing(p.getEyePosition());
            for (BlockPos q : new BlockPos[] {eye, eye.above(), eye.below()}) if (takes(level.getBlockState(q))) {
                now = q;
                break;
            }
        }
        BlockState light = AbyssBlocks.CARRIED_LIGHT.get().defaultBlockState().setValue(CarriedLightBlock.FAINT, !Tiferet.carriesLight(p));
        if (java.util.Objects.equals(was, now) && (now == null || level.getBlockState(now) == light)) return;
        if (now != null) {
            CARRIED.put(p.getUUID(), now);
            level.setBlock(now, light, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        } else CARRIED.remove(p.getUUID());
        // Put out after the new one is lit, so that there's never a moment without.
        if (was != null && !was.equals(now) && AbyssRules.ready(level, was) && level.getBlockState(was).is(AbyssBlocks.CARRIED_LIGHT.get()) && !carriedHere(level, was))
            level.setBlock(was, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    // ---- The dark puts lights out ----

    private record Lit(BlockPos pos, long until) {
        static final Codec<Lit> CODEC = RecordCodecBuilder.create(i -> i.group(BlockPos.CODEC.fieldOf("pos").forGetter(Lit::pos), Codec.LONG.fieldOf("until").forGetter(Lit::until)).apply(i, Lit::new));
    }

    /** Every light somebody has set down here, and when it goes out. */
    private static final class Lights extends SavedData {
        private static final Codec<Lights> CODEC = Lit.CODEC.listOf().xmap(Lights::new, l -> List.copyOf(l.lit));
        private static final SavedDataType<Lights> TYPE = new SavedDataType<>(DarkTorchMod.id("malkuth_lights"), () -> new Lights(List.of()), CODEC);
        private final List<Lit> lit;

        private Lights(List<Lit> lit) {
            this.lit = new ArrayList<>(lit);
        }

        static Lights of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }
    }

    static void placed(net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL || !(event.getEntity() instanceof Player)) return;
        BlockPos pos = event.getPos();
        if (event.getPlacedBlock().getLightEmission(level, pos) > 0 && Slabs.slabAt(pos.getX(), pos.getZ()) == AbyssMap.MALKUTH) light(level, pos, LASTS + level.getRandom().nextInt(SPREAD));
    }

    /** Gives a light so long to live, in ticks. */
    public static void light(ServerLevel level, BlockPos pos, int ticks) {
        Lights l = Lights.of(level);
        l.lit.removeIf(q -> q.pos.equals(pos));
        l.lit.add(new Lit(pos.immutable(), level.getGameTime() + ticks));
        l.setDirty();
    }

    /** Whether this is a light somebody could have set down, and could be put out: not the floor's own, and not one that's only passing. */
    public static boolean setDown(BlockState s) {
        return s.getLightEmission() > 0 && !s.liquid() && !s.isAir() && s.getBlock().defaultDestroyTime() >= 0 && !(s.getBlock() instanceof PitchBlock) && !s.is(AbyssBlocks.LAMP_FUNGUS.get()) && !s.is(AbyssBlocks.SPILT_PITCH.get());
    }

    /** The nearest light somebody has set down that's still burning, or null. A temple's don't count. */
    public static @org.jspecify.annotations.Nullable BlockPos nearestSet(ServerLevel level, net.minecraft.world.phys.Vec3 from, double within) {
        BlockPos best = null;
        double least = within * within;
        for (Lit l : Lights.of(level).lit) {
            double d = l.pos.distToCenterSqr(from);
            if (d >= least || !level.isLoaded(l.pos) || !setDown(level.getBlockState(l.pos)) || kept(level, l.pos)) continue;
            least = d;
            best = l.pos;
        }
        return best;
    }

    /** Whether a temple's own fire is near enough to keep a light. */
    public static boolean kept(ServerLevel level, BlockPos pos) {
        if (level.dimension() != Abyss.LEVEL) return false;
        double x = Slabs.virtualX(pos.getX()), z = Slabs.virtualZ(pos.getZ());
        for (Kingdom.Site s : AbyssLight.map(level).kingdom.sites(x - KEPT, z - KEPT, x + KEPT, z + KEPT)) if (s.kind() == Kingdom.Kind.TEMPLE && Math.abs(pos.getY() - s.y()) < 14) return true;
        AbyssMap map = AbyssLight.map(level);
        int[] fire = map.kingdom.hearth(map.hearts.at((long) Math.floor(x / Hearts.CELL), (long) Math.floor(z / Hearts.CELL)));
        return Math.abs(fire[0] - x) < KEPT && Math.abs(fire[2] - z) < KEPT && Math.abs(fire[1] - pos.getY()) < 14;
    }

    private static void gutter(ServerLevel level) {
        Lights l = Lights.of(level);
        long now = level.getGameTime();
        for (Lit at : List.copyOf(l.lit)) {
            if (at.until - now > GUTTERS || !AbyssRules.ready(level, at.pos)) continue;
            BlockState s = level.getBlockState(at.pos);
            // Out for a moment, and not for good.
            if (s.is(AbyssBlocks.SNUFFED.get())) continue;
            double x = at.pos.getX() + 0.5, y = at.pos.getY() + 0.7, z = at.pos.getZ() + 0.5;
            boolean shines = s.getLightEmission(level, at.pos) > 0;
            if (shines && !kept(level, at.pos) && now < at.until) {
                level.sendParticles(ParticleTypes.SMOKE, x, y, z, 3, 0.1, 0.1, 0.1, 0.01);
                if (level.getRandom().nextInt(3) == 0) level.playSound(null, at.pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.12f, 1.7f);
                continue;
            }
            l.lit.remove(at);
            l.setDirty();
            if (!shines || kept(level, at.pos)) continue;
            out(level, at.pos, s);
            if (s.is(Blocks.TORCH) && level.getRandom().nextInt(3) == 0) darktorch.abyss.kin.MalkuthMobs.pour(level, at.pos);
        }
    }

    /** Puts one light out. What can be unlit is; a torch is burned down to its stick; anything else falls. */
    public static void out(ServerLevel level, BlockPos pos, BlockState s) {
        if (darktorch.relic.Wick.holds(level, pos)) return;
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 8, 0.15, 0.15, 0.15, 0.01);
        level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1, 0.7f);
        if (s.hasProperty(BlockStateProperties.LIT)) level.setBlockAndUpdate(pos, s.setValue(BlockStateProperties.LIT, false));
        else if (s.is(Blocks.TORCH) || s.is(Blocks.SOUL_TORCH) || s.is(Blocks.COPPER_TORCH)) level.setBlockAndUpdate(pos, AbyssBlocks.SPENT_TORCH.get().defaultBlockState());
        else level.destroyBlock(pos, true);
    }

    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL) return;
        for (ServerPlayer p : List.copyOf(level.players())) if (CARRIED.containsKey(p.getUUID()) || real(AbyssRules.slab(p))) carry(level, p);
        if (level.getGameTime() % 20 == 0) gutter(level);
        if (level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.SPAWN_MONSTERS) && level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.SPAWN_MOBS)) for (ServerPlayer p : List.copyOf(level.players())) if (here(p) && darktorch.fight.Lilith.in(level) == null) darktorch.abyss.kin.MalkuthMobs.tick(level, p);
    }

    static void clear() {
        CARRIED.clear();
        DIMMED.clear();
        darktorch.abyss.kin.MalkuthMobs.clear();
    }

    static boolean here(Entity e) {
        return e.level().dimension() == Abyss.LEVEL && AbyssRules.slab(e) == AbyssMap.MALKUTH;
    }
}
