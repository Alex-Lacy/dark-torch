package darktorch.garden.yard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.Nullable;

/** What has come of the way a child's been raised (The Yard, section 18): how much of each kind of thing she has done, what she's dressed as, whose marks are on her plinth, and whose hands she's had on her. Kept in her {@link Life}. */
public final class Raising {
    /** The five kinds of thing a child does. What she does most of is her calling, which she's dressed for: a flyer, a pond child, a player, a minder and a traveller. */
    public enum Tally implements StringRepresentable {
        AIR, WATER, GAMES, COMPANY, AWAY;

        static final Codec<Tally> CODEC = StringRepresentable.fromEnum(Tally::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** In a plain smock; with the one she'd wear drawn by her plinth; in it; and with a mark of her own. */
    public enum Stage implements StringRepresentable {
        PLAIN, OFFERED, DRESSED, SIGNED;

        static final Codec<Stage> CODEC = StringRepresentable.fromEnum(Stage::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * What a signed child cuts on her plinth, and what stands above the marks of those she has carved.
     * @param build -1 for any heavy step, 0 for the middle and 1 for any light one
     * @param part  what she handed down with it, on the plinth of somebody she carved
     */
    public record Mark(UUID child, Tally calling, Temperament temperament, int build, Optional<Part> part) {
        static final Codec<Mark> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.CODEC.fieldOf("child").forGetter(Mark::child), Tally.CODEC.fieldOf("calling").forGetter(Mark::calling),
                Codec.intRange(0, Temperament.values().length - 1).xmap(n -> Temperament.values()[n], Temperament::ordinal).fieldOf("temperament").forGetter(Mark::temperament), Codec.intRange(-1, 1).fieldOf("build").forGetter(Mark::build),
                Life.PART.optionalFieldOf("part").forGetter(Mark::part)).apply(i, Mark::new));

        /** Which of the seventy-five it is. */
        public int which() {
            return (calling.ordinal() * Temperament.values().length + temperament.ordinal()) * 3 + build + 1;
        }

        Mark with(@Nullable Part part) {
            return new Mark(child, calling, temperament, build, Optional.ofNullable(part));
        }
    }

    /** How many times over she's done a kind of thing by each rank of it, and how many ranks there are before she has signed. */
    static final int[] RANKS = {40, 120, 250, 450, 700};
    static final int UNSIGNED = 3;
    /** Different things done before she can be dressed, and before she signs; tricks taught and Field Days stood in by then; marks above her own; things remembered of how she's been treated lately. */
    static final int DRESSES = 25, SIGNS = 60, TEACHES = 5, DAYS = 3, ABOVE = 2, LATELY = 60;
    /** What a thing counts for if you asked her to it; and how many of her own count for each thing you do about the yard. */
    static final int ASKED = 3, MAY = 3;

    private record Saved(List<Integer> tallies, List<Tally> order, String last, int deeds, Stage stage, Optional<Tally> calling, boolean agreed, boolean learned, List<String> taught, int days, Optional<Mark> mark, List<Mark> above, String school) {
        static final Codec<Saved> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.listOf().optionalFieldOf("tallies", List.of()).forGetter(Saved::tallies), Tally.CODEC.listOf().optionalFieldOf("order", List.of()).forGetter(Saved::order),
                Codec.STRING.optionalFieldOf("last", "").forGetter(Saved::last), Codec.INT.optionalFieldOf("deeds", 0).forGetter(Saved::deeds), Stage.CODEC.optionalFieldOf("stage", Stage.PLAIN).forGetter(Saved::stage),
                Tally.CODEC.optionalFieldOf("calling").forGetter(Saved::calling), Codec.BOOL.optionalFieldOf("agreed", false).forGetter(Saved::agreed), Codec.BOOL.optionalFieldOf("learned", false).forGetter(Saved::learned),
                Codec.STRING.listOf().optionalFieldOf("taught", List.of()).forGetter(Saved::taught), Codec.INT.optionalFieldOf("days", 0).forGetter(Saved::days), Mark.CODEC.optionalFieldOf("mark").forGetter(Saved::mark),
                Mark.CODEC.listOf().optionalFieldOf("above", List.of()).forGetter(Saved::above), Codec.STRING.optionalFieldOf("school", "").forGetter(Saved::school)).apply(i, Saved::new));
    }

    /** lately: whose hands each of the last was, or nothing if it was her own doing. */
    private record Treated(Map<UUID, Integer> polish, int weather, List<String> lately, Map<String, Integer> since) {
        static final Treated NOT = new Treated(Map.of(), 0, List.of(), Map.of());
        static final Codec<Treated> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT).optionalFieldOf("polish", Map.of()).forGetter(Treated::polish), Codec.INT.optionalFieldOf("weather", 0).forGetter(Treated::weather),
                Codec.STRING.listOf().optionalFieldOf("lately", List.of()).forGetter(Treated::lately), Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("since", Map.of()).forGetter(Treated::since)).apply(i, Treated::new));
    }

    static final Codec<Raising> CODEC = RecordCodecBuilder.create(i -> i.group(Saved.CODEC.fieldOf("done").forGetter(Raising::saved), Treated.CODEC.optionalFieldOf("treated", Treated.NOT).forGetter(Raising::treated)).apply(i, Raising::new));

    private final int[] tallies = new int[Tally.values().length];
    /** The one that grew last is last. */
    private final List<Tally> order = new ArrayList<>();
    private String last = "";
    /** How many times she's gone from one thing to a different one. */
    private int deeds;
    Stage stage = Stage.PLAIN;
    @Nullable Tally calling;
    /** The drawing by her plinth's been tapped. */
    boolean agreed;
    /** From another child. */
    boolean learned;
    final Set<String> taught = new LinkedHashSet<>();
    int days;
    @Nullable Mark mark;
    /** Her carver's, and then her carver's carver's. */
    final List<Mark> above = new ArrayList<>();
    /** Whose school she's at, by {@link School#name}, or nothing. */
    String school = "";

    private final Map<UUID, Integer> polish = new HashMap<>();
    private int weather;
    private final Deque<String> lately = new ArrayDeque<>();
    private final Map<String, Integer> since = new HashMap<>();

    /** How many more things of her own doing may count before somebody does something about the yard again. Never saved. */
    int may;

    Raising() {}

    private Raising(Saved s, Treated t) {
        for (int i = 0; i < Math.min(tallies.length, s.tallies.size()); i++) tallies[i] = s.tallies.get(i);
        order.addAll(s.order);
        last = s.last;
        deeds = s.deeds;
        stage = s.stage;
        calling = s.calling.orElse(null);
        agreed = s.agreed;
        learned = s.learned;
        taught.addAll(s.taught);
        days = s.days;
        mark = s.mark.orElse(null);
        above.addAll(s.above);
        school = s.school;
        polish.putAll(t.polish);
        weather = t.weather;
        lately.addAll(t.lately);
        since.putAll(t.since);
    }

    private Saved saved() {
        return new Saved(java.util.Arrays.stream(tallies).boxed().toList(), List.copyOf(order), last, deeds, stage, Optional.ofNullable(calling), agreed, learned, List.copyOf(taught), days, Optional.ofNullable(mark), List.copyOf(above), school);
    }

    private Treated treated() {
        return new Treated(Map.copyOf(polish), weather, List.copyOf(lately), Map.copyOf(since));
    }

    // ---- What she does ----

    /** She has done one thing of a kind. asked: somebody had her do it, or did it with her. True if it counted for anything. */
    boolean does(Tally kind, String what, boolean asked) {
        boolean same = what.equals(last);
        if (!same) deeds++;
        last = what;
        if (!asked && may <= 0) return false;
        if (!asked) may--;
        adds(kind, asked && !same ? ASKED : 1);
        return true;
    }

    void adds(Tally kind, int much) {
        tallies[kind.ordinal()] += much;
        order.remove(kind);
        order.add(kind);
    }

    public int tally(Tally kind) {
        return tallies[kind.ordinal()];
    }

    /** From 0 to 5, and no further than 3 till she has signed: what she's done past that is hers as soon as she does. */
    public int rank(Tally kind) {
        int n = 0;
        while (n < RANKS.length && tallies[kind.ordinal()] >= RANKS[n]) n++;
        return signed() ? n : Math.min(n, UNSIGNED);
    }

    /** What she's done most of, and of two alike what she's done lately. */
    public Tally most() {
        Tally best = null;
        for (Tally t : order) if (best == null || tally(t) >= tally(best)) best = t;
        return best == null ? Tally.COMPANY : best;
    }

    // ---- What she is ----

    public Stage stage() {
        return stage;
    }

    public boolean dressed() {
        return stage.compareTo(Stage.DRESSED) >= 0;
    }

    public boolean signed() {
        return stage == Stage.SIGNED;
    }

    /** What she's dressed as, or null while her smock's plain. */
    public @Nullable Tally calling() {
        return dressed() ? calling : null;
    }

    public @Nullable Mark mark() {
        return mark;
    }

    /** Her carver's mark, and then her carver's carver's. */
    public List<Mark> above() {
        return List.copyOf(above);
    }

    /** What she wears a trim for: her own carver's calling, or null if nobody carved her. */
    public @Nullable Tally trim() {
        return above.isEmpty() ? null : above.getFirst().calling;
    }

    /** Every move she has: her own calling's, and those of the marks above hers. */
    public Set<Tally> moves() {
        Set<Tally> all = EnumSet.noneOf(Tally.class);
        if (calling() != null) all.add(calling());
        above.forEach(m -> all.add(m.calling));
        return all;
    }

    public boolean has(Tally move) {
        return moves().contains(move);
    }

    /** Her own calling's the same as one that was handed down to her, so its move goes further. */
    public boolean further(Tally move) {
        return calling() == move && above.stream().anyMatch(m -> m.calling == move);
    }

    /** Which school she's at, or null if she isn't at one. */
    public @Nullable School school() {
        for (School s : School.values()) if (s.name().equals(school)) return s;
        return null;
    }

    // ---- How she's treated ----

    /** Somebody's hands were on her: how, by any name. It counts again only once she's done something else since. True if it did. */
    boolean handled(UUID by, String how) {
        Integer when = since.put(how, deeds);
        if (when != null && when == deeds) return false;
        polish.merge(by, 1, Integer::sum);
        remembers(by.toString());
        return true;
    }

    /** She did something on her own account. */
    void weathers() {
        weather++;
        remembers("");
    }

    private void remembers(String whose) {
        lately.add(whose);
        while (lately.size() > LATELY) lately.poll();
    }

    /** By everybody, or by one. */
    public int polish() {
        return polish.values().stream().mapToInt(n -> n).sum();
    }

    public int polish(UUID by) {
        return polish.getOrDefault(by, 0);
    }

    public int weather() {
        return weather;
    }

    /** Whose hands each of the last sixty things was, the oldest first: nothing for her own. */
    List<String> lately() {
        return List.copyOf(lately);
    }
}
