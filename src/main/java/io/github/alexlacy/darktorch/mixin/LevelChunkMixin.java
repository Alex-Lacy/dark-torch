package io.github.alexlacy.darktorch.mixin;

import io.github.alexlacy.darktorch.darkness.DarknessField;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tells the darkness field about block changes, on both sides (the client hears of them from the server here too). */
@Mixin(LevelChunk.class)
abstract class LevelChunkMixin {
    @Shadow @Final Level level;
    @Unique private DarknessField darktorch$field;

    @Inject(method = "setBlockState", at = @At("RETURN"))
    private void darktorch$changed(BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<BlockState> cir) {
        BlockState old = cir.getReturnValue();
        if (old == null || old == state) return;
        if (darktorch$field == null) darktorch$field = DarknessField.of(level);
        darktorch$field.blockChanged(pos, old, state);
    }
}
