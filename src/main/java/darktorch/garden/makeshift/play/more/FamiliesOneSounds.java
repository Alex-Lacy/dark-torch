package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;

/** What is heard and seen to fly as these bellies are touched, and on the beats of their moves. */
public final class FamiliesOneSounds {
    private FamiliesOneSounds() {}

    /** Ticks into a pat that ash's puff goes up, and between star's sparks as they go round, and until when. */
    private static final int PUFFS = 3, SPARKS = 2, SPARKED = 24;

    /**
     * A hand's touch, or a knock, as it lands. It is a hand's when it is doing its answer to a pat, which only a real one sets off here: so this
     * is also where a night one is told to let go, and a glass one to turn its head.
     */
    public static void touched(Makeshift m, Family belly, float loud) {
        boolean pat = m.act() == PlayActs.PAT;
        switch (belly) {
            case SLIME -> {
                Noise.make(m, pat ? SoundEvents.SLIME_SQUISH_SMALL : SoundEvents.SLIME_SQUISH, loud, pat ? 1.4f : 0.9f);
            }
            case GLASS -> {
                Noise.make(m, SoundEvents.AMETHYST_BLOCK_CHIME, loud, 1.9f);
                Noise.of(m, Makeshift.BELLY, SoundType::getHitSound, loud * 0.6f, 1.7f);
                if (pat) GlassHead.patted(m);
            }
            case LOOSE -> Noise.of(m, Makeshift.BELLY, pat ? SoundType::getStepSound : SoundType::getBreakSound, loud, 0.75f);
            case ASH -> Noise.make(m, SoundEvents.SNOW_BREAK, loud, 0.8f);
            case STAR -> Noise.make(m, SoundEvents.AMETHYST_BLOCK_CHIME, loud * 0.8f, 1.3f);
            case NIGHT -> {
                Noise.of(m, Makeshift.BELLY, SoundType::getPlaceSound, loud, 0.6f);
                if (pat) FamiliesOne.patted(m);
            }
            default -> {}
        }
    }

    static void beats(Makeshift m) {
        int act = m.act(), t = (int) m.into(0);
        if (act < PlayActs.PAT) return;
        ServerLevel level = (ServerLevel) m.level();
        Family belly = m.family(Makeshift.BELLY);
        if (act == PlayActs.PAT) {
            if (belly == Family.ASH && t == PUFFS) level.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 1.45, m.getZ(), 5, 0.12, 0.05, 0.12, 0.02);
            if (belly == Family.STAR && t < SPARKED && t % SPARKS == 0) for (int k = 0; k < 3; k++) {
                double a = Math.PI * 2 * (t / (double) SPARKED + k / 3.0);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, m.getX() + Math.cos(a) * 0.45, m.getY() + 0.75, m.getZ() + Math.sin(a) * 0.45, 1, 0, 0, 0, 0);
            }
            return;
        }
        Move move = Move.ofAct(act);
        if (move != null) beat(level, m, move, t);
    }

    /** Heavy feet land louder and lower. */
    private static void beat(ServerLevel level, Makeshift m, Move move, int t) {
        float heavy = m.family(Makeshift.FEET).weight / 6f;
        switch (move) {
            case WOBBLE -> {
                if (t % 10 == 2 && t < 30) Noise.make(m, SoundEvents.SLIME_SQUISH_SMALL, 0.5f, 1.5f - 0.5f * heavy);
            }
            case TIPTOE -> {
                if (t == 6 || t == 14 || t == 22) Noise.of(m, Makeshift.FEET, SoundType::getStepSound, 0.3f + 0.4f * heavy, 1.7f - 0.6f * heavy);
            }
            case HEAP -> {
                if (t == 6) Noise.of(m, Makeshift.FEET, SoundType::getBreakSound, 0.5f + 0.4f * heavy, 0.8f);
                if (t == 24) Noise.of(m, Makeshift.FEET, SoundType::getPlaceSound, 0.5f + 0.4f * heavy, 1);
            }
            case DUST -> {
                if (t < 16 && t % 3 == 0 && m.block(Makeshift.HEAD) != null) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, m.block(Makeshift.HEAD)), m.getX(), m.getY() + 0.8, m.getZ(), 6, 0.3, 0.35, 0.3, 0.05);
                if (t < 16 && t % 4 == 1) level.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 0.7, m.getZ(), 2, 0.25, 0.3, 0.25, 0.01);
                if (t < 16 && t % 4 == 0) Noise.of(m, Makeshift.FEET, SoundType::getStepSound, 0.5f, 1.4f - 0.5f * heavy);
            }
            case ORBIT -> {
                if (t == 4 || t == 24) Noise.make(m, SoundEvents.AMETHYST_BLOCK_CHIME, 0.5f, 1.5f - 0.5f * heavy);
                if (t == 45) Noise.of(m, Makeshift.HEAD, SoundType::getPlaceSound, 0.6f, 1);
            }
            case VIGIL -> {
                if (t == 9) Noise.of(m, Makeshift.FEET, SoundType::getStepSound, 0.4f + 0.4f * heavy, 0.7f);
            }
            default -> {}
        }
    }
}
