package darktorch.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import darktorch.client.abyss.Unknowing;
import net.minecraft.client.gui.components.SubtitleOverlay;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Your own heart is in no direction, so its caption has no arrow to follow. */
@Mixin(SubtitleOverlay.class)
abstract class SubtitleOverlayMixin {
    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;subtract(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 darktorch$within(Vec3 sound, Vec3 listener, Operation<Vec3> original, @Local Component text) {
        return Unknowing.ownHeart(text) ? Vec3.ZERO : original.call(sound, listener);
    }
}
