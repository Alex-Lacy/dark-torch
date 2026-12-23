package darktorch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/** The halos and wings, for relic slots to draw. */
public final class WornGear {
    private WornGear() {}

    public static void halo(PoseStack pose, SubmitNodeCollector collector, HumanoidModel<?> model, HumanoidRenderState state, boolean abyssal) {
        AngelGearLayer.halo(pose, collector, model, state, abyssal);
    }

    public static void wings(PoseStack pose, SubmitNodeCollector collector, HumanoidModel<?> model, HumanoidRenderState state) {
        AngelGearLayer.wings(pose, collector, model, state);
    }
}
