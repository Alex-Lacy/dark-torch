package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.Heads;
import darktorch.garden.makeshift.game.Stack;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * A wrath belly gives off heat. Whoever is standing about beside one and doesn't know it shuffles back a step, once, and not again until it has
 * been away. Friends stay where they are.
 */
public final class WrathCrowd {
    private WrathCrowd() {}

    /** How near it is felt, and how far off either of them has to have been for it to be felt again. */
    private static final double FEELS = 1.5, LEFT = 2.2;
    /** Blocks back, in how many ticks. */
    private static final double BACK = 0.5;
    private static final int STEPS = 8, LOOKS = 10;
    private static final String FELT = "wrath.felt", STEP = "wrath.step";

    private record Step(Vec3 each, long began) {}

    /** Whether it would never step back from that one. */
    static boolean friends(Makeshift m, Makeshift o) {
        return Records.grips(m, o) || o.record != null && o.record.equals(Records.of(m).bestFriend()) || m.record != null && m.record.equals(Records.of(o).bestFriend());
    }

    private static boolean playing(Makeshift m) {
        return Living.asleep(m) || Stack.of(m) != null || Heads.playing(m) || Crew.member(m);
    }

    static void tick(Makeshift m) {
        if (m.notes.get(STEP) instanceof Step s) {
            long t = m.level().getGameTime() - s.began;
            if (t > STEPS || m.act() != FamiliesTwo.STEPS_BACK) {
                m.notes.remove(STEP);
                if (!Knocked.sliding(m)) FamiliesTwo.moves(m, Vec3.ZERO);
            } else if (t > 0) FamiliesTwo.moves(m, s.each);
            return;
        }
        if ((m.tickCount + m.getId()) % LOOKS != 0) return;
        @SuppressWarnings("unchecked")
        Set<Integer> felt = (Set<Integer>) m.notes.computeIfAbsent(FELT, k -> new HashSet<Integer>());
        felt.removeIf(id -> {
            Entity e = m.level().getEntity(id);
            return e == null || e.distanceTo(m) > LEFT;
        });
        if (!PlayActs.idle(m) || !m.onGround() || m.walk().going(m) || m.sits() || Knocked.sliding(m) || m.family(Makeshift.BELLY) == Family.WRATH || playing(m)) return;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(FEELS), o -> o != m && o.block(Makeshift.BELLY) != null && o.family(Makeshift.BELLY) == Family.WRATH && o.distanceTo(m) <= FEELS)) {
            if (playing(o) || felt.contains(o.getId()) || friends(m, o)) continue;
            felt.add(o.getId());
            Vec3 away = m.position().subtract(o.position()).multiply(1, 0, 1);
            away = away.lengthSqr() < 1.0e-6 ? Vec3.directionFromRotation(0, m.yBodyRot).reverse() : away.normalize();
            // Not off an edge, nor into a wall.
            if (!FamiliesTwo.stands(m, m.position().add(away.scale(BACK + m.getBbWidth() / 2)))) continue;
            Knocked.turn(m, away.reverse());
            m.walk().halt(m);
            Held.hold(m, FamiliesTwo.LENGTHS.get(FamiliesTwo.STEPS_BACK));
            PlayActs.play(m, FamiliesTwo.STEPS_BACK);
            m.notes.put(STEP, new Step(away.scale(BACK / STEPS), m.level().getGameTime()));
            return;
        }
    }
}
