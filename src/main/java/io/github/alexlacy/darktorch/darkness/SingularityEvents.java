package io.github.alexlacy.darktorch.darkness;

import io.github.alexlacy.darktorch.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LightningBolt;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * Lightning that strikes (or lands beside) a Darkness Singularity corrupts it: anything within 2 blocks across,
 * 6 below or 2 above the bolt, so a lightning rod a few blocks over a singularity draws the strike down to it.
 */
public final class SingularityEvents {
    private SingularityEvents() {}

    public static void register(IEventBus gameBus) {
        gameBus.addListener(SingularityEvents::onJoin);
        gameBus.addListener(SingularityEvents::burn);
    }

    /** How far a micro sun's heat reaches: anything this close catches fire, and flammable blocks start to burn. */
    static final double SUN_HEAT = 2.5;

    /** Twice a second, anything near a micro sun catches fire, and now and then a flammable block beside it does too. */
    static void burn(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 10 != 0) return;
        DarknessField field = DarknessField.of(level);
        java.util.List<BlockPos> suns = new java.util.ArrayList<>();
        field.forEachSun(zn -> suns.add(new BlockPos(zn.x, zn.y, zn.z)));
        for (BlockPos p : suns) {
            if (!level.isLoaded(p)) continue;
            var centre = net.minecraft.world.phys.Vec3.atCenterOf(p);
            var box = new net.minecraft.world.phys.AABB(p).inflate(SUN_HEAT);
            for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, box, e -> !e.fireImmune())) {
                if (e.getBoundingBox().distanceToSqr(centre) > SUN_HEAT * SUN_HEAT) continue;
                e.setRemainingFireTicks(Math.max(e.getRemainingFireTicks(), 160));
            }
            // One random spot in reach each time: fire starts there if it is open air beside something that burns.
            if (level.getRandom().nextInt(3) == 0 && level.canSpreadFireAround(p)) {
                var r = level.getRandom();
                BlockPos at = p.offset(r.nextInt(5) - 2, r.nextInt(5) - 2, r.nextInt(5) - 2);
                if (level.isEmptyBlock(at) && io.github.alexlacy.darktorch.compat.Claims.mayAffect(level, p, at)) {
                    boolean fuel = false;
                    for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values())
                        fuel |= level.getBlockState(at.relative(d)).isFlammable(level, at.relative(d), d.getOpposite());
                    var fire = net.minecraft.world.level.block.BaseFireBlock.getState(level, at);
                    if (fuel && fire.canSurvive(level, at)) level.setBlockAndUpdate(at, fire);
                }
            }
        }
    }

    static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof LightningBolt bolt) || !(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos hit = bolt.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(hit.offset(-2, -6, -2), hit.offset(2, 2, 2))) {
            if (level.getBlockState(p).is(ModBlocks.DARKNESS_SINGULARITY.get())) {
                BlockPos at = p.immutable();
                level.setBlock(at, ModBlocks.CORRUPTED_SINGULARITY.get().defaultBlockState(), 3);
                level.playSound(null, at, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.BLOCKS, 1.5f, 0.5f);
            }
        }
    }
}
