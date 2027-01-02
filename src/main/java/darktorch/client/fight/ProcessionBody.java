package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.client.CentipedeArmAnimations;
import darktorch.client.CentipedeArmModel;
import darktorch.client.CentipedeHeadAnimations;
import darktorch.client.CentipedeHeadModel;
import darktorch.client.CentipedePlateAnimations;
import darktorch.client.CentipedePlateModel;
import darktorch.client.CentipedeTailAnimations;
import darktorch.client.CentipedeTailModel;
import darktorch.fight.Procession;
import darktorch.fight.Procession.Act;
import darktorch.fight.Track.At;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The Procession: its head, and each plate of it on the line its head has gone along. The bodies and their movements are Astra's. */
final class ProcessionBody extends EntityRenderer<Procession, ProcessionBody.State> {
    /** A piece of it that's drawn by itself. */
    private enum Kind {
        HEAD, PLATE, TAIL, ARM;

        final ModelLayerLocation layer = new ModelLayerLocation(DarkTorchMod.id("procession"), name().toLowerCase(java.util.Locale.ROOT));
        final Identifier skin = DarkTorchMod.id("textures/entity/gevurah/centipede_" + layer.layer() + ".png"), glow = DarkTorchMod.id("textures/entity/gevurah/centipede_" + layer.layer() + "_glow.png");
    }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(Kind.HEAD.layer, CentipedeHeadModel::createBodyLayer);
        event.registerLayerDefinition(Kind.PLATE.layer, CentipedePlateModel::createBodyLayer);
        event.registerLayerDefinition(Kind.TAIL.layer, CentipedeTailModel::createBodyLayer);
        event.registerLayerDefinition(Kind.ARM.layer, CentipedeArmModel::createBodyLayer);
    }

    static final class State extends FightState {
        /** Its head and then its plates. */
        Piece[] pieces = {};
    }

    /** One movement of a piece, which comes on and goes off by degrees. */
    private static final class Move {
        double seconds;
        float much, wants, eases;
    }

    /** What a piece is doing: the movements that are on, in the order they came. */
    private static final class Moves {
        final Map<AnimationDefinition, Move> on = new LinkedHashMap<>();

        /** So many seconds into that one, and that much of it, once it's had so many ticks to come on. */
        void play(AnimationDefinition what, double seconds, float much, float eases) {
            Move m = on.get(what);
            if (m == null) {
                if (much <= 0) return;
                on.put(what, m = new Move());
            }
            m.seconds = seconds;
            m.wants = much;
            m.eases = eases;
        }

        void passes(float ticks) {
            for (var i = on.values().iterator(); i.hasNext(); ) {
                Move m = i.next();
                m.much = m.much < m.wants ? Math.min(m.wants, m.much + ticks / m.eases) : Math.max(m.wants, m.much - ticks / m.eases);
                if (m.much <= 0 && m.wants <= 0) i.remove();
                // It's let go of unless it's asked for again.
                m.wants = 0;
            }
        }
    }

    /** One length of it as it's drawn. It's kept from one picture to the next. */
    static final class Piece extends LivingEntityRenderState {
        Vec3 at = Vec3.ZERO, from = Vec3.ZERO;
        final Quaternionf turn = new Quaternionf();
        final Moves body = new Moves(), hand = new Moves();
        float stretch = 1, go, sways;
        int which, light;
        /** The side its arm is on, or 0. */
        int arm;
        boolean lit, holds;
        /** From 0 to 1: how limp it is, how far its legs reach as they rake and on which side, and how shut a full hand is. */
        float limp, rakes, shuts;
        int rakeSide;

        Kind kind() {
            return which == 0 ? Kind.HEAD : which == Procession.PLATES ? Kind.TAIL : Kind.PLATE;
        }
    }

    private static final class Part extends EntityModel<Piece> {
        private final Kind kind;
        private final Function<String, ModelPart> parts;
        private final Map<AnimationDefinition, KeyframeAnimation> baked = new HashMap<>();

        Part(Kind kind, EntityRendererProvider.Context context) {
            super(context.bakeLayer(kind.layer));
            this.kind = kind;
            parts = root().createPartLookup();
        }

        private ModelPart part(String name) {
            return parts.apply(name);
        }

        @Override
        public void setupAnim(Piece s) {
            super.setupAnim(s);
            for (var m : (kind == Kind.ARM ? s.hand : s.body).on.entrySet()) {
                AnimationDefinition what = m.getKey();
                // The line it's on carries it forward. The movement only bends it.
                boolean stays = what == CentipedeHeadAnimations.LUNGE;
                float neck = stays ? part("neck").z : 0, base = stays ? part("neck_base").z : 0;
                // Only the side that somebody's on.
                boolean one = what == CentipedePlateAnimations.RAKE;
                ModelPart leg = one ? part(s.rakeSide > 0 ? "right_leg" : "left_leg") : null, knee = one ? part(s.rakeSide > 0 ? "right_knee" : "left_knee") : null;
                PartPose legs = one ? leg.storePose() : null, knees = one ? knee.storePose() : null;
                double length = what.lengthInSeconds(), at = m.getValue().seconds;
                float w = m.getValue().much;
                baked.computeIfAbsent(what, k -> k.bake(root())).apply((long) ((what.looping() ? Mth.positiveModulo(at, length) : Math.clamp(at, 0, length)) * 1000), w * w * (3 - 2 * w));
                if (stays) {
                    part("neck").z = neck;
                    part("neck_base").z = base;
                }
                if (one) {
                    leg.loadPose(legs);
                    knee.loadPose(knees);
                }
            }
            if (kind == Kind.PLATE && s.rakes > 0) {
                String of = s.rakeSide > 0 ? "left" : "right";
                part(of + "_leg").xScale = part(of + "_knee").xScale = 1 + 0.9f * s.rakes;
            }
            if (kind != Kind.ARM) return;
            part("lamp").visible = s.holds;
            // The fingers go down round the lamp and shut it in.
            if (s.shuts > 0) for (String f : FINGERS) {
                ModelPart a = part(f), b = part(f + "_tip");
                a.zRot -= 0.25f * s.shuts;
                a.yScale = 1 + 1.1f * s.shuts;
                b.zRot -= 0.9f * s.shuts;
                b.yScale = 1 + 2.4f * s.shuts;
                a.zScale = b.zScale = 1 + 0.15f * s.shuts;
            }
        }

        private static final String[] FINGERS = {"index", "middle", "ring", "little"};
    }

    private final Map<Kind, Part> parts = new EnumMap<>(Kind.class);
    /** The pieces of each that's about. */
    private final Map<Procession, Kept> kept = new WeakHashMap<>();

    private static final class Kept {
        final Piece[] pieces = new Piece[Procession.PLATES + 1];
        float last = Float.NaN;
    }

    ProcessionBody(EntityRendererProvider.Context context) {
        super(context);
        for (Kind k : Kind.values()) parts.put(k, new Part(k, context));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected AABB getBoundingBoxForCulling(Procession e, float partial) {
        return e.getBoundingBox().inflate(Procession.LONG + 8);
    }

    @Override
    public void extractRenderState(Procession e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.read(e, partial, 90);
        if (!e.laid()) {
            s.pieces = new Piece[0];
            return;
        }
        Vec3 from = e.getPosition(partial);
        At[] body = e.body(partial);
        double along = e.along(partial);
        Kept keeps = kept.computeIfAbsent(e, k -> new Kept());
        float now = e.tickCount + partial, passed = Float.isNaN(keeps.last) ? 100 : Math.max(0, now - keeps.last);
        keeps.last = now;
        Piece[] pieces = keeps.pieces;
        for (int k = 0; k < pieces.length; k++) {
            if (pieces[k] == null) pieces[k] = new Piece();
            Piece p = pieces[k];
            At a = body[k], b = body[k + 1];
            Vec3 way = a.pos().subtract(b.pos()), up = a.up().add(b.up());
            double l = way.length();
            way = l < 1e-4 ? new Vec3(0, 0, 1) : way.scale(1 / l);
            up = up.subtract(way.scale(up.dot(way)));
            up = up.lengthSqr() < 1e-6 ? new Vec3(0, 1, 0) : up.normalize();
            Vec3 left = up.cross(way);
            p.turn.setFromNormalized(new Matrix3f(left.toVector3f(), up.toVector3f(), way.toVector3f()));
            Vec3 at = a.pos().lerp(b.pos(), 0.5);
            p.at = at.subtract(from);
            p.from = from;
            p.stretch = (float) Mth.clamp(l / Procession.GAP, 0.6, 1.6);
            p.which = k;
            p.go = (float) Math.min(1, e.pace() * 3);
            p.sways = now;
            BlockPos in = BlockPos.containing(at.add(up));
            p.light = net.minecraft.util.LightCoordsUtil.pack(e.level().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, in), e.level().getBrightness(net.minecraft.world.level.LightLayer.SKY, in));
            p.hasRedOverlay = e.hurtTime > 0;
            p.limp = p.rakes = p.shuts = p.arm = 0;
            for (int h = 0; h < Procession.HANDS; h++) if (Procession.plate(h) == k - 1) {
                p.arm = Procession.side(h);
                p.holds = p.lit = e.lit(h) && !s.is(Act.RESTS);
            }
            p.ageInTicks = s.ageInTicks;
        }
        poses(e, s, pieces, along);
        for (Piece p : pieces) {
            p.body.passes(passed);
            p.hand.passes(passed);
        }
        s.pieces = pieces;
    }

    /** A time for each tick it names, and even between them. */
    private static double when(float age, double... marks) {
        for (int k = 2; k < marks.length; k += 2) if (age < marks[k]) return Mth.lerp(Math.clamp((age - marks[k - 2]) / (marks[k] - marks[k - 2]), 0, 1), marks[k - 1], marks[k + 1]);
        return marks[marks.length - 1];
    }

    /** Jaws that open from one tick, and bite at another. */
    private static double bites(float age, float opens, float bites) {
        return when(age, opens, 0, opens + 9, 0.21, bites - 2, 0.21, bites, 0.3, bites + 9, 0.8);
    }

    /** How far it goes to a stride, and how much later each plate takes it than the one before. */
    private static final double STRIDE = 5, LATER = 0.103;

    /** What the act it's in has each length of it do. */
    private static void poses(Procession e, State s, Piece[] pieces, double along) {
        float a = s.age;
        int about = e.about();
        for (Piece p : pieces) {
            int plate = p.which - 1;
            double strides = along / STRIDE % 1 * 0.8 - p.which * LATER, rests = p.sways / 20 - p.which * 0.21;
            float still = 1 - p.go, acts = 0;
            switch (p.kind()) {
                case HEAD -> acts = heads(s, p.body, a);
                case TAIL -> {
                    if (s.is(Act.LASHES)) p.body.play(CentipedeTailAnimations.LASH, when(a, 0, 0, 20, 1, Procession.LASHED, 1.25, Procession.LASHED + 4, 1.51, Procession.LASHED + 9, 1.72, Procession.LASHED + 26, 2.2), acts = 1, 4);
                }
                case PLATE -> {
                    if (s.is(Act.SLACK) && e.slack(plate) && a < about - 4) {
                        p.limp = s.t(0, 6, about - 16, about - 4);
                        acts = 1;
                        if (a < 12) p.body.play(CentipedePlateAnimations.CUT, a / 20, 1, 1);
                        else p.body.play(CentipedePlateAnimations.SLACK, rests, 1, 8);
                        // It comes down on its belly.
                        Vector3f down = p.turn.transform(new Vector3f(0, -0.5f * p.limp, 0));
                        p.at = p.at.add(down.x, down.y, down.z);
                    }
                    if (s.is(Act.RAKES) && Math.abs(plate - (about & 0xFF)) <= 3) {
                        // They're out flat as it lands, and go in under it after.
                        p.body.play(CentipedePlateAnimations.RAKE, when(a, 0, 0, 9, 0.54, Procession.RAKE - 3, 1.34, Procession.RAKE, 1.5, Procession.RAKE + 4, 1.65, Procession.RAKE + 11, 2), 1, 2);
                        p.rakes = s.t(Procession.RAKE - 3, Procession.RAKE, Procession.RAKE + 2, Procession.RAKE + 8);
                        p.rakeSide = (about >> 8 & 1) == 0 ? 1 : -1;
                    }
                }
                default -> {}
            }
            if (s.dying >= 0) {
                // From the tail forward they let go, and it slides off into the dark.
                float gone = e.deathTime + Mth.frac(s.ageInTicks) - (Procession.PLATES - p.which) * 1.7f;
                if (gone > -6) {
                    acts = 1;
                    AnimationDefinition dies = p.kind() == Kind.PLATE ? CentipedePlateAnimations.DROP : p.kind() == Kind.HEAD ? CentipedeHeadAnimations.DEATH : null;
                    if (dies != null) p.body.play(dies, (gone + 6) / 20, 1, 2);
                }
                p.lit &= gone < 4;
                if (gone > 0) {
                    p.at = p.at.add(Mth.sin(p.which * 1.3f) * gone * 0.05, -0.022 * gone * gone, Mth.cos(p.which * 1.9f) * gone * 0.05);
                    p.turn.rotateX(gone * 0.012f * Mth.sin(p.which)).rotateZ(gone * 0.02f);
                }
            }
            p.body.play(p.kind() == Kind.HEAD ? CentipedeHeadAnimations.RUN : p.kind() == Kind.TAIL ? CentipedeTailAnimations.RUN : CentipedePlateAnimations.RUN, strides, p.go * (1 - acts), 6);
            p.body.play(p.kind() == Kind.HEAD ? CentipedeHeadAnimations.IDLE : p.kind() == Kind.TAIL ? CentipedeTailAnimations.IDLE : CentipedePlateAnimations.IDLE, rests, still * (1 - acts), 6);
            if (p.arm != 0) hands(s, p, p.hand, a, plate, about, strides, rests);
        }
    }

    /** What its head does in it, and how much of it that is. */
    private static float heads(State s, Moves m, float a) {
        switch ((Act) s.act) {
            case LUNGES -> {
                if (a < Procession.LUNGE - 1) m.play(CentipedeHeadAnimations.RAISE, when(a, 1, 0, 20, 1), 1, 1);
                else if (a < Procession.LUNGE + 46) m.play(CentipedeHeadAnimations.LUNGE, when(a, Procession.LUNGE - 1, 0, Procession.LUNGE + 3, 0.25, Procession.LUNGE + 30, 1.6), 1, a < Procession.LUNGE + 2 ? 0.5f : 20);
                else return 0;
                return 1;
            }
            case RISES -> m.play(CentipedeHeadAnimations.RAISE, when(a, 0, 0, 14, 1), 0.8f, 6);
            case OVERS -> m.play(CentipedeHeadAnimations.SNAP, 0.21, 1, 5);
            case BURSTS -> m.play(CentipedeHeadAnimations.SNAP, 0.21, 1, 2);
            case SNATCHES -> m.play(CentipedeHeadAnimations.SNAP, bites(a, 4, Procession.SNATCH + 4), 1, 2);
            case SWINGS -> m.play(CentipedeHeadAnimations.SNAP, bites(a, 8, Procession.SWING + 15), 1, 2);
            case TAKES -> m.play(CentipedeHeadAnimations.SNAP, bites(a, 62, 84), 1, 2);
            case CHANGES -> m.play(CentipedeHeadAnimations.HISS, when(a, 6, 0, 24, 0.5, 56, 0.9, 76, 1.48), 1, 4);
            default -> {}
        }
        return 0;
    }

    private static void hands(State s, Piece p, Moves m, float a, int plate, int about, double strides, double rests) {
        p.shuts = s.form > 0 ? 1 : s.is(Act.CHANGES) ? s.t(34, 40) : 0;
        if (!p.holds && !s.is(Act.RESTS)) {
            if (s.is(Act.TAKES) && Procession.plate(about) == plate) m.play(CentipedeArmAnimations.TAKE, when(a, 0, 0, 8, 0.52, Procession.TAKE, 0.7, Procession.TAKE + 14, 1.3), 1, 3);
            else m.play(CentipedeArmAnimations.BECKON, rests, 1, 8);
            return;
        }
        float up = s.is(Act.RAKES) && Math.abs(plate - (about & 0xFF)) <= 3 && a < Procession.RAKE + 2 ? 1 : 0;
        if (up > 0) m.play(CentipedeArmAnimations.LIFT, a / 14 * 0.91, 1, 2);
        m.play(CentipedeArmAnimations.STREAM, strides, p.go * (1 - up), 6);
        m.play(CentipedeArmAnimations.CARRY, rests, (1 - p.go) * (1 - up), 6);
    }

    /** From a piece's own ground to the space its model is made in, which is upside down and looks the other way. */
    private static void into(Piece p, PoseStack pose) {
        pose.translate(p.at.x, p.at.y, p.at.z);
        pose.rotate(p.turn);
        // The head is longer than the rest, and stands out in front.
        if (p.which == 0) pose.translate(0, 0, 0.6f);
        pose.scale(1, -1, -p.stretch);
        pose.translate(0, -1.5f, 0);
    }

    private static void arm(Piece p, PoseStack pose) {
        // Out from under the plate's edge, between its own legs and the next one's.
        pose.translate(-p.arm * 0.95f, 0.2f, 0.5f);
        pose.scale(p.arm > 0 ? -1.3f : 1.3f, 1.3f, 1.3f);
    }

    private void draws(Kind kind, Piece p, State s, PoseStack pose, SubmitNodeCollector collector, boolean glows) {
        Part of = parts.get(kind);
        collector.submitModel(of, p, pose, of.renderType(kind.skin), p.light, OverlayTexture.pack(0, p.hasRedOverlay), -1, null, s.outlineColor);
        if (glows) collector.order(1).submitModel(of, p, pose, RenderTypes.eyes(kind.glow), p.light, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(s, pose, collector, camera);
        for (Piece p : s.pieces) {
            pose.pushPose();
            into(p, pose);
            draws(p.kind(), p, s, pose, collector, p.which == 0);
            if (p.arm == 0) {
                pose.popPose();
                continue;
            }
            arm(p, pose);
            boolean shines = p.lit && p.shuts < 0.95f;
            draws(Kind.ARM, p, s, pose, collector, shines);
            if (shines) {
                // The middle of its lamp, wherever the hand has that.
                Part arm = parts.get(Kind.ARM);
                arm.setupAnim(p);
                for (String on : LAMP) arm.part(on).translateAndRotate(pose);
                pose.translate(0, 5 / 16f, 0);
                shines(p, pose, collector, camera);
            }
            pose.popPose();
        }
    }

    private static final String[] LAMP = {"shoulder", "elbow", "wrist", "lamp", "lantern"};

    /** The lamp a hand has set down where its head will come up. */
    static void prop(Rig r, FightRenderers.PropState s) {
        if (!s.kind.equals("lamp") && !s.kind.equals("camp")) return;
        double y = s.kind.equals("camp") ? 0 : Math.max(0, 1.2 - s.age * 0.16);
        r.push().move(0, y, 0).stand("netherite_block", 0.6, 0.12, 0.6).move(0, 0.12, 0).bright(true).tint(0xFFFFB448).stand("shroomlight", 0.46, 0.5, 0.46).plain().move(0, 0.5, 0).stand("netherite_block", 0.6, 0.12, 0.6).pop();
    }

    /** The light of one that's been set down. */
    static void glows(PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, float age) {
        float far = (float) Math.sqrt(pose.last().pose().getTranslation(new Vector3f()).lengthSquared()), big = Math.max(1, far / 45) * (1 + 0.06f * Mth.sin(age * 0.31f));
        pose.pushPose();
        pose.translate(0, 0.6, 0);
        pose.rotate(camera.orientation);
        collector.order(2).submitCustomGeometry(pose, FeltBody.LAMP, (q, out) -> {
            disc(q, out, 3.2f * big, 0xB04A10, 0.42f);
            disc(q, out, 0.9f * big, 0xFF9C38, 0.6f);
        });
        pose.popPose();
    }

    /** Its light: round the lamp itself, which is seen from as far as it can be, and on the rock under it. */
    private static void shines(Piece p, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Vector3f at = pose.last().pose().getTranslation(new Vector3f());
        float beat = (1 - p.shuts) * (1 + 0.06f * Mth.sin(p.sways * 0.31f + p.which) + 0.04f * Mth.sin(p.sways * 0.83f));
        // Far off it's a point of light, and never less than one.
        float far = at.length(), big = Math.max(1, far / 45) * beat;
        pose.pushPose();
        pose.last().pose().translation(at);
        pose.last().normal().identity();
        pose.pushPose();
        pose.rotate(camera.orientation);
        collector.order(2).submitCustomGeometry(pose, FeltBody.LAMP, (q, out) -> {
            disc(q, out, 2.1f * big, 0xB04A10, 0.34f);
            disc(q, out, 0.62f * big, 0xFF9C38, 0.6f);
            disc(q, out, 0.22f * big, 0xFFE8B0, 0.9f);
        });
        pose.popPose();
        pose.rotate(p.turn);
        pose.translate(0, -0.2f, 0);
        collector.order(2).submitCustomGeometry(pose, FeltBody.LAMP, (q, out) -> {
            int n = 20;
            for (int k = 0; k < n; k++) {
                float a = Mth.TWO_PI * k / n, b = Mth.TWO_PI * (k + 1) / n, r = 3.2f * beat;
                FeltBody.corner(q, out, 0, 0, 0, 0xC8581C, 0.3f);
                FeltBody.corner(q, out, 0, 0, 0, 0xC8581C, 0.3f);
                FeltBody.corner(q, out, Mth.sin(a) * r, 0, Mth.cos(a) * r, 0xC8581C, 0);
                FeltBody.corner(q, out, Mth.sin(b) * r, 0, Mth.cos(b) * r, 0xC8581C, 0);
            }
        });
        pose.popPose();
    }

    private static void disc(PoseStack.Pose p, com.mojang.blaze3d.vertex.VertexConsumer out, float r, int colour, float much) {
        int n = 18;
        for (int k = 0; k < n; k++) {
            float a = Mth.TWO_PI * k / n, b = Mth.TWO_PI * (k + 1) / n;
            FeltBody.corner(p, out, 0, 0, 0, colour, much);
            FeltBody.corner(p, out, 0, 0, 0, colour, much);
            FeltBody.corner(p, out, Mth.sin(a) * r, Mth.cos(a) * r, 0, colour, 0);
            FeltBody.corner(p, out, Mth.sin(b) * r, Mth.cos(b) * r, 0, colour, 0);
        }
    }
}
