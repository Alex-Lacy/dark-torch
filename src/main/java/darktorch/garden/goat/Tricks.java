package darktorch.garden.goat;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

/** The trick that each goat ends its routes with, as its owner has chosen on the card (goat spec, R148). Which ones there are to choose from is {@link Fold#tricks}. */
final class Tricks extends SavedData {
    private final Map<UUID, Integer> chosen = new HashMap<>();

    private static final Codec<Tricks> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT).xmap(saved -> {
        Tricks t = new Tricks();
        t.chosen.putAll(saved);
        return t;
    }, t -> Map.copyOf(t.chosen));
    private static final SavedDataType<Tricks> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_goat_tricks"), Tricks::new, CODEC);
    /** More than enough to draw any one of nine. */
    private static final int DRAWS = 400;

    static Tricks of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    /** The one it ends with, or null if any will do. */
    @Nullable Flourish chosen(UUID goat) {
        return chosen.get(goat) instanceof Integer k && k >= 0 && k < Flourish.values().length ? Flourish.values()[k] : null;
    }

    /** Null for any. */
    void chooses(UUID goat, @Nullable Flourish f) {
        if (f == null) chosen.remove(goat);
        else chosen.put(goat, f.ordinal());
        setDirty();
    }

    /** Its next hop is the last of its route: the trick that was chosen, if it knows it, or else any it knows. */
    static void ends(Kid kid) {
        MinecraftServer server = ((ServerLevel) kid.level()).getServer();
        GoatRecord g = kid.goat();
        kid.flourishes();
        if (g == null || !(of(server).chosen(g.id) instanceof Flourish f) || !Fold.of(server).tricks(g).contains(f)) return;
        // It draws from all it knows until it has the one.
        for (int k = 0; k < DRAWS && kid.next() != f; k++) kid.flourishes();
    }

    /** Those there are to choose from, one bit to each. */
    static int bits(List<Flourish> known) {
        int bits = 0;
        for (Flourish f : known) bits |= 1 << f.ordinal();
        return bits;
    }
}
