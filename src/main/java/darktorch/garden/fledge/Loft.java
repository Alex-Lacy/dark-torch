package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** One player's birds, the nest boxes and perches they live on, and the trip that player is on. */
final class Loft {
    /** What {@link #strayIn} is when it isn't on its way. */
    private static final int NOT_COMING = -1;
    /** Birds with no perch and no roof stand in rings round home: so many to a ring, the first this far out, on ground no more than this above or below home's. */
    private static final int RING = 8, STEP_UP = 1, STEP_DOWN = 3;
    private static final double RING_OUT = 2;

    /** Where a bird sits, and which way it faces. */
    record Seat(Vec3 at, float yaw) {}

    /** The oldest nest box that still stands. (An operator can say it's somewhere else.) */
    @Nullable GlobalPos home;
    /** In the order they were set down. */
    final List<GlobalPos> nests = new ArrayList<>(), perches = new ArrayList<>();
    final List<Bird> birds = new ArrayList<>();
    Trip trip = new Trip();
    /** The place in the order the next bird gets. It only goes up. */
    int nextOrder;
    /** Ticks until the stray comes, counted while its owner is there to see it. */
    int strayIn = NOT_COMING;
    /** The stray has been sent for, once and for all. */
    boolean strayCalled;
    /** The owner has been well away since they were last home. */
    boolean beenAway;

    // ---- Not saved: how its owner is getting along ----

    /** Seconds on end they have stood in darkness, and ticks on end they have been off the ground. */
    int dark, airborne;
    @Nullable Vec3 last;
    @Nullable ResourceKey<Level> lastLevel;
    long duckUntil;
    /** The next game time an egg being laid is there to be seen. */
    long due = Long.MAX_VALUE;

    static final Codec<Loft> CODEC = RecordCodecBuilder.create(i -> i.group(
            GlobalPos.CODEC.optionalFieldOf("home").forGetter(l -> Optional.ofNullable(l.home)),
            GlobalPos.CODEC.listOf().optionalFieldOf("nests", List.of()).forGetter(l -> l.nests),
            GlobalPos.CODEC.listOf().optionalFieldOf("perches", List.of()).forGetter(l -> l.perches),
            Bird.CODEC.listOf().optionalFieldOf("birds", List.of()).forGetter(l -> l.birds),
            Trip.CODEC.optionalFieldOf("trip").forGetter(l -> Optional.of(l.trip)),
            Codec.INT.optionalFieldOf("next_order", 0).forGetter(l -> l.nextOrder),
            Codec.INT.optionalFieldOf("stray_in", NOT_COMING).forGetter(l -> l.strayIn),
            Codec.BOOL.optionalFieldOf("stray_called", false).forGetter(l -> l.strayCalled),
            Codec.BOOL.optionalFieldOf("been_away", false).forGetter(l -> l.beenAway))
            .apply(i, (home, nests, perches, birds, trip, next, strayIn, called, away) -> {
                Loft l = new Loft();
                l.home = home.orElse(null);
                l.nests.addAll(nests);
                l.perches.addAll(perches);
                l.birds.addAll(birds);
                trip.ifPresent(t -> l.trip = t);
                l.nextOrder = next;
                l.strayIn = strayIn;
                l.strayCalled = called;
                l.beenAway = away;
                return l;
            }));

    void callStray() {
        strayCalled = true;
        strayIn = Numbers.STRAY_ARRIVES;
    }

    /** Counts down to the stray. True once, when it's here. */
    boolean strayComes(int ticks) {
        if (strayIn < 0) return false;
        strayIn = Math.max(0, strayIn - ticks);
        if (strayIn > 0) return false;
        strayIn = NOT_COMING;
        return true;
    }

    @Nullable Bird bird(UUID id) {
        for (Bird b : birds) if (b.id.equals(id)) return b;
        return null;
    }

    /** The one of this kind on its owner's back. There is only ever one egg there and one flier. */
    @Nullable Bird carried(Stage stage) {
        for (Bird b : birds) if (b.where == Where.CARRIED && b.stage == stage) return b;
        return null;
    }

    @Nullable Bird stray() {
        for (Bird b : birds) if (b.stray) return b;
        return null;
    }

    Bird add(Stage stage, Where where) {
        Bird b = new Bird(UUID.randomUUID(), stage, where, nextOrder++);
        birds.add(b);
        return b;
    }

    /** How many have a place at the loft. One that's riding or flying home keeps its place. */
    int places() {
        int n = 0;
        for (Bird b : birds) if (b.stage != Stage.EGG && b.where != Where.WHEEL) n++;
        return n;
    }

    // ---- Where it is ----

    /** The middle of home's block, at its floor. Only asked while there is a home. */
    Vec3 middle() {
        return Vec3.atBottomCenterOf(home.pos());
    }

    /** Far enough from home for a trip to begin and a flier to be let go: blocks in any direction, or another dimension. */
    boolean away(ServerLevel level, Vec3 at) {
        return home != null && (home.dimension() != level.dimension() || middle().distanceTo(at) >= Numbers.COMMIT_BLOCKS);
    }

    boolean near(ServerLevel level, Vec3 at) {
        return home != null && home.dimension() == level.dimension() && middle().distanceTo(at) <= Numbers.HOME_BLOCKS;
    }

    /** Whether a block is near enough home to be the loft's. */
    boolean holds(GlobalPos pos) {
        return home != null && home.dimension() == pos.dimension() && middle().distanceTo(Vec3.atBottomCenterOf(pos.pos())) <= Numbers.LOFT_BLOCKS;
    }

    // ---- Where they sit ----

    /** Where a bird sits when it's in: the first to come has the first perch, and so on, then the roofs, then the ground. {@code level} is home's. */
    Seat seat(ServerLevel level, Bird bird) {
        int before = 0;
        for (Bird b : birds) if (b.stage != Stage.EGG && b.where != Where.WHEEL && b.order < bird.order) before++;
        for (GlobalPos p : perches) {
            if (!holds(p) || !level.isLoaded(p.pos())) continue;
            BlockState s = level.getBlockState(p.pos());
            if (s.getBlock() instanceof PerchBlock && before-- == 0) return new Seat(PerchBlock.tip(p.pos(), s), s.getValue(PerchBlock.ARM).toYRot());
        }
        for (GlobalPos p : nests) {
            if (!holds(p) || !level.isLoaded(p.pos())) continue;
            BlockState s = level.getBlockState(p.pos());
            if (s.getBlock() instanceof NestBoxBlock && before-- == 0) return new Seat(NestBoxBlock.roof(p.pos(), s), s.getValue(NestBoxBlock.FACING).toYRot());
        }
        double angle = Mth.TWO_PI * (before % RING) / RING, out = RING_OUT + before / RING;
        Vec3 at = middle().add(Math.cos(angle) * out, 0, Math.sin(angle) * out);
        return new Seat(ground(level, at), (float) Math.toDegrees(angle) + 90);
    }

    /** The ground at a spot, near enough level with home, or the same height as home if there is none. */
    private static Vec3 ground(ServerLevel level, Vec3 at) {
        BlockPos home = BlockPos.containing(at);
        if (!level.isLoaded(home)) return at;
        for (int up = STEP_UP; up >= -STEP_DOWN; up--) {
            BlockPos pos = home.above(up), under = pos.below();
            var floor = level.getBlockState(under).getCollisionShape(level, under);
            if (!floor.isEmpty() && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty())
                return new Vec3(at.x, under.getY() + floor.max(net.minecraft.core.Direction.Axis.Y), at.z);
        }
        return at;
    }
}
