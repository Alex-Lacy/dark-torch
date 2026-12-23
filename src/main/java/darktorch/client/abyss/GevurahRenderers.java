package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.GevurahMobs;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.WitherSkeletonRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** How Gevurah's own creatures look: scorched, with a brand burned into the chest that still glows. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class GevurahRenderers {
    private GevurahRenderers() {}

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GevurahMobs.HUSK.get(), Husk::new);
        event.registerEntityRenderer(GevurahMobs.CREEPER.get(), Fused::new);
        event.registerEntityRenderer(GevurahMobs.ARCHER.get(), Archer::new);
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/gevurah/" + name + ".png");
    }

    private static final class Brand<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
        private final Identifier brand;

        Brand(RenderLayerParent<S, M> parent, String name) {
            super(parent);
            brand = skin(name + "_brand");
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
            if (!state.isInvisible && !state.isBaby) collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(brand), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }

    private static final class Husk extends ZombieRenderer {
        Husk(EntityRendererProvider.Context context) {
            super(context);
            addLayer(new Brand<>(this, "war_husk"));
        }

        @Override
        public Identifier getTextureLocation(ZombieRenderState state) {
            return skin(state.isBaby ? "war_husk_baby" : "war_husk");
        }
    }

    private static final class Fused extends CreeperRenderer {
        Fused(EntityRendererProvider.Context context) {
            super(context);
            addLayer(new Brand<>(this, "war_creeper"));
        }

        @Override
        public Identifier getTextureLocation(CreeperRenderState state) {
            return skin("war_creeper");
        }
    }

    private static final class Archer extends WitherSkeletonRenderer {
        Archer(EntityRendererProvider.Context context) {
            super(context);
            addLayer(new Brand<>(this, "wither_archer"));
        }

        @Override
        protected void scale(SkeletonRenderState state, PoseStack pose) {
            pose.scale(1.2f, 1.2f, 1.2f);
        }

        @Override
        public Identifier getTextureLocation(SkeletonRenderState state) {
            return skin("wither_archer");
        }
    }
}
