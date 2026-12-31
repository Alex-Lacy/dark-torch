package darktorch.garden.fledge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.FledgeChickAnimations;
import darktorch.client.FledgeChickModel;
import darktorch.client.FledgeFlierAnimations;
import darktorch.client.FledgeFlierModel;
import darktorch.client.FledgeFlockAnimations;
import darktorch.client.FledgeFlockModel;
import darktorch.garden.fledge.Flair;
import darktorch.garden.fledge.Grade;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/** Draws a chick or a flier with its own marks, in its own colours, doing what it does. The one place that knows the two models. */
final class BirdArt {
    static final ModelLayerLocation CHICK = new ModelLayerLocation(DarkTorchMod.id("garden_fledge_chick"), "main"), FLIER = new ModelLayerLocation(DarkTorchMod.id("garden_fledge_flier"), "main"),
            FAR = new ModelLayerLocation(DarkTorchMod.id("garden_fledge_flock"), "main");
    /** The model's ground, in blocks below its origin; and the middle of a bird in flight, above its feet. */
    static final float GROUND = 1.501f;
    private static final float MIDDLE = 7.6f / 16;
    /** The chick hatches standing on the inside floor of the shell, this far above the egg's foot (blocks). */
    private static final float SHELL_FLOOR = 2 / 16f;
    /** Out of the shell it's bigger, and stands this much further back in the tray, with its toes behind the rail. */
    private static final float BACK = 2 / 16f;

    private final Chick chick;
    private final Flier flier;
    private final Far far;

    BirdArt(EntityModelSet models) {
        chick = new Chick(models.bakeLayer(CHICK));
        flier = new Flier(models.bakeLayer(FLIER));
        far = new Far(models.bakeLayer(FAR));
    }

    /** Stands it in the world: turned the way it faces, and in flight tipped along its path and over into its turns. The pose starts at its feet. */
    static void stand(BirdState s, PoseStack pose) {
        float shell = s.does == Does.HATCH ? SHELL_FLOOR * (1 - ramp(s.into, Does.SHELL_FALLS, Does.SHELL_FALLEN)) : 0;
        pose.translate(s.slides.x, MIDDLE + shell + s.slides.y, s.slides.z);
        pose.rotateDegrees(Axis.YP, 180 - s.bodyRot);
        if (s.does == Does.HATCH) pose.translate(0, 0, BACK * ramp(s.into, Does.SHELL_FALLS, Does.SHELL_FALLEN));
        else if (s.before == Does.HATCH) pose.translate(0, 0, BACK * (1 - s.much));
        pose.rotateDegrees(Axis.XP, s.pitch);
        pose.rotateDegrees(Axis.ZP, s.bank);
        pose.scale(-1, -1, 1);
        pose.translate(0, MIDDLE - GROUND, 0);
    }

    /** Where the tips of its first pair of wings are, left and right, from where it is in the world. */
    Vec3[] tips(BirdState s) {
        flier.setupAnim(s);
        PoseStack pose = new PoseStack();
        stand(s, pose);
        return new Vec3[] {flier.tip(pose, "left", 1), flier.tip(pose, "right", -1)};
    }

    /** Its layers, one over the next. The pose is the model's own, with y down. */
    void submit(BirdState s, PoseStack pose, SubmitNodeCollector to, int light, int outline) {
        if (s.does == Does.HATCH && s.into < Does.CAP_LIFTS) return;
        BirdLook look = s.look;
        EntityModel<LivingEntityRenderState> model = look.chick() ? chick : flier;
        String kind = look.chick() ? "chick" : "flier";
        layer(model, s, pose, to, 0, kind, "down", light, look.body(), outline);
        Palette.Place place = Palette.of(look.down());
        if (!look.stray() && place.twoTone()) layer(model, s, pose, to, 1, kind, "breast", light, place.breast(), 0);
        // An order bird's sign is a lit band over its breast.
        if (look.order()) layer(model, s, pose, to, 2, kind, "band", LightCoordsUtil.FULL_BRIGHT, -1, 0);
        layer(model, s, pose, to, 0, kind, "wings", light, look.wings(), outline);
        if (!look.chick()) layer(model, s, pose, to, 0, kind, "tips", light, look.tips(), outline);
        layer(model, s, pose, to, 0, kind, "tail", light, look.tailRoot(), outline);
        layer(model, s, pose, to, 0, kind, "fixed", light, -1, outline);
        boolean halo = look.crown() == BirdLook.Head.HALO || look.crown() == BirdLook.Head.CROOKED;
        if (look.crownKept() && look.crown() != BirdLook.Head.BARE)
            layer(model, s, pose, to, halo ? 2 : 0, kind, "crown", halo ? LightCoordsUtil.FULL_BRIGHT : light, Palette.of(look.crownFrom()).body(), outline);
        if (halo || look.tailPart().equals("tail_feather")) layer(model, s, pose, to, 2, kind, "glow", LightCoordsUtil.FULL_BRIGHT, -1, 0);
    }

    /** A flier overhead: its colours and nothing smaller; and further off, only the shape of one. */
    void far(BirdState s, PoseStack pose, SubmitNodeCollector to, int light, boolean shape) {
        BirdLook look = s.look;
        if (shape) {
            layer(far, s, pose, to, 0, "flock", "body", light, look.body(), 0);
            layer(far, s, pose, to, 0, "flock", "tips", light, look.tips(), 0);
            return;
        }
        layer(flier, s, pose, to, 0, "flier", "down", light, look.body(), 0);
        layer(flier, s, pose, to, 0, "flier", "wings", light, look.wings(), 0);
        layer(flier, s, pose, to, 0, "flier", "tips", light, look.tips(), 0);
        layer(flier, s, pose, to, 0, "flier", "tail", light, look.tailRoot(), 0);
    }

    private static void layer(EntityModel<LivingEntityRenderState> model, BirdState s, PoseStack pose, SubmitNodeCollector to, int order, String kind, String layer, int light, int tint, int outline) {
        to.order(order).submitModel(model, s, pose, RenderTypes.entityCutout(skin("garden_fledge_" + kind + "_" + layer)), light, OverlayTexture.NO_OVERLAY, tint, null, outline);
    }

    /** On somebody's hand or back, or on the way between, it's to be made out wherever they are: no darker than dusk. */
    private static final int DUSK = 10;

    static int dusk(int light) {
        return LightCoordsUtil.smoothPack(Math.max(LightCoordsUtil.smoothBlock(light), DUSK * 16), LightCoordsUtil.smoothSky(light));
    }

    private static final Map<String, Identifier> SKINS = new HashMap<>();

    static Identifier skin(String name) {
        return SKINS.computeIfAbsent(name, n -> DarkTorchMod.id("textures/entity/garden/fledge/" + n + ".png"));
    }

    /** 0 before one time, 1 after another, and evenly between. */
    static float ramp(float t, float from, float to) {
        return Mth.clamp((t - from) / (to - from), 0, 1);
    }

    /** One movement, and how long it is in ticks. */
    record Clip(KeyframeAnimation moves, float ticks) {
        static Clip of(AnimationDefinition d, ModelPart root) {
            return new Clip(d.bake(root), d.lengthInSeconds() * 20);
        }

        void at(float tick, float much) {
            if (much > 0.001f) moves.apply((long) (Math.max(0, tick) * 50), much);
        }

        /** Played once, and then faded into another over some ticks. */
        void once(float tick, float much, Clip then, float clock) {
            float gone = ramp(tick, ticks, ticks + 6);
            at(Math.min(tick, ticks), much * (1 - gone));
            then.at(clock, much * gone);
        }
    }

    /** What a bird of either age has: the parts its marks are, and a head to turn. */
    private static final class Parts {
        /** The head is cocked under the shard, to see round it. */
        private static final float COCKED = -12 * Mth.DEG_TO_RAD;
        private final Function<String, @Nullable ModelPart> named;
        final ModelPart head;

        Parts(ModelPart root) {
            named = root.createPartLookup();
            head = named.apply("head");
        }

        void show(String part, boolean shown) {
            ModelPart p = named.apply(part);
            if (p != null) p.visible = shown;
        }

        /** Hides every mark it doesn't have. */
        void marks(BirdState s, boolean crowned) {
            BirdLook look = s.look;
            boolean kept = look.crownKept();
            for (BirdLook.Head h : BirdLook.Head.values()) {
                if (h == BirdLook.Head.BARE) continue;
                String bone = h.name().toLowerCase(java.util.Locale.ROOT);
                show(bone, crowned && h == look.crown());
                show(bone + "_own", !kept);
                show(bone + "_kept", kept);
            }
            show("shard_own_side", !kept);
            show("shard_kept_side", kept);
            // In the basket its folded wings would go through the sides, so they show only when they open.
            boolean spread = !s.basket || s.lean > 0;
            show("wings1", spread);
            show("wings2", look.pairs() > 1 && spread);
            show("wings3", look.pairs() > 2 && spread);
            // Both models have the same tails.
            for (String t : FledgeFlierModel.TAILS) show(t, t.equals(look.tailPart()));
            show("tail", !s.basket);
            show("leg_left", spread);
            show("leg_right", spread);
        }

        /** Quick nibbles with little stops between them: at the feathers of whoever it looks at, or else at its own, one side and then the other. */
        void preens(float t, float much, BirdState s) {
            float in = ramp(t, 0, 7) * much;
            float nibble = Mth.sin(t * 1.5f) * (Mth.sin(t * 0.16f) > -0.4f ? 0.13f : 0);
            if (s.looks > 0.05f) {
                head.xRot += (0.35f + nibble) * in;
                head.zRot += Mth.sin(t * 0.09f) * 0.16f * in;
                return;
            }
            float side = Mth.clamp(Mth.sin(t * 0.075f) * 3, -1, 1);
            head.yRot += side * 1.75f * in;
            head.xRot += (0.55f + nibble) * in;
        }

        /** What no movement does itself. */
        void after(BirdState s, boolean crowned) {
            if (crowned && s.look.crown() == BirdLook.Head.SHARD) head.zRot += COCKED;
            head.yRot += s.lookYaw * s.looks * Mth.DEG_TO_RAD;
            head.xRot += s.lookPitch * s.looks * Mth.DEG_TO_RAD;
        }
    }

    private static final class Flier extends FledgeFlierModel {
        /** A wingbeat pair is this much of FLAP; the rest of it is a glide. TAKE_OFF ends flying. */
        static final float BEATS = 18, ROUND = 38, UP = 30;
        /** How fast it goes over in a tumble (radians a tick). */
        private static final float ROLLS = 0.42f;
        private static final float LOOK_UP = -45 * Mth.DEG_TO_RAD;
        private static final float SHAKES = 0.75f, ON_LEGS = 3.2f;
        /** In the basket its body is this much of its length, or it would come out through the back. */
        private static final float SHORT = 0.65f;
        private final Parts parts;
        private final ModelPart torso;
        private final Clip idle, sleep, stretch, bob, flap, glide, takeOff, tuck, flare, land, onFist, hop, hopLeft, hopRight, shuffle, earlyMiss, noPerch, duck, leanOut, lay, crown, down, wings, tail;
        private @Nullable Object posed;

        Flier(ModelPart root) {
            super(root);
            parts = new Parts(root);
            torso = parts.named.apply("torso");
            idle = Clip.of(FledgeFlierAnimations.IDLE, root);
            sleep = Clip.of(FledgeFlierAnimations.SLEEP, root);
            stretch = Clip.of(FledgeFlierAnimations.STRETCH, root);
            bob = Clip.of(FledgeFlierAnimations.BOB, root);
            flap = Clip.of(FledgeFlierAnimations.FLAP, root);
            glide = Clip.of(FledgeFlierAnimations.GLIDE, root);
            takeOff = Clip.of(FledgeFlierAnimations.TAKE_OFF, root);
            tuck = Clip.of(FledgeFlierAnimations.TUCK, root);
            flare = Clip.of(FledgeFlierAnimations.FLARE, root);
            land = Clip.of(FledgeFlierAnimations.LAND, root);
            onFist = Clip.of(FledgeFlierAnimations.ON_FIST, root);
            hop = Clip.of(FledgeFlierAnimations.HOP, root);
            hopLeft = Clip.of(FledgeFlierAnimations.HOP_LEFT, root);
            hopRight = Clip.of(FledgeFlierAnimations.HOP_RIGHT, root);
            shuffle = Clip.of(FledgeFlierAnimations.SHUFFLE, root);
            earlyMiss = Clip.of(FledgeFlierAnimations.EARLY_MISS, root);
            noPerch = Clip.of(FledgeFlierAnimations.NO_PERCH, root);
            duck = Clip.of(FledgeFlierAnimations.DUCK, root);
            leanOut = Clip.of(FledgeFlierAnimations.LEAN_OUT, root);
            lay = Clip.of(FledgeFlierAnimations.LAY, root);
            crown = Clip.of(FledgeFlierAnimations.SHOW_CROWN, root);
            down = Clip.of(FledgeFlierAnimations.SHOW_DOWN, root);
            wings = Clip.of(FledgeFlierAnimations.SHOW_WINGS, root);
            tail = Clip.of(FledgeFlierAnimations.SHOW_TAIL, root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            // Each layer asks for the same pose again.
            if (posed == state) return;
            posed = state;
            super.setupAnim(state);
            if (!(state instanceof BirdState s)) return;
            parts.marks(s, true);
            if (s.basket) {
                float ducks = ramp(s.duck, 0, 3) * (1 - ramp(s.duck, duck.ticks - 6, duck.ticks));
                float leans = s.lean * (1 - ducks);
                idle.at(s.clock, (1 - leans) * (1 - ducks));
                leanOut.at(s.clock, leans);
                if (s.duck > 0) duck.at(s.duck, 1);
                // Standing on the rim it is down on its legs, which the pose was not made to show.
                parts.named.apply("body").y += ON_LEGS * leans;
                if (s.shakes > 0) {
                    // No, not on that; and it shuffles its feet.
                    parts.head.yRot += Mth.sin(s.clock * 1.1f) * SHAKES * s.shakes;
                    parts.named.apply("bird").zRot += Mth.sin(s.clock * 0.55f) * 0.14f * s.shakes;
                }
            } else {
                play(s.before, s.beforeInto, 1 - s.much, s);
                play(s.does, s.into, s.much, s);
            }
            parts.after(s, true);
            if (s.basket) torso.zScale *= SHORT;
            else flair(s.flair);
        }

        /** What its grade adds: a wing that's got out or folded up, and a wider tail. Its lean is in {@link #stand}. */
        private void flair(Flair f) {
            for (int n = 1; n <= 3; n++) {
                // The other pairs go a little over half as far.
                float much = n == 1 ? 1 : OTHERS;
                if (f.left() != 0) gone("wings" + n + "_left", f.left() * much, 1);
                if (f.right() != 0) gone("wings" + n + "_right", f.right() * much, -1);
            }
            if (f.fan() > 0) parts.named.apply("tail").xScale *= 1 + FANS * f.fan();
        }

        /** Flung straight up over its back, whatever it was doing: only there is it seen from both sides, and not end on. One that was held out folds over at the joint. */
        private void gone(String name, float out, int side) {
            ModelPart wing = parts.named.apply(name), outer = parts.named.apply(name + "_outer");
            float much = Math.abs(out);
            wing.xRot = Mth.lerp(much, wing.xRot, 0);
            wing.yRot = Mth.lerp(much, wing.yRot, side * SWEPT);
            wing.zRot = Mth.lerp(much, wing.zRot, -side * FLUNG);
            outer.x = Mth.lerp(much, outer.x, side * AT_LENGTH);
            outer.zRot = Mth.lerp(much, outer.zRot, out < 0 ? side * BUCKLED : 0);
        }

        private static final float OTHERS = 25 / 45f, FANS = 0.3f;
        /** Up, a little past upright because it leans over that way; back; how far out the outer half is when a wing is open (units); and how far that hangs over when it buckles. */
        private static final float FLUNG = 105 * Mth.DEG_TO_RAD, SWEPT = -20 * Mth.DEG_TO_RAD, AT_LENGTH = 9.9f, BUCKLED = 30 * Mth.DEG_TO_RAD;
        /** The far end of an outer wing, along it and across it. */
        private static final float TIP = 9 / 16f, TIP_BACK = 2 / 16f;

        private Vec3 tip(PoseStack pose, String side, int sign) {
            pose.pushPose();
            for (String part : new String[] {"bird", "body", "wings1", "wings1_" + side, "wings1_" + side + "_outer"}) parts.named.apply(part).translateAndRotate(pose);
            Vector3f at = pose.last().pose().transformPosition(sign * TIP, 0, TIP_BACK, new Vector3f());
            pose.popPose();
            return new Vec3(at.x, at.y, at.z);
        }

        /** A stumble: it pitches forward, is out of balance until it has hopped once, and gets its wings in after all (ticks after its feet touch; degrees; units). */
        private static final float TRIPS = 5, HOPS = 9, DOWN = 15, STEADY = 21, FORWARD = 28, BACKWARD = -8, HOP_HIGH = 4;
        /** A bow: down, held, and up again, with its wings out and hanging. */
        private static final float BOWS = 5, LOW = 9, RISES = 17, UPRIGHT = 21, BOW = 32, NODS = 20, MANTLES = 25;

        /** Coming down on something, by how well it flies. Gives the tick of the plain landing that's the same moment as this. */
        private float lands(float t, float much, @Nullable Grade g) {
            if (g == null || g == Grade.CLEAN) return t;
            if (g == Grade.ROUGH) {
                ModelPart bird = parts.named.apply("bird");
                float lean = t < DOWN ? Mth.lerp(Mth.smoothstep(ramp(t, HOPS, DOWN)), FORWARD * Mth.smoothstep(ramp(t, TRIPS, HOPS)), BACKWARD) : BACKWARD * (1 - Mth.smoothstep(ramp(t, DOWN, STEADY)));
                bird.xRot += lean * Mth.DEG_TO_RAD * much;
                bird.y -= HOP_HIGH * Mth.sin(Mth.PI * ramp(t, HOPS, DOWN)) * much;
                return t < HOPS ? t : t < STEADY ? HOPS : t - (STEADY - HOPS);
            }
            float down = Mth.smoothstep(ramp(t, BOWS, LOW)) * (1 - Mth.smoothstep(ramp(t, RISES, UPRIGHT))) * much * Mth.DEG_TO_RAD;
            parts.named.apply("body").xRot += BOW * down;
            parts.head.xRot += NODS * down;
            parts.named.apply("wings1_left_outer").zRot += MANTLES * down;
            parts.named.apply("wings1_right_outer").zRot -= MANTLES * down;
            return t < BOWS ? t : t < UPRIGHT ? BOWS : t - (UPRIGHT - BOWS);
        }

        private void play(Does does, float t, float much, BirdState s) {
            if (much <= 0) return;
            switch (does) {
                case SIT, HATCH, GLARE, COPY_TOPPLE, DANGLE -> idle.at(s.clock, much);
                case SLEEP -> sleep.at(s.clock, much);
                case FLY_IN, BOARD, LEAVE -> fly(much, s);
                case SAIL -> glide.at(s.clock, much);
                // Hard beats, held up in one place.
                case HOVER -> flap.at(s.clock % BEATS, much);
                // Wings loose, and all of it going over and over.
                case TUMBLE -> {
                    glide.at(s.clock, much * 0.6f);
                    flap.at(t * 0.7f % BEATS, much * 0.4f);
                    ModelPart bird = parts.named.apply("bird");
                    bird.zRot += t * ROLLS * much;
                    bird.xRot += Mth.sin(t * 0.35f) * 0.7f * much;
                }
                case PREEN -> {
                    idle.at(s.clock, much);
                    parts.preens(t, much, s);
                }
                case CLIMB, ROUND -> {
                    if (!s.launched) fly(much, s);
                    else if (t < UP) takeOff.at(t, much);
                    else fly(much, s);
                }
                case HOP, FAIL_HOP -> hop.at(t, much);
                case HOP_LEFT -> hopLeft.at(t, much);
                case HOP_RIGHT -> hopRight.at(t, much);
                case SHUFFLE -> shuffle.at(t, much);
                case STRETCH -> stretch.once(t, much, idle, s.clock);
                case BOB -> bob.at(t % bob.ticks, much);
                case LAY -> lay.once(t, much, idle, s.clock);
                case LOOK_OUT -> {
                    leanOut.at(s.clock, much);
                    parts.head.xRot += LOOK_UP * much;
                }
                case STOOP -> tuck.at(t, much);
                case FLARE -> flare.at(t, much);
                case LAND -> land.once(lands(t, much, s.grade), much, idle, s.clock);
                // Near a face it keeps its beak back. The one begins as the other ends.
                case ON_FIST -> {
                    float plain = lands(t, much, s.grade);
                    (plain < land.ticks ? land : onFist).at(plain < land.ticks ? plain : plain - land.ticks, much);
                }
                case EARLY_MISS -> earlyMiss.at(t, much);
                // The wings snap shut, it goes by, and then it climbs.
                case LATE_MISS -> {
                    float up = ramp(t, 8, 13);
                    tuck.at(tuck.ticks, much * (1 - up));
                    fly(much * up, s);
                }
                case NO_PERCH -> {
                    if (t < noPerch.ticks) noPerch.at(t, much);
                    else land.once(t - noPerch.ticks, much, idle, s.clock);
                }
                case SHOW_CROWN -> crown.once(t, much, idle, s.clock);
                case SHOW_DOWN -> down.once(t, much, idle, s.clock);
                case SHOW_WINGS -> wings.once(t, much, idle, s.clock);
                case SHOW_TAIL -> tail.once(t, much, idle, s.clock);
            }
        }

        private void fly(float much, BirdState s) {
            flap.at(s.beat, much * (1 - s.glide));
            glide.at(s.clock, much * s.glide);
        }
    }

    /** One so far off that it's only a body and two wings. It beats and glides as the near one does, but quicker. */
    private static final class Far extends FledgeFlockModel {
        private final Clip flap, glide;
        private @Nullable Object posed;

        Far(ModelPart root) {
            super(root);
            flap = Clip.of(FledgeFlockAnimations.FLAP, root);
            glide = Clip.of(FledgeFlockAnimations.GLIDE, root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            if (posed == state) return;
            posed = state;
            super.setupAnim(state);
            if (!(state instanceof BirdState s)) return;
            flap.at(s.beat, 1 - s.glide);
            glide.at(s.clock, s.glide);
        }
    }

    private static final class Chick extends FledgeChickModel {
        /** A crooked halo slips once in about this many ticks, and is nudged back. */
        private static final float SLIPS = 160;
        /** The part of FAIL_HOP where it's in the air, beating. */
        private static final float HANGING = 9;
        private final Parts parts;
        private final Clip idle, hop, failHop, hatch, glare, slip, topple, sleep, halo, cap, shard, crooked;
        private @Nullable Object posed;

        Chick(ModelPart root) {
            super(root);
            parts = new Parts(root);
            idle = Clip.of(FledgeChickAnimations.IDLE, root);
            hop = Clip.of(FledgeChickAnimations.HOP, root);
            failHop = Clip.of(FledgeChickAnimations.FAIL_HOP, root);
            hatch = Clip.of(FledgeChickAnimations.HATCH_LOOK, root);
            glare = Clip.of(FledgeChickAnimations.GLARE, root);
            slip = Clip.of(FledgeChickAnimations.HALO_SLIP, root);
            topple = Clip.of(FledgeChickAnimations.COPY_TOPPLE, root);
            sleep = Clip.of(FledgeChickAnimations.SLEEP, root);
            halo = Clip.of(FledgeChickAnimations.CROWN_HALO, root);
            cap = Clip.of(FledgeChickAnimations.CROWN_CAP, root);
            shard = Clip.of(FledgeChickAnimations.CROWN_SHARD, root);
            crooked = Clip.of(FledgeChickAnimations.CROWN_CROOKED, root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            if (posed == state) return;
            posed = state;
            super.setupAnim(state);
            if (!(state instanceof BirdState s)) return;
            boolean crowned = s.does != Does.HATCH || s.into >= Does.CROWN_COMES;
            parts.marks(s, crowned);
            play(s.before, s.beforeInto, 1 - s.much, s);
            play(s.does, s.into, s.much, s);
            parts.after(s, crowned);
        }

        private void play(Does does, float t, float much, BirdState s) {
            if (much <= 0) return;
            switch (does) {
                case HATCH -> hatching(t, much, s);
                case SLEEP -> sleep.at(s.clock, much);
                case HOP -> hop.at(t, much);
                case FAIL_HOP -> failHop.at(t, much);
                case COPY_TOPPLE -> topple.at(t, much);
                // It has the fist by the beak: wings going as in its hop, and all of it swinging.
                case DANGLE -> {
                    failHop.at(HANGING + t % 4, much);
                    parts.named.apply("bird").zRot += Mth.sin(t * 0.7f) * 0.35f * much;
                }
                case GLARE -> glare.once(t, much, idle, s.clock);
                case PREEN -> {
                    idle.at(s.clock, much);
                    parts.preens(t, much, s);
                }
                default -> {
                    float slips = s.look.crown() == BirdLook.Head.CROOKED ? s.clock % SLIPS : SLIPS;
                    float slipping = ramp(slips, 0, 3) * (1 - ramp(slips, slip.ticks - 3, slip.ticks));
                    idle.at(s.clock, much * (1 - slipping));
                    if (slips < slip.ticks) slip.at(slips, much);
                }
            }
        }

        /** The hatching table (spec 4.6) from tick 84: up out of the shell, a second with nothing moving, eyes, the look, the puff, wings, tail; and the crown last. */
        private void hatching(float t, float much, BirdState s) {
            Clip gag = switch (s.look.crown()) {
                case HALO -> halo;
                case CAP -> cap;
                case SHARD -> shard;
                case CROOKED -> crooked;
                case BARE -> null;
            };
            float over = hatched(s.look), gone = ramp(t, over, over + 8);
            hatch.at(t - Does.CAP_LIFTS, much * (1 - gone));
            if (gag != null && t >= Does.CROWN_COMES) gag.at(t - Does.CROWN_COMES, much * (1 - gone));
            idle.at(s.clock, much * gone);
        }
    }

    /** It keeps the end of the joke with its crown for this long (ticks), for whoever was slow to look. */
    private static final float HELD = 22;

    /** The tick of its hatching at which a chick has done with its crown. */
    static float hatched(BirdLook look) {
        return Does.CROWN_COMES + HELD + switch (look.crown()) {
            case BARE -> 16;
            case HALO -> 20;
            case CAP -> 32;
            case SHARD -> 34;
            case CROOKED -> 30;
        };
    }
}
