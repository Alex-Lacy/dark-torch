package darktorch.mixin.growth;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import darktorch.endgame.SoilHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BambooSaplingBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A bamboo shoot planted in Blasphemous Soil sprouts in any light (vanilla wants light 9 above it). */
@Mixin(BambooSaplingBlock.class)
abstract class BambooSaplingBlockMixin {
    @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getRawBrightness(Lnet/minecraft/core/BlockPos;I)I"))
    private int darktorch$growLight(ServerLevel level, BlockPos above, int darken, Operation<Integer> original) {
        return SoilHarvest.onSoil(level, above.below()) ? 15 : original.call(level, above, darken);
    }
}
