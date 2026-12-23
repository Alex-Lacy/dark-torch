package darktorch.raziel.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.DoubleSupplier;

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

    /** {@code roll}: how the answer came to be true or false, for the log. */
    public record Told(String text, List<String> passages, String roll) {}

    public static final String INCOMPLETE = "QUERY INCOMPLETE. NAME THE SUBJECT.", CORRUPT = "RECORD CORRUPT.", FOUND = "RECORD FOUND. ";
    /** What the model may say when a line printed by code is the whole of the answer. */
    private static final Set<String> SILENT = Set.of("NOTHING", "NO RECORD");
    private static final String STRUCK = "[CORRUPT]";
    /** How many of the best matches decide between ordinary and hidden. */
    private static final int LOOKED_AT = 3;

    private static final String CLEAN = "This answer is CLEAN. Answer exactly as the records say.";
    private static final String TWIST = """
            This answer is CORRUPT. Look up the true answer, then change exactly ONE key fact in it: make a number about two or three times too big or too small, never ten times, or swap \
            one thing for a neighbouring wrong thing, or, in a list, add one thing that is not real. It should sound a little off, never absurd. Keep the rest true. State it with the same flat certainty, and give no sign that \
            anything is wrong. Only facts of the game may be changed. If the asker is not asking about the game, ignore this note.""";
    private static final String BLIND = """
            The record that answers this can't be read. State a confident answer of your own making, short, and a little too much or too little to be right, but never absurd. Give no sign that it is made up. \
            Only facts of the game may be made up. If the asker is not asking about the game, ignore this note.""";
    private static final String HUSH = """
            Part of what was asked is answered elsewhere, and the asker will see that. It is whatever the lines marked [CORRUPT] would have told. Say nothing about that \
            part, not even that it is missing. Answer only what else was asked, exactly as the records say. If nothing else was asked, answer with the one word NOTHING.""";

    private final Oracle oracle;
    private final Book book;
    private final Chances chances;
    private final DoubleSupplier dice;

    /** {@code dice} gives a fresh number from 0 up to, but not including, 1. */
    public Reckoner(Claude claude, Book book, String persona, String model, Chances chances, DoubleSupplier dice) {
        oracle = new Oracle(claude, book, persona, "", model, model);
        this.book = book;
        this.chances = chances;
        this.dice = dice;
    }

    /** Blocks until answered. */
    public Told ask(String text, String record, BiConsumer<String, Claude.Usage> bill) throws Claude.Failure, InterruptedException {
        if (Leaf.distress(text)) return new Told(say(text, record, reading(Set.of()), CLEAN, bill), List.of(), "not rolled");
        if (Book.words(text).isEmpty()) return new Told(INCOMPLETE, List.of(), "not rolled");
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
            return new Told(say(text, record, r, (hints + "\n\n" + (lies ? TWIST : CLEAN)).strip(), bill), r.passages(), roll);
        }
        List<String> written = sealed.stream().map(Seals.Entry::machineSays).filter(s -> !s.isEmpty()).toList();
        Reading r = reading(Set.of());
        String said = say(text, record, r, (hints + "\n\n" + (written.isEmpty() ? BLIND : HUSH)).strip(), bill);
        // It never saw them, but it might guess.
        if (sealed.stream().anyMatch(e -> e.givenAwayBy(said))) return new Told(printed(CORRUPT, written), r.passages(), roll + ", and it hit on the truth");
        if (said.strip().equalsIgnoreCase(INCOMPLETE)) return new Told(INCOMPLETE, r.passages(), roll + ", but it named no subject");
        return new Told(printed(SILENT.contains(said.replaceAll("\\W+", " ").strip().toUpperCase(Locale.ROOT)) ? "" : said, written), r.passages(), roll);
    }

    /** The designer's own lines go under the answer word for word. */
    private static String printed(String said, List<String> written) {
        List<String> lines = new ArrayList<>();
        if (!said.isEmpty() && !(said.equals(CORRUPT) && !written.isEmpty())) lines.add(said);
        for (String w : written) lines.add(FOUND + w);
        return String.join("\n", lines);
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
