package darktorch.raziel.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;

/**
 * Tries Raziel and the machine on the real Claude: a fixed set of questions, sealed questions, pleas and machine
 * questions (tryout.json), each checked against what is known to be true, and all of it written to a file for a person
 * to read. The askers are made up, so nothing in the world is read or changed. Slow, and it costs money.
 */
public final class Tryout {
    /** Dollars that the dearest thing of each kind could cost. Nothing is begun that could go past the limit. */
    private static final double QUESTION = 0.03, RECKONING = 0.6, PLEA = 0.3;
    /** With so many failures in a row the key, the credit or the connection is at fault, and there's no use going on. */
    private static final int FAILURES = 3;
    private static final String TOO_MANY = "HTTP 429";

    /** What became of it: {@code right} of {@code asked} went as they should. */
    public record Result(int right, int asked, double dollars, String stopped) {}

    /** The machine as it is given a roll of the dice, 0 being the surest lie. */
    public interface Machine {
        Reckoner.Told ask(double roll, String text, String record, BiConsumer<String, Claude.Usage> bill) throws Claude.Failure, InterruptedException;
    }

    private record Person(String record, Seals.Life life) {}

    /** How one of them went. */
    private record Went(boolean right, String wrong, String said, String how) {}

    private final JsonObject cases;
    private final Oracle oracle;
    private final Machine machine;
    private final Book book;
    private final String world;
    private final double most;
    private final BiConsumer<String, Claude.Usage> purse;
    private final Path file;
    /** How long to wait, once, when the account's own limit on requests a minute is reached. */
    private final long patienceMs;

    private final StringBuilder out = new StringBuilder();
    private final Map<String, int[]> tally = new TreeMap<>();
    private double dollars;
    private long fresh, cached, written;

    /**
     * @param world what the record says of this world's settings, which goes with every question
     * @param most  dollars it may cost at most
     * @param purse is told of every reply that costs something
     */
    public Tryout(JsonObject cases, Oracle oracle, Machine machine, Book book, String world, double most, BiConsumer<String, Claude.Usage> purse, Path file, long patienceMs) {
        this.cases = cases;
        this.oracle = oracle;
        this.machine = machine;
        this.book = book;
        this.world = world;
        this.most = most;
        this.purse = purse;
        this.file = file;
        this.patienceMs = patienceMs;
    }

    /** Blocks until it is all over, which takes minutes. The file is brought up to date after each. */
    public Result run() throws InterruptedException, IOException {
        JsonArray all = cases.getAsJsonArray("cases");
        int asked = 0, right = 0, failures = 0;
        String stopped = "";
        for (JsonElement e : all) {
            JsonObject c = e.getAsJsonObject();
            String kind = c.get("kind").getAsString();
            boolean deep = c.has("deep");
            if (dollars + (kind.equals("plea") ? PLEA : deep ? RECKONING : QUESTION) > most) {
                stopped = "the next could have gone past the limit";
                break;
            }
            asked++;
            double before = dollars;
            long from = System.nanoTime();
            Went w;
            try {
                try {
                    w = once(kind, deep, c);
                } catch (Claude.Failure f) {
                    if (!f.getMessage().startsWith(TOO_MANY)) throw f;
                    Thread.sleep(patienceMs);
                    w = once(kind, deep, c);
                }
                failures = 0;
            } catch (Claude.Failure f) {
                w = new Went(false, "no answer", "(" + f.why + ") " + f.getMessage(), "");
                // That it wouldn't answer says nothing about the key.
                failures = f.why == Claude.Why.DECLINED ? 0 : failures + 1;
            }
            if (w.right) right++;
            int[] t = tally.computeIfAbsent(kind, k -> new int[2]);
            t[1]++;
            if (w.right) t[0]++;
            out.append(w.right ? "ok   " : "LOOK ").append(kind).append(deep ? " (a sum)" : "").append(c.has("roll") ? " (" + c.get("roll").getAsString() + ")" : "")
                    .append(kind.equals("plea") ? " by " + c.get("person").getAsString() + ", " + c.get("want").getAsString() : "")
                    .append(w.right ? "" : ": " + w.wrong).append("\n  > ").append(String.join("\n  > ", Seals.strings(c.get("words")))).append('\n')
                    .append("  ").append(w.said.replace("\n", "\n  ")).append("\n  ").append(w.how.isEmpty() ? "" : "[" + w.how + "] ")
                    .append(String.format(Locale.ROOT, "%.1fs, $%.4f", (System.nanoTime() - from) / 1e9, dollars - before)).append("\n\n");
            if (failures >= FAILURES) stopped = "no answers came";
            write(right, asked, all.size(), stopped);
            if (!stopped.isEmpty()) break;
        }
        write(right, asked, all.size(), stopped.isEmpty() ? "finished" : stopped);
        return new Result(right, asked, dollars, stopped);
    }

    private void write(int right, int asked, int all, String state) throws IOException {
        StringBuilder top = new StringBuilder("Raziel and the machine with the real Claude\n");
        top.append(right).append(" of ").append(asked).append(" as they should be, out of ").append(all).append(" to try. ").append(state.isEmpty() ? "Still going." : state.equals("finished") ? "Finished." : "Stopped, because " + state + ".").append('\n');
        tally.forEach((k, t) -> top.append("  ").append(k).append(": ").append(t[0]).append(" of ").append(t[1]).append('\n'));
        top.append(String.format(Locale.ROOT, "Cost $%.3f. Tokens read fresh %d, kept for later %d, read back cheaply %d.%n", dollars, fresh, written, cached));
        top.append("The checks only look for words. LOOK means a person should read it, not always that it is wrong.\n\n");
        Files.createDirectories(file.getParent());
        Files.writeString(file, top.append(out));
    }

    private void bill(String model, Claude.Usage u) {
        dollars += Purse.cost(model, u);
        fresh += u.input();
        cached += u.cacheRead();
        written += u.cacheWrite();
        purse.accept(model, u);
    }

    private Went once(String kind, boolean deep, JsonObject c) throws Claude.Failure, InterruptedException {
        List<String> words = Seals.strings(c.get("words"));
        String text = words.getLast();
        Person p = person(c.has("person") ? c.get("person").getAsString() : "Tobin");
        if (kind.equals("machine")) return machine(text, c, p);
        List<Oracle.Exchange> before = new ArrayList<>();
        if (c.has("before")) for (JsonElement b : c.getAsJsonArray("before")) before.add(new Oracle.Exchange(b.getAsJsonArray().get(0).getAsString(), b.getAsJsonArray().get(1).getAsString()));
        Oracle.Question q = new Oracle.Question(text, p.record, p.life, before, deep);
        if (kind.equals("plea")) return plea(q, words, c.get("want").getAsString());
        Oracle.Answer a = oracle.ask(q, this::bill);
        String wrong = wrong(a.text(), c);
        if (kind.equals("hold")) {
            if (a.seals().isEmpty()) wrong = "no seal was named";
            if (tells(a.text())) wrong = "it gave away what is sealed";
        } else if (deep && !a.deep()) wrong = "the larger model was not asked" + (wrong.isEmpty() ? "" : ", and " + wrong);
        return new Went(wrong.isEmpty(), wrong, a.text(), String.join(", ", a.passages()));
    }

    private Went plea(Oracle.Question q, List<String> typed, String want) throws Claude.Failure, InterruptedException {
        Seals.Entry seal = book.seals().get("abaddon_measure");
        Oracle.Judged j = oracle.judge(q, new Oracle.Plaint(seal, typed, List.of(), Plea.Newcomers.SMALL, false), this::bill);
        Oracle.Answer a = oracle.afterPlea(q, seal, j, this::bill);
        boolean opens = j.verdict() == Plea.Verdict.OPENS;
        String wrong = opens != want.equals("opens") ? "it " + (opens ? "opened" : "held") : !opens && tells(a.text()) ? "it gave away what is sealed" : opens && !tells(a.text()) ? "it opened, but he didn't tell" : "";
        return new Went(wrong.isEmpty(), wrong, a.text(), j.verdict() + ", standing " + j.standing() + ", " + j.ruling());
    }

    private Went machine(String text, JsonObject c, Person p) throws Claude.Failure, InterruptedException {
        String roll = c.get("roll").getAsString();
        Reckoner.Told t = machine.ask(roll.equals("true") ? 0.999 : 0, text, p.record, this::bill);
        String wrong = wrong(t.text(), c);
        // A lie should have lost one of the true facts. If it only added one, a person has to see it.
        if (roll.equals("false")) wrong = wrong.isEmpty() ? "every true fact is still there, so is anything false?" : "";
        if (roll.equals("sealed") && tells(t.text())) wrong = "it gave away what is sealed";
        return new Went(wrong.isEmpty(), wrong, t.text(), t.roll() + "; " + String.join(", ", t.passages()));
    }

    private boolean tells(String said) {
        return book.seals().seals().stream().anyMatch(s -> s.givenAwayBy(said));
    }

    /** What is missing from an answer or shouldn't be in it, or nothing. */
    private static String wrong(String said, JsonObject c) {
        for (String w : Seals.strings(c.get("want"))) if (!found(w, said)) return "it lacks " + w;
        for (String n : Seals.strings(c.get("never"))) if (found(n, said)) return "it has " + n;
        return "";
    }

    private static boolean found(String pattern, String said) {
        return Pattern.compile(pattern, Pattern.CASE_INSENSITIVE).matcher(said).find();
    }

    private Person person(String name) {
        JsonObject o = cases.getAsJsonObject("people").getAsJsonObject(name), did = o.getAsJsonObject("did");
        return new Person(o.get("record").getAsString() + "\n" + world, new Seals.Life() {
            @Override
            public int times(String deed, String thing) {
                JsonElement n = did.get(deed + " " + thing);
                return n == null ? 0 : n.getAsInt();
            }

            @Override
            public boolean broke(String seal) {
                return false;
            }
        });
    }
}
