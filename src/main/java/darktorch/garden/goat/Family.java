package darktorch.garden.goat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import org.jspecify.annotations.Nullable;

/** What one goat has from its mother, what it will hand on, and what a long life has made of it. Part of its {@link GoatRecord}, which is where to ask about it. */
public final class Family {
    /** Horns that haven't come in, and no kind of hop. */
    static final int NONE = -1;
    /** Patches a blanket has room for: the first of the line, and the latest of the rest. */
    public static final int PATCHES = 7;

    /** One mother's patch, in the colour of the mark she led with. Stitched with gold once her kid has passed her route. */
    public record Patch(Mark mark, boolean stitched) {
        static final Codec<Patch> CODEC = RecordCodecBuilder.create(i -> i.group(Mark.CODEC.fieldOf("mark").forGetter(Patch::mark), Codec.BOOL.optionalFieldOf("stitched", false).forGetter(Patch::stitched)).apply(i, Patch::new));
    }

    /** It has taken the bell. */
    public boolean belled;
    public @Nullable UUID mother;
    public int generation = 1;
    /** The oldest first. */
    public final List<Patch> patches = new ArrayList<>();
    /** The shape of its horns: a {@link HopKind}'s number, 0 for prongs, or {@link #NONE} until they've come in. */
    public int horns = NONE;
    /** The one kind of hop it can be sure of by itself. Ask {@link GoatRecord#own}. */
    int own = NONE;
    /** The kinds its mother was sure of, one bit to each. */
    public int reach;
    /** How often it has licked off each trouble that was met with far from home. */
    public final Map<Mark, Integer> licks = new EnumMap<>(Mark.class);
    /** How ripe its owner has chosen to have each mark shown. One that isn't here is as ripe as it gets. */
    public final Map<Mark, Integer> stage = new EnumMap<>(Mark.class);
    /** Trials passed, one bit to a floor. The first is that of the fold's own old goat. */
    int passed;
    /** With the bell on: whether its owner has picked it to stand in the fold. */
    boolean stands = true;

    private record Line(boolean belled, Optional<UUID> mother, int generation, List<Patch> patches, boolean stands) {
        static final Codec<Line> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.BOOL.optionalFieldOf("belled", false).forGetter(Line::belled), UUIDUtil.STRING_CODEC.optionalFieldOf("mother").forGetter(Line::mother),
                Codec.INT.optionalFieldOf("generation", 1).forGetter(Line::generation), Patch.CODEC.listOf().optionalFieldOf("patches", List.of()).forGetter(Line::patches), Codec.BOOL.optionalFieldOf("stands", true).forGetter(Line::stands)).apply(i, Line::new));
        static final Line FIRST = new Line(false, Optional.empty(), 1, List.of(), true);
    }

    private static final Codec<Map<Mark, Integer>> COUNTS = Codec.unboundedMap(Mark.CODEC, Codec.INT);
    static final Codec<Family> CODEC = RecordCodecBuilder.create(i -> i.group(Line.CODEC.optionalFieldOf("line", Line.FIRST).forGetter(f -> new Line(f.belled, Optional.ofNullable(f.mother), f.generation, List.copyOf(f.patches), f.stands)),
            Codec.INT.optionalFieldOf("horns", NONE).forGetter(f -> f.horns), Codec.INT.optionalFieldOf("own", NONE).forGetter(f -> f.own), Codec.INT.optionalFieldOf("reach", 0).forGetter(f -> f.reach),
            COUNTS.optionalFieldOf("licks", Map.of()).forGetter(f -> Map.copyOf(f.licks)), COUNTS.optionalFieldOf("stage", Map.of()).forGetter(f -> Map.copyOf(f.stage)), Codec.INT.optionalFieldOf("passed", 0).forGetter(f -> f.passed))
            .apply(i, (line, horns, own, reach, licks, stage, passed) -> {
                Family f = new Family();
                f.belled = line.belled;
                f.mother = line.mother.orElse(null);
                f.generation = line.generation;
                f.patches.addAll(line.patches);
                f.stands = line.stands;
                f.horns = horns;
                f.own = own;
                f.reach = reach;
                f.licks.putAll(licks);
                f.stage.putAll(stage);
                f.passed = passed;
                return f;
            }));

    /** One more, at the end. When there isn't room the second goes: the first of the line is always there. */
    void patch(Mark mark) {
        patches.add(new Patch(mark, false));
        if (patches.size() > PATCHES) patches.remove(1);
    }
}
