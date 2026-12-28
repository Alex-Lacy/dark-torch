package darktorch.relic;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The Red Death (abyss-relics.md 30.1): Briah, face, unique. Every hit its wearer lands marks the target for 30 seconds:
 * it cannot regenerate, and it bleeds half a heart every 2 seconds for 6 seconds (a new hit restarts the bleed, it
 * doesn't stack). The bleed ignores armour and leaves a player on half a heart rather than killing them. The price: the
 * wearer has no natural healing at all while it's worn. Instant healing still works, on both.
 *
 * <p>Natural healing is told from instant healing by size: a heal of one point or less (regeneration, a full stomach,
 * a mob's own mending, Chesed's rain) is stopped; a bigger one (a potion, a golden apple) is not. The Balm of Gilead sets
 * health directly, so it's never stopped.
 *
 * <p>Not built yet: a mob wearing it (no mob wears relics yet). PROVISIONAL numbers, not yet confirmed by Balance: 30
 * seconds, half a heart every 2 seconds for 6, the half-heart floor (the Relics thread's proposal, not AL's).
 */
public final class RedDeath {
    private RedDeath() {}

    public static final int MARK = 600, BLEED = 120, EVERY = 40;
    public static final float DRIP = 1;

    /** Who is marked, until when, and until when they bleed. */
    private record Mark(ServerLevel level, long until, long bleeds) {}

    private static final Map<UUID, Mark> MARKED = new HashMap<>();

    public static boolean marked(LivingEntity e) {
        Mark m = MARKED.get(e.getUUID());
        return m != null && m.until > e.level().getGameTime();
    }

    static boolean wears(LivingEntity e) {
        return Relics.isWorn(e, Relics.RED_DEATH.get());
    }

    /** A landed hit marks its target. */
    static void hit(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity by) || by == event.getEntity() || !wears(by)) return;
        if (event.getInflictedDamage() <= 0 || !(event.getEntity().level() instanceof ServerLevel level)) return;
        mark(level, event.getEntity());
    }

    public static void mark(ServerLevel level, LivingEntity e) {
        long now = level.getGameTime();
        MARKED.put(e.getUUID(), new Mark(level, now + MARK, now + BLEED));
    }

    /** Neither the marked nor the wearer mend by themselves. */
    static void heal(LivingHealEvent event) {
        LivingEntity e = event.getEntity();
        if (event.getAmount() > 1.01f) return;
        if (marked(e) || wears(e)) event.setCanceled(true);
    }

    /** The bleed, every 2 seconds while it lasts. */
    static void tick(ServerTickEvent.Post event) {
        if (MARKED.isEmpty()) return;
        var it = MARKED.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            Mark m = en.getValue();
            long now = m.level.getGameTime();
            if (m.until <= now) {
                it.remove();
                continue;
            }
            if (now >= m.bleeds || (m.bleeds - now) % EVERY != 0) continue;
            if (!(m.level.getEntity(en.getKey()) instanceof LivingEntity e) || !e.isAlive()) continue;
            bleed(m.level, e);
        }
    }

    public static void bleed(ServerLevel level, LivingEntity e) {
        float drip = e instanceof Player ? Math.min(DRIP, e.getHealth() - 1) : DRIP;
        if (drip <= 0) return;
        e.setInvulnerableTime(0);
        e.damageCooldownTime = 0;
        e.hurtServer(level, level.damageSources().magic(), drip);
        level.sendParticles(new DustParticleOptions(0x9A0E12, 1f), e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), 6, 0.25, 0.3, 0.25, 0);
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        MARKED.clear();
    }
}
