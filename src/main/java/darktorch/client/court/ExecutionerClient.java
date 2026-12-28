package darktorch.client.court;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.client.ExecutionerAnimations;
import darktorch.client.ExecutionerModel;
import darktorch.court.Court;
import darktorch.court.Executioner;
import darktorch.court.Shackles;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * How the Executioner and the block's shackles look. What his axe will do lies on the floor first as its shadow, all black, because red is only ever Judgment.
 * His Judgment lines, his groove and the summons are {@link darktorch.court.FireMark}s.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ExecutionerClient {
    private ExecutionerClient() {}

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Court.EXECUTIONER.get(), Headsman::new);
        event.registerEntityRenderer(Court.SHACKLES.get(), ShacklesRenderer::new);
    }

    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/gevurah/executioner.png"), GLOW = DarkTorchMod.id("textures/entity/gevurah/executioner_glow.png");
    private static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("executioner"), "main");

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, ExecutionerModel::createBodyLayer);
    }

    static final class HeadsmanState extends LivingEntityRenderState {
        int action, last, swung, form;
        float age, lastAge, yaw, walk, walkTime, dying, lookYaw, lookPitch;
        boolean lit, doubled;
    }

    /** His movements, blended one into the next. */
    static final class Moves extends ExecutionerModel {
        /** Ticks: a blend, when he lets go of the axe as he kneels, and one stride's worth of his walk for the ground he covers. */
        private static final float BLEND = 3, LETS_GO = 12, STRIDE = 1.9f;
        /** What goes all the way round with him in his full turn: each hangs from the root by itself. */
        private static final String[] ROUND = {"trunk", "haft", "handLeft", "armLeft", "foreLeft", "footLeft", "thighLeft", "shinLeft", "handRight", "armRight", "foreRight", "footRight", "thighRight", "shinRight"};
        private final ModelPart[] round = new ModelPart[ROUND.length];
        private final ModelPart head, axe, edge, kindle, laid, burning;
        private final KeyframeAnimation enter, idle, walk, drag, chop, reap, rising, heel, summon, blood, step, block, kneel, wait, crumble, twice, turn;

        Moves(ModelPart root) {
            super(root);
            head = root.getChild("trunk").getChild("head");
            burning = head.getChild("burning");
            axe = root.getChild("haft").getChild("axe");
            edge = axe.getChild("edge");
            kindle = axe.getChild("kindle");
            laid = root.getChild("laid");
            enter = ExecutionerAnimations.ENTER.bake(root);
            idle = ExecutionerAnimations.IDLE.bake(root);
            walk = ExecutionerAnimations.WALK.bake(root);
            drag = ExecutionerAnimations.DRAG.bake(root);
            chop = ExecutionerAnimations.CHOP.bake(root);
            reap = ExecutionerAnimations.REAP.bake(root);
            rising = ExecutionerAnimations.RISING.bake(root);
            heel = ExecutionerAnimations.HEEL.bake(root);
            summon = ExecutionerAnimations.SUMMON.bake(root);
            blood = ExecutionerAnimations.BLOOD.bake(root);
            step = ExecutionerAnimations.STEP.bake(root);
            block = ExecutionerAnimations.BLOCK.bake(root);
            kneel = ExecutionerAnimations.KNEEL.bake(root);
            wait = ExecutionerAnimations.WAIT.bake(root);
            crumble = ExecutionerAnimations.CRUMBLE.bake(root);
            twice = ExecutionerAnimations.DOUBLE.bake(root);
            turn = ExecutionerAnimations.TURN.bake(root);
            for (int i = 0; i < round.length; i++) round[i] = root.getChild(ROUND[i]);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            resetPose();
            HeadsmanState s = (HeadsmanState) state;
            // A blow and what follows it are one movement. After it he is walking again, and the end of it runs out into his walk.
            float blend = s.action == Executioner.WALK && s.last == Executioner.SWUNG ? Math.max(BLEND, left(s.swung)) : BLEND;
            float k = one(s) ? 1 : Mth.clamp(s.age / blend, 0, 1), in = s.action == Executioner.SENTENCED ? 0 : Mth.clamp(s.dying / BLEND, 0, 1);
            k = k * k * (3 - 2 * k);
            play(s, s.last, s.lastAge + s.age, (1 - k) * (1 - in));
            play(s, s.action, s.age, k * (1 - in));
            // Killed some other way, he comes apart the same, without the wait.
            at(crumble, 20 + s.dying, in);
            boolean down = s.action == Executioner.KNEELING && s.age >= LETS_GO || s.action == Executioner.SENTENCED;
            axe.visible = !down;
            laid.visible = down;
            kindle.visible = s.action == Executioner.BLOODING;
            edge.visible = s.lit && !kindle.visible;
            burning.visible = s.form >= 3 && s.action != Executioner.KNEELING && s.action != Executioner.SENTENCED && s.dying <= 0;
            if (s.action == Executioner.WALK) {
                head.yRot += s.lookYaw * k * Mth.DEG_TO_RAD;
                head.xRot += s.lookPitch * k * Mth.DEG_TO_RAD;
            }
        }

        private static boolean one(HeadsmanState s) {
            return s.action == s.last || s.action == Executioner.STUCK || s.action == Executioner.REDOUBLE || s.action == Executioner.SWUNG || s.action == Executioner.BITTEN;
        }

        /** How long the end of a blow still runs once he is free to walk. */
        private static float left(int swing) {
            return switch (swing) {
                case Executioner.TURNING -> 18;
                case Executioner.REAP, Executioner.RISING -> 10;
                case Executioner.HEEL -> 6;
                default -> 4;
            };
        }

        private void play(HeadsmanState s, int action, float age, float weight) {
            if (weight <= 0) return;
            switch (action) {
                case Executioner.ENTERING -> at(enter, age, weight);
                case Executioner.CHOP -> at(chop, age, weight);
                // Both blows of a double, and the axe stuck after them, are one movement.
                case Executioner.DOUBLE -> at(twice, age, weight);
                case Executioner.REDOUBLE -> at(twice, age + Executioner.CHOP_WARN, weight);
                case Executioner.STUCK -> {
                    if (s.doubled) at(twice, age + Executioner.CHOP_WARN + Executioner.AGAIN, weight);
                    else at(chop, age + Executioner.CHOP_WARN, weight);
                }
                case Executioner.TURNING -> at(turn, age, weight);
                case Executioner.REAP -> at(reap, age, weight);
                case Executioner.RISING -> at(rising, age, weight);
                case Executioner.HEEL -> at(heel, age, weight);
                case Executioner.SUMMONING -> at(summon, age, weight);
                case Executioner.BLOODING -> at(blood, age, weight);
                case Executioner.STEPPING -> at(step, age, weight);
                case Executioner.RAISING -> at(block, age, weight);
                case Executioner.BITTEN -> at(block, age + Executioner.RAISE, weight);
                case Executioner.KNEELING -> {
                    if (age < Executioner.KNEEL) at(kneel, age, weight);
                    else at(wait, age - Executioner.KNEEL, weight);
                }
                case Executioner.SENTENCED -> at(crumble, age, weight);
                case Executioner.SWUNG -> {
                    switch (s.swung) {
                        case Executioner.REAP -> at(reap, age + Executioner.REAP_WARN, weight);
                        case Executioner.TURNING -> {
                            at(turn, age + Executioner.REAP_WARN, weight);
                            // He ends a whole turn on from where he began. Without this, fading into his walk would spin him all the way back.
                            for (ModelPart p : round) p.yRot += Mth.TWO_PI * weight;
                        }
                        case Executioner.RISING -> at(rising, age + Executioner.RISING_WARN, weight);
                        case Executioner.HEEL -> at(heel, age + Executioner.HEEL_WARN, weight);
                        case Executioner.SUMMONING -> at(summon, age + Executioner.SUMMON_WARN, weight);
                        default -> at(block, age + Executioner.RAISE, weight);
                    }
                }
                default -> {
                    at(idle, s.ageInTicks, weight * (1 - s.walk));
                    // The axe is off his shoulder and on the floor from the second form on.
                    at(s.form >= 2 ? drag : walk, s.walkTime, weight * s.walk);
                }
            }
        }

        private static void at(KeyframeAnimation a, float ticks, float weight) {
            if (weight > 0) a.apply((long) (ticks * 50), weight);
        }
    }

    static final class Headsman extends MobRenderer<Executioner, LivingEntityRenderState, ExecutionerModel> {
        Headsman(EntityRendererProvider.Context context) {
            super(context, new Moves(context.bakeLayer(LAYER)), 1.2f);
            addLayer(new RenderLayer<>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                    if (state.isInvisible) return;
                    collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(GLOW), light, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
                }
            });
        }

        @Override public Identifier getTextureLocation(LivingEntityRenderState state) { return SKIN; }
        @Override public LivingEntityRenderState createRenderState() { return new HeadsmanState(); }

        @Override
        public void extractRenderState(Executioner e, LivingEntityRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            HeadsmanState s = (HeadsmanState) state;
            s.action = e.action();
            s.last = e.lastAction();
            s.swung = e.swung();
            s.doubled = e.doubled();
            s.form = e.form();
            s.lit = e.lit();
            s.age = e.actionAge(partial);
            s.lastAge = e.lastActionAge();
            s.yaw = e.getYRot(partial);
            s.walk = Mth.clamp(state.walkAnimationSpeed * 2, 0, 1);
            s.walkTime = state.walkAnimationPos * Moves.STRIDE;
            // He falls as his own movement has it, and doesn't stay red while he does.
            s.dying = state.deathTime;
            state.deathTime = 0;
            state.hasRedOverlay = e.hurtTime > 0;
            s.lookYaw = s.lookPitch = 0;
            Player near = e.level().getNearestPlayer(e, 24);
            if (near == null) return;
            Vec3 to = near.getEyePosition(partial).subtract(e.getPosition(partial).add(0, 4.4, 0));
            float yaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90;
            s.lookYaw = Mth.clamp(Mth.wrapDegrees(yaw - s.yaw), -40, 40) * 0.8f;
            s.lookPitch = Mth.clamp((float) (-Mth.atan2(to.y, to.horizontalDistance()) * Mth.RAD_TO_DEG), -10, 40) * 0.6f;
        }

        @Override
        public void submit(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(state, pose, collector, camera);
            HeadsmanState s = (HeadsmanState) state;
            warn(s, pose, collector);
        }

        /** What lies on the floor in front of him has to be seen with him out of sight. */
        @Override
        protected AABB getBoundingBoxForCulling(Executioner e, float partial) {
            return super.getBoundingBoxForCulling(e, partial).inflate(Executioner.CHOP_REACH);
        }
    }

    // ---- The shadow of his axe ----

    private static final Identifier AXE = FireMarkClient.skin("axe_shadow"), CUT = FireMarkClient.skin("rising_shadow"), SWEEP = FireMarkClient.skin("reap_shadow");
    private static final float LIFT = 0.05f;
    private static final int ARC = 24;

    /** Faint when he starts and black as it falls. */
    private static float near(float age, int warn) {
        float t = Math.clamp(age / warn, 0, 1);
        return Math.min(1, age / 3) * (0.5f + 0.5f * t * t);
    }

    private static void warn(HeadsmanState s, PoseStack pose, SubmitNodeCollector collector) {
        Vec3 f = Vec3.directionFromRotation(0, s.yaw);
        switch (s.action) {
            case Executioner.CHOP -> strip(pose, collector, AXE, f, (float) Executioner.CHOP_REACH, 1, near(s.age, Executioner.CHOP_WARN));
            // The double's first shadow is 5 long, not 7; the second is the full chop's.
            case Executioner.DOUBLE -> strip(pose, collector, AXE, f, (float) Executioner.DOUBLE_REACH, 1, near(s.age, Executioner.CHOP_WARN));
            case Executioner.REDOUBLE -> strip(pose, collector, AXE, f, (float) Executioner.CHOP_REACH, 1, near(s.age, Executioner.AGAIN));
            case Executioner.TURNING -> {
                // The whole ring; behind him it reaches in to his legs.
                float alpha = near(s.age, Executioner.REAP_WARN), out = (float) Executioner.REAP_REACH;
                collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(SWEEP), (p, to) -> {
                    for (int k = 0; k < 2 * ARC; k++) {
                        float u0 = (float) k / (2 * ARC), u1 = (k + 1f) / (2 * ARC);
                        Vec3 a = f.yRot((u0 - 0.5f) * 2 * Mth.PI), b = f.yRot((u1 - 0.5f) * 2 * Mth.PI);
                        float in = Math.abs(u0 - 0.5f) < 0.25f ? (float) Executioner.REAP_INSIDE : 0.3f;
                        FireMarkClient.corner(p, to, (float) a.x * out, LIFT, (float) a.z * out, u0, 0, alpha);
                        FireMarkClient.corner(p, to, (float) a.x * in, LIFT, (float) a.z * in, u0, 1, alpha);
                        FireMarkClient.corner(p, to, (float) b.x * in, LIFT, (float) b.z * in, u1, 1, alpha);
                        FireMarkClient.corner(p, to, (float) b.x * out, LIFT, (float) b.z * out, u1, 0, alpha);
                    }
                });
            }
            case Executioner.RISING -> strip(pose, collector, CUT, f, (float) Executioner.RISING_REACH, 0.8f, near(s.age, Executioner.RISING_WARN));
            // Where it is stuck, the floor is split.
            case Executioner.STUCK -> strip(pose, collector, FireMarkClient.CRACK, f, (float) Executioner.CHOP_REACH, 1, Math.clamp((Executioner.STUCK_FOR - s.age) / 8, 0, 1));
            case Executioner.REAP -> {
                float alpha = near(s.age, Executioner.REAP_WARN), in = (float) Executioner.REAP_INSIDE, out = (float) Executioner.REAP_REACH;
                collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(SWEEP), (p, to) -> {
                    // From his right hand round to his left, as it swings.
                    for (int k = 0; k < ARC; k++) {
                        float u0 = (float) k / ARC, u1 = (k + 1f) / ARC;
                        Vec3 a = f.yRot((u0 - 0.5f) * Mth.PI), b = f.yRot((u1 - 0.5f) * Mth.PI);
                        FireMarkClient.corner(p, to, (float) a.x * out, LIFT, (float) a.z * out, u0, 0, alpha);
                        FireMarkClient.corner(p, to, (float) a.x * in, LIFT, (float) a.z * in, u0, 1, alpha);
                        FireMarkClient.corner(p, to, (float) b.x * in, LIFT, (float) b.z * in, u1, 1, alpha);
                        FireMarkClient.corner(p, to, (float) b.x * out, LIFT, (float) b.z * out, u1, 0, alpha);
                    }
                });
            }
            default -> {}
        }
    }

    private static void strip(PoseStack pose, SubmitNodeCollector collector, Identifier skin, Vec3 way, float length, float half, float alpha) {
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(skin), (p, out) -> FireMarkClient.strip(p, out, way, 0, length, half, LIFT, 0, 1, alpha));
    }

    // ---- The chains on the block ----

    static final class ShacklesState extends EntityRenderState {
        int taut;
        final boolean[] broken = new boolean[Shackles.LINKS];
        /** From the ring to whoever is held. */
        Vec3 to = new Vec3(0, 0, 1);
    }

    /** Four chains across the top of the block to whoever is pinned against it. The taut one strains, and is red: that is the one to strike. */
    static final class ShacklesRenderer extends EntityRenderer<Shackles, ShacklesState> {
        private final BailiffClient.Part link;

        ShacklesRenderer(EntityRendererProvider.Context context) {
            super(context);
            link = new BailiffClient.Part(context.bakeLayer(BailiffClient.LAYER).getChild("link"));
        }

        @Override public ShacklesState createRenderState() { return new ShacklesState(); }

        @Override
        public void extractRenderState(Shackles e, ShacklesState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.taut = e.taut();
            for (int k = 0; k < Shackles.LINKS; k++) s.broken[k] = e.broken(k);
            Player held = e.level().getNearestPlayer(e, 3);
            if (held != null) {
                Vec3 to = held.getPosition(partial).subtract(e.getPosition(partial)).multiply(1, 0, 1);
                if (to.lengthSqr() > 0.01) s.to = to.normalize();
            }
        }

        @Override
        public void submit(ShacklesState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            Vec3 side = new Vec3(s.to.z, 0, -s.to.x);
            for (int k = 0; k < Shackles.LINKS; k++) {
                double across = (k - 1.5) * 0.26;
                Vec3 ring = side.scale(across).add(s.to.scale(-0.4)).add(0, 0.05, 0), edge = side.scale(across * 1.15).add(s.to.scale(0.45)).add(0, 0.06, 0);
                link.hot = 0;
                if (s.broken[k]) {
                    chain(s, pose, collector, ring, ring.lerp(edge, 0.3));
                } else if (k == s.taut) {
                    float shake = Mth.sin(s.ageInTicks * 2.6f) * 0.02f;
                    link.hot = 0.65f + 0.35f * Mth.sin(s.ageInTicks * 0.8f);
                    chain(s, pose, collector, ring, side.scale(across * 1.3 + shake).add(s.to.scale(0.6)).add(0, 0.2 + shake, 0));
                } else {
                    chain(s, pose, collector, ring, edge);
                    chain(s, pose, collector, edge, side.scale(across * 1.3).add(s.to.scale(0.62)).add(0, -0.35, 0));
                }
            }
        }

        private void chain(ShacklesState s, PoseStack pose, SubmitNodeCollector collector, Vec3 from, Vec3 to) {
            BailiffClient.links(s, pose, collector, s.lightCoords, link, from, to);
        }
    }
}
