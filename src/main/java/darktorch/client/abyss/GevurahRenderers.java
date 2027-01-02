package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.GevurahBeasts;
import darktorch.abyss.mob.GevurahMobs;
import darktorch.client.AshRamAnimations;
import darktorch.client.AshRamModel;
import darktorch.client.EmberMothModel;
import darktorch.client.GremlinAnimations;
import darktorch.client.GremlinModel;
import darktorch.client.SalamanderAnimations;
import darktorch.client.SalamanderModel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.WitherSkeletonRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/** How Gevurah's own creatures look: scorched, with a brand burned into the chest that still glows. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class GevurahRenderers {
    private GevurahRenderers() {}

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GevurahMobs.HUSK.get(), Husk::new);
        event.registerEntityRenderer(GevurahMobs.GREMLIN.get(), Gremlin::new);
        event.registerEntityRenderer(GevurahMobs.CREEPER.get(), Fused::new);
        event.registerEntityRenderer(GevurahMobs.ARCHER.get(), Archer::new);
        // Borrowed until Visuals' own are in.
        event.registerEntityRenderer(darktorch.abyss.mob.GevurahFires.BLAZE.get(), net.minecraft.client.renderer.entity.BlazeRenderer::new);
        event.registerEntityRenderer(darktorch.abyss.mob.GevurahFires.GHAST.get(), net.minecraft.client.renderer.entity.GhastRenderer::new);
        event.registerEntityRenderer(darktorch.abyss.mob.GevurahFires.AIR.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(GevurahBeasts.RAM.get(), GevurahRenderers::ram);
        event.registerEntityRenderer(GevurahBeasts.SALAMANDER.get(), GevurahRenderers::salamander);
    }

    private static final ModelLayerLocation RAM = new ModelLayerLocation(DarkTorchMod.id("ash_ram"), "main"), SALAMANDER = new ModelLayerLocation(DarkTorchMod.id("salamander"), "main");
    private static final ModelLayerLocation GREMLIN = new ModelLayerLocation(DarkTorchMod.id("gremlin"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(RAM, AshRamModel::createBodyLayer);
        event.registerLayerDefinition(SALAMANDER, SalamanderModel::createBodyLayer);
        event.registerLayerDefinition(GevurahSky.MOTH_LAYER, EmberMothModel::createBodyLayer);
        event.registerLayerDefinition(GREMLIN, GremlinModel::createBodyLayer);
    }

    /** What the harmless ones need: how long since the one sudden move, and how far into the small habit. */
    private static final class BeastState extends LivingEntityRenderState {
        long moved, habit;
    }

    /** Rests and runs, with one sudden move, and a habit now and then for those that have one. */
    private static final class BeastBody extends EntityModel<LivingEntityRenderState> {
        private final KeyframeAnimation rest, go, move, habit;
        private final float moves, lasts, pace;
        private final ModelPart head;

        BeastBody(ModelPart root, ModelPart head, AnimationDefinition rest, AnimationDefinition go, float pace, AnimationDefinition move, @Nullable AnimationDefinition habit) {
            super(root);
            this.head = head;
            this.rest = rest.bake(root);
            this.go = go.bake(root);
            this.pace = pace;
            this.move = move.bake(root);
            this.habit = habit == null ? null : habit.bake(root);
            moves = move.lengthInSeconds() * 1000;
            lasts = habit == null ? 0 : habit.lengthInSeconds() * 1000;
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof BeastState s)) return;
            float going = Mth.clamp(s.walkAnimationSpeed * 2.2f, 0, 1);
            float sudden = s.moved < moves ? Mth.clamp((moves - s.moved) / 150, 0, 1) : 0;
            if (sudden > 0) move.apply(s.moved, sudden);
            float left = 1 - sudden, nibble = habit == null || s.habit >= lasts ? 0 : Mth.clamp(Math.min(s.habit, lasts - s.habit) / 200, 0, 1) * (1 - going) * left;
            if (nibble > 0) habit.apply(s.habit, nibble);
            rest.apply((long) (s.ageInTicks * 50), (left - nibble) * (1 - going));
            go.apply((long) (s.walkAnimationPos * pace), left * going);
            if (nibble == 0) {
                head.yRot += Mth.clamp(s.yRot, -45, 45) * Mth.DEG_TO_RAD * 0.6f * left;
                head.xRot += Mth.clamp(s.xRot, -30, 30) * Mth.DEG_TO_RAD * 0.5f * left;
            }
        }
    }

    private static final class Beasts<T extends GevurahBeasts.Beast> extends MobRenderer<T, BeastState, BeastBody> {
        /** Ticks between one mouthful and the next. */
        private static final int EVERY = 260;
        private final String name;
        private final float scale;

        Beasts(EntityRendererProvider.Context context, BeastBody body, String name, float shadow, float scale) {
            super(context, body, shadow);
            this.name = name;
            this.scale = scale;
            addLayer(new RenderLayer<>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, BeastState state, float yRot, float xRot) {
                    if (!state.isInvisible) collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(skin(name + "_glow")), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            });
        }

        @Override
        protected void scale(BeastState state, PoseStack pose) {
            pose.scale(scale, scale, scale);
        }

        @Override
        public BeastState createRenderState() {
            return new BeastState();
        }

        @Override
        public void extractRenderState(T e, BeastState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.moved = Math.max(0, (long) ((e.tickCount - e.moved + partial) * 50));
            state.habit = (long) ((state.ageInTicks + e.getId() * 137) % EVERY * 50);
        }

        @Override
        public Identifier getTextureLocation(BeastState state) {
            return skin(name);
        }
    }

    private static Beasts<GevurahBeasts.AshRam> ram(EntityRendererProvider.Context c) {
        ModelPart root = c.bakeLayer(RAM);
        return new Beasts<>(c, new BeastBody(root, root.getChild("body").getChild("neck"), AshRamAnimations.IDLE, AshRamAnimations.MOVE, 130, AshRamAnimations.BUTT, AshRamAnimations.GRAZE), "ash_ram", 0.6f, 1);
    }

    private static Beasts<GevurahBeasts.Salamander> salamander(EntityRendererProvider.Context c) {
        ModelPart root = c.bakeLayer(SALAMANDER);
        return new Beasts<>(c, new BeastBody(root, root.getChild("body").getChild("head"), SalamanderAnimations.BASK, SalamanderAnimations.RUN, 70, SalamanderAnimations.ALARM, null), "salamander", 0.35f, 1.15f);
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/gevurah/" + name + ".png");
    }

    private static final class Brand<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
        private final Identifier brand;

        Brand(RenderLayerParent<S, M> parent, String name) {
            super(parent);
            brand = skin(name + "_brand");
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
            if (!state.isInvisible && !state.isBaby) collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(brand), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }

    private static final class Husk extends ZombieRenderer {
        Husk(EntityRendererProvider.Context context) {
            super(context);
            addLayer(new Brand<>(this, "war_husk"));
        }

        @Override
        public Identifier getTextureLocation(ZombieRenderState state) {
            return skin(state.isBaby ? "war_husk_baby" : "war_husk");
        }
    }

    private static final class GremlinState extends Ends.State {
        GevurahMobs.Gremlin.Act act = GevurahMobs.Gremlin.Act.NONE;
        float since;
    }

    private static final class GremlinBody extends GremlinModel {
        private static final List<String> MIDDLE = List.of("waist", "body", "head", "jaw", "crest"), PAIRS = List.of("Sword", "Arm", "Blade", "Leg", "Shin", "Foot");
        private final KeyframeAnimation idle, run, circle, strike, rise;
        private final Ends ends;
        private final ModelPart head;
        private final Map<String, ModelPart> parts = new HashMap<>();

        GremlinBody(ModelPart root) {
            super(root);
            idle = GremlinAnimations.IDLE.bake(root);
            run = GremlinAnimations.RUN.bake(root);
            circle = GremlinAnimations.CIRCLE.bake(root);
            strike = GremlinAnimations.STRIKE.bake(root);
            rise = GremlinAnimations.RISE.bake(root);
            ends = new Ends(root, GremlinAnimations.DEATH, GremlinAnimations.FIDGET);
            find(root);
            head = parts.get("head");
        }

        private void find(ModelPart in) {
            for (String name : MIDDLE) if (in.hasChild(name)) keep(name, in.getChild(name));
            for (String pair : PAIRS) for (String side : List.of("left", "right")) if (in.hasChild(side + pair)) keep(side + pair, in.getChild(side + pair));
        }

        private void keep(String name, ModelPart part) {
            parts.put(name, part);
            find(part);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof GremlinState s) || ends.dies(s)) return;
            long now = (long) (s.ageInTicks * 50), since = (long) (s.since * 50);
            float going = Mth.clamp(s.walkAnimationSpeed * 1.6f, 0, 1);
            switch (s.act) {
                case STRIKE -> strike.apply(Math.min(since, 990), 1);
                case RISE -> rise.apply(Math.min(since, 2440), 1);
                case LEFT, RIGHT -> {
                    idle.apply(now, 1 - going);
                    circle.apply(now, going);
                    if (s.act == GevurahMobs.Gremlin.Act.RIGHT) mirror();
                }
                case NONE -> {
                    idle.apply(now, (1 - going) * ends.rests(s));
                    run.apply(now, going);
                    head.yRot += Mth.clamp(s.yRot, -60, 60) * Mth.DEG_TO_RAD * 0.7f;
                    head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.5f;
                }
            }
        }

        /** The circling was made going to its left. */
        private void mirror() {
            for (String name : MIDDLE) flip(parts.get(name), parts.get(name).storePose());
            for (String pair : PAIRS) {
                ModelPart left = parts.get("left" + pair), right = parts.get("right" + pair);
                PartPose was = left.storePose();
                flip(left, right.storePose());
                flip(right, was);
            }
        }

        private static void flip(ModelPart part, PartPose from) {
            part.x = -from.x();
            part.y = from.y();
            part.z = from.z();
            part.xRot = from.xRot();
            part.yRot = -from.yRot();
            part.zRot = -from.zRot();
        }
    }

    private static final class Gremlin extends MobRenderer<GevurahMobs.Gremlin, GremlinState, GremlinBody> {
        Gremlin(EntityRendererProvider.Context context) {
            super(context, new GremlinBody(context.bakeLayer(GREMLIN)), 0.55f);
            Identifier glow = skin("gremlin_glow");
            addLayer(new RenderLayer<GremlinState, GremlinBody>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, GremlinState state, float yRot, float xRot) {
                    if (!state.isInvisible) collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(glow), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            });
        }

        @Override
        public GremlinState createRenderState() {
            return new GremlinState();
        }

        @Override
        public void extractRenderState(GevurahMobs.Gremlin e, GremlinState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.act = e.act();
            state.since = e.tickCount - e.changed + partial;
            state.readEnds(e, state.act == GevurahMobs.Gremlin.Act.NONE && state.stands());
        }

        @Override
        public Identifier getTextureLocation(GremlinState state) {
            return skin("gremlin");
        }
    }

    private static final class Fused extends CreeperRenderer {
        Fused(EntityRendererProvider.Context context) {
            super(context);
            addLayer(new Brand<>(this, "war_creeper"));
        }

        @Override
        public Identifier getTextureLocation(CreeperRenderState state) {
            return skin("war_creeper");
        }
    }

    private static final class Archer extends WitherSkeletonRenderer {
        Archer(EntityRendererProvider.Context context) {
            super(context);
            addLayer(new Brand<>(this, "wither_archer"));
        }

        @Override
        protected void scale(SkeletonRenderState state, PoseStack pose) {
            pose.scale(1.2f, 1.2f, 1.2f);
        }

        @Override
        public Identifier getTextureLocation(SkeletonRenderState state) {
            return skin("wither_archer");
        }
    }
}
