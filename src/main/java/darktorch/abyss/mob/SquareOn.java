package darktorch.abyss.mob;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;

/**
 * Keeps the body a player sees pointing where the creature has turned. The game's own way lets a creature that turns on the spot turn its
 * head first and its body up to a second later, and works the body out again on the player's side, whatever the server set it to. So a blow
 * aimed standing still was drawn going off to one side of the body that gave it.
 */
public final class SquareOn extends BodyRotationControl {
    /** How long after it last turned on the spot it stays square, and how fast the body catches up with it, in ticks and degrees a tick. */
    private static final int STAYS = 40;
    private static final float CATCHES_UP = 40;

    private final Mob mob;
    private final boolean always;
    private float was;
    private double x, z;
    private int stays;

    private SquareOn(Mob mob, boolean always) {
        super(mob);
        this.mob = mob;
        this.always = always;
    }

    /** For what turns all of itself or nothing. */
    public static SquareOn always(Mob mob) {
        return new SquareOn(mob, true);
    }

    /** For what looks about with only its head, until it turns on the spot to do something. */
    public static SquareOn whenTurning(Mob mob) {
        return new SquareOn(mob, false);
    }

    @Override
    public void clientTick() {
        float yaw = mob.getYRot();
        if (always) {
            mob.yBodyRot = yaw;
            mob.yHeadRot = Mth.rotateIfNecessary(mob.yHeadRot, yaw, mob.getMaxHeadYRot());
            return;
        }
        double dx = mob.getX() - x, dz = mob.getZ() - z;
        x = mob.getX();
        z = mob.getZ();
        boolean moved = dx * dx + dz * dz > 2.5E-7, turned = Math.abs(Mth.wrapDegrees(yaw - was)) > 0.5;
        was = yaw;
        if (moved) stays = 0;
        else if (turned) stays = STAYS;
        if (stays <= 0) {
            super.clientTick();
            return;
        }
        stays--;
        mob.yBodyRot = Mth.approachDegrees(mob.yBodyRot, yaw, CATCHES_UP);
        mob.yHeadRot = Mth.rotateIfNecessary(mob.yHeadRot, mob.yBodyRot, mob.getMaxHeadYRot());
    }
}
