package darktorch.fight;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.jspecify.annotations.Nullable;

/**
 * Where a boss has hold of somebody. They can look about, strike and throw, and sneaking doesn't let them off: the boss says what does. It's
 * nothing to see, and it's gone as soon as nobody's in it.
 */
public class Seat extends Prop {
    protected boolean lets;
    private int sat;

    public Seat(EntityType<? extends Seat> type, Level level) {
        super(type, level);
    }

    /** Takes somebody up, or returns null if they can't be. {@code why} is the boss's own note of how it has them. */
    static @Nullable Seat take(ServerLevel level, Fight<?> owner, ServerPlayer p, Vec3 at, String why) {
        if (p.getVehicle() instanceof Seat old) old.drops();
        Seat s = new Seat(FightMobs.SEAT.get(), level);
        s.belongs(owner, why, 0.2, 0.2);
        s.snapTo(at.x, at.y, at.z, 0, 0);
        level.addFreshEntity(s);
        if (p.isFallFlying()) p.stopFallFlying();
        if (p.startRiding(s, true, false)) return s;
        s.discard();
        return null;
    }

    @Nullable ServerPlayer rider() {
        return getFirstPassenger() instanceof ServerPlayer p ? p : null;
    }

    int sat() {
        return sat;
    }

    /** Whether they're trying to let go. */
    boolean jumps() {
        ServerPlayer p = rider();
        return p != null && p.getLastClientInput().jump();
    }

    /** Lets them go where they are. */
    @Nullable ServerPlayer drops() {
        ServerPlayer p = rider();
        lets = true;
        if (p != null) {
            Vec3 at = position();
            p.stopRiding();
            p.teleportTo(at.x, at.y, at.z);
            p.fallDistance = 0;
        }
        discard();
        return p;
    }

    /** Whether it's still there with nobody in it. */
    protected boolean stays() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        sat++;
        if (!level().isClientSide() && sat > 2 && rider() == null && !stays()) discard();
        // The game doesn't move whoever is trying to get off.
        else if (rider() != null) positionRider(rider());
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger) {
        return position().add(0, 0.6, 0);
    }

    @Override
    public boolean shouldRiderSit() {
        return kind().equals("throne");
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public void remove(RemovalReason reason) {
        lets = true;
        super.remove(reason);
    }

    static void register(IEventBus bus) {
        bus.addListener((EntityMountEvent e) -> {
            if (e.isDismounting() && !e.getLevel().isClientSide() && e.getEntityBeingMounted() instanceof Seat s && !s.lets && !s.isRemoved() && e.getEntityMounting().isAlive() && !e.getEntityMounting().isRemoved()) e.setCanceled(true);
        });
        // Whoever leaves while they're held is put down first, or they'd come back in the air.
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || !(p.getVehicle() instanceof Seat s)) return;
            Fight<?> f = s.owner();
            s.drops();
            if (f != null && f.home() != null) p.teleportTo(f.home().x, Fight.ground(p.level(), f.home()).y, f.home().z);
        });
    }
}
