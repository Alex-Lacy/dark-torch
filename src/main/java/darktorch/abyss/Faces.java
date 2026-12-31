package darktorch.abyss;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Where there's room for the Deep to have a face, and whom it knows.
 */
public final class Faces {
    private Faces() {}

    /** It needs this much of the Deep to itself, all round, and so much more past a trunk's bark, for the roots. */
    private static final int ROOM = 49, ROOTS = 17;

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

    /** Whether there's room for it at a place in the shared coordinates, with nothing hanging lower over it than that. */
    public static boolean clear(AbyssMap map, double x, double z, double high) {
        AbyssMap.Trunk t = map.trunk(AbyssMap.DAAT, Daat.DEEP_Y + 2, x, z, 400);
        if (t != null && AbyssMap.hypot(t.x() - x, t.z() - z) - t.r() < ROOM + ROOTS) return false;
        for (AbyssMap.Island i : map.islands(AbyssMap.DAAT, x - ROOM, z - ROOM, x + ROOM, z + ROOM, Daat.DEEP_Y - 10, Daat.DEEP_Y + high))
            if (i.y() - i.thick() < Daat.DEEP_Y + high && AbyssMap.hypot(i.x() - x, i.z() - z) < i.r() + ROOM) return false;
        return true;
    }
}
