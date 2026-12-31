package darktorch.garden.goat;

import darktorch.abyss.AbyssMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Which goats have a body just now, and where. Nothing here is saved: after a restart it starts from nothing, and so do the bodies.
 * A goat has one body at most, because a body this doesn't know removes itself ({@link Kid#tick}).
 */
final class Views {
    /** Ticks between one look round and the next. */
    static final int EVERY = 10;
    /** Blocks: how near a player brings a goat out at home, how far they all have to be for it to go, the same for a camp, and how far it may stray before it's put back. */
    static final int HOME_COMES = 48, HOME_GOES = 64, CAMP_COMES = 16, CAMP_GOES = 48, STRAYS = 24;
    /** Goats to a camp, at most. */
    static final int TO_A_CAMP = 2;
    /** And as many more with the bell on. */
    private static final int GUESTS = 3;
    /** Ticks an owner has to stand still before their goats come to them. */
    static final int RESTS = 100;

    /** Bodies to a world, at most. */
    static final int MOST = 24;
    /** Blocks: how much nearer to a player one has to be than another to take its place, so that two don't take turns at it. */
    private static final int NEARER = 4;
    /** Farther than any body is from a player. */
    private static final int LAST = 10000;

    /** GOING is the end of a sending: it lives in the Abyss already, and is on its way out of sight. */
    enum Why { HOME, OWNER, CAMP, MET, GOING }

    /** A body, and the spot it was put at: the post, the camp's lamp, or where its owner stood. */
    record Body(Kid kid, ServerLevel level, BlockPos anchor, Why why) {
        boolean stands() {
            return kid.isAlive() && !kid.isRemoved() && kid.level() == level && level.getEntity(kid.getUUID()) == kid;
        }
    }

    /** Somebody down in the Abyss: where they've stood still and since when, and whether their goats have met them this time. */
    private static final class Dive {
        Vec3 at = Vec3.ZERO;
        long since;
        /** Somebody has come at this rest. The next comes at another. */
        boolean rested;
        final java.util.Set<UUID> met = new java.util.HashSet<>();
        /** Those that have had their try at a trial. */
        final java.util.Set<UUID> tried = new java.util.HashSet<>();
        /** Those that have licked on this dive, whatever body they had. */
        final java.util.Set<UUID> licked = new java.util.HashSet<>();
        /** Floors whose old goat they have beaten. It has gone, for them, until they come down again. */
        final java.util.Set<Integer> beaten = new java.util.HashSet<>();
        /** One that's on its way from somebody else's camp. */
        @Nullable UUID coming;
    }

    private final Fold fold;
    private final Map<UUID, Body> bodies = new HashMap<>();
    private final Map<UUID, Dive> dives = new HashMap<>();

    final Knots knots;
    /** Goats that nobody's to see yet, and until which tick. */
    private final Map<UUID, Integer> later = new HashMap<>();

    void later(UUID goat, int tick) {
        later.put(goat, tick);
    }

    void now(UUID goat) {
        later.remove(goat);
    }

    Views(Fold fold) {
        this.fold = fold;
        knots = new Knots(fold, this);
    }

    @Nullable Body body(UUID goat) {
        return bodies.get(goat);
    }

    @Nullable Kid kid(UUID goat) {
        Body b = bodies.get(goat);
        return b == null ? null : b.kid;
    }

    boolean isBody(Kid kid) {
        Body b = kid.of() == null ? null : bodies.get(kid.of());
        return b != null && b.kid == kid;
    }

    /** Takes a goat's body away, if it has one. */
    void gone(UUID goat) {
        Body b = bodies.remove(goat);
        if (b != null && !b.kid.isRemoved()) b.kid.discard();
    }

    /** It has a post now. If it's near it hops there; if not it's there when somebody is. */
    void tied(GoatRecord g, ServerLevel level) {
        Body b = bodies.get(g.id);
        if (b == null || !g.home()) return;
        if (b.level == level && b.kid.position().closerThan(Vec3.atCenterOf(g.post.pos()), STRAYS)) bodies.put(g.id, new Body(b.kid, level, g.post.pos(), Why.HOME));
        else gone(g.id);
    }

    /** It has no post now, and goes after its owner from where it is. */
    void untied(GoatRecord g) {
        Body b = bodies.get(g.id);
        if (b != null && g.home()) bodies.put(g.id, new Body(b.kid, b.level, b.anchor, Why.OWNER));
    }

    /** It pronks in from out of sight, up to its owner. */
    void enters(GoatRecord g, ServerPlayer p) {
        gone(g.id);
        GlobalPos post = place(g);
        if (post == null || post.dimension() != p.level().dimension() || !p.position().closerThan(Vec3.atCenterOf(post.pos()), STRAYS - Idle.BEHIND)) return;
        Vec3 at = unseen(p.level(), p, Idle.BEHIND);
        if (at != null && comes(g, p.level(), post.pos(), at, Why.HOME)) bodies.get(g.id).kid.idle.arrives();
    }

    /** It's sent. Its record is on that floor at once; its body has a last lap to do. */
    void goes(GoatRecord g, int floor) {
        Body b = bodies.remove(g.id);
        fold.send(g, floor);
        if (b == null) return;
        bodies.put(g.id, new Body(b.kid, b.level, b.anchor, Why.GOING));
        b.kid.idle.leaves(true);
    }

    /** It goes off out of sight, and stays wherever its record says. */
    void bounds(GoatRecord g) {
        Body b = bodies.get(g.id);
        if (b == null || b.why == Why.GOING) return;
        Follow.stops(b.kid);
        bodies.put(g.id, new Body(b.kid, b.level, b.anchor, Why.GOING));
        b.kid.idle.leaves(false);
    }

    /** One look round: who shouldn't be seen goes first, and then whoever should be comes. */
    void pass(MinecraftServer server) {
        for (UUID id : List.copyOf(bodies.keySet())) if (!stays(bodies.get(id), fold.get(id))) gone(id);
        for (GoatRecord g : fold.goats()) {
            if (!g.home() || bodies.containsKey(g.id) || g.old && g.post == null || !shows(g) || server.getTickCount() < later.getOrDefault(g.id, 0)) continue;
            GlobalPos spot = place(g);
            if (spot != null) {
                ServerLevel level = server.getLevel(spot.dimension());
                if (level != null && near(level, spot.pos(), HOME_COMES)) comes(g, level, spot.pos(), Why.HOME);
            } else if (server.getPlayerList().getPlayer(g.owner) instanceof ServerPlayer p && p.level().dimension() == Level.OVERWORLD && !p.isSpectator() && p.isAlive() && unseen(p.level(), p, Idle.BEHIND) instanceof Vec3 at)
                comes(g, p.level(), BlockPos.containing(at), at, Why.OWNER);
        }
        knots.pass(server);
        dives.keySet().removeIf(id -> server.getPlayerList().getPlayer(id) == null);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) dives(p);
    }

    /** At home, one with the bell on is only seen if its owner has picked it to stand there. */
    private static boolean shows(GoatRecord g) {
        return !g.family.belled || g.family.stands;
    }

    private boolean stays(Body b, @Nullable GoatRecord g) {
        if (g == null || !b.stands()) return false;
        // One that has gone out of the land that's running would hang there and never be gone.
        if (b.why == Why.GOING) return (g.old || !g.home() || !shows(g)) && !b.kid.idle.left() && b.level.isPositionEntityTicking(b.kid.blockPosition());
        if (b.why == Why.CAMP || b.why == Why.MET ? g.home() : !g.home() || !shows(g)) return false;
        if (b.why == Why.OWNER) return place(g) == null && b.level.getServer().getPlayerList().getPlayer(g.owner) instanceof ServerPlayer p && p.level() == b.level;
        if (b.why == Why.HOME && !(place(g) instanceof GlobalPos at && at.pos().equals(b.anchor) && at.dimension() == b.level.dimension())) return false;
        if (!near(b.level, b.anchor, b.why == Why.HOME ? HOME_GOES : CAMP_GOES)) return false;
        // Fallen a long way off, it's put back.
        if (b.kid.position().distanceToSqr(Vec3.atBottomCenterOf(b.anchor)) > STRAYS * STRAYS) b.kid.putAt(spot(b.level, b.anchor));
        return true;
    }

    /** Where it belongs while it's at home, or null if it goes about with its owner. */
    private static @Nullable GlobalPos place(GoatRecord g) {
        return g.waits != null ? g.waits : g.post;
    }

    /** The post, lamp or resting place its body keeps to, or null. */
    @Nullable BlockPos anchor(Kid kid) {
        Body b = kid.of() == null ? null : bodies.get(kid.of());
        return b == null ? null : b.anchor;
    }

    /** Somewhere to stand about so far from somebody, behind their back, or null. */
    static @Nullable Vec3 unseen(ServerLevel level, ServerPlayer p, int far) {
        var r = level.getRandom();
        for (int tries = 0; tries < 24; tries++) {
            double a = (p.getYRot() + 180 + (r.nextDouble() - 0.5) * 140) * Math.PI / 180;
            Vec3 at = ground(level, BlockPos.containing(p.getX() - Math.sin(a) * far, p.getY() + 4, p.getZ() + Math.cos(a) * far), 9);
            if (at != null) return at;
        }
        return null;
    }

    /** The first place to stand going down from here, or null. */
    private static @Nullable Vec3 ground(ServerLevel level, BlockPos at, int down) {
        for (int k = 0; k < down; k++, at = at.below())
            if (level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP) && level.getBlockState(at).getCollisionShape(level, at).isEmpty() && level.getFluidState(at).isEmpty()
                    && level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty()) return Vec3.atBottomCenterOf(at);
        return null;
    }

    /** Whether one of somebody's goats has licked since they went down. */
    boolean licked(ServerPlayer p, UUID goat) {
        return dives.get(p.getUUID()) instanceof Dive d && d.licked.contains(goat);
    }

    void licks(ServerPlayer p, UUID goat) {
        dives.computeIfAbsent(p.getUUID(), k -> new Dive()).licked.add(goat);
    }

    /** One of somebody's goats has a try at the trial of a camp: once while they're down there. False if it has had it. */
    boolean tries(ServerPlayer p, UUID goat) {
        return dives.computeIfAbsent(p.getUUID(), k -> new Dive()).tried.add(goat);
    }

    /** It came to nothing, and doesn't count. */
    void untries(ServerPlayer p, UUID goat) {
        if (dives.get(p.getUUID()) instanceof Dive d) d.tried.remove(goat);
    }

    void beaten(ServerPlayer p, int floor) {
        dives.computeIfAbsent(p.getUUID(), k -> new Dive()).beaten.add(floor);
    }

    private void dives(ServerPlayer p) {
        if (p.isSpectator() || !p.isAlive()) return;
        ServerLevel level = p.level();
        int floor = Floors.at(level, p.position());
        if (floor == Floors.NONE) {
            dives.remove(p.getUUID());
            return;
        }
        Dive d = dives.computeIfAbsent(p.getUUID(), k -> new Dive());
        if (floor == AbyssMap.KETER) return;
        long now = level.getGameTime();
        if (!p.onGround() || p.position().distanceToSqr(d.at) > 0.01) {
            d.at = p.position();
            d.since = now;
            d.rested = false;
            d.coming = null;
        } else if (!d.rested && now - d.since >= RESTS) meets(p, d);
        BlockPos lamp = Floors.lamp(level, p.position(), CAMP_COMES);
        if (lamp != null) camp(p, level, floor, lamp, d.beaten.contains(floor));
    }

    /** Once in a dive each of an owner's goats comes to them, one to a rest, wherever below Keter they've stopped. */
    private void meets(ServerPlayer p, Dive d) {
        for (GoatRecord g : fold.young(p.getUUID())) {
            if (g.home() || d.met.contains(g.id)) continue;
            Body b = bodies.get(g.id);
            // One that's here already has met them.
            if (b != null && b.why != Why.GOING && b.level == p.level() && b.kid.distanceTo(p) <= CAMP_COMES) {
                d.met.add(g.id);
                continue;
            }
            // It leaves whoever it was with, for its owner comes first: off it goes from there, and then it comes here.
            if (b != null) {
                d.coming = g.id;
                bounds(g);
                return;
            }
            d.met.add(g.id);
            d.coming = null;
            d.rested = true;
            Vec3 at = unseen(p.level(), p, Idle.BEHIND - 3);
            if (at == null) at = spot(p.level(), p.blockPosition());
            if (comes(g, p.level(), p.blockPosition(), at, Why.MET)) bodies.get(g.id).kid.idle.arrives();
            return;
        }
    }

    private void camp(ServerPlayer p, ServerLevel level, int floor, BlockPos lamp, boolean beaten) {
        GoatRecord elder = Elders.of(fold, floor);
        if (elder != null && at(elder.id, level, lamp) instanceof Kid old) for (Body b : List.copyOf(bodies.values())) if (b.why != Why.GOING && at(b.kid.of(), level, lamp) != null) Elders.meets(fold, b.kid, old);
        guests(p, level, floor, lamp);
        // Guests aren't counted.
        long here = bodies.values().stream().filter(b -> b.level == level && !(fold.get(b.kid.of()) instanceof GoatRecord g && g.fixed()) && b.kid.position().closerThan(Vec3.atCenterOf(lamp), CAMP_COMES)).count();
        if (here >= TO_A_CAMP) return;
        List<GoatRecord> could = new ArrayList<>(fold.goats().stream().filter(g -> !g.old && !g.fixed() && g.floor == floor && !bodies.containsKey(g.id) && dives.values().stream().noneMatch(d -> g.id.equals(d.coming))).toList());
        // Anybody's may come, but the player's own first.
        Collections.shuffle(could);
        could.sort(java.util.Comparator.comparing(g -> !g.owner.equals(p.getUUID())));
        // Then the old one that lives here, and then anybody else's.
        int own = (int) could.stream().filter(g -> g.owner.equals(p.getUUID())).count();
        if (elder != null && !beaten && own + here < TO_A_CAMP && !bodies.containsKey(elder.id) && Elders.lays(fold, elder, level, lamp)) could.add(own, elder);
        for (GoatRecord g : could) if (here < TO_A_CAMP && comes(g, level, lamp, Why.CAMP)) here++;
    }

    /** Those with the bell on that were sent to this floor stand by its old goat, whoever's they are: the player's own first. */
    private void guests(ServerPlayer p, ServerLevel level, int floor, BlockPos lamp) {
        List<GoatRecord> all = new ArrayList<>(fold.goats().stream().filter(g -> g.fixed() && g.floor == floor).toList());
        long here = all.stream().filter(g -> at(g.id, level, lamp) != null).count();
        all.sort(java.util.Comparator.comparing(g -> !g.owner.equals(p.getUUID())));
        for (GoatRecord g : all) if (here < GUESTS && !bodies.containsKey(g.id) && comes(g, level, lamp, Why.CAMP)) here++;
    }

    /** Its body, if that's at this camp and staying. */
    private @Nullable Kid at(UUID goat, ServerLevel level, BlockPos lamp) {
        Body b = bodies.get(goat);
        return b != null && b.why != Why.GOING && b.stands() && b.level == level && b.kid.position().closerThan(Vec3.atCenterOf(lamp), CAMP_COMES) ? b.kid : null;
    }

    private boolean comes(GoatRecord g, ServerLevel level, BlockPos anchor, Why why) {
        // One that waits is just where it was said to be.
        return comes(g, level, anchor, why == Why.HOME && g.waits != null ? Vec3.atBottomCenterOf(anchor) : spot(level, anchor), why);
    }

    private boolean comes(GoatRecord g, ServerLevel level, BlockPos anchor, Vec3 at, Why why) {
        if (bodies.containsKey(g.id) || !level.isPositionEntityTicking(anchor) || !room(g, level, at)) return false;
        Kid kid = Scapegoats.KID.get().create(level, EntitySpawnReason.EVENT);
        if (kid == null) return false;
        kid.snapTo(at.x, at.y, at.z, level.getRandom().nextFloat() * 360, 0);
        kid.wears(g);
        // Known before it's added, or its first tick would send it away.
        bodies.put(g.id, new Body(kid, level, anchor, why));
        if (level.addFreshEntity(kid)) return true;
        bodies.remove(g.id);
        return false;
    }

    /** True if there's room in this world for one more body, there. When it's full, whoever comes last by {@link #turn} gives up its own to one that comes well before it. */
    private boolean room(GoatRecord g, ServerLevel level, Vec3 at) {
        List<Body> here = bodies.values().stream().filter(b -> b.level == level).toList();
        if (here.size() < MOST) return true;
        UUID last = null;
        double most = turn(g, level, at) + NEARER;
        for (Body b : here) {
            GoatRecord other = fold.get(b.kid.of());
            // Nobody's game is broken off for this.
            if (other == null || b.kid.heldBy() != null) continue;
            double turn = turn(other, level, b.kid.position());
            if (turn <= most) continue;
            most = turn;
            last = other.id;
        }
        if (last == null) return false;
        gone(last);
        return true;
    }

    /** Whose turn it is to have a body when there isn't one for everybody: the least comes first. Those with the bell on come after everybody else, and otherwise it's how far the nearest player is. */
    private static double turn(GoatRecord g, ServerLevel level, Vec3 at) {
        double least = Double.MAX_VALUE;
        for (ServerPlayer p : level.players()) if (!p.isSpectator()) least = Math.min(least, p.position().distanceToSqr(at));
        return Math.sqrt(least) + (g.family.belled ? LAST : 0);
    }

    private static boolean near(ServerLevel level, BlockPos at, int within) {
        if (!level.isPositionEntityTicking(at)) return false;
        for (ServerPlayer p : level.players()) if (!p.isSpectator() && p.position().closerThan(Vec3.atBottomCenterOf(at), within)) return true;
        return false;
    }

    /** Somewhere to stand two to four blocks off, or the very place if there's nowhere. */
    private static Vec3 spot(ServerLevel level, BlockPos anchor) {
        var r = level.getRandom();
        for (int tries = 0; tries < 24; tries++) {
            double a = r.nextDouble() * Math.PI * 2, d = 2 + r.nextDouble() * 2;
            Vec3 at = ground(level, anchor.offset((int) Math.round(Math.cos(a) * d), 2, (int) Math.round(Math.sin(a) * d)), 5);
            if (at != null) return at;
        }
        return Vec3.atBottomCenterOf(anchor);
    }
}
