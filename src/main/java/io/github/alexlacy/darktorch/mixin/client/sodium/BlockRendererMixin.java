package io.github.alexlacy.darktorch.mixin.client.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.alexlacy.darktorch.client.Abyss;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The abyssal blackout in Sodium's chunk builder (which Iris shaders run on): each block's faces are
 * darkened as their vertex colours are written. One renderer per build thread, so the per-block
 * state lives on the instance. Only applies when Sodium is installed.
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer")
abstract class BlockRendererMixin {
    @Unique private float darktorch$keep = 1f;

    @Inject(method = "renderModel", at = @At("HEAD"))
    private void darktorch$block(BlockStateModel model, BlockState state, BlockPos pos, BlockPos origin, CallbackInfo ci) {
        darktorch$keep = Abyss.keep(state, pos);
    }

    @WrapOperation(method = "bufferQuad", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/api/util/ColorARGB;toABGR(I)I"))
    private int darktorch$colour(int argb, Operation<Integer> original) {
        return original.call(Abyss.scale(argb, darktorch$keep));
    }
}
