package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.abyss.kin.MalkuthMobs;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.model.monster.enderman.EndermanModel;
import net.minecraft.client.model.monster.phantom.PhantomModel;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.PhantomRenderer;
import net.minecraft.client.renderer.entity.SilverfishRenderer;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.PhantomEyesLayer;
import net.minecraft.client.renderer.entity.layers.SpiderEyesLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.PhantomRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/** How Malkuth's ten look: vanilla's bodies and the way they move, in their own skins, with what tools/kin.py puts on them. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class MalkuthRenderers {
    private MalkuthRenderers() {}

    private static final ContextKey<Boolean> FED = new ContextKey<>(DarkTorchMod.id("fed")), CAUGHT = new ContextKey<>(DarkTorchMod.id("caught"));

    static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(DarkTorchMod.id(name), "parts");
    }

    static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/kin/" + name + ".png");
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(layer("snuffer"), KinParts::snuffer);
        event.registerLayerDefinition(layer("pitch_creeper"), KinParts::pitchCreeper);
        event.registerLayerDefinition(layer("lamp_bearer"), KinParts::lampBearer);
        event.registerLayerDefinition(layer("torch_eater"), KinParts::torchEater);
        event.registerLayerDefinition(layer("blind_archer"), KinParts::blindArcher);
        event.registerLayerDefinition(layer("pitch_bow"), KinParts::pitchBow);
        event.registerLayerDefinition(layer("dark_walker"), KinParts::darkWalker);
        event.registerLayerDefinition(layer("night_hag"), KinParts::nightHag);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MalkuthMobs.SNUFFER.get(), c -> new Hisser(c, "snuffer"));
        event.registerEntityRenderer(MalkuthMobs.PITCH_CREEPER.get(), c -> new Hisser(c, "pitch_creeper"));
        event.registerEntityRenderer(MalkuthMobs.LAMP_BEARER.get(), c -> new Walker(c, "lamp_bearer", s -> true));
        event.registerEntityRenderer(MalkuthMobs.TORCH_EATER.get(), c -> new Walker(c, "torch_eater", s -> s.getRenderDataOrDefault(FED, false)));
        event.registerEntityRenderer(MalkuthMobs.BLIND_ARCHER.get(), c -> new Archer(c, "blind_archer"));
        event.registerEntityRenderer(MalkuthMobs.PITCH_BOW.get(), c -> new Archer(c, "pitch_bow"));
        event.registerEntityRenderer(MalkuthMobs.SHADE_SPIDER.get(), Shade::new);
        event.registerEntityRenderer(MalkuthMobs.DARK_WALKER.get(), Post::new);
        event.registerEntityRenderer(MalkuthMobs.NIGHT_HAG.get(), Hag::new);
        event.registerEntityRenderer(MalkuthMobs.CINDER_MITE.get(), Mite::new);
    }

    @SubscribeEvent
    public static void states(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(Walker.class, (e, state) -> state.setRenderData(FED, e instanceof MalkuthMobs.TorchEater t && t.eaten() > 0));
        event.registerEntityModifier(Post.class, (e, state) -> {
            if (!(e instanceof MalkuthMobs.DarkWalker d)) return;
            state.setRenderData(CAUGHT, d.caught());
            if (!d.caught()) return;
            // Caught in the middle of a step, and it stays there.
            state.walkAnimationPos = d.walked;
            state.walkAnimationSpeed = Math.max(0.35f, d.walking);
            state.ageInTicks = 0;
            state.isCreepy = false;
        });
    }

    static <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void dress(LivingEntityRenderer<?, S, M> of, EntityRendererProvider.Context context, String name, Function<ModelPart, M> body, Predicate<S> lit) {
        of.addLayer(NetzachRenderers.glow(of, s -> s.deathTime > 0 || s.isBaby ? null : skin(name + "_glow")));
        of.addLayer(new AddedParts<>(of, body.apply(context.bakeLayer(layer(name))), skin(name + "_parts"), skin(name + "_parts_glow"), lit));
    }

    private static final class Hisser extends CreeperRenderer {
        private final Identifier skin;

        Hisser(EntityRendererProvider.Context context, String name) {
            super(context);
            skin = skin(name);
            dress(this, context, name, CreeperModel::new, s -> s.deathTime <= 0);
        }

        @Override
        public Identifier getTextureLocation(CreeperRenderState state) {
            return skin;
        }
    }

    private static final class Walker extends ZombieRenderer {
        private final Identifier skin;

        Walker(EntityRendererProvider.Context context, String name, Predicate<ZombieRenderState> lit) {
            super(context);
            skin = skin(name);
            dress(this, context, name, ZombieModel::new, lit);
        }

        @Override
        public Identifier getTextureLocation(ZombieRenderState state) {
            return skin;
        }
    }

    private static final class Archer extends SkeletonRenderer {
        private final Identifier skin;

        Archer(EntityRendererProvider.Context context, String name) {
            super(context);
            skin = skin(name);
            dress(this, context, name, SkeletonModel::new, s -> true);
        }

        @Override
        public Identifier getTextureLocation(SkeletonRenderState state) {
            return skin;
        }
    }

    /** Pressed flat on the ground: all of it that anybody ever sees. */
    private static final class Shade extends SpiderRenderer<MalkuthMobs.ShadeSpider> {
        Shade(EntityRendererProvider.Context context) {
            super(context);
            layers.removeIf(l -> l instanceof SpiderEyesLayer);
            shadowRadius = 0;
        }

        /** Dead, it only spreads and is gone. */
        @Override
        protected float getFlipDegrees() {
            return 0;
        }

        @Override
        protected void scale(LivingEntityRenderState state, PoseStack pose) {
            float gone = Math.min(1, state.deathTime / 18);
            pose.translate(0, -0.015f, 0);
            pose.scale(1.15f + gone * 0.3f, 0.004f, 1.15f + gone * 0.3f);
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("shade_spider");
        }
    }

    private static final class Post extends MobRenderer<MalkuthMobs.DarkWalker, EndermanRenderState, EndermanModel<EndermanRenderState>> {
        Post(EntityRendererProvider.Context context) {
            super(context, new EndermanModel<>(context.bakeLayer(ModelLayers.ENDERMAN)), 0.5f);
            addLayer(NetzachRenderers.glow(this, s -> s.deathTime > 0 || s.getRenderDataOrDefault(CAUGHT, false) ? null : skin("dark_walker_glow")));
            addLayer(new AddedParts<>(this, new EndermanModel<>(context.bakeLayer(layer("dark_walker"))), skin("dark_walker_parts"), skin("dark_walker_parts_glow"), s -> false));
        }

        @Override
        public EndermanRenderState createRenderState() {
            return new EndermanRenderState();
        }

        @Override
        public void extractRenderState(MalkuthMobs.DarkWalker e, EndermanRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            HumanoidMobRenderer.extractHumanoidRenderState(e, state, partial, itemModelResolver);
            // Its mouth comes open when it's after somebody.
            state.isCreepy = e.isAggressive();
            state.carriedBlock.clear();
        }

        @Override
        public Identifier getTextureLocation(EndermanRenderState state) {
            return skin("dark_walker");
        }
    }

    private static final class Hag extends PhantomRenderer {
        Hag(EntityRendererProvider.Context context) {
            super(context);
            layers.removeIf(l -> l instanceof PhantomEyesLayer);
            addLayer(new AddedParts<>(this, new PhantomModel(context.bakeLayer(layer("night_hag"))), skin("night_hag_parts"), skin("night_hag_parts_glow"), s -> s.deathTime <= 0));
        }

        @Override
        protected void scale(PhantomRenderState state, PoseStack pose) {
            pose.scale(1.5f, 1.5f, 1.5f);
            super.scale(state, pose);
        }

        @Override
        public Identifier getTextureLocation(PhantomRenderState state) {
            return skin("night_hag");
        }
    }

    private static final class Mite extends SilverfishRenderer {
        Mite(EntityRendererProvider.Context context) {
            super(context);
            addLayer(NetzachRenderers.glow(this, s -> skin("cinder_mite_glow")));
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("cinder_mite");
        }
    }
}
