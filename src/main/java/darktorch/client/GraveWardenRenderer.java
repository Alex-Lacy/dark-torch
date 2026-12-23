package darktorch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.warden.GraveSkeleton;
import darktorch.warden.GraveWarden;
import darktorch.warden.WardenScythe;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/** Draws the Grave Warden, playing the movement that goes with what it is doing, and its scythe in the air. */
final class GraveWardenRenderer extends MobRenderer<GraveWarden, LivingEntityRenderState, GraveWardenModel> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("grave_warden"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/binah/grave_warden.png");
    private static final Identifier GLOW = DarkTorchMod.id("textures/entity/binah/grave_warden_glow.png");
    /** Ticks to blend from one movement into the next. */
    private static final float BLEND = 4;
    /** The blade turns this far about its pole in the Reap's sweep: lying flat, it was too thin to see from eye height. */
    private static final float TILT = 40 * Mth.DEG_TO_RAD;

    static final class State extends LivingEntityRenderState {
        int action, last;
        float age, lastAge, alpha = 1, walk, walkTime;
        boolean mounted = true, armed = true;
    }

    private static final class Moves extends GraveWardenModel {
        private final ModelPart horse, scythe;
        private final KeyframeAnimation idle, ride, rear, reap, reapFoot, reapRide, onFoot, collapse, hurl, summon, summonFoot;

        Moves(ModelPart root) {
            super(root);
            var parts = root.createPartLookup();
            horse = parts.apply("horse");
            scythe = parts.apply("scythe");
            idle = bake(root, GraveWardenAnimations.IDLE);
            ride = bake(root, GraveWardenAnimations.RIDE);
            rear = bake(root, GraveWardenAnimations.REAR);
            reap = bake(root, GraveWardenAnimations.REAP);
            reapFoot = bake(root, GraveWardenAnimations.REAP_FOOT);
            reapRide = bake(root, GraveWardenAnimations.REAP_RIDE);
            onFoot = bake(root, GraveWardenAnimations.ON_FOOT);
            collapse = bake(root, GraveWardenFightAnimations.COLLAPSE);
            hurl = bake(root, GraveWardenFightAnimations.THROW);
            summon = bake(root, GraveWardenFightAnimations.SUMMON);
            summonFoot = bake(root, GraveWardenFightAnimations.SUMMON_FOOT);
        }

        private static KeyframeAnimation bake(ModelPart root, AnimationDefinition move) { return move.bake(root); }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            State s = (State) state;
            horse.visible = s.mounted || s.action == GraveWarden.COLLAPSE;
            scythe.visible = s.armed;
            float k = Mth.clamp(s.age / BLEND, 0, 1);
            if (k < 1) play(s, s.last, s.lastAge + s.age, 1 - k, s.mounted || s.action == GraveWarden.COLLAPSE);
            play(s, s.action, s.age, k, s.mounted);
            if (s.action == GraveWarden.REAP) {
                float cut = s.age - (s.mounted ? GraveWarden.REAP_CUT : GraveWarden.REAP_FOOT_CUT);
                roll(scythe, TILT * Mth.smoothstep(Mth.clamp((cut + 6) / 3, 0, 1)) * (1 - Mth.smoothstep(Mth.clamp((cut - 7) / 6, 0, 1))));
            }
        }

        /** Turns the scythe about its own pole, wherever that points: the pole itself doesn't move. */
        private static void roll(ModelPart scythe, float angle) {
            if (angle == 0) return;
            Vector3f turned = new Quaternionf().rotationZYX(scythe.zRot, scythe.yRot, scythe.xRot).rotateY(angle).getEulerAnglesZYX(new Vector3f());
            scythe.setRotation(turned.x, turned.y, turned.z);
        }

        /** Every movement is a set of offsets from the same pose, so two at part strength make a blend. */
        private void play(State s, int action, float age, float weight, boolean mounted) {
            switch (action) {
                case GraveWarden.RIDE_IN, GraveWarden.CHARGE -> at(ride, age, weight);
                case GraveWarden.CHARGE_REAP -> {
                    at(ride, age, weight);
                    at(reapRide, age, weight);
                }
                case GraveWarden.REAR -> at(rear, age, weight);
                case GraveWarden.REAP -> at(mounted ? reap : reapFoot, age, weight);
                case GraveWarden.SUMMON -> {
                    waiting(s, weight, mounted);
                    at(mounted ? summon : summonFoot, age, weight);
                }
                case GraveWarden.COLLAPSE -> {
                    float down = Mth.smoothstep(Mth.clamp((age - 6) / 18, 0, 1));
                    at(idle, s.ageInTicks, weight * (1 - down));
                    at(onFoot, s.ageInTicks, weight * down);
                    at(collapse, age, weight);
                }
                case GraveWarden.THROW -> {
                    waiting(s, weight, mounted);
                    at(hurl, age, weight);
                }
                default -> waiting(s, weight, mounted);
            }
        }

        private void waiting(State s, float weight, boolean mounted) {
            if (!mounted) {
                at(onFoot, s.ageInTicks, weight);
                return;
            }
            at(idle, s.ageInTicks, weight * (1 - s.walk));
            if (s.walk > 0) at(ride, s.walkTime, weight * s.walk);
        }

        private static void at(KeyframeAnimation move, float ticks, float weight) {
            if (weight > 0) move.apply((long) (ticks * 50), weight);
        }
    }

    GraveWardenRenderer(EntityRendererProvider.Context context) {
        super(context, new Moves(context.bakeLayer(LAYER)), 0.9f);
        addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                if (state.isInvisible) return;
                collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(GLOW), light,
                        OverlayTexture.NO_OVERLAY, getModelTint(state), null, state.outlineColor);
            }
        });
    }

    @Override public Identifier getTextureLocation(LivingEntityRenderState state) { return SKIN; }
    @Override public LivingEntityRenderState createRenderState() { return new State(); }

    @Override
    public void extractRenderState(GraveWarden warden, LivingEntityRenderState state, float partial) {
        super.extractRenderState(warden, state, partial);
        State s = (State) state;
        s.action = warden.action();
        s.last = warden.lastAction();
        s.age = warden.actionAge(partial);
        s.lastAge = warden.lastActionAge();
        s.mounted = warden.mounted();
        s.armed = warden.armed();
        s.walk = Mth.clamp(state.walkAnimationSpeed * 1.3f, 0, 1);
        s.walkTime = state.walkAnimationPos * 0.6f;
        s.alpha = s.action == GraveWarden.FADE ? 1 - s.age / GraveWarden.FADE_TICKS
                : warden.deathTime > 0 ? 1 - (warden.deathTime + partial) / GraveWarden.DEATH_TICKS : 1;
        s.alpha = Mth.clamp(s.alpha, 0, 1);
    }

    @Override protected int getModelTint(LivingEntityRenderState state) { return ARGB.white(((State) state).alpha); }

    @Override
    protected @Nullable RenderType getRenderType(LivingEntityRenderState state, boolean visible, boolean ghost, boolean glowing) {
        if (visible && ((State) state).alpha < 1) return RenderTypes.entityTranslucent(SKIN);
        return super.getRenderType(state, visible, ghost, glowing);
    }

    /** It doesn't topple when it dies: it fades where it stands. */
    @Override protected float getFlipDegrees() { return 0; }

    /** The horse, the scythe and the sweep all reach well past the body. */
    @Override protected AABB getBoundingBoxForCulling(GraveWarden warden, float partial) { return super.getBoundingBoxForCulling(warden, partial).inflate(4); }

    /** The same scythe, cut from the Warden's model, spinning flat. */
    static final class Thrown extends EntityRenderer<WardenScythe, Thrown.State> {
        static final class State extends EntityRenderState { float yaw; }

        private static final float TURN = 40;
        private final ModelPart scythe;

        Thrown(EntityRendererProvider.Context context) {
            super(context);
            scythe = context.bakeLayer(LAYER).createPartLookup().apply("scythe");
            scythe.setPos(0, 0, 0);
            scythe.setRotation(0, 0, 0);
        }

        @Override public State createRenderState() { return new State(); }

        @Override
        public void extractRenderState(WardenScythe scythe, State state, float partial) {
            super.extractRenderState(scythe, state, partial);
            state.yaw = scythe.getYRot();
        }

        /** Never while the hand's own scythe is drawn: they share the tick this one appears in, and the one it goes in. */
        @Override
        public boolean shouldRender(WardenScythe scythe, Frustum culler, double x, double y, double z, float partial) {
            return super.shouldRender(scythe, culler, x, y, z, partial)
                    && scythe.level().getEntitiesOfClass(GraveWarden.class, scythe.getBoundingBox().inflate(4), GraveWarden::armed).isEmpty();
        }

        @Override protected AABB getBoundingBoxForCulling(WardenScythe scythe, float partial) { return super.getBoundingBoxForCulling(scythe, partial).inflate(2); }

        @Override
        public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            pose.translate(0, 0.25, 0);
            // Blade first out of the hand.
            pose.rotateDegrees(Axis.YP, 180 - state.yaw + state.ageInTicks * TURN);
            pose.rotateDegrees(Axis.ZP, 90);
            // Turns about the middle of the pole.
            pose.translate(0, 24 / 16f, 0);
            collector.submitModelPart(scythe, pose, RenderTypes.entityCutout(SKIN), state.lightCoords, OverlayTexture.NO_OVERLAY, null);
            collector.order(1).submitModelPart(scythe, pose, RenderTypes.entityTranslucentEmissive(GLOW), state.lightCoords, OverlayTexture.NO_OVERLAY, null);
            pose.popPose();
            super.submit(state, pose, collector, camera);
        }
    }

    /** Vanilla's skeleton, until Binah's shrouded one is drawn. */
    static final class Skeleton extends AbstractSkeletonRenderer<GraveSkeleton, SkeletonRenderState> {
        private static final Identifier BONES = Identifier.withDefaultNamespace("textures/entity/skeleton/skeleton.png");

        Skeleton(EntityRendererProvider.Context context) { super(context, ModelLayers.SKELETON, ModelLayers.SKELETON_ARMOR); }

        @Override public Identifier getTextureLocation(SkeletonRenderState state) { return BONES; }
        @Override public SkeletonRenderState createRenderState() { return new SkeletonRenderState(); }
    }
}
