package darktorch.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

/** Curios calls, kept in their own class so it only loads when Curios is installed. */
public final class CuriosCompat {
    private CuriosCompat() {}

    /** Hooks up what only matters with Curios installed. */
    public static void register(net.neoforged.bus.api.IEventBus gameBus) {
        gameBus.addListener(CuriosCompat::dropRules);
    }

    /** The Scrip stays on its wearer when they die, as it does in the mod's own places. */
    static void dropRules(top.theillusivec4.curios.api.event.DropRulesEvent event) {
        event.addOverride(s -> s.is(darktorch.relic.Relics.SCRIP.get()), top.theillusivec4.curios.api.common.DropRule.ALWAYS_KEEP);
    }

    public static boolean wears(LivingEntity entity, Item item) {
        var inventory = CuriosApi.getCuriosInventoryOrNull(entity);
        return inventory != null && inventory.isEquipped(item);
    }

    /** Everything in the entity's Curios slots. */
    public static java.util.List<ItemStack> worn(LivingEntity entity) {
        var inventory = CuriosApi.getCuriosInventoryOrNull(entity);
        if (inventory == null) return java.util.List.of();
        return inventory.findCurios(s -> !s.isEmpty()).stream().map(r -> r.stack()).toList();
    }

    /** Puts one thing on in the first empty Curios slot that takes it, or in place of the first that will come off. Returns what came off, or null if it can't go on. */
    public static ItemStack putOn(LivingEntity entity, ItemStack stack) {
        var inventory = CuriosApi.getCuriosInventoryOrNull(entity);
        if (inventory == null) return null;
        SlotContext full = null;
        for (var slots : inventory.getCurios().entrySet())
            for (int i = 0; i < slots.getValue().getSlots(); i++) {
                var slot = new SlotContext(slots.getKey(), entity, i, false, true);
                if (!fits(slot, stack)) continue;
                ItemStack on = slots.getValue().getStacks().getStackInSlot(i);
                if (on.isEmpty()) {
                    inventory.setEquippedCurio(slot.identifier(), i, stack);
                    return ItemStack.EMPTY;
                }
                if (full == null && comesOff(slot, on)) full = slot;
            }
        if (full == null) return null;
        ItemStack was = inventory.getCurios().get(full.identifier()).getStacks().getStackInSlot(full.index()).copy();
        inventory.setEquippedCurio(full.identifier(), full.index(), stack);
        return was;
    }

    private static boolean fits(SlotContext slot, ItemStack stack) {
        var curio = CuriosApi.getCurioOrNull(stack);
        return CuriosApi.isStackValid(slot, stack) && (curio == null || curio.canEquip(slot));
    }

    private static boolean comesOff(SlotContext slot, ItemStack stack) {
        var curio = CuriosApi.getCurioOrNull(stack);
        return curio == null || curio.canUnequip(slot);
    }
}
