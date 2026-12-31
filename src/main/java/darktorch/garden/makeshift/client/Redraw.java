package darktorch.garden.makeshift.client;

import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Makeshift;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Has the ground where a makeshift has just appeared drawn once more. The blocks it is made of are taken out of the world in two messages, the one
 * that was clicked first, and so the game draws that part of the world twice, very close together. Now and then it keeps the older drawing, and
 * blocks that are gone stay in sight. This is while it is still as big as they were, and hides them.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class Redraw {
    private Redraw() {}

    /** Ticks after it appears: long enough for both drawings to be done, and before it shrinks. */
    private static final int AFTER = 8;
    /** How many blocks tall it was. */
    private static final int TALL = 3;

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.isPaused()) return;
        for (var each : level.entitiesForRendering()) if (each instanceof Makeshift m && m.tickCount == AFTER) {
            for (int i = 0; i < TALL; i++) {
                BlockPos at = m.blockPosition().above(i);
                BlockState b = level.getBlockState(at);
                level.sendBlockUpdated(at, b, b, 0);
            }
        }
    }
}
