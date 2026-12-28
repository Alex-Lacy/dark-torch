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
 * after they opened. A flying mob drops out of the air. A player is never dropped (the council's rule): they're held in a glide,
 * out of any flight, unable to climb, sinking slowly, and taking no fall from it.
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
        if (e instanceof ServerPlayer p) glide(p);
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
            if (e instanceof ServerPlayer p) glide(p);
            else if (!e.onGround()) {
                Vec3 v = e.getDeltaMovement();
                e.setDeltaMovement(v.x * 0.6, Math.min(v.y, -0.6), v.z * 0.6);
                e.needsSync = true;
            }
        }
    }

    /** How fast a held glide sinks, at most and at least, in blocks a tick. */
    static final double SINKS_FASTEST = -0.25, SINKS_SLOWEST = -0.05;

    /** One tick of a held glide: no flight, no climbing, a slow sink, no fall. */
    static void glide(ServerPlayer p) {
        if (p.onGround() || p.getAbilities().instabuild || p.isSpectator() || p.isInWater()) return;
        if (p.getAbilities().flying) {
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
        Vec3 v = p.getDeltaMovement();
        double y = Math.max(SINKS_FASTEST, Math.min(SINKS_SLOWEST, v.y));
        if (y != v.y) {
            p.setDeltaMovement(v.x, y, v.z);
            p.needsSync = true;
        }
        p.resetFallDistance();
    }

    public static void forget(Entity e) {
        SHUT.remove(e.getUUID());
        OPENED.remove(e.getUUID());
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        SHUT.clear();
        OPENED.clear();
    }
}
