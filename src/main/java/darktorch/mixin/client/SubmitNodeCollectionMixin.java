package darktorch.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.client.relic.Dividing;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Every model of a mob the Divider is taking apart, its own and those it wears, is drawn cut. */
@Mixin(SubmitNodeCollection.class)
abstract class SubmitNodeCollectionMixin {
    @ModifyVariable(method = "submitModel", at = @At("HEAD"), argsOnly = true)
    private UvMapping darktorch$cut(UvMapping mapping, Model<?> model, Object state, PoseStack pose, RenderType type, int light, int overlay, int tint, UvMapping same, int outline) {
        return Dividing.cut(mapping, !type.hasBlending());
    }
}
