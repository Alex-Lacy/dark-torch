package darktorch.abyss;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Where the Deep has a face. Between any four trunks there's a place farthest from all of them, and at one in four of those places the Deep
 * isn't only the Deep.
 */
public final class Faces {
    private Faces() {}

    /** In the coordinates the floors share. */
    public record Face(int x, int z, long hash) {}

    private static final double SHARE = 0.25, LEAST = 300;
    private static final int LOOKS = 384, STEP = 32;
    /** It needs this much of the Deep to itself, and as much open air to be dived out of. */
    private static final int ROOM = 52, AIR = 45;

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    /** Whether somebody has opened its eyes for good. The Deep knows them from then on. */
    private static final Supplier<AttachmentType<Boolean>> KNOWN = ATTACHMENTS.register("known_of_the_deep", () -> AttachmentType.builder(() -> false)
            .serialize(Codec.BOOL.fieldOf("known"), b -> b).copyOnDeath().sync(ByteBufCodecs.BOOL.cast()).build());

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }

    public static boolean known(Player p) {
        return p.getExistingData(KNOWN.get()).orElse(false);
    }

    public static void know(Player p) {
        p.setData(KNOWN.get(), true);
    }

    /** Those already looked for on one map. */
    private static final class Found {
        final Map<Long, Optional<Face>> all = new HashMap<>();
    }

    private static final Map<AbyssMap, Found> FOUND = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private static Optional<Face> look(AbyssMap map, long rx, long rz) {
        long h = AbyssMap.mix(map.seed(), rx, 0x46616365L, rz);
        if (AbyssMap.unit(h, 0) >= SHARE) return Optional.empty();
        List<double[]> all = new ArrayList<>();
        for (int dx = -LOOKS; dx <= LOOKS; dx += STEP) for (int dz = -LOOKS; dz <= LOOKS; dz += STEP) {
            double x = rx * AbyssMap.TREE_CELL + dx, z = rz * AbyssMap.TREE_CELL + dz;
            AbyssMap.Trunk t = map.trunk(AbyssMap.DAAT, Daat.DEEP_Y + 2, x, z, AbyssMap.TREE_CELL * 2);
            double far = t == null ? AbyssMap.TREE_CELL * 2 : AbyssMap.hypot(t.x() - x, t.z() - z) - t.r();
            if (far >= LEAST) all.add(new double[] {far, x, z});
        }
        all.sort((a, b) -> Double.compare(b[0], a[0]));
        for (double[] a : all) if (clear(map, a[1], a[2])) return Optional.of(new Face((int) a[1], (int) a[2], h));
        return Optional.empty();
    }

    /** Whether nothing hangs low over a place. */
    static boolean clear(AbyssMap map, double x, double z) {
        for (AbyssMap.Island i : map.islands(AbyssMap.DAAT, x - ROOM, z - ROOM, x + ROOM, z + ROOM, Daat.DEEP_Y - 10, Daat.DEEP_Y + AIR))
            if (i.y() - i.thick() < Daat.DEEP_Y + AIR && AbyssMap.hypot(i.x() - x, i.z() - z) < i.r() + ROOM) return false;
        return true;
    }

    /** Every one so near a place, in the shared coordinates. */
    public static List<Face> near(AbyssMap map, double x, double z, double within) {
        Map<Long, Optional<Face>> known = FOUND.computeIfAbsent(map, m -> new Found()).all;
        List<Face> out = new ArrayList<>();
        int cell = AbyssMap.TREE_CELL;
        for (long rx = (long) Math.floor((x - within - LOOKS) / cell); rx <= (long) Math.ceil((x + within + LOOKS) / cell); rx++)
            for (long rz = (long) Math.floor((z - within - LOOKS) / cell); rz <= (long) Math.ceil((z + within + LOOKS) / cell); rz++) {
                long fx = rx, fz = rz;
                Optional<Face> f;
                synchronized (known) {
                    f = known.computeIfAbsent(rx << 32 ^ (rz & 0xffffffffL), k -> look(map, fx, fz));
                }
                if (f.isPresent() && Math.hypot(f.get().x - x, f.get().z - z) <= within) out.add(f.get());
            }
        return out;
    }
}
