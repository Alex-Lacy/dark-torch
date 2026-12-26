package darktorch.client.fight;

import darktorch.DarkTorchMod;
import darktorch.fight.Lame;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/** How somebody lame looks (HumanoidModelMixin does it). */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class OneLeg {
    private OneLeg() {}

    public static final ContextKey<Boolean> GONE = new ContextKey<>(DarkTorchMod.id("one_leg"));

    @SubscribeEvent
    public static void states(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends net.minecraft.world.entity.Avatar & net.minecraft.client.entity.ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
                state.setRenderData(GONE, avatar instanceof Player p && Lame.is(p));
            }
        });
    }

    /** Up and down on the one that's left, a hop for every step the other would have taken. */
    public static void hops(HumanoidModel<?> model, HumanoidRenderState state) {
        if (state.isPassenger || state.isFallFlying || state.swimAmount > 0) return;
        float goes = Math.min(1, state.walkAnimationSpeed);
        model.root().y -= Math.abs(Mth.sin(state.walkAnimationPos * 0.6662f)) * goes * 4;
        model.rightLeg.xRot *= 0.6f;
    }
}
