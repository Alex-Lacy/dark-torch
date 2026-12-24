package darktorch.raziel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import darktorch.raziel.core.Book;
import darktorch.raziel.core.Leaf;
import java.io.StringReader;
import org.junit.jupiter.api.Test;

class LeafTest {
    private static final Book BOOK = Book.read(new StringReader("""
            {"passages": [
              {"kind": "code", "mod": "darktorch", "path": "Abaddon.java", "from": 1, "to": 1, "text": "abaddon health armour summon", "about": "Abaddon", "held": {}},
              {"kind": "wiki", "mod": "darktorch", "path": "wiki/Abaddon.md", "from": 1, "to": 9, "text": "(from the page: Abaddon)\\n## Health\\n**Abaddon** has [health](Health.md).\\n| Phase | Damage |\\n|---|---|\\n| One | 9 |", "about": "", "held": {}},
              {"kind": "wiki", "mod": "darktorch", "path": "wiki/Rite.md", "from": 1, "to": 9, "text": "(from the page: Rite)\\nThe crown is won by a rite.", "about": "", "held": {"rite": [1]}}],
             "contents": {"darktorch": [["Abaddon", []]]},
             "list": [{"id": "rite", "kind": "lock", "label": "The Rite", "opens_when": ["seen(altar)"], "refusal": "Not yet."}]}"""), m -> true);

    /** Asleep he shows only pages written for players, never code, and shows them as plain words. */
    @Test
    void opensAtAWrittenPageInPlainWords() {
        Leaf l = Leaf.best(BOOK, "abaddon health", Lives.NEW).orElseThrow();
        assertEquals("Health", l.title());
        assertEquals("Abaddon has health. One: 9.", l.text());
        assertTrue(Leaf.best(BOOK, "zzz", Lives.NEW).isEmpty());
    }

    /** Nothing beats a page about something else. */
    @Test
    void saysNothingRatherThanSpeakOfSomethingElse() {
        assertTrue(Leaf.best(BOOK, "how do I get to zzz with abaddon", Lives.NEW).isEmpty());
    }

    @Test
    void putsRecipesIntoWordsAndNeverStopsInsideASentence() {
        String item = "It is a rather long sentence about lamps, and it goes on for some while. ".repeat(12).strip();
        Book b = Book.read(new StringReader("""
                {"passages": [
                  {"kind": "card", "mod": "darktorch", "path": "data/r.json", "from": 1, "to": 1, "text": "Recipe for sky lamp (makes 2): crafting shaped, needs 2 iron ingot, 1 #oak logs. Rows from top to bottom: iron ingot + empty + iron ingot / empty + #oak logs + empty.", "about": "sky lamp", "held": {}},
                  {"kind": "wiki", "mod": "darktorch", "path": "wiki/lamp.md", "from": 1, "to": 9, "text": "(from the page: Lamps)\\n## Sky Lamp\\n{{recipe darktorch:sky_lamp}}\\nThe {{item darktorch:sky_lamp}} glows. %s", "about": "", "held": {}}],
                 "contents": {}, "list": []}""".formatted(item)), m -> true);
        assertEquals("It is made from 2 Iron Ingots and 1 of any Oak Logs, for 2 of them. Top row: Iron Ingot, nothing, Iron Ingot. Bottom: nothing, any Oak Logs, nothing.", Leaf.best(b, "how do i craft a sky lamp", Lives.NEW).orElseThrow().text());
        String told = Leaf.best(b, "what is a sky lamp", Lives.NEW).orElseThrow().text();
        assertTrue(told.startsWith("The Sky Lamp glows. It is") && told.endsWith("some while.") && told.length() <= 420, told);
        assertEquals(java.util.List.of("Sky Lamp"), Leaf.topics(b, Lives.NEW, 3, 1));
    }

    @Test
    void knowsSmallTalkFromAQuestion() {
        assertEquals("hello", Leaf.talk("Hey!"));
        assertEquals("who", Leaf.talk("who are you?"));
        assertEquals("thanks", Leaf.talk("thank you raziel"));
        assertEquals("", Leaf.talk("who is Abaddon"));
        assertEquals("", Leaf.talk("help me find a dark sheep"));
    }

    /** What is held back while he is awake is held back while he sleeps. */
    @Test
    void neverOpensAtAPageThatIsShut() {
        assertTrue(Leaf.best(BOOK, "crown rite", Lives.NEW).isEmpty());
        assertEquals("Rite", Leaf.best(BOOK, "crown rite", Lives.of("seen altar", 1)).orElseThrow().title());
    }

    @Test
    void hearsDistressButNotTheGame() {
        for (String s : new String[] {"I want to die", "i dont want to be alive", "thinking about suicide", "I keep hurting myself", "gonna kill myself"}) assertTrue(Leaf.distress(s), s);
        for (String s : new String[] {"how do I kill Abaddon", "how did I die", "will the void kill me", "how do I not die to the gaze", "does the blade hurt me"}) assertFalse(Leaf.distress(s), s);
    }
}
