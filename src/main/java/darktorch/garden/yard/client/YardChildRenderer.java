package darktorch.garden.yard.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.YardChildAnimations;
import darktorch.client.YardChildModel;
import darktorch.garden.yard.Hops;
import darktorch.garden.yard.Acts;
import darktorch.garden.yard.Part;
import darktorch.garden.yard.YardChild;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** A {@link YardChild}: in her block or out of it, with what she wears, going from each movement into the next. */
public final class YardChildRenderer extends MobRenderer<YardChild, YardChildRenderer.State, YardChildRenderer.Body> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("garden_yard_child"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/garden_yard/child.png");
    /** Ticks to go from one movement into another. */
    private static final float BLENDS = 3;

    static final class State extends LivingEntityRenderState {
        int act, was;
        /** For each {@link Part.Place} in order. */
        final Part[] worn = new Part[Part.Place.values().length];
        final int[] size = new int[worn.length];
        int face, build;
        /** Ticks into each, and how long her hop is. */
        float into, wasInto, hop, lean;
        boolean freed;
    }

    YardChildRenderer(EntityRendererProvider.Context context) {
        super(context, new Body(context.bakeLayer(LAYER), false), 0.3f);
        addLayer(new Smock(this, new Body(context.bakeLayer(LAYER), true)));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return SKIN;
    }

    @Override
    public void extractRenderState(YardChild c, State s, float partial) {
        super.extractRenderState(c, s, partial);
        s.act = c.act();
        s.was = c.was();
        // Where she's drawn is a tick behind where she is, and so is what she's doing.
        s.into = Math.max(0, s.ageInTicks - c.since() - 1);
        s.wasInto = Math.max(0, s.ageInTicks - c.wasSince() - 1);
        s.hop = c.hopTicks();
        s.lean = c.lean(partial);
        s.freed = c.freed();
        for (Part.Place p : Part.Place.values()) {
            s.worn[p.ordinal()] = c.shown(p);
            s.size[p.ordinal()] = c.shownSize(p);
        }
        s.face = c.face();
        s.build = c.shownLean();
        s.bodyRot = Mth.rotLerp(partial, c.yRotO, c.getYRot());
    }

    /** Down a slide she's tipped to lie along it. Her box is held up by its back edge there, so she's let down onto it. */
    @Override
    protected void setupRotations(State s, PoseStack pose, float bodyRot, float scale) {
        if (s.lean > 0) pose.translate(0, -Math.tan(s.lean) * Hops.WIDE / 2, 0);
        super.setupRotations(s, pose, bodyRot, scale);
        if (s.lean > 0) pose.rotate(Axis.XP.rotation(-s.lean));
    }

    /** The band round her chest, which goes from dark to chalk as she leans from heavy to light. Her stone never changes. */
    private static final class Smock extends RenderLayer<State, Body> {
        private static final int[] TONES = {0xFF4A4644, 0xFF6B6663, 0xFF8D8783, 0xFFABA59F, 0xFFC4BFB8, 0xFFDDD9D2, 0xFFF6F3EC};
        private final Body band;

        Smock(RenderLayerParent<State, Body> parent, Body band) {
            super(parent);
            this.band = band;
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State s, float yRot, float xRot) {
            if (!s.isInvisible) coloredCutoutModelCopyLayerRender(band, SKIN, pose, collector, light, s, TONES[s.build + 3], 1);
        }
    }

    static final class Body extends YardChildModel {
        private static final float[] SIZES = {1, 1, 1.18f, 1.36f};

        private final Int2ObjectMap<KeyframeAnimation> does = new Int2ObjectOpenHashMap<>();
        private final ModelPart body, block, seat, eyes, hair, band, head, neck, chest, hips, armLeft, armRight, legLeft, legRight;
        private final Map<Part, ModelPart> parts = new EnumMap<>(Part.class);
        private final boolean onlyBand;

        /** onlyBand: nothing of her is drawn but the band, for {@link Smock}. */
        Body(ModelPart root, boolean onlyBand) {
            super(root);
            this.onlyBand = onlyBand;
            ActMoves.ALL.forEach((act, how) -> does.put((int) act, how.bake(root)));
            Function<String, ModelPart> named = root.createPartLookup();
            body = named.apply("body");
            block = named.apply("block");
            seat = named.apply("seat");
            eyes = named.apply("eyes");
            hair = named.apply("hair");
            band = named.apply("band");
            head = named.apply("head");
            neck = named.apply("neck");
            chest = named.apply("chest_bulk");
            hips = named.apply("hips_bulk");
            armLeft = named.apply("arm_left");
            armRight = named.apply("arm_right");
            legLeft = named.apply("leg_left");
            legRight = named.apply("leg_right");
            for (Part p : Part.values()) parts.put(p, named.apply(p == Part.HOOP ? "hoop_held" : p.id()));
            if (onlyBand) for (ModelPart p : root.getAllParts()) p.skipDraw = p != band;
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            State s = (State) state;
            block.visible = !s.freed;
            seat.visible = false; // only for pictures
            eyes.visible = s.face > 0;
            hair.visible = s.face > 1;
            band.visible = onlyBand;
            parts.forEach((part, p) -> p.visible = s.worn[part.place.ordinal()] == part);
            float now = Math.min(1, s.into / BLENDS);
            if (now < 1) does(s, s.was, s.wasInto, 1 - now);
            does(s, s.act, s.into, now);
            holds(s);
            if (!s.freed) boxed();
            parts.forEach((part, p) -> {
                if (p.visible) grow(p, SIZES[Mth.clamp(s.size[part.place.ordinal()], 0, 3)]);
            });
            build(-s.build / 3f);
            hats(s);
        }

        /** Some things have to be held up, whatever else she's doing. */
        private void holds(State s) {
            Part in = s.worn[Part.Place.HANDS.ordinal()];
            if (s.act == Acts.TICKLE) return;
            if (in == Part.BOAT) {
                armLeft.resetPose();
                armRight.resetPose();
                does.get(ActMoves.CARRY).apply((long) (s.ageInTicks * 50), 1);
            } else if (in == Part.BELL || in == Part.FEATHER) {
                armRight.resetPose();
                does.get(ActMoves.RAISE).apply(0, 1);
            }
        }

        /** Her toes in the notches, and the block out of the ground whichever way she tips. */
        private void boxed() {
            legLeft.resetPose();
            legRight.resetPose();
            does.get(ActMoves.BOXED).apply(0, 1);
            body.y = Math.min(body.y, 24 - 6 * (Math.abs(Mth.sin(body.xRot)) + Math.abs(Mth.sin(body.zRot))));
        }

        private static void grow(ModelPart p, float by) {
            p.xScale *= by;
            p.yScale *= by;
            p.zScale *= by;
        }

        /** From -1, slim and long-necked, to 1, squat and broad. The numbers are the artist's, from build() in garden_yard_child.py. */
        private void build(float heavy) {
            if (heavy == 0) return;
            boolean h = heavy > 0;
            float w = Math.abs(heavy), across = 1 + (h ? 0.8f : -0.2f) * w, through = 1 + (h ? 0.45f : -0.15f) * w, arms = (across - 1) * 2.5f, legs = (h ? 1.1f : -0.3f) * w;
            chest.xScale *= across;
            chest.zScale *= through;
            hips.xScale *= 1 + (h ? 0.6f : -0.22f) * w;
            hips.zScale *= through;
            for (ModelPart p : new ModelPart[] {legLeft, legRight}) {
                p.xScale *= 1 + (h ? 0.4f : -0.2f) * w;
                p.zScale *= 1 + (h ? 0.25f : -0.1f) * w;
            }
            armLeft.x += arms;
            armRight.x -= arms;
            legLeft.x += legs;
            legRight.x -= legs;
            if (!h) {
                head.y -= 2 * w;
                neck.y -= 2 * w;
            }
            grow(body, 1 + (h ? -0.1f : 0.04f) * w);
        }

        /** What rides on top of a hat goes up by as much as the hat does. */
        private void hats(State s) {
            Part hat = s.worn[Part.Place.HEAD.ordinal()];
            float up = hat == Part.BUCKET || hat == Part.POT ? 5 : hat == Part.LEAF_HAT ? 1.2f : 0;
            up *= SIZES[Mth.clamp(s.size[Part.Place.HEAD.ordinal()], 0, 3)];
            parts.get(Part.SNAIL).y -= up;
            parts.get(Part.BOAT).y -= up;
        }

        private void does(State s, int act, float into, float much) {
            if (much <= 0 || act == Acts.STILL) return;
            // A hop's movement is stretched over however long the hop is.
            float ticks = act == Acts.HOP ? Math.min(1, into / s.hop) * YardChildAnimations.HOP.lengthInSeconds() * 20 : into;
            does.getOrDefault(act == Acts.SLIDE && !s.freed ? ActMoves.IN_BLOCK : act, does.get(Acts.IDLE)).apply((long) (ticks * 50), much);
        }
    }
}
