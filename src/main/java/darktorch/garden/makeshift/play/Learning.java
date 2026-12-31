package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.SoundType;
import org.jspecify.annotations.Nullable;

/**
 * Its signature moves: played now and then by whoever's feet or mark know them, learned for good by being patted in the act three times or by
 * watching a best friend ten times, and played ever after in whatever body it wears.
 */
public final class Learning {
    private Learning() {}

    static final int PATS = 3, WATCHES = 10;
    private static final double WATCHES_FROM = 8;
    private static final String NOW = "performing", LAST = "performed";

    private static final class Performance {
        final Move move;
        final long began;
        @Nullable Player patted;

        Performance(Move move, long began) {
            this.move = move;
            this.began = began;
        }
    }

    public static boolean knows(Makeshift m, Move move) {
        return (Records.of(m).learned & move.bit) != 0;
    }

    /** Begins one. False if it's in the middle of something else. */
    public static boolean perform(Makeshift m, Move move) {
        if (m.block(Makeshift.FEET) == null || !PlayActs.play(m, move.act)) return false;
        m.walk().halt(m);
        m.notes.put(NOW, new Performance(move, m.level().getGameTime()));
        m.notes.put(LAST, move);
        return true;
    }

    public static boolean performing(Makeshift m) {
        return m.notes.containsKey(NOW);
    }

    /** All it can do: what its feet and its mark know, and what it has learned. The next in turn after the last. */
    static Move next(Makeshift m) {
        List<Move> all = new ArrayList<>();
        for (Move move : Move.values()) if (move.ownedBy(m) || knows(m, move)) all.add(move);
        int last = m.notes.get(LAST) instanceof Move move ? all.indexOf(move) : m.getRandom().nextInt(all.size());
        return all.get((last + 1) % all.size());
    }

    /** A pat in the act counts once for each performance, and is answered when the act is over. True if this was one. */
    static boolean pat(Makeshift m, Player by) {
        if (!(m.notes.get(NOW) instanceof Performance p) || m.act() != p.move.act) return false;
        if (p.patted == null) {
            p.patted = by;
            Record r = Records.of(m);
            r.pats[p.move.ordinal()]++;
            r.changed();
            Noise.of(m, Makeshift.BELLY, SoundType::getStepSound, 0.5f, 1.3f);
        }
        return true;
    }

    static void tick(Makeshift m) {
        if (!(m.notes.get(NOW) instanceof Performance p)) return;
        int t = (int) (m.level().getGameTime() - p.began);
        if (m.act() == p.move.act) {
            beat(m, p.move, t);
            return;
        }
        m.notes.remove(NOW);
        if (t < PlayActs.length(p.move.act)) return;
        if (p.patted != null) {
            if (!knows(m, p.move) && Records.of(m).pats[p.move.ordinal()] >= PATS) learn(m, p.move);
            else if (m.distanceTo(p.patted) < 8) Knocked.pat(m, p.patted);
        }
        watched(m, p.move);
    }

    private static void watched(Makeshift m, Move move) {
        Record r = Records.of(m);
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(WATCHES_FROM), o -> o != m && o.hasLineOfSight(m))) {
            Record its = Records.of(o);
            if (!r.id.equals(its.bestFriend()) || knows(o, move)) continue;
            its.watched[move.ordinal()]++;
            its.changed();
            if (its.watched[move.ordinal()] >= WATCHES) learn(o, move);
        }
    }

    /** For good. */
    public static void learn(Makeshift m, Move move) {
        Record r = Records.of(m);
        r.learned |= move.bit;
        r.changed();
        m.learned(0, r.learned);
        if (PlayActs.play(m, PlayActs.FLOURISH)) Noise.make(m, SoundEvents.AMETHYST_BLOCK_CHIME, 0.8f, 1.4f);
    }

    /** The sounds of each, on its beats, made by the blocks it has on, light or heavy. */
    private static void beat(Makeshift m, Move move, int t) {
        int[] on = switch (move) {
            case HOP -> new int[] {13, 27};
            case STOMP -> new int[] {10, 26};
            case TUMBLE -> new int[] {5, 12, 26, 32};
            case ROCK -> new int[] {8, 18, 28};
            case PARADE, WIGGLE -> new int[] {8, 26};
            case SHADOWBOX -> new int[] {5, 11, 17, 25};
            case CLIMB -> new int[] {6, 14, 22, 30};
            default -> new int[0];
        };
        for (int b : on) if (b == t) {
            float heavy = m.family(Makeshift.FEET).weight / 6f;
            Noise.of(m, Makeshift.FEET, SoundType::getFallSound, 0.4f + 0.6f * heavy, 1.3f - 0.4f * heavy);
            if (heavy >= 1) Noise.make(m, SoundEvents.BELL_BLOCK, 0.35f, 1.7f);
        }
        if (move == Move.NOTE && t % 8 == 2 && t < 28) Noise.sing(m, new int[] {8, 12, 15, 20}[t / 8], 0.8f);
        if (move == Move.SPIN && t == 2 || move == Move.SLINK && t % 12 == 2) Noise.of(m, Makeshift.FEET, SoundType::getStepSound, 0.5f, 1.4f);
    }
}
