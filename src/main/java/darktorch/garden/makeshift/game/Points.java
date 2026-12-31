package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.play.Glances;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Now and then one of a yard leans out and points the way to the nearest crew that whoever owns the yard hasn't beaten, and looks round to see whether they saw. */
public final class Points {
    private Points() {}

    /** Ticks from one to the next, for the whole of a yard, and at most before the first. */
    public static final int EVERY = 1800, FIRST = 1200;
    /** How far its owner can be from it, and how near a crew is too near to need pointing at. */
    private static final double YARD = 24, SEEN = 20;
    private static final float TURNS = 85;

    private static final Map<UUID, Long> NEXT = new HashMap<>();

    static void clear() {
        NEXT.clear();
    }

    /** Once a second. */
    static void tick(ServerLevel level) {
        for (ServerPlayer p : level.players()) {
            long now = level.getGameTime();
            Long next = NEXT.putIfAbsent(p.getUUID(), now + EVERY - FIRST + level.getRandom().nextInt(FIRST));
            if (next != null && now >= next && point(p) != null) NEXT.put(p.getUUID(), now + EVERY);
        }
    }

    /** One of theirs, whichever has nothing to do, points now. Null if none can, or there is nowhere to point. */
    static @Nullable Makeshift point(ServerPlayer p) {
        GlobalPos to = nearest(p);
        if (to == null || !p.isAlive() || p.isSpectator()) return null;
        List<Makeshift> all = p.level().getEntitiesOfClass(Makeshift.class, p.getBoundingBox().inflate(YARD), m -> p.getUUID().equals(m.owner) && free(m));
        if (all.isEmpty()) return null;
        Makeshift m = all.get(p.level().getRandom().nextInt(all.size()));
        m.walk().halt(m);
        Held.hold(m, GameActs.length(GameActs.POINTS));
        Knocked.turn(m, Vec3.atCenterOf(to.pos()).subtract(m.position()));
        m.act(GameActs.POINTS);
        return m;
    }

    private static boolean free(Makeshift m) {
        return PlayActs.idle(m) && m.onGround() && !m.sits() && m.block(Makeshift.HEAD) != null && m.block(Makeshift.FEET) != null && !Living.busy(m) && !Heads.playing(m) && !Knocked.sliding(m)
                && Stack.of(m) == null && !Stack.fallen(m) && !Stack.aside(m) && !m.notes.containsKey(Climb.ON) && m.sent == null;
    }

    /** The nearest they haven't beaten that is somewhere they may be shown, in this world and on this floor. */
    static @Nullable GlobalPos nearest(ServerPlayer p) {
        GlobalPos best = null;
        double least = Double.MAX_VALUE;
        for (int k = 1; k <= Crew.CREWS; k++) {
            if (Crew.beaten(p, k) || !Places.found(p, k)) continue;
            GlobalPos at = Places.crew(p.level().getServer(), k);
            if (at == null || !Places.here(p.level(), p.position(), at)) continue;
            double d = Math.hypot(at.pos().getX() - p.getX(), at.pos().getZ() - p.getZ());
            if (d < least) {
                least = d;
                best = at;
            }
        }
        return least < SEEN ? null : best;
    }

    /** While it points: ahead of it, and at the last round at its owner. */
    static void looks(Makeshift m) {
        if (m.into(0) < GameActs.LOOKS_ROUND || m.owner == null) return;
        Player p = m.level().getPlayerByUUID(m.owner);
        if (p != null) Glances.look(m, p.getEyePosition(), TURNS);
    }
}
