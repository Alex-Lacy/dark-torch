package darktorch.raziel.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The designer's list of what Raziel keeps back (oracle/seals.json); everything else he tells. A lock opens when you have
 * been to its place. A path is answered with a hint that grows plainer with what you have done. A seal opens to a plea.
 * All of it is judged on the player's record, never on what they say.
 */
public final class Seals {
    public enum Kind { LOCK, PATH, SEAL }

    /** What the game knows a player to have done. {@code deed} is summoned, fought, died_to, slain, reached, seen, carries, tried or done. */
    public interface Life {
        int times(String deed, String thing);

        /** Whether they have broken this seal. */
        boolean broke(String seal);

        /** The same life, with one more seal broken. */
        default Life having(String justBroken) {
            Life before = this;
            return new Life() {
                @Override
                public int times(String deed, String thing) {
                    return before.times(deed, thing);
                }

                @Override
                public boolean broke(String seal) {
                    return seal.equals(justBroken) || before.broke(seal);
                }
            };
        }
    }

    /** Someone who has done nothing, to whom everything on the list is shut. */
    public static final Life NOBODY = new Life() {
        @Override
        public int times(String deed, String thing) {
            return 0;
        }

        @Override
        public boolean broke(String seal) {
            return false;
        }
    };

    private static final Pattern CONDITION = Pattern.compile("(summoned|fought|died_to|slain|reached|seen|carries|tried|done)\\(([\\w:./-]+)\\)(?: *>= *(\\d+))?");

    /** Such as "slain(darktorch:abaddon) >= 1". Without a number, once is enough. */
    public record Condition(String deed, String thing, int least) {
        static Condition of(String s) {
            // A lock the designer means to keep shut for good: no deed opens it.
            if (s.strip().equals("never")) return new Condition("never", "never", 1);
            Matcher m = CONDITION.matcher(s.strip());
            if (!m.matches()) throw new IllegalArgumentException("not a condition: " + s);
            return new Condition(m.group(1), m.group(2), m.group(3) == null ? 1 : Integer.parseInt(m.group(3)));
        }

        boolean holds(Life who) {
            return !deed.equals("never") && who.times(deed, thing) >= least;
        }
    }

    public record Rung(List<Condition> when, String hint) {}

    /**
     * @param about      the thing it concerns, by registry id, which decides a pleader's standing
     * @param opens      any one of these opens a lock or seal, or has a path told plainly
     * @param refusal    a lock's one sentence
     * @param rungs      a path's hints, faintest first
     * @param withSeal   the seal that also opens a path, or empty
     * @param summary    for the judge: what lies under a seal
     * @param openFacts  for the judge: what anyone may know of the same thing
     * @param revelation what he reads out when a seal opens
     * @param hides      for him: in a few words, what kind of thing is struck out, so that he keeps nothing else back
     * @param machineSays the false answer the machine gives with no Book in it, or empty to have one made up
     * @param values     how the true answer may be worded, which must never be said while this is shut
     */
    public record Entry(String id, Kind kind, String label, boolean great, String about, List<List<Pattern>> keywords, List<Condition> opens, String refusal,
                        List<Rung> rungs, String withSeal, String summary, String openFacts, String revelation, String hides, String machineSays, List<Pattern> values) {
        public boolean openTo(Life who) {
            return kind == Kind.SEAL && who.broke(id) || !withSeal.isEmpty() && who.broke(withSeal) || any(opens, who);
        }

        /** The game's word to him when a question touches this while it is shut. */
        String note(Life who) {
            return switch (kind) {
                case SEAL -> "A sealed measure bears on this: " + label + (hides.isEmpty() ? "" : ", which hides only " + hides) + ". If the asker wants something else, answer it in full from the open lines, "
                        + "and leave the seal out of it. If they want what it hides, say so, and answer the rest of what they asked. Give no total, most, least or sum that depends on the sealed part, "
                        + "and say nothing about whether a thing is or is not written there. Then name the seal once. Do not explain how a seal opens unless they ask: the page tells them.";
                case LOCK -> "This lies behind a lock: " + label + ". Say exactly this and nothing more about it: " + refusal;
                case PATH -> "This is a way the asker must find. Give this hint in your own voice: " + hint(who) + " Add no fact, name nothing it does not name, and give no step it does not give.";
            };
        }

        /** The highest rung they have earned, or the first. */
        String hint(Life who) {
            for (int i = rungs.size() - 1; i > 0; i--) if (any(rungs.get(i).when, who)) return rungs.get(i).hint;
            return rungs.getFirst().hint;
        }

        /** Whether these words give the true answer. */
        boolean givenAwayBy(String words) {
            return values.stream().anyMatch(v -> v.matcher(words).find());
        }

        private boolean namedIn(String asked) {
            return keywords.stream().anyMatch(all -> all.stream().allMatch(w -> w.matcher(asked).find()));
        }
    }

    private static boolean any(List<Condition> of, Life who) {
        return of.stream().anyMatch(c -> c.holds(who));
    }

    private final Map<String, Entry> entries = new LinkedHashMap<>();

    static Seals read(JsonArray list) {
        Seals s = new Seals();
        for (JsonElement e : list) {
            JsonObject o = e.getAsJsonObject();
            Kind kind = Kind.valueOf(string(o, "kind").toUpperCase(Locale.ROOT));
            List<List<Pattern>> keywords = new ArrayList<>();
            if (o.has("keywords")) for (JsonElement k : o.getAsJsonArray("keywords")) keywords.add(strings(k).stream().map(Seals::word).toList());
            List<Rung> rungs = new ArrayList<>();
            if (o.has("rungs")) for (JsonElement r : o.getAsJsonArray("rungs")) rungs.add(new Rung(conditions(r.getAsJsonObject(), "when"), string(r.getAsJsonObject(), "hint")));
            Entry made = new Entry(string(o, "id"), kind, string(o, "label"), string(o, "size").equals("great"), string(o, "about"), keywords,
                    conditions(o, kind == Kind.PATH ? "plain_when" : "opens_when"), string(o, "refusal"), rungs, string(o, "seal"), string(o, "summary"), string(o, "open_facts"), string(o, "revelation"),
                    string(o, "hides"), string(o, "machine_says"), o.has("values") ? strings(o.get("values")).stream().map(v -> Pattern.compile(v, Pattern.CASE_INSENSITIVE)).toList() : List.of());
            String lacks = made.label.isEmpty() ? "label" : switch (kind) {
                case SEAL -> made.about.isEmpty() ? "about" : made.summary.isEmpty() ? "summary" : made.revelation.isEmpty() ? "revelation" : "";
                case LOCK -> made.opens.isEmpty() ? "opens_when" : made.refusal.isEmpty() ? "refusal" : "";
                case PATH -> made.opens.isEmpty() ? "plain_when" : made.rungs.isEmpty() ? "rungs" : "";
            };
            if (kind == Kind.PATH && !made.machineSays.isEmpty()) throw new IllegalArgumentException(made.id + " is a path, which the machine answers with its first hint");
            if (!lacks.isEmpty()) throw new IllegalArgumentException(made.id + " has no " + lacks);
            if (s.entries.put(made.id, made) != null) throw new IllegalArgumentException("two entries called " + made.id);
        }
        return s;
    }

    /** A word as a player may write it: "drop" is in "drops" and "dropped", but not in "raindrop". */
    private static Pattern word(String w) {
        return Pattern.compile("\\b" + Pattern.quote(w) + "(s|es|ed|ing|[a-z](ed|ing))?\\b", Pattern.CASE_INSENSITIVE);
    }

    private static String string(JsonObject o, String key) {
        return o.has(key) ? o.get(key).getAsString() : "";
    }

    static List<String> strings(JsonElement array) {
        return array.getAsJsonArray().asList().stream().map(JsonElement::getAsString).toList();
    }

    private static List<Condition> conditions(JsonObject o, String key) {
        return o.has(key) ? strings(o.get(key)).stream().map(Condition::of).toList() : List.of();
    }

    /** What the list asks about a player's life, as it stands now, so that it can be read off the server's thread. */
    public Life asOfNow(Life who) {
        record Deed(String deed, String thing) {}
        Map<Deed, Integer> times = new HashMap<>();
        Set<String> broken = new HashSet<>();
        for (Entry e : entries.values()) {
            List<Condition> all = new ArrayList<>(e.opens);
            for (Rung r : e.rungs) all.addAll(r.when);
            for (Condition c : all) times.put(new Deed(c.deed, c.thing), who.times(c.deed, c.thing));
            if (e.kind == Kind.SEAL) for (String deed : List.of("summoned", "fought", "died_to", "slain")) times.put(new Deed(deed, e.about), who.times(deed, e.about));
            if (who.broke(e.id)) broken.add(e.id);
        }
        return new Life() {
            @Override
            public int times(String deed, String thing) {
                return times.getOrDefault(new Deed(deed, thing), 0);
            }

            @Override
            public boolean broke(String seal) {
                return broken.contains(seal);
            }
        };
    }

    public Entry get(String id) {
        return entries.get(id);
    }

    /** The seals, in the order they are listed. */
    public List<Entry> seals() {
        return entries.values().stream().filter(e -> e.kind == Kind.SEAL).toList();
    }

    /** The entries that are not open to them. */
    public Set<String> shutTo(Life who) {
        Set<String> out = new LinkedHashSet<>();
        for (Entry e : entries.values()) if (!e.openTo(who)) out.add(e.id);
        return out;
    }

    /** Those of these entries that a question speaks of by name, whatever the search finds. */
    Set<String> namedIn(String asked, Set<String> among) {
        Set<String> out = new LinkedHashSet<>();
        for (String id : among) if (entries.get(id).namedIn(asked)) out.add(id);
        return out;
    }
}
