package darktorch.garden.yard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Everything there is to know of one child, kept in {@link Lives}. The {@link YardChild} that's seen is only a view of it, made and taken away as people come and go. */
public final class Life {
    /** At her plinth and about it, on her owner's back, set down somewhere else for a while, by a lamp in the Abyss where she's waiting to be found, or away at another school with her place kept. */
    public enum Where implements StringRepresentable {
        HOME, CARRIED, GUEST, WAITS, SCHOOL;

        static final Codec<Where> CODEC = StringRepresentable.fromEnum(Where::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** Where somebody's feet go. */
    public record Spot(ResourceKey<Level> dimension, Vec3 at) {
        static final Codec<Spot> CODEC = RecordCodecBuilder.create(i -> i.group(ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Spot::dimension), Vec3.CODEC.fieldOf("at").forGetter(Spot::at)).apply(i, Spot::new));

        BlockPos pos() {
            return BlockPos.containing(at);
        }
    }

    static final Codec<Part> PART = Codec.STRING.xmap(s -> Part.valueOf(s.toUpperCase(java.util.Locale.ROOT)), Part::id);

    /** What she's made of: whether she's out of her block, what's been given and how often, and what of it she has on. */
    private record Looks(boolean freed, List<Part> on, Map<Part, Integer> gifts, int lean, int temperament, int face, int notches, Direction faces, String stone, Optional<Spot> camp) {
        static final Codec<Looks> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.BOOL.fieldOf("freed").forGetter(Looks::freed), PART.listOf().fieldOf("on").forGetter(Looks::on),
                Codec.unboundedMap(PART, Codec.INT).fieldOf("gifts").forGetter(Looks::gifts), Codec.INT.fieldOf("lean").forGetter(Looks::lean), Codec.INT.fieldOf("temperament").forGetter(Looks::temperament),
                Codec.INT.fieldOf("face").forGetter(Looks::face), Codec.INT.fieldOf("notches").forGetter(Looks::notches), Direction.CODEC.optionalFieldOf("faces", Direction.NORTH).forGetter(Looks::faces), Codec.STRING.optionalFieldOf("stone", "").forGetter(Looks::stone), Spot.CODEC.optionalFieldOf("camp").forGetter(Looks::camp)).apply(i, Looks::new));
    }

    static final Codec<Life> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.CODEC.fieldOf("id").forGetter(l -> l.id), UUIDUtil.CODEC.fieldOf("owner").forGetter(l -> l.owner), Where.CODEC.fieldOf("where").forGetter(l -> l.where),
            Spot.CODEC.optionalFieldOf("home").forGetter(l -> Optional.ofNullable(l.home)), Spot.CODEC.optionalFieldOf("visit").forGetter(l -> Optional.ofNullable(l.visit)), Spot.CODEC.optionalFieldOf("was").forGetter(l -> Optional.ofNullable(l.was)),
            Looks.CODEC.fieldOf("looks").forGetter(l -> new Looks(l.freed, List.copyOf(l.on.values()), l.gifts, l.lean, l.temperament.ordinal(), l.face, l.notches, l.faces, l.stone, Optional.ofNullable(l.camp))),
            Codec.INT.optionalFieldOf("asleep", 0).forGetter(l -> l.asleep), Codec.BOOL.optionalFieldOf("slate", false).forGetter(l -> l.slate), Codec.STRING.listOf().fieldOf("tricks").forGetter(l -> List.copyOf(l.tricks)), Codec.STRING.listOf().fieldOf("done").forGetter(l -> List.copyOf(l.done)),
            ComponentSerialization.CODEC.optionalFieldOf("name").forGetter(l -> Optional.ofNullable(l.name)), Raising.CODEC.optionalFieldOf("raised").forGetter(l -> Optional.of(l.raised))).apply(i, (id, owner, where, home, visit, was, looks, asleep, slate, tricks, done, name, raised) -> {
                Life l = new Life(id, owner, raised.orElseGet(Raising::new));
                l.where = where;
                l.home = home.orElse(null);
                l.visit = visit.orElse(null);
                l.was = was.orElse(null);
                l.asleep = asleep;
                l.slate = slate;
                l.freed = looks.freed;
                for (Part p : looks.on) l.on.put(p.place, p);
                l.gifts.putAll(looks.gifts);
                l.lean = looks.lean;
                l.temperament = Temperament.values()[Mth.clamp(looks.temperament, 0, Temperament.values().length - 1)];
                l.face = looks.face;
                l.notches = looks.notches;
                l.faces = looks.faces.getAxis().isHorizontal() ? looks.faces : Direction.NORTH;
                l.stone = looks.stone;
                l.camp = looks.camp.orElse(null);
                l.tricks.addAll(tricks);
                l.done.addAll(done);
                l.name = name.orElse(null);
                return l;
            }));

    /** How many different things she's done by the time she has a face, and hair. */
    static final int SMILES = 3, HAIR = 12;

    public final UUID id, owner;
    Where where = Where.HOME;
    /** Where her plinth stands, or she sits if she's still in her block. Null while that's being carried along with her. */
    @Nullable Spot home;
    /** Where she's been set down, if it's away from home. */
    @Nullable Spot visit;
    /** Where her plinth was picked up from, while it's being carried. */
    @Nullable Spot was;
    /** Where she was found, till she has a home. */
    @Nullable Spot camp;
    /** 2 while there's only a block to be seen, 1 while she's asleep in it, and 0 ever after. */
    int asleep;
    /** The slate's leaning on her block. */
    boolean slate;
    boolean freed;
    /** The way her plinth faces. */
    Direction faces = Direction.NORTH;
    final Map<Part.Place, Part> on = new EnumMap<>(Part.Place.class);
    /** Every part she's been given, whether she has it on or not. */
    final Map<Part, Integer> gifts = new EnumMap<>(Part.class);
    int lean, face, notches;
    /** What she's cut from, for good: the end of the name of her skin, as binah, or nothing for field stone. */
    String stone = "";
    Temperament temperament = Temperament.KIND;
    final Set<String> tricks = new LinkedHashSet<>(), done = new LinkedHashSet<>();
    @Nullable Component name;
    final Raising raised;

    Life(UUID id, UUID owner) {
        this(id, owner, new Raising());
    }

    private Life(UUID id, UUID owner, Raising raised) {
        this.id = id;
        this.owner = owner;
        this.raised = raised;
    }

    /** What has come of how she's been raised. */
    public Raising raised() {
        return raised;
    }

    /** How many different things she's done. */
    public int things() {
        return done.size();
    }

    /** She's done enough of everything to be dressed. */
    boolean ready() {
        return freed && raised.stage.compareTo(Raising.Stage.DRESSED) < 0 && things() >= Raising.DRESSES && raised.days > 0 && raised.learned;
    }

    /** And, once she is, to have a mark of her own. */
    boolean maySign() {
        return raised.stage == Raising.Stage.DRESSED && things() >= Raising.SIGNS && raised.taught.size() >= Raising.TEACHES && raised.days >= Raising.DAYS;
    }

    public Where where() {
        return where;
    }

    public boolean freed() {
        return freed;
    }

    public @Nullable Part worn(Part.Place place) {
        return on.get(place);
    }

    /** How often she's been given it. */
    public int gifts(Part part) {
        return Math.min(Part.MOST, gifts.getOrDefault(part, 0));
    }

    /** It grows with each gift till it's as large as it gets. */
    public int size(Part.Place place) {
        Part p = on.get(place);
        return p == null ? 0 : Mth.clamp(gifts(p), 1, Part.LARGEST);
    }

    /** What she can wear in a place, without the nothing she can wear as well. */
    public List<Part> kept(Part.Place place) {
        List<Part> all = new ArrayList<>();
        for (Part p : gifts.keySet()) if (p.place == place && gifts(p) > 0) all.add(p);
        return all;
    }

    public String stone() {
        return stone;
    }

    public int notches() {
        return notches;
    }

    public boolean knows(String trick) {
        return tricks.contains(trick);
    }

    public Set<String> tricks() {
        return Set.copyOf(tricks);
    }

    public Set<String> done() {
        return Set.copyOf(done);
    }

    /** She has done something, by any name, and her face comes in with how many. True if it's the first time. */
    boolean did(String what) {
        boolean first = done.add(what);
        face = Math.max(face, done.size() >= HAIR ? 2 : freed && done.size() >= SMILES ? 1 : 0);
        return first;
    }

    /** One more of a part: a notch, a step the way it leans her (or back toward the middle, if it leans neither way), and it's on her. She's no better with it after {@link Part#MOST}. */
    void given(Part part) {
        gifts.merge(part, 1, Integer::sum);
        on.put(part.place, part);
        lean = leans(lean, part);
        notches++;
    }

    /** Something with no part to it, which only leans her and leaves a notch. */
    void offered(int leans) {
        lean = Mth.clamp(lean + leans, -3, 3);
        notches++;
    }

    static int leans(int from, Part part) {
        return Mth.clamp(from + (part.leans != 0 ? part.leans : -Integer.signum(from)), -3, 3);
    }
}
