package darktorch.abyss;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Broken from the tree in the King's grove. While it's in your other hand you're the one he's fighting, and it doesn't last any longer than that. */
public class PluckedBranch extends Item {
    public PluckedBranch(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        // Won with, it's gold, and it stays until he has gone.
        if (owner instanceof Player p && (Grove.challenger(p) && (slot == EquipmentSlot.OFFHAND || !Grove.BRANCH_IN_HAND) || stack.has(DataComponents.CUSTOM_MODEL_DATA) && level.getGameTime() % 200 != 0)) return;
        stack.setCount(0);
        Grove.leaves(level, owner.position().add(0, 1, 0), 10, 0.4);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (entity.level() instanceof ServerLevel level) {
            Grove.leaves(level, entity.position(), 10, 0.3);
            entity.discard();
        }
        return true;
    }
}
