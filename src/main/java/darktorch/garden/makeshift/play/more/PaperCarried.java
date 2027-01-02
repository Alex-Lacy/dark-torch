package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Ground;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Two bellies that go along with a knock in their own way, and hand on half of it to the first makeshift they meet. Paper is blown off quicker and
 * about twice as far as another would be, and comes down softly. Dream slides the whole way standing up, asleep, and wakes where it stops.
 */
public final class PaperCarried {
    private PaperCarried() {}

    /** How the makeshift it runs into is knocked: along what way, how hard, by whom, and who began it. */
    public interface Passes {
        void on(Makeshift next, Vec3 way, float strength, @Nullable Makeshift hitter, @Nullable Entity by);
    }

    /** As any knock has it: less than this isn't felt; blocks a tick for being moved at all, for each point of strength, and at most; and when it is spent. */
    private static final float FELT = 0.6f;
    private static final double SPEED = 0.12, SPEED_EACH = 0.06, FASTEST = 0.8, SPENT = 0.025, DOWNHILL = 0.14, UPHILL = 0.1, WET = 0.9;
    /** What it hands on. */
    private static final float HALF = 0.5f;
    /** How much quicker paper goes, how much of the ground's drag it feels, and how fast it falls at most. */
    private static final double BLOWN = 1.4, DRAG = 0.7, SINKS = 0.08;
    /** The names under which knocks keep where a makeshift is going, and how high it has been since it last stood on something. */
    private static final String SLIDE = "slide", HIGHEST = "highest";

    private static final class Carry {
        final Vec3 way;
        final float strength;
        final double began, drag;
        final boolean light;
        final Set<Integer> met = new HashSet<>();
        final @Nullable Entity by;
        final Passes passes;
        double speed, y;
        int t;

        Carry(Vec3 way, float strength, double speed, double drag, boolean light, @Nullable Entity by, Passes passes, double y) {
            this.way = way;
            this.strength = strength;
            this.speed = began = speed;
            this.drag = drag;
            this.light = light;
            this.by = by;
            this.passes = passes;
            this.y = y;
        }

        float left() {
            return (float) (strength * Math.sqrt(Math.min(1, speed / began)));
        }
    }

    public static boolean carried(Makeshift m) {
        return m.notes.get(SLIDE) instanceof Carry;
    }

    /** Paper. */
    public static void blown(Makeshift m, Vec3 way, float strength, @Nullable Makeshift hitter, @Nullable Entity by, Passes passes) {
        carry(m, new Carry(way, strength, speed(strength) * BLOWN, DRAG, true, by, passes, m.getY()), hitter, FamiliesTwo.BLOWN);
    }

    /** Dream. */
    public static void asleep(Makeshift m, Vec3 way, float strength, @Nullable Makeshift hitter, @Nullable Entity by, Passes passes) {
        carry(m, new Carry(way, strength, speed(strength), 1, false, by, passes, m.getY()), hitter, FamiliesTwo.SLID);
    }

    private static double speed(float strength) {
        return Math.min(FASTEST, SPEED + SPEED_EACH * strength);
    }

    private static void carry(Makeshift m, Carry c, @Nullable Makeshift hitter, int act) {
        m.walk().halt(m);
        // Whoever knocked it is still touching it.
        if (hitter != null) c.met.add(hitter.getId());
        PlayActs.play(m, act);
        m.notes.put(SLIDE, c);
    }

    static void tick(Makeshift m) {
        if (!(m.notes.get(SLIDE) instanceof Carry c)) return;
        Held.hold(m, 2);
        if (goes(m, c)) return;
        // Sent back by what it hit, it is on its way again already.
        if (m.notes.get(SLIDE) == c) {
            m.notes.remove(SLIDE);
            FamiliesTwo.moves(m, Vec3.ZERO);
        }
        if (m.act() == FamiliesTwo.BLOWN) m.act(FamiliesTwo.LANDS);
        else if (m.act() == FamiliesTwo.SLID) m.act(FamiliesTwo.WAKES);
        if (m.act() == FamiliesTwo.LANDS || m.act() == FamiliesTwo.WAKES) Held.hold(m, FamiliesTwo.LENGTHS.get(m.act()));
    }

    /** False once it has stopped. */
    private static boolean goes(Makeshift m, Carry c) {
        double dropped = c.y - m.getY();
        c.y = m.getY();
        if (dropped > 0.01) c.speed = Math.min(c.began, c.speed + dropped * DOWNHILL);
        else if (dropped < -0.01) c.speed += dropped * UPHILL;
        if (c.t++ > 0 && m.horizontalCollision) {
            Noise.of(m, Makeshift.BELLY, SoundType::getHitSound, 0.5f, 0.9f);
            return false;
        }
        if (m.isInWater()) {
            if (!c.light && !m.walk().floats) return false;
            c.speed *= WET;
        } else if (m.onGround()) c.speed *= 1 - (1 - Ground.keeps(m.level(), m.position())) * c.drag;
        if (c.light) {
            // Down like a leaf, however far that is.
            if (m.getDeltaMovement().y < -SINKS) m.setDeltaMovement(m.getDeltaMovement().x, -SINKS, m.getDeltaMovement().z);
            m.notes.put(HIGHEST, m.getY());
        }
        if (c.speed < SPENT) return c.light && !m.onGround() && !m.isInWater() && drops(m, c);
        for (Entity e : m.level().getEntities(m, m.getBoundingBox().expandTowards(c.way.scale(c.speed)).inflate(0.03), e -> e instanceof LivingEntity && !e.isSpectator() && !c.met.contains(e.getId()))) {
            Vec3 to = e.position().subtract(m.position()).multiply(1, 0, 1);
            if (to.dot(c.way) <= 0) continue;
            if (e instanceof Makeshift next && c.left() * HALF >= FELT) c.passes.on(next, to.normalize().add(c.way).normalize(), c.left() * HALF, m, c.by);
            return false;
        }
        FamiliesTwo.moves(m, c.way.scale(c.speed));
        return true;
    }

    /** With no wind left in it, straight down. */
    private static boolean drops(Makeshift m, Carry c) {
        c.speed = 0;
        FamiliesTwo.moves(m, Vec3.ZERO);
        return true;
    }
}
