package darktorch.raziel;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** What Raziel keeps about each player, with the world: today's questions and pleas, and whether they have read and accepted the notice. */
final class Marks extends SavedData {
    record Mark(long day, int asked, int deep, int pleas, boolean accepted) {
        static final Mark NONE = new Mark(0, 0, 0, 0, false);
        static final Codec<Mark> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.LONG.fieldOf("day").forGetter(Mark::day), Codec.INT.fieldOf("asked").forGetter(Mark::asked),
                Codec.INT.fieldOf("deep").forGetter(Mark::deep), Codec.INT.optionalFieldOf("pleas", 0).forGetter(Mark::pleas),
                Codec.BOOL.fieldOf("accepted").forGetter(Mark::accepted)).apply(i, Mark::new));
    }

    private static final Codec<Marks> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Mark.CODEC).xmap(Marks::new, m -> m.players);
    static final SavedDataType<Marks> TYPE = new SavedDataType<>(DarkTorchMod.id("raziel_marks"), () -> new Marks(Map.of()), CODEC);

    private final Map<UUID, Mark> players;

    private Marks(Map<UUID, Mark> players) {
        this.players = new HashMap<>(players);
    }

    static Marks of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    /** Today's marks: yesterday's count for nothing. */
    Mark today(UUID player) {
        Mark m = players.getOrDefault(player, Mark.NONE);
        long day = LocalDate.now().toEpochDay();
        return m.day == day ? m : new Mark(day, 0, 0, 0, m.accepted);
    }

    void accept(UUID player) {
        Mark m = today(player);
        put(player, new Mark(m.day, m.asked, m.deep, m.pleas, true));
    }

    void count(UUID player, boolean deep) {
        Mark m = today(player);
        put(player, new Mark(m.day, m.asked + 1, m.deep + (deep ? 1 : 0), m.pleas, m.accepted));
    }

    void plead(UUID player) {
        Mark m = today(player);
        put(player, new Mark(m.day, m.asked, m.deep, m.pleas + 1, m.accepted));
    }

    private void put(UUID player, Mark m) {
        players.put(player, m);
        setDirty();
    }
}
