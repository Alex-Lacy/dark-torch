package darktorch.garden.fledge.client;

import darktorch.garden.fledge.FledgeBird;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What this screen remembers of a bird between frames: what it did last, so that one act runs into the next, and which way it has been flying. */
final class Motion {
    private static final Map<FledgeBird, Motion> ALL = new WeakHashMap<>();
    /** The newest hatching's second of stillness, which other birds this near keep too (game time, blocks). */
    private static double holdBegins = -1000, holdEnds = -1000;
    private static Vec3 holdAt = Vec3.ZERO;
    private static final double HOLD_NEAR = 24;

    /** Slower than this along the ground (blocks a tick), it keeps the way it faced. */
    private static final double AIMLESS = 0.02;
    private static final float STEEPEST_UP = 45, STEEPEST_DOWN = -80;
    /** How far over it leans for each degree a tick that it turns, and at most. */
    private static final float LEANS = 4.5f, MOST_LEAN = 45;
    /** It glides when its path goes down more than the first of these, and not at all above the second (degrees); above the last it only beats. */
    private static final float GLIDES = -14, FLAPS = -4, LABOURS = 14;
    private static final float HEAD_TURNS = 75;
    /** Ticks it takes to turn its head to something. */
    private static final float TURNS_HEAD = 7;
    private static final int FLECKS = 14;

    private Does does, before = Does.SIT;
    private double since, beforeSince, changed = -1000;
    private boolean launched;
    private double last = -1;
    private float clock, beat, glide;
    private int tick = -1;
    private float yaw, yawWas, pitch, pitchWas, bank, bankWas, heading;

    static Motion of(FledgeBird bird) {
        return ALL.computeIfAbsent(bird, b -> new Motion());
    }

    static void forget() {
        ALL.clear();
        holdBegins = holdEnds = -1000;
    }

    /** Works out what a bird is doing this frame, and how much of it is still what it did before. */
    void extract(FledgeBird bird, BirdLook look, BirdLook.Doing doing, BirdState s, float partial) {
        double now = bird.level().getGameTime() + (double) partial;
        if (does == null) {
            does = doing.does();
            since = doing.since() < 0 ? now : doing.since();
            // So that no two are in step.
            clock = beat = Math.floorMod(bird.getUUID().hashCode(), 2000) / 10f;
            last = now;
            // One first seen climbing has just left a hand.
            launched = does == Does.CLIMB;
        }
        boolean again = doing.does() == does && doing.since() >= 0 && doing.since() > since + 0.5;
        // It isn't hurried off while its crown is still settling.
        boolean settling = does == Does.HATCH && doing.does() == Does.SIT && now - since < BirdArt.hatched(look) + 8;
        if (!settling && (again || doing.does() != does)) {
            launched = !does.flies() && does != Does.FLARE;
            before = does;
            beforeSince = since;
            does = doing.does();
            since = doing.since() < 0 ? now : doing.since();
            changed = now;
            beat = 0;
        }
        float passed = (float) Mth.clamp(now - last, 0, 20);
        last = now;
        watchHatching(bird, now, passed, look.order());
        if (does == Does.HATCH || now < holdBegins || now > holdEnds || bird.position().distanceToSqr(holdAt) > HOLD_NEAR * HOLD_NEAR) clock += passed;
        fly(bird, partial);

        s.look = look;
        s.does = does;
        s.before = before;
        s.into = (float) Math.max(0, now - since);
        s.beforeInto = (float) Math.max(0, now - beforeSince);
        int fade = before.fadeInto(does);
        s.much = fade == 0 ? 1 : Mth.smoothstep(Mth.clamp((float) (now - changed) / fade, 0, 1));
        s.launched = launched;
        s.clock = clock;

        float in = Mth.lerp(s.much, inFlight(before, s.beforeInto), inFlight(does, s.into));
        s.pitch = Mth.lerp(partial, pitchWas, pitch) * in;
        s.bank = Mth.lerp(partial, bankWas, bank) * in;
        s.bodyRot = Mth.rotLerp(in, bird.getYRot(partial), Mth.rotLerp(partial, yawWas, yaw));
        beats(passed, Mth.lerp(partial, pitchWas, pitch));
        s.beat = beat;
        s.glide = glide;
        look(bird, s, passed, partial);
    }

    /** How much of its body follows its path, 0 to 1. A flare pitches it up by itself, and taking off begins on its feet. */
    private float inFlight(Does d, float into) {
        if (d == Does.FLARE) return 1 - BirdArt.ramp(into, 0, 5);
        if (!d.flies()) return 0;
        return launched && d != Does.STOOP && d != Does.LATE_MISS ? BirdArt.ramp(into, 12, 28) : 1;
    }

    /** Once a tick, which way it's going, how steeply, and how hard it turns. */
    private void fly(FledgeBird bird, float partial) {
        if (bird.tickCount == tick) return;
        boolean lost = tick < 0 || bird.tickCount - tick > 3;
        tick = bird.tickCount;
        Vec3 way = new Vec3(bird.getX() - bird.xOld, bird.getY() - bird.yOld, bird.getZ() - bird.zOld);
        double along = way.horizontalDistance();
        float to = along > AIMLESS ? (float) Math.toDegrees(Math.atan2(-way.x, way.z)) : lost ? bird.getYRot() : heading;
        float up = way.lengthSqr() < AIMLESS * AIMLESS ? 0 : Mth.clamp((float) Math.toDegrees(Math.atan2(way.y, along)), STEEPEST_DOWN, STEEPEST_UP);
        float turn = lost ? 0 : Mth.wrapDegrees(to - heading);
        heading = to;
        yawWas = lost ? to : yaw;
        yaw = lost ? to : Mth.rotLerp(0.6f, yaw, to);
        pitchWas = lost ? up : pitch;
        pitch = lost ? up : Mth.lerp(0.45f, pitch, up);
        bankWas = lost ? 0 : bank;
        bank = lost ? 0 : Mth.lerp(0.3f, bank, Mth.clamp(-turn * LEANS, -MOST_LEAN, MOST_LEAN));
    }

    /** Two or three beats and then a glide; only beats on the way up, and no beats on the way down. */
    private void beats(float passed, float pitch) {
        float to = pitch < GLIDES ? 1 : pitch > FLAPS ? 0 : glide;
        glide += Mth.clamp(to - glide, -passed / 6, passed / 6);
        beat += passed;
        if (pitch > LABOURS && beat >= 18 && beat < 18 + passed + 0.5f) beat -= 18;
        beat %= 38;
    }

    /** How much it looks at something, and which way that was. */
    private float looks, lookYaw, lookPitch;

    /** What it looks at of its own accord: whoever it bobs at or comes down to, or what the server says. */
    private @Nullable Entity watches(FledgeBird bird) {
        if (does == Does.BOB) return owner(bird);
        if (bird.aim() != null) return does == Does.TUMBLE || does == Does.LATE_MISS || does == Does.BOARD || does == Does.LEAVE || does == Does.CLIMB ? null : bird.level().getPlayerByUUID(bird.aim().who());
        return does == Does.SLEEP ? null : bird.eyes();
    }

    /** A chick just out finds its owner, and looks. */
    private void look(FledgeBird bird, BirdState s, float passed, float partial) {
        if (does != Does.HATCH) {
            Entity at = watches(bird);
            looks = Mth.clamp(looks + (at != null ? passed : -passed) / TURNS_HEAD, 0, 1);
            s.looks = Mth.smoothstep(looks) * 0.9f;
            if (at != null) {
                at(at, bird, s, partial);
                lookYaw = s.lookYaw;
                lookPitch = s.lookPitch;
            }
            s.lookYaw = lookYaw;
            s.lookPitch = lookPitch;
            return;
        }
        looks = 0;
        // The shard's chick glares at the world, never at its owner.
        float until = s.look.crown() == BirdLook.Head.SHARD ? Does.CROWN_COMES : BirdArt.hatched(s.look);
        s.looks = BirdArt.ramp(s.into, Does.EYES_TURN, Does.EYES_MEET) * (1 - BirdArt.ramp(s.into, until - 4, until + 4));
        if (s.looks <= 0) return;
        at(owner(bird), bird, s, partial);
    }

    private static void at(@Nullable Entity owner, FledgeBird bird, BirdState s, float partial) {
        if (owner == null) {
            s.looks = 0;
            return;
        }
        Vec3 to = owner.getEyePosition(partial).subtract(bird.getEyePosition(partial));
        s.lookYaw = Mth.clamp(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-to.x, to.z)) - s.bodyRot), -HEAD_TURNS, HEAD_TURNS);
        // Tipped along its path it has to look less far down.
        s.lookPitch = Mth.clamp((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())) + s.pitch, -50, 60);
    }

    private static @Nullable Player owner(FledgeBird bird) {
        // One on show belongs to nobody, and looks at whoever is there.
        return bird.ownerId() == null ? bird.level().getNearestPlayer(bird, 32) : bird.level().getPlayerByUUID(bird.ownerId());
    }

    /** The other birds hold still with it, and a few flecks of shell drop when the shell does. */
    private void watchHatching(FledgeBird bird, double now, float passed, boolean order) {
        if (does != Does.HATCH) return;
        double into = now - since;
        if (into >= Does.HOLD_BEGINS - 1 && into <= Does.HOLD_ENDS) {
            holdBegins = since + Does.HOLD_BEGINS;
            holdEnds = since + Does.HOLD_ENDS;
            holdAt = bird.position();
        }
        // For an order bird they do it again as its crown lands, and longer.
        if (order && into >= Does.CROWN_COMES && into <= Does.CROWN_COMES + Does.STARED_AT) {
            holdBegins = since + Does.CROWN_COMES;
            holdEnds = holdBegins + Does.STARED_AT;
            holdAt = bird.position();
        }
        if (into < Does.SHELL_FALLS || into - passed >= Does.SHELL_FALLS) return;
        RandomSource random = bird.getRandom();
        for (int i = 0; i < FLECKS; i++) {
            double angle = random.nextDouble() * Mth.TWO_PI, out = 0.25 + random.nextDouble() * 0.1;
            bird.level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, Items.EGG), bird.getX() + Math.cos(angle) * out, bird.getY() + 0.3 + random.nextDouble() * 0.3,
                    bird.getZ() + Math.sin(angle) * out, Math.cos(angle) * 0.05, 0.06, Math.sin(angle) * 0.05);
        }
    }
}
