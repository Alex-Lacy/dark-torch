package darktorch.mixin.client.iris;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shader packs take the Abyss for the Overworld, with a sun and clouds; told it's the Nether, they give it neither. Not for BSL. */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.Iris", remap = false)
abstract class IrisDimensionMixin {
    @Inject(method = "getCurrentDimension", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private static void darktorch$abyss(CallbackInfoReturnable<Object> out) {
        Object was = out.getReturnValue(), now = darktorch.client.abyss.ShaderPacks.dimension(was);
        if (now != was) out.setReturnValue(now);
    }
}
