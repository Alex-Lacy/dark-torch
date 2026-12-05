package io.github.alexlacy.darktorch.mixin.growth;

import io.github.alexlacy.darktorch.endgame.SoilHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A cactus on Blasphemous Soil that grows a block or a flower is looked at for harvest once the tick is over. */
@Mixin(CactusBlock.class)
abstract class CactusBlockMixin {
    @Inject(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z", shift = At.Shift.AFTER))
    private void darktorch$grew(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        SoilHarvest.later(level, pos, state);
    }
}
