package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.LiftOphan;
import darktorch.client.LiftOphanAnimations;
import darktorch.client.LiftOphanLight;
import darktorch.client.LiftOphanModel;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The Lift Ophan: always turning, sinking a little under whoever it catches, with its eye on them. */
final class LiftOphanRenderer extends MobRenderer<LiftOphan, LiftOphanRenderer.State, LiftOphanRenderer.Body> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("lift_ophan"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/chokmah/lift_ophan.png"), GLOW = DarkTorchMod.id("textures/entity/chokmah/lift_ophan_glow.png");
    /** How far its eye turns in its socket. */
    private static final float LOOKS = 25 * Mth.DEG_TO_RAD;

    static final class State extends LivingEntityRenderState {
        /** How long it has been holding somebody and how long it has been dying, in ticks, or -1. */
        float holding = -1, dying = -1;
        /** How its eye is turned. */
        float lookX, lookZ;
    }

    static final class Body extends LiftOphanModel {
        private final KeyframeAnimation idle, hold, death;
        private final ModelPart wheel, eye;

        Body(ModelPart root) {
            super(root);
            idle = LiftOphanAnimations.IDLE.bake(root);
            hold = LiftOphanAnimations.HOLD.bake(root);
            death = LiftOphanAnimations.DEATH.bake(root);
            wheel = root.getChild("ophan").getChild("wheel");
            eye = root.getChild("ophan").getChild("eye");
        }

        private void idle(float age) {
            idle.apply((long) (age * 50) % (long) (LiftOphanAnimations.IDLE.lengthInSeconds() * 1000), 1);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof State s)) return;
            if (s.dying >= 0) {
                // It dies as it had turned, not back at the start of its turn.
                idle(s.ageInTicks - s.dying);
                float turned = wheel.yRot;
                resetPose();
                death.apply((long) (s.dying * 50), 1);
                wheel.yRot += turned;
                return;
            }
            idle(s.ageInTicks);
            if (s.holding >= 0) hold.apply((long) (s.holding * 50), 1);
            eye.xRot += s.lookX;
            eye.zRot += s.lookZ;
        }
    }

    LiftOphanRenderer(EntityRendererProvider.Context context) {
        super(context, new Body(context.bakeLayer(LAYER)), 0);
        addLayer(NetzachRenderers.glow(this, s -> GLOW));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(LiftOphan e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        if (e.holding() && e.holdingSince < 0) e.holdingSince = e.tickCount;
        if (!e.holding()) e.holdingSince = -1;
        s.holding = e.holding() ? e.tickCount - e.holdingSince + partial : -1;
        s.dying = e.deathTime > 0 ? e.deathTime + partial - 1 : -1;
        s.deathTime = 0;
        s.hasRedOverlay = e.hurtTime > 0;
        s.lookX = s.lookZ = 0;
        Player held = e.holding() ? e.level().getNearestPlayer(e, 14) : null;
        if (held == null) return;
        // From the eye to theirs, turned into the model's own space, where up is down.
        Vec3 to = held.getEyePosition(partial).subtract(s.x, s.y + 0.75, s.z).yRot((s.bodyRot - 180) * Mth.DEG_TO_RAD);
        double up = Math.max(0.5, to.y);
        float much = Math.min(1, Math.min(s.holding, LiftOphan.HOLDS - s.holding) / 10);
        s.lookX = Mth.clamp((float) -Math.atan2(to.z, up), -LOOKS, LOOKS) * much;
        s.lookZ = Mth.clamp((float) -Math.atan2(to.x, up), -LOOKS, LOOKS) * much;
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(s, pose, collector, camera);
        if (s.dying < 0) LiftOphanLight.submit(pose, collector, camera, s.x, s.y, s.z, s.bodyRot, LiftOphanLight.idle(s.ageInTicks));
    }

    @Override
    protected AABB getBoundingBoxForCulling(LiftOphan e, float partial) {
        return super.getBoundingBoxForCulling(e, partial).inflate(5);
    }

    @Override
    public Identifier getTextureLocation(State s) {
        return SKIN;
    }
}
