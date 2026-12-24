package darktorch.raziel.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds what in the machine's answers could be a lie, so the screen can colour it: every number and every named thing,
 * whether this answer lies or not. It is never told which, so the colour can't give a lie away.
 */
public final class Doubt {
    private static final Pattern WORD = Pattern.compile("\\d+(?:[.,:]\\d+)*%?|\\p{L}+");
    private static final Set<String> NUMBERS = Set.of(("one two three four five six seven eight nine ten eleven twelve thirteen fourteen fifteen sixteen seventeen eighteen nineteen twenty "
            + "thirty forty fifty sixty seventy eighty ninety hundred thousand million half third quarter once twice thrice double triple").split(" "));
    /** Names in the game that are nearly always meant as ordinary words. */
    private static final Set<String> ORDINARY = Set.of("air", "item", "light", "marker", "interaction");

    private final Set<String> names = new HashSet<>();
    private int longest = 1;

    /** {@code names}: what everything in the game is called. */
    public Doubt(Collection<String> names) {
        for (String n : names) {
            List<String> words = new ArrayList<>();
            Matcher m = WORD.matcher(n);
            while (m.find()) words.add(m.group());
            String key = key(words);
            if (key.isEmpty() || ORDINARY.contains(key)) continue;
            this.names.add(key);
            longest = Math.max(longest, words.size());
        }
    }

    /** The pieces of the text to colour, as they stand in it. The longest name wins, so "Dark Torch" is one piece. */
    public List<String> in(String text) {
        List<String> words = new ArrayList<>();
        List<Integer> from = new ArrayList<>(), to = new ArrayList<>();
        Matcher m = WORD.matcher(text);
        while (m.find()) {
            words.add(m.group());
            from.add(m.start());
            to.add(m.end());
        }
        Set<String> found = new java.util.LinkedHashSet<>();
        for (int i = 0; i < words.size(); i++) {
            int n = Math.min(longest, words.size() - i);
            while (n > 0 && !names.contains(key(words.subList(i, i + n)))) n--;
            String word = words.get(i).toLowerCase(Locale.ROOT);
            if (n == 0 && (Character.isDigit(word.charAt(0)) || NUMBERS.contains(word))) n = 1;
            if (n == 0) continue;
            found.add(text.substring(from.get(i), to.get(i + n - 1)));
            i += n - 1;
        }
        return List.copyOf(found);
    }

    /** Small letters, and the last word as if there were one of it, so "dark torches" is a dark torch. */
    private static String key(List<String> words) {
        String s = String.join(" ", words).toLowerCase(Locale.ROOT);
        if (s.endsWith("ies")) return s.substring(0, s.length() - 3) + "y";
        if (s.matches(".*(ch|sh|x|ss)es")) return s.substring(0, s.length() - 2);
        return s.length() > 2 && s.endsWith("s") && !s.endsWith("ss") ? s.substring(0, s.length() - 1) : s;
    }
}
