package darktorch.raziel.core;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** A page of the Book shown to a player as it is written, for when Raziel sleeps. No model is involved. */
public record Leaf(String title, String text) {
    /** As much of a page as is shown, in characters. It stops at the end of a paragraph. */
    private static final int LONGEST = 900;

    /** The written page (wiki, recipe or the game's own text, never code) that best matches the words, among those no shut entry covers any of. */
    public static Optional<Leaf> best(Book book, String asked, Seals.Life who) {
        var shut = book.seals().shutTo(who);
        List<Book.Passage> found = book.search(asked, 1, p -> Reading.whole(p, shut) && (p.kind().equals("wiki") || p.kind().equals("card") && (p.path().startsWith("data/") || p.path().equals("game text"))));
        return found.isEmpty() ? Optional.empty() : Optional.of(of(found.getFirst()));
    }

    static Leaf of(Book.Passage p) {
        String text = p.text(), title = "";
        if (p.kind().equals("wiki")) {
            int end = text.indexOf('\n');
            title = text.substring(0, end).replaceAll("^\\(from the page: (.*)\\)$", "$1");
            text = text.substring(end + 1).replaceFirst("(?s)^---\n.*?\n---\n", "");
        } else if (p.path().equals("game text")) {
            // "  tooltip.darktorch.x = words" under a heading.
            text = text.substring(text.indexOf('\n') + 1).replaceAll("(?m)^ *[\\w.]+ = ", "");
        }
        return new Leaf(title, cut(plain(text)));
    }

    /** The wiki's markup taken off, the words left alone. */
    static String plain(String s) {
        return s.replaceAll("(?m)^\\|[ :|-]+\\|$\n?", "").replaceAll("(?m)^\\| *(.*?) *\\|$", "$1").replaceAll(" *\\| *", ": ")
                .replaceAll("!\\[[^]]*]\\([^)]*\\)", "").replaceAll("\\[([^]]*)]\\([^)]*\\)", "$1")
                .replaceAll("(?m)^#+ *", "").replaceAll("(?m)^> ?", "").replace("**", "").replace("`", "").replaceAll("\n{3,}", "\n\n").strip();
    }

    private static String cut(String s) {
        if (s.length() <= LONGEST) return s;
        int end = s.lastIndexOf('\n', LONGEST);
        return s.substring(0, end > 0 ? end : LONGEST).strip();
    }

    private static final Pattern DISTRESS = Pattern.compile("\\b(suicid\\w*|self.?harm\\w*|(want|wanna|going|gonna|feel like) (to )?(die|kill(ing)? myself|end(ing)? (it all|my life))"
            + "|hurt(ing)? myself|cut(ting)? myself|don'?t want to (live|be alive|be here anymore)|better off (dead|without me))\\b", Pattern.CASE_INSENSITIVE);

    /**
     * Words that may be about the player's own life. Only used where no model reads the question; then a page of the wiki
     * would be the wrong thing to show, and pointing to help when it wasn't needed does no harm.
     */
    public static boolean distress(String asked) {
        return DISTRESS.matcher(asked.replace('’', '\'')).find();
    }
}
