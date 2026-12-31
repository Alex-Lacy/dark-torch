package darktorch.garden.dim;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * What two residents living side by side do together (the Dark Room spec, section 9), fixed by their builds. One cell
 * thing between them still leaves them neighbours, so the order of the lamps is the order of the neighbours.
 */
final class Neighbours {
    private Neighbours() {}

    /** Time between two such acts in one nook, at least, and up to as much again; and how long each lasts. */
    static final int APART = 160, BUMP_TICKS = 40, LONG_TICKS = 82;

    record Pair(Resident left, Resident right) {}

    /** Whether two cells of a nook are next door: side by side, or with a single cell with a thing in it between them. */
    static boolean nextDoor(Nook n, BlockPos a, BlockPos b) {
        int d = Math.abs(n.shape().across(a, b));
        if (d != 2) return d == 1;
        BlockPos middle = new BlockPos((a.getX() + b.getX()) / 2, a.getY(), (a.getZ() + b.getZ()) / 2);
        return !n.open().contains(middle);
    }

    /** Everyone next door to another, each at home and still, from the viewer's left. */
    static List<Pair> pairs(Nook n, List<Resident> here) {
        List<Pair> out = new ArrayList<>();
        for (Resident a : here)
            for (Resident b : here)
                if (settled(a) && settled(b) && n.shape().across(a.at, b.at) > 0 && nextDoor(n, a.at, b.at)) out.add(new Pair(a, b));
        return out;
    }

    private static boolean settled(Resident r) {
        return r.body() != null && r.at.equals(r.home) && !r.body.hopping() && !r.body.is(Dim.OUTLINE) && !r.body.is(Dim.EYES_ONLY) && !r.body.is(Dim.ASLEEP) && r.body.act() != Dim.ASK;
    }

    /** Called every ten ticks while a nook is quiet. True if two of them have just begun something. */
    static boolean think(ServerLevel level, Nook n, List<Resident> here) {
        long now = level.getGameTime();
        if (n.neighbourAt == 0) n.neighbourAt = now + APART / 2;
        if (now < n.neighbourAt) return false;
        n.neighbourAt = now + APART + level.getRandom().nextInt(APART);
        List<Pair> pairs = pairs(n, here);
        if (pairs.isEmpty()) return false;
        together(level, n, pairs.get(level.getRandom().nextInt(pairs.size())));
        return true;
    }

    /** The one act two builds do together. An act's number says which side the other is on: 1 the viewer's right, -1 the left. */
    static void together(ServerLevel level, Nook n, Pair p) {
        Dim a = p.left.body, b = p.right.body;
        Build x = p.left.build(), y = p.right.build();
        int ticks = LONG_TICKS;
        a.lookAt(p.right.at);
        b.lookAt(p.left.at);
        if (x == Build.PLAIN || y == Build.PLAIN) {
            // A plain one does what its neighbour last did, along with it; two plain ones take turns. The copier's number is the act.
            boolean leftCopies = x != y ? x == Build.PLAIN : level.getRandom().nextBoolean();
            (leftCopies ? b : a).lookAhead();
            Resident does = leftCopies ? p.right : p.left;
            int last = does.body.habit();
            if (last == Dim.SIGNATURE) Deep.signature(level, does);
            else does.body.act(last, 0);
            (leftCopies ? a : b).act(Dim.COPY, last);
        } else if (x != y) {
            // The long one leans on the round one, who sags.
            a.act(x == Build.LONG ? Dim.LEAN_ON : Dim.SAG, 1);
            b.act(y == Build.LONG ? Dim.LEAN_ON : Dim.SAG, -1);
        } else if (x == Build.ROUND) {
            ticks = BUMP_TICKS;
            a.act(Dim.BUMP, 1);
            b.act(Dim.BUMP, -1);
        } else {
            a.lookAhead();
            b.lookAhead();
            a.act(Dim.SWAY, 0);
            b.act(Dim.SWAY, 0);
        }
        n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + ticks);
        int began = a.actTick(), what = a.act(), whatB = b.act();
        Nooks.later(level, ticks, () -> {
            // Unless something else has been asked of them since.
            if (a.act() == what && a.actTick() == began) a.act(Dim.IDLE, 0);
            if (b.act() == whatB && b.actTick() == began) b.act(Dim.IDLE, 0);
        });
    }
}
