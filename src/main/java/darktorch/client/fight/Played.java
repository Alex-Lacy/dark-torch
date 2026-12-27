package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.client.abyss.NetzachRenderers;
import darktorch.fight.Fight;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/**
 * Draws a boss that has a body and movements of its own. A movement was drawn at its own pace, so each act says which moment of its movement
 * comes at which of its ticks, and it's stretched to fit in between: the blow in the picture lands with the blow.
 */
final class Played<T extends Fight<?>> extends MobRenderer<T, FightState, Played.Body> {
    /** {@code marks}: tick, second, tick, second, and so on. Without any it goes at its own pace. */
    private record Move(AnimationDefinition what, double[] marks, @Nullable Predicate<FightState> only) {}

    interface Shape {
        /** What else its parts do, after its movement: by name. */
        void of(Function<String, ModelPart> parts, FightState s);
    }

    /** One body, and what it does in each act. */
    static final class Look<T extends Fight<?>> {
        final String skin;
        final Supplier<LayerDefinition> made;
        final ModelLayerLocation layer;
        private final Map<Enum<?>, List<Move>> acts = new HashMap<>();
        private @Nullable AnimationDefinition idle, walk, laterIdle, laterWalk, death;
        private float size = 1, shadow = 1, pace = 1, stride, pivotTurn = 60;
        private @Nullable AnimationDefinition pivot;
        private @Nullable String hips, chest;
        private int dies = 40;
        private @Nullable BiConsumer<T, FightState> reads;
        private @Nullable Shape shape, bends;
        private @Nullable AnimationDefinition also;
        private @Nullable Predicate<FightState> alsoOnly;
        private @Nullable BiConsumer<Rig, FightState> held;
        private String[] hand = {};
        private boolean glows = true;
        private final List<Function<Played<T>, RenderLayer<FightState, Body>>> layers = new ArrayList<>();
        private @Nullable Shape over;
        private int overTint;
        private @Nullable Function<FightState, String> skins;
        private @Nullable Function<FightState, Float> thin;
        private @Nullable ToIntFunction<FightState> tint;
        private @Nullable Function<FightState, AnimationDefinition> poses;

        Look(String skin, Supplier<LayerDefinition> made) {
            this.skin = skin;
            this.made = made;
            layer = new ModelLayerLocation(DarkTorchMod.id("fight/" + skin), "main");
            LOOKS.add(this);
        }

        Look<T> sized(double size, double shadow) {
            this.size = (float) size;
            this.shadow = (float) shadow;
            return this;
        }

        /** Standing, and going along; {@code pace} is how fast the second goes by for each block it walks. */
        Look<T> stands(AnimationDefinition idle, AnimationDefinition walk, double pace) {
            this.idle = idle;
            this.walk = walk;
            this.pace = (float) pace;
            return this;
        }

        /** Its feet keep to the ground: how many blocks it goes for each round of its walk. */
        Look<T> strides(double blocks) {
            stride = (float) blocks;
            return this;
        }

        /** How it steps round where it stands, and how many degrees each round of that takes it to its right. */
        Look<T> pivots(AnimationDefinition pivot, double degrees) {
            this.pivot = pivot;
            pivotTurn = (float) degrees;
            return this;
        }

        /** For one that walks without looking where it's going: {@code hips} turn the way it goes, and {@code chest} stays as it was. */
        Look<T> hips(String hips, String chest) {
            this.hips = hips;
            this.chest = chest;
            return this;
        }

        /** The same, once it has changed. */
        Look<T> later(AnimationDefinition idle, AnimationDefinition walk) {
            laterIdle = idle;
            laterWalk = walk;
            return this;
        }

        /** For what's never seen to move: which one moment it's in, instead of anything else, and with nothing between that and the last. */
        Look<T> poses(Function<FightState, AnimationDefinition> poses) {
            this.poses = poses;
            return this;
        }

        Look<T> dies(AnimationDefinition death, int ticks) {
            this.death = death;
            dies = ticks;
            return this;
        }

        Look<T> on(Enum<?> act, AnimationDefinition what, double... marks) {
            return on(act, null, what, marks);
        }

        /** The same, but only while that's so. Whichever comes first and is so is the one it does. */
        Look<T> on(Enum<?> act, @Nullable Predicate<FightState> only, AnimationDefinition what, double... marks) {
            acts.computeIfAbsent(act, a -> new ArrayList<>()).add(new Move(what, marks, only));
            return this;
        }

        /** What it does in an act once it has changed, if it isn't the same. */
        Look<T> laterOn(Enum<?> act, AnimationDefinition what, double... marks) {
            acts.computeIfAbsent(act, a -> new ArrayList<>()).addFirst(new Move(what, marks, s -> s.form > 0));
            return this;
        }

        /** Something else that goes on while that's so, in parts its movement says nothing of. */
        Look<T> also(AnimationDefinition what, Predicate<FightState> only) {
            also = what;
            alsoOnly = only;
            return this;
        }

        private @Nullable Move move(FightState s) {
            for (Move m : acts.getOrDefault(s.act, List.of())) if (m.only == null || m.only.test(s)) return m;
            return null;
        }

        Look<T> reads(BiConsumer<T, FightState> reads) {
            this.reads = reads;
            return this;
        }

        Look<T> shape(Shape shape) {
            this.shape = shape;
            return this;
        }

        /** The same, but before one movement is eased into the next. */
        Look<T> bends(Shape bends) {
            this.bends = bends;
            return this;
        }

        /** Something made of blocks in its hand. {@code hand} is the way there from the body: each part in turn. */
        Look<T> held(BiConsumer<Rig, FightState> held, String... hand) {
            this.held = held;
            this.hand = hand;
            return this;
        }

        /** How much of it can be seen through, from 0 for none of it. */
        Look<T> thin(Function<FightState, Float> thin) {
            this.thin = thin;
            return this;
        }

        /** A colour laid over all of it. */
        Look<T> tint(ToIntFunction<FightState> tint) {
            this.tint = tint;
            return this;
        }

        /** Some of its parts drawn again over themselves, shining. {@code over} says which, by what it leaves to be drawn. */
        Look<T> over(int tint, Shape over) {
            overTint = tint;
            this.over = over;
            return this;
        }

        /** Another skin for how it is now, under textures/entity as the first one is. Each has a glow of its own. */
        Look<T> skins(Function<FightState, String> skins) {
            this.skins = skins;
            return this;
        }

        private Identifier skin(FightState s, String end) {
            return DarkTorchMod.id("textures/entity/" + (skins == null ? skin : skins.apply(s)) + end);
        }

        /** Something more that's drawn over it. */
        Look<T> layer(Function<Played<T>, RenderLayer<FightState, Body>> layer) {
            layers.add(layer);
            return this;
        }

        Look<T> dull() {
            glows = false;
            return this;
        }
    }

    private static final List<Look<?>> LOOKS = new ArrayList<>();

    /** How one boss stood when it was last drawn, and how its feet have gone. */
    static final class Last {
        /** Ticks to get from one movement into the next. */
        private static final float BLEND = 5;
        private @Nullable Object doing;
        private float age, since;
        private float @Nullable [] shown, from;
        private double time = -1, x, z, walked, turned;
        private float yaw, going, turning, hips;

        /** Where its feet have got to since it was last drawn. */
        private void goes(Fight<?> e, float partial, float bodyRot, Look<?> look) {
            double now = e.tickCount + partial, dt = now - time;
            Vec3 at = e.getPosition(partial);
            double dx = at.x - x, dz = at.z - z, gone = Math.hypot(dx, dz);
            float round = Mth.wrapDegrees(bodyRot - yaw);
            if (dt == 0) return;
            time = now;
            x = at.x;
            z = at.z;
            yaw = bodyRot;
            // It was put somewhere else, or it's a long time since anybody looked.
            if (dt < 0 || dt > 10 || gone > 2 * dt) return;
            float soon = (float) Math.min(1, dt * 0.35);
            going += (Mth.clamp((float) (gone / dt) * 16, 0, 1) - going) * soon;
            turning += (Mth.clamp(Math.abs(round) / (float) dt * 0.7f, 0, 1) - turning) * soon;
            turned += round / look.pivotTurn;
            if (gone < 0.002 * dt) return;
            float way = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - bodyRot);
            // More behind it than beside it, and it walks backward.
            boolean back = Math.abs(way) > (look.hips == null || hips * way > 0 ? 100 : 80);
            walked += (back ? -gone : gone) / look.stride;
            if (look.hips != null) hips += (Mth.clamp(back ? Mth.wrapDegrees(way + 180) : way, -75, 75) - hips) * soon;
        }

        /** Whether it's on its way somewhere. */
        boolean walks() {
            return going > 0.4f;
        }

        /** Eases the parts from how they were when its movement changed. */
        private void eases(List<ModelPart> all, @Nullable Object does, float into, float now) {
            if (shown != null && (does != doing || does != null && into < age - 1)) {
                from = shown.clone();
                since = now;
            }
            if (shown == null) shown = new float[all.size() * 9];
            doing = does;
            age = into;
            float t = Mth.clamp((now - since) / BLEND, 0, 1), w = t * t * (3 - 2 * t);
            if (w >= 1) from = null;
            int k = 0;
            for (ModelPart p : all) {
                if (from != null) {
                    p.x = Mth.lerp(w, from[k], p.x);
                    p.y = Mth.lerp(w, from[k + 1], p.y);
                    p.z = Mth.lerp(w, from[k + 2], p.z);
                    p.xRot = turns(w, from[k + 3], p.xRot);
                    p.yRot = turns(w, from[k + 4], p.yRot);
                    p.zRot = turns(w, from[k + 5], p.zRot);
                    p.xScale = Mth.lerp(w, from[k + 6], p.xScale);
                    p.yScale = Mth.lerp(w, from[k + 7], p.yScale);
                    p.zScale = Mth.lerp(w, from[k + 8], p.zScale);
                }
                shown[k++] = p.x;
                shown[k++] = p.y;
                shown[k++] = p.z;
                shown[k++] = p.xRot;
                shown[k++] = p.yRot;
                shown[k++] = p.zRot;
                shown[k++] = p.xScale;
                shown[k++] = p.yScale;
                shown[k++] = p.zScale;
            }
        }

        /** The short way round. */
        private static float turns(float w, float from, float to) {
            float by = (float) Math.IEEEremainder(to - from, Math.PI * 2);
            return to - by * (1 - w);
        }
    }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (Look<?> l : LOOKS) event.registerLayerDefinition(l.layer, l.made);
    }

    static final class Body extends EntityModel<FightState> {
        private final Look<?> look;
        private final Map<AnimationDefinition, KeyframeAnimation> baked = new HashMap<>();
        private final Function<String, ModelPart> parts;
        private final @Nullable Shape over;
        private final List<ModelPart> all;

        Body(ModelPart root, Look<?> look) {
            this(root, look, null);
        }

        Body(ModelPart root, Look<?> look, @Nullable Shape over) {
            super(root);
            this.look = look;
            this.over = over;
            parts = root.createPartLookup();
            all = root.getAllParts();
        }

        /** Its feet: walking, stepping round, or neither. */
        private void steps(FightState s, @Nullable AnimationDefinition idle, @Nullable AnimationDefinition walk) {
            Last l = s.last;
            float goes = walk == null ? 0 : l.going, turns = look.pivot == null ? 0 : l.turning * (1 - goes);
            if (idle != null) play(idle, s.ageInTicks / 20, 1 - goes - turns);
            if (goes > 0) play(walk, Mth.positiveModulo(l.walked, 1) * walk.lengthInSeconds(), goes);
            if (turns > 0) play(look.pivot, Mth.positiveModulo(l.turned, 1) * look.pivot.lengthInSeconds(), turns);
            if (look.hips == null) return;
            float by = l.hips * goes * Mth.DEG_TO_RAD;
            parts.apply(look.hips).yRot += by;
            parts.apply(look.chest).yRot -= by;
        }

        private void play(AnimationDefinition what, double seconds, float much) {
            double length = what.lengthInSeconds();
            if (what.looping()) seconds %= length;
            baked.computeIfAbsent(what, w -> w.bake(root())).apply((long) (Math.clamp(seconds, 0, length) * 1000), much);
        }

        private static double at(double[] marks, float age) {
            if (marks.length == 0) return age / 20;
            double t0 = 0, s0 = 0;
            for (int k = 0; k < marks.length; k += 2) {
                if (age < marks[k]) return s0 + (marks[k + 1] - s0) * (age - t0) / Math.max(0.01, marks[k] - t0);
                t0 = marks[k];
                s0 = marks[k + 1];
            }
            // Past the last of them it goes on at its own pace.
            return s0 + (age - t0) / 20;
        }

        @Override
        public void setupAnim(FightState s) {
            super.setupAnim(s);
            Object does = null;
            if (look.poses != null) play(look.poses.apply(s), 0, 1);
            else if (s.dying >= 0 && look.death != null) {
                play(look.death, s.dying * look.death.lengthInSeconds(), 1);
                does = look.death;
            } else {
                Move m = look.move(s);
                boolean later = s.form > 0 && look.laterIdle != null;
                AnimationDefinition idle = later ? look.laterIdle : look.idle, walk = later ? look.laterWalk : look.walk;
                if (m != null) play(m.what, at(m.marks, s.age), 1);
                else if (look.stride > 0) steps(s, idle, walk);
                else if (idle != null) {
                    float going = walk == null ? 0 : Mth.clamp(s.walkAnimationSpeed * 2.5f, 0, 1);
                    play(idle, s.ageInTicks / 20, 1 - going);
                    if (going > 0) play(walk, s.walkAnimationPos * 0.1 * look.pace, going);
                }
                if (look.also != null && look.alsoOnly != null && look.alsoOnly.test(s)) play(look.also, s.ageInTicks / 20, Math.min(1, s.age / 3));
                does = m;
            }
            if (look.bends != null) look.bends.of(parts, s);
            // It never jumps from one movement to the next.
            if (look.poses == null && s.last != null) s.last.eases(all, does, s.age, s.ageInTicks);
            if (look.shape != null) look.shape.of(parts, s);
            if (over != null) over.of(parts, s);
        }
    }

    private final Look<T> look;
    private final Identifier skin;
    private final Map<T, Last> lasts = new WeakHashMap<>();

    Played(EntityRendererProvider.Context context, Look<T> look) {
        super(context, new Body(context.bakeLayer(look.layer), look), look.shadow);
        this.look = look;
        skin = DarkTorchMod.id("textures/entity/" + look.skin + ".png");
        Identifier glow = DarkTorchMod.id("textures/entity/" + look.skin + "_glow.png");
        if (look.glows) addLayer(NetzachRenderers.glow(this, s -> s.dying >= 0 ? null : look.skins == null ? glow : look.skin(s, "_glow.png")));
        if (look.over != null) addLayer(new Over(this, new Body(context.bakeLayer(look.layer), look, look.over)));
        for (var l : look.layers) addLayer(l.apply(this));
    }

    private final class Over extends RenderLayer<FightState, Body> {
        private final Body body;

        Over(Played<T> of, Body body) {
            super(of);
            this.body = body;
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, FightState s, float yRot, float xRot) {
            if (!s.isInvisible) collector.order(1).submitModel(body, s, pose, RenderTypes.entityTranslucentEmissive(skin), light, OverlayTexture.NO_OVERLAY, look.overTint, null, s.outlineColor);
        }
    }

    @Override
    public FightState createRenderState() {
        return new FightState();
    }

    @Override
    protected AABB getBoundingBoxForCulling(T e, float partial) {
        return e.getBoundingBox().inflate(16);
    }

    @Override
    public void extractRenderState(T e, FightState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.read(e, partial, look.dies);
        s.hasRedOverlay = e.hurtTime > 0;
        s.last = lasts.computeIfAbsent(e, k -> new Last());
        if (look.stride > 0) s.last.goes(e, partial, s.bodyRot, look);
        if (look.reads != null) look.reads.accept(e, s);
    }

    private float thin(FightState s) {
        return look.thin == null ? 0 : look.thin.apply(s);
    }

    @Override
    protected @Nullable RenderType getRenderType(FightState s, boolean visible, boolean through, boolean outlined) {
        return visible && thin(s) > 0 ? RenderTypes.entityTranslucent(skin) : super.getRenderType(s, visible, through, outlined);
    }

    @Override
    protected int getModelTint(FightState s) {
        int all = look.tint == null ? super.getModelTint(s) : look.tint.applyAsInt(s);
        return thin(s) <= 0 ? all : (int) ((all >>> 24) * (1 - thin(s))) << 24 | all & 0xFFFFFF;
    }

    @Override
    protected void scale(FightState s, PoseStack pose) {
        pose.scale(look.size, look.size, look.size);
    }

    @Override
    public void submit(FightState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(s, pose, collector, camera);
        if (look.held == null || s.isInvisible) return;
        Rig r = new Rig();
        look.held.accept(r, s);
        pose.pushPose();
        pose.scale(s.scale, s.scale, s.scale);
        setupRotations(s, pose, s.bodyRot, s.scale);
        pose.scale(-1, -1, 1);
        scale(s, pose);
        pose.translate(0, -1.501f, 0);
        model.setupAnim(s);
        for (String part : look.hand) model.parts.apply(part).translateAndRotate(pose);
        pose.scale(-1, -1, 1);
        r.submit(pose, collector, s.lightCoords, s.hasRedOverlay);
        pose.popPose();
    }

    /** Where each of these parts is just now, from the camera. {@code path} is the way there from the body, and the last of it is each of {@code ends} in turn. */
    List<org.joml.Vector3f> where(FightState s, PoseStack pose, List<String> path, List<String> ends) {
        List<org.joml.Vector3f> out = new ArrayList<>();
        pose.pushPose();
        pose.scale(s.scale, s.scale, s.scale);
        setupRotations(s, pose, s.bodyRot, s.scale);
        pose.scale(-1, -1, 1);
        scale(s, pose);
        pose.translate(0, -1.501f, 0);
        model.setupAnim(s);
        for (String part : path) model.parts.apply(part).translateAndRotate(pose);
        for (String end : ends) {
            ModelPart p = model.parts.apply(end);
            if (!p.visible) continue;
            pose.pushPose();
            p.translateAndRotate(pose);
            out.add(pose.last().pose().getTranslation(new org.joml.Vector3f()));
            pose.popPose();
        }
        pose.popPose();
        return out;
    }

    @Override
    public Identifier getTextureLocation(FightState s) {
        return look.skins == null ? skin : look.skin(s, ".png");
    }
}
