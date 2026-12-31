package darktorch.garden.fledge.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** An egg at one moment, on a back or in a nest. Ticks into something are less than 0 when it isn't happening. */
final class EggState extends LivingEntityRenderState {
    EggLook look = EggLook.PLAIN;
    /** In the basket, with its straps or without. A basket may carry no egg. */
    boolean basket, straps = true, egg = true;
    float clock, peep = -1, turn = -1, rock = -1, hatch = -1;
    /** How far it tips to its owner who crouches beside it, 0 to 1, and which way that is, along the box's own x and z. The mark that's up is drawn so much larger. */
    float tip, tipX, tipZ, big = 1;
    /** In a nest, the way its cracks face. */
    float yaw;
    /** The mark on its cap, and the second one it keeps, which both change partway through a turn. */
    int kept, also;
}
