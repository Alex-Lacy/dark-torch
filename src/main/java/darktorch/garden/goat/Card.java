package darktorch.garden.goat;

import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;

/** The card a brush opens: which four marks a goat wears, and which of them leads (goat concept, section 5). Nothing's lost by changing. */
final class Card {
    private Card() {}

    /** Blocks. */
    private static final double NEAR = 6;

    /** Only its owner may, alive and beside it. An old goat has no card. */
    static boolean may(ServerPlayer p, Kid kid) {
        GoatRecord g = kid.isRemoved() ? null : kid.goat();
        return g != null && !g.old && g.owner.equals(p.getUUID()) && p.isAlive() && !p.isSpectator() && p.level() == kid.level() && p.distanceTo(kid) <= NEAR;
    }

    static boolean opens(ServerPlayer p, Kid kid) {
        if (!may(p, kid)) return false;
        shows(p, kid);
        return true;
    }

    private static void shows(ServerPlayer p, Kid kid) {
        GoatRecord g = kid.goat();
        GoatNet.send(p, new GoatNet.OpenCard(kid.getId(), g.name, g.carried.stream().map(Mark::ordinal).toList(), g.packed(), g.lead));
    }

    /** A click on the card. Whatever came of it, the card is told how the goat is now. */
    static void asked(ServerPlayer p, int id, Predicate<Kid> what) {
        if (!(p.level().getEntity(id) instanceof Kid kid) || !may(p, kid)) return;
        what.test(kid);
        shows(p, kid);
    }

    /** It wears one of the marks it carries, at the place that mark belongs, or nothing there (-1). */
    static boolean wears(ServerPlayer p, Kid kid, int place, int mark) {
        if (!may(p, kid) || place < 0 || place >= Mark.Place.values().length || mark < -1 || mark >= Mark.values().length) return false;
        GoatRecord g = kid.goat();
        Mark.Place at = Mark.Place.values()[place];
        if (mark == -1) {
            if (g.worn.remove(at) == null) return false;
            // Something else leads, if there's anything else.
            if (g.lead == place) g.lead = g.worn.keySet().stream().mapToInt(Enum::ordinal).findFirst().orElse(-1);
        } else {
            Mark m = Mark.values()[mark];
            if (m.place != at || !g.carried.contains(m)) return false;
            g.worn.put(at, m);
            if (g.lead < 0) g.lead = place;
        }
        return changed(p, kid);
    }

    /** The mark worn at a place sets its habit, and how it plays. */
    static boolean leads(ServerPlayer p, Kid kid, int place) {
        if (!may(p, kid) || place < 0 || place >= Mark.Place.values().length || !kid.goat().worn.containsKey(Mark.Place.values()[place])) return false;
        kid.goat().lead = place;
        return changed(p, kid);
    }

    private static boolean changed(ServerPlayer p, Kid kid) {
        Fold.of(p.level().getServer()).setDirty();
        kid.refresh();
        return true;
    }
}
