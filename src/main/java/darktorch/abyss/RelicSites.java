package darktorch.abyss;

import darktorch.DarkTorchMod;
import darktorch.relic.LittleArk;
import darktorch.relic.RelicRegister;
import darktorch.relic.Relics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jspecify.annotations.Nullable;

/** One-of-a-kind relics that lie in a place of their own, and are only there while there isn't one anywhere else. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public final class RelicSites {
    private RelicSites() {}

    /** Where the heap of ash is on Keter's first island, from the middle of it. */
    static final int HEAP_X = 6, HEAP_Z = -6;
    /** How near someone has to be for the heap to be looked at. */
    private static final double NEAR = 48;
    /** An ark that ran aground when its hill was made. It's the real one only if nobody has that. */
    static final String AGROUND = "darktorch.aground";

    /** On top of the heap on Keter's first island, in the world's own coordinates. */
    public static @Nullable BlockPos heap(ServerLevel abyss) {
        for (AbyssMap.Island i : AbyssLight.map(abyss).islands(AbyssMap.KETER, -30, -30, 30, 30, Slabs.MIN_Y, Slabs.MAX_Y))
            if (i.kind() == AbyssMap.Kind.ARRIVAL) return BlockPos.containing(Slabs.realX(AbyssMap.KETER, 0) + Math.floor(i.x()) + HEAP_X, Math.floor(i.y()) + 2, Slabs.realZ(AbyssMap.KETER, 0) + Math.floor(i.z()) + HEAP_Z);
        return null;
    }

    /** Puts the Divider back in its heap, if there's none in the world. True if it's just been put there. */
    public static boolean glove(ServerLevel abyss, BlockPos at) {
        if (!abyss.isLoaded(at) || !abyss.getBlockState(at).isAir() || !abyss.getBlockState(at.below()).isSolid()) return false;
        if (!RelicRegister.of(abyss).claim(Relics.DIVIDER.get())) return false;
        ItemFrame frame = new ItemFrame(abyss, at, Direction.UP);
        frame.setInvisible(true);
        frame.setItem(new ItemStack(Relics.DIVIDER.get()), false);
        frame.setRotation(1);
        abyss.addFreshEntity(frame);
        return true;
    }

    @SubscribeEvent
    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL || level.getGameTime() % 100 != 0 || level.players().isEmpty() || RelicRegister.of(level).isOut(Relics.DIVIDER.get())) return;
        BlockPos at = heap(level);
        if (at != null && level.players().stream().anyMatch(p -> p.distanceToSqr(at.getX(), at.getY(), at.getZ()) < NEAR * NEAR)) glove(level, at);
    }

    @SubscribeEvent
    static void aground(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof LittleArk ark) || !ark.removeTag(AGROUND)) return;
        if (!RelicRegister.of(level).claim(Relics.LITTLE_ARK.get())) event.setCanceled(true);
    }
}
