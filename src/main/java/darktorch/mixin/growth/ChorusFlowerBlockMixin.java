package darktorch.mixin.growth;

import darktorch.endgame.SoilHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A chorus flower dying is the last step of a chorus plant's growth: look at the plant for harvest once the tick is over. */
@Mixin(ChorusFlowerBlock.class)
abstract class ChorusFlowerBlockMixin {
    @Inject(method = "placeDeadFlower", at = @At("TAIL"))
    private void darktorch$died(Level level, BlockPos pos, CallbackInfo ci) {
        if (level instanceof ServerLevel server) SoilHarvest.later(server, pos, server.getBlockState(pos));
    }
}
