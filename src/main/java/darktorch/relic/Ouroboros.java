package darktorch.relic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;

/**
 * The Ouroboros (relics/build-entries/04-daat.md): half of any damage you take comes back as healing 20 seconds later, and
 * half of any healing is taken back 20 seconds later. What is owed is paid even if the ring comes off. The ring's own
 * payments are never halved again, and what is taken back can't kill: it stops at half a heart. The debts live with the
 * server, so they don't outlast a restart.
 */
public final class Ouroboros {
    private Ouroboros() {}

    static final int AFTER = 400;
    static final float SHARE = 0.5f, FLOOR = 1;

    /** One payment due: health given (positive) or taken (negative), and when. */
    record Due(long at, float amount) {}

    private static final Map<UUID, List<Due>> OWED = new HashMap<>();
    private static boolean paying;

    static void hurt(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p) took(p, event.getHealthDamage());
    }

    /** A hurt taken, as health lost. */
    public static void took(ServerPlayer p, float amount) {
        if (paying || amount <= 0 || !Relics.isWorn(p, Relics.OUROBOROS.get())) return;
        owe(p, amount * SHARE);
    }

    static void healed(LivingHealEvent event) {
        if (paying || event.isCanceled() || !(event.getEntity() instanceof ServerPlayer p) || event.getAmount() <= 0 || !Relics.isWorn(p, Relics.OUROBOROS.get())) return;
        // Only what will really be healed: a full bar takes nothing in, so owes nothing back.
        float real = Math.min(event.getAmount(), p.getMaxHealth() - p.getHealth());
        if (real > 0) owe(p, -real * SHARE);
    }

    private static void owe(ServerPlayer p, float amount) {
        OWED.computeIfAbsent(p.getUUID(), u -> new ArrayList<>()).add(new Due(p.level().getGameTime() + AFTER, amount));
        RelicShow.works(p, Relics.OUROBOROS.get(), AFTER);
    }

    /** What is owed to (positive) or by (negative) this player, all told. */
    public static float owed(ServerPlayer p) {
        float n = 0;
        for (Due d : OWED.getOrDefault(p.getUUID(), List.of())) n += d.amount;
        return n;
    }

    /** Every tick: pays whatever has come due. */
    static void tick(ServerPlayer p) {
        pay(p, p.level().getGameTime());
    }

    /** Pays whatever is due by this time. */
    public static void pay(ServerPlayer p, long now) {
        List<Due> due = OWED.get(p.getUUID());
        if (due == null) return;
        paying = true;
        try {
            for (var it = due.iterator(); it.hasNext(); ) {
                Due d = it.next();
                if (d.at > now) continue;
                it.remove();
                if (d.amount > 0) p.heal(d.amount);
                else if (p.getHealth() > FLOOR) p.setHealth(Math.max(FLOOR, p.getHealth() + d.amount));
            }
        } finally {
            paying = false;
        }
        if (due.isEmpty()) OWED.remove(p.getUUID());
    }

    /** Death settles every debt. */
    static void forget(ServerPlayer p) {
        OWED.remove(p.getUUID());
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        OWED.clear();
    }
}
