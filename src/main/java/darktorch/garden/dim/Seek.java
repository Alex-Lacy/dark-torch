package darktorch.garden.dim;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Seek (the Dark Room spec, section 8.3): your Dim goes dark and hides in a cell; the tip of its wick stays lit, and
 * everyone else looks its way. Tap where it is. Found five times, it has had enough. There is no losing it.
 */
public final class Seek {
    static final int TO_FIND = 5;
    /** From this many finds on it won't sit still, but slips off again after this long. */
    static final int RESTLESS_FROM = 3, RESTLESS_TICKS = 80;
    /** From going dark to being hidden, and from being found to going dark again. */
    static final int GOES_DARK = 12, FOUND_TICKS = 36;
    private static final double GONE = 16;
    /** From how much Slip it picks its hiding places. */
    static final int SLY = 5;

    private final Nook nook;
    private final Resident dim;
    final UUID player;
    final List<BlockPos> field;
    private final Set<BlockPos> prints = new LinkedHashSet<>();
    int found;
    private boolean hidden;
    /** When it does the next thing: goes dark, is hidden, or slips off. */
    private long at;
    private boolean dark;

    private Seek(Nook nook, Resident dim, UUID player, List<BlockPos> field) {
        this.nook = nook;
        this.dim = dim;
        this.player = player;
        this.field = field;
    }

    /** Finds from which it won't sit still: one sooner with a good Slip, two with a great one. */
    private int restless() {
        return RESTLESS_FROM - (dim.knacks[Dim.SLIP] >= Knacks.GREAT ? 2 : dim.knacks[Dim.SLIP] >= Knacks.GOOD ? 1 : 0);
    }

    public static boolean playing(Nook n) {
        return n.seek != null;
    }

    /** Where a tap would find it now, or null while it is on its way. */
    @Nullable BlockPos hiding() {
        return hidden ? dim.at : null;
    }

    /** Begins a game. False if it can't be played here now; it needs what Tag needs. */
    public static boolean start(ServerLevel level, Nook n, ServerPlayer p) {
        Household h = Roost.of(level.getServer()).household(n.owner);
        Resident dim = h.yours();
        if (n.held || !n.live() || dim == null || dim.nook != n || dim.body() == null || dim.body.is(Dim.OUTLINE)) return false;
        List<BlockPos> field = Tag.field(level, n, dim);
        if (field.size() < Tag.LEAST_FIELD) return false;
        long now = level.getGameTime();
        n.invited = n.asking = 0;
        Heap.wake(level, n);
        if (n.show != null) n.show.stop(level);
        n.held = true;
        Bond.answered(level, h, p.getUUID(), Bond.GAME);
        n.seek = new Seek(n, dim, p.getUUID(), field);
        Tag.makeWay(n, h, dim, false);
        dim.body.lookAtPlayer();
        dim.body.act(Dim.JUMP, 0);
        n.seek.at = Math.max(now + 14, n.busyUntil);
        return true;
    }

    void tick(ServerLevel level) {
        Dim d = dim.body();
        Player p = level.getPlayerByUUID(player);
        if (d == null || dim.nook != nook || !nook.live() || p == null || nook.distance(p.position()) > GONE || !nook.open().contains(dim.at)) {
            end(level);
            return;
        }
        long now = level.getGameTime();
        if (now < at) return;
        if (!dark) {
            dark = true;
            d.set(Dim.HIDING, true);
            d.act(Dim.IDLE, 0);
            at = now + GOES_DARK;
        } else if (!hidden || found >= restless()) {
            List<BlockPos> others = new ArrayList<>(field);
            others.remove(dim.at);
            // One with some Slip hides well away from where it was.
            if (dim.knacks[Dim.SLIP] >= SLY && others.size() > 2) {
                others.sort(java.util.Comparator.comparingInt(c -> c.distManhattan(dim.at)));
                others = others.subList(others.size() / 2, others.size());
            }
            // It is put there with no hop, since a hop could be followed.
            dim.at = others.get(level.getRandom().nextInt(others.size()));
            d.seat(dim.at);
            d.lookAhead();
            hidden = true;
            for (Dim other : Nooks.bodies(level, nook)) if (other != d) other.lookAt(dim.at);
            at = found >= restless() ? now + RESTLESS_TICKS : Long.MAX_VALUE;
        }
    }

    /** A tap on a pane. A wrong one costs nothing: the others shake their heads at it. */
    void tap(ServerLevel level, BlockPos cell, @Nullable Vec3 hit) {
        if (!hidden) return;
        if (!cell.equals(dim.at)) {
            Dim near = null;
            for (Dim d : Nooks.bodies(level, nook))
                if (d != dim.body && !d.is(Dim.OUTLINE) && (near == null || d.to().distManhattan(cell) < near.to().distManhattan(cell))) near = d;
            if (near != null) near.act(Dim.HEAD_TILT, 0);
            return;
        }
        found++;
        hidden = dark = false;
        dim.body.set(Dim.HIDING, false);
        dim.body.lookAtPlayer();
        dim.body.act(Dim.TUMBLE, 0);
        Hands.fx(level, DimNet.Fx.PRINT, nook.shape(), cell, hit, dim.belly, prints.add(cell) ? 0 : 1);
        Drinking.answered(level, nook, dim.at, Drinking.MOST, player);
        at = level.getGameTime() + FOUND_TICKS;
        if (found < TO_FIND) return;
        end(level);
        nook.quietUntil = level.getGameTime() + 70;
        Household h = Roost.of(level.getServer()).household(nook.owner);
        if (player.equals(nook.owner)) Firsts.first(h, dim, Firsts.SEEK);
        Knacks.finished(level, nook, dim, player, Dim.SLIP, Nooks.awake(level, nook));
        Nooks.later(level, 24, () -> {
            for (Resident r : h.each()) if (r.nook == nook && r.body() != null && !r.body.is(Dim.OUTLINE)) r.body.act(r == dim ? Dim.BOW : h.hello(), 0);
        });
    }

    private void end(ServerLevel level) {
        nook.seek = null;
        nook.held = false;
        nook.touched = level.getGameTime();
        nook.askAgain = level.getGameTime() + Tag.ASK_AGAIN;
        if (dim.body() != null) dim.body.set(Dim.HIDING, false);
        dim.awayUntil = level.getGameTime() + 60;
        Tag.comeBack(level, nook, dim);
        Nook.Shape shape = nook.shape();
        Nooks.later(level, 60, () -> {
            for (BlockPos c : prints) if (!nook.held) Hands.fx(level, DimNet.Fx.CLEAR, shape, c, null, 0, 0);
        });
    }
}
