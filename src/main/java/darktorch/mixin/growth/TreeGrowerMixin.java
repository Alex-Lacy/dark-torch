package darktorch.mixin.growth;

import darktorch.endgame.SoilHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Records what every tree growth places (so soil saplings' trees can be harvested) and guards the soil. */
@Mixin(TreeGrower.class)
abstract class TreeGrowerMixin {
    @Inject(method = "growTree", at = @At("HEAD"))
    private void darktorch$begin(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState state, RandomSource random, CallbackInfoReturnable<Boolean> cir) {
        SoilHarvest.beginGrowth(level, pos);
    }

    @Inject(method = "growTree", at = @At("RETURN"))
    private void darktorch$end(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState state, RandomSource random, CallbackInfoReturnable<Boolean> cir) {
        SoilHarvest.endGrowth(cir.getReturnValueZ());
    }
}
