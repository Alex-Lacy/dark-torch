package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.Stack;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.Performs;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.MakeshiftParticles;
import darktorch.garden.makeshift.walk.Held;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The rain: goes and stands where its cloud is over something that grows, and then something else. With others about it goes to each of them first,
 * and rains on them: their soot runs, and they shake it off. What the cloud itself does is in {@link RainCloud}.
 */
final class RainWant extends MarksOneWant {
    RainWant() {
        super(80, 120);
    }

    /** Ticks over each plant, and how many in one go. */
    static final int STANDS = 100;
    private static final int PLANTS = 3, REMEMBERS = 12, WALKS = 320;
    /** Who it goes to, how many in one go, and how near. */
    private static final double SEES = 10, BESIDE = 1.25;
    private static final int OTHERS = 4, CHASES = 120;
    /** Ticks its cloud takes to get over somebody, and how long they are held there in all. */
    private static final int COMES = 14, RAINS = 74, PRESSES = 3;

    private final Deque<BlockPos> watered = new ArrayDeque<>();
    private final List<BlockPos> plants = new ArrayList<>();
    private final List<Makeshift> others = new ArrayList<>();
    /** Last time it saw to the others, so this time it sees to what grows. */
    private boolean rained;
    private int walking, stood, shook;

    /** Whether something there would be glad of rain. */
    static boolean grows(Level level, BlockPos p) {
        BlockState b = level.getBlockState(p);
        return (b.is(BlockTags.FLOWERS) || b.is(BlockTags.CROPS) || b.is(BlockTags.SAPLINGS)) && Looking.stands(level, p);
    }

    /** Whether one could be rained on: not asleep, not in a game, not one of a crew. */
    private static boolean out(Makeshift m, Makeshift o) {
        return o != m && !o.isRemoved() && !Crew.member(o) && !Living.asleep(o) && !Living.busy(o) && PlayActs.free(o) && !o.headOut() && Stack.of(o) == null && !Stack.fallen(o) && o.block(Makeshift.HEAD) != null;
    }

    @Override
    boolean finds(Makeshift m) {
        plants.clear();
        others.clear();
        List<Makeshift> all = new ArrayList<>(m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(SEES), o -> out(m, o) && m.hasLineOfSight(o)));
        all.sort(Comparator.comparingDouble(o -> o.distanceToSqr(m)));
        BlockPos home = Looking.home(m);
        for (BlockPos p : BlockPos.betweenClosed(home.offset(-Looking.FAR, -Looking.DOWN, -Looking.FAR), home.offset(Looking.FAR, Looking.UP, Looking.FAR))) if (grows(m.level(), p)) plants.add(p.immutable());
        // Whatever it hasn't been to lately, the nearest first.
        plants.sort(Comparator.comparingInt((BlockPos p) -> last(p)).thenComparingDouble(p -> p.distToCenterSqr(m.position())));
        if (plants.size() > PLANTS) plants.subList(PLANTS, plants.size()).clear();
        if (!all.isEmpty() && (!rained || plants.isEmpty())) {
            others.addAll(all.subList(0, Math.min(OTHERS, all.size())));
            plants.clear();
        }
        rained = !others.isEmpty();
        return !others.isEmpty() || !plants.isEmpty();
    }

    /** How lately it stood over this. 0 if it can't remember. */
    private int last(BlockPos p) {
        int i = 0;
        for (BlockPos each : watered) {
            i++;
            if (each.equals(p)) return i;
        }
        return 0;
    }

    @Override
    void begin(Makeshift m) {
        walking = stood = shook = 0;
    }

    @Override
    void ends(Makeshift m) {
        RainCloud.send(m, null, false);
    }

    /** It leads nobody about, so it can take its time over all that grows. */
    @Override
    int longest() {
        return LONGEST * 2;
    }

    @Override
    void does(Makeshift m, int t) {
        if (!others.isEmpty()) {
            rainsOn(m, others.getFirst());
            return;
        }
        if (plants.isEmpty()) {
            over = true;
            return;
        }
        BlockPos p = plants.getFirst();
        if (stood == 0) {
            boolean there = to(m, Vec3.atBottomCenterOf(p)).horizontalDistance() < 0.45;
            if (Learning.performing(m)) return;
            if (!there) {
                if (walking++ % 20 == 0 && !m.walk().going(m) && !Held.still(m)) Looking.go(m, Vec3.atBottomCenterOf(p));
                if (walking > WALKS) next(m, p);
                return;
            }
            m.walk().halt(m);
        }
        if (stood++ == 0) RainCloud.send(m, null, true);
        Performs.within(m);
        // It looks at how it is coming along.
        if (m.act() == 0) m.setXRot(35);
        if (stood > STANDS || !grows(m.level(), p)) next(m, p);
    }

    private void next(Makeshift m, BlockPos p) {
        plants.removeFirst();
        watered.remove(p);
        watered.addLast(p);
        if (watered.size() > REMEMBERS) watered.removeFirst();
        walking = stood = 0;
        m.setXRot(0);
        RainCloud.send(m, null, false);
        if (plants.isEmpty()) over = true;
    }

    private void rainsOn(Makeshift m, Makeshift o) {
        if (!out(m, o)) {
            nobody(m);
            return;
        }
        if (stood == 0) {
            if (o.distanceTo(m) > BESIDE) {
                if (walking++ % 34 == 0) Looking.go(m, o.position());
                if (walking > CHASES) nobody(m);
                return;
            }
            // In the middle of something, it can finish that.
            if (!PlayActs.idle(o)) {
                if (walking++ > CHASES) nobody(m);
                return;
            }
            m.walk().halt(m);
        }
        stood++;
        RainCloud.send(m, o, true);
        turn(m, to(m, o.position()), 20);
        o.walk().halt(o);
        Held.hold(o, 4);
        if (stood > COMES && RainCloud.under(o)) shakes(o);
        if (stood > RAINS) nobody(m);
    }

    /** Whoever drips anyway shakes twice, like a dog. One of night stone stands still under it, and so does anyone who has shaken once. */
    private void shakes(Makeshift o) {
        if (!PlayActs.idle(o)) return;
        if (o.family(Makeshift.FEET) == Family.NIGHT) return;
        boolean drips = o.family(Makeshift.FEET) == Family.MERCY || o.family(Makeshift.BELLY) == Family.MERCY;
        if (shook >= (drips ? 2 : 1)) return;
        if (drips ? Learning.perform(o, Move.SHAKE) : PlayActs.play(o, MarksOneActs.DRIPS)) shook++;
        if (shook == 1) Noise.make(o, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 0.6f, 1.3f);
    }

    private void nobody(Makeshift m) {
        others.removeFirst();
        walking = stood = shook = 0;
        RainCloud.send(m, null, false);
        if (others.isEmpty()) over = true;
    }

    /** What comes off one that is shaking itself dry. */
    static void drops(Makeshift o, int t) {
        if (t < MarksOneActs.SHAKES || t % PRESSES != 0) return;
        double a = o.getRandom().nextDouble() * Math.PI * 2;
        specks(o, MakeshiftParticles.SOOT_PUFF, o.position().add(Math.cos(a) * 0.3, 0.9, Math.sin(a) * 0.3), 1, 0.05, 0.02);
        specks(o, net.minecraft.core.particles.ParticleTypes.SPLASH, o.position().add(0, 0.9, 0), 4, 0.25, 0.1);
    }
}
