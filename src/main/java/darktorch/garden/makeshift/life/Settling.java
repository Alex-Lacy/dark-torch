package darktorch.garden.makeshift.life;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.doing.Doing;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** How it goes to sleep, whatever for: over to its best friend, if they are asleep close by, then turned to its owner, a small hop, and down. Beside a friend, each leans on the other. */
public abstract class Settling implements Doing {
    /** Blocks: how near a sleeping friend must be to be lain down beside, how far apart two that lean on each other stand, and the most they can be and still reach. */
    public static final double NEAR = 2, CLOSE = 0.95, REACH = 1.15;
    /** How much of the way it leaves for its hop, and how much higher or lower than its friend it can be. */
    private static final double HOPS = 0.45, LEVEL = 0.4;
    /** It walks over for no longer than this. */
    private static final int LONGEST = 80;
    /** Ticks into settling down: it turns to its owner until it hops, and it is down again. Each as its pose has it. */
    private static final int HOP = 8, DOWN = 13;
    private static final float TURNS = 25;

    private boolean down;

    /** It has just lain down. */
    void lies(Makeshift m) {}

    @Override
    public int leadsTo() {
        return LifeActs.SLEEP;
    }

    @Override
    public void start(Makeshift m) {
        m.walk().halt(m);
        down = false;
    }

    @Override
    public void tick(Makeshift m, int t) {
        if (m.act() == LifeActs.SLEEP || Living.busy(m) || down && (m.act() >= LifeActs.STACK || Living.of(m).fresh(m))) return;
        Makeshift by = down || m.sits() ? null : friend(m);
        if (by != null && t < LONGEST && apart(m, by) > CLOSE + HOPS) {
            if (t % 10 == 0) m.walk().go(m, by.position());
            return;
        }
        m.walk().halt(m);
        m.act(LifeActs.SLEEP);
        if (!down) lies(m);
        down = true;
    }

    private static double apart(Makeshift a, Makeshift b) {
        return a.position().subtract(b.position()).horizontalDistance();
    }

    /** The nearest one asleep close by that it is best friends with. */
    private static @Nullable Makeshift friend(Makeshift m) {
        if (m.record == null) return null;
        Record mine = Records.of(m);
        Makeshift best = null;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(NEAR))) {
            if (o == m || o.record == null || o.act() != LifeActs.SLEEP || apart(m, o) > NEAR || Math.abs(o.getY() - m.getY()) > LEVEL) continue;
            if (!o.record.equals(mine.bestFriend()) && !mine.id.equals(Records.of(o).bestFriend())) continue;
            if (best == null || apart(m, o) < apart(m, best)) best = o;
        }
        return best;
    }

    /** Every tick, for every makeshift. */
    public static void tick(Makeshift m) {
        if (m.act() != LifeActs.SLEEP) {
            if (m.against() != 0) m.against(0);
            return;
        }
        float into = m.into(0);
        if (into < HOP) {
            ServerPlayer p = Living.owner(m);
            // One that was told to sit keeps to its place, and to the way it faces.
            if (p != null && !m.sits()) Living.turn(m, p.position(), TURNS);
        } else if (into < DOWN) hop(m, DOWN - (int) into);
        else if (m.tickCount % 5 == 0) {
            Makeshift by = friend(m);
            int who = by == null || apart(m, by) > REACH ? 0 : by.getId();
            if (m.against() != who) m.against(who);
        }
    }

    /** The last of the way, in its hop. Of two that lie down together only the later goes, and one that was told to sit stays put. */
    private static void hop(Makeshift m, int left) {
        Makeshift by = m.sits() ? null : friend(m);
        if (by == null || by.into(0) < m.into(0) || by.into(0) == m.into(0) && by.getId() > m.getId()) return;
        Vec3 way = by.position().subtract(m.position()).multiply(1, 0, 1);
        double far = way.length() - CLOSE;
        if (way.length() < 0.05 || Math.abs(far) < 0.02) return;
        Vec3 step = way.normalize().scale(far / left);
        AABB there = m.getBoundingBox().move(step);
        // Not into a wall, nor off an edge.
        if (m.level().noCollision(m, there) && !m.level().noCollision(m, there.move(0, -0.3, 0))) m.move(MoverType.SELF, step);
    }
}
