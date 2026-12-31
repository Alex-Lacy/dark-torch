package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import org.jspecify.annotations.Nullable;

/** One bird, kept with the world in its owner's {@link Loft}, from egg to flier. This is the bird itself; a {@link FledgeBird} is only a view of it. */
public final class Bird {
    /** What {@link #kept} and {@link #also} are for no face at all. */
    static final int NONE_KEPT = -1;
    /** What {@link #hatchStart} is when it isn't hatching. */
    static final long NOT_HATCHING = -1;

    final UUID id;
    Stage stage;
    Where where;
    Marks marks = Marks.PLAIN;
    /** What it learned where it was let go, newest first. The stoop goes without saying. */
    final List<Manoeuvre> learned = new ArrayList<>();
    /** The grey one that came by itself. Its eggs keep nothing. */
    boolean stray;
    @Nullable UUID parent;
    /** The {@link Face} that's up on an egg, or that was up on the egg a bird came from. */
    int kept = NONE_KEPT;
    /** Its place in the order birds came to the loft, which is where it perches. */
    int order;
    /** Ticks its owner has yet to be online before it is home, while it is {@link Where#FLYING}. */
    long flightLeft;
    /** The game time it got home, to the tick, or 0 if that's yet to be. */
    long homeAt;
    /** The spot it was last let go from: it comes home from that side. */
    @Nullable GlobalPos releasedFrom;
    /** It got home before its owner did, who hasn't seen what became of it. */
    boolean changedUnseen;
    /** How often it has tried to get up on a fist, as a chick. */
    int hops;
    /** The game time it was sent up, while it's {@link Where#WHEEL}. */
    long upSince;
    /** It has an egg to lay, and no nest is free for it. */
    boolean owes;

    // ---- For an egg, and while it hatches ----

    /** The nest box it's in, or null while it's carried or there is none. */
    @Nullable GlobalPos nest;
    /** The {@link Face} its parent kept, which it keeps too, unless it's the one that's up. */
    int also = NONE_KEPT;
    /** Its parent as it was when this was laid. */
    @Nullable Marks from;
    /** The game time it's there to be seen: until then it's still being laid. */
    long laidAt;
    /** Its trip is over and its marks are what they'll be. It waits only for room. */
    boolean ready;
    /** The game time it began to hatch. It's already a chick by then. */
    long hatchStart = NOT_HATCHING;
    /** How its shell looked when it was set down. */
    @Nullable EggLook shell;

    Bird(UUID id, Stage stage, Where where, int order) {
        this.id = id;
        this.stage = stage;
        this.where = where;
        this.order = order;
    }

    boolean hatching() {
        return hatchStart != NOT_HATCHING;
    }

    /** An egg that keeps nothing, so one is as good as another. */
    boolean plain() {
        return stage == Stage.EGG && parent == null && !ready;
    }

    /** The second face it keeps: none if that's the one that's up. */
    int second() {
        return also == kept ? NONE_KEPT : also;
    }

    boolean knows(Manoeuvre m) {
        return m == Manoeuvre.STOOP || learned.contains(m);
    }

    /** Adds one to what it knows, as the newest. It never forgets any. */
    void learn(Manoeuvre m) {
        if (!knows(m)) learned.addFirst(m);
    }

    /** What this egg's trip and its parent make of it between them. */
    Marks after(Trip trip) {
        Marks m = trip.marks();
        if (from == null) return m;
        if (second() != NONE_KEPT) m = m.keeping(Face.values()[second()], from);
        if (kept != NONE_KEPT) m = m.keeping(Face.values()[kept], from);
        return m;
    }

    /** The part of the record that's about being an egg, and what has no room in the other. */
    private record Egg(Optional<GlobalPos> nest, int also, Optional<Marks> from, long laidAt, boolean ready, long hatchStart, Optional<EggLook> shell, long homeAt) {
        static final MapCodec<Egg> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                GlobalPos.CODEC.optionalFieldOf("nest").forGetter(Egg::nest),
                Codec.INT.optionalFieldOf("also", NONE_KEPT).forGetter(Egg::also),
                Marks.CODEC.codec().optionalFieldOf("from").forGetter(Egg::from),
                Codec.LONG.optionalFieldOf("laid_at", 0L).forGetter(Egg::laidAt),
                Codec.BOOL.optionalFieldOf("ready", false).forGetter(Egg::ready),
                Codec.LONG.optionalFieldOf("hatch_start", NOT_HATCHING).forGetter(Egg::hatchStart),
                EggLook.CODEC.optionalFieldOf("shell").forGetter(Egg::shell),
                Codec.LONG.optionalFieldOf("home_at", 0L).forGetter(Egg::homeAt)).apply(i, Egg::new));
    }

    private Egg egg() {
        return new Egg(Optional.ofNullable(nest), also, Optional.ofNullable(from), laidAt, ready, hatchStart, Optional.ofNullable(shell), homeAt);
    }

    private static int face(int n) {
        return n >= 0 && n < Face.values().length ? n : NONE_KEPT;
    }

    static final Codec<Bird> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(b -> b.id),
            Stage.CODEC.fieldOf("stage").forGetter(b -> b.stage),
            Where.CODEC.fieldOf("where").forGetter(b -> b.where),
            Marks.CODEC.forGetter(b -> b.marks),
            Manoeuvre.CODEC.listOf().optionalFieldOf("learned", List.of()).forGetter(b -> b.learned),
            Codec.BOOL.optionalFieldOf("stray", false).forGetter(b -> b.stray),
            UUIDUtil.CODEC.optionalFieldOf("parent").forGetter(b -> Optional.ofNullable(b.parent)),
            Codec.INT.optionalFieldOf("kept", NONE_KEPT).forGetter(b -> b.kept),
            Codec.INT.optionalFieldOf("order", 0).forGetter(b -> b.order),
            Codec.LONG.optionalFieldOf("flight_left", 0L).forGetter(b -> b.flightLeft),
            GlobalPos.CODEC.optionalFieldOf("released_from").forGetter(b -> Optional.ofNullable(b.releasedFrom)),
            Codec.BOOL.optionalFieldOf("changed_unseen", false).forGetter(b -> b.changedUnseen),
            Codec.BOOL.optionalFieldOf("owes", false).forGetter(b -> b.owes),
            Codec.INT.optionalFieldOf("hops", 0).forGetter(b -> b.hops),
            Codec.LONG.optionalFieldOf("up_since", 0L).forGetter(b -> b.upSince),
            Egg.CODEC.forGetter(Bird::egg))
            .apply(i, (id, stage, where, marks, learned, stray, parent, kept, order, left, from, unseen, owes, hops, up, egg) -> {
                Bird b = new Bird(id, stage, where, order);
                b.marks = marks;
                b.learned.addAll(learned);
                b.stray = stray;
                b.parent = parent.orElse(null);
                b.kept = face(kept);
                b.flightLeft = left;
                b.releasedFrom = from.orElse(null);
                b.changedUnseen = unseen;
                b.owes = owes;
                b.hops = hops;
                b.upSince = up;
                b.nest = egg.nest.orElse(null);
                b.also = face(egg.also);
                b.from = egg.from.orElse(null);
                b.laidAt = egg.laidAt;
                b.ready = egg.ready;
                b.hatchStart = egg.hatchStart;
                b.shell = egg.shell.orElse(null);
                b.homeAt = egg.homeAt;
                return b;
            }));
}
