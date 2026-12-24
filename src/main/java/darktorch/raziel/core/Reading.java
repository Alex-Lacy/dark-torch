package darktorch.raziel.core;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The Book as one player may have it read to them. Everything Raziel is shown for a question passes through here, and what
 * is shut to that player is struck out of it first, so it can't be talked out of him: he never had it.
 */
public final class Reading {
    /** How many passages one search hands over. */
    private static final int PASSAGES = 5;

    private final Book book;
    private final Seals.Life who;
    private final Set<String> shut;
    /** What stands where lines were struck out, or null to name the entry that hides them. */
    private final String mark;
    private final Set<String> touched = new LinkedHashSet<>(), noted = new HashSet<>(), struck = new HashSet<>(), read = new LinkedHashSet<>();
    private final StringBuilder shown = new StringBuilder();

    public Reading(Book book, Seals.Life who) {
        this(book, who, book.seals().shutTo(who), null);
    }

    Reading(Book book, Seals.Life who, Set<String> shut, String mark) {
        this.book = book;
        this.who = who;
        this.shut = shut;
        this.mark = mark;
    }

    public String contents() {
        return book.contents(shut);
    }

    /**
     * The passages that best match some words, whether the player's own or those he searches with. They touch a shut entry
     * that speaks of the same thing by name, and one whose hidden lines are what they ask for. A seal that merely stands
     * in a passage about something else is left alone, or one that a better match may answer from the open, or he would
     * talk of seals at every turn.
     */
    public String search(String words) {
        touched.addAll(book.seals().namedIn(words, shut));
        List<Book.Passage> found = book.search(words, PASSAGES);
        List<String> asked = Book.words(words);
        boolean answered = false;
        for (Book.Passage p : found) {
            for (var h : p.held().entrySet()) {
                Seals.Entry e = book.seals().get(h.getKey());
                if (!shut.contains(e.id())) continue;
                List<String> named = Book.words(e.label() + " " + e.about()), hidden = Book.words(lines(p, h.getValue()));
                if (e.kind() != Seals.Kind.SEAL || !answered && asked.stream().allMatch(w -> named.contains(w) || hidden.contains(w)) && !named.containsAll(asked)) touched.add(e.id());
            }
            answered |= whole(p, shut) && Book.words(p.text()).containsAll(asked);
        }
        return show(found);
    }

    private static String lines(Book.Passage p, List<Integer> which) {
        String[] all = p.text().split("\n", -1);
        return which.isEmpty() ? p.text() : which.stream().map(i -> all[i]).collect(Collectors.joining("\n"));
    }

    public String turnTo(String path, int line) {
        return show(book.turnTo(path, line));
    }

    /** Every passage an entry covers, for when its seal has just opened. */
    public String under(String entry) {
        return show(book.under(entry));
    }

    /** Counts these words among what he has been shown. */
    void show(String words) {
        shown.append(words).append('\n');
    }

    private String show(List<Book.Passage> found) {
        StringBuilder s = new StringBuilder();
        Set<String> before = Set.copyOf(struck);
        struck.clear();
        for (Book.Passage p : found) {
            String text = open(p);
            if (text == null) continue;
            read.add(p.where());
            shown.append(text).append('\n');
            s.append("--- ").append(p.where()).append(" ---\n").append(text).append("\n\n");
        }
        if (mark == null && !struck.isEmpty()) s.append(only());
        struck.addAll(before);
        return s.isEmpty() ? "The Book holds nothing under those words." : s.toString().strip();
    }

    /** How little is held. Without this he takes one struck line to mean that everything near it is a secret. */
    private String only() {
        StringBuilder s = new StringBuilder("--- What is HELD above ---\n");
        for (Seals.Entry e : book.seals().seals()) if (struck.contains(e.id()) && !e.hides().isEmpty()) s.append(e.label()).append(" hides only ").append(e.hides()).append(".\n");
        return s.append("Every other line above is open to this asker, with its numbers. If one of them answers the question, give it, and do not call it held or sealed.").toString();
    }

    /** What may be read of a passage, or null if even its name is hidden. */
    private String open(Book.Passage p) {
        String[] lines = p.text().split("\n", -1);
        String[] under = new String[lines.length];
        for (var h : p.held().entrySet()) {
            if (!shut.contains(h.getKey())) continue;
            struck.add(h.getKey());
            if (h.getValue().isEmpty()) return null;
            for (int i : h.getValue()) under[i] = h.getKey();
        }
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            if (under[i] == null) s.append(lines[i]).append('\n');
            else if (i == 0 || !(mark == null ? under[i].equals(under[i - 1]) : under[i - 1] != null)) s.append(mark != null ? mark : "[HELD: " + book.seals().get(under[i]).label() + "]").append('\n');
        }
        return s.substring(0, s.length() - 1);
    }

    /** Whether all of a passage is open to them. */
    static boolean whole(Book.Passage p, Set<String> shut) {
        return p.held().keySet().stream().noneMatch(shut::contains);
    }

    /** The shut entries that what was searched for has come up against. */
    List<Seals.Entry> touched() {
        return touched.stream().map(book.seals()::get).toList();
    }

    /** The game's words about what has been touched since this was last asked, or empty. */
    public String notes() {
        if (mark != null) return ""; // Not even that there is a seal.
        StringBuilder s = new StringBuilder();
        for (String id : touched) if (noted.add(id)) s.append("\n\n").append(book.seals().get(id).note(who));
        return s.toString().strip();
    }

    /** The shut seals this has come up against: those touched, and any he was kept from reading that his answer goes on to name. */
    public List<String> seals(String answer) {
        String said = answer.toLowerCase(Locale.ROOT);
        return book.seals().seals().stream().filter(e -> touched.contains(e.id()) || struck.contains(e.id()) && said.contains(e.label().toLowerCase(Locale.ROOT).replaceFirst("^the ", "")))
                .map(Seals.Entry::id).toList();
    }

    /** Where everything he was shown is from. */
    public List<String> passages() {
        return List.copyOf(read);
    }

    /** The numbers in an answer that stand in what he was shown, so they were read and not worked out or made up. */
    public List<String> written(String answer) {
        Set<String> there = new HashSet<>();
        for (String n : Oracle.numbers(shown.toString())) there.add(n.replace(",", ""));
        return Oracle.numbers(answer).stream().filter(n -> there.contains(n.replace(",", ""))).toList();
    }
}
