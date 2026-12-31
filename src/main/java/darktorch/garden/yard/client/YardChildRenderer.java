package darktorch.garden.yard.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.YardChildAnimations;
import darktorch.client.YardChildModel;
import darktorch.garden.yard.Hops;
import darktorch.garden.yard.Acts;
import darktorch.garden.yard.FieldDay;
import darktorch.garden.yard.Part;
import darktorch.garden.yard.Raising;
import darktorch.garden.yard.Poses;
import darktorch.garden.yard.Yard;
import darktorch.garden.yard.YardChild;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

/** A {@link YardChild}: in her block or out of it, with what she wears, going from each movement into the next. */
public final class YardChildRenderer extends MobRenderer<YardChild, YardChildRenderer.State, YardChildRenderer.Body> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("garden_yard_child"), "main");
    static final Identifier SKIN = DarkTorchMod.id("textures/entity/garden_yard/child.png");
    /** Ticks to go from one movement into another. */
    private static final float BLENDS = 3;
    private static final Identifier GLOW = DarkTorchMod.id("textures/entity/garden_yard/child_glow.png");
    /** The least light on one who's waiting to be found. */
    private static final int FOUND = 12;

    static final class State extends LivingEntityRenderState {
        int act, was;
        /** For each {@link Part.Place} in order. */
        final Part[] worn = new Part[Part.Place.values().length];
        final int[] size = new int[worn.length];
        int face;
        /** From -3 to 3, and between while she bends; and how far she's squashed (under 0) or stretched by it. */
        float build, bends;
        /** What she's cut from: the end of the name of her skin, or nothing for field stone. */
        String stone = "";
        /** What she's dressed as, and what her carver handed down to her, which shows only on a plain smock. */
        Raising.@Nullable Tally calling, trim;
        /** Ticks into each, and how long her hop is. */
        float into, wasInto, lean;
        int crouch, air;
        boolean freed, full, minds;
        /** On her owner's back, where she has her empty block under her if that's being carried too. How far she's ducked, how far she's hidden her face, and how long she's been shaking her head (or -1). */
        boolean rides, seat;
        final ItemStackRenderState slate = new ItemStackRenderState();
        float duck, hide, shake = -1;
        /** How far her bucket's got from her head, at 0, to her mittens, at 1. */
        float pail;
    }

    private final ItemModelResolver items;

    YardChildRenderer(EntityRendererProvider.Context context) {
        super(context, new Body(context.bakeLayer(LAYER), false), 0.3f);
        items = context.getItemModelResolver();
        addLayer(new Leaning(this));
        addLayer(new Smock(this, new Body(context.bakeLayer(LAYER), true)));
        addLayer(new Glow(this));
    }

    private static final Map<String, Identifier> SKINS = new java.util.concurrent.ConcurrentHashMap<>();

    static Identifier skin(State s) {
        return s.stone.isEmpty() ? SKIN : SKINS.computeIfAbsent(s.stone, n -> DarkTorchMod.id("textures/entity/garden_yard/child_" + n + ".png"));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return skin(state);
    }

    @Override
    public void extractRenderState(YardChild c, State s, float partial) {
        super.extractRenderState(c, s, partial);
        s.act = c.act();
        s.was = c.was();
        // Where she's drawn is a tick behind where she is, and so is what she's doing.
        s.into = Math.max(0, s.ageInTicks - c.since() - 1);
        s.wasInto = Math.max(0, s.ageInTicks - c.wasSince() - 1);
        s.crouch = c.crouches();
        s.air = c.flies();
        s.lean = c.lean(partial);
        s.freed = c.freed();
        s.full = c.full();
        s.minds = c.minds();
        s.pail = c.pail(s.full || dips(s) && c.shown(Part.Place.HEAD) == Part.BUCKET, s.ageInTicks);
        for (Part.Place p : Part.Place.values()) {
            s.worn[p.ordinal()] = c.shown(p);
            s.size[p.ordinal()] = c.shownSize(p);
        }
        s.slate.clear();
        if (c.slate()) items.updateForNonLiving(s.slate, SLATE.get(), ItemDisplayContext.FIXED, c);
        s.face = c.face();
        s.calling = c.calling();
        s.trim = c.trim();
        s.build = c.bent(partial);
        s.bends = c.bends(partial);
        s.stone = c.stone().isEmpty() ? FieldDay.stone(c) : c.stone();
        s.bodyRot = Mth.rotLerp(partial, c.yRotO, c.getYRot());
        // Lamplight doesn't go far on the floors of the Abyss, and there she is to be found.
        if (!s.freed && !s.stone.isEmpty()) s.lightCoords = LightCoordsUtil.pack(Math.max(FOUND, LightCoordsUtil.block(s.lightCoords)), LightCoordsUtil.sky(s.lightCoords));
    }

    /** Tipping it out and looking into it are done with it whether it's full or not. */
    private static boolean dips(State s) {
        return s.act == Poses.POUR || s.act == Poses.PEER;
    }

    /** Down a slide she's tipped to lie along it. Her box is held up by its back edge there, so she's let down onto it. */
    @Override
    protected void setupRotations(State s, PoseStack pose, float bodyRot, float scale) {
        if (s.lean > 0) pose.translate(0, -Math.tan(s.lean) * Hops.WIDE / 2, 0);
        super.setupRotations(s, pose, bodyRot, scale);
        if (s.lean > 0) pose.rotate(Axis.XP.rotation(-s.lean));
    }

    private static final java.util.function.Supplier<ItemStack> SLATE = com.google.common.base.Suppliers.memoize(() -> new ItemStack(Yard.SLATE.get()));

    /** The slate, against the front of her block. */
    private static final class Leaning extends RenderLayer<State, Body> {
        Leaning(RenderLayerParent<State, Body> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State s, float yRot, float xRot) {
            if (s.slate.isEmpty()) return;
            pose.pushPose();
            pose.translate(0.22f, 19.8f / 16, -8 / 16f);
            pose.rotate(Axis.ZP.rotationDegrees(174));
            pose.rotate(Axis.XP.rotationDegrees(-16));
            pose.scale(0.55f, 0.55f, 0.55f);
            s.slate.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
        }
    }

    static int tone(State s) {
        return Smock.TONES[Mth.clamp(Math.round(s.build) + 3, 0, 6)];
    }

    /** The band round her chest, which goes from dark to chalk as she leans from heavy to light. Her stone never changes. */
    private static final class Smock extends RenderLayer<State, Body> {
        private static final int[] TONES = {0xFF2B2827, 0xFF4B4745, 0xFF6C6764, 0xFF95908B, 0xFFBDB8B2, 0xFFDEDAD4, 0xFFFFFFFF};
        private final Body band;

        Smock(RenderLayerParent<State, Body> parent, Body band) {
            super(parent);
            this.band = band;
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State s, float yRot, float xRot) {
            if (!s.isInvisible) coloredCutoutModelCopyLayerRender(band, skin(s), pose, collector, light, s, tone(s), 1);
        }
    }

    /** What shines of her in the dark, or nothing if none of it does. */
    static RenderType glow(State s) {
        return s.worn[Part.Place.HEAD.ordinal()] == Part.STAR_WREATH || s.worn[Part.Place.HEAD.ordinal()] == Part.MINERS_CANDLE || s.worn[Part.Place.HANDS.ordinal()] == Part.TONGS ? RenderTypes.eyes(GLOW) : null;
    }

    /** Stars, a flame and an ember, over the rest of her. */
    private static final class Glow extends RenderLayer<State, Body> {
        Glow(RenderLayerParent<State, Body> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State s, float yRot, float xRot) {
            RenderType glows = glow(s);
            if (glows != null && !s.isInvisible) collector.order(2).submitModel(getParentModel(), s, pose, glows, light, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
        }
    }

    static final class Body extends YardChildModel {
        private static final float[] SIZES = {1, 1, 1.2f, 1.4f};

        private final Int2ObjectMap<KeyframeAnimation> does = new Int2ObjectOpenHashMap<>();
        private final ModelPart hips0, body, block, seat, eyes, hair, band, head, neck, chest, hips, armLeft, armRight, legLeft, legRight;
        /** With any of these on, what she holds up is held further out, or the two would meet. */
        private static final Set<Part> WIDE = EnumSet.of(Part.BUCKET, Part.LEAF_HAT, Part.POT, Part.ASH_CAP, Part.STAR_WREATH, Part.RAIN_HAT, Part.GILT_CIRCLET, Part.PAPER_HAT, Part.SHELL_HAT, Part.MINERS_CANDLE, Part.HORNS);
        /** What stands up out of a pot or a bucket, a bee's wings, and what she carries low in both mittens: the bucket and the water in it, and somebody's hoop or boat. Any the model hasn't got are null. */
        private final @Nullable ModelPart flower, handle, wingLeft, wingRight, pail, water, theirHoop, theirBoat;
        /** Whether her bucket's in her hands and not on her head, and whether both her arms are held low before her. */
        private boolean down, low;
        /** How far it's all of it down there: what's put in her hands by somebody else is at once. */
        private float held;
        private final Map<Part, ModelPart> parts = new EnumMap<>(Part.class);
        private final Map<Raising.Tally, Dressed> smocks, trims;
        private final boolean onlyBand;

        /** onlyBand: nothing of her is drawn but the band, for {@link Smock}. */
        Body(ModelPart root, boolean onlyBand) {
            super(root);
            this.onlyBand = onlyBand;
            ActMoves.ALL.forEach((act, how) -> does.put((int) act, how.bake(root)));
            Function<String, ModelPart> named = root.createPartLookup();
            hips0 = named.apply("hips");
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
            flower = named.apply("pot_flower");
            handle = named.apply("bucket_handle");
            pail = named.apply("bucket_full");
            water = named.apply("bucket_water");
            theirHoop = named.apply("hoop_home");
            theirBoat = named.apply("boat_home");
            wingLeft = named.apply("bee_wing_left");
            wingRight = named.apply("bee_wing_right");
            smocks = Dressed.of(named, true);
            trims = Dressed.of(named, false);
            for (Part p : Part.values()) {
                ModelPart m = named.apply(p == Part.HOOP ? "hoop_held" : p.id());
                if (m != null) parts.put(p, m);
            }
            if (onlyBand) for (ModelPart p : root.getAllParts()) p.skipDraw = p != band;
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            State s = (State) state;
            block.visible = !s.freed;
            seat.visible = s.seat;
            hips0.visible = s.act != Acts.HIDDEN;
            eyes.visible = s.face > 0;
            hair.visible = s.face > 1;
            band.visible = onlyBand;
            parts.forEach((part, p) -> p.visible = s.worn[part.place.ordinal()] == part);
            smocks.forEach((t, d) -> d.shows(!onlyBand && s.freed && s.calling == t));
            trims.forEach((t, d) -> d.shows(!onlyBand && s.freed && s.calling == null && s.trim == t));
            // A tunic leaves her legs bare: her own hem's away.
            if (!onlyBand) hips.skipDraw = s.freed && s.calling == Raising.Tally.GAMES && smocks.containsKey(Raising.Tally.GAMES);
            boolean throwing = s.act == Poses.THROW || s.act == Poses.SKIM || s.act == Poses.SNATCH;
            Part in = s.worn[Part.Place.HANDS.ordinal()];
            // Whatever's in her hands is out of the way, or is what she's throwing until she lets it go.
            if (throwing && parts.containsKey(in) && !((in == Part.PAPER_BIRD || in == Part.SKIPPING_STONE) && s.act != Poses.SNATCH && s.into < Poses.LETS_GO)) parts.get(in).visible = false;
            boolean under = s.worn[Part.Place.RIDER.ordinal()] != null || in == Part.BOAT || in == Part.MOON_BALL;
            if (flower != null) flower.visible = !under;
            if (handle != null) handle.visible = !under;
            // These hold it themselves.
            boolean own = dips(s);
            down = pail != null && s.pail > 0 && s.worn[Part.Place.HEAD.ordinal()] == Part.BUCKET;
            ModelPart theirs = !s.minds || down ? null : in == Part.BOAT ? theirBoat : theirHoop;
            held = theirs != null ? 1 : down ? s.pail : 0;
            low = (down && !own || theirs != null) && does.containsKey(ActMoves.LOW);
            if (pail != null) pail.visible = down;
            if (water != null) water.visible = s.full;
            if (theirHoop != null) theirHoop.visible = theirs != null && in != Part.BOAT;
            if (theirBoat != null) theirBoat.visible = theirs != null && in == Part.BOAT;
            if (down && parts.containsKey(Part.BUCKET)) parts.get(Part.BUCKET).visible = false;
            if ((down || theirs != null) && parts.containsKey(in)) parts.get(in).visible = false;
            float now = Math.min(1, s.into / BLENDS);
            if (now < 1) does(s, s.was, s.wasInto, 1 - now);
            does(s, s.act, s.into, now);
            if (s.shake >= 0) does.get(Acts.SHAKE).apply((long) (s.shake * 50), 1);
            holds(s);
            if (down && held < 1) lifts(s);
            if (!s.freed) boxed();
            parts.forEach((part, p) -> {
                if (!p.visible) return;
                float by = SIZES[Mth.clamp(s.size[part.place.ordinal()], 0, 3)];
                // From mitten to mitten it can only get taller, and it goes under her feet as she skips.
                if (part == Part.SKIPPING_VINE) p.yScale *= s.act == ActMoves.SKIP ? 1 : by;
                else grow(p, by);
            });
            build(s.build);
            // The same stone, so wider as she's shorter.
            body.yScale *= 1 + s.bends;
            body.xScale *= 1 - s.bends / 2;
            body.zScale *= 1 - s.bends / 2;
            if (s.rides) rides(s);
            hats(s);
        }

        /** Some things have to be held up, whatever else she's doing. */
        private void holds(State s) {
            Part in = s.worn[Part.Place.HANDS.ordinal()];
            if (low) {
                float[] were = {armLeft.x, armLeft.y, armLeft.z, armLeft.xRot, armLeft.yRot, armLeft.zRot, armRight.x, armRight.y, armRight.z, armRight.xRot, armRight.yRot, armRight.zRot};
                armLeft.resetPose();
                armRight.resetPose();
                does.get(ActMoves.LOW).apply((long) (s.ageInTicks * 50), 1);
                if (held < 1) for (int i = 0; i < 2; i++) {
                    ModelPart arm = i == 0 ? armLeft : armRight;
                    int k = 6 * i;
                    arm.setPos(Mth.lerp(held, were[k], arm.x), Mth.lerp(held, were[k + 1], arm.y), Mth.lerp(held, were[k + 2], arm.z));
                    // Up past her face on the way.
                    arm.setRotation(Mth.lerp(held, were[k + 3], arm.xRot) - 1.2f * Mth.sin(Mth.PI * held), Mth.lerp(held, were[k + 4], arm.yRot), Mth.lerp(held, were[k + 5], arm.zRot));
                }
                return;
            }
            if (down || s.act == Acts.TICKLE || s.act == Poses.RING || s.act == Poses.THROW || s.act == Poses.SKIM || s.act == Poses.SNATCH) return;
            switch (in) {
                case null -> {}
                case BOAT, MOON_BALL -> {
                    armLeft.resetPose();
                    armRight.resetPose();
                    does.get(ActMoves.CARRY).apply((long) (s.ageInTicks * 50), 1);
                }
                case BELL, FEATHER, BROKEN_TOY, SKIPPING_STONE, GREY_APPLE, TONGS, HAND_MIRROR, PAPER_BIRD, CLOD -> {
                    // That mitten's full, so she strikes with the other.
                    if (s.act == Poses.STRIKE) {
                        armLeft.xRot = armRight.xRot;
                        armLeft.yRot = -armRight.yRot;
                        armLeft.zRot = -armRight.zRot;
                    }
                    armRight.resetPose();
                    does.get(s.worn[Part.Place.HEAD.ordinal()] != null && WIDE.contains(s.worn[Part.Place.HEAD.ordinal()]) && does.containsKey(ActMoves.RAISE_WIDE) ? ActMoves.RAISE_WIDE : ActMoves.RAISE).apply(0, 1);
                }
                case SKIPPING_VINE -> {
                    KeyframeAnimation out = does.get(ActMoves.SPREAD);
                    if (out == null || s.act == ActMoves.SKIP) return;
                    armLeft.resetPose();
                    armRight.resetPose();
                    out.apply(0, 1);
                }
                default -> {}
            }
        }

        /** On its way between her head and her mittens, out round her face. */
        private void lifts(State s) {
            float left = 1 - held;
            pail.y -= left * (9 + at(NECK, s.build));
            pail.z += left * 5.8f - 4 * Mth.sin(Mth.PI * held);
            grow(pail, Mth.lerp(left, 1, SIZES[Mth.clamp(s.size[Part.Place.HEAD.ordinal()], 0, 3)]));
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

        /** Heaviest first: how many units across her chest is, how deep she is, how far her neck shows and how tall she is, against how she was drawn. */
        private static final float[] ACROSS = {11, 9.2f, 7.5f, 6, 5.3f, 4.6f, 3.8f}, DEEP = {1.45f, 1.3f, 1.15f, 1, 0.95f, 0.9f, 0.85f}, NECK = {0, 0, 0, 0.4f, 1.3f, 2.2f, 3}, TALL = {0.85f, 0.9f, 0.95f, 1, 1.03f, 1.06f, 1.09f};
        /** What her chest and hips were drawn as. */
        private static final float CHEST = 5, HIPS = 6;

        /** From -3, squat and broad, to 3, slim and long-necked. Only what nothing hangs from is scaled, and the rest is moved to where it should be. */
        private void build(float leans) {
            float wide = at(ACROSS, leans), deep = at(DEEP, leans), up = at(NECK, leans);
            float across = wide / CHEST, below = Math.max(0.72f, (wide + 0.4f) / HIPS), leg = 1 + (below - 1) * 0.6f;
            chest.xScale *= across;
            chest.zScale *= deep;
            hips.xScale *= below;
            hips.zScale *= deep;
            for (ModelPart p : new ModelPart[] {legLeft, legRight}) {
                p.xScale *= leg;
                p.zScale *= 1 + (deep - 1) * 0.5f;
            }
            // Held out round a broad chest, and in by a narrow one, or they'd hide which it is; but not off what's in both of them.
            if (held < 1) {
                armLeft.x += (1 - held) * (across - 1) * CHEST / 2;
                armRight.x -= (1 - held) * (across - 1) * CHEST / 2;
                float out = (1 - held) * (leans < 0 ? leans * 0.1f : leans * 0.05f);
                armLeft.zRot += out;
                armRight.zRot -= out;
            }
            legLeft.x += 1.5f * (leg - 1);
            legRight.x -= 1.5f * (leg - 1);
            for (Map<Raising.Tally, Dressed> all : List.of(smocks, trims)) all.values().forEach(d -> d.follows(across, below, deep, leg));
            head.y -= up;
            neck.y -= up;
            grow(body, at(TALL, leans));
        }

        private static float at(float[] of, float leans) {
            float i = Mth.clamp(leans + 3, 0, 6);
            int low = Math.min(5, (int) i);
            return Mth.lerp(i - low, of[low], of[low + 1]);
        }

        /** Down behind her owner's shoulders, with her arms over her head if they've been hurt, or over her eyes if it's dark. */
        private void rides(State s) {
            if (s.seat) hips0.y -= 8;
            float most = Math.max(s.duck, s.hide);
            if (most <= 0) return;
            head.xRot = Mth.lerp(most, head.xRot, 0.7f);
            head.yRot = Mth.lerp(most, head.yRot, 0);
            float up = s.duck > s.hide ? -2.7f : -2;
            armLeft.xRot = Mth.lerp(most, armLeft.xRot, up);
            armRight.xRot = Mth.lerp(most, armRight.xRot, up);
            armLeft.zRot = Mth.lerp(most, armLeft.zRot, 0.35f);
            armRight.zRot = Mth.lerp(most, armRight.zRot, -0.35f);
            head.y += 1.5f * s.duck;
        }

        /** What rides on top of a hat goes up by as much as the hat does. */
        private void hats(State s) {
            Part hat = s.worn[Part.Place.HEAD.ordinal()];
            float up = switch (hat) {
                case null -> 0;
                // Down onto her hair as soon as it's off, and not up again till it's all but on.
                case BUCKET -> 5 * (float) Math.pow(1 - held, 4);
                case POT, ASH_CAP, PAPER_HAT -> 5;
                case RAIN_HAT -> 6;
                case SHELL_HAT -> 7;
                case MINERS_CANDLE -> 1.5f;
                case GILT_CIRCLET -> 6;
                case HORNS -> 2.6f;
                case LEAF_HAT -> 1.2f;
                default -> 0;
            };
            up *= SIZES[Mth.clamp(s.size[Part.Place.HEAD.ordinal()], 0, 3)];
            // And onto the masthead, or the top of the ball.
            Part in = s.worn[Part.Place.HANDS.ordinal()];
            float over = down || s.minds ? 0 : (in == Part.BOAT ? 10 : in == Part.MOON_BALL ? 12 : 0) * SIZES[Mth.clamp(s.size[Part.Place.HANDS.ordinal()], 0, 3)];
            for (Part p : Part.values()) if (parts.containsKey(p)) {
                if (p.place == Part.Place.RIDER) parts.get(p).y -= up + over;
                else if (p == Part.BOAT || p == Part.MOON_BALL) parts.get(p).y -= up;
            }
            if (wingLeft != null && wingRight != null) {
                float beat = Mth.sin(s.ageInTicks * 2.4f) * 0.35f;
                wingLeft.xRot += beat;
                wingRight.xRot -= beat;
            }
        }

        private void does(State s, int act, float into, float much) {
            if (much <= 0 || act == Acts.STILL) return;
            // Of a hop, only the part in the air is stretched to fit. It's drawn as 3 ticks leaning back, 5 in the air and 2 landing.
            float ticks = into;
            if (act == Acts.HOP) ticks = into < s.crouch ? into * 3 / s.crouch : into < s.crouch + s.air ? 3 + (into - s.crouch) * 5 / s.air : Math.min(10, 8 + into - s.crouch - s.air);
            does.getOrDefault(s.freed ? act : act == Acts.SLIDE ? ActMoves.IN_BLOCK : act == Acts.IDLE ? ActMoves.ROCK : act, does.get(Acts.IDLE)).apply((long) (ticks * 50), much);
        }
    }
}
