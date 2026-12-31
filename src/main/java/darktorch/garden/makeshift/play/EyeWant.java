package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.doing.Doing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The eye: keeps the nearest moving thing in sight, and only in sight. It never looks through a block and never looks for blocks. Lose what it
 * watches round a corner and it leans out to look, and if that's no good it goes, by its own feet, to where it can see the place it last saw it. It finds what hides, and two of them stare at
 * each other until one blinks.
 */
public final class EyeWant implements Doing {
    private static final double SEES = 16, STARES = 5, FINDS = 1.7;
    private static final int LONGEST = 600, REST = 60, KEEPS = 200, WANDERS = 5;
    /** Ticks after losing sight of a thing that it leans, how long it looks and sees nothing, and how long it stays there if it does see it. */
    private static final int LEANS = 6, NOTHING = 24, SOMETHING = 90;
    /** How far to the side its dots go when it leans, in blocks, and how much lower. */
    private static final double OUT = 0.6, LOWER = 0.12;
    private static final String AGAINST = "staring at";

    @Nullable Entity watched;
    @Nullable Vec3 last;
    private long next;
    private int lost, stares, blinks;
    /** Which way it is leaning, 1 to its left and -1 to its right, how long it has been, and whether it has tried that since it last saw the thing. */
    private int leaning, leant;
    private boolean tried;
    private boolean over;

    @Override
    public boolean wants(Makeshift m) {
        if (m.level().getGameTime() < next || !PlayActs.idle(m) || Knocked.sliding(m)) return false;
        watched = nearest(m);
        return watched != null;
    }

    /** What is in plain sight: a rival eye, then somebody hiding, then whatever moves. */
    public static @Nullable Entity nearest(Makeshift m) {
        Entity best = null;
        double least = Double.MAX_VALUE;
        for (Entity e : m.level().getEntities(m, m.getBoundingBox().inflate(SEES), Glances::minds)) {
            boolean rival = rival(m, e), hides = e instanceof Makeshift o && DarkWant.hiding(o);
            if (!rival && !hides && !Glances.moves(e) || !m.hasLineOfSight(e)) continue;
            double far = e.distanceTo(m) - (hides ? 40 : rival ? 20 : 0);
            if (far < least) {
                least = far;
                best = e;
            }
        }
        return best;
    }

    private static boolean rival(Makeshift m, Entity e) {
        return e instanceof Makeshift o && o.mark() == Mark.EYE && e.distanceTo(m) < STARES && (PlayActs.idle(o) || o.notes.get(AGAINST) == m) && !m.notes.containsKey("stared");
    }

    @Override
    public void start(Makeshift m) {
        lost = stares = leaning = leant = 0;
        over = tried = false;
        last = watched.getEyePosition();
        if (rival(m, watched)) {
            m.walk().halt(m);
            m.notes.put(AGAINST, watched);
            // How long it can go without blinking.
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
        boolean near = watched.distanceTo(m) < SEES, sees = near && m.hasLineOfSight(watched);
        if (sees) {
            lost = 0;
            tried = false;
            upright(m);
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
                Glances.look(m, last, 0);
                if (m.act() == 0 && t > 10) PlayActs.play(m, PlayActs.STARE);
                Performs.within(m);
            }
            return;
        }
        if (Learning.performing(m)) return;
        if (m.act() == PlayActs.STARE) m.act(0);
        if (leaning != 0) {
            boolean found = near && leansTo(m, leaning, watched.getEyePosition());
            if (found) last = watched.getEyePosition();
            if (++leant < (found ? SOMETHING : NOTHING) && (m.act() == PlayActs.LEANS_LEFT || m.act() == PlayActs.LEANS_RIGHT)) return;
            upright(m);
        }
        if (lost == LEANS && !tried) {
            leans(m);
            return;
        }
        if (lost++ % 25 == LEANS + 2) {
            Vec3 to = from(m, last);
            if (to != null) m.walk().go(m, to);
        }
        if (lost > KEEPS) over = true;
    }

    /** Stops, and leans out whichever way shows it where the thing went. */
    private void leans(Makeshift m) {
        tried = true;
        leant = 0;
        m.walk().halt(m);
        Knocked.turn(m, last.subtract(m.position()));
        if (leansTo(m, 1, last)) leaning = 1;
        else if (leansTo(m, -1, last)) leaning = -1;
        else {
            // Neither does, so towards where it will have to go.
            Vec3 to = from(m, last);
            leaning = to != null && to.subtract(m.position()).dot(left(m)) < 0 ? -1 : 1;
        }
        PlayActs.play(m, leaning > 0 ? PlayActs.LEANS_LEFT : PlayActs.LEANS_RIGHT);
    }

    private void upright(Makeshift m) {
        leaning = 0;
        if (m.act() == PlayActs.LEANS_LEFT || m.act() == PlayActs.LEANS_RIGHT) m.act(0);
    }

    private static Vec3 left(Makeshift m) {
        return Vec3.directionFromRotation(0, m.yBodyRot - 90);
    }

    /** Whether it could see that spot by leaning that way. Its dots go no further than its body can. */
    public static boolean leansTo(Makeshift m, int side, Vec3 spot) {
        Vec3 from = m.getEyePosition(), out = from.add(left(m).scale(OUT * side)).subtract(0, LOWER, 0);
        return clear(m, from, out) && clear(m, out, spot);
    }

    private static boolean clear(Makeshift m, Vec3 from, Vec3 to) {
        return m.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m)).getType() == HitResult.Type.MISS;
    }

    /** The nearest place it could stand and see that spot from. It knows where it last saw the thing, not where the thing is now. */
    public static @Nullable Vec3 from(Makeshift m, Vec3 spot) {
        Vec3 best = null;
        double least = Double.MAX_VALUE;
        BlockPos here = m.blockPosition();
        for (int x = -WANDERS; x <= WANDERS; x++) for (int z = -WANDERS; z <= WANDERS; z++) for (int y = -2; y <= 3; y++) {
            BlockPos p = here.offset(x, y, z);
            if (!m.level().getBlockState(p.below()).isFaceSturdy(m.level(), p.below(), Direction.UP) || !m.level().getBlockState(p).getCollisionShape(m.level(), p).isEmpty()) continue;
            Vec3 at = Vec3.atBottomCenterOf(p);
            double far = at.distanceTo(m.position()) + Math.abs(y);
            if (far < 0.8 || far >= least) continue;
            if (!clear(m, at.add(0, m.getEyeHeight(), 0), spot)) continue;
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
        upright(m);
        if (m.act() == PlayActs.STARE) m.act(0);
        m.walk().halt(m);
        next = m.level().getGameTime() + REST;
    }

    /** It will stare again in a while. */
    public static void tick(Makeshift m) {
        if (m.notes.get("stared") instanceof Long at && m.level().getGameTime() > at + 600) m.notes.remove("stared");
    }
}
