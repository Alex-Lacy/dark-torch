package darktorch.garden.makeshift.life.client;

import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.life.SitMessage;
import darktorch.garden.makeshift.life.Sitting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

/** An empty hand kept on a makeshift. The first touch is a pat, and for as long as it is kept there after that it is no more pats; after a second the server is told. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class Holding {
    private Holding() {}

    /** Ticks that whoever is held can slip out from under the hand, as it wobbles. */
    private static final int SLIPS = 4;

    private static @Nullable Makeshift on;
    private static int held, off;

    private static @Nullable Makeshift under(Minecraft mc) {
        return mc.hitResult instanceof EntityHitResult e && e.getEntity() instanceof Makeshift m && !m.headOut() && !m.isRemoved() ? m : null;
    }

    private static boolean holds(Minecraft mc) {
        return mc.player != null && mc.gui.screen() == null && mc.options.keyUse.isDown() && !mc.player.isShiftKeyDown() && !mc.player.isSpectator() && mc.player.getMainHandItem().isEmpty();
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        Makeshift now = holds(mc) ? under(mc) : null;
        if (now == null && on != null && holds(mc) && !on.isRemoved() && !on.headOut() && ++off <= SLIPS) now = on;
        else off = 0;
        if (now != on) held = 0;
        on = now;
        if (on == null || ++held != Sitting.HELD) return;
        if (mc.getConnection() != null && mc.getConnection().hasChannel(SitMessage.TYPE)) ClientPacketDistributor.sendToServer(new SitMessage(on.getId()));
    }

    /** The game uses a hand over and over for as long as the button is down. */
    @SubscribeEvent
    static void again(InputEvent.InteractionKeyMappingTriggered e) {
        Minecraft mc = Minecraft.getInstance();
        if (!e.isUseItem() || on == null || held == 0 || !holds(mc) || under(mc) != on) return;
        e.setSwingHand(false);
        e.setCanceled(true);
    }
}
