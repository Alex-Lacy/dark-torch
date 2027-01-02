package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Ground;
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

/** A belly of star drifts with a knock: as far as another would slide, but at a third of the speed and for three times as long, and over a gap one block wide. */
public final class StarDrift {
    private StarDrift() {}

    /** How {@code Knocked} sends one off: anything moved at all, for each point of strength, never more than, and too slow to matter. In blocks a tick. */
    private static final double SPEED = 0.12, SPEED_EACH = 0.06, FASTEST = 0.8, SPENT = 0.025;
    private static final float PASSES = 0.8f, FELT = 0.6f;
    private static final double THIRD = 1 / 3.0;
    /** The widest gap it is carried over, from edge to edge of what holds it up, and how fast it goes at least while there is nothing under it. */
    private static final double GAP = 1.7, OVER = 0.05;
    private static final int LONGEST = 300;
    private static final String DRIFT = "drift";

    private static final class Drift {
        final Vec3 way;
        final float strength;
        final double began;
        final Set<Integer> met = new HashSet<>();
        final @Nullable Entity by;
        final FamiliesOneKnocks.Pass pass;
        double speed, empty;
        int t;

        Drift(Vec3 way, float strength, @Nullable Entity by, FamiliesOneKnocks.Pass pass) {
            this.way = way;
            this.strength = strength;
            this.by = by;
            this.pass = pass;
            speed = began = Math.min(FASTEST, SPEED + SPEED_EACH * strength) * THIRD;
        }

        float left() {
            return (float) (strength * Math.sqrt(Math.min(1, speed / began)));
        }
    }

    public static void knocked(Makeshift m, Vec3 way, float strength, @Nullable Makeshift hitter, @Nullable Entity by, FamiliesOneKnocks.Pass pass) {
        Drift d = new Drift(way, strength, by, pass);
        if (hitter != null) d.met.add(hitter.getId());
        m.notes.put(DRIFT, d);
        // Everyone who asks whether it is sliding is told that it is.
        m.notes.put(FamiliesOneFlags.SLIDE, d);
    }

    static void tick(Makeshift m) {
        if (!(m.notes.get(DRIFT) instanceof Drift d)) return;
        Object slides = m.notes.get(FamiliesOneFlags.SLIDE);
        // Knocked again another way, it has let go of this one.
        if (slides != null && slides != d) {
            m.notes.remove(DRIFT);
            return;
        }
        m.notes.put(FamiliesOneFlags.SLIDE, d);
        if (goes(m, d)) return;
        m.notes.remove(DRIFT);
        if (m.notes.get(FamiliesOneFlags.SLIDE) == d) {
            m.notes.remove(FamiliesOneFlags.SLIDE);
            m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
        }
    }

    /** False once it's spent. */
    private static boolean goes(Makeshift m, Drift d) {
        Held.hold(m, 3);
        if (d.t++ > 0 && m.horizontalCollision) {
            Noise.of(m, Makeshift.BELLY, SoundType::getHitSound, 0.5f, 1.4f);
            return false;
        }
        if (d.t > LONGEST) return false;
        boolean held = m.isInWater() || !m.level().noCollision(m, m.getBoundingBox().move(0, -0.3, 0));
        if (m.isInWater()) {
            if (!m.walk().floats) return false;
            d.speed *= Math.pow(0.9, THIRD);
        } else if (held) d.speed *= Math.pow(Ground.keeps(m.level(), m.position()), THIRD);
        if (held) d.empty = 0;
        else {
            d.empty += Math.max(OVER, d.speed);
            d.speed = Math.max(OVER, d.speed);
        }
        if (d.speed < SPENT * THIRD) return false;
        for (Entity e : m.level().getEntities(m, m.getBoundingBox().expandTowards(d.way.scale(d.speed)).inflate(0.03), e -> e instanceof LivingEntity && !e.isSpectator() && !d.met.contains(e.getId()))) {
            Vec3 to = e.position().subtract(m.position()).multiply(1, 0, 1);
            if (to.dot(d.way) <= 0) continue;
            if (!(e instanceof Makeshift next)) return false;
            m.notes.remove(DRIFT);
            m.notes.remove(FamiliesOneFlags.SLIDE);
            m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
            float left = d.left() * PASSES;
            if (left >= FELT) {
                FamiliesOneFlags.give(next, FamiliesOneFlags.on(m));
                d.pass.on(next, to.normalize().add(d.way).normalize(), left, m, d.by);
            }
            // Thrown back or up, it is on its way again already, and that is not this.
            return true;
        }
        // Too wide a gap, and it goes down into it like anyone.
        boolean carried = !held && d.empty <= GAP;
        m.setDeltaMovement(d.way.x * d.speed, carried ? 0 : m.getDeltaMovement().y, d.way.z * d.speed);
        return true;
    }

    static boolean drifts(Makeshift m) {
        return m.notes.containsKey(DRIFT) && PlayActs.ours(m.act());
    }
}
