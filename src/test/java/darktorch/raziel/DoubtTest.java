package darktorch.raziel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import darktorch.raziel.core.Doubt;
import java.util.List;
import org.junit.jupiter.api.Test;

/** What the machine's screen colours, because it could be a lie. */
class DoubtTest {
    private static final Doubt DOUBT = new Doubt(List.of("Torch", "Dark Torch", "Bottle o' Enchanting", "Glowstone Dust", "Compass", "Air", "Berry"));

    @Test
    void findsNamesAndNumbers() {
        assertEquals(List.of("DARK TORCH", "ONE", "30%", "1,000", "2.5"), DOUBT.in("DARK TORCH: ONE IN 30%, 1,000 OR 2.5."));
        assertEquals(List.of("TORCHES", "DARK TORCHES", "COMPASS", "BERRIES"), DOUBT.in("TORCHES, NOT DARK TORCHES. A COMPASS. BERRIES."));
        assertEquals(List.of("TORCH"), DOUBT.in("THE TORCH'S FLAME IN THE AIR"));
        assertEquals(List.of("BOTTLE O' ENCHANTING"), DOUBT.in("BOTTLE O' ENCHANTING"));
    }

    @Test
    void leavesOrdinaryWordsAlone() {
        assertEquals(List.of(), DOUBT.in("NO RECORD. NONE OF THE STONES ARE TORCHED."));
    }
}
