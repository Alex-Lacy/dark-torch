package darktorch.garden.makeshift.life;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.Heads;
import darktorch.garden.makeshift.game.Stack;
import darktorch.garden.makeshift.play.Habits;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

/**
 * Sit, and stay. Its owner's empty hand held on it for a second sits it down where it is, facing the way they look, and a hand held on it again
 * gets it up. Sitting, it goes nowhere and wants nothing, but answers a pat or a knock as ever, and sits again wherever that leaves it.
 */
public final class Sitting implements Doing {
    /** How many ticks a hand is held on it. */
    public static final int HELD = 20;
    /** How much further off than a hand reaches it may have got meanwhile, in blocks. */
    private static final double SLIPS = 1;
    /** Degrees a tick it turns back to how it was sat. */
    private static final float TURNS = 12;
    /** Blocks: moved less than this it hasn't moved, on the ground and afloat, and made again it goes back to its very place from no further than this. */
    private static final double MOVED = 0.05, BOBS = 1, NEAR = 3;
    private static final double HOME = 12;
    /** Notes: that this body knows its place, and that it has been got up off it. */
    private static final String SEAT = "seat", OFF = "seat.off";

    // ---- A hand ----

    /** A player says that they have held their empty hand on this for a second. */
    public static void held(ServerPlayer p, int body) {
        Entity e = p.level().getEntity(body);
        if (e instanceof Makeshift m && p.isAlive() && !p.isSpectator() && !p.isShiftKeyDown() && p.getMainHandItem().isEmpty() && p.isWithinEntityInteractionRange(m, SLIPS)) toggles(m, p);
    }

    /** Only its owner's hand does it, and only to one that is whole and not in a game or on its way into their pack. */
    public static boolean may(Makeshift m, ServerPlayer p) {
        if (Crew.member(m) || m.record == null) return false;
        Record r = Records.of(m);
        boolean free = PlayActs.free(m) || m.act() >= LifeActs.WAKE && m.act() <= LifeActs.STANDS_UP;
        return p.getUUID().equals(r.owner) && r.woken && r.size() == 3 && free && !Living.of(m).leaving && !m.headOut() && !Heads.playing(m) && Stack.of(m) == null && !Stack.fallen(m) && !Knocked.sliding(m);
    }

    /** Down, or up again. False if it isn't theirs to say. */
    public static boolean toggles(Makeshift m, ServerPlayer p) {
        if (!may(m, p)) return false;
        if (m.sits()) up(m);
        else down(m, p.getYRot());
        return true;
    }

    /** Sits it down where it is, to face this way. */
    public static void down(Makeshift m, float yaw) {
        Record r = Records.of(m);
        r.sits = true;
        // It has been put somewhere now, and doesn't run after anybody.
        r.settled = true;
        m.sits(true);
        m.sent = null;
        sat(m, r, Mth.wrapDegrees(yaw));
        settles(m);
    }

    public static void up(Makeshift m) {
        gone(server(m), m, Records.of(m));
        m.home = m.position();
        Living.scene(m, LifeActs.STANDS_UP, LifeActs.STANDS_UP_TICKS, null, null);
    }

    /** It sits no more, wherever it is. */
    static void gone(MinecraftServer server, @Nullable Makeshift m, Record r) {
        r.sits = false;
        r.changed();
        Seats.of(server).put(r.id, null);
        if (m == null) return;
        m.sits(false);
        m.notes.remove(SEAT);
        m.notes.remove(OFF);
    }

    private static MinecraftServer server(Makeshift m) {
        return ((ServerLevel) m.level()).getServer();
    }

    private static void settles(Makeshift m) {
        m.notes.remove(OFF);
        Living.scene(m, LifeActs.SITS_DOWN, LifeActs.SITS_DOWN_TICKS, null, null);
    }

    /** This is its place from now on. */
    private static void sat(Makeshift m, Record r, float yaw) {
        Seats.Seat seat = new Seats.Seat(m.position(), yaw);
        m.home = m.position();
        r.home = Bodies.here(m);
        r.changed();
        m.notes.put(SEAT, seat);
        Seats.of(server(m)).put(r.id, seat);
    }

    /** A new body of one that was sitting goes back to just where it sat, unless something is there now. */
    private static Seats.Seat back(Makeshift m, Record r) {
        Seats.Seat seat = Seats.of(server(m)).get(r.id);
        if (seat == null) sat(m, r, m.getYRot());
        else if (seat.at().distanceTo(m.position()) <= NEAR && m.level().noCollision(m, m.getBoundingBox().move(seat.at().subtract(m.position())))) {
            m.snapTo(seat.at().x, seat.at().y, seat.at().z, seat.yaw(), 0);
            m.yBodyRot = m.yHeadRot = seat.yaw();
            m.home = seat.at();
            m.notes.put(SEAT, seat);
        } else sat(m, r, seat.yaw());
        return (Seats.Seat) m.notes.get(SEAT);
    }

    // ---- Every tick ----

    /** Whether one that sits is seen sitting while it does this: not when it is knocked about, trips or spins, or is in a game. */
    public static boolean seated(int act) {
        return act == Acts.NONE || act >= LifeActs.WAKE && act <= LifeActs.SITS_DOWN || act == PlayActs.PAT || act >= PlayActs.SING && act <= PlayActs.STARE || act >= PlayActs.TAPS_BROW && act <= PlayActs.FOUND
                || act >= PlayActs.HABIT && act < PlayActs.GREET && act != PlayActs.HABIT + Habits.SPINS && act != PlayActs.HABIT + Habits.TRIPS
                || act == PlayActs.STRAIGHTENED || act == PlayActs.STRAIGHTENS_ITS_OWN || act == PlayActs.CLASP;
    }

    static void tick(Makeshift m, Record r) {
        if (!m.sits()) return;
        Seats.Seat seat = m.notes.get(SEAT) instanceof Seats.Seat s ? s : back(m, r);
        if (Stack.of(m) != null || m.headOut() || m.sent != null) {
            m.notes.put(OFF, true);
            return;
        }
        // Whatever it was in the middle of when it was sat down, it does no more walking.
        if (m.walk().going(m)) m.walk().halt(m);
        int act = m.act();
        if (!seated(act) || Knocked.sliding(m) || !m.onGround() && !m.isInWater()) {
            if (act != LifeActs.SITS_DOWN) m.notes.put(OFF, true);
            return;
        }
        if (act == Acts.NONE || act == LifeActs.SITS_DOWN || act == LifeActs.SLEEP) turns(m, seat.yaw());
        if (act != Acts.NONE) return;
        if (m.position().distanceTo(seat.at()) > (m.onGround() ? MOVED : BOBS)) sat(m, r, seat.yaw());
        if (m.notes.containsKey(OFF)) {
            settles(m);
            return;
        }
        // Its owner is home again. It waves from where it is.
        ServerPlayer p = Living.owner(m);
        Living l = Living.of(m);
        if (p == null || p.isSpectator() || !l.ownerWasAway || p.distanceTo(m) >= HOME) return;
        l.ownerWasAway = false;
        Living.scene(m, LifeActs.GREET, LifeActs.GREET_TICKS, null, null);
    }

    private static void turns(Makeshift m, float to) {
        if (Mth.degreesDifferenceAbs(m.getYRot(), to) < 0.1f) return;
        float yaw = Mth.approachDegrees(m.getYRot(), to, TURNS);
        m.setYRot(yaw);
        m.yBodyRot = m.yHeadRot = yaw;
    }

    // ---- Nothing else ----

    @Override
    public boolean wants(Makeshift m) {
        return m.sits() && Stack.of(m) == null && !m.headOut();
    }

    @Override
    public void start(Makeshift m) {
        m.walk().halt(m);
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return !wants(m);
    }
}
