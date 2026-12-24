package darktorch.relic;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** For a relic that changes while it's worn, so that the change is saved and its wearer sees it. */
public final class WornChange {
    private WornChange() {}

    /** Tells the panel that this very stack, already worn, is no longer what it was. Curios notices for itself. */
    public static void changed(Player player, ItemStack worn) {
        if (!Relics.ours()) return;
        var places = Relics.places(player);
        for (int i = 0; i < places.size(); i++) if (places.get(i) == worn) Relics.put(player, i, worn.copy());
    }
}
