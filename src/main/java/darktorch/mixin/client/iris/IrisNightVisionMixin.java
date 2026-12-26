package darktorch.mixin.client.iris;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Iris shader packs see only the night vision effect, so in the Abyss that is the mod's own dark sight. Only applies with Iris. */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.uniforms.CommonUniforms", remap = false)
abstract class IrisNightVisionMixin {
    @Inject(method = "getNightVision", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private static void darktorch$sight(CallbackInfoReturnable<Float> out) {
        float sight = darktorch.client.abyss.ShaderPacks.nightVision();
        if (sight >= 0) out.setReturnValue(sight);
    }
}
