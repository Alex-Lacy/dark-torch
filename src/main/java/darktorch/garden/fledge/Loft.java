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
    /** Birds with no perch and no roof, and all chicks, stand in rings round home: so many to a ring, so many rings, the first this far out and the next so much further. */
    private static final int RING = 8, RINGS = 4;
    private static final double RING_OUT = 1.8, RING_NEXT = 0.95;

    /** Where a bird sits, and which way it faces; and the perch, if that's what it's on. */
    record Seat(Vec3 at, float yaw, @Nullable BlockPos perch) {
        Seat(Vec3 at, float yaw) {
            this(at, yaw, null);
        }
    }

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
    /** What its owner has asked for, and whether they have been asked: no stray comes before. */
    Settings settings = Settings.FIRST;
    boolean answered;
    /** Every kind of mark they have had, "down.dun" and so on, and the order birds, "order.living_one". */
    final java.util.Set<String> seen = new java.util.TreeSet<>();
    /** The owner has been well away since they were last home. */
    boolean beenAway;
    /** Those that are fliers by now, but whose owner hasn't seen it: they look like chicks, and stay where chicks do, until they have. */
    final java.util.Set<UUID> growing = new java.util.HashSet<>();
    /** They have been told that the page has a gentler catch. */
    boolean toldGentler;

    // ---- Not saved: how its owner is getting along ----

    /** Seconds on end they have stood in darkness, and ticks on end they have been off the ground. */
    int dark, airborne;
    @Nullable Vec3 last;
    @Nullable ResourceKey<Level> lastLevel;
    long duckUntil;
    /** They have the card before them. */
    boolean asking;
    /** The bird they carry is on their fist and not on their back: only in Keter, and only if {@link FledgeConfig} says so. */
    boolean onFist;
    /** Where they stood a second ago, and the seconds until something happens by itself: {@link Life}. */
    @Nullable Vec3 stood;
    int roundIn = 12, bobIn = 2, whimIn = 2, lastWhim = -1;
    /** The fliers that have been up, or gone where they like to be, since their owner came; how many seconds until the next goes; and how many the owner has been away for. */
    final java.util.Set<UUID> turns = new java.util.HashSet<>();
    int turnIn, awayFor;
    /** How many tries in a row weren't on the beat. */
    int missed;
    /** The game time the rider was last asked for by a full hand, or -1. */
    long shrugAt = -1;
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
            Codec.BOOL.optionalFieldOf("been_away", false).forGetter(l -> l.beenAway),
            Settings.CODEC.optionalFieldOf("settings", Settings.FIRST).forGetter(l -> l.settings),
            Codec.BOOL.optionalFieldOf("answered", false).forGetter(l -> l.answered),
            Codec.STRING.listOf().optionalFieldOf("seen", List.of()).forGetter(l -> List.copyOf(l.seen)),
            net.minecraft.core.UUIDUtil.CODEC.listOf().optionalFieldOf("growing", List.of()).forGetter(l -> List.copyOf(l.growing)),
            Codec.BOOL.optionalFieldOf("told_gentler", false).forGetter(l -> l.toldGentler))
            .apply(i, (home, nests, perches, birds, trip, next, strayIn, called, away, settings, answered, seen, growing, gentler) -> {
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
                l.settings = settings;
                l.answered = answered;
                l.seen.addAll(seen);
                l.growing.addAll(growing);
                l.toldGentler = gentler;
                return l;
            }));

    /** Takes note of a new chick's marks. */
    void saw(Marks m) {
        for (Enum<?> e : new Enum<?>[] {m.down(), m.crown(), m.wings(), m.tail()}) if (e != Crown.BARE) seen.add(kind(e) + e.name().toLowerCase(java.util.Locale.ROOT));
        if (m.order() != null) seen.add(kind(m.order()) + m.order().name().toLowerCase(java.util.Locale.ROOT));
    }

    /** The order birds they have had. */
    List<Order> orders() {
        return java.util.Arrays.stream(Order.values()).filter(o -> seen.contains(kind(o) + o.name().toLowerCase(java.util.Locale.ROOT))).toList();
    }

    private static String kind(Enum<?> e) {
        return e.getDeclaringClass().getSimpleName().toLowerCase(java.util.Locale.ROOT) + ".";
    }

    /** How many downs, crowns, wings and tails they have had. */
    List<Integer> seen() {
        return java.util.stream.Stream.of("down.", "crown.", "wings.", "tail.").map(k -> (int) seen.stream().filter(s -> s.startsWith(k)).count()).toList();
    }

    void callStray() {
        answered = true;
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

    /** Where a bird sits when it's in. {@code level} is home's. */
    Seat seat(ServerLevel level, Bird bird) {
        Seat at = seats(level).get(bird.id);
        return at == null ? new Seat(middle(), 0) : at;
    }

    /** Everybody's place: of the fliers, the first to come has the first perch, and so on, then the roofs, then the ground by home; and the chicks are on the ground. No two are so near that they'd sit in each other. */
    java.util.Map<UUID, Seat> seats(ServerLevel level) {
        java.util.Map<UUID, Seat> out = new java.util.HashMap<>();
        List<Bird> in = birds.stream().filter(b -> b.stage != Stage.EGG && b.where != Where.WHEEL).sorted(java.util.Comparator.comparingInt(b -> b.order)).toList();
        List<Seat> high = high(level), low = low(level), taken = new ArrayList<>();
        for (Bird b : in) if (b.stage == Stage.FLIER && !growing.contains(b.id)) {
            Seat at = first(high, taken, HIGH_APART);
            out.put(b.id, at == null ? stands(low, taken, out.size()) : at);
        }
        for (Bird b : in) if (!out.containsKey(b.id)) out.put(b.id, stands(low, taken, out.size()));
        return out;
    }

    /** Two on perches or roofs keep this far apart (blocks). */
    private static final double HIGH_APART = 0.55;

    private static @Nullable Seat first(List<Seat> of, List<Seat> taken, double apart) {
        for (Seat s : of) {
            if (taken.contains(s) || taken.stream().anyMatch(t -> t.at.distanceTo(s.at) < apart)) continue;
            taken.add(s);
            return s;
        }
        return null;
    }

    private Seat stands(List<Seat> low, List<Seat> taken, int n) {
        Seat at = first(low, taken, Hops.APART);
        if (at != null) return at;
        // Nowhere to stand at all: somewhere round the box, whatever is there.
        double angle = Mth.TWO_PI * n / RING, out = RING_OUT + RING_NEXT * (n / RING);
        at = new Seat(middle().add(Math.cos(angle) * out, 0, Math.sin(angle) * out), (float) Math.toDegrees(angle) - 90);
        taken.add(at);
        return at;
    }

    private List<Seat> high(ServerLevel level) {
        List<Seat> out = new ArrayList<>();
        for (GlobalPos p : perches) {
            if (!holds(p) || !level.isLoaded(p.pos())) continue;
            BlockState s = level.getBlockState(p.pos());
            if (s.getBlock() instanceof PerchBlock) out.add(new Seat(PerchBlock.tip(p.pos(), s), s.getValue(PerchBlock.ARM).toYRot(), p.pos()));
        }
        for (GlobalPos p : nests) {
            if (!holds(p) || !level.isLoaded(p.pos())) continue;
            BlockState s = level.getBlockState(p.pos());
            if (s.getBlock() instanceof NestBoxBlock) out.add(new Seat(NestBoxBlock.roof(p.pos(), s), s.getValue(NestBoxBlock.FACING).toYRot()));
        }
        return out;
    }

    /** On the ground round home, beginning in front of the box, where there's room to stand. They face outward. */
    private List<Seat> low(ServerLevel level) {
        List<Seat> out = new ArrayList<>();
        if (!level.isLoaded(home.pos())) return out;
        BlockState box = level.getBlockState(home.pos());
        double front = box.getBlock() instanceof NestBoxBlock ? Math.toRadians(box.getValue(NestBoxBlock.FACING).toYRot() + 90) : 0;
        Vec3 middle = middle();
        for (int ring = 0; ring < RINGS; ring++) for (int i = 0; i < RING; i++) {
            // To either side of the front by turns.
            double angle = front + ((i % 2 == 0 ? i / 2 : -(i + 1) / 2) + 0.5 * ((ring + 1) % 2)) * Mth.TWO_PI / RING, far = RING_OUT + ring * RING_NEXT;
            Vec3 at = Hops.stand(level, middle.x + Math.cos(angle) * far, middle.y, middle.z + Math.sin(angle) * far);
            if (at != null && Math.abs(at.y - middle.y) <= LEVEL) out.add(new Seat(at, (float) Math.toDegrees(angle) - 90));
        }
        // What stands up from the ground may be somebody's favourite spot, and in front of a box they'd be in the way: those are only taken when there's nothing else.
        out.sort(java.util.Comparator.comparingInt(s -> inFront(level, s.at) ? 2 : Math.abs(s.at.y - middle.y) > 0.3 ? 1 : 0));
        return out;
    }

    /** How far out in front of a box, and to either side of the middle, its owner stands and looks in (blocks). */
    private static final double FRONT_OUT = 4, FRONT_ASIDE = 1.1;

    /** Whether a spot on the ground is in front of one of the nest boxes. */
    boolean inFront(net.minecraft.world.level.Level level, Vec3 at) {
        for (GlobalPos n : nests) {
            if (n.dimension() != level.dimension() || !level.isLoaded(n.pos())) continue;
            BlockState s = level.getBlockState(n.pos());
            if (!(s.getBlock() instanceof NestBoxBlock) || Math.abs(at.y - n.pos().getY()) > LEVEL) continue;
            Vec3 off = at.subtract(Vec3.atBottomCenterOf(n.pos()));
            var front = s.getValue(NestBoxBlock.FACING);
            double out = off.x * front.getStepX() + off.z * front.getStepZ(), aside = Math.abs(off.x * front.getStepZ() - off.z * front.getStepX());
            if (out > 0 && out < FRONT_OUT && aside < FRONT_ASIDE) return true;
        }
        return false;
    }

    /** They stand near enough level with home (blocks). */
    private static final double LEVEL = 2.1;

    // ---- Where they fly ----

    /** How far over a perch they pass, and the ring round home they fly if there are too few perches: how wide and how high. */
    private static final double OVER_PERCH = 1.6, RING_WIDE = 4.5, RING_HIGH = 3.4;
    private static final int FEWEST = 3, RING_POINTS = 5;

    /** The round through all the perches, from one place on and so many of them at most. Any that can't be got to in a straight line are left out. */
    List<Vec3> round(ServerLevel level, FledgeBird bird, Vec3 from, int most) {
        List<Vec3> all = new ArrayList<>();
        for (GlobalPos p : perches) if (holds(p) && level.isLoaded(p.pos()) && level.getBlockState(p.pos()).getBlock() instanceof PerchBlock) all.add(Vec3.atBottomCenterOf(p.pos()).add(0, 1 + OVER_PERCH, 0));
        Vec3 middle = middle();
        if (all.size() < FEWEST) for (int i = 0; i < RING_POINTS; i++) {
            double angle = Mth.TWO_PI * i / RING_POINTS;
            all.add(middle.add(Math.cos(angle) * RING_WIDE, RING_HIGH + (i % 2) * 0.7, Math.sin(angle) * RING_WIDE));
        }
        Vec3 centre = Vec3.ZERO;
        for (Vec3 v : all) centre = centre.add(v.scale(1.0 / all.size()));
        Vec3 c = centre;
        double first = angle(c, from);
        all.sort(java.util.Comparator.comparingDouble(v -> Mth.positiveModulo(angle(c, v) - first, Mth.TWO_PI)));
        List<Vec3> out = new ArrayList<>();
        Vec3 at = from;
        for (Vec3 v : all) {
            if (out.size() >= most) break;
            if (v.distanceTo(at) < 2 || !bird.open(level, at, v)) continue;
            out.add(v);
            at = v;
        }
        return out;
    }

    private static double angle(Vec3 middle, Vec3 at) {
        return Math.atan2(at.z - middle.z, at.x - middle.x);
    }
}
