package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.block.DarkSource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

/**
 * The household's own work (the Dark Room spec, sections 16.3 and 16.4): an ordinary light put through the glass is
 * drunk, sip by sip, until it goes dark. It is dark only while the window round it is shut. The moment that opens it is the
 * ordinary light again, so a dark one can never be mined, pushed or blown up, nor lend its darkness to a room; shut in
 * again, it is dark again. Its mark lasts as long as it stands there, and ends when it is taken out through the glass.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public final class Drinking {
    private Drinking() {}

    /** Off, ordinary lights are nothing to a window, as before; those already drunk become ordinary again. */
    public static final boolean ON = true;
    /** Sips in one light; and the most that anything but a tap or a knock is worth, each from a Dim of its own. */
    static final int SIPS = 12, MOST = 3;
    /** From the last sip to the light going dark: the time its last stream takes. */
    static final int EMPTIES = 16;
    /** How long after what a player did the sips are, so that the answer to it is seen first. */
    static final int AFTER = 14;
    /** Nothing is drunk with the owner further away than this, in blocks; and how near anyone must be to hear how much is left. */
    static final double HOME = 32, TOLD = 48;
    /** The owner is asked for a light they hold within this many blocks, this often; and when in the asking the floor is patted, the drinking mimed, and it is over. */
    static final double ASKS_WITHIN = 5;
    static final int ASKS_EVERY = 160, ASKS_PATS = 14, ASKS_DRINKS = 64, ASKS_ENDS = 100;
    /** How often lights that are still being drunk are looked over, in ticks. */
    private static final int LOOKED_OVER = 20;

    /** A light in a window's cell that has been drunk from, or drunk dark. */
    static final class Light {
        /** Sips left; at 0 it is dark whenever its window is shut. */
        int left;
        /** Counts up through the world: the first put in is drunk first. */
        final long order;
        /** When its last sip has gone down and it goes dark with a pop, or 0. Not saved: after a restart it goes quietly. */
        long emptyAt;
        /** Who of the household has drunk from it for something its owner did, by number. */
        final java.util.Set<Integer> by = new java.util.TreeSet<>();

        Light(int left, long order) {
            this.left = left;
            this.order = order;
        }
    }

    /** The dark block each ordinary light turns into. */
    private static volatile @Nullable Map<Block, Block> twins;

    private static Map<Block, Block> twins() {
        Map<Block, Block> t = twins;
        if (t != null) return t;
        t = new HashMap<>();
        for (var held : ModBlocks.BLOCKS.getEntries()) {
            Block b = held.get();
            // A redstone lamp gives no light by itself, so there would be nothing to drink.
            if (b instanceof DarkSource d && d.twin() != Blocks.REDSTONE_LAMP && !darktorch.block.Absorption.isAbyssal(b.defaultBlockState()) && Arrivals.family(d.twin()) != null) t.putIfAbsent(d.twin(), b);
        }
        return twins = t;
    }

    /** Whether this is an ordinary light the Dims could drink. */
    public static boolean ordinary(Block b) {
        return ON && twins().containsKey(b);
    }

    /** What an ordinary light is once it has been drunk, or null for anything else. */
    static @Nullable BlockState dark(BlockState s) {
        Block b = twins().get(s.getBlock());
        return b == null ? null : b.withPropertiesOf(s);
    }

    /** The ordinary light a dark one was, or null if it is no dark light that could have been drunk. */
    private static @Nullable BlockState was(BlockState s) {
        return s.getBlock() instanceof DarkSource d && twins().containsKey(d.twin()) ? d.twin().withPropertiesOf(s) : null;
    }

    // ---- The record ----

    private static Map<BlockPos, Light> lights(ServerLevel level) {
        return Roost.of(level.getServer()).lights.computeIfAbsent(level.dimension(), k -> new HashMap<>());
    }

    static @Nullable Light at(ServerLevel level, BlockPos pos) {
        var in = Roost.of(level.getServer()).lights.get(level.dimension());
        return in == null ? null : in.get(pos);
    }

    /** Whether what stands here is an ordinary light that has been drunk dark. */
    static boolean drunk(ServerLevel level, BlockPos pos) {
        Light l = at(level, pos);
        return l != null && l.left == 0 && was(level.getBlockState(pos)) != null;
    }

    /** What stands here is gone, or something else does now. */
    static void forget(ServerLevel level, BlockPos pos) {
        if (lights(level).remove(pos) != null) Roost.of(level.getServer()).setDirty();
    }

    // ---- Dark only while shut in ----

    /** Set while a light is being changed, whose neighbours are told of it. */
    private static boolean settling;
    /** Where a mark has ended this tick because its block went, for whatever that block still drops. */
    private static final Map<BlockPos, Long> GONE = new HashMap<>();

    /** Whether the window round a cell is whole: floor, ceiling, back, both ends and every pane. Null if too little of it is loaded to tell. */
    private static @Nullable Boolean shut(ServerLevel level, BlockPos pos) {
        Nook.Shape s = Nook.find(level, pos);
        if (s != null) {
            // A drunk light that has just been lit is a full block again, perhaps, but no end wall: the cell it stands in has been opened.
            BlockPos first = s.cells().getFirst(), last = s.cells().getLast();
            Direction along = s.front().getAxis() == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH;
            return !(at(level, first.relative(along.getOpposite())) instanceof Light a && a.left == 0) && !(at(level, last.relative(along)) instanceof Light b && b.left == 0);
        }
        for (int x : NEAR) for (int z : NEAR) if (!level.isLoaded(pos.offset(x, 0, z))) return null;
        return false;
    }

    /** Steps no longer than a chunk, as far as a window that holds the cell can reach. */
    private static final int[] NEAR = {-Nook.LONGEST - 1, -Nook.LONGEST / 2, 0, Nook.LONGEST / 2, Nook.LONGEST + 1};

    /** Makes a light what it should be this moment. {@code whole}: cells already found to be shut in, to which this adds. */
    private static void settle(ServerLevel level, BlockPos pos, Light l, java.util.Set<BlockPos> whole) {
        BlockState s = level.getBlockState(pos), was = was(s);
        boolean lit = twins().containsKey(s.getBlock());
        if (!lit && (was == null || l.left > 0) || !ON && lit) {
            forget(level, pos);
            GONE.put(pos, level.getGameTime());
            return;
        }
        if (l.left > 0) return;
        Boolean shut = !ON ? Boolean.FALSE : whole.contains(pos) ? Boolean.TRUE : shut(level, pos);
        if (shut == null) return;
        if (shut && !whole.contains(pos)) whole.addAll(Nook.find(level, pos).cells());
        if (shut == (was != null) || shut && level.getGameTime() < l.emptyAt) return;
        // The mark is written down before the block can be: chunks are saved sooner than records, and a server cut off between them would leave a real dark light behind.
        if (shut && l.emptyAt != 0) {
            Roost.of(level.getServer()).setDirty();
            level.getServer().getDataStorage().scheduleSave();
        }
        settling = true;
        try {
            level.setBlock(pos, shut ? dark(s) : was, 3);
        } finally {
            settling = false;
        }
        if (!shut || l.emptyAt == 0) return;
        // The last sip is only just down.
        l.emptyAt = 0;
        Nook.Shape shape = Nook.find(level, pos);
        if (shape != null) DimNet.show(level, fx(shape, pos, 0, s));
        Hands.sound(level, pos, DimSounds.POP.get(), 1.4f);
    }

    /** Called for every block that changes, at once: if a window has opened by it, or shut, its lights change with it. */
    static void changed(ServerLevel level, BlockPos at) {
        Roost roost = Roost.of(level.getServer());
        var in = roost.lights.get(level.dimension());
        if (settling || in == null || in.isEmpty()) return;
        List<BlockPos> near = new ArrayList<>();
        if (in.containsKey(at)) near.add(at);
        for (Nook n : roost.touching(level.dimension(), at)) for (BlockPos c : n.cells()) if (in.containsKey(c)) near.add(c);
        for (BlockPos p : roost.loose.getOrDefault(level.dimension(), List.of()))
            if (Math.abs(p.getY() - at.getY()) <= 1 && Math.abs(p.getX() - at.getX()) <= Nook.LONGEST + 1 && Math.abs(p.getZ() - at.getZ()) <= Nook.LONGEST + 1) near.add(p);
        settle(level, in, near);
    }

    private static void settle(ServerLevel level, Map<BlockPos, Light> in, java.util.Collection<BlockPos> which) {
        java.util.Set<BlockPos> whole = new java.util.HashSet<>();
        for (BlockPos p : which) {
            Light l = in.get(p);
            if (l != null && level.isLoaded(p)) settle(level, p, l, whole);
        }
    }

    /** Called every tick: whatever changed without a word to its neighbours, by a command or before this was running, is seen to by the end of the same tick. */
    static void tick(ServerLevel level, Roost roost) {
        var in = roost.lights.get(level.dimension());
        if (in == null || in.isEmpty()) return;
        long now = level.getGameTime();
        GONE.values().removeIf(t -> t != now);
        boolean over = now % LOOKED_OVER == 0;
        List<BlockPos> all = new ArrayList<>(), loose = new ArrayList<>();
        for (var e : in.entrySet()) {
            boolean here = roost.withCell(level.dimension(), e.getKey()) != null;
            if (e.getValue().left == 0 || over) all.add(e.getKey());
            if (!here) loose.add(e.getKey());
        }
        roost.loose.put(level.dimension(), loose);
        settle(level, in, all);
        // Nobody has drunk from it and it is in no window: it is any light again.
        if (over) for (BlockPos p : loose) if (in.get(p) instanceof Light l && l.left == SIPS && level.isLoaded(p)) forget(level, p);
    }

    static CompoundTag save(Roost roost) {
        CompoundTag t = new CompoundTag();
        roost.lights.forEach((level, in) -> {
            ListTag list = new ListTag();
            in.forEach((pos, l) -> {
                CompoundTag one = new CompoundTag();
                one.putLong("at", pos.asLong());
                one.putInt("left", l.left);
                one.putLong("order", l.order);
                one.putIntArray("by", l.by.stream().mapToInt(i -> i).toArray());
                list.add(one);
            });
            if (!list.isEmpty()) t.put(level.identifier().toString(), list);
        });
        return t;
    }

    static void load(Roost roost, CompoundTag t) {
        for (String where : t.keySet()) {
            Identifier id = Identifier.tryParse(where);
            if (id == null) continue;
            var in = roost.lights.computeIfAbsent(ResourceKey.create(Registries.DIMENSION, id), k -> new HashMap<>());
            ListTag list = t.getListOrEmpty(where);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag one = list.getCompoundOrEmpty(i);
                long order = one.getLongOr("order", i);
                roost.poured = Math.max(roost.poured, order);
                Light l = new Light(Math.clamp(one.getIntOr("left", SIPS), 0, SIPS), order);
                for (int who : one.getIntArray("by").orElse(new int[0])) l.by.add(who);
                one.getLong("at").ifPresent(at -> in.put(BlockPos.of(at), l));
            }
        }
    }

    // ---- In ----

    /** Whether an ordinary light may be put in a window: a live one, with somebody in it to drink. */
    static boolean takes(ServerLevel level, @Nullable Nook n) {
        return ON && n != null && n.live() && Roost.of(level.getServer()).household(n.owner).each().stream().anyMatch(r -> r.nook == n);
    }

    /** Finds the ordinary lights that stand lit in a window's cells and aren't known yet: they are full. */
    static void found(ServerLevel level, Nook n) {
        if (!ON) return;
        for (BlockPos c : n.cells()) {
            BlockState s = level.getBlockState(c);
            if (!ordinary(s.getBlock()) || s.getLightEmission(level, c) == 0) continue;
            Light l = at(level, c);
            if (l != null) continue;
            Roost roost = Roost.of(level.getServer());
            lights(level).put(c, new Light(SIPS, ++roost.poured));
            roost.setDirty();
            shows(level, n, c, SIPS, s);
        }
    }

    // ---- Sips ----

    /** The cells of the lights in a window with anything left in them, in the order they were put in. */
    private static List<BlockPos> full(ServerLevel level, Nook n) {
        List<BlockPos> out = new ArrayList<>();
        var in = Roost.of(level.getServer()).lights.get(level.dimension());
        if (in == null || in.isEmpty()) return out;
        for (BlockPos c : n.cells()) {
            Light l = in.get(c);
            if (l != null && l.left > 0 && level.isLoaded(c) && ordinary(level.getBlockState(c).getBlock())) out.add(c);
        }
        out.sort(java.util.Comparator.comparingLong(c -> in.get(c).order));
        return out;
    }

    private static boolean home(ServerLevel level, Nook n) {
        Player owner = level.getPlayerByUUID(n.owner);
        return owner != null && n.distance(owner.position()) <= HOME;
    }

    /** Whoever lives in a window and is awake there. */
    private static List<Resident> drinkers(ServerLevel level, Nook n) {
        List<Resident> out = new ArrayList<>();
        for (Resident r : Roost.of(level.getServer()).household(n.owner).all())
            if (r.nook == n && r.body() != null && !r.body.is(Dim.OUTLINE) && !r.body.is(Dim.ASLEEP)) out.add(r);
        return out;
    }

    /** A Dim here has answered something a player ({@code by}, if it is known who) did at a cell: the nearest to it takes a sip, or up to so many of them one each. */
    static void answered(ServerLevel level, Nook n, BlockPos cell, int sips, java.util.@Nullable UUID by) {
        if (!ON || !n.live() || full(level, n).isEmpty() || !home(level, n)) return;
        Nooks.later(level, AFTER, () -> {
            if (!n.live() || !Roost.of(level.getServer()).nooks.contains(n)) return;
            List<Resident> in = drinkers(level, n);
            in.sort(java.util.Comparator.comparingInt(r -> r.at.distManhattan(cell)));
            boolean heard = false;
            for (Resident r : in.subList(0, Math.min(sips, in.size()))) heard |= sip(level, n, r, !heard, by);
        });
    }

    /** One Dim drinks from the light that was put in first of those with anything in them. False if there is none. */
    private static boolean sip(ServerLevel level, Nook n, Resident r, boolean aloud, java.util.@Nullable UUID by) {
        List<BlockPos> full = full(level, n);
        if (full.isEmpty()) return false;
        BlockPos from = full.getFirst();
        Light l = at(level, from);
        BlockState s = level.getBlockState(from);
        long now = level.getGameTime();
        l.left -= Math.min(l.left, Knacks.sip(r));
        if (n.owner.equals(by)) l.by.add(r.id);
        if (l.left == 0) {
            l.emptyAt = now + EMPTIES;
            emptied(level, n, l, s);
        }
        Roost.of(level.getServer()).setDirty();
        DimNet.show(level, new DimNet.Fx(DimNet.Fx.TORCH_STREAM, from, n.front().get2DDataValue(), 0.5f, 0.5f, colour(s), r.body.getId()));
        if (l.left > 0) shows(level, n, from, l.left, s);
        if (aloud) Hands.sound(level, from, DimSounds.SIP.get(), 1.6f);
        // In a game, a show or the heap they have something else to do with themselves, and only the light is seen to go.
        int lands = r.body.hopping() ? r.body.hopTick() + r.body.hopLength() - r.body.now() : 0;
        // Whoever is on the way to the glass presses its face to it first.
        if (lands > 0) Nooks.later(level, lands + AFTER, () -> swallows(level, n, r, from));
        else swallows(level, n, r, from);
        return true;
    }

    /** A light has been drunk dark: it counts for everyone who drank from it for something their owner did. */
    private static void emptied(ServerLevel level, Nook n, Light l, BlockState s) {
        Household h = Roost.of(level.getServer()).household(n.owner);
        List<Resident> had = new ArrayList<>();
        for (Resident r : h.each()) if (l.by.contains(r.id)) had.add(r);
        Resident yours = h.yours();
        if (yours != null && had.contains(yours) && !yours.elder) {
            Kind family = Arrivals.family(s.getBlock());
            yours.drankLast = Growing.flameOf(family == null ? Kind.STUB : family);
            yours.drank[yours.drankLast]++;
            Firsts.first(h, yours, Firsts.DRINK);
        }
        if (!had.isEmpty()) Knacks.finished(level, n, had.contains(yours) ? yours : null, n.owner, Dim.THIRST, had);
    }

    /** It turns to the light, and its belly swells and glows for a moment. */
    private static void swallows(ServerLevel level, Nook n, Resident r, BlockPos from) {
        if (n.held || n.show != null || n.heap != null || r.nook != n || r.body() == null || r.body.hopping()) return;
        long now = level.getGameTime();
        r.body.lookAt(from);
        r.body.act(Dim.DRINK, 0);
        r.body.bright(Nooks.FED);
        n.quietUntil = Math.max(n.quietUntil, now + 24);
        Nooks.later(level, 24, () -> {
            if (r.body() != null && !n.held && n.show == null) r.body.bright(Nooks.brightness(level, r));
        });
    }

    static int colour(BlockState s) {
        Kind k = Arrivals.family(s.getBlock());
        return k == null ? Kind.STUB.tuft : Arrivals.tuft(k, dark(s));
    }

    private static DimNet.Fx fx(Nook.Shape n, BlockPos cell, int left, BlockState s) {
        return new DimNet.Fx(DimNet.Fx.LEVEL, n.pane(cell), n.front().get2DDataValue(), 0.5f, 0.5f, colour(s), left);
    }

    private static void shows(ServerLevel level, Nook n, BlockPos cell, int left, BlockState s) {
        DimNet.show(level, fx(n.shape(), cell, left, s));
    }

    /** Called every ten ticks for a window: somebody new to it hears how much is left in its lights. */
    static void think(ServerLevel level, Nook n) {
        if (!ON) return;
        List<BlockPos> full = full(level, n);
        if (full.isEmpty()) {
            n.told.clear();
            return;
        }
        n.told.removeIf(id -> level.getPlayerByUUID(id) == null);
        for (ServerPlayer p : level.players()) {
            // As DimNet.show: whoever is this near hears every change too.
            boolean near = p.blockPosition().closerThan(n.pane(n.cells().getFirst()), TOLD) && p.blockPosition().closerThan(n.pane(n.cells().getLast()), TOLD);
            if (!near) n.told.remove(p.getUUID());
            else if (n.told.add(p.getUUID()) && p.connection.hasChannel(DimNet.Fx.TYPE))
                for (BlockPos c : full) PacketDistributor.sendToPlayer(p, fx(n.shape(), c, at(level, c).left, level.getBlockState(c)));
        }
    }

    /** The owner stands near with a light in the hand that could be drunk, and there is a cell for it: the nearest Dim looks at them, pats the floor there and drinks from nothing. True while it does. */
    static boolean asks(ServerLevel level, Nook n) {
        if (!ON || !(level.getPlayerByUUID(n.owner) instanceof ServerPlayer p) || n.distance(p.position()) > ASKS_WITHIN
                || !(p.getMainHandItem().getItem() instanceof net.minecraft.world.item.BlockItem held) || !ordinary(held.getBlock())) {
            n.asksAt = 0;
            return false;
        }
        Household h = Roost.of(level.getServer()).household(n.owner);
        long now = level.getGameTime();
        Resident who = null;
        BlockPos to = null;
        for (BlockPos c : n.open()) {
            if (n.kept(c) || Nooks.isAt(h, n, c) != null) continue;
            for (Resident r : drinkers(level, n))
                if (!r.body.hopping() && !r.body.steppedBack() && (who == null || r.at.distManhattan(c) < who.at.distManhattan(to))) {
                    who = r;
                    to = c;
                }
        }
        if (who == null) return false;
        // Whoever has a light in the hand isn't waiting for a game.
        n.touched = now;
        if (now < n.asksAt) return false;
        n.asksAt = now + ASKS_EVERY;
        n.quietUntil = Math.max(n.quietUntil, now + ASKS_ENDS);
        Resident r = who;
        BlockPos cell = to;
        Dim d = r.body;
        Bond.asked(level, h, n, r, Bond.DRINK, ASKS_EVERY);
        d.lookAtPlayer();
        d.act(Dim.IDLE, 0);
        int[] began = {d.actTick()};
        // Each part only if nothing else has been asked of it since.
        java.util.function.BooleanSupplier still = () -> !d.isRemoved() && !n.held && d.actTick() == began[0] && !d.hopping();
        Nooks.later(level, ASKS_PATS, () -> {
            if (!still.getAsBoolean()) return;
            d.lookAt(cell);
            d.act(Dim.PAT_FLOOR, n.shape().across(r.at, cell) < 0 ? -1 : 1);
            began[0] = d.actTick();
        });
        Nooks.later(level, ASKS_DRINKS, () -> {
            if (!still.getAsBoolean() || d.act() != Dim.PAT_FLOOR) return;
            d.lookAtPlayer();
            d.act(Dim.DRINK, 1);
            began[0] = d.actTick();
        });
        Nooks.later(level, ASKS_ENDS, () -> {
            if (still.getAsBoolean() && d.act() == Dim.DRINK) d.act(Dim.IDLE, 0);
        });
        return true;
    }

    // ---- Out ----

    /** The ordinary light that went in, as it is given back. */
    static ItemStack back(BlockState drunk) {
        BlockState was = was(drunk);
        ItemStack out = new ItemStack(was.getBlock());
        if (was.getBlock() instanceof CandleBlock) out.setCount(was.getValue(CandleBlock.CANDLES));
        return out;
    }

    /** Whatever breaks one while it is dark, it drops as the ordinary light. */
    @SubscribeEvent(priority = EventPriority.LOW)
    static void onDrops(BlockDropsEvent event) {
        BlockPos pos = event.getPos();
        Light l = at(event.getLevel(), pos);
        boolean dark = l != null && l.left == 0 || GONE.getOrDefault(pos, -1L) == event.getLevel().getGameTime();
        if (!dark || was(event.getState()) == null || event.getDrops().isEmpty()) return;
        Vec3 at = event.getDrops().getFirst().position();
        event.getDrops().clear();
        ItemEntity one = new ItemEntity(event.getLevel(), at.x, at.y, at.z, back(event.getState()));
        one.setDefaultPickUpDelay();
        event.getDrops().add(one);
    }

    /** Whether a drunk light stands dark here: nothing moves it or blows it up, even if its window isn't registered. */
    static boolean kept(ServerLevel level, BlockPos pos) {
        return drunk(level, pos);
    }
}
