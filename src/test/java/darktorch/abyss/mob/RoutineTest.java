package darktorch.abyss.mob;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class RoutineTest {
    @Test
    void nothingComesThreeTimesRunning() {
        Routine<String> r = new Routine<>();
        Random random = new Random(4);
        String one = "", two = "";
        for (int k = 0; k < 500; k++) {
            String next = r.may("cut", 20).may("lunge", 1).next(random::nextDouble, "cut");
            assertTrue(!next.equals(one) || !next.equals(two), "three of " + next);
            two = one;
            one = next;
        }
    }

    @Test
    void aHarderOneWaitsForThePlainOne() {
        Routine<String> r = new Routine<>();
        Random random = new Random(5);
        for (int k = 0; k < 50; k++) assertNotEquals("feint", r.may("cut", 1).may("lunge", 1).may("feint", 50, "lunge").next(random::nextDouble, "cut"));
        r.met("lunge");
        Map<String, Integer> n = new HashMap<>();
        for (int k = 0; k < 90; k++) n.merge(r.may("cut", 1).may("lunge", 1).may("feint", 5, "lunge").next(random::nextDouble, "cut"), 1, Integer::sum);
        assertTrue(n.get("feint") > 40, "" + n);
        assertTrue(n.get("cut") > 0 && n.get("lunge") > 0, "never only one thing it can do: " + n);
    }

    @Test
    void itAlwaysDoesSomething() {
        assertEquals("cut", new Routine<String>().next(() -> 0.5, "cut"));
    }
}
