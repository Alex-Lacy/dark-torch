package darktorch.raziel.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * An answer with no model behind it, for when he sleeps: whole sentences picked out of the pages players may read, a recipe
 * put into words, or nothing at all rather than a page about something else. {@code title}: the thing it is about.
 */
public record Leaf(String title, String text) {
    /** In characters. An answer stops before the sentence that would go past it, never inside one. */
    private static final int LONGEST = 420;

    /** Words that say what is wanted, or nothing much, and not of what. */
    private static final Set<String> ASKING = Set.copyOf(Book.words("get getting got make making made craft crafted crafting recipe build building create find finding found go going come use used using work working works "
            + "summon call many much often far long big good best better some any there here thing things stuff mod game tell about show give want wants need needs know happen happens please thanks would could should will "
            + "drop drops dropped obtain first start mean means kill beat fight defeat tame chance chances everything anything something really just like have has had did done"));
    private static final Set<String> MAKING = Set.copyOf(Book.words("make making made craft crafted crafting recipe build create"));
    /** Said by a player one way and written in the Book another. */
    private static final Map<String, String> SAME = Map.of("armour", "armor", "wings", "wing", "opponent", "boss");

    /** The best answer to the words among the pages no shut entry covers any of, or empty if none is about what was asked. */
    public static Optional<Leaf> best(Book book, String asked, Seals.Life who) {
        var shut = book.seals().shutTo(who);
        List<Book.Passage> open = book.passages().stream().filter(p -> Reading.whole(p, shut) && p.open()).toList();
        List<String> words = new ArrayList<>();
        for (String w : asked.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) words.addAll(Book.words(SAME.getOrDefault(w, w)));
        List<String> of = words.stream().filter(w -> !ASKING.contains(w)).distinct().toList();
        // "What do I do first?" is all asking and no subject, so then every word counts.
        List<String> subject = of.isEmpty() ? words.stream().distinct().toList() : of;
        if (subject.isEmpty()) return Optional.empty();
        if (words.stream().anyMatch(MAKING::contains)) {
            Optional<Leaf> recipe = open.stream().filter(p -> p.text().startsWith("Recipe for ") && Book.words(p.about()).containsAll(subject))
                    .min(Comparator.comparingInt(p -> Book.words(p.about()).size())).map(Leaf::recipe);
            if (recipe.isPresent()) return recipe;
        }
        boolean way = asked.toLowerCase(Locale.ROOT).matches(".*\\b(how|where)\\b.*");
        Page best = null;
        double most = 0;
        for (Book.Passage p : open) {
            if (p.text().startsWith("Recipe for ") || p.path().startsWith("data/") || p.onlyNames()) continue;
            Page page = Page.of(p, words);
            if (page.pieces.isEmpty()) continue;
            double score = page.score(book, subject, words);
            // The top of a page says what a thing is. How and where come further down it.
            if (way && p.from() == 1) score *= 0.6;
            if (score > most) {
                most = score;
                best = page;
            }
        }
        return best == null ? Optional.empty() : Optional.of(best.answer(book, subject, words));
    }

    /** Some things there are pages about, to ask of instead: the ones with a heading of their own. The same ones for the same {@code pick}. */
    public static List<String> topics(Book book, Seals.Life who, int most, long pick) {
        var shut = book.seals().shutTo(who);
        List<Book.Passage> open = book.passages().stream().filter(p -> Reading.whole(p, shut) && p.open()).toList();
        Set<String> headings = open.stream().filter(p -> p.kind().equals("wiki")).map(p -> Page.of(p, List.of()).title).collect(Collectors.toSet());
        List<String> all = new ArrayList<>(open.stream().filter(p -> !p.about().isEmpty()).map(p -> name(p.about())).filter(headings::contains).distinct().toList());
        java.util.Collections.shuffle(all, new java.util.Random(pick));
        return List.copyOf(all.subList(0, Math.min(most, all.size())));
    }

    // ---- Recipes ----

    private static final Pattern RECIPE = Pattern.compile("Recipe for (.+?)(?: \\(makes (\\d+)\\))?: \\S+ (shaped|shapeless), needs (.+?)(?:, in any arrangement)?\\.(?: Rows from top to bottom: (.*)\\.)?");

    private static Leaf recipe(Book.Passage p) {
        Matcher m = RECIPE.matcher(p.text().strip());
        String name = name(p.about());
        if (!m.matches()) return new Leaf(name, whole(p.text()));
        List<String> needs = Arrays.stream(m.group(4).split(", ")).map(Leaf::some).toList();
        String made = m.group(2) == null ? "" : ", for " + m.group(2) + " of them";
        String how;
        if (m.group(3).equals("shapeless")) how = needs.size() == 1 ? "." : ", in any arrangement.";
        else if (needs.size() == 1 && m.group(4).startsWith("9 ")) how = ", filling the whole crafting grid.";
        else {
            String[] rows = m.group(5) == null ? new String[0] : m.group(5).split(" / ");
            String[] called = rows.length == 3 ? new String[] {"Top row", "Middle", "Bottom"} : rows.length == 2 ? new String[] {"Top row", "Bottom"} : new String[] {"In one row"};
            StringBuilder s = new StringBuilder(".");
            for (int i = 0; i < rows.length && i < called.length; i++)
                s.append(' ').append(called[i]).append(": ").append(Arrays.stream(rows[i].split(" \\+ ")).map(x -> x.equals("empty") ? "nothing" : x.startsWith("#") ? "any " + name(x.substring(1)) : name(x)).collect(Collectors.joining(", "))).append('.');
            how = s.toString();
        }
        return new Leaf(name, "It is made from " + and(needs) + made + how);
    }

    /** "2 dark core" as "2 Dark Cores", and "1 #oak logs", which is any of a kind, as "any Oak Logs". */
    private static String some(String need) {
        String[] a = need.split(" ", 2);
        if (a[1].startsWith("#")) return a[0] + " of any " + name(a[1].substring(1));
        String n = name(a[1]);
        boolean plain = a[0].equals("1") || n.matches(".*(Matter|Soil|Dirt|Dust|Obsidian|Glass|Wool|s)$");
        return a[0] + " " + (plain ? n : n + "s");
    }

    private static String and(List<String> all) {
        return all.size() == 1 ? all.getFirst() : String.join(", ", all.subList(0, all.size() - 1)) + " and " + all.getLast();
    }

    /** "eye of the ophanim" as "Eye of the Ophanim". */
    static String name(String id) {
        return Arrays.stream(id.strip().split("[ _]+")).map(w -> w.matches("of|the|and|a|in|with") ? w : Character.toUpperCase(w.charAt(0)) + w.substring(1)).collect(Collectors.joining(" "));
    }

    // ---- Pages ----

    /** One section of a page: its heading, and whole sentences, list items and table rows. {@code about}: the page it is on. */
    private record Page(String about, String title, List<String> pieces) {
        static Page of(Book.Passage p, List<String> asked) {
            String text = p.text(), about = "", title = "";
            List<String> out = new ArrayList<>();
            if (p.path().equals(Book.GAME_TEXT)) {
                for (String l : text.lines().skip(1).toList()) {
                    int eq = l.indexOf(" = ");
                    if (eq > 0 && !l.contains("%s") && (l.substring(0, eq).contains("tooltip.") || l.substring(0, eq).contains("description"))) out.add(whole(l.substring(eq + 3).strip()));
                }
                return new Page(name(p.about()), name(p.about()), out);
            }
            Matcher from = Pattern.compile("^\\(from the page: (.*)\\)\\n").matcher(text);
            if (from.find()) {
                title = about = from.group(1);
                text = text.substring(from.end());
            }
            Matcher front = Pattern.compile("(?s)^---\n(.*?)\n---\\s*").matcher(text);
            if (front.find()) {
                Matcher summary = Pattern.compile("(?m)^summary: *(.*)$").matcher(front.group(1));
                if (summary.find()) sentences(plain(summary.group(1)), out);
                text = text.substring(front.end());
            }
            StringBuilder prose = new StringBuilder();
            List<String> columns = null;
            for (String line : (text + "\n").split("\n", -1)) {
                String l = line.strip();
                boolean table = l.startsWith("|"), item = l.matches("([-*]|\\d+\\.) .*"), head = l.startsWith("#");
                if (table || item || head || l.isEmpty() || l.startsWith(">")) {
                    sentences(plain(prose.toString()), out);
                    prose.setLength(0);
                }
                if (!table) columns = null;
                if (head) title = plain(l.replaceFirst("^#+ *(\\d+\\. *)?", "")).replaceAll("[.!?]$", "");
                else if (table && !l.matches("[| :-]+")) {
                    List<String> cells = Arrays.stream(l.replaceAll("^\\||\\|$", "").split("\\|")).map(c -> plain(c.strip())).toList();
                    if (columns == null) columns = cells;
                    else out.add(row(columns, cells, asked));
                } else if (item) out.add(whole(plain(l.replaceFirst("^([-*]|\\d+\\.) ", ""))));
                else if (l.startsWith(">")) prose.append(l.replaceFirst("^> ?", "").replaceFirst("^\\*\\*(Tip|Note|Heads up):\\*\\* *", "")).append(' ');
                else if (!table) prose.append(l).append(' ');
            }
            out.removeIf(s -> s.length() < 4 || s.startsWith("Server:") || s.startsWith("See ") || s.contains("This page") || s.startsWith("Here's ") || s.contains("{{"));
            return new Page(about, title, List.copyOf(out));
        }

        /** "Dark sheep, chance: Always; amount: 1." Only the columns asked about, if any are asked about by name. */
        private static String row(List<String> columns, List<String> cells, List<String> asked) {
            if (cells.size() == 2) return whole(cells.getFirst() + ": " + cells.get(1));
            List<String> all = new ArrayList<>(), named = new ArrayList<>();
            for (int i = 1; i < Math.min(columns.size(), cells.size()); i++) {
                List<String> name = Book.words(columns.get(i));
                all.add(columns.get(i).toLowerCase(Locale.ROOT) + ": " + cells.get(i));
                if (!name.isEmpty() && asked.containsAll(name)) named.add(cells.get(i));
            }
            return whole(named.isEmpty() ? cells.getFirst() + ", " + String.join("; ", all) : cells.getFirst() + ": " + String.join("; ", named));
        }

        private static final Pattern END = Pattern.compile("(?<=[.!?])[)\"”]? +(?=[A-Z\"“(])");

        private static void sentences(String prose, List<String> into) {
            for (String s : END.split(prose.strip())) if (!s.isBlank()) into.add(whole(s));
        }

        private static double weight(Book book, String text, Collection<String> asked) {
            Set<String> in = new HashSet<>(Book.words(text));
            return asked.stream().filter(in::contains).mapToDouble(book::rarity).sum();
        }

        /** 0 unless it is about every part of the subject the Book has ever heard of, and about at least one. */
        double score(Book book, List<String> subject, List<String> words) {
            String all = about + " " + title + " " + String.join(" ", pieces);
            Set<String> in = new HashSet<>(Book.words(all));
            if (!in.containsAll(subject)) return 0;
            Set<String> heading = new HashSet<>(Book.words(title));
            double named = weight(book, title, subject);
            // Named only in passing, some one piece must answer to two of the words asked, or it is likely about something else.
            if (named + weight(book, about, subject) == 0 && words.stream().distinct().count() > 1 && pieces.stream().noneMatch(p -> {
                Set<String> its = new HashSet<>(Book.words(p));
                return words.stream().distinct().filter(its::contains).count() > 1;
            })) return 0;
            double full = subject.stream().mapToDouble(book::rarity).sum();
            // How much of its heading was asked for, so that "Dark sheep" beats "Dark sheep and other things".
            double close = heading.isEmpty() ? 0 : (double) heading.stream().filter(words::contains).count() / heading.size();
            // "Where to get it", on the page about the very thing.
            double way = weight(book, about, subject) > 0 && words.stream().anyMatch(w -> !subject.contains(w) && heading.contains(w)) ? full : 0;
            return way + full + named + 2 * full * (named > 0 ? close : 0) + weight(book, about, subject) * 0.5 + 0.6 * weight(book, all, words)
                    + 0.5 * pieces.stream().mapToDouble(p -> weight(book, p, words)).max().orElse(0);
        }

        /** From the piece that answers best, on through what follows it, as far as whole pieces go. From the top if the heading is what was asked about. */
        Leaf answer(Book book, List<String> subject, List<String> words) {
            int from = 0;
            double most = weight(book, title, words) >= weight(book, String.join(" ", words), subject) ? Double.MAX_VALUE : 0;
            for (int i = 0; i < pieces.size(); i++) {
                double w = weight(book, pieces.get(i), words);
                if (w > most) {
                    most = w;
                    from = i;
                }
            }
            // On the subject's own page, a section makes most sense from its top.
            if (weight(book, about, subject) >= subject.stream().mapToDouble(book::rarity).sum() - 1e-6) from = 0;
            // If that piece is reached from the top anyway, begin there, where it makes most sense.
            if (pieces.subList(0, from + 1).stream().mapToInt(p -> p.length() + 1).sum() <= LONGEST) from = 0;
            StringBuilder s = new StringBuilder(pieces.get(from));
            for (int i = from + 1; i < pieces.size() && s.length() + 1 + pieces.get(i).length() <= LONGEST; i++) s.append(' ').append(pieces.get(i));
            return new Leaf(title, s.toString());
        }
    }

    /** With a capital at the start and a stop at the end. */
    private static String whole(String s) {
        s = s.strip();
        if (s.isEmpty()) return s;
        s = Character.toUpperCase(s.charAt(0)) + s.substring(1);
        return s.matches("(?s).*[.!?][)\"”]?$") ? s : s.replaceAll("[:;,]$", "") + ".";
    }

    /** The wiki's markup taken off, the words left alone. */
    static String plain(String s) {
        s = Pattern.compile("\\{\\{item [a-z_]+:([a-z_]+)}}").matcher(s).replaceAll(m -> Matcher.quoteReplacement(name(m.group(1))));
        return s.replaceAll("\\{\\{[^}]*}}", "").replaceAll(" ?See (also )?\\[[^]]*]\\([^)]*\\)( (for|and)[^.]*)?\\.", "").replaceAll("!\\[[^]]*]\\([^)]*\\)", "").replaceAll("\\[([^]]*)]\\([^)]*\\)", "$1")
                .replace("**", "").replace("`", "").replaceAll("(?<!\\w)\\*([^*]+)\\*(?!\\w)", "$1").replaceAll(" {2,}", " ").strip();
    }

    private static final Map<String, Pattern> TALK = Map.of(
            "hello", Pattern.compile("(hi+|hey+|hello+|yo|sup|greetings|good (morning|evening|day)|hail|hiya)( (there|raziel|machine|angel|computer|book|you))?|(hey |hi |yo )?what'?s up"),
            "who", Pattern.compile("(hi |hey |hello )?(who|what) (are|r) (you|u)|what is this( thing)?|what'?s your name|who is raziel|are you (an? )?(ai|bot|robot|human|real|angel)"),
            "help", Pattern.compile("help( me)?|what can (you|i) (do|ask|say)( you| here)?|how does this work|what do you (know|do)|what should i ask"),
            "thanks", Pattern.compile("(ok |okay )?(thanks?|thank you|thx|ty|cheers)( (you|a lot|so much|raziel|machine|angel))*"));

    /** Whether it is only a greeting and the like, which no page answers: "hello", "who", "help" or "thanks", or empty. */
    public static String talk(String asked) {
        String s = asked.toLowerCase(Locale.ROOT).replace('’', '\'').replaceAll("[^a-z' ]", " ").replaceAll(" +", " ").strip();
        return TALK.entrySet().stream().filter(e -> e.getValue().matcher(s).matches()).map(Map.Entry::getKey).findFirst().orElse("");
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
