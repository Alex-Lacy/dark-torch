package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.Netzach;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** What wine does: everything goes soft, comes back, and won't quite stay upright. Nothing else about the drinker changes. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class Drunk {
    private Drunk() {}

    private static final List<Identifier> SOFT = List.of(DarkTorchMod.id("drunk_1"), DarkTorchMod.id("drunk_2"), DarkTorchMod.id("drunk_3"));
    private static float much, before;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        LocalPlayer p = Minecraft.getInstance().player;
        before = much;
        if (p == null) {
            much = before = 0;
            return;
        }
        MobEffectInstance e = p.getEffect(Netzach.DRUNK);
        // One bottle is a little drunk; three or four are as drunk as it gets. It comes on and wears off slowly.
        float to = e == null ? 0 : Math.clamp(0.35f + e.getDuration() / 6000f, 0, 1);
        much += Math.clamp(to - much, -0.01f, 0.01f);
        // The game keeps this list for what it's looking through; ours goes on the end and comes off again.
        List<Identifier> on = p.getActivePostEffects();
        on.removeAll(SOFT);
        double soft = much * (0.55 + 0.45 * Math.sin(p.tickCount * 0.045)) * 3.4;
        if (soft >= 0.6) on.add(SOFT.get(Math.min(2, (int) (soft - 0.6))));
    }

    @SubscribeEvent
    public static void sway(ViewportEvent.ComputeCameraAngles event) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null || much == 0 && before == 0) return;
        double k = before + (much - before) * event.getPartialTick(), t = p.tickCount + event.getPartialTick();
        k *= Minecraft.getInstance().options.screenEffectScale().get();
        event.setRoll((float) (event.getRoll() + k * (7 * Math.sin(t * 0.041) + 3 * Math.sin(t * 0.073))));
        event.setYaw((float) (event.getYaw() + k * 2.4 * Math.sin(t * 0.057)));
        event.setPitch((float) (event.getPitch() + k * 1.8 * Math.sin(t * 0.083)));
    }
}
