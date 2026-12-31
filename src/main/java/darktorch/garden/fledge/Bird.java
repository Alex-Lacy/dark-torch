package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import org.jspecify.annotations.Nullable;

/** One bird, kept with the world in its owner's {@link Loft}. This is the bird itself; a {@link FledgeBird} is only a view of it. */
public final class Bird {
    /** What {@link #kept} is when an egg keeps none of its parent's marks. */
    static final int NONE_KEPT = -1;

    final UUID id;
    Stage stage;
    Where where;
    Marks marks = Marks.PLAIN;
    Manoeuvre manoeuvre = Manoeuvre.PLAIN;
    @Nullable UUID parent;
    /** Which of its parent's four marks an egg keeps, 0 to 3. */
    int kept = NONE_KEPT;
    /** Its place in the order birds came to the loft, which is where it perches. */
    int order;
    /** Ticks its owner has yet to be online before it is home, while it is {@link Where#FLYING}. */
    long flightLeft;
    /** The colour of the place it was last let go in. */
    Down releasedAt = Down.DUN;
    /** The spot it was last let go from: it comes home from that side. */
    @Nullable GlobalPos releasedFrom;
    /** It got home before its owner did, who hasn't seen what became of it. */
    boolean changedUnseen;

    Bird(UUID id, Stage stage, Where where, int order) {
        this.id = id;
        this.stage = stage;
        this.where = where;
        this.order = order;
    }

    static final Codec<Bird> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(b -> b.id),
            Stage.CODEC.fieldOf("stage").forGetter(b -> b.stage),
            Where.CODEC.fieldOf("where").forGetter(b -> b.where),
            Marks.CODEC.forGetter(b -> b.marks),
            Manoeuvre.CODEC.optionalFieldOf("manoeuvre", Manoeuvre.PLAIN).forGetter(b -> b.manoeuvre),
            UUIDUtil.CODEC.optionalFieldOf("parent").forGetter(b -> Optional.ofNullable(b.parent)),
            Codec.INT.optionalFieldOf("kept", NONE_KEPT).forGetter(b -> b.kept),
            Codec.INT.optionalFieldOf("order", 0).forGetter(b -> b.order),
            Codec.LONG.optionalFieldOf("flight_left", 0L).forGetter(b -> b.flightLeft),
            Down.CODEC.optionalFieldOf("released_at", Down.DUN).forGetter(b -> b.releasedAt),
            GlobalPos.CODEC.optionalFieldOf("released_from").forGetter(b -> Optional.ofNullable(b.releasedFrom)),
            Codec.BOOL.optionalFieldOf("changed_unseen", false).forGetter(b -> b.changedUnseen))
            .apply(i, (id, stage, where, marks, manoeuvre, parent, kept, order, left, at, from, unseen) -> {
                Bird b = new Bird(id, stage, where, order);
                b.marks = marks;
                b.manoeuvre = manoeuvre;
                b.parent = parent.orElse(null);
                b.kept = kept;
                b.flightLeft = left;
                b.releasedAt = at;
                b.releasedFrom = from.orElse(null);
                b.changedUnseen = unseen;
                return b;
            }));
}
