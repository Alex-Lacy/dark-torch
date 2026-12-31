package darktorch.garden.makeshift.walk;

import darktorch.garden.makeshift.Makeshift;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** How a makeshift gets about on one kind of feet: the numbers of its cycle, which its pose is drawn from too, and how it really moves. One for each body. */
public class Walk {
    /** Ticks in a cycle, and pixels it covers. */
    public final int cycle;
    public final float stride;
    /** From here to the end of the cycle it stands still, for as long as it takes to have covered the ground. 1 if it never does. */
    public final float hold;
    /** How high it can get in one go, in blocks. */
    public float climbs = 1;
    /** Whether it stays on top of water, and how much of it is under. What doesn't float walks along the bottom. */
    public boolean floats;
    public double draws;
    /** Blocks a tick, straight up a wall it can climb. */
    protected double clambers = 0.12;
    /** Where it was last told to go. */
    protected @Nullable Vec3 bound;

    public Walk(int cycle, float stride, float hold) {
        this.cycle = cycle;
        this.stride = stride;
        this.hold = hold;
    }

    Walk floats(double draws) {
        floats = true;
        this.draws = draws;
        return this;
    }

    Walk clambers(double speed) {
        clambers = speed;
        return this;
    }

    /** Blocks a tick, at its own pace. */
    public double pace() {
        return stride / 16.0 / cycle;
    }

    /** It has just been given these feet. */
    public void begin(Makeshift m) {
        ((Feet) m.getNavigation()).shod(this);
    }

    /** Sets off for a place. False if it can see no way there at all. */
    public boolean go(Makeshift m, Vec3 to) {
        bound = to;
        return m.getNavigation().moveTo(m.getNavigation().createPath(BlockPos.containing(to), 0), 1);
    }

    public boolean going(Makeshift m) {
        return !m.getNavigation().isDone();
    }

    /** Where it is on its way to, or null if it isn't going anywhere. */
    public @Nullable Vec3 bound(Makeshift m) {
        return going(m) ? bound : null;
    }

    /** How high it can get in one go off this. */
    public double climbsOff(BlockState under) {
        return climbs;
    }

    public void halt(Makeshift m) {
        m.getNavigation().stop();
    }

    /** Every tick, on the server, whether or not it's going anywhere. */
    public void tick(Makeshift m) {}

    /** One tick towards the next place on its way. */
    protected void step(Makeshift m, Vec3 to) {
        if (Held.still(m)) return;
        double dx = to.x - m.getX(), dz = to.z - m.getZ(), far = Math.sqrt(dx * dx + dz * dz);
        Vec3 v = m.getDeltaMovement();
        // Knocked, it goes where it was knocked until that's spent.
        if (far < 0.02 || v.horizontalDistance() > pace() * 1.6 + 0.05) return;
        if (!face(m, dx, dz, 15)) return;
        m.setSpeed((float) pace());
        double go = Math.min(pace(), far), y = v.y;
        if (climbs >= 1 && m.horizontalCollision && to.y - m.getY() > 0.05) y = clambers;
        m.setDeltaMovement(dx / far * go, y, dz / far * go);
    }

    /** Turns that way. True once it's near enough to set off. */
    protected static boolean face(Makeshift m, double dx, double dz, float most) {
        float want = (float) Math.toDegrees(Math.atan2(-dx, dz)), yaw = Mth.approachDegrees(m.getYRot(), want, most);
        m.setYRot(yaw);
        m.yBodyRot = m.yHeadRot = yaw;
        return Math.abs(Mth.wrapDegrees(want - yaw)) < 50;
    }
}
