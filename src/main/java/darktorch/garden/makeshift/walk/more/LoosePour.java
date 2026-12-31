package darktorch.garden.makeshift.walk.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.play.more.FamiliesOne;
import darktorch.garden.makeshift.walk.Held;
import darktorch.garden.makeshift.walk.Walk;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Sand, gravel and earth: it sinks, pours itself on and heaps up again. Before it gets up a block it must gather itself for a whole cycle, and under water it is half as quick. */
public final class LoosePour extends Walk {
    /** Higher than this is a block to be got up, and nearer than this it is up against it. */
    private static final double STEP = 0.6, AGAINST = 1;
    private static final int SPECKS = 3;

    private final Paces paces = new Paces(12.8 / 16);
    /** Ticks it has been gathering itself. */
    private int gathers;
    private boolean wet;

    public LoosePour() {
        super(20, 12.8f, 0.75f);
    }

    @Override
    public double pace() {
        return super.pace() * (wet ? 0.5 : 1);
    }

    @Override
    public void tick(Makeshift m) {
        wet = m.isInWater();
        if (paces.steps(m) && !wet && m.block(Makeshift.FEET) != null)
            ((ServerLevel) m.level()).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, m.block(Makeshift.FEET)), m.getX(), m.getY() + 0.1, m.getZ(), SPECKS, 0.18, 0.02, 0.18, 0.02);
    }

    @Override
    protected void step(Makeshift m, Vec3 to) {
        if (to.y - m.getY() <= STEP) gathers = 0;
        else if (gathers > 0 || m.onGround() && m.horizontalCollision && to.subtract(m.position()).horizontalDistance() < AGAINST) {
            if (gathers == 0 && !Held.still(m) && PlayActs.idle(m)) PlayActs.play(m, FamiliesOne.GATHERS);
            if (gathers < cycle) {
                gathers++;
                m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
                return;
            }
        }
        super.step(m, to);
    }

    @Override
    public void halt(Makeshift m) {
        super.halt(m);
        gathers = 0;
    }
}
