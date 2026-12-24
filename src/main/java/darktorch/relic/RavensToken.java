package darktorch.relic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Raven's Token (abyss-relics.md section 9 and 747): Husk, carried. Binah's and Netzach's ravens follow its carrier
 * and settle near them wherever they stop; near the carrier they clean husks, and they don't steal what the carrier
 * drops. The ravens' own code asks this class: {@link #leader} for whom to follow and where to settle, and
 * {@link #spares} before taking a dropped item.
 */
public final class RavensToken {
    private RavensToken() {}

    /** How far a raven notices a carrier, and how close it settles. */
    public static final double NOTICE = 48, SETTLE = 6;

    public static boolean carries(Player p) {
        return Relics.carries(p, Relics.RAVENS_TOKEN.get());
    }

    /** The nearest carrier this raven should follow, or null. */
    @Nullable
    public static ServerPlayer leader(Entity raven) {
        if (!(raven.level() instanceof ServerLevel level)) return null;
        ServerPlayer best = null;
        double least = NOTICE * NOTICE;
        for (ServerPlayer p : level.players()) {
            double d = p.distanceToSqr(raven);
            if (d < least && p.isAlive() && !p.isSpectator() && carries(p)) {
                least = d;
                best = p;
            }
        }
        return best;
    }

    /** Where a raven following this carrier should settle: a spot of its own a few blocks off, steady per raven. */
    public static Vec3 settle(ServerPlayer carrier, Entity raven) {
        double a = (raven.getId() * 2.399963) % (Math.PI * 2);
        return carrier.position().add(Math.cos(a) * SETTLE, 1.5, Math.sin(a) * SETTLE);
    }

    /** Whether a raven should leave this dropped item alone: it was dropped by a carrier. */
    public static boolean spares(net.minecraft.world.entity.item.ItemEntity item) {
        if (!(item.getOwner() instanceof Player p)) return false;
        return carries(p);
    }
}
