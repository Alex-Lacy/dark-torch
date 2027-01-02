package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.Performs;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.doing.Doing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** What the wants of these marks have in common: they rest between one go and the next, look round seldom, give way to a hand and a knock, and clear up after themselves. */
abstract class MarksOneWant implements Doing {
    /** No go takes longer than anyone can be led. */
    static final int LONGEST = Herds.LONGEST;
    private static final int FIRST = 60;
    /** How far round it looks for dry land. */
    private static final int DRY = 6;
    /** A note: it is to go now, rested or not. Only a command leaves one. */
    static final String NOW = "wants.now";
    /** The note in which Learning keeps when it last began each move, and how many ticks after that it isn't worth setting out any more. */
    private static final String PLAYED = "performed";
    private static final int SOON = 240;

    private final int rest, range;
    private long next;
    boolean over;

    /** Rests this long between goes, and up to so much longer. */
    MarksOneWant(int rest, int range) {
        this.rest = rest;
        this.range = range;
    }

    /** Whether there is anything to be done. Asked seldom enough to be let look about for it. */
    abstract boolean finds(Makeshift m);

    abstract void begin(Makeshift m);

    abstract void does(Makeshift m, int t);

    /** Ticks one go can take. Longer only if nobody is led. */
    int longest() {
        return LONGEST;
    }

    /** Whatever has to be put back. */
    void ends(Makeshift m) {}

    @Override
    public final boolean wants(Makeshift m) {
        long now = m.level().getGameTime();
        if (next == 0) next = now + m.getRandom().nextInt(FIRST);
        // From now on it is counted how long its own moves have waited.
        boolean late = late(m), told = m.notes.containsKey(NOW);
        if (now < next && !told || !PlayActs.idle(m) || Knocked.sliding(m) || m.sits() || m.block(Makeshift.HEAD) == null || !m.onGround() && !m.isInWater() || !told && !Looking.round(m)) return false;
        if (!told && (late || soon(m))) {
            Performs.first(m);
            return false;
        }
        m.notes.remove(NOW);
        return finds(m);
    }

    @Override
    public final void start(Makeshift m) {
        over = false;
        begin(m);
    }

    @Override
    public final void tick(Makeshift m, int t) {
        if (!over) does(m, t);
        // On its feet between one thing and the next, there's room for what has waited long.
        if (!over && m.act() == 0 && late(m)) Performs.within(m);
    }

    @Override
    public final boolean done(Makeshift m, int t) {
        return over || t >= longest() || !PlayActs.free(m) || Knocked.sliding(m) || m.sits();
    }

    @Override
    public final void stop(Makeshift m) {
        ends(m);
        Herds.all(m).forEach(Herds::free);
        m.walk().halt(m);
        if (lasts(m.act())) m.act(0);
        // Its own moves have waited for this.
        if (soon(m)) Performs.first(m);
        next = m.level().getGameTime() + rest + m.getRandom().nextInt(range);
    }

    /** One of these marks' own acts that only ends when it is ended. */
    private static boolean lasts(int act) {
        return MarksOneActs.LENGTHS.getOrDefault(act, 1) == 0;
    }

    /** Goes on with something that lasts, whenever nothing else has hold of it, with room in it for its habit and its moves. */
    static void keeps(Makeshift m, int act) {
        if (m.act() == 0) PlayActs.play(m, act);
        if (m.act() == act) Performs.within(m);
    }

    /** Whether one of its own moves will want playing before a go could be over, so that it had better come first. */
    private static boolean soon(Makeshift m) {
        if (!(m.notes.get(PLAYED) instanceof long[] played)) return false;
        for (Move move : Move.values()) if (move.ownedBy(m) && m.level().getGameTime() - played[move.ordinal()] > SOON) return true;
        return false;
    }

    /** Whether something of its own has waited so long that this had better. */
    static boolean late(Makeshift m) {
        return Learning.late(m);
    }

    /** Where it comes back to when it has been in the water: here, or if it is in the water already, home, or the nearest place that is dry. */
    static Vec3 ashore(Makeshift m) {
        if (!m.isInWater()) return m.position();
        if (m.home != null && Looking.stands(m.level(), Looking.home(m))) return m.home;
        BlockPos here = m.blockPosition(), best = null;
        for (BlockPos p : BlockPos.betweenClosed(here.offset(-DRY, -1, -DRY), here.offset(DRY, 2, DRY))) if ((best == null || p.distSqr(here) < best.distSqr(here)) && Looking.stands(m.level(), p)) best = p.immutable();
        return best == null ? m.position() : Vec3.atBottomCenterOf(best);
    }

    static void turn(Makeshift m, Vec3 way, float most) {
        if (way.horizontalDistanceSqr() < 1.0e-4) return;
        float yaw = Mth.approachDegrees(m.getYRot(), (float) Math.toDegrees(Math.atan2(-way.x, way.z)), most);
        m.setYRot(yaw);
        m.yBodyRot = m.yHeadRot = yaw;
    }

    static Vec3 to(Makeshift m, Vec3 at) {
        return at.subtract(m.position()).multiply(1, 0, 1);
    }

    static void drives(Makeshift m, Vec3 way, double speed) {
        m.setDeltaMovement(way.x * speed, m.getDeltaMovement().y, way.z * speed);
    }

    static void specks(Makeshift m, ParticleOptions of, Vec3 at, int many, double wide, double speed) {
        ((ServerLevel) m.level()).sendParticles(of, at.x, at.y, at.z, many, wide, wide / 3, wide, speed);
    }
}
