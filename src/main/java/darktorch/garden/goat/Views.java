package darktorch.garden.goat;

import darktorch.abyss.AbyssMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Which goats have a body just now, and where. Nothing here is saved: after a restart it starts from nothing, and so do the bodies.
 * A goat has one body at most, because a body this doesn't know removes itself ({@link Kid#tick}).
 */
final class Views {
    /** Ticks between one look round and the next. */
    static final int EVERY = 10;
    /** Blocks: how near a player brings a goat out at home, how far they all have to be for it to go, the same for a camp, and how far it may stray before it's put back. */
    static final int HOME_COMES = 48, HOME_GOES = 64, CAMP_COMES = 16, CAMP_GOES = 48, STRAYS = 24;
    /** Goats to a camp, at most. */
    static final int TO_A_CAMP = 2;
    /** Ticks an owner has to stand still before their goats come to them. */
    static final int RESTS = 100;

    enum Why { HOME, CAMP, MET }

    /** A body, and the spot it was put at: the post, the camp's lamp, or where its owner stood. */
    record Body(Kid kid, ServerLevel level, BlockPos anchor, Why why) {
        boolean stands() {
            return kid.isAlive() && !kid.isRemoved() && kid.level() == level && level.getEntity(kid.getUUID()) == kid;
        }
    }

    /** Somebody down in the Abyss: where they've stood still and since when, and whether their goats have met them this time. */
    private static final class Dive {
        Vec3 at = Vec3.ZERO;
        long since;
        boolean met;
    }

    private final Fold fold;
    private final Map<UUID, Body> bodies = new HashMap<>();
    private final Map<UUID, Dive> dives = new HashMap<>();

    Views(Fold fold) {
        this.fold = fold;
    }

    @Nullable Body body(UUID goat) {
        return bodies.get(goat);
    }

    boolean isBody(Kid kid) {
        Body b = kid.of() == null ? null : bodies.get(kid.of());
        return b != null && b.kid == kid;
    }

    /** Takes a goat's body away, if it has one. */
    void gone(UUID goat) {
        Body b = bodies.remove(goat);
        if (b != null && !b.kid.isRemoved()) b.kid.discard();
    }

    /** One look round: who shouldn't be seen goes first, and then whoever should be comes. */
    void pass(MinecraftServer server) {
        for (UUID id : List.copyOf(bodies.keySet())) if (!stays(bodies.get(id), fold.get(id))) gone(id);
        for (GoatRecord g : fold.goats()) {
            if (!g.home() || bodies.containsKey(g.id)) continue;
            ServerLevel level = server.getLevel(g.post.dimension());
            if (level != null && near(level, g.post.pos(), HOME_COMES)) comes(g, level, g.post.pos(), Why.HOME);
        }
        dives.keySet().removeIf(id -> server.getPlayerList().getPlayer(id) == null);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) dives(p);
    }

    private boolean stays(Body b, @Nullable GoatRecord g) {
        if (g == null || !b.stands()) return false;
        if (b.why == Why.HOME ? !g.home() || !g.post.pos().equals(b.anchor) || g.post.dimension() != b.level.dimension() : g.home()) return false;
        if (!near(b.level, b.anchor, b.why == Why.HOME ? HOME_GOES : CAMP_GOES)) return false;
        // Knocked or fallen a long way off, it's put back.
        if (b.kid.position().distanceToSqr(Vec3.atBottomCenterOf(b.anchor)) > STRAYS * STRAYS) {
            Vec3 at = spot(b.level, b.anchor);
            b.kid.setDeltaMovement(Vec3.ZERO);
            b.kid.teleportTo(at.x, at.y, at.z);
        }
        return true;
    }

    private void dives(ServerPlayer p) {
        if (p.isSpectator() || !p.isAlive()) return;
        ServerLevel level = p.level();
        int floor = Floors.at(level, p.position());
        if (floor == Floors.NONE) {
            dives.remove(p.getUUID());
            return;
        }
        Dive d = dives.computeIfAbsent(p.getUUID(), k -> new Dive());
        if (floor == AbyssMap.KETER) return;
        long now = level.getGameTime();
        if (!p.onGround() || p.position().distanceToSqr(d.at) > 0.01) {
            d.at = p.position();
            d.since = now;
        } else if (!d.met && now - d.since >= RESTS) meets(p, d);
        BlockPos lamp = Floors.lamp(level, p.position(), CAMP_COMES);
        if (lamp != null) camp(p, level, floor, lamp);
    }

    /** Once in a dive, an owner's goats come to them, wherever below Keter they've stopped to rest. */
    void meets(ServerPlayer p) {
        meets(p, dives.computeIfAbsent(p.getUUID(), k -> new Dive()));
    }

    private void meets(ServerPlayer p, Dive d) {
        List<GoatRecord> away = fold.of(p.getUUID()).stream().filter(g -> !g.home()).toList();
        if (d.met || away.isEmpty()) return;
        d.met = true;
        for (GoatRecord g : away) {
            Body b = bodies.get(g.id);
            if (b != null && b.level == p.level() && b.kid.distanceTo(p) <= CAMP_COMES) continue;
            // It leaves whoever it was with: its owner comes first.
            gone(g.id);
            comes(g, p.level(), p.blockPosition(), Why.MET);
        }
    }

    private void camp(ServerPlayer p, ServerLevel level, int floor, BlockPos lamp) {
        long here = bodies.values().stream().filter(b -> b.level == level && b.kid.position().closerThan(Vec3.atCenterOf(lamp), CAMP_COMES)).count();
        if (here >= TO_A_CAMP) return;
        List<GoatRecord> could = new ArrayList<>(fold.goats().stream().filter(g -> g.floor == floor && !bodies.containsKey(g.id)).toList());
        // Anybody's may come, but the player's own first.
        Collections.shuffle(could);
        could.sort(java.util.Comparator.comparing(g -> !g.owner.equals(p.getUUID())));
        for (GoatRecord g : could) if (here < TO_A_CAMP && comes(g, level, lamp, Why.CAMP)) here++;
    }

    private boolean comes(GoatRecord g, ServerLevel level, BlockPos anchor, Why why) {
        if (bodies.containsKey(g.id) || !level.isPositionEntityTicking(anchor)) return false;
        Kid kid = Scapegoats.KID.get().create(level, EntitySpawnReason.EVENT);
        if (kid == null) return false;
        Vec3 at = spot(level, anchor);
        kid.snapTo(at.x, at.y, at.z, level.getRandom().nextFloat() * 360, 0);
        kid.wears(g, anchor);
        // Known before it's added, or its first tick would send it away.
        bodies.put(g.id, new Body(kid, level, anchor, why));
        if (level.addFreshEntity(kid)) return true;
        bodies.remove(g.id);
        return false;
    }

    private static boolean near(ServerLevel level, BlockPos at, int within) {
        if (!level.isPositionEntityTicking(at)) return false;
        for (ServerPlayer p : level.players()) if (!p.isSpectator() && p.position().closerThan(Vec3.atBottomCenterOf(at), within)) return true;
        return false;
    }

    /** Somewhere to stand two to four blocks off, or the very place if there's nowhere. */
    private static Vec3 spot(ServerLevel level, BlockPos anchor) {
        var r = level.getRandom();
        for (int tries = 0; tries < 24; tries++) {
            double a = r.nextDouble() * Math.PI * 2, d = 2 + r.nextDouble() * 2;
            BlockPos at = anchor.offset((int) Math.round(Math.cos(a) * d), 2, (int) Math.round(Math.sin(a) * d));
            for (int k = 0; k < 5; k++, at = at.below())
                if (level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP) && level.getBlockState(at).getCollisionShape(level, at).isEmpty() && level.getFluidState(at).isEmpty()
                        && level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty()) return Vec3.atBottomCenterOf(at);
        }
        return Vec3.atBottomCenterOf(anchor);
    }
}
