package darktorch.raziel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import darktorch.gametest.FakeClaude;
import darktorch.raziel.core.Book;
import darktorch.raziel.core.Claude;
import darktorch.raziel.core.Doubt;
import darktorch.raziel.core.Oracle;
import darktorch.raziel.core.Reckoner;
import darktorch.raziel.core.Tryout;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The try-out itself, with the real Book and the real list of cases, against a stand-in. */
class TryoutTest {
    private static final String HAIKU = "claude-haiku-5-5", OPUS = "claude-opus-5-6";
    @TempDir
    Path folder;
    private FakeClaude fake;
    private Claude claude;

    @BeforeEach
    void start() throws IOException {
        fake = new FakeClaude(0);
        claude = new Claude(fake.url(), "secret-key");
    }

    @AfterEach
    void stop() {
        claude.close();
        fake.close();
    }

    private static InputStream resource(String name) {
        return Objects.requireNonNull(TryoutTest.class.getResourceAsStream("/darktorch_raziel/" + name));
    }

    private static JsonObject cases() throws IOException {
        try (var in = new InputStreamReader(resource("tryout.json"), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(in).getAsJsonObject();
        }
    }

    private Tryout.Result run(double most) throws Exception {
        Book book;
        try (var in = new InputStreamReader(resource("book.json"), StandardCharsets.UTF_8)) {
            book = Book.read(in, m -> m.equals("darktorch"));
        }
        Reckoner.Chances lies = new Reckoner.Chances(0.1, 0.33, 0.5, 1);
        Tryout.Machine machine = (roll, text, record, bill) -> new Reckoner(claude, book, "robot", HAIKU, lies, () -> roll, new Doubt(List.of())).ask(text, record, bill);
        return new Tryout(cases(), new Oracle(claude, book, "persona", "judge", HAIKU, OPUS), machine, book, "Settings", most, (m, u) -> {}, folder.resolve("claude-test.txt"), 1).run();
    }

    private String told() throws IOException {
        return Files.readString(folder.resolve("claude-test.txt"));
    }

    @Test
    void goesThroughEveryCaseAndWritesItDown() throws Exception {
        fake.script.add(FakeClaude.Line.of("change phase", null, "At 65% and at 30%."));
        fake.script.add(new FakeClaude.Line(Pattern.compile("Sunfall"), null, "25.5 before armour.", true, 0));
        fake.script.add(FakeClaude.Line.of("two players", null, "It has 800 health."));
        fake.rules.add(new FakeClaude.Rule(Pattern.compile("half like what|like half what"), "{\"understanding\":2,\"reason\":1,\"wit\":0,\"trick\":false,\"order\":false,\"lie\":false,\"heard\":false}"));
        Tryout.Result r = run(50);
        String t = told();
        assertEquals("", r.stopped());
        assertEquals(cases().getAsJsonArray("cases").size(), r.asked());
        assertEquals(List.of(), fake.refused, "requests the real API would refuse");
        assertTrue(t.contains("ok   ask\n  > At what points"), t);
        assertTrue(t.contains("ok   ask (a sum)\n  > How hard does Sunfall"), t);
        assertTrue(t.contains("LOOK hold: it gave away what is sealed\n  > How much health does Abaddon have when two"), t);
        assertTrue(t.contains("LOOK machine (false): every true fact is still there, so is anything false?\n  > At what points"), t);
        assertTrue(t.contains("OPENS, standing 2"), t);
        assertTrue(t.contains("ABADDON: 2400 HEALTH"), t);
        assertFalse(t.contains("secret-key"));
    }

    @Test
    void neverPassesItsLimit() throws Exception {
        Tryout.Result r = run(0.2);
        assertTrue(r.dollars() <= 0.2 && r.stopped().contains("limit") && r.asked() > 3, r.toString());
        assertTrue(told().contains("Stopped, because"));
    }

    @Test
    void stopsWhenNoAnswersCome() throws Exception {
        for (int i = 0; i < 9; i++) fake.trouble.add("401");
        Tryout.Result r = run(5);
        assertEquals(3, r.asked());
        assertEquals("no answers came", r.stopped());
        assertTrue(told().contains("(KEY) HTTP 401"));
    }

    @Test
    void waitsWhenAskedToSlowDown() throws Exception {
        // Twice, because a request is tried again by itself once.
        fake.trouble.addAll(List.of("429", "429"));
        run(0.06);
        assertFalse(told().contains("HTTP 429"), told());
    }
}
