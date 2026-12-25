package darktorch.relic;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Closing wings, under the shared 10 second rule: a flier whose wings were closed can't have them closed again until 10 seconds
 * after they opened. A player is grounded (no wings, no elytra, no flight); a flying mob drops out of the air.
 */
public final class Wings {
    private Wings() {}

    public static final int RULE = 20 * 10;
    private record Shut(ServerLevel level, long until) {}
    private static final Map<UUID, Shut> SHUT = new HashMap<>();
    private static final Map<UUID, Long> OPENED = new HashMap<>();

    /** Returns whether they closed. */
    public static boolean close(LivingEntity e, int ticks) {
        if (!(e.level() instanceof ServerLevel level)) return false;
        long now = level.getGameTime();
        if (SHUT.containsKey(e.getUUID()) || now < OPENED.getOrDefault(e.getUUID(), Long.MIN_VALUE / 2) + RULE) return false;
        SHUT.put(e.getUUID(), new Shut(level, now + ticks));
        if (e instanceof ServerPlayer p) darktorch.warden.Grounding.ground(p, ticks);
        return true;
    }

    public static boolean closed(Entity e) {
        return SHUT.containsKey(e.getUUID());
    }

    /** Every server tick: shut fliers fall. */
    static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (SHUT.isEmpty()) return;
        for (Iterator<Map.Entry<UUID, Shut>> it = SHUT.entrySet().iterator(); it.hasNext(); ) {
            var en = it.next();
            Shut s = en.getValue();
            long now = s.level.getGameTime();
            Entity e = s.level.getEntity(en.getKey());
            if (e == null || !e.isAlive() || now >= s.until) {
                it.remove();
                OPENED.put(en.getKey(), now);
                continue;
            }
            if (!(e instanceof ServerPlayer) && !e.onGround()) {
                Vec3 v = e.getDeltaMovement();
                e.setDeltaMovement(v.x * 0.6, Math.min(v.y, -0.6), v.z * 0.6);
                e.needsSync = true;
            }
        }
    }

    public static void forget(Entity e) {
        SHUT.remove(e.getUUID());
        OPENED.remove(e.getUUID());
    }
}
