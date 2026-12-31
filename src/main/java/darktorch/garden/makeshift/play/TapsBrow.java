package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.doing.Doing;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** With nothing on its brow, and something near with a want in it, it looks at that, taps its brow, and looks at its owner. */
public final class TapsBrow implements Doing {
    private static final int NEAR = 4, REST = 500, LOOKS = 14;

    private @Nullable BlockPos at;
    private long next;

    @Override
    public boolean wants(Makeshift m) {
        long now = m.level().getGameTime();
        if (m.mark() != Mark.NONE || now < next || !PlayActs.idle(m)) return false;
        next = now + 60;
        BlockPos here = m.blockPosition();
        at = null;
        for (BlockPos p : BlockPos.withinManhattan(here, NEAR)) if (Stamps.in(m.level(), p, m.level().getBlockState(p)) != null || Stamps.inFluid(m.level(), p) != null) {
            at = p.immutable();
            break;
        }
        return at != null;
    }

    @Override
    public void start(Makeshift m) {
        m.walk().halt(m);
        Knocked.turn(m, Vec3.atCenterOf(at).subtract(m.position()));
    }

    @Override
    public void tick(Makeshift m, int t) {
        if (t == LOOKS) PlayActs.play(m, PlayActs.TAPS_BROW);
        Player p = Habits.owner(m);
        if (t == LOOKS + 18 && p != null && p.distanceTo(m) < 16) Knocked.turn(m, p.position().subtract(m.position()));
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return t > LOOKS + PlayActs.length(PlayActs.TAPS_BROW);
    }

    @Override
    public void stop(Makeshift m) {
        next = m.level().getGameTime() + REST + m.getRandom().nextInt(REST);
    }

    @Override
    public boolean holds() {
        return true;
    }
}
