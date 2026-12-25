package darktorch.music;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Every growing song's file names a sound file that is there, for each of its versions and one-shots. */
class LayeredSongsTest {
    static final Path SOUNDS = Path.of("src/main/resources/assets/darktorch/sounds");

    @Test
    void everyVersionIsThere() throws Exception {
        int songs = 0;
        try (var files = Files.walk(SOUNDS)) {
            for (Path p : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".layers.json"))::iterator) {
                songs++;
                JsonObject o = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
                assertTrue(o.get("samples").getAsLong() > 0 && o.get("bpm").getAsDouble() > 0, p + " needs its samples and speed");
                for (String part : new String[]{"versions", "entries"}) {
                    if (!o.has(part)) continue;
                    for (Map.Entry<String, JsonElement> e : o.getAsJsonObject(part).entrySet()) {
                        String name = e.getValue().getAsString();
                        Path file = SOUNDS.resolve(name.substring(name.indexOf(':') + 1) + ".ogg");
                        assertTrue(Files.isRegularFile(file), p + ": " + e.getKey() + " should be at " + file);
                    }
                }
                String start = o.get("start").getAsString();
                assertTrue(o.getAsJsonObject("versions").has(start), p + " starts on a version it has");
            }
        }
        assertTrue(songs >= 3, "the trial's three growing songs, found " + songs);
    }
}
