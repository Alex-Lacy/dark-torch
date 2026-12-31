package darktorch.garden.goat;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Who has already left a bead on whose goat, so that everybody leaves one. The beads themselves are on the goat's own record ({@link GoatRecord#beads}). */
final class Beads extends SavedData {
    private final Map<UUID, Set<UUID>> from = new HashMap<>();

    private static final Codec<Beads> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, UUIDUtil.STRING_CODEC.listOf()).xmap(saved -> {
        Beads b = new Beads();
        saved.forEach((goat, who) -> b.from.put(goat, new HashSet<>(who)));
        return b;
    }, b -> {
        Map<UUID, List<UUID>> out = new HashMap<>();
        b.from.forEach((goat, who) -> out.put(goat, List.copyOf(who)));
        return out;
    });
    private static final SavedDataType<Beads> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_goat_beads"), Beads::new, CODEC);

    static Beads of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    boolean gave(UUID goat, UUID who) {
        return from.getOrDefault(goat, Set.of()).contains(who);
    }

    /** One in the middle colour of their own blanket, once for each goat. False if they have already, or it's their own. */
    static boolean gives(ServerPlayer p, Kid kid) {
        MinecraftServer server = p.level().getServer();
        GoatRecord g = kid.goat();
        Beads all = of(server);
        if (g.owner.equals(p.getUUID()) || !all.from.computeIfAbsent(g.id, k -> new HashSet<>()).add(p.getUUID())) return false;
        all.setDirty();
        g.beads.add(colour(p));
        Fold.of(server).setDirty();
        kid.refresh();
        return true;
    }

    /** As their own goats have it, or would. */
    static int colour(ServerPlayer p) {
        List<Integer> c = Kept.of(p).colours();
        return c.size() == 3 ? c.get(1) : Fold.blank(p).blanket[1];
    }
}
