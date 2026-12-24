package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.Malach;
import darktorch.abyss.mob.TiferetMobs;
import darktorch.abyss.CityPlan.Arms;
import darktorch.abyss.mob.Twin;
import darktorch.client.MalachAnimations;
import darktorch.client.MalachModel;
import java.util.Locale;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.animal.wolf.AdultWolfModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** How Tiferet's creatures look: stone the colour of the city, with gold in the seams that lights as they wake. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class TiferetRenderers {
    private TiferetRenderers() {}

    private static final ModelLayerLocation MALACH = new ModelLayerLocation(DarkTorchMod.id("malach"), "main"), MALACH_ARMS = new ModelLayerLocation(DarkTorchMod.id("malach"), "arms"),
            PLAIN = new ModelLayerLocation(DarkTorchMod.id("twin"), "main"), ROBED = new ModelLayerLocation(DarkTorchMod.id("twin"), "robed"), WINGED = new ModelLayerLocation(DarkTorchMod.id("twin"), "winged");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MALACH, MalachModel::createBodyLayer);
        event.registerLayerDefinition(MALACH_ARMS, MalachArms::layer);
        event.registerLayerDefinition(PLAIN, () -> TwinBody.layer(false, false));
        event.registerLayerDefinition(ROBED, () -> TwinBody.layer(false, true));
        event.registerLayerDefinition(WINGED, () -> TwinBody.layer(true, false));
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TiferetMobs.MALACH.get(), Angel::new);
        TiferetMobs.TWINS.forEach((role, type) -> event.registerEntityRenderer(type.get(), context -> role == Twin.Role.HOUND ? new Hound(context) : new Porcelain(context, role)));
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/tiferet/" + name + ".png");
    }

    /** Everything the angel's look needs to know. */
    static final class MalachState extends LivingEntityRenderState {
        Arms arms = Arms.SWORD;
        Malach.State does = Malach.State.STONE;
        int wear, stance;
        boolean living;
        /** How far from stone it is, 0 to 1; how far through a blow, in ticks (0 for none); and how long it's been doing what it's doing. */
        float warm, blow, since, fast;
    }

    /** The finished angel, moving as the statue it was carved as or the creature it is now. */
    static final class MalachBody extends MalachModel {
        private final KeyframeAnimation[] poses;
        private final KeyframeAnimation wake, idle, glide, strike, sweep, kneel;
        private final ModelPart head, light, sword, leftArm, leftElbow, rightArm, rightElbow;

        /** The one drawn over the other, for what shines. The wings of light are only in this one, so nothing shades them. */
        private final boolean shines;

        MalachBody(ModelPart root, boolean shines) {
            super(root);
            this.shines = shines;
            poses = new KeyframeAnimation[] {MalachAnimations.POSE_1.bake(root), MalachAnimations.POSE_2.bake(root), MalachAnimations.POSE_3.bake(root), MalachAnimations.POSE_4.bake(root)};
            wake = MalachAnimations.WAKE.bake(root);
            idle = MalachAnimations.IDLE.bake(root);
            glide = MalachAnimations.GLIDE.bake(root);
            strike = MalachAnimations.STRIKE.bake(root);
            sweep = MalachAnimations.SWEEP.bake(root);
            kneel = MalachAnimations.KNEEL.bake(root);
            ModelPart body = root.getChild("malach").getChild("body");
            head = body.getChild("head");
            light = body.getChild("light");
            leftArm = body.getChild("left_arm");
            leftElbow = leftArm.getChild("left_elbow");
            rightArm = body.getChild("right_arm");
            rightElbow = rightArm.getChild("right_elbow");
            sword = rightElbow.getChild("right_hand").getChild("sword");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof MalachState s)) return;
            head.visible = s.wear < 2;
            light.visible = shines && s.living && s.does != Malach.State.STONE && s.does != Malach.State.STIRRING;
            sword.visible = s.arms == Arms.SWORD;
            long now = (long) (s.ageInTicks * 50), since = (long) (s.since * 50);
            switch (s.does) {
                case STONE -> {
                    poses[s.arms == Arms.SWORD ? s.stance : s.stance % 2].apply(0, 1);
                    // The poses were carved for a sword. A shield stands at its side, and a spear out from the shoulder.
                    if (s.arms == Arms.SHIELD) raise(leftArm, leftElbow, -0.35f, -0.25f, -0.75f);
                    if (s.arms == Arms.SPEAR) raise(rightArm, rightElbow, -0.45f, 0.45f, -0.8f);
                }
                case STIRRING -> wake.apply(Math.min(since, 2990), 1);
                case KNEEL -> {
                    if (s.fast > 0.05f) glide.apply(now, 1);
                    else kneel.apply(Math.min(since, 2290), 1);
                }
                default -> {
                    if (s.blow > 0) (s.arms == Arms.SPEAR || s.arms == Arms.TRUMPET || s.arms == Arms.SWORD && s.stance % 2 == 0 ? strike : sweep).apply((long) (s.blow * 50), 1);
                    else {
                        idle.apply(now, 1 - s.fast);
                        glide.apply(now, s.fast);
                    }
                    head.yRot += s.yRot * 0.012f;
                    // The bow is held out at whoever it's meant for, and the shield up in front.
                    if (s.arms == Arms.BOW) {
                        raise(leftArm, leftElbow, -1.5f + s.xRot * 0.0174f, 0, 0);
                    } else if (s.arms == Arms.SHIELD && s.blow <= 0) raise(leftArm, leftElbow, -0.6f, 0.1f, -0.9f);
                }
            }
        }

        private static void raise(ModelPart arm, ModelPart elbow, float forward, float out, float bend) {
            arm.xRot = forward;
            arm.yRot = 0;
            arm.zRot = out;
            elbow.xRot = bend;
            elbow.yRot = elbow.zRot = 0;
        }
    }

    private static final class Angel extends MobRenderer<Malach, MalachState, MalachBody> {
        private static final Identifier STONE = skin("malach"), CHIPPED = skin("malach_chipped"), SEAMS = skin("malach_glow");

        Angel(EntityRendererProvider.Context context) {
            super(context, new MalachBody(context.bakeLayer(MALACH), false), 0.9f);
            MalachBody over = new MalachBody(context.bakeLayer(MALACH), true);
            addLayer(new MalachArms(this, context.bakeLayer(MALACH_ARMS)));
            addLayer(new RenderLayer<MalachState, MalachBody>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, MalachState state, float yRot, float xRot) {
                    if (state.warm <= 0.01f) return;
                    float beat = state.warm * (0.85f + 0.15f * (float) Math.sin(state.ageInTicks * 0.08f));
                    collector.order(1).submitModel(over, state, pose, RenderTypes.entityTranslucentEmissive(SEAMS), light, OverlayTexture.NO_OVERLAY, ARGB.white(beat), null, state.outlineColor);
                }
            });
        }

        @Override
        public MalachState createRenderState() {
            return new MalachState();
        }

        @Override
        public void extractRenderState(Malach e, MalachState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.arms = e.arms();
            state.does = e.state();
            state.wear = e.wear();
            state.living = e.living();
            state.warm = e.warmBefore + (e.warm - e.warmBefore) * partial;
            state.blow = e.blow() > 0 ? e.blow() + partial : 0;
            state.since = e.tickCount - e.changed + partial;
            state.fast = e.fastBefore + (e.fast - e.fastBefore) * partial;
            // Where it stands never changes, so it's always carved the same way.
            state.stance = (int) Math.floorMod(Math.floorDiv(e.getUUID().getLeastSignificantBits(), 7L), 4L);
        }

        @Override
        public Identifier getTextureLocation(MalachState state) {
            return state.wear > 0 ? CHIPPED : STONE;
        }
    }

    // ---- The pairs, in stand-in looks: vanilla shapes in porcelain, with gold where it's been mended ----

    static final class TwinState extends HumanoidRenderState {
        Twin.Role role = Twin.Role.ACOLYTE;
        boolean safe, busy;
    }

    private static final class TwinBody extends HumanoidModel<TwinState> {
        TwinBody(ModelPart root) {
            super(root);
        }

        static LayerDefinition layer(boolean wings, boolean robe) {
            MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
            var body = mesh.getRoot().getChild("body");
            if (robe) body.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, 11, -2.5f, 9, 12, 5), PartPose.ZERO);
            if (wings) for (int side = -1; side <= 1; side += 2)
                body.addOrReplaceChild(side > 0 ? "left_wing" : "right_wing", CubeListBuilder.create().texOffs(28, 32).mirror(side < 0).addBox(side > 0 ? 0 : -9, -5, 0, 9, 12, 1), PartPose.offsetAndRotation(side, 3, 2.5f, 0, -side * 0.5f, 0));
            return LayerDefinition.create(mesh, 64, 64);
        }

        @Override
        public void setupAnim(TwinState s) {
            super.setupAnim(s);
            if (s.role == Twin.Role.HIEROPHANT && s.busy) {
                rightArm.xRot = leftArm.xRot = -2.3f + (float) Math.sin(s.ageInTicks * 0.3f) * 0.15f;
                rightArm.zRot = 0.4f;
                leftArm.zRot = -0.4f;
            }
            if (s.role == Twin.Role.PUTTO) {
                float beat = (float) Math.sin(s.ageInTicks * 1.1f) * 0.6f;
                body.getChild("left_wing").yRot = -0.5f + beat;
                body.getChild("right_wing").yRot = 0.5f - beat;
                rightLeg.xRot = leftLeg.xRot = 0.5f;
            }
        }
    }

    private static final class Porcelain extends HumanoidMobRenderer<Twin, TwinState, TwinBody> {
        private final Twin.Role role;

        Porcelain(EntityRendererProvider.Context context, Twin.Role role) {
            super(context, new TwinBody(context.bakeLayer(role == Twin.Role.PUTTO ? WINGED : role == Twin.Role.HIEROPHANT || role == Twin.Role.ACOLYTE ? ROBED : PLAIN)), 0.4f);
            this.role = role;
            Identifier seams = skin(name(role) + "_glow");
            addLayer(new RenderLayer<TwinState, TwinBody>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, TwinState state, float yRot, float xRot) {
                    if (state.isInvisible || state.role == Twin.Role.DIOSCURUS && state.safe) return;
                    collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(seams), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            });
        }

        @Override
        public TwinState createRenderState() {
            return new TwinState();
        }

        @Override
        public void extractRenderState(Twin e, TwinState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.role = e.role;
            state.safe = e.safe();
            state.busy = e.busy();
        }

        @Override
        protected HumanoidModel.ArmPose getArmPose(Twin mob, HumanoidArm arm) {
            boolean right = arm == HumanoidArm.RIGHT;
            if (mob.role == Twin.Role.HUNTER || mob.role == Twin.Role.ACOLYTE) return right && mob.busy() ? HumanoidModel.ArmPose.BOW_AND_ARROW : right ? HumanoidModel.ArmPose.ITEM : HumanoidModel.ArmPose.EMPTY;
            if (mob.role == Twin.Role.SHIELD) return !right && mob.busy() ? HumanoidModel.ArmPose.BLOCK : HumanoidModel.ArmPose.EMPTY;
            if (mob.role == Twin.Role.SPEAR && right && mob.busy()) return HumanoidModel.ArmPose.THROW_TRIDENT;
            return super.getArmPose(mob, arm);
        }

        @Override
        protected void scale(TwinState state, PoseStack pose) {
            float s = role == Twin.Role.PUTTO ? 0.5f : 1.08f;
            pose.scale(s, s, s);
        }

        /** The one that can't be hurt is flat grey. */
        @Override
        protected int getModelTint(TwinState state) {
            return state.role == Twin.Role.DIOSCURUS && state.safe ? 0xFF6E6C69 : -1;
        }

        @Override
        public Identifier getTextureLocation(TwinState state) {
            return skin(name(role));
        }
    }

    private static final class Hound extends MobRenderer<Twin, WolfRenderState, AdultWolfModel> {
        Hound(EntityRendererProvider.Context context) {
            super(context, new AdultWolfModel(context.bakeLayer(ModelLayers.WOLF)), 0.5f);
            addLayer(new RenderLayer<WolfRenderState, AdultWolfModel>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, WolfRenderState state, float yRot, float xRot) {
                    if (!state.isInvisible) collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(skin("hound_glow")), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            });
        }

        @Override
        public WolfRenderState createRenderState() {
            return new WolfRenderState();
        }

        @Override
        public void extractRenderState(Twin e, WolfRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.isAngry = e.isAggressive();
            state.tailAngle = 1.54f;
        }

        @Override
        protected void scale(WolfRenderState state, PoseStack pose) {
            pose.scale(1.25f, 1.25f, 1.25f);
        }

        @Override
        public Identifier getTextureLocation(WolfRenderState state) {
            return skin("hound");
        }
    }

    private static String name(Twin.Role role) {
        return role.name().toLowerCase(Locale.ROOT);
    }
}
