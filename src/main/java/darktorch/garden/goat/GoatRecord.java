package darktorch.garden.goat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import org.jspecify.annotations.Nullable;

/**
 * One goat. This is the goat itself: the body people see ({@link Kid}) is only a view of it, made when somebody's near and thrown away
 * after. Whoever changes one tells its {@link Fold} to save.
 */
public final class GoatRecord {
    /** Not in the Abyss. */
    public static final int HOME = -1;
    /** Kinds of hop: plain, up, long, drop and twist. And how many copied hops it goes by. */
    public static final int KINDS = 5, REMEMBERS = 40;

    public final UUID id, owner;
    public String ownerName, name;
    /** The post it's tied to, remembered while the goat's away so that it can always be called back. Null until it has been tied: it follows its owner. */
    public @Nullable GlobalPos post;
    /** Where it's waiting for its owner to come up to it for the first time, or null. It doesn't follow while it waits. */
    public @Nullable GlobalPos waits;
    /** The Abyss floor it lives on ({@link darktorch.abyss.Slabs#slabAt}), or {@link #HOME}. */
    public int floor = HOME;
    public final Set<Mark> carried = EnumSet.noneOf(Mark.class);
    public final Map<Mark.Place, Mark> worn = new EnumMap<>(Mark.Place.class);
    /** Which place's mark leads, or -1. */
    public int lead = -1;
    /** The three bands of its blanket. */
    public final int[] blanket;
    /** The perches of its game, where they are in the world it's at home in. */
    public final List<BlockPos> route = new ArrayList<>();
    public int best;
    /** The colours of those who followed it cleanly. -1 is a bead of bone, from an old goat. */
    public final List<Integer> beads = new ArrayList<>();
    /** The kinds of the last hops it copied, the oldest first ({@link #REMEMBERS} at most). They're how it moves every day. */
    public final List<Integer> practised = new ArrayList<>();
    /** How often it has tried each kind of hop. */
    public final int[] tries = new int[KINDS];
    /** Nobody's: it comes to a fold to be beaten, and is never one of the flock. */
    public boolean old;
    /** It has once worn four marks, or been sent. The next kid comes after either. */
    public boolean grew, went;
    /** Once it has carried all ten floors it may wear seven small horns, or seven eyes. */
    public boolean ladenHorns, ladenEyes;
    /** The old goats it has met below, one bit to a floor, and in the same order from the sixteenth bit those it has had its bead for. */
    private int met;

    public GoatRecord(UUID id, UUID owner, String ownerName, String name, @Nullable GlobalPos post, int[] blanket) {
        this.id = id;
        this.owner = owner;
        this.ownerName = ownerName;
        this.name = name;
        this.post = post;
        this.blanket = blanket.clone();
    }

    private record Looks(List<Mark> carried, List<Mark> worn, int lead, List<Integer> blanket) {
        static final Codec<Looks> CODEC = RecordCodecBuilder.create(i -> i.group(Mark.CODEC.listOf().optionalFieldOf("carried", List.of()).forGetter(Looks::carried),
                Mark.CODEC.listOf().optionalFieldOf("worn", List.of()).forGetter(Looks::worn), Codec.INT.optionalFieldOf("lead", -1).forGetter(Looks::lead),
                Codec.INT.listOf(3, 3).fieldOf("blanket").forGetter(Looks::blanket)).apply(i, Looks::new));
    }

    private record Game(List<BlockPos> route, int best, List<Integer> beads, List<Integer> practised, List<Integer> tries) {
        static final Codec<Game> CODEC = RecordCodecBuilder.create(i -> i.group(BlockPos.CODEC.listOf().optionalFieldOf("route", List.of()).forGetter(Game::route),
                Codec.INT.optionalFieldOf("best", 0).forGetter(Game::best), Codec.INT.listOf().optionalFieldOf("beads", List.of()).forGetter(Game::beads),
                Codec.INT.listOf().optionalFieldOf("practised", List.of()).forGetter(Game::practised), Codec.INT.listOf().optionalFieldOf("tries", List.of()).forGetter(Game::tries)).apply(i, Game::new));
        static final Game NONE = new Game(List.of(), 0, List.of(), List.of(), List.of());
    }

    public static final Codec<GoatRecord> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.STRING_CODEC.fieldOf("id").forGetter(g -> g.id), UUIDUtil.STRING_CODEC.fieldOf("owner").forGetter(g -> g.owner),
            Codec.STRING.fieldOf("owner_name").forGetter(g -> g.ownerName), Codec.STRING.fieldOf("name").forGetter(g -> g.name), GlobalPos.CODEC.optionalFieldOf("post").forGetter(g -> Optional.ofNullable(g.post)),
            GlobalPos.CODEC.optionalFieldOf("waits").forGetter(g -> Optional.ofNullable(g.waits)), Codec.INT.optionalFieldOf("floor", HOME).forGetter(g -> g.floor), Codec.INT.optionalFieldOf("been", 0).forGetter(g -> (g.old ? 1 : 0) | (g.grew ? 2 : 0) | (g.went ? 4 : 0) | (g.ladenHorns ? 8 : 0) | (g.ladenEyes ? 16 : 0)), Codec.INT.optionalFieldOf("met", 0).forGetter(g -> g.met),
            Looks.CODEC.fieldOf("looks").forGetter(g -> new Looks(List.copyOf(g.carried), List.copyOf(g.worn.values()), g.lead, List.of(g.blanket[0], g.blanket[1], g.blanket[2]))),
            Game.CODEC.optionalFieldOf("game", Game.NONE).forGetter(g -> new Game(List.copyOf(g.route), g.best, List.copyOf(g.beads), List.copyOf(g.practised), Arrays.stream(g.tries).boxed().toList()))).apply(i, GoatRecord::read));

    private static GoatRecord read(UUID id, UUID owner, String ownerName, String name, Optional<GlobalPos> post, Optional<GlobalPos> waits, int floor, int been, int met, Looks looks, Game game) {
        GoatRecord g = new GoatRecord(id, owner, ownerName, name, post.orElse(null), looks.blanket.stream().mapToInt(Integer::intValue).toArray());
        g.waits = waits.orElse(null);
        g.floor = floor;
        g.old = (been & 1) != 0;
        g.grew = (been & 2) != 0;
        g.went = (been & 4) != 0;
        g.ladenHorns = (been & 8) != 0;
        g.ladenEyes = (been & 16) != 0;
        g.met = met;
        g.carried.addAll(looks.carried);
        for (Mark m : looks.worn) g.worn.put(m.place, m);
        g.lead = looks.lead;
        g.route.addAll(game.route);
        g.best = game.best;
        g.beads.addAll(game.beads);
        g.practised.addAll(game.practised);
        for (int k = 0; k < Math.min(KINDS, game.tries.size()); k++) g.tries[k] = game.tries.get(k);
        return g;
    }

    /** It has carried every floor of the Abyss. */
    public boolean laden() {
        return carried.containsAll(EnumSet.range(Mark.CHOKMAH, Mark.MALKUTH));
    }

    /** It has come across the old goat of a floor. False if it had before. */
    boolean meets(int floor) {
        if ((met >> floor & 1) != 0) return false;
        met |= 1 << floor;
        return true;
    }

    /** Home again, it has a bead of bone for each old goat it met for the first time. */
    void beaded() {
        for (int floor = 0; floor < 16; floor++) {
            if ((met >> floor & 1) == 0 || (met >> floor + 16 & 1) != 0) continue;
            met |= 1 << floor + 16;
            beads.add(-1);
        }
    }

    /** It wears a mark in every place. */
    public boolean grown() {
        return worn.size() == Mark.Place.values().length;
    }

    public boolean tied() {
        return post != null;
    }

    public boolean home() {
        return floor == HOME;
    }

    /** The four worn marks in one number, as {@link Mark#worn} reads them. */
    public int packed() {
        int all = 0;
        for (Mark m : worn.values()) all |= m.ordinal() + 1 << m.place.ordinal() * 8;
        return all;
    }
}
