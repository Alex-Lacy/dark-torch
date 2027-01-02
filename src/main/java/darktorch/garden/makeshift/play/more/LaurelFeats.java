package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.GameActs;
import darktorch.garden.makeshift.game.ThrownHead;
import darktorch.garden.makeshift.life.LifeActs;
import darktorch.garden.makeshift.play.Habits;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.PlayActs;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Who has just done something well, for those with a laurel on their brows. It is read from what each makeshift has been doing and has: a point at
 * Heads, a move it learned played to its end, a leap landed, a summit. Of players, a jump and a head batted back.
 */
final class LaurelFeats {
    private LaurelFeats() {}

    enum Kind { POINT, LEARNED, LEAP, SUMMIT }

    /** Somebody to cheer for, and since when. */
    record Feat(Entity who, long at) {}

    static final String TO_CHEER = "marktwo.cheer", TO_CLAP = "marktwo.clap";
    /** Ticks for which there's still something to cheer, or to clap for. */
    static final int NEWS = 100, JUST = 30;
    /** How far off it hears of it, and how near its owner must be. */
    private static final double HEARS = 14, OWNER = 12, LOSER = 10;
    /** What has been learned is played all day long, so it doesn't run to every one of those; nor clap at every jump. */
    private static final int SELDOM = 500, CLAPS_AGAIN = 240;
    private static final String LEARNED = "marktwo.learned", CLAPPED = "marktwo.clapped", WAS = "marktwo.was";

    /** What each makeshift was at a tick ago. */
    private static final class Was {
        int act;
        long since;
        boolean star, last;
    }

    /** When each player last did something worth clapping for. */
    private static final Map<UUID, Long> CLEVER = new HashMap<>();

    static void register() {
        NeoForge.EVENT_BUS.addListener((LivingEvent.LivingJumpEvent e) -> clever(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((AttackEntityEvent e) -> bats(e.getEntity(), e.getTarget()));
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract e) -> {
            if (e.getHand() == InteractionHand.MAIN_HAND) bats(e.getEntity(), e.getTarget());
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> CLEVER.clear());
    }

    private static void bats(Player p, Entity at) {
        if (at instanceof ThrownHead h && h.doing() == ThrownHead.FLYING) clever(p);
    }

    static void clever(Entity e) {
        if (e instanceof ServerPlayer p) CLEVER.put(p.getUUID(), p.level().getGameTime());
    }

    /** Every tick, for every makeshift. */
    static void tick(Makeshift m) {
        long now = m.level().getGameTime();
        Was was = m.notes.get(WAS) instanceof Was w ? w : null;
        if (was == null) {
            m.notes.put(WAS, was = new Was());
            was.star = m.star();
            was.last = m.starLast();
        }
        boolean begins = m.act() != was.act || m.act() != 0 && now - (long) m.into(0) != was.since;
        if (begins) {
            Move move = Move.ofAct(was.act);
            if (move != null && (m.learned() & move.bit) != 0 && now - was.since >= PlayActs.length(was.act)) done(m, m, Kind.LEARNED);
            // Its own point, or the point of whoever it was playing with.
            if (m.act() == GameActs.HOPS) done(m, m, Kind.POINT);
            if (m.act() == GameActs.CLAPS && m.level().getNearestPlayer(m, LOSER) instanceof Player p) done(m, p, Kind.POINT);
            // It has said hello itself. Its owner has come home.
            if (was.act == LifeActs.GREET && m.mark() == Mark.LAUREL) claps(m);
            was.act = m.act();
            was.since = now - (long) m.into(0);
        }
        if (m.star() && !was.star || m.starLast() && !was.last) done(m, m, Kind.SUMMIT);
        was.star = m.star();
        was.last = m.starLast();
        if (m.mark() == Mark.LAUREL && m.owner != null && CLEVER.get(m.owner) instanceof Long at && now - at < JUST && Habits.owner(m) instanceof Player p && p.distanceTo(m) < OWNER) claps(m);
    }

    private static void claps(Makeshift m) {
        long now = m.level().getGameTime();
        if (m.notes.get(CLAPPED) instanceof Long at && now < at + CLAPS_AGAIN || !(Habits.owner(m) instanceof Player p)) return;
        m.notes.put(CLAPPED, now);
        m.notes.put(TO_CLAP, new Feat(p, now));
    }

    /** Somebody has done something well. Every laurel near hears of it, but for the one who did it. */
    static void done(Makeshift near, Entity who, Kind kind) {
        if (who instanceof Makeshift m && Crew.member(m)) return;
        long now = near.level().getGameTime();
        for (Makeshift o : near.level().getEntitiesOfClass(Makeshift.class, AABB.ofSize(who.position(), HEARS * 2, HEARS, HEARS * 2), o -> o != who && o.mark() == Mark.LAUREL && !Crew.member(o))) {
            if (kind == Kind.LEARNED) {
                if (o.notes.get(LEARNED) instanceof Long at && now < at + SELDOM) continue;
                o.notes.put(LEARNED, now);
            }
            o.notes.put(TO_CHEER, new Feat(who, now));
        }
    }
}
