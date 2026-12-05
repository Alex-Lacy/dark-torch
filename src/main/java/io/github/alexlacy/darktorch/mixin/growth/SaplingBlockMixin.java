package io.github.alexlacy.darktorch.mixin.growth;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.alexlacy.darktorch.endgame.SoilHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.SaplingBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Saplings on Blasphemous Soil grow in any light (vanilla reads the light above the sapling). */
@Mixin(SaplingBlock.class)
abstract class SaplingBlockMixin {
    @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getMaxLocalRawBrightness(Lnet/minecraft/core/BlockPos;)I"))
    private int darktorch$growLight(ServerLevel level, BlockPos above, Operation<Integer> original) {
        return SoilHarvest.onSoil(level, above.below()) ? 15 : original.call(level, above);
    }
}
