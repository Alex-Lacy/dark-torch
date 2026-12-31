package darktorch.garden.yard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Whoever flies furthest off a slide scratches a line where she came down, and it's there till somebody passes it. One to a slide: build a better one, and it moves. */
final class Marks {
    private Marks() {}

    /** Blocks: the least that's flying, how much further beats it, how wide of straight on still counts, and how far past her toes the line is. */
    private static final double LEAST = 0.25, BEATS = 0.05, WIDE = 0.4, TOES = 0.3;
    /** Within how far of the top of one she's at it, and how far out from the foot has to be clear. */
    private static final double NEAR = 8, OUT = 4;

    /** slide: the block at the top of it, which with the way it goes says which it is. */
    record Best(GlobalPos slide, Direction down, Vec3 at, double far, int tone, UUID by) {
        static final Codec<Best> CODEC = RecordCodecBuilder.create(i -> i.group(GlobalPos.CODEC.fieldOf("slide").forGetter(Best::slide), Direction.CODEC.fieldOf("down").forGetter(Best::down), Vec3.CODEC.fieldOf("at").forGetter(Best::at),
                Codec.DOUBLE.fieldOf("far").forGetter(Best::far), Codec.INT.fieldOf("tone").forGetter(Best::tone), UUIDUtil.STRING_CODEC.fieldOf("by").forGetter(Best::by)).apply(i, Best::new));
    }

    private static final Map<Best, Mark> BODIES = new HashMap<>();
    /** What each is on her way down. */
    private static final Map<YardChild, Playthings.Slide> DOWN = new WeakHashMap<>();
    /** Whoever's off the length of the yard: that's a thing of its own, and nobody could beat it. And how long anybody has been still between the slide and the ground. */
    private static final java.util.Set<YardChild> SOARS = java.util.Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<YardChild, Integer> STILL = new WeakHashMap<>();
    private static final int LANDED = 4;

    static void clear() {
        BODIES.clear();
        DOWN.clear();
        SOARS.clear();
        STILL.clear();
    }

    /** The next of hers doesn't count. */
    static void soars(YardChild c) {
        SOARS.add(c);
    }

    private static GlobalPos key(ServerLevel level, Playthings.Slide s) {
        return Jobs.at(level, BlockPos.containing(s.head().add(0, -0.1, 0)));
    }

    static @Nullable Best best(ServerLevel level, Playthings.Slide s) {
        for (Best b : Jobs.of(level).marks) if (b.slide.equals(key(level, s)) && b.down == s.down()) return b;
        return null;
    }

    /** Whoever's going down one is watched till she's on the ground again. */
    static void flies(ServerLevel level, List<YardChild> all) {
        if (level.getGameTime() % 10 == 0) for (YardChild c : all) if (c.playing() == YardChild.Play.SLIDE) clears(level, c, all);
        for (YardChild c : all) {
            if (c.playing() == null) SOARS.remove(c);
            Playthings.Slide s = DOWN.get(c);
            if (s == null) {
                if (c.act() != Acts.SLIDE || !c.airborne() || !c.freed() || Tricks.passing(c)) continue;
                Playthings.round(level, Moves.home(c)).slides().stream().filter(x -> x.head().distanceTo(c.position()) < 1).findFirst().ifPresent(x -> DOWN.put(c, x));
            } else if (!c.airborne()) {
                // Off the end of it and gliding on is two flights, and she's still for a moment between them, up in the air.
                if (c.getY() > s.foot().y + 0.4 && c.playing() != null && STILL.merge(c, 1, Integer::sum) < LANDED) continue;
                STILL.remove(c);
                DOWN.remove(c);
                if (SOARS.remove(c)) continue;
                Vec3 way = new Vec3(s.down().getStepX(), 0, s.down().getStepZ()), off = c.position().subtract(s.foot());
                double far = off.dot(way);
                Best was = best(level, s);
                if (far < LEAST || off.subtract(way.scale(far)).horizontalDistance() > WIDE || c.playing() == null || FieldDay.in(c) || was != null && far <= was.far + BEATS) continue;
                Vec3 at = c.position().add(way.scale(TOES));
                c.next(List.of(Steps.doing(Acts.DRAW, 30, at.add(way)), Steps.then(() -> puts(level, c, s, at, far)), Steps.doing(Acts.CHEER, 20, at.add(way))));
            }
        }
    }

    /** Nobody stands about where somebody's going to come down: whoever has slid already and is still at the foot of it hops aside and watches. */
    private static void clears(ServerLevel level, YardChild slides, List<YardChild> all) {
        for (Playthings.Slide s : Playthings.round(level, Moves.home(slides)).slides()) {
            if (slides.position().distanceTo(s.head()) > NEAR) continue;
            for (YardChild c : all) {
                if (c == slides || !c.free() || c.playing() != null || !lands(s, c.position())) continue;
                Vec3 to = Hops.nearest(level, c.position(), 3, v -> !lands(s, v) && !Moves.taken(level, v, c) && Moves.inYard(c, v));
                if (to != null) c.starts(List.of(Steps.goTo(to), Steps.doing(Acts.LOOK, YardChild.LOOKS, s.foot())), null);
            }
        }
    }

    /** Whether it's somewhere she might come down. */
    private static boolean lands(Playthings.Slide s, Vec3 at) {
        Vec3 way = new Vec3(s.down().getStepX(), 0, s.down().getStepZ()), off = at.subtract(s.foot()).multiply(1, 0, 1);
        double far = off.dot(way);
        return Math.abs(at.y - s.foot().y) < 2 && far > -0.6 && far < OUT && off.subtract(way.scale(far)).length() < 0.9;
    }

    private static void puts(ServerLevel level, YardChild c, Playthings.Slide s, Vec3 at, double far) {
        Jobs jobs = Jobs.of(level);
        Best was = best(level, s);
        if (was != null) {
            if (far <= was.far + BEATS) return;
            gone(jobs, was);
        }
        Best b = new Best(key(level, s), s.down(), at, far, c.leaning() + 3, Tricks.id(c));
        jobs.marks.add(b);
        jobs.setDirty();
        BODIES.put(b, Mark.put(level, at, s.down().toYRot(), b.tone));
        c.did("mark");
    }

    private static void gone(Jobs jobs, Best b) {
        jobs.marks.remove(b);
        jobs.setDirty();
        Mark m = BODIES.remove(b);
        if (m != null) m.discard();
    }

    static void tick(ServerLevel level) {
        if (level.getGameTime() % 20 != 0) return;
        Jobs jobs = Jobs.of(level);
        for (Best b : List.copyOf(jobs.marks)) {
            BlockPos under = BlockPos.containing(b.at.add(0, -0.1, 0));
            if (b.slide.dimension() != level.dimension() || !level.isPositionEntityTicking(under) || !level.isLoaded(b.slide.pos())) continue;
            // The slide's gone, or the ground is, or something's been built there.
            if (!Moves.blocked(level, b.slide.pos()) || !Moves.blocked(level, under) || Moves.blocked(level, under.above())) {
                gone(jobs, b);
                continue;
            }
            Mark m = BODIES.get(b);
            if (m == null || m.isRemoved()) BODIES.put(b, Mark.put(level, b.at, b.down.toYRot(), b.tone));
        }
    }
}
