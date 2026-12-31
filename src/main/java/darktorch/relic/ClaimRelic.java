package darktorch.relic;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

/** Loot function for a unique relic: a Star Chart comes in its place if that relic is already in the world. */
public record ClaimRelic() implements LootItemFunction {
    static final MapCodec<ClaimRelic> CODEC = MapCodec.unit(new ClaimRelic());

    @Override
    public MapCodec<ClaimRelic> codec() {
        return CODEC;
    }

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        RelicRegister register = RelicRegister.of(context.getLevel());
        return register.claim(stack.getItem()) ? register.mark(stack) : new ItemStack(Relics.STAR_CHART.get());
    }
}
