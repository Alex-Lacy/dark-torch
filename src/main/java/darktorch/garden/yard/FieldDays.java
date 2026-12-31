package darktorch.garden.yard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Which schools each player has beaten, and the three who last did it, whom the mirror school is made like. Saved with the world. */
final class FieldDays extends SavedData {
    /** How many schools have to be beaten before the mirror's comes. */
    static final int MIRROR = 3;

    /**
     * Somebody just as she was when the pennant went up. Nothing done to her after that counts.
     * @param did the event she was in, or an empty string
     * @param by  how much she won it by, or lost it if it's under nothing
     * @param raised what she's become since she was given anything
     */
    record Kid(int lean, List<Part> on, Map<Part, Integer> gifts, Set<String> tricks, Temperament temperament, String did, int by, Raised raised) {
        Kid(int lean, List<Part> on, Map<Part, Integer> gifts, Set<String> tricks, Temperament temperament, String did, int by) {
            this(lean, on, gifts, tricks, temperament, did, by, Raised.NEW);
        }

        // In here, not outside: whichever of these classes is asked for first has to be able to load.
        static final Codec<Kid> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("lean").forGetter(Kid::lean), Life.PART.listOf().fieldOf("on").forGetter(Kid::on), Codec.unboundedMap(Life.PART, Codec.INT).fieldOf("gifts").forGetter(Kid::gifts),
                Codec.STRING.listOf().<Set<String>>xmap(Set::copyOf, List::copyOf).fieldOf("tricks").forGetter(Kid::tricks), Codec.STRING.xmap(s -> Temperament.valueOf(s.toUpperCase(java.util.Locale.ROOT)), Temperament::id).fieldOf("temperament").forGetter(Kid::temperament),
                Codec.STRING.fieldOf("did").forGetter(Kid::did), Codec.INT.fieldOf("by").forGetter(Kid::by), Raised.CODEC.optionalFieldOf("raised", Raised.NEW).forGetter(Kid::raised)).apply(i, Kid::new));

        static Kid of(Life l) {
            return new Kid(l.lean, List.copyOf(l.on.values()), Map.copyOf(l.gifts), l.tricks(), l.temperament, "", 0, Raised.of(l));
        }

        Kid did(FieldDay.Kind what, int by) {
            return new Kid(lean, on, gifts, tricks, temperament, what.name(), by, raised);
        }

        Kid raised(Raised to) {
            return new Kid(lean, on, gifts, tricks, temperament, did, by, to);
        }
    }

    /**
     * @param ranks   how far she's got in each of the tallies that decide anything, by name
     * @param stone   what she's cut from, or an empty string for something plain
     * @param handed  the parts whose tricks she had from whoever carved her, without the parts
     * @param twice   she has the player's move, and may be in two events
     * @param further it's her own calling as well, and she does better in the second of them
     * @param moves   every move she has, by the name of its tally
     */
    record Raised(Map<String, Integer> ranks, String stone, List<Part> handed, boolean twice, boolean further, List<String> moves) {
        Raised(Map<String, Integer> ranks, String stone, List<Part> handed, boolean twice, boolean further) {
            this(ranks, stone, handed, twice, further, List.of());
        }

        static final Raised NEW = new Raised(Map.of(), "", List.of(), false, false);
        static final Codec<Raised> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("ranks", Map.of()).forGetter(Raised::ranks), Codec.STRING.optionalFieldOf("stone", "").forGetter(Raised::stone),
                Life.PART.listOf().optionalFieldOf("handed", List.of()).forGetter(Raised::handed), Codec.BOOL.optionalFieldOf("twice", false).forGetter(Raised::twice), Codec.BOOL.optionalFieldOf("further", false).forGetter(Raised::further), Codec.STRING.listOf().optionalFieldOf("moves", List.of()).forGetter(Raised::moves)).apply(i, Raised::new));

        static Raised of(Life l) {
            Map<String, Integer> ranks = new HashMap<>();
            for (Raising.Tally t : Raising.Tally.values()) if (l.raised.rank(t) > 0) ranks.put(t.getSerializedName(), l.raised.rank(t));
            return new Raised(Map.copyOf(ranks), l.stone, l.raised.above().stream().flatMap(m -> m.part().stream()).distinct().toList(), l.raised.has(Raising.Tally.GAMES), l.raised.further(Raising.Tally.GAMES), l.raised.moves().stream().map(Raising.Tally::getSerializedName).toList());
        }

        int rank(String tally) {
            return ranks.getOrDefault(tally, 0);
        }
    }

    /**
     * @param rally how many rings they won with
     * @param mirror whether they've beaten the mirror's
     * @param founding their own yard's day
     */
    record Sheet(int won, boolean abyss, List<Kid> best, int rally, boolean mirror, Founders.Founding founding) {
        Sheet(int won, boolean abyss, List<Kid> best, int rally) {
            this(won, abyss, best, rally, false, Founders.Founding.NONE);
        }

        static final Sheet NEW = new Sheet(0, false, List.of(), 0);
        static final Codec<Sheet> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("won").forGetter(Sheet::won), Codec.BOOL.fieldOf("abyss").forGetter(Sheet::abyss), Kid.CODEC.listOf().fieldOf("best").forGetter(Sheet::best),
                Codec.INT.fieldOf("rally").forGetter(Sheet::rally), Codec.BOOL.optionalFieldOf("mirror", false).forGetter(Sheet::mirror), Founders.Founding.CODEC.optionalFieldOf("founding", Founders.Founding.NONE).forGetter(Sheet::founding)).apply(i, Sheet::new));

        /** The mirror's, between the third school and the first way down, and after the last. */
        boolean mirrored() {
            return best.size() == 3 && (won == MIRROR && !abyss || won >= School.values().length);
        }

        boolean mayMirror() {
            return best.size() == 3 && won >= MIRROR;
        }
    }

    private final Map<UUID, Sheet> sheets = new HashMap<>();
    private static final Codec<FieldDays> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Sheet.CODEC).xmap(saved -> {
        FieldDays all = new FieldDays();
        all.sheets.putAll(saved);
        return all;
    }, all -> all.sheets);
    private static final SavedDataType<FieldDays> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_yard_field_days"), FieldDays::new, CODEC);

    static FieldDays of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    Sheet sheet(UUID player) {
        return sheets.getOrDefault(player, Sheet.NEW);
    }

    void set(UUID player, Sheet to) {
        sheets.put(player, to);
        setDirty();
    }

    /** They've been down. */
    void abyss(UUID player) {
        Sheet s = sheet(player);
        if (!s.abyss) set(player, new Sheet(s.won, true, s.best, s.rally, s.mirror, s.founding));
    }

    /** A day won by these three, against a school, or null for the mirror's. */
    void won(UUID player, @org.jspecify.annotations.Nullable School over, List<Kid> by, int rally) {
        Sheet s = sheet(player);
        set(player, new Sheet(over == null ? s.won : Math.max(s.won, over.ordinal() + 1), s.abyss, List.copyOf(by), rally, s.mirror || over == null, s.founding));
    }

    void founding(UUID player, Founders.Founding to) {
        Sheet s = sheet(player);
        set(player, new Sheet(s.won, s.abyss, s.best, s.rally, s.mirror, to));
    }
}
