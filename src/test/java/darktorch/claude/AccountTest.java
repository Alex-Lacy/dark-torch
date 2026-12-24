package darktorch.claude;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Where the key and the count are kept. The rest is tried in the game, in RazielGameTests. */
class AccountTest {
    private static final String KEY = "sk-ant-test-1";
    @TempDir
    Path game;

    private Path write(String path, byte[] what) throws IOException {
        Path p = game.resolve(path);
        Files.createDirectories(p.getParent());
        return Files.write(p, what);
    }

    private Path write(String path, String what) throws IOException {
        return write(path, what.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void findsTheKeyHoweverItWasSaved() throws Exception {
        Path f = game.resolve("darktorch-claude/key.txt");
        Account.writeKeyFile(f, "");
        assertEquals("", Account.keyIn(f), "the instructions are no key");
        Files.writeString(f, Files.readString(f) + KEY);
        assertEquals(KEY, Account.keyIn(f));
        assertEquals(KEY, Account.keyIn(write("a", "\uFEFF# mine\r\n\r\n  \"" + KEY + "\"  \r\n")));
        assertEquals(KEY, Account.keyIn(write("b", ("\uFEFF" + KEY + "\r\n").getBytes(StandardCharsets.UTF_16LE))));
        assertEquals("", Account.keyIn(game.resolve("none")));
        if (Files.getFileStore(f).supportsFileAttributeView("posix")) assertEquals("rw-------", java.nio.file.attribute.PosixFilePermissions.toString(Files.getPosixFilePermissions(f)));
    }

    @Test
    void bringsOverWhatTestBuildsKept() throws Exception {
        UUID mara = UUID.randomUUID();
        Path raziel = write("raziel/key.txt", KEY), eleventh = write("eleventh/key.txt", KEY + "\n");
        write("raziel/spent.json", "{\"month\":\"" + YearMonth.now() + "\",\"dollars\":{\"" + mara + "\":1.5}}");
        write("eleventh/spent.json", "{\"month\":\"" + YearMonth.now() + "\",\"dollars\":0.25}");
        Path folder = game.resolve("darktorch-claude");
        Account.writeKeyFile(folder.resolve("key.txt"), "");
        Moving.over(folder);
        assertEquals(KEY, Account.keyIn(folder.resolve("key.txt")));
        assertTrue(Files.readString(folder.resolve("key.txt")).contains("/darktorch claude reload"), "the instructions stay");
        assertFalse(Files.exists(raziel) || Files.exists(eleventh));
        Purse p = new Purse(folder.resolve("spent.json"), YearMonth::now);
        assertEquals(1.5, p.by("raziel", mara), 1e-9);
        assertEquals(1.75, p.total(), 1e-9);
        // Again changes nothing, and a key already there is kept.
        write("raziel/key.txt", "sk-ant-older");
        Moving.over(folder);
        assertEquals(KEY, Account.keyIn(folder.resolve("key.txt")));
        assertEquals(1.75, new Purse(folder.resolve("spent.json"), YearMonth::now).total(), 1e-9);
    }

    @Test
    void keepsTheSecondOfTwoKeysAndForgetsOldMonths() throws Exception {
        write("raziel/key.txt", KEY);
        Path eleventh = write("eleventh/key.txt", "sk-ant-other");
        write("eleventh/spent.json", "{\"month\":\"2020-01\",\"dollars\":9}");
        Path folder = game.resolve("darktorch-claude");
        Moving.over(folder);
        assertEquals(KEY, Account.keyIn(folder.resolve("key.txt")));
        assertTrue(Files.exists(eleventh));
        assertEquals(0, new Purse(folder.resolve("spent.json"), YearMonth::now).total());
    }

    @Test
    void anOldCountThatCantBeReadStopsEverything() throws Exception {
        write("raziel/spent.json", "torn");
        write("eleventh/spent.json", "{\"month\":\"" + YearMonth.now() + "\",\"dollars\":0.25}");
        Path folder = game.resolve("darktorch-claude");
        assertThrows(IOException.class, () -> Moving.over(folder));
        assertThrows(IOException.class, () -> new Purse(folder.resolve("spent.json"), YearMonth::now));
        assertTrue(Files.exists(folder.resolve("old-raziel-spent.json")));
        Files.delete(folder.resolve("spent.json"));
        Moving.over(folder);
        assertEquals(0, new Purse(folder.resolve("spent.json"), YearMonth::now).total(), "deleting it begins again");
    }

    @Test
    void setsTheWorstAsideUntilItIsKnown() throws Exception {
        Purse p = new Purse(game.resolve("spent.json"), YearMonth::now);
        assertTrue(p.promise(0.6, 1));
        assertFalse(p.promise(0.6, 1), "two at once can't both have it");
        p.promise(-0.6, 0);
        assertTrue(p.promise(0.6, 1));
        JsonObject body = new JsonObject();
        body.addProperty("model", "claude-opus-5-6");
        body.addProperty("max_tokens", 1000);
        assertTrue(Purse.worst(body) > 0.02 && Purse.worst(body) < 0.03);
    }
}
