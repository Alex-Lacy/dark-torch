package darktorch.abyss;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.mob.Hydra;
import darktorch.abyss.mob.NetzachMobs;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import org.jspecify.annotations.Nullable;

/**
 * An ornamental lake of the dead garden with the water gone, and what the Queen planted in the middle of it. The banks
 * stand four blocks over the mud, and one level way goes through them, for whoever can't climb. The {@link Hydra} runs
 * the fight. The design is netzach-boss-hydra.md.
 */
public final class Mire {
    private Mire() {}

    /** How far the mud reaches, how far the banks do, and how far from the trunk a head roots. */
    public static final double WIDE = 13, SOCKET = 3.2;
    static final int OUT = 20;
    public static final int SOCKETS = 9;
    /** How long the trunk stays split. */
    static final long AWAY = 3L * 24 * 60 * 60 * 1000;

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    /** The middle of the mud, at your feet. */
    public static Vec3 middle(Island i) {
        return new Vec3(Slabs.realX(i.slab(), (long) Math.floor(i.x())) + 0.5, Math.floor(i.y()) + 1, Slabs.realZ(i.slab(), (long) Math.floor(i.z())) + 0.5);
    }

    private static int turn(Island i) {
        return (int) (AbyssMap.unit(i.hash(), 61) * 4);
    }

    /** Which way the way in lies, from the trunk. */
    public static Vec3 way(Island i) {
        return switch (turn(i)) { case 0 -> new Vec3(1, 0, 0); case 1 -> new Vec3(0, 0, 1); case 2 -> new Vec3(-1, 0, 0); default -> new Vec3(0, 0, -1); };
    }

    /** One of the nine places a neck can grow from, from the middle: all of them on the shoulder of the one body. The way in comes between two of them. */
    public static Vec3 socket(Vec3 way, int k) {
        double a = Math.atan2(way.z, way.x) + Math.PI * 2 * (k + 0.5) / SOCKETS;
        return new Vec3(Math.cos(a) * SOCKET, 1, Math.sin(a) * SOCKET);
    }

    private static double roll(long hash, int a, int b, int n) {
        return AbyssMap.unit(AbyssMap.mix(hash, a, b, n), 0);
    }

    private static BlockState block(String id) {
        return AbyssSites.block(id);
    }

    private static BlockState slab(String id) {
        return block(id).setValue(SlabBlock.TYPE, SlabType.BOTTOM);
    }

    /** What stands at a place, counted from the island's middle with the way in towards +x, or null for whatever was there. The mud is at 0. */
    static @Nullable BlockState at(long hash, int x, int y, int z) {
        double d = AbyssMap.hypot(x, z), a = Math.atan2(z, x);
        boolean in = x > 0 && (z == 0 || z == -1);
        if (d < WIDE) {
            if (y < -1) return null;
            BlockState bark = AbyssBlocks.THORNWOOD.get().defaultBlockState();
            double near = 9;
            for (int k = 0; k < SOCKETS; k++) near = Math.min(near, Math.abs(Math.IEEEremainder(a - Math.PI * 2 * (k + 0.5) / SOCKETS, Math.PI * 2)) * d);
            if (y == -1) return AbyssBlocks.WITHERED_SOIL.get().defaultBlockState();
            if (y == 0) return d < 6.2 && near < 0.7 ? bark.setValue(RotatedPillarBlock.AXIS, Math.abs(Math.cos(a)) > 0.7 ? Direction.Axis.X : Direction.Axis.Z) : AbyssBlocks.MIRE_MUD.get().defaultBlockState();
            // The body: a low swollen bole that every neck grows out of the shoulder of. Nothing on it is tall enough to hide behind.
            double twist = 0.3 * Math.sin(a * 5 + y * 0.9), girth = y == 1 ? 4.1 : y == 2 ? 2.4 : y == 3 ? 1.9 : y == 4 ? 1.2 : 0;
            if (d < girth + twist) return bark;
            if (y == 1 && near < 0.55 && d < 5.2) return bark.setValue(RotatedPillarBlock.AXIS, Math.abs(Math.cos(a)) > 0.7 ? Direction.Axis.X : Direction.Axis.Z);
            // Where the far bank has slumped there's a way up out of it.
            int up = x < 0 && Math.abs(z) <= 2 ? (int) Math.ceil(d - 9.2) : 0;
            if (y <= up) return y == up ? AbyssBlocks.DRY_MOSS.get().defaultBlockState() : AbyssBlocks.WITHERED_SOIL.get().defaultBlockState();
            return AIR;
        }
        if (d > OUT) return null;
        if (in) return y < 0 ? null : y == 0 ? roll(hash, x, z, 402) < 0.25 ? AbyssBlocks.DRY_MOSS.get().defaultBlockState() : block("travertine_bricks") : AIR;
        boolean cheek = x > 0 && (z == 1 || z == -2);
        if (d < WIDE + 1.6 || cheek && d < OUT - 1.4) {
            // Dressed stone, and a broken coping on it.
            int high = d < WIDE + 1.6 ? 4 : Math.min(4, 1 + (int) ((OUT - d) / 1.4));
            boolean gone = roll(hash, x, z, 403) < 0.14;
            boolean post = d < WIDE + 1.6 && Math.abs(Math.IEEEremainder(a - 0.3, Math.PI / 4)) * d < 0.6;
            if (y < 0) return null;
            if (y < high) return roll(hash, x * 7 + y, z, 404) < 0.12 ? block("polished_travertine") : block("travertine_bricks");
            if (y == high) return gone ? slab("travertine_brick_slab") : block("polished_travertine");
            if (post && y <= high + 3) return y == high + 1 ? block("chiseled_travertine") : roll(hash, x, z, 405) < 0.5 && y > high + 1 ? AIR : block("travertine_wall");
            return AIR;
        }
        int bank = (int) Math.round(4 * (1 - (d - WIDE - 1.6) / (OUT - WIDE - 1.6)) + (AbyssMap.noise(hash + 406, x / 4.0, z / 4.0) - 0.5) * 0.8);
        if (y < 0 || y == 0 && bank <= 0) return null;
        if (y <= bank) return y < bank ? AbyssBlocks.WITHERED_SOIL.get().defaultBlockState() : roll(hash, x, z, 407) < 0.7 ? AbyssBlocks.DRY_MOSS.get().defaultBlockState() : AbyssBlocks.WITHERED_SOIL.get().defaultBlockState();
        return y == bank + 1 && roll(hash, x, z, 408) < 0.07 ? AbyssBlocks.BRAMBLE_HEDGE.get().defaultBlockState() : AIR;
    }

    // ---- Whether it has grown back ----

    private static final class Ledger extends SavedData {
        private static final Codec<Ledger> CODEC = Codec.unboundedMap(Codec.STRING, Codec.LONG).xmap(Ledger::new, l -> Map.copyOf(l.until));
        private static final SavedDataType<Ledger> TYPE = new SavedDataType<>(DarkTorchMod.id("netzach_mires"), () -> new Ledger(Map.of()), CODEC);
        private final Map<String, Long> until;

        private Ledger(Map<String, Long> until) {
            this.until = new HashMap<>(until);
        }

        static Ledger of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }
    }

    public static void beaten(ServerLevel level, long island) {
        Ledger l = Ledger.of(level);
        l.until.put(Long.toString(island), System.currentTimeMillis() + AWAY);
        l.setDirty();
    }

    /** For testing: every one near here has grown back. */
    static boolean back(ServerLevel level, Vec3 at) {
        Island i = Netzach.on(level, at, AbyssMap.Kind.MIRE, 60);
        if (i == null) return false;
        Ledger l = Ledger.of(level);
        l.until.remove(Long.toString(i.hash()));
        l.setDirty();
        return true;
    }

    /** The one in each basin. A new one can't be found by looking for it until its chunk is up and running. */
    private static final Map<Long, java.lang.ref.WeakReference<Hydra>> HERE = new HashMap<>();

    static void tick(ServerLevel level) {
        if (level.getGameTime() % 10 != 7) return;
        for (ServerPlayer p : level.players()) {
            Island i = Netzach.on(level, p.position(), AbyssMap.Kind.MIRE, 60);
            if (i == null || Math.abs(p.getY() - i.y()) > 40 || Ledger.of(level).until.getOrDefault(Long.toString(i.hash()), 0L) > System.currentTimeMillis()) continue;
            var here = HERE.get(i.hash());
            if (here != null && here.get() instanceof Hydra h && !h.isRemoved() && h.level() == level) continue;
            Vec3 middle = middle(i);
            boolean ready = true;
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) ready &= AbyssRules.ready(level, BlockPos.containing(middle).offset(x * 16, 0, z * 16));
            if (!ready || !level.getEntitiesOfClass(Hydra.class, AABB.ofSize(middle, 6, 12, 6)).isEmpty()) continue;
            mend(level, i);
            Hydra h = new Hydra(NetzachMobs.HYDRA.get(), level);
            h.setPos(middle);
            h.planted(i.hash(), way(i));
            level.addFreshEntity(h);
            HERE.put(i.hash(), new java.lang.ref.WeakReference<>(h));
        }
    }

    /** The basin as it was: the trunk closed up, and whatever was put down in the mud taken out of it. */
    private static void mend(ServerLevel level, Island i) {
        int turn = turn(i), r = (int) WIDE;
        BlockPos o = BlockPos.containing(middle(i)).below();
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) for (int y = 0; y <= 9; y++) {
            if (AbyssMap.hypot(x, z) >= WIDE) continue;
            BlockState s = at(i.hash(), x, y, z);
            BlockPos p = switch (turn) { case 0 -> o.offset(x, y, z); case 1 -> o.offset(-z, y, x); case 2 -> o.offset(-x, y, -z); default -> o.offset(z, y, -x); };
            if (s != null && level.getBlockState(p).getBlock() != s.getBlock()) level.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    // ---- While it's awake ----

    static void register(IEventBus bus) {
        bus.addListener(Mire::breaks);
        bus.addListener(Mire::places);
        bus.addListener(Mire::explodes);
        Hydra.register(bus);
    }

    private static @Nullable Hydra over(net.minecraft.world.level.LevelAccessor in, BlockPos pos) {
        if (!(in instanceof ServerLevel level)) return null;
        Vec3 at = Vec3.atCenterOf(pos);
        for (Hydra h : level.getEntitiesOfClass(Hydra.class, new AABB(pos).inflate(20), Hydra::awake)) if (at.subtract(h.position()).horizontalDistance() < WIDE + 2 && Math.abs(at.y - h.getY()) < 10) return h;
        return null;
    }

    static void breaks(BreakBlockEvent event) {
        Hydra h = over(event.getLevel(), event.getPos());
        if (h != null && !h.placed(event.getPos())) event.setCanceled(true);
    }

    static void places(BlockEvent.EntityPlaceEvent event) {
        Hydra h = over(event.getLevel(), event.getPos());
        if (h != null) h.place(event.getPos());
    }

    static void explodes(ExplosionEvent.Detonate event) {
        Hydra h = over(event.getLevel(), BlockPos.containing(event.getExplosion().center()));
        if (h != null) event.getAffectedBlocks().removeIf(p -> !h.placed(p));
    }
}
