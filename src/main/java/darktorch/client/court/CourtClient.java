package darktorch.client.court;

import darktorch.DarkTorchMod;
import darktorch.court.Court;
import darktorch.court.Seraph;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * How the court's creatures look. The Seraph is a STAND-IN until the art thread makes it: a robed body and six wings,
 * each pair doing its one job, so that the fight can be read: two over the face, two over the feet, two to fly.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class CourtClient {
    private CourtClient() {}

    static final ModelLayerLocation SERAPH = new ModelLayerLocation(DarkTorchMod.id("seraph"), "main");

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SERAPH, Wings::layer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Court.SERAPH.get(), Draw::new);
        event.registerEntityRenderer(Court.COAL.get(), ThrownItemRenderer::new);
    }

    static final class State extends LivingEntityRenderState {
        int action;
        float age;
        boolean bare, snapped;
    }

    static final class Wings extends EntityModel<LivingEntityRenderState> {
        private final ModelPart faceL, faceR, feetL, feetR, flyL, flyR, head;

        Wings(ModelPart root) {
            super(root, RenderTypes::entityCutoutNoCull);
            ModelPart body = root.getChild("body");
            head = body.getChild("head");
            faceL = body.getChild("face_l");
            faceR = body.getChild("face_r");
            feetL = body.getChild("feet_l");
            feetR = body.getChild("feet_r");
            flyL = body.getChild("fly_l");
            flyR = body.getChild("fly_r");
        }

        static LayerDefinition layer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -12, -2, 8, 20, 4), PartPose.offset(0, 4, 0));
            body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 0).addBox(-3, -6, -3, 6, 6, 6), PartPose.offset(0, -12, 0));
            // Each wing is a long thin feather-board, hinged at its root.
            body.addOrReplaceChild("face_l", CubeListBuilder.create().texOffs(0, 24).addBox(0, -4, -1, 9, 8, 1), PartPose.offset(1, -16, -3.5f));
            body.addOrReplaceChild("face_r", CubeListBuilder.create().texOffs(0, 24).mirror().addBox(-9, -4, -1, 9, 8, 1), PartPose.offset(-1, -16, -3.5f));
            body.addOrReplaceChild("feet_l", CubeListBuilder.create().texOffs(0, 34).addBox(0, -5, -1, 9, 10, 1), PartPose.offset(1, 5, -2.5f));
            body.addOrReplaceChild("feet_r", CubeListBuilder.create().texOffs(0, 34).mirror().addBox(-9, -5, -1, 9, 10, 1), PartPose.offset(-1, 5, -2.5f));
            body.addOrReplaceChild("fly_l", CubeListBuilder.create().texOffs(20, 34).addBox(0, -3, 0, 22, 14, 1), PartPose.offset(2, -10, 2));
            body.addOrReplaceChild("fly_r", CubeListBuilder.create().texOffs(20, 34).mirror().addBox(-22, -3, 0, 22, 14, 1), PartPose.offset(-2, -10, 2));
            return LayerDefinition.create(mesh, 64, 64);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            State s = (State) state;
            float t = s.ageInTicks;
            boolean diving = s.action == Seraph.DIVE || s.action == Seraph.LINE;
            // The flying pair beats, or sweeps straight back on the line; snaps wide 0.4 s before it arrives.
            float beat = diving ? (s.snapped ? -0.2f : 1.3f) : 0.5f + 0.6f * Mth.sin(t * 0.45f);
            flyL.yRot = beat;
            flyR.yRot = -beat;
            if (s.action == Seraph.STUNNED) {
                flyL.zRot = 1.1f;
                flyR.zRot = 0.3f;
            }
            // The face pair: over the face, trembling as it unveils, open once bare; folded back when stunned.
            boolean open = s.bare && s.action != Seraph.STUNNED;
            float face = open ? 1.4f : s.action == Seraph.UNVEILING ? 0.15f + 0.08f * Mth.sin(t * 2.5f) + s.age / Seraph.UNVEIL : 0.1f;
            faceL.yRot = face;
            faceR.yRot = -face;
            // The feet pair parts to lower the coal.
            float feet = s.action == Seraph.COAL ? 1.0f : 0.1f + 0.05f * Mth.sin(t * 0.3f);
            feetL.yRot = feet;
            feetR.yRot = -feet;
            head.xRot = diving ? 0.6f : 0;
            root().getChild("body").xRot = s.action == Seraph.DIVE ? 1.2f : 0;
        }
    }

    static final class Draw extends MobRenderer<Seraph, LivingEntityRenderState, Wings> {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/gevurah/seraph.png");

        Draw(EntityRendererProvider.Context context) {
            super(context, new Wings(context.bakeLayer(SERAPH)), 0.6f);
        }

        @Override public Identifier getTextureLocation(LivingEntityRenderState state) { return SKIN; }
        @Override public LivingEntityRenderState createRenderState() { return new State(); }

        @Override
        public void extractRenderState(Seraph seraph, LivingEntityRenderState state, float partial) {
            super.extractRenderState(seraph, state, partial);
            State s = (State) state;
            s.action = seraph.action();
            s.age = seraph.actionAge(partial);
            s.bare = seraph.bare();
            s.snapped = seraph.snapped();
        }

        /** It burns: always full bright. */
        @Override protected int getBlockLightLevel(Seraph seraph, net.minecraft.core.BlockPos pos) { return 15; }
        @Override protected AABB getBoundingBoxForCulling(Seraph seraph, float partial) { return super.getBoundingBoxForCulling(seraph, partial).inflate(2); }
    }
}
