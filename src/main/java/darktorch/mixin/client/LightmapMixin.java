package darktorch.mixin.client;

import darktorch.client.abyss.AbyssSight;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** In the Abyss, how bright an unlit block looks depends on what you wear and not on your settings. */
@Mixin(LightmapRenderStateExtractor.class)
abstract class LightmapMixin {
    @Inject(method = "extract", at = @At("TAIL"))
    private void darktorch$abyss(LightmapRenderState state, float partialTicks, CallbackInfo ci) {
        if (state.needsUpdate) AbyssSight.lightmap(state);
    }
}
