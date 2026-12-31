package darktorch.garden.fledge.client;

import darktorch.garden.fledge.Flair;
import darktorch.garden.fledge.Grade;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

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
    /** How well it flies, or flew here, or null if that doesn't show; and what that adds: see {@link Flourish}. */
    @Nullable Grade grade;
    Flair flair = Flair.NONE;
    /** How far aside it's drawn from where it is, where its ribbons are from, and them. */
    Vec3 slides = Vec3.ZERO;
    @Nullable String ribbon;
    Flourish.@Nullable Drawn flourish;
    /** Not a bird but an egg on show: only {@link FledgeShow} makes these. */
    EggState egg;
}
