package darktorch.garden.yard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** What each child has picked up by watching, and how good a rally she has been in. Saved with the world and kept by the child's own id. */
public final class Tricks extends SavedData {
    /** Rolling a hoop through a gate, and off a wall first. */
    public static final String HOOP = "hoop", BANK = "bank";
    /** How often she has to see a thing done before she tries it. */
    static final int WATCHES = 3;

    /** How often she has seen each done, up to {@link #WATCHES}; once she knows it, one more. */
    private record Child(Map<String, Integer> seen, int best) {
        static final Codec<Child> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("seen").forGetter(Child::seen),
                Codec.INT.optionalFieldOf("best", 0).forGetter(Child::best)).apply(i, Child::new));
        static final Child NEW = new Child(Map.of(), 0);

        Child saw(String trick, int times) {
            Map<String, Integer> now = new HashMap<>(seen);
            now.put(trick, times);
            return new Child(now, best);
        }
    }

    private final Map<UUID, Child> children = new HashMap<>();
    private static final Codec<Tricks> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Child.CODEC).xmap(saved -> {
        Tricks t = new Tricks();
        t.children.putAll(saved);
        return t;
    }, t -> t.children);
    private static final SavedDataType<Tricks> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_yard_tricks"), Tricks::new, CODEC);

    public static Tricks of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    private Child child(UUID id) {
        return children.getOrDefault(id, Child.NEW);
    }

    public boolean knows(UUID child, String trick) {
        return child(child).seen.getOrDefault(trick, 0) > WATCHES;
    }

    public void learns(UUID child, String trick) {
        children.put(child, child(child).saw(trick, WATCHES + 1));
        setDirty();
    }

    /** She has seen it done. True if she has now seen enough of it to try it, and hasn't yet. */
    public boolean watches(UUID child, String trick) {
        if (knows(child, trick)) return false;
        int n = Math.min(WATCHES, child(child).seen.getOrDefault(trick, 0) + 1);
        children.put(child, child(child).saw(trick, n));
        setDirty();
        return n >= WATCHES;
    }

    /** Who she is for good, if she's anybody, since her body comes and goes. */
    static UUID id(YardChild child) {
        return child.life() == null ? child.getUUID() : child.life();
    }

    static boolean known(ServerLevel level, YardChild child, String trick) {
        return child.knows(trick) || of(level.getServer()).knows(id(child), trick);
    }

    /** On whoever's only passing through, a visitor from another school, and is never written down. */
    static final String PASSING = "garden_yard_passing";

    static boolean passing(YardChild child) {
        return child.entityTags().contains(PASSING);
    }

    static void learnt(ServerLevel level, YardChild child, String trick) {
        if (passing(child)) return;
        of(level.getServer()).learns(id(child), trick);
        child.learns(trick);
    }

    /** The longest rally she has kept going. */
    public int best(UUID child) {
        return child(child).best;
    }

    void rallied(UUID child, int rings) {
        Child c = child(child);
        if (rings <= c.best) return;
        children.put(child, new Child(c.seen, rings));
        setDirty();
    }
}
