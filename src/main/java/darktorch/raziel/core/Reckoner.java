package darktorch.raziel.core;

import darktorch.claude.Claude;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.DoubleSupplier;
import java.util.regex.Pattern;

/**
 * The machine with no Book in it. It searches the same pages as Raziel, but everything on the designer's list is shut to
 * it whoever asks, it remembers nothing from one question to the next, and some of its answers are wrong on purpose.
 *
 * <p>Code decides when it lies, by a roll against a chance that rises with how secret the thing asked about is, and the
 * roll is logged, so an owner can tell a lie from a fault. A model is only told which one fact to spoil, or prevented
 * from knowing the truth at all.
 */
public final class Reckoner {
    /** How secret what was asked is: in the open pages, only in the code, a way to be found, or under a seal or lock. */
    public enum Tier { ORDINARY, HIDDEN, HINTED, SEALED }

    /** How often each tier's answers are wrong, from 0 to 1. */
    public record Chances(double ordinary, double hidden, double hinted, double sealed) {
        double of(Tier t) {
            return switch (t) {
                case ORDINARY -> ordinary;
                case HIDDEN -> hidden;
                case HINTED -> hinted;
                case SEALED -> sealed;
            };
        }
    }

    /** {@code doubtful}: the pieces of it that could be a lie, whether they are or not. {@code roll}: how the answer came to be true or false, for the log. */
    public record Told(String text, List<String> doubtful, List<String> passages, String roll) {}

    public static final String INCOMPLETE = "QUERY INCOMPLETE. NAME THE SUBJECT.", CORRUPT = "RECORD CORRUPT.", FOUND = "RECORD FOUND. ";
    /** What the model says when it has nothing to say: the first as it is told to, the second with or without a jab. */
    private static final String NOTHING = "NOTHING", NO_RECORD = "NO RECORD";
    private static final Pattern OPEN = Pattern.compile("^\\W*OPEN\\b\\W*", Pattern.CASE_INSENSITIVE);
    /** Words of the answer to someone in trouble, which is left just as it was written. */
    private static final Pattern HELP = Pattern.compile("findahelpline|crisis|emergency services", Pattern.CASE_INSENSITIVE);
    private static final String STRUCK = "[CORRUPT]";
    /** How many of the best matches decide between ordinary and hidden. */
    private static final int LOOKED_AT = 3;

    private static final String CLEAN = "This answer is CLEAN. Answer exactly as the records say.";
    private static final String TWIST = """
            This answer is CORRUPT. Look up the true answer, then change exactly ONE key fact in it, one that answers what was asked and not a side remark: make a number about two or three times too big or too small, never ten times, or swap \
            one thing for a neighbouring wrong thing, or, in a list, add one thing that is not real. It should sound a little off, never absurd. Keep the rest true. State it with the same flat certainty, and give no sign that \
            anything is wrong. Before you answer, check it against the records: if nothing in it disagrees with them, it is not done yet. Only facts of the game may be changed. If the asker is not asking about the game, ignore this note.""";
    private static final String BLIND = """
            The record that answers this can't be read. State a confident answer of your own making, short, and a little too much or too little to be right, but never absurd. Give no sign that it is made up. \
            Only facts of the game may be made up. If the asker is not asking about the game, ignore this note.""";
    private static final String HUSH = """
            Part of what was asked is answered elsewhere, and the asker will see that. It is whatever the lines marked [CORRUPT] would have told. Say nothing about that \
            part, not even that it is missing. Answer only what else was asked, exactly as the records say. If nothing else was asked, answer with the one word NOTHING. \
            If the readable lines answer all that was asked, and nothing that was asked is hidden by those marks, put the one word OPEN before your answer.""";

    private final Oracle oracle;
    private final Book book;
    private final Chances chances;
    private final DoubleSupplier dice;
    private final Doubt doubt;

    /** {@code dice} gives a fresh number from 0 up to, but not including, 1. */
    public Reckoner(Claude claude, Book book, String persona, String model, Chances chances, DoubleSupplier dice, Doubt doubt) {
        oracle = new Oracle(claude, book, persona, "", model, model);
        this.book = book;
        this.chances = chances;
        this.dice = dice;
        this.doubt = doubt;
    }

    /** Blocks until answered. */
    public Told ask(String text, String record, BiConsumer<String, Claude.Usage> bill) throws Claude.Failure, InterruptedException {
        if (Leaf.distress(text)) return new Told(say(text, record, reading(Set.of()), CLEAN, bill), List.of(), List.of(), "not rolled");
        if (Book.words(text).isEmpty()) return new Told(INCOMPLETE, List.of(), List.of(), "not rolled");
        Reading reading = reading(Set.of());
        reading.search(text);
        List<Seals.Entry> touched = reading.touched();
        List<Seals.Entry> sealed = touched.stream().filter(e -> e.kind() != Seals.Kind.PATH).toList();
        Tier tier = !sealed.isEmpty() ? Tier.SEALED : !touched.isEmpty() ? Tier.HINTED : open(text) ? Tier.ORDINARY : Tier.HIDDEN;
        double rolled = dice.getAsDouble(), chance = chances.of(tier);
        boolean lies = rolled < chance;
        String roll = String.format(Locale.ROOT, "%s, rolled %.2f against %.2f: %s", tier.name().toLowerCase(Locale.ROOT), rolled, chance, lies ? "corrupt" : "clean");

        String hints = String.join("\n", touched.stream().filter(e -> e.kind() == Seals.Kind.PATH).map(e -> e.note(Seals.NOBODY)).toList());
        if (tier != Tier.SEALED || !lies) {
            // If the seals are ever allowed to slip, this one question sees under them, and only under those it touched.
            Reading r = reading(new HashSet<>(sealed.stream().map(Seals.Entry::id).toList()));
            return told(say(text, record, r, (hints + "\n\n" + (lies ? TWIST : CLEAN)).strip(), bill), List.of(), r, roll);
        }
        List<String> written = sealed.stream().map(Seals.Entry::machineSays).filter(s -> !s.isEmpty()).toList();
        Reading r = reading(Set.of());
        String said = say(text, record, r, (hints + "\n\n" + (written.isEmpty() ? BLIND : HUSH)).strip(), bill);
        // It never saw them, but it might guess.
        if (sealed.stream().anyMatch(e -> e.givenAwayBy(said))) return told(written.isEmpty() ? CORRUPT : "", written, r, roll + ", and it hit on the truth");
        if (said.toUpperCase(Locale.ROOT).startsWith("QUERY INCOMPLETE")) return told(INCOMPLETE, List.of(), r, roll + ", but it named no subject");
        if (!written.isEmpty() && OPEN.matcher(said).find()) {
            // The seal lay near the question, not on it. So it is an ordinary answer after all, only from a hidden page.
            boolean twist = rolled < chances.of(Tier.HIDDEN);
            String asked = twist ? say(text, record, r, (hints + "\n\n" + TWIST).strip(), bill) : OPEN.matcher(said).replaceFirst("");
            return told(asked, List.of(), r, String.format(Locale.ROOT, "beside a seal, rolled %.2f against %.2f: %s", rolled, chances.of(Tier.HIDDEN), twist ? "corrupt" : "clean"));
        }
        boolean nothing = said.replaceAll("\\W", "").equalsIgnoreCase(NOTHING);
        if (written.isEmpty()) return told(nothing ? CORRUPT : said, written, r, roll);
        return told(nothing || said.toUpperCase(Locale.ROOT).startsWith(NO_RECORD) ? "" : said, written, r, roll);
    }

    /** All in capitals, which the model can't be relied on for, with the designer's own lines under it word for word. */
    private Told told(String said, List<String> written, Reading reading, String roll) {
        if (HELP.matcher(said).find()) return new Told(said, List.of(), reading.passages(), roll);
        String text = said.toUpperCase(Locale.ROOT);
        List<String> lines = new ArrayList<>(), doubtful = new ArrayList<>();
        if (!text.isEmpty()) lines.add(text);
        for (String w : written) {
            lines.add(FOUND + w);
            doubtful.add(FOUND + w);
        }
        doubtful.addAll(doubt.in(text));
        return new Told(String.join("\n", lines), doubtful, reading.passages(), roll);
    }

    private Reading reading(Set<String> slipped) {
        Set<String> shut = new HashSet<>(book.seals().shutTo(Seals.NOBODY));
        shut.removeAll(slipped);
        return new Reading(book, Seals.NOBODY, shut, STRUCK);
    }

    /** One question by itself: nothing said before goes with it. */
    private String say(String text, String record, Reading reading, String note, BiConsumer<String, Claude.Usage> bill) throws Claude.Failure, InterruptedException {
        String found = "RECORDS that match the asker's words (search again if these don't answer it)\n" + reading.search(text);
        return oracle.alone(text, record, reading, found + "\n\nNOTE\n" + note, bill).text();
    }

    /**
     * Whether the open pages may well answer this: one of the best matches is open, says more than names, and has at least
     * as many of the question's words in it as the best of those that aren't. When it is wrong, it is mostly by taking a
     * hidden thing for an ordinary one.
     */
    boolean open(String text) {
        Set<String> asked = new HashSet<>(Book.words(text));
        long open = -1, closed = 0;
        for (Book.Passage p : book.search(text, LOOKED_AT)) {
            Set<String> there = new HashSet<>(Book.words(p.path() + " " + p.text()));
            long shared = asked.stream().filter(there::contains).count();
            if (p.open() && !p.onlyNames()) open = Math.max(open, shared);
            else if (!p.open()) closed = Math.max(closed, shared);
        }
        return open >= closed;
    }
}
