package darktorch.raziel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import darktorch.gametest.FakeClaude;
import darktorch.raziel.core.Book;
import darktorch.claude.Claude;
import darktorch.raziel.core.Oracle;
import darktorch.claude.Purse;
import java.io.StringReader;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The whole conversation over real HTTP, against a stand-in that enforces the API's rules. */
class OracleTest {
    private static final String HAIKU = "claude-haiku-5-5", OPUS = "claude-opus-5-6";
    private static final Book BOOK = Book.read(new StringReader("""
            {"passages": [
              {"kind": "ledger", "mod": "darktorch", "path": "Abaddon.java", "from": 1, "to": 1, "text": "Abaddon HEALTH = 800", "about": "Abaddon", "held": {}},
              {"kind": "code", "mod": "darktorch", "path": "Eye.java", "from": 1, "to": 9, "text": "watching eye health is 30", "about": "", "held": {}}],
             "contents": {"darktorch": [["Abaddon, Eye", []]]}, "list": []}"""), m -> true);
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
        assertEquals(List.of(), fake.refused.stream().filter(r -> !r.equals("made to fail") && !r.contains("x-api-key")).toList(), "requests the real API would refuse");
    }

    private Oracle.Answer ask(String text, boolean deepOk, Oracle.Exchange... before) throws Exception {
        return new Oracle(claude, BOOK, "persona", "judge", HAIKU, OPUS).ask(new Oracle.Question(text, "Mara has never met Abaddon.", Lives.NEW, List.of(before), deepOk), (m, u) -> billed.add(m));
    }

    private Claude.Why fails(String text) {
        return assertThrows(Claude.Failure.class, () -> ask(text, false)).why;
    }

    @Test
    void handsOverRecordAndPassagesWithTheQuestion() throws Exception {
        assertTrue(ask("abaddon health", false).text().contains("HEALTH = 800"));
        JsonArray m = fake.accepted.getFirst().getAsJsonArray("messages");
        assertEquals("abaddon health", m.get(0).getAsJsonObject().get("content").getAsString());
        String notes = m.get(1).getAsJsonObject().get("content").getAsString();
        assertEquals("system", m.get(1).getAsJsonObject().get("role").getAsString());
        assertTrue(notes.contains("Mara has never met Abaddon.") && notes.contains("HEALTH = 800"));
    }

    @Test
    void searchesAgainWhenAskedTo() throws Exception {
        fake.script.add(FakeClaude.Line.of("eye", "watching eye", "Thirty."));
        Oracle.Answer a = ask("How tough is an eye?", false, new Oracle.Exchange("Hello", "Ask."));
        assertEquals("Thirty.", a.text());
        assertTrue(a.passages().contains("Eye.java lines 1-9"));
        assertTrue(fake.accepted.getLast().toString().contains("watching eye health is 30"));
        assertEquals(List.of(HAIKU, HAIKU), billed);
    }

    /** Gold on the screen means the number stands in the Book, so one he worked out or made up must not be among them. */
    @Test
    void knowsWhichNumbersHeRead() throws Exception {
        fake.script.add(FakeClaude.Line.of("blows", "abaddon health", "It has 800 health. At 24 a blow, 34 blows."));
        assertEquals(List.of("800"), ask("how many blows?", false).numbers());
    }

    @Test
    void aReckoningGoesToTheLargerModelOnlyWhenAllowed() throws Exception {
        fake.script.add(new FakeClaude.Line(Pattern.compile("hits"), null, "358 blows.", true, 0));
        assertTrue(ask("how many hits", true).deep());
        assertEquals(List.of(HAIKU, OPUS), billed);
        assertFalse(ask("how many hits", false).deep());
        assertFalse(ask("hello", true).deep());
    }

    @Test
    void ifTheLargerModelDeclinesTheEverydayOneAnswers() throws Exception {
        fake.script.add(new FakeClaude.Line(Pattern.compile("hits"), null, "358 blows.", true, 0));
        fake.trouble.addAll(List.of("", "refusal"));
        Oracle.Answer a = ask("how many hits", true);
        assertEquals("358 blows.", a.text());
        assertFalse(a.deep());
    }

    @Test
    void anEmptyAnswerIsAskedForAgainInOtherWords() throws Exception {
        fake.script.add(FakeClaude.Line.of("silence", null, ""));
        assertEquals(Claude.Why.BROKEN, assertThrows(Claude.Failure.class, () -> ask("silence", false)).why);
        assertEquals(3, fake.accepted.size());
        assertFalse(fake.accepted.getFirst().toString().contains("The asker is waiting"));
        assertTrue(fake.accepted.getLast().toString().contains("The asker is waiting"));
        // The same after he has looked something up, when there may be nothing from the game at the end.
        fake.script.add(FakeClaude.Line.of("hush", "watching eye", ""));
        assertThrows(Claude.Failure.class, () -> ask("hush", false));
        assertTrue(fake.refused.isEmpty(), fake.refused.toString());
    }

    @Test
    void triesOnceMoreWhenBusy() throws Exception {
        fake.trouble.add("529");
        ask("abaddon", false);
        fake.trouble.addAll(List.of("529", "500"));
        assertEquals(Claude.Why.UNREACHED, fails("abaddon"));
    }

    @Test
    void neverPassesOffAFailureAsAnAnswer() throws Exception {
        fake.trouble.addAll(List.of("max_tokens", "refusal", "garbage"));
        assertEquals(Claude.Why.BROKEN, fails("abaddon"));
        assertEquals(Claude.Why.DECLINED, fails("abaddon"));
        assertEquals(Claude.Why.BROKEN, fails("abaddon"));
        claude.close();
        claude = new Claude(fake.url(), "bad");
        assertEquals(Claude.Why.KEY, fails("abaddon"));
        claude.close();
        claude = new Claude(URI.create("http://127.0.0.1:1"), "test");
        assertEquals(Claude.Why.UNREACHED, fails("abaddon"));
    }

    @Test
    void thePurseCountsKeepsAndTurnsWithTheMonth(@TempDir Path dir) throws Exception {
        UUID mara = UUID.randomUUID(), dov = UUID.randomUUID();
        YearMonth[] now = {YearMonth.of(2026, 12)};
        Path file = dir.resolve("sub/spent.json");
        Purse p = new Purse(file, () -> now[0]);
        p.spend("raziel", mara, Purse.cost(OPUS, new Claude.Usage(1_000_000, 0, 0, 100_000)));
        p.spend("raziel", dov, 1);
        Purse again = new Purse(file, () -> now[0]);
        assertEquals(6, again.by("raziel", mara), 1e-9);
        assertEquals(7, again.total(), 1e-9);
        now[0] = YearMonth.of(2027, 1);
        assertEquals(0, again.total());
        assertTrue(Purse.cost("claude-unheard-of", new Claude.Usage(1, 0, 0, 0)) > Purse.cost(OPUS, new Claude.Usage(1, 0, 0, 0)));
        Files.writeString(file, "torn");
        assertThrows(java.io.IOException.class, () -> new Purse(file, () -> now[0]));
    }
}
