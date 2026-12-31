package darktorch.relic;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

/**
 * The Shield of Faith (relics/build-entries/06-gevurah.md): swallows the first arrow, fireball or thrown thing that would hit
 * you, from any side, then is shut for 10 seconds. It doesn't choose: a snowball empties it as well as a fireball.
 */
public final class ShieldOfFaith {
    private ShieldOfFaith() {}

    static final int SHUT = 200;
    private static final String UNTIL = "darktorch_shield_of_faith";

    static void impact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.getEntity() instanceof ServerPlayer p)) return;
        if (event.getProjectile().getOwner() == p || !Relics.isWorn(p, Relics.SHIELD_OF_FAITH.get())) return;
        long now = p.level().getGameTime();
        if (now < p.getPersistentData().getLongOr(UNTIL, 0)) return;
        p.getPersistentData().putLong(UNTIL, now + SHUT);
        event.setCanceled(true);
        RelicShow.at(p.level(), RelicShow.Kind.SHIELD, p.position().add(0, 1.1, 0), event.getProjectile().getDeltaMovement().scale(-1), 14);
        event.getProjectile().discard();
        p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.7f, 1.8f);
    }

    /** Whether the shield is open now. */
    public static boolean open(ServerPlayer p) {
        return p.level().getGameTime() >= p.getPersistentData().getLongOr(UNTIL, 0);
    }
}
