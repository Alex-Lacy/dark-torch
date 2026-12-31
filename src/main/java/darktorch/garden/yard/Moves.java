package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What a child's games move her by, besides hops: ways through the air, up a ladder and into water, each tried for room as she goes. */
final class Moves {
    private Moves() {}

    static void put(YardChild c, Vec3 at) {
        c.put(at);
    }

    // ---- Ways through the air ----

    /** A throw from one place to another, rising so far over the straight line between them. */
    static Vec3[] arc(Vec3 from, Vec3 to, double rise, int ticks) {
        Vec3[] at = new Vec3[ticks + 1];
        for (int i = 0; i <= ticks; i++) {
            double t = i / (double) ticks;
            at[i] = from.lerp(to, t).add(0, 4 * rise * t * (1 - t), 0);
        }
        return at;
    }

    /** Down slowly, and most of the way down at the end. */
    static Vec3[] glide(Vec3 from, Vec3 to) {
        double far = to.subtract(from).horizontalDistance();
        int ticks = Math.max(10, (int) (8 + far * 4));
        Vec3[] at = new Vec3[ticks + 1];
        for (int i = 0; i <= ticks; i++) {
            double t = i / (double) ticks, up = 0.35 * Math.sin(Math.PI * Math.min(1, t * 1.6)) * (1 - t);
            at[i] = new Vec3(from.x + (to.x - from.x) * t, from.y + (to.y - from.y) * t * t + up, from.z + (to.z - from.z) * t);
        }
        return at;
    }

    /** Along these places in turn, at so many blocks a tick. */
    static Vec3[] along(double speed, List<Vec3> places) {
        List<Vec3> at = new ArrayList<>(List.of(places.getFirst()));
        for (int i = 1; i < places.size(); i++) {
            Vec3 p = places.get(i - 1), q = places.get(i);
            int n = Math.max(1, (int) Math.ceil(p.distanceTo(q) / speed));
            for (int k = 1; k <= n; k++) at.add(p.lerp(q, k / (double) n));
        }
        return at.toArray(Vec3[]::new);
    }

    /** The same way, a hair higher wherever it cuts a corner, or null if that isn't enough. */
    static Vec3 @Nullable [] lifted(Level level, Vec3[] at) {
        for (int tries = 0; tries < 30; tries++) {
            boolean clear = true;
            for (int i = 1; i < at.length; i++) {
                if (Hops.between(level, at[i - 1], at[i], null) == null) continue;
                clear = false;
                if (i > 1) at[i - 1] = at[i - 1].add(0, 0.02, 0);
                if (i < at.length - 1) at[i] = at[i].add(0, 0.02, 0);
            }
            if (clear) return at;
        }
        return null;
    }

    static boolean clear(Level level, Vec3[] way) {
        return Hops.along(level, way) == null;
    }

    /** She goes along it, showing one movement, over and over if it says how often. It can't be interrupted; if something's put in the way she's home at once. */
    static final class Flight implements Step {
        private final Function<YardChild, Vec3 @Nullable []> way;
        private final int act, every;
        private final @Nullable Vec3 facing;
        private Vec3 @Nullable [] at;
        private int t;

        Flight(Function<YardChild, Vec3 @Nullable []> way, int act, int every, @Nullable Vec3 facing) {
            this.way = way;
            this.act = act;
            this.every = every;
            this.facing = facing;
        }

        @Override
        public boolean moving() {
            return at != null;
        }

        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (at == null) {
                at = way.apply(c);
                if (at == null) return How.REFUSED;
                if (at.length < 2) return How.DONE;
                c.does(act);
            } else if (every > 0 && t % every == 0) c.does(act);
            Vec3 next = at[t + 1];
            if (Hops.between(level, c.position(), next, null) != null) {
                c.placeHome(level);
                return How.GOING;
            }
            c.faces(facing != null ? facing : c.position().add(next.subtract(c.position()).scale(20)), 45);
            put(c, next);
            if (++t < at.length - 1) return How.GOING;
            c.playSound(SoundEvents.STONE_STEP, 0.35f, 1.1f);
            return How.DONE;
        }
    }

    static Step flies(Function<YardChild, Vec3 @Nullable []> way, int act) {
        return new Flight(way, act, 0, null);
    }

    static Step flies(Vec3[] way, int act, int every) {
        return new Flight(c -> way, act, every, null);
    }

    /** One movement just where she is, wherever that is: in the water, or on top of a post. Not to be interrupted. */
    static Step stays(int act, int ticks, @Nullable Vec3 facing) {
        return new Step() {
            private int t;

            @Override
            public How tick(YardChild c, ServerLevel level) {
                if (t == 0) c.does(act);
                if (facing != null) c.faces(facing, 20);
                return ++t < ticks ? How.GOING : How.DONE;
            }

            @Override
            public boolean moving() {
                return true;
            }
        };
    }

    /** Over she goes, and lies there, unless a broken toy near her has been mended and has her up again. */
    static Step falls(@Nullable Vec3 facing) {
        Step lies = Steps.doing(Acts.TUMBLE, YardChild.TUMBLES, facing);
        return new Step() {
            private int t;

            @Override
            public How tick(YardChild c, ServerLevel level) {
                return ++t > 12 && Floors.raised(c, level) ? How.DONE : lies.tick(c, level);
            }

            @Override
            public boolean waits() {
                return true;
            }
        };
    }

    /** A movement until something is so, or for as long as she'll wait for it. She goes on either way. */
    static Step until(int act, java.util.function.BooleanSupplier so, int most) {
        return new Step() {
            private int t;

            @Override
            public How tick(YardChild c, ServerLevel level) {
                if (so.getAsBoolean() || t >= most) return How.DONE;
                if (t++ == 0) c.does(act);
                return How.GOING;
            }

            @Override
            public boolean waits() {
                return true;
            }
        };
    }

    /** Hops to beside something, as near as there's room, never where another child stands. Refused if there's no way. */
    static Step beside(Function<YardChild, @Nullable Vec3> what, double least, double most) {
        return (c, level) -> {
            Vec3 at = what.apply(c);
            Vec3 to = at == null ? null : near(level, c, at, least, most);
            return to != null && c.goes(level, to) ? Step.How.DONE : Step.How.REFUSED;
        };
    }

    /** Somewhere she can get to and stand, so near to something and no nearer. The nearest to her of those. */
    static @Nullable Vec3 near(ServerLevel level, YardChild c, Vec3 at, double least, double most) {
        Hops.Tops tops = new Hops.Tops(level, (int) Math.floor(at.y) - 2, (int) Math.floor(at.y) + 1);
        List<Vec3> all = new ArrayList<>();
        int r = (int) Math.ceil(most), x = (int) Math.floor(at.x), z = (int) Math.floor(at.z);
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) for (Vec3 v : tops.in(x + dx, z + dz)) {
            double far = v.subtract(at).horizontalDistance();
            if (far >= least && far <= most && !taken(level, v, c)) all.add(v);
        }
        all.sort(java.util.Comparator.comparingDouble(v -> v.distanceToSqr(c.position())));
        Vec3 home = home(c);
        for (Vec3 v : all.subList(0, Math.min(6, all.size()))) if (Hops.route(level, c.position(), v, home, List.of()) != null) return v;
        return null;
    }

    /** Whether there's a way there for her now. */
    static boolean reaches(ServerLevel level, YardChild c, Vec3 at) {
        return Hops.route(level, c.position(), at, home(c), List.of()) != null;
    }

    static boolean taken(ServerLevel level, Vec3 at, YardChild but) {
        return !level.getEntitiesOfClass(YardChild.class, new net.minecraft.world.phys.AABB(at, at).inflate(1), c -> c != but && c.position().distanceToSqr(at) < 0.6).isEmpty();
    }

    static Vec3 home(YardChild c) {
        return c.home() == null ? c.position() : c.home();
    }

    static boolean inYard(YardChild c, Vec3 at) {
        Vec3 home = home(c);
        return Math.abs(at.x - home.x) <= Hops.REACH && Math.abs(at.z - home.z) <= Hops.REACH;
    }

    /** The furthest place to come down on, straight on from somewhere, that she can fly to; or null if there's none at least so far. */
    static @Nullable Vec3 lands(ServerLevel level, YardChild c, Vec3 from, Vec3 way, Vec3 foot, double least, double most) {
        for (double d = most; d >= least; d -= 0.25) for (int down = 0; down <= 3; down++) {
            Vec3 at = foot.add(way.scale(d)).add(0, -down, 0);
            if (!inYard(c, at) || !Hops.stands(level, at) || taken(level, at, c)) continue;
            if (clear(level, glide(from, at))) return at;
        }
        return null;
    }

    static boolean blocked(Level level, BlockPos p) {
        return !level.getBlockState(p).getCollisionShape(level, p).isEmpty();
    }

    static Vec3[] part(Vec3[] of, int from, int to) {
        return Arrays.copyOfRange(of, from, to + 1);
    }
}
