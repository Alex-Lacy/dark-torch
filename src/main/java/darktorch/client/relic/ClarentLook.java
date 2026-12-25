package darktorch.client.relic;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.relic.ClarentItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import org.jspecify.annotations.Nullable;

/** Clarent looks as awake as it is: its item model picks among three blades by how many souls are in it. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ClarentLook {
    private ClarentLook() {}

    public record Souls() implements RangeSelectItemModelProperty {
        static final MapCodec<Souls> CODEC = MapCodec.unit(new Souls());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            return ClarentItem.souls(stack);
        }

        @Override
        public MapCodec<Souls> type() {
            return CODEC;
        }
    }

    @SubscribeEvent
    public static void readings(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(DarkTorchMod.id("clarent_souls"), Souls.CODEC);
    }
}
