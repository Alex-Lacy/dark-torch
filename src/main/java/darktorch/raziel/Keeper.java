package darktorch.raziel;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import darktorch.DarkTorchMod;
import darktorch.raziel.core.Book;
import darktorch.raziel.core.Claude;
import darktorch.raziel.core.Leaf;
import darktorch.raziel.core.Oracle;
import darktorch.raziel.core.Purse;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

/**
 * Raziel himself, one for each running server. Holds the Book, the key, the limits and who is mid-sitting. Everything
 * public is called on the server's thread; the talking to Claude happens on two threads of its own, and answers are
 * handed back to the server's thread.
 */
final class Keeper implements AutoCloseable {
    static final int LONGEST_QUESTION = 300;
    private static final int AT_ONCE = 2, WAITING = 6;
    private static final int KEPT_EXCHANGES = 6;
    private static final long SITTING_MS = 30 * 60_000L;
    /** After this many failures in a row he rests, rather than keep everyone waiting for nothing. */
    private static final int FAILURES = 3;
    private static final long REST_MS = 5 * 60_000L;

    /** Why he is asleep. */
    enum Sleep { AWAKE, NO_KEY, BAD_KEY, SPENT, SHARE_SPENT, RESTING, NO_COUNT }

    /** How a question came out. FELL_OPEN is a page of the Book, word for word, with no model involved. The rest are short lines from him. */
    enum Outcome { ANSWER, FELL_OPEN, NO_MARKS, BLANK_LEAF, DECLINED, WAIT, BUSY, NOTICE, BLOCKED, DISTRESS }

    /** {@code numbers}: those in the text that stand written in the Book. */
    record Reply(Outcome outcome, String title, String text, List<String> numbers, int waitSeconds) {
        static Reply of(Outcome outcome, int waitSeconds) {
            return new Reply(outcome, "", "", List.of(), waitSeconds);
        }
    }

    /** One exchange, with the numbers in his answer that he read in the Book. */
    record Said(String question, String answer, List<String> numbers) {}

    private static final class Sitting {
        final Deque<Said> said = new ArrayDeque<>();
        long last;
    }

    /** What the last answer was drawn from, for /raziel why. */
    record Traced(String asker, String question, String model, List<String> passages, double dollars) {}

    private final MinecraftServer server;
    private final Path folder;
    private final Book book;
    private final String persona;
    private final ThreadPoolExecutor threads;
    private final Set<UUID> asking = new HashSet<>();
    private final Map<UUID, Sitting> sittings = new HashMap<>();
    private final Map<UUID, Long> nextAt = new HashMap<>();
    private Purse purse;
    private Claude claude;
    private boolean badKey;
    private int failures;
    private long restUntil;
    private Traced last;

    private static Keeper current;

    /** The running server's keeper, or null if no server is running. */
    static Keeper current() {
        return current;
    }

    static void open(MinecraftServer server) {
        current = new Keeper(server, FMLPaths.GAMEDIR.get().resolve("raziel"));
        current.wake();
    }

    static void shut() {
        if (current != null) current.close();
        current = null;
    }

    Keeper(MinecraftServer server, Path folder) {
        this.server = server;
        this.folder = folder;
        book = readBook();
        persona = readText("persona.md");
        threads = new ThreadPoolExecutor(AT_ONCE, AT_ONCE, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(WAITING), r -> {
            Thread t = new Thread(r, "Raziel");
            t.setDaemon(true);
            return t;
        });
        pruneLog();
    }

    private static InputStream resource(String name) throws IOException {
        InputStream in = Keeper.class.getResourceAsStream("/darktorch_raziel/" + name);
        if (in == null) throw new IOException("missing from the jar: " + name);
        return in;
    }

    private static Book readBook() {
        try (var in = new InputStreamReader(resource("book.json"), StandardCharsets.UTF_8)) {
            return Book.read(in, mod -> ModList.get().isLoaded(mod));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String readText(String name) {
        try (InputStream in = resource(name)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).strip();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Looks for the key and the month's count again, and ends any rest. */
    void wake() {
        String key = System.getenv("DARKTORCH_RAZIEL_KEY");
        Path file = folder.resolve("key.txt");
        if (key == null || key.isBlank()) {
            try {
                key = Files.exists(file) ? Files.readString(file) : "";
            } catch (IOException e) {
                DarkTorchMod.LOGGER.error("Book of Raziel: can't read {}", file);
                key = "";
            }
        }
        // For testing against a stand-in on this computer (see darktorch.gametest.FakeClaude).
        String url = System.getProperty("darktorch.raziel.url");
        wake(url == null ? Claude.ANTHROPIC : URI.create(url), key.strip());
    }

    void wake(URI service, String key) {
        // A question already on its way keeps its old client, and is counted when it ends.
        claude = null;
        badKey = false;
        failures = 0;
        restUntil = 0;
        // Once read, the count stays the same one, or what is being spent meanwhile would be lost.
        if (purse == null) try {
            purse = new Purse(folder.resolve("spent.json"), YearMonth::now);
        } catch (IOException e) {
            DarkTorchMod.LOGGER.error("Book of Raziel: asleep, because {}", e.getMessage());
        }
        if (key.isEmpty()) {
            DarkTorchMod.LOGGER.info("Book of Raziel: no key, so he sleeps and the Book only searches its own pages. See config/darktorch-raziel.toml.");
            return;
        }
        if (!key.matches("[\\x21-\\x7E]+")) {
            badKey = true;
            DarkTorchMod.LOGGER.error("Book of Raziel: the key has spaces or odd characters in it, so it wasn't used.");
            return;
        }
        claude = new Claude(service, key);
        for (String model : List.of(RazielConfig.MODEL.get(), RazielConfig.DEEP_MODEL.get()))
            if (!Purse.knows(model)) DarkTorchMod.LOGGER.warn("Book of Raziel: no price known for {}, so it is counted as if it were the dearest.", model);
        DarkTorchMod.LOGGER.info("Book of Raziel: awake, on {} and {}, with a budget of ${} a month.", RazielConfig.MODEL.get(), RazielConfig.DEEP_MODEL.get(), RazielConfig.MONTHLY_BUDGET.get());
    }

    /** Whether he can answer at all just now. */
    Sleep sleep() {
        if (badKey) return Sleep.BAD_KEY;
        if (claude == null) return Sleep.NO_KEY;
        if (purse == null) return Sleep.NO_COUNT;
        if (System.currentTimeMillis() < restUntil) return Sleep.RESTING;
        return purse.total() >= RazielConfig.MONTHLY_BUDGET.get() ? Sleep.SPENT : Sleep.AWAKE;
    }

    /** Whether he can answer this player. */
    Sleep sleep(ServerPlayer p) {
        Sleep s = sleep();
        return s == Sleep.AWAKE && !server.isSingleplayerOwner(p.nameAndId())
                && purse.by(p.getUUID()) >= RazielConfig.MONTHLY_BUDGET.get() * RazielConfig.PLAYER_SHARE.get() ? Sleep.SHARE_SPENT : s;
    }

    Marks.Mark marks(ServerPlayer p) {
        return Marks.of(server).today(p.getUUID());
    }

    /** Whether this player must read and accept the notice before anything they type is sent anywhere. */
    boolean owesNotice(ServerPlayer p) {
        return sleep(p) == Sleep.AWAKE && !marks(p).accepted();
    }

    void accept(ServerPlayer p) {
        Marks.of(server).accept(p.getUUID());
    }

    /** What this player and he have said in this sitting, oldest first. */
    List<Said> said(ServerPlayer p) {
        Sitting s = sittings.get(p.getUUID());
        if (s == null) return List.of();
        if (System.currentTimeMillis() - s.last > SITTING_MS) {
            sittings.remove(p.getUUID());
            return List.of();
        }
        return List.copyOf(s.said);
    }

    int waitSeconds(ServerPlayer p) {
        return (int) Math.max(0, (nextAt.getOrDefault(p.getUUID(), 0L) - System.currentTimeMillis() + 999) / 1000);
    }

    /**
     * Asks for a player. {@code done} is run once, on the server's thread. True if he has gone to think about it. If they
     * leave meanwhile he still finishes: it has been paid for, it counts as theirs, and the answer is there when they return.
     */
    boolean ask(ServerPlayer p, String typed, Consumer<Reply> done) {
        UUID id = p.getUUID();
        String text = typed.strip().replaceAll("\\p{Cntrl}+", " ");
        if (text.isEmpty()) return false;
        if (text.length() > LONGEST_QUESTION) text = text.substring(0, LONGEST_QUESTION);
        Reply now = null;
        if (RazielConfig.BLOCKED.get().stream().anyMatch(p.getGameProfile().name()::equalsIgnoreCase)) now = Reply.of(Outcome.BLOCKED, 0);
        else if (asking.contains(id)) now = Reply.of(Outcome.BUSY, 1);
        else if (waitSeconds(p) > 0) now = Reply.of(Outcome.WAIT, waitSeconds(p));
        else if (sleep(p) != Sleep.AWAKE) now = fallOpen(p, text);
        else if (!marks(p).accepted()) now = Reply.of(Outcome.NOTICE, 0);
        else if (marks(p).asked() >= RazielConfig.QUESTIONS_A_DAY.get()) {
            Reply leaf = fallOpen(p, text);
            now = leaf.outcome() == Outcome.DISTRESS ? leaf : new Reply(Outcome.NO_MARKS, leaf.title(), leaf.text(), leaf.numbers(), leaf.waitSeconds());
        }
        if (now != null) {
            done.accept(now);
            return false;
        }
        Oracle.Question q = new Oracle.Question(text, Deeds.record(p), said(p).stream().map(s -> new Oracle.Exchange(s.question(), s.answer())).toList(), marks(p).deep() < RazielConfig.DEEP_A_DAY.get());
        String name = p.getGameProfile().name(), model = RazielConfig.MODEL.get(), deepModel = RazielConfig.DEEP_MODEL.get();
        Claude claude = this.claude;
        Oracle oracle = new Oracle(claude, book, persona, model, deepModel);
        Purse purse = this.purse;
        try {
            threads.execute(() -> {
                double[] dollars = {0};
                Oracle.Answer answer = null;
                Claude.Failure failure = null;
                try {
                    answer = oracle.ask(q, (m, usage) -> {
                        double d = Purse.cost(m, usage);
                        dollars[0] += d;
                        try {
                            purse.spend(id, d);
                        } catch (IOException e) {
                            DarkTorchMod.LOGGER.error("Book of Raziel: can't write down what was spent: {}", e.toString());
                        }
                    });
                } catch (Claude.Failure f) {
                    failure = f;
                } catch (InterruptedException e) {
                    return; // The server is stopping.
                } catch (RuntimeException e) {
                    DarkTorchMod.LOGGER.error("Book of Raziel: a question failed", e);
                }
                log(name, q.text(), answer, failure, dollars[0], answer != null && answer.deep() ? deepModel : model);
                Oracle.Answer a = answer;
                Claude.Failure f = failure;
                server.execute(() -> settle(id, q.text(), a, f, dollars[0], a != null && a.deep() ? deepModel : model, claude, done));
            });
            asking.add(id);
            return true;
        } catch (RejectedExecutionException e) {
            done.accept(Reply.of(Outcome.BUSY, 3));
            return false;
        }
    }

    private void settle(UUID id, String text, Oracle.Answer a, Claude.Failure f, double dollars, String model, Claude asked, Consumer<Reply> done) {
        asking.remove(id);
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        int wait = RazielConfig.SECONDS_BETWEEN.get();
        nextAt.put(id, System.currentTimeMillis() + wait * 1000L);
        if (a != null) {
            failures = 0;
            Marks.of(server).count(id, a.deep());
            Sitting s = sittings.computeIfAbsent(id, k -> new Sitting());
            s.last = System.currentTimeMillis();
            s.said.add(new Said(text, a.text(), a.numbers()));
            if (s.said.size() > KEPT_EXCHANGES) s.said.removeFirst();
            last = new Traced(p == null ? "" : p.getGameProfile().name(), text, model, a.passages(), dollars);
            done.accept(new Reply(Outcome.ANSWER, "", a.text(), a.numbers(), wait));
            return;
        }
        // Our failure or the service's, so it takes no mark.
        if (f != null) DarkTorchMod.LOGGER.warn("Book of Raziel: no answer ({}): {}", f.why, f.getMessage());
        if (f != null && f.why == Claude.Why.DECLINED) {
            done.accept(Leaf.distress(text) ? Reply.of(Outcome.DISTRESS, wait) : Reply.of(Outcome.DECLINED, wait));
            return;
        }
        if (asked != claude) {
            // He has been woken since, perhaps with a new key, so this says nothing about how he is now.
        } else if (f != null && f.why == Claude.Why.KEY) badKey = true;
        else if (++failures >= FAILURES) {
            failures = 0;
            restUntil = System.currentTimeMillis() + REST_MS;
        }
        if (p != null) done.accept(fallOpen(p, text));
    }

    /** With no model at all: the written page that best matches, word for word. */
    private Reply fallOpen(ServerPlayer p, String text) {
        if (Leaf.distress(text)) return Reply.of(Outcome.DISTRESS, 1);
        nextAt.put(p.getUUID(), System.currentTimeMillis() + 1000);
        return Leaf.best(book, text).map(l -> new Reply(Outcome.FELL_OPEN, l.title(), l.text(), Oracle.numbers(l.text()), 1)).orElse(Reply.of(Outcome.BLANK_LEAF, 1));
    }

    boolean thinking(UUID player) {
        return asking.contains(player);
    }

    Traced last() {
        return last;
    }

    double spent() {
        return purse == null ? 0 : purse.total();
    }

    // ---- The log ----

    /** One line of JSON a question, one file a day, for operators. Called off the server's thread. */
    private synchronized void log(String who, String text, Oracle.Answer a, Claude.Failure f, double dollars, String model) {
        if (RazielConfig.KEEP_LOG_DAYS.get() == 0) return;
        JsonObject o = new JsonObject();
        o.addProperty("time", LocalTime.now().withNano(0).toString());
        o.addProperty("player", who);
        o.addProperty("question", text);
        o.addProperty(a != null ? "answer" : "failed", a != null ? a.text() : f == null ? "error" : f.why + ": " + f.getMessage());
        o.addProperty("model", model);
        o.addProperty("dollars", dollars);
        if (a != null) {
            JsonArray read = new JsonArray();
            a.passages().forEach(read::add);
            o.add("passages", read);
        }
        try {
            Path file = folder.resolve("log").resolve(LocalDate.now() + ".jsonl");
            if (!Files.exists(file)) pruneLog();
            Files.createDirectories(file.getParent());
            Files.writeString(file, o + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            DarkTorchMod.LOGGER.error("Book of Raziel: can't write the log: {}", e.toString());
        }
    }

    /** Deletes our own dated log files once they are too old. */
    private void pruneLog() {
        Path dir = folder.resolve("log");
        if (!Files.isDirectory(dir)) return;
        LocalDate oldest = LocalDate.now().minusDays(RazielConfig.KEEP_LOG_DAYS.get());
        List<Path> files = new ArrayList<>();
        try (var list = Files.list(dir)) {
            list.forEach(files::add);
            for (Path file : files) {
                String name = file.getFileName().toString();
                if (!name.endsWith(".jsonl")) continue;
                try {
                    if (LocalDate.parse(name.substring(0, name.length() - 6)).isBefore(oldest)) Files.delete(file);
                } catch (DateTimeParseException notOurs) {
                    // Something else someone put here.
                }
            }
        } catch (IOException e) {
            DarkTorchMod.LOGGER.error("Book of Raziel: can't tidy the log: {}", e.toString());
        }
    }

    /** Drops whatever he was in the middle of, and waits two seconds at most. */
    @Override
    public void close() {
        threads.shutdownNow();
        if (claude != null) claude.close();
        try {
            if (!threads.awaitTermination(2, TimeUnit.SECONDS)) DarkTorchMod.LOGGER.warn("Book of Raziel: a question was still running when the server stopped.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
