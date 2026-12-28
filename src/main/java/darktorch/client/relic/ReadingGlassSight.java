package darktorch.client.relic;

import darktorch.DarkTorchMod;
import darktorch.relic.ReadingGlass;
import net.minecraft.util.TriState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;

/** Through the Reading-Glass, nothing beyond 24 blocks is named. (Its outlines go in EntityMixin.) */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ReadingGlassSight {
    private ReadingGlassSight() {}

    @SubscribeEvent
    public static void names(RenderNameTagEvent.CanRender event) {
        if (ReadingGlass.blurred(event.getEntity())) event.setCanRender(TriState.FALSE);
    }
}
