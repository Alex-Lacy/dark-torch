package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.walk.Held;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The one small act each makeshift was born with, kept whatever it wears. It comes at its own moments, and now and then besides. */
final class Habits {
    private Habits() {}

    static final int LOOKS_BACK = 0, SNEEZES = 1, PATS_ITS_HEAD = 2, COUNTS = 3, SPINS = 4, HUMS = 5, WAVES = 6, TRIPS = 7, STANDS_ON_ONE = 8, HIDES_ITS_DOTS = 9, DAWDLES = 10, STRAIGHTENS = 11;
    /** Ticks between one and the next: at a moment that calls for it, and by itself. */
    private static final int SOON = 60, NOW_AND_THEN = 130, AND_UP_TO = 110;

    /** What it was doing a tick ago, to tell when a moment has come. */
    private static final class Was {
        boolean going, living;
        BlockState[] blocks;
        long last, next;
    }

    static void tick(Makeshift m) {
        Was was = (Was) m.notes.computeIfAbsent("habit", k -> new Was());
        long now = m.level().getGameTime();
        boolean going = m.walk().going(m), living = m.act() >= 10 && !PlayActs.ours(m.act()), sets = going && !was.going, stops = !going && was.going, rises = was.living && !living;
        boolean swapped = false;
        BlockState[] wears = {m.block(0), m.block(1), m.block(2)};
        if (was.blocks != null) for (int i = 0; i < 3; i++) swapped |= wears[i] != was.blocks[i];
        was.going = going;
        was.living = living;
        was.blocks = wears;
        if (swapped && m.habit() == SNEEZES || rises && m.habit() == PATS_ITS_HEAD) was.next = Math.min(was.next, now + 12);
        if (was.next == 0) was.next = now + 40 + m.getRandom().nextInt(AND_UP_TO);
        if (!PlayActs.idle(m) || Knocked.sliding(m) || m.block(Makeshift.HEAD) == null || now - was.last < SOON) return;
        boolean when = now >= was.next || switch (m.habit()) {
            case LOOKS_BACK -> sets;
            case COUNTS, SPINS -> stops;
            case HUMS -> going && now % 20 == 0;
            case WAVES -> now % 10 == 0 && passing(m) != null;
            case HIDES_ITS_DOTS -> now % 5 == 0 && watchedByOwner(m);
            case STRAIGHTENS -> now % 20 == 0 && !going && friend(m, 1.6) != null;
            default -> false;
        };
        // Sent somewhere, it doesn't dawdle.
        if (!when || m.sent != null && (m.habit() == TRIPS || m.habit() == DAWDLES || m.habit() == SPINS)) return;
        if (m.habit() == TRIPS && !going && m.getRandom().nextInt(3) != 0) {
            was.next = now + SOON;
            return;
        }
        was.last = now;
        was.next = now + NOW_AND_THEN + m.getRandom().nextInt(AND_UP_TO);
        show(m, m.habit());
    }

    static void show(Makeshift m, int habit) {
        if (!PlayActs.play(m, PlayActs.HABIT + habit)) return;
        if (habit != HUMS && habit != WAVES) Held.hold(m, PlayActs.length(PlayActs.HABIT + habit));
        switch (habit) {
            case SNEEZES -> Noise.make(m, SoundEvents.PANDA_SNEEZE, 0.6f, 1.9f - m.family(Makeshift.HEAD).weight * 0.18f);
            case PATS_ITS_HEAD -> Noise.of(m, Makeshift.HEAD, SoundType::getStepSound, 0.5f, 1.4f);
            case HUMS -> Noise.sing(m, 8, 0.45f);
            case TRIPS -> Noise.of(m, Makeshift.HEAD, SoundType::getFallSound, 0.5f, 1.2f);
            case WAVES -> {
                LivingEntity e = passing(m);
                if (e != null && !m.walk().going(m)) Knocked.turn(m, e.position().subtract(m.position()));
            }
            case STRAIGHTENS -> {
                Makeshift f = friend(m, 1.6);
                if (f != null) Knocked.turn(m, f.position().subtract(m.position()));
            }
            default -> {}
        }
    }

    /** The second of its two notes. */
    static void hum(Makeshift m) {
        if (m.act() == PlayActs.HABIT + HUMS && (int) m.into(0) == 12) Noise.sing(m, 13, 0.45f);
    }

    private static @Nullable LivingEntity passing(Makeshift m) {
        List<LivingEntity> all = m.level().getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(3.5, 1, 3.5), e -> e != m && !e.isSpectator() && e.getDeltaMovement().horizontalDistance() > 0.02);
        return all.isEmpty() ? null : all.getFirst();
    }

    static @Nullable Player owner(Makeshift m) {
        return m.owner == null ? null : m.level().getPlayerByUUID(m.owner);
    }

    private static boolean watchedByOwner(Makeshift m) {
        Player p = owner(m);
        if (p == null || p.distanceTo(m) > 6) return false;
        Vec3 to = m.getEyePosition().subtract(p.getEyePosition()).normalize();
        return p.getViewVector(1).dot(to) > 0.985 && p.hasLineOfSight(m);
    }

    /** Its best friend, if that one is up and about this near. */
    static @Nullable Makeshift friend(Makeshift m, double within) {
        Record r = Records.of(m);
        var best = r.bestFriend();
        if (best == null) return null;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(within), o -> o != m && best.equals(o.record))) return o;
        return null;
    }
}
