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
 * the panes nearest it, where they flare one after another in the order they arrived. The torch is not used up.
 */
public final class Show {
    private Show() {}

    /** How near the glass the torch must stand, in blocks. */
    private static final int REACH = 2;
    /** Each one's flare: 0.8 seconds. Between hops: half a second. Then all hold, lit, for three. */
    static final int FLARE_TICKS = 16, HOP_APART = 10, HOLD_TICKS = 60;
    /** The torch's light is on its way this long before the belly it goes to flares. */
    private static final int STREAM_TICKS = 8;
    private static final int TORCH_COLOUR = 0xFFB040;

    static boolean light(BlockState s) {
        return s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.LANTERN);
    }

    /** A torch or lantern has just been set down: starts the show in every live nook it stands before. */
    static void lit(ServerLevel level, Roost roost, BlockPos torch) {
        for (Nook n : List.copyOf(roost.nooks)) {
            if (n.level != level.dimension() || !n.live() || n.held) continue;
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

    public static boolean begin(ServerLevel level, Roost roost, Nook n, BlockPos torch) {
        List<Resident> all = new ArrayList<>();
        Household h = roost.household(n.owner);
        for (Resident r : h.all()) if (r.nook == n && r.body() != null && !r.body.is(Dim.OUTLINE) && !r.body.is(Dim.ASLEEP)) all.add(r);
        if (all.isEmpty() || n.held) return false;
        n.held = true;
        List<BlockPos> taken = new ArrayList<>();
        for (Nook.Outline o : n.outlines) taken.add(o.cell);
        int wait = 5;
        for (Resident r : all) {
            r.body.lookAt(torch);
            BlockPos to = n.reach(r.at).stream().filter(c -> !taken.contains(c)).min(Comparator.comparingDouble(c -> c.distSqr(torch))).orElse(r.at);
            taken.add(to);
            if (to.equals(r.at)) continue;
            Nooks.later(level, wait, () -> {
                if (n.live()) Nooks.hop(n, r, to);
            });
            wait += HOP_APART;
        }
        wait += 16;
        for (Resident r : all) {
            Nooks.later(level, wait, () -> {
                if (r.body() == null || r.nook != n) return;
                r.body.lookAt(torch);
                Nooks.later(level, STREAM_TICKS, () -> {
                    if (r.body() != null) r.body.flare(FLARE_TICKS);
                });
                DimNet.show(level, new DimNet.Fx(DimNet.Fx.TORCH_STREAM, torch, n.front().get2DDataValue(), 0.5f, 0.5f, TORCH_COLOUR, r.body.getId()));
            });
            wait += FLARE_TICKS;
        }
        wait += STREAM_TICKS;
        Nooks.later(level, wait, () -> {
            for (Resident r : all) {
                if (r.body() == null || r.nook != n) continue;
                r.body.bright(Nooks.FED);
                r.body.lookAtPlayer();
                r.body.act(Dim.PAWS_ON_GLASS, 0);
            }
        });
        Nooks.later(level, wait + HOLD_TICKS, () -> {
            n.held = false;
            n.touched = level.getGameTime();
            for (Resident r : all) if (r.body() != null && r.nook == n) r.body.act(Dim.IDLE, 0);
        });
        return true;
    }
}
