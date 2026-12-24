package darktorch.raziel;

import darktorch.raziel.core.Seals;
import java.util.HashMap;
import java.util.Map;

/** Made-up players for tests. */
final class Lives {
    private Lives() {}

    /** Someone who has done nothing. */
    static final Seals.Life NEW = of();

    /** By deed and thing, then how often: "fought darktorch:abaddon", 2. */
    static Seals.Life of(Object... deedThenTimes) {
        Map<Object, Object> did = new HashMap<>();
        for (int i = 0; i < deedThenTimes.length; i += 2) did.put(deedThenTimes[i], deedThenTimes[i + 1]);
        return new Seals.Life() {
            @Override
            public int times(String deed, String thing) {
                return (int) did.getOrDefault(deed + " " + thing, 0);
            }

            @Override
            public boolean broke(String seal) {
                return false;
            }
        };
    }
}
