package darktorch.garden.makeshift.play.more;

import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Makeshift;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** What these bodies tell whoever draws them: which way a glass one's head rests, and how far a night one's head has risen. Neither is saved. */
public final class FamiliesOneSent {
    private FamiliesOneSent() {}

    private static final DeferredRegister<AttachmentType<?>> ALL = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    private static final Supplier<AttachmentType<Boolean>> RIGHT = ALL.register("garden_makeshift_head_right", () -> AttachmentType.builder(() -> false).sync(ByteBufCodecs.BOOL.cast()).build());
    private static final Supplier<AttachmentType<Integer>> RISEN = ALL.register("garden_makeshift_head_risen", () -> AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT.cast()).build());

    static void register(IEventBus modBus) {
        ALL.register(modBus);
    }

    /** Its head rests turned to its right. To begin with it is to its left. */
    public static boolean right(Makeshift m) {
        return m.getExistingData(RIGHT.get()).orElse(false);
    }

    static void right(Makeshift m, boolean on) {
        m.setData(RIGHT.get(), on);
    }

    /** Pixels, 0 to 3. */
    public static int risen(Makeshift m) {
        return m.getExistingData(RISEN.get()).orElse(0);
    }

    static void risen(Makeshift m, int by) {
        if (risen(m) != by) m.setData(RISEN.get(), by);
    }
}
