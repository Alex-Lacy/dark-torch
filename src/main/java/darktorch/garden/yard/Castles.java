package darktorch.garden.yard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Sand castles, on any sand in the yard that's open to the sky: a heap, a tower, and then a castle with the flag of whoever finished it. Once
 * you've seen it, somebody jumps on it, and they start again.
 */
final class Castles {
    private Castles() {}

    static final int DONE = 3, MOST = 3;
    /** Ticks: a visit, into it that it grows, of rain that take it down a size, and after you've seen it that it's anybody's to jump on. */
    private static final int PATS = 72, GROWS = 60, RAINS = 400, ANYBODY = 2400;
    private static final double SEEN = 16;

    /** One that's standing. */
    static final class Heap {
        static final Codec<Heap> CODEC = RecordCodecBuilder.create(i -> i.group(GlobalPos.CODEC.fieldOf("on").forGetter(h -> h.on), Codec.INT.fieldOf("size").forGetter(h -> h.size), Codec.INT.fieldOf("tone").forGetter(h -> h.tone),
                UUIDUtil.STRING_CODEC.fieldOf("by").forGetter(h -> h.by), Codec.LONG.optionalFieldOf("seen", -1L).forGetter(h -> h.seen)).apply(i, Heap::new));

        /** The sand it's on. */
        final GlobalPos on;
        int size, tone, wet;
        UUID by;
        /** When you saw it finished, by the game's time, or -1. */
        long seen;
        boolean rained;

        Heap(GlobalPos on, int size, int tone, UUID by, long seen) {
            this.on = on;
            this.size = size;
            this.tone = tone;
            this.by = by;
            this.seen = seen;
        }

        Vec3 at() {
            return Vec3.atBottomCenterOf(on.pos().above());
        }
    }

    private static final Map<Heap, Castle> BODIES = new HashMap<>();

    static void clear() {
        BODIES.clear();
    }

    static void register() {
        Jobs.add("castle", 3, Castles::choose);
    }

    static List<Heap> round(YardChild c, ServerLevel level) {
        return Jobs.of(level).castles.stream().filter(h -> h.on.dimension() == level.dimension() && Moves.inYard(c, h.at())).toList();
    }

    // ---- What she does ----

    static @Nullable List<Step> choose(YardChild c, ServerLevel level) {
        List<Heap> all = round(c, level);
        long now = level.getGameTime();
        boolean first = c.temperament() == Temperament.BOLD || c.temperament() == Temperament.SILLY || c.leaning() <= -2;
        for (Heap h : all) if (h.size == DONE && h.seen >= 0 && (first || now - h.seen > ANYBODY)) return jumps(c, level, h);
        // Nobody pats in the rain.
        Heap h = all.stream().filter(x -> x.size < DONE && !level.isRainingAt(x.on.pos().above())).min(Comparator.comparingDouble(x -> x.at().distanceToSqr(c.position()))).orElse(null);
        BlockPos on = h != null ? h.on.pos() : all.size() < MOST ? place(c, level, all) : null;
        return on == null ? null : pats(c, level, on);
    }

    /** Sand that nothing else is going on at. */
    private static @Nullable BlockPos place(YardChild c, ServerLevel level, List<Heap> all) {
        Things t = Plays.things(c, level);
        List<BlockPos> could = new ArrayList<>();
        for (BlockPos p : Jobs.round(level, Moves.home(c)).sand()) {
            Vec3 at = Vec3.atBottomCenterOf(p.above());
            if (!Jobs.open(level, p.above()) || level.isRainingAt(p.above()) || !Hops.stands(level, at) || at.distanceTo(Moves.home(c)) < 1.5 || all.stream().anyMatch(h -> h.at().distanceTo(at) < 1.9)) continue;
            if (level.getEntitiesOfClass(Scratch.class, new net.minecraft.world.phys.AABB(p.above())).isEmpty() && level.getEntitiesOfClass(Mark.class, new net.minecraft.world.phys.AABB(p.above()).inflate(0.5)).isEmpty()) could.add(p);
        }
        // Not where they draw or race, if there's anywhere else.
        List<BlockPos> clear = could.stream().filter(p -> t.sands().stream().noneMatch(s -> s.middle().distanceTo(Vec3.atBottomCenterOf(p.above())) < 1.2)).toList();
        if (!clear.isEmpty()) could = clear;
        return could.isEmpty() ? null : could.get(c.getRandom().nextInt(could.size()));
    }

    static List<Step> pats(YardChild c, ServerLevel level, BlockPos on) {
        Vec3 at = Vec3.atBottomCenterOf(on.above());
        return List.of(Moves.beside(x -> at, 0.7, 1.4), Jobs.fancies(), Floors.partway(Poses.PAT_SAND, PATS, GROWS, at, () -> grows(c, level, on)), Steps.doing(Acts.GLAD, YardChild.GLADDENS, at));
    }

    private static void grows(YardChild c, ServerLevel level, BlockPos on) {
        Jobs jobs = Jobs.of(level);
        GlobalPos p = Jobs.at(level, on);
        Heap h = jobs.castles.stream().filter(x -> x.on.equals(p)).findFirst().orElse(null);
        if (h == null) {
            if (round(c, level).size() >= MOST || !Things.sand(level.getBlockState(on)) || !level.getBlockState(on.above()).isAir()) return;
            jobs.castles.add(h = new Heap(p, 1, c.leaning() + 3, Tricks.id(c), -1));
        } else if (h.size < DONE) {
            h.size++;
            // Whoever finishes it, it's her flag.
            h.tone = c.leaning() + 3;
            h.by = Tricks.id(c);
        }
        jobs.setDirty();
        shows(level, h);
        sand(level, h, 8);
        level.playSound(null, h.at().x, h.at().y, h.at().z, SoundEvents.SAND_PLACE, net.minecraft.sounds.SoundSource.NEUTRAL, 0.4f, 0.9f);
    }

    /** Flat out, on top of it. A heavy one comes at it off the slide, if there is one. */
    static List<Step> jumps(YardChild c, ServerLevel level, Heap h) {
        List<Step> steps = new ArrayList<>();
        Playthings.Slide s = c.leaning() <= -2 ? Plays.nearest(c, Plays.things(c, level).first().slides(), Playthings.Slide::base) : null;
        if (s != null) steps.addAll(Plays.slides(c, level, s, 0, null));
        steps.add(Moves.beside(x -> h.at(), 1.1, 2.6));
        steps.add(Steps.doing(Acts.AIM, 16, h.at()));
        steps.add(Moves.flies(x -> {
            Vec3[] way = Moves.arc(x.position(), h.at(), 1, 12);
            return Moves.clear(level, way) ? way : null;
        }, Poses.FLOP));
        steps.add(Plays.now(() -> {
            Castle body = BODIES.get(h);
            if (body != null) flattens(level, body, c);
        }));
        steps.add(Steps.doing(Poses.FLOPPED, Poses.LIES, null));
        steps.add(Steps.doing(Acts.LAUGH, 24, null));
        return steps;
    }

    // ---- What becomes of it ----

    private static void sand(ServerLevel level, Heap h, int many) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(h.on.pos())), h.at().x, h.at().y + 0.25, h.at().z, many, 0.3, 0.15, 0.3, 0.1);
    }

    /** By whoever jumped on it, or null for you. */
    static void flattens(ServerLevel level, Castle body, @Nullable YardChild by) {
        Heap h = BODIES.entrySet().stream().filter(e -> e.getValue() == body).map(Map.Entry::getKey).findFirst().orElse(null);
        if (h == null || body.flat()) return;
        sand(level, h, 40);
        level.playSound(null, body.getX(), body.getY(), body.getZ(), SoundEvents.SAND_BREAK, net.minecraft.sounds.SoundSource.NEUTRAL, 0.7f, 0.8f);
        gone(level, h, body);
        // Whose flag it was thinks it's as good as anybody does.
        for (YardChild c : level.getEntitiesOfClass(YardChild.class, body.getBoundingBox().inflate(12, 5, 12), c -> c != by && c.awake() && (c.free() || Jobs.on(c)))) {
            boolean hers = Tricks.id(c).equals(h.by);
            if (hers || c.free() && c.distanceTo(body) < 5) c.startsSoon(List.of(Steps.doing(hers && c.getRandom().nextBoolean() ? Acts.CLAP : Acts.LAUGH, 24, body.position())));
        }
    }

    private static void gone(ServerLevel level, Heap h, @Nullable Castle body) {
        Jobs jobs = Jobs.of(level);
        jobs.castles.remove(h);
        jobs.setDirty();
        BODIES.remove(h);
        if (body != null) body.goes();
    }

    static @Nullable Castle shows(ServerLevel level, Heap h) {
        Castle c = BODIES.get(h);
        if (c == null || c.isRemoved()) BODIES.put(h, c = Castle.put(level, h.at(), h.size, h.tone, level.getBlockState(h.on.pos()).is(Blocks.RED_SAND)));
        else if (c.size() != h.size || c.tone() != h.tone) c.is(h.size, h.tone);
        return c;
    }

    static void tick(ServerLevel level) {
        if (level.getGameTime() % 10 != 0) return;
        Jobs jobs = Jobs.of(level);
        for (Heap h : List.copyOf(jobs.castles)) {
            BlockPos p = h.on.pos();
            if (h.on.dimension() != level.dimension() || !level.isPositionEntityTicking(p)) continue;
            // Dug away, or built on.
            if (!Things.sand(level.getBlockState(p)) || !level.getBlockState(p.above()).isAir()) {
                gone(level, h, BODIES.get(h));
                continue;
            }
            shows(level, h);
            if (h.size == DONE && h.seen < 0 && level.players().stream().anyMatch(x -> !x.isSpectator() && x.position().distanceTo(h.at()) <= SEEN && Arrival.sees(x, h.at()))) {
                h.seen = level.getGameTime();
                jobs.setDirty();
            }
            // While they're only stone it stands as it was.
            if (!up(level, h)) continue;
            if (!level.isRainingAt(p.above())) {
                h.wet = 0;
                if (!level.isRaining()) h.rained = false;
                continue;
            }
            rains(level, h, 10);
        }
    }

    /** Whether the children of whoever built it are about: not when their owner's away. */
    static boolean up(ServerLevel level, Heap h) {
        Lives lives = Lives.of(level.getServer());
        Life by = lives.get(h.by);
        // With nobody to ask after, it's anybody's.
        return by == null || lives.ofOwner(by.owner).stream().map(lives::body).anyMatch(c -> c != null && c.level() == level && c.awake());
    }

    /** One size for each time it rains. */
    static void rains(ServerLevel level, Heap h, int ticks) {
        if (h.rained || (h.wet += ticks) < RAINS) return;
        h.rained = true;
        Jobs.of(level).setDirty();
        sand(level, h, 6);
        h.seen = -1;
        if (--h.size <= 0) gone(level, h, BODIES.get(h));
        else shows(level, h);
    }
}
