package darktorch.raziel.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Everything Raziel may read: passages of the mod's own code, data, text and wiki, packed at build time by
 * tools/pack_raziel.py, with a plain keyword search (BM25) over them. Plain Java, so it is unit tested without the game.
 */
public final class Book {
    /** One passage. {@code kind} is ledger, card, code, data or wiki; {@code about} is the thing a card or ledger describes, or empty. */
    public record Passage(String kind, String mod, String path, int from, int to, String text, String about) {
        /** Where it is from, as the model sees it and as /raziel why shows it. */
        public String where() {
            return kind.equals("card") || kind.equals("ledger") ? path + " (" + kind + ")" : path + " lines " + from + "-" + to;
        }
    }

    private static final Pattern WORD = Pattern.compile("[A-Za-z]+|\\d+(?:\\.\\d+)?");
    private static final Set<String> COMMON = Set.of(("the a an of to in is it and or for on at by be as with that this from are was not if its into can "
            + "do does how what which who when where why i you me my").split(" "));
    /** Written prose, and tables made for asking, come a little ahead of raw code. */
    private static final Map<String, Double> WEIGHT = Map.of("wiki", 1.25, "ledger", 1.4, "card", 1.4);
    /** A card or ledger about the very thing asked for by name comes well ahead. */
    private static final double NAMED = 2;
    /** BM25's usual constants: how fast repeats stop counting, and how much long passages are marked down. */
    private static final double K = 1.2, B = 0.75;

    private final List<Passage> passages;
    private final List<Map<String, Integer>> counts = new ArrayList<>();
    private final List<List<String>> about = new ArrayList<>();
    private final int[] lengths;
    private final double averageLength;
    private final Map<String, Double> rarity = new HashMap<>();
    private final String contents;

    private Book(List<Passage> passages, String contents) {
        this.passages = List.copyOf(passages);
        this.contents = contents;
        lengths = new int[passages.size()];
        Map<String, Integer> seenIn = new HashMap<>();
        long total = 0;
        for (int i = 0; i < passages.size(); i++) {
            Map<String, Integer> c = new HashMap<>();
            for (String w : words(passages.get(i).path() + " " + passages.get(i).text())) {
                c.merge(w, 1, Integer::sum);
                lengths[i]++;
            }
            counts.add(c);
            about.add(words(passages.get(i).about()));
            total += lengths[i];
            for (String w : c.keySet()) seenIn.merge(w, 1, Integer::sum);
        }
        averageLength = Math.max(1, (double) total / Math.max(1, passages.size()));
        int n = passages.size();
        seenIn.forEach((w, k) -> rarity.put(w, Math.log(1 + (n - k + 0.5) / (k + 0.5))));
    }

    /** Reads a packed book, keeping only the passages about mods that are here. */
    public static Book read(Reader in, Predicate<String> modPresent) {
        JsonObject root = JsonParser.parseReader(in).getAsJsonObject();
        List<Passage> list = new ArrayList<>();
        for (JsonElement e : root.getAsJsonArray("passages")) {
            JsonObject o = e.getAsJsonObject();
            String mod = o.get("mod").getAsString();
            if (modPresent.test(mod)) list.add(new Passage(o.get("kind").getAsString(), mod, o.get("path").getAsString(), o.get("from").getAsInt(), o.get("to").getAsInt(), o.get("text").getAsString(), o.get("about").getAsString()));
        }
        StringBuilder contents = new StringBuilder();
        JsonObject byMod = root.getAsJsonObject("contents");
        for (String mod : new TreeSet<>(byMod.keySet())) if (modPresent.test(mod)) contents.append(byMod.get(mod).getAsString()).append("\n\n");
        return new Book(list, contents.toString().strip());
    }

    public int size() {
        return passages.size();
    }

    /** What the Book holds, by name, for the fixed part of the prompt. */
    public String contents() {
        return contents;
    }

    static List<String> words(String text) {
        List<String> out = new ArrayList<>();
        Matcher m = WORD.matcher(text);
        while (m.find()) {
            for (String part : m.group().replaceAll("([a-z])([A-Z])", "$1 $2").split(" ")) {
                String w = part.toLowerCase(Locale.ROOT);
                if (COMMON.contains(w)) continue;
                out.add(stem(w));
            }
        }
        return out;
    }

    /** Enough that "crafting" finds "craft", and "enrages" finds "enraged". */
    private static String stem(String w) {
        if (w.length() > 3 && w.endsWith("s") && !w.endsWith("ss")) w = w.substring(0, w.length() - 1);
        if (w.length() > 5 && w.endsWith("ing")) w = w.substring(0, w.length() - 3);
        else if (w.length() > 4 && w.endsWith("ed")) w = w.substring(0, w.length() - 2);
        return w.length() > 3 && w.endsWith("e") ? w.substring(0, w.length() - 1) : w;
    }

    /** The {@code most} passages that best match the words, best first. */
    public List<Passage> search(String query, int most) {
        return search(query, most, p -> true);
    }

    public List<Passage> search(String query, int most, Predicate<Passage> among) {
        record Hit(int index, double score) {}
        List<String> asked = words(query);
        List<Hit> hits = new ArrayList<>();
        for (int i = 0; i < passages.size(); i++) {
            Map<String, Integer> c = counts.get(i);
            double score = 0;
            for (String w : asked) {
                int n = c.getOrDefault(w, 0);
                if (n > 0) score += rarity.get(w) * n * (K + 1) / (n + K * (1 - B + B * lengths[i] / averageLength));
            }
            if (!about.get(i).isEmpty() && asked.containsAll(about.get(i))) score *= NAMED;
            if (score > 0 && among.test(passages.get(i))) hits.add(new Hit(i, score * WEIGHT.getOrDefault(passages.get(i).kind(), 1.0)));
        }
        hits.sort(Comparator.comparingDouble(Hit::score).reversed().thenComparingInt(Hit::index));
        return hits.stream().limit(most).map(h -> passages.get(h.index())).toList();
    }

    /** The passages of one writing from a line on: "read on from here". */
    public List<Passage> turnTo(String path, int line) {
        if (path.isBlank()) return List.of();
        return passages.stream().filter(p -> !p.kind().equals("card") && !p.kind().equals("ledger") && p.path().endsWith(path) && p.to() >= line)
                .limit(3).toList();
    }

    /** Passages as the model reads them. Everything he is shown goes through here. */
    public static String show(List<Passage> found) {
        if (found.isEmpty()) return "The Book holds nothing under those words.";
        StringBuilder s = new StringBuilder();
        for (Passage p : found) s.append("--- ").append(p.where()).append(" ---\n").append(p.text()).append("\n\n");
        return s.toString().strip();
    }

    static JsonArray array(JsonElement... of) {
        JsonArray a = new JsonArray();
        for (JsonElement e : of) a.add(e);
        return a;
    }
}
