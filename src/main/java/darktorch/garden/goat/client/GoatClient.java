package darktorch.garden.goat.client;

import darktorch.DarkTorchMod;
import darktorch.client.AshRamAnimations;
import darktorch.client.AshRamModel;
import darktorch.garden.goat.Kid;
import darktorch.garden.goat.Scapegoats;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** How the goats are drawn. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class GoatClient {
    private GoatClient() {}

    // TEMP stand-in until the kid model lands: the Ash Ram's body and skin, scaled down.
    private static final ModelLayerLocation KID = new ModelLayerLocation(DarkTorchMod.id("garden_goat_kid"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/gevurah/ash_ram.png");
    private static final float SCALE = 0.65f;

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(KID, AshRamModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Scapegoats.KID.get(), KidRenderer::new);
    }

    private static final class StandIn extends EntityModel<LivingEntityRenderState> {
        private final KeyframeAnimation rest;

        StandIn(ModelPart root) {
            super(root);
            rest = AshRamAnimations.IDLE.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            rest.apply((long) (state.ageInTicks * 50), 1);
        }
    }

    private static final class KidRenderer extends MobRenderer<Kid, LivingEntityRenderState, StandIn> {
        KidRenderer(EntityRendererProvider.Context context) {
            super(context, new StandIn(context.bakeLayer(KID)), 0.35f);
        }

        @Override
        protected void scale(LivingEntityRenderState state, PoseStack pose) {
            pose.scale(SCALE, SCALE, SCALE);
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return SKIN;
        }
    }
}
