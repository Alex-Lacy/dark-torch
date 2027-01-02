package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.Noise;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.Vec3;

/** What is heard and what flies as these marks' signature moves are done, on their beats. Their poses have the same ones. */
final class MarksOneBeats {
    private MarksOneBeats() {}

    /** Ticks into the splash that the water comes up; into the crowning that it is set down on its head; and into the drizzle that the first of its drops falls, how many there are and how far apart. */
    static final int SWEEPS = 11, CROWNED = 21, FIRST_DROP = 9, DROPS = 8, EACH = 3;

    static void tick(Makeshift m) {
        if (m.act() == 0) return;
        int t = (int) m.into(0);
        if (m.act() == MarksOneActs.DRIPS) RainWant.drops(m, t);
        Move move = Move.ofAct(m.act());
        if (move == null) return;
        Vec3 way = Vec3.directionFromRotation(0, m.yBodyRot), at = m.position();
        switch (move) {
            case SPLASH -> {
                if (t != SWEEPS) return;
                MarksOneWant.specks(m, ParticleTypes.SPLASH, at.add(way.scale(0.5)).add(0, 0.9, 0), 18, 0.25, 0.15);
                MarksOneWant.specks(m, ParticleTypes.FALLING_WATER, at.add(way.scale(0.35)).add(0, 1.9, 0), 6, 0.25, 0);
                Noise.make(m, SoundEvents.GENERIC_SPLASH, 0.25f, 1.7f);
            }
            case WARM -> {
                if (t == 2 || t == 5) Noise.make(m, SoundEvents.WOOL_STEP, 0.3f, 1.6f);
            }
            case REGAL -> {
                if (t == CROWNED) Noise.of(m, Makeshift.HEAD, SoundType::getPlaceSound, 0.5f, 1.5f);
            }
            case CARTWHEEL -> {
                if (t == 9 || t == 18 || t == 25) WheelWant.thud(m, 0.5f);
            }
            case ROW -> {
                if (t == 5 || t == 23) Noise.of(m, Makeshift.FEET, SoundType::getStepSound, 0.5f, 0.8f);
            }
            case DRIZZLE -> drizzles(m, t);
            default -> {}
        }
    }

    /** Whoever does it has a cloud for as long as it takes. */
    private static void drizzles(Makeshift m, int t) {
        Vec3 high = m.position().add(0, m.getBbHeight() + 6 / 16.0, 0);
        if (t < 34 && t % 4 == 0) MarksOneWant.specks(m, ParticleTypes.CLOUD, high, 4, 0.22, 0);
        int drop = t - FIRST_DROP;
        if (drop >= 0 && drop < DROPS * EACH && drop % EACH == 0) {
            MarksOneWant.specks(m, ParticleTypes.FALLING_WATER, high.add(0, -0.08, 0), 1, 0.2, 0);
            Noise.make(m, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 0.3f, 1.2f + 0.05f * drop / EACH);
        }
        if (t == 37) MarksOneWant.specks(m, ParticleTypes.SPLASH, m.position().add(0, 0.9, 0), 8, 0.25, 0.1);
    }
}
