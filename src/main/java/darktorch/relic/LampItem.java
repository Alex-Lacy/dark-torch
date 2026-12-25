package darktorch.relic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * The Lamp (abyss-relics.md 27.3): Atziluth, unique, carried. Rub it (use it) and keep still for 3 seconds to go into
 * its room; it's left where you stood. Sneak and use it on a block to set it down, and anyone can use it there to go in.
 * Held while others are inside, rubbing it turns them all out at your feet. The room itself is LampRoom.
 */
public final class LampItem extends RelicItem {
    public LampItem(Properties properties) {
        super(properties, Grade.ATZILUTH, true);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        if (LampRoom.isInside(p)) return InteractionResult.FAIL;
        if (!LampRoom.inside(p.level().getServer()).isEmpty()) {
            LampRoom.turnOut(p);
            return InteractionResult.SUCCESS_SERVER;
        }
        LampRoom.begin(p, null);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Sneaking, it's set down on the block used. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isSecondaryUseActive()) return InteractionResult.PASS;
        Level level = context.getLevel();
        boolean replace = level.getBlockState(context.getClickedPos()).canBeReplaced();
        if (!replace && context.getClickedFace() != Direction.UP) return InteractionResult.PASS;
        BlockPos at = replace ? context.getClickedPos() : context.getClickedPos().above();
        if (!level.getBlockState(at).canBeReplaced() || !level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP) || LampRoom.isInside(player))
            return InteractionResult.FAIL;
        if (!(level instanceof ServerLevel sl)) return InteractionResult.SUCCESS;
        if (!sl.mayInteract(player, at)) return InteractionResult.FAIL;
        sl.setBlock(at, Relics.LAMP_BLOCK.get().defaultBlockState().setValue(LampBlock.LIT, !LampRoom.inside(sl.getServer()).isEmpty()), Block.UPDATE_ALL);
        context.getItemInHand().shrink(1);
        LampRoom.seen(sl, at);
        sl.playSound(null, at, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 1f, 0.9f);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (level.getGameTime() % 10 != 0) return;
        LampRoom.seen(level, entity.blockPosition());
        boolean lit = !LampRoom.inside(level.getServer()).isEmpty();
        if (stack.getOrDefault(Relics.LIT.get(), false) != lit) stack.set(Relics.LIT.get(), lit);
    }

    /** Not into a shulker box or a bundle: it has to be somewhere its guests can come out. */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (entity.tickCount % 10 == 0 && entity.level() instanceof ServerLevel level) LampRoom.seen(level, entity.blockPosition());
        return super.onEntityItemUpdate(stack, entity);
    }
}
