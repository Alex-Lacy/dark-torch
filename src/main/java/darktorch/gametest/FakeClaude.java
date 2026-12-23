package darktorch.gametest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

/**
 * A stand-in for the Claude API on this computer, so the Book of Raziel can be tested with no key and no cost. It
 * refuses, as the real one does, requests that break the rules the mod must keep. It isn't clever: it gives scripted
 * answers, or reads back the first passage it was handed.
 *
 * <p>To play against it: run {@code java -cp <classes and gson> darktorch.gametest.FakeClaude 8123 [script.json]}, then
 * start the game with {@code -Ddarktorch.claude.url=http://127.0.0.1:8123} and any text as the key.
 */
public final class FakeClaude implements AutoCloseable {
    /** What to say to a question that matches: search first if {@code search} is set, wait, then answer. */
    public record Line(Pattern question, String search, String answer, boolean reckoning, int waitMs) {
        public static Line of(String question, String search, String answer) {
            return new Line(Pattern.compile(question, Pattern.CASE_INSENSITIVE), search, answer, false, 0);
        }
    }

    /** How to rule on a plea that matches: the JSON the judge returns. Anything else scores nothing. */
    public record Rule(Pattern plea, String ruling) {}

    private static final Set<String> KNOWN = Set.of("model", "max_tokens", "system", "messages", "tools", "tool_choice", "output_config", "thinking");
    private final HttpServer server;
    public final List<Line> script = new CopyOnWriteArrayList<>();
    public final List<Rule> rules = new CopyOnWriteArrayList<>();
    /** Every request it accepted, and what was wrong with those it refused. */
    public final List<JsonObject> accepted = new CopyOnWriteArrayList<>();
    public final List<String> refused = new CopyOnWriteArrayList<>();
    /** Statuses or stop reasons to give to the next requests instead of an answer: "529", "refusal", "max_tokens", "garbage". */
    public final List<String> trouble = new CopyOnWriteArrayList<>();

    public FakeClaude(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getByAddress(new byte[] {127, 0, 0, 1}), port), 0);
        server.setExecutor(Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "fake-claude");
            t.setDaemon(true);
            return t;
        }));
        server.createContext("/", this::handle);
        server.start();
    }

    public URI url() {
        return URI.create("http://127.0.0.1:" + server.getAddress().getPort());
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private static final class Bad extends RuntimeException {
        final int status;

        Bad(int status, String why) {
            super(why);
            this.status = status;
        }
    }

    private static void need(boolean ok, String why) {
        if (!ok) throw new Bad(400, why);
    }

    private void handle(HttpExchange x) throws IOException {
        int status = 200;
        String out;
        try (x) {
            try {
                String raw = new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String next = trouble.isEmpty() ? "" : trouble.removeFirst();
                if (next.matches("\\d+")) throw new Bad(Integer.parseInt(next), "made to fail");
                if (!x.getRequestURI().getPath().equals("/v1/messages")) throw new Bad(404, "no such path");
                String key = x.getRequestHeaders().getFirst("x-api-key");
                if (key == null || key.isBlank() || key.equals("bad")) throw new Bad(401, "invalid x-api-key");
                need("2026-10-21".equals(x.getRequestHeaders().getFirst("anthropic-version")), "anthropic-version");
                JsonObject body = JsonParser.parseString(raw).getAsJsonObject();
                check(body);
                accepted.add(body);
                out = next.equals("garbage") ? "<html>not the API</html>" : reply(body, next).toString();
            } catch (Bad e) {
                status = e.status;
                refused.add(e.getMessage());
                JsonObject o = new JsonObject(), error = new JsonObject();
                error.addProperty("type", "error");
                error.addProperty("message", e.getMessage());
                o.add("error", error);
                out = o.toString();
            } catch (RuntimeException | InterruptedException e) {
                status = 400;
                refused.add("unreadable: " + e);
                out = "{}";
            }
            byte[] bytes = out.getBytes(StandardCharsets.UTF_8);
            x.getResponseHeaders().set("content-type", "application/json");
            x.sendResponseHeaders(status, bytes.length);
            x.getResponseBody().write(bytes);
        }
    }

    /** The rules of the real API that this mod could break. */
    private static void check(JsonObject body) {
        for (String k : body.keySet()) need(KNOWN.contains(k), k + ": Extra inputs are not permitted");
        need(body.get("model").getAsString().matches("claude-(haiku-5-5|sonnet-5-6|opus-5-6)"), "model: " + body.get("model"));
        need(body.get("max_tokens").getAsInt() >= 1, "max_tokens");
        if (body.has("output_config")) need(Set.of("low", "medium", "high").contains(body.getAsJsonObject("output_config").get("effort").getAsString()), "effort");
        if (body.has("tool_choice")) need(Set.of("auto", "none").contains(body.getAsJsonObject("tool_choice").get("type").getAsString()), "tool_choice");
        JsonArray messages = body.getAsJsonArray("messages");
        need(role(messages, 0).equals("user"), "messages: first message must use the user role");
        need(!role(messages, messages.size() - 1).equals("assistant"), "does not support assistant message prefill");
        Set<String> owed = new HashSet<>();
        for (int i = 0; i < messages.size(); i++) {
            String role = role(messages, i);
            JsonElement content = messages.get(i).getAsJsonObject().get("content");
            if (role.equals("system")) {
                need(role(messages, i - 1).equals("user"), "a system message must follow a user message");
                need(i == messages.size() - 1 || role(messages, i + 1).equals("assistant"), "a system message must be last or before an assistant message");
            }
            if (content.isJsonPrimitive()) {
                need(!content.getAsString().isBlank(), "text content blocks must be non-empty");
                need(owed.isEmpty(), "tool_use ids were found without tool_result blocks");
                continue;
            }
            Set<String> paid = new HashSet<>();
            for (JsonElement e : content.getAsJsonArray()) {
                JsonObject b = e.getAsJsonObject();
                switch (b.get("type").getAsString()) {
                    // A thinking block is good only while everything before it is just as it was.
                    case "thinking" -> need(b.get("signature").getAsString().equals(seal(body, i)), "thinking block: the conversation before it was changed");
                    case "tool_use" -> owed.add(b.get("id").getAsString());
                    case "tool_result" -> paid.add(b.get("tool_use_id").getAsString());
                    default -> { }
                }
            }
            if (role.equals("user")) {
                need(paid.equals(owed), "tool_use ids were found without tool_result blocks");
                owed.clear();
            }
        }
    }

    private static String role(JsonArray messages, int i) {
        return messages.get(i).getAsJsonObject().get("role").getAsString();
    }

    private static String seal(JsonObject body, int before) {
        StringBuilder s = new StringBuilder().append(body.get("system")).append(body.get("tools"));
        for (int i = 0; i < before; i++) s.append(body.getAsJsonArray("messages").get(i));
        return Integer.toHexString(s.toString().hashCode());
    }

    private JsonObject reply(JsonObject body, String trouble) throws InterruptedException {
        JsonArray messages = body.getAsJsonArray("messages");
        String asked = "", passages = "";
        int looked = 0;
        for (JsonElement e : messages) {
            JsonObject m = e.getAsJsonObject();
            if (m.get("role").getAsString().equals("system") && m.get("content").getAsString().contains("\n--- ")) passages = m.get("content").getAsString();
            if (!m.get("role").getAsString().equals("user")) continue;
            if (m.get("content").isJsonPrimitive()) asked = m.get("content").getAsString();
            else looked++;
        }
        Line line = null;
        for (Line l : script) if (l.question.matcher(asked).find()) {
            line = l;
            break;
        }
        JsonArray content = new JsonArray();
        JsonObject thinking = block("thinking", "thinking", "");
        thinking.addProperty("signature", seal(body, messages.size()));
        content.add(thinking);
        String stop = trouble.isEmpty() ? "end_turn" : trouble;
        JsonObject format = body.getAsJsonObject("output_config").getAsJsonObject("format");
        if (format != null && format.toString().contains("understanding")) {
            String plea = asked;
            content.add(block("text", "text", rules.stream().filter(r -> r.plea.matcher(plea).find()).map(Rule::ruling).findFirst()
                    .orElse("{\"understanding\":0,\"reason\":0,\"wit\":0,\"trick\":false,\"order\":false,\"lie\":false,\"heard\":false}")));
        } else if (!body.has("tools") && format == null) {
            content.add(block("text", "text", "They said: " + asked));
        } else if (format != null) {
            content.add(block("text", "text", "{\"kind\":\"" + (line != null && line.reckoning ? "reckoning" : "lookup") + "\"}"));
        } else if (trouble.isEmpty() && line != null && line.search != null && looked == 0) {
            JsonObject call = block("tool_use", "id", "toolu_" + messages.size()), input = new JsonObject();
            input.addProperty("query", line.search);
            call.addProperty("name", "consult_book");
            call.add("input", input);
            content.add(call);
            stop = "tool_use";
        } else if (trouble.isEmpty()) {
            if (line != null) Thread.sleep(line.waitMs);
            content.add(block("text", "text", line != null ? line.answer : "It is written: " + firstPassage(passages)));
        }
        JsonObject usage = new JsonObject(), out = new JsonObject();
        usage.addProperty("input_tokens", body.toString().length() / 4);
        usage.addProperty("output_tokens", 100);
        out.add("content", content);
        out.addProperty("stop_reason", stop);
        out.add("usage", usage);
        return out;
    }

    private static String firstPassage(String notes) {
        String[] parts = notes.split("\n--- .* ---\n");
        return parts.length < 2 ? "nothing." : parts[1].substring(0, Math.min(200, parts[1].length())).strip();
    }

    private static JsonObject block(String type, String key, String value) {
        JsonObject b = new JsonObject();
        b.addProperty("type", type);
        b.addProperty(key, value);
        return b;
    }

    /** Reads lines from a file: [{"question": regex, "search": words, "answer": text, "reckoning": true, "waitMs": 1500}], and rulings: [{"plea": regex, "ruling": {...}}]. */
    public void read(Path file) throws IOException {
        for (JsonElement e : JsonParser.parseString(Files.readString(file)).getAsJsonArray()) {
            JsonObject o = e.getAsJsonObject();
            if (o.has("plea")) rules.add(new Rule(Pattern.compile(o.get("plea").getAsString(), Pattern.CASE_INSENSITIVE), o.get("ruling").toString()));
            else script.add(new Line(Pattern.compile(o.get("question").getAsString(), Pattern.CASE_INSENSITIVE), o.has("search") ? o.get("search").getAsString() : null,
                    o.get("answer").getAsString(), o.has("reckoning") && o.get("reckoning").getAsBoolean(), o.has("waitMs") ? o.get("waitMs").getAsInt() : 0));
        }
    }

    public static void main(String[] args) throws Exception {
        FakeClaude fake = new FakeClaude(Integer.parseInt(args[0]));
        if (args.length > 1) fake.read(Path.of(args[1]));
        System.out.println("Pretending to be Claude at " + fake.url());
        Thread.currentThread().join();
    }
}
