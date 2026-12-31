package darktorch.garden.yard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.darkness.DarknessField;
import darktorch.garden.yard.Raising.Tally;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Founders' Day (The Yard, section 20). When the first of a player's children has a mark of her own, the three events of their yard's own day are chalked by
 * their pennant, for good: which three comes of who she is. Each takes two moves, and nobody has two who wasn't carved by somebody with the one and raised to
 * the other. Once every school's been beaten, the next to be called is their own, and {@link FieldDay} sees to the day itself.
 */
final class Founders {
    private Founders() {}

    /** What there may be an event at: two moves, one after the other, and what kind of thing that is for a stone or a trick to be good at. */
    enum Both implements StringRepresentable {
        OVER_THE_WATER(Tally.AIR, Tally.WATER, FieldDay.Kind.OVER), TWO_ON_THE_WIND(Tally.AIR, Tally.COMPANY, FieldDay.Kind.PERCH), INTO_THE_DARK(Tally.AIR, Tally.AWAY, FieldDay.Kind.SLIDE),
        FERRY(Tally.WATER, Tally.COMPANY, FieldDay.Kind.POND), DRY_FEET(Tally.AWAY, Tally.WATER, FieldDay.Kind.OVER), HOME_FROM_THE_DARK(Tally.AWAY, Tally.COMPANY, FieldDay.Kind.HIDE);

        static final Codec<Both> CODEC = StringRepresentable.fromEnum(Both::values);
        /** In the order she does them. */
        final Tally one, other;
        final FieldDay.Kind kind;

        Both(Tally one, Tally other, FieldDay.Kind kind) {
            this.one = one;
            this.other = other;
            this.kind = kind;
        }

        static Both of(Tally a, Tally b) {
            for (Both e : values()) if (e.one == a && e.other == b || e.one == b && e.other == a) return e;
            throw new IllegalArgumentException(a + " and " + b);
        }

        boolean takes(Tally move) {
            return one == move || other == move;
        }

        Component title() {
            return Component.translatable("garden_yard.darktorch.event." + getSerializedName());
        }

        Scratch.Of picture() {
            return Scratch.Of.valueOf(name());
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /**
     * @param first  whoever signed first
     * @param events what's chalked, for good
     * @param seen   somebody has been and chalked them; after that they're simply there
     * @param played how many of these days have been played to the end
     * @param won    one of them has been won
     */
    record Founding(Optional<UUID> first, List<Both> events, boolean seen, int played, boolean won) {
        static final Founding NONE = new Founding(Optional.empty(), List.of(), false, 0, false);
        static final Codec<Founding> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.CODEC.optionalFieldOf("first").forGetter(Founding::first), Both.CODEC.listOf().fieldOf("events").forGetter(Founding::events), Codec.BOOL.optionalFieldOf("seen", false).forGetter(Founding::seen),
                Codec.INT.optionalFieldOf("played", 0).forGetter(Founding::played), Codec.BOOL.optionalFieldOf("won", false).forGetter(Founding::won)).apply(i, Founding::new));

        boolean fixed() {
            return !events.isEmpty();
        }

        Founding whenSeen() {
            return new Founding(first, events, true, played, won);
        }

        /** Another day's been played to its end. */
        Founding whenPlayed(boolean well) {
            return new Founding(first, events, seen, played + 1, won || well);
        }
    }

    /** Points the visitors have at each event, and rings they get at the hoop; how many of the four have to be won. */
    static final int SCORE = 16, RALLY = 10, WINS = 3;
    /** Places for carved children to begin with, and at most. */
    static final int PLACES = 4, MOST_PLACES = 8;
    /** Ticks between the one move and the other, when she's quite still. */
    static final int STILL = 10;

    // ---- Which three ----

    /** Her own move with two of the others, and those two with each other. A player's isn't one of the four, so one of them stands for it. It's the same every time for the same child. */
    static List<Both> fixes(UUID first, Tally calling) {
        Random luck = new Random(first.getMostSignificantBits() * 31 + first.getLeastSignificantBits());
        List<Tally> moves = new ArrayList<>(List.of(Tally.AIR, Tally.WATER, Tally.COMPANY, Tally.AWAY));
        Collections.shuffle(moves, luck);
        Tally own = moves.contains(calling) ? calling : moves.getFirst();
        moves.remove(own);
        return List.of(Both.of(own, moves.get(0)), Both.of(own, moves.get(1)), Both.of(moves.get(0), moves.get(1)));
    }

    /** How many children may be carved here. */
    static int places(FieldDays.Sheet of) {
        return Math.min(MOST_PLACES, PLACES + of.founding().played());
    }

    /** They've beaten every school, and it's been chalked what their own day is: that's the next. */
    static boolean next(FieldDays.Sheet of) {
        return of.won() >= School.values().length && of.founding().fixed();
    }

    /** Whoever opens it: the first to have signed, or if she's nowhere, the first there is. */
    static @Nullable Life first(MinecraftServer server, UUID owner) {
        Lives lives = Lives.of(server);
        Life l = FieldDays.of(server).sheet(owner).founding().first().map(lives::get).orElse(null);
        return l != null ? l : lives.first(owner);
    }

    // ---- How well she does ----

    static boolean can(Both what, FieldDays.Kid k) {
        return k.raised().moves().contains(what.one.getSerializedName()) && k.raised().moves().contains(what.other.getSerializedName());
    }

    /** Nothing at all without both moves, whatever else she is. */
    static int score(Both what, FieldDays.Kid k) {
        if (!can(what, k)) return 0;
        return 10 + k.raised().rank(what.one.getSerializedName()) + k.raised().rank(what.other.getSerializedName()) + (FieldDay.stone(what.kind, k) ? 2 : 0) + (FieldDay.tricked(what.kind, k) ? 2 : 0);
    }

    // ---- What it needs ----

    /** What there has to be a picture of before there can be such a day here, or null if it's all there. */
    static Scratch.@Nullable Of missing(ServerLevel level, Vec3 yard, List<Both> events) {
        Things t = Things.look(level, yard);
        if (events.stream().anyMatch(e -> e.takes(Tally.AIR)) && FieldDay.perches(level, t).isEmpty()) return Scratch.Of.PERCH;
        if (events.stream().anyMatch(e -> e.takes(Tally.WATER)) && t.ponds().isEmpty()) return Scratch.Of.WATER;
        if (events.stream().anyMatch(e -> e.takes(Tally.AWAY)) && !dark(level, yard)) return Scratch.Of.TORCH;
        return null;
    }

    /** A dark torch reaches somewhere in the yard that somebody could stand. */
    static boolean dark(ServerLevel level, Vec3 yard) {
        for (int x = -14; x <= 14; x += 2) for (int z = -14; z <= 14; z += 2) {
            Vec3 v = Hops.nearest(level, yard.add(x, 0, z), 1, q -> true);
            if (v != null && DarknessField.of(level).at(BlockPos.containing(v)) > 0) return true;
        }
        return false;
    }

    // ---- Doing it ----

    /**
     * Both moves, or whichever of them she has. Without one of them she has a go at it and falls over, and laughs.
     * @param friend who's carried or led, where anybody is
     */
    static List<Step> steps(YardChild c, ServerLevel level, Both what, @Nullable YardChild friend, boolean one, boolean other) {
        List<Step> steps = new ArrayList<>();
        boolean[] down = {false};
        Step lets = Steps.then(() -> down[0] = true);
        boolean carries = what.takes(Tally.COMPANY) && friend != null && (what.one == Tally.COMPANY ? one : other);
        // Whoever's carried is up on her back before she sets off, but for a friend who's led out of the dark first.
        boolean early = carries && what.one != Tally.AWAY;
        if (early) {
            steps.addAll(up(c, friend, down, lets));
            steps.add(still());
        }
        steps.addAll(one ? move(c, what.one, friend, false) : tries(friend));
        steps.add(still());
        if (one) {
            if (what.other == Tally.COMPANY) {
                if (!other) steps.addAll(tries(friend));
                else if (carries) {
                    if (!early) steps.addAll(up(c, friend, down, lets));
                    if (!early) steps.add(Floors.ifCan(Moves.home(c), 1, 4));
                    steps.add(Steps.doing(Acts.SIT, 12, null));
                }
            } else steps.addAll(other ? move(c, what.other, friend, what.one == Tally.AWAY) : tries(friend));
        }
        if (carries) steps.add(lets);
        steps.add(Steps.doing(one && other ? Acts.GLAD : Acts.LAUGH, YardChild.GLADDENS, null));
        return steps;
    }

    private static Step still() {
        return Steps.doing(Acts.STILL, STILL, null);
    }

    /** Worked out when it's come to that, from wherever she is by then. */
    private static List<Step> move(YardChild c, Tally move, @Nullable YardChild friend, boolean follows) {
        return List.of((x, l) -> {
            List<Step> all = switch (move) {
                case AIR -> Callings.glides(x, l, Callings.GLIDES);
                case WATER -> Callings.skips(x, l, false);
                case AWAY -> friend == null ? null : Callings.leads(x, l, List.of(friend));
                default -> null;
            };
            if (all == null) return Step.How.REFUSED;
            // The cheering's for when she's done them both.
            all = new ArrayList<>(all.subList(0, all.size() - 1));
            // Hand in hand: she's led to it, and comes over after.
            if (follows && friend != null) {
                boolean[] over = {false};
                friend.startsSoon(List.of(Moves.until(Acts.HOLD, () -> over[0] || x.playing() != YardChild.Play.GAME, 600), (o, w) -> {
                    List<Step> after = over[0] ? Callings.skips(o, w, false) : null;
                    if (after != null) o.next(after);
                    return Step.How.DONE;
                }));
                all.add(Steps.then(() -> over[0] = true));
            }
            x.next(all);
            return Step.How.DONE;
        });
    }

    private static List<Step> tries(@Nullable YardChild friend) {
        return List.of(Steps.doing(Acts.AIM, 20, null), Moves.falls(null), Steps.doing(Acts.LAUGH, 24, friend == null ? null : friend.position()));
    }

    private static List<Step> up(YardChild c, YardChild friend, boolean[] down, Step lets) {
        boolean[] on = {false};
        return List.of(Steps.then(() -> friend.startsSoon(List.of(Steps.until(Acts.HOLD, () -> on[0] || c.playing() != YardChild.Play.GAME, 200), new Plays.Rides(c, down, lets, 1)))), Moves.beside(x -> friend.position(), 0.8, 1.8), Steps.doing(Acts.SIT, 12, null), Steps.then(() -> on[0] = true), Steps.doing(Acts.HOLD, 16, null));
    }

    // ---- What's chalked ----

    /** Blocks: how far from the pole they are, and from each other. */
    private static final double NEAR = 1.8, ROUND = 6, APART = 2.2;

    /** By whose they are, in the order of the events. */
    private static final Map<UUID, List<Scratch>> CHALKED = new HashMap<>();
    /** Whoever's come to chalk them the first time. */
    private static final Map<UUID, YardChild> COMES = new HashMap<>();

    static void clear() {
        CHALKED.clear();
        COMES.clear();
    }

    /** Where each is, or nothing if they aren't there to be seen just now. */
    static List<Scratch> chalked(UUID owner) {
        List<Scratch> all = CHALKED.getOrDefault(owner, List.of());
        return all.stream().allMatch(s -> !s.isRemoved() && !s.fading()) ? all : List.of();
    }

    /** Twice a second for every player. */
    static void tick(ServerPlayer p) {
        ServerLevel level = p.level();
        Lives lives = Lives.of(level.getServer());
        if (!lives.inYard(p.getUUID(), level, p.blockPosition())) return;
        FieldDays days = FieldDays.of(level.getServer());
        Founding is = days.sheet(p.getUUID()).founding();
        if (!is.fixed()) {
            Life l = lives.ofOwner(p.getUUID()).stream().filter(x -> x.raised.signed()).findFirst().orElse(null);
            if (l != null && l.raised.calling() != null) days.founding(p.getUUID(), new Founding(Optional.of(l.id), fixes(l.id, l.raised.calling()), false, 0, false));
            return;
        }
        if (FieldDay.of(p.getUUID()) != null) return;
        Vec3 by = by(level, lives, p.getUUID());
        if (by == null) return;
        List<Scratch> all = chalked(p.getUUID());
        // They go wherever the pole does.
        if (all.size() == is.events.size() && all.stream().allMatch(s -> s.level() == level && s.position().distanceTo(by) <= ROUND + 1)) return;
        YardChild on = COMES.get(p.getUUID());
        if (on != null && !on.isRemoved()) return;
        if (is.seen) chalks(level, p.getUUID(), is.events, by);
        else comes(level, p, is, by);
    }

    /** By their pennant, or her plinth till there is one. */
    private static @Nullable Vec3 by(ServerLevel level, Lives lives, UUID owner) {
        Life.Spot yard = lives.yard(owner);
        if (yard == null || yard.dimension() != level.dimension()) return null;
        Vec3 pole = level.getEntitiesOfClass(Pennant.class, new AABB(yard.pos()).inflate(Lives.YARD, Lives.ABOVE, Lives.YARD), e -> e.of(owner)).stream().map(Pennant::position).min(Comparator.comparingDouble(v -> v.distanceToSqr(yard.at()))).orElse(null);
        Life l = first(level.getServer(), owner);
        return pole != null ? pole : l == null || l.home == null || l.home.dimension() != level.dimension() ? yard.at() : l.home.at();
    }

    /** Three bare places round it, or null if there aren't that many. */
    static @Nullable List<Vec3> places(ServerLevel level, Vec3 by, int many) {
        List<Vec3> all = new ArrayList<>(), out = new ArrayList<>();
        BlockPos at = BlockPos.containing(by);
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-6, -1, -6), at.offset(6, 1, 6))) {
            Vec3 v = Vec3.atBottomCenterOf(p);
            double d = v.subtract(by).horizontalDistance();
            if (d < NEAR || d > ROUND || !level.getBlockState(p).isAir() || !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP) || !Hops.stands(level, v)) continue;
            if (level.getEntitiesOfClass(Scratch.class, new AABB(p), s -> !s.fading()).isEmpty()) all.add(v);
        }
        all.sort(Comparator.<Vec3>comparingDouble(v -> v.subtract(by).horizontalDistance()).thenComparingDouble(v -> v.x).thenComparingDouble(v -> v.z));
        for (Vec3 v : all) if (out.size() < many && out.stream().allMatch(o -> o.distanceTo(v) >= APART)) out.add(v);
        return out.size() < many ? null : out;
    }

    private static float faces(Vec3 at, Vec3 by) {
        Vec3 way = by.subtract(at);
        return Math.round((float) Math.toDegrees(Math.atan2(-way.x, way.z)) / 90) * 90;
    }

    /** All three, as they've been since. */
    private static void chalks(ServerLevel level, UUID owner, List<Both> events, Vec3 by) {
        CHALKED.getOrDefault(owner, List.of()).forEach(Scratch::fades);
        List<Vec3> at = places(level, by, events.size());
        if (at == null) {
            CHALKED.remove(owner);
            return;
        }
        List<Scratch> all = new ArrayList<>();
        for (int i = 0; i < events.size(); i++) all.add(Scratch.lasting(level, events.get(i).picture(), at.get(i), faces(at.get(i), by)));
        CHALKED.put(owner, all);
    }

    /** One of the Hill's hops in, and puts them there one by one. */
    private static void comes(ServerLevel level, ServerPlayer p, Founding is, Vec3 by) {
        List<Vec3> at = places(level, by, is.events.size());
        Vec3 edge = at == null ? null : OldFriends.edge(level, by, at.getFirst());
        if (edge == null) return;
        YardChild c = School.HILL.child(level, 0);
        c.snapTo(edge, 0, 0);
        c.livesAt(by);
        level.addFreshEntity(c);
        COMES.put(p.getUUID(), c);
        List<Scratch> all = new ArrayList<>();
        List<Step> steps = new ArrayList<>(List.of(Steps.doing(Acts.WAVE, 24, p.position())));
        for (int i = 0; i < is.events.size(); i++) {
            Vec3 to = at.get(i);
            Both what = is.events.get(i);
            steps.addAll(List.of(Moves.beside(x -> to, 0.8, 1.8), Steps.then(() -> all.add(Scratch.lasting(level, what.picture(), to, faces(to, by)))), Steps.doing(Acts.DRAW, Scratch.DRAWS, to), Steps.doing(Acts.TEACH, 30, to)));
        }
        Runnable off = () -> {
            // Whatever she didn't get to is there the next time anybody looks.
            CHALKED.put(p.getUUID(), all);
            FieldDays days = FieldDays.of(level.getServer());
            days.founding(p.getUUID(), days.sheet(p.getUUID()).founding().whenSeen());
            c.puff(level);
            c.discard();
        };
        steps.add(Steps.then(() -> Gifts.says(p, "founders_chalked")));
        steps.addAll(List.of(Steps.doing(Acts.WAVE, 24, p.position()), Floors.ifCan(edge, 0, 3), Steps.then(off)));
        c.starts(steps, off);
    }
}
