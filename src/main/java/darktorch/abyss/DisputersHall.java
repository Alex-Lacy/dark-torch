package darktorch.abyss;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import darktorch.abyss.Hearts.Heart;
import darktorch.abyss.mob.GreatScales;
import darktorch.abyss.mob.TiferetMobs;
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
 * What a dead Heart has where its core was: a round black hall with eight thrones, and the door to its root in the middle of
 * the floor. The {@link GreatScales} hang in it and run the fight. The design is tiferet-boss-disputers.md.
 */
public final class DisputersHall {
    private DisputersHall() {}

    /** How far the hall reaches, how high it is, and how far under the Heart's middle its floor is. */
    public static final double WIDE = 20.5;
    public static final int HIGH = 12, UNDER = 8;
    /** The sealed door in the floor, and how much of the floor goes when it tears. */
    public static final double DOOR = 4.6, TORN = 8.5;
    /** Two flights of winding stair, joined by a passage: one behind the middle, under the crypt's door, and one outside the wall. */
    private static final int FIRST = CityBuilder.SHAFT, SECOND = 27, OVER = 17, TURN = 6;
    private static final double ROOM = 3.6;
    /** How long they stay dead: three days, by the clock on the wall. */
    static final long AWAY = 3L * 24 * 60 * 60 * 1000;

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    /** The same stone as the city over it, so that a floor in the scales' light shows every shadow on it. By itself, because this class is wanted before there are any blocks. */
    private static final class Of {
        static final BlockState BRICK = AbyssBlocks.BETHEL_BRICKS.get().defaultBlockState(), SMOOTH = AbyssBlocks.POLISHED_BETHEL_STONE.get().defaultBlockState(), CARVED = AbyssBlocks.CHISELED_BETHEL_STONE.get().defaultBlockState(),
                WORN = AbyssBlocks.BETHEL_STONE.get().defaultBlockState(), PILLAR = AbyssBlocks.BETHEL_PILLAR.get().defaultBlockState(), STEP = AbyssSites.block("bethel_brick_slab");
    }

    /** The block the floor is made of. You stand on top of it. */
    public static int floor(Heart h) {
        return (int) Math.floor(h.y()) - UNDER;
    }

    /** The middle of the hall, at your feet. */
    public static Vec3 middle(Heart h) {
        return Tiferet.real(h, 0, floor(h) + 1, 0).add(0.5, 0, 0.5);
    }

    /** What belongs at a place in or round the hall, or null where the wood of the Heart is as it was. {@code u} and {@code v} are the city's own. */
    static @Nullable BlockState at(Heart h, double u, double v, int y) {
        int up = y - floor(h);
        double d = AbyssMap.hypot(u, v), a = Math.atan2(v, u);
        BlockState sealed = AbyssBlocks.SEALED_DEAD_HEARTWOOD.get().defaultBlockState(), gold = AbyssBlocks.DEAD_HEART_GOLD.get().defaultBlockState();
        // The way in, through everything.
        double door = Math.abs(u);
        if (v < -WIDE + 0.5 && v > -SECOND && door < 2 && up >= 0 && up <= 4) return up == 0 ? Of.BRICK : up == 4 && door > 1 ? Of.SMOOTH : AIR;
        if (v < -FIRST && v > -SECOND && door < 2 && up >= OVER && up <= OVER + 4) return up == OVER ? Of.BRICK : up == OVER + 4 && door > 1 ? Of.SMOOTH : AIR;
        if (up >= OVER && y < CityBuilder.crypt(h)) {
            BlockState s = stair(u, v + FIRST, up - OVER);
            if (s != null) return s;
        }
        if (up >= 0 && up <= OVER + 5) {
            BlockState s = stair(u, v + SECOND, up);
            if (s != null) return s;
        }
        if (v < -WIDE - 1 && door < 4 && up >= -2 && up <= 6 || v < -FIRST && v > -SECOND && door < 4 && up >= OVER - 2 && up <= OVER + 6
                || AbyssMap.hypot(u, v + SECOND) < ROOM + 2 && up >= -2 && up <= OVER + 7 || AbyssMap.hypot(u, v + FIRST) < ROOM + 2 && up >= OVER - 2) return sealed;
        if (d > WIDE + 2) return null;
        if (up < -2) return null;
        if (up < 0) return sealed;
        if (up == 0) return d > WIDE ? sealed : ground(u, v, d, a);
        // Eight bays with a throne in each, and a pillar between every two.
        double bay = Math.abs(Math.IEEEremainder(a, Math.PI / 4));
        boolean pillar = bay * d < 0.9;
        if (up <= HIGH) {
            if (d > WIDE + 1) return sealed;
            if (d > WIDE) return up == HIGH || up == 1 ? Of.CARVED : AbyssMap.noise(h.hash() + 71, a * 5 + 20, up / 2.6) > 0.72 ? gold : pillar ? Of.PILLAR : up == 5 ? Of.SMOOTH : up < 5 ? Of.BRICK : sealed;
            // Six limbs came in here once.
            for (int k = 0; k < 6; k++) {
                double b = Math.PI / 6 + k * Math.PI / 3, off = Math.hypot(Math.IEEEremainder(a - b, Math.PI * 2) * d, up - 8.2), in = WIDE - 2.2 - (k * 7 % 3) * 0.6;
                if (off < 1.9 && d > in + off * 0.35) return off > 1.2 ? sealed.setValue(RotatedPillarBlock.AXIS, Math.abs(Math.cos(b)) > 0.7 ? Direction.Axis.X : Direction.Axis.Z) : AbyssBlocks.DEAD_HEARTWOOD_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Math.abs(Math.cos(b)) > 0.7 ? Direction.Axis.X : Direction.Axis.Z);
            }
            if (pillar && d > WIDE - 1.1 && Math.abs(u) > 2.5) return up == 1 || up == HIGH - 1 ? Of.CARVED : Of.PILLAR;
            // Ribs, coming down a little at the wall.
            if (pillar && up == HIGH && d > 13) return Of.SMOOTH;
            return AIR;
        }
        if (up == HIGH + 1) return d < 2.2 ? gold : pillar || Math.abs(d - 9) < 0.6 ? Of.SMOOTH : sealed;
        return d < CityBuilder.CHAMBER + 2 && y <= h.y() + CityBuilder.CHAMBER + 2 ? sealed : null;
    }

    /** The floor: rings and spokes, round a door that hasn't a handle. */
    static BlockState ground(double u, double v, double d, double a) {
        double spoke = Math.abs(Math.IEEEremainder(a, Math.PI / 4)) * d;
        if (d < DOOR) return AbyssBlocks.CRYPT_DOOR.get().defaultBlockState();
        if (d < DOOR + 1) return AbyssBlocks.DEAD_HEART_GOLD.get().defaultBlockState();
        if (Math.abs(d - 12.5) < 0.5) return Of.CARVED;
        if (spoke < 0.6 || d > WIDE - 1.6) return Of.SMOOTH;
        return Math.floorMod((int) Math.floor(d) * 7 + (int) Math.floor(a * d / 3), 9) == 0 ? Of.WORN : Of.BRICK;
    }

    /** A winding stair in a round shaft, in half steps, {@link #TURN} blocks to a turn. */
    private static @Nullable BlockState stair(double u, double v, int up) {
        double r = AbyssMap.hypot(u, v);
        if (r > ROOM) return null;
        if (Math.abs(u) < 0.6 && Math.abs(v) < 0.6) return Of.SMOOTH;
        int half = (int) Math.floor((Math.atan2(v, u) + Math.PI * 1.5) / (Math.PI * 2) * TURN * 2) % (TURN * 2), at = Math.floorMod(up, TURN);
        if (at == half / 2) return half % 2 == 0 ? Of.STEP.setValue(SlabBlock.TYPE, SlabType.BOTTOM) : Of.STEP.setValue(SlabBlock.TYPE, SlabType.DOUBLE);
        return AIR;
    }

    /** Nothing is born in there but them. */
    static void spawns(net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent event) {
        if (event.getSpawnType() != net.minecraft.world.entity.EntitySpawnReason.NATURAL) return;
        Vec3 at = new Vec3(event.getX(), event.getY(), event.getZ());
        Heart h = Tiferet.country(event.getLevel().getLevel(), at);
        if (h != null && !h.alive() && middle(h).subtract(at).horizontalDistance() < WIDE + 12 && at.y < floor(h) + OVER + 8 && at.y >= floor(h)) event.setSpawnCancelled(true);
    }

    // ---- Whether they're in ----

    static final class Ledger extends SavedData {
        private static final Codec<Ledger> CODEC = Codec.unboundedMap(Codec.STRING, Codec.LONG).xmap(Ledger::new, l -> Map.copyOf(l.until));
        private static final SavedDataType<Ledger> TYPE = new SavedDataType<>(DarkTorchMod.id("tiferet_disputers"), () -> new Ledger(Map.of()), CODEC);
        private final Map<String, Long> until;

        private Ledger(Map<String, Long> until) {
            this.until = new HashMap<>(until);
        }

        static Ledger of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }
    }

    /** Beaten, and the door in their floor is open until they're back. */
    public static boolean away(ServerLevel level, Heart h) {
        return Ledger.of(level).until.getOrDefault(Long.toString(h.key()), 0L) > System.currentTimeMillis();
    }

    public static void beaten(ServerLevel level, Heart h) {
        Ledger l = Ledger.of(level);
        l.until.put(Long.toString(h.key()), System.currentTimeMillis() + AWAY);
        l.setDirty();
    }

    /** For testing: they're back now. */
    static boolean back(ServerLevel level, Vec3 at) {
        Heart h = Tiferet.country(level, at);
        if (h == null || h.alive()) return false;
        Ledger l = Ledger.of(level);
        l.until.remove(Long.toString(h.key()));
        l.setDirty();
        return true;
    }

    static void tick(ServerLevel level) {
        if (level.getGameTime() % 10 != 3) return;
        for (ServerPlayer p : level.players()) {
            Heart h = Tiferet.country(level, p.position());
            if (h == null || h.alive()) continue;
            Vec3 middle = middle(h);
            if (p.position().distanceTo(middle) > 60) continue;
            if (away(level, h) || !AbyssRules.ready(level, BlockPos.containing(middle)) || !AbyssRules.ready(level, BlockPos.containing(middle).offset(24, 0, 24)) || !AbyssRules.ready(level, BlockPos.containing(middle).offset(-24, 0, -24))) continue;
            if (!level.getEntitiesOfClass(GreatScales.class, AABB.ofSize(middle, 8, 8, 8)).isEmpty()) continue;
            mend(level, h, WIDE + 1);
            GreatScales s = new GreatScales(TiferetMobs.GREAT_SCALES.get(), level);
            s.setPos(middle);
            s.hung(h, Tiferet.real(h, 0, 0, -1).subtract(Tiferet.real(h, 0, 0, 0)));
            level.addFreshEntity(s);
        }
    }

    /** Puts the floor back as it was, and whatever else has been changed under the ceiling. */
    public static void mend(ServerLevel level, Heart h, double reach) {
        int f = floor(h), r = (int) Math.ceil(reach);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int u = -r; u <= r; u++) for (int v = -r; v <= r; v++) {
            if (AbyssMap.hypot(u, v) > reach) continue;
            Vec3 at = Tiferet.real(h, u, 0, v);
            for (int y = f - 2; y <= f; y++) {
                BlockState s = at(h, u, v, y);
                p.set((int) Math.floor(at.x), y, (int) Math.floor(at.z));
                if (s != null && level.getBlockState(p) != s) level.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    // ---- While they fight ----

    static void register(IEventBus bus) {
        bus.addListener(DisputersHall::spawns);
        bus.addListener(DisputersHall::breaks);
        bus.addListener(DisputersHall::places);
        bus.addListener(DisputersHall::explodes);
    }

    private static @Nullable GreatScales over(net.minecraft.world.level.LevelAccessor in, BlockPos pos) {
        if (!(in instanceof ServerLevel level)) return null;
        Vec3 at = Vec3.atCenterOf(pos);
        for (GreatScales s : GreatScales.all(level)) if (s.fighting() && s.holds(at, 6)) return s;
        return null;
    }

    static void breaks(BreakBlockEvent event) {
        GreatScales s = over(event.getLevel(), event.getPos());
        if (s != null && !s.placed(event.getPos())) event.setCanceled(true);
    }

    static void places(BlockEvent.EntityPlaceEvent event) {
        GreatScales s = over(event.getLevel(), event.getPos());
        if (s != null) s.place(event.getPos());
    }

    static void explodes(ExplosionEvent.Detonate event) {
        GreatScales s = over(event.getLevel(), BlockPos.containing(event.getExplosion().center()));
        if (s != null) event.getAffectedBlocks().removeIf(p -> !s.placed(p));
    }
}
