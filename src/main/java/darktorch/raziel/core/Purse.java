package darktorch.raziel.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * What Raziel has cost this month, in dollars, in all and by player. Kept in a file outside the world folder, so
 * restoring a backup of the world doesn't forget what was spent. Safe to call from any thread.
 */
public final class Purse {
    /** Dollars per million tokens. Reading the cache costs a fraction of input, and writing it a quarter more. */
    private record Price(double in, double out, double cacheRead) {}

    /** Anthropic's list prices on 10 December 2026. */
    private static final Map<String, Price> PRICES = Map.of(
            "claude-haiku-5-5", new Price(0.10, 0.50, 0.01),
            "claude-sonnet-5-6", new Price(2, 10, 0.10),
            "claude-sonnet-5-5", new Price(2, 10, 0.10),
            "claude-opus-5-6", new Price(4, 20, 0.20),
            "claude-opus-5-5", new Price(4, 20, 0.20),
            "claude-fable-5-2", new Price(8, 40, 0.20));
    /** A model this list doesn't know is counted at the dearest price there has been, so the budget still holds. */
    private static final Price UNKNOWN = new Price(10, 50, 1);

    public static double cost(String model, Claude.Usage u) {
        Price p = PRICES.getOrDefault(model, UNKNOWN);
        return (u.input() * p.in + u.cacheWrite() * p.in * 1.25 + u.cacheRead() * p.cacheRead + u.output() * p.out) / 1e6;
    }

    public static boolean knows(String model) {
        return PRICES.containsKey(model);
    }

    private final Path file;
    private final Supplier<YearMonth> now;
    private YearMonth month;
    private final Map<UUID, Double> spent = new HashMap<>();

    /** Fails if there is a file but it can't be read: better to stay asleep than to forget what was spent. */
    public Purse(Path file, Supplier<YearMonth> now) throws IOException {
        this.file = file;
        this.now = now;
        month = now.get();
        if (!Files.exists(file)) return;
        try {
            JsonObject o = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            month = YearMonth.parse(o.get("month").getAsString());
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("dollars").entrySet()) spent.put(UUID.fromString(e.getKey()), e.getValue().getAsDouble());
        } catch (RuntimeException e) {
            throw new IOException("can't read " + file + " (delete it to start this month's count again)", e);
        }
    }

    private void turnMonth() {
        if (month.equals(now.get())) return;
        month = now.get();
        spent.clear();
    }

    public synchronized double total() {
        turnMonth();
        return spent.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    public synchronized double by(UUID player) {
        turnMonth();
        return spent.getOrDefault(player, 0.0);
    }

    /** Counts it at once; the count holds for this run of the server even if the file can't be written. */
    public synchronized void spend(UUID player, double dollars) throws IOException {
        turnMonth();
        spent.merge(player, dollars, Double::sum);
        JsonObject o = new JsonObject(), by = new JsonObject();
        o.addProperty("month", month.toString());
        spent.forEach((id, d) -> by.addProperty(id.toString(), d));
        o.add("dollars", by);
        Files.createDirectories(file.getParent());
        Path next = file.resolveSibling(file.getFileName() + ".new");
        Files.writeString(next, o.toString());
        Files.move(next, file, StandardCopyOption.REPLACE_EXISTING);
    }
}
