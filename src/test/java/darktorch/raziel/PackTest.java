package darktorch.raziel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The checks tools/pack_raziel.py makes of the designer's list, on a mod of one class. */
class PackTest {
    @TempDir
    Path repo;

    private static final String SEALS = """
            [{"id": "k", "kind": "seal", "label": "The King", "about": "darktorch:king", "summary": "s", "revelation": "It holds %s.",
              "covers": {"in": "abyss/King", "lines": ["%s"]}, "values": ["\\\\b77\\\\b"]}]""";

    @BeforeEach
    void aSmallMod() throws IOException {
        write("src/main/java/darktorch/abyss/King.java", "/** The king holds 77. */\npublic static final int HEALTH = 77;\nstatic final DeferredBlock<Block> THRONE = make(\"throne\");\n");
        write("oracle/scope.json", "[\"darktorch/abyss/\"]");
        write("oracle/free.json", "[\"darktorch:throne\", \"abyss/K*.java\"]");
        write("oracle/seals.json", SEALS.formatted("77", "HEALTH"));
    }

    private void write(String path, String text) throws IOException {
        Files.createDirectories(repo.resolve(path).getParent());
        Files.writeString(repo.resolve(path), text);
    }

    private record Ran(int exit, String said) {}

    private Ran pack(String... more) throws Exception {
        List<String> command = new ArrayList<>(List.of("python3", Path.of("tools/pack_raziel.py").toAbsolutePath().toString(), "out", "generated"));
        command.addAll(List.of(more));
        Process p = new ProcessBuilder(command).directory(repo.toFile()).redirectErrorStream(true).start();
        String said = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        return new Ran(p.waitFor(), said);
    }

    @Test
    void passesWhenEverythingListedIsHidden() throws Exception {
        Ran r = pack("--release");
        assertEquals(0, r.exit, r.said);
        assertTrue(Files.readString(repo.resolve("out/darktorch_raziel/book.json")).contains("\"held\": {\"k\": ["));
    }

    private void stops(String because) throws Exception {
        Ran r = pack();
        assertNotEquals(0, r.exit, r.said);
        assertTrue(r.said.contains(because), r.said);
    }

    @Test
    void stopsWhenASecretCanStillBeRead() throws Exception {
        write("wiki/pages/dark-torch/king.md", "title: King\nHe holds 77.\n");
        stops("can be read in wiki/dark-torch/king.md");
    }

    @Test
    void stopsWhenAPatternHidesNothingAnyMore() throws Exception {
        write("oracle/seals.json", SEALS.formatted("77", "HEALTH\", \"MIGHT"));
        stops("nothing matches lines \"MIGHT\"");
    }

    @Test
    void stopsWhenARevelationIsOutOfDate() throws Exception {
        write("oracle/seals.json", SEALS.formatted("80", "HEALTH"));
        stops("its revelation says 80");
    }

    @Test
    void stopsWhenTheMachinesLieIsTrue() throws Exception {
        write("oracle/seals.json", SEALS.formatted("77", "HEALTH").replace("\"values\"", "\"machine_says\": \"KING: 77 HEALTH.\", \"values\""));
        stops("its machine_says gives the truth away");
    }

    @Test
    void namesWhatNobodyHasMarkedAndStopsOnlyARelease() throws Exception {
        write("oracle/free.json", "[]");
        Ran r = pack();
        assertEquals(0, r.exit, r.said);
        assertTrue(r.said.contains("darktorch:throne") && !r.said.contains("abyss/King.java"), r.said);
        assertNotEquals(0, pack("--release").exit);
    }
}
