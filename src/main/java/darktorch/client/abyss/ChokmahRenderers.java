package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.WheelEyeBlock;
import darktorch.abyss.mob.ChokmahMobs;
import darktorch.abyss.mob.GreaterOphan;
import darktorch.abyss.mob.LesserOphan;
import darktorch.client.GreaterOphanAnimations;
import darktorch.client.GreaterOphanModel;
import darktorch.client.LesserOphanAnimations;
import darktorch.client.LesserOphanModel;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.zombie.BabyZombieModel;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.SpiderEyesLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/** How Chokmah's creatures and the wheels' eyes are drawn, and Keter's one runner. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ChokmahRenderers {
    private ChokmahRenderers() {}

    private static final ModelLayerLocation OPHAN = new ModelLayerLocation(DarkTorchMod.id("lesser_ophan"), "main"), GREATER = new ModelLayerLocation(DarkTorchMod.id("greater_ophan"), "main");
    private static final ContextKey<Long> HASH = new ContextKey<>(DarkTorchMod.id("ophan_eye"));
    private static final ModelLayerLocation LIDLESS = new ModelLayerLocation(DarkTorchMod.id("lidless"), "main");
    static final ContextKey<Boolean> READS = new ContextKey<>(DarkTorchMod.id("reads"));

    /** Render data is wiped after a renderer fills its state in, so which eye is whose is added here, once that's done. */
    @SubscribeEvent
    public static void states(net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(GreyZombie.class, (e, state) -> {
            remember(e, state);
            state.setRenderData(READS, e instanceof ChokmahMobs.GreyZombie z && z.reads());
        });
        event.registerEntityModifier(GreySkeleton.class, ChokmahRenderers::remember);
        event.registerEntityModifier(GreySpider.class, ChokmahRenderers::remember);
        event.registerEntityModifier(GreyCreeper.class, ChokmahRenderers::remember);
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BackstabberRenderer.LAYER, BackstabberRenderer::body);
        event.registerLayerDefinition(LIDLESS, darktorch.client.LidlessModel::createBodyLayer);
        event.registerLayerDefinition(AshRunnerRenderer.LAYER, darktorch.client.AshRunnerModel::createBodyLayer);
        event.registerLayerDefinition(OPHAN, LesserOphanModel::createBodyLayer);
        event.registerLayerDefinition(LiftOphanRenderer.LAYER, darktorch.client.LiftOphanModel::createBodyLayer);
        event.registerLayerDefinition(GREATER, GreaterOphanModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(darktorch.abyss.AshRunner.TYPE.get(), AshRunnerRenderer::new);
        // What's hit when a small find breaks has nothing to see: the find's own pieces are what's seen.
        event.registerEntityRenderer(darktorch.abyss.FindPart.TYPE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(darktorch.abyss.KeepsakeSeat.TYPE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ChokmahMobs.ZOMBIE.get(), GreyZombie::new);
        event.registerEntityRenderer(ChokmahMobs.LIDLESS.get(), Lidless::new);
        event.registerEntityRenderer(ChokmahMobs.BACKSTABBER.get(), BackstabberRenderer::new);
        event.registerEntityRenderer(ChokmahMobs.SKELETON.get(), GreySkeleton::new);
        event.registerEntityRenderer(ChokmahMobs.SPIDER.get(), GreySpider::new);
        event.registerEntityRenderer(ChokmahMobs.CREEPER.get(), GreyCreeper::new);
        event.registerEntityRenderer(ChokmahMobs.LESSER_OPHAN.get(), Ophan::new);
        event.registerEntityRenderer(ChokmahMobs.LIFT_OPHAN.get(), LiftOphanRenderer::new);
        event.registerEntityRenderer(ChokmahMobs.GREATER_OPHAN.get(), Greater::new);
        event.registerBlockEntityRenderer(AbyssBlocks.GATE_ENTITY.get(), c -> new GateRenderer());
        KeepsakeRenderers.register(event);
        event.registerBlockEntityRenderer(AbyssBlocks.WHEEL_EYE_ENTITY.get(), c -> new WheelEye());
        event.registerBlockEntityRenderer(AbyssBlocks.GREAT_SWORD.get(), c -> new GreatSwordRenderer());
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/chokmah/" + name + ".png");
    }

    private static double time(LivingEntityRenderState state) {
        return state.ageInTicks;
    }

    // ---- The eye each of them carries ----

    /** A place an eye can sit: a part of the model, a point on it in model pixels, which way it faces, and how big. */
    private record Spot(String part, float x, float y, float z, float yaw, float pitch, float size) {
        static Spot front(String part, float x, float y, float z, float size) {
            return new Spot(part, x, y, z, 180, 0, size);
        }

        static Spot back(String part, float x, float y, float z, float size) {
            return new Spot(part, x, y, z, 0, 0, size);
        }
    }

    private static final List<Spot> ZOMBIE = List.of(Spot.front("head", 0, -6, -4.1f, 2.2f), Spot.front("body", 0, 4, -2.1f, 2.6f), Spot.front("body", 2, 9, -2.1f, 1.8f), Spot.back("body", 0, 4, 2.1f, 2.6f),
            Spot.back("head", 0, -4, 4.1f, 2.4f), new Spot("right_arm", -3.1f, 0, 0, -90, 0, 1.8f), new Spot("left_arm", 3.1f, 0, 0, 90, 0, 1.8f), Spot.front("right_leg", 0, 5, -2.1f, 1.6f),
            new Spot("head", 0, -8.1f, 0, 0, -90, 2.6f));
    private static final List<Spot> SKELETON = List.of(Spot.front("head", 0, -6.2f, -4.1f, 2.2f), Spot.front("body", 0, 4, -2.1f, 2.4f), Spot.back("body", 0, 4, 2.1f, 2.4f), Spot.back("head", 0, -4, 4.1f, 2.4f),
            new Spot("head", -4.1f, -4, 0, -90, 0, 2), new Spot("head", 4.1f, -4, 0, 90, 0, 2), new Spot("head", 0, -8.1f, 0, 0, -90, 2.6f));
    private static final List<Spot> CREEPER = List.of(Spot.front("head", 0, -6.6f, -4.1f, 1.6f), Spot.front("body", 0, 4, -2.1f, 2.4f), Spot.front("body", 0, 9, -2.1f, 1.8f), Spot.back("body", 0, 5, 2.1f, 2.6f),
            Spot.back("head", 0, -4, 4.1f, 2.4f), new Spot("head", -4.1f, -4, 0, -90, 0, 2.2f), new Spot("head", 4.1f, -4, 0, 90, 0, 2.2f), new Spot("head", 0, -8.1f, 0, 0, -90, 2.6f));
    private static final List<Spot> SPIDER = List.of(Spot.front("head", 0, -1.5f, -8.1f, 1.8f), new Spot("head", 0, -4.1f, -4, 0, -90, 2.4f), new Spot("body1", 0, -4.1f, 0, 0, -90, 3f), Spot.back("body1", 0, 0, 6.1f, 2.6f),
            new Spot("body1", -5.1f, 0, 0, -90, 0, 2.2f), new Spot("body1", 5.1f, 0, 0, 90, 0, 2.2f));

    /** Star specks over the skin and the one eye, both at full brightness. */
    private static final class Marks<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
        private final Identifier specks;
        private final List<Spot> spots;

        Marks(RenderLayerParent<S, M> parent, String name, List<Spot> spots) {
            super(parent);
            this.specks = skin(name + "_specks");
            this.spots = spots;
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
            if (!state.isInvisible && !state.isBaby)
                collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(specks), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            long hash = state.getRenderDataOrDefault(HASH, 0L);
            Spot spot = spots.get((int) Math.floorMod(hash >>> 5, (long) spots.size()));
            ModelPart root = getParentModel().root();
            if (!root.hasChild(spot.part)) return;
            // The renderer sets the model up again when it draws, so pose it for this mob before reading where the part is.
            getParentModel().setupAnim(state);
            pose.pushPose();
            root.translateAndRotate(pose);
            root.getChild(spot.part).translateAndRotate(pose);
            pose.translate(spot.x / 16, spot.y / 16, spot.z / 16);
            pose.rotate(Axis.YP.rotationDegrees(spot.yaw));
            pose.rotate(Axis.XP.rotationDegrees(spot.pitch));
            // Models are built upside down.
            pose.rotate(Axis.ZP.rotationDegrees(180));
            double t = time(state);
            collector.order(2).submitCustomGeometry(pose, AbyssSky.SOLID, (p, out) -> EyeArt.draw(p, out, EyeArt.Look.of(hash), spot.size / 16, t, hash, true, EyeArt.GREY, light));
            pose.popPose();
        }
    }

    private static void remember(LivingEntity e, LivingEntityRenderState state) {
        state.setRenderData(HASH, e.getUUID().getLeastSignificantBits() ^ e.getUUID().getMostSignificantBits());
    }

    /** What it's reading, and the leaf it's turning. */
    private static final class Book extends ZombieModel<ZombieRenderState> {
        private final ModelPart leaf;

        Book(ModelPart root) {
            super(root);
            leaf = root.getChild("body").getChild("book").getChild("leaf");
        }

        @Override
        public void setupAnim(ZombieRenderState state) {
            super.setupAnim(state);
            float t = Grown.Zombie.turning(state);
            leaf.visible = t > 0 && t < 1;
            leaf.yRot = -0.2f - 2.75f * Mth.clamp(t * 1.25f - 0.12f, 0, 1);
        }
    }

    private static final class GreyZombie extends AbstractZombieRenderer<Zombie, ZombieRenderState, ZombieModel<ZombieRenderState>> {
        GreyZombie(EntityRendererProvider.Context context) {
            super(context, Grown.Zombie.grey(context.bakeLayer(Grown.ZOMBIE)), new BabyZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE_BABY)),
                    ArmorModelSet.bake(ModelLayers.ZOMBIE_ARMOR, context.getModelSet(), ZombieModel::new), ArmorModelSet.bake(ModelLayers.ZOMBIE_BABY_ARMOR, context.getModelSet(), BabyZombieModel::new));
            addLayer(new Marks<>(this, "grey_zombie", ZOMBIE));
            addLayer(new AddedParts<>(this, new Book(context.bakeLayer(MalkuthRenderers.layer("reader"))), MalkuthRenderers.skin("reader_parts"), MalkuthRenderers.skin("reader_parts_glow"), s -> false, s -> s.getRenderDataOrDefault(READS, false)));
        }

        @Override
        public ZombieRenderState createRenderState() {
            return new ZombieRenderState();
        }

        @Override
        public Identifier getTextureLocation(ZombieRenderState state) {
            return skin(state.isBaby ? "zombie_baby" : "grey_zombie");
        }
    }

    /** Buried, it's flush with the dust and only its eyes are over it. */
    private static final class Lidless extends net.minecraft.client.renderer.entity.MobRenderer<ChokmahMobs.Lidless, LidlessState, LidlessBody> {
        Lidless(EntityRendererProvider.Context context) {
            super(context, new LidlessBody(context.bakeLayer(LIDLESS)), 0.7f);
            Identifier glow = DarkTorchMod.id("textures/entity/chokmah/lidless_glow.png");
            addLayer(NetzachRenderers.glow(this, s -> s.dying < 0 || s.dying < 12 ? glow : null));
        }

        @Override
        public LidlessState createRenderState() {
            return new LidlessState();
        }

        @Override
        public void extractRenderState(ChokmahMobs.Lidless e, LidlessState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.out = e.out(partial);
            s.buried = e.buried();
            s.strikes = e.getSwingAnimation(partial);
            s.dying = e.deathTime > 0 ? e.deathTime + partial - 1 : -1;
            s.deathTime = 0;
            s.hasRedOverlay = e.hurtTime > 0;
            if (s.buried) s.shadowRadius = 0;
        }

        @Override
        protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(ChokmahMobs.Lidless e, float partial) {
            return super.getBoundingBoxForCulling(e, partial).inflate(1.5);
        }

        @Override
        public Identifier getTextureLocation(LidlessState state) {
            return DarkTorchMod.id("textures/entity/chokmah/lidless.png");
        }
    }

    private static final class LidlessState extends LivingEntityRenderState {
        float out, strikes, dying = -1;
        boolean buried;
    }

    private static final class LidlessBody extends darktorch.client.LidlessModel {
        private final net.minecraft.client.animation.KeyframeAnimation buried, rise, idle, move, strike, death;

        LidlessBody(ModelPart root) {
            super(root);
            buried = darktorch.client.LidlessAnimations.BURIED.bake(root);
            rise = darktorch.client.LidlessAnimations.RISE.bake(root);
            idle = darktorch.client.LidlessAnimations.IDLE.bake(root);
            move = darktorch.client.LidlessAnimations.MOVE.bake(root);
            strike = darktorch.client.LidlessAnimations.STRIKE.bake(root);
            death = darktorch.client.LidlessAnimations.DEATH.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof LidlessState s)) return;
            if (s.dying >= 0) death.apply((long) (s.dying / 20 * darktorch.client.LidlessAnimations.DEATH.lengthInSeconds() * 1000), 1);
            else if (s.buried) buried.apply((long) (s.ageInTicks * 50) % (long) (darktorch.client.LidlessAnimations.BURIED.lengthInSeconds() * 1000), 1);
            else if (s.out < 1) rise.apply((long) (s.out * darktorch.client.LidlessAnimations.RISE.lengthInSeconds() * 1000), 1);
            else {
                float walks = Math.min(1, s.walkAnimationSpeed * 3);
                move.applyWalk(s.walkAnimationPos, walks, 2.4f, 1);
                idle.apply((long) (s.ageInTicks * 50) % (long) (darktorch.client.LidlessAnimations.IDLE.lengthInSeconds() * 1000), 1 - walks);
                // From where it's drawn back: the blow is dealt as this begins.
                if (s.strikes > 0) strike.apply((long) (420 + s.strikes * 530), 1);
            }
        }
    }

    private static final class GreySkeleton extends AbstractSkeletonRenderer<Skeleton, SkeletonRenderState> {
        GreySkeleton(EntityRendererProvider.Context context) {
            super(context, ModelLayers.SKELETON_ARMOR, new Grown.Skeleton(context.bakeLayer(Grown.SKELETON)));
            addLayer(new Marks<>(this, "grey_skeleton", SKELETON));
        }

        @Override
        public SkeletonRenderState createRenderState() {
            return new SkeletonRenderState();
        }

        @Override
        public Identifier getTextureLocation(SkeletonRenderState state) {
            return skin("grey_skeleton");
        }
    }

    private static final class GreySpider extends SpiderRenderer<ChokmahMobs.GreySpider> {
        GreySpider(EntityRendererProvider.Context context) {
            super(context);
            model = new Grown.Spider(context.bakeLayer(Grown.SPIDER));
            layers.removeIf(l -> l instanceof SpiderEyesLayer);
            addLayer(new Marks<>(this, "grey_spider", SPIDER));
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("grey_spider");
        }
    }

    private static final class GreyCreeper extends CreeperRenderer {
        GreyCreeper(EntityRendererProvider.Context context) {
            super(context);
            model = new Grown.Creeper(context.bakeLayer(Grown.CREEPER));
            addLayer(new Marks<>(this, "grey_creeper", CREEPER));
        }

        @Override
        public Identifier getTextureLocation(CreeperRenderState state) {
            return skin("grey_creeper");
        }
    }

    // ---- Lesser Ophanim ----

    private static final class GreaterState extends LivingEntityRenderState {
        List<OphanGaze.Line> threads = List.of();
        float warned, high, age, lastAge, fire;
        @Nullable Integer warning;
        GreaterOphan.Show show = GreaterOphan.Show.TURNING, last = GreaterOphan.Show.TURNING;
        int aims, moves;
        boolean roused, chest;
    }

    private static final class OphanState extends LivingEntityRenderState {
        LesserOphan.Kind kind = LesserOphan.Kind.GAZE;
        boolean acting;
        float since;
    }

    private static final class OphanModel extends LesserOphanModel {
        private static final AnimationDefinition[] IDLE = {LesserOphanAnimations.GAZE_IDLE, LesserOphanAnimations.EMBER_IDLE, LesserOphanAnimations.GRACE_IDLE, LesserOphanAnimations.SUNFALL_IDLE, LesserOphanAnimations.PULL_IDLE};
        private static final AnimationDefinition[] ATTACK = {LesserOphanAnimations.GAZE_ATTACK, LesserOphanAnimations.EMBER_ATTACK, LesserOphanAnimations.GRACE_ATTACK, LesserOphanAnimations.SUNFALL_ATTACK, LesserOphanAnimations.PULL_ATTACK};
        private final ModelPart ophan;
        private final KeyframeAnimation[] idle = new KeyframeAnimation[5], attack = new KeyframeAnimation[5];

        OphanModel(ModelPart root) {
            super(root);
            ophan = root.getChild("ophan");
            for (int i = 0; i < 5; i++) {
                idle[i] = IDLE[i].bake(root);
                attack[i] = ATTACK[i].bake(root);
            }
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof OphanState s)) return;
            // A floor's own has the rings of Sunfall, in its own colours.
            LesserOphan.Kind shape = s.kind.own() ? LesserOphan.Kind.SUNFALL : s.kind;
            int k = shape.ordinal();
            for (LesserOphan.Kind each : LesserOphan.Kind.values()) if (!each.own()) ophan.getChild(each.name().toLowerCase(java.util.Locale.ROOT)).visible = each == shape;
            if (s.acting) attack[k].apply((long) (s.since * 50), 1f);
            else idle[k].apply((long) (s.ageInTicks * 50), 1f);
        }
    }

    private static final class Ophan extends MobRenderer<LesserOphan, LivingEntityRenderState, LesserOphanModel> {
        Ophan(EntityRendererProvider.Context context) {
            super(context, new OphanModel(context.bakeLayer(OPHAN)), 0f);
            addLayer(new RenderLayer<LivingEntityRenderState, LesserOphanModel>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                    collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(skin(sheet(state) + "_glow")), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            });
        }

        /** Chokmah's five share a sheet. */
        private static String sheet(LivingEntityRenderState state) {
            LesserOphan.Kind kind = ((OphanState) state).kind;
            return kind.own() ? "lesser_ophan_" + kind.name().toLowerCase(java.util.Locale.ROOT) : "lesser_ophan";
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new OphanState();
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin(sheet(state));
        }

        @Override
        public void extractRenderState(LesserOphan e, LivingEntityRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            OphanState s = (OphanState) state;
            s.kind = e.kind();
            s.acting = e.acting();
            if (s.acting && e.actingSince < 0) e.actingSince = e.tickCount;
            if (!s.acting) e.actingSince = -1;
            s.since = s.acting ? e.tickCount - e.actingSince + partial : 0;
        }
    }

    /** The whole of the Greater Ophan, or the fire of one ring of it, since each ring burns in a colour of its own. */
    private static final class GreaterMoves extends GreaterOphanModel {
        private static final List<String> RINGS = List.of("outer", "middle", "inner");
        private static final AnimationDefinition[] MOVES = {GreaterOphanAnimations.ASLEEP, GreaterOphanAnimations.WAKE, GreaterOphanAnimations.TURNING, GreaterOphanAnimations.FACE_ON,
                GreaterOphanAnimations.TUMBLING, GreaterOphanAnimations.LOOSE, GreaterOphanAnimations.DRAW, GreaterOphanAnimations.SINK, GreaterOphanAnimations.UNWATCHED,
                GreaterOphanAnimations.RISE, GreaterOphanAnimations.DEATH};
        private final KeyframeAnimation[] moves = new KeyframeAnimation[MOVES.length];
        private final ModelPart[] ring = new ModelPart[3], fire = new ModelPart[3];
        private final int only;

        GreaterMoves(ModelPart root, int only) {
            super(root);
            this.only = only;
            for (int i = 0; i < 3; i++) {
                ring[i] = root.getChild("ophan").getChild(RINGS.get(i));
                fire[i] = ring[i].getChild("fire_" + RINGS.get(i));
                ring[i].visible = only < 0 || only == i;
            }
            for (int i = 0; i < MOVES.length; i++) moves[i] = MOVES[i].bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            GreaterState s = (GreaterState) state;
            float k = Mth.clamp(s.age / 4, 0, 1);
            if (k < 1) moves[s.last.ordinal()].apply((long) (s.lastAge * 50), 1 - k);
            moves[s.show.ordinal()].apply((long) (s.age * 50), k);
            // The flames stand only on a ring that burns.
            for (int i = 0; i < 3; i++) fire[i].visible = s.fire > (only < 0 ? 0.5f : 0) && (i < 2 || s.roused);
            // Under it stands its chest: the smallest ring comes down on the lid.
            if (s.show == GreaterOphan.Show.DEATH && s.chest) ring[2].y -= 14 * Mth.clamp((s.age - 30) / 10, 0, 1);
        }
    }

    private static final class Greater extends MobRenderer<GreaterOphan, LivingEntityRenderState, GreaterOphanModel> {
        private static final int ROUSED = 0xFFE9B0;

        Greater(EntityRendererProvider.Context context) {
            super(context, new GreaterMoves(context.bakeLayer(GREATER), -1), 0f);
            Identifier glow = skin("greater_ophan_glow"), core = skin("greater_ophan_core");
            GreaterMoves[] rings = new GreaterMoves[3];
            for (int i = 0; i < 3; i++) rings[i] = new GreaterMoves(context.bakeLayer(GREATER), i);
            addLayer(new RenderLayer<LivingEntityRenderState, GreaterOphanModel>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                    GreaterState s = (GreaterState) state;
                    if (s.isInvisible || s.fire <= 0) return;
                    for (int i = 0; i < (s.roused ? 3 : 2); i++) {
                        int colour = i == 0 ? s.aims : i == 1 ? s.moves : ROUSED;
                        collector.order(1).submitModel(rings[i], state, pose, RenderTypes.entityTranslucentEmissive(glow), light, OverlayTexture.NO_OVERLAY, ARGB.color(s.fire, colour), null, state.outlineColor);
                        // White-hot at the heart, with a little of its colour left.
                        collector.order(2).submitModel(rings[i], state, pose, RenderTypes.entityTranslucentEmissive(core), light, OverlayTexture.NO_OVERLAY,
                                ARGB.color(s.fire * 0.8f, ARGB.srgbLerp(0.65f, colour, 0xFFFFFF)), null, 0);
                    }
                }
            });
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new GreaterState();
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("greater_ophan");
        }

        /** It doesn't tip over when it dies: its rings fall. */
        @Override
        protected float getFlipDegrees() {
            return 0;
        }

        @Override
        public void extractRenderState(GreaterOphan e, LivingEntityRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            GreaterState g = (GreaterState) state;
            if (e.show != null) {
                g.show = e.show;
                g.last = e.shown;
            }
            g.age = e.tickCount - e.showSince + partial;
            g.lastAge = e.tickCount - e.shownSince + partial;
            g.fire = switch (g.show) {
                case SINK -> Mth.clamp(1 - g.age / GreaterOphan.SINK, 0, 1);
                case RISE -> Mth.clamp(g.age / GreaterOphan.RISE, 0, 1);
                case UNWATCHED -> 0;
                case DEATH -> g.last == GreaterOphan.Show.UNWATCHED ? 0 : Mth.clamp(1 - g.age / 10, 0, 1);
                default -> 1;
            };
            g.roused = e.form() >= 2;
            g.aims = GreaterOphan.colour(e.aims());
            g.moves = GreaterOphan.colour(e.moves());
            if (g.show == GreaterOphan.Show.DEATH) {
                state.hasRedOverlay = false;
                g.chest = darktorch.abyss.FloorChestBlock.is(e.level().getBlockState(e.blockPosition()));
            }
            g.threads = OphanGaze.lines(e, partial);
            g.high = e.getBbHeight() / 2;
            g.warned = e.warned + partial;
            g.warning = e.posture() == GreaterOphan.FACE_ON ? (Integer) g.aims : e.posture() == GreaterOphan.TUMBLING ? (Integer) g.moves : null;
        }

        @Override
        public void submit(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(state, pose, collector, camera);
            GreaterState g = (GreaterState) state;
            pose.pushPose();
            pose.translate(0, g.high, 0);
            OphanGaze.draw(pose, collector, g.threads, g.ageInTicks, g.warned, g.warning);
            pose.popPose();
        }

        /** Its threads run a long way out from it. */
        @Override
        public boolean shouldRender(GreaterOphan e, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z, float partial) {
            for (GreaterOphan.Thread t : e.threads) if (t.from != null) return true;
            return super.shouldRender(e, frustum, x, y, z, partial);
        }
    }

    // ---- Eyes on the wheels ----

    private static final class EyeState extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        EyeArt.Look look;
        @Nullable Vec3 at;
        long hash;
        double time;
    }

    private static final class WheelEye implements BlockEntityRenderer<WheelEyeBlock.Eye, EyeState> {
        @Override
        public EyeState createRenderState() {
            return new EyeState();
        }

        @Override
        public void extractRenderState(WheelEyeBlock.Eye eye, EyeState state, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
            BlockEntityRenderer.super.extractRenderState(eye, state, partial, camera, breaking);
            state.facing = eye.getBlockState().getValue(WheelEyeBlock.FACING);
            state.look = EyeArt.Look.of(eye.getBlockPos().getX());
            state.at = Vec3.atCenterOf(eye.getBlockPos()).closerThan(camera, 48) ? OphanGaze.from(eye.getBlockPos(), camera, partial) : null;
            state.hash = eye.getBlockPos().asLong() * 0x9E3779B97F4A7C15L >>> 17;
            state.time = Minecraft.getInstance().level.getGameTime() + partial;
        }

        @Override
        public void submit(EyeState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            pose.translate(0.5, 0.5, 0.5);
            Direction f = state.facing;
            if (f.getAxis().isVertical()) pose.rotate(Axis.XP.rotationDegrees(f == Direction.UP ? -90 : 90));
            else pose.rotate(Axis.YP.rotationDegrees(-f.toYRot()));
            pose.translate(0, 0, 0.503);
            // No two sit the same in their sockets: each is rolled over, and tipped to one side. The round ones tip further.
            float tip = state.look == EyeArt.Look.ICON ? 0 : 1;
            pose.rotate(Axis.ZP.rotationDegrees(((state.hash & 255) / 255f - 0.5f) * 80));
            pose.rotate(Axis.XP.rotationDegrees(((state.hash >> 8 & 255) / 255f - 0.5f) * 36 * tip));
            pose.rotate(Axis.YP.rotationDegrees(((state.hash >> 16 & 255) / 255f - 0.5f) * 36 * tip));
            float size = 0.36f + 0.11f * (state.hash >> 24 & 255) / 255f;
            collector.submitCustomGeometry(pose, AbyssSky.SOLID, (p, out) -> EyeArt.draw(p, out, state.look, size, state.time, state.hash, state.at, EyeArt.WHEEL, state.lightCoords));
            pose.popPose();
        }
    }
}
