package io.github.alexlacy.darktorch.mixin.growth;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.alexlacy.darktorch.endgame.SoilHarvest;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.HugeFungusFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A huge fungus may stand on Blasphemous Soil where it needs crimson or warped nylium. */
@Mixin(HugeFungusFeature.class)
abstract class HugeFungusFeatureMixin {
    @WrapOperation(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z", ordinal = 0))
    private boolean darktorch$soilIsNylium(BlockState below, Object required, Operation<Boolean> original) {
        return SoilHarvest.soilStandsIn(below, required) || original.call(below, required);
    }
}
