package darktorch.abyss.kin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Something small that flies from one high place to another. */
public abstract class Winged extends Quiet {
    protected @Nullable Vec3 perch;
    private int trying, over;
    private double nearest = Double.MAX_VALUE;
    private @Nullable Vec3 tried;

    protected Winged(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {}

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    /** Where it is and where it means to be, for tests. */
    public String way() {
        return position() + " to " + perch + (perch == null ? "" : " on " + level().getBlockState(BlockPos.containing(perch).below()) + " under " + level().getBlockState(blockPosition().above())) + ", " + trying + (horizontalCollision ? ", against a wall" : "") + (verticalCollision ? ", against a floor" : "");
    }

    /** Is it sitting where it means to? */
    protected boolean settled() {
        return perch != null && position().distanceToSqr(perch) < 0.01;
    }

    /** Goes to its perch and sits down on it. Whether it's there. A perch it gets no nearer to for three seconds isn't one. */
    protected boolean sit(double fast) {
        if (perch == null) return false;
        if (!perch.equals(tried)) {
            fresh();
            tried = perch;
        }
        double d = to(perch, fast);
        if (d >= 0.2) {
            if (d < nearest - 0.25) {
                nearest = d;
                trying = 0;
            } else if (++trying > 60) {
                fresh();
                perch = null;
            }
            return false;
        }
        fresh();
        setDeltaMovement(Vec3.ZERO);
        setPos(perch);
        return true;
    }

    private void fresh() {
        trying = 0;
        nearest = Double.MAX_VALUE;
    }

    /** Flies towards a point and says how far off it still is. */
    protected double to(Vec3 at, double fast) {
        Vec3 way = at.subtract(position());
        double d = way.length();
        if (d < 0.05) return d;
        Vec3 go = way.normalize().scale(Math.min(fast, d * 0.35 + 0.02));
        // It goes over what's in the way, and out from under what's above it.
        if (horizontalCollision) over = 8;
        else if (verticalCollision && !verticalCollisionBelow && way.y > 0) over = -12;
        if (over > 0) {
            over--;
            setDeltaMovement(go.x * 0.4, fast * 0.8, go.z * 0.4);
        } else if (over < 0) {
            over++;
            Vec3 out = new Vec3(getLookAngle().x, 0, getLookAngle().z).normalize().scale(fast);
            setDeltaMovement(out.x, -0.02, out.z);
        } else setDeltaMovement(d < 1.2 ? go : getDeltaMovement().lerp(go, 0.25));
        needsSync = true;
        if (way.horizontalDistance() > 0.3) turn(way, 25);
        return d;
    }

    /** On top of something near a place, the higher the better. */
    protected @Nullable Vec3 somewhere(ServerLevel level, Vec3 near, int least, int wide, int up) {
        return somewhere(level, near, least, wide, up, null);
    }

    /** The same, but where it can see somebody from: under the roof they're under, if they are, rather than on top of it. */
    protected @Nullable Vec3 inSightOf(ServerLevel level, Entity whom, int least, int wide, int up) {
        for (int k = 0; k < 4; k++) {
            Vec3 at = somewhere(level, whom.position(), least, wide, 2 + random.nextInt(up - 1), whom);
            if (at != null) return at;
        }
        return null;
    }

    private @Nullable Vec3 somewhere(ServerLevel level, Vec3 near, int least, int wide, int up, @Nullable Entity seen) {
        Vec3 best = null;
        for (int k = 0; k < 14; k++) {
            int dx = random.nextInt(wide * 2 + 1) - wide, dz = random.nextInt(wide * 2 + 1) - wide;
            if (dx * dx + dz * dz < least * least) continue;
            BlockPos.MutableBlockPos p = BlockPos.containing(near.x + dx, near.y + up, near.z + dz).mutable();
            // Out where nothing moves it would come to a stop in the air, or sit there until somebody came near.
            if (!darktorch.abyss.AbyssRules.ready(level, p) || !level.isPositionEntityTicking(p)) continue;
            for (int down = 0; down < up + 14; down++, p.move(0, -1, 0)) {
                var shape = level.getBlockState(p).getCollisionShape(level, p);
                if (shape.isEmpty()) {
                    if (!level.getFluidState(p).isEmpty()) break;
                    continue;
                }
                if (down == 0 || !level.isEmptyBlock(p.above())) break;
                Vec3 top = new Vec3(p.getX() + 0.5, p.getY() + shape.max(Direction.Axis.Y), p.getZ() + 0.5);
                if ((best == null || top.y > best.y) && (seen == null || sees(level, top, seen))) best = top;
                break;
            }
        }
        return best;
    }

    private boolean sees(ServerLevel level, Vec3 from, Entity whom) {
        return level.clip(new ClipContext(from.add(0, getEyeHeight(), 0), whom.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
    }
}
