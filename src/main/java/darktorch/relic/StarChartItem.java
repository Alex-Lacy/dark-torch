package darktorch.relic;

import darktorch.abyss.Abyss;
import darktorch.abyss.Slabs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The Star Chart: blank until it's read on a floor of the Abyss, and from then on a map of what's worth finding round that place. */
public final class StarChartItem extends RelicItem {
    /** Set by the client: opens a drawn chart. */
    public static java.util.function.Consumer<BlockPos> open = p -> {};

    StarChartItem(Properties properties) {
        super(properties, Grade.ASSIAH, false);
    }

    @Override
    public Component getName(ItemStack stack) {
        Relics.Aim drawn = stack.get(Relics.AIM);
        if (drawn == null) return super.getName(stack);
        int slab = Slabs.slabAt(drawn.pos().getX(), drawn.pos().getZ());
        return Component.translatable("item.darktorch.star_chart.drawn", Component.translatable("relic.darktorch.floor." + (slab == 0 ? "keter" : slab == 1 ? "chokmah" : "binah"))).withColor(grade.colour);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Relics.Aim drawn = stack.get(Relics.AIM);
        if (drawn != null) {
            if (level.isClientSide()) open.accept(drawn.pos());
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        if (level.dimension() != Abyss.LEVEL || Slabs.slabAt(p.getBlockX(), p.getBlockZ()) < 0) {
            p.sendSystemMessage(Component.translatable("message.darktorch.relic.chart_blank"), true);
            return InteractionResult.FAIL;
        }
        ItemStack chart = stack.copyWithCount(1);
        chart.set(Relics.AIM, new Relics.Aim(level.dimension().identifier(), p.blockPosition(), Long.MAX_VALUE));
        level.playSound(null, p.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1, 1);
        stack.shrink(1);
        if (stack.isEmpty()) return InteractionResult.SUCCESS_SERVER.heldItemTransformedTo(chart);
        if (!p.getInventory().add(chart)) p.drop(chart, false, net.minecraft.util.Prediction.SERVER_ONLY);
        return InteractionResult.SUCCESS_SERVER;
    }
}
