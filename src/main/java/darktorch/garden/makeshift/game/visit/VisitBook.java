package darktorch.garden.makeshift.game.visit;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** What each player has done with those who came to visit, kept with the world. */
public final class VisitBook extends SavedData {
    /** Points at Heads won off visitors and lost to them, and the longest rally with one. */
    public record Tally(int won, int lost, int longest) {
        static final Tally NONE = new Tally(0, 0, 0);
        private static final Codec<Tally> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.optionalFieldOf("won", 0).forGetter(Tally::won), Codec.INT.optionalFieldOf("lost", 0).forGetter(Tally::lost),
                Codec.INT.optionalFieldOf("longest", 0).forGetter(Tally::longest)).apply(i, Tally::new));
    }

    static final Codec<VisitBook> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Tally.CODEC).fieldOf("players").codec().xmap(VisitBook::new, b -> b.players);
    private static final SavedDataType<VisitBook> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_makeshift_visits"), VisitBook::new, CODEC);

    private final Map<UUID, Tally> players;

    private VisitBook() {
        this(Map.of());
    }

    private VisitBook(Map<UUID, Tally> players) {
        this.players = new HashMap<>(players);
    }

    static VisitBook of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    Tally tally(UUID player) {
        return players.getOrDefault(player, Tally.NONE);
    }

    void played(UUID player, boolean won, int rally) {
        Tally t = tally(player);
        players.put(player, new Tally(t.won + (won ? 1 : 0), t.lost + (won ? 0 : 1), Math.max(t.longest, rally)));
        setDirty();
    }
}
