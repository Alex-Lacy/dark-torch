package darktorch.garden.goat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.compat.Claims;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What grows where Chesed's cloud rains (goat spec, R159): a little grass, a fern or a carpet of moss, on earth that nobody placed, and never much of it. */
final class Rains {
    private Rains() {}

    /** As many of them as may stand in one fold. */
    static final int MOST = 24;
    /** Ticks its owner has to have been in the fold for each: at least this, and up to as much again. Then how soon it looks again if there's nowhere just now. */
    static final int BETWEEN = 1200;
    private static final int AGAIN = 200, EVERY = 20;
    /** Ticks of rain before anything comes up, and that it can all take. */
    private static final int RAINS = 60, LONGEST = 600;

    /** Ticks each owner has yet to be in their fold. */
    private static final Map<UUID, Integer> LEFT = new HashMap<>();

    static void clear() {
        LEFT.clear();
    }

    // ---- What's remembered ----

    /** Every plant that has come up this way and was still there when somebody last looked. */
    static final class Grown extends SavedData {
        private final List<GlobalPos> all = new ArrayList<>();

        static final Codec<Grown> CODEC = RecordCodecBuilder.create(i -> i.group(GlobalPos.CODEC.listOf().fieldOf("plants").forGetter(g -> List.copyOf(g.all))).apply(i, all -> {
            Grown g = new Grown();
            g.all.addAll(all);
            return g;
        }));
        static final SavedDataType<Grown> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_goat_rains"), Grown::new, CODEC);

        static Grown of(MinecraftServer server) {
            return server.getDataStorage().computeIfAbsent(TYPE);
        }

        void add(ServerLevel level, BlockPos at) {
            all.add(GlobalPos.of(level.dimension(), at.immutable()));
            setDirty();
        }

        /** How many still stand in the fold round this post, whoever's goat brought them. */
        int standing(ServerLevel level, BlockPos post) {
            if (all.removeIf(p -> p.dimension() == level.dimension() && level.isLoaded(p.pos()) && !plant(level.getBlockState(p.pos())))) setDirty();
            return (int) all.stream().filter(p -> p.dimension() == level.dimension() && Perches.within(p.pos(), post, Follow.FOLD)).count();
        }
    }

    /** Somebody has placed this. If it's earth nothing will ever come up on it by itself. */
    static void placed(ServerLevel level, BlockPos at) {
        if (!soil(level.getBlockState(at)) ) return;
        LevelChunk chunk = level.getChunkAt(at);
        List<Integer> all = new ArrayList<>(chunk.getData(GoatGames.PLACED));
        if (all.contains(pack(at))) return;
        all.add(pack(at));
        chunk.setData(GoatGames.PLACED, List.copyOf(all));
    }

    static void broken(ServerLevel level, BlockPos at) {
        LevelChunk chunk = level.getChunkAt(at);
        if (!chunk.hasData(GoatGames.PLACED) || !chunk.getData(GoatGames.PLACED).contains(pack(at))) return;
        chunk.setData(GoatGames.PLACED, chunk.getData(GoatGames.PLACED).stream().filter(p -> p != pack(at)).toList());
    }

    private static boolean wasPlaced(ServerLevel level, BlockPos at) {
        LevelChunk chunk = level.getChunkAt(at);
        return chunk.hasData(GoatGames.PLACED) && chunk.getData(GoatGames.PLACED).contains(pack(at));
    }

    private static int pack(BlockPos p) {
        return p.getX() & 15 | (p.getZ() & 15) << 4 | (p.getY() + 2048) << 8;
    }

    // ---- When ----

    /** Every second. Time only passes for somebody who's in the fold. */
    static void pass(MinecraftServer server) {
        Fold fold = Fold.of(server);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            List<Kid> wet = new ArrayList<>();
            for (GoatRecord g : fold.of(p.getUUID())) if (GoatHabits.home(fold, g) instanceof Kid kid && clouded(g) && GoatHabits.visits(kid) == p) wet.add(kid);
            if (wet.isEmpty()) continue;
            int left = LEFT.computeIfAbsent(p.getUUID(), k -> between(p)) - EVERY;
            if (left <= 0) {
                Collections.rotate(wet, p.getRandom().nextInt(wet.size()));
                // Its time starts again once it's raining, whatever comes of that.
                left = wet.stream().anyMatch(kid -> GoatHabits.bored(kid) && now(kid)) ? between(p) : AGAIN;
            }
            LEFT.put(p.getUUID(), left);
        }
    }

    private static int between(ServerPlayer p) {
        return BETWEEN + p.getRandom().nextInt(BETWEEN);
    }

    private static boolean clouded(GoatRecord g) {
        return g.worn.get(Mark.CHESED.place) == Mark.CHESED;
    }

    // ---- What ----

    /** It goes to stand beside the nearest earth there is, and rains on it. False if there's none, or enough has grown here. */
    static boolean now(Kid kid) {
        GoatRecord g = kid.goat();
        if (g == null || !clouded(g) || !GoatHabits.free(kid) || GoatHabits.visits(kid) == null || full(kid, g)) return false;
        ServerLevel level = (ServerLevel) kid.level();
        BlockPos to = GoatHabits.seek(kid, Follow.FOLD, p -> bare(level, g, p, kid) != null, p -> p.distSqr(kid.standing()));
        if (to == null) return false;
        GoatHabits.Routine r = GoatHabits.Routine.takes("rains", List.of(kid), LONGEST);
        r.goes(kid, to).then(() -> {
            BlockPos on = bare(level, g, to, kid);
            if (on == null) {
                r.ends();
                return;
            }
            Vec3 way = Vec3.atCenterOf(on).subtract(kid.position());
            kid.setYRot(Direction.getApproximateNearest(way.x, 0, way.z).toYRot());
            falls(r, level, Vec3.atBottomCenterOf(on.above()), RAINS);
            r.in(RAINS, () -> grows(kid, on));
        }).rests(RAINS + 20);
        return true;
    }

    /** On to what's there, from as high as its cloud. */
    static void falls(GoatHabits.Routine r, ServerLevel level, Vec3 at, int ticks) {
        for (int t = 4; t <= ticks; t += 4) r.in(t, () -> {
            level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y + 1.4, at.z, 1, 0.28, 0.05, 0.28, 0);
            level.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 0.5, at.z, 1, 0.25, 0.05, 0.25, 0);
        });
    }

    private static boolean full(Kid kid, GoatRecord g) {
        return g.post == null || Grown.of(((ServerLevel) kid.level()).getServer()).standing((ServerLevel) kid.level(), g.post.pos()) >= MOST;
    }

    private static void grows(Kid kid, BlockPos on) {
        ServerLevel level = (ServerLevel) kid.level();
        GoatRecord g = kid.goat();
        // All of that may have changed while it rained.
        if (g == null || !clouded(g) || GoatHabits.visits(kid) == null || full(kid, g) || !may(level, g, on, kid)) return;
        BlockPos at = on.above();
        BlockState what = (kid.getRandom().nextInt(3) == 0 ? Blocks.FERN : Blocks.SHORT_GRASS).defaultBlockState();
        // Nobody can stand on a carpet for a game, so it never lies where they might want to.
        if (kid.getRandom().nextInt(4) == 0 && !Perches.raised(level, on) && !g.route.contains(on)) what = Blocks.MOSS_CARPET.defaultBlockState();
        if (!what.canSurvive(level, at)) return;
        level.setBlockAndUpdate(at, what);
        Grown.of(level.getServer()).add(level, at);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.getX() + 0.5, at.getY() + 0.4, at.getZ() + 0.5, 5, 0.25, 0.2, 0.25, 0);
        level.playSound(null, at, what.getSoundType().getPlaceSound(), SoundSource.NEUTRAL, 0.4f, 1.3f);
    }

    /** Earth with nothing on it, right beside somebody standing here, or null. */
    private static @Nullable BlockPos bare(ServerLevel level, GoatRecord g, BlockPos p, Kid kid) {
        for (int y : new int[] {0, -1, 1}) for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos on = p.relative(d).above(y);
            if (may(level, g, on, kid)) return on;
        }
        return null;
    }

    private static boolean may(ServerLevel level, GoatRecord g, BlockPos on, Kid kid) {
        BlockPos at = on.above();
        return level.isLoaded(at) && soil(level.getBlockState(on)) && level.getBlockState(at).isAir() && g.post != null && Perches.within(at, g.post.pos(), Follow.FOLD) && Perches.within(on, g.post.pos(), Follow.FOLD)
                && !wasPlaced(level, on) && Claims.mayTake(level, at, g.owner) && Blocks.SHORT_GRASS.defaultBlockState().canSurvive(level, at)
                && level.getEntitiesOfClass(LivingEntity.class, new AABB(at), e -> e != kid).isEmpty();
    }

    private static boolean soil(BlockState s) {
        return s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT) || s.is(Blocks.MOSS_BLOCK) || s.is(Blocks.MUD);
    }

    static boolean plant(BlockState s) {
        return s.is(Blocks.SHORT_GRASS) || s.is(Blocks.FERN) || s.is(Blocks.MOSS_CARPET);
    }
}
