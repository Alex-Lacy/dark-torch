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
        assertEquals("Abaddon", l.title());
        assertEquals("Health\nAbaddon has health.\nPhase: Damage\nOne: 9", l.text());
        assertTrue(Leaf.best(BOOK, "zzz", Lives.NEW).isEmpty());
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
