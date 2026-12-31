package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import darktorch.darkness.DarknessField;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * Keeps every nook (the Dark Room spec, sections 4 and 12): finds one when glass or a dark light is placed, looks again
 * when a block beside it changes, seats its owner's residents, and makes their bodies while a player is near. The world is never scanned.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public final class Nooks {
    private Nooks() {}

    /** Bodies exist while a player is this near, in blocks. */
    static final double SEEN_FROM = 32;
    /** Ticks from a block change to looking at the nook again: the darkness has settled by then. */
    static final int LOOK_AFTER = 10;
    /** Every nook near a player is looked at again this often. */
    static final int LOOK_EVERY = 100;
    /** How often a nook near a player thinks. */
    static final int THINK_EVERY = 10;
    /** Looks at a finished shape whose darkness hasn't come yet, before it is left alone. */
    static final int TRIES = 5;
    /** The most Dims one player has awake at once; the rest sleep in the record. */
    static final int AWAKE = 48;
    /** Steering (section 7): an approach starts within the first distance after being the second or more away. */
    static final double NEAR = 5, AWAY = 12;
    /** How long a Dim called to a pane stays before it goes home. */
    static final int CALLED_TICKS = 160;
    /** Belly brightness while holding still for another's hop, and just after eating. */
    static final float HOLDING = 0.4f, FED = 1.3f;
    /** With nobody placing it (a command, a piston), a new nook goes to the nearest player this near. */
    private static final double CLAIMED_FROM = 16;

    record Look(long due, @Nullable UUID by, int tries) {}

    record Later(long at, Runnable what) {}

    /** Runs something after some ticks. Not saved: only for what a body shows. */
    static void later(ServerLevel level, int ticks, Runnable what) {
        MinecraftServer server = level.getServer();
        Roost.of(server).later.add(new Later(server.getTickCount() + ticks, what));
    }

    static boolean allowed(ResourceKey<Level> level) {
        return level == Level.OVERWORLD || level == Level.NETHER || level == Level.END;
    }

    // ---- What changes a nook ----

    /** Looks at a place and what touches it in half a second. {@code by}: who changed it, if a player did. */
    public static void changed(ServerLevel level, BlockPos pos, @Nullable UUID by) {
        look(level, pos, by, LOOK_AFTER, 0);
    }

    private static void look(ServerLevel level, BlockPos pos, @Nullable UUID by, int after, int tries) {
        if (!allowed(level.dimension())) return;
        var looks = Roost.of(level.getServer()).looks.computeIfAbsent(level.dimension(), k -> new LinkedHashMap<>());
        looks.merge(pos.immutable(), new Look(level.getServer().getTickCount() + after, by, tries),
                (old, now) -> new Look(now.due, now.by != null ? now.by : old.by, now.tries));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Player p)) return;
        // The last wall of a nook can come after its glass and its lamp, so any block set down beside a pane is worth a look.
        BlockPos at = event.getPos();
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 1, 1)))
            if (level.isLoaded(q) && level.getBlockState(q).getBlock() instanceof DuskGlassBlock) changed(level, q, null);
        finishes(level, at, p.getUUID());
        if (Show.light(event.getPlacedBlock())) Show.set(level, at, p.getUUID());
    }

    /** Remembers who set down the last piece of a window, be it a pane, a dark light or a wall: once it is found to be live it is theirs (section 16.1). Until its last piece is in, nobody is remembered. */
    static void finishes(ServerLevel level, BlockPos at, UUID by) {
        if (!allowed(level.dimension())) return;
        Roost roost = Roost.of(level.getServer());
        List<BlockPos> near = new ArrayList<>(List.of(at));
        for (Direction d : Direction.values()) near.add(at.relative(d));
        for (BlockPos c : near) {
            if (roost.withCell(level.dimension(), c) != null) continue;
            Nook.Shape s = Nook.run(level, c);
            if (s != null && whole(level, s)) roost.finished.computeIfAbsent(level.dimension(), k -> new java.util.HashMap<>()).put(s.cells().getFirst(), by);
        }
    }

    /** Whether a run has a lure and an empty cell, and so only wants its darkness to be a window. */
    private static boolean whole(ServerLevel level, Nook.Shape s) {
        boolean lure = false, empty = false;
        for (BlockPos c : s.cells()) {
            // A light drunk in an earlier window here goes dark as soon as it is shut in.
            lure |= Arrivals.lure(level.getBlockState(c)) != null || Drinking.at(level, c) instanceof Drinking.Light l && l.left == 0;
            empty |= level.getBlockState(c).isAir();
        }
        return lure && empty;
    }

    @SubscribeEvent
    static void onChange(BlockEvent.NeighborNotifyEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !allowed(level.dimension())) return;
        BlockPos at = event.getPos();
        Drinking.changed(level, at);
        BlockState s = event.getState();
        if (Show.light(s)) Show.lit(level, Roost.of(level.getServer()), at);
        else if (s.getBlock() instanceof DuskGlassBlock) changed(level, at, null);
        else if (Nook.drinks(s)) {
            for (Direction d : Direction.Plane.HORIZONTAL)
                if (level.isLoaded(at.relative(d)) && level.getBlockState(at.relative(d)).getBlock() instanceof DuskGlassBlock) changed(level, at, null);
        }
        if (!Roost.of(level.getServer()).touching(level.dimension(), at).isEmpty()) changed(level, at, null);
    }

    @SubscribeEvent
    static void onTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        Roost roost = Roost.of(server);
        long now = server.getTickCount();
        if (!roost.later.isEmpty()) {
            List<Later> due = new ArrayList<>();
            roost.later.removeIf(l -> l.at <= now && due.add(l));
            due.forEach(l -> l.what.run());
        }
        for (var in : roost.looks.entrySet()) {
            if (in.getValue().isEmpty()) continue;
            Map<BlockPos, Look> due = new LinkedHashMap<>();
            in.getValue().entrySet().removeIf(e -> e.getValue().due <= now && due.put(e.getKey(), e.getValue()) == null);
            ServerLevel level = server.getLevel(in.getKey());
            if (level != null) due.forEach((pos, l) -> lookAt(level, roost, pos, l));
        }
        for (ServerLevel level : server.getAllLevels()) Drinking.tick(level, roost);
        for (Nook n : List.copyOf(roost.nooks)) {
            if (n.round != null) n.round.tick(server.getLevel(n.level));
            if (n.seek != null) n.seek.tick(server.getLevel(n.level));
            if (n.show != null) n.show.tick(server.getLevel(n.level));
            if (n.run != null) n.run.tick(server.getLevel(n.level));
            if (n.live && !n.held && n.show == null && n.heap == null) Deep.echo(server.getLevel(n.level), n, roost.household(n.owner));
            if ((now + n.number) % THINK_EVERY != 0) continue;
            ServerLevel level = server.getLevel(n.level);
            if (level != null) think(level, roost, n);
        }
    }

    /** Checks every nook a place touches, and registers any that has come to life there. */
    private static void lookAt(ServerLevel level, Roost roost, BlockPos pos, Look l) {
        Set<Nook> done = new HashSet<>();
        for (Nook n : List.copyOf(roost.touching(level.dimension(), pos))) if (roost.nooks.contains(n) && done.add(n)) check(level, roost, n);
        List<BlockPos> near = new ArrayList<>(List.of(pos));
        for (Direction d : Direction.values()) near.add(pos.relative(d));
        for (BlockPos c : near) {
            if (roost.withCell(level.dimension(), c) != null) continue;
            Nook.Shape s = Nook.run(level, c);
            if (s != null) register(level, roost, s, pos, l);
        }
    }

    private static void register(ServerLevel level, Roost roost, Nook.Shape s, BlockPos pos, Look l) {
        // A run that has grown is the same nook.
        for (BlockPos c : s.cells()) {
            Nook old = roost.withCell(level.dimension(), c);
            if (old == null) continue;
            check(level, roost, old);
            return;
        }
        if (!Nook.live(level, s)) {
            if (l.tries < TRIES && whole(level, s)) look(level, pos, l.by, LOOK_AFTER, l.tries + 1);
            return;
        }
        // Whoever finished it; or whoever it is known to belong to; or, with nobody to thank, the nearest player.
        UUID owner = null;
        var finished = roost.finished.get(level.dimension());
        if (finished != null) for (BlockPos c : s.cells()) {
            UUID by = finished.remove(c);
            if (owner == null) owner = by;
        }
        if (owner == null) owner = l.by;
        if (owner == null) {
            Vec3 at = Vec3.atCenterOf(pos);
            Player p = level.getNearestPlayer(at.x, at.y, at.z, CLAIMED_FROM, false);
            if (p == null) return;
            owner = p.getUUID();
        }
        Nook n = roost.add(level.dimension(), s, owner);
        check(level, roost, n);
    }

    /** Looks at a nook again: its shape, its lures, its dark cells, who comes and where everyone sits. */
    static void check(ServerLevel level, Roost roost, Nook n) {
        for (BlockPos c : n.cells()) if (!level.isLoaded(c) || !level.isLoaded(n.pane(c))) return;
        n.checked = level.getGameTime();
        List<BlockPos> was = n.cells();
        Nook.Shape s = null;
        for (BlockPos c : was) if ((s = Nook.find(level, c)) != null) break;
        Household h = roost.household(n.owner);
        if (s == null) {
            n.live = false;
            n.course = null;
            n.lectern = null;
            n.lures = Map.of();
            n.open = List.of();
            boolean glass = false;
            for (BlockPos c : was) glass |= level.getBlockState(n.pane(c)).getBlock() instanceof DuskGlassBlock;
            for (Nook.Outline o : List.copyOf(n.outlines)) {
                if (!glass) n.outlines.remove(o);
                wavesOff(level, o.body());
                o.body = null;
            }
            if (!glass) roost.drop(n);
            seat(level, roost, h);
            return;
        }
        // Two runs joined into one: the older nook takes the younger one in, and its owner keeps the whole run.
        for (BlockPos c : s.cells()) {
            Nook other = roost.withCell(level.dimension(), c);
            if (other == null || other == n) continue;
            Nook older = other.number < n.number ? other : n, younger = older == n ? other : n;
            for (Nook.Outline o : younger.outlines) {
                if (Arrivals.outline(roost, roost.household(older.owner), o.kind) == null && !roost.household(older.owner).has(o.kind)) older.outlines.add(o);
                else wavesOff(level, o.body());
            }
            younger.outlines.clear();
            older.judged.putAll(younger.judged);
            roost.drop(younger);
            older.shape(s);
            roost.reindex();
            if (!younger.owner.equals(older.owner)) seat(level, roost, roost.household(younger.owner));
            check(level, roost, older);
            return;
        }
        Map<BlockPos, Kind> lures = new LinkedHashMap<>();
        List<BlockPos> open = new ArrayList<>();
        boolean empty = false;
        for (BlockPos c : s.cells()) {
            BlockState in = level.getBlockState(c);
            Kind k = Arrivals.lure(in);
            if (k != null) lures.put(c, k);
            if (!in.isAir()) continue;
            empty = true;
            if (Nook.dark(level, c)) open.add(c);
        }
        // A chunk that has just loaded has its lamps before it has their darkness: nobody moves out over that.
        if (!lures.isEmpty() && empty && open.isEmpty() && n.unready++ < TRIES) {
            look(level, s.cells().getFirst(), null, LOOK_AFTER, 0);
            return;
        }
        n.unready = 0;
        if (!s.equals(n.shape())) {
            n.shape(s);
            roost.reindex();
        }
        n.lures = lures;
        n.open = open;
        n.live = !lures.isEmpty() && !open.isEmpty();
        n.course = Course.read(level, s.cells());
        n.lectern = null;
        for (BlockPos c : s.cells()) if (n.lectern == null && level.getBlockState(c).is(net.minecraft.world.level.block.Blocks.LECTERN)) n.lectern = c;
        Drinking.found(level, n);
        Arrivals.judge(level, roost, n);
        seat(level, roost, h);
        // A wall put up in the middle leaves two nooks, both the same player's.
        for (BlockPos c : was) if (!s.cells().contains(c) && roost.withCell(level.dimension(), c) == null) look(level, c, n.owner, 1, 0);
    }

    // ---- Seating ----

    /** Who lives in a cell, or null. */
    static @Nullable Resident livesAt(Household h, Nook n, BlockPos cell) {
        for (Resident r : h.each()) if (r.nook == n && cell.equals(r.home)) return r;
        return null;
    }

    /** Who is in a cell just now, or null. */
    public static @Nullable Resident isAt(Household h, Nook n, BlockPos cell) {
        for (Resident r : h.each()) if (r.nook == n && cell.equals(r.at)) return r;
        return null;
    }

    private record Seat(Nook nook, BlockPos cell) {}

    /** Gives every resident of a household a cell: beside its own lure if that stands, else where it was, else anywhere dark and empty. */
    static void seat(ServerLevel at, Roost roost, Household h) {
        List<Nook> mine = roost.nooksOf(h.owner);
        Set<Seat> taken = new HashSet<>();
        for (Nook n : mine) {
            for (Nook.Outline o : n.outlines) taken.add(new Seat(n, o.cell));
            for (Resident g : n.guests) taken.add(new Seat(n, g.at));
        }
        Map<Resident, Seat> seats = new LinkedHashMap<>();
        List<Resident> all = h.all();
        all.removeIf(r -> r.out != Resident.Out.HOME || r.kindling);
        // Yours is awake however many came before it. The rest beyond the limit sleep in the record, elders too, and wake when there is room.
        if (h.yours() != null && all.remove(h.yours())) all.addFirst(h.yours());
        if (all.size() > AWAKE) all = new ArrayList<>(all.subList(0, AWAKE));
        // A window that hasn't been looked at since the world was loaded is too far away to judge: whoever lives there still does.
        for (Resident r : all) if (r.nook != null && mine.contains(r.nook) && r.nook.checked < 0 && r.home != null && taken.add(new Seat(r.nook, r.home))) seats.put(r, new Seat(r.nook, r.home));
        // Your own Dim always has a cell before anyone else, whatever lamps stand.
        boolean many = all.stream().filter(Resident::ofLine).count() > 1;
        for (Resident yours : all) {
            if (!yours.ofLine() || seats.containsKey(yours)) continue;
            // It stays in the window it was last carried to, whatever dark torches stand elsewhere; and so do its elders, after it. Where there
            // are several, nobody changes places over which of them is yours.
            Seat s = !many && yours.nook != null && mine.contains(yours.nook) ? lureSeat(List.of(yours.nook), yours, taken) : null;
            if (s == null && yours.nook != null && mine.contains(yours.nook) && yours.nook.open.contains(yours.home) && !taken.contains(new Seat(yours.nook, yours.home))) s = new Seat(yours.nook, yours.home);
            if (s == null && yours.nook != null && mine.contains(yours.nook)) s = nearSeat(yours, taken);
            if (s == null) s = lureSeat(mine, yours, taken);
            if (s == null) s = anySeat(mine, taken);
            if (s != null) {
                taken.add(s);
                seats.put(yours, s);
            }
        }
        for (Resident r : all) {
            if (seats.containsKey(r)) continue;
            Seat best = lureSeat(mine, r, taken);
            if (best != null) {
                taken.add(best);
                seats.put(r, best);
            }
        }
        for (Resident r : all) {
            if (seats.containsKey(r) || r.nook == null || !mine.contains(r.nook) || !r.nook.open.contains(r.home)) continue;
            Seat s = new Seat(r.nook, r.home);
            if (taken.add(s)) seats.put(r, s);
        }
        for (Resident r : all) {
            if (seats.containsKey(r)) continue;
            // Somewhere else in its own window before any other.
            Seat s = r.nook == null || !mine.contains(r.nook) ? null : nearSeat(r, taken);
            if (s == null) s = anySeat(mine, taken);
            if (s == null) break;
            taken.add(s);
            seats.put(r, s);
        }
        for (Resident r : h.each()) {
            Seat s = seats.get(r);
            if (s != null) sit(at, r, s);
            else if (r.nook != null && r.out == Resident.Out.HOME) goesIn(at, r);
        }
    }

    /** The nearest free cell to a resident's own lure, in the oldest nook where that stands, or null. */
    private static @Nullable Seat lureSeat(List<Nook> mine, Resident r, Set<Seat> taken) {
        for (Nook n : mine) {
            if (!n.live) continue;
            Seat best = null;
            int near = Integer.MAX_VALUE;
            for (var lure : n.lures.entrySet()) {
                if (lure.getValue() != r.kind) continue;
                for (BlockPos c : n.open) {
                    // Twice the distance, less one where it lives already, so nobody moves for nothing.
                    int d = c.distManhattan(lure.getKey()) * 2 - (r.nook == n && c.equals(r.home) ? 1 : 0);
                    Seat s = new Seat(n, c);
                    if ((d < near || d == near && r.kind == Kind.STUB && n.reach(c).size() > n.reach(best.cell).size()) && !taken.contains(s)) {
                        near = d;
                        best = s;
                    }
                }
            }
            if (best != null) return best;
        }
        return null;
    }

    /** The free cell of a resident's own nook that is nearest to where it lived, or null. */
    private static @Nullable Seat nearSeat(Resident r, Set<Seat> taken) {
        if (!r.nook.live || r.home == null) return null;
        Seat best = null;
        for (BlockPos c : r.nook.open) {
            Seat s = new Seat(r.nook, c);
            if (!taken.contains(s) && (best == null || c.distManhattan(r.home) < best.cell.distManhattan(r.home))) best = s;
        }
        return best;
    }

    /** The first free cell of a live nook, or null. */
    private static @Nullable Seat anySeat(List<Nook> mine, Set<Seat> taken) {
        for (Nook n : mine) if (n.live) for (BlockPos c : n.open) if (!taken.contains(new Seat(n, c))) return new Seat(n, c);
        return null;
    }

    private static void sit(ServerLevel at, Resident r, Seat s) {
        Nook n = s.nook;
        if (r.nook == n && s.cell.equals(r.home) && (n.open.contains(r.at) || r.at.equals(r.home))) return;
        if (r.nook == n && r.body() != null && n.reach(r.at).contains(s.cell)) {
            r.home = s.cell;
            r.awayUntil = 0;
            // Its cell has something in it now: it makes room at once. Otherwise it hops home in its turn.
            if (!n.open.contains(r.at)) hop(n, r, s.cell);
            return;
        }
        moveIn(r, n, s.cell);
        ServerLevel level = at.getServer().getLevel(n.level);
        if (level != null) appears(level, r);
    }

    /** Somewhere it can't hop to: it is gone from here, and its eyes open there. */
    private static void appears(ServerLevel level, Resident r) {
        if (r.body() != null) r.body.discard();
        r.body = null;
        r.at = r.home;
        if (watched(level, r.nook)) opensEyes(level, show(level, r), Arrivals.EYES_TICKS);
    }

    /** Called to a cell it can't hop to, with a lamp in the way: its eyes open there, and it goes home again as after any call. */
    static void slips(ServerLevel level, Resident r, BlockPos cell) {
        if (r.body() != null) r.body.discard();
        r.body = null;
        r.at = cell;
        opensEyes(level, show(level, r), Arrivals.EYES_TICKS);
    }

    static void moveIn(Resident r, Nook n, BlockPos cell) {
        r.nook = n;
        r.home = r.at = cell;
        r.awayUntil = 0;
    }

    /** Back to the record: no cell for it anywhere just now. */
    private static void goesIn(ServerLevel level, Resident r) {
        if (full(r.nook)) leavesFull(level, r.nook, r.body());
        else leaves(level, r.body(), Roost.of(level.getServer()).household(r.nook.owner).waves() ? Dim.WAVE : Dim.HEAD_TILT);
        r.body = null;
        r.nook = null;
        r.home = r.at = null;
    }

    // ---- Bodies ----

    /** Whether any player is near enough to see a nook. */
    static boolean watched(ServerLevel level, Nook n) {
        return !n.cells().isEmpty() && level.isLoaded(n.cells().getFirst()) && nearest(level, n) != null;
    }

    private static @Nullable Player nearest(ServerLevel level, Nook n) {
        Player best = null;
        double d = SEEN_FROM;
        for (Player p : level.players()) {
            double to = n.distance(p.position());
            if (to <= d) {
                d = to;
                best = p;
            }
        }
        return best;
    }

    private static Dim body(ServerLevel level, Nook n, BlockPos cell) {
        Dim d = new Dim(DimGarden.DIM.get(), level);
        d.front(n.front());
        d.seat(cell);
        return d;
    }

    /** A resident's body, made if it has none. */
    static Dim show(ServerLevel level, Resident r) {
        Dim d = r.body();
        if (d != null) return d;
        d = body(level, r.nook, r.at);
        r.dress(d);
        d.owner(r.guestOf != null ? r.guestOf.owner : r.nook.owner);
        d.set(Dim.GUEST, r.guestOf != null);
        r.body = d;
        d.bright(brightness(level, r));
        level.addFreshEntity(d);
        if (r.ofLine()) Growing.refresh(r.guestOf != null ? r.guestOf : Roost.of(level.getServer()).household(r.nook.owner));
        return d;
    }

    /** An outline's body, made if it has none. */
    static Dim show(ServerLevel level, Nook n, Nook.Outline o) {
        Dim d = o.body();
        if (d != null) return d;
        d = body(level, n, o.cell);
        d.kind(o.kind);
        d.tuft(o.tuft);
        d.belly(o.tuft);
        d.owner(n.owner);
        d.flags(Dim.OUTLINE | (o.kind == Kind.STUB ? Dim.YOURS : 0));
        o.body = d;
        level.addFreshEntity(d);
        return d;
    }

    /** Only its eyes for some ticks, then the rest of it. */
    static void opensEyes(ServerLevel level, Dim d, int ticks) {
        d.eyesOnly(true);
        later(level, ticks, () -> {
            d.eyesOnly(false);
            d.lookAtPlayer();
        });
    }

    /** An outline's body, which waves and is gone. */
    static void wavesOff(ServerLevel level, @Nullable Dim d) {
        leaves(level, d, Dim.WAVE);
    }

    private static void leaves(ServerLevel level, @Nullable Dim d, int act) {
        if (d == null) return;
        d.lookAtPlayer();
        d.act(act, 0);
        later(level, 24, d::discard);
    }

    /** Whether a window's last empty cell has just been filled, with a light standing in it. */
    private static boolean full(Nook n) {
        return !n.live && n.open.isEmpty() && !n.lures.isEmpty();
    }

    /** Out of a window with no empty cell left: it shuffles, pats the wall as anyone does when there is no room, and only then is gone. */
    private static void leavesFull(ServerLevel level, Nook n, @Nullable Dim d) {
        if (d == null) return;
        d.act(Dim.SHUFFLE, 0);
        later(level, 16, () -> {
            if (!d.isRemoved()) Arrivals.patsEnd(n, d);
        });
        later(level, 60, d::discard);
    }

    static float brightness(ServerLevel level, Resident r) {
        return level.getGameTime() - r.fedAt < Resident.FED_TICKS ? FED : 1;
    }

    /** An outline whose cell was taken goes to another, or waits unseen if there is none. */
    static void moves(ServerLevel level, Nook n, Nook.Outline o, @Nullable BlockPos to) {
        BlockPos was = o.cell;
        o.cell = to;
        o.mimed = 0;
        Dim d = o.body();
        if (d == null) return;
        if (to != null && level.getGameTime() >= n.busyUntil && n.reach(was).contains(to)) {
            int ticks = hopTicks(n, was, to);
            d.hop(to, ticks);
            n.busyUntil = level.getGameTime() + ticks + 2;
            return;
        }
        if (to == null && full(n)) leavesFull(level, n, d);
        else d.discard();
        o.body = null;
        if (to != null && watched(level, n)) opensEyes(level, show(level, n, o), Arrivals.EYES_TICKS);
    }

    private static int hopTicks(Nook n, BlockPos from, BlockPos to) {
        return Math.min(20, 6 + 3 * Math.abs(n.shape().across(from, to)));
    }

    /** Sends a resident hopping to a cell of its nook, while the others there hold still and watch. */
    public static void hop(Nook n, Resident r, BlockPos to) {
        Dim d = r.body();
        if (d == null || to.equals(r.at) || !(d.level() instanceof ServerLevel level)) return;
        int ticks = hopTicks(n, r.at, to);
        r.at = to;
        d.hop(to, ticks);
        n.busyUntil = level.getGameTime() + ticks + 2;
        for (Dim other : bodies(level, n)) {
            if (other == d || other.is(Dim.ASLEEP)) continue;
            if (!other.is(Dim.OUTLINE)) other.bright(HOLDING);
            other.lookAt(to);
        }
        later(level, ticks + 2, () -> settle(level, n));
    }

    /** Once nobody is hopping, every belly burns as usual again. */
    private static void settle(ServerLevel level, Nook n) {
        if (level.getGameTime() < n.busyUntil - 1) return;
        for (Resident r : Roost.of(level.getServer()).household(n.owner).each())
            if (r.nook == n && r.body() != null) r.body.bright(brightness(level, r));
        for (Resident r : n.guests) if (r.body() != null) r.body.bright(brightness(level, r));
    }

    /** Every body in a nook, outlines and guests too. */
    public static List<Dim> bodies(ServerLevel level, Nook n) {
        List<Dim> out = new ArrayList<>();
        for (Resident r : Roost.of(level.getServer()).household(n.owner).each()) if (r.nook == n && r.body() != null) out.add(r.body);
        for (Nook.Outline o : n.outlines) if (o.body() != null) out.add(o.body);
        for (Resident r : n.guests) if (r.body() != null) out.add(r.body);
        return out;
    }

    /** The residents of a nook who are awake in it. */
    static List<Resident> awake(ServerLevel level, Nook n) {
        List<Resident> out = new ArrayList<>();
        for (Resident r : Roost.of(level.getServer()).household(n.owner).all()) if (r.nook == n && r.body() != null && !r.body.is(Dim.ASLEEP) && !r.body.is(Dim.OUTLINE)) out.add(r);
        return out;
    }

    // ---- Thinking ----

    /** With a player near, everyone who is looking at a light in the room looks at them for one in four of these, by turns. */
    static final int GLANCE = 40;

    private static void think(ServerLevel level, Roost roost, Nook n) {
        Household h = roost.household(n.owner);
        Company.tell(level, n, h);
        approach(level, n, h);
        Drinking.think(level, n);
        Run.tell(level, n, h);
        if (!watched(level, n)) {
            for (Dim d : bodies(level, n)) d.discard();
            return;
        }
        long now = level.getGameTime();
        if (now - n.checked >= LOOK_EVERY) {
            check(level, roost, n);
            if (!roost.nooks.contains(n)) return;
        }
        Player near = nearest(level, n);
        // Somebody at a pane may be about to do something, so nobody is told to look elsewhere while an answer runs.
        boolean quiet = n.held || n.show != null || n.heap != null || now < n.quietUntil || now < n.busyUntil;
        boolean seen = near != null && n.distance(near.position()) <= 8;
        if (seen || n.nobody == 0) n.nobody = now;
        if (n.stirred == 0) n.stirred = now;
        Firsts.housemates(h);
        BlockPos lectern = quiet ? null : School.waitsFor(n, h);
        Bond.Ask ask = Bond.now(level, h);
        BlockPos light = quiet ? null : light(level, n, now);
        DarknessField dark = DarknessField.of(level);
        List<Resident> here = new ArrayList<>();
        List<Resident> all = h.all();
        all.addAll(n.guests);
        for (Resident r : all) {
            if (r.nook != n) continue;
            Dim d = show(level, r);
            here.add(r);
            d.set(Dim.ASLEEP, !n.live || Deep.sleeps(level, r));
            // In a race its body is out along the course.
            d.blackout(dark.inAbyssalRange(d.to()));
            if (!quiet) d.bright(brightness(level, r));
            if (quiet || !n.live || ask != null && ask.who() == r && d.act() == Dim.ASK) continue;
            BlockPos sun = Deep.sun(n, h, r);
            // Whoever was called looks at the player. The rest have eyes for the little sun, or for a light in the room, and glance at the player between.
            if (seen && now < r.awayUntil) d.lookAtPlayer();
            else if (lectern != null) d.lookAt(lectern);
            else if (sun != null) d.lookAt(sun);
            else if (light != null && !(seen && (now / GLANCE + r.arrival) % 4 == 0)) d.lookAt(light);
            else if (seen) d.lookAtPlayer();
            else d.lookAhead();
        }
        if (!n.live) return;
        for (Nook.Outline o : n.outlines) if (o.cell != null) show(level, n, o).blackout(dark.inAbyssalRange(o.cell));
        if (n.held) return;
        Arrivals.wait(level, roost, n, near);
        if (n.show != null) return;
        if (n.heap != null) {
            n.heap.think(level);
            return;
        }
        if (n.touched == 0) n.touched = now;
        Watch.think(level, n, h);
        if (!quiet && now >= n.quietUntil) Bond.think(level, n, h);
        if (!quiet && now >= n.quietUntil && (ask == null || ask.what() == Bond.DRINK) && Drinking.asks(level, n)) return;
        Tag.invite(level, n, h, near);
        // It may just have begun something.
        if (quiet || now < n.quietUntil) return;
        for (Resident g : n.guests) if (Company.meet(level, n, h, g.guestOf)) return;
        if ((now - n.nobody >= Heap.ALONE || now - n.stirred >= Heap.UNTOUCHED) && Heap.begin(level, n, h)) return;
        for (Resident r : here) {
            if (r.at.equals(r.home) || now < r.awayUntil) continue;
            Resident there = isAt(h, n, r.home);
            // Whoever is in its place goes first, unless they are waiting for each other.
            if (there != null && (there.home.equals(r.home) || now < there.awayUntil)) continue;
            if (n.reach(r.at).contains(r.home)) hop(n, r, r.home);
            else appears(level, r);
            return;
        }
        if (seen && School.think(level, n, h) || Bond.romps(level, n, h)) return;
        Deep.shades(level, n, h, light);
        if (Neighbours.think(level, n, here)) return;
        if (n.idleAt == 0) n.idleAt = now + 60;
        // Whoever was called to the glass stays pressed to it.
        here.removeIf(r -> now < r.awayUntil || r.body.is(Dim.ASLEEP) || r.body.act() == Dim.ASK);
        if (now >= n.idleAt && !here.isEmpty()) {
            // The more of them there are, the sooner the next one does its own thing.
            n.idleAt = now + (100 + level.getRandom().nextInt(100)) / Math.clamp((here.size() + 1) / 2, 1, 4);
            Deep.idle(level, n, h, here.get(level.getRandom().nextInt(here.size())));
        }
    }

    /** The nearest real light in the room within six blocks, looked for every five seconds. */
    private static @Nullable BlockPos light(ServerLevel level, Nook n, long now) {
        if (now - n.litAt < LOOK_EVERY) return n.light;
        n.litAt = now;
        n.light = null;
        BlockPos mid = n.pane(n.cells().get(n.cells().size() / 2)).relative(n.front());
        Direction side = n.front().getClockWise();
        for (BlockPos p : BlockPos.betweenClosed(mid.relative(side, -6).below(3), mid.relative(side, 6).relative(n.front(), 5).above(3)))
            if (level.isLoaded(p) && level.getBlockState(p).getLightEmission(level, p) > 7 && (n.light == null || p.distSqr(mid) < n.light.distSqr(mid))) n.light = p.immutable();
        return n.light;
    }

    /** One greeting counts for each time your Dim's owner comes back to it (section 7). */
    private static void approach(ServerLevel level, Nook n, Household h) {
        Resident yours = h.yours();
        if (yours == null || yours.nook != n) return;
        Player p = level.getPlayerByUUID(h.owner);
        double far = p == null ? Double.MAX_VALUE : n.distance(p.position());
        if (far >= AWAY) {
            h.away = true;
            h.greeting = false;
        } else if (far <= NEAR && h.away) {
            h.away = false;
            h.greeting = true;
            if (n.held || n.show != null || n.heap != null) return;
            n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + (h.waves() ? 40 : 0));
            // What Tag has taught them: at first only your Dim waves, and after a third win they all lean in.
            if ((h.tricks & Tag.TRICK_LEAN_IN) == 0) {
                if (h.waves() && yours.body() != null) yours.body.act(Dim.WAVE, 0);
            } else for (Dim d : bodies(level, n)) if (!d.is(Dim.OUTLINE)) d.act(Dim.LEAN_IN, 0);
            if (p instanceof net.minecraft.server.level.ServerPlayer owner) Bond.welcomes(level, n, h, owner);
        }
    }

    /** Lets one more greeting count, as after each finished round of Tag. */
    public static void allowGreeting(Household h) {
        h.greeting = true;
    }

    /** How long your Dim holds its page up, in ticks. */
    static final int ASKING = 200;

    /** Whether a player has had the page's sliders before them (section 16.2). Nothing waits for it; until then your Dim holds its page up now and then. */
    static boolean pageSeen(ServerLevel level, UUID player) {
        return Roost.of(level.getServer()).household(player).pageSeen;
    }

    /** For a player who hasn't seen the page: your Dim holds a small one up to the glass, and until it puts it down a tap on any pane opens the real one. */
    static void asksForPage(ServerLevel level, Nook n) {
        Resident r = Roost.of(level.getServer()).household(n.owner).yours();
        if (n.held || r == null || r.nook != n || r.body() == null || r.body.is(Dim.OUTLINE)) return;
        r.body.lookAtPlayer();
        r.body.act(Dim.HOLD_PAGE, 0);
        n.asking = level.getGameTime() + ASKING;
        n.quietUntil = Math.max(n.quietUntil, n.asking);
        later(level, ASKING, () -> {
            if (r.body() != null && r.body.act() == Dim.HOLD_PAGE && level.getGameTime() >= n.asking) r.body.act(Dim.IDLE, 0);
        });
    }

    /** The page calls this once a player has seen the sliders. */
    public static void sawPage(ServerLevel level, UUID player) {
        Roost roost = Roost.of(level.getServer());
        roost.household(player).pageSeen = true;
        roost.setDirty();
    }

    // ---- For staging ----

    /** Empties a household for the staging command, bodies and outlines too. The nooks stay, with every lure judged anew. */
    static void empty(ServerLevel level, Roost roost, UUID owner) {
        Household h = roost.household(owner);
        for (Resident r : h.each()) {
            if (r.body() != null) r.body.discard();
            if (r.nook != null) r.nook.guests.remove(r);
        }
        for (Nook n : roost.nooksOf(owner)) {
            for (Nook.Outline o : n.outlines) if (o.body() != null) o.body.discard();
            n.outlines.clear();
            n.show = null;
            n.heap = null;
            if (n.run != null) n.run.end(level);
        }
        h.empty();
        roost.setDirty();
    }
}
