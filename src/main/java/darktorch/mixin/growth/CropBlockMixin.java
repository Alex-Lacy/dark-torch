package darktorch.mixin.growth;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import darktorch.endgame.SoilHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CropBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Crops on Blasphemous Soil grow and survive in any light (growth needs 9, survival 8 in vanilla). */
@Mixin(CropBlock.class)
abstract class CropBlockMixin {
    /** A crop that ripened without a grow event (bees do that) is harvested at its next random tick. */
    @Inject(method = "randomTick", at = @At("HEAD"))
    private void darktorch$ripe(net.minecraft.world.level.block.state.BlockState state, ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random, CallbackInfo ci) {
        if (((CropBlock) (Object) this).isMaxAge(state) && SoilHarvest.onSoil(level, pos)) SoilHarvest.later(level, pos, state);
    }

    @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getRawBrightness(Lnet/minecraft/core/BlockPos;I)I"))
    private int darktorch$growLight(ServerLevel level, BlockPos pos, int darken, Operation<Integer> original) {
        return SoilHarvest.onSoil(level, pos) ? 15 : original.call(level, pos, darken);
    }

    @WrapOperation(method = "hasSufficientLight", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelReader;getRawBrightness(Lnet/minecraft/core/BlockPos;I)I"))
    private static int darktorch$surviveLight(LevelReader level, BlockPos pos, int darken, Operation<Integer> original) {
        return SoilHarvest.onSoil(level, pos) ? 15 : original.call(level, pos, darken);
    }
}
