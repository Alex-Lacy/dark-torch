package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.life.LifeActs;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.walk.Held;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The one small act each makeshift was born with, kept whatever it wears. It comes at its own moments, and now and then besides. */
public final class Habits {
    private Habits() {}

    public static final int LOOKS_BACK = 0, SNEEZES = 1, PATS_ITS_HEAD = 2, COUNTS = 3, SPINS = 4, HUMS = 5, WAVES = 6, TRIPS = 7, STANDS_ON_ONE = 8, HIDES_ITS_DOTS = 9, DAWDLES = 10, STRAIGHTENS = 11;
    /** Ticks between one and the next: at a moment that calls for it, and by itself. */
    private static final int SOON = 60, NOW_AND_THEN = 130, AND_UP_TO = 110;

    /** How near its friend is when it's beside it. */
    private static final double BESIDE = 1.6;
    /** Ticks into a sneeze that it is out. */
    public static final int SNEEZED = 8;

    /** What it was doing a tick ago, to tell when a moment has come. */
    private static final class Was {
        boolean going, living;
        BlockState[] blocks;
        long last, next;
        /** It has spun, and sits down next. */
        boolean sits;
        /** What it was seen doing a tick ago, and how many times it has done this, and any other small thing, of its own accord. */
        int act, own, other;
        /** When what it does before it lies down is over. */
        long lies;
    }

    /** Of all the small things it does by itself, at least one in this many is what it was born to do. */
    private static final int SHARE = 3;

    private static Was was(Makeshift m) {
        return (Was) m.notes.computeIfAbsent("habit", k -> new Was());
    }

    /** Whether one more of anything else would leave its habit less than its share. */
    public static boolean owed(Makeshift m) {
        Was was = was(m);
        return was.other >= (SHARE - 1) * was.own + 1 && m.block(Makeshift.HEAD) != null;
    }

    /** Its habit, now. It will be a while before it comes again by itself. */
    static void shows(Makeshift m) {
        Was was = was(m);
        was.last = m.level().getGameTime();
        was.next = was.last + NOW_AND_THEN + m.getRandom().nextInt(AND_UP_TO);
        show(m, m.habit());
    }

    public static boolean showing(Makeshift m) {
        return habitual(m.act());
    }

    /** Whether an act is one of the born habits. */
    public static boolean habitual(int act) {
        return act >= PlayActs.HABIT && act < PlayActs.HABIT + Makeshift.HABITS || act == PlayActs.STRAIGHTENS_ITS_OWN;
    }

    private static void counts(Makeshift m, Was was) {
        int act = m.act();
        boolean began = act != was.act || act != 0 && m.into(0) == 0;
        if (began && habitual(act)) was.own++;
        else if (began && (Move.ofAct(act) != null || act == PlayActs.TAPS_BROW)) was.other++;
    }

    /**
     * It has just lain down to sleep: some have something to do before that. Nobody has seen it lie down yet, so it does that instead, and
     * lies down as soon as it's over. Whatever put it to sleep doesn't know, and only sees to it that it does in the end.
     */
    private static void lies(Makeshift m, Was was) {
        long now = m.level().getGameTime();
        if (now == was.lies && m.act() == 0 && new Living.Sleeps().wants(m)) m.act(LifeActs.SLEEP);
        if (m.act() != LifeActs.SLEEP || was.act == LifeActs.SLEEP || now <= was.lies + 1 || was.act == PlayActs.SIT || was.act == PlayActs.HABIT + SPINS) return;
        m.act(0);
        int first = beforeSitting(m);
        if (first > 0) was.lies = now + first;
        else m.act(LifeActs.SLEEP);
    }

    public static void tick(Makeshift m) {
        Was was = was(m);
        lies(m, was);
        tick(m, was);
        counts(m, was);
        was.act = m.act();
    }

    private static void tick(Makeshift m, Was was) {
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
        if (!PlayActs.idle(m) || Knocked.sliding(m) || m.block(Makeshift.HEAD) == null) return;
        if (was.sits) {
            was.sits = false;
            was.last = now;
            if (PlayActs.play(m, PlayActs.SIT)) Held.hold(m, PlayActs.length(PlayActs.SIT));
            return;
        }
        if (now - was.last < SOON) return;
        // Now and then can wait, when one of its moves has waited too long already.
        boolean when = now >= was.next && !Performs.waits(m) || switch (m.habit()) {
            case LOOKS_BACK -> sets;
            case COUNTS -> stops;
            case HUMS -> going && now % 20 == 0;
            case WAVES -> now % 10 == 0 && passing(m) != null;
            case HIDES_ITS_DOTS -> now % 5 == 0 && watchedByOwner(m);
            default -> false;
        };
        // Sent somewhere, it doesn't dawdle.
        if (!when || m.sent != null && (m.habit() == TRIPS || m.habit() == DAWDLES || m.habit() == SPINS)) return;
        // Its owner is just home, and is greeted in the middle of whatever it does. A spin has to come out in sitting down, so that waits.
        if (m.habit() == SPINS && new Living.Greets().wants(m)) return;
        if (m.habit() == TRIPS && !going && m.getRandom().nextInt(3) != 0) {
            was.next = now + SOON;
            return;
        }
        if (m.habit() == STRAIGHTENS && friend(m, BESIDE) instanceof Makeshift f && !PlayActs.idle(f)) {
            // Its friend is in the middle of something, and that head won't keep still.
            was.next = now + 5;
            Held.hold(m, 6);
            return;
        }
        shows(m);
    }

    public static void show(Makeshift m, int habit) {
        if (habit == STRAIGHTENS) {
            straightens(m, friend(m, BESIDE));
            return;
        }
        if (!PlayActs.play(m, PlayActs.HABIT + habit)) return;
        if (habit != HUMS && habit != WAVES) Held.hold(m, PlayActs.length(PlayActs.HABIT + habit));
        switch (habit) {
            case SNEEZES -> Noise.sneeze(m, false);
            case SPINS -> was(m).sits = true;
            case PATS_ITS_HEAD -> Noise.of(m, Makeshift.HEAD, SoundType::getStepSound, 0.5f, 1.4f);
            case HUMS -> Noise.sing(m, 8, 0.45f);
            case TRIPS -> Noise.of(m, Makeshift.HEAD, SoundType::getFallSound, 0.5f, 1.2f);
            case WAVES -> {
                LivingEntity e = passing(m);
                if (e != null && !m.walk().going(m)) Knocked.turn(m, e.position().subtract(m.position()));
            }
            default -> {}
        }
    }

    /** Sets its best friend's head straight, or, with nobody beside it, its own. The friend's goes crooked again by itself. How many ticks it takes. */
    private static int straightens(Makeshift m, @Nullable Makeshift friend) {
        boolean own = friend == null || !PlayActs.idle(friend);
        int act = own ? PlayActs.STRAIGHTENS_ITS_OWN : PlayActs.HABIT + STRAIGHTENS;
        if (!PlayActs.play(m, act)) return 0;
        Held.hold(m, PlayActs.length(act));
        if (own) return PlayActs.length(act);
        Knocked.turn(m, friend.position().subtract(m.position()));
        friend.walk().halt(friend);
        PlayActs.play(friend, PlayActs.STRAIGHTENED);
        Held.hold(friend, PlayActs.length(PlayActs.STRAIGHTENED));
        return PlayActs.length(act);
    }

    /** Beside its friend, having come over to be there: some see to their friend's head before anything else, or as soon as they've said hello. */
    public static void settlesBeside(Makeshift m, boolean greets) {
        if (m.habit() != STRAIGHTENS) return;
        Was was = was(m);
        was.last = 0;
        was.next = m.level().getGameTime() + (greets ? PlayActs.length(PlayActs.GREET) : 0);
        Held.hold(m, 10);
    }

    /** What some do before they settle down to sleep, and how many ticks it takes them. */
    public static int beforeSitting(Makeshift m) {
        if (!PlayActs.free(m) || m.act() == PlayActs.SIT || m.headOut() || Knocked.sliding(m) || m.block(Makeshift.HEAD) == null) return 0;
        if (m.habit() == SPINS) {
            PlayActs.play(m, PlayActs.HABIT + SPINS);
            Held.hold(m, PlayActs.length(PlayActs.HABIT + SPINS));
            return PlayActs.length(PlayActs.HABIT + SPINS);
        }
        Makeshift friend = m.habit() == STRAIGHTENS ? friend(m, BESIDE) : null;
        return friend != null && PlayActs.idle(friend) ? straightens(m, friend) : 0;
    }

    /** What is heard partway through: the second of two notes, the sneeze itself, and a head being set straight. */
    public static void beats(Makeshift m) {
        int t = (int) m.into(0);
        if (m.act() == PlayActs.HABIT + HUMS && t == 12) Noise.sing(m, 13, 0.45f);
        if (m.act() == PlayActs.HABIT + SNEEZES && t == SNEEZED) {
            Noise.sneeze(m, true);
            if (m.family(Makeshift.HEAD) == Family.HAY) Knocked.straw(m);
        }
        if ((m.act() == PlayActs.STRAIGHTENED || m.act() == PlayActs.STRAIGHTENS_ITS_OWN) && (t == 9 || t == 14)) Noise.of(m, Makeshift.HEAD, SoundType::getPlaceSound, 0.4f, 1.3f);
    }

    private static @Nullable LivingEntity passing(Makeshift m) {
        List<LivingEntity> all = m.level().getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(3.5, 1, 3.5), e -> e != m && Glances.minds(e) && Glances.moves(e));
        return all.isEmpty() ? null : all.getFirst();
    }

    public static @Nullable Player owner(Makeshift m) {
        return m.owner == null ? null : m.level().getPlayerByUUID(m.owner);
    }

    private static boolean watchedByOwner(Makeshift m) {
        Player p = owner(m);
        if (p == null || p.distanceTo(m) > 6) return false;
        Vec3 to = m.getEyePosition().subtract(p.getEyePosition()).normalize();
        return p.getViewVector(1).dot(to) > 0.985 && p.hasLineOfSight(m);
    }

    /** Its best friend, if that one is up and about this near. */
    public static @Nullable Makeshift friend(Makeshift m, double within) {
        Record r = Records.of(m);
        var best = r.bestFriend();
        if (best == null) return null;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(within), o -> o != m && best.equals(o.record))) return o;
        return null;
    }
}
