package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Everybody's {@link Loft}, saved with the world. A bird is its record here, and the bodies in the world, the eggs in the nest boxes and what's on
 * people's backs are made to match: whatever becomes of a body, or of its owner, there is one record, and one body at most.
 */
public final class Lofts extends SavedData {
    /** How often the world is matched to the records, trips are read, and flights counted down (ticks). */
    static final int EVERY = 20;

    /** How far out and how high up a bird is first seen flying in, and the nearer places it's tried from where the world isn't running that far out. */
    private static final double[] SEEN_OUT = {Numbers.ARRIVE_FROM_BLOCKS, 20, 10};
    private static final double SEEN_UP = 12;
    /** Let go nearer home than this, a bird has no side of its own to come from. */
    private static final double NO_SIDE = 8;

    private final Map<UUID, Loft> lofts = new HashMap<>();

    static final Codec<Lofts> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Loft.CODEC).xmap(saved -> {
        Lofts l = new Lofts();
        l.lofts.putAll(saved);
        return l;
    }, l -> l.lofts);

    static final SavedDataType<Lofts> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_fledge_lofts"), Lofts::new, CODEC);

    public static Lofts of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    static long now(MinecraftServer server) {
        return server.overworld().getGameTime();
    }

    /** Somebody's loft, if they have one. */
    @Nullable Loft get(UUID owner) {
        return lofts.get(owner);
    }

    /** Somebody's loft, made if they had none. Whoever changes it says so with {@link #setDirty}. */
    Loft loft(UUID owner) {
        return lofts.computeIfAbsent(owner, k -> {
            setDirty();
            return new Loft();
        });
    }

    // ---- Bodies ----

    /** Every body there is, on the server. None is in the world without being here. */
    private static final Set<FledgeBird> BODIES = new HashSet<>();

    /** The world has stopped, and its bodies with it. */
    static void forget() {
        passed = 0;
        BODIES.clear();
        FLOCKS.clear();
    }

    static List<FledgeBird> bodies(UUID owner) {
        BODIES.removeIf(FledgeBird::isRemoved);
        List<FledgeBird> out = new ArrayList<>();
        for (FledgeBird b : BODIES) if (owner.equals(b.owner)) out.add(b);
        return out;
    }

    /** Every body near enough to somebody to answer them, whoever's it is. */
    static List<FledgeBird> calledBy(ServerPlayer p) {
        List<FledgeBird> out = new ArrayList<>();
        for (FledgeBird b : BODIES) if (!b.isRemoved() && b.level() == p.level() && b.calledBy(p)) out.add(b);
        return out;
    }

    static @Nullable FledgeBird body(UUID owner, Bird bird) {
        for (FledgeBird b : bodies(owner)) if (bird.id.equals(b.bird)) return b;
        return null;
    }

    static void put(ServerLevel level, FledgeBird body) {
        if (level.addFreshEntity(body)) BODIES.add(body);
    }

    static void discard(UUID owner) {
        bodies(owner).forEach(FledgeBird::discard);
        FledgeFlock flock = FLOCKS.remove(owner);
        if (flock != null) flock.discard();
    }

    /** Somebody has left the game, and their birds go in. */
    static void left(ServerPlayer p) {
        discard(p.getUUID());
        Lofts lofts = of(p.level().getServer());
        Loft loft = lofts.get(p.getUUID());
        if (loft == null) return;
        loft.asking = loft.onFist = false;
        loft.turns.clear();
        lofts.waits(p.level().getServer(), p.getUUID(), loft, null);
    }

    // ---- The switches, and the birds overhead ----

    private static final Map<UUID, FledgeFlock> FLOCKS = new HashMap<>();

    /** What somebody has asked for. Whoever has asked for nothing gets the gentle way. */
    static Settings settings(ServerPlayer p) {
        Loft loft = of(p.level().getServer()).get(p.getUUID());
        return loft == null ? Settings.FIRST : loft.settings;
    }

    /** They have moved a switch, or closed the card. */
    void set(ServerPlayer p, Settings now) {
        Loft loft = loft(p.getUUID());
        loft.settings = now;
        loft.asking = false;
        loft.answered = true;
        if (!loft.strayCalled && !loft.nests.isEmpty()) loft.callStray();
        setDirty();
        flock(p);
    }

    /** Sends a flier up to stay overhead, from its perch or off its owner's back. An egg that waited for room hatches now. */
    boolean sendUp(ServerPlayer p, UUID id) {
        Loft loft = get(p.getUUID());
        Bird bird = loft == null ? null : loft.bird(id);
        if (bird == null || loft.home == null || bird.stage != Stage.FLIER || bird.where != Where.NEST && bird.where != Where.CARRIED || !loft.near(p.level(), p.position())) return false;
        FledgeBird body = body(p.getUUID(), bird);
        seenGrown(loft, bird, body);
        boolean carried = bird.where == Where.CARRIED;
        bird.where = Where.WHEEL;
        bird.upSince = now(p.level().getServer());
        setDirty();
        if (carried) leave(p, bird);
        else if (body != null) body.climb((ServerLevel) body.level(), body.position(), body.getYRot());
        startHatching(p.level().getServer(), p.getUUID(), loft);
        reconcile(p);
        return true;
    }

    boolean callDown(ServerPlayer p, UUID id) {
        return callDown(p, id, null);
    }

    /** Calls one down. It comes in from above; with no place for it, it only passes low over the perch it was called from, and climbs again, and this is false. */
    boolean callDown(ServerPlayer p, UUID id, @Nullable BlockPos perch) {
        Loft loft = get(p.getUUID());
        Bird bird = loft == null ? null : loft.bird(id);
        ServerLevel level = p.level();
        if (bird == null || bird.where != Where.WHEEL || !loft.near(level, p.position())) return false;
        boolean full = loft.places() >= Numbers.MAX_BODIES;
        if (!full) bird.where = Where.NEST;
        setDirty();
        Vec3 low = perch == null ? loft.middle() : Vec3.atBottomCenterOf(perch);
        double angle = Mth.TWO_PI * Math.floorMod(id.hashCode(), 360) / 360;
        Vec3 start = loft.middle().add(Math.cos(angle) * 9, Numbers.FLOCK_LOW, Math.sin(angle) * 9);
        FledgeBird old = body(p.getUUID(), bird);
        if (old != null) old.discard();
        if (level.isPositionEntityTicking(BlockPos.containing(start))) {
            FledgeBird body = FledgeBird.of(level, p.getUUID(), bird);
            // With no place for it, it comes to have a look and goes up again.
            if (full) body.lookIn(level, start, low);
            else body.flyIn(start, loft.seat(level, bird), null);
            put(level, body);
        }
        reconcile(p);
        return !full;
    }

    /** The one that has been overhead the longest. */
    static @Nullable Bird longestUp(Loft loft) {
        return loft.birds.stream().filter(b -> b.where == Where.WHEEL).min(Comparator.comparingLong(b -> b.upSince)).orElse(null);
    }

    /** Has one flock over an owner's home, with those in it that are, or none if they'd rather. */
    private void flock(ServerPlayer p) {
        Loft loft = get(p.getUUID());
        FledgeFlock now = FLOCKS.get(p.getUUID());
        ServerLevel level = loft == null || loft.home == null ? null : p.level().getServer().getLevel(loft.home.dimension());
        List<Long> looks = level == null || !loft.settings.flock() ? List.of() : FledgeFlock.looks(loft);
        Vec3 at = looks.isEmpty() ? null : loft.middle();
        boolean there = at != null && level.isPositionEntityTicking(BlockPos.containing(at));
        if (now != null && (!there || now.isRemoved() || now.level() != level || !now.position().equals(at))) {
            now.discard();
            FLOCKS.remove(p.getUUID());
            now = null;
        }
        if (!there) return;
        if (now == null) {
            now = new FledgeFlock(Fledge.FLOCK.get(), level);
            now.owner = p.getUUID();
            now.setPos(at);
            now.show(looks);
            if (level.addFreshEntity(now)) FLOCKS.put(p.getUUID(), now);
        } else now.show(looks);
    }

    // ---- Each tick, and each second ----

    /** The server's tick at the last of those seconds. */
    private static int passed;

    static void tick(MinecraftServer server) {
        Lofts lofts = of(server);
        AbyssDeeds.tick();
        long now = now(server);
        boolean second = server.getTickCount() % EVERY == 0;
        if (second) for (FledgeBird b : List.copyOf(BODIES)) if (server.getPlayerList().getPlayer(b.owner) == null) b.discard();
        if (second) {
            AbyssDeeds.second();
            passed = server.getTickCount();
        }
        for (Map.Entry<UUID, Loft> e : lofts.lofts.entrySet()) {
            Loft loft = e.getValue();
            // It's for its owner to see: without them it waits, and hatches from its start when they're back.
            boolean changed = lofts.waits(server, e.getKey(), loft, server.getPlayerList().getPlayer(e.getKey())) | lofts.hatched(loft, now);
            if (now >= loft.due) {
                loft.due = loft.birds.stream().filter(b -> b.stage == Stage.EGG && b.laidAt > now).mapToLong(b -> b.laidAt).min().orElse(Long.MAX_VALUE);
                changed = true;
            }
            if (changed || second) lofts.refresh(server, e.getKey(), loft);
        }
        for (ServerPlayer p : List.copyOf(server.getPlayerList().getPlayers())) {
            Loft loft = lofts.get(p.getUUID());
            if (loft == null) continue;
            if (now % Numbers.FILL_STEP_TICKS == 0 && loft.carried(Stage.EGG) != null && loft.trip.climb()) lofts.sling(p);
            if (now % LOOKS_OUT == 0 && loft.carried(Stage.FLIER) != null && danger(p)) {
                loft.duckUntil = now + Numbers.DUCK_TICKS;
                lofts.sling(p);
            }
            if (second) lofts.second(p, loft);
        }
    }

    /** How often a rider looks about for danger (ticks), and what it ducks at: something flying at them, or somebody after them (blocks). */
    private static final int LOOKS_OUT = 4;
    private static final double SHOT_NEAR = 8, FOE_NEAR = 4;

    private static boolean danger(ServerPlayer p) {
        for (var shot : p.level().getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class, p.getBoundingBox().inflate(SHOT_NEAR))) {
            Vec3 goes = shot.getDeltaMovement(), to = p.getEyePosition().subtract(shot.position());
            if (shot.getOwner() != p && goes.lengthSqr() > 0.04 && goes.normalize().dot(to.normalize()) > 0.8) return true;
        }
        for (var foe : p.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(FOE_NEAR))) if (foe.getTarget() == p) return true;
        return false;
    }

    void second(ServerPlayer p, Loft loft) {
        ServerLevel level = p.level();
        lost(level.getServer(), p.getUUID(), loft);
        countDown(p.getUUID(), EVERY, now(level.getServer()));
        if (p.isAlive() && !p.isSpectator()) {
            travel(p, loft);
            // They left with the card still open, or it never came.
            if (!loft.answered && !loft.asking && !loft.nests.isEmpty() && loft.near(level, p.position())) FledgePage.ask(p, loft);
            if (loft.near(level, p.position()) && level.isPositionEntityTicking(loft.home.pos()) && loft.strayComes(EVERY)) strayComes(level, p.getUUID(), loft);
        }
        for (Bird b : List.copyOf(loft.birds)) if (b.owes && b.where == Where.NEST) lay(level.getServer(), p.getUUID(), loft, b);
        startHatching(level.getServer(), p.getUUID(), loft);
        reconcile(p);
        seenLaid(level.getServer(), p.getUUID(), loft);
        home(p, loft);
        Life.second(p, loft);
        sling(p);
    }

    /** Where they are, for the trip they're on; and whether one has begun. */
    private void travel(ServerPlayer p, Loft loft) {
        ServerLevel level = p.level();
        Vec3 at = p.position();
        loft.dark = Places.dark(level, at) ? loft.dark + 1 : 0;
        boolean away = loft.away(level, at);
        if (away && !loft.beenAway) {
            loft.beenAway = true;
            setDirty();
        }
        if (loft.carried(Stage.EGG) == null) return;
        if (!loft.trip.committed) {
            if (!away) return;
            loft.trip.committed = true;
            Sounds.begun(p);
            // The dark they stood in before doesn't count.
            loft.dark = 0;
        }
        Down here = read(p, loft);
        if (here != null) AbyssDeeds.look(p, loft, here);
    }

    /** Takes note of the place an owner is in, for the trip they are on. */
    @Nullable Down read(ServerPlayer p, Loft loft) {
        Down here = Places.down(p.level(), p.position(), loft.dark);
        if (here != null) loft.trip.read(here, p.position(), loft.home != null && loft.home.dimension() == p.level().dimension() ? loft.middle() : null);
        setDirty();
        return here;
    }

    /** Back home after being away: the chicks that were there have grown. */
    private void home(ServerPlayer p, Loft loft) {
        if (!loft.beenAway || !p.isAlive() || !loft.near(p.level(), p.position())) return;
        loft.beenAway = false;
        fledge(p, loft);
        setDirty();
    }

    int fledge(ServerPlayer p, Loft loft) {
        int n = 0;
        for (Bird b : loft.birds) {
            if (b.stage != Stage.CHICK || b.hatching()) continue;
            b.stage = Stage.FLIER;
            // They're seen to, one by one, when their owner is near.
            loft.growing.add(b.id);
            FledgeBird body = body(p.getUUID(), b);
            if (body != null) body.growsUp();
            n++;
        }
        if (n > 0) {
            setDirty();
            reconcile(p);
        }
        return n;
    }

    /** Brings an owner's flying birds nearer home. Only called while they're online. */
    void countDown(UUID owner, int ticks, long now) {
        Loft loft = get(owner);
        if (loft == null) return;
        for (Bird b : loft.birds) {
            if (b.where != Where.FLYING || b.flightLeft <= 0) continue;
            // Two that were let go moments apart get in moments apart, though they're only counted once a second.
            if (b.flightLeft <= ticks) b.homeAt = now - ticks + b.flightLeft;
            b.flightLeft = Math.max(0, b.flightLeft - ticks);
            setDirty();
        }
    }

    // ---- Nest boxes and perches ----

    /** Somebody has set a nest box or a perch down. The first box is home, and brings the stray. */
    void placed(ServerLevel level, BlockPos pos, UUID owner, boolean nest) {
        Loft loft = loft(owner);
        GlobalPos at = GlobalPos.of(level.dimension(), pos.immutable());
        List<GlobalPos> blocks = nest ? loft.nests : loft.perches;
        if (!blocks.contains(at)) blocks.add(at);
        if (nest) {
            if (loft.nests.size() == 1) loft.home = at;
            if (!loft.strayCalled && loft.answered) loft.callStray();
            else if (!loft.answered && level.getServer().getPlayerList().getPlayer(owner) instanceof ServerPlayer p) FledgePage.ask(p, loft);
            settle(level.getServer(), owner, loft);
        }
        setDirty();
    }

    /** One has gone, however it went. Whatever was in it is still on record. */
    void removed(ServerLevel level, BlockPos pos, UUID owner) {
        Loft loft = get(owner);
        if (loft == null) return;
        GlobalPos at = GlobalPos.of(level.dimension(), pos.immutable());
        loft.perches.remove(at);
        if (loft.nests.remove(at)) {
            if (at.equals(loft.home)) loft.home = loft.nests.isEmpty() ? null : loft.nests.getFirst();
            for (Bird b : loft.birds) {
                if (!at.equals(b.nest)) continue;
                b.nest = null;
                if (b.hatching()) out(b);
            }
            settle(level.getServer(), owner, loft);
            if (level.getServer().getPlayerList().getPlayer(owner) instanceof ServerPlayer p) tell(p, loft.nests.isEmpty() ? "no_box" : "other_box");
        }
        setDirty();
    }

    /** One short line over the hotbar, by its name in the language file. */
    static void tell(ServerPlayer p, String line) {
        p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.garden_fledge." + line));
    }

    /** Boxes and perches that went without a word, by a command or another mod. */
    private void lost(MinecraftServer server, UUID owner, Loft loft) {
        List<GlobalPos> all = new ArrayList<>(loft.nests);
        all.addAll(loft.perches);
        for (GlobalPos p : all) {
            ServerLevel level = server.getLevel(p.dimension());
            if (level != null && level.isLoaded(p.pos()) && !(level.getBlockEntity(p.pos()) instanceof Owned o && owner.equals(o.owner()))) removed(level, p.pos(), owner);
        }
    }

    /** An egg in a box that's more than a plain one lying there: nothing else is put with it. */
    private static boolean busy(Loft loft, GlobalPos box) {
        for (Bird b : loft.birds) if (box.equals(b.nest) && (b.hatching() || b.ready)) return true;
        return false;
    }

    private static boolean empty(Loft loft, GlobalPos box) {
        for (Bird b : loft.birds) if (box.equals(b.nest)) return false;
        return true;
    }

    /** No flier's egg in it, nor one that's hatching or about to: only a plain one, or nothing. */
    private static boolean open(Loft loft, GlobalPos box) {
        for (Bird b : loft.birds) if (box.equals(b.nest) && !b.plain()) return false;
        return true;
    }

    /** A box for a flier's egg, an empty one if there is any, or null if each has one already. */
    private static @Nullable GlobalPos free(Loft loft) {
        for (GlobalPos n : loft.nests) if (loft.holds(n) && empty(loft, n)) return n;
        for (GlobalPos n : loft.nests) if (loft.holds(n) && open(loft, n)) return n;
        return null;
    }

    /** Puts an egg in a box. A plain one lying there makes way. */
    private static void into(Loft loft, Bird egg, GlobalPos box) {
        loft.birds.removeIf(b -> b != egg && b.plain() && box.equals(b.nest));
        egg.nest = box;
        egg.where = Where.NEST;
    }

    /** Finds a box for every egg that has none, and sees that there's a plain egg somewhere if there's a box to spare. */
    private void settle(MinecraftServer server, UUID owner, Loft loft) {
        // A plain egg is as good as the next one.
        loft.birds.removeIf(b -> b.plain() && b.where == Where.NEST && b.nest == null);
        for (Bird b : List.copyOf(loft.birds)) {
            if (b.stage != Stage.EGG || b.where != Where.NEST || b.nest != null) continue;
            GlobalPos box = free(loft);
            if (box != null) into(loft, b, box);
        }
        plainEgg(loft, now(server));
        setDirty();
        refresh(server, owner, loft);
    }

    /** The stray has laid another the moment the last is taken or nested. Null if there's one already, or no room. */
    private @Nullable Bird plainEgg(Loft loft, long from) {
        if (loft.stray() == null) return null;
        for (Bird b : loft.birds) if (b.plain() && b.where == Where.NEST) return null;
        GlobalPos box = null;
        for (GlobalPos n : loft.nests) if (box == null && loft.holds(n) && empty(loft, n)) box = n;
        // Under one that's hatching there's room again as soon as it's out.
        for (GlobalPos n : loft.nests) if (box == null && loft.holds(n) && loft.birds.stream().allMatch(b -> !n.equals(b.nest) || b.hatching())) box = n;
        if (box == null) return null;
        Bird egg = loft.add(Stage.EGG, Where.NEST);
        egg.nest = box;
        laid(loft, egg, from);
        return egg;
    }

    /** The egg is there to see from that time on; or, if there's one hatching in its nest, once the chick is out and clear of it. */
    private void laid(Loft loft, Bird egg, long from) {
        for (Bird b : loft.birds) if (b != egg && b.hatching() && egg.nest != null && egg.nest.equals(b.nest)) from = Math.max(from, b.hatchStart + Numbers.HATCH_TICKS + Numbers.CLEARS_TICKS);
        egg.laidAt = from;
        loft.due = Math.min(loft.due, from);
        setDirty();
    }

    /** What a box shows: the one that's hatching, or else about to, or else a flier's egg, or else a plain one. */
    private static @Nullable Bird top(Loft loft, GlobalPos box, long now) {
        return loft.birds.stream().filter(b -> box.equals(b.nest) && b.laidAt <= now)
                .max(Comparator.comparingInt(b -> b.hatching() ? 3 : b.ready ? 2 : b.plain() ? 0 : 1)).orElse(null);
    }

    /** Tells every box that's there what's in it. */
    void refresh(MinecraftServer server, UUID owner, Loft loft) {
        long now = now(server);
        for (GlobalPos n : loft.nests) {
            ServerLevel level = server.getLevel(n.dimension());
            if (level == null || !level.isLoaded(n.pos()) || !(level.getBlockEntity(n.pos()) instanceof NestBox box) || !owner.equals(box.owner())) continue;
            Bird b = top(loft, n, now);
            box.show(b == null ? NestBox.Shown.NOTHING : new NestBox.Shown(b.shell != null ? b.shell : EggLook.laid(b), Math.max(0, b.kept), b.hatchStart, b.id));
        }
    }

    /** Its owner has used a nest box with an empty hand: they set down the egg they carry, or take the one that's there. False if nothing came of it. */
    boolean useBox(ServerPlayer p, BlockPos pos) {
        Loft loft = loft(p.getUUID());
        GlobalPos box = GlobalPos.of(p.level().dimension(), pos.immutable());
        // One that was there before its owner's records were: a copied world, or a cloned block.
        if (!loft.nests.contains(box)) placed(p.level(), pos, p.getUUID(), true);
        Bird egg = loft.carried(Stage.EGG);
        if (!(egg == null ? take(p, loft, box) : loft.trip.committed ? nest(p, loft, egg, box) : putBack(loft, egg, box))) {
            full(p, loft, box);
            return false;
        }
        settle(p.level().getServer(), p.getUUID(), loft);
        startHatching(p.level().getServer(), p.getUUID(), loft);
        reconcile(p);
        sling(p);
        Sounds.straw(p);
        return true;
    }

    /** Whether the egg in a box waits only for a place at the loft. If so, its owner is told. */
    private boolean full(ServerPlayer p, Loft loft, GlobalPos box) {
        Bird egg = top(loft, box, now(p.level().getServer()));
        if (egg == null || !egg.ready || loft.places() < Numbers.MAX_BODIES) return false;
        tell(p, "loft_full");
        return true;
    }

    private boolean take(ServerPlayer p, Loft loft, GlobalPos box) {
        Bird egg = top(loft, box, now(p.level().getServer()));
        if (egg == null || egg.stage != Stage.EGG || egg.ready) return false;
        egg.nest = null;
        egg.where = Where.CARRIED;
        loft.trip = new Trip();
        return true;
    }

    /** It never went far enough to have a trip: it goes back as it was. */
    private boolean putBack(Loft loft, Bird egg, GlobalPos box) {
        if (!open(loft, box)) box = free(loft);
        if (box == null || egg.plain() && !open(loft, box)) return false;
        into(loft, egg, box);
        loft.trip = new Trip();
        return true;
    }

    /** Crouching, its owner has used the egg in a nest box: a flier's turns its next face up, and its parent shows which that is. A plain one only rocks. False if there's no egg to turn. */
    boolean turn(ServerPlayer p, BlockPos pos) {
        Loft loft = loft(p.getUUID());
        GlobalPos box = GlobalPos.of(p.level().dimension(), pos.immutable());
        Bird egg = top(loft, box, now(p.level().getServer()));
        if (full(p, loft, box)) return true;
        if (egg == null || egg.stage != Stage.EGG || egg.ready || !(p.level().getBlockEntity(pos) instanceof NestBox nest)) return false;
        Sounds.turned(p);
        if (egg.parent == null) {
            nest.rock(p.level().getGameTime());
            return true;
        }
        egg.kept = (egg.kept + 1) % Face.values().length;
        setDirty();
        refresh(p.level().getServer(), p.getUUID(), loft);
        Bird parent = loft.bird(egg.parent);
        FledgeBird body = parent == null ? null : body(p.getUUID(), parent);
        BlockState s = p.level().getBlockState(pos);
        if (body == null || body.level() != p.level() || !body.canLift()) return true;
        Vec3 roof = NestBoxBlock.roof(pos, s);
        // Somebody may be sitting there.
        for (FledgeBird b : bodies(p.getUUID())) if (b != body && b.position().distanceTo(roof) < ROOM) roof = roof.add(Vec3.directionFromRotation(0, s.getValue(NestBoxBlock.FACING).toYRot() + 90).scale(ROOM));
        body.lifts(new Loft.Seat(roof, s.getValue(NestBoxBlock.FACING).toYRot()), egg.kept, egg.second());
        return true;
    }

    private static final double ROOM = 0.45;

    /** The end of the trip. What the bird will be is settled here, before anything is to be seen. */
    private boolean nest(ServerPlayer p, Loft loft, Bird egg, GlobalPos box) {
        if (busy(loft, box)) return false;
        read(p, loft);
        egg.marks = egg.after(loft.trip);
        egg.shell = loft.trip.settled(egg);
        egg.ready = true;
        egg.where = Where.NEST;
        egg.nest = box;
        loft.trip = new Trip();
        return true;
    }

    /** Eggs whose trip is over hatch, if there's a place for them at the loft and their owner is there to see it. */
    private void startHatching(MinecraftServer server, UUID owner, Loft loft) {
        boolean any = false;
        ServerPlayer p = server.getPlayerList().getPlayer(owner);
        for (Bird b : loft.birds) {
            if (b.stage != Stage.EGG || !b.ready || b.nest == null || loft.places() >= Numbers.MAX_BODIES || !there(p, b.nest, Numbers.HOME_BLOCKS)) continue;
            b.stage = Stage.CHICK;
            loft.saw(b.marks);
            b.ready = false;
            b.from = null;
            b.also = Bird.NONE_KEPT;
            b.order = loft.nextOrder++;
            b.hatchStart = now(server);
            any = true;
            for (Bird under : loft.birds) if (under != b && under.stage == Stage.EGG && b.nest.equals(under.nest)) laid(loft, under, under.laidAt);
        }
        if (!any) return;
        setDirty();
        refresh(server, owner, loft);
    }

    /** Whether somebody is there to see what happens in a nest. */
    private static boolean there(@Nullable ServerPlayer p, GlobalPos nest, double near) {
        return p != null && p.isAlive() && !p.isRemoved() && p.level().dimension() == nest.dimension() && Vec3.atBottomCenterOf(nest.pos()).distanceTo(p.position()) <= near;
    }

    /** Further than this from the nest its owner has gone, and not only stepped back over the line where it began. */
    private static final double GONE = Numbers.HOME_BLOCKS + 8;

    /** An egg whose owner has gone while it hatched is an egg again, as it was before. True if there was one. */
    private boolean waits(MinecraftServer server, UUID owner, Loft loft, @Nullable ServerPlayer p) {
        boolean any = false;
        for (Bird b : loft.birds) {
            if (!b.hatching() || b.nest == null || there(p, b.nest, GONE)) continue;
            FledgeBird body = body(owner, b);
            if (body != null) body.discard();
            b.stage = Stage.EGG;
            b.ready = true;
            b.hatchStart = Bird.NOT_HATCHING;
            any = true;
        }
        if (!any) return false;
        setDirty();
        refresh(server, owner, loft);
        return true;
    }

    /** Its owner has seen it as a flier. */
    void seenGrown(Loft loft, Bird bird, @Nullable FledgeBird body) {
        if (!loft.growing.remove(bird.id)) return;
        setDirty();
        if (body != null) body.isGrown(bird);
    }

    /** Those that have been hatching long enough are out. */
    private boolean hatched(Loft loft, long now) {
        boolean any = false;
        for (Bird b : loft.birds) {
            // A clock that went backwards doesn't leave one in its shell for good.
            if (!b.hatching() || now >= b.hatchStart && now - b.hatchStart < Numbers.HATCH_TICKS) continue;
            out(b);
            any = true;
        }
        if (any) setDirty();
        return any;
    }

    private static void out(Bird b) {
        b.hatchStart = Bird.NOT_HATCHING;
        b.nest = null;
        b.shell = null;
    }

    // ---- Laying ----

    /** A flier lays in a free nest box, unless its last egg is still about. Null if it doesn't; if that's for want of a box, it does when there is one. */
    @Nullable Bird lay(MinecraftServer server, UUID owner, Loft loft, Bird bird) {
        bird.owes = false;
        setDirty();
        if (bird.stray || bird.stage != Stage.FLIER) return null;
        for (Bird b : loft.birds) if (b.stage == Stage.EGG && bird.id.equals(b.parent)) return null;
        GlobalPos box = free(loft);
        if (box == null) {
            bird.owes = true;
            return null;
        }
        Bird egg = loft.add(Stage.EGG, Where.NEST);
        egg.parent = bird.id;
        egg.from = bird.marks;
        egg.kept = Face.FIRST.ordinal();
        egg.also = bird.kept;
        into(loft, egg, box);
        laid(loft, egg, now(server));
        plainEgg(loft, now(server));
        refresh(server, owner, loft);
        return egg;
    }

    /** The same, with the bird seen to do it, if it's there. */
    @Nullable Bird layInSight(ServerPlayer p, Loft loft, Bird bird) {
        Bird egg = lay(p.level().getServer(), p.getUUID(), loft, bird);
        FledgeBird body = body(p.getUUID(), bird);
        Loft.Seat nest = egg == null || body == null ? null : nestSeat((ServerLevel) body.level(), egg.nest);
        if (nest == null) return egg;
        later(p.level().getServer(), p.getUUID(), loft, egg, body.goAndLay(nest));
        return egg;
    }

    /** The egg is there once the bird is seen to lay it, which it begins to in so many ticks. */
    private void later(MinecraftServer server, UUID owner, Loft loft, Bird egg, int ticks) {
        laid(loft, egg, now(server) + ticks + Numbers.LAID_AT);
        refresh(server, owner, loft);
    }

    /** Where a bird stands to lay in a box, and to hatch, or null if the box isn't there to see. */
    private static Loft.@Nullable Seat nestSeat(ServerLevel level, @Nullable GlobalPos box) {
        if (box == null || box.dimension() != level.dimension() || !level.isPositionEntityTicking(box.pos())) return null;
        BlockState s = level.getBlockState(box.pos());
        return s.getBlock() instanceof NestBoxBlock ? new Loft.Seat(NestBoxBlock.egg(box.pos(), s), s.getValue(NestBoxBlock.FACING).toYRot()) : null;
    }

    /** The first nest box has brought it: it comes down, lays, and stays. */
    private void strayComes(ServerLevel level, UUID owner, Loft loft) {
        Bird stray = loft.add(Stage.FLIER, Where.NEST);
        stray.stray = true;
        Bird egg = plainEgg(loft, now(level.getServer()));
        setDirty();
        Loft.Seat nest = egg == null ? null : nestSeat(level, egg.nest);
        if (nest == null) return;
        FledgeBird body = FledgeBird.of(level, owner, stray);
        later(level.getServer(), owner, loft, egg, body.come(level, loft.seat(level, stray), nest));
        put(level, body);
    }

    // ---- Matching the bodies to the records ----

    /** Whether anybody is near enough to see the birds at home. */
    private static boolean seen(ServerLevel level, Loft loft) {
        for (Player p : level.players()) if (loft.near(level, p.position())) return true;
        return false;
    }

    /** Makes the bodies in the world match an owner's records. However often it's called, it never makes a second body. */
    void reconcile(ServerPlayer p) {
        UUID owner = p.getUUID();
        Loft loft = get(owner);
        MinecraftServer server = p.level().getServer();
        ServerLevel level = loft == null || loft.home == null ? null : server.getLevel(loft.home.dimension());
        boolean seen = level != null && level.isPositionEntityTicking(loft.home.pos()) && seen(level, loft);
        // Birds come in, and are born, for their owner.
        boolean in = seen && p.isAlive() && loft.near(p.level(), p.position());
        Set<UUID> have = new HashSet<>();
        Map<UUID, Loft.Seat> seats = level == null ? Map.of() : loft.seats(level);
        for (FledgeBird body : bodies(owner)) {
            Bird bird = loft == null ? null : loft.bird(body.bird);
            // Where the world isn't running a body would hang in the air for good.
            boolean stays = bird != null && bird.stage != Stage.EGG && ((ServerLevel) body.level()).isPositionEntityTicking(body.blockPosition())
                    && (body.boards() ? bird.where == Where.CARRIED : body.leaves() ? bird.where == Where.FLYING || bird.where == Where.WHEEL : bird.where == Where.NEST && (bird.hatching() ? body.act() == Act.HATCH : seen && body.level() == level));
            if (!stays || !have.add(bird.id)) {
                body.discard();
                continue;
            }
            body.show(bird);
            if (seats.containsKey(bird.id) && !body.leaves()) body.seatAt(seats.get(bird.id));
        }
        if (loft == null) return;
        flock(p);
        for (Bird bird : List.copyOf(loft.birds)) {
            // One that can still be seen climbing goes out of sight before it comes in.
            if (have.contains(bird.id) || bird.stage == Stage.EGG) continue;
            // Whoever else is there sees it asleep, once it's back before its owner.
            if (bird.where == Where.FLYING && (in || seen && bird.flightLeft <= 0)) arrive(level, owner, loft, bird);
            else if (bird.where == Where.NEST && bird.hatching()) hatch(server, owner, loft, bird);
            else if (bird.where == Where.NEST && seen) sit(level, owner, loft, bird);
        }
    }

    private static void sit(ServerLevel level, UUID owner, Loft loft, Bird bird) {
        FledgeBird body = FledgeBird.of(level, owner, bird);
        if (loft.growing.contains(bird.id)) {
            body.growsUp();
            body.show(bird);
        }
        body.sit(loft.seat(level, bird), bird.changedUnseen);
        put(level, body);
    }

    private static void hatch(MinecraftServer server, UUID owner, Loft loft, Bird bird) {
        ServerLevel level = bird.nest == null ? null : server.getLevel(bird.nest.dimension());
        Loft.Seat egg = level == null ? null : nestSeat(level, bird.nest);
        if (egg == null) return;
        FledgeBird body = FledgeBird.of(level, owner, bird);
        body.hatch(egg, loft.home != null && loft.home.dimension() == level.dimension() ? loft.seat(level, bird) : egg, bird.hatchStart);
        put(level, body);
    }

    /** Its owner is home, or somebody else is and it got there first. If its owner beat it there it's seen flying in, and waits over the loft for their fist, and if not it's already on its perch, asleep. Either way it lays. The records are settled before there is a body. */
    private void arrive(ServerLevel level, UUID owner, Loft loft, Bird bird) {
        boolean beaten = bird.flightLeft > 0;
        bird.where = Where.NEST;
        bird.flightLeft = 0;
        bird.changedUnseen = !beaten;
        Manoeuvre newest = bird.all().getFirst();
        if (!bird.learned.isEmpty()) Life.brought(loft, newest, bird.grade(newest));
        Bird egg = lay(level.getServer(), owner, loft, bird);
        setDirty();
        if (!beaten) {
            sit(level, owner, loft, bird);
            return;
        }
        FledgeBird body = FledgeBird.of(level, owner, bird);
        body.seatAt(loft.seat(level, bird));
        Loft.Seat nest = egg == null ? null : nestSeat(level, egg.nest);
        if (nest != null) {
            // Not before the bird is seen to. If it never is, {@link #seenLaid} puts that right.
            laid(loft, egg, Long.MAX_VALUE);
            refresh(level.getServer(), owner, loft);
            body.willLay(nest, () -> later(level.getServer(), owner, loft, egg, 0));
        }
        // Even where the world isn't running far enough out to see it come, it goes round over the loft.
        int others = (int) bodies(owner).stream().filter(FledgeBird::homeward).count();
        body.comesHome(start(level, loft, bird), loft, others, newest, bird.grade(newest), bird.ribbon(newest), () -> Life.tried(owner, newest));
        put(level, body);
    }

    /** An egg whose parent was to be seen laying it, and isn't there to be seen any more, is simply there. */
    private void seenLaid(MinecraftServer server, UUID owner, Loft loft) {
        for (Bird egg : loft.birds) {
            if (egg.laidAt != Long.MAX_VALUE) continue;
            Bird parent = egg.parent == null ? null : loft.bird(egg.parent);
            FledgeBird body = parent == null ? null : body(owner, parent);
            if (body != null && body.willLay()) continue;
            laid(loft, egg, now(server));
            refresh(server, owner, loft);
        }
    }

    /** Where a bird is first seen, on the side it was let go on, or null if the world is running nowhere near enough. */
    private static @Nullable Vec3 start(ServerLevel level, Loft loft, Bird bird) {
        Vec3 side = Vec3.ZERO;
        if (bird.releasedFrom != null && bird.releasedFrom.dimension() == level.dimension())
            side = Vec3.atBottomCenterOf(bird.releasedFrom.pos()).subtract(loft.middle()).multiply(1, 0, 1);
        if (side.length() < NO_SIDE) {
            // From another dimension, or from home itself: any side, but always the same one for the same bird.
            double angle = Mth.TWO_PI * Math.floorMod(bird.id.hashCode(), 360) / 360;
            side = new Vec3(Math.cos(angle), 0, Math.sin(angle));
        }
        for (double out : SEEN_OUT) {
            Vec3 at = loft.middle().add(side.normalize().scale(out)).add(0, SEEN_UP, 0);
            if (level.isPositionEntityTicking(BlockPos.containing(at))) return at;
        }
        return null;
    }

    // ---- Riding and letting go ----

    /** Its owner takes a perched flier on their back. If one is there already, they change places. */
    boolean ride(ServerPlayer p, @Nullable UUID id) {
        Loft loft = get(p.getUUID());
        Bird bird = loft == null || id == null ? null : loft.bird(id);
        if (bird == null || bird.stage != Stage.FLIER || bird.where != Where.NEST) return false;
        Bird riding = loft.carried(Stage.FLIER);
        if (riding == bird) return false;
        if (riding != null) {
            riding.where = Where.NEST;
            off(p, loft, riding);
        }
        bird.where = Where.CARRIED;
        bird.changedUnseen = false;
        setDirty();
        FledgeBird body = body(p.getUUID(), bird);
        seenGrown(loft, bird, body);
        if (body != null) {
            Play.takes(body);
            body.board(p, () -> sling(p));
        }
        reconcile(p);
        sling(p);
        return true;
    }

    /** One that was on somebody's back flies out of the basket to its perch. */
    private void off(ServerPlayer p, Loft loft, Bird bird) {
        FledgeBird body = body(p.getUUID(), bird);
        if (body != null) {
            // It hadn't got there yet.
            body.home();
            return;
        }
        body = FledgeBird.of(p.level(), p.getUUID(), bird);
        body.goHome(p, loft.seat(p.level(), bird));
        put(p.level(), body);
    }

    /** One that was on somebody's back comes to their fist, and climbs away. */
    private void leave(ServerPlayer p, Bird bird) {
        FledgeBird old = body(p.getUUID(), bird);
        if (old != null) old.discard();
        if (p.level().isPositionEntityTicking(p.blockPosition())) {
            FledgeBird body = FledgeBird.of(p.level(), p.getUUID(), bird);
            body.leave(p.level(), p);
            put(p.level(), body);
        }
        sling(p);
    }

    /** Looking up at least this steeply (degrees), whoever lets one go at home sends it up. */
    private static final float LOOKS_UP = 60;

    private static boolean wet(ServerPlayer p) {
        return p.isInWater() || p.getRootVehicle().isInWater();
    }

    /** What a player's press asks for ({@link FledgeNet.LetGo}). Well away the bird goes; at home it goes to its perch; between the two it stays, and they're told why. */
    boolean letGo(ServerPlayer p) {
        Loft loft = get(p.getUUID());
        Bird bird = loft == null ? null : loft.carried(Stage.FLIER);
        if (!p.isAlive() || p.isSpectator() || !p.isSecondaryUseActive()) return false;
        if (!p.getMainHandItem().isEmpty()) {
            if (bird != null) shrug(p, loft);
            return false;
        }
        FledgeBird onFist = Play.onFist(p);
        if (onFist != null) return ride(p, onFist.bird);
        if (bird == null) return false;
        if (loft.onFist) return offFist(p);
        if (loft.away(p.level(), p.position())) return release(p, bird);
        if (!loft.near(p.level(), p.position())) {
            tell(p, loft.home == null ? "no_home" : "too_near");
            return false;
        }
        if (p.getXRot() <= -LOOKS_UP) return sendUp(p, bird.id);
        bird.where = Where.NEST;
        setDirty();
        off(p, loft, bird);
        sling(p);
        return true;
    }

    /** There's something in the hand that it would have to land on: it shakes its head at it, and they're told in words too. */
    private void shrug(ServerPlayer p, Loft loft) {
        long now = now(p.level().getServer());
        if (loft.shrugAt >= 0 && now - loft.shrugAt < Numbers.SHRUG_TICKS) return;
        loft.shrugAt = now;
        Sounds.shrug(p);
        tell(p, "full_hand");
        sling(p);
    }

    /** Lets go the bird a player carries: it takes the colour of the place on its outer wings, and learns what the place teaches. False if it isn't one they can let go. */
    boolean release(ServerPlayer p, Bird bird) {
        Loft loft = get(p.getUUID());
        ServerLevel level = p.level();
        if (loft == null || loft.bird(bird.id) != bird || bird.where != Where.CARRIED || bird.stage != Stage.FLIER) return false;
        Down here = Places.down(level, p.position(), loft.dark);
        bird.releasedAt = here;
        if (here != null) bird.marks = bird.marks.released(here);
        Manoeuvre taught = Places.teaches(level, p.position(), wet(p));
        if (taught != null) bird.learn(taught);
        if (here == Down.KETER && FledgeConfig.keterStays()) {
            loft.onFist = true;
            setDirty();
            Play.stays(p, bird);
            sling(p);
            return true;
        }
        bird.where = Where.FLYING;
        bird.homeAt = 0;
        // Part of the first second it's counted for has gone by already.
        bird.flightLeft = Places.flight(loft, level, p.position()) + Math.clamp(level.getServer().getTickCount() - passed, 0, EVERY);
        bird.releasedFrom = GlobalPos.of(level.dimension(), p.blockPosition());
        bird.changedUnseen = false;
        setDirty();
        leave(p, bird);
        return true;
    }

    /** One that wouldn't leave its owner in Keter gets back in its basket. */
    boolean offFist(ServerPlayer p) {
        Loft loft = get(p.getUUID());
        if (loft == null || !loft.onFist) return false;
        loft.onFist = false;
        Play.lower(p);
        sling(p);
        Sounds.wings(p);
        return true;
    }

    // ---- What's on the back ----

    /** Tells everyone near a player what is on their back, if that has changed. */
    void sling(ServerPlayer p) {
        Loft loft = get(p.getUUID());
        Sling was = p.getData(Fledge.SLING), now = Sling.EMPTY;
        if (loft != null) {
            Bird flier = loft.carried(Stage.FLIER);
            FledgeBird comes = flier == null ? null : body(p.getUUID(), flier);
            now = Sling.of(loft, now(p.level().getServer()) < loft.duckUntil, leans(p, loft), comes != null && comes.boards());
        }
        if (now.equals(was)) return;
        if (now.flierLean() && !was.flierLean() && !now.flierComing()) Sounds.rustle(p);
        p.setData(Fledge.SLING, now);
    }

    /** Whether the rider would learn something by being let go here. */
    private static boolean leans(ServerPlayer p, Loft loft) {
        Bird bird = loft.carried(Stage.FLIER);
        if (bird == null || !loft.away(p.level(), p.position())) return false;
        Manoeuvre taught = Places.teaches(p.level(), p.position(), wet(p));
        return taught != null && !bird.knows(taught);
    }

    // ---- A bird somebody looks at, and a night slept through ----

    /** They have pressed at the bird they look at ({@link FledgeNet.At}), further off than a hand reaches. False if it isn't there for them, or is busy. */
    boolean at(ServerPlayer p, int id) {
        if (!p.isAlive() || p.isSpectator() || !(p.level().getEntity(id) instanceof FledgeBird b) || b.isRemoved() || !Press.sees(p, b, Press.SLACK)) return false;
        return b.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND, b.position()).consumesAction();
    }

    /** They have slept the night through: every bird that was on its way got home meanwhile, and sits on its perch. */
    void slept(ServerPlayer p) {
        Loft loft = get(p.getUUID());
        if (loft == null) return;
        boolean any = false;
        for (Bird b : loft.birds) {
            if (b.where != Where.FLYING) continue;
            b.flightLeft = 0;
            b.homeAt = now(p.level().getServer());
            any = true;
        }
        if (!any) return;
        setDirty();
        reconcile(p);
    }
}
