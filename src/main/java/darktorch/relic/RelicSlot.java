package darktorch.relic;

import darktorch.DarkTorchMod;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** A place on the body a relic can be worn. What fits is decided by the item tag darktorch:relic_slot/(name). */
public enum RelicSlot {
    HEAD, FACE, EYE, NECKLACE, BACK, BELT, FEET, BRACELET, HANDS, RING, CHARM;

    /** The panel's fourteen places: the left column from head to foot, then the right. A place's index is where it's saved. */
    public static final List<RelicSlot> PLACES = List.of(HEAD, FACE, EYE, NECKLACE, BACK, BELT, FEET, BRACELET, BRACELET, HANDS, RING, RING, CHARM, CHARM);

    public final TagKey<Item> tag = TagKey.create(Registries.ITEM, DarkTorchMod.id("relic_slot/" + id()));

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public MutableComponent title() {
        return Component.translatable("relic.darktorch.slot." + id());
    }

    public boolean takes(ItemStack stack) {
        return stack.is(tag);
    }
}
