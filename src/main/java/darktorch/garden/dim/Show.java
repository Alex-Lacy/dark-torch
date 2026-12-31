package darktorch.garden.dim;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * The torch show (the Dark Room spec, section 9): a torch or lantern set down in front of a live nook brings everyone to
 * the panes nearest it, where they flare one after another in the order they arrived. The torch is not used up. Nothing else waits for it: a Dim
 * called to a pane goes there and flares from there, and a game of Tag ends the show.
 */
public final class Show {
    /** How near the glass the torch must stand, in blocks. */
    private static final int REACH = 2;
    /** Each one's flare: 0.8 seconds. Then all hold, lit, for three. */
    static final int FLARE_TICKS = 16, HOLD_TICKS = 60;
    /** Once the last has landed, this long until the first flare. */
    private static final int REST = 6;
    /** The torch's light is on its way this long before the belly it goes to flares. */
    private static final int STREAM_TICKS = 8;
    /** How bright a belly is that a neighbour's flare lights; and how near the owner is who sees a show to its end. */
    private static final float LIT_BY = 1.6f;
    private static final double SEEN_FROM = 24;
    private static final int TORCH_COLOUR = 0xFFB040;

    static boolean light(BlockState s) {
        return s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.LANTERN);
    }

    /** Somebody has set a torch or lantern down by hand, whose neighbours are told of it in a moment: the show is theirs. One that a machine sets down is nobody's. */
    static void set(ServerLevel level, BlockPos torch, UUID by) {
        Roost.of(level.getServer()).setDown = new SetDown(level.dimension(), torch.immutable(), by, level.getGameTime());
    }

    record SetDown(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> level, BlockPos at, UUID by, long when) {}

    /** A torch or lantern has just been set down: starts the show in every live nook it stands before. */
    static void lit(ServerLevel level, Roost roost, BlockPos torch) {
        SetDown last = roost.setDown;
        UUID by = last != null && last.level == level.dimension() && last.at.equals(torch) && level.getGameTime() - last.when <= 1 ? last.by : null;
        for (Nook n : List.copyOf(roost.nooks)) {
            if (n.level != level.dimension() || !n.live() || n.held || n.show != null) continue;
            if (level.getNearestPlayer(torch.getX(), torch.getY(), torch.getZ(), Nooks.SEEN_FROM, false) == null) continue;
            for (BlockPos c : n.cells()) {
                BlockPos pane = n.pane(c), d = torch.subtract(pane);
                int out = d.getX() * n.front().getStepX() + d.getZ() * n.front().getStepZ();
                int aside = Math.abs(n.shape().across(pane, torch));
                if (out < 1 || out > REACH || aside > REACH || Math.abs(d.getY()) > REACH) continue;
                begin(level, roost, n, torch.immutable(), by);
                break;
            }
        }
    }

    private record Move(Resident who, BlockPos to) {}

    private final Nook nook;
    private final BlockPos torch;
    /** Everyone in it, in the order they arrived; whose turn is next; and who still has to hop nearer. */
    private final List<Resident> all;
    private int turn;
    private final List<Move> moves = new ArrayList<>();
    /** When it goes on, and whether the last part, the hold, has begun. */
    private long at;
    private boolean holding;
    /** Whose show it is, or null; and who has flared in it. */
    private final @Nullable UUID by;
    private final List<Resident> flared = new ArrayList<>();
    /** The one that grows up at the end of the row, or null (section 17.3). */
    private @Nullable Resident grows;

    private Show(Nook nook, BlockPos torch, List<Resident> all, @Nullable UUID by) {
        this.by = by;
        this.nook = nook;
        this.torch = torch;
        this.all = all;
    }

    /** {@code by}: who set the light down, if somebody did. Only its owner's own show grows a Dim or a knack. */
    public static boolean begin(ServerLevel level, Roost roost, Nook n, BlockPos torch, @Nullable UUID by) {
        Heap.wake(level, n);
        List<Resident> all = new ArrayList<>();
        Household h = roost.household(n.owner);
        for (Resident r : h.all()) if (r.nook == n && r.body() != null && !r.body.is(Dim.OUTLINE) && !r.body.is(Dim.ASLEEP)) all.add(r);
        if (all.isEmpty() || n.held || n.show != null) return false;
        Show s = new Show(n, torch, all, by);
        Resident yours = h.yours();
        if (n.owner.equals(by) && yours != null && Growing.ready(yours) && all.remove(yours)) {
            all.add(yours);
            s.grows = yours;
        }
        Bond.answered(level, h, by, Bond.SHOW);
        List<BlockPos> taken = new ArrayList<>();
        for (Resident r : all) {
            r.awayUntil = 0;
            r.body.lookAt(torch);
            BlockPos to = n.reach(r.at).stream().filter(c -> !taken.contains(c) && !n.kept(c)).min(Comparator.comparingDouble(c -> c.distSqr(torch))).orElse(r.at);
            taken.add(to);
            if (!to.equals(r.at)) s.moves.add(new Move(r, to));
        }
        s.at = level.getGameTime() + 5;
        n.show = s;
        // Whoever set a light down has turned to something else, so a rap just before asks nothing of their next tap.
        n.invited = n.asking = 0;
        return true;
    }

    /** Whether somebody is answering a player just now; the show leaves them to it. */
    private static boolean called(ServerLevel level, Resident r) {
        return level.getGameTime() < r.awayUntil;
    }

    private boolean here(Resident r) {
        return r.nook == nook && r.body() != null;
    }

    /** Called every tick while it is on. */
    void tick(ServerLevel level) {
        long now = level.getGameTime();
        if (!nook.live()) {
            stop(level);
            return;
        }
        if (now < at) return;
        if (!moves.isEmpty()) {
            // One moves at a time, and a player's tap goes first.
            if (now < nook.busyUntil || nook.nextTap != null) return;
            Household h = Roost.of(level.getServer()).household(nook.owner);
            moves.removeIf(m -> !here(m.who) || called(level, m.who) || !nook.reach(m.who.at).contains(m.to) || nook.kept(m.to));
            Move next = null;
            for (Move m : moves) if (next == null && Nooks.isAt(h, nook, m.to) == null) next = m;
            if (next == null) {
                // Nobody left to move, or only those in each other's way, who stay where they are.
                moves.clear();
                at = now + REST;
                return;
            }
            moves.remove(next);
            Nooks.hop(nook, next.who, next.to);
            at = nook.busyUntil + (moves.isEmpty() ? REST : 0);
            return;
        }
        while (turn < all.size() && !here(all.get(turn))) turn++;
        if (turn < all.size()) {
            Resident r = all.get(turn);
            if (r.body.hopping()) return;
            turn++;
            if (!called(level, r)) r.body.lookAt(torch);
            boolean up = r == grows;
            Nooks.later(level, STREAM_TICKS, () -> {
                if (nook.show != this || r.body() == null) return;
                flared.add(r);
                if (up) Growing.up(level, Roost.of(level.getServer()).household(nook.owner), r);
                else {
                    // The more Glow, the longer it burns; and with a good one its neighbours' bellies are lit by it too.
                    r.body.flare(FLARE_TICKS + r.knacks[Dim.GLOW] / 2);
                    if (r.knacks[Dim.GLOW] >= Knacks.GOOD) for (Resident o : all) if (o != r && here(o) && Neighbours.nextDoor(nook, r.at, o.at)) o.body.bright(LIT_BY);
                }
                Drinking.answered(level, nook, r.at, Drinking.MOST, by);
            });
            DimNet.show(level, new DimNet.Fx(DimNet.Fx.TORCH_STREAM, torch, nook.front().get2DDataValue(), 0.5f, 0.5f, TORCH_COLOUR, r.body.getId()));
            at = now + (up ? Growing.TICKS : FLARE_TICKS) + (turn == all.size() ? STREAM_TICKS : 0);
            return;
        }
        if (!holding) {
            holding = true;
            at = now + HOLD_TICKS;
            for (Resident r : all) {
                if (!here(r)) continue;
                r.body.bright(Nooks.FED);
                if (called(level, r)) continue;
                r.body.lookAtPlayer();
                r.body.act(Dim.PAWS_ON_GLASS, 0);
            }
            return;
        }
        nook.show = null;
        nook.touched = now;
        seenOut(level);
        for (Resident r : all) if (here(r) && r.body.act() == Dim.PAWS_ON_GLASS) r.body.act(Dim.IDLE, 0);
    }

    /** Seen to its end by the owner whose show it was. */
    private void seenOut(ServerLevel level) {
        if (!nook.owner.equals(by) || !(level.getPlayerByUUID(by) instanceof net.minecraft.world.entity.player.Player p) || nook.distance(p.position()) > SEEN_FROM) return;
        Household h = Roost.of(level.getServer()).household(nook.owner);
        flared.removeIf(r -> r.nook != nook);
        Resident yours = h.yours();
        if (yours != null && flared.contains(yours)) {
            if (flared.size() >= Firsts.ROW) Firsts.first(h, yours, Firsts.SHOW);
            if (flared.stream().anyMatch(r -> r.elder)) Firsts.deed(h, yours, Firsts.ELDER);
        }
        Knacks.finished(level, nook, yours != null && flared.contains(yours) ? yours : null, by, Dim.GLOW, flared);
    }

    /** Ends it at once: a game is starting, or the nook is open. */
    void stop(ServerLevel level) {
        nook.show = null;
        for (Resident r : all) {
            if (!here(r)) continue;
            r.body.flare(0);
            r.body.bright(Nooks.brightness(level, r));
            if (r.body.act() == Dim.PAWS_ON_GLASS) r.body.act(Dim.IDLE, 0);
        }
    }
}
