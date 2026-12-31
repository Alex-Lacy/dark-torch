package darktorch.garden.fledge;

import darktorch.abyss.Abyss;
import darktorch.abyss.Paradise;
import darktorch.court.trial.Trial;
import darktorch.relic.LampRoom;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** A nest box or a perch in the hand. It can't be set down in the Abyss, its court's ring, Paradise or the Lamp's room. */
final class LoftItem extends BlockItem {
    LoftItem(Block block, Properties properties) {
        super(block, properties);
    }

    static boolean refusedIn(ResourceKey<Level> dimension) {
        return dimension == Abyss.LEVEL || dimension == Paradise.LEVEL || dimension == Trial.ARENA || dimension == LampRoom.LEVEL;
    }

    /** The same, with those places that the game tests have standing in the overworld. */
    static boolean refusedAt(Level level, BlockPos at) {
        return refusedIn(level.dimension()) || Paradise.here(level) || LampRoom.standIn == level
                && Math.min(at.getX(), at.getZ()) >= LampRoom.LOW && Math.max(at.getX(), at.getZ()) <= LampRoom.HIGH && at.getY() > LampRoom.FLOOR && at.getY() < LampRoom.CEILING;
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        if (!refusedAt(context.getLevel(), context.getClickedPos())) return super.place(context);
        if (context.getPlayer() instanceof ServerPlayer p) p.sendOverlayMessage(Component.translatable("message.darktorch.garden_fledge.not_here"));
        return InteractionResult.FAIL;
    }
}
