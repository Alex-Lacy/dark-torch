package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CityPlanTest {
    private static final Hearts HEARTS = new AbyssMap(AbyssMap.abyssSeed(1)).hearts;

    /** Whatever size its Heart is, a city has room for its three trials, its treasury and one landmark, and nothing stands in anything else. */
    @Test
    void everyCityHasEverythingItNeeds() {
        Map<CityPlan.Type, Integer> all = new EnumMap<>(CityPlan.Type.class);
        for (int x = 0; x < 14; x++) for (int z = 0; z < 14; z++) {
            Hearts.Heart h = HEARTS.at(x, z);
            CityPlan plan = CityPlan.of(h);
            for (CityPlan.Lot l : plan.lots) all.merge(l.type(), 1, Integer::sum);
            for (int n = 0; n < 3; n++) {
                int court = n;
                assertEquals(1, plan.lots.stream().filter(l -> l.type() == CityPlan.Type.COURT && l.number() == court).count(), "court " + n + " of " + h);
                List<CityPlan.Statue> four = plan.statues.stream().filter(s -> s.court() == court).toList();
                assertEquals(4, four.size());
                assertTrue(four.stream().allMatch(s -> !h.alive() || s.wear() < 2), "a headless statue in a living court never wakes");
            }
            assertEquals(1, plan.lots.stream().filter(l -> l.type() == CityPlan.Type.TREASURY).count(), "treasury of " + h);
            assertEquals(1, plan.lots.stream().filter(l -> l.type().ordinal() >= CityPlan.Type.WHEEL.ordinal()).count(), "landmark of " + h);
            assertTrue(plan.lots.size() > 14, plan.lots.size() + " buildings in " + h);
            for (CityPlan.Lot a : plan.lots) for (CityPlan.Lot b : plan.lots)
                assertTrue(a == b || a.tier() != b.tier() || Math.abs(a.u() - b.u()) > a.hu() + b.hu() || Math.abs(a.v() - b.v()) > a.hv() + b.hv(), a + " stands in " + b);
        }
        System.out.println("In 196 cities: " + all);
    }
}
