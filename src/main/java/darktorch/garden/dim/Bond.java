package darktorch.garden.dim;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

/**
 * Bond (the Dark Room spec, section 17.5): which way your Dim turns, to you or to its housemates. It moves only when its owner answers something it asks for,
 * one step towards Near, or lays a palm on the glass instead, one towards Apart. An ask let pass moves nothing. This class
 * also keeps what it is asking for, and what an Apart one does with the others.
 */
public final class Bond {
    private Bond() {}

    /** Steps each way; and from how many it behaves as Near or Apart. */
    public static final int LIMIT = 7, TURNED = 3;
    /** What it asks for: {@link Dim#ASK}'s numbers, and before them a game (the rap) and a drink. */
    static final int DRINK = -2, GAME = -1, RUN = 0, RIDE = 1, SHOW = 2, PASS = 3, NOTE_BLOCK = 4, LECTERN = 5;
    /** How long an ask lasts. */
    static final int ASK_TICKS = 400;
    /** Its paw stays against the palm this long before it turns to its housemates. */
    static final int PALM_TICKS = 40;
    /** An Apart one starts something with its housemates this often, at least; how many hops it has in it, and how far apart they are. */
    static final int ROMP_EVERY = 900, ROMP_HOPS = 6, ROMP_APART = 26;

    /** One thing asked, by whom and until when. Not saved. */
    record Ask(int what, Resident who, Nook in, long until) {}

    static boolean near(Resident r) { return r.bond >= TURNED; }
    static boolean apart(Resident r) { return r.bond <= -TURNED; }

    /** What a household's Dim is asking for just now, or null. */
    static @Nullable Ask now(ServerLevel level, Household h) {
        Ask a = h.ask;
        if (a != null && (level.getGameTime() >= a.until || a.who != h.yours() || a.who.nook != a.in)) a = h.ask = null;
        return a;
    }

    /** How long until it asks for something again: sooner the Nearer it is, and much later when it is Apart. */
    static int apartFrom(Resident r, int ticks) {
        return r.bond >= 0 ? ticks - ticks * r.bond / 12 : ticks + ticks * -r.bond / 3;
    }

    // ---- Asking ----

    /** It is asking for something that is shown in its own way, a rap or a cup held out. */
    static void asked(ServerLevel level, Household h, Nook n, Resident who, int what, int ticks) {
        if (who == h.yours()) h.ask = new Ask(what, who, n, level.getGameTime() + ticks);
    }

    /** What it might ask its owner for just now, besides a game. */
    static List<Integer> wants(ServerLevel level, Nook n, Household h, Resident dim) {
        List<Integer> out = new ArrayList<>();
        if (Line.ready(dim) && Line.beside(n, h, dim) != null) out.add(PASS);
        boolean bell = false, lectern = false, elder = false;
        for (Nook at : Roost.of(level.getServer()).nooksOf(h.owner)) {
            bell |= at.course != null;
            lectern |= at.lectern != null;
        }
        for (Resident r : h.each()) elder |= r.elder;
        if (n.course != null) out.add(RUN);
        else if (!bell && Firsts.only(dim, Firsts.RUN)) out.add(NOTE_BLOCK);
        if (elder && !lectern) out.add(LECTERN);
        if (level.getPlayerByUUID(h.owner) instanceof ServerPlayer p && p.getInventory().contains(Lantern::isLantern)) out.add(RIDE);
        if (h.size() > 1) out.add(SHOW);
        return out;
    }

    static void asks(ServerLevel level, Nook n, Household h, Resident dim, int what) {
        h.ask = new Ask(what, dim, n, level.getGameTime() + ASK_TICKS);
        shows(level, h, h.ask);
    }

    /** Called every ten ticks while a window is quiet: what it is asking for is seen again after it has answered something else. */
    static void think(ServerLevel level, Nook n, Household h) {
        Ask a = now(level, h);
        if (a != null && a.in == n && a.what >= 0 && a.who.body() != null && a.who.body.act() != Dim.ASK) shows(level, h, a);
        Resident r = h.yours();
        if (a == null && r != null && r.nook == n && r.body() != null && r.body.act() == Dim.ASK) r.body.act(Dim.IDLE, 0);
    }

    private static void shows(ServerLevel level, Household h, Ask a) {
        BlockPos beside = a.what == PASS ? Line.beside(a.in, h, a.who) : null;
        if (beside != null) a.who.body.lookAt(beside);
        else a.who.body.lookAtPlayer();
        a.who.body.act(Dim.ASK, a.what);
    }

    // ---- What moves it ----

    /** A player has just done something it may have been asking for: a step towards Near, if they are its owner. */
    static void answered(ServerLevel level, Household h, @Nullable UUID by, int what) {
        Ask a = now(level, h);
        if (a == null || a.what != what || !h.owner.equals(by)) return;
        h.ask = null;
        moves(level, h, a.who, 1);
        if (a.who.body() != null && a.who.body.act() == Dim.ASK) a.who.body.act(Dim.IDLE, 0);
    }

    private static void moves(ServerLevel level, Household h, Resident r, int step) {
        r.bond = Math.clamp(r.bond + step, -LIMIT, LIMIT);
        r.wears();
        Growing.refresh(h);
        Roost.of(level.getServer()).setDirty();
    }

    /** An empty hand held on its pane while it asks: it puts its paw to the palm, then turns to the others. False if this isn't that. */
    static boolean palm(ServerPlayer p, ServerLevel level, Nook n, BlockPos cell) {
        Household h = Roost.of(level.getServer()).household(n.owner);
        Ask a = now(level, h);
        if (a == null || a.in != n || n.held || !p.getUUID().equals(n.owner) || !cell.equals(a.who.at) || a.who.body() == null || a.who.body.hopping()) return false;
        Resident r = a.who;
        h.ask = null;
        n.invited = 0;
        moves(level, h, r, -1);
        r.body.lookAtPlayer();
        r.body.act(Dim.PALM, 0);
        r.awayUntil = Math.max(r.awayUntil, level.getGameTime() + PALM_TICKS * 2);
        n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + PALM_TICKS * 2);
        Nooks.later(level, PALM_TICKS, () -> {
            Resident mate = mate(h, n, r);
            if (r.body() == null || r.nook != n || n.held) return;
            if (mate == null) r.body.lookAhead();
            else {
                r.body.lookAt(mate.at);
                mate.body.lookAt(r.at);
            }
        });
        return true;
    }

    private static @Nullable Resident mate(Household h, Nook n, Resident of) {
        Resident best = null;
        for (Resident r : h.all())
            if (r != of && r.nook == n && r.body() != null && !r.body.hopping() && !r.body.is(Dim.ASLEEP) && !r.body.is(Dim.OUTLINE) && (best == null || r.at.distManhattan(of.at) < best.at.distManhattan(of.at))) best = r;
        return best;
    }

    // ---- What each end does ----

    /** A Near one comes to the glass when its owner comes home. */
    static void welcomes(ServerLevel level, Nook n, Household h, ServerPlayer owner) {
        Resident r = h.yours();
        if (r == null || !near(r) || r.nook != n || r.body() == null) return;
        Nooks.later(level, 24, () -> {
            if (r.nook != n || r.body() == null || r.body.hopping() || n.held || n.show != null || n.heap != null || !n.live()) return;
            BlockPos to = r.at;
            for (BlockPos c : n.reach(r.at)) if (!n.kept(c) && (c.equals(r.at) || Nooks.isAt(h, n, c) == null) && n.pane(c).distToCenterSqr(owner.position()) < n.pane(to).distToCenterSqr(owner.position())) to = c;
            Hands.comes(level, n, r, to);
        });
    }

    /** An Apart one starts a chase with a housemate, for nobody's sake but theirs: it earns nothing. True if it has just begun. */
    static boolean romps(ServerLevel level, Nook n, Household h) {
        Resident r = h.yours();
        long now = level.getGameTime();
        if (r == null || !apart(r) || r.nook != n || r.body() == null || r.body.hopping() || now(level, h) != null) return false;
        if (n.rompAt == 0) n.rompAt = now + ROMP_EVERY / 3;
        if (now < n.rompAt) return false;
        n.rompAt = now + ROMP_EVERY;
        Resident mate = mate(h, n, r);
        if (mate == null || !n.reach(r.at).contains(mate.at)) return false;
        r.body.lookAt(mate.at);
        mate.body.lookAt(r.at);
        r.body.act(Dim.BUMP, n.shape().across(r.at, mate.at) < 0 ? -1 : 1);
        long until = now + (ROMP_HOPS + 1) * ROMP_APART;
        r.awayUntil = mate.awayUntil = until;
        n.quietUntil = Math.max(n.quietUntil, until);
        long stirred = n.stirred;
        for (int i = 1; i <= ROMP_HOPS; i++) {
            boolean last = i == ROMP_HOPS;
            Resident runs = i % 2 == 1 ? r : mate, sees = i % 2 == 1 ? mate : r;
            Nooks.later(level, i * ROMP_APART, () -> {
                // A touch on the glass, or anything else that wants them, ends it.
                if (n.stirred != stirred || n.held || n.show != null || !n.live() || r.nook != n || mate.nook != n || r.body() == null || mate.body() == null || runs.body.hopping()) return;
                if (last) {
                    r.body.act(Dim.TUMBLE, 0);
                    mate.body.act(Dim.JUMP, 0);
                    return;
                }
                List<BlockPos> free = new ArrayList<>(n.reach(runs.at));
                free.removeIf(c -> n.kept(c) || Nooks.isAt(h, n, c) != null);
                if (free.isEmpty()) runs.body.act(Dim.JUMP, 0);
                else Nooks.hop(n, runs, free.get(level.getRandom().nextInt(free.size())));
                sees.body.lookAt(runs.at);
            });
        }
        return true;
    }
}
