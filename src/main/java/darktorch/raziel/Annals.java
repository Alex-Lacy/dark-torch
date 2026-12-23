package darktorch.raziel;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * What Raziel has written down about each player, kept with the world: what they have done that Minecraft's statistics
 * miss, the seals they have met and broken, and the lies he has caught. And of each seal, who broke it first and with what
 * pleas. It belongs to the world and not to the Book, so it outlasts the Book changing hands.
 */
final class Annals extends SavedData {
    private static final long WEEK_MS = 7 * 24 * 3600_000L;
    private static final int CAUGHT = 3;
    private static final int KEPT_PLEAS = 20;

    /** {@code deeds}: counts by deed and thing, such as "fought darktorch:abaddon". {@code lies}: when each was told. */
    private record Person(Map<String, Integer> deeds, List<String> met, List<String> broken, List<Long> lies) {
        static final Codec<Person> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("deeds").forGetter(Person::deeds), Codec.STRING.listOf().fieldOf("met").forGetter(Person::met),
                Codec.STRING.listOf().fieldOf("broken").forGetter(Person::broken), Codec.LONG.listOf().fieldOf("lies").forGetter(Person::lies)).apply(i, Person::new));

        Person {
            deeds = new HashMap<>(deeds);
            met = new ArrayList<>(met);
            broken = new ArrayList<>(broken);
            lies = new ArrayList<>(lies);
        }
    }

    private record Story(String first, List<String> pleas) {
        static final Codec<Story> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("first").forGetter(Story::first), Codec.STRING.listOf().fieldOf("pleas").forGetter(Story::pleas)).apply(i, Story::new));

        Story {
            pleas = new ArrayList<>(pleas);
        }
    }

    private static final Codec<Annals> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Person.CODEC).fieldOf("players").forGetter(a -> a.players),
            Codec.unboundedMap(Codec.STRING, Story.CODEC).fieldOf("seals").forGetter(a -> a.seals)).apply(i, Annals::new));
    static final SavedDataType<Annals> TYPE = new SavedDataType<>(DarkTorchMod.id("raziel_annals"), () -> new Annals(Map.of(), Map.of()), CODEC);

    private final Map<UUID, Person> players;
    private final Map<String, Story> seals;

    private Annals(Map<UUID, Person> players, Map<String, Story> seals) {
        this.players = new HashMap<>(players);
        this.seals = new HashMap<>(seals);
    }

    static Annals of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    private static final Person STRANGER = new Person(Map.of(), List.of(), List.of(), List.of());

    private Person read(UUID player) {
        return players.getOrDefault(player, STRANGER);
    }

    private Person write(UUID player) {
        setDirty();
        return players.computeIfAbsent(player, k -> new Person(Map.of(), List.of(), List.of(), List.of()));
    }

    int times(UUID player, String deed, String thing) {
        return read(player).deeds.getOrDefault(deed + " " + thing, 0);
    }

    void did(UUID player, String deed, String thing) {
        write(player).deeds.merge(deed + " " + thing, 1, Integer::sum);
    }

    /** Whether they have ever come up against this seal, so its name may be shown to them. */
    boolean met(UUID player, String seal) {
        return read(player).met.contains(seal);
    }

    void meet(UUID player, List<String> seals) {
        for (String s : seals) if (!met(player, s)) write(player).met.add(s);
    }

    boolean broke(UUID player, String seal) {
        return read(player).broken.contains(seal);
    }

    /** They have pleaded this seal open. */
    void breaks(UUID player, String name, String seal) {
        meet(player, List.of(seal));
        if (!broke(player, seal)) write(player).broken.add(seal);
        seals.putIfAbsent(seal, new Story(name, List.of()));
    }

    /** Remembers what a plea rested on, so that it wins only once. */
    void hear(String seal, String gist) {
        List<String> pleas = seals.get(seal).pleas;
        pleas.add(gist);
        if (pleas.size() > KEPT_PLEAS) pleas.removeFirst();
        setDirty();
    }

    List<String> heard(String seal) {
        Story s = seals.get(seal);
        return s == null ? List.of() : List.copyOf(s.pleas);
    }

    /** The first in this world to break it, or empty. */
    String first(String seal) {
        Story s = seals.get(seal);
        return s == null ? "" : s.first;
    }

    void lied(UUID player, long now) {
        List<Long> lies = write(player).lies;
        lies.add(now);
        // Only the last few can ever matter again.
        while (lies.size() > CAUGHT) lies.removeFirst();
    }

    /** For a week after a third lie within a week, he asks more of them. */
    boolean distrusts(UUID player, long now) {
        List<Long> lies = read(player).lies;
        return lies.size() >= CAUGHT && lies.getLast() - lies.getFirst() <= WEEK_MS && now - lies.getLast() <= WEEK_MS;
    }
}
