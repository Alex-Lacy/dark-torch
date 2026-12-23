package darktorch.claude;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * The one thing the mod needs from the Claude API: send a request to /v1/messages and get the whole reply. Java's own
 * HTTP client, because Anthropic's Java SDK is far too large to ship in a mod. Blocks, so call it off the game's threads;
 * interrupting the calling thread cancels the call. The key is never logged or put in a message.
 */
public final class Claude implements AutoCloseable {
    public static final URI ANTHROPIC = URI.create("https://api.anthropic.com");
    private static final String API_VERSION = "2026-10-21";
    private static final Duration CONNECT = Duration.ofSeconds(5);
    private static final long RETRY_AFTER_MS = 2000;

    /** Why there was no answer. */
    public enum Why {
        /** The key was refused, or the account can't pay. */
        KEY,
        /** This model isn't for this key. */
        MODEL,
        /** It could have gone past the budget, so it was never sent. */
        SPENT,
        /** The service failed, or could not be reached. */
        UNREACHED,
        /** The account has asked as much as it may this minute, here or anywhere else its key is used. */
        BUSY,
        /** It took too long. */
        SLOW,
        /** The model declined to answer (its own safeguards). */
        DECLINED,
        /** The reply was cut off, empty, or not in the form asked for, or the request itself was wrong. */
        BROKEN
    }

    public static final class Failure extends Exception {
        public final Why why;
        /** How long to wait before it is worth trying once more, or 0 if it isn't. */
        private final long againMs;

        Failure(Why why, String detail, long againMs) {
            super(detail);
            this.why = why;
            this.againMs = againMs;
        }

        public Failure(Why why, String detail) {
            this(why, detail, 0);
        }
    }

    /** Tokens as billed. {@code input} leaves out what was read from or written to the cache. */
    public record Usage(long input, long cacheWrite, long cacheRead, long output) {}

    public record Reply(String stop, JsonArray content, Usage usage) {
        /** The words of the reply, without its thinking or tool calls. */
        public String text() {
            StringBuilder s = new StringBuilder();
            for (JsonElement e : content) if (type(e).equals("text")) s.append(e.getAsJsonObject().get("text").getAsString());
            return s.toString().strip();
        }

        public static String type(JsonElement block) {
            return block.getAsJsonObject().get("type").getAsString();
        }
    }

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(CONNECT).build();
    private final URI service;
    private final String key;
    private final Guard guard;

    /** Asked before anything is sent whether there is room in the budget for the worst it could cost, and told when that is over. */
    interface Guard {
        boolean promise(double worst);

        void release(double worst);
    }

    Claude(URI service, String key, Guard guard) {
        this.service = service;
        this.key = key;
        this.guard = guard;
    }

    /** Without a budget, for tests. */
    public Claude(URI service, String key) {
        this(service, key, new Guard() {
            @Override
            public boolean promise(double worst) {
                return true;
            }

            @Override
            public void release(double worst) {}
        });
    }

    static HttpRequest.Builder request(URI service, String key) {
        return HttpRequest.newBuilder(service.resolve("/v1/messages")).header("content-type", "application/json").header("x-api-key", key).header("anthropic-version", API_VERSION);
    }

    /** Sends a request, trying once more if the service was busy or failed. {@code deadline} is a System.nanoTime(). */
    public Reply send(JsonObject body, long deadline) throws Failure, InterruptedException {
        double worst = Purse.worst(body);
        if (!guard.promise(worst)) throw new Failure(Why.SPENT, "it might have gone past the budget");
        try {
            return twice(body, deadline);
        } finally {
            guard.release(worst);
        }
    }

    private Reply twice(JsonObject body, long deadline) throws Failure, InterruptedException {
        try {
            return once(body, deadline);
        } catch (Failure f) {
            if (f.againMs == 0 || deadline - System.nanoTime() < TimeUnit.MILLISECONDS.toNanos(f.againMs + RETRY_AFTER_MS)) throw f;
            Thread.sleep(f.againMs);
            return once(body, deadline);
        }
    }

    private Reply once(JsonObject body, long deadline) throws Failure, InterruptedException {
        HttpRequest request = request(service, key).POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8)).build();
        CompletableFuture<HttpResponse<String>> call = http.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        HttpResponse<String> response;
        try {
            response = call.get(Math.max(1, deadline - System.nanoTime()), TimeUnit.NANOSECONDS);
        } catch (TimeoutException e) {
            throw new Failure(Why.SLOW, "no reply in time");
        } catch (ExecutionException e) {
            throw new Failure(Why.UNREACHED, String.valueOf(e.getCause()), RETRY_AFTER_MS);
        } finally {
            call.cancel(true); // does nothing once it has finished
        }
        int status = response.statusCode();
        if (status != 200) {
            String problem = problem(response.body());
            // An empty account is a plain 400, told apart only by its words.
            boolean key = status == 401 || status == 402 || status == 400 && problem.contains("credit balance");
            throw new Failure(key ? Why.KEY : status == 403 || status == 404 ? Why.MODEL : status == 429 ? Why.BUSY : status >= 500 ? Why.UNREACHED : Why.BROKEN,
                    "HTTP " + status + ": " + problem, status == 429 ? asked(response) : status >= 500 ? RETRY_AFTER_MS : 0);
        }
        try {
            JsonObject r = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonObject u = r.getAsJsonObject("usage");
            return new Reply(r.get("stop_reason").getAsString(), r.getAsJsonArray("content"),
                    new Usage(count(u, "input_tokens"), count(u, "cache_creation_input_tokens"), count(u, "cache_read_input_tokens"), count(u, "output_tokens")));
        } catch (JsonParseException | IllegalStateException | NullPointerException | ClassCastException | UnsupportedOperationException e) {
            throw new Failure(Why.BROKEN, "the reply could not be read");
        }
    }

    /** How long the service asks to be left alone for. */
    private static long asked(HttpResponse<?> response) {
        try {
            return Math.max(RETRY_AFTER_MS, (long) (Double.parseDouble(response.headers().firstValue("retry-after").orElse("0")) * 1000));
        } catch (NumberFormatException e) {
            return RETRY_AFTER_MS;
        }
    }

    private static long count(JsonObject usage, String name) {
        JsonElement e = usage.get(name);
        return e == null || e.isJsonNull() ? 0 : e.getAsLong();
    }

    /** The service's own words for what went wrong, kept short for the log. */
    private static String problem(String body) {
        String s = body;
        try {
            s = JsonParser.parseString(body).getAsJsonObject().getAsJsonObject("error").get("message").getAsString();
        } catch (RuntimeException e) {
            // Not the service's usual shape (a proxy's page, say): the start of it will do.
        }
        return s.length() > 300 ? s.substring(0, 300) : s;
    }

    /** Drops any call still running. Doesn't wait. */
    @Override
    public void close() {
        http.shutdownNow();
    }
}
