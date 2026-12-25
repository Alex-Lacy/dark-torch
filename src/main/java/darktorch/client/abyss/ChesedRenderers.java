package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.Chashmal;
import darktorch.abyss.mob.ChesedMobs;
import darktorch.abyss.mob.SisterOfMercy;
import darktorch.client.SisterOfMercyAnimations;
import darktorch.client.SisterOfMercyModel;
import java.util.Random;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.model.monster.spider.SpiderModel;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.StrayRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** How Chesed's creatures look. Anything a bolt has charged wears a skin of moving light. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ChesedRenderers {
    private ChesedRenderers() {}

    private static final ModelLayerLocation SISTER = new ModelLayerLocation(DarkTorchMod.id("sister_of_mercy"), "main");
    private static final ModelLayerLocation ROD = part("rod"), REEDS = part("reeds"), RIME = part("rime"), BUBBLE = part("bubble"), INSULATORS = part("insulators");
    private static final ContextKey<Boolean> CHARGED = new ContextKey<>(DarkTorchMod.id("charged"));
    private static final Identifier LIGHT = Identifier.withDefaultNamespace("textures/entity/creeper/creeper_armor.png");

    @SubscribeEvent
    public static void states(net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(Walker.class, ChesedRenderers::remember);
        event.registerEntityModifier(Archer.class, ChesedRenderers::remember);
        event.registerEntityModifier(Snowed.class, ChesedRenderers::remember);
        event.registerEntityModifier(Crawler.class, ChesedRenderers::remember);
    }

    private static void remember(LivingEntity e, LivingEntityRenderState state) {
        state.setRenderData(CHARGED, e instanceof ChesedMobs.Charged c && c.charged());
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SISTER, SisterOfMercyModel::createBodyLayer);
        event.registerLayerDefinition(ROD, AddedParts::rod);
        event.registerLayerDefinition(REEDS, AddedParts::reeds);
        event.registerLayerDefinition(RIME, AddedParts::rime);
        event.registerLayerDefinition(BUBBLE, AddedParts::bubble);
        event.registerLayerDefinition(INSULATORS, AddedParts::insulators);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ChesedMobs.ZOMBIE.get(), Walker::new);
        event.registerEntityRenderer(ChesedMobs.SKELETON.get(), Archer::new);
        event.registerEntityRenderer(ChesedMobs.STRAY.get(), Snowed::new);
        event.registerEntityRenderer(ChesedMobs.SPIDER.get(), Crawler::new);
        event.registerEntityRenderer(ChesedMobs.CREEPER.get(), Fused::new);
        event.registerEntityRenderer(ChesedMobs.CHASHMAL.get(), Knot::new);
        event.registerEntityRenderer(ChesedMobs.SISTER.get(), Sister::new);
        event.registerEntityRenderer(darktorch.abyss.ChesedOil.FLASK.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
    }

    private static ModelLayerLocation part(String name) {
        return new ModelLayerLocation(DarkTorchMod.id("storm_mob"), name);
    }

    /** What each of them wears or carries. It shines when they're charged. */
    private static <S extends LivingEntityRenderState, M extends EntityModel<S>> AddedParts<S, M> added(RenderLayerParent<S, M> parent, M model, java.util.function.Predicate<S> lit) {
        return new AddedParts<>(parent, model, skin("storm_parts"), skin("storm_parts_glow"), lit);
    }

    private static boolean charged(LivingEntityRenderState state) {
        return state.getRenderDataOrDefault(CHARGED, false);
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/chesed/" + name + ".png");
    }

    private static final class Sheath<S extends LivingEntityRenderState, M extends EntityModel<S>> extends EnergySwirlLayer<S, M> {
        Sheath(RenderLayerParent<S, M> parent) {
            super(parent);
        }

        @Override
        protected boolean isPowered(S state) {
            return charged(state);
        }

        @Override
        protected float xOffset(float t) {
            return t * 0.02f;
        }

        @Override
        protected Identifier getTextureLocation() {
            return LIGHT;
        }

        @Override
        protected M model() {
            return getParentModel();
        }
    }

    private static final class Walker extends ZombieRenderer {
        Walker(EntityRendererProvider.Context context) {
            super(context);
            addLayer(added(this, new ZombieModel<>(context.bakeLayer(ROD)), ChesedRenderers::charged));
            addLayer(new Sheath<>(this));
        }

        @Override
        public Identifier getTextureLocation(ZombieRenderState state) {
            return skin(state.isBaby ? "rain_zombie_baby" : "rain_zombie");
        }
    }

    private static final class Archer extends SkeletonRenderer {
        Archer(EntityRendererProvider.Context context) {
            super(context);
            addLayer(added(this, new SkeletonModel<>(context.bakeLayer(REEDS)), ChesedRenderers::charged));
            addLayer(new Sheath<>(this));
        }

        @Override
        public Identifier getTextureLocation(SkeletonRenderState state) {
            return skin("rain_skeleton");
        }
    }

    private static final class Snowed extends StrayRenderer {
        Snowed(EntityRendererProvider.Context context) {
            super(context);
            addLayer(added(this, new SkeletonModel<>(context.bakeLayer(RIME)), ChesedRenderers::charged));
            addLayer(new Sheath<>(this));
        }

        @Override
        public Identifier getTextureLocation(SkeletonRenderState state) {
            return skin("rain_stray");
        }
    }

    private static final class Crawler extends SpiderRenderer<ChesedMobs.RainSpider> {
        Crawler(EntityRendererProvider.Context context) {
            super(context);
            addLayer(added(this, new SpiderModel(context.bakeLayer(BUBBLE)), ChesedRenderers::charged));
            addLayer(new Sheath<>(this));
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("rain_spider");
        }
    }

    /** Creepers here are always charged, so the game's own light is already on them. */
    private static final class Fused extends CreeperRenderer {
        Fused(EntityRendererProvider.Context context) {
            super(context);
            addLayer(added(this, new CreeperModel(context.bakeLayer(INSULATORS)), s -> true));
        }

        @Override
        public Identifier getTextureLocation(CreeperRenderState state) {
            return skin("rain_creeper");
        }
    }

    // ---- The Sister of Mercy ----

    private static final class SisterState extends Ends.State {
        SisterOfMercy.Act act = SisterOfMercy.Act.NONE;
        float since;
    }

    private static final class SisterModel extends SisterOfMercyModel {
        private final KeyframeAnimation idle, walk, minister, anoint, drink, rites;
        private final Ends ends;

        SisterModel(net.minecraft.client.model.geom.ModelPart root) {
            super(root);
            idle = SisterOfMercyAnimations.IDLE.bake(root);
            walk = SisterOfMercyAnimations.WALK.bake(root);
            minister = SisterOfMercyAnimations.MINISTER.bake(root);
            anoint = SisterOfMercyAnimations.ANOINT.bake(root);
            drink = SisterOfMercyAnimations.DRINK.bake(root);
            rites = SisterOfMercyAnimations.RITES.bake(root);
            ends = new Ends(root, SisterOfMercyAnimations.DEATH, SisterOfMercyAnimations.FIDGET);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof SisterState s) || ends.dies(s)) return;
            long now = (long) (s.ageInTicks * 50), since = (long) (s.since * 50);
            float going = Math.min(1, s.walkAnimationSpeed * 2.5f);
            switch (s.act) {
                case MINISTER -> minister.apply(Math.min(since, 1790), 1);
                case ANOINT -> anoint.apply(Math.min(since, 1990), 1);
                case DRINK -> drink.apply(Math.min(since, 1890), 1);
                // The dead get up after two seconds, and that's when her head comes up.
                case RITES -> rites.apply(Math.min((long) (since * 1.3f), 2600), 1);
                case NONE -> {
                    idle.apply(now, (1 - going) * ends.rests(s));
                    walk.apply(now, going);
                    var head = root().getChild("head");
                    head.yRot += state.yRot * Math.PI / 180 * 0.7f;
                    head.xRot += state.xRot * Math.PI / 180 * 0.5f;
                }
            }
        }
    }

    private static final class Sister extends MobRenderer<SisterOfMercy, LivingEntityRenderState, SisterOfMercyModel> {
        Sister(EntityRendererProvider.Context context) {
            super(context, new SisterModel(context.bakeLayer(SISTER)), 0.5f);
            Identifier glow = skin("sister_of_mercy_glow");
            addLayer(new RenderLayer<LivingEntityRenderState, SisterOfMercyModel>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                    collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(glow), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            });
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new SisterState();
        }

        @Override
        public void extractRenderState(SisterOfMercy e, LivingEntityRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            ((SisterState) state).act = e.act();
            ((SisterState) state).since = e.tickCount - e.changed + partial;
            ((SisterState) state).readEnds(e, e.act() == SisterOfMercy.Act.NONE && ((SisterState) state).stands());
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("sister_of_mercy");
        }
    }

    // ---- The Chashmal ----

    private static final class KnotState extends EntityRenderState {
        boolean speaking, hurt;
        long seed;
        Vec3 fromCamera = Vec3.ZERO;
    }

    /** Drawn, not modelled: an amber heart, and lightning wound round it that never holds the same shape for long. */
    private static final class Knot extends EntityRenderer<Chashmal, KnotState> {
        Knot(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public KnotState createRenderState() {
            return new KnotState();
        }

        @Override
        public void extractRenderState(Chashmal e, KnotState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.speaking = e.speaking();
            state.hurt = e.hurtTime > 0 || e.deathTime > 0;
            state.seed = e.getId() * 7919L + (e.tickCount / (e.speaking() ? 2 : 7));
        }

        @Override
        public void submit(KnotState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(state, pose, collector, camera);
            // The camera isn't at the origin here, so what faces it is worked out from where it is.
            Vec3 at = new Vec3(state.x, state.y + 0.45, state.z).subtract(camera.pos);
            pose.pushPose();
            pose.translate(-at.x, 0.45 - at.y, -at.z);
            boolean loud = state.speaking;
            float dim = loud ? 1 : 0.3f;
            double beat = 1 + 0.08 * Math.sin(state.ageInTicks * (loud ? 0.9 : 0.15));
            collector.submitCustomGeometry(pose, AbyssSky.GLOW, (p, out) -> {
                Random r = new Random(state.seed);
                AbyssSky.halo(p, out, at.x, at.y, at.z, (loud ? 1.9 : 0.8) * beat, 255, 170, 50, 0.55f * dim);
                AbyssSky.halo(p, out, at.x, at.y, at.z, 0.42 * beat, 255, 214, 120, state.hurt ? 1 : 0.4f + 0.6f * dim);
                AbyssSky.sprite(p, out, at.x, at.y, at.z, 0.11 * beat, 255, state.hurt ? 255 : 226, state.hurt ? 255 : 150, 0.4f + 0.6f * dim);
                for (int k = 0, n = loud ? 9 : 3; k < n; k++) {
                    // Each strand is a loop round the heart, on a plane of its own.
                    double a = r.nextDouble() * Math.PI * 2, tilt = Math.acos(2 * r.nextDouble() - 1), size = (loud ? 0.36 : 0.24) + r.nextDouble() * (loud ? 0.3 : 0.08);
                    Vec3 axis = new Vec3(Math.sin(tilt) * Math.cos(a), Math.cos(tilt), Math.sin(tilt) * Math.sin(a)), u = axis.cross(Math.abs(axis.y) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0)).normalize(), w = axis.cross(u);
                    int steps = 9;
                    double start = r.nextDouble() * 6.28, sweep = Math.PI * (0.9 + r.nextDouble());
                    Vec3 was = null;
                    for (int i = 0; i <= steps; i++) {
                        double t = start + sweep * i / steps, q = size * (0.82 + r.nextDouble() * 0.36);
                        Vec3 on = at.add(u.scale(Math.cos(t) * q)).add(w.scale(Math.sin(t) * q));
                        if (was != null) {
                            ChesedSky.line(p, out, was, on, 0.022, 255, 246, 214, 0.95f * dim);
                            ChesedSky.line(p, out, was, on, 0.09, 255, 170, 60, 0.4f * dim);
                        }
                        was = on;
                    }
                    if (loud && r.nextInt(3) == 0) ChesedSky.line(p, out, was, was.add(was.subtract(at).scale(0.9 + r.nextDouble())), 0.02, 255, 236, 180, 0.8f);
                }
            });
            pose.popPose();
        }
    }
}
