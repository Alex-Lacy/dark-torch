package darktorch.client.relic;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.relic.RelicShow;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import org.jspecify.annotations.Nullable;

/** The Hand of Glory's fingers burn in your hand for as long as its light is on you. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class HandOfGloryLook {
    private HandOfGloryLook() {}

    public record Lit() implements ConditionalItemModelProperty {
        static final MapCodec<Lit> CODEC = MapCodec.unit(new Lit());

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) {
            return owner != null && RelicShows.playing(owner, RelicShow.Kind.GLORY);
        }

        @Override
        public MapCodec<Lit> type() {
            return CODEC;
        }
    }

    @SubscribeEvent
    public static void readings(RegisterConditionalItemModelPropertyEvent event) {
        event.register(DarkTorchMod.id("hand_of_glory_lit"), Lit.CODEC);
    }
}
