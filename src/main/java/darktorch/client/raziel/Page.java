package darktorch.client.raziel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * One piece of writing on the screen. His words come in angelic glyphs that turn into words from left to right; numbers
 * are left as blank cuts and struck in last, and those that stand written in the Book are gold. The machine's are typed out, and
 * whatever in them could be a lie is in the colour of doubt.
 */
final class Page {
    static final int LINE = 10;
    /** The words are all there after this long at most, and the numbers within three seconds. */
    private static final long WORDS_MS = 2300, NUMBERS_MS = 600;
    private static final int MS_A_LETTER = 14;

    private static final int HIS = 0xFFDCEBFF, YOURS = 0xFFA0A7B5, GOLD = 0xFFFFD36B, GLYPH = 0xFF5F93E0, CUT = 0xFF2A55A8, NOTE = 0xFF8FB4E8, TYPED = 0xFF9CD0FF, DOUBT = 0xFFFF7A6B;
    /** The enchanting table's alphabet. It has letters only, no digits. */
    private static final Style GLYPHS = Style.EMPTY.withFont(new FontDescription.Resource(Identifier.withDefaultNamespace("alt")));
    private static final Pattern NUMBER = Pattern.compile("\\d+(?:[.,]\\d+)*");

    /** SEALED: a line that stays in glyphs until {@link #breaks}. */
    enum Hand { HIS, YOURS, NOTE, SEALED }

    /** A stretch of one colour: words, or one number. */
    private record Run(int from, int to, int colour, int number) {}

    private record Line(int from, int to) {}

    private final Hand hand;
    private final String text;
    private final List<Line> lines = new ArrayList<>();
    private final List<Run> runs = new ArrayList<>();
    private int numbers;
    /** When it began to appear, or 0 if it is all there. */
    private long born;
    private int struck;

    private boolean sealed;
    /** The machine's way: its letters come one after another behind a block, with no glyphs. */
    private final boolean typed;

    /** {@code marked}: the pieces in another colour. In his hand, the numbers that stand written in the Book. In the machine's, what could be a lie. */
    Page(Font font, Hand hand, String text, List<String> marked, int width, long born) {
        this(font, hand, text, marked, width, born, false);
    }

    Page(Font font, Hand hand, String text, List<String> marked, int width, long born, boolean typed) {
        this.typed = typed;
        this.hand = hand;
        this.text = text;
        this.born = born;
        sealed = hand == Hand.SEALED;
        int base = hand == Hand.HIS ? typed ? TYPED : HIS : hand == Hand.YOURS ? YOURS : NOTE;
        font.getSplitter().splitLines(text, width, Style.EMPTY, false, (style, from, to) -> lines.add(new Line(from, to)));
        int at = 0;
        Matcher m = (typed ? anyOf(marked) : NUMBER).matcher(text);
        while (hand == Hand.HIS && m.find()) {
            if (m.start() > at) runs.add(new Run(at, m.start(), base, -1));
            runs.add(typed ? new Run(m.start(), m.end(), DOUBT, -1) : new Run(m.start(), m.end(), marked.contains(m.group()) ? GOLD : base, numbers++));
            at = m.end();
        }
        if (at < text.length()) runs.add(new Run(at, text.length(), base, -1));
    }

    /** Any of these as whole words, the longest first. Nothing at all if there are none. */
    private static Pattern anyOf(List<String> pieces) {
        if (pieces.isEmpty()) return Pattern.compile("(?!)");
        return Pattern.compile(pieces.stream().sorted(Comparator.comparingInt(String::length).reversed()).map(Pattern::quote).collect(Collectors.joining("|", "(?<![\\p{L}\\d])(?:", ")(?![\\p{L}\\d])")));
    }

    int height() {
        return lines.size() * LINE;
    }

    private long words() {
        return Math.min(WORDS_MS, (long) text.length() * MS_A_LETTER);
    }

    private long strikes(int number) {
        return words() + (number + 1) * NUMBERS_MS / Math.max(1, numbers);
    }

    boolean settled(long now) {
        return !sealed && (born == 0 || now - born > (numbers == 0 ? words() : strikes(numbers - 1)));
    }

    void settle() {
        born = 0;
    }

    /** Its seal has opened, and its glyphs turn into words at last. */
    void breaks(long now) {
        sealed = false;
        born = now;
    }

    boolean sealed() {
        return sealed;
    }

    /** How many gold numbers have been struck since this was last asked, for the sound. */
    int newlyStruck(long now) {
        if (born == 0) return 0;
        int n = 0, all = 0;
        for (Run r : runs) if (r.number >= 0 && now - born >= strikes(r.number) && ++all > struck && r.colour == GOLD) n++;
        struck = Math.max(struck, all);
        return n;
    }

    void draw(GuiGraphicsExtractor g, Font font, int x, int y, int top, int bottom, long now) {
        int resolved = sealed ? 0 : settled(now) ? text.length() : (int) (text.length() * Mth.clamp((now - born) / (double) Math.max(1, words()), 0, 1));
        for (Line line : lines) {
            // Whole lines only: one cut through by the edge of the page looks like a fault.
            if (y >= top && y + LINE <= bottom + 1) {
                for (Run r : runs) {
                    int from = Math.max(r.from, line.from), to = Math.min(r.to, line.to);
                    if (from < to) draw(g, font, line, r, from, to, x, y, resolved, now);
                }
            }
            y += LINE;
        }
    }

    private void draw(GuiGraphicsExtractor g, Font font, Line line, Run r, int from, int to, int x, int y, int resolved, long now) {
        int left = x + font.width(text.substring(line.from, from));
        if (r.number >= 0) {
            long since = born == 0 ? Long.MAX_VALUE : now - born - strikes(r.number);
            if (since < 0) {
                g.fill(left, y + 7, left + font.width(text.substring(from, to)) - 1, y + 8, CUT);
                return;
            }
            // A struck number flashes white and cools to its colour.
            g.text(font, text.substring(from, to), left, y, since > 250 ? r.colour : lerp(0xFFFFFFFF, r.colour, since / 250f), false);
            return;
        }
        int done = Mth.clamp(resolved, from, to);
        if (done > from) g.text(font, text.substring(from, done), left, y, r.colour, false);
        if (typed) {
            if (done < to && done == resolved) g.fill(x + font.width(text.substring(line.from, done)), y, x + font.width(text.substring(line.from, done)) + 5, y + 8, TYPED);
            return;
        }
        for (int i = done; i < to; i++) {
            if (Character.isWhitespace(text.charAt(i))) continue;
            // Any glyph will do: the alphabet is easy to read, so the true letters would give the words away.
            // A sealed line only stirs, a glyph here and a glyph there. One that is turning into words races.
            long turn = sealed ? (now + i * 7919L) / 4000 : now / 90;
            char any = (char) ('a' + Math.floorMod((i * 31L + turn) * 2654435761L >> 8, 26));
            g.text(font, glyph(any), x + font.width(text.substring(line.from, i)), y, GLYPH, false);
        }
    }

    static Component glyph(char letter) {
        return Component.literal(String.valueOf(letter)).withStyle(GLYPHS);
    }

    private static int lerp(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) out |= Math.round(Mth.lerp(t, a >>> shift & 255, b >>> shift & 255)) << shift;
        return out;
    }

    Hand hand() {
        return hand;
    }
}
