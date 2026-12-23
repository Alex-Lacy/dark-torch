package darktorch.client;

import darktorch.DarkTorchMod;
import darktorch.ModEntities;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.sheep.SheepFurModel;
import net.minecraft.client.model.animal.sheep.SheepModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.SheepWoolLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Vanilla's sheep and creeper renderers, with the textures swapped for the dark or abyssal ones. The sheep wear
 * their own wool (dark wool's violet, abyssal wool's starry void) instead of vanilla's wool dyed black, and every
 * one of them has eyes (the creepers a whole face) that glow at full brightness, so they can be found in the dark.
 */
final class DarkMobRenderers {
    private DarkMobRenderers() {}

    /** minecraft:textures/entity/x/y.png becomes darktorch:textures/entity/{kind}/x/y.png (baby textures follow along). */
    static Identifier swap(Identifier vanilla, String kind) {
        return DarkTorchMod.id(vanilla.getPath().replace("textures/entity/", "textures/entity/" + kind + "/"));
    }

    /** x/y.png becomes x/y_eyes.png: the emissive layer that goes with one of our skins. */
    static Identifier eyes(Identifier skin) {
        return DarkTorchMod.id(skin.getPath().replace(".png", "_eyes.png"));
    }

    /** The texels of one texture drawn again over the model at full brightness, whatever the light. */
    static final class Glow<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
        private final Function<S, Identifier> texture;

        Glow(RenderLayerParent<S, M> parent, Function<S, Identifier> texture) {
            super(parent);
            this.texture = texture;
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
            if (state.isInvisible) return;
            collector.order(1).submitModel(getParentModel(), state, pose,
                    RenderTypes.entityTranslucentEmissive(texture.apply(state)), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }

    /** Vanilla's wool layer with our own wool texture, undyed. */
    static final class Wool extends RenderLayer<SheepRenderState, SheepModel> {
        private final EntityModel<SheepRenderState> adult;
        private final EntityModel<SheepRenderState> baby;
        private final Identifier adultWool;
        private final Identifier babyWool;

        Wool(RenderLayerParent<SheepRenderState, SheepModel> parent, EntityModelSet models, String kind) {
            super(parent);
            adult = new SheepFurModel(models.bakeLayer(ModelLayers.SHEEP_WOOL));
            baby = new SheepFurModel(models.bakeLayer(ModelLayers.SHEEP_BABY_WOOL));
            adultWool = DarkTorchMod.id("textures/entity/" + kind + "/sheep/sheep_wool.png");
            babyWool = DarkTorchMod.id("textures/entity/" + kind + "/sheep/sheep_wool_baby.png");
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, SheepRenderState state, float yRot, float xRot) {
            if (state.isSheared || state.isInvisible) return;
            coloredCutoutModelCopyLayerRender(state.isBaby ? baby : adult, state.isBaby ? babyWool : adultWool,
                    pose, collector, light, state, 0xFFFFFFFF, state.isBaby ? 1 : 0);
        }
    }

    static final class Sheep extends SheepRenderer {
        private final String kind;

        Sheep(EntityRendererProvider.Context context, String kind) {
            super(context);
            this.kind = kind;
            layers.removeIf(layer -> layer instanceof SheepWoolLayer);
            addLayer(new Wool(this, context.getModelSet(), kind));
            addLayer(new Glow<>(this, state -> eyes(getTextureLocation(state))));
        }

        @Override
        public Identifier getTextureLocation(SheepRenderState state) {
            return swap(super.getTextureLocation(state), kind);
        }
    }

    static final class Creeper extends CreeperRenderer {
        private final String kind;

        Creeper(EntityRendererProvider.Context context, String kind) {
            super(context);
            this.kind = kind;
            addLayer(new Glow<>(this, state -> eyes(getTextureLocation(state))));
        }

        @Override
        public Identifier getTextureLocation(CreeperRenderState state) {
            return swap(super.getTextureLocation(state), kind);
        }
    }

    static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(darktorch.endgame.Endgame.ABADDON.get(), AbaddonRenderer::new);
        event.registerEntityRenderer(darktorch.endgame.Endgame.WATCHING_EYE.get(), WatchingEyeRenderer::new);
        event.registerEntityRenderer(ModEntities.GRAVE_WARDEN.get(), GraveWardenRenderer::new);
        event.registerEntityRenderer(ModEntities.WARDEN_SCYTHE.get(), GraveWardenRenderer.Thrown::new);
        event.registerEntityRenderer(ModEntities.GRAVE_SKELETON.get(), GraveWardenRenderer.Skeleton::new);
        event.registerEntityRenderer(ModEntities.DARK_SHEEP.get(), c -> new Sheep(c, "dark"));
        event.registerEntityRenderer(ModEntities.ABYSSAL_SHEEP.get(), c -> new Sheep(c, "abyssal"));
        event.registerEntityRenderer(ModEntities.DARK_CREEPER.get(), c -> new Creeper(c, "dark"));
        event.registerEntityRenderer(ModEntities.ABYSSAL_CREEPER.get(), c -> new Creeper(c, "abyssal"));
    }
}
