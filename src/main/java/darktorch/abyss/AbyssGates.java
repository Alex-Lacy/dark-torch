package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;

/** Every way into the Abyss that has been opened, and the ring in Keter each one comes out by. */
public final class AbyssGates extends SavedData {
    /** A gate's middle, its dimension, the middle of its exit ring (in Keter), and whether it still stands open. */
    public record Gate(Identifier dimension, BlockPos at, BlockPos exit, boolean open) {
        static final Codec<Gate> CODEC = RecordCodecBuilder.create(i -> i.group(
                Identifier.CODEC.fieldOf("dimension").forGetter(Gate::dimension), BlockPos.CODEC.fieldOf("at").forGetter(Gate::at),
                BlockPos.CODEC.fieldOf("exit").forGetter(Gate::exit), Codec.BOOL.fieldOf("open").forGetter(Gate::open)).apply(i, Gate::new));
    }

    private static final Codec<AbyssGates> CODEC = RecordCodecBuilder.create(i -> i.group(Gate.CODEC.listOf().fieldOf("gates").forGetter(g -> List.copyOf(g.gates))).apply(i, AbyssGates::new));
    private static final SavedDataType<AbyssGates> TYPE = new SavedDataType<>(DarkTorchMod.id("abyss_gates"), () -> new AbyssGates(List.of()), CODEC);

    /** Gates this close together share one exit ring, and a slab only reaches this far from its middle. */
    private static final int SHARED = 64, FURTHEST = 1_900_000;
    /** How wide the arrival islet is, and how much empty air it wants over it. */
    private static final double RADIUS = 22;
    private static final int HEADROOM = 24;

    private final List<Gate> gates;

    private AbyssGates(List<Gate> gates) {
        this.gates = new ArrayList<>(gates);
    }

    public static AbyssGates of(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    /** The nearest gate still open in a level, or null. */
    public BlockPos nearest(Level level, Vec3 from) {
        BlockPos best = null;
        for (Gate g : gates)
            if (g.open && g.dimension.equals(level.dimension().identifier()) && (best == null || g.at.distToCenterSqr(from) < best.distToCenterSqr(from))) best = g.at;
        return best;
    }

    /** On a player's own side: the middle of every ring that leads home, for the light over each (AbyssSky). */
    public static List<BlockPos> ways = List.of();

    /** The one under the first gate is there from the start. */
    List<BlockPos> rings(ServerLevel abyss) {
        return java.util.stream.Stream.concat(java.util.stream.Stream.of(BlockPos.containing(AbyssRules.arrival(AbyssLight.map(abyss))).below()), gates.stream().map(Gate::exit)).distinct().toList();
    }

    static void tell(ServerPlayer p) {
        ServerLevel abyss = p.level().getServer().getLevel(Abyss.LEVEL);
        if (abyss != null) AbyssNet.ways(p, of(abyss).rings(abyss));
    }

    private Gate at(Level level, BlockPos middle) {
        for (Gate g : gates) if (g.at.equals(middle) && g.dimension.equals(level.dimension().identifier())) return g;
        return null;
    }

    /** Remembers a newly lit gate and makes sure there's a ring under it in Keter. False if the Abyss isn't loaded. */
    boolean open(ServerLevel level, BlockPos middle) {
        ServerLevel abyss = level.getServer().getLevel(Abyss.LEVEL);
        if (abyss == null) return false;
        Gate old = at(level, middle);
        BlockPos exit = old != null ? old.exit : null;
        int x = Math.clamp(middle.getX(), -FURTHEST, FURTHEST), z = Math.clamp(middle.getZ(), -FURTHEST, FURTHEST);
        if (exit == null) for (Gate g : gates) if (Math.hypot(g.exit.getX() - x, g.exit.getZ() - z) < SHARED) exit = g.exit;
        if (exit == null) exit = Math.hypot(x, z) < SHARED ? BlockPos.containing(AbyssRules.arrival(AbyssLight.map(abyss))).below() : islet(abyss, x, z);
        gates.remove(old);
        // The newest gate is last, so a shared ring leads back to it.
        gates.add(new Gate(level.dimension().identifier(), middle.immutable(), exit, true));
        setDirty();
        for (ServerPlayer p : level.getServer().getPlayerList().getPlayers()) tell(p);
        return true;
    }

    void close(ServerLevel level, BlockPos middle) {
        Gate g = at(level, middle);
        if (g == null || !g.open) return;
        gates.set(gates.indexOf(g), new Gate(g.dimension, g.at, g.exit, false));
        setDirty();
    }

    /** Drops a player through a gate. */
    void enter(ServerPlayer player, BlockPos middle) {
        Gate g = at(player.level(), middle);
        if (g != null) AbyssRules.enter(player, Vec3.atBottomCenterOf(g.exit.above()));
    }

    /** The exit ring someone is standing in, or null. */
    BlockPos ring(Vec3 at) {
        for (Gate g : gates) if (inRing(at, g.exit)) return g.exit;
        return null;
    }

    static boolean inRing(Vec3 at, BlockPos exit) {
        return Math.hypot(at.x - exit.getX() - 0.5, at.z - exit.getZ() - 0.5) <= 2.6 && Math.abs(at.y - exit.getY() - 1) <= 1.5;
    }

    /** Sends someone out of an exit ring to beside the gate it belongs to. False if there's no such gate. */
    boolean leave(ServerPlayer player, BlockPos exit) {
        for (int i = gates.size() - 1; i >= 0; i--) {
            Gate g = gates.get(i);
            ServerLevel to = g.exit.equals(exit) ? player.level().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, g.dimension)) : null;
            if (to == null) continue;
            AbyssRules.out(player, to, GateBlock.beside(to, g.at));
            return true;
        }
        return false;
    }

    // ---- The islet in Keter ----

    /** Lays an ash islet with the ring set in it at this x and z, wherever near the top of Keter there's the most room. */
    private static BlockPos islet(ServerLevel abyss, int x, int z) {
        AbyssMap map = AbyssLight.map(abyss);
        int top = (int) AbyssRules.arrival(map).y - 1, best = top, least = Integer.MAX_VALUE;
        for (int down = 0; down <= 180 && least > 0; down += 12) {
            int full = 0;
            for (int dx = -24; dx <= 24; dx += 6)
                for (int dz = -24; dz <= 24; dz += 6)
                    for (int dy = -18; dy <= HEADROOM; dy += 3)
                        if (!abyss.getBlockState(new BlockPos(x + dx, top - down + dy, z + dz)).isAir()) full++;
            if (full < least) {
                least = full;
                best = top - down;
            }
        }
        AbyssMap.Island i = new AbyssMap.Island(AbyssMap.KETER, x + 0.5, best, z + 0.5, RADIUS, 18, AbyssMap.Kind.ARRIVAL, false, AbyssMap.mix(map.seed(), x, 77, z));
        int reach = (int) (RADIUS * 1.3) + 3;
        for (int cx = x - reach >> 4; cx <= x + reach >> 4; cx++)
            for (int cz = z - reach >> 4; cz <= z + reach >> 4; cz++) {
                LevelChunk chunk = abyss.getChunk(cx, cz);
                new AbyssGenerator.Builder(chunk, map, AbyssMap.KETER, cx << 4, cz << 4) {
                    @Override
                    void set(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
                        abyss.setBlock(pos, state, 2 | 16);
                    }
                }.only(i);
            }
        return new BlockPos(x, best, z);
    }
}
