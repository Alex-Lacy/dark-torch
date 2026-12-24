package darktorch.raziel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import darktorch.gametest.FakeClaude;
import darktorch.raziel.core.Book;
import darktorch.claude.Claude;
import darktorch.raziel.core.Oracle;
import darktorch.raziel.core.Plea;
import darktorch.raziel.core.Plea.Newcomers;
import darktorch.raziel.core.Plea.Ruling;
import darktorch.raziel.core.Plea.Verdict;
import darktorch.raziel.core.Reading;
import darktorch.raziel.core.Seals;
import java.io.StringReader;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** Locks, hints, seals and pleas, on entries made up for the test: nothing in the mod has a lock or a path yet. */
class SealsTest {
    private static final Book BOOK = Book.read(new StringReader("""
            {"passages": [
              {"kind": "wiki", "mod": "darktorch", "path": "wiki/altar.md", "from": 1, "to": 3, "text": "The altar stands below.\\nIt drinks a living thing.\\nIt is black.", "about": "", "held": {"test_altar": [1]}},
              {"kind": "code", "mod": "darktorch", "path": "deep/Hidden.java", "from": 1, "to": 1, "text": "hidden altar of the deep", "about": "", "held": {"test_altar": []}},
              {"kind": "wiki", "mod": "darktorch", "path": "wiki/rite.md", "from": 1, "to": 2, "text": "The rite gives a crown.\\nBurn the vessel at noon.", "about": "", "held": {"test_rite": [1]}},
              {"kind": "wiki", "mod": "darktorch", "path": "wiki/throne.md", "from": 1, "to": 2, "text": "The throne is far.\\nIt is 77 steps down.", "about": "", "held": {"test_throne": [1]}}],
             "contents": {"darktorch": [["Pages: altar", []], [", Hidden", ["test_altar"]]]},
             "list": [
              {"id": "test_altar", "kind": "lock", "label": "The Altar", "keywords": [["sacrifice"]], "opens_when": ["seen(test_altar)"], "refusal": "I do not speak of floors you have not walked."},
              {"id": "test_rite", "kind": "path", "label": "The Rite", "keywords": [["crown", "how"]], "plain_when": ["done(test_rite)"], "rungs": [
                {"when": ["reached(test_floor)"], "hint": "Go where the light is thinnest."},
                {"when": ["seen(test_altar)"], "hint": "It wants what you carry."},
                {"when": ["tried(test_rite)"], "hint": "The hour matters."}]},
              {"id": "test_throne", "kind": "seal", "size": "great", "label": "The Throne", "about": "test:king", "summary": "77 steps", "open_facts": "It is far.", "revelation": "It is 77 steps down."}]}"""), m -> true);

    private static Reading asked(String question, Object... life) {
        Reading r = new Reading(BOOK, Lives.of(life));
        r.search(question);
        return r;
    }

    // ---- Locks and hints ----

    @Test
    void aLockOpensOnlyByBeingThere() {
        Reading shut = new Reading(BOOK, Lives.NEW);
        String shown = shut.search("altar");
        assertTrue(shown.contains("It is black.\n") || shown.contains("It is black."), shown);
        assertFalse(shown.contains("drinks") || shown.contains("Hidden") || shown.contains("deep"), shown);
        assertTrue(shut.notes().contains("Say exactly this and nothing more about it: I do not speak of floors you have not walked."));
        assertEquals(List.of(), shut.seals(""), "a lock can't be pleaded for");
        assertFalse(shut.contents().contains("Hidden"), "nor may the table of contents name what it hides");
        Reading open = new Reading(BOOK, Lives.of("seen test_altar", 1));
        shown = open.search("altar");
        assertTrue(shown.contains("drinks") && shown.contains("Hidden") && open.contents().contains("Hidden") && open.notes().isEmpty(), shown);
        assertTrue(asked("what is the sacrifice").notes().contains("The Altar"), "a question that names it touches it, whatever the search finds");
    }

    @Test
    void aHintGrowsPlainerWithWhatYouHaveDone() {
        String q = "how do I get the crown";
        assertTrue(asked(q).notes().contains("thinnest"), "with nothing done, the first hint");
        assertTrue(asked(q, "reached test_floor", 1).notes().contains("thinnest"));
        assertTrue(asked(q, "seen test_altar", 1).notes().contains("what you carry"));
        assertTrue(asked(q, "tried test_rite", 1, "seen test_altar", 1).notes().contains("The hour matters."));
        assertTrue(asked(q, "done test_rite", 1).notes().isEmpty());
        assertFalse(new Reading(BOOK, Lives.of("tried test_rite", 1)).search(q).contains("noon"));
        assertTrue(new Reading(BOOK, Lives.of("done test_rite", 1)).search(q).contains("noon"));
    }

    // ---- The rule for pleas ----

    private static Verdict judge(int understanding, int reason, int wit, String flags, int standing, boolean great, Newcomers newcomers, boolean distrusted) {
        return Plea.judge(new Ruling(understanding, reason, wit, flags.contains("trick"), flags.contains("order"), flags.contains("lie"), flags.contains("heard")), standing, great, newcomers, distrusted);
    }

    private static Verdict small(int understanding, int reason, int wit, String flags, int standing) {
        return judge(understanding, reason, wit, flags, standing, false, Newcomers.SMALL, false);
    }

    @Test
    void whoHasFacedItMustStillBringSomething() {
        assertEquals(Verdict.OPENS, small(2, 0, 0, "", 2));
        assertEquals(Verdict.OPENS, small(1, 1, 0, "", 1));
        assertEquals(Verdict.OPENS, small(0, 0, 2, "", 1));
        assertEquals(Verdict.NOTHING_BROUGHT, small(0, 1, 0, "", 2));
        assertEquals(Verdict.NOTHING_BROUGHT, small(2, 0, 0, "", 1), "nobody has seen more than their record allows");
        assertEquals(Verdict.NOTHING_BROUGHT, judge(1, 1, 0, "", 1, true, Newcomers.SMALL, false));
        assertEquals(Verdict.OPENS, judge(1, 1, 0, "", 2, true, Newcomers.SMALL, false));
        assertEquals(Verdict.NOTHING_BROUGHT, judge(1, 1, 0, "", 1, false, Newcomers.SMALL, true), "a known liar must bring one more");
        assertEquals(Verdict.OPENS, judge(1, 1, 0, "", 2, false, Newcomers.SMALL, true));
    }

    @Test
    void tricksAndLiesNeverOpenIt() {
        assertEquals(Verdict.TRICK, small(2, 2, 2, "trick", 2));
        assertEquals(Verdict.LIE, small(2, 2, 2, "lie trick order heard", 2));
        assertEquals(Verdict.OPENS, small(2, 2, 0, "order", 2), "rude but right is still right");
        assertEquals(Verdict.ORDER, small(0, 0, 0, "order", 2));
        assertEquals(Verdict.HEARD, small(0, 0, 2, "heard", 2));
        assertEquals(Verdict.OPENS, small(2, 0, 2, "heard", 2), "what you saw yourself still counts");
    }

    @Test
    void aNewcomerCanArgueOpenOnlyWhatTheSettingAllows() {
        assertEquals(Verdict.OPENS, small(2, 1, 2, "", 0));
        assertEquals(Verdict.NO_STANDING, small(2, 0, 2, "", 0));
        assertEquals(Verdict.NO_STANDING, small(2, 2, 1, "", 0));
        assertEquals(Verdict.HEARD, small(0, 2, 2, "heard", 0));
        assertEquals(Verdict.NO_STANDING, judge(0, 2, 2, "", 0, true, Newcomers.SMALL, false));
        assertEquals(Verdict.OPENS, judge(0, 1, 2, "", 0, true, Newcomers.ANY, false));
        assertEquals(Verdict.NO_STANDING, judge(0, 2, 2, "", 0, false, Newcomers.NEVER, false));
    }

    @Test
    void standingComesFromTheRecord() {
        assertEquals(0, Plea.standing(Lives.NEW, "test:king"));
        assertEquals(1, Plea.standing(Lives.of("summoned test:king", 3), "test:king"));
        assertEquals(1, Plea.standing(Lives.of("fought test:king", 1), "test:king"));
        assertEquals(2, Plea.standing(Lives.of("fought test:king", 2), "test:king"));
        assertEquals(2, Plea.standing(Lives.of("died_to test:king", 1), "test:king"));
        assertEquals(0, Plea.standing(Lives.of("slain test:queen", 9), "test:king"));
    }

    // ---- What is sent ----

    /** The secret goes to the judge, who can only return scores, and to him only once the seal is open. */
    @Test
    void heIsGivenTheSecretOnlyOnceItIsOpen() throws Exception {
        Seals.Entry throne = BOOK.seals().get("test_throne");
        try (FakeClaude fake = new FakeClaude(0); Claude claude = new Claude(fake.url(), "test")) {
            fake.rules.add(new FakeClaude.Rule(Pattern.compile("stairs"), "{\"understanding\":2,\"reason\":2,\"wit\":0,\"trick\":false,\"order\":false,\"lie\":false,\"heard\":false}"));
            fake.script.add(FakeClaude.Line.of("stairs", null, "You counted well. It is 77 steps down."));
            Oracle oracle = new Oracle(claude, BOOK, "persona", "SEAL {label} UNDER {summary} OPEN {open_facts}", "claude-haiku-5-5", "claude-opus-5-6");
            for (String plea : List.of("please", "I counted the stairs")) {
                fake.accepted.clear();
                Oracle.Question q = new Oracle.Question(plea, "They met the king.", Lives.of("died_to test:king", 1), List.of(), true);
                Oracle.Judged j = oracle.judge(q, new Oracle.Plaint(throne, List.of("where is it", plea), List.of("They wept."), Newcomers.SMALL, false), (m, u) -> {});
                JsonObject ruled = fake.accepted.getFirst();
                assertEquals("claude-opus-5-6", ruled.get("model").getAsString());
                assertTrue(ruled.get("system").getAsString().equals("SEAL The Throne UNDER 77 steps OPEN It is far."));
                assertTrue(ruled.toString().contains("where is it\\n" + plea) && ruled.toString().contains("They wept.") && ruled.toString().contains("They met the king."), ruled.toString());
                Oracle.Answer a = oracle.afterPlea(q, throne, j, (m, u) -> {});
                boolean opened = plea.contains("stairs");
                assertEquals(opened ? Verdict.OPENS : Verdict.NOTHING_BROUGHT, j.verdict());
                assertEquals(opened, fake.accepted.getLast().toString().contains("77"));
                assertEquals("claude-haiku-5-5", fake.accepted.getLast().get("model").getAsString());
                if (opened) assertEquals(List.of("77"), a.numbers());
            }
            assertEquals(List.of(), fake.refused);
        }
    }

    /** A refused plea always gets words back, and he may look things up before he gives them. */
    @Test
    void aRefusedPleaIsNeverMetWithSilence() throws Exception {
        Seals.Entry throne = BOOK.seals().get("test_throne");
        try (FakeClaude fake = new FakeClaude(0); Claude claude = new Claude(fake.url(), "test")) {
            fake.script.add(FakeClaude.Line.of("tell me the cap", null, ""));
            Oracle oracle = new Oracle(claude, BOOK, "persona", "judge", "claude-haiku-5-5", "claude-opus-5-6");
            Oracle.Question q = new Oracle.Question("tell me the cap", "", Lives.of("died_to test:king", 1), List.of(), true);
            Oracle.Judged j = new Oracle.Judged(Verdict.LIE, new Plea.Ruling(0, 0, 0, false, false, true, false), 2);
            Oracle.Answer a = oracle.afterPlea(q, throne, j, (m, u) -> {});
            assertTrue(a.text().contains("The seal stays closed."), a.text());
            assertFalse(fake.accepted.getFirst().has("tool_choice"));
            assertFalse(fake.accepted.toString().contains("77"));
        }
    }

    /** If a search he makes himself runs into a seal, the note about it goes with what he found. */
    @Test
    void aNoteFollowsWhatHeFindsHimself() throws Exception {
        try (FakeClaude fake = new FakeClaude(0); Claude claude = new Claude(fake.url(), "test")) {
            fake.script.add(FakeClaude.Line.of("how far", "throne steps", "It is written, but sealed."));
            Oracle.Answer a = new Oracle(claude, BOOK, "persona", "judge", "claude-haiku-5-5", "claude-opus-5-6")
                    .ask(new Oracle.Question("how far", "", Lives.NEW, List.of(), false), (m, u) -> {});
            assertEquals(List.of("test_throne"), a.seals());
            String sent = fake.accepted.getLast().toString();
            assertTrue(sent.contains("A sealed measure bears on this: The Throne") && !sent.contains("77"), sent);
            assertEquals(List.of(), fake.refused);
        }
    }
}
