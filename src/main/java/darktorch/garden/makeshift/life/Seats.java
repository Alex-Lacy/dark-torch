package darktorch.garden.makeshift.life;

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
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Just where each makeshift that has been told to sit sits, and which way it faces, kept with the world. That it sits at all is in its record. */
final class Seats extends SavedData {
    /** Where it sits, and which way, in degrees. */
    record Seat(Vec3 at, float yaw) {
        static final Codec<Seat> CODEC = RecordCodecBuilder.create(i -> i.group(Vec3.CODEC.fieldOf("at").forGetter(Seat::at), Codec.FLOAT.fieldOf("yaw").forGetter(Seat::yaw)).apply(i, Seat::new));
    }

    static final Codec<Seats> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Seat.CODEC).xmap(Seats::new, s -> Map.copyOf(s.all));
    private static final SavedDataType<Seats> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_makeshift_seats"), Seats::new, CODEC);

    private final Map<UUID, Seat> all = new HashMap<>();

    Seats() {}

    private Seats(Map<UUID, Seat> all) {
        this.all.putAll(all);
    }

    static Seats of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    @Nullable Seat get(UUID record) {
        return all.get(record);
    }

    /** Null if it has none any more. */
    void put(UUID record, @Nullable Seat seat) {
        if (seat == null ? all.remove(record) != null : !seat.equals(all.put(record, seat))) setDirty();
    }
}
