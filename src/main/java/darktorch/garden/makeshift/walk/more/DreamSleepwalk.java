package darktorch.garden.makeshift.walk.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.walk.Held;
import darktorch.garden.makeshift.walk.Walk;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Dream: walks in its sleep. It veers to one side and then the other on its way, and a pixel short of anybody it stops, as sleepwalkers do,
 * before it goes on.
 */
public final class DreamSleepwalk extends Walk {
    private static final double DRAWS = 0.35;
    /** How far it veers, in degrees, and how many ticks there and back take: three cycles. */
    private static final float VEERS = 15;
    private static final int VEERING = 66;
    /** This near the next place on its way it goes straight there, so that it never misses it. */
    private static final double STRAIGHT = 0.65;
    /** How far short of somebody it stops, how long for, and how long before it would again. */
    private static final double SHORT = 1 / 16.0;
    private static final int STANDS = 30, GOES_ON = 80;

    private int veering;
    private long stopped = -GOES_ON - STANDS;

    public DreamSleepwalk() {
        super(22, 15.84f, 0.8f);
        floats = true;
        draws = DRAWS;
    }

    @Override
    protected void step(Makeshift m, Vec3 to) {
        if (Held.still(m)) return;
        long now = m.level().getGameTime();
        Vec3 left = to.subtract(m.position());
        if (now - stopped > STANDS + GOES_ON && somebody(m, left)) stopped = now;
        if (now - stopped <= STANDS) {
            // Its speed would go on creeping it forward.
            m.setSpeed(0);
            m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
            return;
        }
        veering = (veering + 1) % VEERING;
        if (left.horizontalDistance() > STRAIGHT) to = m.position().add(left.yRot((float) Math.toRadians(VEERS) * Mth.sin(veering * Mth.TWO_PI / VEERING)));
        super.step(m, to);
    }

    /** Whether the next tick would bring it closer than that to anybody in front of it whom it isn't already touching. */
    private boolean somebody(Makeshift m, Vec3 left) {
        if (left.horizontalDistance() < 0.02) return false;
        Vec3 way = left.multiply(1, 0, 1).normalize();
        AABB box = m.getBoundingBox();
        return !m.level().getEntitiesOfClass(LivingEntity.class, box.expandTowards(way.scale(SHORT + pace())),
                e -> e != m && !e.isSpectator() && !e.getBoundingBox().intersects(box) && e.position().subtract(m.position()).dot(way) > 0).isEmpty();
    }
}
