package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.GroveSpear;
import darktorch.abyss.mob.WoodKing;
import darktorch.abyss.mob.WoodKing.Act;
import darktorch.client.BarkMaskModel;
import darktorch.client.GroveSpearModel;
import darktorch.client.KingOfTheWoodAnimations;
import darktorch.client.WreathModel;
import darktorch.client.relic.WornRelics;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

/** The King of the Wood, in whoever's skin he has or in his own; and the spear beside his tree. */
final class WoodKingRenderer extends HumanoidMobRenderer<WoodKing, WoodKingRenderer.State, WoodKingRenderer.Body> {
    static final ModelLayerLocation MASK = layer("bark_mask"), WREATH = layer("king_wreath"), SPEAR = layer("grove_spear");
    private static final Identifier SKIN = skin("king_of_the_wood"), MASK_SKIN = skin("bark_mask"), WREATH_SKIN = skin("wreath"), WREATH_LIT = skin("wreath_glow"), SPEAR_SKIN = skin("grove_spear");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(DarkTorchMod.id(name), "main");
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/tiferet/" + name + ".png");
    }

    /** Not a player's own render state: the game draws anything that has one with the player renderer, whatever it is. */
    static final class State extends HumanoidRenderState {
        PlayerSkin skin = DefaultPlayerSkin.getDefaultSkin();
        Act act = Act.CIRCLE;
        float age;
        boolean faced;

        /** Whether the wreath is on his head, or in his hands, or given. */
        boolean crowned() {
            return act != Act.YIELD || age < WoodKing.WREATH_OFF - 6;
        }

        /** The grove's spear in his hand. */
        boolean speared() {
            return act == Act.ENTER && age > WoodKing.SPEAR_OUT && age < WoodKing.SPEAR_IN || act == Act.THROW && age > 9 && age < WoodKing.THROW_GOES;
        }
    }

    /** A player's body with his movements laid over it. What he wears moves with one of these too. */
    static final class Body extends HumanoidModel<State> {
        private static final Map<Act, AnimationDefinition> HOW = Map.ofEntries(Map.entry(Act.ENTER, KingOfTheWoodAnimations.ENTER), Map.entry(Act.CIRCLE, KingOfTheWoodAnimations.CIRCLE), Map.entry(Act.GUARD, KingOfTheWoodAnimations.GUARD),
                Map.entry(Act.LUNGE, KingOfTheWoodAnimations.LUNGE), Map.entry(Act.CUT, KingOfTheWoodAnimations.CUT), Map.entry(Act.PUNISH, KingOfTheWoodAnimations.PUNISH), Map.entry(Act.STAGGER, KingOfTheWoodAnimations.STAGGER),
                Map.entry(Act.WIDE, KingOfTheWoodAnimations.WIDE), Map.entry(Act.POINTS, KingOfTheWoodAnimations.POINTS), Map.entry(Act.GROUND, KingOfTheWoodAnimations.GROUND), Map.entry(Act.THROW, KingOfTheWoodAnimations.THROW),
                Map.entry(Act.YIELD, KingOfTheWoodAnimations.YIELD));
        private final Map<Act, KeyframeAnimation> baked = new EnumMap<>(Act.class);
        private Act now = Act.CIRCLE;
        private float age;

        private final boolean slim;

        Body(ModelPart root, boolean slim) {
            super(root, RenderTypes::entityTranslucent);
            this.slim = slim;
            HOW.forEach((a, d) -> baked.put(a, d.bake(root)));
        }

        @Override
        public void setupAnim(State s) {
            super.setupAnim(s);
            now = plain(s.act);
            age = time(s.act, s.age);
            if (now == Act.RESTS || now == Act.SALUTES) {
                rests();
                return;
            }
            KeyframeAnimation how = baked.get(now);
            if (how == null) return;
            boolean loops = now == Act.GUARD || now == Act.CIRCLE;
            float yaw = head.yRot, pitch = head.xRot;
            // Standing or going round, his legs are his own. In anything else the whole of him is in it.
            for (ModelPart p : loops ? new ModelPart[] {body, rightArm, leftArm} : new ModelPart[] {head, body, rightArm, leftArm, rightLeg, leftLeg}) p.resetPose();
            head.yRot = yaw;
            head.xRot = pitch;
            float in = loops ? 1 : Mth.clamp(s.age / 2, 0, 1);
            how.apply((long) (loops ? s.ageInTicks * 50 : Math.clamp(age * 50, 0, HOW.get(now).lengthInSeconds() * 1000 - 5)), in);
        }

        /** How far his blade is down in the ground before him, and how far up before his face. */
        private float planted() {
            return now == Act.RESTS ? Mth.clamp((age - 3) / (WoodKing.PLANTS - 3), 0, 1) : now == Act.SALUTES ? 1 - Mth.clamp((age - 2) / 6, 0, 1) : 0;
        }

        private float raised() {
            return now == Act.SALUTES ? Mth.clamp((age - 4) / 6, 0, 1) * Mth.clamp((WoodKing.SALUTED - age) / 6, 0, 1) : 0;
        }

        /** Both hands on the pommel and his feet apart. Then the blade upright before his face, for whoever turned round. */
        private void rests() {
            float down = planted(), up = raised();
            for (ModelPart p : new ModelPart[] {rightArm, leftArm, rightLeg, leftLeg}) p.resetPose();
            rightArm.xRot = -0.95f * down - 1.75f * up;
            rightArm.yRot = -0.55f * down - 0.5f * up;
            leftArm.xRot = -0.95f * down;
            leftArm.yRot = 0.55f * down;
            rightLeg.zRot = 0.09f * down;
            leftLeg.zRot = -0.09f * down;
        }

        /** The movement that a turn on another one is made out of. */
        private static Act plain(Act act) {
            return switch (act) {
                case TURN -> Act.PUNISH;
                case TWICE -> Act.CUT;
                case BACK -> Act.CIRCLE;
                default -> act;
            };
        }

        /** And how far into it he is. The backhand's slower than the one from his guard, and the second cut comes back up off the ground first. */
        private static float time(Act act, float age) {
            return switch (act) {
                case TURN -> age < WoodKing.TURN_LANDS ? age * WoodKing.PUNISH_LANDS / WoodKing.TURN_LANDS : WoodKing.PUNISH_LANDS + (age - WoodKing.TURN_LANDS) * (WoodKing.PUNISH_DONE - WoodKing.PUNISH_LANDS) / (WoodKing.TURN_DONE - WoodKing.TURN_LANDS);
                case TWICE -> age < 5 ? WoodKing.CUT_LANDS + 2 - age * 1.8f : age < WoodKing.TWICE_LANDS ? Mth.lerp((age - 5) / (WoodKing.TWICE_LANDS - 5), WoodKing.CUT_LANDS - 7, WoodKing.CUT_LANDS) : WoodKing.CUT_LANDS + age - WoodKing.TWICE_LANDS;
                default -> age;
            };
        }

        /** A blade stands across the hand that holds it. For a thrust it's laid along the arm. */
        private float wrist() {
            return switch (now) {
                case LUNGE -> 22 * Mth.clamp((age - 13) / 3, 0, 1) * Mth.clamp((44 - age) / 8, 0, 1);
                case GUARD -> -24;
                case CUT -> 14 * Mth.clamp((age - 11) / 3, 0, 1) * Mth.clamp((32 - age) / 8, 0, 1);
                case PUNISH -> 18;
                case RESTS, SALUTES -> 145 * planted() + 5 * raised();
                default -> 0;
            };
        }

        /** How far the blade is turned about its own length. In a cut from the side this puts its edge in front and not its flat. */
        private float roll() {
            return switch (now) {
                case PUNISH -> -75 * Mth.clamp(age / 2, 0, 1) * Mth.clamp((14 - age) / 4, 0, 1);
                case WIDE -> 65 * Mth.clamp((age - 14) / 6, 0, 1) * Mth.clamp((34 - age) / 7, 0, 1);
                default -> 0;
            };
        }

        @Override
        public void translateToHand(State state, HumanoidArm arm, PoseStack pose) {
            super.translateToHand(state, arm, pose);
            if (slim) pose.translate(arm == HumanoidArm.RIGHT ? 0.03125f : -0.03125f, 0, 0);
            float wrist = arm == HumanoidArm.RIGHT ? wrist() : 0, roll = arm == HumanoidArm.RIGHT ? roll() : 0;
            if (wrist == 0 && roll == 0 && now != Act.GUARD) return;
            pose.translate(0, 0.625f, 0);
            pose.rotateDegrees(Axis.XP, wrist);
            pose.rotateDegrees(Axis.ZP, roll);
            if (now == Act.GUARD) pose.rotateDegrees(Axis.ZP, -38);
            pose.translate(0, -0.625f, 0);
        }
    }

    private final Body wide, slim;
    private final EntityRendererProvider.Context context;

    WoodKingRenderer(EntityRendererProvider.Context context) {
        super(context, new Body(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        this.context = context;
        wide = model;
        slim = new Body(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), part -> new Body(part, false)), context.getEquipmentRenderer()));
        addLayer(WornRelics.of(this, context));
        addLayer(new Regalia(context));
    }

    private final class Regalia extends RenderLayer<State, Body> {
        private final BarkMaskModel mask;
        private final WreathModel wreath;
        private final GroveSpearModel spear;

        Regalia(EntityRendererProvider.Context context) {
            super(WoodKingRenderer.this);
            mask = new BarkMaskModel(context.bakeLayer(MASK));
            wreath = new WreathModel(context.bakeLayer(WREATH));
            spear = new GroveSpearModel(context.bakeLayer(SPEAR));
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State s, float yRot, float xRot) {
            Body of = getParentModel();
            boolean lit = s.act == Act.WIDE || s.act == Act.POINTS || s.act == Act.GROUND;
            pose.pushPose();
            of.head.translateAndRotate(pose);
            if (!s.faced) collector.submitModel(mask, s, pose, RenderTypes.entityCutout(MASK_SKIN), light, OverlayTexture.NO_OVERLAY, s.outlineColor);
            if (s.crowned()) wreath(pose, collector, light, s, lit);
            pose.popPose();
            if (!s.crowned() && s.age < WoodKing.YIELDS - 30) {
                // Held out in front of him in both hands.
                pose.pushPose();
                float out = Mth.clamp((s.age - WoodKing.WREATH_OFF + 6) / 12, 0, 1);
                pose.translate(0, Mth.lerp(out, 0.05f, 0.62f), Mth.lerp(out, -0.1f, -0.72f));
                wreath(pose, collector, light, s, true);
                pose.popPose();
            }
            if (!s.speared()) return;
            pose.pushPose();
            of.translateToHand(s, HumanoidArm.RIGHT, pose);
            pose.translate(-0.06f, 0.625f, 0);
            pose.rotateDegrees(Axis.XP, s.act == Act.THROW ? 90 : Mth.clamp(s.age - 16, 0, 5) * 14);
            pose.translate(0, -0.5f, 0);
            collector.submitModel(spear, s, pose, RenderTypes.entityCutout(SPEAR_SKIN), light, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
        }

        private void wreath(PoseStack pose, SubmitNodeCollector collector, int light, State s, boolean lit) {
            collector.submitModel(wreath, s, pose, RenderTypes.entityCutout(WREATH_SKIN), light, OverlayTexture.NO_OVERLAY, s.outlineColor);
            if (lit) collector.order(1).submitModel(wreath, s, pose, RenderTypes.entityTranslucentEmissive(WREATH_LIT), light, OverlayTexture.NO_OVERLAY, 0);
        }
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(WoodKing e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.act = e.act();
        s.age = e.age(partial);
        s.faced = e.faced();
        if (s.faced) s.skin = context.getPlayerSkinRenderCache().getOrDefault(e.profile()).playerSkin();
        WornRelics.wear(s, e.worn());
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        model = s.faced && s.skin.model() == PlayerModelType.SLIM ? slim : wide;
        super.submit(s, pose, collector, camera);
    }

    @Override
    protected void scale(State s, PoseStack pose) {
        pose.scale(0.9375f, 0.9375f, 0.9375f);
    }

    @Override
    public Identifier getTextureLocation(State s) {
        return s.faced ? s.skin.body().texturePath() : SKIN;
    }

    // ---- The spear ----

    static final class SpearState extends EntityRenderState {
        float yaw, pitch;
        boolean flies;
    }

    static final class Spear extends EntityRenderer<GroveSpear, SpearState> {
        private final GroveSpearModel model;

        Spear(EntityRendererProvider.Context context) {
            super(context);
            model = new GroveSpearModel(context.bakeLayer(SPEAR));
        }

        @Override
        public SpearState createRenderState() {
            return new SpearState();
        }

        @Override
        public void extractRenderState(GroveSpear e, SpearState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.yaw = e.getYRot(partial);
            s.pitch = e.getXRot(partial);
            s.flies = e.flies();
        }

        @Override
        public void submit(SpearState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            pose.pushPose();
            if (s.flies) {
                pose.rotateDegrees(Axis.YP, s.yaw);
                pose.rotateDegrees(Axis.XP, 90 - s.pitch);
                pose.translate(0, -1, 0);
            } else {
                // Leaning a little, a hand's breadth in the ground.
                pose.translate(0, -0.12, 0);
                pose.rotateDegrees(Axis.ZP, 5);
            }
            pose.scale(-1, -1, 1);
            pose.translate(0, -1.501f, 0);
            collector.submitModel(model, s, pose, RenderTypes.entityCutout(SPEAR_SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
        }
    }
}
