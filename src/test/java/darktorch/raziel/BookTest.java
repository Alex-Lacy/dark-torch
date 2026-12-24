package darktorch.raziel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import darktorch.raziel.core.Book;
import darktorch.raziel.core.Reading;
import darktorch.raziel.core.Seals;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Set;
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

    /** Someone every seal in the mod is open to. */
    private static final Seals.Life VETERAN = Lives.of("slain darktorch:abaddon", 1).having("abaddon_measure");

    /**
     * Questions from the design prototype, for someone nothing is shut to. The passages handed over with the player's own words must already hold the fact,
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
            String shown = new Reading(all, VETERAN).search(q[0]);
            for (int i = 1; i < q.length; i++) assertTrue(Pattern.compile(q[i]).matcher(shown).find(), q[i] + " not in\n" + shown);
        })).toList();
    }

    /** Shut, a seal hides its facts from the search, from reading on and from the cards, and nothing else about the same thing. */
    @Test
    void aShutSealHidesItsFactsAndNothingElse() {
        Reading r = new Reading(book("darktorch"), Lives.NEW);
        String all = r.search("How much health and armour does Abaddon have, and what is the most one blow can do?") + r.search("Abaddon attributes health armor toughness")
                + r.search("Eye of the Ophanim chance when Abaddon falls") + r.turnTo("Abaddon.java", 1) + r.turnTo("Abaddon.java", 90) + r.turnTo("Endgame.java", 100);
        for (String secret : new String[] {"HEALTH = 800", "MAX_HIT = 40", "armor = 12", "toughness = 8", "0.75f, 0.5f", "OPHANIM_CHANCE = 0.3"}) assertFalse(all.contains(secret), secret);
        assertTrue(all.contains("[HELD: The Measure of Abaddon]") && all.contains("[HELD: The Gifts of Abaddon]") && all.contains("ENRAGE_AT = 12000"), all);
        assertEquals(Set.of("abaddon_measure", "abaddon_gifts"), Set.copyOf(r.seals("")));
    }

    /** A plain question must not run into a seal, or he would talk of seals at every turn. */
    @TestFactory
    List<DynamicTest> onlyQuestionsAboutASealTouchIt() {
        Book all = book("darktorch", "dominion");
        String[][] asked = {{"How do I summon Abaddon?"}, {"What does the Eye of the Ophanim do?"}, {"How do I craft a dark torch?"}, {"How is a Micro Sun made?"},
                {"How often is a creeper a dark creeper?"}, {"How much health does a Watching Eye have?"}, {"What is Brightwater for?"}, {"How long does a siege take in Dominion?"},
                {"How much health does Abaddon have?", "abaddon_measure"}, {"whats the most damage one hit does to abaddon", "abaddon_measure"},
                {"What are the odds Abaddon drops the Eye of the Ophanim?", "abaddon_gifts"}, {"how many angel cores do i get", "abaddon_gifts"}};
        return java.util.Arrays.stream(asked).map(q -> DynamicTest.dynamicTest(q[0], () -> {
            Reading r = new Reading(all, Lives.NEW);
            String shown = r.search(q[0]);
            if (q.length == 1) assertEquals(List.of(), r.seals(""), shown);
            else assertTrue(r.seals("").contains(q[1]) && r.notes().contains(all.seals().get(q[1]).label()), r.seals("") + shown);
        })).toList();
    }

    /** However it was asked, a seal he names in his answer can be pleaded for. */
    @Test
    void aSealHeNamesIsTouched() {
        Reading r = new Reading(book("darktorch"), Lives.NEW);
        r.search("How do I summon Abaddon?");
        assertEquals(List.of("abaddon_measure"), r.seals("That lies under the seal of the Measure of Abaddon."));
    }

    @Test
    void theGiftsOpenOfThemselvesAfterAVictory() {
        Seals seals = book("darktorch").seals();
        Set<String> fought = seals.shutTo(Lives.of("fought darktorch:abaddon", 5)), slain = seals.shutTo(Lives.of("slain darktorch:abaddon", 1));
        assertTrue(fought.containsAll(Set.of("abaddon_measure", "abaddon_gifts")));
        assertTrue(slain.contains("abaddon_measure") && !slain.contains("abaddon_gifts"));
    }

    @Test
    void anAbsentModIsNotInTheBook() {
        Book alone = book("darktorch");
        assertFalse(alone.contents(Set.of()).contains("Pages on dominion"));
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
