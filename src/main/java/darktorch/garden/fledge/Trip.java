package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What an owner's trip has been so far, for the egg they carry. Kept in the {@link Loft}, so neither dying nor a restart loses it. */
final class Trip {
    /** How somebody gets about. The tie goes to the first. */
    enum Way { FOOT, CARRIED, AIR }

    /** One dimension, or one floor of the Abyss: where they came into it, how far from there they have been (or from home, in home's own), and what kind of place that was. */
    private static final class Reach {
        final Vec3 entry;
        double far = -1;
        Down down;

        Reach(Vec3 entry, Down down) {
            this.entry = entry;
            this.down = down;
        }

        static final Codec<Reach> CODEC = RecordCodecBuilder.create(i -> i.group(Vec3.CODEC.fieldOf("entry").forGetter(r -> r.entry), Codec.DOUBLE.fieldOf("far").forGetter(r -> r.far),
                Down.CODEC.fieldOf("down").forGetter(r -> r.down)).apply(i, (entry, far, down) -> {
                    Reach r = new Reach(entry, down);
                    r.far = far;
                    return r;
                }));
    }

    /** They have gone far enough from home that this trip is the one the egg will hatch as. Until then nothing counts. */
    boolean committed;
    int hits;
    boolean died;
    /** Sideways blocks, by {@link Way}. */
    final double[] gone = new double[Way.values().length];
    @Nullable Tail boss, peaceful;
    long peepAt = EggLook.NEVER;
    /** Which of Da'at's two Trees they have stood under, by {@link AbyssDeeds}. */
    int trees;
    /** Not saved: how many children each Weeping Mother had home when they first came near her on this trip. */
    final Map<java.util.UUID, Integer> homes = new HashMap<>();
    /** By {@link Down#depth}. */
    private final TreeMap<Integer, Reach> reaches = new TreeMap<>();
    /** When each kind of lasting harm last hurt them, by game time. */
    private final Map<String, Long> lasting = new HashMap<>();

    /** The colour the shell shows and the one under it, and how far it has climbed. */
    private @Nullable Down shown, was;
    private int filled = Numbers.FILL_STEPS;

    // ---- Where ----

    /** Once a second: which kind of place they're in, and where. {@code home} is null outside the loft's own dimension. */
    void read(Down here, Vec3 at, @Nullable Vec3 home) {
        Reach r = reaches.computeIfAbsent(here.depth, k -> new Reach(at, here));
        double d = at.distanceTo(home == null ? r.entry : home);
        if (d < r.far - Numbers.FARTHEST_SLACK) return;
        r.far = Math.max(r.far, d);
        r.down = here;
    }

    /** The deepest place, and in it the kind of place farthest out. Null if they have been nowhere anybody knows. */
    @Nullable Down down() {
        return reaches.isEmpty() ? null : reaches.lastEntry().getValue().down;
    }

    /** Says where it went, for {@link FledgeCommand}. */
    void force(Down down) {
        reaches.clear();
        Reach r = new Reach(Vec3.ZERO, down);
        r.far = Double.MAX_VALUE;
        reaches.put(down.depth, r);
    }

    // ---- How they fared ----

    /** A blow that cost them health; {@code kind} for harm that goes on and on, and otherwise null. True if the shell cracks further. */
    boolean hit(@Nullable String kind, long now) {
        if (kind != null) {
            Long last = lasting.put(kind, now);
            if (last != null && now - last < Numbers.LASTING_HARM_GAP) return false;
        }
        int before = crack();
        hits++;
        if (crack() == before) return false;
        peepAt = now;
        return true;
    }

    int crack() {
        return hits >= Numbers.SHARD_HITS ? 2 : hits >= Numbers.CAP_HITS ? 1 : 0;
    }

    Crown crown() {
        return died ? Crown.CROOKED : hits >= Numbers.SHARD_HITS ? Crown.SHARD : hits >= Numbers.CAP_HITS ? Crown.CAP : Crown.HALO;
    }

    // ---- How they went, and what they did ----

    Wings wings() {
        double foot = gone[Way.FOOT.ordinal()], carried = gone[Way.CARRIED.ordinal()], air = gone[Way.AIR.ordinal()];
        return foot >= carried && foot >= air ? Wings.ONE : carried >= air ? Wings.TWO : Wings.THREE;
    }

    void did(Tail deed) {
        if (deed.boss) boss = deed;
        else peaceful = deed;
    }

    Tail tail() {
        return boss != null ? boss : peaceful != null ? peaceful : Tail.STUB;
    }

    Marks marks() {
        Down d = down();
        return new Marks(d == null ? Down.DUN : d, crown(), wings(), tail(), null);
    }

    // ---- The shell ----

    /** The colour climbs a step, or starts from the bottom again in a new one. True if it looks any different. */
    boolean climb() {
        Down now = committed ? down() : null;
        if (now != shown) {
            was = shown;
            shown = now;
            filled = now == null ? 0 : 1;
            return true;
        }
        if (filled >= Numbers.FILL_STEPS) return false;
        if (++filled == Numbers.FILL_STEPS) was = null;
        return true;
    }

    EggLook look(Bird egg) {
        return new EggLook(shown, was, shown == null ? 0 : filled, crack(), died, peepAt, egg.kept + 1, egg.second() + 1);
    }

    /** The same, with the colour as high as it goes. */
    EggLook settled(Bird egg) {
        return new EggLook(marks().down(), null, Numbers.FILL_STEPS, crack(), died, peepAt, egg.kept + 1, egg.second() + 1);
    }

    static final Codec<Trip> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.optionalFieldOf("committed", false).forGetter(t -> t.committed),
            Codec.INT.optionalFieldOf("hits", 0).forGetter(t -> t.hits),
            Codec.BOOL.optionalFieldOf("died", false).forGetter(t -> t.died),
            Codec.DOUBLE.listOf().optionalFieldOf("gone", List.of()).forGetter(t -> List.of(t.gone[0], t.gone[1], t.gone[2])),
            Tail.CODEC.optionalFieldOf("boss").forGetter(t -> Optional.ofNullable(t.boss)),
            Tail.CODEC.optionalFieldOf("peaceful").forGetter(t -> Optional.ofNullable(t.peaceful)),
            Codec.LONG.optionalFieldOf("peep_at", EggLook.NEVER).forGetter(t -> t.peepAt),
            Reach.CODEC.listOf().optionalFieldOf("reaches", List.of()).forGetter(t -> List.copyOf(t.reaches.values())),
            Codec.unboundedMap(Codec.STRING, Codec.LONG).optionalFieldOf("lasting", Map.of()).forGetter(t -> t.lasting),
            Codec.INT.optionalFieldOf("trees", 0).forGetter(t -> t.trees))
            .apply(i, (committed, hits, died, gone, boss, peaceful, peep, reaches, lasting, trees) -> {
                Trip t = new Trip();
                t.committed = committed;
                t.hits = hits;
                t.died = died;
                for (int n = 0; n < t.gone.length && n < gone.size(); n++) t.gone[n] = gone.get(n);
                t.boss = boss.orElse(null);
                t.peaceful = peaceful.orElse(null);
                t.peepAt = peep;
                for (Reach r : reaches) t.reaches.put(r.down.depth, r);
                t.lasting.putAll(lasting);
                t.trees = trees;
                if (committed) t.shown = t.down();
                return t;
            }));
}
