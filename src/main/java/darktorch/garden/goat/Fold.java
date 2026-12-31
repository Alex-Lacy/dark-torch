package darktorch.garden.goat;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

/** Every goat there is, saved with the world. Which of them can be seen just now is {@link Views}, and isn't saved. */
public final class Fold extends SavedData {
    private final Map<UUID, GoatRecord> goats = new LinkedHashMap<>();
    final Views views = new Views(this);

    static final Codec<Fold> CODEC = GoatRecord.CODEC.listOf().fieldOf("goats").codec().xmap(saved -> {
        Fold f = new Fold();
        for (GoatRecord g : saved) f.goats.put(g.id, g);
        return f;
    }, f -> List.copyOf(f.goats.values()));

    static final SavedDataType<Fold> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_goat_fold"), Fold::new, CODEC);

    public static Fold of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public Collection<GoatRecord> goats() {
        return List.copyOf(goats.values());
    }

    public List<GoatRecord> of(UUID owner) {
        return goats.values().stream().filter(g -> g.owner.equals(owner)).toList();
    }

    public @Nullable GoatRecord get(UUID id) {
        return goats.get(id);
    }

    public void add(GoatRecord g) {
        goats.put(g.id, g);
        setDirty();
    }

    /** Only for tests: a goat is never lost in play. */
    void forget(UUID id) {
        goats.remove(id);
        setDirty();
    }

    /** It goes to live on a floor of the Abyss. */
    public void send(GoatRecord g, int floor) {
        g.floor = floor;
        views.gone(g.id);
        setDirty();
    }

    /** It comes home, wherever it was. */
    public void call(GoatRecord g) {
        g.floor = GoatRecord.HOME;
        views.gone(g.id);
        setDirty();
    }
}
