package io.github.alexlacy.darktorch.mixin.growth;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.alexlacy.darktorch.endgame.SoilHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BambooStalkBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Bamboo rooted in Blasphemous Soil grows in any light (vanilla reads the light above the top). */
@Mixin(BambooStalkBlock.class)
abstract class BambooStalkBlockMixin {
    @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getRawBrightness(Lnet/minecraft/core/BlockPos;I)I"))
    private int darktorch$growLight(ServerLevel level, BlockPos above, int darken, Operation<Integer> original) {
        return SoilHarvest.columnOnSoil(level, above.below()) ? 15 : original.call(level, above, darken);
    }
}
