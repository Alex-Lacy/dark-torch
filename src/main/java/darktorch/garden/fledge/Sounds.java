package darktorch.garden.fledge;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The loft's sounds, all the game's own and all soft. */
final class Sounds {
    private Sounds() {}

    private static void play(Level level, Vec3 at, SoundEvent sound, float loud, float pitch) {
        level.playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, loud, pitch);
    }

    /** From inside the shell, once for each new crack. */
    static void peep(Entity on) {
        play(on.level(), on.position().add(0, 1, 0), SoundEvents.CHICKEN_AMBIENT_BABY.value(), 0.5f, 1.4f);
    }

    static void tap(Entity on) {
        play(on.level(), on.position(), SoundEvents.TURTLE_EGG_CRACK, 0.5f, 1.3f);
    }

    static void chirp(Entity on) {
        play(on.level(), on.position(), SoundEvents.CHICKEN_AMBIENT_BABY.value(), 0.6f, 1.2f);
    }

    static void wings(Entity on) {
        play(on.level(), on.position(), SoundEvents.PARROT_FLY, 0.5f, 0.8f);
    }

    static void laid(Entity on) {
        play(on.level(), on.position(), SoundEvents.CHICKEN_EGG, 0.4f, 0.8f);
    }

    /** An egg into the basket or out of it. */
    static void straw(Entity on) {
        play(on.level(), on.position(), SoundEvents.GRASS_PLACE, 0.5f, 1.2f);
    }

    /** The wings snap wide: this is when to press. */
    static void flare(Entity on) {
        play(on.level(), on.position(), SoundEvents.PARROT_FLY, 0.9f, 1.5f);
    }

    static void caught(Entity on) {
        play(on.level(), on.position(), SoundEvents.WOOL_FALL, 0.7f, 0.8f);
        play(on.level(), on.position(), SoundEvents.CHICKEN_AMBIENT_BABY.value(), 0.4f, 1.1f);
    }

    /** Three rising notes, or one with quiet sounds. */
    static void grown(Entity on) {
        play(on.level(), on.position(), SoundEvents.PARROT_FLY, 0.8f, 1.1f);
        chirp(on);
    }

    static void turned(Entity on) {
        play(on.level(), on.position(), SoundEvents.TURTLE_EGG_CRACK, 0.3f, 0.7f);
    }

    static void coo(Entity on) {
        play(on.level(), on.position(), SoundEvents.PARROT_AMBIENT, 0.5f, 0.6f);
    }
}
