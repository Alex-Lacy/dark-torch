package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What is heard of mercy, wrath, laurel, paper, dream and kingdom, and what flies off them. It is only seen: nothing here wets, warms or marks anything. */
public final class FamiliesTwoBeats {
    private FamiliesTwoBeats() {}

    /** Ticks between the drops that fall from mercystone standing still, more or less. */
    private static final int DRIPS = 45;
    /** Half as wide as its belly is, in blocks, and how high up it that is. */
    private static final double SIDE = 0.2, BELLY = 0.55, TOP = 1.3;
    /** Farther than this in a tick, it was put there. */
    private static final double PUT = 1;
    private static final String TROD = "beats.trod", STEPS = "beats.steps";

    private record Trod(Vec3 at, double far) {}

    /** How each belly sounds when it is touched, softly or not. */
    public static void sound(Makeshift m, Family belly, float loud) {
        switch (belly) {
            case MERCY -> {
                Noise.of(m, Makeshift.BELLY, SoundType::getStepSound, loud, 0.8f);
                Noise.make(m, SoundEvents.GENERIC_SPLASH, loud * 0.25f, 1.7f);
            }
            case WRATH -> {
                Noise.of(m, Makeshift.BELLY, SoundType::getPlaceSound, loud, 0.75f);
                Noise.make(m, SoundEvents.FIRE_EXTINGUISH, loud * 0.15f, 1.5f);
            }
            case LAUREL -> Noise.of(m, Makeshift.BELLY, SoundType::getPlaceSound, loud, 1.3f);
            case PAPER -> Noise.make(m, SoundEvents.BOOK_PAGE_TURN, loud, 1.1f);
            case DREAM -> {
                Noise.of(m, Makeshift.BELLY, SoundType::getStepSound, loud * 0.8f, 0.7f);
                Noise.make(m, SoundEvents.AMETHYST_BLOCK_CHIME, loud * 0.3f, 0.7f);
            }
            default -> Noise.of(m, Makeshift.BELLY, SoundType::getPlaceSound, loud, 0.6f);
        }
    }

    static void tick(Makeshift m) {
        int t = (int) m.into(0), act = m.act();
        if (act == PlayActs.PAT) pats(m, m.family(Makeshift.BELLY), t);
        else if (Move.ofAct(act) instanceof Move move) moves(m, move, t);
        else if (act == FamiliesTwo.PATS_BACK && t == MercyForgives.LANDS) Noise.of(m, Makeshift.BELLY, SoundType::getStepSound, 0.4f, 1.3f);
        else if (act == FamiliesTwo.LANDS && t == 5) Noise.make(m, SoundEvents.BOOK_PAGE_TURN, 0.4f, 0.8f);
        trod(m);
        drips(m);
    }

    private static void pats(Makeshift m, Family belly, int t) {
        switch (belly) {
            case MERCY -> {
                if (t == 2) ring(m, ParticleTypes.SPLASH, 0.1, 10);
                if (t >= 11 && t <= 25 && t % 3 == 0) shaken(m);
            }
            case WRATH -> {
                if (t == 5) send(m, ParticleTypes.SMOKE, 0, TOP, 0, 6, 0.1, 0.05, 0.02);
                if (t == 13) stamped(m);
            }
            case LAUREL -> {
                if (t == 10 || t == 20) Noise.of(m, Makeshift.FEET, SoundType::getStepSound, 0.5f, 1.3f);
            }
            case PAPER -> {
                if (t == 4 || t == 7 || t == 10) Noise.make(m, SoundEvents.BOOK_PAGE_TURN, 0.35f, 0.9f + t * 0.05f);
            }
            default -> {}
        }
    }

    private static void moves(Makeshift m, Move move, int t) {
        switch (move) {
            case SHAKE -> {
                if (t >= 2 && t <= 24 && t % 3 == 0) shaken(m);
            }
            case FUME -> {
                if (t == 21) {
                    send(m, ParticleTypes.LARGE_SMOKE, 0, TOP, 0, 3, 0.06, 0.05, 0.01);
                    Noise.make(m, SoundEvents.FIRE_EXTINGUISH, 0.25f, 1.3f);
                }
                if (t == 36) stamped(m);
            }
            case LAP -> {
                if (t > 2 && t < 38 && t % 5 == 0) Noise.of(m, Makeshift.FEET, SoundType::getStepSound, 0.35f, 1.3f);
            }
            case FILE -> {
                if (t == 3 || t == 15 || t == 23 || t == 37) Noise.make(m, SoundEvents.BOOK_PAGE_TURN, 0.4f, 1.1f);
            }
            case DOZE -> {
                if (t == 36) send(m, ParticleTypes.SMOKE, 0, TOP, 0, 5, 0.06, 0.04, 0.02);
            }
            case STAND -> {
                if (t == 8) {
                    float heavy = m.family(Makeshift.FEET).weight / 6f;
                    Noise.of(m, Makeshift.FEET, SoundType::getFallSound, 0.4f + 0.6f * heavy, 1.2f - 0.4f * heavy);
                }
                if (t == 22 || t == 31) Noise.of(m, Makeshift.BELLY, SoundType::getStepSound, 0.45f, 1.2f);
            }
            default -> {}
        }
    }

    // ---- What its feet leave ----

    /** Counts its steps by how far it has gone, two to a cycle. */
    private static void trod(Makeshift m) {
        Family feet = m.family(Makeshift.FEET);
        if (feet != Family.MERCY && feet != Family.WRATH || m.block(Makeshift.FEET) == null) return;
        Vec3 at = m.position();
        Trod was = m.notes.get(TROD) instanceof Trod w ? w : new Trod(at, 0);
        double gone = at.subtract(was.at).horizontalDistance(), far = was.far + (gone < PUT && m.walk().going(m) && !m.stilts() ? gone : 0), step = m.walk().stride / 32;
        if (far >= step) {
            far %= step;
            m.notes.merge(STEPS, 1, (a, b) -> (Integer) a + (Integer) b);
            step(m, feet);
        }
        m.notes.put(TROD, new Trod(at, far));
    }

    /** How many steps have left something behind them. */
    static int steps(Makeshift m) {
        return m.notes.get(STEPS) instanceof Integer n ? n : 0;
    }

    private static void step(Makeshift m, Family feet) {
        if (feet == Family.MERCY) {
            if (m.isInWater()) return;
            send(m, ParticleTypes.SPLASH, 0, 0.05, 0, 3, 0.12, 0.01, 0);
            drop(m);
        } else if (m.isInWater()) {
            // It is hot, and the water knows it.
            double top = m.getY() + m.getFluidHeight(net.minecraft.tags.FluidTags.WATER);
            ((ServerLevel) m.level()).sendParticles(ParticleTypes.CLOUD, m.getX(), top + 0.1, m.getZ(), 2, 0.15, 0.05, 0.15, 0.01);
        } else dust(m, 1);
    }

    /** Mercystone is never quite dry. */
    private static void drips(Makeshift m) {
        boolean wet = m.block(Makeshift.BELLY) != null && m.family(Makeshift.BELLY) == Family.MERCY || m.block(Makeshift.FEET) != null && m.family(Makeshift.FEET) == Family.MERCY;
        if (wet && !m.isInWater() && m.getRandom().nextInt(DRIPS) == 0) drop(m);
    }

    private static void drop(Makeshift m) {
        double turn = m.getRandom().nextDouble() * Mth.TWO_PI;
        ((ServerLevel) m.level()).sendParticles(ParticleTypes.FALLING_WATER, m.getX() + Math.cos(turn) * SIDE * 1.2, m.getY() + BELLY, m.getZ() + Math.sin(turn) * SIDE * 1.2, 1, 0, 0, 0, 0);
    }

    private static void stamped(Makeshift m) {
        Noise.of(m, Makeshift.FEET, SoundType::getFallSound, 0.6f, 0.8f);
        dust(m, 4);
    }

    /** Specks of the block it stands on its feet with. */
    private static void dust(Makeshift m, int many) {
        BlockState b = m.block(Makeshift.FEET);
        if (b != null) send(m, new BlockParticleOption(ParticleTypes.BLOCK, b), 0, 0.05, 0, many, 0.12, 0.01, 0.05);
    }

    private static void shaken(Makeshift m) {
        ring(m, ParticleTypes.SPLASH, BELLY + 0.4, 5);
    }

    /** Out all round it from that high. A splash given a way to go up as well doesn't go out. */
    private static void ring(Makeshift m, ParticleOptions of, double high, int many) {
        double from = m.getRandom().nextDouble() * Mth.TWO_PI;
        for (int i = 0; i < many; i++) {
            double turn = from + i * Mth.TWO_PI / many;
            ((ServerLevel) m.level()).sendParticles(of, m.getX() + Math.cos(turn) * 0.3, m.getY() + high, m.getZ() + Math.sin(turn) * 0.3, 0, Math.cos(turn) * 0.2, 0, Math.sin(turn) * 0.2, 1);
        }
    }

    private static void send(Makeshift m, ParticleOptions of, double x, double y, double z, int many, double wide, double high, double speed) {
        ((ServerLevel) m.level()).sendParticles(of, m.getX() + x, m.getY() + y, m.getZ() + z, many, wide, high, wide, speed);
    }
}
