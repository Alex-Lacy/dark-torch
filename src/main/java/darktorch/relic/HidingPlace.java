package darktorch.relic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/**
 * The Hiding Place: sneak and keep still and you turn to two stones, stacked, of whatever stone is about
 * (relics/round-2026-12-29-a.md section 8, and the panel's notes in section 10).
 */
public final class HidingPlace {
    private HidingPlace() {}

    /**
     * What the stacked stones give when they're mined: the relic, if none is out, and that claims it; otherwise nothing, and the find
     * gives its bones. Only the first skeleton opened while none is held gets it.
     */
    public static ItemStack gift(ServerLevel level) {
        return RelicRegister.of(level).claim(Relics.HIDING_PLACE.get()) ? new ItemStack(Relics.HIDING_PLACE.get()) : ItemStack.EMPTY;
    }
}
