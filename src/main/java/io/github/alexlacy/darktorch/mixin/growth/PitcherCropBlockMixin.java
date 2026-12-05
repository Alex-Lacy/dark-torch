package io.github.alexlacy.darktorch.mixin.growth;

import io.github.alexlacy.darktorch.endgame.SoilHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Pitcher crops on Blasphemous Soil grow in any light, and (having no grow event of their own) are
 * looked at for harvest after each random tick.
 */
@Mixin(PitcherCropBlock.class)
abstract class PitcherCropBlockMixin {
    @Inject(method = "sufficientLight", at = @At("HEAD"), cancellable = true)
    private static void darktorch$light(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (SoilHarvest.onSoil(level, pos) || SoilHarvest.onSoil(level, pos.below())) cir.setReturnValue(true);
    }

    @Inject(method = "randomTick", at = @At("TAIL"))
    private void darktorch$harvest(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        SoilHarvest.afterGrowth(level, pos, state);
    }
}
