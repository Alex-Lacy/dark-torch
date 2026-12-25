package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.AbyssArrow;
import darktorch.abyss.mob.ChokmahMobs;
import darktorch.abyss.mob.StoneJaw;
import darktorch.abyss.mob.TiferetMobs;
import darktorch.abyss.mob.WheelFire;
import darktorch.client.AngelArrowAnimations;
import darktorch.client.AngelArrowModel;
import darktorch.client.PorcelainArrowAnimations;
import darktorch.client.PorcelainArrowModel;
import darktorch.client.StoneJawAnimations;
import darktorch.client.StoneJawModel;
import darktorch.client.WheelFireAnimations;
import darktorch.client.WheelFireModel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** What the Abyss's creatures shoot, throw and call up out of the floor. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ShotRenderers {
    private ShotRenderers() {}

    private static final ModelLayerLocation PORCELAIN = layer("porcelain_arrow"), ANGEL = layer("angel_arrow"), JAW = layer("stone_jaw"), FIRE = layer("wheel_fire");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(DarkTorchMod.id(name), "main");
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(PORCELAIN, PorcelainArrowModel::createBodyLayer);
        event.registerLayerDefinition(ANGEL, AngelArrowModel::createBodyLayer);
        event.registerLayerDefinition(JAW, StoneJawModel::createBodyLayer);
        event.registerLayerDefinition(FIRE, WheelFireModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TiferetMobs.PORCELAIN_ARROW.get(), c -> new Arrow(c, PORCELAIN, PorcelainArrowAnimations.FLY));
        event.registerEntityRenderer(TiferetMobs.ANGEL_ARROW.get(), c -> new Arrow(c, ANGEL, AngelArrowAnimations.FLY));
        event.registerEntityRenderer(TiferetMobs.STONE_JAW.get(), Jaw::new);
        event.registerEntityRenderer(ChokmahMobs.WHEEL_FIRE.get(), Fire::new);
    }

    private static final class State extends LivingEntityRenderState {
        /** Which way it flies, and how far into its movement it is, in ticks; below 0 it isn't drawn. */
        float yaw, pitch, age;
        boolean corded;
    }

    private static final class Body extends EntityModel<LivingEntityRenderState> {
        private final KeyframeAnimation move;
        private final ModelPart cord;

        Body(ModelPart root, AnimationDefinition move) {
            super(root);
            this.move = move.bake(root);
            cord = root.createPartLookup().apply("cord");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            State s = (State) state;
            if (cord != null) cord.visible = s.corded;
            move.apply((long) (s.age * 50), 1);
        }
    }

    /** One small model with its glow. The models have their front to the north and their middle a block up, unless they stand on the ground. */
    private abstract static class Shot<T extends Entity> extends EntityRenderer<T, State> {
        private final Body body;
        private final Identifier skin, glow;
        private final float middle;

        Shot(EntityRendererProvider.Context context, ModelLayerLocation layer, String floor, AnimationDefinition move, float middle) {
            super(context);
            body = new Body(context.bakeLayer(layer), move);
            String path = "textures/entity/" + floor + "/" + layer.model().getPath();
            skin = DarkTorchMod.id(path + ".png");
            glow = DarkTorchMod.id(path + "_glow.png");
            this.middle = middle;
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            if (state.age >= 0) {
                pose.pushPose();
                pose.translate(0, state.boundingBoxHeight * (middle < 24 ? 0.5f : 0), 0);
                pose.rotateDegrees(Axis.YP, state.yaw + 180);
                pose.rotateDegrees(Axis.XP, state.pitch);
                pose.scale(-1, -1, 1);
                pose.translate(0, -middle / 16, 0);
                collector.submitModel(body, state, pose, RenderTypes.entityCutout(skin), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
                collector.order(1).submitModel(body, state, pose, RenderTypes.entityTranslucentEmissive(glow), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
                pose.popPose();
            }
            super.submit(state, pose, collector, camera);
        }

        @Override
        protected AABB getBoundingBoxForCulling(T e, float partial) {
            return super.getBoundingBoxForCulling(e, partial).inflate(1.5);
        }
    }

    private static final class Arrow extends Shot<AbyssArrow> {
        Arrow(EntityRendererProvider.Context context, ModelLayerLocation layer, AnimationDefinition fly) {
            super(context, layer, "tiferet", fly, 8);
        }

        @Override
        public void extractRenderState(AbyssArrow e, State state, float partial) {
            super.extractRenderState(e, state, partial);
            state.yaw = e.getYRot(partial);
            state.pitch = e.getXRot(partial);
            state.corded = e.corded();
            state.age = e.stuck() ? 0 : state.ageInTicks;
        }
    }

    private static final class Fire extends Shot<WheelFire> {
        Fire(EntityRendererProvider.Context context) {
            super(context, FIRE, "chokmah", WheelFireAnimations.FLY, 8);
        }

        @Override
        public void extractRenderState(WheelFire e, State state, float partial) {
            super.extractRenderState(e, state, partial);
            Vec3 way = e.getDeltaMovement();
            state.yaw = (float) Mth.atan2(way.x, way.z) * Mth.RAD_TO_DEG;
            state.pitch = (float) Mth.atan2(way.y, way.horizontalDistance()) * Mth.RAD_TO_DEG;
            state.age = state.ageInTicks;
        }

        @Override
        protected int getBlockLightLevel(WheelFire e, BlockPos at) {
            return 15;
        }
    }

    private static final class Jaw extends Shot<StoneJaw> {
        Jaw(EntityRendererProvider.Context context) {
            super(context, JAW, "tiferet", StoneJawAnimations.BITE, 24);
        }

        @Override
        public void extractRenderState(StoneJaw e, State state, float partial) {
            super.extractRenderState(e, state, partial);
            state.yaw = -e.getYRot();
            state.age = e.biting(partial);
        }
    }
}
