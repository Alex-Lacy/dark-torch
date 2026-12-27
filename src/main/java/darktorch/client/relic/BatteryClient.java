package darktorch.client.relic;

import darktorch.DarkTorchMod;
import darktorch.relic.Battery;
import darktorch.relic.Relics;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Battery on the client: its shots draw only their tracers (Battery.Round), and its guns follow what the server says they're laid on. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class BatteryClient {
    private BatteryClient() {}

    /** Between the shoulders, where the drawing turns the guns from, as a share of the wearer's height. */
    private static final double SHOULDERS = 0.75;

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Relics.ROUND.get(), NoopRenderer::new);
    }

    /** Which way the guns point, how long since the last shot, and which gun fired it, for WornShapes. */
    static void state(Player p, AvatarRenderState state) {
        if (!Relics.isWorn(p, Relics.BATTERY.get())) return;
        Battery.Laid laid = Battery.laid(p);
        Entity target = laid.target() == 0 ? null : p.level().getEntity(laid.target());
        Vec3 at = null;
        if (target != null) {
            Vec3 from = p.getPosition(state.partialTick).add(0, p.getBbHeight() * SHOULDERS, 0);
            at = target.getPosition(state.partialTick).add(0, target.getBbHeight() / 2, 0).subtract(from);
        }
        float since = Math.min(1000, p.level().getGameTime() - laid.shot()) + state.partialTick;
        float dry = laid.dry() == 0 ? 0 : Math.min(1000, p.level().getGameTime() - laid.dry()) + state.partialTick;
        state.setRenderData(WornShapes.GUNS, new WornShapes.Guns(at, since, laid.gun(), dry));
    }
}
