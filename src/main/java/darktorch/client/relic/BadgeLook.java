package darktorch.client.relic;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.relic.PilgrimsBadge;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import org.jspecify.annotations.Nullable;

/** The Pilgrim's Badge shows how far its lantern has come alight. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class BadgeLook {
    private BadgeLook() {}

    public record Lit() implements RangeSelectItemModelProperty {
        static final MapCodec<Lit> CODEC = MapCodec.unit(new Lit());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            return PilgrimsBadge.lit(stack);
        }

        @Override
        public MapCodec<Lit> type() {
            return CODEC;
        }
    }

    @SubscribeEvent
    public static void readings(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(DarkTorchMod.id("badge_lit"), Lit.CODEC);
    }
}
