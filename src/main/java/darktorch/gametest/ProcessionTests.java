package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;

import darktorch.abyss.AbyssMap;
import darktorch.fight.Rim;
import darktorch.fight.Track;
import darktorch.fight.Track.At;
import java.util.List;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;

/** The Procession: what it runs along, how it lies on it, and its fight. */
final class ProcessionTests {
    private ProcessionTests() {}

    private static final AbyssMap MAP = new AbyssMap(AbyssMap.abyssSeed(1));
    private static final List<AbyssMap.Island> ALL = MAP.islands(AbyssMap.GEVURAH, -400, -400, 400, 400, 400, 600);

    /** Every shape of island has an edge to run round, on its ground and not in it. */
    static void edges(GameTestHelper helper) {
        int none = 0, bad = 0, all = 0;
        StringBuilder which = new StringBuilder();
        for (AbyssMap.Island i : ALL) {
            Rim r = Rim.of(i);
            if (r == null) {
                none++;
                continue;
            }
            check(helper, r.length() > 60 && r.length() < 900, i + " is " + r.length() + " round");
            double buried = 0, off = 0;
            List<At> lip = Track.even(r.run(0, Rim.LIP, r.length(), Rim.LIP, 1), 4);
            for (At a : lip) {
                int[] c = AbyssMap.column(i, a.pos().x, a.pos().z);
                if (c != null && a.pos().y < c[0] - 1.5) buried++;
                if (c == null) off++;
                check(helper, a.up().y > 0.4, "the lip faces up");
            }
            for (int k = 1; k < lip.size(); k++) check(helper, lip.get(k).pos().distanceTo(lip.get(k - 1).pos()) < 1.4, "no jumps");
            all++;
            if (buried / lip.size() > 0.15 || off / lip.size() > 0.35) {
                bad++;
                which.append(String.format(" %s %.2f %.2f;", i.form(), buried / lip.size(), off / lip.size()));
            }
        }
        check(helper, none < ALL.size() * 0.04, none + " of " + ALL.size() + " have none");
        check(helper, bad < all * 0.06, bad + " of " + all + " are bad:" + which);
        helper.succeed();
    }

    /** There's a way off nearly all of them. */
    static void crossings(GameTestHelper helper) {
        int can = 0, asked = 0;
        for (AbyssMap.Island i : ALL.subList(0, 30)) {
            Rim r = Rim.of(i);
            if (r == null) continue;
            asked++;
            List<AbyssMap.Island> about = MAP.islands(AbyssMap.GEVURAH, i.x() - 200, i.z() - 200, i.x() + 200, i.z() + 200, i.y() - 80, i.y() + 80);
            for (AbyssMap.Island o : about) {
                if (o.hash() == i.hash() || Math.hypot(o.x() - i.x(), o.z() - i.z()) > i.r() + o.r() + 45) continue;
                Rim s = Rim.of(o);
                if (s == null || r.to(s, about, 45) == null) continue;
                can++;
                break;
            }
        }
        check(helper, can >= asked * 0.9, can + " of " + asked);
        helper.succeed();
    }

    /** What's in the air goes from where it's held to its end, in one piece with the rest. */
    static void loose(GameTestHelper helper) {
        Track t = new Track();
        t.put(0, java.util.stream.IntStream.range(0, 200).mapToObj(k -> new At(new Vec3(k, 60, 0), new Vec3(0, -1, 0))).toList());
        for (double l : new double[] {40, -24}) for (double out : new double[] {0, 0.3, 1}) {
            At[] b = t.body(150, 41, 2, new Track.Loose(l, new Vec3(l > 0 ? -25 : 15, -24, 0), out));
            for (int k = 1; k < b.length; k++) {
                double d = b[k].pos().distanceTo(b[k - 1].pos());
                check(helper, d > 0.7 && d < 3.2, l + " " + out + " joint " + k + " is " + d);
            }
            if (out == 1) check(helper, Math.abs(b[l > 0 ? 0 : 40].pos().y - 36) < 0.01, "its end is where it should be");
        }
        helper.succeed();
    }
}
