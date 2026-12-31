package darktorch.garden.fledge.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.jspecify.annotations.Nullable;

/** An egg at one moment, on a back or in a nest. Ticks into something are less than 0 when it isn't happening. */
final class EggState extends LivingEntityRenderState {
    EggLook look = EggLook.PLAIN;
    /** The colour being climbed over, and how high the new one is. */
    @Nullable String under;
    int filled;
    /** In the basket, with its straps or without. A basket may carry no egg. */
    boolean basket, straps = true, egg = true;
    float clock, peep = -1, turn = -1, rock = -1, hatch = -1;
    /** In a nest, the way its cracks face. */
    float yaw;
    /** The mark on its cap, which changes partway through a turn. */
    int kept;
}
