package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Records;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

/** A stamp with nothing on its face. Held, it glints while you look at something with a want in it, and used there it is carved. */
public final class BlankStamp extends Item {
    BlankStamp(Properties p) {
        super(p);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, @Nullable EquipmentSlot slot) {
        boolean held = slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND, glints = held && holder instanceof Player p
                && p.pick(p.blockInteractionRange(), 1, false) instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK && Stamps.in(level.getBlockState(hit.getBlockPos())) != null;
        if (glints == stack.has(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)) return;
        if (glints) stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        else stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
    }

    /** It only starts to glint: the hand stays up. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack from, ItemStack to, boolean slotChanged) {
        return slotChanged || !from.is(to.getItem());
    }

    /** Before the block hears of it, so that a note block isn't played or tuned. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext c) {
        BlockPos at = c.getClickedPos();
        Mark mark = Stamps.in(c.getLevel().getBlockState(at));
        Player p = c.getPlayer();
        if (mark == null || p == null) return InteractionResult.PASS;
        if (!(c.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        ItemStack carved = new ItemStack(Stamps.CARVED.get(mark).get());
        stack.shrink(1);
        if (stack.isEmpty()) p.setItemInHand(c.getHand(), carved);
        else p.getInventory().placeItemBackInInventory(carved, net.minecraft.util.Prediction.SERVER_ONLY);
        Records.Finds finds = Records.finds(level, p.getUUID());
        finds.stamps |= 1 << mark.ordinal();
        finds.changed();
        level.playSound(null, at, SoundEvents.AXE_STRIP.value(), SoundSource.PLAYERS, 0.8f, 1.4f);
        return InteractionResult.SUCCESS_SERVER;
    }
}
