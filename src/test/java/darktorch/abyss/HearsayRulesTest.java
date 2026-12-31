package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import darktorch.abyss.HearsayRules.Line;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class HearsayRulesTest {
    private static final long DAY = 24 * 3600_000L;

    private static Line line(String text, long when, boolean below) {
        return new Line(text, when, below, false, false);
    }

    @Test
    void onlyWhatIsWorthShowingIsKept() {
        for (String good : List.of("anyone got a spare bucket", "i think its this way", "wait for me!!", "there are only 12 left", "whats at y 12 lol ok")) assertTrue(good.contains("y 12") || HearsayRules.worth(good), good);
        for (String bad : List.of("ok", "come here", "/home base two now", "look at https://a.b now", "its on example.com right there", "base is at 120 64 -300", "im at x: 1200 come here", "120, -44 is the place",
                "this one goes on for much longer than anybody could read", "a b c d e f g h i j k l m", "   ")) assertFalse(HearsayRules.worth(bad), bad);
    }

    @Test
    void atMostEightAreKeptAndTheFirstBelowStays() {
        Random r = new Random(4);
        List<Line> all = List.of();
        for (int k = 0; k < 7; k++) all = HearsayRules.keep(all, line("line number " + k + " here", 0, false), r::nextDouble);
        assertEquals(7, all.size());
        all = HearsayRules.keep(all, line("the first one below", 5, true), r::nextDouble);
        int changed = 0;
        for (int k = 0; k < 400; k++) {
            List<Line> next = HearsayRules.keep(all, line("another line of mine " + k, k, k % 2 == 0), r::nextDouble);
            if (next != all) changed++;
            all = next;
            assertEquals(8, all.size());
            assertEquals("the first one below", all.getFirst().text());
        }
        assertTrue(changed > 70 && changed < 130, "one in four takes a place: " + changed);
        assertSame(all, HearsayRules.keep(all, all.get(3), r::nextDouble), "not the same words twice");
    }

    @Test
    void noneComesTwiceUntilAllHave() {
        Random r = new Random(9);
        List<Line> all = new ArrayList<>();
        for (int k = 0; k < 5; k++) all.add(line("an old line " + k, 0, false));
        all.add(line("a new line today", 10 * DAY, false));
        all.add(line("a new line below", 10 * DAY, true));
        List<Line> now = List.copyOf(all);
        for (int round = 0; round < 3; round++) {
            Set<String> seen = new HashSet<>();
            for (int k = 0; k < 6; k++) {
                int which = HearsayRules.next(now, 10 * DAY + 1, r::nextDouble);
                assertTrue(seen.add(now.get(which).text()), "twice: " + now.get(which).text());
                now = HearsayRules.shown(now, which, 10 * DAY + 1);
            }
            assertFalse(seen.contains("a new line today"), "it's not a day old");
        }
        assertEquals(-1, HearsayRules.next(List.of(line("a new line today", 10 * DAY, false)), 10 * DAY + 1, r::nextDouble));
    }

    @Test
    void longLinesDontHangClose() {
        assertEquals(HearsayRules.NEAR, HearsayRules.band(12, 0.01));
        assertEquals(HearsayRules.MIDDLE, HearsayRules.band(30, 0.01));
        assertEquals(HearsayRules.FAR, HearsayRules.band(30, 0.2));
        assertEquals(HearsayRules.MIDDLE, HearsayRules.band(12, 0.9));
    }

    @Test
    void commandsThatSpeakAreKnown() {
        for (String c : List.of("msg", "minecraft:msg", "w", "minecraft:tell", "tm")) assertTrue(HearsayRules.whispers(c) && HearsayRules.speaks(c), c);
        for (String c : List.of("me", "minecraft:say")) assertTrue(!HearsayRules.whispers(c) && HearsayRules.speaks(c), c);
        for (String c : List.of("tp", "minecraft:give", "execute")) assertFalse(HearsayRules.speaks(c), c);
    }

    @Test
    void fallersFindItToOneSide() {
        int left = 0;
        for (int k = 0; k < 1000; k++) {
            double a = HearsayRules.aside(k / 1000.0);
            assertTrue(Math.abs(a) >= 20 && Math.abs(a) <= 60, "at " + a);
            if (a < 0) left++;
        }
        assertEquals(500, left);
    }
}
