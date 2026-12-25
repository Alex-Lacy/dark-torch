package darktorch.relic;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/** Relics that double what is mined double only what an ore gives up: never the block itself (Silk Touch, a diamond block), never a container's contents. */
public final class NaturalDrops {
    private NaturalDrops() {}

    /** Adds one more of each drop an ore gives up. */
    public static void doubleUp(BlockDropsEvent event) {
        List<ItemStack> drops = new ArrayList<>();
        for (ItemEntity d : event.getDrops()) drops.add(d.getItem());
        List<ItemStack> more = extra(event.getState(), event.getBlockEntity() != null, drops);
        ItemEntity at = event.getDrops().isEmpty() ? null : event.getDrops().get(0);
        if (at == null) return;
        for (ItemStack m : more) event.getDrops().add(new ItemEntity(at.level(), at.getX(), at.getY(), at.getZ(), m));
    }

    /** What doubling adds: nothing unless the block is an ore with no contents; never the block's own item. */
    public static List<ItemStack> extra(BlockState state, boolean hasContents, List<ItemStack> drops) {
        List<ItemStack> more = new ArrayList<>();
        if (!state.is(Tags.Blocks.ORES) || hasContents) return more;
        var own = state.getBlock().asItem();
        for (ItemStack d : drops) if (!d.is(own)) more.add(d.copy());
        return more;
    }
}
