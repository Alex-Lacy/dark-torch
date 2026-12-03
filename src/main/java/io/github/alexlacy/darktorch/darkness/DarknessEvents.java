package io.github.alexlacy.darktorch.darkness;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.function.Consumer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Keeps each level's {@link DarknessField} in step with its chunks. Block changes come in through LevelChunkMixin. */
public final class DarknessEvents {
    private DarknessEvents() {}

    /** Set by the client: re-meshes sections whose darkness changed, so the shadow shows at once. */
    public static volatile Consumer<LongOpenHashSet> clientRedraw = s -> {};

    public static void register(IEventBus gameBus) {
        gameBus.addListener(DarknessEvents::onChunkLoad);
        gameBus.addListener(DarknessEvents::onChunkUnload);
        gameBus.addListener(DarknessEvents::onLevelUnload);
        gameBus.addListener(DarknessEvents::onLevelTick);
    }

    static void onChunkLoad(ChunkEvent.Load event) {
        if (event.getLevel() instanceof Level level && event.getChunk() instanceof LevelChunk chunk) {
            DarknessField.of(level).chunkLoaded(chunk);
        }
    }

    static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof Level level) {
            DarknessField.of(level).chunkUnloaded(event.getChunk().getPos().x(), event.getChunk().getPos().z());
        }
    }

    static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level) DarknessField.forget(level);
    }

    static void onLevelTick(LevelTickEvent.Post event) {
        Level level = event.getLevel();
        if (level instanceof net.minecraft.server.level.ServerLevel server) MovingDarkness.serverTick(server, DarknessField.of(level));
        LongOpenHashSet changed = DarknessField.of(level).tick();
        if (level.isClientSide() && !changed.isEmpty()) clientRedraw.accept(changed);
    }
}
