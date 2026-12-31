package darktorch.garden.goat;

import java.util.function.Predicate;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** The card a brush opens: which four marks a goat wears, which of them leads, and which trick it ends a route with (goat concept, section 5). Nothing's lost by changing. */
final class Card {
    private Card() {}

    /** Blocks. */
    private static final double NEAR = 8;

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
        MinecraftServer server = p.level().getServer();
        Flourish trick = Tricks.of(server).chosen(g.id);
        GoatNet.send(p, new GoatNet.OpenCard(kid.getId(), g.name, g.carried.stream().map(Mark::ordinal).toList(), g.carried.stream().map(m -> g.ripeness(m) | g.worn(m) << 2).toList(), g.packed(), g.lead, laden(g),
                Tricks.bits(Fold.of(server).tricks(g)), trick == null ? -1 : trick.ordinal()));
    }

    private static int laden(GoatRecord g) {
        return !g.laden() ? 0 : 1 | (g.ladenHorns ? 2 : 0) | (g.ladenEyes ? 4 : 0);
    }

    /** A click on the card. Whatever came of it, the card is told how the goat is now. */
    static void asked(ServerPlayer p, int id, Predicate<Kid> what) {
        if (!(p.level().getEntity(id) instanceof Kid kid) || !may(p, kid)) return;
        what.test(kid);
        shows(p, kid);
    }

    /** It wears one of the marks it carries, at the place that mark belongs, or nothing there (-1). The seven of one that has carried every floor go over whatever's worn, and come off first. */
    static boolean wears(ServerPlayer p, Kid kid, int place, int mark) {
        if (!may(p, kid) || place < 0 || place >= Mark.Place.values().length || mark < -1 || mark >= Mark.values().length && mark != GoatNet.LADEN) return false;
        GoatRecord g = kid.goat();
        Mark.Place at = Mark.Place.values()[place];
        boolean seven = GoatNet.laden(laden(g), at);
        if (mark == GoatNet.LADEN) return !seven && g.laden() && seven(g, at, true) && changed(p, kid);
        if (mark == -1 && seven) return seven(g, at, false) && changed(p, kid);
        if (mark == -1) {
            if (g.worn.remove(at) == null) return false;
            // Something else leads, if there's anything else.
            if (g.lead == place) g.lead = g.worn.keySet().stream().mapToInt(Enum::ordinal).findFirst().orElse(-1);
        } else {
            Mark m = Mark.values()[mark];
            if (m.place != at || !g.carried.contains(m)) return false;
            g.worn.put(at, m);
            seven(g, at, false);
            if (g.lead < 0) g.lead = place;
        }
        return changed(p, kid);
    }

    /** False where there's no such thing. */
    private static boolean seven(GoatRecord g, Mark.Place at, boolean on) {
        if (at == Mark.Place.HORNS) g.ladenHorns = on;
        else if (at == Mark.Place.EYES) g.ladenEyes = on;
        else return false;
        return true;
    }

    /** The mark worn at a place sets its habit, and how it plays. */
    static boolean leads(ServerPlayer p, Kid kid, int place) {
        if (!may(p, kid) || place < 0 || place >= Mark.Place.values().length || !kid.goat().worn.containsKey(Mark.Place.values()[place])) return false;
        kid.goat().lead = place;
        return changed(p, kid);
    }

    /** A mark's seen at one of the stages it has reached. The ripest is no choice: it goes on being the ripest. */
    static boolean shown(ServerPlayer p, Kid kid, int mark, int stage) {
        if (!may(p, kid) || mark < 0 || mark >= Mark.values().length || stage < 0) return false;
        GoatRecord g = kid.goat();
        Mark m = Mark.values()[mark];
        if (!g.carried.contains(m) || stage > g.ripeness(m)) return false;
        if (stage == g.ripeness(m)) g.family.stage.remove(m);
        else g.family.stage.put(m, stage);
        return changed(p, kid);
    }

    /** One of the tricks its owner's goats have been taught is what it ends a route with, or any of them (-1). It shows them which that is, if it has nothing else to do. */
    static boolean ends(ServerPlayer p, Kid kid, int trick) {
        if (!may(p, kid) || trick < -1 || trick >= Flourish.values().length) return false;
        MinecraftServer server = p.level().getServer();
        Flourish f = trick < 0 ? null : Flourish.values()[trick];
        if (f != null && !Fold.of(server).tricks(kid.goat()).contains(f)) return false;
        Tricks.of(server).chooses(kid.of(), f);
        if (f != null && !kid.busy() && kid.onGround() && kid.heldBy() == null) kid.flourishes(f);
        return true;
    }

    private static boolean changed(ServerPlayer p, Kid kid) {
        Fold.of(p.level().getServer()).setDirty();
        kid.refresh();
        return true;
    }
}
