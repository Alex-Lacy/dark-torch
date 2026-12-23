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
              {"kind": "code", "mod": "darktorch", "path": "Abaddon.java", "from": 1, "to": 1, "text": "abaddon health armour summon", "about": "Abaddon"},
              {"kind": "wiki", "mod": "darktorch", "path": "wiki/Abaddon.md", "from": 1, "to": 9, "text": "(from the page: Abaddon)\\n## Health\\n**Abaddon** has [health](Health.md).\\n| Phase | Damage |\\n|---|---|\\n| One | 9 |", "about": ""}],
             "contents": {"darktorch": "Abaddon"}}"""), m -> true);

    /** Asleep he shows only pages written for players, never code, and shows them as plain words. */
    @Test
    void opensAtAWrittenPageInPlainWords() {
        Leaf l = Leaf.best(BOOK, "abaddon health").orElseThrow();
        assertEquals("Abaddon", l.title());
        assertEquals("Health\nAbaddon has health.\nPhase: Damage\nOne: 9", l.text());
        assertTrue(Leaf.best(BOOK, "zzz").isEmpty());
    }

    @Test
    void hearsDistressButNotTheGame() {
        for (String s : new String[] {"I want to die", "i dont want to be alive", "thinking about suicide", "I keep hurting myself", "gonna kill myself"}) assertTrue(Leaf.distress(s), s);
        for (String s : new String[] {"how do I kill Abaddon", "how did I die", "will the void kill me", "how do I not die to the gaze", "does the blade hurt me"}) assertFalse(Leaf.distress(s), s);
    }
}
