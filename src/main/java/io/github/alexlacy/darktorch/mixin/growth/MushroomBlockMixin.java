package io.github.alexlacy.darktorch.mixin.growth;

import io.github.alexlacy.darktorch.endgame.SoilHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A huge mushroom grown on Blasphemous Soil comes down like a tree. */
@Mixin(MushroomBlock.class)
abstract class MushroomBlockMixin {
    @Inject(method = "growMushroom", at = @At("HEAD"))
    private void darktorch$begin(ServerLevel level, BlockPos pos, BlockState state, RandomSource random, CallbackInfoReturnable<Boolean> cir) {
        SoilHarvest.beginGrowth(level, pos);
    }

    @Inject(method = "growMushroom", at = @At("RETURN"))
    private void darktorch$end(ServerLevel level, BlockPos pos, BlockState state, RandomSource random, CallbackInfoReturnable<Boolean> cir) {
        SoilHarvest.endGrowth(cir.getReturnValueZ());
    }
}
