package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.LotusHeartBlock;
import darktorch.abyss.mob.ChesedBeasts;
import darktorch.abyss.mob.Unicorn;
import darktorch.client.DewFrogAnimations;
import darktorch.client.DewFrogModel;
import darktorch.client.HeronAnimations;
import darktorch.client.HeronModel;
import darktorch.client.RainJellyAnimations;
import darktorch.client.RainJellyModel;
import darktorch.client.UnicornAnimations;
import darktorch.client.UnicornModel;
import java.util.Random;
import net.minecraft.core.Direction;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/** Chesed's animals, and the petals over its lotus pools. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ChesedLife {
    private ChesedLife() {}

    private static final ModelLayerLocation HERON = new ModelLayerLocation(DarkTorchMod.id("heron"), "main"), FROG = new ModelLayerLocation(DarkTorchMod.id("dew_frog"), "main"), JELLY = new ModelLayerLocation(DarkTorchMod.id("rain_jelly"), "main"), UNICORN = new ModelLayerLocation(DarkTorchMod.id("unicorn"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HERON, HeronModel::createBodyLayer);
        event.registerLayerDefinition(JELLY, RainJellyModel::createBodyLayer);
        event.registerLayerDefinition(UNICORN, UnicornModel::createBodyLayer);
        event.registerLayerDefinition(FROG, DewFrogModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ChesedBeasts.FROG.get(), Dew::new);
        event.registerEntityRenderer(ChesedBeasts.HERON.get(), Wader::new);
        event.registerEntityRenderer(ChesedBeasts.JELLY.get(), Bell::new);
        event.registerEntityRenderer(ChesedBeasts.UNICORN.get(), Horned::new);
        event.registerEntityRenderer(darktorch.fight.FightMobs.UNICORN_AT_BAY.get(), Struck::new);
        event.registerBlockEntityRenderer(AbyssBlocks.LOTUS_HEART_ENTITY.get(), c -> new Petals());
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/chesed/" + name + ".png");
    }

    /** What a bolt leaves on any of them. */
    private static void crackle(ChesedBeastState state, PoseStack pose, SubmitNodeCollector collector, double high, double wide) {
        if (!state.charged) return;
        collector.submitCustomGeometry(pose, AbyssSky.GLOW, (p, out) -> {
            Random r = new Random(state.seed);
            Vec3 toCamera = state.camera;
            for (int k = 0; k < 5; k++) {
                Vec3 was = new Vec3((r.nextDouble() - 0.5) * wide, r.nextDouble() * high, (r.nextDouble() - 0.5) * wide);
                for (int i = 0; i < 3; i++) {
                    Vec3 at = was.add((r.nextDouble() - 0.5) * wide * 0.8, (r.nextDouble() - 0.5) * high * 0.5, (r.nextDouble() - 0.5) * wide * 0.8);
                    arc(p, out, was, at, toCamera, 0.012, 230, 244, 255, 0.95f);
                    arc(p, out, was, at, toCamera, 0.05, 100, 150, 255, 0.4f);
                    was = at;
                }
            }
        });
    }

    /** A ribbon between two points that faces the camera, wherever that is. */
    private static void arc(PoseStack.Pose pose, com.mojang.blaze3d.vertex.VertexConsumer out, Vec3 a, Vec3 b, Vec3 camera, double wide, int red, int green, int blue, float alpha) {
        Vec3 side = b.subtract(a).cross(a.subtract(camera)).normalize().scale(wide);
        AbyssSky.vertex(pose, out, a.x - side.x, a.y - side.y, a.z - side.z, red, green, blue, alpha);
        AbyssSky.vertex(pose, out, b.x - side.x, b.y - side.y, b.z - side.z, red, green, blue, alpha);
        AbyssSky.vertex(pose, out, b.x + side.x, b.y + side.y, b.z + side.z, red, green, blue, alpha);
        AbyssSky.vertex(pose, out, a.x + side.x, a.y + side.y, a.z + side.z, red, green, blue, alpha);
    }

    private static final class ChesedBeastState extends LivingEntityRenderState {
        boolean flying, charged;
        /** Ticks into each thing it might be doing, and how bright the light in it is. */
        float singing, gulping, hopping, rising, spearing, startled, pulse, glow;
        long seed;
        Vec3 camera = Vec3.ZERO;
    }

    // ---- The frog ----

    /** Plays one movement from its start, and says how much of what lies under it still shows: it comes in and goes out over three ticks. */
    private static float play(KeyframeAnimation move, float age, float lasts) {
        if (age < 0 || age >= lasts) return 1;
        float in = Math.min(1, Math.min(age, lasts - age) / 3);
        move.apply((long) (age * 50), in);
        return 1 - in;
    }

    private static void loop(KeyframeAnimation move, float age, float much) {
        if (much > 0) move.apply((long) (age * 50), much);
    }

    private static final class FrogBody extends DewFrogModel {
        private final KeyframeAnimation idle, sing, gulp, hop;

        FrogBody(ModelPart root) {
            super(root);
            idle = DewFrogAnimations.IDLE.bake(root);
            sing = DewFrogAnimations.SING.bake(root);
            gulp = DewFrogAnimations.GULP.bake(root);
            hop = DewFrogAnimations.HOP.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof ChesedBeastState s)) return;
            float still = play(hop, s.hopping, ChesedBeasts.DewFrog.HOP);
            if (still == 1) still = play(gulp, s.gulping, ChesedBeasts.DewFrog.GULP);
            if (still == 1) still = play(sing, s.singing, ChesedBeasts.DewFrog.SONG);
            loop(idle, s.ageInTicks, still);
        }
    }

    private static final class Dew extends MobRenderer<ChesedBeasts.DewFrog, LivingEntityRenderState, FrogBody> {
        Dew(EntityRendererProvider.Context context) {
            super(context, new FrogBody(context.bakeLayer(FROG)), 0.25f);
            addLayer(new RenderLayer<>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                    float glow = ((ChesedBeastState) state).glow;
                    if (glow <= 0 || state.isInvisible) return;
                    collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(skin("dew_frog_glow")), 0xF000F0, OverlayTexture.NO_OVERLAY, ARGB.white(glow), null, state.outlineColor);
                }
            });
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new ChesedBeastState();
        }

        @Override
        public void extractRenderState(ChesedBeasts.DewFrog e, LivingEntityRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            ChesedBeastState s = (ChesedBeastState) state;
            remember(s, e.charged(), e.getId(), e.tickCount);
            s.singing = e.singing(partial);
            s.gulping = e.gulping(partial);
            s.hopping = e.hopping(partial);
            s.glow = e.charged() ? 1 : e.glow(partial);
        }

        @Override
        public void submit(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(state, pose, collector, camera);
            ((ChesedBeastState) state).camera = camera.pos.subtract(state.x, state.y, state.z);
            crackle((ChesedBeastState) state, pose, collector, 0.5, 0.6);
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("dew_frog");
        }
    }

    // ---- The heron ----

    private static final class HeronBody extends HeronModel {
        private final ModelPart neck;
        private final KeyframeAnimation idle, wade, rise, fly, spear;

        HeronBody(ModelPart root) {
            super(root);
            neck = root.getChild("body").getChild("neck");
            idle = HeronAnimations.IDLE.bake(root);
            wade = HeronAnimations.MOVE.bake(root);
            rise = HeronAnimations.TAKE_OFF.bake(root);
            fly = HeronAnimations.FLY.bake(root);
            spear = HeronAnimations.SPEAR.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof ChesedBeastState s)) return;
            if (s.flying) {
                // The one ends just as the other begins.
                float age = s.rising - HeronAnimations.TAKE_OFF.lengthInSeconds() * 20;
                if (age < 0) rise.apply((long) (s.rising * 50), 1);
                else fly.apply((long) (age * 50), 1);
                return;
            }
            float still = play(spear, s.spearing, HeronAnimations.SPEAR.lengthInSeconds() * 20), walks = Math.min(1, s.walkAnimationSpeed * 3.5f) * still;
            wade.applyWalk(s.walkAnimationPos, walks, 3.33f, 1);
            loop(idle, s.ageInTicks, still - walks);
            neck.yRot += s.yRot * Mth.DEG_TO_RAD * 0.5f * still;
        }
    }

    private static final class Wader extends MobRenderer<ChesedBeasts.Heron, LivingEntityRenderState, HeronBody> {
        Wader(EntityRendererProvider.Context context) {
            super(context, new HeronBody(context.bakeLayer(HERON)), 0.35f);
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new ChesedBeastState();
        }

        @Override
        public void extractRenderState(ChesedBeasts.Heron e, LivingEntityRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            ChesedBeastState s = (ChesedBeastState) state;
            remember(s, e.charged(), e.getId(), e.tickCount);
            s.flying = e.flying();
            s.rising = e.rising(partial);
            s.spearing = e.spearing(partial);
        }

        @Override
        public void submit(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(state, pose, collector, camera);
            ((ChesedBeastState) state).camera = camera.pos.subtract(state.x, state.y, state.z);
            crackle((ChesedBeastState) state, pose, collector, 1.7, 0.9);
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("heron");
        }
    }

    private static void remember(ChesedBeastState state, boolean charged, int id, int ticks) {
        state.charged = charged;
        state.seed = id * 7919L + ticks / 2;
    }

    // ---- The jelly ----

    private static final class JellyBody extends RainJellyModel {
        private final ModelPart[] threads = new ModelPart[4];
        private final KeyframeAnimation drift, startle;

        JellyBody(ModelPart root) {
            super(root);
            ModelPart drifter = root.getChild("drifter");
            for (int k = 0; k < 4; k++) threads[k] = drifter.getChild(new String[] {"west", "east", "north", "south"}[k]);
            drift = RainJellyAnimations.DRIFT.bake(root);
            startle = RainJellyAnimations.STARTLE.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof ChesedBeastState s)) return;
            loop(drift, s.pulse, play(startle, s.startled, ChesedBeasts.RainJelly.STARTLE));
            if (!s.charged) return;
            // Live, its threads hang as far as they sting.
            for (ModelPart t : threads) {
                t.yScale *= 3.6f;
                t.xScale = t.zScale = 0.6f;
            }
        }
    }

    private static final class Bell extends MobRenderer<ChesedBeasts.RainJelly, LivingEntityRenderState, JellyBody> {
        Bell(EntityRendererProvider.Context context) {
            super(context, new JellyBody(context.bakeLayer(JELLY)), 0);
            addLayer(new RenderLayer<>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                    // What shines in it goes down first, and the rest of it is laid over that like water.
                    if (!state.isInvisible) collector.order(-1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(skin("rain_jelly_glow")), 0xF000F0, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            });
        }

        @Override
        protected RenderType getRenderType(LivingEntityRenderState state, boolean seen, boolean faint, boolean outlined) {
            return seen ? RenderTypes.entityTranslucentEmissive(getTextureLocation(state)) : super.getRenderType(state, seen, faint, outlined);
        }

        @Override
        protected int getModelTint(LivingEntityRenderState state) {
            return ARGB.white(0.5f);
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new ChesedBeastState();
        }

        @Override
        public void extractRenderState(ChesedBeasts.RainJelly e, LivingEntityRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            ChesedBeastState s = (ChesedBeastState) state;
            remember(s, e.charged(), e.getId(), e.tickCount);
            s.pulse = e.pulse(partial);
            s.startled = e.startled(partial);
        }

        @Override
        public void submit(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(state, pose, collector, camera);
            ((ChesedBeastState) state).camera = camera.pos.subtract(state.x, state.y, state.z);
            pose.pushPose();
            pose.translate(0, -2.4, 0);
            ((ChesedBeastState) state).camera = ((ChesedBeastState) state).camera.add(0, 2.4, 0);
            crackle((ChesedBeastState) state, pose, collector, 2.9, 0.6);
            pose.popPose();
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("rain_jelly");
        }
    }

    // ---- The unicorn ----

    private static final class UnicornState extends LivingEntityRenderState {
        Unicorn.Does does = Unicorn.Does.GRAZES;
        /** Ticks into what it's doing, and into dying, or less than 0. */
        float into, dying;
        /** At bay: how far up its forehand is, how far its head's down, and whether it's stood still. */
        float rears, bows;
        boolean held;
    }

    private static final class UnicornBody extends UnicornModel {
        private final ModelPart neck, head;
        private final KeyframeAnimation idle, walk, gallop, stamp, bow, charge, gore, death;

        UnicornBody(ModelPart root) {
            super(root);
            neck = root.getChild("body").getChild("neck");
            head = neck.getChild("head");
            idle = UnicornAnimations.IDLE.bake(root);
            walk = UnicornAnimations.WALK.bake(root);
            gallop = UnicornAnimations.GALLOP.bake(root);
            stamp = UnicornAnimations.STAMP.bake(root);
            bow = UnicornAnimations.BOW.bake(root);
            charge = UnicornAnimations.CHARGE.bake(root);
            gore = UnicornAnimations.GORE.bake(root);
            death = UnicornAnimations.DEATH.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof UnicornState s)) return;
            if (s.dying >= 0) {
                death.apply((long) (s.dying * 50), 1);
                return;
            }
            float in = Math.min(1, s.into / 4), still = 1;
            root().xRot -= s.rears;
            neck.xRot += s.bows * 0.7f;
            head.xRot -= s.bows * 0.25f;
            if (s.held) {
                loop(idle, s.ageInTicks, 0.4f);
                return;
            }
            switch (s.does) {
                case STAMPS -> still = play(stamp, s.into, Unicorn.STAMP);
                case BOWS -> still = play(bow, s.into, Unicorn.BOW);
                case GORES -> still = play(gore, s.into + 2, Unicorn.GORE + 2);
                case GALLOPS -> {
                    loop(gallop, s.into, in);
                    still = 1 - in;
                }
                case CHARGES -> {
                    loop(charge, s.into, in);
                    still = 1 - in;
                }
                default -> {}
            }
            float walks = s.does == Unicorn.Does.GRAZES ? Math.min(1, s.walkAnimationSpeed * 3) : 0;
            if (walks > 0) walk.applyWalk(s.walkAnimationPos, walks, 2.2f, 1);
            loop(idle, s.ageInTicks, still * (1 - walks));
            neck.yRot += s.yRot * Mth.DEG_TO_RAD * 0.4f * still;
            head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.3f * still;
        }
    }

    private static final class Horned extends MobRenderer<Unicorn, LivingEntityRenderState, UnicornBody> {
        Horned(EntityRendererProvider.Context context) {
            super(context, new UnicornBody(context.bakeLayer(UNICORN)), 0.75f);
            addLayer(NetzachRenderers.glow(this, s -> ((UnicornState) s).dying >= 0 ? null : skin("unicorn_glow")));
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new UnicornState();
        }

        @Override
        public void extractRenderState(Unicorn e, LivingEntityRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            UnicornState s = (UnicornState) state;
            s.does = e.does();
            s.into = e.tickCount - e.since + partial;
            s.dying = state.deathTime > 0 ? state.deathTime : -1;
            // Red for the blow, and then its own colour as it lies down.
            state.hasRedOverlay = e.hurtTime > 0;
            // It has an end of its own, so the game doesn't tip it over.
            state.deathTime = 0;
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("unicorn");
        }
    }

    /** The same one, once somebody has struck it. */
    private static final class Struck extends MobRenderer<darktorch.fight.AtBay, LivingEntityRenderState, UnicornBody> {
        Struck(EntityRendererProvider.Context context) {
            super(context, new UnicornBody(context.bakeLayer(UNICORN)), 0.75f);
            addLayer(NetzachRenderers.glow(this, s -> ((UnicornState) s).dying >= 0 ? null : skin("unicorn_glow")));
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new UnicornState();
        }

        @Override
        protected AABB getBoundingBoxForCulling(darktorch.fight.AtBay e, float partial) {
            return e.getBoundingBox().inflate(3);
        }

        @Override
        public void extractRenderState(darktorch.fight.AtBay e, LivingEntityRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            UnicornState s = (UnicornState) state;
            float t = e.age(partial);
            s.into = t;
            s.rears = s.bows = 0;
            s.held = false;
            s.does = Unicorn.Does.GRAZES;
            switch (e.act()) {
                case RINGS, LEAVES -> s.does = Unicorn.Does.GALLOPS;
                case CHARGES, SWOOPS, DARTS -> s.does = Unicorn.Does.CHARGES;
                // Its neck goes out, and the horn comes down level.
                case LEVELS, HOOVES, LOWERS -> {
                    s.held = true;
                    s.bows = Math.min(1, t / 6);
                }
                case REARS -> {
                    s.held = true;
                    float up = t < 16 ? (float) Math.sin(Math.min(1, t / 13) * Math.PI / 2) : Math.max(0, 1 - (t - 16) / 5);
                    s.rears = up * 0.85f;
                }
                case SINKS -> {
                    s.held = true;
                    s.rears = Math.min(1, t / 8) * 0.28f;
                }
                case VAULTS -> s.does = Unicorn.Does.GALLOPS;
                case JABS -> {
                    s.does = Unicorn.Does.GORES;
                    s.into = t * (darktorch.abyss.mob.Unicorn.GORE / 26f);
                }
                case KNEELS -> {
                    s.does = Unicorn.Does.BOWS;
                    s.into = t < 15 ? t * 1.6f : Math.max(0, 24 - (t - 15) * 1.6f);
                }
                case EATS -> s.does = Unicorn.Does.BOWS;
                case DIPS -> {
                    s.held = e.getDeltaMovement().horizontalDistanceSqr() < 0.001 && s.walkAnimationSpeed < 0.1f;
                    s.bows = s.held ? 1.5f : 0;
                    if (!s.held) s.does = Unicorn.Does.GALLOPS;
                }
                case WAITS -> s.bows = 0.35f;
                default -> {}
            }
            s.dying = state.deathTime > 0 ? state.deathTime : -1;
            state.hasRedOverlay = e.hurtTime > 0;
            state.deathTime = 0;
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("unicorn");
        }
    }

    // ---- Petals going the wrong way ----

    private static final class PetalState extends BlockEntityRenderState {
        double time;
        long seed;
        Vec3 camera = Vec3.ZERO;
    }

    private static final class Petals implements BlockEntityRenderer<LotusHeartBlock.Heart, PetalState> {
        private static final int MANY = 34;
        private static final double HIGH = 6;
        /** The outside of the heavy air, a face of a block at a time: which way it faces, and its corner. Where these are, wings fail. */
        private static final java.util.List<int[]> SKIN = skin();

        private static java.util.List<int[]> skin() {
            java.util.List<int[]> all = new java.util.ArrayList<>();
            int r = (int) LotusHeartBlock.REACH;
            for (int x = -r; x <= r; x++) for (int y = -2; y <= r; y++) for (int z = -r; z <= r; z++) {
                if (!in(x, y, z)) continue;
                for (Direction d : Direction.values()) if (!in(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ()) && (d != Direction.DOWN || y > -2)) all.add(new int[] {d.ordinal(), x, y, z});
            }
            return all;
        }

        private static boolean in(int x, int y, int z) {
            return x * x + y * y + z * z <= LotusHeartBlock.REACH * LotusHeartBlock.REACH;
        }

        /** How thick it looks at a height: bands of it sink, as whatever flies into it does. */
        private static float thick(double y, double time) {
            double band = 0.5 + 0.5 * Math.cos((y + time * 0.035) * Math.PI * 2 / 2.6);
            return (float) (0.18 + 0.3 * band * band);
        }

        private static void air(PoseStack.Pose p, com.mojang.blaze3d.vertex.VertexConsumer out, double time, long seed) {
            for (int[] f : SKIN) {
                Direction d = Direction.values()[f[0]];
                double x = f[1], y = f[2], z = f[3];
                float low = thick(y, time), high = thick(y + 1, time), k = (float) (0.88 + 0.24 * ((f[1] * 31 + f[2] * 17 + f[3] * 13 & 7) / 7.0));
                double[][] c = switch (d.getAxis()) {
                    case X -> { double e = x + (d.getStepX() + 1) / 2; yield new double[][] {{e, y, z}, {e, y, z + 1}, {e, y + 1, z + 1}, {e, y + 1, z}}; }
                    case Z -> { double e = z + (d.getStepZ() + 1) / 2; yield new double[][] {{x, y, e}, {x + 1, y, e}, {x + 1, y + 1, e}, {x, y + 1, e}}; }
                    case Y -> { double e = y + (d.getStepY() + 1) / 2; yield new double[][] {{x, e, z}, {x + 1, e, z}, {x + 1, e, z + 1}, {x, e, z + 1}}; }
                };
                for (double[] v : c) AbyssSky.vertex(p, out, v[0], v[1], v[2], 122, 104, 232, (v[1] > y ? high : low) * k);
            }
            // And drops of it all through, going slowly down.
            Random r = new Random(seed ^ 77);
            for (int i = 0; i < 46; i++) {
                double a = r.nextDouble() * Math.PI * 2, far = Math.sqrt(r.nextDouble()) * 5.2, tall = Math.sqrt(34 - far * far), down = (time * (0.004 + 0.003 * r.nextDouble()) + r.nextDouble()) % 1;
                double x = 0.5 + Math.cos(a) * far, y = 0.5 + tall * (1 - down), z = 0.5 + Math.sin(a) * far, w = 0.045;
                float alpha = (float) (Math.sin(down * Math.PI) * 0.75);
                for (int s = 0; s < 2; s++) {
                    double u = s == 0 ? w : 0, v = s == 0 ? 0 : w;
                    AbyssSky.vertex(p, out, x - u, y, z - v, 142, 122, 240, alpha);
                    AbyssSky.vertex(p, out, x + u, y, z + v, 142, 122, 240, alpha);
                    AbyssSky.vertex(p, out, x + u, y + 0.5, z + v, 142, 122, 240, 0);
                    AbyssSky.vertex(p, out, x - u, y + 0.5, z - v, 142, 122, 240, 0);
                }
            }
        }

        @Override
        public PetalState createRenderState() {
            return new PetalState();
        }

        @Override
        public void extractRenderState(LotusHeartBlock.Heart heart, PetalState state, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
            BlockEntityRenderer.super.extractRenderState(heart, state, partial, camera, breaking);
            state.time = heart.getLevel().getGameTime() % 1_000_000 + partial;
            state.seed = heart.getBlockPos().asLong();
            state.camera = camera.subtract(Vec3.atLowerCornerOf(heart.getBlockPos()));
        }

        @Override
        public void submit(PetalState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            collector.submitCustomGeometry(pose, AbyssSky.CLOUD, (p, out) -> air(p, out, state.time, state.seed));
            collector.submitCustomGeometry(pose, AbyssSky.GLOW, (p, out) -> {
                Random r = new Random(state.seed);
                for (int k = 0; k < MANY; k++) {
                    double a = r.nextDouble() * Math.PI * 2, d = Math.sqrt(r.nextDouble()) * 3.4, up = (state.time * (0.0022 + r.nextDouble() * 0.0016) + r.nextDouble()) % 1, own = r.nextDouble() * 6.28;
                    double turn = a + up * 1.6;
                    Vec3 at = new Vec3(0.5 + Math.cos(turn) * d, 2.1 + up * HIGH, 0.5 + Math.sin(turn) * d);
                    // Each one turns over as it goes, so it's a flake and then an edge.
                    double spin = state.time * 0.05 + own;
                    Vec3 u = new Vec3(Math.cos(spin), Math.sin(spin * 0.7) * 0.6, Math.sin(spin)).normalize().scale(0.11), w = u.cross(new Vec3(Math.sin(own), 1, Math.cos(own))).normalize().scale(0.065);
                    float alpha = (float) (Math.sin(up * Math.PI) * 0.9);
                    int shade = r.nextInt(40);
                    AbyssSky.vertex(p, out, at.x - u.x, at.y - u.y, at.z - u.z, 120 + shade, 168 + shade, 250, alpha);
                    AbyssSky.vertex(p, out, at.x + w.x, at.y + w.y, at.z + w.z, 90 + shade, 130 + shade, 236, alpha);
                    AbyssSky.vertex(p, out, at.x + u.x, at.y + u.y, at.z + u.z, 190 + shade, 214 + shade, 255, alpha);
                    AbyssSky.vertex(p, out, at.x - w.x, at.y - w.y, at.z - w.z, 90 + shade, 130 + shade, 236, alpha);
                }
            });
        }

        @Override
        public AABB getRenderBoundingBox(LotusHeartBlock.Heart heart) {
            return new AABB(heart.getBlockPos()).inflate(7, 3, 7).expandTowards(0, HIGH + 2, 0);
        }
    }
}
