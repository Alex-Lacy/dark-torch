package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.Malach;
import darktorch.abyss.mob.TiferetMobs;
import darktorch.client.MalachModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** How Tiferet's creatures look: stone the colour of the city, with gold in the seams that lights as they wake. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class TiferetRenderers {
    private TiferetRenderers() {}

    private static final ModelLayerLocation MALACH = new ModelLayerLocation(DarkTorchMod.id("malach"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MALACH, MalachModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TiferetMobs.MALACH.get(), Angel::new);
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/tiferet/" + name + ".png");
    }

    /** Everything about an angel's model is behind this one renderer, so that the finished one can drop in. */
    private static final class Angel extends MobRenderer<Malach, MalachModel.State, MalachModel> {
        private static final float SCALE = 1.42f;
        private static final Identifier STONE = skin("malach"), SEAMS = skin("malach_glow");

        Angel(EntityRendererProvider.Context context) {
            super(context, new MalachModel(context.bakeLayer(MALACH)), 0.7f);
            addLayer(new RenderLayer<MalachModel.State, MalachModel>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, MalachModel.State state, float yRot, float xRot) {
                    if (state.warm <= 0.01f) return;
                    float beat = state.warm * (0.85f + 0.15f * (float) Math.sin(state.ageInTicks * 0.08f));
                    collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(SEAMS), light, OverlayTexture.NO_OVERLAY, ARGB.white(beat), null, state.outlineColor);
                }
            });
        }

        @Override
        public MalachModel.State createRenderState() {
            return new MalachModel.State();
        }

        @Override
        public void extractRenderState(Malach e, MalachModel.State state, float partial) {
            super.extractRenderState(e, state, partial);
            state.arms = e.arms();
            state.does = e.state();
            state.wear = e.wear();
            state.living = e.living();
            state.warm = e.warmBefore + (e.warm - e.warmBefore) * partial;
            state.blow = e.blow() > 0 ? e.blow() + partial : 0;
            // Where it stands never changes, so it's always carved the same way.
            state.stance = (int) Math.floorMod(Math.floorDiv(e.getUUID().getLeastSignificantBits(), 7L), 4L);
        }

        @Override
        protected void scale(MalachModel.State state, PoseStack pose) {
            pose.scale(SCALE, SCALE, SCALE);
        }

        @Override
        public Identifier getTextureLocation(MalachModel.State state) {
            return STONE;
        }
    }
}
