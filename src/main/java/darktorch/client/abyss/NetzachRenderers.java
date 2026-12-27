package darktorch.client.abyss;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.PlayerSkin;
import com.google.common.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Bodies;
import darktorch.abyss.mob.GardenQueen;
import darktorch.abyss.mob.NetzachMobs;
import darktorch.abyss.mob.Raven;
import darktorch.abyss.mob.RisenPlayer;
import darktorch.abyss.mob.WeaverWeb;
import darktorch.client.CanopyWeaverAnimations;
import darktorch.client.CanopyWeaverModel;
import darktorch.client.FierySerpentAnimations;
import darktorch.client.FierySerpentModel;
import darktorch.client.GardenQueenAnimations;
import darktorch.client.GardenQueenModel;
import darktorch.client.HedgeMimicAnimations;
import darktorch.client.HedgeMimicModel;
import darktorch.client.RavenAnimations;
import darktorch.client.RavenModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.model.monster.zombie.BabyZombieModel;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import org.jspecify.annotations.Nullable;

/** How Netzach's creatures look, living and otherwise. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class NetzachRenderers {
    private NetzachRenderers() {}

    private static final ModelLayerLocation SERPENT = new ModelLayerLocation(DarkTorchMod.id("fiery_serpent"), "main"), RAVEN = new ModelLayerLocation(DarkTorchMod.id("raven"), "main"), HEDGE = new ModelLayerLocation(DarkTorchMod.id("hedge_mimic"), "main"), QUEEN = new ModelLayerLocation(DarkTorchMod.id("garden_queen"), "main"), WEAVER = new ModelLayerLocation(DarkTorchMod.id("canopy_weaver"), "main"),
            ARK = new ModelLayerLocation(DarkTorchMod.id("little_ark"), "main"), SHIP = new ModelLayerLocation(DarkTorchMod.id("folding_boat"), "main"), SHIP_DRY = new ModelLayerLocation(DarkTorchMod.id("folding_boat"), "dry");
    static final ContextKey<Wound> WOUND = new ContextKey<>(DarkTorchMod.id("bramble"));

    /** How far down a body is, 1 lying and 0 up; how much bramble is on it; and whether there are birds in it. */
    record Wound(float down, float grown, boolean ridden, float tall, float wide) {}

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SERPENT, FierySerpentModel::createBodyLayer);
        event.registerLayerDefinition(RAVEN, RavenModel::createBodyLayer);
        event.registerLayerDefinition(QUEEN, GardenQueenModel::createBodyLayer);
        event.registerLayerDefinition(WEAVER, CanopyWeaverModel::createBodyLayer);
        event.registerLayerDefinition(HydraRenderers.LAYER, darktorch.client.HydraHeadModel::createBodyLayer);
        event.registerLayerDefinition(HydraRenderers.BODY, darktorch.client.HydraBodyModel::createBodyLayer);
        event.registerLayerDefinition(ARK, darktorch.client.ArkModel::createBodyLayer);
        event.registerLayerDefinition(SHIP, darktorch.client.LongshipModel::createBodyLayer);
        event.registerLayerDefinition(SHIP_DRY, Longship::dry);
        event.registerLayerDefinition(HEDGE, HedgeMimicModel::createBodyLayer);
        event.registerLayerDefinition(Locusts.LAYER, darktorch.client.LocustModel::createBodyLayer);
        GardenDead.layers(event);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(NetzachMobs.HUSK.get(), c -> new Husk(c));
        event.registerEntityRenderer(NetzachMobs.HOLLOW.get(), GardenDead.Hollow::new);
        event.registerEntityRenderer(NetzachMobs.BLOSSOM.get(), GardenDead.BlossomSkull::new);
        event.registerEntityRenderer(NetzachMobs.WEAVER.get(), Spinner::new);
        event.registerEntityRenderer(NetzachMobs.SERPENT.get(), Snake::new);
        event.registerEntityRenderer(NetzachMobs.MIMIC.get(), Hedge::new);
        event.registerEntityRenderer(NetzachMobs.RAVEN.get(), Bird::new);
        event.registerEntityRenderer(NetzachMobs.QUEEN.get(), Queen::new);
        event.registerEntityRenderer(NetzachMobs.RISEN.get(), Risen::new);
        event.registerEntityRenderer(NetzachMobs.SLEEPWALKER.get(), Walker::new);
        event.registerEntityRenderer(NetzachMobs.LITTLE_ARK.get(), ArkLook::new);
        event.registerEntityRenderer(NetzachMobs.PINNING_ARROW.get(), c -> new Shafts(c, "pinning", false));
        event.registerEntityRenderer(NetzachMobs.SPLITTING_ARROW.get(), c -> new Shafts(c, "splitting", false));
        event.registerEntityRenderer(NetzachMobs.LAMP_ARROW.get(), c -> new Shafts(c, "lamp", true));
        event.registerEntityRenderer(NetzachMobs.FOLDING_BOAT.get(), Longship::new);
        event.registerEntityRenderer(NetzachMobs.WEB.get(), Web::new);
        event.registerEntityRenderer(NetzachMobs.SWARM.get(), NoopRenderer::new);
        event.registerEntityRenderer(NetzachMobs.HYDRA.get(), HydraRenderers.Body::new);
        event.registerEntityRenderer(NetzachMobs.HYDRA_POD.get(), NoopRenderer::new);
        event.registerEntityRenderer(NetzachMobs.HYDRA_HEAD.get(), HydraRenderers.Head::new);
        event.registerEntityRenderer(NetzachMobs.SEVERED_HEAD.get(), HydraRenderers.Severed::new);
        event.registerEntityRenderer(NetzachMobs.HYDRA_GLOB.get(), HydraRenderers.Glob::new);
    }

    static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/netzach/" + name + ".png");
    }

    // ---- What's lying down, getting up, or walking about when it shouldn't be ----

    @SubscribeEvent
    public static void states(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {}, NetzachRenderers::fallen);
    }

    private static void fallen(LivingEntity e, LivingEntityRenderState state) {
        Bodies.Body b = Bodies.of(e);
        if (b == null) {
            state.setRenderData(WOUND, null);
            return;
        }
        double left = b.until() - e.level().getGameTime() - state.partialTick;
        float down = b.does() == Bodies.Does.LIES ? 1 : b.does() == Bodies.Does.RISES ? (float) Math.clamp(left / Bodies.RISES, 0, 1) : 0;
        float grown = b.does() == Bodies.Does.LIES ? (float) Math.clamp(1 - left / Bodies.LIES, 0, 1) : 1;
        if (down > 0) {
            // It comes up in jerks, not all at once.
            float jerk = b.does() == Bodies.Does.RISES ? (float) (Math.sin(down * 26) * 0.05 * down) : 0, flat = Math.clamp(Mth.sqrt(down) + jerk, 0, 1);
            state.deathTime = 1 + flat * flat * 12.5f;
            state.hasRedOverlay = false;
            state.walkAnimationSpeed = 0;
        }
        state.setRenderData(WOUND, new Wound(down, grown, b.ridden(), e.getDimensions(net.minecraft.world.entity.Pose.STANDING).height(), Math.min(2, e.getType().getWidth())));
    }

    private static final Identifier BRAMBLE = skin("bramble");

    @SubscribeEvent
    public static void wound(RenderLivingEvent.Post<?, ?, ?> event) {
        LivingEntityRenderState s = event.getRenderState();
        Wound w = s.getRenderData(WOUND);
        if (w == null || s.isInvisible) return;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.rotate(Axis.YP.rotationDegrees(180 - s.bodyRot));
        int light = s.lightCoords;
        float tall = s.entityType.getHeight() * s.scale, r = w.wide * 0.5f + 0.12f;
        // What stands like a person has real briars on it (GardenDead.Overgrown).
        if (GardenDead.wears(event.getRenderer().getModel(), s)) {
            // Nothing more.
        } else if (w.down > 0.4f) {
            // Lying down, it creeps over from the edges.
            boolean fell = tall > 1.2f;
            float along = Math.max(tall, w.wide), reach = 0.35f + w.grown * 0.75f;
            event.getSubmitNodeCollector().submitCustomGeometry(pose, RenderTypes.entityCutoutCull(BRAMBLE), (p, out) -> {
                for (int k = 0; k < 6; k++) {
                    // Across the body, which falls to one side of where it stood.
                    float x = along * (fell ? -0.1f - 0.15f * k : 0.4f - 0.16f * k), lean = (k * 37 % 10 - 5) * 0.03f, up = (0.28f + (k * 53 % 7) * 0.03f) * reach;
                    arch(p, out, x, lean, r * reach + 0.1f, up, light);
                }
            });
        } else {
            event.getSubmitNodeCollector().submitCustomGeometry(pose, RenderTypes.entityCutoutCull(BRAMBLE), (p, out) -> {
                for (int k = 0; k < 3; k++) band(p, out, tall * (0.22f + 0.24f * k), r * (1 - 0.08f * k), 0.16f + 0.05f * k, k * 1.3f, light);
            });
        }
        if (w.ridden && w.down < 0.4f) event.getSubmitNodeCollector().submitCustomGeometry(pose, AbyssSky.GLOW, (p, out) -> {
            for (int k = -1; k <= 1; k += 2) {
                float x = k * 0.11f, y = tall * 0.87f, z = -r - 0.02f;
                for (float[] c : new float[][] {{-0.045f, -0.045f}, {0.045f, -0.045f}, {0.045f, 0.045f}, {-0.045f, 0.045f}}) AbyssSky.vertex(p, out, x + c[0], y + c[1], z, 255, 236, 190, 1);
            }
        });
        pose.popPose();
    }

    /** A length of bramble over something lying down. */
    private static void arch(PoseStack.Pose p, VertexConsumer out, float x, float lean, float r, float up, int light) {
        int n = 4;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * i / n, b = Math.PI * (i + 1) / n;
            float z0 = (float) -Math.cos(a) * r, y0 = (float) Math.sin(a) * up, z1 = (float) -Math.cos(b) * r, y1 = (float) Math.sin(b) * up, half = 0.11f;
            face(p, out, light, x - half + lean * i, y0, z0, x + half + lean * i, y0, z0, x + half + lean * (i + 1), y1, z1, x - half + lean * (i + 1), y1, z1, i / (float) n, (i + 1) / (float) n);
        }
    }

    /** A turn of it round something standing up, higher on one side than the other. */
    private static void band(PoseStack.Pose p, VertexConsumer out, float y, float r, float tilt, float turn, int light) {
        int n = 8;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + turn, b = Math.PI * 2 * (i + 1) / n + turn;
            float x0 = (float) Math.cos(a) * r, z0 = (float) Math.sin(a) * r, x1 = (float) Math.cos(b) * r, z1 = (float) Math.sin(b) * r, y0 = y + (float) Math.sin(a - turn) * tilt, y1 = y + (float) Math.sin(b - turn) * tilt, half = 0.11f;
            face(p, out, light, x0, y0 - half, z0, x0, y0 + half, z0, x1, y1 + half, z1, x1, y1 - half, z1, i % 4 / 4f, i % 4 / 4f + 0.25f);
        }
    }

    /** Both sides of a quad, for a type that draws only the one toward you, whose first and last corners are along u. */
    private static void face(PoseStack.Pose p, VertexConsumer out, int light, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float u0, float u1) {
        float[][] v = {{ax, ay, az, u0, 1}, {bx, by, bz, u0, 0}, {cx, cy, cz, u1, 0}, {dx, dy, dz, u1, 1}};
        for (int side = 0; side < 2; side++) for (int k = 0; k < 4; k++) {
            float[] c = v[side == 0 ? k : 3 - k];
            out.addVertex(p, c[0], c[1], c[2]).setColor(-1).setUv(c[3], c[4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
        }
    }

    // ---- The plain ones ----

    private static final class Husk extends AbstractZombieRenderer<Zombie, ZombieRenderState, ZombieModel<ZombieRenderState>> {
        private static final Identifier SKIN = skin("bramble_husk"), BABY = skin("zombie_baby"), SHINES = skin("bramble_husk_glow");

        Husk(EntityRendererProvider.Context context) {
            super(context, Grown.Zombie.husk(context.bakeLayer(Grown.HUSK)), new BabyZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE_BABY)),
                    ArmorModelSet.bake(ModelLayers.ZOMBIE_ARMOR, context.getModelSet(), ZombieModel::new), ArmorModelSet.bake(ModelLayers.ZOMBIE_BABY_ARMOR, context.getModelSet(), BabyZombieModel::new));
            addLayer(glow(this, s -> s.isBaby || s.deathTime > 0 ? null : SHINES));
        }

        @Override
        public ZombieRenderState createRenderState() {
            return new ZombieRenderState();
        }

        @Override
        protected void scale(ZombieRenderState state, PoseStack pose) {
            super.scale(state, pose);
            pose.scale(1.06f, 1.06f, 1.06f);
        }

        @Override
        public Identifier getTextureLocation(ZombieRenderState state) {
            return state.isBaby ? BABY : SKIN;
        }
    }

    private static final class WeaverState extends LivingEntityRenderState {
        /** Milliseconds into each, or less than 0. */
        long striking, tugging;
        boolean comes;
        long habit;
        /** How far into the plane of its web it is, which way it's heading there, and which way its back is. */
        float hang, turn, back;
    }

    private static final class WeaverBody extends CanopyWeaverModel {
        private final KeyframeAnimation wait, tug, descend, move, bite;
        private final Ends.Habit habit;
        private final ModelPart head;
        private final List<ModelPart> arms = new ArrayList<>(), shins = new ArrayList<>();

        WeaverBody(ModelPart root) {
            super(root);
            habit = new Ends.Habit(root, CanopyWeaverAnimations.FIDGET);
            wait = CanopyWeaverAnimations.WAIT.bake(root);
            tug = CanopyWeaverAnimations.TUG.bake(root);
            descend = CanopyWeaverAnimations.DESCEND.bake(root);
            move = CanopyWeaverAnimations.MOVE.bake(root);
            bite = CanopyWeaverAnimations.BITE.bake(root);
            ModelPart rig = root.getChild("rig");
            head = rig.getChild("body").getChild("head");
            for (String side : List.of("left", "right")) for (String leg : List.of("Scout", "Hook", "Brace", "Anchor")) {
                ModelPart arm = rig.getChild(side + leg).getChild(side + leg + "_arm");
                arms.add(arm);
                shins.add(arm.getChild(side + leg + "_shin"));
            }
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof WeaverState s)) return;
            if (s.deathTime > 0) {
                // The legs fold in over it.
                float in = Math.min(1, s.deathTime / 13);
                for (int k = 0; k < arms.size(); k++) {
                    arms.get(k).zRot = Mth.lerp(in, arms.get(k).zRot, -0.35f - 0.12f * (k % 3));
                    shins.get(k).zRot = Mth.lerp(in, shins.get(k).zRot, 2.45f - 0.12f * (k % 4));
                }
                return;
            }
            if (s.striking >= 0) {
                bite.apply(s.striking, 1);
                return;
            }
            if (s.tugging >= 0) {
                tug.apply(s.tugging, 1);
                return;
            }
            long now = (long) (s.ageInTicks * 50);
            if (s.comes) {
                descend.apply(now, 1);
                return;
            }
            float going = Mth.clamp(s.walkAnimationSpeed * 2, 0, 1) * (1 - s.hang);
            wait.apply(now, (1 - going) * habit.rests(s.habit));
            move.apply(now, going);
            head.yRot += Mth.clamp(s.yRot, -40, 40) * Mth.DEG_TO_RAD * 0.5f * (1 - s.hang);
        }
    }

    private static final class Spinner extends MobRenderer<NetzachMobs.Weaver, WeaverState, WeaverBody> {
        Spinner(EntityRendererProvider.Context context) {
            super(context, new WeaverBody(context.bakeLayer(WEAVER)), 0.9f);
            addLayer(glow(this, state -> state.deathTime > 0 ? null : skin("canopy_weaver_glow")));
        }

        @Override
        protected float getFlipDegrees() {
            return 180;
        }

        @Override
        public WeaverState createRenderState() {
            return new WeaverState();
        }

        @Override
        public void extractRenderState(NetzachMobs.Weaver e, WeaverState state, float partial) {
            super.extractRenderState(e, state, partial);
            float struck = state.ageInTicks - e.struck, tugged = state.ageInTicks - e.tugged;
            state.striking = struck >= 0 && struck < 21 ? (long) (struck * 50) : -1;
            state.tugging = tugged >= 0 && tugged < 18 ? (long) (tugged * 50) : -1;
            state.comes = e.does() == NetzachMobs.Weaver.Does.COMES;
            state.hang = Mth.lerp(partial, e.hangWas, e.hang);
            state.turn = Mth.rotLerp(partial, e.turnWas, e.turn);
            state.back = e.back().toYRot();
            state.habit = Ends.habit(e, state, !state.comes && state.walkAnimationSpeed < 0.05f);
        }

        /** In its web, the web is the ground. Dead, it's on its back, and on the ground, not under it. */
        @Override
        protected void setupRotations(WeaverState state, PoseStack pose, float bodyRot, float scale) {
            if (state.deathTime > 0) pose.translate(0, 1.55f * Math.min(1, Mth.sqrt(Math.max(0, state.deathTime - 1) / 12.5f)), 0);
            pose.translate(0, state.hang * 0.5f, 0);
            super.setupRotations(state, pose, Mth.rotLerp(state.hang, bodyRot, state.back), scale);
            pose.rotate(Axis.XP.rotationDegrees(-90 * state.hang));
            pose.rotate(Axis.YP.rotationDegrees(state.turn * state.hang));
        }

        @Override
        public Identifier getTextureLocation(WeaverState state) {
            return skin("canopy_weaver");
        }
    }

    // ---- The serpents ----

    private static final class SerpentState extends LivingEntityRenderState {
        /** Milliseconds into its strike and its death, or less than 0. */
        long striking, dying, habit;
    }

    private static final class SerpentBody extends FierySerpentModel {
        private final KeyframeAnimation idle, move, strike, die;
        private final Ends.Habit habit;
        private final ModelPart head;

        SerpentBody(ModelPart root) {
            super(root);
            habit = new Ends.Habit(root, FierySerpentAnimations.FIDGET);
            idle = FierySerpentAnimations.IDLE.bake(root);
            move = FierySerpentAnimations.MOVE.bake(root);
            strike = FierySerpentAnimations.STRIKE.bake(root);
            die = FierySerpentAnimations.DIE.bake(root);
            ModelPart at = root;
            for (int k = 0; at.hasChild("link" + k); k++) at = at.getChild("link" + k);
            head = at.getChild("head");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof SerpentState s)) return;
            if (s.dying >= 0) {
                die.apply(Math.min(s.dying, 1490), 1);
                return;
            }
            if (s.striking >= 0) {
                strike.apply(s.striking, 1);
                return;
            }
            long now = (long) (s.ageInTicks * 50);
            float going = Mth.clamp(s.walkAnimationSpeed * 2, 0, 1);
            idle.apply(now, (1 - going) * habit.rests(s.habit));
            move.apply(now, going);
            head.yRot += Mth.clamp(s.yRot, -50, 50) * Mth.DEG_TO_RAD * 0.6f;
        }
    }

    private static final class Snake extends MobRenderer<NetzachMobs.Serpent, SerpentState, SerpentBody> {
        Snake(EntityRendererProvider.Context context) {
            super(context, new SerpentBody(context.bakeLayer(SERPENT)), 0.3f);
            addLayer(glow(this, state -> state.dying >= 0 ? null : skin("fiery_serpent_glow")));
        }

        /** A dead snake doesn't fall over: there's nowhere for it to fall. */
        @Override
        protected float getFlipDegrees() {
            return 0;
        }

        @Override
        public SerpentState createRenderState() {
            return new SerpentState();
        }

        @Override
        public void extractRenderState(NetzachMobs.Serpent e, SerpentState state, float partial) {
            super.extractRenderState(e, state, partial);
            float since = state.ageInTicks - e.struck;
            state.striking = since >= 0 && since < 22 ? (long) (since * 50) : -1;
            state.dying = state.deathTime > 0 ? (long) (state.deathTime * 50) : -1;
            state.habit = Ends.habit(e, state, state.walkAnimationSpeed < 0.05f);
        }

        @Override
        protected void setupRotations(SerpentState state, PoseStack pose, float bodyRot, float scale) {
            // The garden's own reckoning of how far down it is comes in after its state is made.
            Wound w = state.getRenderData(WOUND);
            if (w != null) state.dying = w.down <= 0 ? -1 : w.down < 1 ? (long) (w.down * 1490) : 1000 + (long) (w.grown * Bodies.LIES * 50);
            super.setupRotations(state, pose, bodyRot, scale);
        }

        @Override
        public Identifier getTextureLocation(SerpentState state) {
            return skin("fiery_serpent");
        }
    }

    /** What shines on something however dark it is: a sheet for the state it's in, or none. */
    public static <S extends LivingEntityRenderState, M extends EntityModel<? super S>> RenderLayer<S, M> glow(RenderLayerParent<S, M> of, Function<S, @Nullable Identifier> sheet) {
        return new RenderLayer<>(of) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
                Identifier with = sheet.apply(state);
                if (!state.isInvisible && with != null) collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(with), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            }
        };
    }

    // ---- The hedge that isn't ----

    private static final class HedgeState extends LivingEntityRenderState {
        final MovingBlockRenderState[] blocks = new MovingBlockRenderState[8];
        boolean awake, stone;
        /** Milliseconds into its coming out and its bite, or less than 0. */
        long opening, biting;
    }

    private static final class HedgeBody extends HedgeMimicModel {
        private final KeyframeAnimation open, idle, move, bite;
        private final ModelPart beast, crown, trap, neck;
        private final List<ModelPart> hips = new ArrayList<>();

        HedgeBody(ModelPart root) {
            super(root);
            open = HedgeMimicAnimations.OPEN.bake(root);
            idle = HedgeMimicAnimations.IDLE.bake(root);
            move = HedgeMimicAnimations.MOVE.bake(root);
            bite = HedgeMimicAnimations.BITE.bake(root);
            beast = root.getChild("body").getChild("beast");
            neck = beast.getChild("neck");
            crown = neck.getChild("crown");
            trap = neck.getChild("trap");
            for (String side : List.of("right", "left")) for (String leg : List.of("Fore", "Middle", "Rear")) hips.add(beast.getChild(side + leg));
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof HedgeState s)) return;
            if (s.opening >= 0 && s.deathTime <= 0) {
                open.apply(s.opening, 1);
                return;
            }
            long now = (long) (s.ageInTicks * 50);
            float down = Mth.clamp(s.deathTime / 13, 0, 1), going = Mth.clamp(s.walkAnimationSpeed * 2, 0, 1) * (1 - down);
            if (s.biting >= 0 && down == 0) {
                bite.apply(s.biting, 1);
                return;
            }
            // The last keyframe of its coming out is where it stands, and there's no hedge any more.
            idle.apply(down > 0 ? 0 : now, 1 - going);
            move.apply(now, going);
            if (down <= 0) return;
            // Its roots go out from under it, and the jaw falls open.
            float fell = down * down;
            beast.y += 11 * fell;
            beast.zRot += 0.13f * fell;
            neck.xRot += 0.2f * fell;
            crown.xRot -= 0.3f * fell;
            trap.xRot += 0.12f * fell;
            for (int k = 0; k < hips.size(); k++) hips.get(k).zRot += (k < 3 ? 1 : -1) * (0.62f + 0.09f * (k % 3)) * fell;
        }
    }

    private static final class Hedge extends MobRenderer<NetzachMobs.Mimic, HedgeState, HedgeBody> {
        Hedge(EntityRendererProvider.Context context) {
            super(context, new HedgeBody(context.bakeLayer(HEDGE)), 0);
            addLayer(glow(this, state -> state.deathTime > 0 ? null : skin("hedge_mimic_glow")));
        }

        @Override
        public HedgeState createRenderState() {
            return new HedgeState();
        }

        @Override
        protected float getFlipDegrees() {
            return 0;
        }

        @Override
        public Identifier getTextureLocation(HedgeState state) {
            return skin(state.stone ? "hedge_mimic_moonstone" : "hedge_mimic");
        }

        @Override
        public void extractRenderState(NetzachMobs.Mimic e, HedgeState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.awake = e.awake();
            state.stone = !e.look().is(AbyssBlocks.BRAMBLE_HEDGE.get());
            float since = state.ageInTicks - e.opened, bit = state.ageInTicks - e.struck;
            // It's out in half the time it was drawn for: it has been waiting for this.
            state.opening = since >= 0 && since < 10 ? (long) (since * 100) : -1;
            state.biting = bit >= 0 && bit < 25 ? (long) (bit * 50) : -1;
            if (state.awake || !(e.level() instanceof ClientLevel level)) return;
            for (int k = 0; k < 8; k++) {
                MovingBlockRenderState b = new MovingBlockRenderState();
                BlockPos at = BlockPos.containing(e.getX() + (k & 1) - 1 + 0.01, e.getY() + (k >> 1 & 1) + 0.01, e.getZ() + (k >> 2) - 1 + 0.01);
                b.randomSeedPos = at;
                // Moonstone is asked about where the Moon has no say, or it'd come and go like the rest.
                b.blockPos = e.look().getBlock() instanceof darktorch.abyss.MoonBlock ? new BlockPos(0, at.getY(), 0) : at;
                b.blockState = e.look();
                b.biome = level.getBiome(at);
                b.cardinalLighting = level.cardinalLighting();
                b.lightEngine = level.getLightEngine();
                state.blocks[k] = b;
            }
        }

        /** Until it's woken it's the very blocks it stands among. */
        @Override
        public void submit(HedgeState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            if (state.awake) {
                super.submit(state, pose, collector, camera);
                return;
            }
            pose.pushPose();
            pose.scale(0.999f, 0.999f, 0.999f);
            for (int k = 0; k < 8; k++) if (state.blocks[k] != null) {
                pose.pushPose();
                pose.translate((k & 1) - 1, k >> 1 & 1, (k >> 2) - 1);
                collector.submitMovingBlock(pose, state.blocks[k], state.outlineColor);
                pose.popPose();
            }
            // It blinks.
            float t = state.ageInTicks % 170;
            if (t < 26 && !(t > 11 && t < 15)) collector.submitCustomGeometry(pose, AbyssSky.GLOW, (p, out) -> {
                for (int side = -1; side <= 1; side += 2) for (int k = -1; k <= 1; k += 2) {
                    float x = k * 0.34f, z = side * 1.02f;
                    for (float[] c : new float[][] {{-0.11f, -0.045f}, {0.11f, -0.045f}, {0.11f, 0.045f}, {-0.11f, 0.045f}}) AbyssSky.vertex(p, out, x + c[0], 1.3f + c[1], z, 226, 200, 92, 0.95f);
                }
            });
            pose.popPose();
        }
    }

    // ---- The ravens ----

    private static final class BirdState extends LivingEntityRenderState {
        boolean flying, feeding;
        /** So that a whole roost doesn't nod at once. */
        int own;
        long calling, habit;
    }

    private static final class BirdBody extends RavenModel {
        private final KeyframeAnimation perch, fly, strip, call;
        private final Ends.Habit habit;
        private final ModelPart head;

        BirdBody(ModelPart root) {
            super(root);
            habit = new Ends.Habit(root, RavenAnimations.FIDGET);
            perch = RavenAnimations.PERCH.bake(root);
            fly = RavenAnimations.FLY.bake(root);
            strip = RavenAnimations.STRIP.bake(root);
            call = RavenAnimations.CALL.bake(root);
            head = root.getChild("body").getChild("head");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof BirdState s)) return;
            long now = (long) (s.ageInTicks * 50) + s.own;
            if (s.feeding) strip.apply(now, 1);
            else if (s.flying) fly.apply(now, 1);
            else if (s.calling >= 0) call.apply(s.calling, 1);
            else {
                float rests = habit.rests(s.habit);
                perch.apply(now, rests);
                head.yRot += Mth.clamp(s.yRot, -70, 70) * Mth.DEG_TO_RAD * 0.7f * rests;
                head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.5f * rests;
            }
        }
    }

    private static final class Bird extends MobRenderer<Raven, BirdState, BirdBody> {
        Bird(EntityRendererProvider.Context context) {
            super(context, new BirdBody(context.bakeLayer(RAVEN)), 0.3f);
            addLayer(glow(this, state -> state.deathTime > 0 ? null : skin("raven_glow")));
        }

        @Override
        public BirdState createRenderState() {
            return new BirdState();
        }

        @Override
        public void extractRenderState(Raven e, BirdState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.flying = e.flying();
            state.feeding = e.feeding();
            state.own = Math.floorMod(e.getId() * 977, 5000);
            float since = state.ageInTicks - e.called;
            state.calling = since >= 0 && since < 30 ? (long) (since * 50) : -1;
            state.habit = Ends.habit(e, state, true);
        }

        @Override
        public Identifier getTextureLocation(BirdState state) {
            return skin("raven");
        }
    }

    // ---- The Queen ----

    private static final class QueenState extends LivingEntityRenderState {
        GardenQueen.@Nullable Act act;
        long since, habit;
    }

    private static final class QueenBody extends GardenQueenModel {
        private final KeyframeAnimation idle, speak, give, still;
        private final Ends.Habit habit;
        private final ModelPart head;

        QueenBody(ModelPart root) {
            super(root);
            habit = new Ends.Habit(root, GardenQueenAnimations.FIDGET);
            idle = GardenQueenAnimations.IDLE.bake(root);
            speak = GardenQueenAnimations.SPEAK.bake(root);
            give = GardenQueenAnimations.GIVE.bake(root);
            still = GardenQueenAnimations.STILL.bake(root);
            head = root.getChild("heart").getChild("head");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof QueenState s)) return;
            switch (s.act) {
                case SPEAK -> speak.apply(s.since, 1);
                case GIVE -> give.apply(s.since, 1);
                case STILL -> still.apply(s.since, 1);
                case null -> idle.apply((long) (s.ageInTicks * 50), habit.rests(s.habit));
            }
            head.yRot += Mth.clamp(s.yRot, -60, 60) * Mth.DEG_TO_RAD * 0.7f;
            head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.5f;
        }
    }

    private static final class Queen extends MobRenderer<GardenQueen, QueenState, QueenBody> {
        Queen(EntityRendererProvider.Context context) {
            super(context, new QueenBody(context.bakeLayer(QUEEN)), 0.9f);
            addLayer(glow(this, state -> skin("garden_queen_glow")));
        }

        @Override
        public QueenState createRenderState() {
            return new QueenState();
        }

        @Override
        public void extractRenderState(GardenQueen e, QueenState state, float partial) {
            super.extractRenderState(e, state, partial);
            float since = state.ageInTicks - e.began;
            state.act = e.act != null && since >= 0 && since < e.act.lasts ? e.act : null;
            state.since = (long) (since * 50);
            state.habit = Ends.habit(e, state, true);
        }

        @Override
        public Identifier getTextureLocation(QueenState state) {
            return skin("garden_queen");
        }
    }

    // ---- Somebody who died here ----

    /** Their own face, and nothing behind it. */
    /** Not a player's own render state: the game draws anything that has one with the player renderer, and the colour of the dead is lost. */
    private static final class RisenState extends HumanoidRenderState {
        PlayerSkin skin = DefaultPlayerSkin.getDefaultSkin();
    }

    /** The Sleepwalker's copy: its wearer as they are, arms at its sides. */
    private static final class Walker extends HumanoidMobRenderer<darktorch.relic.Sleepwalker, RisenState, HumanoidModel<RisenState>> {
        private final HumanoidModel<RisenState> wide, slim;
        private final EntityRendererProvider.Context context;

        Walker(EntityRendererProvider.Context context) {
            super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5f);
            this.context = context;
            wide = model;
            slim = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM));
            addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel<RisenState>::new), context.getEquipmentRenderer()));
        }

        @Override
        public RisenState createRenderState() {
            return new RisenState();
        }

        @Override
        public void extractRenderState(darktorch.relic.Sleepwalker e, RisenState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.skin = context.getPlayerSkinRenderCache().getOrDefault(e.profile()).playerSkin();
        }

        @Override
        public void submit(RisenState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            model = state.skin.model() == PlayerModelType.SLIM ? slim : wide;
            super.submit(state, pose, collector, camera);
        }

        @Override
        protected void scale(RisenState state, PoseStack pose) {
            pose.scale(0.9375f, 0.9375f, 0.9375f);
        }

        @Override
        public net.minecraft.resources.Identifier getTextureLocation(RisenState state) {
            return state.skin.body().texturePath();
        }
    }

    private static final class Risen extends HumanoidMobRenderer<RisenPlayer, RisenState, HumanoidModel<RisenState>> {
        private final HumanoidModel<RisenState> wide, slim;
        private final EntityRendererProvider.Context context;

        Risen(EntityRendererProvider.Context context) {
            super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5f);
            this.context = context;
            wide = model;
            slim = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM));
            addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel<RisenState>::new), context.getEquipmentRenderer()));
        }

        @Override
        public RisenState createRenderState() {
            return new RisenState();
        }

        @Override
        public void extractRenderState(RisenPlayer e, RisenState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.skin = context.getPlayerSkinRenderCache().getOrDefault(e.profile()).playerSkin();
        }

        @Override
        public void submit(RisenState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            model = state.skin.model() == PlayerModelType.SLIM ? slim : wide;
            super.submit(state, pose, collector, camera);
        }

        @Override
        protected void scale(RisenState state, PoseStack pose) {
            pose.scale(0.9375f, 0.9375f, 0.9375f);
        }

        @Override
        protected int getModelTint(RisenState state) {
            return 0xFF9BA88C;
        }

        @Override
        public Identifier getTextureLocation(RisenState state) {
            return state.skin.body().texturePath();
        }
    }

    // ---- The web ----

    private static final class WebState extends EntityRenderState {
        float wide;
        boolean alongX;
        double off;
    }

    private static final class Web extends EntityRenderer<WeaverWeb, WebState> {
        private static final Identifier THREAD = skin("web");

        Web(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public WebState createRenderState() {
            return new WebState();
        }

        @Override
        public void extractRenderState(WeaverWeb e, WebState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.wide = e.wide();
            state.alongX = e.alongX();
            var p = Minecraft.getInstance().player;
            state.off = p == null ? 99 : Math.sqrt(e.getBoundingBox().distanceToSqr(p.getEyePosition()));
        }

        @Override
        public void submit(WebState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            // There's next to nothing to see until you're close, but for a glint that runs over it.
            double near = Math.clamp((15 - state.off) / 6, 0, 1), glint = Math.pow(Math.max(0, Math.sin(state.ageInTicks * 0.045)), 24) * Math.clamp((34 - state.off) / 12, 0, 1);
            float a = (float) Math.clamp(0.05 + near * 0.62 + glint * 0.35, 0, 1);
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentCull(THREAD), (p, out) -> {
                float w = state.wide / 2, h = state.wide * 0.8f;
                float[][] c = {{-w, 0, 0, 1}, {-w, h, 0, 0}, {w, h, 1, 0}, {w, 0, 1, 1}};
                for (int side = 0; side < 2; side++) for (int k = 0; k < 4; k++) {
                    float[] v = c[side == 0 ? k : 3 - k];
                    out.addVertex(p, state.alongX ? v[0] : 0, v[1], state.alongX ? 0 : v[0]).setColor(232, 238, 226, (int) (a * 255)).setUv(v[2], v[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT).setNormal(p, 0, 1, 0);
                }
            });
            super.submit(state, pose, collector, camera);
        }
    }

    /** The Little Ark: its door is down until it is full, and each passenger's shape is painted at a lit window (tools/creatures/vessels.py). */
    static final class ArkState extends net.minecraft.client.renderer.entity.state.EntityRenderState {
        final darktorch.relic.LittleArk.Shape[] windows = new darktorch.relic.LittleArk.Shape[darktorch.relic.LittleArk.PLACES];
        boolean full;
        float yRot;
    }

    private static final class ArkModel extends net.minecraft.client.model.EntityModel<ArkState> {
        private static final float DOWN = (float) Math.toRadians(87);
        private final net.minecraft.client.model.geom.ModelPart door;
        private final net.minecraft.client.model.geom.ModelPart[][] shapes = new net.minecraft.client.model.geom.ModelPart[darktorch.relic.LittleArk.PLACES][];

        ArkModel(net.minecraft.client.model.geom.ModelPart root) {
            super(root);
            var ark = root.getChild("ark");
            door = ark.getChild("door");
            for (int i = 0; i < shapes.length; i++) {
                var window = ark.getChild("window_" + i);
                shapes[i] = new net.minecraft.client.model.geom.ModelPart[darktorch.relic.LittleArk.Shape.values().length];
                for (var s : darktorch.relic.LittleArk.Shape.values()) shapes[i][s.ordinal()] = window.getChild(s.name().toLowerCase(java.util.Locale.ROOT) + "_" + i);
            }
        }

        @Override
        public void setupAnim(ArkState state) {
            super.setupAnim(state);
            door.xRot = state.full ? 0 : DOWN;
            for (int i = 0; i < shapes.length; i++) for (var s : darktorch.relic.LittleArk.Shape.values()) shapes[i][s.ordinal()].visible = state.windows[i] == s;
        }
    }

    private static final class ArkLook extends net.minecraft.client.renderer.entity.EntityRenderer<darktorch.relic.LittleArk, ArkState> {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/relic/little_ark.png"), GLOW = DarkTorchMod.id("textures/entity/relic/little_ark_glow.png");
        private final ArkModel model;

        ArkLook(EntityRendererProvider.Context context) {
            super(context);
            shadowRadius = 1.4f;
            model = new ArkModel(context.bakeLayer(ARK));
        }

        @Override
        public ArkState createRenderState() {
            return new ArkState();
        }

        @Override
        public void extractRenderState(darktorch.relic.LittleArk e, ArkState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.yRot = e.getYRot();
            state.full = e.count() >= darktorch.relic.LittleArk.PLACES;
            for (int i = 0; i < state.windows.length; i++) state.windows[i] = e.window(i);
        }

        @Override
        public void submit(ArkState state, PoseStack pose, SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.CameraRenderState camera) {
            pose.pushPose();
            pose.rotateDegrees(com.mojang.math.Axis.YP, 180 - state.yRot);
            pose.scale(-1, -1, 1);
            pose.translate(0, -1.5f, 0);
            collector.submitModel(model, state, pose, SKIN, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            collector.submitModel(model, state, pose, RenderTypes.eyes(GLOW), net.minecraft.util.LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
            super.submit(state, pose, collector, camera);
        }
    }

    /** The Folding Boat, shaken out: a longship with two oars, worked as a boat's are. */
    private static final class ShipModel extends net.minecraft.client.model.EntityModel<net.minecraft.client.renderer.entity.state.BoatRenderState> {
        private final net.minecraft.client.model.geom.ModelPart left, right;

        ShipModel(net.minecraft.client.model.geom.ModelPart root) {
            super(root);
            left = root.getChild("hull").getChild("oar_left");
            right = root.getChild("hull").getChild("oar_right");
        }

        @Override
        public void setupAnim(net.minecraft.client.renderer.entity.state.BoatRenderState state) {
            super.setupAnim(state);
            row(left, state.rowingTimeLeft, 1);
            row(right, state.rowingTimeRight, -1);
        }

        /** Dipped on the way back, and lifted clear of the water on the way forward. At rest it trails. */
        private static void row(net.minecraft.client.model.geom.ModelPart oar, float time, int side) {
            if (time == 0) return;
            oar.yRot = side * (float) Math.toRadians(-4 + 32 * Mth.sin(time));
            oar.zRot = side * (float) Math.toRadians(15 - 13 * Mth.cos(time));
        }
    }

    private static final class Longship extends net.minecraft.client.renderer.entity.EntityRenderer<darktorch.relic.FoldingBoat, net.minecraft.client.renderer.entity.state.BoatRenderState> {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/relic/folding_boat.png"), GLOW = DarkTorchMod.id("textures/entity/relic/folding_boat_glow.png");
        private final ShipModel model;
        /** What keeps the water out of her: drawn in the depth only, so nothing behind it shows. */
        private final net.minecraft.client.model.Model.Simple dry;

        Longship(EntityRendererProvider.Context context) {
            super(context);
            shadowRadius = 1;
            model = new ShipModel(context.bakeLayer(SHIP));
            dry = new net.minecraft.client.model.Model.Simple(context.bakeLayer(SHIP_DRY), t -> RenderTypes.waterMask());
        }

        static net.minecraft.client.model.geom.builders.LayerDefinition dry() {
            var mesh = new net.minecraft.client.model.geom.builders.MeshDefinition();
            mesh.getRoot().addOrReplaceChild("dry", net.minecraft.client.model.geom.builders.CubeListBuilder.create().addBox(-10.4f, 14, -13, 20.8f, 1, 28)
                    .addBox(-8.5f, 14, -18, 17, 1, 5).addBox(-6.5f, 14, -23, 13, 1, 5).addBox(-3, 14, -26, 6, 1, 3)
                    .addBox(-8.5f, 14, 15, 17, 1, 5).addBox(-6.5f, 14, 20, 13, 1, 5).addBox(-3, 14, 25, 6, 1, 3), net.minecraft.client.model.geom.PartPose.ZERO);
            return net.minecraft.client.model.geom.builders.LayerDefinition.create(mesh, 0, 0);
        }

        @Override
        public net.minecraft.client.renderer.entity.state.BoatRenderState createRenderState() {
            return new net.minecraft.client.renderer.entity.state.BoatRenderState();
        }

        @Override
        public void extractRenderState(darktorch.relic.FoldingBoat e, net.minecraft.client.renderer.entity.state.BoatRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.yRot = e.getYRot(partial);
            state.hurtTime = e.getHurtTime() - partial;
            state.hurtDir = e.getHurtDir();
            state.damageTime = Math.max(e.getDamage() - partial, 0);
            state.isUnderWater = e.isUnderWater();
            state.rowingTimeLeft = e.getRowingTime(0, partial);
            state.rowingTimeRight = e.getRowingTime(1, partial);
        }

        @Override
        public void submit(net.minecraft.client.renderer.entity.state.BoatRenderState state, PoseStack pose, SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.CameraRenderState camera) {
            pose.pushPose();
            pose.rotateDegrees(com.mojang.math.Axis.YP, 180 - state.yRot);
            if (state.hurtTime > 0) pose.rotateDegrees(com.mojang.math.Axis.ZP, Mth.sin(state.hurtTime) * state.hurtTime * state.damageTime / 10 * state.hurtDir);
            pose.scale(-1, -1, 1);
            pose.translate(0, -1.5f, 0);
            collector.submitModel(model, state, pose, SKIN, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            collector.order(1).submitModel(model, state, pose, RenderTypes.eyes(GLOW), net.minecraft.util.LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
            if (!state.isUnderWater) collector.submitModel(dry, net.minecraft.util.Unit.INSTANCE, pose, SKIN, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            pose.popPose();
            super.submit(state, pose, collector, camera);
        }
    }

    /** The Fletcher's Pattern's arrows, each in its own shape. The Lamp's wax is lit from inside. */
    static final class Shafts extends net.minecraft.client.renderer.entity.ArrowRenderer<darktorch.relic.FletchersPattern.Shaft, net.minecraft.client.renderer.entity.state.ArrowRenderState> {
        private final Identifier skin;
        private final boolean lit;

        Shafts(EntityRendererProvider.Context context, String name, boolean lit) {
            super(context);
            skin = DarkTorchMod.id("textures/entity/projectiles/" + name + "_arrow.png");
            this.lit = lit;
        }

        @Override
        protected int getBlockLightLevel(darktorch.relic.FletchersPattern.Shaft arrow, net.minecraft.core.BlockPos pos) {
            return lit ? 15 : super.getBlockLightLevel(arrow, pos);
        }

        @Override
        protected Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.ArrowRenderState state) {
            return skin;
        }

        @Override
        public net.minecraft.client.renderer.entity.state.ArrowRenderState createRenderState() {
            return new net.minecraft.client.renderer.entity.state.ArrowRenderState();
        }
    }
}
