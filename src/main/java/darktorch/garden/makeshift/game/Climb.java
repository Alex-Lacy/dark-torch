package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.doing.Doing;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * What the Ladder wants: up. With others about, onto whichever of them is standing still, and onto whoever is standing on that one. On its way
 * each belly it steps on does something about it. Alone, the highest place near home that its feet can get it to.
 */
public final class Climb implements Doing {
    /** Notes: the stack it's going for, that it is to start now, and the time before which it won't go looking for a high place again. */
    public static final String ON = "climb.on", NOW = "climb.now", PERCHED = "climb.perched";

    private static final double SEES = 10, REACHES = 1.15, HELPED = 1.8;
    /** Ticks it hops from one to the next, and stands before the next hop. */
    private static final int HOP = 9, REST = 4;
    private static final double HIGH = 0.4, BOINGED = 1.1;
    private static final int LONGEST = 500, TRIES = 3;
    /** How far it looks for a high place, how many it tries, and how long it stays there. */
    private static final int LOOKS = 9, PLACES = 5, STAYS = 160, PERCHES = 700;

    private enum Now { GOING, HOPPING, RESTING, HANGING_ON, WALKING_UP, PERCHED, OVER }

    private Now now = Now.OVER;
    private @Nullable Stack stack;
    private @Nullable Vec3 high;
    private Vec3 from = Vec3.ZERO;
    /** The one it is hopping onto, or has. */
    private int step;
    private int t, slips;
    private double hop = HIGH;

    @Override
    public boolean wants(Makeshift m) {
        if (Stack.of(m) != null || Stack.fallen(m) || Heads.playing(m) || m.block(Makeshift.FEET) == null) return false;
        long time = m.level().getGameTime();
        boolean told = m.notes.containsKey(NOW);
        if (!told && m.notes.get(Stack.NEXT) instanceof Long next && time < next) return false;
        stack = m.notes.get(Crew.KEPT) instanceof Crew c ? c.turn(m) : choose(m);
        high = null;
        if (stack != null) return true;
        if (Crew.member(m) || m.stays && !told || m.notes.get(PERCHED) instanceof Long next && time < next) return false;
        // Looking takes a moment's thought, so not often.
        m.notes.put(PERCHED, time + 200);
        high = highest(m);
        return high != null;
    }

    /** The tallest stack that has room, or else the nearest makeshift that is standing still. */
    private static @Nullable Stack choose(Makeshift m) {
        Stack best = null;
        for (Stack s : Stack.ALL) {
            if (s.level != m.level() || s.crew != null || s.over() || s.parading() || s.size() + s.coming.size() >= Stack.MOST) continue;
            if (s.members.getFirst().distanceTo(m) > SEES || Math.abs(s.members.getFirst().getY() - m.getY()) > 2) continue;
            if (best == null || s.size() > best.size()) best = s;
        }
        if (best != null) return best;
        Makeshift near = null;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, AABB.ofSize(m.position(), SEES * 2, 4, SEES * 2)))
            if (o != m && still(o) && (near == null || o.distanceTo(m) < near.distanceTo(m))) near = o;
        return near == null ? null : new Stack(near);
    }

    private static boolean still(Makeshift o) {
        return o.onGround() && !o.isInWater() && !o.headOut() && !Heads.playing(o) && Stack.of(o) == null && !Stack.fallen(o) && !o.notes.containsKey(ON) && !Crew.member(o)
                && o.sent == null && !o.walk().going(o) && o.getDeltaMovement().horizontalDistanceSqr() < 1e-4 && o.block(Makeshift.FEET) != null;
    }

    @Override
    public void start(Makeshift m) {
        m.notes.remove(NOW);
        t = 0;
        if (stack != null) {
            m.notes.put(ON, stack);
            stack.coming.add(m);
            now = Now.GOING;
            m.walk().go(m, stack.members.getFirst().position());
        } else {
            now = Now.WALKING_UP;
            m.walk().go(m, high);
        }
    }

    @Override
    public boolean holds() {
        return stack != null;
    }

    @Override
    public boolean done(Makeshift m, int ticks) {
        return now == Now.OVER;
    }

    @Override
    public void stop(Makeshift m) {
        m.walk().halt(m);
        m.notes.remove(ON);
        if (stack != null) {
            stack.coming.remove(m);
            if (stack.climber == m) stack.climber = null;
        }
        if (Stack.of(m) == null) m.setNoGravity(false);
        if (m.act() == GameActs.CLIMB || m.act() == GameActs.PERCH) m.act(Acts.NONE);
        stack = null;
        now = Now.OVER;
    }

    private void giveUp(Makeshift m, int ticks) {
        m.notes.put(Stack.NEXT, m.level().getGameTime() + ticks);
        now = Now.OVER;
    }

    @Override
    public void tick(Makeshift m, int ticks) {
        t++;
        if (stack != null && (stack.over() || stack.members.isEmpty())) {
            giveUp(m, now == Now.HANGING_ON ? 200 : 100);
            return;
        }
        switch (now) {
            case GOING -> going(m);
            case HOPPING -> hopping(m);
            case RESTING -> {
                still(m, onto(step));
                if (t >= REST) next(m);
            }
            case HANGING_ON -> still(m, onto(step));
            case WALKING_UP -> {
                if (!m.walk().going(m)) {
                    if (m.position().distanceTo(high) > 1.8) {
                        now = Now.OVER;
                        return;
                    }
                    m.act(GameActs.PERCH);
                    m.notes.put(PERCHED, m.level().getGameTime() + PERCHES);
                    now = Now.PERCHED;
                    t = 0;
                } else if (t > LONGEST) now = Now.OVER;
            }
            case PERCHED -> {
                if (t > STAYS) now = Now.OVER;
            }
            case OVER -> {}
        }
    }

    // ---- Up the others ----

    private void going(Makeshift m) {
        Makeshift bottom = stack.members.getFirst();
        double off = m.position().subtract(bottom.position()).horizontalDistance(), up = Math.abs(m.getY() - bottom.getY());
        // Some feet can't be so exact about where they stop.
        boolean near = up < 1.3 && (off < REACHES || off < HELPED && !m.walk().going(m));
        if (near) {
            m.walk().halt(m);
            if (stack.climber != null || stack.parading() || m.notes.get(Crew.KEPT) instanceof Crew c && !c.next(m)) return;
            stack.climber = m;
            step = -1;
            from = m.position();
            m.act(GameActs.CLIMB);
            hopTo(m, 0, HIGH);
            return;
        }
        if (t % 12 == 0 && !m.walk().going(m)) m.walk().go(m, bottom.position());
        if (t > LONGEST) giveUp(m, 200);
    }

    private Vec3 onto(int i) {
        return i < 0 ? from : stack.on(Math.min(i, stack.size() - 1));
    }

    private void hopTo(Makeshift m, int i, double high) {
        from = m.position();
        step = i;
        hop = high;
        now = Now.HOPPING;
        t = 0;
    }

    private void still(Makeshift m, Vec3 at) {
        m.setNoGravity(true);
        m.setDeltaMovement(Vec3.ZERO);
        m.fallDistance = 0;
        m.setPos(at);
    }

    private void hopping(Makeshift m) {
        int ticks = HOP + (hop > HIGH ? 5 : 0);
        float p = Math.min(1, t / (float) ticks);
        Vec3 to = onto(step), at = from.lerp(to, p);
        still(m, at.add(0, hop * 4 * p * (1 - p), 0));
        Makeshift bottom = stack.members.getFirst();
        float yaw = Mth.approachDegrees(m.getYRot(), bottom.getYRot(), 20);
        m.setYRot(yaw);
        m.yBodyRot = m.yHeadRot = yaw;
        if (p >= 1) arrived(m);
    }

    /** It has come down on one. What that one makes of it is up to its belly. */
    private void arrived(Makeshift m) {
        int on = Math.min(step, stack.size() - 1);
        Makeshift under = stack.members.get(on);
        Stack.sound(under, Stack.SoundKind.HITS, 1);
        boolean friend = Stack.friends(m, under), top = on == stack.size() - 1;
        switch (StackRules.answer(StackRules.Built.of(under), StackRules.Built.of(m), stack.size() - on, friend)) {
            case BOINGS -> {
                under.act(GameActs.BOING);
                // Past the next one, onto the one after. With nobody there, up and down again, with a bump.
                if (hop == BOINGED && top) {
                    join(m);
                    return;
                }
                if (top) stack.shake(1, 30, under);
                hopTo(m, top ? on : Math.min(on + 2, stack.size() - 1), BOINGED);
                m.act(GameActs.CLIMB);
                return;
            }
            case SNEEZES -> stack.sneeze(under);
            case FALLS_APART -> {
                // It is one too many. That shows, and then down they all come.
                stack.fails(under);
                now = Now.HANGING_ON;
                return;
            }
            case SLIDES -> {
                off(m, under);
                return;
            }
            case DROPS -> {
                Vec3 at = under.position();
                stack.level.sendParticles(net.minecraft.core.particles.ParticleTypes.SQUID_INK, at.x, at.y + 0.8, at.z, 12, 0.25, 0.3, 0.25, 0.02);
                if (on == 0) off(m, under);
                else {
                    stack.climber = null;
                    stack.add(m, on);
                    now = Now.OVER;
                }
                return;
            }
            case STEADY -> {}
        }
        now = Now.RESTING;
        t = 0;
    }

    private void next(Makeshift m) {
        if (step >= stack.size() - 1) join(m);
        else {
            m.act(GameActs.CLIMB);
            hopTo(m, step + 1, HIGH);
        }
    }

    private void join(Makeshift m) {
        stack.climber = null;
        stack.add(m, stack.size());
        now = Now.OVER;
    }

    /** Off the side, and back to try again, but not for ever. */
    private void off(Makeshift m, Makeshift under) {
        Vec3 way = Vec3.directionFromRotation(0, under.getYRot() + (m.getRandom().nextBoolean() ? 90 : -90)).scale(0.17);
        stack.climber = null;
        m.setNoGravity(false);
        m.setDeltaMovement(way.x, 0.08, way.z);
        slips++;
        boolean enough = slips % TRIES == 0;
        m.notes.put(Stack.FALLEN, new Stack.Fall(java.util.Set.of(m, under), m.level().getGameTime() + GameActs.TUMBLES, way.normalize()));
        m.act(GameActs.TUMBLE);
        giveUp(m, enough ? 1200 : 80);
    }

    // ---- Alone ----

    /** The highest place round home that its feet can find a way to, if that's higher than where it is. */
    private static @Nullable Vec3 highest(Makeshift m) {
        // Feet that can't get up a step have no use for a high place.
        if (m.walk().climbs < 0.5f) return null;
        Vec3 home = m.home == null ? m.position() : m.home;
        BlockPos at = BlockPos.containing(home);
        List<BlockPos> tops = new ArrayList<>();
        for (int x = -LOOKS; x <= LOOKS; x++) for (int z = -LOOKS; z <= LOOKS; z++) {
            int y = m.level().getHeight(Heightmap.Types.MOTION_BLOCKING, at.getX() + x, at.getZ() + z);
            if (y > m.getY() + 0.9 && y < m.getY() + 12) tops.add(new BlockPos(at.getX() + x, y, at.getZ() + z));
        }
        tops.sort(Comparator.<BlockPos>comparingInt(p -> -p.getY()).thenComparingDouble(p -> p.distToCenterSqr(m.position())));
        // The nearest of each height. If it can't get all the way to one, as far up as it does get may be higher than it would have found.
        Vec3 best = null;
        int height = Integer.MAX_VALUE, tried = 0;
        for (BlockPos top : tops) {
            if (top.getY() == height) continue;
            height = top.getY();
            if (best != null && best.y >= height || ++tried > PLACES) break;
            Path p = m.getNavigation().createPath(top, 0);
            if (p == null || p.getEndNode() == null) continue;
            BlockPos end = p.getEndNode().asBlockPos();
            if (end.getY() > m.getY() + 0.9 && (best == null || end.getY() > best.y)) best = Vec3.atBottomCenterOf(end);
        }
        return best;
    }
}
