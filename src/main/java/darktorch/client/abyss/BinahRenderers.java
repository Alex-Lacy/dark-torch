package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.MournerBlock;
import darktorch.abyss.mob.BinahMobs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.phantom.PhantomModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.animation.KeyframeAnimation;
import darktorch.abyss.mob.Ferryman;
import darktorch.client.FerrymanAnimations;
import darktorch.client.FerrymanModel;
import net.minecraft.client.renderer.entity.PhantomRenderer;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.PhantomEyesLayer;
import net.minecraft.client.renderer.entity.state.PhantomRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/** How Binah's creatures and its Mourners look. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class BinahRenderers {
    private BinahRenderers() {}

    private static final ModelLayerLocation MOURNER = new ModelLayerLocation(DarkTorchMod.id("mourner"), "main");

    private static final ModelLayerLocation FERRYMAN = new ModelLayerLocation(DarkTorchMod.id("ferryman"), "main");

    private static final ModelLayerLocation TIED = shrouded("zombie"), SEWN = shrouded("drowned"), COWLED = shrouded("skeleton"), EMPTY = shrouded("phantom");

    private static ModelLayerLocation shrouded(String name) {
        return new ModelLayerLocation(DarkTorchMod.id("shrouded_" + name), "main");
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MOURNER, BinahRenderers::mourner);
        event.registerLayerDefinition(FERRYMAN, FerrymanModel::createBodyLayer);
        event.registerLayerDefinition(TIED, ShroudedModels::zombie);
        event.registerLayerDefinition(SEWN, ShroudedModels::drowned);
        event.registerLayerDefinition(COWLED, ShroudedModels::skeleton);
        event.registerLayerDefinition(EMPTY, ShroudedModels::shroud);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(BinahMobs.ZOMBIE.get(), c -> new Walker(c, TIED, "shrouded_zombie"));
        event.registerEntityRenderer(BinahMobs.DROWNED.get(), c -> new Walker(c, SEWN, "shrouded_drowned"));
        event.registerEntityRenderer(BinahMobs.SKELETON.get(), Archer::new);
        event.registerEntityRenderer(BinahMobs.BOGGED.get(), Mossy::new);
        event.registerEntityRenderer(BinahMobs.SHROUD.get(), Cloth::new);
        event.registerEntityRenderer(BinahMobs.FERRYMAN.get(), Boatman::new);
        event.registerBlockEntityRenderer(AbyssBlocks.MOURNER_ENTITY.get(), c -> new Mourner(c.entityModelSet().bakeLayer(MOURNER)));
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/binah/" + name + ".png");
    }

    private static final class Walker extends ZombieRenderer {
        private final Identifier skin;

        Walker(EntityRendererProvider.Context context, ModelLayerLocation body, String name) {
            super(context, body, ModelLayers.ZOMBIE_BABY, ModelLayers.ZOMBIE_ARMOR, ModelLayers.ZOMBIE_BABY_ARMOR);
            skin = skin(name);
        }

        @Override
        public Identifier getTextureLocation(ZombieRenderState state) {
            return skin;
        }
    }

    private static final class Archer extends AbstractSkeletonRenderer<BinahMobs.ShroudedSkeleton, SkeletonRenderState> {
        Archer(EntityRendererProvider.Context context) {
            super(context, COWLED, ModelLayers.SKELETON_ARMOR);
        }

        @Override
        public SkeletonRenderState createRenderState() {
            return new SkeletonRenderState();
        }

        @Override
        public Identifier getTextureLocation(SkeletonRenderState state) {
            return skin("shrouded_skeleton");
        }
    }

    /** The Bogged: the skeleton's cowl and cloth, mossed over. Placeholder skin until Art's pass. */
    private static final class Mossy extends AbstractSkeletonRenderer<BinahMobs.ShroudedBogged, SkeletonRenderState> {
        Mossy(EntityRendererProvider.Context context) {
            super(context, COWLED, ModelLayers.SKELETON_ARMOR);
        }

        @Override
        public SkeletonRenderState createRenderState() {
            return new SkeletonRenderState();
        }

        @Override
        public Identifier getTextureLocation(SkeletonRenderState state) {
            return skin("shrouded_bogged");
        }
    }

    private static final class Cloth extends PhantomRenderer {
        Cloth(EntityRendererProvider.Context context) {
            super(context);
            model = new PhantomModel(context.bakeLayer(EMPTY));
            layers.removeIf(l -> l instanceof PhantomEyesLayer);
        }

        @Override
        public Identifier getTextureLocation(PhantomRenderState state) {
            return skin("shroud");
        }
    }

    // ---- The Ferryman ----

    private static final class BoatState extends LivingEntityRenderState {
        Ferryman.State does = Ferryman.State.WAIT;
        float since;
    }

    private static final class BoatModel extends FerrymanModel {
        private final KeyframeAnimation wait, fare, off, row;

        BoatModel(ModelPart root) {
            super(root);
            wait = FerrymanAnimations.WAIT.bake(root);
            fare = FerrymanAnimations.TAKE_FARE.bake(root);
            off = FerrymanAnimations.CAST_OFF.bake(root);
            row = FerrymanAnimations.ROW.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof BoatState s)) return;
            switch (s.does) {
                case WAIT -> wait.apply((long) (s.ageInTicks * 50), 1);
                case FARE -> fare.apply((long) (s.since * 72), 1);
                // He pushes off, then rows without a break from the turn on into the crossing.
                case CAST_OFF -> {
                    if (s.since < 60) off.apply((long) (s.since * 33), 1);
                    else row.apply((long) ((s.since - 60) * 50), 1);
                }
                case ROW -> row.apply((long) ((s.since + Ferryman.CASTS - 60) * 50), 1);
            }
        }
    }

    private static final class Boatman extends MobRenderer<Ferryman, LivingEntityRenderState, FerrymanModel> {
        Boatman(EntityRendererProvider.Context context) {
            super(context, new BoatModel(context.bakeLayer(FERRYMAN)), 0);
            Identifier glow = skin("ferryman_glow");
            addLayer(new RenderLayer<LivingEntityRenderState, FerrymanModel>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                    collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(glow), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            });
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new BoatState();
        }

        @Override
        public void extractRenderState(Ferryman e, LivingEntityRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            BoatState s = (BoatState) state;
            s.does = e.state();
            s.since = e.since + partial;
        }

        /** The boat is far longer than the box you click on. */
        @Override
        protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(Ferryman e, float partial) {
            return super.getBoundingBoxForCulling(e, partial).inflate(3);
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("ferryman");
        }
    }

    // ---- The Mourners ----

    /** A figure on her knees, wrapped from crown to ground. The head and its veil are one part, so that they turn together. */
    private static LayerDefinition mourner() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // Upright, a pixel to a sixteenth of a block, standing on y 0.
        root.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 0).addBox(-5, 0, -4, 10, 5, 11), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 17).addBox(-4, 0, -2.5f, 8, 9, 5), PartPose.offsetAndRotation(0, 4.5f, 0.5f, -0.16f, 0, 0));
        root.addOrReplaceChild("arms", CubeListBuilder.create().texOffs(28, 17).addBox(-3.5f, -1.5f, -5.5f, 7, 3, 6), PartPose.offsetAndRotation(0, 9.5f, -1.5f, -0.35f, 0, 0));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 32).addBox(-3.5f, 0, -3.5f, 7, 7, 7), PartPose.offset(0, 13, -1));
        head.addOrReplaceChild("veil", CubeListBuilder.create().texOffs(29, 32).addBox(-4.5f, -6.4f, -0.6f, 9, 14, 5), PartPose.offsetAndRotation(0, 0.2f, 0, 0.06f, 0, 0));
        for (int side = -1; side <= 1; side += 2)
            head.addOrReplaceChild(side < 0 ? "left" : "right", CubeListBuilder.create().texOffs(0, 48).addBox(-1, -7, -4, 2, 14.5f, 4), PartPose.offsetAndRotation(side * 3.6f, 0, 0, 0, 0, side * 0.05f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static final class MournerState extends BlockEntityRenderState {
        float turn, yaw, pitch;
    }

    private static final class Mourner implements BlockEntityRenderer<MournerBlock.Watcher, MournerState> {
        private static final Identifier SKIN = skin("mourner");
        private final ModelPart root, head;

        Mourner(ModelPart root) {
            this.root = root;
            head = root.getChild("head");
        }

        @Override
        public MournerState createRenderState() {
            return new MournerState();
        }

        @Override
        public void extractRenderState(MournerBlock.Watcher her, MournerState state, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
            BlockEntityRenderer.super.extractRenderState(her, state, partial, camera, breaking);
            state.turn = her.getBlockState().getValue(MournerBlock.FACING).toYRot();
            Vec3 to = camera.subtract(Vec3.atBottomCenterOf(her.getBlockPos()).add(0, 1, 0));
            float yaw = 0, pitch = 26;
            if (to.length() < MournerBlock.WATCHES) {
                yaw = Mth.clamp(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-to.x, to.z)) - state.turn), -78, 78);
                pitch = Mth.clamp((float) -Math.toDegrees(Math.atan2(to.y, Math.hypot(to.x, to.z))), -35, 30);
            }
            // She turns slowly, and never quite stops once you've come near.
            double now = Minecraft.getInstance().level.getGameTime() + partial;
            float step = (float) Math.clamp(now - her.last, 0, 5) * 2.2f;
            her.last = now;
            her.yaw += Mth.clamp(yaw - her.yaw, -step, step);
            her.pitch += Mth.clamp(pitch - her.pitch, -step, step);
            state.yaw = her.yaw;
            state.pitch = her.pitch;
        }

        @Override
        public void submit(MournerState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            pose.translate(0.5, 0, 0.5);
            pose.rotate(Axis.YP.rotationDegrees(180 - state.turn));
            float yaw = state.yaw, pitch = state.pitch;
            int light = state.lightCoords;
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(SKIN), (p, out) -> {
                PoseStack own = new PoseStack();
                own.last().set(p);
                head.yRot = -yaw * Mth.DEG_TO_RAD;
                head.xRot = -pitch * Mth.DEG_TO_RAD;
                root.render(own, out, light, OverlayTexture.NO_OVERLAY);
            });
            pose.popPose();
        }
    }
}
