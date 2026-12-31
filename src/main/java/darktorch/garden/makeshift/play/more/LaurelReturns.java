package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import net.minecraft.world.phys.Vec3;

/** A laurel belly is carried off half as far as it might be, as wood is, gets up, and jogs back to the very spot. If it can't get there in time it lets it be. */
public final class LaurelReturns {
    private LaurelReturns() {}

    /** Ticks it has to get back in, and how many times as quick as its feet it goes. */
    public static final int LONGEST = 60;
    private static final double QUICK = 2;
    /** Ticks it takes to get up off its side, and off its face. */
    private static final int UP = 18, UP_OFF_ITS_FACE = 30;
    private static final int HEAVY = 5;
    /** As near as this is there. */
    private static final double THERE = 0.02;
    /** Up at this many blocks a tick, over what is in its way. */
    private static final double CLAMBERS = 0.16;
    private static final String NOTE = "laurel.returns";

    private static final class Return {
        final Vec3 to;
        final float yaw;
        long since;

        Return(Vec3 to, float yaw) {
            this.to = to;
            this.yaw = yaw;
        }
    }

    public static boolean returning(Makeshift m) {
        return m.notes.containsKey(NOTE);
    }

    /** Called before it is moved. Knocked on its way back, it still wants the place it was first knocked from. */
    public static void knocked(Makeshift m) {
        if (!PlayActs.free(m) || m.ride().lengthSquared() > 0) return;
        if (m.notes.get(NOTE) instanceof Return r) r.since = 0;
        else m.notes.put(NOTE, new Return(m.position(), m.yBodyRot));
    }

    static void tick(Makeshift m) {
        if (!(m.notes.get(NOTE) instanceof Return r)) return;
        if (!PlayActs.free(m) || m.headOut() || m.ride().lengthSquared() > 0 || m.sent != null || m.family(Makeshift.BELLY) != Family.LAUREL) {
            ends(m);
            return;
        }
        Held.hold(m, 2);
        if (Knocked.sliding(m)) return;
        long now = m.level().getGameTime();
        if (r.since == 0) {
            boolean down = m.act() == PlayActs.KNOCKED_ON && m.family(Makeshift.HEAD).weight >= HEAVY;
            if ((m.act() == PlayActs.KNOCKED || m.act() == PlayActs.KNOCKED_ON) && m.into(0) < (down ? UP_OFF_ITS_FACE : UP)) return;
            r.since = now;
        }
        Vec3 left = r.to.subtract(m.position());
        double far = left.horizontalDistance();
        if (far < THERE && Math.abs(left.y) < 0.6) {
            m.setYRot(r.yaw);
            m.yBodyRot = m.yHeadRot = r.yaw;
            ends(m);
            return;
        }
        if (now - r.since > LONGEST) {
            ends(m);
            return;
        }
        if (m.act() != FamiliesTwo.RETURNS) m.act(FamiliesTwo.RETURNS);
        Vec3 way = left.multiply(1, 0, 1).normalize();
        if (far > 0.1) Knocked.turn(m, way);
        FamiliesTwo.moves(m, way.scale(Math.min(far, m.walk().pace() * QUICK)));
        if (m.horizontalCollision && left.y > 0.05 && m.walk().climbs >= 1) m.setDeltaMovement(m.getDeltaMovement().x, CLAMBERS, m.getDeltaMovement().z);
    }

    private static void ends(Makeshift m) {
        m.notes.remove(NOTE);
        if (m.act() != FamiliesTwo.RETURNS) return;
        m.act(0);
        FamiliesTwo.moves(m, Vec3.ZERO);
    }
}
