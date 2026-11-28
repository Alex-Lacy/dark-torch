package io.github.alexlacy.darktorch.darkness;

import io.github.alexlacy.darktorch.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LightningBolt;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** Lightning that strikes (or lands beside) a Darkness Singularity corrupts it. */
public final class SingularityEvents {
    private SingularityEvents() {}

    public static void register(IEventBus gameBus) {
        gameBus.addListener(SingularityEvents::onJoin);
        gameBus.addListener(SingularityEvents::burn);
    }

    /** Twice a second, anything touching a micro sun catches fire. */
    static void burn(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 10 != 0) return;
        DarknessField field = DarknessField.of(level);
        java.util.List<BlockPos> suns = new java.util.ArrayList<>();
        field.forEachSun(zn -> suns.add(new BlockPos(zn.x, zn.y, zn.z)));
        for (BlockPos p : suns) {
            if (!level.isLoaded(p)) continue;
            var box = new net.minecraft.world.phys.AABB(p).inflate(0.4);
            for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, box, e -> !e.fireImmune())) {
                e.setRemainingFireTicks(Math.max(e.getRemainingFireTicks(), 160));
            }
        }
    }

    static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof LightningBolt bolt) || !(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos hit = bolt.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(hit.offset(-2, -3, -2), hit.offset(2, 2, 2))) {
            if (level.getBlockState(p).is(ModBlocks.DARKNESS_SINGULARITY.get())) {
                BlockPos at = p.immutable();
                level.setBlock(at, ModBlocks.CORRUPTED_SINGULARITY.get().defaultBlockState(), 3);
                level.playSound(null, at, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.BLOCKS, 1.5f, 0.5f);
            }
        }
    }
}
