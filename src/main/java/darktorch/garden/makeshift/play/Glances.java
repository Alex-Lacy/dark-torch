package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.game.ThrownHead;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Standing about, it turns its head after the nearest thing that moves. Only its head and its dots go: it stays where it is. */
public final class Glances {
    private Glances() {}

    private static final double SEES = 8;
    /** How far round it can turn its head, and how far round something can be and still catch its eye, in degrees. */
    private static final float TURNS = 55, NOTICES = 110;
    /** Ticks between looking for something nearer, and how long it goes on looking once a thing has stopped. */
    private static final int LOOKS = 8, LINGERS = 30;
    private static final float QUICK = 14, UP = 35;
    private static final String AT = "glancing";

    private record Glance(Entity at, long until) {}

    /** What it is looking after, if anything. */
    public static @Nullable Entity at(Makeshift m) {
        return m.notes.get(AT) instanceof Glance g ? g.at : null;
    }

    public static boolean moves(Entity e) {
        // How far it really went last tick. Where it was says nothing of what is moved between ticks, as players are.
        return e.getKnownSpeed().lengthSqr() > 1.0e-4 || !(e instanceof Player) && e.getDeltaMovement().horizontalDistance() > 0.01;
    }

    /** What a makeshift takes any notice of: whoever is alive, and a head in the air. Never a thing lying about. */
    public static boolean minds(Entity e) {
        return (e instanceof LivingEntity || e instanceof ThrownHead) && !e.isSpectator() && !e.isInvisible();
    }

    private static float round(Makeshift m, Vec3 to) {
        return Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(m.getX() - to.x, to.z - m.getZ())) - m.yBodyRot);
    }

    public static void tick(Makeshift m) {
        if (!PlayActs.idle(m) || Knocked.sliding(m) || m.walk().going(m)) {
            m.notes.remove(AT);
            return;
        }
        long now = m.level().getGameTime();
        if ((m.tickCount + m.getId()) % LOOKS == 0) {
            Entity nearest = null;
            for (Entity e : m.level().getEntities(m, m.getBoundingBox().inflate(SEES, SEES / 2, SEES), e -> minds(e) && moves(e)))
                if ((nearest == null || e.distanceToSqr(m) < nearest.distanceToSqr(m)) && Math.abs(round(m, e.position())) < NOTICES && m.hasLineOfSight(e)) nearest = e;
            if (nearest != null) m.notes.put(AT, new Glance(nearest, now + LINGERS));
        }
        if (!(m.notes.get(AT) instanceof Glance g)) return;
        if (now > g.until || g.at.isRemoved() || g.at.distanceTo(m) > SEES + 2) {
            m.notes.remove(AT);
            return;
        }
        look(m, g.at.getEyePosition(), TURNS);
    }

    /** Turns its head that way, and no further round than this. */
    public static void look(Makeshift m, Vec3 to, float most) {
        float yaw = (m.yBodyRot + Math.clamp(round(m, to), -most, most)) * Mth.DEG_TO_RAD;
        double far = Math.max(0.5, to.subtract(m.position()).horizontalDistance());
        m.getLookControl().setLookAt(m.getX() - Mth.sin(yaw) * far, to.y, m.getZ() + Mth.cos(yaw) * far, QUICK, UP);
    }
}
