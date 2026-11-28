package io.github.alexlacy.darktorch.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.QuadInstance;
import io.github.alexlacy.darktorch.client.Abyss;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Paints block faces inside an abyssal core black as chunks are meshed (see {@link Abyss}). */
@Mixin(ModelBlockRenderer.class)
abstract class ModelBlockRendererMixin {
    @WrapOperation(method = "putQuadWithTint", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/BlockQuadOutput;put(FFFLnet/minecraft/client/resources/model/geometry/BakedQuad;Lcom/mojang/blaze3d/vertex/QuadInstance;)V"))
    private void darktorch$abyss(BlockQuadOutput output, float x, float y, float z, BakedQuad quad, QuadInstance instance, Operation<Void> original,
                                 @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) BlockPos pos) {
        Abyss.shade(instance, state, pos);
        original.call(output, x, y, z, quad, instance);
    }
}
