package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.kin.ArchiveMobs;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SilverfishRenderer;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The ordinary creatures of Hod: the game's own, in what the place is made of. The golems and the rest are in {@link Cast}. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class HodRenderers {
    private HodRenderers() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MalkuthRenderers.layer("paper_skeleton"), KinParts::paperSkeleton);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ArchiveMobs.PAPER_SKELETON.get(), Paper::new);
        event.registerEntityRenderer(ArchiveMobs.INK_SILVERFISH.get(), Ink::new);
    }

    private static final class Paper extends SkeletonRenderer {
        Paper(EntityRendererProvider.Context context) {
            super(context);
            MalkuthRenderers.dress(this, context, "paper_skeleton", SkeletonModel::new, s -> false);
        }

        @Override
        public Identifier getTextureLocation(SkeletonRenderState state) {
            return MalkuthRenderers.skin("paper_skeleton");
        }
    }

    private static final class Ink extends SilverfishRenderer {
        Ink(EntityRendererProvider.Context context) {
            super(context);
            addLayer(NetzachRenderers.glow(this, s -> MalkuthRenderers.skin("ink_silverfish_glow")));
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return MalkuthRenderers.skin("ink_silverfish");
        }
    }
}
