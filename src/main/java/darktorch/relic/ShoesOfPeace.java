package darktorch.relic;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.event.VanillaGameEvent;

/**
 * The Shoes of Peace (relics/build-entries/05-chesed.md): the wearer's feet set nothing off. Plates and tripwires ignore
 * them (EntityMixin), and their steps and landings send no vibration for sculk or anything else that listens. Fighting,
 * breaking and opening are heard as usual. Sneaking presses a plate on purpose.
 */
public final class ShoesOfPeace {
    private ShoesOfPeace() {}

    public static boolean unheard(Player p) {
        return !p.isShiftKeyDown() && Relics.isWorn(p, Relics.SHOES_OF_PEACE.get());
    }

    static void step(VanillaGameEvent event) {
        if (!(event.getCause() instanceof Player p) || !Relics.isWorn(p, Relics.SHOES_OF_PEACE.get())) return;
        var e = event.getVanillaEvent();
        if (e.is(GameEvent.STEP) || e.is(GameEvent.HIT_GROUND) || e.is(GameEvent.SPLASH) || e.is(GameEvent.SWIM)) event.setCanceled(true);
    }
}
