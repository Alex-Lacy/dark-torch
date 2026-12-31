package darktorch.garden.dim;

import java.util.List;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

/** What the deep kinds do that takes the server (the Dark Room spec, section 10); the rest of their habits are drawn. */
final class Deep {
    private Deep() {}

    /** The echo does what its neighbour did this many ticks before, and lets anything older go. */
    private static final int BEAT = 10, STALE = 30;
    /** What is worth copying: habits, not answers to a player or growing. */
    private static final java.util.Set<Integer> COPIED = java.util.Set.of(Dim.SIGNATURE, Dim.PUFF, Dim.WAVE, Dim.JUMP, Dim.HEAD_TILT, Dim.LOOK_AWAY, Dim.BUMP, Dim.SWAY,
            Dim.SHRUG, Dim.BOW, Dim.TUMBLE, Dim.RASPBERRY, Dim.FLOP, Dim.DRINK, Dim.LEAF, Dim.SHADE);

    /** Called every tick for a live nook with nothing else on. */
    static void echo(ServerLevel level, Nook n, Household h) {
        Resident e = h.get(Kind.ECHO);
        if (e == null || e.nook != n || e.body() == null || e.body.hopping()) return;
        Resident from = beside(n, h, e);
        if (from == null || from.body.actTick() == e.echoed || !COPIED.contains(from.body.act())) return;
        int ago = from.body.now() - from.body.actTick();
        if (ago < BEAT) return;
        e.echoed = from.body.actTick();
        if (ago < STALE) e.body.act(from.body.act(), from.body.actArg());
    }

    /** Whoever is next door to one, the viewer's left before the right, or null. */
    static @Nullable Resident beside(Nook n, Household h, Resident of) {
        Resident best = null;
        for (Resident r : h.each())
            if (r != of && r.nook == n && r.body() != null && Neighbours.nextDoor(n, r.at, of.at) && (best == null || n.shape().across(best.at, r.at) < 0)) best = r;
        return best;
    }

    /** Whether a kind is asleep just now: the moon-calf, but for the night. */
    static boolean sleeps(ServerLevel level, Resident r) {
        return r.kind == Kind.MOON_CALF && level.getServer().overworld().isBrightOutside();
    }

    /** What the others look at, player or none: the little sun, if it is home. */
    static @Nullable BlockPos sun(Nook n, Household h, Resident looks) {
        Resident sun = h.get(Kind.LITTLE_SUN);
        return sun == null || sun == looks || sun.nook != n || sun.body() == null ? null : sun.at;
    }

    /** The last one holds a paw up between the others and a light in the room. True if it is doing so. */
    static void shades(ServerLevel level, Nook n, Household h, @Nullable BlockPos light) {
        Resident r = h.get(Kind.LAST_ONE);
        if (light == null || r == null || r.nook != n || r.body() == null || r.body.act() == Dim.SHADE && r.body.now() - r.body.actTick() < SHADE_TICKS) return;
        r.body.act(Dim.SHADE, n.shape().across(r.at, light) < 0 ? -1 : 1);
    }

    /** How long the last one holds its paw up at a time. */
    static final int SHADE_TICKS = 80;

    /** A kind's own idle, sent as the act that shows it. */
    static void idle(ServerLevel level, Nook n, Household h, Resident r) {
        Resident beside = r.kind == Kind.SITTER ? beside(n, h, r) : null;
        if (r.kind == Kind.SITTER) {
            if (beside == null) return;
            r.body.act(Dim.PAT_BESIDE, n.shape().across(r.at, beside.at) < 0 ? -1 : 1);
            beside.body.lookAt(r.at);
        } else if (r.kind == Kind.STUB && r.guestOf == null && !h.learned.isEmpty() && level.getRandom().nextInt(3) == 0) {
            // What it learned from a friend's, now and then.
            r.body.act(List.copyOf(h.learned).get(level.getRandom().nextInt(h.learned.size())), 0);
        } else if (r.guestOf == null && !r.learnt.isEmpty() && level.getRandom().nextInt(4) == 0) {
            // What an elder taught it.
            r.body.act(List.copyOf(r.learnt).get(level.getRandom().nextInt(r.learnt.size())), 0);
        } else signature(level, r);
    }

    /** A kind's signature idle, with its sound if it has one: the Crown's crystals chime. */
    static void signature(ServerLevel level, Resident r) {
        r.body.act(Dim.SIGNATURE, 0);
        if (r.kind == Kind.CROWN) level.playSound(null, r.at, DimSounds.CHIME.get(), net.minecraft.sounds.SoundSource.NEUTRAL, 0.25f, 1.4f);
    }
}
