package darktorch.garden.makeshift.game;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Hearts;
import darktorch.abyss.Slabs;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Where in the world each crew is at home, and who has found it. Three are in the overworld, further and further from where everyone starts, and
 * the seed says which way. The other three are each on a floor of the Abyss, by the first camp lamp that anybody finds there. Only the place is
 * kept: the crew comes out as somebody comes near and goes in when nobody is.
 */
public final class Places {
    private Places() {}

    /** The three from the Abyss. */
    static final int GEVURAH = 4, NETZACH = 5, MALKUTH = 6;
    /** How near somebody comes before a crew is out. */
    public static final double NEAR = 64;
    /** How far from where everyone starts each of the first three is, at least and at most. */
    private static final int[][] FAR = {{200, 400}, {600, 900}, {1200, 1600}};
    /** The ways round that are tried before looking further off, how many of them for dry land at once, and how much further. */
    private static final int WAYS = 8;
    private static final double FURTHER = 60;
    /** How far from the place meant they may stand, and how far up or down from a lamp. */
    private static final int ROUND = 16, UP_OR_DOWN = 6;
    /** How far from a lamp: at least, and at most, and in Malkuth. */
    private static final int LEAST = 9, MOST = 24, MOST_MALKUTH = 14;
    /** How near a lamp must be to have been found. */
    static final int FINDS = 8;
    /** Air each of them needs over the ones below it, and room all round, and how much of that has ground under it. */
    private static final double EACH_TALL = 1.5;
    private static final int ROOM = 2, GROUND = 1;
    /** A camp's own lamp is no further than this from the middle of its island, and the keepers' fire at a root's foot no further than this from where the map has it. */
    private static final double CAMP = 14, HEARTH = 8;
    private static final int LOOKS_AGAIN = 200;

    private static final class Place {
        @Nullable GlobalPos at;
        float yaw;
        /** Whether that is a place they can stand, and not only the way to look. */
        boolean stands;
        /** Where everyone started when it was first worked out, and which way round it is being looked for. */
        @Nullable BlockPos from;
        int way;
        /** Whose light it is by, and who has found that. */
        @Nullable BlockPos lamp;
        final Set<UUID> found = new HashSet<>();
        transient long next;

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.storeNullable("at", GlobalPos.CODEC, at);
            t.putFloat("yaw", yaw);
            t.putBoolean("stands", stands);
            t.storeNullable("from", BlockPos.CODEC, from);
            t.putInt("way", way);
            t.storeNullable("lamp", BlockPos.CODEC, lamp);
            t.store("found", UUIDUtil.CODEC.listOf(), List.copyOf(found));
            return t;
        }

        static Place load(CompoundTag t) {
            Place p = new Place();
            p.at = t.read("at", GlobalPos.CODEC).orElse(null);
            p.yaw = t.getFloatOr("yaw", 0);
            p.stands = t.getBooleanOr("stands", false);
            p.from = t.read("from", BlockPos.CODEC).orElse(null);
            p.way = t.getIntOr("way", 0);
            p.lamp = t.read("lamp", BlockPos.CODEC).orElse(null);
            t.read("found", UUIDUtil.CODEC.listOf()).ifPresent(p.found::addAll);
            return p;
        }
    }

    /** What is kept with the world: a place for each crew. */
    static final class Book extends SavedData {
        static final Codec<Book> CODEC = CompoundTag.CODEC.listOf().xmap(Book::read, b -> b.all.stream().map(Place::save).toList());
        private final List<Place> all = new ArrayList<>();

        Book() {
            for (int i = 0; i < Crew.CREWS; i++) all.add(new Place());
        }

        private static Book read(List<CompoundTag> each) {
            Book b = new Book();
            for (int i = 0; i < Math.min(each.size(), Crew.CREWS); i++) b.all.set(i, Place.load(each.get(i)));
            return b;
        }

        private Place of(int crew) {
            return all.get(crew - 1);
        }
    }

    private static final SavedDataType<Book> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_makeshift_places"), Book::new, Book.CODEC);

    static Book book(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    // ---- What others ask ----

    /**
     * Null while it isn't anywhere yet, as one from the Abyss isn't until somebody has found a lamp there. Until somebody has been near one of the
     * overworld's, this is only about where it will be, at the height of the sea.
     */
    public static @Nullable GlobalPos crew(MinecraftServer server, int crew) {
        Book b = book(server);
        Place p = b.of(crew);
        if (p.at == null && crew < Crew.FLOORS) {
            p.from = server.overworld().getRespawnData().pos();
            meant(server.overworld(), b, crew);
        }
        return p.at;
    }

    /** Whether this player may be shown the way to it. One in the Abyss, only once they have been by the lamp themselves. */
    public static boolean found(ServerPlayer p, int crew) {
        MinecraftServer server = p.level().getServer();
        return crew(server, crew) != null && (crew < Crew.FLOORS || book(server).of(crew).found.contains(p.getUUID()));
    }

    /** Whether it is in this world, and on this floor of the Abyss, so that there is a way to point. */
    public static boolean here(Level level, Vec3 from, GlobalPos at) {
        return level.dimension() == at.dimension() && (level.dimension() != Abyss.LEVEL || floor(from) == floor(Vec3.atCenterOf(at.pos())));
    }

    private static int floor(Vec3 at) {
        return Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z));
    }

    /** Puts one at home here, whatever was so before, and whoever asked has found it. */
    public static void set(ServerLevel level, int crew, BlockPos at, float yaw, @Nullable ServerPlayer by) {
        Book b = book(level.getServer());
        dismiss(crew);
        Place p = b.of(crew);
        p.at = GlobalPos.of(level.dimension(), at.immutable());
        p.yaw = yaw;
        p.stands = true;
        p.lamp = null;
        p.next = 0;
        if (by != null) p.found.add(by.getUUID());
        b.setDirty();
    }

    /** As if nobody had ever come across it. */
    static void forget(MinecraftServer server, int crew) {
        dismiss(crew);
        Book b = book(server);
        b.all.set(crew - 1, new Place());
        b.setDirty();
    }

    private static void dismiss(int crew) {
        for (Crew c : List.copyOf(Crew.ALL)) if (c.placed && c.which == crew) c.dismiss();
    }

    // ---- Every second ----

    public static void tick(ServerLevel level) {
        if (level.dimension() == Abyss.LEVEL) for (ServerPlayer p : level.players()) if (p.isAlive()) lamps(level, p);
        for (int k = 1; k <= Crew.CREWS; k++) tick(level, k);
    }

    /** Has one crew out if somebody is near where it is at home. */
    static void tick(ServerLevel level, int crew) {
        if (level.players().isEmpty()) return;
        GlobalPos at = crew(level.getServer(), crew);
        if (at == null || at.dimension() != level.dimension() || Crew.ALL.stream().anyMatch(c -> c.placed && c.which == crew)) return;
        Book b = book(level.getServer());
        Place p = b.of(crew);
        ServerPlayer by = near(level, p);
        if (by == null || level.getGameTime() < p.next || !loaded(level, p.at.pos())) return;
        if (crew == MALKUTH && darktorch.fight.Lilith.in(level) != null) return;
        int tall = Crew.bodies(crew).length;
        if (!p.stands || !stands(level, p.at.pos(), tall)) {
            p.next = level.getGameTime() + LOOKS_AGAIN;
            BlockPos spot = p.lamp != null ? byLamp(level, p.lamp, crew) : spot(level, p.at.pos(), 0, ROUND, tall, p.stands || crew >= Crew.FLOORS ? UP_OR_DOWN : -1);
            if (spot == null) {
                // Not here, then. Round to the next.
                if (!p.stands && p.from != null) {
                    p.way++;
                    p.next = 0;
                    meant(level, b, crew);
                }
                return;
            }
            stand(level, b, p, spot, by.position());
        }
        Crew.call(level, crew, Vec3.atBottomCenterOf(p.at.pos()), p.yaw).placed = true;
    }

    private static void stand(ServerLevel level, Book b, Place p, BlockPos spot, Vec3 faces) {
        p.at = GlobalPos.of(level.dimension(), spot.immutable());
        p.yaw = (float) Math.toDegrees(Math.atan2(spot.getX() + 0.5 - faces.x, faces.z - spot.getZ() - 0.5));
        p.stands = true;
        p.next = 0;
        b.setDirty();
    }

    private static @Nullable ServerPlayer near(ServerLevel level, Place p) {
        BlockPos at = p.at.pos();
        for (ServerPlayer each : level.players()) {
            if (!each.isAlive()) continue;
            double flat = Math.hypot(each.getX() - at.getX() - 0.5, each.getZ() - at.getZ() - 0.5);
            // Until it stands somewhere, its height means nothing.
            if (flat <= NEAR && (!p.stands || Math.abs(each.getY() - at.getY()) <= NEAR)) return each;
        }
        return null;
    }

    private static boolean loaded(ServerLevel level, BlockPos at) {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (!level.isPositionEntityTicking(at.offset(x * ROUND, 0, z * ROUND))) return false;
        return true;
    }

    // ---- In the overworld ----

    /** Which way and how far it is, by the seed, round from there past what is sea or river. */
    private static void meant(ServerLevel level, Book b, int crew) {
        Place p = b.of(crew);
        BlockPos at = p.from;
        for (int tries = 0; tries < WAYS; tries++, p.way++) {
            at = way(level.getSeed(), p.from, crew, p.way).atY(level.getSeaLevel());
            Holder<Biome> biome = level.getUncachedNoiseBiome(at.getX() >> 2, at.getY() >> 2, at.getZ() >> 2);
            if (!biome.is(BiomeTags.IS_OCEAN) && !biome.is(BiomeTags.IS_RIVER)) break;
        }
        p.at = GlobalPos.of(level.dimension(), at);
        b.setDirty();
    }

    static BlockPos way(long seed, BlockPos from, int crew, int way) {
        RandomSource random = RandomSource.create(seed + 7919L * crew);
        double angle = random.nextDouble() * Math.PI * 2 + way * Math.PI * 2 / WAYS;
        int[] far = FAR[crew - 1];
        double d = far[0] + random.nextDouble() * (far[1] - far[0]) + way / WAYS * FURTHER;
        return BlockPos.containing(from.getX() + Math.cos(angle) * d, from.getY(), from.getZ() + Math.sin(angle) * d);
    }

    // ---- By a lamp ----

    /** Which crew is on that floor, or 0. */
    static int on(int floor) {
        return switch (floor) {
            case AbyssMap.GEVURAH -> GEVURAH;
            case AbyssMap.NETZACH -> NETZACH;
            case AbyssMap.MALKUTH -> MALKUTH;
            default -> 0;
        };
    }

    private static void lamps(ServerLevel level, ServerPlayer p) {
        int crew = on(floor(p.position()));
        if (crew > 0) finds(level, p, crew, at -> camps(level, at, crew));
    }

    /** Somebody is about on its floor. The first lamp anybody comes to is the one it is by, and whoever comes to that one has found it. */
    static void finds(ServerLevel level, ServerPlayer p, int crew, Predicate<BlockPos> counts) {
        Book b = book(level.getServer());
        Place at = b.of(crew);
        if (at.found.contains(p.getUUID())) return;
        BlockPos lamp = at.lamp;
        if (lamp == null && at.at == null && level.getGameTime() >= at.next) {
            lamp = lamp(level, p.blockPosition(), crew, counts);
            BlockPos spot = lamp == null ? null : byLamp(level, lamp, crew);
            if (spot == null) {
                if (lamp != null) at.next = level.getGameTime() + LOOKS_AGAIN;
                return;
            }
            at.lamp = lamp;
            stand(level, b, at, spot, Vec3.atCenterOf(lamp));
        }
        if (lamp == null || !lamp.closerThan(p.blockPosition(), FINDS + 1)) return;
        at.found.add(p.getUUID());
        b.setDirty();
    }

    private static @Nullable BlockPos byLamp(ServerLevel level, BlockPos lamp, int crew) {
        return spot(level, lamp, LEAST, crew == MALKUTH ? MOST_MALKUTH : MOST, Crew.bodies(crew).length, UP_OR_DOWN);
    }

    /** The nearest light of the kind a crew is by. */
    static @Nullable BlockPos lamp(ServerLevel level, BlockPos by, int crew, Predicate<BlockPos> counts) {
        BlockPos best = null;
        for (BlockPos q : BlockPos.betweenClosed(by.offset(-FINDS, -FINDS, -FINDS), by.offset(FINDS, FINDS, FINDS))) {
            if (best != null && q.distSqr(by) >= best.distSqr(by) || !q.closerThan(by, FINDS + 0.01)) continue;
            BlockState s = level.getBlockState(q);
            // Malkuth has no lamps of that kind. Its keepers have a fire, on brick of their own.
            boolean is = crew == MALKUTH ? s.is(AbyssBlocks.FIRE_BOWL.get()) && level.getBlockState(q.below()).is(AbyssBlocks.FIRE_TEMPLE_BRICK.get()) : s.is(AbyssBlocks.VIGIL_LAMP.get());
            if (is && counts.test(q)) best = q.immutable();
        }
        return best;
    }

    /** Whether the map has a camp here. The same lamps hang in fights, and the same fire burns at the foot of each root, where whoever climbs down has to find it. */
    private static boolean camps(ServerLevel level, BlockPos lamp, int crew) {
        AbyssMap map = AbyssLight.map(level);
        return map != null && camps(map, floor(Vec3.atCenterOf(lamp)), Slabs.virtual(Vec3.atCenterOf(lamp)), crew);
    }

    static boolean camps(AbyssMap map, int floor, Vec3 v, int crew) {
        if (crew == MALKUTH) {
            int[] hearth = map.kingdom.hearth(map.hearts.at((long) Math.floor(v.x / Hearts.CELL), (long) Math.floor(v.z / Hearts.CELL)));
            return hearth == null || Math.hypot(hearth[0] - v.x, hearth[2] - v.z) > HEARTH;
        }
        for (AbyssMap.Island i : map.islands(floor, v.x - CAMP, v.z - CAMP, v.x + CAMP, v.z + CAMP, v.y - CAMP, v.y + CAMP))
            if (i.kind() == AbyssMap.Kind.CAMP && Math.hypot(i.x() - v.x, i.z() - v.z) <= CAMP) return true;
        return false;
    }

    // ---- Somewhere to stand ----

    /** The nearest place to there, no nearer and no further than this, where so many can stand on one another. Looked for this far up and down, or, below 0, only on top of everything. */
    static @Nullable BlockPos spot(ServerLevel level, BlockPos by, int least, int most, int tall, int up) {
        List<BlockPos> all = new ArrayList<>();
        for (int x = -most; x <= most; x++) for (int z = -most; z <= most; z++) {
            double flat = Math.hypot(x, z);
            if (flat < least || flat > most) continue;
            if (up < 0) all.add(new BlockPos(by.getX() + x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, by.getX() + x, by.getZ() + z), by.getZ() + z));
            else for (int y = -up; y <= up; y++) all.add(by.offset(x, y, z));
        }
        all.sort((a, b) -> Double.compare(away(a, by, up), away(b, by, up)));
        for (BlockPos q : all) if (stands(level, q, tall)) return q;
        return null;
    }

    private static double away(BlockPos q, BlockPos by, int up) {
        return Math.hypot(q.getX() - by.getX(), q.getZ() - by.getZ()) + (up < 0 ? 0 : Math.abs(q.getY() - by.getY()));
    }

    /** Whether so many can stand on one another here, on firm dry ground, with room round them all the way up. */
    static boolean stands(ServerLevel level, BlockPos q, int tall) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -GROUND; x <= GROUND; x++) for (int z = -GROUND; z <= GROUND; z++) {
            p.setWithOffset(q, x, -1, z);
            if (!level.getBlockState(p).isFaceSturdy(level, p, Direction.UP)) return false;
        }
        int high = (int) Math.ceil(tall * EACH_TALL);
        for (int y = 0; y < high; y++) for (int x = -ROOM; x <= ROOM; x++) for (int z = -ROOM; z <= ROOM; z++) if (!open(level, p.setWithOffset(q, x, y, z))) return false;
        return true;
    }

    static boolean open(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty();
    }
}
