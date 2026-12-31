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
    public static final int MIME_TICKS = 136;
    /** Two lures of different families with at most two cells between them are a pair. */
    static final int PAIR_REACH = 3;
    /** Heights at which a nook is high enough for the Spire, and deep enough for the Tear. */
    static final int HIGH = 100, DEEP = 0;
    /** How near a player must stand for an outline to mind what they hold, in blocks. */
    static final double HAND_REACH = 6;

    /** What a kind still wants once its lure stands. The number is {@link Dim#MIME}'s argument. */
    public enum Want {
        NONE(0), SOUL_FLOOR(1), HANGING(2), HIGH(3), WATER(4), MUSHROOM(5), DEEP(6), LAVA(7), SNOW(8),
        /** Your own Dim next door, long or round. */
        YOURS_LONG(9), YOURS_ROUND(10), FERN(11);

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

    /** The kind whose family an ordinary light belongs to, or null. */
    static @Nullable Kind family(Block twin) {
        return FAMILIES.get(twin);
    }

    /** The kind a block in a cell draws, or null: any dark light of its family that is drinking light now (a candle must be lit). The abyssal twins draw nobody. One of the Abyss's light-things draws its deep kind. */
    public static @Nullable Kind lure(BlockState s) {
        if (s.getBlock() instanceof FloorThingBlock) return Sparks.draws(s.getValue(FloorThingBlock.FLOOR));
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

    /** What a kind wants, in the order it asks. The odd ones' answer is the world's. */
    static List<Want> wants(ServerLevel level, Kind k) {
        Oddities.Odd odd = Oddities.of(level.getServer(), k);
        if (odd != null) return List.of(odd.want());
        if (k == Kind.FROST) return List.of(Want.SNOW, Want.YOURS_LONG);
        return want(k) == Want.NONE ? List.of() : List.of(want(k));
    }

    /** The first thing an outline still wants, or none. */
    static Want next(ServerLevel level, Nook n, Nook.Outline o) {
        for (Want w : wants(level, o.kind)) if (!met(level, n, o, w)) return w;
        return Want.NONE;
    }

    private static Want want(Kind k) {
        return switch (k) {
            case FORK -> Want.SOUL_FLOOR;
            case HOOP -> Want.HANGING;
            case SPIRE -> Want.HIGH;
            case FIN -> Want.WATER;
            case CAP -> Want.MUSHROOM;
            case TEAR -> Want.DEEP;
            case COAL -> Want.LAVA;
            case DRIFT -> Want.SNOW;
            case SOOT, LUMP -> Want.YOURS_ROUND;
            case WEEP -> Want.YOURS_LONG;
            case MOSS -> Want.FERN;
            default -> Want.NONE;
        };
    }

    /** The between-kind two families draw together (section 5.2), or null. */
    static @Nullable Kind between(Kind a, Kind b) {
        if (is(a, b, Kind.STUB, Kind.FORK)) return Kind.TWIN;
        if (is(a, b, Kind.FIN, Kind.PLUME)) return Kind.DRIFT;
        if (is(a, b, Kind.CROWN, Kind.FIN)) return Kind.GLINT;
        if (is(a, b, Kind.PLUME, Kind.STAIR)) return Kind.SOOT;
        if (is(a, b, Kind.HOOP, Kind.FAN)) return Kind.BELL;
        if (is(a, b, Kind.CROAK, Kind.CAP)) return Kind.MOSS;
        if (is(a, b, Kind.COAL, Kind.PLUME)) return Kind.SMOULDER;
        if (is(a, b, Kind.SPIRE, Kind.FIN)) return Kind.FROST;
        if (is(a, b, Kind.VEE, Kind.FAN)) return Kind.ECHO_EAR;
        if (is(a, b, Kind.GRIN, Kind.CAP)) return Kind.LUMP;
        if (is(a, b, Kind.SPIRE, Kind.STAIR)) return Kind.NEEDLE;
        if (is(a, b, Kind.TEAR, Kind.FORK)) return Kind.WEEP;
        return null;
    }

    /** As {@link #between(Kind, Kind)}, with the odd ones of this world too. */
    static @Nullable Kind between(ServerLevel level, Kind a, Kind b) {
        Kind k = between(a, b);
        if (k == null) for (Oddities.Odd o : Oddities.of(level.getServer())) if (o.drawnBy(a, b)) return o.kind();
        return k;
    }

    /** What draws a kind, as items to show on the page: one dark light, two, or a thing of the Abyss. Empty for an odd one, whose pair is the world's secret. */
    public static List<net.minecraft.world.item.ItemStack> drawnBy(Kind k) {
        for (int i = 0; i < Sparks.COUNT; i++) if (Sparks.draws(i) == k) return List.of(Sparks.thing(i));
        if (k.ordinal() <= Kind.COAL.ordinal()) return List.of(light(k));
        for (int a = 0; a <= Kind.COAL.ordinal(); a++)
            for (int b = a + 1; b <= Kind.COAL.ordinal(); b++) if (between(Kind.of(a), Kind.of(b)) == k) return List.of(light(Kind.of(a)), light(Kind.of(b)));
        return List.of();
    }

    /** One dark light of a family. */
    public static net.minecraft.world.item.ItemStack light(Kind family) {
        return new net.minecraft.world.item.ItemStack(switch (family) {
            case FORK -> darktorch.ModBlocks.DARK_SOUL_TORCH.get();
            case FAN -> darktorch.ModBlocks.DARK_COPPER_TORCH.get();
            case VEE -> darktorch.ModBlocks.DARK_REDSTONE_TORCH.get();
            case HOOP -> darktorch.ModBlocks.DARK_LANTERN.get();
            case STAIR -> darktorch.ModBlocks.DARK_CANDLE.get();
            case PLUME -> darktorch.ModBlocks.DARK_CAMPFIRE.get();
            case SPIRE -> darktorch.ModBlocks.DARK_END_ROD.get();
            case CROWN -> darktorch.ModBlocks.DARK_GLOWSTONE.get();
            case FIN -> darktorch.ModBlocks.DARK_SEA_LANTERN.get();
            case CAP -> darktorch.ModBlocks.DARK_SHROOMLIGHT.get();
            case GRIN -> darktorch.ModBlocks.DARK_JACK_O_LANTERN.get();
            case CROAK -> darktorch.ModBlocks.DARK_OCHRE_FROGLIGHT.get();
            case TEAR -> darktorch.ModBlocks.DARK_CRYING_OBSIDIAN.get();
            case COAL -> darktorch.ModBlocks.DARK_MAGMA_BLOCK.get();
            default -> darktorch.ModBlocks.DARK_TORCH.get();
        });
    }

    /** Whether a kind comes from the Abyss; those make no pairs. */
    static boolean deep(Kind k) {
        return k.ordinal() >= Kind.STAR_COUNTER.ordinal();
    }

    private static boolean is(Kind a, Kind b, Kind x, Kind y) {
        return a == x && b == y || a == y && b == x;
    }

    /** Whether a thing an outline wants is there. For a pair, either of its lures will do. */
    private static boolean met(ServerLevel level, Nook n, Nook.Outline o, Want want) {
        return switch (want) {
            case NONE -> true;
            case SOUL_FLOOR -> soul(level, o.lure) || o.mate != null && soul(level, o.mate);
            case HANGING -> hangs(level, o.lure) || o.mate != null && hangs(level, o.mate);
            case YOURS_LONG, YOURS_ROUND -> {
                Resident yours = yours(level, n);
                yield yours != null && !yours.body.hopping() && o.cell != null && Neighbours.nextDoor(n, yours.at, o.cell) && yours.build() == (want == Want.YOURS_LONG ? Build.LONG : Build.ROUND);
            }
            case FERN -> holds(level, n, s -> s.is(Blocks.POTTED_FERN)) != null;
            case HIGH -> o.lure.getY() >= HIGH;
            case DEEP -> o.lure.getY() <= DEEP;
            case WATER -> holds(level, n, s -> s.is(Blocks.WATER_CAULDRON)) != null;
            case LAVA -> holds(level, n, s -> s.is(Blocks.LAVA_CAULDRON)) != null;
            case SNOW -> holds(level, n, s -> s.is(Blocks.POWDER_SNOW_CAULDRON)) != null;
            case MUSHROOM -> holds(level, n, s -> s.is(Blocks.POTTED_RED_MUSHROOM) || s.is(Blocks.POTTED_BROWN_MUSHROOM)) != null;
        };
    }

    private static boolean soul(ServerLevel level, BlockPos lure) {
        BlockState floor = level.getBlockState(lure.below());
        return floor.is(Blocks.SOUL_SAND) || floor.is(Blocks.SOUL_SOIL);
    }

    private static boolean hangs(ServerLevel level, BlockPos lure) {
        return level.getBlockState(lure).getValueOrElse(BlockStateProperties.HANGING, false);
    }

    /** The owner's own Dim, if it is awake in this nook. */
    private static @Nullable Resident yours(ServerLevel level, Nook n) {
        Resident yours = Roost.of(level.getServer()).household(n.owner).yours();
        return yours == null || yours.nook != n || yours.body() == null || yours.body.is(Dim.ASLEEP) ? null : yours;
    }

    /** Whether a tap on a cell should bring your own Dim, since an outline next door is waiting for it. Even past a lamp: the pair that drew the outline may well stand between them. */
    static @Nullable Resident wanted(ServerLevel level, Nook n, BlockPos cell) {
        Resident yours = yours(level, n);
        if (yours == null || !n.open().contains(cell) || n.kept(cell)) return null;
        for (Nook.Outline o : n.outlines) {
            if (o.cell == null || !Neighbours.nextDoor(n, cell, o.cell)) continue;
            Want w = next(level, n, o);
            if (w == Want.YOURS_LONG || w == Want.YOURS_ROUND) return yours;
        }
        return null;
    }

    private static @Nullable BlockPos holds(ServerLevel level, Nook n, Predicate<BlockState> what) {
        for (BlockPos c : n.cells()) if (what.test(level.getBlockState(c))) return c;
        return null;
    }

    /** Where an outline looks and pats while it mimes. */
    static BlockPos spot(ServerLevel level, Nook n, Nook.Outline o, Want w) {
        return switch (w) {
            case YOURS_LONG, YOURS_ROUND -> {
                // The cell beside it, which is where your Dim should be.
                BlockPos beside = null;
                for (BlockPos c : n.open()) if (!n.kept(c) && Neighbours.nextDoor(n, c, o.cell) && (beside == null || c.distManhattan(o.cell) < beside.distManhattan(o.cell))) beside = c;
                yield beside == null ? o.lure : beside;
            }
            case SOUL_FLOOR, DEEP -> o.lure.below();
            case HANGING, HIGH -> o.lure.above();
            case NONE -> o.lure;
            default -> {
                // The empty cauldron or pot, if one stands ready; otherwise the nearest cell one could go in.
                BlockPos ready = holds(level, n, s -> s.is(w == Want.MUSHROOM || w == Want.FERN ? Blocks.FLOWER_POT : Blocks.CAULDRON));
                if (ready != null) yield ready;
                BlockPos best = null;
                for (BlockPos c : n.open()) if (!n.kept(c) && (best == null || c.distManhattan(o.cell) < best.distManhattan(o.cell))) best = c;
                yield best == null ? o.lure : best;
            }
        };
    }

    /** Whether the item in a player's hand is one that would help an outline. */
    static boolean right(ServerLevel level, Nook n, Want want, ItemStack held) {
        return switch (want) {
            case NONE, HIGH, DEEP, YOURS_LONG, YOURS_ROUND -> false;
            case SOUL_FLOOR -> held.is(Items.SOUL_SAND) || held.is(Items.SOUL_SOIL);
            case HANGING -> held.getItem() instanceof BlockItem b && lure(b.getBlock().defaultBlockState()) == Kind.HOOP;
            case WATER -> held.is(Items.WATER_BUCKET) || cauldron(level, n, held);
            case LAVA -> held.is(Items.LAVA_BUCKET) || cauldron(level, n, held);
            case SNOW -> held.is(Items.POWDER_SNOW_BUCKET) || cauldron(level, n, held);
            case MUSHROOM -> held.is(Items.RED_MUSHROOM) || held.is(Items.BROWN_MUSHROOM) || pot(level, n, held);
            case FERN -> held.is(Items.FERN) || pot(level, n, held);
        };
    }

    private static boolean pot(ServerLevel level, Nook n, ItemStack held) {
        return held.is(Items.FLOWER_POT) && holds(level, n, s -> s.getBlock() instanceof FlowerPotBlock) == null;
    }

    private static boolean cauldron(ServerLevel level, Nook n, ItemStack held) {
        return held.is(Items.CAULDRON) && holds(level, n, s -> s.getBlock() instanceof net.minecraft.world.level.block.AbstractCauldronBlock) == null;
    }

    // ---- Judging a nook's lures ----

    /** Answers every lure in a nook that has just been checked: arrivals, outlines that go with their lures, and a "no" for the rest. */
    static void judge(ServerLevel level, Roost roost, Nook n) {
        Household h = roost.household(n.owner);
        for (Nook.Outline o : List.copyOf(n.outlines)) {
            if (n.lures.get(o.lure) != null && (o.mate == null || n.lures.get(o.mate) != null) && lureFor(level, n, o)) {
                // As long as its lure stands it stays: if something is in its cell now, it goes to the nearest free one.
                if (o.cell != null && n.open.contains(o.cell)) continue;
                BlockPos to = free(n, h, o.lure, o.mate);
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
        if (!n.live) {
            // It filled the last empty cell. Whoever was in it pats the wall on the way out (Nooks.leavesFull); with nobody to do that, the pane itself answers.
            if (!fresh.isEmpty() && n.open.isEmpty() && Nooks.bodies(level, n).isEmpty()) Hands.ring(level, n.shape(), fresh.getFirst(), net.minecraft.world.phys.Vec3.atCenterOf(n.pane(fresh.getFirst())), 0);
            return;
        }
        int wait = 0;
        boolean shuffled = false;
        for (var e : n.lures.entrySet()) {
            Kind k = e.getValue();
            Resident r = h.get(k);
            Nook.Outline waiting = r == null ? outline(roost, h, k) : null;
            boolean isNew = fresh.contains(e.getKey());
            if (r != null) {
                if (!isNew) continue;
                // It puffs up wherever it lives; if that is another window, or none just now, somebody here answers too.
                if (r.body() != null) r.body.act(Dim.PUFF, 0);
                if (r.nook != n || r.body() == null) heard(level, n, e.getKey());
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
    private static boolean lureFor(ServerLevel level, Nook n, Nook.Outline o) {
        Kind k = n.lures.get(o.lure);
        return o.mate == null ? k == o.kind : between(level, k, n.lures.get(o.mate)) == o.kind;
    }

    private static void pairs(ServerLevel level, Roost roost, Nook n, Household h, List<BlockPos> fresh, int wait) {
        List<BlockPos> at = List.copyOf(n.lures.keySet());
        boolean said = false;
        for (int i = 0; i < at.size(); i++) {
            for (int j = i + 1; j < at.size() && Math.abs(n.shape().across(at.get(i), at.get(j))) <= PAIR_REACH; j++) {
                Kind a = n.lures.get(at.get(i)), b = n.lures.get(at.get(j));
                if (a == b || deep(a) || deep(b)) continue;
                Kind both = between(level, a, b);
                String pair = a.ordinal() < b.ordinal() ? a + "+" + b : b + "+" + a;
                if (!(both == null ? "" : both.name()).equals(h.tried.put(pair, both == null ? "" : both.name()))) roost.setDirty();
                boolean isNew = fresh.contains(at.get(i)) || fresh.contains(at.get(j));
                if (both != null) {
                    if (!h.has(both) && outline(roost, h, both) == null && !arrive(level, roost, n, both, at.get(i), at.get(j), wait) && isNew && !said) {
                        said = true;
                        full(level, n);
                    }
                } else if (isNew && !said) {
                    said = true;
                    // Once both are in: the two look at each other, then turn away.
                    BlockPos la = at.get(i), lb = at.get(j);
                    Nooks.later(level, 50, () -> nothing(level, n, la, a, lb, b));
                }
            }
        }
    }

    /** Two lights that draw nobody together: the two they drew look at each other and turn away. One whose other isn't here, resident or outline, looks at the other's light instead; and with neither here, whoever is does. */
    private static void nothing(ServerLevel level, Nook n, BlockPos la, Kind a, BlockPos lb, Kind b) {
        if (!n.live() || n.held) return;
        Dim x = here(level, n, a), y = here(level, n, b);
        if (x == null && y == null) {
            heard(level, n, la);
            return;
        }
        long now = level.getGameTime();
        List<Dim> two = new ArrayList<>();
        if (x != null) two.add(x);
        if (y != null) two.add(y);
        for (Dim d : two) {
            Dim other = d == x ? y : x;
            d.lookAt(other != null ? other.to() : d == x ? lb : la);
        }
        for (Nook.Outline o : n.outlines) if (two.contains(o.body())) {
            if (o.body.act() == Dim.MIME) o.body.act(Dim.IDLE, 0);
            o.reacted = now + 24;
            o.mimed = 0;
        }
        n.quietUntil = Math.max(n.quietUntil, now + 40);
        List<Integer> began = two.stream().map(Dim::actTick).toList();
        Nooks.later(level, 24, () -> {
            for (Dim d : two) {
                // Unless something else has been asked of it since.
                if (d.isRemoved() || d.actTick() != began.get(two.indexOf(d))) continue;
                d.lookAhead();
                d.act(Dim.LOOK_AWAY, 0);
            }
        });
    }

    /** The body in a window of the one a kind's light drew, resident or outline, or null. */
    private static @Nullable Dim here(ServerLevel level, Nook n, Kind k) {
        for (Dim d : Nooks.bodies(level, n)) if (d.kind() == k && !d.is(Dim.GUEST) && !d.hopping() && !d.steppedBack()) return d;
        return null;
    }

    /** The outline of a kind waiting in any of a player's nooks, or null. */
    static Nook.@Nullable Outline outline(Roost roost, Household h, Kind k) {
        for (Nook n : roost.nooksOf(h.owner)) for (Nook.Outline o : n.outlines) if (o.kind == k) return o;
        return null;
    }

    /** The nearest cell to a lure that is dark, empty and nobody's, or null. */
    static @Nullable BlockPos free(Nook n, Household h, BlockPos lure) {
        return free(n, h, lure, null);
    }

    /** As {@link #free(Nook, Household, BlockPos)}, for one that comes to a pair: between its two lures, or beside them. */
    static @Nullable BlockPos free(Nook n, Household h, BlockPos lure, @Nullable BlockPos mate) {
        BlockPos best = null;
        int near = Integer.MAX_VALUE;
        for (BlockPos c : n.open()) {
            if (n.kept(c) || Nooks.livesAt(h, n, c) != null) continue;
            // One that somebody is only visiting comes last.
            int d = c.distManhattan(lure) + (mate == null ? 0 : c.distManhattan(mate)) + (Nooks.isAt(h, n, c) == null ? 0 : 2 * Nook.LONGEST);
            // Your own Dim, the first to come, takes the side with more room to hop: a game needs three cells side by side.
            if (d < near || d == near && h.yours() == null && n.reach(c).size() > n.reach(best).size()) {
                near = d;
                best = c;
            }
        }
        return best;
    }

    /** Somebody new comes to a lure, as itself or as an outline. False if there is no cell for it. */
    private static boolean arrive(ServerLevel level, Roost roost, Nook n, Kind k, BlockPos lure, @Nullable BlockPos mate, int wait) {
        Household h = roost.household(n.owner);
        BlockPos cell = free(n, h, lure, mate);
        if (cell == null) return false;
        int tuft = tuft(k, level.getBlockState(lure));
        roost.setDirty();
        if (wants(level, k).isEmpty() && h.size() > 0) {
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
        if (o.filling != 0 || o.cell == null || !n.live || !n.outlines.contains(o) || level.getGameTime() < o.since + EYES_TICKS + FIRST_OUTLINE_TICKS || next(level, n, o) != Want.NONE) return;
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
            if (end != null) patsEnd(n, end);
        });
    }

    /** Pats the wall at the end of the window: there is no more room. */
    static void patsEnd(Nook n, Dim d) {
        BlockPos last = n.cells().getLast(), wall = last.relative(n.front().getAxis() == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH);
        d.lookAt(wall);
        d.act(Dim.PAT_WALL, n.shape().across(last, wall));
    }

    /** An outline cocks its head, and takes its mime up again after. */
    private static void tilts(ServerLevel level, Nook.Outline o) {
        o.body.act(Dim.HEAD_TILT, 0);
        o.reacted = level.getGameTime();
        o.mimed = 0;
    }

    /** The answer to a lamp that has nothing to do with anyone in this window: the nearest looks at it, or with nobody here its pane rings. */
    static void heard(ServerLevel level, Nook n, BlockPos lure) {
        if (!notices(level, n, lure, false)) Hands.ring(level, n.shape(), lure, net.minecraft.world.phys.Vec3.atCenterOf(n.pane(lure)), 0);
    }

    /** Whoever is nearest to a cell, resident or outline, cocks its head at it (or at the player). False if nobody is here to. */
    static boolean notices(ServerLevel level, Nook n, BlockPos cell, boolean atPlayer) {
        Dim best = null;
        for (Dim d : Nooks.bodies(level, n))
            if (!d.hopping() && !d.steppedBack() && (best == null || d.to().distManhattan(cell) < best.to().distManhattan(cell))) best = d;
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
            if (d == null || o.filling != 0 || d.steppedBack()) continue;
            ItemStack held = near == null || n.distance(near.position()) > HAND_REACH ? ItemStack.EMPTY : near.getMainHandItem();
            String item = held.isEmpty() ? "" : held.getItem().toString();
            boolean changed = !item.equals(o.held);
            o.held = item;
            Want want = next(level, n, o);
            if (want != o.wants) {
                // One want met, and another to act out.
                o.wants = want;
                o.mimed = 0;
            }
            if (right(level, n, want, held)) {
                d.lookAtPlayer();
                if (d.act() != Dim.PAWS_ON_GLASS) d.act(Dim.PAWS_ON_GLASS, 0);
                o.mimed = 0;
                continue;
            }
            if (d.act() == Dim.PAWS_ON_GLASS) d.act(Dim.IDLE, 0);
            if (changed && !held.isEmpty() && want != Want.NONE) {
                d.lookAhead();
                d.act(Dim.LOOK_AWAY, 0);
                o.reacted = now;
                o.mimed = 0;
                continue;
            }
            if (now - o.reacted < 30) continue;
            d.lookAt(spot(level, n, o, want));
            if (o != newest) {
                if (d.act() == Dim.MIME) d.act(Dim.IDLE, 0);
                o.mimed = 0;
            } else if (want != Want.NONE && now - o.mimed >= MIME_TICKS) {
                o.mimed = now;
                d.act(Dim.MIME, want.mime);
            }
        }
    }
}
