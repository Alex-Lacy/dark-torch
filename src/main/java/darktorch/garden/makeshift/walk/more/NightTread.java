package darktorch.garden.makeshift.walk.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.more.FamiliesOne;
import darktorch.garden.makeshift.walk.Held;
import darktorch.garden.makeshift.walk.Walk;
import net.minecraft.world.phys.Vec3;

/** Night: slow and heavy, rocking back and then over each foot. It sinks. Sent somewhere in the rain, it stands where it is. */
public final class NightTread extends Walk {
    public NightTread() {
        super(26, 16.64f, 0.7f);
        clambers = 0.11;
    }

    /** Held like that it hasn't lost its way, and goes on when the rain has passed. */
    @Override
    public void tick(Makeshift m) {
        if (m.stilts()) return;
        if (m.sent != null && FamiliesOne.rainedOn(m)) {
            Held.hold(m, 2);
            if (m.act() == 0) m.act(FamiliesOne.STANDS_IN_RAIN);
        } else if (m.sent != null && m.act() == FamiliesOne.STANDS_IN_RAIN) m.act(0);
        // Quite still: not even the last of its step. Shoved, it goes.
        if (m.act() == FamiliesOne.STANDS_IN_RAIN && m.onGround() && !Knocked.sliding(m) && m.getDeltaMovement().horizontalDistance() <= pace()) {
            m.setSpeed(0);
            m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
        }
    }

    @Override
    protected void step(Makeshift m, Vec3 to) {
        if (m.sent != null && FamiliesOne.rainedOn(m)) return;
        super.step(m, to);
    }
}
