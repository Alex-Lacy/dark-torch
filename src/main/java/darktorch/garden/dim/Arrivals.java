package darktorch.garden.dim;

import darktorch.block.DarkSource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * Who arrives (the Dark Room spec, section 5): which dark light draws which kind, what seven of them still want, and
 * the answer to every lure that brings nobody. Fixed rules, never chance.
 */
public final class Arrivals {
    private Arrivals() {}

    /** Eyes open first; this many ticks later the rest of it steps out. */
    static final int EYES_TICKS = 14;
    /** How long somebody's very first Dim stands as an outline before it fills in. */
    static final int FIRST_OUTLINE_TICKS = 20;
    /** From the belly's first colour to the tuft lighting: 1.8 seconds, as the client draws it. */
    static final int FILL_TICKS = 36;
    /** One round of a mime, as the client draws it: eyes, lean, two pats, the mime itself, a look at the player, and a two-second rest. */
    public static final int MIME_TICKS = 110;
    /** Two lures of different families with at most two cells between them are a pair. */
    static final int PAIR_REACH = 3;
    /** Heights at which a nook is high enough for the Spire, and deep enough for the Tear. */
    static final int HIGH = 100, DEEP = 0;
    /** How near a player must stand for an outline to mind what they hold, in blocks. */
    static final double HAND_REACH = 6;

    /** What a kind still wants once its lure stands. The number is {@link Dim#MIME}'s argument. */
    public enum Want {
        NONE(0), SOUL_FLOOR(1), HANGING(2), HIGH(3), WATER(4), MUSHROOM(5), DEEP(6), LAVA(7), SNOW(8);

        final int mime;

        Want(int mime) {
            this.mime = mime;
        }
    }

    // ---- The table (section 5.1) ----

    /** Each family by the block its dark light copies. */
    private static final Map<Block, Kind> FAMILIES = new HashMap<>();

    private static void family(Kind k, Block... twins) {
        for (Block b : twins) FAMILIES.put(b, k);
    }

    static {
        family(Kind.STUB, Blocks.TORCH, Blocks.WALL_TORCH);
        family(Kind.FORK, Blocks.SOUL_TORCH, Blocks.SOUL_WALL_TORCH, Blocks.SOUL_LANTERN, Blocks.SOUL_CAMPFIRE);
        family(Kind.FAN, Blocks.COPPER_TORCH, Blocks.COPPER_WALL_TORCH, ((DarkSource) darktorch.ModBlocks.DARK_COPPER_LANTERN.get()).twin());
        family(Kind.VEE, Blocks.REDSTONE_TORCH, Blocks.REDSTONE_WALL_TORCH, Blocks.REDSTONE_LAMP);
        family(Kind.HOOP, Blocks.LANTERN);
        family(Kind.STAIR, Blocks.CANDLE);
        family(Kind.PLUME, Blocks.CAMPFIRE);
        family(Kind.SPIRE, Blocks.END_ROD);
        family(Kind.CROWN, Blocks.GLOWSTONE);
        family(Kind.FIN, Blocks.SEA_LANTERN);
        family(Kind.CAP, Blocks.SHROOMLIGHT);
        family(Kind.GRIN, Blocks.JACK_O_LANTERN);
        family(Kind.CROAK, Blocks.OCHRE_FROGLIGHT, Blocks.VERDANT_FROGLIGHT, Blocks.PEARLESCENT_FROGLIGHT);
        family(Kind.TEAR, Blocks.CRYING_OBSIDIAN);
        family(Kind.COAL, Blocks.MAGMA_BLOCK);
    }

    /** The kind a block in a cell draws, or null: any dark light of its family that is drinking light now (a candle must be lit). The abyssal twins draw nobody. */
    public static @Nullable Kind lure(BlockState s) {
        return s.getBlock() instanceof DarkSource d && Nook.drinks(s) && !darktorch.block.Absorption.isAbyssal(s) ? FAMILIES.get(d.twin()) : null;
    }

    /** The colour a kind's tuft burns when this lure drew it: a Croak's is its froglight's. */
    static int tuft(Kind k, BlockState lure) {
        if (k == Kind.CROAK && lure.getBlock() instanceof DarkSource d) {
            if (d.twin() == Blocks.VERDANT_FROGLIGHT) return 0x80E080;
            if (d.twin() == Blocks.PEARLESCENT_FROGLIGHT) return 0xF0A0D8;
        }
        return k.tuft;
    }

    public static Want want(Kind k) {
        return switch (k) {
            case FORK -> Want.SOUL_FLOOR;
            case HOOP -> Want.HANGING;
            case SPIRE -> Want.HIGH;
            case FIN -> Want.WATER;
            case CAP -> Want.MUSHROOM;
            case TEAR -> Want.DEEP;
            case COAL -> Want.LAVA;
            case DRIFT -> Want.SNOW;
            default -> Want.NONE;
        };
    }

    /** The between-kind two families draw together (section 5.2), or null. Only the first two are here. */
    static @Nullable Kind between(Kind a, Kind b) {
        if (is(a, b, Kind.STUB, Kind.FORK)) return Kind.TWIN;
        if (is(a, b, Kind.FIN, Kind.PLUME)) return Kind.DRIFT;
        return null;
    }

    private static boolean is(Kind a, Kind b, Kind x, Kind y) {
        return a == x && b == y || a == y && b == x;
    }

    /** Whether what a kind wants is there. */
    static boolean met(ServerLevel level, Nook n, Nook.Outline o) {
        return switch (want(o.kind)) {
            case NONE -> true;
            case SOUL_FLOOR -> {
                BlockState floor = level.getBlockState(o.lure.below());
                yield floor.is(Blocks.SOUL_SAND) || floor.is(Blocks.SOUL_SOIL);
            }
            case HANGING -> level.getBlockState(o.lure).getValueOrElse(BlockStateProperties.HANGING, false);
            case HIGH -> o.lure.getY() >= HIGH;
            case DEEP -> o.lure.getY() <= DEEP;
            case WATER -> holds(level, n, s -> s.is(Blocks.WATER_CAULDRON)) != null;
            case LAVA -> holds(level, n, s -> s.is(Blocks.LAVA_CAULDRON)) != null;
            case SNOW -> holds(level, n, s -> s.is(Blocks.POWDER_SNOW_CAULDRON)) != null;
            case MUSHROOM -> holds(level, n, s -> s.is(Blocks.POTTED_RED_MUSHROOM) || s.is(Blocks.POTTED_BROWN_MUSHROOM)) != null;
        };
    }

    private static @Nullable BlockPos holds(ServerLevel level, Nook n, Predicate<BlockState> what) {
        for (BlockPos c : n.cells()) if (what.test(level.getBlockState(c))) return c;
        return null;
    }

    /** Where an outline looks and pats while it mimes. */
    static BlockPos spot(ServerLevel level, Nook n, Nook.Outline o) {
        Want w = want(o.kind);
        return switch (w) {
            case SOUL_FLOOR, DEEP -> o.lure.below();
            case HANGING, HIGH -> o.lure.above();
            case NONE -> o.lure;
            default -> {
                // The empty cauldron or pot, if one stands ready; otherwise the nearest cell one could go in.
                BlockPos ready = holds(level, n, s -> s.is(w == Want.MUSHROOM ? Blocks.FLOWER_POT : Blocks.CAULDRON));
                if (ready != null) yield ready;
                BlockPos best = null;
                for (BlockPos c : n.open()) if (n.outlineAt(c) == null && (best == null || c.distManhattan(o.cell) < best.distManhattan(o.cell))) best = c;
                yield best == null ? o.lure : best;
            }
        };
    }

    /** Whether the item in a player's hand is one that would help an outline. */
    static boolean right(ServerLevel level, Nook n, Nook.Outline o, ItemStack held) {
        return switch (want(o.kind)) {
            case NONE, HIGH, DEEP -> false;
            case SOUL_FLOOR -> held.is(Items.SOUL_SAND) || held.is(Items.SOUL_SOIL);
            case HANGING -> held.getItem() instanceof BlockItem b && lure(b.getBlock().defaultBlockState()) == Kind.HOOP;
            case WATER -> held.is(Items.WATER_BUCKET) || cauldron(level, n, held);
            case LAVA -> held.is(Items.LAVA_BUCKET) || cauldron(level, n, held);
            case SNOW -> held.is(Items.POWDER_SNOW_BUCKET) || cauldron(level, n, held);
            case MUSHROOM -> held.is(Items.RED_MUSHROOM) || held.is(Items.BROWN_MUSHROOM)
                    || held.is(Items.FLOWER_POT) && holds(level, n, s -> s.getBlock() instanceof FlowerPotBlock) == null;
        };
    }

    private static boolean cauldron(ServerLevel level, Nook n, ItemStack held) {
        return held.is(Items.CAULDRON) && holds(level, n, s -> s.getBlock() instanceof net.minecraft.world.level.block.AbstractCauldronBlock) == null;
    }

    // ---- Judging a nook's lures ----

    /** Answers every lure in a nook that has just been checked: arrivals, outlines that go with their lures, and a "no" for the rest. */
    static void judge(ServerLevel level, Roost roost, Nook n) {
        Household h = roost.household(n.owner);
        for (Nook.Outline o : List.copyOf(n.outlines)) {
            if (n.lures.get(o.lure) != null && (o.mate == null || n.lures.get(o.mate) != null) && lureFor(n, o)) {
                // As long as its lure stands it stays: if something is in its cell now, it goes to the nearest free one.
                if (o.cell != null && n.open.contains(o.cell)) continue;
                BlockPos to = free(n, h, o.lure);
                if (to == null && o.cell == null) continue;
                Nooks.moves(level, n, o, to);
                roost.setDirty();
            } else leave(level, roost, n, o);
        }
        List<BlockPos> fresh = new ArrayList<>();
        n.lures.forEach((p, k) -> {
            if (n.judged.get(p) != k) fresh.add(p);
        });
        if (!n.judged.equals(n.lures)) {
            n.judged.clear();
            n.judged.putAll(n.lures);
            roost.setDirty();
        }
        if (!n.live) return;
        int wait = 0;
        boolean shuffled = false;
        for (var e : n.lures.entrySet()) {
            Kind k = e.getValue();
            Resident r = h.get(k);
            Nook.Outline waiting = r == null ? outline(roost, h, k) : null;
            boolean isNew = fresh.contains(e.getKey());
            if (r != null) {
                if (!isNew) continue;
                // It puffs up wherever it lives; if that is another window, somebody here answers too.
                if (r.body() != null) r.body.act(Dim.PUFF, 0);
                if (r.nook != null && r.nook != n) heard(level, n, e.getKey());
            } else if (waiting != null) {
                if (!isNew || waiting.lure.equals(e.getKey())) continue;
                if (waiting.body() != null) tilts(level, waiting);
                if (waiting.body() == null || !n.outlines.contains(waiting)) heard(level, n, e.getKey());
            } else if (arrive(level, roost, n, k, e.getKey(), null, wait)) {
                wait += 3;
            } else if (isNew && !shuffled) {
                shuffled = true;
                full(level, n);
            }
        }
        pairs(level, roost, n, h, fresh, wait);
    }

    /** Whether an outline's lure is still the family that drew it. */
    private static boolean lureFor(Nook n, Nook.Outline o) {
        Kind k = n.lures.get(o.lure);
        return o.mate == null ? k == o.kind : between(k, n.lures.get(o.mate)) == o.kind;
    }

    private static void pairs(ServerLevel level, Roost roost, Nook n, Household h, List<BlockPos> fresh, int wait) {
        List<BlockPos> at = List.copyOf(n.lures.keySet());
        boolean said = false;
        for (int i = 0; i < at.size(); i++) {
            for (int j = i + 1; j < at.size() && Math.abs(n.shape().across(at.get(i), at.get(j))) <= PAIR_REACH; j++) {
                Kind a = n.lures.get(at.get(i)), b = n.lures.get(at.get(j)), both = between(a, b);
                boolean isNew = fresh.contains(at.get(i)) || fresh.contains(at.get(j));
                if (a == b) continue;
                if (both != null) {
                    if (!h.has(both) && outline(roost, h, both) == null) arrive(level, roost, n, both, at.get(i), at.get(j), wait);
                } else if (isNew && !said) {
                    said = true;
                    // Once both are in: the two look at each other, then turn away.
                    Nooks.later(level, 50, () -> {
                        Resident x = h.get(a), y = h.get(b);
                        if (x == null || y == null || x.nook != n || y.nook != n || x.body() == null || y.body() == null) return;
                        x.body.lookAt(y.at);
                        y.body.lookAt(x.at);
                        n.quietUntil = level.getGameTime() + 40;
                        Nooks.later(level, 24, () -> {
                            for (Resident r : List.of(x, y)) {
                                if (r.body() == null) continue;
                                r.body.lookAhead();
                                r.body.act(Dim.LOOK_AWAY, 0);
                            }
                        });
                    });
                }
            }
        }
    }

    /** The outline of a kind waiting in any of a player's nooks, or null. */
    static Nook.@Nullable Outline outline(Roost roost, Household h, Kind k) {
        for (Nook n : roost.nooksOf(h.owner)) for (Nook.Outline o : n.outlines) if (o.kind == k) return o;
        return null;
    }

    /** The nearest cell to a lure that is dark, empty and nobody's, or null. */
    static @Nullable BlockPos free(Nook n, Household h, BlockPos lure) {
        BlockPos best = null;
        int near = Integer.MAX_VALUE;
        for (BlockPos c : n.open()) {
            if (n.outlineAt(c) != null || Nooks.livesAt(h, n, c) != null) continue;
            // One that somebody is only visiting comes last.
            int d = c.distManhattan(lure) + (Nooks.isAt(h, n, c) == null ? 0 : Nook.LONGEST);
            if (d < near) {
                near = d;
                best = c;
            }
        }
        return best;
    }

    /** Somebody new comes to a lure, as itself or as an outline. False if there is no cell for it. */
    private static boolean arrive(ServerLevel level, Roost roost, Nook n, Kind k, BlockPos lure, @Nullable BlockPos mate, int wait) {
        Household h = roost.household(n.owner);
        BlockPos cell = free(n, h, lure);
        if (cell == null) return false;
        int tuft = tuft(k, level.getBlockState(lure));
        roost.setDirty();
        if (want(k) == Want.NONE && h.size() > 0) {
            Resident r = h.join(k);
            r.belly = r.tuft = tuft;
            Nooks.moveIn(r, n, cell);
            if (Nooks.watched(level, n)) Nooks.opensEyes(level, Nooks.show(level, r), EYES_TICKS + wait);
            return true;
        }
        Nook.Outline o = new Nook.Outline(k, lure, mate, cell, tuft, ++n.outlined);
        n.outlines.add(o);
        o.since = level.getGameTime();
        if (Nooks.watched(level, n)) Nooks.opensEyes(level, Nooks.show(level, n, o), EYES_TICKS + wait);
        Nooks.later(level, EYES_TICKS + wait + FIRST_OUTLINE_TICKS, () -> tryFill(level, roost, n, o));
        return true;
    }

    /** Fills an outline in if what it wants is there and it has been seen as an outline for a moment. */
    static void tryFill(ServerLevel level, Roost roost, Nook n, Nook.Outline o) {
        if (o.filling != 0 || o.cell == null || !n.live || !n.outlines.contains(o) || level.getGameTime() < o.since + EYES_TICKS + FIRST_OUTLINE_TICKS || !met(level, n, o)) return;
        o.filling = level.getGameTime();
        // It is a resident from its first colour on, so nothing can lose it now, and it takes your Dim's build as that is this moment.
        Household h = roost.household(n.owner);
        Resident r = h.join(o.kind);
        r.belly = r.tuft = o.tuft;
        Nooks.moveIn(r, n, o.cell);
        n.outlines.remove(o);
        roost.setDirty();
        Dim d = o.body();
        if (d == null) return;
        r.body = d;
        r.dress(d);
        d.lookAhead();
        d.act(Dim.IDLE, 0);
        d.fill();
        Nooks.later(level, FILL_TICKS, () -> {
            d.set(Dim.OUTLINE, false);
            d.lookAtPlayer();
            d.act(h.hello(), 0);
        });
    }

    /** Its lure is gone before its want was met: it waves and goes, and comes back with the lure. */
    static void leave(ServerLevel level, Roost roost, Nook n, Nook.Outline o) {
        n.outlines.remove(o);
        roost.setDirty();
        Nooks.wavesOff(level, o.body());
    }

    /** No room: everyone shuffles up, outlines too, and the one nearest the end pats the wall there. */
    private static void full(ServerLevel level, Nook n) {
        for (Dim d : Nooks.bodies(level, n)) d.act(Dim.SHUFFLE, 0);
        long now = level.getGameTime();
        for (Nook.Outline o : n.outlines) {
            o.reacted = now + 20;
            o.mimed = 0;
        }
        n.quietUntil = now + 50;
        Nooks.later(level, 16, () -> {
            // Chosen now, since the lamp itself may have taken somebody's cell.
            Dim end = null;
            for (Dim d : Nooks.bodies(level, n)) if (end == null || n.cells().indexOf(d.to()) > n.cells().indexOf(end.to())) end = d;
            if (end == null) return;
            BlockPos last = n.cells().getLast(), wall = last.relative(n.front().getAxis() == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH);
            end.lookAt(wall);
            end.act(Dim.PAT_WALL, n.shape().across(last, wall));
        });
    }

    /** An outline cocks its head, and takes its mime up again after. */
    private static void tilts(ServerLevel level, Nook.Outline o) {
        o.body.act(Dim.HEAD_TILT, 0);
        o.reacted = level.getGameTime();
        o.mimed = 0;
    }

    /** The answer to a lamp that has nothing to do with anyone in this window: the nearest looks at it, or with nobody here its pane rings. */
    private static void heard(ServerLevel level, Nook n, BlockPos lure) {
        if (!notices(level, n, lure, false)) Hands.ring(level, n.shape(), lure, net.minecraft.world.phys.Vec3.atCenterOf(n.pane(lure)), 0);
    }

    /** Whoever is nearest to a cell, resident or outline, cocks its head at it (or at the player). False if nobody is here to. */
    static boolean notices(ServerLevel level, Nook n, BlockPos cell, boolean atPlayer) {
        Dim best = null;
        for (Dim d : Nooks.bodies(level, n))
            if (!d.hopping() && !d.is(Dim.EYES_ONLY) && (best == null || d.to().distManhattan(cell) < best.to().distManhattan(cell))) best = d;
        if (best == null) return false;
        if (atPlayer) best.lookAtPlayer();
        else best.lookAt(cell);
        n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + 24);
        for (Nook.Outline o : n.outlines) {
            if (o.body() != best) continue;
            tilts(level, o);
            return true;
        }
        best.act(Dim.HEAD_TILT, 0);
        return true;
    }

    // ---- What outlines do while they wait ----

    /** Called every ten ticks: the newest mimes, all of them mind what the nearest player holds. */
    static void wait(ServerLevel level, Roost roost, Nook n, net.minecraft.world.entity.player.@Nullable Player near) {
        Nook.Outline newest = n.outlines.isEmpty() ? null : n.outlines.getLast();
        long now = level.getGameTime();
        for (Nook.Outline o : List.copyOf(n.outlines)) {
            tryFill(level, roost, n, o);
            Dim d = o.body();
            if (d == null || o.filling != 0 || d.is(Dim.EYES_ONLY)) continue;
            ItemStack held = near == null || n.distance(near.position()) > HAND_REACH ? ItemStack.EMPTY : near.getMainHandItem();
            String item = held.isEmpty() ? "" : held.getItem().toString();
            boolean changed = !item.equals(o.held);
            o.held = item;
            if (right(level, n, o, held)) {
                d.lookAtPlayer();
                if (d.act() != Dim.PAWS_ON_GLASS) d.act(Dim.PAWS_ON_GLASS, 0);
                o.mimed = 0;
                continue;
            }
            if (d.act() == Dim.PAWS_ON_GLASS) d.act(Dim.IDLE, 0);
            if (changed && !held.isEmpty() && want(o.kind) != Want.NONE) {
                d.lookAhead();
                d.act(Dim.LOOK_AWAY, 0);
                o.reacted = now;
                o.mimed = 0;
                continue;
            }
            if (now - o.reacted < 30) continue;
            d.lookAt(spot(level, n, o));
            if (o != newest) {
                if (d.act() == Dim.MIME) d.act(Dim.IDLE, 0);
                o.mimed = 0;
            } else if (want(o.kind) != Want.NONE && now - o.mimed >= MIME_TICKS) {
                o.mimed = now;
                d.act(Dim.MIME, want(o.kind).mime);
            }
        }
    }
}
