package darktorch.client.court;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.BailiffAnimations;
import darktorch.client.BailiffModel;
import darktorch.court.Bailiff;
import darktorch.court.BailiffHook;
import darktorch.court.Court;
import darktorch.court.Stake;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Vector3f;

/** How the Bailiff, his iron hand and his stake look, and the chain held on the prisoner's own client. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class BailiffClient {
    private BailiffClient() {}

    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("bailiff"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/gevurah/bailiff.png"), GLOW = DarkTorchMod.id("textures/entity/gevurah/bailiff_glow.png");

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, BailiffModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Court.BAILIFF.get(), Officer::new);
        event.registerEntityRenderer(Court.HOOK.get(), HookRenderer::new);
        event.registerEntityRenderer(Court.STAKE.get(), StakeRenderer::new);
    }

    /** The chain holds you here too, so it doesn't jitter: the server's correction then never comes. */
    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.isPaused()) return;
        Stake s = Stake.holding(mc.level, mc.player);
        if (s != null) s.hold(mc.player, s.length(), false);
    }

    // ---- His parts, drawn on their own ----

    /** One part of his model by itself, standing where it is put. */
    static final class Part extends EntityModel<EntityRenderState> {
        /** How red it glows, from 0 to 1, when it is drawn next. */
        float hot;

        Part(ModelPart part) {
            super(part, RenderTypes::entityCutout);
            part.setInitialPose(PartPose.ZERO);
        }

        void draw(EntityRenderState s, PoseStack pose, SubmitNodeCollector collector, int light) {
            collector.submitModel(this, s, pose, renderType(SKIN), light, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            collector.order(1).submitModel(this, s, pose, RenderTypes.entityTranslucentEmissive(GLOW), light, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            if (hot > 0) collector.order(1).submitModel(this, s, pose, RenderTypes.entityTranslucentEmissive(SKIN), light, OverlayTexture.NO_OVERLAY, (int) (hot * 255) << 24 | 0xFF4818, null, s.outlineColor);
        }
    }

    private static ModelPart hand(ModelPart root) {
        return arm(root).getChild("swivel").getChild("tether").getChild("hand");
    }

    /** The iron socket his arm ends in. */
    private static ModelPart arm(ModelPart root) {
        return root.getChild("hips").getChild("torso").getChild("leftArm").getChild("leftFore").getChild("socket");
    }

    /** Turns the pose so that up is along this direction. */
    private static void along(PoseStack pose, Vec3 dir) {
        pose.rotate(Axis.YP, (float) Math.atan2(dir.x, dir.z));
        pose.rotate(Axis.XP, (float) Math.acos(Mth.clamp(dir.y, -1, 1)));
    }

    private static final float LINK = 0.27f;

    /** Real links from one point to another (both relative to the pose), each turned a quarter from the last. */
    static void links(EntityRenderState s, PoseStack pose, SubmitNodeCollector collector, int light, Part link, Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        double len = d.length();
        if (len < 0.05) return;
        int n = (int) Math.ceil(len / LINK);
        for (int i = 0; i < n; i++) {
            Vec3 at = from.add(d.scale((i + 0.5) / n));
            pose.pushPose();
            pose.translate(at.x, at.y, at.z);
            along(pose, d.scale(1 / len));
            pose.rotate(Axis.YP, i % 2 == 0 ? 0 : Mth.HALF_PI);
            link.draw(s, pose, collector, light);
            pose.popPose();
        }
    }

    // ---- The Bailiff ----

    static final class OfficerState extends LivingEntityRenderState {
        int action, last;
        float age, lastAge, walk, walkTime, struck, dying;
        boolean bare;
        Vec3 held;
    }

    /** His movements, blended one into the next. */
    static final class Moves extends BailiffModel {
        /** Ticks: a blend; how long he takes to get up from the stake; and one stride's worth of his walk, for the ground he covers. */
        private static final float BLEND = 3, RISE = 6, HAULED = 26 - Bailiff.HAUL_WARN, STRIDE = 1.67f;
        private final ModelPart root, tether, mask, post;
        private final KeyframeAnimation idle, walk, hurl, drag, haul, stake, cudgel, flinch, death;

        Moves(ModelPart root) {
            super(root);
            this.root = root;
            tether = arm(root).getChild("swivel").getChild("tether");
            mask = root.getChild("hips").getChild("torso").getChild("mask");
            post = root.getChild("stake");
            root.getChild("link").visible = false;
            idle = BailiffAnimations.IDLE.bake(root);
            walk = BailiffAnimations.WALK.bake(root);
            hurl = BailiffAnimations.THROW.bake(root);
            drag = BailiffAnimations.DRAG.bake(root);
            haul = BailiffAnimations.HAUL.bake(root);
            stake = BailiffAnimations.STAKE.bake(root);
            cudgel = BailiffAnimations.CUDGEL.bake(root);
            flinch = BailiffAnimations.FLINCH.bake(root);
            death = BailiffAnimations.DEATH.bake(root);
        }

        /** Whether his iron hand is off its chain: flying, holding someone, or nailed to a stake. */
        static boolean gone(OfficerState s) {
            return s.bare || s.action == Bailiff.THROWN || s.action == Bailiff.DRAGGING || s.action == Bailiff.KNEELING;
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            resetPose();
            OfficerState s = (OfficerState) state;
            int now = s.action, last = s.last;
            float age = s.age, lastAge = s.lastAge + s.age;
            // He gets up from the stake, and lets the chain go after a haul, before he walks again.
            float ends = last == Bailiff.KNEELING ? RISE : last == Bailiff.HAULING ? HAULED : 0;
            if (now == Bailiff.WALK && ends > 0) {
                if (age < ends) {
                    now = last;
                    age = lastAge;
                } else age -= ends;
            }
            // The throw is one movement from the whirl to the reach after it, and so is the blow of the cudgel.
            float in = Mth.clamp(s.dying / BLEND, 0, 1), k = now == last || last == Bailiff.WHIRLING && now == Bailiff.THROWN || last == Bailiff.HALTING && now == Bailiff.SWINGING ? 1 : Mth.clamp(age / BLEND, 0, 1);
            play(s, last, lastAge, (1 - k) * (1 - in));
            play(s, now, age, k * (1 - in));
            at(death, s.dying, in);
            if (s.dying <= 0) {
                if (s.struck > 0) at(flinch, s.struck, 1);
                mask.yRot += s.yRot * Mth.DEG_TO_RAD * 0.7f;
                mask.xRot += s.xRot * Mth.DEG_TO_RAD * 0.7f;
            }
            tether.visible = !gone(s);
            // He holds it for the blow; after that it is a thing of its own in the ground.
            post.visible = s.action == Bailiff.KNEELING;
        }

        private void play(OfficerState s, int action, float age, float weight) {
            switch (action) {
                case Bailiff.WHIRLING -> at(hurl, age, weight);
                case Bailiff.THROWN -> at(hurl, age + Bailiff.WHIRL, weight);
                case Bailiff.DRAGGING -> at(drag, s.ageInTicks, weight);
                case Bailiff.HAULING -> at(haul, age, weight);
                case Bailiff.KNEELING -> at(stake, age, weight);
                case Bailiff.HALTING -> at(cudgel, age, weight);
                case Bailiff.SWINGING -> at(cudgel, age + Bailiff.HALT, weight);
                default -> {
                    at(idle, s.ageInTicks, weight * (1 - s.walk));
                    at(walk, s.walkTime, weight * s.walk);
                }
            }
        }

        private static void at(KeyframeAnimation a, float ticks, float weight) {
            if (weight > 0) a.apply((long) (ticks * 50), weight);
        }

        /** Where his arm ends just now, from his feet, so that the chain leaves it and not the air beside it. */
        Vec3 socket(OfficerState s) {
            setupAnim(s);
            PoseStack at = new PoseStack();
            at.rotate(Axis.YP, (180 - s.bodyRot) * Mth.DEG_TO_RAD);
            at.scale(-1, -1, 1);
            at.translate(0, -1.501f, 0);
            for (ModelPart p = root; p != null; p = next(p)) p.translateAndRotate(at);
            Vector3f v = at.last().pose().transformPosition(0, 0.1f, 0, new Vector3f());
            return new Vec3(v.x, v.y, v.z);
        }

        private static ModelPart next(ModelPart p) {
            for (String c : new String[] {"hips", "torso", "leftArm", "leftFore", "socket"}) if (p.hasChild(c)) return p.getChild(c);
            return null;
        }
    }

    static final class Officer extends MobRenderer<Bailiff, LivingEntityRenderState, BailiffModel> {
        private final Part link;

        Officer(EntityRendererProvider.Context context) {
            super(context, new Moves(context.bakeLayer(LAYER)), 0.5f);
            link = new Part(context.bakeLayer(LAYER).getChild("link"));
            addLayer(new RenderLayer<>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                    if (state.isInvisible) return;
                    collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(GLOW), light, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
                }
            });
        }

        @Override public Identifier getTextureLocation(LivingEntityRenderState state) { return SKIN; }
        @Override public LivingEntityRenderState createRenderState() { return new OfficerState(); }

        @Override
        public void extractRenderState(Bailiff b, LivingEntityRenderState state, float partial) {
            super.extractRenderState(b, state, partial);
            OfficerState s = (OfficerState) state;
            s.action = b.action();
            s.last = b.lastAction();
            s.age = b.actionAge(partial);
            s.lastAge = b.lastActionAge();
            s.bare = b.bare();
            s.walk = Mth.clamp(state.walkAnimationSpeed * 2, 0, 1);
            s.walkTime = state.walkAnimationPos * Moves.STRIDE;
            s.struck = b.hurtTime > 0 ? 10 - b.hurtTime + partial : 0;
            // He falls as his own movement has it, and doesn't stay red while he does.
            s.dying = state.deathTime;
            state.deathTime = 0;
            state.hasRedOverlay = b.hurtTime > 0;
            Entity held = b.isAlive() ? b.held() : null;
            s.held = held == null ? null : held.getPosition(partial).add(0, held.getBbHeight() * 0.5, 0).subtract(b.getPosition(partial));
        }

        @Override
        public void submit(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(state, pose, collector, camera);
            OfficerState s = (OfficerState) state;
            if (s.held != null) links(s, pose, collector, s.lightCoords, link, ((Moves) model).socket(s), s.held);
        }

        @Override
        public boolean shouldRender(Bailiff b, Frustum frustum, double x, double y, double z, float partial) {
            return b.held() != null || super.shouldRender(b, frustum, x, y, z, partial);
        }

        @Override protected AABB getBoundingBoxForCulling(Bailiff b, float partial) { return super.getBoundingBoxForCulling(b, partial).inflate(1.5); }
    }

    // ---- The iron hand, flying ----

    static final class HookState extends EntityRenderState {
        Vec3 from, way = new Vec3(0, 0, 1);
    }

    static final class HookRenderer extends EntityRenderer<BailiffHook, HookState> {
        private final Part hand, link;

        HookRenderer(EntityRendererProvider.Context context) {
            super(context);
            hand = new Part(hand(context.bakeLayer(LAYER)));
            link = new Part(context.bakeLayer(LAYER).getChild("link"));
        }

        @Override public HookState createRenderState() { return new HookState(); }

        @Override
        public void extractRenderState(BailiffHook hook, HookState s, float partial) {
            super.extractRenderState(hook, s, partial);
            if (hook.getDeltaMovement().lengthSqr() > 1e-4) s.way = hook.getDeltaMovement().normalize();
            // His arm is out straight after it.
            s.from = hook.getOwner() instanceof Bailiff b ? b.hand().add(s.way.scale(0.8)).subtract(hook.getPosition(partial)) : null;
        }

        @Override
        public void submit(HookState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            pose.pushPose();
            pose.translate(0, 0.15, 0);
            pose.rotate(Axis.YP, (float) Math.atan2(s.way.x, s.way.z) + Mth.PI);
            pose.rotate(Axis.XP, (float) Math.asin(Mth.clamp(s.way.y, -1, 1)));
            pose.scale(-1, -1, 1);
            hand.draw(s, pose, collector, s.lightCoords);
            pose.popPose();
            if (s.from != null && s.from.dot(s.way) < 0) links(s, pose, collector, s.lightCoords, link, s.from, new Vec3(0, 0.15, 0));
        }

        @Override public boolean shouldRender(BailiffHook hook, Frustum frustum, double x, double y, double z, float partial) { return true; }
    }

    // ---- The stake ----

    static final class StakeState extends EntityRenderState {
        Vec3 to;
        float turn;
    }

    static final class StakeRenderer extends EntityRenderer<Stake, StakeState> {
        private final Part stake, link;

        StakeRenderer(EntityRendererProvider.Context context) {
            super(context);
            stake = new Part(context.bakeLayer(LAYER).getChild("stake"));
            link = new Part(context.bakeLayer(LAYER).getChild("link"));
        }

        @Override public StakeState createRenderState() { return new StakeState(); }

        @Override
        public void extractRenderState(Stake e, StakeState s, float partial) {
            super.extractRenderState(e, s, partial);
            Entity p = e.prisoner();
            s.to = p == null ? null : p.getPosition(partial).add(0, p.getBbHeight() * 0.5, 0).subtract(e.getPosition(partial));
            s.turn = e.getYRot();
        }

        @Override
        public void submit(StakeState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            pose.pushPose();
            pose.rotate(Axis.YP, (180 - s.turn) * Mth.DEG_TO_RAD);
            pose.scale(-1, -1, 1);
            stake.draw(s, pose, collector, s.lightCoords);
            pose.popPose();
            if (s.to != null) links(s, pose, collector, s.lightCoords, link, new Vec3(0, 0.62, 0), s.to);
        }

        @Override
        public boolean shouldRender(Stake stake, Frustum frustum, double x, double y, double z, float partial) {
            return true;
        }

        @Override
        protected AABB getBoundingBoxForCulling(Stake stake, float partial) {
            return super.getBoundingBoxForCulling(stake, partial).inflate(Stake.LONGEST);
        }
    }
}
