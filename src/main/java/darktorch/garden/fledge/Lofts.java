package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Everybody's {@link Loft}, saved with the world. A bird is its record here, and the bodies in the world are made to match: whatever becomes of a
 * body, or of its owner, there is one record, and one body at most.
 */
public final class Lofts extends SavedData {
    /** An owner this near home sees their birds there (blocks). */
    static final double NEAR = 48;
    /** How often the bodies are matched to the records, and flights counted down (ticks). */
    static final int EVERY = 20;

    // A flight home, until its length is properly settled: so many ticks for so many blocks, never less than the least, and a set time from another dimension.
    static final int FLIGHT_TICKS = 20, FLIGHT_BLOCKS = 8, LEAST_FLIGHT = 200, FAR_FLIGHT = 2400;

    /** How far out and how high up a bird is first seen flying in, and the nearer places it's tried from where the world isn't running that far out. */
    private static final double[] SEEN_OUT = {30, 20, 10};
    private static final double SEEN_UP = 12;
    /** Let go nearer home than this, a bird has no side of its own to come from. */
    private static final double NO_SIDE = 8;
    /** Where a bird leaves from: this far below the eyes, and this far in front of them. */
    private static final double FIST_DOWN = 0.3, FIST_OUT = 0.7;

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
        BODIES.clear();
    }

    static List<FledgeBird> bodies(UUID owner) {
        BODIES.removeIf(FledgeBird::isRemoved);
        List<FledgeBird> out = new ArrayList<>();
        for (FledgeBird b : BODIES) if (owner.equals(b.owner)) out.add(b);
        return out;
    }

    static void put(ServerLevel level, FledgeBird body) {
        if (level.addFreshEntity(body)) BODIES.add(body);
    }

    static void discard(UUID owner) {
        bodies(owner).forEach(FledgeBird::discard);
    }

    // ---- Each second ----

    static void tick(MinecraftServer server) {
        if (server.getTickCount() % EVERY != 0) return;
        for (FledgeBird b : List.copyOf(BODIES)) if (server.getPlayerList().getPlayer(b.owner) == null) b.discard();
        Lofts lofts = of(server);
        for (ServerPlayer p : List.copyOf(server.getPlayerList().getPlayers())) {
            lofts.countDown(p.getUUID(), EVERY);
            lofts.reconcile(p.level(), p.getUUID(), p.position());
            lofts.sling(p);
        }
    }

    /** Brings an owner's flying birds nearer home. Only called while they're online. */
    void countDown(UUID owner, int ticks) {
        Loft loft = get(owner);
        if (loft == null) return;
        for (Bird b : loft.birds) {
            if (b.where != Where.FLYING || b.flightLeft <= 0) continue;
            b.flightLeft = Math.max(0, b.flightLeft - ticks);
            setDirty();
        }
    }

    /** Makes the bodies in the world match an owner's records, given where that owner is. However often it's called, it never makes a second body. */
    void reconcile(ServerLevel level, UUID owner, Vec3 at) {
        Loft loft = get(owner);
        boolean in = loft != null && loft.home != null && loft.home.dimension() == level.dimension() && loft.middle().distanceToSqr(at) <= NEAR * NEAR
                && level.isPositionEntityTicking(loft.home.pos());
        Set<UUID> have = new HashSet<>();
        for (FledgeBird body : bodies(owner)) {
            Bird bird = loft == null ? null : loft.bird(body.bird);
            boolean climbs = body.act() == FledgeBird.CLIMBING;
            // Where the world isn't running a body would hang in the air for good.
            boolean stays = bird != null && ((ServerLevel) body.level()).isPositionEntityTicking(body.blockPosition())
                    && (climbs ? bird.where == Where.FLYING : in && bird.where == Where.NEST && body.level() == level);
            if (!stays || !have.add(bird.id)) {
                body.discard();
                continue;
            }
            body.show(bird);
            if (!climbs) body.perchAt(loft.perch(bird));
        }
        if (!in) return;
        for (Bird bird : loft.birds) {
            // One that can still be seen climbing goes out of sight before it comes in.
            if (have.contains(bird.id)) continue;
            if (bird.where == Where.FLYING) arrive(level, owner, loft, bird);
            // An egg in a nest is drawn by the nest.
            else if (bird.where == Where.NEST && bird.stage != Stage.EGG) sit(level, owner, loft, bird);
        }
    }

    private static void sit(ServerLevel level, UUID owner, Loft loft, Bird bird) {
        FledgeBird body = FledgeBird.of(level, owner, bird);
        body.sit(loft.perch(bird), loft.middle());
        put(level, body);
    }

    /** Its owner is home. If they beat it there it's seen flying in, and if not it's already on its perch. The record is in the nest before there is a body. */
    private void arrive(ServerLevel level, UUID owner, Loft loft, Bird bird) {
        boolean beaten = bird.flightLeft > 0;
        bird.where = Where.NEST;
        bird.flightLeft = 0;
        bird.changedUnseen = !beaten;
        setDirty();
        Vec3 start = beaten ? start(level, loft, bird) : null;
        if (start == null) {
            sit(level, owner, loft, bird);
            return;
        }
        FledgeBird body = FledgeBird.of(level, owner, bird);
        body.flyIn(start, loft.perch(bird));
        put(level, body);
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

    // ---- Letting go ----

    /** Lets go the bird a player carries. False if it isn't one they can let go. */
    boolean release(ServerPlayer player, Bird bird) {
        Vec3 fist = player.getEyePosition().add(player.getLookAngle().multiply(1, 0, 1).normalize().scale(FIST_OUT)).add(0, -FIST_DOWN, 0);
        if (!release(player.level(), player.getUUID(), bird, fist, player.getYRot())) return false;
        sling(player);
        return true;
    }

    boolean release(ServerLevel level, UUID owner, Bird bird, Vec3 from, float yaw) {
        Loft loft = get(owner);
        if (loft == null || loft.bird(bird.id) != bird || bird.where != Where.CARRIED || bird.stage != Stage.FLIER) return false;
        BlockPos at = BlockPos.containing(from);
        bird.where = Where.FLYING;
        bird.flightLeft = flight(loft, level, from);
        bird.releasedAt = colour(level);
        bird.releasedFrom = GlobalPos.of(level.dimension(), at);
        bird.changedUnseen = false;
        setDirty();
        if (level.isPositionEntityTicking(at)) {
            FledgeBird body = FledgeBird.of(level, owner, bird);
            body.climb(from, yaw);
            put(level, body);
        }
        return true;
    }

    /** How long the way home takes, in ticks its owner is online. */
    static long flight(Loft loft, ServerLevel level, Vec3 from) {
        if (loft.home == null || loft.home.dimension() != level.dimension()) return FAR_FLIGHT;
        return Math.max(LEAST_FLIGHT, (long) (loft.middle().distanceTo(from) * FLIGHT_TICKS / FLIGHT_BLOCKS));
    }

    /** The colour of the place a bird was let go in. Only the dimensions are told apart yet. */
    private static Down colour(ServerLevel level) {
        return level.dimension() == Level.NETHER ? Down.EMBER : level.dimension() == Level.END ? Down.VIOLET : Down.DUN;
    }

    // ---- What's on the back ----

    /** Tells everyone near a player what is on their back, if that has changed. */
    void sling(ServerPlayer player) {
        Loft loft = get(player.getUUID());
        Sling now = loft == null ? Sling.EMPTY : Sling.of(loft);
        if (!now.equals(player.getData(Fledge.SLING))) player.setData(Fledge.SLING, now);
    }
}
