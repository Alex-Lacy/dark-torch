package darktorch.garden.makeshift.parts;

import darktorch.garden.makeshift.Makeshift;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

/** One thing a player's hand can do to a makeshift. Asked in order, on the server and the client alike, until one doesn't pass. */
public interface Touch {
    /** {@code place} is the block the player is looking at: {@link Makeshift#FEET}, {@code BELLY} or {@code HEAD}. */
    InteractionResult use(Makeshift m, Player p, InteractionHand hand, int place);

    /** A player hit it, which is never an attack. Server only. True if this dealt with it. */
    default boolean hit(Makeshift m, Player p) {
        return false;
    }
}
