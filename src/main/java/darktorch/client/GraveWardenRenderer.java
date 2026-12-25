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
    static final Identifier SKIN = DarkTorchMod.id("textures/entity/binah/grave_warden.png");
    static final Identifier GLOW = DarkTorchMod.id("textures/entity/binah/grave_warden_glow.png");
    /** Ticks to blend from one movement into the next. */
    private static final float BLEND = 4;
    /** The death: its scythe slips from its hand on this tick and goes up out of sight, and what is left of it fades over the last few ticks. */
    private static final float SLIPS = 14, LAST_FADE = 8;
    /** The return takes over from the reap on this tick, over this many. */
    private static final float RETURN_FROM = 22, RETURN_OVER = 4;
    /**
     * Turns of the scythe about its own pole, as pairs of tick and degrees. The blade takes its angle in the wind-up, then stays
     * in line with the swing until it has followed through, so that it always goes in edge first and never lands on its side.
     */
    static final float[] REAP_EDGE = {14, 0, 21.5f, -49, 23, -45, 24, -31, 25, -19, 26, -3, 27, 5, 28, 26, 29, 45, 31, 45, 36, 0},
            REAP_FOOT_EDGE = {9, 0, 15.5f, -36, 17, -35, 18, -23, 19, -13, 20, -1, 21, 2, 22, 17, 23, 45, 24.5f, 45, 28, 0},
            THROW_EDGE = {9.5f, 0, 12.5f, 28, 13.5f, 38, 15.5f, 38, 16, 30, 17, 8, 18, 0};

    static final class State extends LivingEntityRenderState {
        int action, last;
        float age, lastAge, alpha = 1, walk, walkTime;
        boolean mounted = true, armed = true, variant;
        /** Ticks since it fell for good, on foot; below 0 while it lives. */
        float death = -1;
        float yaw, curtain;
        @Nullable AABB yard;
    }

    static final class Moves extends GraveWardenModel {
        private final ModelPart horse, scythe;
        private final KeyframeAnimation idle, ride, rear, reap, reapFoot, reapRide, onFoot, collapse, hurl, summon, summonFoot,
                gather, stumble, death, wheel, pass, back, wide;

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
            gather = bake(root, GraveWardenFightAnimations.GATHER);
            stumble = bake(root, GraveWardenFightAnimations.STUMBLE);
            death = bake(root, GraveWardenFightAnimations.DEATH);
            wheel = bake(root, GraveWardenRoutineAnimations.WHEEL);
            pass = bake(root, GraveWardenRoutineAnimations.PASS);
            back = bake(root, GraveWardenRoutineAnimations.RETURN);
            wide = bake(root, GraveWardenRoutineAnimations.WIDE);
        }

        private static KeyframeAnimation bake(ModelPart root, AnimationDefinition move) { return move.bake(root); }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            State s = (State) state;
            horse.visible = s.mounted || s.action == GraveWarden.COLLAPSE;
            scythe.visible = s.armed && s.death < SLIPS;
            if (s.death >= 0) {
                float down = Mth.clamp(s.death / BLEND, 0, 1);
                if (down < 1) play(s, s.action, s.age, 1 - down, false);
                at(onFoot, s.ageInTicks, down);
                at(death, s.death, down);
                return;
            }
            // It wheels straight out of the charge: nothing to blend.
            float k = s.action == GraveWarden.WHEEL ? 1 : Mth.clamp(s.age / BLEND, 0, 1);
            if (k < 1) play(s, s.last, s.lastAge + s.age, 1 - k, s.mounted || s.action == GraveWarden.COLLAPSE);
            play(s, s.action, s.age, k, s.mounted);
            if (s.action == GraveWarden.REAP) roll(scythe, edge(s.mounted ? REAP_EDGE : REAP_FOOT_EDGE, s.age) * (1 - returning(s, s.mounted, s.age)));
            else if (s.action == GraveWarden.THROW && !s.variant) roll(scythe, edge(THROW_EDGE, s.age));
        }

        /** How much of the reap has given way to the return. */
        private static float returning(State s, boolean mounted, float age) { return s.variant && !mounted ? Mth.clamp((age - RETURN_FROM) / RETURN_OVER, 0, 1) : 0; }

        /** How far the blade is turned at a moment, in radians: none before the first tick listed or after the last. */
        static float edge(float[] turns, float age) {
            for (int i = 2; i < turns.length; i += 2) {
                if (age >= turns[i] || age < turns[i - 2]) continue;
                return Mth.lerp((age - turns[i - 2]) / (turns[i] - turns[i - 2]), turns[i - 1], turns[i + 1]) * Mth.DEG_TO_RAD;
            }
            return 0;
        }

        /** Turns the scythe about its own pole, wherever that points: the pole itself doesn't move. */
        static void roll(ModelPart scythe, float angle) {
            if (angle == 0) return;
            Vector3f turned = new Quaternionf().rotationZYX(scythe.zRot, scythe.yRot, scythe.xRot).rotateY(angle).getEulerAnglesZYX(new Vector3f());
            scythe.setRotation(turned.x, turned.y, turned.z);
        }

        /** Every movement is a set of offsets from the same pose, so two at part strength make a blend. */
        private void play(State s, int action, float age, float weight, boolean mounted) {
            switch (action) {
                case GraveWarden.RIDE_IN, GraveWarden.CHARGE -> at(ride, age, weight);
                case GraveWarden.WHEEL -> {
                    setsOff(s, age, 14, weight);
                    at(wheel, age, weight);
                }
                case GraveWarden.PASS -> {
                    setsOff(s, age, 10, weight);
                    at(pass, age, weight);
                }
                case GraveWarden.GATHER -> {
                    at(onFoot, s.ageInTicks, weight);
                    at(gather, age, weight);
                }
                case GraveWarden.STUMBLE -> {
                    at(idle, s.ageInTicks, weight);
                    at(stumble, age, weight);
                }
                case GraveWarden.CHARGE_REAP -> {
                    at(ride, age, weight);
                    at(reapRide, age, weight);
                }
                case GraveWarden.REAR -> at(rear, age, weight);
                case GraveWarden.REAP -> {
                    float again = returning(s, mounted, age);
                    at(mounted ? reap : reapFoot, age, weight * (1 - again));
                    at(onFoot, s.ageInTicks, weight * again);
                    at(back, age, weight * again);
                }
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
                    at(s.variant ? wide : hurl, age, weight);
                }
                default -> waiting(s, weight, mounted);
            }
        }

        /** The horse stands, then goes, from the tick given. */
        private void setsOff(State s, float age, float from, float weight) {
            float going = Mth.smoothstep(Mth.clamp((age - from) / 4, 0, 1));
            at(idle, s.ageInTicks, weight * (1 - going));
            at(ride, age, weight * going);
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
        addLayer(new Slipped(this, context.bakeLayer(LAYER), context.bakeLayer(LAYER)));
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
                : warden.deathTime > 0 ? (GraveWarden.DEATH_TICKS - warden.deathTime - partial) / (s.mounted ? GraveWarden.DEATH_TICKS : LAST_FADE) : 1;
        s.variant = warden.variant();
        s.death = warden.deathTime > 0 && !s.mounted ? warden.deathTime + partial : -1;
        if (warden.deathTime > 0) state.hasRedOverlay = false;
        // The game turns it at once; it is seen being hauled round.
        if (s.action == GraveWarden.WHEEL)
            state.bodyRot += Mth.positiveModulo(warden.wheelFrom() - state.bodyRot, 360) * (1 - Mth.smoothstep(Mth.clamp((s.age - 1) / 10, 0, 1)));
        s.alpha = Mth.clamp(s.alpha, 0, 1);
        s.yaw = warden.getYRot(partial);
        AABB yard = warden.curtain();
        s.yard = yard == null ? null : yard.move(warden.getPosition(partial).reverse());
        // It rises with the Warden and goes with it.
        s.curtain = s.alpha * Mth.clamp((warden.tickCount + partial) / 40, 0, 1);
    }

    @Override
    public void submit(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, pose, collector, camera);
        State s = (State) state;
        if (s.action == GraveWarden.GATHER) WardenYard.crescent(pose, collector, s.yaw, s.age);
        if (s.yard != null) WardenYard.curtain(pose, collector, s.yard, s.ageInTicks, s.curtain);
    }

    /** Its curtain stands all round whoever is in the graveyard, wherever it is itself. */
    @Override
    public boolean shouldRender(GraveWarden warden, Frustum frustum, double x, double y, double z, float partial) {
        return warden.curtain() != null || super.shouldRender(warden, frustum, x, y, z, partial);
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

    /** The scythe out of its dying hand, going up by itself: it comes down again where the paths of the graveyard cross. */
    private static final class Slipped extends RenderLayer<LivingEntityRenderState, GraveWardenModel> {
        /** Blocks a tick, each tick. */
        private static final float RISE = 0.03f;
        private final Moves hand;
        private final ModelPart[] arm;
        private final ModelPart scythe;

        Slipped(GraveWardenRenderer renderer, ModelPart root, ModelPart spare) {
            super(renderer);
            hand = new Moves(root);
            var parts = root.createPartLookup();
            arm = java.util.stream.Stream.of("mount", "rider", "waist", "body", "shoulder", "leftSleeve", "scythe").map(parts::apply).toArray(ModelPart[]::new);
            scythe = spare.createPartLookup().apply("scythe");
            scythe.setPos(0, 0, 0);
            scythe.setRotation(0, 0, 0);
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
            State s = (State) state;
            float up = s.death - SLIPS;
            if (up < 0 || !s.armed || state.isInvisible) return;
            // Where the hand let go of it.
            float now = s.death;
            s.death = SLIPS;
            hand.setupAnim(s);
            s.death = now;
            pose.pushPose();
            pose.translate(0, -up * up * RISE, 0);
            for (ModelPart part : arm) part.translateAndRotate(pose);
            collector.submitModelPart(scythe, pose, RenderTypes.entityCutout(SKIN), light, OverlayTexture.NO_OVERLAY, null);
            collector.order(1).submitModelPart(scythe, pose, RenderTypes.entityTranslucentEmissive(GLOW), light, OverlayTexture.NO_OVERLAY, null);
            pose.popPose();
        }
    }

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

    /** The same shrouded dead that walk Binah. */
    static final class Skeleton extends AbstractSkeletonRenderer<GraveSkeleton, SkeletonRenderState> {
        private static final ModelLayerLocation BODY = new ModelLayerLocation(DarkTorchMod.id("shrouded_skeleton"), "main");
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/binah/shrouded_skeleton.png");

        Skeleton(EntityRendererProvider.Context context) { super(context, BODY, ModelLayers.SKELETON_ARMOR); }

        @Override public Identifier getTextureLocation(SkeletonRenderState state) { return SKIN; }
        @Override public SkeletonRenderState createRenderState() { return new SkeletonRenderState(); }
    }
}
