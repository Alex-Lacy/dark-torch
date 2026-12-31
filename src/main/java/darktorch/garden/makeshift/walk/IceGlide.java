package darktorch.garden.makeshift.walk;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Acts;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Finds no way round anything: it picks a clear line, pushes off once, and slides until it hits something, runs down, or four seconds are up. */
final class IceGlide extends Walk {
    /** Ticks it crouches, and when in them it kicks. */
    private static final int PUSH = 8, KICK = 6;
    private static final int LONGEST = 80, REST = 10;
    /** Blocks a tick as it pushes off. The ground takes it from there. */
    private static final double SPEED = 0.15, SPENT = 0.022;
    /** How much of the ground's and the air's drag it feels. A knock carries it as far as a push does. */
    private static final double DRAG = 0.04, AIR = 0.05;
    private static final int[] TURNS = {0, 30, -30, 60, -60, 95, -95, 140, -140};

    private @Nullable Vec3 goal, way;
    private int pushing, gliding, rest;

    IceGlide() {
        super(16, 16, 1);
        climbs = 0;
        floats(0.6);
    }

    @Override
    public void begin(Makeshift m) {
        super.begin(m);
        drag(m, DRAG, AIR);
    }

    private static void drag(Makeshift m, double ground, double air) {
        m.getAttribute(Attributes.FRICTION_MODIFIER).setBaseValue(ground);
        m.getAttribute(Attributes.AIR_DRAG_MODIFIER).setBaseValue(air);
    }

    @Override
    public boolean go(Makeshift m, Vec3 to) {
        goal = bound = to;
        return true;
    }

    @Override
    public boolean going(Makeshift m) {
        return goal != null;
    }

    @Override
    public void halt(Makeshift m) {
        goal = null;
        pushing = gliding = 0;
        drag(m, 1, 1);
    }

    @Override
    public void tick(Makeshift m) {
        if (goal == null || Held.still(m)) return;
        Vec3 left = goal.subtract(m.position()).multiply(1, 0, 1), v = m.getDeltaMovement();
        if (pushing > 0) {
            face(m, way.x, way.z, 30);
            if (++pushing == KICK) m.setDeltaMovement(way.x * SPEED, v.y, way.z * SPEED);
            if (pushing > PUSH) {
                pushing = 0;
                gliding = 1;
            }
            return;
        }
        if (gliding > 0) {
            boolean there = left.length() < 0.6 || left.length() < 2 && left.dot(way) < 0;
            if (m.isInWater()) m.setDeltaMovement(way.x * 0.05, v.y, way.z * 0.05);
            if (m.horizontalCollision) m.act(Acts.BUMP);
            else if (!there && ++gliding < LONGEST && m.getDeltaMovement().horizontalDistance() > SPENT) return;
            gliding = 0;
            rest = REST;
            m.setDeltaMovement(0, v.y, 0);
            if (there) goal = null;
            return;
        }
        if (--rest > 0 || !m.onGround() && !m.isInWater()) return;
        way = clear(m, left.normalize());
        pushing = 1;
        m.act(Acts.PUSH);
    }

    /** The clear line nearest to where it wants to go. */
    private static Vec3 clear(Makeshift m, Vec3 want) {
        Vec3 from = m.position().add(0, 0.4, 0);
        for (int turn : TURNS) {
            Vec3 d = want.yRot((float) Math.toRadians(turn));
            if (m.level().clip(new ClipContext(from, from.add(d.scale(1.6)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m)).getType() == HitResult.Type.MISS) return d;
        }
        return want;
    }
}
