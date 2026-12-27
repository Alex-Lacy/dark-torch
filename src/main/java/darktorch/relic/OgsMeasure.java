package darktorch.relic;

import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/**
 * Og's Measure (relics/build-entries/16-first-builds-2026-12-27.md; a first build, for AL's review): what you strike with a melee
 * blow swells to half again its size for 8 seconds. Another blow starts the 8 seconds again and doesn't stack. Bosses and minibosses
 * don't grow; players grow by a quarter, and only where fighting between you is allowed. Something swollen where it doesn't fit is
 * put where it does.
 */
public final class OgsMeasure {
    private OgsMeasure() {}

    static final Identifier ID = DarkTorchMod.id("ogs_measure");
    public static final double SWELL = 0.5, SWELL_PLAYER = 0.25;
    public static final int LASTS = 20 * 8;

    private record Swollen(ServerLevel level, long until) {}
    private static final Map<UUID, Swollen> SWOLLEN = new HashMap<>();

    static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        SWOLLEN.clear();
    }

    static void struck(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        var source = event.getSource();
        if (!(source.getEntity() instanceof ServerPlayer p) || source.getDirectEntity() != p || !source.is(DamageTypes.PLAYER_ATTACK)) return;
        if (Relics.isWorn(p, Relics.OGS_MEASURE.get())) swell(p, event.getEntity());
    }

    /** Returns whether it swelled. */
    public static boolean swell(ServerPlayer by, LivingEntity e) {
        if (!e.isAlive() || !(e.level() instanceof ServerLevel level) || ClarentItem.great(e) || ClarentItem.huge(e)) return false;
        if (e instanceof Player other && !by.canHarmPlayer(other)) return false;
        var scale = e.getAttribute(Attributes.SCALE);
        if (scale == null) return false;
        scale.addOrUpdateTransientModifier(new AttributeModifier(ID, e instanceof Player ? SWELL_PLAYER : SWELL, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        SWOLLEN.put(e.getUUID(), new Swollen(level, level.getGameTime() + LASTS));
        MustardSeed.fit(e);
        return true;
    }

    /** It goes down again. */
    public static void wane(LivingEntity e) {
        SWOLLEN.remove(e.getUUID());
        var scale = e.getAttribute(Attributes.SCALE);
        if (scale != null && scale.getModifier(ID) != null) {
            scale.removeModifier(ID);
            MustardSeed.fit(e);
        }
    }

    static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (SWOLLEN.isEmpty()) return;
        for (Iterator<Map.Entry<UUID, Swollen>> it = SWOLLEN.entrySet().iterator(); it.hasNext(); ) {
            var en = it.next();
            Swollen s = en.getValue();
            if (s.level.getGameTime() < s.until) continue;
            it.remove();
            if (s.level.getEntity(en.getKey()) instanceof LivingEntity e) {
                var scale = e.getAttribute(Attributes.SCALE);
                if (scale != null) scale.removeModifier(ID);
                MustardSeed.fit(e);
            }
        }
    }
}
