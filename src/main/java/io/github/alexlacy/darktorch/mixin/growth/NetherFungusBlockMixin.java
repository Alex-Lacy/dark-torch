package io.github.alexlacy.darktorch.mixin.growth;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.alexlacy.darktorch.endgame.SoilHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.NetherFungusBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Crimson and warped fungi take bone meal on Blasphemous Soil as on their own nylium, and the huge fungus that
 * grows is recorded like a tree, so it can be harvested.
 */
@Mixin(NetherFungusBlock.class)
abstract class NetherFungusBlockMixin {
    @WrapOperation(method = "isValidBonemealTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private boolean darktorch$soilIsNylium(BlockState below, Object required, Operation<Boolean> original) {
        return SoilHarvest.soilStandsIn(below, required) || original.call(below, required);
    }

    @Inject(method = "performBonemeal", at = @At("HEAD"))
    private void darktorch$begin(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source, CallbackInfo ci) {
        SoilHarvest.beginGrowth(level, pos);
    }

    @Inject(method = "performBonemeal", at = @At("RETURN"))
    private void darktorch$end(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source, CallbackInfo ci) {
        SoilHarvest.endGrowth(!level.getBlockState(pos).is(state.getBlock()));
    }
}
