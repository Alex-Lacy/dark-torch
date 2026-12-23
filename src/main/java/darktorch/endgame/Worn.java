package darktorch.endgame;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;

/**
 * Where the angel gear can be worn: its own armor slot, or a relic slot (a Curios slot with Curios installed), the
 * halos in "head" and the Divine Wings in "back", which leaves the real helmet and chestplate free.
 */
public final class Worn {
    private Worn() {}

    private static final boolean CURIOS = ModList.get().isLoaded("curios");

    public static boolean has(LivingEntity entity, Item item, EquipmentSlot slot) {
        return entity.getItemBySlot(slot).is(item) || inCurios(entity, item);
    }

    /** True if the item sits in one of the entity's Curios slots or, without Curios, one of the mod's own relic slots. */
    public static boolean inCurios(LivingEntity entity, Item item) {
        return CURIOS ? darktorch.compat.CuriosCompat.wears(entity, item) : darktorch.relic.Relics.isWorn(entity, item);
    }

    /**
     * One halo and one pair of wings at a time: if a Curios or relic slot already holds one, the copy in the armor
     * slot comes off into the inventory (or drops at your feet when it's full).
     */
    public static void oneOfEach(net.minecraft.world.entity.player.Player player) {
        boolean curioHalo = inCurios(player, Endgame.HALO_OF_FLAME.get()) || inCurios(player, Endgame.ABYSSAL_HALO.get());
        var head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (curioHalo && (head.is(Endgame.HALO_OF_FLAME.get()) || head.is(Endgame.ABYSSAL_HALO.get()))) takeOff(player, EquipmentSlot.HEAD);
        if (inCurios(player, Endgame.DIVINE_WINGS.get()) && player.getItemBySlot(EquipmentSlot.CHEST).is(Endgame.DIVINE_WINGS.get()))
            takeOff(player, EquipmentSlot.CHEST);
    }

    private static void takeOff(net.minecraft.world.entity.player.Player player, EquipmentSlot slot) {
        var stack = player.getItemBySlot(slot).copy();
        player.setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
        if (!player.getInventory().add(stack))
            player.level().addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), stack));
    }

    public static boolean curiosLoaded() {
        return CURIOS;
    }
}
