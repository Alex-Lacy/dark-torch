package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.CityPlan.Arms;
import darktorch.abyss.mob.Javelin;
import darktorch.abyss.mob.Malach;
import darktorch.abyss.mob.TiferetMobs;
import darktorch.abyss.mob.Twin;
import darktorch.client.AcolyteAnimations;
import darktorch.client.AcolyteModel;
import darktorch.client.DioscurusAnimations;
import darktorch.client.DioscurusModel;
import darktorch.client.HierophantAnimations;
import darktorch.client.HierophantModel;
import darktorch.client.HoundAnimations;
import darktorch.client.HoundModel;
import darktorch.client.HunterAnimations;
import darktorch.client.HunterModel;
import darktorch.client.MalachAnimations;
import darktorch.client.MalachModel;
import darktorch.client.PuttoAnimations;
import darktorch.client.PuttoModel;
import darktorch.client.ShieldBearerAnimations;
import darktorch.client.ShieldBearerModel;
import darktorch.client.SpearBearerAnimations;
import darktorch.client.SpearBearerModel;
import java.util.Locale;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** How Tiferet's creatures look: stone the colour of the city, with gold in the seams that lights as they wake. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class TiferetRenderers {
    private TiferetRenderers() {}

    private static final ModelLayerLocation MALACH = new ModelLayerLocation(DarkTorchMod.id("malach"), "main"), MALACH_ARMS = new ModelLayerLocation(DarkTorchMod.id("malach"), "arms"),
            HIEROPHANT = new ModelLayerLocation(DarkTorchMod.id("hierophant"), "main"), ACOLYTE = new ModelLayerLocation(DarkTorchMod.id("acolyte"), "main"),
            SHIELD = new ModelLayerLocation(DarkTorchMod.id("shield_bearer"), "main"), SPEAR = new ModelLayerLocation(DarkTorchMod.id("spear_bearer"), "main"), PUTTO = new ModelLayerLocation(DarkTorchMod.id("putto"), "main"),
            DIOSCURUS = new ModelLayerLocation(DarkTorchMod.id("dioscurus"), "main"), HUNTER = new ModelLayerLocation(DarkTorchMod.id("hunter"), "main"), HOUND = new ModelLayerLocation(DarkTorchMod.id("hound"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MALACH, MalachModel::createBodyLayer);
        event.registerLayerDefinition(DisputerRenderer.ELDER, darktorch.client.DisputerElderModel::createBodyLayer);
        event.registerLayerDefinition(DisputerRenderer.YOUNGER, darktorch.client.DisputerYoungerModel::createBodyLayer);
        event.registerLayerDefinition(HallRenderers.SCALES, darktorch.client.ScalesModel::createBodyLayer);
        event.registerLayerDefinition(HallRenderers.THRONE, darktorch.client.ThroneModel::createBodyLayer);
        event.registerLayerDefinition(WoodKingRenderer.MASK, darktorch.client.BarkMaskModel::createBodyLayer);
        event.registerLayerDefinition(WoodKingRenderer.WREATH, darktorch.client.WreathModel::createBodyLayer);
        event.registerLayerDefinition(WoodKingRenderer.SPEAR, darktorch.client.GroveSpearModel::createBodyLayer);
        event.registerLayerDefinition(DoorkeeperRenderer.LAYER, darktorch.client.DoorkeeperModel::createBodyLayer);
        event.registerLayerDefinition(MALACH_ARMS, MalachArms::layer);
        event.registerLayerDefinition(DIOSCURUS, DioscurusModel::createBodyLayer);
        event.registerLayerDefinition(HUNTER, HunterModel::createBodyLayer);
        event.registerLayerDefinition(HOUND, HoundModel::createBodyLayer);
        event.registerLayerDefinition(SHIELD, ShieldBearerModel::createBodyLayer);
        event.registerLayerDefinition(SPEAR, SpearBearerModel::createBodyLayer);
        event.registerLayerDefinition(PUTTO, PuttoModel::createBodyLayer);
        event.registerLayerDefinition(HIEROPHANT, HierophantModel::createBodyLayer);
        event.registerLayerDefinition(ACOLYTE, AcolyteModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TiferetMobs.MALACH.get(), Angel::new);
        event.registerEntityRenderer(TiferetMobs.JAVELIN.get(), Thrown::new);
        event.registerEntityRenderer(TiferetMobs.DISPUTER_ELDER.get(), c -> new DisputerRenderer(c, true));
        event.registerEntityRenderer(TiferetMobs.DISPUTER_YOUNGER.get(), c -> new DisputerRenderer(c, false));
        event.registerEntityRenderer(TiferetMobs.GREAT_SCALES.get(), HallRenderers.Scales::new);
        event.registerEntityRenderer(TiferetMobs.SCALE_PAN.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(TiferetMobs.HALL_THRONE.get(), HallRenderers.Throne::new);
        event.registerEntityRenderer(TiferetMobs.REBUKE_BOLT.get(), HallRenderers.Bolt::new);
        event.registerEntityRenderer(TiferetMobs.WOOD_KING.get(), WoodKingRenderer::new);
        event.registerEntityRenderer(TiferetMobs.GROVE_SPEAR.get(), WoodKingRenderer.Spear::new);
        event.registerEntityRenderer(TiferetMobs.DOORKEEPER.get(), DoorkeeperRenderer::new);
        event.registerEntityRenderer(TiferetMobs.LIGHT_DOOR.get(), DoorkeeperRenderer.Door::new);
        TiferetMobs.TWINS.forEach((role, type) -> event.registerEntityRenderer(type.get(), context -> switch (role) {
            case DIOSCURUS -> new Finished(context, new DioscurusBody(context.bakeLayer(DIOSCURUS)), role, 0.45f);
            case HUNTER -> new Finished(context, new HunterBody(context.bakeLayer(HUNTER)), role, 0.45f);
            case HOUND -> new Finished(context, new HoundBody(context.bakeLayer(HOUND)), role, 0.5f);
            case SHIELD -> new Finished(context, new ShieldBody(context.bakeLayer(SHIELD)), role, 0.5f);
            case SPEAR -> new Finished(context, new SpearBody(context.bakeLayer(SPEAR)), role, 0.45f);
            case PUTTO -> new Finished(context, new PuttoBody(context.bakeLayer(PUTTO)), role, 0.25f);
            case HIEROPHANT -> new Finished(context, new PriestBody(context.bakeLayer(HIEROPHANT)), role, 0.5f);
            case ACOLYTE -> new Finished(context, new AcolyteBody(context.bakeLayer(ACOLYTE)), role, 0.45f);
        }));
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/tiferet/" + name + ".png");
    }

    /** Everything the angel's look needs to know. */
    static final class MalachState extends LivingEntityRenderState {
        Arms arms = Arms.SWORD;
        Malach.State does = Malach.State.STONE;
        int wear, stance, blows;
        boolean living;
        /** How far from stone it is, 0 to 1; how far through a blow, in ticks (0 for none); and how long it's been doing what it's doing. */
        float warm, blow, since, fast;
    }

    /** The finished angel, moving as the statue it was carved as or the creature it is now. */
    static final class MalachBody extends MalachModel {
        private final KeyframeAnimation[] poses;
        private final KeyframeAnimation wake, idle, glide, strike, plunge, sweep, kneel;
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
            plunge = MalachAnimations.PLUNGE.bake(root);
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
                    if (s.blow > 0) (s.arms == Arms.SPEAR || s.arms == Arms.TRUMPET ? strike : s.arms == Arms.SWORD && (s.stance + s.blows) % 2 == 0 ? plunge : sweep).apply((long) (s.blow * 50), 1);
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
            state.blows = e.blows;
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

    // ---- The pairs in their own bodies ----

    /** What one of them is doing. The times are milliseconds into it, or less than 0 if it isn't. */
    private static final class Doing extends LivingEntityRenderState {
        long striking, trading, busy, passing, breaking, dying, fidget;
        boolean stone, within, wards;
        int habit;
    }

    /** Ticks between one small habit and the next. */
    private static final int HABIT_EVERY = 420;

    private static final class Finished extends MobRenderer<Twin, Doing, EntityModel<LivingEntityRenderState>> {
        private final Identifier skin, stone;

        Finished(EntityRendererProvider.Context context, EntityModel<LivingEntityRenderState> model, Twin.Role role, float shadow) {
            super(context, model, shadow);
            skin = skin(name(role));
            stone = skin(name(role) + "_stone");
            Identifier seams = skin(name(role) + "_glow");
            addLayer(NetzachRenderers.glow(this, s -> s.deathTime > 0 || s.dying >= 0 || s.stone ? null : seams));
        }

        @Override
        public Doing createRenderState() {
            return new Doing();
        }

        @Override
        public void extractRenderState(Twin e, Doing state, float partial) {
            super.extractRenderState(e, state, partial);
            state.stone = e.role == Twin.Role.DIOSCURUS && e.safe();
            state.striking = into(state, e.struck, switch (e.role) {
                case HOUND -> 16;
                case SPEAR -> 19;
                case PUTTO -> 15;
                default -> 21;
            });
            state.trading = into(state, e.trades, 20);
            // What's been let go is followed through, and what hasn't been isn't.
            boolean looses = e.role != Twin.Role.HOUND && e.role != Twin.Role.SHIELD;
            state.busy = e.busy() || looses && e.freed - e.busied >= 18 ? into(state, e.busied, looses ? 33 : Integer.MAX_VALUE) : -1;
            state.breaking = into(state, e.brokeAt, 17);
            state.wards = e.wards();
            state.passing = into(state, e.passed, 17);
            state.within = e.within;
            int habit = switch (e.role) {
                case HOUND -> 45;
                case HUNTER -> 48;
                case DIOSCURUS -> 53;
                default -> 0;
            };
            state.dying = habit > 0 && state.deathTime > 0 ? (long) (state.deathTime * 50) : -1;
            // It has an end of its own, so the game doesn't tip it over.
            if (state.dying >= 0) state.deathTime = 0;
            // Every so often, each at its own time, when it thinks nobody is there.
            float now = (state.ageInTicks + e.getId() * 137) % HABIT_EVERY;
            state.fidget = now < habit && !e.isAggressive() && going(state) < 0.05f ? (long) (now * 50) : -1;
            state.habit = habit * 50;
        }

        @Override
        public Identifier getTextureLocation(Doing state) {
            return state.stone ? stone : skin;
        }
    }

    /** Milliseconds since a tick, or -1 if that's longer ago than it lasts. */
    private static long into(Doing state, int began, int lasts) {
        float t = state.ageInTicks - began;
        return t >= 0 && t < lasts ? (long) (t * 50) : -1;
    }

    private static float going(LivingEntityRenderState s) {
        return Mth.clamp(s.walkAnimationSpeed * 2.5f, 0, 1);
    }

    /** The resting movement, with the small habit in its place while that lasts. */
    private static void rest(Doing s, KeyframeAnimation idle, KeyframeAnimation habit, float share) {
        float now = s.fidget < 0 ? 0 : Mth.clamp(Math.min(s.fidget, s.habit - s.fidget) / 200f, 0, 1);
        idle.apply((long) (s.ageInTicks * 50), share * (1 - now));
        if (now > 0) habit.apply(s.fidget, share * now);
    }

    private static final class DioscurusBody extends DioscurusModel {
        private final KeyframeAnimation idle, move, strike, trade, death, fidget;
        private final ModelPart head;

        DioscurusBody(ModelPart root) {
            super(root);
            idle = DioscurusAnimations.IDLE.bake(root);
            move = DioscurusAnimations.MOVE.bake(root);
            strike = DioscurusAnimations.STRIKE.bake(root);
            trade = DioscurusAnimations.TRADE.bake(root);
            death = DioscurusAnimations.DEATH.bake(root);
            fidget = DioscurusAnimations.FIDGET.bake(root);
            head = root.createPartLookup().apply("head");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof Doing s)) return;
            if (s.dying >= 0) {
                death.apply(s.dying, 1);
                return;
            }
            if (s.striking >= 0) strike.apply(s.striking, 1);
            else if (s.trading >= 0) trade.apply(s.trading, 1);
            else {
                long now = (long) (s.ageInTicks * 50);
                rest(s, idle, fidget, 1 - going(s));
                move.apply(now, going(s));
                head.yRot += Mth.clamp(s.yRot, -50, 50) * Mth.DEG_TO_RAD;
                head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.7f;
            }
        }
    }

    private static final class HunterBody extends HunterModel {
        private final KeyframeAnimation idle, move, shoot, death, fidget;
        private final ModelPart head, aim;

        HunterBody(ModelPart root) {
            super(root);
            idle = HunterAnimations.IDLE.bake(root);
            move = HunterAnimations.MOVE.bake(root);
            shoot = HunterAnimations.SHOOT.bake(root);
            death = HunterAnimations.DEATH.bake(root);
            fidget = HunterAnimations.FIDGET.bake(root);
            head = root.createPartLookup().apply("head");
            aim = root.createPartLookup().apply("aim");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof Doing s)) return;
            if (s.dying >= 0) {
                death.apply(s.dying, 1);
                return;
            }
            float pitch = s.xRot * Mth.DEG_TO_RAD;
            head.xRot += pitch * 0.7f;
            if (s.busy >= 0) {
                shoot.apply(s.busy, 1);
                // The bow comes up to whoever's flying, and down again after.
                aim.xRot += pitch * Mth.clamp(Math.min(s.busy / 300f, (1650 - s.busy) / 400f), 0, 1);
                return;
            }
            long now = (long) (s.ageInTicks * 50);
            rest(s, idle, fidget, 1 - going(s));
            move.apply(now, going(s));
            head.yRot += Mth.clamp(s.yRot, -50, 50) * Mth.DEG_TO_RAD;
        }
    }

    private static final class ShieldBody extends ShieldBearerModel {
        private final KeyframeAnimation idle, move, brace, bash;

        ShieldBody(ModelPart root) {
            super(root);
            idle = ShieldBearerAnimations.IDLE.bake(root);
            move = ShieldBearerAnimations.MOVE.bake(root);
            brace = ShieldBearerAnimations.BRACE.bake(root);
            bash = ShieldBearerAnimations.BASH.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof Doing s)) return;
            long now = (long) (s.ageInTicks * 50);
            float raised = s.busy >= 0 ? Math.min(1, s.busy / 250f) : 0;
            if (s.striking >= 0) bash.apply(s.striking, 1);
            else {
                idle.apply(now, (1 - going(s)) * (1 - raised));
                move.apply(now, going(s) * (1 - raised));
                brace.apply(now, raised);
            }
        }
    }

    private static final class SpearBody extends SpearBearerModel {
        private final KeyframeAnimation idle, move, thrust, throwing;
        private final ModelPart head, spear;

        SpearBody(ModelPart root) {
            super(root);
            idle = SpearBearerAnimations.IDLE.bake(root);
            move = SpearBearerAnimations.MOVE.bake(root);
            thrust = SpearBearerAnimations.THRUST.bake(root);
            throwing = SpearBearerAnimations.THROW.bake(root);
            head = root.createPartLookup().apply("head");
            spear = root.createPartLookup().apply("spear");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof Doing s)) return;
            // It leaves the hand, and there's another in it by the time it's lowered.
            spear.visible = s.busy < 1000 || s.busy > 1500 || s.striking >= 0;
            if (s.striking >= 0) thrust.apply(s.striking, 1);
            else if (s.busy >= 0) throwing.apply(s.busy, 1);
            else {
                long now = (long) (s.ageInTicks * 50);
                idle.apply(now, 1 - going(s));
                move.apply(now, going(s));
                head.yRot += Mth.clamp(s.yRot, -50, 50) * Mth.DEG_TO_RAD;
                head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.7f;
            }
        }
    }

    private static final class PuttoBody extends PuttoModel {
        private final KeyframeAnimation fly, strike, pass;

        PuttoBody(ModelPart root) {
            super(root);
            fly = PuttoAnimations.FLY.bake(root);
            strike = PuttoAnimations.STRIKE.bake(root);
            pass = PuttoAnimations.PASS.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof Doing s)) return;
            if (s.striking >= 0) strike.apply(s.striking, 1);
            else if (s.passing >= 0) pass.apply(s.within ? Math.min(s.passing, 839) : Math.max(0, 839 - s.passing), 1);
            else if (s.within) pass.apply(839, 1);
            else fly.apply((long) (s.ageInTicks * 50), 1);
        }
    }

    private static final class AcolyteBody extends AcolyteModel {
        private final KeyframeAnimation idle, move, shoot;
        private final ModelPart head, body;

        AcolyteBody(ModelPart root) {
            super(root);
            idle = AcolyteAnimations.IDLE.bake(root);
            move = AcolyteAnimations.MOVE.bake(root);
            shoot = AcolyteAnimations.SHOOT.bake(root);
            head = root.createPartLookup().apply("head");
            body = root.createPartLookup().apply("body");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof Doing s)) return;
            float pitch = s.xRot * Mth.DEG_TO_RAD;
            if (s.busy >= 0) {
                shoot.apply(s.busy, 1);
                // It leans back to aim at whoever's flying.
                body.xRot += pitch * 0.8f * Mth.clamp(Math.min(s.busy / 300f, (1650 - s.busy) / 400f), 0, 1);
                return;
            }
            long now = (long) (s.ageInTicks * 50);
            idle.apply(now, 1 - going(s));
            move.apply(now, going(s));
            head.yRot += Mth.clamp(s.yRot, -50, 50) * Mth.DEG_TO_RAD;
            head.xRot += pitch * 0.7f;
        }
    }

    private static final class PriestBody extends HierophantModel {
        private final KeyframeAnimation idle, move, raise, ward, struck;
        private final ModelPart head;

        PriestBody(ModelPart root) {
            super(root);
            idle = HierophantAnimations.IDLE.bake(root);
            move = HierophantAnimations.MOVE.bake(root);
            raise = HierophantAnimations.RAISE.bake(root);
            ward = HierophantAnimations.WARD.bake(root);
            struck = HierophantAnimations.STRUCK.bake(root);
            head = root.createPartLookup().apply("head");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof Doing s)) return;
            long now = (long) (s.ageInTicks * 50);
            if (s.breaking >= 0) struck.apply(s.breaking, 1);
            else if (s.busy >= 0) raise.apply(s.busy, 1);
            else if (s.wards) ward.apply(now, 1);
            else {
                idle.apply(now, 1 - going(s));
                move.apply(now, going(s));
                head.yRot += Mth.clamp(s.yRot, -50, 50) * Mth.DEG_TO_RAD;
                head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.7f;
            }
        }
    }

    /** The spear out of a Spear Bearer's hand. */
    private static final class Thrown extends EntityRenderer<Javelin, ArrowRenderState> {
        private final Model<Unit> spear;

        Thrown(EntityRendererProvider.Context context) {
            super(context);
            ModelPart part = context.bakeLayer(SPEAR).createPartLookup().apply("spear");
            part.setInitialPose(PartPose.ZERO);
            part.resetPose();
            spear = new Model.Simple(part, RenderTypes::entityCutout);
        }

        @Override
        public void submit(ArrowRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            pose.rotateDegrees(Axis.YP, state.yRot + 180);
            pose.rotateDegrees(Axis.XP, state.xRot);
            collector.submitModel(spear, Unit.INSTANCE, pose, skin("spear_bearer"), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            collector.order(1).submitModel(spear, Unit.INSTANCE, pose, RenderTypes.entityTranslucentEmissive(skin("spear_bearer_glow")), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            pose.popPose();
            super.submit(state, pose, collector, camera);
        }

        @Override
        protected AABB getBoundingBoxForCulling(Javelin e, float partial) {
            return super.getBoundingBoxForCulling(e, partial).inflate(1.5);
        }

        @Override
        public ArrowRenderState createRenderState() {
            return new ArrowRenderState();
        }

        @Override
        public void extractRenderState(Javelin e, ArrowRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.xRot = e.getXRot(partial);
            state.yRot = e.getYRot(partial);
        }
    }

    private static final class HoundBody extends HoundModel {
        private final KeyframeAnimation idle, run, seize, hold, death, fidget;
        private final ModelPart head;

        HoundBody(ModelPart root) {
            super(root);
            idle = HoundAnimations.IDLE.bake(root);
            run = HoundAnimations.MOVE.bake(root);
            seize = HoundAnimations.SEIZE.bake(root);
            hold = HoundAnimations.HOLD.bake(root);
            death = HoundAnimations.DEATH.bake(root);
            fidget = HoundAnimations.FIDGET.bake(root);
            head = root.createPartLookup().apply("head");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof Doing s)) return;
            if (s.dying >= 0) {
                death.apply(s.dying, 1);
                return;
            }
            if (s.striking >= 0) seize.apply(s.striking, 1);
            else if (s.busy >= 0) hold.apply(s.busy, 1);
            else {
                long now = (long) (s.ageInTicks * 50);
                rest(s, idle, fidget, 1 - going(s));
                run.apply(now, going(s));
                head.yRot += Mth.clamp(s.yRot, -40, 40) * Mth.DEG_TO_RAD * 0.7f;
            }
        }
    }

    private static String name(Twin.Role role) {
        return switch (role) {
            case SHIELD, SPEAR -> role.name().toLowerCase(Locale.ROOT) + "_bearer";
            default -> role.name().toLowerCase(Locale.ROOT);
        };
    }
}
