package darktorch.garden.fledge.client;

import darktorch.DarkTorchMod;
import darktorch.garden.fledge.Fledge;
import darktorch.garden.fledge.FledgeNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Letting a riding flier go: use, crouching, with an empty hand, at nothing in reach. One press asks once, however long it's held. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class FledgeKeys {
    private FledgeKeys() {}

    /** The press that asked hasn't been let up yet. */
    private static boolean held;

    @SubscribeEvent
    static void pressed(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem()) return;
        Minecraft mc = Minecraft.getInstance();
        if (!held) {
            LocalPlayer p = mc.player;
            if (event.getHand() != InteractionHand.MAIN_HAND || p == null || p.isSpectator() || !p.isSecondaryUseActive() || !p.getMainHandItem().isEmpty()) return;
            if (mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.MISS || p.getData(Fledge.SLING).flier() == null) return;
            ClientPacketDistributor.sendToServer(FledgeNet.LetGo.NOW);
            held = true;
        }
        // Held down, the same press comes again every few ticks, and mustn't open a door the bird has just flown past.
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        if (!Minecraft.getInstance().options.keyUse.isDown()) held = false;
    }
}
