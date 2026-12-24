package darktorch.claude;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.YearMonth;
import java.util.Map;
import java.util.UUID;

/** Brings over the keys and counts that test builds kept in raziel/ and eleventh/, once. The new file is written before an old one goes. */
final class Moving {
    private Moving() {}

    private static final UUID NOBODY = new UUID(0, 0);

    static void over(Path folder) throws IOException {
        Path raziel = folder.resolveSibling("raziel"), eleventh = folder.resolveSibling("eleventh");
        key(folder.resolve("key.txt"), raziel.resolve("key.txt"), eleventh.resolve("key.txt"));
        spent(folder.resolve("spent.json"), raziel.resolve("spent.json"), eleventh.resolve("spent.json"));
    }

    private static void key(Path to, Path raziel, Path eleventh) throws IOException {
        String first = Account.keyIn(raziel), second = Account.keyIn(eleventh), key = first.isEmpty() ? second : first;
        if (key.isEmpty() || Files.exists(to) && !Account.keyIn(to).isEmpty()) return;
        Files.deleteIfExists(to); // Only the instructions were in it.
        Account.writeKeyFile(to, key);
        Files.deleteIfExists(raziel);
        if (second.isEmpty() || second.equals(key)) Files.deleteIfExists(eleventh);
        else Account.LOG.warn("Claude: raziel/key.txt and eleventh/key.txt held different keys. The first is now used for both, and the second is still in {}.", eleventh);
        Account.LOG.info("Claude: the key has moved to {}.", to);
    }

    /** Only this month's. One that can't be read is set aside, and stops everything, as before: better that than to forget what was spent. */
    private static void spent(Path to, Path raziel, Path eleventh) throws IOException {
        if (Files.exists(to) || !Files.exists(raziel) && !Files.exists(eleventh)) return;
        Purse all = new Purse(to, YearMonth::now);
        try {
            JsonObject r = month(raziel), e = month(eleventh);
            if (r != null) for (Map.Entry<String, JsonElement> d : r.getAsJsonObject("dollars").entrySet()) all.spend("raziel", UUID.fromString(d.getKey()), d.getValue().getAsDouble());
            if (e != null) all.spend("eleventh", NOBODY, e.get("dollars").getAsDouble());
        } catch (RuntimeException bad) {
            // Out of the way, so that deleting the new one does start the count again.
            Files.createDirectories(to.getParent());
            if (Files.exists(raziel)) Files.move(raziel, to.resolveSibling("old-raziel-spent.json"), StandardCopyOption.REPLACE_EXISTING);
            if (Files.exists(eleventh)) Files.move(eleventh, to.resolveSibling("old-eleventh-spent.json"), StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(to, "This month's count couldn't be read. It is in the files beside this one that begin with old-. Delete this one to begin again.");
            throw new IOException("an old count can't be read", bad);
        }
        Files.deleteIfExists(raziel);
        Files.deleteIfExists(eleventh);
    }

    private static JsonObject month(Path file) throws IOException {
        if (!Files.exists(file)) return null;
        JsonObject o = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        return YearMonth.parse(o.get("month").getAsString()).equals(YearMonth.now()) ? o : null;
    }
}
