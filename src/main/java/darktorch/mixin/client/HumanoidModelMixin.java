package darktorch.mixin.client;

import darktorch.client.fight.OneLeg;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whoever has a carp's tail has no legs. A player who has lost a leg stands and hops on the other, and so does whatever they wear on it: armour has a model of its own. */
@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
    @Shadow @Final public ModelPart leftLeg;
    @Shadow @Final public ModelPart rightLeg;
    @Unique private boolean darktorch$hid, darktorch$tailed;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void darktorch$oneLeg(HumanoidRenderState state, CallbackInfo ci) {
        darktorch.client.relic.ArchangelLook.pose((HumanoidModel<?>) (Object) this, state);
        darktorch.client.relic.AraphelLook.pose((HumanoidModel<?>) (Object) this, state);
        boolean gone = Boolean.TRUE.equals(state.getRenderData(OneLeg.GONE));
        if (gone) {
            leftLeg.visible = false;
            OneLeg.hops((HumanoidModel<?>) (Object) this, state);
        } else if (darktorch$hid) leftLeg.visible = true;
        darktorch$hid = gone;
        boolean tail = state.getRenderData(darktorch.client.relic.CarpsTailLook.TAIL) != null;
        if (tail) leftLeg.visible = rightLeg.visible = false;
        else if (darktorch$tailed) {
            leftLeg.visible = !gone;
            rightLeg.visible = true;
        }
        darktorch$tailed = tail;
    }
}
