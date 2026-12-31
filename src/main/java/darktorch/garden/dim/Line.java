package darktorch.garden.dim;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Passing on (the Dark Room spec, section 17.4): a grown Dim at its cap, with a pennant, may light a new one from its wick, if its player wants it to. Nobody goes:
 * the elder stays as it was for good and can still be played with, and only stops growing.
 */
public final class Line {
    private Line() {}

    /** What of each knack passes on: one part in this many. */
    static final int PART = 4;
    /** From leaning over to the candle's becoming a Dim; and how long that one takes to stand. */
    static final int LIGHTS = 30, KINDLES = 50;

    /** Whether it could pass on: grown, no elder yet, at its cap, with a pennant of its own. */
    static boolean ready(@Nullable Resident r) {
        return r != null && r.ofLine() && !r.elder && r.grown != 0 && r.beat != 0 && r.points() >= Knacks.cap(r.lives);
    }

    /** The cell beside a Dim where a candle would go: the one it stands in already, or an empty one, or null. */
    static @Nullable BlockPos beside(Nook n, Household h, Resident r) {
        BlockPos free = null;
        for (BlockPos c : n.cells()) {
            if (r.at == null || c.distManhattan(r.at) != 1) continue;
            if (r.body() != null && candle(r.body.level().getBlockState(c))) return c;
            if (free == null && n.open().contains(c) && !n.kept(c)) free = c;
        }
        return free;
    }

    static boolean candle(BlockState s) {
        return s.is(Blocks.CANDLE) && !s.getValue(CandleBlock.LIT);
    }

    /** Whether a candle set down in a cell by a player should stay unlit: it is for their Dim, beside it, to light. */
    static boolean awaits(ServerPlayer p, ServerLevel level, @Nullable Nook n, BlockPos cell) {
        if (n == null || !p.getUUID().equals(n.owner)) return false;
        Resident r = Roost.of(level.getServer()).household(n.owner).yours();
        return ready(r) && r.nook == n && r.at != null && r.at.distManhattan(cell) == 1;
    }

    /** What the one it would light starts with. */
    static int[] startsWith(Resident elder) {
        int[] out = new int[Knacks.COUNT];
        for (int i = 0; i < out.length; i++) out[i] = elder.knacks[i] / PART;
        return out;
    }

    static int streak(Resident elder) {
        int flame = Growing.flame(elder.grown);
        return Growing.COLOURS[Math.max(0, flame - 1)];
    }

    /** An empty hand held on the pane of an unlit candle beside a Dim that is ready. False if this isn't that. */
    static boolean kindles(ServerPlayer p, ServerLevel level, Nook n, BlockPos cell) {
        Roost roost = Roost.of(level.getServer());
        Household h = roost.household(n.owner);
        Resident old = h.yours();
        if (n.held || !n.live() || !awaits(p, level, n, cell) || !candle(level.getBlockState(cell)) || old.body() == null || old.body.is(Dim.OUTLINE) || old.body.hopping()) return false;
        // In the record it is all done now: nothing that happens to the window in the next moment undoes it.
        Resident young = passes(h, old);
        young.kindling = true;
        Bond.answered(level, h, p.getUUID(), Bond.PASS);
        h.ask = null;
        roost.setDirty();
        level.getServer().getDataStorage().scheduleSave();
        n.invited = n.asking = 0;
        n.kindling = cell;
        n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + LIGHTS + KINDLES + 20);
        old.awayUntil = level.getGameTime() + LIGHTS + KINDLES;
        old.body.lookAt(cell);
        old.body.act(Dim.LIGHT_WICK, n.shape().across(old.at, cell) < 0 ? -1 : 1);
        Nooks.later(level, LIGHTS, () -> stepsOut(level, roost, h, n, cell, old, young));
        return true;
    }

    /** The record's part: a new one of the line, which is yours from now on, and an elder. */
    static Resident passes(Household h, Resident old) {
        Resident young = new Resident(Kind.STUB);
        young.lives = old.lives + 1;
        young.litBy = old.id;
        young.sparks = old.sparks;
        System.arraycopy(startsWith(old), 0, young.knacks, 0, Knacks.COUNT);
        System.arraycopy(old.raised, 0, young.raised, 0, Knacks.COUNT);
        young.streak = streak(old);
        old.elder = true;
        old.wears();
        h.add(young);
        h.yours(young);
        return young;
    }

    private static void stepsOut(ServerLevel level, Roost roost, Household h, Nook n, BlockPos cell, Resident old, Resident young) {
        young.kindling = false;
        n.kindling = null;
        boolean here = roost.nooks.contains(n) && candle(level.getBlockState(cell));
        if (here) level.setBlock(cell, Blocks.AIR.defaultBlockState(), 3);
        if (!here || !n.live()) {
            Nooks.seat(level, roost, h);
            return;
        }
        // The nook is only looked at again in half a second, but this cell is empty already.
        List<BlockPos> open = new java.util.ArrayList<>(n.open);
        if (!open.contains(cell)) open.add(cell);
        n.open = n.cells().stream().filter(open::contains).toList();
        Nooks.moveIn(young, n, cell);
        young.awayUntil = level.getGameTime() + KINDLES;
        Dim d = Nooks.show(level, young);
        d.lookAhead();
        d.act(Dim.KINDLE, 0);
        if (old.body() != null) old.body.lookAt(cell);
        Growing.refresh(h);
        Hands.sound(level, cell, DimSounds.POP.get(), 0.8f);
        Nooks.changed(level, cell, h.owner);
        roost.setDirty();
        Nooks.later(level, KINDLES, () -> {
            if (young.body() != null && young.body.act() == Dim.KINDLE) {
                young.body.lookAtPlayer();
                young.body.act(h.hello(), 0);
            }
        });
    }

    /** Two knocks on the pane of another of the line: that is the one the player plays with now. False if this isn't that. */
    static boolean chooses(ServerPlayer p, ServerLevel level, Nook n, BlockPos cell) {
        Roost roost = Roost.of(level.getServer());
        Household h = roost.household(n.owner);
        Resident r = Nooks.isAt(h, n, cell);
        if (!p.getUUID().equals(n.owner) || n.held || r == null || !r.ofLine() || r == h.yours() || r.body() == null || r.body.is(Dim.OUTLINE)) return false;
        Resident was = h.yours();
        h.yours(r);
        h.ask = null;
        n.invited = 0;
        n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + 40);
        r.awayUntil = Math.max(r.awayUntil, level.getGameTime() + 40);
        r.body.lookAtPlayer();
        r.body.act(Dim.PUFF, 0);
        if (was != null && was.nook == n && was.body() != null) {
            was.body.lookAt(r.at);
            was.body.act(Dim.BOW, 0);
        }
        Growing.refresh(h);
        roost.setDirty();
        return true;
    }
}
