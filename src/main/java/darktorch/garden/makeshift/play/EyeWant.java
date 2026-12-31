package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.doing.Doing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The eye: keeps the nearest moving thing in sight, and only in sight. It never looks through a block and never looks for blocks. Lose what it
 * watches behind a wall and it goes, by its own feet, to where it can see the place it last saw it. It finds what hides, and two of them stare at
 * each other until one blinks.
 */
final class EyeWant implements Doing {
    private static final double SEES = 16, STARES = 5, FINDS = 1.7;
    private static final int LONGEST = 600, REST = 60, KEEPS = 200, WANDERS = 5;
    private static final String AGAINST = "staring at";

    @Nullable Entity watched;
    @Nullable Vec3 last;
    private long next;
    private int lost, stares, blinks;
    private boolean over;

    @Override
    public boolean wants(Makeshift m) {
        if (m.level().getGameTime() < next || !PlayActs.idle(m) || Knocked.sliding(m)) return false;
        watched = nearest(m);
        return watched != null;
    }

    /** What is in plain sight: a rival eye, then somebody hiding, then whatever moves. */
    static @Nullable Entity nearest(Makeshift m) {
        Entity best = null;
        double least = Double.MAX_VALUE;
        for (LivingEntity e : m.level().getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(SEES), e -> e != m && !e.isSpectator() && !e.isInvisible())) {
            boolean rival = rival(m, e), hides = e instanceof Makeshift o && DarkWant.hiding(o);
            if (!rival && !hides && !moves(e) || !m.hasLineOfSight(e)) continue;
            double far = e.distanceTo(m) - (hides ? 40 : rival ? 20 : 0);
            if (far < least) {
                least = far;
                best = e;
            }
        }
        return best;
    }

    private static boolean moves(Entity e) {
        return e.position().distanceToSqr(e.xo, e.yo, e.zo) > 1.0e-4 || e.getDeltaMovement().horizontalDistance() > 0.01;
    }

    private static boolean rival(Makeshift m, Entity e) {
        return e instanceof Makeshift o && o.mark() == Mark.EYE && e.distanceTo(m) < STARES && (PlayActs.idle(o) || o.notes.get(AGAINST) == m) && !m.notes.containsKey("stared");
    }

    @Override
    public void start(Makeshift m) {
        lost = stares = 0;
        over = false;
        last = watched.getEyePosition();
        if (rival(m, watched)) {
            m.walk().halt(m);
            m.notes.put(AGAINST, watched);
            // Only the one that began it says who blinks first.
            blinks = 70 + m.getRandom().nextInt(90);
        }
    }

    @Override
    public void tick(Makeshift m, int t) {
        if (watched.isRemoved() || Knocked.sliding(m) || !PlayActs.free(m)) {
            over = true;
            return;
        }
        if (m.notes.get(AGAINST) instanceof Makeshift o) {
            stare(m, o);
            return;
        }
        boolean sees = m.hasLineOfSight(watched) && watched.distanceTo(m) < SEES;
        if (sees) {
            lost = 0;
            last = watched.getEyePosition();
            boolean hides = watched instanceof Makeshift o && DarkWant.hiding(o);
            if (hides) {
                if (watched.distanceTo(m) < FINDS) {
                    m.walk().halt(m);
                    Knocked.turn(m, last.subtract(m.position()));
                    DarkWant.found((Makeshift) watched);
                    Records.shared(m, (Makeshift) watched);
                    PlayActs.play(m, PlayActs.FLOURISH);
                    over = true;
                } else if (!m.walk().going(m) && t % 10 == 0) m.walk().go(m, watched.position());
            } else {
                if (m.walk().going(m)) m.walk().halt(m);
                Knocked.turn(m, last.subtract(m.position()));
                m.setXRot((float) -Math.toDegrees(Math.atan2(last.y - m.getEyeY(), Math.max(0.1, last.subtract(m.position()).horizontalDistance()))));
                if (m.act() == 0 && t > 10) PlayActs.play(m, PlayActs.STARE);
            }
            return;
        }
        if (m.act() == PlayActs.STARE) m.act(0);
        if (lost++ % 25 == 8) {
            Vec3 to = from(m, last);
            if (to != null) m.walk().go(m, to);
        }
        if (lost > KEEPS) over = true;
    }

    /** The nearest place it could stand and see that spot from. It knows where it last saw the thing, not where the thing is now. */
    static @Nullable Vec3 from(Makeshift m, Vec3 spot) {
        Vec3 best = null;
        double least = Double.MAX_VALUE;
        BlockPos here = m.blockPosition();
        for (int x = -WANDERS; x <= WANDERS; x++) for (int z = -WANDERS; z <= WANDERS; z++) for (int y = -2; y <= 3; y++) {
            BlockPos p = here.offset(x, y, z);
            if (!m.level().getBlockState(p.below()).isFaceSturdy(m.level(), p.below(), Direction.UP) || !m.level().getBlockState(p).getCollisionShape(m.level(), p).isEmpty()) continue;
            Vec3 at = Vec3.atBottomCenterOf(p);
            double far = at.distanceTo(m.position()) + Math.abs(y);
            if (far < 0.8 || far >= least) continue;
            if (m.level().clip(new ClipContext(at.add(0, m.getEyeHeight(), 0), spot, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m)).getType() != HitResult.Type.MISS) continue;
            best = at;
            least = far;
        }
        return best;
    }

    private void stare(Makeshift m, Makeshift o) {
        if (o.isRemoved() || !PlayActs.free(o) || o.distanceTo(m) > STARES + 1 || !m.hasLineOfSight(o)) {
            over = true;
            return;
        }
        Knocked.turn(m, o.position().subtract(m.position()));
        stares++;
        if (stares % 40 == 1) PlayActs.play(m, PlayActs.STARE);
        if (stares < blinks || o.notes.get(AGAINST) != m) {
            if (stares > 300) over = true;
            return;
        }
        PlayActs.play(m, PlayActs.LOSES);
        Noise.of(m, Makeshift.HEAD, net.minecraft.world.level.block.SoundType::getFallSound, 0.7f, 1);
        PlayActs.play(o, PlayActs.FLOURISH);
        Records.shared(m, o);
        for (Makeshift each : new Makeshift[] {m, o}) {
            each.notes.remove(AGAINST);
            each.notes.put("stared", each.level().getGameTime());
        }
        over = true;
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return over || t > LONGEST || m.notes.containsKey("stared") && watched instanceof Makeshift o && o.mark() == Mark.EYE;
    }

    @Override
    public void stop(Makeshift m) {
        m.notes.remove(AGAINST);
        m.setXRot(0);
        if (m.act() == PlayActs.STARE) m.act(0);
        m.walk().halt(m);
        next = m.level().getGameTime() + REST;
    }

    /** It will stare again in a while. */
    static void tick(Makeshift m) {
        if (m.notes.get("stared") instanceof Long at && m.level().getGameTime() > at + 600) m.notes.remove("stared");
    }
}
