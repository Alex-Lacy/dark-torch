package io.github.alexlacy.darktorch.mixin.growth;

import io.github.alexlacy.darktorch.endgame.SoilHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** While a tree grows: records each block it sets, and refuses any change to Blasphemous Soil. */
@Mixin(Level.class)
abstract class LevelMixin {
    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"), cancellable = true)
    private void darktorch$growth(BlockPos pos, BlockState state, int flags, int recursion, CallbackInfoReturnable<Boolean> cir) {
        if (SoilHarvest.recording() && !SoilHarvest.allowSet((Level) (Object) this, pos, state)) cir.setReturnValue(false);
    }
}
