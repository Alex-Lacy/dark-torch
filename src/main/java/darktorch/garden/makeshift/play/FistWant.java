package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.doing.Doing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The fist: headbutts the nearest makeshift, or a wall, to hear what it's made of. With neither, it shadow-boxes, which is its signature move. */
public final class FistWant implements Doing {
    /** What a headbutt is worth before the head's own weight. */
    public static final float STRENGTH = 4;
    /** Ticks into the act that it lands. */
    public static final int LANDS = 9;
    private static final double SEES = 9, REACH = 1.0;
    private static final int LONGEST = 260, REST = 70, RANGE = 120;

    private @Nullable Makeshift target;
    private @Nullable BlockPos wall;
    private @Nullable Vec3 from;
    private int winding;
    private boolean over;
    private long next;

    @Override
    public boolean wants(Makeshift m) {
        long now = m.level().getGameTime();
        if (now < next || !PlayActs.idle(m) || Knocked.sliding(m) || m.block(Makeshift.HEAD) == null) return false;
        next = now + 40;
        target = null;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(SEES, 2, SEES), o -> o != m && o.ride().lengthSquared() == 0 && !o.headOut() && PlayActs.free(o) && m.hasLineOfSight(o)))
            if (target == null || o.distanceToSqr(m) < target.distanceToSqr(m)) target = o;
        wall = null;
        if (target == null) wall(m);
        return target != null || wall != null;
    }

    private void wall(Makeshift m) {
        double least = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.withinManhattan(m.blockPosition(), 8)) {
            if (p.getY() != m.blockPosition().getY() || !m.level().getBlockState(p).isCollisionShapeFullBlock(m.level(), p)) continue;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos front = p.relative(d);
                if (!m.level().getBlockState(front).getCollisionShape(m.level(), front).isEmpty() || m.level().getBlockState(front.below()).getCollisionShape(m.level(), front.below()).isEmpty()) continue;
                double far = front.distToCenterSqr(m.position());
                if (far < least) {
                    least = far;
                    wall = p.immutable();
                    from = Vec3.atBottomCenterOf(front).add(d.getStepX() * -0.1, 0, d.getStepZ() * -0.1);
                }
            }
        }
    }

    @Override
    public void start(Makeshift m) {
        winding = 0;
        over = false;
        go(m);
    }

    private void go(Makeshift m) {
        m.walk().go(m, target != null ? target.position() : from);
    }

    @Override
    public void tick(Makeshift m, int t) {
        // On its way there it breaks off for a move of its own that has waited too long.
        if (winding == 0 && Learning.late(m) || Knocked.sliding(m) || !PlayActs.free(m) || target != null && target.isRemoved()) {
            over = true;
            return;
        }
        Vec3 to = target != null ? target.position().subtract(m.position()) : Vec3.atBottomCenterOf(wall).subtract(m.position());
        if (winding > 0) {
            if (++winding == LANDS) lands(m, to);
            if (winding > PlayActs.length(PlayActs.HEADBUTT)) over = true;
            return;
        }
        boolean near = target != null ? to.horizontalDistance() < REACH && Math.abs(to.y) < 0.8 : from.subtract(m.position()).horizontalDistance() < 0.55 || to.horizontalDistance() < 0.95;
        if (near) {
            m.walk().halt(m);
            m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
            Knocked.turn(m, to);
            PlayActs.play(m, PlayActs.HEADBUTT);
            winding = 1;
        } else if (t % 15 == 14) go(m);
    }

    @SuppressWarnings("deprecation")
    private void lands(Makeshift m, Vec3 to) {
        Family head = m.family(Makeshift.HEAD);
        Noise.of(m, Makeshift.HEAD, SoundType::getHitSound, 0.7f, 0.8f);
        if (target == null) {
            // Only the sound of it: the wall is as it was.
            BlockState b = m.level().getBlockState(wall);
            SoundType s = b.getSoundType();
            m.level().playSound(null, wall, s.getBreakSound(), SoundSource.NEUTRAL, 0.9f, s.getPitch() * 0.8f);
            return;
        }
        if (to.horizontalDistance() > REACH + 0.6) return;
        // Two fists wrestle, and the heavier one stands.
        if (target.mark() == Mark.FIST && Knocked.weight(target) > Knocked.weight(m)) Knocked.knock(m, to.reverse(), STRENGTH + target.family(Makeshift.HEAD).weight, target);
        else Knocked.knock(target, to, STRENGTH + head.weight, m);
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return over || t > LONGEST;
    }

    @Override
    public void stop(Makeshift m) {
        m.walk().halt(m);
        next = m.level().getGameTime() + REST + m.getRandom().nextInt(RANGE);
    }
}
