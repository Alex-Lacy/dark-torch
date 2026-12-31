package darktorch.garden.fledge.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A bird at one moment, wherever it's drawn. Its models take everything from this, because they're posed long after it is made. */
final class BirdState extends LivingEntityRenderState {
    BirdLook look;
    Does does = Does.SIT, before = Does.SIT;
    /** Ticks into what it does, and into what it did; and how much of it is the new one. */
    float into, beforeInto, much = 1;
    /** Runs for as long as the bird does, but not while a hatching holds everything still. */
    float clock;
    /** Where it is in a wingbeat, and how much it glides instead (0 to 1). It took off from sitting if it launched. */
    float beat, glide;
    boolean launched;
    /** Degrees: up along its path, and over to one side. */
    float pitch, bank;
    /** Degrees its head turns from straight ahead, and down; and how much of that it does. */
    float lookYaw, lookPitch, looks;
    /** On somebody's back only its breast and head show; leaning out, its wings too. */
    boolean basket;
    /** How far down it ducks and how far out it leans, in ticks of DUCK, and 0 to 1. */
    float duck, lean;
    /** How much it shakes its head, 0 to 1. */
    float shakes;
    /** Not a bird but an egg on show: only {@link FledgeShow} makes these. */
    EggState egg;
}
