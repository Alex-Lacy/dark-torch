package darktorch.companion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import darktorch.DarkTorchMod;
import darktorch.claude.Account;
import darktorch.claude.Claude.Usage;
import darktorch.claude.ClaudeConfig;
import darktorch.claude.Purse;
import darktorch.claude.Relic;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jspecify.annotations.Nullable;

/**
 * The Eleventh's own line to Claude, on the key and the budget that everything in the mod shares (see {@link Account}).
 * It never starts a request that could take the month over its share. Answers come back on the server's own thread.
 */
final class Claude {
    private Claude() {}

    // ---- the server owner's settings, a section of config/darktorch-claude.toml ----

    private static final ModConfigSpec.Builder BUILDER = ClaudeConfig.BUILDER.comment("The Eleventh, the companion.").push("eleventh");

    static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Whether it may think with it: decide for itself what to do, and write itself new skills. Without it, it goes by its own simple rules.",
                    "What it sees round it (blocks, animals, what its owner carries and does) and what its owner says near it are then sent to whoever answers,",
                    "without names or places. Each owner is told so once, before anything is sent, and can turn it off for themselves with /eleventh simple.",
                    "Other players' words never are.")
            .define("enabled", true);
    static final ModConfigSpec.DoubleValue SHARE = BUILDER
            .comment("The most of dollarsPerMonth all Elevenths together may use, from 0 to 1.")
            .defineInRange("share", 0.5, 0.0, 1.0);
    static final ModConfigSpec.ConfigValue<String> MODEL = BUILDER
            .comment("The quick model. It decides what to do next (about 25 decisions for a cent), and has the first two goes at a new skill.")
            .define("model", "claude-haiku-5-5");
    static final ModConfigSpec.ConfigValue<String> LARGER_MODEL = BUILDER
            .comment("The larger model, for a new skill that the quick one has failed at twice. It gets one go, of at most about 6 cents with this one.",
                    "Set it to the same as model to never use a larger one.")
            .define("largerModel", "claude-sonnet-5-6");
    static final ModConfigSpec.IntValue HOURLY = BUILDER
            .comment("The most times one player's Eleventh may stop and think in an hour. Each player has a count of their own.")
            .defineInRange("thoughtsPerHour", 120, 0, 10000);
    static final ModConfigSpec.IntValue SKILLS = BUILDER
            .comment("How many new skills one Eleventh may try to work out in a Minecraft day.")
            .defineInRange("newSkillsPerDay", 3, 0, 100);
    static {
        BUILDER.pop();
    }

    static final Relic RELIC = new Relic() {
        @Override
        public String id() {
            return "eleventh";
        }

        @Override
        public boolean enabled() {
            return ENABLED.getAsBoolean();
        }

        @Override
        public double share() {
            return SHARE.getAsDouble();
        }

        @Override
        public Component state() {
            String how = !enabled() ? "off" : Account.current().left(this) <= 0 ? "spent" : Tryout.going() ? "testing" : "awake";
            return Component.translatable("commands.darktorch.eleventh." + how);
        }

        @Override
        public void reload() {
            told = false;
        }

        @Override
        public boolean test(CommandSourceStack asker, double most, Consumer<Component> done) {
            return Tryout.begin(asker, most, done);
        }
    };

    static void register() {
        Account.add(RELIC);
    }

    // ---- asking ----

    private static @Nullable HttpClient client;
    /** Set aside for what is on its way, so that a try-out keeps within its limit too. */
    private static double promised;
    private static boolean told;
    /** While it's being tried out, what it has cost may not go past this either. */
    static double ceiling = Double.MAX_VALUE;
    /** Why there was no answer the last time there was none, for whoever is trying it out. */
    static String trouble = "";
    /** How that begins if there was an answer, and it was charged for, but it broke off. */
    static final String UNFINISHED = "it stopped with ";

    /** Who a cost is put down to when no player's Eleventh asked: a try-out from the console. */
    static final UUID NOBODY = new UUID(0, 0);

    /** What came back, how many tokens it wrote for it, thinking and all, and what that cost. */
    record Reply(JsonObject answer, int written, double cost) {}

    /** Whether it may think with Claude at all: turned on, with a key that works. */
    static boolean on() {
        return ENABLED.getAsBoolean() && Account.current().state() == Account.State.READY;
    }

    /** Whether this model said to come back later. That goes for the whole account, so for every Eleventh alike. */
    static boolean busy(String model) {
        return Account.current().busy(model);
    }

    static double spent() {
        return Account.current().spent(RELIC);
    }

    /** Too many questions (429), or too much to do (529): both say when to come back, or it is half a minute. */
    private static void busy(Account account, String model, HttpResponse<String> response) {
        double seconds = 30;
        try {
            seconds = Double.parseDouble(response.headers().firstValue("retry-after").orElse("30"));
        } catch (NumberFormatException e) {
            // It may also be a date; half a minute will do.
        }
        account.busyFor(model, (long) (Math.clamp(seconds, 1, 600) * 1000));
    }

    /**
     * Asks for {@code who}, and hands the answer over on the server's thread: null if there was none, or it wasn't
     * finished, or wasn't in the shape asked for. False if it can't be asked at all just now.
     */
    static boolean ask(MinecraftServer server, UUID who, String model, String effort, int mostTokens, Duration patience, String system, JsonArray messages, JsonObject shape, Consumer<@Nullable Reply> then) {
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
        // The same one to the end, whatever is loaded or swapped meanwhile.
        Account account = Account.current();
        double worst = Purse.worst(body);
        if (spent() + promised + worst > ceiling) return false;
        if (!account.promise(RELIC, worst)) {
            if (!told) DarkTorchMod.LOGGER.info("The Eleventh has used up its share of this month's budget for Claude, and goes back to its own devices.");
            told = true;
            return false;
        }
        promised += worst;
        HttpRequest request = account.request().timeout(patience).POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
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
                    if (e instanceof HttpTimeoutException || e.getCause() instanceof HttpTimeoutException) account.spend(RELIC, who, worst);
                } else r = read(account, who, model, response);
                account.release(worst);
                then.accept(r);
            });
            return null;
        });
        return true;
    }

    private static @Nullable Reply read(Account account, UUID who, String model, HttpResponse<String> response) {
        int status = response.statusCode();
        if (status != 200) {
            String why = response.body();
            trouble = "HTTP " + status + ": " + (why.length() > 300 ? why.substring(0, 300) : why);
            DarkTorchMod.LOGGER.warn("The Eleventh asked Claude and got {}", trouble);
            if (status == 429 || status == 529) busy(account, model, response);
            // An empty account is a plain 400, told apart only by its words.
            if (status == 401 || status == 402 || status == 400 && why.contains("credit balance")) account.refused(trouble);
            return null;
        }
        try {
            JsonObject reply = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonObject u = reply.getAsJsonObject("usage");
            Usage used = new Usage(count(u, "input_tokens"), count(u, "cache_creation_input_tokens"), count(u, "cache_read_input_tokens"), count(u, "output_tokens"));
            double cost = Purse.cost(model, used);
            account.spend(RELIC, who, cost);
            String stop = reply.get("stop_reason").getAsString();
            if (!"end_turn".equals(stop)) {
                trouble = UNFINISHED + stop;
                DarkTorchMod.LOGGER.warn("The Eleventh got no finished answer from Claude: {}", stop);
                return null;
            }
            JsonObject answer = null;
            // Thinking comes first when there is any; the answer is the last piece of text.
            for (JsonElement block : reply.getAsJsonArray("content")) {
                JsonObject b = block.getAsJsonObject();
                if ("text".equals(b.get("type").getAsString())) answer = JsonParser.parseString(b.get("text").getAsString()).getAsJsonObject();
            }
            return answer == null ? null : new Reply(answer, (int) used.output(), cost);
        } catch (RuntimeException e) {
            trouble = "its answer couldn't be read: " + e;
            DarkTorchMod.LOGGER.warn("The Eleventh couldn't make out Claude's answer: {}", e.toString());
            return null;
        }
    }

    private static long count(@Nullable JsonObject usage, String name) {
        JsonElement n = usage == null ? null : usage.get(name);
        return n == null || n.isJsonNull() ? 0 : n.getAsLong();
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
