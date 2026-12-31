package darktorch.garden.dim;

import darktorch.block.Absorption;
import darktorch.block.DarkSource;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * A course for the Run (the Dark Room spec, section 17.2): a window with a note block in its first or last cell. It is read from what stands in the
 * cells, and nothing in them is ever changed by a race. The running cells go from the one beside the note block to the far end, or to the first full block.
 */
public record Course(BlockPos bell, List<BlockPos> cells, List<Course.Piece> pieces) {
    /** What a cell is to a runner, and the knack that helps there; the dark helps two, Slip or Glow. */
    public enum Piece {
        SPRINT(Dim.SPRING), HURDLE(Dim.SPRING), POST(Dim.THIRST), SWIM(Dim.THIRST), DARK(Dim.SLIP);

        final int knack;

        Piece(int knack) {
            this.knack = knack;
        }
    }

    /** The fewest cells a course has, its note block's among them. */
    static final int LEAST = 5;

    /** The course a window makes, or null if it is none. */
    static @Nullable Course read(Level level, List<BlockPos> window) {
        if (window.size() < LEAST) return null;
        List<BlockPos> run = level.getBlockState(window.getFirst()).is(Blocks.NOTE_BLOCK) ? window : level.getBlockState(window.getLast()).is(Blocks.NOTE_BLOCK) ? window.reversed() : null;
        if (run == null) return null;
        List<BlockPos> cells = new ArrayList<>();
        List<Piece> pieces = new ArrayList<>();
        for (BlockPos c : run.subList(1, run.size())) {
            BlockState s = level.getBlockState(c);
            // There must be room to pass.
            if (!s.isAir() && s.isCollisionShapeFullBlock(level, c)) break;
            cells.add(c);
            pieces.add(piece(level, c, s));
        }
        return cells.size() < LEAST - 1 ? null : new Course(run.getFirst(), List.copyOf(cells), List.copyOf(pieces));
    }

    private static Piece piece(Level level, BlockPos at, BlockState s) {
        if (s.isAir()) return Piece.SPRINT;
        if (s.is(Blocks.WATER_CAULDRON)) return Piece.SWIM;
        if (s.getBlock() instanceof DarkSource && Absorption.isAbyssal(s)) return Piece.DARK;
        if (Drinking.ordinary(s.getBlock()) && s.getLightEmission(level, at) > 0) return Piece.POST;
        // A dark light, or anything else that stands in the way.
        return Piece.HURDLE;
    }

    int count(Piece p) { return java.util.Collections.frequency(pieces, p); }

    /** The knack it asks most of, which is the one a race on it grows; of two asked alike, the one met first. The dark asks for whichever of the two its runner has more of. */
    int asks(Resident r) {
        int dark = r.knacks[Dim.GLOW] > r.knacks[Dim.SLIP] ? Dim.GLOW : Dim.SLIP, best = -1;
        int[] many = new int[Knacks.COUNT];
        for (Piece p : pieces) if (p != Piece.SPRINT) many[p == Piece.DARK ? dark : p.knack]++;
        for (Piece p : pieces) {
            int k = p == Piece.DARK ? dark : p.knack;
            if (many[k] > 0 && (best < 0 || many[k] > many[best])) best = k;
        }
        // Nothing but open cells is a matter of legs.
        return best < 0 ? Dim.SPRING : best;
    }
}
