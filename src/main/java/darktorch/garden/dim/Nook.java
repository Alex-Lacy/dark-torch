package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import darktorch.block.Absorption;
import darktorch.block.DarkSource;
import darktorch.block.SingularityBlock;
import darktorch.darkness.DarknessField;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A nook (the Dark Room spec, section 4): a straight run of one-block cells at one height, each closed in front with
 * Dusk Glass and shut in by full blocks everywhere else. This class holds the shape and dark tests, which run the same
 * on both sides, and the server's registered nook.
 */
public final class Nook {
    /** Only the first this many cells of a longer run count, from its west or north end. */
    public static final int LONGEST = 16;

    /** A run of cells with the same front (the side the glass is on), from its west or north end. */
    public record Shape(Direction front, List<BlockPos> cells) {
        public BlockPos pane(BlockPos cell) {
            return cell.relative(front);
        }

        /** How many panes to the viewer's right the second cell is from the first (less than 0: to the left). */
        public int across(BlockPos from, BlockPos to) {
            Direction right = front.getCounterClockWise();
            return (to.getX() - from.getX()) * right.getStepX() + (to.getZ() - from.getZ()) * right.getStepZ();
        }
    }

    /** One that isn't here yet (section 5, rules 3 and 5): it belongs to its lure and stays for as long as that stands. */
    static final class Outline {
        final Kind kind;
        final BlockPos lure;
        /** Its cell, or null while there is no room and it waits unseen. */
        @Nullable BlockPos cell;
        /** The other lure of a between-kind's pair, or null. */
        final @Nullable BlockPos mate;
        /** The colour its tuft will burn. */
        final int tuft;
        /** Counts up through the nook, so the newest is the one that mimes. */
        final int order;

        // Not saved.
        @Nullable Dim body;
        /** When it was first seen, and when it began to fill (0: not yet). */
        long since, filling;
        long mimed, reacted;
        String held = "";
        Arrivals.Want wants = Arrivals.Want.NONE;

        Outline(Kind kind, BlockPos lure, @Nullable BlockPos mate, @Nullable BlockPos cell, int tuft, int order) {
            this.kind = kind;
            this.lure = lure;
            this.mate = mate;
            this.cell = cell;
            this.tuft = tuft;
            this.order = order;
        }

        @Nullable Dim body() {
            return body != null && !body.isRemoved() ? body : null;
        }
    }

    // ---- The registered nook ----

    final ResourceKey<Level> level;
    final UUID owner;
    /** Counts up through the world: when two runs are joined, the older nook's owner keeps the whole. */
    final long number;
    private Shape shape = new Shape(Direction.SOUTH, List.of());
    final List<Outline> outlines = new ArrayList<>();
    int outlined;
    /** The lures already judged and what each drew, so that each is answered once, when it is placed. */
    final Map<BlockPos, Kind> judged = new HashMap<>();

    // Worked out at each check, not saved.
    Map<BlockPos, Kind> lures = Map.of();
    /** Cells that are dark and empty. */
    List<BlockPos> open = List.of();
    boolean live;
    long checked = Long.MIN_VALUE / 2, busyUntil, idleAt;
    /** Until when everyone here is busy with an answer, and nobody idles or looks round. */
    long quietUntil;
    /** When two neighbours next do something together. */
    long neighbourAt;
    /** A game has everyone here: nobody idles or hops home until it lets go. */
    boolean held;
    /** The torch show that is on, or null. It keeps nobody from answering a player. */
    @Nullable Show show;
    /** The pane tapped while somebody was mid-hop, answered once they land. */
    @Nullable BlockPos nextTap;
    /** Tag (section 8.2): the round being played, when an invitation ends, when it may ask again, and what was last tapped. */
    @Nullable Tag round;
    /** Seek (section 8.3), and whether the rap that is waiting for an answer asks for it. */
    @Nullable Seek seek;
    boolean asksSeek;
    int raps;
    /** The Run (section 17.2) that is on; the course the cells make, the lectern among them, or null; and who has been told of the pennants here. */
    @Nullable Run run;
    @Nullable Course course;
    @Nullable BlockPos lectern;
    final java.util.Set<UUID> flagged = new java.util.HashSet<>();
    /** When the next lesson, play, chase and look out through the panes are due; and how often something other than a game has been asked for. */
    long lessonAt, playAt, rompAt, lookedOut;
    int others;
    /** The candle that is just being lit, which nobody takes out now. */
    @Nullable BlockPos kindling;
    /** The pane two taps are being counted on, and whether nobody was behind it at the first. */
    @Nullable BlockPos tappedCell;
    boolean tappedEmpty;
    /** The heap they lie in (section 9), when somebody last stood near, and when somebody last touched the glass. */
    @Nullable Heap heap;
    long nobody, stirred;
    /** Friends' Dims staying here (section 12). Their households are their owners'. */
    final List<Resident> guests = new ArrayList<>();
    /** Until when your Dim holds up its page. */
    long asking;
    /** How often somebody who hasn't opened the page has been asked anything: the page and a rap take turns. */
    int pages;
    /** When they may next ask for the light in their owner's hand, and who has been told how much is left in the lights here ({@link Drinking}). */
    long asksAt;
    final java.util.Set<UUID> told = new java.util.HashSet<>();
    long invited, askAgain, touched, tappedAt = Long.MIN_VALUE / 2, giftUntil;
    int taps;
    /** Who tapped last: two players' single taps are no double one. */
    @Nullable UUID tappedBy;
    /** Who won the build gift that is open until {@code giftUntil}. */
    @Nullable UUID giftFor;
    int unready;
    /** The nearest light in the room, and when it was last looked for. */
    @Nullable BlockPos light;
    long litAt = Long.MIN_VALUE / 2;

    Nook(ResourceKey<Level> level, UUID owner, long number) {
        this.level = level;
        this.owner = owner;
        this.number = number;
    }

    void shape(Shape s) { shape = s; }
    public Shape shape() { return shape; }
    public Direction front() { return shape.front(); }
    public List<BlockPos> cells() { return shape.cells(); }
    public BlockPos pane(BlockPos cell) { return shape.pane(cell); }
    public UUID owner() { return owner; }
    /** Live: it has a lure and a dark, empty cell. */
    public boolean live() { return live; }
    /** The cells that are dark and empty (a Dim may be in one). */
    public List<BlockPos> open() { return open; }

    /** How far a point is from the nearest pane, in blocks. */
    double distance(Vec3 p) {
        double best = Double.MAX_VALUE;
        for (BlockPos c : cells()) best = Math.min(best, Vec3.atCenterOf(pane(c)).distanceToSqr(p));
        return Math.sqrt(best);
    }

    /**
     * The cells a Dim in this one can hop to (itself among them): the open cells on either side, as far as the first
     * cell with a thing in it.
     */
    public List<BlockPos> reach(BlockPos cell) {
        List<BlockPos> run = cells();
        int at = run.indexOf(cell);
        if (at < 0) return List.of();
        int from = at, to = at;
        while (from > 0 && open.contains(run.get(from - 1))) from--;
        while (to < run.size() - 1 && open.contains(run.get(to + 1))) to++;
        return run.subList(from, to + 1);
    }

    @Nullable Outline outlineAt(BlockPos cell) {
        for (Outline o : outlines) if (cell.equals(o.cell)) return o;
        return null;
    }

    @Nullable Resident guestAt(BlockPos cell) {
        for (Resident r : guests) if (cell.equals(r.at)) return r;
        return null;
    }

    /** Whether an outline or a guest has a cell, so that nobody who lives here takes it. */
    boolean kept(BlockPos cell) {
        return outlineAt(cell) != null || guestAt(cell) != null;
    }

    // ---- The tests, on either side ----

    /** A block that can shut a nook in: full, opaque, and not a dark light (darkness passes through those). */
    public static boolean wall(BlockState s) {
        return s.isSolidRender() && !(s.getBlock() instanceof DarkSource);
    }

    /** What may stand in a cell: a dark light, a cauldron, a flower pot, a skull or head, an amethyst cluster, one of the Abyss's light-things, an ordinary light to be drunk, or what gives a window a purpose (section 17): a note block, a lectern, an unlit candle. */
    public static boolean isCellThing(BlockState s) {
        var b = s.getBlock();
        if (b instanceof LiquidBlock || b instanceof BaseFireBlock || b instanceof SingularityBlock) return false;
        return b instanceof DarkSource || b instanceof AbstractCauldronBlock || b instanceof FlowerPotBlock || b instanceof AbstractSkullBlock || b instanceof AmethystClusterBlock || b instanceof FloorThingBlock || Drinking.ordinary(b) || s.is(Blocks.NOTE_BLOCK) || s.is(Blocks.LECTERN) || Line.candle(s);
    }

    private static boolean isPane(BlockState s) {
        return s.getBlock() instanceof DuskGlassBlock;
    }

    /** The front of a cell, or null if this place isn't one. */
    public static @Nullable Direction front(Level level, BlockPos cell) {
        if (!level.isLoaded(cell)) return null;
        BlockState in = level.getBlockState(cell);
        if (!in.isAir() && !isCellThing(in)) return null;
        Direction front = null;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos beside = cell.relative(d);
            if (!level.isLoaded(beside)) return null;
            if (!isPane(level.getBlockState(beside))) continue;
            if (front != null) return null;
            front = d;
        }
        if (front == null || !wall(level.getBlockState(cell.relative(front.getOpposite())))) return null;
        return wall(level.getBlockState(cell.below())) && wall(level.getBlockState(cell.above())) ? front : null;
    }

    /** The run this cell is part of, or null if it is no cell, its run isn't shut at both ends, or it lies past the first sixteen. */
    public static @Nullable Shape find(Level level, BlockPos cell) {
        Shape s = run(level, cell);
        return s != null && s.cells().contains(cell) ? s : null;
    }

    /** As {@link #find}, from any cell of a run however long: its first sixteen cells, from its west or north end, are the nook. */
    static @Nullable Shape run(Level level, BlockPos cell) {
        Direction front = front(level, cell);
        if (front == null) return null;
        Direction back = front.getAxis() == Direction.Axis.Z ? Direction.WEST : Direction.NORTH;
        BlockPos first = cell.immutable(), next;
        while (front(level, next = first.relative(back)) == front) first = next;
        if (!level.isLoaded(next) || !wall(level.getBlockState(next))) return null;
        List<BlockPos> cells = new ArrayList<>(List.of(first));
        BlockPos last = first;
        while (front(level, next = last.relative(back.getOpposite())) == front) {
            last = next;
            if (cells.size() < LONGEST) cells.add(last);
        }
        // The far end of a very long run may lie where nobody is; what can be seen of it is shut.
        boolean seen = level.isLoaded(next) && level.isLoaded(next.relative(front)) && level.isLoaded(next.relative(front.getOpposite())) && level.isLoaded(next.relative(back.getOpposite()));
        if (!seen ? cells.size() < LONGEST : !wall(level.getBlockState(next))) return null;
        return new Shape(front, List.copyOf(cells));
    }

    /** The cell behind a pane, looking from the side it was clicked on first; null if it fronts none. */
    public static @Nullable BlockPos behind(Level level, BlockPos pane, @Nullable Direction clicked) {
        if (!isPane(level.getBlockState(pane))) return null;
        if (clicked != null && clicked.getAxis().isHorizontal() && front(level, pane.relative(clicked.getOpposite())) == clicked) return pane.relative(clicked.getOpposite());
        for (Direction d : Direction.Plane.HORIZONTAL) if (front(level, pane.relative(d)) == d.getOpposite()) return pane.relative(d);
        return null;
    }

    /** Whether a cell is dark: there is darkness there. The shape already shuts outside light out. */
    public static boolean dark(Level level, BlockPos cell) {
        return DarknessField.of(level).at(cell) >= 1;
    }

    /** Whether a run is live just now, from the world alone (the client has no record to ask). */
    public static boolean live(Level level, Shape s) {
        boolean lure = false, open = false;
        for (BlockPos c : s.cells()) {
            BlockState in = level.getBlockState(c);
            lure |= Arrivals.lure(in) != null;
            open |= in.isAir() && dark(level, c);
        }
        return lure && open;
    }

    /** Whether a block is a dark light that is drinking light now. */
    static boolean drinks(BlockState s) {
        return Absorption.of(s) > 0;
    }

    // ---- Saving ----

    CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putString("level", level.identifier().toString());
        t.putString("owner", owner.toString());
        t.putLong("number", number);
        t.putInt("front", front().get2DDataValue());
        t.putLongArray("cells", cells().stream().mapToLong(BlockPos::asLong).toArray());
        CompoundTag known = new CompoundTag();
        judged.forEach((at, kind) -> known.putString(Long.toString(at.asLong()), kind.name()));
        t.put("judged", known);
        t.putInt("outlined", outlined);
        ListTag list = new ListTag();
        for (Outline o : outlines) {
            CompoundTag out = new CompoundTag();
            out.putString("kind", o.kind.name());
            out.putLong("lure", o.lure.asLong());
            if (o.mate != null) out.putLong("mate", o.mate.asLong());
            if (o.cell != null) out.putLong("cell", o.cell.asLong());
            out.putInt("tuft", o.tuft);
            out.putInt("order", o.order);
            list.add(out);
        }
        t.put("outlines", list);
        return t;
    }

    /** Null if it can't be read. An outline or a lure that can't is left out alone. */
    static @Nullable Nook load(CompoundTag t) {
        Identifier where = Identifier.tryParse(t.getStringOr("level", ""));
        UUID owner = Household.id(t.getStringOr("owner", ""));
        List<BlockPos> cells = new ArrayList<>();
        for (long c : t.getLongArray("cells").orElse(new long[0])) cells.add(BlockPos.of(c));
        if (where == null || owner == null || cells.isEmpty()) return null;
        Nook n = new Nook(ResourceKey.create(Registries.DIMENSION, where), owner, t.getLongOr("number", 0));
        n.shape = new Shape(Direction.from2DDataValue(t.getIntOr("front", 0)), List.copyOf(cells));
        CompoundTag known = t.getCompoundOrEmpty("judged");
        for (String at : known.keySet()) {
            try {
                n.judged.put(BlockPos.of(Long.parseLong(at)), Kind.valueOf(known.getStringOr(at, "")));
            } catch (IllegalArgumentException e) {
                // It is only judged once more.
                DarkTorchMod.LOGGER.warn("A nook's lure can't be read: {} at {}", known.getStringOr(at, ""), at);
            }
        }
        n.outlined = t.getIntOr("outlined", 0);
        ListTag list = t.getListOrEmpty("outlines");
        for (int i = 0; i < list.size(); i++) {
            CompoundTag o = list.getCompoundOrEmpty(i);
            try {
                Kind kind = Kind.valueOf(o.getStringOr("kind", ""));
                n.outlines.add(new Outline(kind, BlockPos.of(o.getLongOr("lure", 0)), o.contains("mate") ? BlockPos.of(o.getLongOr("mate", 0)) : null,
                        o.contains("cell") ? BlockPos.of(o.getLongOr("cell", 0)) : null, o.getIntOr("tuft", kind.tuft), o.getIntOr("order", i)));
            } catch (IllegalArgumentException e) {
                DarkTorchMod.LOGGER.warn("An outline is of a kind this version doesn't know, {}; its lure will be judged again", o.getStringOr("kind", "?"));
                n.judged.remove(BlockPos.of(o.getLongOr("lure", 0)));
            }
        }
        return n;
    }
}
