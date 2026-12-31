package darktorch.garden.makeshift.walk;

import darktorch.garden.makeshift.Makeshift;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.Vec3;

/** Hands each tick of a makeshift's way to its walk. */
public final class Steer extends MoveControl<Makeshift> {
    public Steer(Makeshift m) {
        super(m);
    }

    @Override
    public void tick() {
        if (operation != Operation.MOVE_TO) return;
        operation = Operation.WAIT;
        mob.walk().step(mob, new Vec3(wantedX, wantedY, wantedZ));
    }
}
