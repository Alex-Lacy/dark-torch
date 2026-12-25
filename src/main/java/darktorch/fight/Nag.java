package darktorch.fight;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What whoever takes up the Knight of the White Moon's challenge is given to ride. It keeps its own pace, and only goes to one side or the other when it's asked. */
public class Nag extends Seat {
    /** What it's doing, for the screen: standing, walking or running. */
    public static final int STANDS = 0, WALKS = 1, RUNS = 2;

    public Nag(EntityType<? extends Nag> type, Level level) {
        super(type, level);
    }

    /** Puts somebody up on it. Returns whether they are. */
    boolean takes(ServerPlayer p) {
        if (rider() != null) return false;
        if (p.getVehicle() != null) p.stopRiding();
        lets = false;
        return p.startRiding(this, true, false);
    }

    /** They're off it, and it stays where it is. */
    @Nullable ServerPlayer throwsOff() {
        ServerPlayer p = rider();
        if (p == null) return null;
        lets = true;
        p.stopRiding();
        p.teleportTo(getX(), getY() + 0.4, getZ());
        p.fallDistance = 0;
        lets = false;
        return p;
    }

    /** Which way along the bridge's width its rider is asking it to go, from -1 to 1, whichever way they look. */
    double asks() {
        ServerPlayer p = rider();
        if (p == null) return 0;
        var in = p.getLastClientInput();
        Vec3 look = Vec3.directionFromRotation(0, p.getYRot()), right = new Vec3(-look.z, 0, look.x);
        double x = right.x * ((in.right() ? 1 : 0) - (in.left() ? 1 : 0));
        return Math.abs(x) < 0.3 ? 0 : Math.signum(x);
    }

    @Override
    protected boolean stays() {
        return true;
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger) {
        return position().add(0, 1.62, 0);
    }

    @Override
    public boolean shouldRiderSit() {
        return true;
    }

    @Override
    public boolean isPickable() {
        // Not by whoever's on it, whose own horse would be in the way of everything.
        return !isRemoved() && getPassengers().isEmpty();
    }
}
