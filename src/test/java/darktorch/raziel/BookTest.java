package darktorch.raziel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import darktorch.raziel.core.Book;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/** The packed Book itself: that it holds what it should, and that asking in plain words finds the right passage. */
class BookTest {
    private static Book book(String... mods) {
        try (var in = new InputStreamReader(Objects.requireNonNull(BookTest.class.getResourceAsStream("/darktorch_raziel/book.json")), StandardCharsets.UTF_8)) {
            return Book.read(in, List.of(mods)::contains);
        } catch (IOException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * Questions from the design prototype. The passages handed over with the player's own words must already hold the fact,
     * so he can answer even if he never thinks to search.
     */
    @TestFactory
    List<DynamicTest> theFirstSearchHoldsTheAnswer() {
        Book all = book("darktorch", "dominion");
        String[][] asked = {
                {"How much health does Abaddon have when two players fight it?", "HEALTH = 800", "HEALTH_PER_\\w+ = 400"},
                {"How long can a fight with Abaddon go on before it enrages?", "ENRAGE\\w* = "},
                {"What are my odds of getting the Eye of the Ophanim when Abaddon falls?", "0\\.3"},
                {"How much damage does Abaddon's Searing Gaze deal at the start of the fight?", "GAZE\\w* = 8"},
                {"What is the most damage a single blow can do to Abaddon?", "= 40"},
                {"How much health does a Watching Eye have?", "= 30"},
                {"What does the Eye of the Ophanim do?", "24 blocks"},
                {"How far does a Darkness Singularity swallow the light?", "24"},
                {"How often is a creeper a dark creeper?", "0\\.15|15%"},
                {"How do I corrupt a singularity on purpose?", "(?i)lightning rod|channeling"},
                {"How do I craft a dark torch?", "Recipe for dark torch: .*1 darkness matter, 1 torch"},
                {"How is a Micro Sun made?", "nether star"},
                {"How often does a dark sheep spawn a creeper?", "20.{1,12}35|400"},
                {"How long does a siege take to capture a cell in Dominion?", "(?i)\\bhour"},
                {"How much does a villager cut the price of land around it?", "2%"},
                {"At what points in its health does Abaddon change phase?", "ECLIPSE_AT = 0.65f.*JUDGEMENT_AT = 0.30f"},
                {"While Watching Eyes shield Abaddon, how much of my damage gets through?", "SHIELD_TAKEN = 0.25f"},
                {"How quickly does Abaddon heal when nobody is fighting it?", "0\\.005"},
                {"How hard does Sunfall hit in the Judgement phase?", "SUNFALL_DAMAGE = 12"},
                {"how do i make universal essence", "64"},
                {"recipe for abyssal lantern", "Recipe for abyssal lantern"},
                {"How much armour does Abaddon have?", "armor = 12"},
        };
        return java.util.Arrays.stream(asked).map(q -> DynamicTest.dynamicTest(q[0], () -> {
            String shown = Book.show(all.search(q[0], 5));
            for (int i = 1; i < q.length; i++) assertTrue(Pattern.compile(q[i]).matcher(shown).find(), q[i] + " not in\n" + shown);
        })).toList();
    }

    @Test
    void anAbsentModIsNotInTheBook() {
        Book alone = book("darktorch");
        assertFalse(alone.contents().contains("Pages on dominion"));
        assertTrue(alone.search("siege camp cell deed", 20).stream().allMatch(p -> p.mod().equals("darktorch")));
        assertTrue(book("darktorch", "dominion").size() > alone.size());
    }

    /** He is never given his own workings, costs or tests, so he can't be talked out of them. */
    @Test
    void itLeavesOutItsOwnWorkings() {
        Book all = book("darktorch", "dominion", "wrought");
        assertTrue(all.search("raziel oracle persona purse budget key gametest", 50).stream().noneMatch(p -> p.path().contains("raziel") || p.path().contains("gametest")));
    }

    /** Two creatures' cards under one name would have him give one's health for the other's, and push better pages down. */
    @Test
    void everyCreatureGoesByItsOwnName() {
        List<String> names = book("darktorch").search("attributes the game registers", 1000, p -> p.text().startsWith("The attributes the game registers")).stream()
                .map(Book.Passage::about).toList();
        assertTrue(names.containsAll(List.of("Dark Creeper", "Abaddon", "Watching Eye")), names.toString());
        assertEquals(names.stream().distinct().toList(), names);
    }

    @Test
    void readingOnStartsAtTheLine() {
        var on = book("darktorch").turnTo("Abaddon.java", 100);
        assertEquals(3, on.size());
        assertTrue(on.getFirst().from() <= 100 && on.getFirst().to() >= 100);
        assertTrue(book("darktorch").turnTo("NoSuch.java", 1).isEmpty());
    }
}
