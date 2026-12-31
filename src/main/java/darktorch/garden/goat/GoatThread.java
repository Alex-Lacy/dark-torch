package darktorch.garden.goat;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.FenceBlock;
import org.jspecify.annotations.Nullable;

/** Red thread. Tied to a fence it makes the fold post. One goat's own, off its knot, is only good while that knot is undone, and is gone otherwise. */
public final class GoatThread extends Item {
    public GoatThread(Properties properties) {
        super(properties);
    }

    static @Nullable UUID of(ItemStack stack) {
        return stack.get(Scapegoats.OF.get());
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        if (of(c.getItemInHand()) != null || c.getPlayer() == null || !(c.getLevel().getBlockState(c.getClickedPos()).getBlock() instanceof FenceBlock f) || f instanceof GoatPost) return InteractionResult.PASS;
        if (!(c.getPlayer() instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        return Fold.of(p.level().getServer()).views.knots.ties(p, c.getClickedPos(), c.getItemInHand()) ? InteractionResult.SUCCESS_SERVER : InteractionResult.FAIL;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return false;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, holder, slot);
        if (of(stack) instanceof UUID id && !Fold.of(level.getServer()).views.knots.isLooseFor(id, holder)) stack.setCount(0);
    }

    /** Dropped, it's gone, and the knot is tied again. */
    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (of(stack) != null && !entity.level().isClientSide()) {
            entity.discard();
            return true;
        }
        return super.onEntityItemUpdate(stack, entity);
    }
}
