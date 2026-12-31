package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** One player's birds, where they live, and the trip that player is on. */
final class Loft {
    /** Until there are perches to sit on, birds sit in rings round home: so many to a ring, the first this far out. */
    private static final int RING = 8;
    private static final double RING_OUT = 2;

    @Nullable GlobalPos home;
    final List<Bird> birds = new ArrayList<>();
    Trip trip = new Trip();
    /** The place in the order the next bird gets. It only goes up. */
    int nextOrder;

    static final Codec<Loft> CODEC = RecordCodecBuilder.create(i -> i.group(
            GlobalPos.CODEC.optionalFieldOf("home").forGetter(l -> Optional.ofNullable(l.home)),
            Bird.CODEC.listOf().optionalFieldOf("birds", List.of()).forGetter(l -> l.birds),
            Trip.CODEC.optionalFieldOf("trip").forGetter(l -> Optional.of(l.trip)),
            Codec.INT.optionalFieldOf("next_order", 0).forGetter(l -> l.nextOrder))
            .apply(i, (home, birds, trip, next) -> {
                Loft l = new Loft();
                l.home = home.orElse(null);
                l.birds.addAll(birds);
                trip.ifPresent(t -> l.trip = t);
                l.nextOrder = next;
                return l;
            }));

    @Nullable Bird bird(UUID id) {
        for (Bird b : birds) if (b.id.equals(id)) return b;
        return null;
    }

    /** The one of this kind on its owner's back. There is only ever one egg there and one flier. */
    @Nullable Bird carried(Stage stage) {
        for (Bird b : birds) if (b.where == Where.CARRIED && b.stage == stage) return b;
        return null;
    }

    Bird add(Stage stage, Where where) {
        Bird b = new Bird(UUID.randomUUID(), stage, where, nextOrder++);
        birds.add(b);
        return b;
    }

    /** The middle of home's block, at its floor. Only asked while there is a home. */
    Vec3 middle() {
        return Vec3.atBottomCenterOf(home.pos());
    }

    /** Where a bird sits when it's in. */
    Vec3 perch(Bird bird) {
        double angle = Mth.TWO_PI * (bird.order % RING) / RING, out = RING_OUT + bird.order / RING;
        return middle().add(Math.cos(angle) * out, 0, Math.sin(angle) * out);
    }
}
