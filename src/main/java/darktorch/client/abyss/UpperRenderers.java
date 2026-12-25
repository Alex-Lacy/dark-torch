package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.kin.UpperMobs;
import net.minecraft.client.model.animal.bee.AdultBeeModel;
import net.minecraft.client.model.animal.feline.AdultCatModel;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.BeeRenderer;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.state.BeeRenderState;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** How the reskinned creatures of the upper floors look (see UpperMobs). The frozen is with the rest of Chesed's storm mobs, and the reader with Chokmah's. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class UpperRenderers {
    private UpperRenderers() {}

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MalkuthRenderers.layer("blackwater_bogged"), KinParts::blackwaterBogged);
        event.registerLayerDefinition(MalkuthRenderers.layer("frozen"), KinParts::frozen);
        event.registerLayerDefinition(MalkuthRenderers.layer("reader"), KinParts::reader);
        event.registerLayerDefinition(MalkuthRenderers.layer("dew_bee"), KinParts::dewBee);
        event.registerLayerDefinition(MalkuthRenderers.layer("city_cat"), () -> KinParts.cityCat().apply(AdultCatModel.CAT_TRANSFORMER));
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(UpperMobs.BOGGED.get(), Bogged::new);
        event.registerEntityRenderer(UpperMobs.FROZEN.get(), ChesedRenderers::frozen);
        event.registerEntityRenderer(UpperMobs.BEE.get(), DewBee::new);
        event.registerEntityRenderer(UpperMobs.CAT.get(), CityCat::new);
    }

    private static final class Bogged extends SkeletonRenderer {
        Bogged(EntityRendererProvider.Context context) {
            super(context);
            MalkuthRenderers.dress(this, context, "blackwater_bogged", SkeletonModel::new, s -> false);
        }

        @Override
        public Identifier getTextureLocation(SkeletonRenderState state) {
            return MalkuthRenderers.skin("blackwater_bogged");
        }
    }

    private static final class DewBee extends BeeRenderer {
        DewBee(EntityRendererProvider.Context context) {
            super(context);
            MalkuthRenderers.dress(this, context, "dew_bee", AdultBeeModel::new, s -> true);
        }

        @Override
        public Identifier getTextureLocation(BeeRenderState state) {
            return state.isBaby ? super.getTextureLocation(state) : MalkuthRenderers.skin(state.hasNectar ? "dew_bee_nectar" : "dew_bee");
        }
    }

    private static final class CityCat extends CatRenderer {
        CityCat(EntityRendererProvider.Context context) {
            super(context);
            MalkuthRenderers.dress(this, context, "city_cat", AdultCatModel::new, s -> false);
        }

        @Override
        public Identifier getTextureLocation(CatRenderState state) {
            return MalkuthRenderers.skin(state.isBaby ? "city_cat_baby" : "city_cat");
        }
    }
}
