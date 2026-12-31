package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.Bodies;
import darktorch.abyss.kin.Acting;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/**
 * Draws every {@link Acting} creature: standing and walking under whatever it's doing, and its death. A creature is one entry in the
 * list below, and its movements are listed in the order of its own numbers for them, from 1.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class Actors {
    private Actors() {}

    /** One creature's looks. */
    static final class Part<T extends Mob & Acting> {
        final Supplier<EntityType<T>> type;
        final String skin;
        final Supplier<LayerDefinition> body;
        final ModelLayerLocation layer;
        final AnimationDefinition idle, walk, death;
        AnimationDefinition[] acts = {};
        /** How fast the walk goes by, how far the legs are let swing, how large it's drawn, its shadow, and how much its head follows its eyes. */
        float pace = 2, size = 1, shadow = 0.5f, looks = 0.6f, far = 2, holds, holdsSize, carryHigh = 0.12f, carryOut = 0.42f;
        String head = "head";
        @Nullable AnimationDefinition rise, run;
        float runs;
        boolean falls;
        @Nullable Predicate<T> glows;
        @Nullable Tweak<T> tweak;

        Part(Supplier<EntityType<T>> type, String skin, Supplier<LayerDefinition> body, AnimationDefinition idle, AnimationDefinition walk, AnimationDefinition death) {
            this.type = type;
            this.skin = skin;
            this.body = body;
            this.idle = idle;
            this.walk = walk;
            this.death = death;
            layer = new ModelLayerLocation(DarkTorchMod.id(skin), "main");
        }

        Part<T> acts(AnimationDefinition... acts) {
            this.acts = acts;
            return this;
        }

        Part<T> sized(float size, float shadow, float pace) {
            this.size = size;
            this.shadow = shadow;
            this.pace = pace;
            return this;
        }

        /** Netzach's dead get up. This is how. */
        Part<T> rises(AnimationDefinition rise) {
            this.rise = rise;
            return this;
        }

        /**
         * A quicker gait for when it hurries, and how fast that goes by. Its feet are then taken to stand where they're put: they keep to the
         * ground however slowly it goes, so its pace has to be right. A pace is the seconds its gait lasts, times 5, over the blocks that takes it.
         */
        Part<T> runs(AnimationDefinition run, float pace) {
            this.run = run;
            runs = pace;
            return this;
        }

        /** How far, in blocks, any of it can be from where it stands: it's drawn while that much round it is in view. */
        Part<T> far(float blocks) {
            far = blocks;
            return this;
        }

        Part<T> looks(String head, float much) {
            this.head = head;
            looks = much;
            return this;
        }

        /** It has no end of its own, and goes over on its side like any other animal. */
        Part<T> falls() {
            falls = true;
            return this;
        }

        /** Shines only while this holds. */
        Part<T> glows(Predicate<T> when) {
            glows = when;
            return this;
        }

        /** What's in its hand is drawn above it, that high and that large: in front of it instead while it does the first of its acts. */
        Part<T> holds(float high, float large) {
            holds = high;
            holdsSize = large;
            return this;
        }

        /** Where what it holds is during the first of its acts: how high, and how far out in front. */
        Part<T> carries(float high, float out) {
            carryHigh = high;
            carryOut = out;
            return this;
        }

        /** Whatever else its parts do: shown, hidden or grown. */
        Part<T> also(Tweak<T> tweak) {
            this.tweak = tweak;
            return this;
        }
    }

    interface Tweak<T> {
        /** What to do to the parts, worked out from the creature. */
        Consumer<ModelPart> of(T creature, float partial);
    }

    private static final List<Part<?>> CAST = new ArrayList<>();

    static <T extends Mob & Acting> Part<T> add(Part<T> p) {
        CAST.add(p);
        return p;
    }

    static {
        Cast.all();
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (Part<?> p : CAST) event.registerLayerDefinition(p.layer, p.body);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        for (Part<?> p : CAST) renderer(event, p);
    }

    private static <T extends Mob & Acting> void renderer(EntityRenderersEvent.RegisterRenderers event, Part<T> p) {
        event.registerEntityRenderer(p.type.get(), c -> new Drawn<>(c, p));
    }

    static final class State extends LivingEntityRenderState {
        int act, was;
        /** Ticks into what it's doing, what it did before that, dying, and rising again; less than 0 when it isn't. */
        float into, dying = -1, rising = -1;
        boolean glows;
        @Nullable Consumer<ModelPart> tweak;
        final ItemStackRenderState held = new ItemStackRenderState();
    }

    private static final class Body extends EntityModel<State> {
        private final KeyframeAnimation idle, walk, death;
        private final @Nullable KeyframeAnimation rise, run;
        private final KeyframeAnimation[] acts;
        private final Part<?> part;
        private final @Nullable ModelPart head;

        Body(ModelPart root, Part<?> p) {
            super(root);
            part = p;
            idle = p.idle.bake(root);
            walk = p.walk.bake(root);
            death = p.death.bake(root);
            rise = p.rise == null ? null : p.rise.bake(root);
            run = p.run == null ? null : p.run.bake(root);
            acts = new KeyframeAnimation[p.acts.length];
            for (int i = 0; i < acts.length; i++) acts[i] = p.acts[i].bake(root);
            head = root.getAllParts().stream().filter(x -> x.hasChild(p.head)).findFirst().map(x -> x.getChild(p.head)).orElse(null);
        }

        @Override
        public void setupAnim(State s) {
            super.setupAnim(s);
            if (s.tweak != null) s.tweak.accept(root());
            if (s.rising >= 0 && rise != null) {
                rise.apply((long) (s.rising * 50), 1);
                return;
            }
            if (s.dying >= 0) {
                death.apply((long) (s.dying * 50), 1);
                return;
            }
            float still = 1;
            if (s.act > 0 && s.act <= acts.length) {
                var def = part.acts[s.act - 1];
                long at = (long) (s.into * 50);
                // Straight out of one thing into another there's nothing to fade from.
                float in = s.was > 0 ? 1 : Math.min(1, s.into / 3);
                if (def.looping()) at %= Math.max(1, (long) (def.lengthInSeconds() * 1000));
                else if (s.into * 50 >= def.lengthInSeconds() * 1000) at = (long) (def.lengthInSeconds() * 1000);
                acts[s.act - 1].apply(at, in);
                still = 1 - in;
            }
            if (still > 0) {
                float walks = still * Math.min(1, s.walkAnimationSpeed * (run == null ? 3 : 10));
                float runs = run == null ? 0 : (float) Mth.smoothstep(Math.clamp((s.walkAnimationSpeed - 0.55f) / 0.2f, 0, 1));
                if (walks > 0 && runs < 1) walk.applyWalk(s.walkAnimationPos, walks * (1 - runs), part.pace, 1);
                if (walks > 0 && runs > 0) run.applyWalk(s.walkAnimationPos, walks * runs, part.runs, 1);
                long round = Math.max(1, (long) (part.idle.lengthInSeconds() * 1000));
                if (still > walks) idle.apply((long) (s.ageInTicks * 50) % round, still - walks);
            }
            if (head != null) {
                head.yRot += s.yRot * Mth.DEG_TO_RAD * part.looks * still;
                head.xRot += s.xRot * Mth.DEG_TO_RAD * part.looks * 0.6f * still;
            }
        }
    }

    private static final class Drawn<T extends Mob & Acting> extends MobRenderer<T, State, Body> {
        private final Part<T> part;
        private final Identifier skin;
        private final ItemModelResolver items;

        Drawn(EntityRendererProvider.Context context, Part<T> p) {
            super(context, new Body(context.bakeLayer(p.layer), p), p.shadow);
            part = p;
            skin = DarkTorchMod.id("textures/entity/" + p.skin + ".png");
            Identifier glow = DarkTorchMod.id("textures/entity/" + p.skin + "_glow.png");
            addLayer(NetzachRenderers.glow(this, s -> s.glows ? glow : null));
            items = context.getItemModelResolver();
        }

        @Override
        protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(T e, float partial) {
            return super.getBoundingBoxForCulling(e, partial).inflate(part.far);
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(T e, State s, float partial) {
            super.extractRenderState(e, s, partial);
            if (e.act() != s.act) {
                s.was = s.act;
                s.act = e.act();
            }
            s.into = e.tickCount - e.since() + partial;
            s.dying = e.deathTime > 0 && !part.falls ? e.deathTime + partial - 1 : -1;
            s.rising = -1;
            s.glows = e.deathTime <= 0 && Bodies.of(e) == null && (part.glows == null || part.glows.test(e));
            s.held.clear();
            if (part.holds > 0 && !e.getMainHandItem().isEmpty()) items.updateForLiving(s.held, e.getMainHandItem(), ItemDisplayContext.FIXED, e);
            s.tweak = part.tweak == null ? null : part.tweak.of(e, partial);
            // Red for the blow, and its own colour as it goes down. It has an end of its own, so the game doesn't tip it over.
            s.hasRedOverlay = e.hurtTime > 0;
            if (!part.falls) s.deathTime = 0;
        }

        @Override
        public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            if (s.held.isEmpty()) return;
            pose.pushPose();
            pose.rotateDegrees(Axis.YP, 180 - s.bodyRot);
            boolean down = s.act == 1;
            pose.translate(0, down ? part.carryHigh : part.holds + 0.03 * Math.sin(s.ageInTicks * 1.2), down ? -part.carryOut : 0);
            pose.scale(part.holdsSize, part.holdsSize, part.holdsSize);
            pose.rotateDegrees(Axis.XP, 90);
            s.held.submit(pose, collector, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
        }

        @Override
        protected void setupRotations(State s, PoseStack pose, float bodyRot, float scale) {
            // How far down the garden has it is only reckoned after its state is made.
            var w = s.getRenderData(NetzachRenderers.WOUND);
            if (w != null && w.down() > 0) {
                s.deathTime = 0;
                float all = part.rise == null ? 0 : part.rise.lengthInSeconds() * 20;
                if (w.down() < 1 && part.rise != null) s.rising = (1 - w.down()) * all;
                else s.dying = w.down() * part.death.lengthInSeconds() * 20;
            }
            super.setupRotations(s, pose, bodyRot, scale);
        }

        @Override
        protected void scale(State s, PoseStack pose) {
            // The young are drawn with the grown one's model.
            float size = part.size * s.ageScale;
            pose.scale(size, size, size);
        }

        @Override
        public Identifier getTextureLocation(State s) {
            return skin;
        }
    }
}
