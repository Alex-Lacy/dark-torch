package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.GevurahBeasts;
import darktorch.abyss.mob.GevurahMobs;
import darktorch.client.GremlinAnimations;
import darktorch.client.GremlinModel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.goat.GoatModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.WitherSkeletonRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.GoatRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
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
        event.registerEntityRenderer(GevurahMobs.GREMLIN.get(), Gremlin::new);
        event.registerEntityRenderer(GevurahMobs.CREEPER.get(), Fused::new);
        event.registerEntityRenderer(GevurahMobs.ARCHER.get(), Archer::new);
        event.registerEntityRenderer(GevurahBeasts.RAM.get(), Ram::new);
        event.registerEntityRenderer(GevurahBeasts.SALAMANDER.get(), Lizard::new);
    }

    private static final ModelLayerLocation LIZARD = new ModelLayerLocation(DarkTorchMod.id("salamander"), "main");
    private static final ModelLayerLocation GREMLIN = new ModelLayerLocation(DarkTorchMod.id("gremlin"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LIZARD, LizardModel::create);
        event.registerLayerDefinition(GREMLIN, GremlinModel::createBodyLayer);
    }

    /** A goat, for now, burnt black. */
    private static final class Ram extends MobRenderer<GevurahBeasts.AshRam, GoatRenderState, GoatModel> {
        Ram(EntityRendererProvider.Context context) {
            super(context, new GoatModel(context.bakeLayer(ModelLayers.GOAT)), 0.7f);
        }

        @Override
        public Identifier getTextureLocation(GoatRenderState state) {
            return skin("ash_ram");
        }

        @Override
        public GoatRenderState createRenderState() {
            return new GoatRenderState();
        }

        @Override
        public void extractRenderState(GevurahBeasts.AshRam ram, GoatRenderState state, float partial) {
            super.extractRenderState(ram, state, partial);
            state.hasLeftHorn = state.hasRightHorn = true;
        }
    }

    /** Low and long: it lies flat, and goes from side to side when it runs. */
    private static final class LizardModel extends EntityModel<LivingEntityRenderState> {
        private final ModelPart body, head, tail, tip;
        private final ModelPart[] legs = new ModelPart[4];

        LizardModel(ModelPart root) {
            super(root);
            body = root.getChild("body");
            head = body.getChild("head");
            tail = body.getChild("tail");
            tip = tail.getChild("tip");
            for (int k = 0; k < 4; k++) legs[k] = body.getChild("leg" + k);
        }

        static LayerDefinition create() {
            MeshDefinition mesh = new MeshDefinition();
            var body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, -1.5f, -5, 5, 3, 10).texOffs(30, 0).addBox(-0.5f, -2.5f, -4, 1, 1, 8), PartPose.offset(0, 21.5f, 0));
            body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 13).addBox(-3, -1.5f, -5, 6, 3, 5), PartPose.offset(0, -0.5f, -5));
            var tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(22, 13).addBox(-1.5f, -1, 0, 3, 2, 7), PartPose.offset(0, 0, 5));
            tail.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(42, 13).addBox(-0.5f, -0.5f, 0, 1, 1, 7), PartPose.offset(0, 0, 7));
            for (int k = 0; k < 4; k++) body.addOrReplaceChild("leg" + k, CubeListBuilder.create().texOffs(0, 22).addBox(k % 2 == 0 ? 0 : -4, -0.5f, -1, 4, 1, 2), PartPose.offsetAndRotation(k % 2 == 0 ? 2.5f : -2.5f, 0.5f, k < 2 ? -3.5f : 3.5f, 0, 0, k % 2 == 0 ? 0.4f : -0.4f));
            return LayerDefinition.create(mesh, 64, 32);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            float at = state.walkAnimationPos * 1.4f, fast = Math.min(1, state.walkAnimationSpeed * 1.6f), idle = Mth.sin(state.ageInTicks * 0.05f) * 0.12f;
            body.yRot = Mth.sin(at) * 0.25f * fast;
            head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.5f - body.yRot;
            tail.yRot = -Mth.sin(at - 0.8f) * 0.5f * fast + idle;
            tip.yRot = -Mth.sin(at - 1.6f) * 0.7f * fast + idle * 2;
            for (int k = 0; k < 4; k++) legs[k].yRot = Mth.sin(at + (k == 0 || k == 3 ? 0 : Mth.PI)) * 0.8f * fast * (k % 2 == 0 ? 1 : -1);
        }
    }

    private static final class Lizard extends MobRenderer<GevurahBeasts.Salamander, LivingEntityRenderState, LizardModel> {
        Lizard(EntityRendererProvider.Context context) {
            super(context, new LizardModel(context.bakeLayer(LIZARD)), 0.3f);
            addLayer(new RenderLayer<>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                    if (!state.isInvisible) collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(skin("salamander_glow")), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            });
        }

        @Override
        protected void scale(LivingEntityRenderState state, PoseStack pose) {
            pose.scale(1.35f, 1.35f, 1.35f);
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("salamander");
        }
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

    private static final class GremlinState extends Ends.State {
        GevurahMobs.Gremlin.Act act = GevurahMobs.Gremlin.Act.NONE;
        float since;
    }

    private static final class GremlinBody extends GremlinModel {
        private static final List<String> MIDDLE = List.of("waist", "body", "head", "jaw", "crest"), PAIRS = List.of("Sword", "Arm", "Blade", "Leg", "Shin", "Foot");
        private final KeyframeAnimation idle, run, circle, strike, rise;
        private final Ends ends;
        private final ModelPart head;
        private final Map<String, ModelPart> parts = new HashMap<>();

        GremlinBody(ModelPart root) {
            super(root);
            idle = GremlinAnimations.IDLE.bake(root);
            run = GremlinAnimations.RUN.bake(root);
            circle = GremlinAnimations.CIRCLE.bake(root);
            strike = GremlinAnimations.STRIKE.bake(root);
            rise = GremlinAnimations.RISE.bake(root);
            ends = new Ends(root, GremlinAnimations.DEATH, GremlinAnimations.FIDGET);
            find(root);
            head = parts.get("head");
        }

        private void find(ModelPart in) {
            for (String name : MIDDLE) if (in.hasChild(name)) keep(name, in.getChild(name));
            for (String pair : PAIRS) for (String side : List.of("left", "right")) if (in.hasChild(side + pair)) keep(side + pair, in.getChild(side + pair));
        }

        private void keep(String name, ModelPart part) {
            parts.put(name, part);
            find(part);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof GremlinState s) || ends.dies(s)) return;
            long now = (long) (s.ageInTicks * 50), since = (long) (s.since * 50);
            float going = Mth.clamp(s.walkAnimationSpeed * 1.6f, 0, 1);
            switch (s.act) {
                case STRIKE -> strike.apply(Math.min(since, 990), 1);
                case RISE -> rise.apply(Math.min(since, 2440), 1);
                case LEFT, RIGHT -> {
                    idle.apply(now, 1 - going);
                    circle.apply(now, going);
                    if (s.act == GevurahMobs.Gremlin.Act.RIGHT) mirror();
                }
                case NONE -> {
                    idle.apply(now, (1 - going) * ends.rests(s));
                    run.apply(now, going);
                    head.yRot += Mth.clamp(s.yRot, -60, 60) * Mth.DEG_TO_RAD * 0.7f;
                    head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.5f;
                }
            }
        }

        /** The circling was made going to its left. */
        private void mirror() {
            for (String name : MIDDLE) flip(parts.get(name), parts.get(name).storePose());
            for (String pair : PAIRS) {
                ModelPart left = parts.get("left" + pair), right = parts.get("right" + pair);
                PartPose was = left.storePose();
                flip(left, right.storePose());
                flip(right, was);
            }
        }

        private static void flip(ModelPart part, PartPose from) {
            part.x = -from.x();
            part.y = from.y();
            part.z = from.z();
            part.xRot = from.xRot();
            part.yRot = -from.yRot();
            part.zRot = -from.zRot();
        }
    }

    private static final class Gremlin extends MobRenderer<GevurahMobs.Gremlin, GremlinState, GremlinBody> {
        Gremlin(EntityRendererProvider.Context context) {
            super(context, new GremlinBody(context.bakeLayer(GREMLIN)), 0.55f);
            Identifier glow = skin("gremlin_glow");
            addLayer(new RenderLayer<GremlinState, GremlinBody>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, GremlinState state, float yRot, float xRot) {
                    if (!state.isInvisible) collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(glow), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            });
        }

        @Override
        public GremlinState createRenderState() {
            return new GremlinState();
        }

        @Override
        public void extractRenderState(GevurahMobs.Gremlin e, GremlinState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.act = e.act();
            state.since = e.tickCount - e.changed + partial;
            state.readEnds(e, state.act == GevurahMobs.Gremlin.Act.NONE && state.stands());
        }

        @Override
        public Identifier getTextureLocation(GremlinState state) {
            return skin("gremlin");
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
