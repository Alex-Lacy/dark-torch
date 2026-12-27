package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import darktorch.abyss.StarLife.Stage;
import org.junit.jupiter.api.Test;

class StarLifeTest {
    private final AbyssMap map = new AbyssMap(7);
    private final AbyssMap.Star star = map.stars(AbyssMap.CHOKMAH, -3000, Slabs.MIN_Y, -3000, 3000, Slabs.MAX_Y, 3000).getFirst();

    /** A time when it's so far into a stage. */
    private long when(Stage stage, int in) {
        StarLife.Now n = StarLife.now(map, star, 0);
        return Math.floorMod(stage.start() + in - (long) (n.stage().start() + n.in()), (long) StarLife.LIFE);
    }

    private StarLife.Now at(Stage stage, int in) {
        return StarLife.now(map, star, when(stage, in));
    }

    @Test
    void theStagesFollowOneAnother() {
        for (Stage s : Stage.values()) {
            assertTrue(at(s, 0).is(s) && at(s, s.length - 1).is(s), s + " isn't as long as it says");
            assertTrue(at(s, s.length).is(Stage.values()[(s.ordinal() + 1) % Stage.values().length]), s + " runs over");
        }
    }

    @Test
    void itSwellsAndFallsIn() {
        assertEquals(star.r(), StarLife.radius(star, at(Stage.STAR, 100)));
        double was = 0;
        for (int t = 0; t < Stage.SWELLING.length; t += 200) {
            double r = StarLife.radius(star, at(Stage.SWELLING, t));
            assertTrue(r >= was, "it shrank as it swelled");
            assertTrue(r - was < 6, "it jumped");
            was = r;
        }
        assertEquals(StarLife.GIANT, StarLife.radius(star, at(Stage.GIANT, 5)));
        assertTrue(StarLife.radius(star, at(Stage.COLLAPSE, 199)) < 1);
        for (Stage s : Stage.values()) for (int t = 0; t < s.length; t += Math.max(1, s.length / 50)) {
            StarLife.Now n = at(s, t);
            double[] lit = StarLife.light(star, n);
            assertTrue(lit[1] >= lit[0] && lit[1] <= StarLife.LIGHT, "it lights further than it's looked for");
            for (int d = 1; d < 140; d++) assertTrue(StarLife.light(lit, d) <= StarLife.light(lit, d - 1), "it's brighter further off");
        }
    }

    @Test
    void itOnlyPullsOnceItsDense() {
        assertEquals(0, StarLife.pull(at(Stage.STAR, 0), 10));
        assertEquals(0, StarLife.pull(at(Stage.GIANT, 0), 10));
        StarLife.Now n = at(Stage.NEUTRON, 2000);
        assertEquals(0.08, StarLife.pull(n, 16), 1e-6);
        assertTrue(StarLife.pull(n, 40) < 0.02 && StarLife.pull(n, 40) > 0, "you couldn't walk away from it");
        assertEquals(0, StarLife.pull(n, StarLife.PULL));
        assertEquals(0, StarLife.pull(at(Stage.INERT, Stage.INERT.length - 1), 10));
    }

    /** Whatever was built is taken if the star has been that big at any time, looked at or not. */
    @Test
    void itRemembersHowBigItWas() {
        long a = when(Stage.STAR, 100), life = StarLife.LIFE;
        assertEquals(star.r(), StarLife.most(map, star, a, a + 1000));
        assertEquals(StarLife.GIANT, StarLife.most(map, star, a, a + life));
        assertEquals(StarLife.GIANT, StarLife.most(map, star, a, a + 7 * life + 5));
        long b = when(Stage.NEUTRON, 100);
        assertTrue(StarLife.most(map, star, b, b + 1000) < 5);
        assertTrue(StarLife.most(map, star, b, b + Stage.NEUTRON.length + Stage.INERT.length + Stage.DUST.length + 1000) < 5, "it was never big in between");
        long c = when(Stage.SWELLING, 0);
        double half = StarLife.most(map, star, c, c + Stage.SWELLING.length / 2);
        assertTrue(half > 20 && half < 50);
    }

    @Test
    void itSaysWhenItWillReachAPlace() {
        long t = when(Stage.STAR, 0);
        for (double d = 5; d < 64; d += 7) {
            long left = StarLife.until(map, star, d, t);
            assertTrue(left > 0);
            assertTrue(StarLife.radius(star, StarLife.now(map, star, t + left + 20)) >= d - 0.01, "it isn't there when it said");
            assertTrue(StarLife.radius(star, StarLife.now(map, star, t + left - 200)) < d, "it was there before");
        }
        assertEquals(-1, StarLife.until(map, star, 65, t));
        assertEquals(0, StarLife.until(map, star, 50, when(Stage.GIANT, 10)));
        assertFalse(StarLife.burns(map, star.x() + 200, star.y(), star.z(), 4));
    }

    /** At any time most stars are at rest. */
    @Test
    void theyDontAllGoTogether() {
        int[] count = new int[Stage.values().length];
        for (AbyssMap.Star s : map.stars(AbyssMap.CHOKMAH, -6000, Slabs.MIN_Y, -6000, 6000, Slabs.MAX_Y, 6000)) count[StarLife.now(map, s, 1000).stage().ordinal()]++;
        int all = java.util.Arrays.stream(count).sum();
        System.out.println("stars by stage " + java.util.Arrays.toString(count));
        for (Stage s : Stage.values()) assertEquals(s.length / (double) StarLife.LIFE, count[s.ordinal()] / (double) all, 0.06, s + "");
    }
}
