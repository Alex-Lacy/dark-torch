package darktorch.garden.fledge;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The loft's sounds (spec 14), all soft. Each has its own name in the loft's sounds.json, so a resource pack can change any one of them. */
final class Sounds {
    private Sounds() {}

    static final String NAMESPACE = "darktorch_garden_fledge";

    /** Those who asked for quiet sounds hear them this much softer. */
    private static final float QUIET = 0.45f;
    /** Nobody hears any of them from further than this (blocks). */
    private static final double HEARD = 20;

    /** Every one there is, by the name it has in that file. */
    static final List<String> NAMES = new ArrayList<>();

    /** One sound. The client looks its name up; nothing on the server has to know it. */
    private static Holder<SoundEvent> own(String name) {
        NAMES.add(name);
        return Holder.direct(SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(NAMESPACE, name)));
    }

    private static final Holder<SoundEvent> PEEP = own("peep"), TAP = own("tap"), CHIRP = own("chirp"), NOTE = own("note"), HUM = own("hum"), COO = own("coo"), RUSTLE = own("rustle"), SNAP = own("snap"),
            THUMP = own("thump"), WINGS = own("wings"), WINGS_SOFT = own("wings_soft"), LAY = own("lay"), CREAK = own("creak"), STRAW = own("straw"), TURN = own("turn"), SHAKE = own("shake"), BEAT = own("beat");

    /** To each who is near: one sound for those who asked for quiet, one for those who didn't. Null is silence. */
    private static void play(Level level, Vec3 at, Holder<SoundEvent> quiet, Holder<SoundEvent> full, float loud, float pitch) {
        if (!(level instanceof ServerLevel l)) return;
        for (ServerPlayer p : l.players()) {
            if (p.position().distanceToSqr(at) > HEARD * HEARD) continue;
            send(p, at, quiet, full, loud, pitch);
        }
    }

    private static void send(ServerPlayer p, Vec3 at, Holder<SoundEvent> quiet, Holder<SoundEvent> full, float loud, float pitch) {
        boolean soft = Lofts.settings(p).quiet();
        Holder<SoundEvent> sound = soft ? quiet : full;
        if (sound != null) p.connection.send(new ClientboundSoundPacket(sound, SoundSource.NEUTRAL, at.x, at.y, at.z, soft ? loud * QUIET : loud, pitch, p.level().getRandom().nextLong()));
    }

    private static void play(Entity on, Holder<SoundEvent> sound, float loud, float pitch) {
        play(on.level(), on.position(), sound, sound, loud, pitch);
    }

    /** The trip has begun: one low hum, for the one who carries the egg. */
    static void begun(ServerPlayer p) {
        send(p, p.position(), null, HUM, 0.35f, 0.5f);
    }

    /** From inside the shell, once for each new crack. */
    static void peep(Entity on) {
        play(on.level(), on.position().add(0, 1, 0), PEEP, PEEP, 0.5f, 1.4f);
    }

    static void tap(Entity on) {
        play(on, TAP, 0.5f, 1.3f);
    }

    static void chirp(Entity on) {
        play(on, CHIRP, 0.6f, 1.2f);
    }

    static void wings(Entity on) {
        play(on.level(), on.position(), WINGS_SOFT, WINGS, 0.5f, 0.8f);
    }

    static void laid(Entity on) {
        play(on, LAY, 0.4f, 0.8f);
    }

    /** An egg into the basket or out of it. */
    static void straw(Entity on) {
        play(on, STRAW, 0.5f, 1.2f);
    }

    /** A bird on somebody's back leans out. */
    static void rustle(Entity on) {
        play(on, RUSTLE, 0.4f, 1.2f);
    }

    static void shrug(Entity on) {
        play(on, SHAKE, 0.4f, 1.3f);
    }

    /** The wings open wide: this is when to press. */
    static void flare(Entity on) {
        play(on.level(), on.position(), RUSTLE, SNAP, 0.9f, 1.5f);
    }

    static void caught(Entity on) {
        play(on, THUMP, 0.7f, 0.8f);
        play(on.level(), on.position(), null, CHIRP, 0.4f, 1.1f);
    }

    /** Caught on the beat: one soft note, before its feet touch. */
    static void beat(Entity on) {
        play(on, BEAT, 0.5f, 1.2f);
    }

    /** The three notes at a crown landing, and how long there is from one to the next (ticks). */
    static final int NOTES = 3, NOTE_APART = 4;
    private static final float[] RISE = {1, 1.26f, 1.5f};

    /** The crown lands: a chirp with quiet sounds, otherwise three rising notes, one at a time. The same for every crown. */
    static void hatched(Entity on, int note) {
        play(on.level(), on.position(), note == 0 ? CHIRP : null, NOTE, note == 0 ? 0.6f : 0.35f, note == 0 ? 1 : RISE[note]);
    }

    /** A chick has its feathers. */
    static void grown(Entity on) {
        wings(on);
        chirp(on);
    }

    static void turned(Entity on) {
        play(on, TURN, 0.3f, 0.7f);
    }

    static void coo(Entity on) {
        play(on, COO, 0.5f, 0.6f);
    }

    /** A perch gives under a bird. */
    static void creak(Level level, Vec3 at) {
        play(level, at, CREAK, CREAK, 0.5f, 0.6f);
    }
}
