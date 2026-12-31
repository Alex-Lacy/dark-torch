package darktorch.garden.yard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.compat.Claims;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.Nullable;

/**
 * What the children do for the yard: they water it ({@link Watering}), play its note blocks ({@link Tunes}), jump on the plates they're let
 * ({@link Plates}), ring it home and tidy it at dusk ({@link Evening}), pat up castles ({@link Castles}) and mark who flew furthest
 * ({@link Marks}). Each is play she chose: she forgets, she stops for a friend, and nothing waits on her. This keeps what's left behind of it.
 */
final class Jobs extends SavedData {
    // ---- What's kept ----

    /** A plate they're let use. state: 0 till somebody has tried it, 1 if nothing came of it, 2 if something did, which is what. */
    record Plate(GlobalPos at, int state, Optional<BlockPos> what) {
        static final Codec<Plate> CODEC = RecordCodecBuilder.create(i -> i.group(GlobalPos.CODEC.fieldOf("at").forGetter(Plate::at), Codec.INT.fieldOf("state").forGetter(Plate::state),
                BlockPos.CODEC.optionalFieldOf("what").forGetter(Plate::what)).apply(i, Plate::new));
    }

    private record Watered(GlobalPos at, int times) {
        static final Codec<Watered> CODEC = RecordCodecBuilder.create(i -> i.group(GlobalPos.CODEC.fieldOf("at").forGetter(Watered::at), Codec.INT.fieldOf("times").forGetter(Watered::times)).apply(i, Watered::new));
    }

    final Map<UUID, Integer> poured = new HashMap<>();
    final Map<GlobalPos, Integer> watered = new HashMap<>();
    final List<GlobalPos> grown = new ArrayList<>(), drawn = new ArrayList<>();
    final List<Plate> plates = new ArrayList<>();
    final List<Castles.Heap> castles = new ArrayList<>();
    final List<Marks.Best> marks = new ArrayList<>();

    static final Codec<Jobs> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT).optionalFieldOf("poured", Map.of()).forGetter(j -> j.poured),
            Watered.CODEC.listOf().optionalFieldOf("watered", List.of()).forGetter(j -> j.watered.entrySet().stream().map(e -> new Watered(e.getKey(), e.getValue())).toList()),
            GlobalPos.CODEC.listOf().optionalFieldOf("grown", List.of()).forGetter(j -> j.grown),
            GlobalPos.CODEC.listOf().optionalFieldOf("drawn", List.of()).forGetter(j -> j.drawn),
            Plate.CODEC.listOf().optionalFieldOf("plates", List.of()).forGetter(j -> j.plates),
            Castles.Heap.CODEC.listOf().optionalFieldOf("castles", List.of()).forGetter(j -> j.castles),
            Marks.Best.CODEC.listOf().optionalFieldOf("marks", List.of()).forGetter(j -> j.marks)).apply(i, (poured, watered, grown, drawn, plates, castles, marks) -> {
                Jobs j = new Jobs();
                j.poured.putAll(poured);
                watered.forEach(w -> j.watered.put(w.at, w.times));
                j.grown.addAll(grown);
                j.drawn.addAll(drawn);
                j.plates.addAll(plates);
                j.castles.addAll(castles);
                j.marks.addAll(marks);
                return j;
            }));
    private static final SavedDataType<Jobs> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_yard_jobs"), Jobs::new, CODEC);

    static Jobs of(ServerLevel level) {
        return level.getServer().getDataStorage().computeIfAbsent(TYPE);
    }

    static GlobalPos at(Level level, BlockPos p) {
        return GlobalPos.of(level.dimension(), p.immutable());
    }

    /** They've drawn there, and like it bare. The last few are remembered. */
    static void drew(ServerLevel level, Vec3 at) {
        Jobs j = of(level);
        GlobalPos p = at(level, BlockPos.containing(at.add(0, -0.1, 0)));
        if (j.drawn.contains(p)) return;
        j.drawn.add(p);
        if (j.drawn.size() > 64) j.drawn.removeFirst();
        j.setDirty();
    }

    // ---- What's there to do ----

    /** Beside what {@link Things} finds, all of it within reach of her home. */
    record Round(List<BlockPos> cauldrons, List<BlockPos> pots, List<BlockPos> flowers, List<BlockPos> dirt, List<BlockPos> grass, List<BlockPos> notes, List<BlockPos> plates, List<BlockPos> sand) {}

    private record Key(net.minecraft.resources.ResourceKey<Level> level, BlockPos home) {}

    private record Seen(long when, Round what) {}

    private static final Map<Key, Seen> SEEN = new HashMap<>();
    private static final int OLD = 40, BELOW = 4, ABOVE = 5;

    static Round round(ServerLevel level, Vec3 home) {
        long now = level.getGameTime();
        SEEN.values().removeIf(s -> now - s.when > OLD || now < s.when);
        return SEEN.computeIfAbsent(new Key(level.dimension(), BlockPos.containing(home)), k -> new Seen(now, look(level, home))).what;
    }

    /** Something in it has changed, by one of them. */
    static void changed() {
        SEEN.clear();
    }

    static boolean flower(BlockState s) {
        return s.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS);
    }

    private static Round look(ServerLevel level, Vec3 home) {
        Round r = new Round(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int x0 = Mth.floor(home.x), y0 = Mth.floor(home.y), z0 = Mth.floor(home.z);
        for (int x = x0 - Hops.REACH; x <= x0 + Hops.REACH; x++) for (int z = z0 - Hops.REACH; z <= z0 + Hops.REACH; z++) {
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            for (int y = y0 - BELOW; y <= y0 + ABOVE; y++) {
                BlockState s = level.getBlockState(p.set(x, y, z));
                if (s.isAir()) continue;
                if (s.is(Blocks.WATER_CAULDRON)) r.cauldrons.add(p.immutable());
                else if (s.getBlock() instanceof FlowerPotBlock pot) {
                    if (pot.getPotted() != Blocks.AIR) r.pots.add(p.immutable());
                } else if (flower(s)) r.flowers.add(p.immutable());
                else if (s.is(Blocks.NOTE_BLOCK)) r.notes.add(p.immutable());
                else if (s.getBlock() instanceof BasePressurePlateBlock) r.plates.add(p.immutable());
                else if (level.getBlockState(p.above()).isAir()) {
                    if (s.is(Blocks.DIRT)) r.dirt.add(p.immutable());
                    else if (s.is(Blocks.GRASS_BLOCK)) r.grass.add(p.immutable());
                    else if (Things.sand(s)) r.sand.add(p.immutable());
                }
            }
        }
        // Only what's by a flower is a bed.
        Set<BlockPos> by = r.flowers.stream().collect(Collectors.toSet());
        java.util.function.Predicate<BlockPos> bare = g -> Direction.Plane.HORIZONTAL.stream().noneMatch(d -> by.contains(g.above().relative(d)) || by.contains(g.relative(d)) || by.contains(g.above(2).relative(d)));
        r.dirt.removeIf(bare);
        r.grass.removeIf(bare);
        return r;
    }

    // ---- Being at one ----

    /** Off for tests, which can't wait on her fancy. */
    static boolean forgets = true;
    private static final Map<YardChild, Long> ON = new WeakHashMap<>();
    /** Hops between one step of a job and the next aren't the job's own. */
    private static final int BETWEEN = 120;

    /** Whether it's only a job she's at, which she'll leave for anything she's asked to. */
    static boolean on(YardChild c) {
        Long last = ON.get(c);
        return last != null && c.playing() == YardChild.Play.GAME && c.level().getGameTime() - last <= BETWEEN && !Caps.sits(c) && HoopGame.of(c) == null && !Statues.in(c) && !FieldDay.in(c) && !Guest.with(c);
    }

    /** Whether she can be asked to something: not if she's in the middle of a game. */
    static boolean asked(YardChild c) {
        return c.playing() != YardChild.Play.GAME || on(c);
    }

    /** Somebody of the same yard is at one, and one at a time is the show. */
    private static boolean busy(YardChild c, ServerLevel level) {
        return level.getEntitiesOfClass(YardChild.class, new net.minecraft.world.phys.AABB(Moves.home(c), Moves.home(c)).inflate(24, 12, 24), o -> o != c && on(o)).stream().findAny().isPresent();
    }

    /** One step of a job. While she's at it she's known to be. */
    private static final class Part implements Step {
        private final Step does;

        Part(Step does) {
            this.does = does;
        }

        @Override
        public How tick(YardChild c, ServerLevel level) {
            ON.put(c, level.getGameTime());
            return does.tick(c, level);
        }

        @Override
        public boolean moving() {
            return does.moving();
        }

        @Override
        public boolean waits() {
            return does.waits();
        }
    }

    static List<Step> job(List<Step> steps) {
        return steps.stream().<Step>map(Part::new).toList();
    }

    static void add(String name, int weight, Activities.Activity what) {
        Plays.add(name, null, weight, (c, level) -> {
            if (Tricks.passing(c) || busy(c, level)) return null;
            List<Step> steps = what.choose(c, level);
            return steps == null ? null : job(steps);
        });
    }

    /** Partway through, now and then: it has gone out of her head, or there's a friend to wave to first. */
    static Step fancies() {
        return (c, level) -> {
            if (forgets) strays(c, level, c.getRandom().nextInt(12));
            return Step.How.DONE;
        };
    }

    /** n: 0 and she has forgotten what she was at, 1 or 2 and there's a friend to wave to. Any other, and she goes on. */
    static void strays(YardChild c, ServerLevel level, int n) {
        if (n == 0) c.starts(List.of(Steps.doing(Acts.LOOK, YardChild.LOOKS, null), Steps.doing(Acts.SIT, 40, null)), null);
        else if (n < 3) Plays.friends(c, level, 6).stream().findFirst().ifPresent(o -> {
            o.starts(List.of(Steps.doing(Acts.LOOK, 12, c.position()), Steps.doing(Acts.WAVE, 24, c.position())), null);
            c.next(List.of(Steps.doing(Acts.WAVE, 24, o.position())));
            c.met(o);
        });
    }

    static boolean mayTake(ServerLevel level, YardChild c, BlockPos p) {
        return c.owner() == null || Claims.mayTake(level, p, c.owner());
    }

    static <T> @Nullable T nearest(Vec3 to, List<T> of, Function<T, Vec3> where) {
        return of.stream().min(Comparator.comparingDouble(t -> where.apply(t).distanceToSqr(to))).orElse(null);
    }

    /** Open to the sky, whatever the light there is. */
    static boolean open(Level level, BlockPos p) {
        return level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ()) <= p.getY();
    }

    // ---- Beginning and going on ----

    static void register() {
        Watering.register();
        Tunes.register();
        Plates.register();
        Castles.register();
        NeoForge.EVENT_BUS.addListener(Watering::drops);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, Plates::tapped);
    }

    static void tick(ServerLevel level) {
        Castles.tick(level);
        Marks.tick(level);
        Evening.tick(level);
    }

    /** Before any of them stirs. */
    static void tick(ServerLevel level, List<YardChild> all) {
        Watering.tick(level, all);
        Marks.flies(level, all);
        Evening.tick(level, all);
    }

    static void clear() {
        SEEN.clear();
        ON.clear();
        Castles.clear();
        Marks.clear();
        Evening.clear();
    }
}
