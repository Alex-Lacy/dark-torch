package darktorch.garden.goat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;

/**
 * One goat. This is the goat itself: the body people see ({@link Kid}) is only a view of it, made when somebody's near and thrown away
 * after. Whoever changes one tells its {@link Fold} to save.
 */
public final class GoatRecord {
    /** Not in the Abyss. */
    public static final int HOME = -1;

    public final UUID id, owner;
    public String ownerName, name;
    /** The post it belongs to. It's remembered while the goat's away, so that it can always be called back. */
    public GlobalPos post;
    /** The Abyss floor it lives on ({@link darktorch.abyss.Slabs#slabAt}), or {@link #HOME}. */
    public int floor = HOME;
    public final Set<Mark> carried = EnumSet.noneOf(Mark.class);
    public final Map<Mark.Place, Mark> worn = new EnumMap<>(Mark.Place.class);
    /** Which place's mark leads, or -1. */
    public int lead = -1;
    /** The three bands of its blanket. */
    public final int[] blanket;
    /** The perches of its game, from the post. */
    public final List<BlockPos> route = new ArrayList<>();
    public int best;
    /** The colours of those who followed it cleanly. */
    public final List<Integer> beads = new ArrayList<>();

    public GoatRecord(UUID id, UUID owner, String ownerName, String name, GlobalPos post, int[] blanket) {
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

    private record Game(List<BlockPos> route, int best, List<Integer> beads) {
        static final Codec<Game> CODEC = RecordCodecBuilder.create(i -> i.group(BlockPos.CODEC.listOf().optionalFieldOf("route", List.of()).forGetter(Game::route),
                Codec.INT.optionalFieldOf("best", 0).forGetter(Game::best), Codec.INT.listOf().optionalFieldOf("beads", List.of()).forGetter(Game::beads)).apply(i, Game::new));
        static final Game NONE = new Game(List.of(), 0, List.of());
    }

    public static final Codec<GoatRecord> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.STRING_CODEC.fieldOf("id").forGetter(g -> g.id), UUIDUtil.STRING_CODEC.fieldOf("owner").forGetter(g -> g.owner),
            Codec.STRING.fieldOf("owner_name").forGetter(g -> g.ownerName), Codec.STRING.fieldOf("name").forGetter(g -> g.name), GlobalPos.CODEC.fieldOf("post").forGetter(g -> g.post),
            Codec.INT.optionalFieldOf("floor", HOME).forGetter(g -> g.floor), Looks.CODEC.fieldOf("looks").forGetter(g -> new Looks(List.copyOf(g.carried), List.copyOf(g.worn.values()), g.lead, List.of(g.blanket[0], g.blanket[1], g.blanket[2]))),
            Game.CODEC.optionalFieldOf("game", Game.NONE).forGetter(g -> new Game(List.copyOf(g.route), g.best, List.copyOf(g.beads)))).apply(i, GoatRecord::read));

    private static GoatRecord read(UUID id, UUID owner, String ownerName, String name, GlobalPos post, int floor, Looks looks, Game game) {
        GoatRecord g = new GoatRecord(id, owner, ownerName, name, post, looks.blanket.stream().mapToInt(Integer::intValue).toArray());
        g.floor = floor;
        g.carried.addAll(looks.carried);
        for (Mark m : looks.worn) g.worn.put(m.place, m);
        g.lead = looks.lead;
        g.route.addAll(game.route);
        g.best = game.best;
        g.beads.addAll(game.beads);
        return g;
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
