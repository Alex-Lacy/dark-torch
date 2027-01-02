package darktorch.mixin.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.CampfireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A campfire under a cauldron makes no smoke of its own: it came up through the pot, hid it, and read as the pot's steam. Put out, it still gives its puff. */
@Mixin(CampfireBlock.class)
abstract class CampfireBlockMixin {
    @Inject(method = "makeParticles", at = @At("HEAD"), cancellable = true)
    private static void darktorch$underAPot(Level level, BlockPos pos, boolean signal, boolean smoking, CallbackInfo ci) {
        if (!smoking && level.getBlockState(pos.above()).getBlock() instanceof AbstractCauldronBlock) ci.cancel();
    }
}
