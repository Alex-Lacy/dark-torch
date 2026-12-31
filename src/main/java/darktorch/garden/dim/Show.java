package darktorch.garden.dim;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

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
    private static final int TORCH_COLOUR = 0xFFB040;

    static boolean light(BlockState s) {
        return s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.LANTERN);
    }

    /** A torch or lantern has just been set down: starts the show in every live nook it stands before. */
    static void lit(ServerLevel level, Roost roost, BlockPos torch) {
        for (Nook n : List.copyOf(roost.nooks)) {
            if (n.level != level.dimension() || !n.live() || n.held || n.show != null) continue;
            var near = level.getNearestPlayer(torch.getX(), torch.getY(), torch.getZ(), Nooks.SEEN_FROM, false);
            if (near == null) continue;
            for (BlockPos c : n.cells()) {
                BlockPos pane = n.pane(c), d = torch.subtract(pane);
                int out = d.getX() * n.front().getStepX() + d.getZ() * n.front().getStepZ();
                int aside = Math.abs(n.shape().across(pane, torch));
                if (out < 1 || out > REACH || aside > REACH || Math.abs(d.getY()) > REACH) continue;
                if (Nooks.mayFlare(level, near.getUUID())) begin(level, roost, n, torch.immutable());
                else Nooks.asksForPage(level, n);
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

    private Show(Nook nook, BlockPos torch, List<Resident> all) {
        this.nook = nook;
        this.torch = torch;
        this.all = all;
    }

    public static boolean begin(ServerLevel level, Roost roost, Nook n, BlockPos torch) {
        Heap.wake(level, n);
        List<Resident> all = new ArrayList<>();
        Household h = roost.household(n.owner);
        for (Resident r : h.all()) if (r.nook == n && r.body() != null && !r.body.is(Dim.OUTLINE) && !r.body.is(Dim.ASLEEP)) all.add(r);
        if (all.isEmpty() || n.held || n.show != null) return false;
        Show s = new Show(n, torch, all);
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
        n.invited = 0;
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
            Nooks.later(level, STREAM_TICKS, () -> {
                if (nook.show == this && r.body() != null) r.body.flare(FLARE_TICKS);
            });
            DimNet.show(level, new DimNet.Fx(DimNet.Fx.TORCH_STREAM, torch, nook.front().get2DDataValue(), 0.5f, 0.5f, TORCH_COLOUR, r.body.getId()));
            at = now + FLARE_TICKS + (turn == all.size() ? STREAM_TICKS : 0);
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
        for (Resident r : all) if (here(r) && r.body.act() == Dim.PAWS_ON_GLASS) r.body.act(Dim.IDLE, 0);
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
