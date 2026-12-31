package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;

/** What an owner's trip has been so far, for the egg they carry. Kept in the {@link Loft}, so neither dying nor a restart loses it. */
final class Trip {
    /** They have gone far enough from home that this trip is the one the egg will hatch as. */
    boolean committed;
    Down deepest = Down.DUN;
    float damage;
    boolean died;
    Wings farthest = Wings.ONE;
    /** The tails of the bosses beaten, in the order they fell. */
    final List<Tail> beaten = new ArrayList<>();

    static final Codec<Trip> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.optionalFieldOf("committed", false).forGetter(t -> t.committed),
            Down.CODEC.optionalFieldOf("deepest", Down.DUN).forGetter(t -> t.deepest),
            Codec.FLOAT.optionalFieldOf("damage", 0f).forGetter(t -> t.damage),
            Codec.BOOL.optionalFieldOf("died", false).forGetter(t -> t.died),
            Wings.CODEC.optionalFieldOf("farthest", Wings.ONE).forGetter(t -> t.farthest),
            Tail.CODEC.listOf().optionalFieldOf("beaten", List.of()).forGetter(t -> t.beaten))
            .apply(i, (committed, deepest, damage, died, farthest, beaten) -> {
                Trip t = new Trip();
                t.committed = committed;
                t.deepest = deepest;
                t.damage = damage;
                t.died = died;
                t.farthest = farthest;
                t.beaten.addAll(beaten);
                return t;
            }));
}
