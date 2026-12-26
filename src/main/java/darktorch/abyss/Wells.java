package darktorch.abyss;

import darktorch.abyss.AbyssMap.Island;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/**
 * Wells: a low wall round a square of dark, with a little roof over it and a rope that goes down and stops. From above they all look the same.
 * Binah's are two deep. Yesod's are the only way down from there: whoever drops into one falls to Malkuth. There's no shaft, only a black floor
 * that never gets as far as stopping anybody. Somebody who climbs down the rope can stand on it and climb up again.
 *
 * <p>Which of Yesod's are open is a matter of what they stand on. On rock, always. On the Moon's stone, while that's there. On the low islands,
 * while the tide's out.
 */
public final class Wells {
    private Wells() {}

    private static BlockState the(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(id)).defaultBlockState();
    }

    /** How far under the ground's top block a well's black floor is. */
    static final int FLOOR = 4;

    /** The wall, the roof and the rope, round nothing, as places from the ground's top block in the middle. */
    private static Map<BlockPos, BlockState> mouth() {
        Map<BlockPos, BlockState> out = new LinkedHashMap<>();
        BlockState brick = the("deepslate_bricks"), cracked = the("cracked_deepslate_bricks"), stair = the("dark_oak_stairs");
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = -FLOOR; y <= 1; y++) {
            int far = Math.max(Math.abs(x), Math.abs(z));
            if (far == 3 && y != 0) continue;
            out.put(new BlockPos(x, y, z), far < 2 ? Blocks.AIR.defaultBlockState() : AbyssMap.unit(AbyssMap.mix(7, x, y, z), 0) < 0.24 ? cracked : brick);
        }
        for (int x = -2; x <= 2; x += 4) for (int y = 2; y <= 4; y++) out.put(new BlockPos(x, y, 0), the("dark_oak_fence"));
        for (int x = -3; x <= 3; x++) {
            out.put(new BlockPos(x, 5, -1), stair.setValue(StairBlock.FACING, Direction.SOUTH));
            out.put(new BlockPos(x, 5, 1), stair.setValue(StairBlock.FACING, Direction.NORTH));
            out.put(new BlockPos(x, 6, 0), the("dark_oak_slab"));
            if (Math.abs(x) < 3) out.put(new BlockPos(x, 5, 0), the("dark_oak_log").setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, Direction.Axis.X));
        }
        return out;
    }

    /** It hangs to one side, so there's room to jump in past it. */
    private static void rope(Map<BlockPos, BlockState> out, int end) {
        for (int y = 4; y >= end; y--) out.put(new BlockPos(-1, y, 0), AbyssBlocks.WELL_ROPE.get().defaultBlockState().setValue(HangingBlock.TAIL, y == end));
    }

    // ---- Binah's ----

    /** Somebody has always wondered. */
    static void shallow(Kit k) {
        Map<BlockPos, BlockState> all = mouth();
        boolean wet = k.roll(20) < 0.5;
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            all.put(new BlockPos(x, -3, z), the("deepslate_tiles"));
            all.put(new BlockPos(x, -2, z), wet ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState());
        }
        rope(all, -1);
        all.forEach(k::lay);
        if (k.roll(21) < 0.1) k.chest(1, -2, 0, Direction.WEST);
    }

    // ---- Yesod's ----

    private static BlockPos real(YesodMap.Well w, int up) {
        return new BlockPos((int) Slabs.realX(AbyssMap.YESOD, w.x()), w.y() + up, (int) Slabs.realZ(AbyssMap.YESOD, w.z()));
    }

    private static volatile Map<BlockPos, BlockState> plan;

    private static Map<BlockPos, BlockState> plan() {
        if (plan != null) return plan;
        Map<BlockPos, BlockState> all = mouth();
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            all.put(new BlockPos(x, -FLOOR - 1, z), the("deepslate_bricks"));
            if (Math.abs(x) < 2 && Math.abs(z) < 2) all.put(new BlockPos(x, -FLOOR, z), AbyssBlocks.WELL_DARK.get().defaultBlockState());
        }
        rope(all, -FLOOR + 2);
        return plan = all;
    }

    static void build(AbyssGenerator.Builder b, long x, int y, long z) {
        plan().forEach((p, s) -> b.put(x + p.getX(), y + p.getY(), z + p.getZ(), s));
    }

    private static final net.minecraft.core.particles.ParticleOptions GLINT = ParticleTypes.END_ROD;

    /** Those on the Moon's stone come and go with it. Looked at once a second round each player. */
    static void tend(ServerLevel level, ServerPlayer p, long now) {
        AbyssMap map = AbyssLight.map(level);
        if (map == null) return;
        for (YesodMap.Well w : YesodMap.wells(map, Slabs.virtualX(p.getBlockX()) + 0.5, Slabs.virtualZ(p.getBlockZ()) + 0.5, 120)) {
            BlockPos at = real(w, 0);
            if (!AbyssRules.ready(level, at)) continue;
            // The far side has to be there by the time anyone gets to it.
            if (p.blockPosition().closerThan(at, 14)) Abyss.ticket(level, p, AbyssMap.below(AbyssMap.YESOD));
            Moon.State s = w.state(now);
            // The rope's wet, and catches the Moon where it goes over the beam. Only an open one has a rope.
            if (s.solid()) for (int n = 0; n < 3; n++) level.sendParticles(p, GLINT, true, true, at.getX() - 0.5, at.getY() + 7.2 + n * 0.5, at.getZ() + 0.5, 2, 0.12, 0.25, 0.12, 0.002);
            if (w.on() != YesodMap.On.MOON) continue;
            put(level, map, w, s.solid());
            if (s == Moon.State.GOING) {
                level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.4f, 0.5f);
                level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.FALLING_DUST, the("deepslate_bricks")), at.getX() + 0.5, at.getY() + 4.5, at.getZ() + 0.5, 24, 1.8, 0.4, 1.2, 0);
            }
        }
    }

    /** The well nearest to something, whichever is within reach: where its middle is, and whether it's there. */
    public record Near(BlockPos at, Moon.State state) {}

    public static @org.jspecify.annotations.Nullable Near near(ServerLevel level, Entity e, double reach) {
        AbyssMap map = AbyssLight.map(level);
        if (map == null || AbyssRules.slab(e) != AbyssMap.YESOD) return null;
        double x = Slabs.virtualX(e.getBlockX()) + 0.5, z = Slabs.virtualZ(e.getBlockZ()) + 0.5;
        return YesodMap.wells(map, x, z, reach).stream().filter(w -> Math.abs(w.y() - e.getY()) < 24).min(Comparator.comparingDouble(w -> AbyssMap.hypot(w.x() - x, w.z() - z)))
                .map(w -> new Near(real(w, 0), w.state(Yesod.time(level)))).orElse(null);
    }

    private static void put(ServerLevel level, AbyssMap map, YesodMap.Well w, boolean open) {
        if (level.getBlockState(real(w, -FLOOR)).is(AbyssBlocks.WELL_DARK.get()) == open) return;
        // From the bottom up when it comes, and from the top down when it goes, or the rope would drop off.
        List<Map.Entry<BlockPos, BlockState>> all = new ArrayList<>(plan().entrySet());
        BlockPos mid = real(w, 0);
        for (var e : all) {
            BlockPos at = mid.offset(e.getKey());
            level.setBlock(at, open ? e.getValue() : ground(map, at), 2 | 16);
        }
        level.playSound(null, mid, open ? SoundEvents.AMETHYST_CLUSTER_PLACE : SoundEvents.DEEPSLATE_BRICKS_BREAK, SoundSource.BLOCKS, 1.5f, 0.6f);
    }

    private static BlockState ground(AbyssMap map, BlockPos at) {
        double x = Slabs.virtualX(at.getX()) + 0.5, z = Slabs.virtualZ(at.getZ()) + 0.5;
        for (Island i : map.islands(AbyssMap.YESOD, x, z, x, z, at.getY() - 30, at.getY() + 30)) {
            int[] c = AbyssMap.column(i, x, z);
            if (c != null && at.getY() <= c[0] && at.getY() >= c[1]) return AbyssBlocks.MOONSTONE.get().defaultBlockState().setValue(MoonBlock.LIES, Moon.BODY);
        }
        return Blocks.AIR.defaultBlockState();
    }

    // ---- Down ----

    /** How far somebody has to have dropped for it to be a jump and not a climb. */
    private static final double DROP = 1.6;
    private static final Set<Relative> KEEP = EnumSet.of(Relative.DELTA_X, Relative.DELTA_Y, Relative.DELTA_Z, Relative.Y_ROT, Relative.X_ROT);

    /** Whether something is about to reach the black floor of a well, having fallen to it. */
    static boolean takes(ServerLevel level, Entity e) {
        if (!(e instanceof Player || e instanceof ItemEntity || e.isVehicle()) || e.isSpectator()) return false;
        boolean slow = e instanceof LivingEntity l && l.hasEffect(MobEffects.SLOW_FALLING) && !l.onClimbable() && !e.onGround();
        if (e.fallDistance < DROP && !slow) return false;
        BlockPos at = e.blockPosition();
        for (int down = 0; down <= (slow ? 1 : 2); down++) if (level.getBlockState(at.below(down)).is(AbyssBlocks.WELL_DARK.get())) return true;
        return false;
    }

    /** Out under the cloud on the far side, just as fast. */
    static void down(ServerLevel level, Entity e) {
        // Nobody takes a horse down a well.
        if (e.isVehicle()) {
            e.ejectPassengers();
            if (!(e instanceof Player)) return;
        }
        int to = AbyssMap.below(AbyssMap.YESOD);
        double fell = e.fallDistance;
        Abyss.ticket(level, e, to);
        level.playSound(null, e.blockPosition(), SoundEvents.WARDEN_AMBIENT, SoundSource.BLOCKS, 0.6f, 0.5f);
        Vec3 dest = new Vec3(e.getX() + (Slabs.cellX(to) - Slabs.cellX(AbyssMap.YESOD)) * (double) Slabs.SPACING, TOP, e.getZ() + (Slabs.cellZ(to) - Slabs.cellZ(AbyssMap.YESOD)) * (double) Slabs.SPACING);
        e.teleport(new TeleportTransition(level, dest, Vec3.ZERO, 0, 0, KEEP, TeleportTransition.DO_NOTHING));
        e.fallDistance = fell;
    }

    /** Where a well lets out. */
    public static final double TOP = Slabs.ARRIVE_Y - Slabs.VEIL_HALF - 8;

    // ---- And up ----

    /** The nearest well to whoever is under one that somebody could come up out of now. */
    private static YesodMap.@org.jspecify.annotations.Nullable Well nearest(ServerLevel level, Entity e) {
        AbyssMap map = AbyssLight.map(level);
        if (map == null) return null;
        double x = Slabs.virtualX((long) Math.floor(e.getX())) + 0.5, z = Slabs.virtualZ((long) Math.floor(e.getZ())) + 0.5;
        long now = Yesod.time(level);
        for (double reach = 700; reach < 6000; reach *= 2) {
            YesodMap.Well w = YesodMap.wells(map, x, z, reach).stream().filter(k -> k.state(now) == Moon.State.SOLID).min(Comparator.comparingDouble(k -> AbyssMap.hypot(k.x() - x, k.z() - z))).orElse(null);
            if (w != null) return w;
        }
        return null;
    }

    /** Has the land round it made, for somebody who's nearly there. */
    static void expect(ServerLevel level, Entity e) {
        YesodMap.Well w = nearest(level, e);
        if (w != null) level.getChunkSource().addTicketWithRadius(net.minecraft.server.level.TicketType.PORTAL, net.minecraft.world.level.ChunkPos.containing(real(w, 0)), 3);
    }

    /** Whoever climbs, or flies all the way, comes out holding the rope of the nearest well that's open. */
    static boolean up(ServerLevel level, Entity e) {
        YesodMap.Well w = nearest(level, e);
        if (w == null) return false;
        BlockPos rope = real(w, -FLOOR + 2).west();
        level.getChunk(rope);
        if (w.on() == YesodMap.On.MOON) put(level, AbyssLight.map(level), w, true);
        e.teleport(new TeleportTransition(level, new Vec3(rope.getX() + 0.5, rope.getY(), rope.getZ() + 0.5), Vec3.ZERO, 0, 0, EnumSet.of(Relative.Y_ROT, Relative.X_ROT), TeleportTransition.DO_NOTHING));
        e.resetFallDistance();
        level.playSound(null, rope, SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 1, 0.7f);
        return true;
    }
}
