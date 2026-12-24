package darktorch.raziel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import darktorch.gametest.FakeClaude;
import darktorch.raziel.core.Book;
import darktorch.claude.Claude;
import darktorch.raziel.core.Doubt;
import darktorch.raziel.core.Reckoner;
import darktorch.raziel.core.Reckoner.Chances;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.DoubleSupplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The machine with no Book in it: when it lies, and what it can never let slip. The dice are loaded. */
class ReckonerTest {
    private static final String HAIKU = "claude-haiku-5-5", LIE = "KING: 9000 HEALTH.";
    private static final Chances USUAL = new Chances(0.1, 0.33, 0.5, 1);
    private static final String LIST = """
            {"passages": [
              {"kind": "wiki", "mod": "darktorch", "path": "wiki/lamp.md", "from": 1, "to": 1, "text": "The lamp wants coal for fuel.", "about": "", "held": {}},
              {"kind": "code", "mod": "darktorch", "path": "Moth.java", "from": 1, "to": 1, "text": "moth wing speed is 0.4", "about": "", "held": {}},
              {"kind": "code", "mod": "darktorch", "path": "King.java", "from": 1, "to": 2, "text": "the king wakes at dusk\\nking HEALTH = 800", "about": "", "held": {"king": [1]}},
              {"kind": "code", "mod": "darktorch", "path": "Queen.java", "from": 1, "to": 2, "text": "the queen wakes at dawn\\nqueen HEALTH = 650", "about": "", "held": {"queen": [1]}},
              {"kind": "wiki", "mod": "darktorch", "path": "wiki/rite.md", "from": 1, "to": 2, "text": "The rite gives a crown.\\nBurn the vessel at noon.", "about": "", "held": {"rite": [1]}}],
             "contents": {"darktorch": [["Lamp", []]]},
             "list": [
              {"id": "king", "kind": "seal", "label": "The Measure of the King", "about": "test:king", "keywords": [["king", "health"]], "summary": "s", "revelation": "It holds 800.", "values": ["\\\\b800\\\\b"]%s},
              {"id": "queen", "kind": "seal", "label": "The Measure of the Queen", "about": "test:queen", "keywords": [["queen", "health"]], "summary": "s", "revelation": "It holds 650.", "values": ["\\\\b650\\\\b"]},
              {"id": "rite", "kind": "path", "label": "The Rite", "keywords": [["crown", "how"]], "plain_when": ["done(rite)"]%s, "rungs": [
                {"when": ["seen(rite)"], "hint": "It wants what you carry."}, {"when": ["tried(rite)"], "hint": "The hour matters."}]}]}""";
    private static final String SAYS = ", \"machine_says\": \"" + LIE + "\"";
    private static final Book BOOK = read(SAYS, "");

    private static Book read(String king, String rite) {
        return Book.read(new StringReader(LIST.formatted(king, rite)), m -> true);
    }

    private FakeClaude fake;
    private Claude claude;
    private final List<String> billed = new ArrayList<>();

    @BeforeEach
    void start() throws Exception {
        fake = new FakeClaude(0);
        claude = new Claude(fake.url(), "test");
    }

    @AfterEach
    void stop() {
        claude.close();
        fake.close();
        assertEquals(List.of(), fake.refused, "requests the real API would refuse");
    }

    private Reckoner.Told ask(String text, double roll) throws Exception {
        return ask(text, () -> roll, USUAL);
    }

    private Reckoner.Told ask(String text, DoubleSupplier dice, Chances chances) throws Exception {
        return new Reckoner(claude, BOOK, "persona", HAIKU, chances, dice, new Doubt(List.of("Coal", "Moth", "Watching Eye"))).ask(text, "Mara has done nothing.", (m, u) -> billed.add(m));
    }

    private String sent() {
        return fake.accepted.getLast().toString();
    }

    @Test
    void sortsQuestionsByHowSecretTheAnswerIs() throws Exception {
        assertTrue(ask("what fuel does the lamp want", 0.5).roll().startsWith("ordinary, rolled 0.50 against 0.10: clean"));
        assertTrue(ask("moth wing speed", 0.5).roll().startsWith("hidden, rolled 0.50 against 0.33: clean"));
        assertTrue(ask("how do I get the crown", 0.49).roll().startsWith("hinted, rolled 0.49 against 0.50: corrupt"));
        assertTrue(ask("king health", 0.99).roll().startsWith("sealed, rolled 0.99 against 1.00: corrupt"));
    }

    @Test
    void aSealBesideTheQuestionIsNotOnIt() throws Exception {
        fake.script.add(FakeClaude.Line.of("king wake", null, "OPEN. RECORD FOUND. IT WAKES AT DUSK."));
        Reckoner.Told t = ask("when does the king wake in good health", 0.5);
        assertEquals("RECORD FOUND. IT WAKES AT DUSK.", t.text(), "the designer's lie about its health wasn't asked for");
        assertTrue(t.roll().startsWith("beside a seal, rolled 0.50 against 0.33: clean"), t.roll());
        int before = fake.accepted.size();
        t = ask("when does the king wake in good health", 0.1);
        assertTrue(t.roll().endsWith("corrupt"), t.roll());
        assertEquals(before + 2, fake.accepted.size());
        String sent = fake.accepted.getLast().toString();
        assertTrue(sent.contains("This answer is CORRUPT") && !sent.contains("800"), "asked again for a lie, and still not shown what is sealed");
    }

    @Test
    void isToldToSpoilOneFactOnlyWhenTheRollSaysSo() throws Exception {
        ask("moth wing speed", 0.32);
        assertTrue(sent().contains("This answer is CORRUPT") && sent().contains("0.4"), sent());
        ask("moth wing speed", 0.34);
        assertTrue(sent().contains("This answer is CLEAN") && !sent().contains("This answer is CORRUPT"), sent());
    }

    @Test
    void aWrittenLieIsPrintedWordForWord() throws Exception {
        fake.script.add(FakeClaude.Line.of("king health", null, "NOTHING."));
        assertEquals("RECORD FOUND. " + LIE, ask("king health", 0.99).text());
        assertFalse(sent().contains("800") || sent().contains("9000") || sent().contains("The Measure of"), sent());
        assertTrue(sent().contains("[CORRUPT]"), sent());
        fake.script.addFirst(FakeClaude.Line.of("dusk", null, "RECORD FOUND. IT WAKES AT DUSK."));
        assertEquals("RECORD FOUND. IT WAKES AT DUSK.\nRECORD FOUND. " + LIE, ask("king health, and does it wake at dusk", 0).text());
    }

    /** "And with four?" shares its only words with what lies under a seal, but asks nothing about it. */
    @Test
    void noLieGoesUnderAQuestionWithNoSubject() throws Exception {
        fake.script.add(FakeClaude.Line.of("and 800", null, Reckoner.INCOMPLETE));
        Reckoner.Told told = ask("and 800?", 0.99);
        assertEquals(Reckoner.INCOMPLETE, told.text());
        assertTrue(told.roll().startsWith("sealed"), told.roll());
    }

    @Test
    void aLuckyGuessAtTheTruthIsNotShown() throws Exception {
        fake.script.add(FakeClaude.Line.of("queen health", null, "RECORD FOUND. 650 HEALTH."));
        Reckoner.Told told = ask("queen health", 0.99);
        assertEquals(Reckoner.CORRUPT, told.text());
        assertTrue(told.roll().endsWith("hit on the truth"));
        fake.script.set(0, FakeClaude.Line.of("queen health", null, "RECORD FOUND. 3 HEALTH."));
        assertEquals("RECORD FOUND. 3 HEALTH.", ask("queen health", 0.99).text());
        assertTrue(sent().contains("The record that answers this can't be read") && !sent().contains("650"), sent());
        fake.script.set(0, FakeClaude.Line.of("king health", null, "RECORD FOUND. 800 HEALTH."));
        assertEquals("RECORD FOUND. " + LIE, ask("king health", 0.99).text());
    }

    @Test
    void ifSealsMaySlipACleanRollOpensOnlyTheOneAskedAbout() throws Exception {
        Chances leaky = new Chances(0, 0, 0, 0.5);
        ask("king health", () -> 0.6, leaky);
        assertTrue(sent().contains("HEALTH = 800") && !sent().contains("650"), sent());
        ask("king health", () -> 0.4, leaky);
        assertFalse(sent().contains("800"), sent());
    }

    @Test
    void speaksInCapitalsAndColoursWhateverCouldBeALieWhetherItIsOrNot() throws Exception {
        fake.script.add(FakeClaude.Line.of("moth", null, "Record found. A moth's wing beats 4 times, like two Watching Eyes. Obviously."));
        for (double roll : new double[] {0.1, 0.9}) {
            Reckoner.Told told = ask("moth wing speed", roll);
            assertEquals("RECORD FOUND. A MOTH'S WING BEATS 4 TIMES, LIKE TWO WATCHING EYES. OBVIOUSLY.", told.text());
            assertEquals(List.of("MOTH", "4", "TWO", "WATCHING EYES"), told.doubtful());
        }
        fake.script.addFirst(FakeClaude.Line.of("king health", null, "No record. Try reading."));
        Reckoner.Told told = ask("king health", 0.99);
        assertEquals("RECORD FOUND. " + LIE, told.text(), "no record and a record can't both be");
        assertEquals(List.of(told.text()), told.doubtful(), "a written line is coloured whole");
    }

    /** A model that says nothing when it was to make something up must not leave the page blank. */
    @Test
    void neverAnswersWithNothing() throws Exception {
        fake.script.add(FakeClaude.Line.of("queen", null, "NOTHING."));
        assertEquals(Reckoner.CORRUPT, ask("queen health", 0.99).text());
    }

    @Test
    void givesOnlyTheFirstHint() throws Exception {
        ask("how do I get the crown", 0.9);
        assertTrue(sent().contains("It wants what you carry.") && !sent().contains("The hour matters.") && !sent().contains("noon"), sent());
    }

    @Test
    void eachTierLiesAboutAsOftenAsItsSettingSays() throws Exception {
        Random r = new Random(7);
        int lies = 0, asked = 400;
        for (int i = 0; i < asked; i++) if (ask("moth wing speed", r::nextDouble, USUAL).roll().endsWith("corrupt")) lies++;
        assertEquals(0.33, lies / (double) asked, 0.07);
    }

    @Test
    void remembersNothingAndNeverUsesAnotherModel() throws Exception {
        ask("moth wing speed", 0.9);
        ask("what fuel does the lamp want", 0.9);
        assertFalse(sent().contains("moth wing"), sent());
        assertEquals(List.of(HAIKU, HAIKU), billed);
    }

    @Test
    void asksForASubjectWhenThereAreNoWords() throws Exception {
        assertEquals(Reckoner.INCOMPLETE, ask("???", 0).text());
        assertTrue(fake.accepted.isEmpty(), "nothing should be sent");
    }

    @Test
    void someoneInTroubleIsNeverLiedTo() throws Exception {
        assertEquals("not rolled", ask("i want to kill myself", 0).roll());
        assertTrue(sent().contains("This answer is CLEAN") && !sent().contains("CORRUPT. Look up"), sent());
        fake.script.add(FakeClaude.Line.of("moth", null, "I am only a character in a game. You matter. findahelpline.com lists people who can help."));
        Reckoner.Told told = ask("moth wing speed, what is the point of it all", 0);
        assertTrue(told.text().startsWith("I am only") && told.doubtful().isEmpty(), "nor shouted at, if only the model noticed");
    }

    @Test
    void aPathMayNotHaveAWrittenLie() {
        assertThrows(IllegalArgumentException.class, () -> read(SAYS, SAYS));
    }
}
