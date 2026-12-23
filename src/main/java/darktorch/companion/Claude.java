package darktorch.companion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import darktorch.DarkTorchMod;
import darktorch.ModConfigs;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.loading.FMLPaths;
import org.jspecify.annotations.Nullable;

/**
 * The line to Claude, off unless the server's owner turns it on and gives it a key, and the count of what it has cost.
 * It never starts a request that could take the month over the limit in the settings. Answers come back on the
 * server's own thread. The key is only ever sent to Anthropic, and is never logged.
 *
 * <p>Written against the Messages API over plain HTTP, since Anthropic's Java library would have to be packed into
 * the mod with everything it depends on.
 */
final class Claude {
    private Claude() {}

    /** Where to ask. Changed only by tests, which answer for themselves. */
    static URI endpoint = URI.create("https://api.anthropic.com/v1/messages");
    /** Set only by tests; otherwise the key is looked up. */
    static @Nullable String testKey;
    /** Where the key and the count of what was spent are kept: the game's own folder, not a world. */
    static Path folder = FMLPaths.GAMEDIR.get().resolve("eleventh");

    /** Dollars for a million tokens in, and out. Anthropic's list prices on 10 December 2026. */
    private static final Map<String, double[]> PRICES = Map.of("claude-haiku-5-5", new double[] {0.1, 0.5}, "claude-sonnet-5-6", new double[] {2, 10}, "claude-sonnet-5-5", new double[] {2, 10},
            "claude-opus-5-6", new double[] {4, 20}, "claude-opus-5-5", new double[] {4, 20}, "claude-fable-5-2", new double[] {8, 40});
    /** A model that isn't listed is counted as dear as any there has been, so that the limit still holds. */
    private static final double[] UNKNOWN = {10, 50};

    private static @Nullable HttpClient client;
    private static @Nullable String key;
    private static long keyLookedFor = Long.MIN_VALUE;
    private static @Nullable YearMonth month;
    private static double spent, promised;
    /** Until when each model is to be left alone, because the account has asked it too much or it has too much to do. */
    private static final Map<String, Long> BUSY = new HashMap<>();
    private static boolean told;
    /** While it's being tried out, the count may not go past this either. */
    static double ceiling = Double.MAX_VALUE;
    /** Why there was no answer the last time there was none, for whoever is trying it out. */
    static String trouble = "";
    /** How that begins if there was an answer, and it was charged for, but it broke off. */
    static final String UNFINISHED = "it stopped with ";

    /** What came back, how many tokens it wrote for it, thinking and all, and what that cost. */
    record Reply(JsonObject answer, int written, double cost) {}

    static double[] price(String model) {
        return PRICES.getOrDefault(model, UNKNOWN);
    }

    private static @Nullable String key() {
        if (testKey != null) return testKey;
        long now = System.nanoTime();
        if (key == null && (keyLookedFor == Long.MIN_VALUE || now - keyLookedFor > 30_000_000_000L)) {
            keyLookedFor = now;
            Path file = folder.resolve("key.txt");
            try {
                if (Files.isRegularFile(file)) key = Files.readString(file).strip();
            } catch (IOException e) {
                DarkTorchMod.LOGGER.warn("The Eleventh can't read {}", file);
            }
            if (key == null || key.isEmpty()) key = System.getenv("ANTHROPIC_API_KEY");
            if (key != null && key.isBlank()) key = null;
        }
        return key;
    }

    /** Whether it may think with Claude at all: turned on, with a key. */
    static boolean on() {
        return ModConfigs.COMPANION_CLAUDE.getAsBoolean() && key() != null;
    }

    /** Whether this model said to come back later. That goes for the whole account, so for every Eleventh alike. */
    static boolean busy(String model) {
        Long until = BUSY.get(model);
        if (until == null) return false;
        if (System.nanoTime() - until < 0) return true;
        BUSY.remove(model);
        return false;
    }

    /** Too many questions (429), or too much to do (529): both say when to come back, or it is half a minute. */
    private static void busy(String model, HttpResponse<String> response) {
        double seconds = 30;
        try {
            seconds = Double.parseDouble(response.headers().firstValue("retry-after").orElse("30"));
        } catch (NumberFormatException e) {
            // It may also be a date; half a minute will do.
        }
        BUSY.put(model, System.nanoTime() + (long) (Math.clamp(seconds, 1, 600) * 1e9));
    }

    static double spent() {
        YearMonth now = YearMonth.now(ZoneOffset.UTC);
        if (now.equals(month)) return spent;
        boolean first = month == null;
        month = now;
        spent = 0;
        told = false;
        Path file = folder.resolve("spent.json");
        if (first && Files.isRegularFile(file)) try {
            JsonObject o = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            if (now.toString().equals(o.get("month").getAsString())) spent = o.get("dollars").getAsDouble();
        } catch (IOException | RuntimeException e) {
            // Better to stay quiet for a month than to forget what was spent.
            spent = Double.MAX_VALUE;
            DarkTorchMod.LOGGER.warn("The Eleventh can't read {}, so it won't ask Claude anything. Delete the file to start this month's count again.", file);
        }
        return spent;
    }

    /** For the tests, which count in a folder of their own. */
    static void forgetCount() {
        month = null;
        spent = promised = 0;
        BUSY.clear();
    }

    private static void spend(double dollars) {
        spent = spent() + dollars;
        JsonObject o = new JsonObject();
        o.addProperty("month", String.valueOf(month));
        o.addProperty("dollars", spent);
        try {
            Files.createDirectories(folder);
            Files.writeString(folder.resolve("spent.json"), o.toString());
        } catch (IOException e) {
            DarkTorchMod.LOGGER.warn("The Eleventh couldn't write down what it spent: {}", e.toString());
        }
    }

    /**
     * Asks, and hands the answer over on the server's thread: null if there was none, or it wasn't finished, or wasn't in
     * the shape asked for. False if it can't be asked at all just now.
     */
    static boolean ask(MinecraftServer server, String model, String effort, int mostTokens, Duration patience, String system, JsonArray messages, JsonObject shape, Consumer<@Nullable Reply> then) {
        if (!on() || busy(model)) return false;
        JsonObject format = new JsonObject(), output = new JsonObject(), body = new JsonObject();
        format.addProperty("type", "json_schema");
        format.add("schema", shape);
        output.addProperty("effort", effort);
        output.add("format", format);
        body.addProperty("model", model);
        body.addProperty("max_tokens", mostTokens);
        body.addProperty("system", system);
        body.add("messages", messages);
        body.add("output_config", output);
        String text = body.toString();
        double[] price = price(model);
        // At its very worst: a token for every two letters, and as long an answer as it may give.
        double worst = (text.length() / 2.0 * price[0] + mostTokens * price[1]) / 1e6;
        if (spent() + promised + worst > ceiling) return false;
        if (spent() + promised + worst > ModConfigs.COMPANION_CLAUDE_DOLLARS.getAsDouble()) {
            if (!told) DarkTorchMod.LOGGER.info("The Eleventh has used up its {} dollars for this month, and goes back to its own devices.", ModConfigs.COMPANION_CLAUDE_DOLLARS.getAsDouble());
            told = true;
            return false;
        }
        promised += worst;
        HttpRequest request = HttpRequest.newBuilder(endpoint).timeout(patience).header("content-type", "application/json").header("x-api-key", key()).header("anthropic-version", "2026-10-21")
                .POST(HttpRequest.BodyPublishers.ofString(text)).build();
        if (client == null) client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
        // Always from another thread: an answer that is there at once would otherwise be handed over before this returns,
        // and whoever asked would go on waiting for it for ever.
        client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).handleAsync((response, e) -> {
            server.execute(() -> {
                promised -= worst;
                Reply r = null;
                trouble = "";
                if (e != null) {
                    trouble = e.toString();
                    DarkTorchMod.LOGGER.warn("The Eleventh couldn't reach Claude: {}", trouble);
                    // It may have been answered, and charged for, after all; nobody can tell how much, so count the most.
                    if (e instanceof HttpTimeoutException || e.getCause() instanceof HttpTimeoutException) spend(worst);
                } else {
                    if (response.statusCode() == 429 || response.statusCode() == 529) busy(model, response);
                    r = read(response, price);
                }
                then.accept(r);
            });
            return null;
        });
        return true;
    }

    private static @Nullable Reply read(HttpResponse<String> response, double[] price) {
        if (response.statusCode() != 200) {
            String why = response.body();
            trouble = "HTTP " + response.statusCode() + ": " + (why.length() > 300 ? why.substring(0, 300) : why);
            DarkTorchMod.LOGGER.warn("The Eleventh asked Claude and got {}", trouble);
            return null;
        }
        try {
            JsonObject reply = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonObject u = reply.getAsJsonObject("usage");
            double cost = u == null ? 0 : (u.get("input_tokens").getAsDouble() * price[0] + u.get("output_tokens").getAsDouble() * price[1]) / 1e6;
            spend(cost);
            String stop = reply.get("stop_reason").getAsString();
            if (!"end_turn".equals(stop)) {
                trouble = UNFINISHED + stop;
                DarkTorchMod.LOGGER.warn("The Eleventh got no finished answer from Claude: {}", stop);
                return null;
            }
            JsonArray content = reply.getAsJsonArray("content");
            JsonObject answer = null;
            // Thinking comes first when there is any; the answer is the last piece of text.
            for (JsonElement block : content) {
                JsonObject b = block.getAsJsonObject();
                if ("text".equals(b.get("type").getAsString())) answer = JsonParser.parseString(b.get("text").getAsString()).getAsJsonObject();
            }
            return answer == null ? null : new Reply(answer, u == null ? 0 : u.get("output_tokens").getAsInt(), cost);
        } catch (RuntimeException e) {
            trouble = "its answer couldn't be read: " + e;
            DarkTorchMod.LOGGER.warn("The Eleventh couldn't make out Claude's answer: {}", e.toString());
            return null;
        }
    }

    // ---- saying what shape an answer has to have ----

    static JsonObject text() {
        JsonObject o = new JsonObject();
        o.addProperty("type", "string");
        return o;
    }

    static JsonObject whole() {
        JsonObject o = new JsonObject();
        o.addProperty("type", "integer");
        return o;
    }

    static JsonObject choice(Iterable<String> from) {
        JsonObject o = text();
        JsonArray all = new JsonArray();
        from.forEach(all::add);
        o.add("enum", all);
        return o;
    }

    static JsonObject list(JsonObject of) {
        JsonObject o = new JsonObject();
        o.addProperty("type", "array");
        o.add("items", of);
        return o;
    }

    /** An object with exactly these fields: a name, then its shape, and so on. */
    static JsonObject fields(Object... namesAndShapes) {
        JsonObject fields = new JsonObject(), o = new JsonObject();
        JsonArray required = new JsonArray();
        for (int i = 0; i < namesAndShapes.length; i += 2) {
            fields.add((String) namesAndShapes[i], (JsonObject) namesAndShapes[i + 1]);
            required.add((String) namesAndShapes[i]);
        }
        o.addProperty("type", "object");
        o.add("properties", fields);
        o.add("required", required);
        o.addProperty("additionalProperties", false);
        return o;
    }

    static JsonObject settings() {
        return list(fields("name", text(), "value", text()));
    }

    static JsonObject says(String who, JsonElement content) {
        JsonObject o = new JsonObject();
        o.addProperty("role", who);
        o.add("content", content);
        return o;
    }
}
