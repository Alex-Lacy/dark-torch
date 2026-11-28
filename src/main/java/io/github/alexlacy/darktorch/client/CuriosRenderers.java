package io.github.alexlacy.darktorch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.alexlacy.darktorch.endgame.Endgame;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Draws the halos and wings when they're worn in Curios slots (only loaded when Curios is installed). */
final class CuriosRenderers {
    private CuriosRenderers() {}

    static void register() {
        ICurioRenderer.register(Endgame.HALO_OF_FLAME.get(), Gear::new);
        ICurioRenderer.register(Endgame.ABYSSAL_HALO.get(), Gear::new);
        ICurioRenderer.register(Endgame.DIVINE_WINGS.get(), Gear::new);
    }

    private static final class Gear implements ICurioRenderer {
        @Override
        public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(ItemStack stack, SlotContext slot, PoseStack pose,
                SubmitNodeCollector collector, int light, S state, RenderLayerParent<S, M> parent, EntityRendererProvider.Context context, float yRot, float xRot) {
            if (!(state instanceof HumanoidRenderState s) || !(parent.getModel() instanceof HumanoidModel<?> model)) return;
            if (stack.is(Endgame.DIVINE_WINGS.get())) AngelGearLayer.wings(pose, collector, model, s);
            else AngelGearLayer.halo(pose, collector, model, s, stack.is(Endgame.ABYSSAL_HALO.get()));
        }
    }
}
