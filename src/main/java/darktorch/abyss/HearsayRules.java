package darktorch.abyss;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleSupplier;
import java.util.regex.Pattern;

/** Hearsay's numbers (data/darktorch/hearsay.json), and which of a player's lines are kept and which comes next. Free of the game, so it can be tested alone. */
public final class HearsayRules {
    private HearsayRules() {}

    /** How far off a line hangs: how often, between what distances, how long a line it takes, how large the letters look and how plain they are. */
    public record Band(double chance, double from, double to, int letters, double pixel, double strength) {
        private static Band of(JsonObject o) {
            return new Band(o.get("chance").getAsDouble(), o.get("from").getAsDouble(), o.get("to").getAsDouble(), o.get("most_letters").getAsInt(), o.get("degrees_a_pixel").getAsDouble(), o.get("strength").getAsDouble());
        }
    }

    private static final JsonObject ALL = read();
    public static final Band NEAR = Band.of(ALL.getAsJsonObject("near")), MIDDLE = Band.of(ALL.getAsJsonObject("middle")), FAR = Band.of(ALL.getAsJsonObject("far"));
    static final int FIRST = ticks("first_minutes", 1200), EVERY = ticks("every_minutes", 1200), KEEPS = (int) number("keeps");
    public static final int READS = ticks("reads_seconds", 20), ARRIVES = ticks("arrives_seconds", 20), CLEAR = ticks("clear_fall_seconds", 20), STANDS = ticks("stands_seconds", 20);
    public static final double WITHIN = number("leaves_within"), WIDEST = number("widest_degrees"), IN_SIGHT = number("in_sight"), SIGHT = number("in_sight_degrees"), ASIDE = number("falling_from_degrees"), FARTHEST_ASIDE = number("falling_to_degrees");
    static final double HAPPENS = number("happens"), IN_CHAT = number("in_chat"), REPLACES = number("replaces");
    static final long AGE = (long) (number("least_age_hours") * 3600_000);

    private static JsonObject read() {
        try (InputStream in = HearsayRules.class.getResourceAsStream("/data/darktorch/hearsay.json")) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private static double number(String name) {
        return ALL.get(name).getAsDouble();
    }

    private static int ticks(String name, int each) {
        return (int) Math.round(number(name) * each);
    }

    /** One line: what was typed, when, whether it was in Da'at, whether it has come back, and whether it was only whispered. */
    public record Line(String text, long when, boolean below, boolean shown, boolean whispered) {
        Line seen(boolean is) {
            return new Line(text, when, below, is, whispered);
        }
    }

    private static final Pattern LINK = Pattern.compile("://|www\\.|\\b[\\w-]+\\.(com|net|org|gg|io|tv|be|co|dev|me|xyz|ru|uk|de)\\b", Pattern.CASE_INSENSITIVE);
    /** Two numbers with nothing between them but a comma, a gap or a letter for which way, as places are written. */
    private static final Pattern PLACE = Pattern.compile("-?\\d{2,}[\\s,/;]+([xyzXYZ][:=\\s]*)?-?\\d{2,}|(?<![a-zA-Z])[xyzXYZ]\\s*[:=]?\\s*-?\\d{2,}");

    private static final java.util.Set<String> WHISPERS = java.util.Set.of("msg", "tell", "w", "teammsg", "tm"), ALOUD = java.util.Set.of("me", "say");

    /** The command a word stands for: "minecraft:msg" is msg. */
    private static String plain(String command) {
        return command.substring(command.indexOf(':') + 1);
    }

    static boolean whispers(String command) {
        return WHISPERS.contains(plain(command));
    }

    /** Whether a command says something to somebody. */
    static boolean speaks(String command) {
        return whispers(command) || ALOUD.contains(plain(command));
    }

    /** Whether a line is worth keeping. */
    static boolean worth(String line) {
        if (line.isBlank() || line.startsWith("/") || line.length() > number("most_letters") || LINK.matcher(line).find() || PLACE.matcher(line).find()) return false;
        int words = line.trim().split("\\s+").length;
        return words >= number("least_words") && words <= number("most_words");
    }

    /** A player's lines with this one among them: the first they ever typed below stays for good at the front, and the rest give way now and then. */
    static List<Line> keep(List<Line> had, Line line, DoubleSupplier chance) {
        if (!worth(line.text) || had.stream().anyMatch(l -> l.text.equals(line.text))) return had;
        List<Line> all = new ArrayList<>(had);
        int pinned = !all.isEmpty() && all.getFirst().below ? 1 : 0;
        if (line.below && pinned == 0) all.addFirst(line);
        else if (all.size() - pinned < KEEPS) all.add(line);
        else if (chance.getAsDouble() < REPLACES) all.set(pinned + (int) (chance.getAsDouble() * KEEPS), line);
        else return had;
        return List.copyOf(all);
    }

    /** Which line comes back, or -1 for none: none twice until all have. */
    static int next(List<Line> all, long now, DoubleSupplier chance) {
        List<Integer> can = new ArrayList<>(), fresh = new ArrayList<>();
        for (int k = 0; k < all.size(); k++) {
            Line l = all.get(k);
            if (!l.below && now - l.when < AGE) continue;
            can.add(k);
            if (!l.shown) fresh.add(k);
        }
        List<Integer> from = fresh.isEmpty() ? can : fresh;
        return from.isEmpty() ? -1 : from.get((int) (chance.getAsDouble() * from.size()));
    }

    /** The lines after that one has come back. Once all have, they begin again. */
    static List<Line> shown(List<Line> all, int which, long now) {
        boolean again = all.stream().filter(l -> l.below || now - l.when >= AGE).allMatch(Line::shown);
        List<Line> out = new ArrayList<>();
        for (int k = 0; k < all.size(); k++) out.add(all.get(k).seen(k == which || !again && all.get(k).shown));
        return List.copyOf(out);
    }

    /** How far to the right of where a falling player looks a line's middle hangs, in degrees; less than nothing is to the left. */
    public static double aside(double roll) {
        double side = roll * 2 - 1;
        return Math.copySign(ASIDE + (FARTHEST_ASIDE - ASIDE) * Math.abs(side), side);
    }

    /** How far off a line of so many letters hangs. */
    public static Band band(int letters, double roll) {
        Band b = roll < NEAR.chance ? NEAR : roll < NEAR.chance + FAR.chance ? FAR : MIDDLE;
        return letters > b.letters ? MIDDLE : b;
    }
}
