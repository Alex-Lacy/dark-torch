package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.NetzachMobs;
import darktorch.client.BlossomSkullAnimations;
import darktorch.client.BlossomSkullModel;
import darktorch.client.BrambleAnimations;
import darktorch.client.BrambleModel;
import darktorch.client.HollowAnimations;
import darktorch.client.HollowModel;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Netzach's walking dead: the Hollow, the Blossom Skull, and the briars on anything shaped like a person that has got up again. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class GardenDead {
    private GardenDead() {}

    private static final ModelLayerLocation HOLLOW = layer("hollow"), BLOSSOM = layer("blossom_skull"), BRAMBLE = layer("risen_bramble");
    /** The parts briars hang from. The body is the second. */
    private static final String[] LIMBS = {"head", "body", "right_arm", "left_arm", "right_leg", "left_leg"};

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(DarkTorchMod.id(name), "main");
    }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HOLLOW, HollowModel::createBodyLayer);
        event.registerLayerDefinition(BLOSSOM, BlossomSkullModel::createBodyLayer);
        event.registerLayerDefinition(BRAMBLE, BrambleModel::createBodyLayer);
    }

    // ---- The two that were made for the garden ----

    static final class DeadState extends ArmedEntityRenderState {
        /** How far into its blow or its shot it is, in milliseconds, or less than 0. */
        long striking = -1, habit = -1;
    }

    /** What the two have in common: how they stand, walk and strike, and what hangs from their hands. */
    private abstract static class Dead<T extends Mob, M extends EntityModel<? super DeadState> & ArmedModel<DeadState>> extends MobRenderer<T, DeadState, M> {
        private final Identifier skin, glow;
        private final ItemModelResolver items;
        /** When each one now drawn last struck or let go, in ticks of its life. */
        private final Map<T, Float> struck = new WeakHashMap<>();

        Dead(EntityRendererProvider.Context context, M model, String name) {
            super(context, model, 0.5f);
            skin = NetzachRenderers.skin(name);
            glow = NetzachRenderers.skin(name + "_glow");
            items = context.getItemModelResolver();
            addLayer(new RenderLayer<>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, DeadState state, float yRot, float xRot) {
                    // Whatever lights the eyes is out while it lies there.
                    if (!state.isInvisible && state.deathTime <= 0) collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(glow), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                    hold(state, state.rightHandItemState, HumanoidArm.RIGHT, pose, collector, light);
                    hold(state, state.leftHandItemState, HumanoidArm.LEFT, pose, collector, light);
                }
            });
        }

        /** As vanilla's own layer does, which won't take these models. */
        private void hold(DeadState state, ItemStackRenderState item, HumanoidArm arm, PoseStack pose, SubmitNodeCollector collector, int light) {
            if (item.isEmpty()) return;
            pose.pushPose();
            model.translateToHand(state, arm, pose);
            pose.rotateDegrees(Axis.XP, -90);
            pose.rotateDegrees(Axis.YP, 180);
            pose.translate((arm == HumanoidArm.LEFT ? -1 : 1) / 16f, 2 / 16f, -10 / 16f);
            item.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            pose.popPose();
        }

        @Override
        public DeadState createRenderState() {
            return new DeadState();
        }

        @Override
        public void extractRenderState(T e, DeadState state, float partial) {
            super.extractRenderState(e, state, partial);
            ArmedEntityRenderState.extractArmedEntityRenderState(e, state, items, partial);
            state.striking = striking(e, state, partial);
            state.habit = Ends.habit(e, state, state.walkAnimationSpeed < 0.05f && !state.isBaby);
        }

        abstract long striking(T e, DeadState state, float partial);

        void strikes(T e, float at) {
            struck.put(e, at);
        }

        /** Milliseconds since it last did. */
        long since(T e, DeadState state) {
            Float at = struck.get(e);
            return at == null || state.ageInTicks < at ? Long.MAX_VALUE : (long) ((state.ageInTicks - at) * 50);
        }

        @Override
        protected void scale(DeadState state, PoseStack pose) {
            if (state.isBaby) pose.scale(0.5f, 0.5f, 0.5f);
        }

        @Override
        public Identifier getTextureLocation(DeadState state) {
            return skin;
        }
    }

    private static void move(DeadState s, KeyframeAnimation idle, KeyframeAnimation move, KeyframeAnimation strike, Ends.Habit habit, ModelPart head) {
        if (s.deathTime > 0) return;
        long now = (long) (s.ageInTicks * 50);
        float going = Mth.clamp(s.walkAnimationSpeed * 1.6f, 0, 1);
        if (s.striking >= 0) strike.apply(s.striking, 1);
        else {
            idle.apply(now, (1 - going) * habit.rests(s.habit));
            move.apply(now, going);
        }
        head.yRot += Mth.clamp(s.yRot, -60, 60) * Mth.DEG_TO_RAD * 0.8f;
        head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.6f;
    }

    private static final class HollowBody extends HollowModel implements ArmedModel<DeadState> {
        private final KeyframeAnimation idle, move, strike;
        private final Ends.Habit habit;
        private final ModelPart body;

        HollowBody(ModelPart root) {
            super(root);
            habit = new Ends.Habit(root, HollowAnimations.FIDGET);
            idle = HollowAnimations.IDLE.bake(root);
            move = HollowAnimations.MOVE.bake(root);
            strike = HollowAnimations.STRIKE.bake(root);
            body = root.getChild("body");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (state instanceof DeadState s) move(s, idle, move, strike, habit, body.getChild("head"));
        }

        @Override
        public void translateToHand(DeadState state, HumanoidArm arm, PoseStack pose) {
            String side = arm == HumanoidArm.RIGHT ? "right" : "left";
            ModelPart upper = body.getChild(side + "_arm"), hand = upper.getChild(side + "Hand");
            body.translateAndRotate(pose);
            upper.translateAndRotate(pose);
            hand.translateAndRotate(pose);
            pose.translate(0, -5 / 16f, 0);
        }
    }

    private static final class BlossomBody extends BlossomSkullModel implements ArmedModel<DeadState> {
        private final KeyframeAnimation idle, move, strike;
        private final Ends.Habit habit;
        private final ModelPart body;

        BlossomBody(ModelPart root) {
            super(root);
            habit = new Ends.Habit(root, BlossomSkullAnimations.FIDGET);
            idle = BlossomSkullAnimations.IDLE.bake(root);
            move = BlossomSkullAnimations.MOVE.bake(root);
            strike = BlossomSkullAnimations.STRIKE.bake(root);
            body = root.getChild("body");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (state instanceof DeadState s) move(s, idle, move, strike, habit, body.getChild("head"));
        }

        @Override
        public void translateToHand(DeadState state, HumanoidArm arm, PoseStack pose) {
            boolean right = arm == HumanoidArm.RIGHT;
            body.translateAndRotate(pose);
            body.getChild(right ? "right_arm" : "left_arm").translateAndRotate(pose);
            // Its arms are as thin as a skeleton's.
            pose.translate(right ? 1 / 16f : -1 / 16f, 0, 0);
        }
    }

    static final class Hollow extends Dead<NetzachMobs.Hollow, HollowBody> {
        /** Its blow lands as its arm starts to swing, so most of the wind-up is left out. */
        private static final int LATE = 190, LASTS = 940;
        private final Map<NetzachMobs.Hollow, Float> swung = new WeakHashMap<>();

        Hollow(EntityRendererProvider.Context context) {
            super(context, new HollowBody(context.bakeLayer(HOLLOW)), "hollow");
        }

        @Override
        long striking(NetzachMobs.Hollow e, DeadState state, float partial) {
            float swing = e.isSwinging() ? state.swingAnimation : 0;
            if (e.isSwinging() && swing < swung.getOrDefault(e, 1f)) strikes(e, state.ageInTicks);
            swung.put(e, e.isSwinging() ? swing : 1);
            long since = since(e, state);
            return since < LASTS - LATE ? since + LATE : -1;
        }
    }

    static final class BlossomSkull extends Dead<NetzachMobs.BlossomSkull, BlossomBody> {
        /** When the arrow goes, and when the arms are down again. */
        private static final int LOOSES = 1000, LASTS = 1380;
        private final Map<NetzachMobs.BlossomSkull, Float> drawn = new WeakHashMap<>();

        BlossomSkull(EntityRendererProvider.Context context) {
            super(context, new BlossomBody(context.bakeLayer(BLOSSOM)), "blossom_skull");
        }

        @Override
        long striking(NetzachMobs.BlossomSkull e, DeadState state, float partial) {
            if (e.isUsingItem()) {
                float drawing = e.getTicksUsingItem(partial);
                drawn.put(e, drawing);
                return Math.min((long) (drawing * 50), LOOSES - 20);
            }
            Float was = drawn.remove(e);
            if (was != null && was > 15) strikes(e, state.ageInTicks);
            long since = since(e, state);
            return since < LASTS - LOOSES ? since + LOOSES : -1;
        }
    }

    // ---- What grows on the ones that got up ----

    /** Whether it's shaped for {@link Overgrown} briars, which a child is too small for. */
    static boolean wears(EntityModel<?> model, LivingEntityRenderState state) {
        return !state.isBaby && (model instanceof HumanoidModel<?> || model instanceof HollowBody || model instanceof BlossomBody);
    }

    @SubscribeEvent
    public static void everyone(EntityRenderersEvent.AddLayers event) {
        for (var type : event.getEntityTypes())
            if (event.getRenderer(type) instanceof LivingEntityRenderer<?, ?, ?> r && (r.getModel() instanceof HumanoidModel<?> || r instanceof Dead<?, ?>)) overgrow(r, event.getContext());
    }

    private static <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void overgrow(LivingEntityRenderer<?, S, M> r, EntityRendererProvider.Context context) {
        r.addLayer(new Overgrown<>(r, new Briars(context.bakeLayer(BRAMBLE))));
    }

    private static final class BriarState extends LivingEntityRenderState {
        final PartPose[] limbs = new PartPose[LIMBS.length];
        /** How much has grown, 0 to 1. */
        float grown;
    }

    private static final class Briars extends BrambleModel {
        private final KeyframeAnimation grow, sway;
        private final ModelPart[] limbs = new ModelPart[LIMBS.length];

        Briars(ModelPart root) {
            super(root);
            grow = BrambleAnimations.GROW.bake(root);
            sway = BrambleAnimations.SWAY.bake(root);
            for (int i = 0; i < LIMBS.length; i++) {
                limbs[i] = root.getChild(LIMBS[i]);
                // What it was drawn round.
                limbs[i].getChild(LIMBS[i] + "_dummy").visible = false;
            }
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof BriarState s)) return;
            if (s.grown < 1) grow.apply((long) (s.grown * 3990), 1);
            else sway.apply((long) (s.ageInTicks * 50), 1);
            for (int i = 0; i < limbs.length; i++) limbs[i].loadPose(s.limbs[i]);
        }
    }

    /** Briars that creep over it as it lies there, and move with it when it gets up. */
    private static final class Overgrown<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
        private static final Identifier SKIN = NetzachRenderers.skin("risen_bramble");
        private final Briars briars;

        Overgrown(RenderLayerParent<S, M> parent, Briars briars) {
            super(parent);
            this.briars = briars;
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
            NetzachRenderers.Wound w = state.getRenderData(NetzachRenderers.WOUND);
            if (w == null || state.isInvisible || w.grown() <= 0 || !wears(getParentModel(), state)) return;
            BriarState s = new BriarState();
            s.ageInTicks = state.ageInTicks;
            s.grown = w.grown();
            ModelPart root = getParentModel().root(), body = root.getChild("body");
            for (int i = 0; i < LIMBS.length; i++) {
                if (root.hasChild(LIMBS[i])) s.limbs[i] = root.getChild(LIMBS[i]).storePose();
                else s.limbs[i] = on(body, body.getChild(LIMBS[i]));
            }
            // The garden's own turn at the hips, not the neck.
            if (!root.hasChild("head")) s.limbs[1] = on(body, null);
            collector.order(1).submitModel(briars, s, pose, RenderTypes.entityCutout(SKIN), light, LivingEntityRenderer.getOverlayCoords(state, 0), state.outlineColor);
        }

        /** Where something hung from the body is, as if it hung from nothing; or the body's own top, 12 up from where it turns. */
        private static PartPose on(ModelPart body, ModelPart part) {
            PoseStack pose = new PoseStack();
            body.translateAndRotate(pose);
            if (part == null) pose.translate(0, -12 / 16f, 0);
            else part.translateAndRotate(pose);
            Matrix4f m = pose.last().pose();
            Vector3f at = m.getTranslation(new Vector3f()).mul(16), turn = m.getEulerAnglesZYX(new Vector3f());
            return PartPose.offsetAndRotation(at.x, at.y, at.z, turn.x, turn.y, turn.z);
        }
    }
}
