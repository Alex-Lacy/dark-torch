package darktorch.garden.fledge;

import darktorch.abyss.Abyss;
import darktorch.abyss.Paradise;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** A nest box or a perch in the hand. It can't be set down in the Abyss or in Paradise. */
final class LoftItem extends BlockItem {
    LoftItem(Block block, Properties properties) {
        super(block, properties);
    }

    static boolean refusedIn(ResourceKey<Level> dimension) {
        return dimension == Abyss.LEVEL || dimension == Paradise.LEVEL;
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        if (!refusedIn(context.getLevel().dimension())) return super.place(context);
        if (context.getPlayer() instanceof ServerPlayer p) p.sendOverlayMessage(Component.translatable("message.darktorch.garden_fledge.not_here"));
        return InteractionResult.FAIL;
    }
}
