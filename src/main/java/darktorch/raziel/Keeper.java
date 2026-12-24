package darktorch.raziel;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import darktorch.DarkTorchMod;
import darktorch.raziel.core.Book;
import darktorch.claude.Claude;
import darktorch.raziel.core.Doubt;
import darktorch.raziel.core.Leaf;
import darktorch.raziel.core.Oracle;
import darktorch.raziel.core.Plea;
import darktorch.claude.Account;
import darktorch.claude.Purse;
import darktorch.raziel.core.Reckoner;
import darktorch.raziel.core.Seals;
import darktorch.raziel.core.Tryout;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.fml.ModList;

/**
 * Raziel himself, one for each running server. Holds the Book, the limits and who is mid-sitting. Everything
 * public is called on the server's thread; the talking to Claude happens on two threads of its own, and answers are
 * handed back to the server's thread.
 */
final class Keeper implements AutoCloseable {
    static final int LONGEST_QUESTION = 300;
    private static final int AT_ONCE = 2, WAITING = 6;
    private static final int KEPT_EXCHANGES = 6, KEPT_TYPED = 20;
    /** Ticks between a seal opening and the bell. */
    static final int SILENCE = 20;
    private static final long SITTING_MS = 30 * 60_000L;
    /** After this many failures in a row he rests, rather than keep everyone waiting for nothing. */
    private static final int FAILURES = 3;
    private static final long REST_MS = 5 * 60_000L;
    /** A new account may ask only so much a minute. */
    private static final long TRY_AGAIN_MS = 30_000;

    /** Why he is asleep. */
    enum Sleep { AWAKE, OFF, NO_KEY, BAD_KEY, SPENT, SHARE_SPENT, RESTING, NO_COUNT }

    /** How a question came out. NO_BOOK is a plea to the machine, which can't hear one. FELL_OPEN is an answer out of the written pages, with no model involved, BLANK_LEAF is none, with some things to ask of instead, and HELLO to THANKS answer small talk the same way. OPENED and the four after it, and OPEN_ALREADY, are for pleas. The rest are short lines from him. */
    enum Outcome { ANSWER, FELL_OPEN, NO_MARKS, BLANK_LEAF, DECLINED, WAIT, BUSY, NOTICE, BLOCKED, DISTRESS, OPENED, UNMOVED, UNHEARD, NO_PLEAS, ASLEEP, OPEN_ALREADY, NO_BOOK, HELLO, WHO, HELP, THANKS }

    /** {@code marked}: the pieces of the text to colour. From him, the numbers that stand written in the Book. From the machine, whatever could be a lie. */
    record Reply(Outcome outcome, String title, String text, List<String> marked, int waitSeconds) {
        static Reply of(Outcome outcome, int waitSeconds) {
            return new Reply(outcome, "", "", List.of(), waitSeconds);
        }
    }

    /** One exchange, with the pieces of the answer to colour, as in a {@link Reply}. */
    record Said(String question, String answer, List<String> marked) {}

    private static final class Sitting {
        final Deque<Said> said = new ArrayDeque<>();
        /** Everything they have typed, oldest first, for the judge of a plea. */
        final Deque<String> typed = new ArrayDeque<>();
        /** The seals they have come up against, which they may plead for. */
        final Set<String> touched = new HashSet<>();
        long last;
    }

    /** What the last answer was drawn from, for /raziel why. */
    record Traced(String asker, String question, String model, List<String> passages, double dollars) {}

    private final MinecraftServer server;
    private final Account account;
    private final Book book;
    private final String persona, judge, machinePersona;
    private final ThreadPoolExecutor threads;
    /** Whose questions are being answered, and by whom. */
    private final Map<UUID, Mode> asking = new HashMap<>();
    private final Map<UUID, Sitting> sittings = new HashMap<>();
    /** The machine's, kept apart so that neither is ever sent, or shown to have said, what the other told them. */
    private final Map<UUID, Sitting> machineSittings = new HashMap<>();
    private Mode trial = Mode.ALONE;
    /** Made when the machine is first asked something. */
    private Doubt doubt;
    /** For the machine's lies. Tests load them. */
    java.util.function.DoubleSupplier dice = () -> java.util.concurrent.ThreadLocalRandom.current().nextDouble();
    /** Seconds between one player's questions. Tests set it here, because the settings file may be read again at any moment. */
    java.util.function.IntSupplier between = RazielConfig.SECONDS_BETWEEN::get;
    private final Map<UUID, Long> nextAt = new HashMap<>();
    private Claude claude;
    private int failures;
    private long restUntil;
    private Traced last;
    /** The breaking of a seal, still to be told to the server: ticks left, and what to do. */
    private record Bell(int[] ticks, Runnable ring) {}
    private final List<Bell> bells = new ArrayList<>();

    private static Keeper current;

    /** The running server's keeper, or null if no server is running. */
    static Keeper current() {
        return current;
    }

    static void open(MinecraftServer server) {
        current = new Keeper(server, Account.current());
        current.wake();
    }

    static void shut() {
        if (current != null) current.close();
        current = null;
    }

    Keeper(MinecraftServer server, Account account) {
        this.server = server;
        this.account = account;
        book = readBook();
        persona = readText("persona.md");
        judge = readText("judge.md");
        machinePersona = readText("machine.md");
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

    /** Begins afresh with the account as it now is, and ends any rest. */
    void wake() {
        // A question already on its way keeps its old line, and is counted when it ends.
        claude = null;
        failures = 0;
        restUntil = 0;
        if (account.state() != Account.State.READY || !RazielConfig.ENABLED.get()) {
            DarkTorchMod.LOGGER.info("Book of Raziel: he sleeps, and the Book only searches its own pages. /darktorch claude says why.");
            return;
        }
        claude = account.line(Raziel.RELIC);
        for (String model : List.of(RazielConfig.MODEL.get(), RazielConfig.DEEP_MODEL.get()))
            if (!Purse.knows(model)) DarkTorchMod.LOGGER.warn("Book of Raziel: no price known for {}, so it is counted as if it were the dearest.", model);
        DarkTorchMod.LOGGER.info("Book of Raziel: awake, on {} and {}, with ${} left this month.", RazielConfig.MODEL.get(), RazielConfig.DEEP_MODEL.get(), String.format("%.2f", account.left(Raziel.RELIC)));
    }

    /** Whether he can answer at all just now. */
    Sleep sleep() {
        if (!RazielConfig.ENABLED.get()) return Sleep.OFF;
        switch (account.state()) {
            case OFF -> { return Sleep.OFF; }
            case NO_KEY -> { return Sleep.NO_KEY; }
            case BAD_KEY -> { return Sleep.BAD_KEY; }
            case NO_COUNT -> { return Sleep.NO_COUNT; }
            case READY -> {}
        }
        // Turned on again in the settings file, without a word to him.
        if (claude == null) claude = account.line(Raziel.RELIC);
        if (System.currentTimeMillis() < restUntil) return Sleep.RESTING;
        return account.left(Raziel.RELIC) <= 0 ? Sleep.SPENT : Sleep.AWAKE;
    }

    /** Whether he can answer this player. */
    Sleep sleep(ServerPlayer p) {
        Sleep s = sleep();
        return s == Sleep.AWAKE && !server.isSingleplayerOwner(p.nameAndId())
                && account.spent(Raziel.RELIC, p.getUUID()) >= Account.budget() * RazielConfig.SHARE.get() * RazielConfig.PLAYER_SHARE.get() ? Sleep.SHARE_SPENT : s;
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

    /**
     * Has every Book that stands by itself answer as if it sat in the machine, or were the machine without one, until the
     * server stops. For trying it out without building one.
     */
    void pretend(Mode mode) {
        trial = mode;
    }

    /** Who answers at a Book that stands by itself, or for a command. */
    Mode mode() {
        return trial;
    }

    private Sitting sitting(UUID player) {
        return sitting(sittings, player);
    }

    private static Sitting sitting(Map<UUID, Sitting> among, UUID player) {
        Sitting s = among.get(player);
        if (s == null || s.last > 0 && System.currentTimeMillis() - s.last > SITTING_MS) among.put(player, s = new Sitting());
        return s;
    }

    private Doubt doubt() {
        if (doubt == null) doubt = new Doubt(Names.all(server.registryAccess()));
        return doubt;
    }

    /** What this player and he have said in this sitting, oldest first. */
    List<Said> said(ServerPlayer p) {
        return said(p, Mode.ALONE);
    }

    List<Said> said(ServerPlayer p, Mode mode) {
        return List.copyOf(sitting(mode == Mode.MACHINE ? machineSittings : sittings, p.getUUID()).said);
    }

    /** A seal as one player sees it. {@code first}: who broke it first in this world, or empty. */
    record Mark(Seals.Entry seal, boolean met, boolean open, boolean canPlead, String first) {}

    List<Mark> seals(ServerPlayer p) {
        Annals annals = Annals.of(server);
        Seals.Life life = Deeds.life(p);
        Sitting s = sitting(p.getUUID());
        return book.seals().seals().stream().map(e -> {
            boolean open = e.openTo(life);
            return new Mark(e, open || annals.met(p.getUUID(), e.id()), open, !open && s.touched.contains(e.id()), annals.first(e.id()));
        }).toList();
    }

    int waitSeconds(ServerPlayer p) {
        return (int) Math.max(0, (nextAt.getOrDefault(p.getUUID(), 0L) - System.currentTimeMillis() + 999) / 1000);
    }

    private static String tidy(String typed) {
        String text = typed.strip().replaceAll("\\p{Cntrl}+", " ");
        return text.length() > LONGEST_QUESTION ? text.substring(0, LONGEST_QUESTION) : text;
    }

    /** Why nothing they type can go to him just now, or null if it can. */
    private Reply barred(ServerPlayer p) {
        if (RazielConfig.BLOCKED.get().stream().anyMatch(p.getGameProfile().name()::equalsIgnoreCase)) return Reply.of(Outcome.BLOCKED, 0);
        if (asking.containsKey(p.getUUID())) return Reply.of(Outcome.BUSY, 1);
        if (waitSeconds(p) > 0) return Reply.of(Outcome.WAIT, waitSeconds(p));
        if (sleep(p) != Sleep.AWAKE) return Reply.of(Outcome.ASLEEP, 0);
        return marks(p).accepted() ? null : Reply.of(Outcome.NOTICE, 0);
    }

    private Oracle.Question question(ServerPlayer p, String text) {
        return new Oracle.Question(text, Deeds.record(p), book.seals().asOfNow(Deeds.life(p)), said(p).stream().map(s -> new Oracle.Exchange(s.question(), s.answer())).toList(),
                marks(p).deep() < RazielConfig.DEEP_A_DAY.get());
    }

    /**
     * Asks for a player. {@code done} is run once, on the server's thread. True if he has gone to think about it. If they
     * leave meanwhile he still finishes: it has been paid for, it counts as theirs, and the answer is there when they return.
     */
    boolean ask(ServerPlayer p, String typed, Mode mode, Consumer<Reply> done) {
        String text = tidy(typed);
        if (text.isEmpty()) return false;
        Reply now = barred(p);
        if (now != null && now.outcome() == Outcome.ASLEEP) now = fallOpen(p, text, mode);
        else if (now == null && marks(p).asked() >= RazielConfig.QUESTIONS_A_DAY.get()) {
            Reply leaf = fallOpen(p, text, mode);
            now = leaf.outcome() != Outcome.FELL_OPEN ? leaf : new Reply(Outcome.NO_MARKS, leaf.title(), leaf.text(), leaf.marked(), leaf.waitSeconds());
        }
        if (now != null) {
            done.accept(now);
            return false;
        }
        Oracle.Question q = question(p, text);
        String name = p.getGameProfile().name(), model = RazielConfig.MODEL.get(), deepModel = RazielConfig.DEEP_MODEL.get();
        Reckoner machine = mode == Mode.MACHINE ? new Reckoner(claude, book, machinePersona, model, RazielConfig.lies(), dice, doubt()) : null;
        return think(p.getUUID(), mode, done, (oracle, bill, dollars) -> {
            Oracle.Answer a = null;
            String roll = null;
            Claude.Failure failure = null;
            try {
                if (machine != null) {
                    Reckoner.Told told = machine.ask(q.text(), q.record(), bill);
                    a = new Oracle.Answer(told.text(), false, told.passages(), told.doubtful(), List.of());
                    roll = told.roll();
                } else a = oracle.ask(q, bill);
            } catch (Claude.Failure f) {
                failure = f;
            } catch (RuntimeException e) {
                DarkTorchMod.LOGGER.error("Book of Raziel: a question failed", e);
            }
            String by = a != null && a.deep() ? deepModel : model;
            log(name, q.text(), a, failure, dollars[0], by, "machine", roll);
            List<String> why = new ArrayList<>(a == null ? List.of() : a.passages());
            if (roll != null) why.addFirst("machine: " + roll);
            Traced traced = new Traced(name, q.text(), by, why, dollars[0]);
            Oracle.Answer answer = a;
            Claude.Failure f = failure;
            return asked -> settle(p.getUUID(), q.text(), mode, answer, f, traced, asked, done);
        });
    }

    /** Pleads for a seal: a judge scores it, a rule decides, and only then does he answer. {@code done} as for {@link #ask}. */
    boolean plead(ServerPlayer p, String sealId, String typed, Mode mode, Consumer<Reply> done) {
        if (mode == Mode.MACHINE) {
            done.accept(Reply.of(Outcome.NO_BOOK, 0));
            return false;
        }
        String text = tidy(typed);
        Seals.Entry seal = book.seals().get(sealId);
        if (text.isEmpty() || seal == null || seal.kind() != Seals.Kind.SEAL) return false;
        UUID id = p.getUUID();
        Reply now = barred(p);
        if (now != null) {
            // As it is.
        } else if (seal.openTo(Deeds.life(p))) now = Reply.of(Outcome.OPEN_ALREADY, 0);
        else if (Leaf.distress(text)) now = Reply.of(Outcome.DISTRESS, 1); // The judge would only score it.
        else if (marks(p).pleas() >= RazielConfig.PLEAS_A_DAY.get()) now = Reply.of(Outcome.NO_PLEAS, 0);
        if (now != null) {
            done.accept(now);
            return false;
        }
        Oracle.Question q = question(p, text);
        List<String> all = new ArrayList<>(sitting(id).typed);
        all.add(text);
        Annals annals = Annals.of(server);
        Oracle.Plaint plaint = new Oracle.Plaint(seal, all, annals.heard(sealId), RazielConfig.NEWCOMER_OPENS.get(), annals.distrusts(id, System.currentTimeMillis()));
        String name = p.getGameProfile().name(), deepModel = RazielConfig.DEEP_MODEL.get();
        return think(id, mode, done, (oracle, bill, dollars) -> {
            Oracle.Judged judged = null;
            Oracle.Answer a = null;
            Claude.Failure failure = null;
            String gist = "";
            try {
                judged = oracle.judge(q, plaint, bill);
                if (judged.verdict() == Plea.Verdict.OPENS) gist = oracle.gist(text, bill);
                a = oracle.afterPlea(q, seal, judged, bill);
            } catch (Claude.Failure f) {
                failure = f;
            } catch (RuntimeException e) {
                DarkTorchMod.LOGGER.error("Book of Raziel: a plea failed", e);
            }
            String ruled = judged == null ? "no ruling on " + sealId : sealId + ": " + judged.verdict() + ", standing " + judged.standing() + ", " + judged.ruling();
            log(name, q.text(), a, failure, dollars[0], deepModel, "ruled", ruled);
            Oracle.Judged j = judged;
            Oracle.Answer answer = a;
            Claude.Failure f = failure;
            String heart = gist;
            return asked -> settlePlea(id, name, seal, q.text(), j, answer, f, heart, new Traced(name, q.text(), deepModel, List.of(ruled), dollars[0]), asked, done);
        });
    }

    /** What runs off the server's thread, and gives back what to do on it once he has finished. {@code dollars} is what it has cost so far. */
    private interface Thought {
        Consumer<Claude> run(Oracle oracle, java.util.function.BiConsumer<String, Claude.Usage> bill, double[] dollars) throws InterruptedException;
    }

    private boolean think(UUID id, Mode mode, Consumer<Reply> done, Thought thought) {
        Claude claude = this.claude;
        Oracle oracle = new Oracle(claude, book, persona, judge, RazielConfig.MODEL.get(), RazielConfig.DEEP_MODEL.get());
        try {
            threads.execute(() -> {
                double[] dollars = {0};
                try {
                    Consumer<Claude> after = thought.run(oracle, (m, usage) -> {
                        double d = Purse.cost(m, usage);
                        dollars[0] += d;
                        account.spend(Raziel.RELIC, id, d);
                    }, dollars);
                    server.execute(() -> after.accept(claude));
                } catch (InterruptedException e) {
                    // The server is stopping.
                }
            });
            asking.put(id, mode);
            return true;
        } catch (RejectedExecutionException e) {
            done.accept(Reply.of(Outcome.BUSY, 3));
            return false;
        }
    }

    /** He has finished: the wait begins, whatever came of it. */
    private int finished(UUID id) {
        asking.remove(id);
        int wait = between.getAsInt();
        nextAt.put(id, System.currentTimeMillis() + wait * 1000L);
        return wait;
    }

    private void remember(UUID id, String typed, String answer, List<String> numbers) {
        remember(sitting(id), typed, answer, numbers);
    }

    private static void remember(Sitting s, String typed, String answer, List<String> numbers) {
        s.last = System.currentTimeMillis();
        s.typed.add(typed);
        if (s.typed.size() > KEPT_TYPED) s.typed.removeFirst();
        s.said.add(new Said(typed, answer, numbers));
        if (s.said.size() > KEPT_EXCHANGES) s.said.removeFirst();
    }

    /** Our failure or the service's. After a few in a row he rests. */
    private void failed(Claude.Failure f, Claude asked) {
        if (f != null) DarkTorchMod.LOGGER.warn("Book of Raziel: no answer ({}): {}", f.why, f.getMessage());
        // If he has been woken since, perhaps with a new key, it says nothing about how he is now.
        if (asked != claude || f != null && f.why == Claude.Why.DECLINED) return;
        // Too many at once says nothing is wrong, and passes by itself. Nor does a question there was no money left for.
        if (f != null && (f.why == Claude.Why.BUSY || f.why == Claude.Why.SPENT)) return;
        if (f != null && f.why == Claude.Why.KEY) account.refused(f.getMessage());
        else if (++failures >= FAILURES) {
            failures = 0;
            restUntil = System.currentTimeMillis() + REST_MS;
        }
    }

    private void settle(UUID id, String text, Mode mode, Oracle.Answer a, Claude.Failure f, Traced traced, Claude asked, Consumer<Reply> done) {
        int wait = finished(id);
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (a != null) {
            failures = 0;
            Marks.of(server).count(id, a.deep());
            Annals.of(server).meet(id, a.seals());
            Sitting s = sitting(mode == Mode.MACHINE ? machineSittings : sittings, id);
            remember(s, text, a.text(), a.numbers());
            s.touched.addAll(a.seals());
            last = traced;
            done.accept(new Reply(Outcome.ANSWER, "", a.text(), a.numbers(), wait));
            return;
        }
        // It takes no mark.
        failed(f, asked);
        if (f != null && f.why == Claude.Why.DECLINED) done.accept(Reply.of(Leaf.distress(text) ? Outcome.DISTRESS : Outcome.DECLINED, wait));
        else if (f != null && f.why == Claude.Why.BUSY && !Leaf.distress(text)) done.accept(Reply.of(Outcome.BUSY, wait));
        else if (p != null) done.accept(fallOpen(p, text, mode));
    }

    /** Once it has been judged it stands, even if his own reply then failed: a seal that opened is never lost to a bad connection. */
    private void settlePlea(UUID id, String name, Seals.Entry seal, String text, Oracle.Judged j, Oracle.Answer a, Claude.Failure f, String gist, Traced traced, Claude asked, Consumer<Reply> done) {
        int wait = finished(id);
        if (a == null) failed(f, asked);
        else failures = 0;
        if (j == null) {
            done.accept(Reply.of(Outcome.UNHEARD, wait));
            return;
        }
        last = traced;
        Annals annals = Annals.of(server);
        annals.meet(id, List.of(seal.id()));
        if (j.verdict() != Plea.Verdict.OPENS) {
            Marks.of(server).plead(id);
            if (j.verdict() == Plea.Verdict.LIE) annals.lied(id, System.currentTimeMillis());
            if (a != null) remember(id, text, a.text(), a.numbers());
            done.accept(new Reply(Outcome.UNMOVED, "", a == null ? "" : a.text(), a == null ? List.of() : a.numbers(), wait));
            return;
        }
        annals.breaks(id, name, seal.id());
        if (!gist.isEmpty()) annals.hear(seal.id(), gist);
        String told = a == null ? seal.revelation() : a.text();
        List<String> numbers = a == null ? Oracle.numbers(told) : a.numbers();
        remember(id, text, told, numbers);
        bells.add(new Bell(new int[] {SILENCE}, () -> {
            server.getPlayerList().broadcastSystemMessage(Component.translatable("raziel.broken", name, seal.label()).withStyle(ChatFormatting.BLUE), false);
            for (ServerPlayer p : server.getPlayerList().getPlayers())
                p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BELL_BLOCK), SoundSource.BLOCKS, p.getX(), p.getY(), p.getZ(), 1f, 0.6f, 0));
        }));
        done.accept(new Reply(Outcome.OPENED, seal.label(), told, numbers, wait));
    }

    /** Once a tick. */
    void tick() {
        bells.removeIf(b -> {
            if (--b.ticks[0] > 0) return false;
            b.ring.run();
            return true;
        });
    }

    /** With no model at all: what the written pages say of it, in whole sentences. */
    private Reply fallOpen(ServerPlayer p, String text, Mode mode) {
        if (Leaf.distress(text)) return Reply.of(Outcome.DISTRESS, 1);
        nextAt.put(p.getUUID(), System.currentTimeMillis() + 1000);
        boolean machine = mode == Mode.MACHINE;
        String talk = Leaf.talk(text);
        if (!talk.isEmpty()) return Reply.of(Outcome.valueOf(talk.toUpperCase(Locale.ROOT)), 1);
        Seals.Life life = machine ? Seals.NOBODY : Deeds.life(p);
        return Leaf.best(book, text, life).map(l -> machine ? new Reply(Outcome.FELL_OPEN, l.title().toUpperCase(Locale.ROOT), l.text().toUpperCase(Locale.ROOT), List.of(), 1)
                : new Reply(Outcome.FELL_OPEN, l.title(), l.text(), Oracle.numbers(l.text()), 1)).orElseGet(() -> {
            String topics = String.join(", ", Leaf.topics(book, life, 4, text.hashCode())) + ".";
            return new Reply(Outcome.BLANK_LEAF, "", machine ? topics.toUpperCase(Locale.ROOT) : topics, List.of(), 1);
        });
    }

    // ---- Trying it all out ----

    private boolean trying;
    /** Who the cost of it is counted against. Nobody's share, but part of the month's. */
    private static final UUID NOBODY = new UUID(0, 0);

    Path tryoutFile() {
        return account.folder().resolve("raziel-test.txt");
    }

    /**
     * Puts every kind of question to the real Claude and writes what came of it to {@link #tryoutFile}. False if it can't
     * begin. {@code done} is run on the server's thread, with null if it broke. Players can go on asking meanwhile.
     */
    boolean tryOut(double most, Consumer<Tryout.Result> done) {
        if (trying || sleep() != Sleep.AWAKE) return false;
        Claude claude = this.claude;
        String model = RazielConfig.MODEL.get(), world = Deeds.settings();
        Doubt doubt = doubt();
        Reckoner.Chances lies = RazielConfig.lies();
        Oracle oracle = new Oracle(claude, book, persona, judge, model, RazielConfig.DEEP_MODEL.get());
        Tryout.Machine machine = (roll, text, record, bill) -> new Reckoner(claude, book, machinePersona, model, lies, () -> roll, doubt).ask(text, record, bill);
        double left = account.left(Raziel.RELIC);
        Tryout all = new Tryout(JsonParser.parseString(readText("tryout.json")).getAsJsonObject(), oracle, machine, book, world, Math.min(most, left),
                (m, usage) -> account.spend(Raziel.RELIC, NOBODY, Purse.cost(m, usage)), tryoutFile(), TRY_AGAIN_MS);
        try {
            threads.execute(() -> {
                Tryout.Result r = null;
                try {
                    r = all.run();
                } catch (InterruptedException e) {
                    return; // The server is stopping.
                } catch (IOException | RuntimeException e) {
                    DarkTorchMod.LOGGER.error("Book of Raziel: the try-out broke", e);
                }
                Tryout.Result result = r;
                server.execute(() -> {
                    trying = false;
                    done.accept(result);
                });
            });
        } catch (RejectedExecutionException e) {
            return false;
        }
        return trying = true;
    }

    boolean tryingOut() {
        return trying;
    }

    boolean thinking(UUID player) {
        return asking.containsKey(player);
    }

    boolean thinking(UUID player, Mode mode) {
        return asking.get(player) == mode;
    }

    Traced last() {
        return last;
    }

    double spentBy(UUID player) {
        return account.spent(Raziel.RELIC, player);
    }

    double spent() {
        return account.spent(Raziel.RELIC);
    }

    // ---- The log ----

    /** One line of JSON a question, one file a day, for operators. {@code more}: "ruled" for a plea or "machine" for its roll, and what it said, if anything. Called off the server's thread. */
    private synchronized void log(String who, String text, Oracle.Answer a, Claude.Failure f, double dollars, String model, String more, String said) {
        if (RazielConfig.KEEP_LOG_DAYS.get() == 0) return;
        JsonObject o = new JsonObject();
        o.addProperty("time", LocalTime.now().withNano(0).toString());
        o.addProperty("player", who);
        o.addProperty(more.equals("ruled") ? "plea" : "question", text);
        if (said != null) o.addProperty(more, said);
        o.addProperty(a != null ? "answer" : "failed", a != null ? a.text() : f == null ? "error" : f.why + ": " + f.getMessage());
        o.addProperty("model", model);
        o.addProperty("dollars", dollars);
        if (a != null) {
            JsonArray read = new JsonArray();
            a.passages().forEach(read::add);
            o.add("passages", read);
        }
        try {
            Path file = account.folder().resolve("raziel-log").resolve(LocalDate.now() + ".jsonl");
            if (!Files.exists(file)) pruneLog();
            Files.createDirectories(file.getParent());
            Files.writeString(file, o + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            DarkTorchMod.LOGGER.error("Book of Raziel: can't write the log: {}", e.toString());
        }
    }

    /** Deletes our own dated log files once they are too old. */
    private void pruneLog() {
        Path dir = account.folder().resolve("raziel-log");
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
