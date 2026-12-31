package darktorch.garden.fledge;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The loft's sounds, all the game's own and all soft. */
final class Sounds {
    private Sounds() {}

    /** Those who asked for quiet sounds hear them this much softer, and some not at all. */
    private static final float QUIET = 0.45f;
    /** Nobody hears any of them from further than this (blocks). */
    private static final double HEARD = 20;

    private static void play(Level level, Vec3 at, SoundEvent sound, float loud, float pitch) {
        play(level, at, sound, loud, pitch, true);
    }

    /** To each who is near, as they have asked to hear it. */
    private static void play(Level level, Vec3 at, SoundEvent sound, float loud, float pitch, boolean quietToo) {
        if (!(level instanceof ServerLevel l)) return;
        for (ServerPlayer p : l.players()) {
            if (p.position().distanceToSqr(at) > HEARD * HEARD) continue;
            boolean quiet = Lofts.settings(p).quiet();
            if (quiet && !quietToo) continue;
            p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.NEUTRAL, at.x, at.y, at.z, quiet ? loud * QUIET : loud, pitch, level.getRandom().nextLong()));
        }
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
        play(on.level(), on.position(), SoundEvents.CHICKEN_AMBIENT_BABY.value(), 0.4f, 1.1f, false);
    }

    /** Three rising notes, or one with quiet sounds. */
    static void grown(Entity on) {
        play(on.level(), on.position(), SoundEvents.PARROT_FLY, 0.8f, 1.1f);
        chirp(on);
        for (float pitch : new float[] {1, 1.26f, 1.5f}) play(on.level(), on.position(), SoundEvents.NOTE_BLOCK_CHIME.value(), 0.35f, pitch, false);
    }

    static void turned(Entity on) {
        play(on.level(), on.position(), SoundEvents.TURTLE_EGG_CRACK, 0.3f, 0.7f);
    }

    static void coo(Entity on) {
        play(on.level(), on.position(), SoundEvents.PARROT_AMBIENT, 0.5f, 0.6f);
    }
}
