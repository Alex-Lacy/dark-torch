package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.fight.Procession;
import darktorch.fight.Procession.Act;
import darktorch.fight.Track.At;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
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

/** The Procession: its head, and each plate of it on the line its head has gone along. */
final class ProcessionBody extends EntityRenderer<Procession, ProcessionBody.State> {
    private static final ModelLayerLocation PLATE = new ModelLayerLocation(DarkTorchMod.id("procession"), "plate"), HEAD = new ModelLayerLocation(DarkTorchMod.id("procession"), "head");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/gevurah/procession.png"), GLOW = DarkTorchMod.id("textures/entity/gevurah/procession_glow.png");

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(PLATE, ProcessionModel::plate);
        event.registerLayerDefinition(HEAD, ProcessionModel::head);
    }

    static final class State extends FightState {
        /** Its head and then its plates. */
        Piece[] pieces = {};
    }

    /** One length of it as it's drawn. */
    static final class Piece extends LivingEntityRenderState {
        Vec3 at = Vec3.ZERO, from = Vec3.ZERO;
        final Quaternionf turn = new Quaternionf();
        float stretch = 1, step, pace, sways;
        int which, light;
        /** The side its arm is on, or 0. */
        int arm;
        boolean lit, last;
        /** From 0 to 1: how limp it is, how wide its jaws are, how far its legs rake and on which side, how high its lamp is held, how open an empty hand is, and how shut a full one. */
        float limp, jaws, rakes, lifts, opens, shuts;
        int rakeSide;
    }

    private static final class Plates extends EntityModel<Piece> {
        private final ModelPart[] legs = new ModelPart[2], shins = new ModelPart[2], arms = new ModelPart[2], fores = new ModelPart[2], lamps = new ModelPart[2];
        private final ModelPart[] hands = new ModelPart[2];
        private final ModelPart[][] fingers = new ModelPart[2][4], tips = new ModelPart[2][4];
        private final ModelPart tail;

        Plates(ModelPart root) {
            super(root);
            ModelPart body = root.getChild("body");
            for (int k = 0; k < 2; k++) {
                String of = k == 0 ? "_left" : "_right";
                legs[k] = body.getChild("leg" + of);
                shins[k] = legs[k].getChild("shin" + of);
                arms[k] = body.getChild("arm" + of);
                fores[k] = arms[k].getChild("fore" + of);
                hands[k] = fores[k].getChild("hand" + of);
                lamps[k] = hands[k].getChild("lamp" + of);
                for (int j = 0; j < 4; j++) {
                    fingers[k][j] = hands[k].getChild("finger" + j + of);
                    tips[k][j] = fingers[k][j].getChild("tip" + j + of);
                }
            }
            tail = body.getChild("tail");
        }

        @Override
        public void setupAnim(Piece s) {
            super.setupAnim(s);
            tail.visible = s.last;
            for (int k = 0; k < 2; k++) {
                int side = k == 0 ? 1 : -1;
                // They go in a wave down it, one side half a step behind the other.
                float t = s.step * 1.15f + k * Mth.PI, go = Math.min(1, s.pace * 3), lift = Math.max(0, Mth.cos(t)) * go;
                legs[k].yRot = Mth.sin(t) * 0.55f * go * -side;
                legs[k].zRot -= side * lift * 0.45f;
                shins[k].zRot += side * lift * 0.2f;
                // With nothing to hold, they hang every way.
                if (s.limp > 0) {
                    float w = Mth.sin(s.sways * 0.23f + s.which * 1.7f + k * 2) * 0.16f;
                    legs[k].zRot += side * s.limp * (-0.35f + w);
                    shins[k].zRot += side * s.limp * (-0.95f + w);
                    legs[k].yRot += s.limp * 0.25f * Mth.sin(s.which * 2.3f + k);
                }
                // Up and back over its shoulder, and then right out along the ground.
                if (s.rakes != 0 && s.rakeSide == side) {
                    float up = Math.max(0, -s.rakes), down = Math.max(0, s.rakes);
                    legs[k].zRot -= side * (up * 1.1f - down * 0.1f);
                    shins[k].zRot -= side * (up * 0.5f + down * 1.15f);
                    legs[k].xScale = shins[k].xScale = 1 + 0.9f * down + 0.25f * up;
                    legs[k].yRot += down * 0.5f * Mth.sin(s.sways * 0.9f);
                }
                arms[k].visible = s.arm == side;
                if (!arms[k].visible) continue;
                float a = s.sways;
                arms[k].zRot += side * (0.06f * Mth.sin(a * 0.11f) + 0.08f * go * Mth.sin(t * 0.5f));
                arms[k].yRot = -side * 0.12f * go;
                fores[k].zRot += side * 0.05f * Mth.sin(a * 0.13f + 1);
                // The lamp hangs, and lags.
                lamps[k].xRot = 0.1f * Mth.sin(a * 0.17f) + 0.35f * go;
                lamps[k].zRot = -side * (0.15f) + 0.07f * Mth.sin(a * 0.14f + 2);
                lamps[k].visible = s.lit;
                arms[k].zRot -= side * s.lifts * 0.85f;
                fores[k].zRot -= side * s.lifts * 0.35f;
                arms[k].zRot += side * s.limp * 0.5f;
                // An empty hand turns over and opens. One that means to keep its lamp closes round it.
                ModelPart hand = hands[k];
                float open = s.lit ? 0 : 0.35f + 0.65f * s.opens;
                hand.zRot -= side * open * 0.75f;
                hand.xRot += s.opens * 2.6f;
                for (int j = 0; j < 4; j++) {
                    fingers[k][j].zRot -= side * (open * 1.05f - s.shuts * 0.5f);
                    fingers[k][j].xScale = 1 + 0.9f * s.shuts + 0.25f * s.opens;
                    tips[k][j].zRot -= side * open * 1.05f;
                    tips[k][j].xScale = 1 + 1.2f * s.shuts + 0.3f * s.opens;
                }
            }
        }
    }

    private static final class Head extends EntityModel<Piece> {
        private final ModelPart[] jaws = new ModelPart[2], legs = new ModelPart[2], feelers = new ModelPart[8];

        Head(ModelPart root) {
            super(root);
            ModelPart head = root.getChild("head");
            for (int k = 0; k < 2; k++) {
                String of = k == 0 ? "_left" : "_right";
                jaws[k] = head.getChild("jaw" + of);
                legs[k] = head.getChild("leg" + of);
                ModelPart at = head;
                for (int j = 0; j < 4; j++) feelers[k * 4 + j] = at = at.getChild("feeler" + j + of);
            }
        }

        @Override
        public void setupAnim(Piece s) {
            super.setupAnim(s);
            float a = s.sways;
            for (int k = 0; k < 2; k++) {
                int side = k == 0 ? 1 : -1;
                jaws[k].yRot += side * (0.12f + 0.1f * Mth.sin(a * 0.16f) + 0.75f * s.jaws);
                legs[k].yRot -= side * 0.5f * s.jaws;
                legs[k].zRot -= side * 0.5f * s.jaws;
                legs[k].zRot += side * 0.1f * Mth.sin(a * 0.5f + k * 2);
                for (int j = 0; j < 4; j++) {
                    feelers[k * 4 + j].xRot += 0.07f * Mth.sin(a * 0.21f - j * 0.8f + k);
                    feelers[k * 4 + j].yRot += 0.08f * Mth.sin(a * 0.17f - j * 0.7f + k * 2.2f);
                }
            }
        }
    }

    private final Plates plate;
    private final Head head;

    ProcessionBody(EntityRendererProvider.Context context) {
        super(context);
        plate = new Plates(context.bakeLayer(PLATE));
        head = new Head(context.bakeLayer(HEAD));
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
        Piece[] pieces = new Piece[Procession.PLATES + 1];
        for (int k = 0; k < pieces.length; k++) {
            Piece p = pieces[k] = new Piece();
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
            p.step = (float) ((along - k * Procession.GAP) * 1.1 % (Math.PI * 2 / 1.15)) + k * 0.75f;
            p.pace = (float) e.pace();
            p.sways = e.tickCount + partial + k * 5;
            BlockPos in = BlockPos.containing(at.add(up));
            p.light = net.minecraft.util.LightCoordsUtil.pack(e.level().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, in), e.level().getBrightness(net.minecraft.world.level.LightLayer.SKY, in));
            p.hasRedOverlay = e.hurtTime > 0;
            p.last = k == Procession.PLATES;
            for (int h = 0; h < Procession.HANDS; h++) if (Procession.plate(h) == k - 1) {
                p.arm = Procession.side(h);
                p.lit = e.lit(h) && !s.is(Act.RESTS);
            }
            p.ageInTicks = s.ageInTicks;
        }
        poses(e, s, pieces);
        s.pieces = pieces;
    }

    /** What the act it's in has each length of it do. */
    private static void poses(Procession e, State s, Piece[] pieces) {
        float a = s.age;
        int about = e.about();
        for (Piece p : pieces) {
            int plate = p.which - 1;
            p.shuts = (s.form > 0 ? 1 : s.is(Act.CHANGES) ? s.t(34, 40) : 0) * 0.82f;
            if (p.which == 0) p.jaws = switch ((Act) s.act) {
                case LUNGES -> s.t(6, 18, Procession.LUNGE + 3, Procession.LUNGE + 6);
                case SNATCHES -> s.t(4, 16, Procession.SNATCH + 3, Procession.SNATCH + 5);
                case SWINGS -> s.t(8, 24, Procession.SWING + 12, Procession.SWING + 20);
                case BURSTS -> 1;
                case RISES, OVERS -> 0.7f;
                case TAKES -> s.t(62, 76, 82, 86);
                case CHANGES -> s.t(8, 24, 60, 70);
                default -> 0;
            };
            if (s.is(Act.SLACK) && e.slack(plate)) {
                p.limp = s.t(0, 6, about - 10, about);
                // It comes down on its belly.
                Vector3f down = p.turn.transform(new Vector3f(0, -0.7f * p.limp, 0));
                p.at = p.at.add(down.x, down.y, down.z);
            }
            if (s.is(Act.RAKES) && Math.abs(plate - (about & 0xFF)) <= 3) {
                p.rakes = a < Procession.RAKE - 3 ? -s.t(0, 9) : Mth.lerp(s.t(Procession.RAKE - 3, Procession.RAKE + 1), -1, 1) * (1 - s.t(Procession.RAKE + 4, Procession.RAKE + 11));
                p.rakeSide = (about >> 8 & 1) == 0 ? -1 : 1;
                p.lifts = s.t(0, 9, Procession.RAKE, Procession.RAKE + 6);
            }
            if (s.is(Act.TAKES) && p.arm != 0 && Procession.plate(about) == plate) p.opens = s.t(0, 8, Procession.TAKE + 2, Procession.TAKE + 7);
            if (s.dying >= 0) {
                // From the tail forward they let go, and it slides off into the dark.
                float gone = (e.deathTime + s.ageInTicks - (int) s.ageInTicks) - (Procession.PLATES - p.which) * 1.7f;
                p.limp = Mth.clamp(gone / 6 + 1, 0, 1);
                p.lit &= gone < 4;
                if (gone > 0) {
                    p.at = p.at.add(Mth.sin(p.which * 1.3f) * gone * 0.05, -0.022 * gone * gone, Mth.cos(p.which * 1.9f) * gone * 0.05);
                    p.turn.rotateX(gone * 0.012f * Mth.sin(p.which)).rotateZ(gone * 0.02f);
                }
            }
        }
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(s, pose, collector, camera);
        for (Piece p : s.pieces) {
            pose.pushPose();
            pose.translate(p.at.x, p.at.y, p.at.z);
            pose.rotate(p.turn);
            pose.scale(-1, -1, p.stretch);
            EntityModel<Piece> of = p.which == 0 ? head : plate;
            collector.submitModel(of, p, pose, of.renderType(SKIN), p.light, OverlayTexture.pack(0, p.hasRedOverlay), -1, null, s.outlineColor);
            if (p.which == 0 || p.arm != 0 && p.lit && p.shuts < 0.95f) collector.order(1).submitModel(of, p, pose, RenderTypes.eyes(GLOW), p.light, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.popPose();
            if (p.arm != 0 && p.lit && p.shuts < 0.95f) shines(p, pose, collector, camera);
        }
    }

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

    /** Where a lamp hangs, from the middle of its plate's foot. */
    private static final float LAMP_OUT = 2.65f, LAMP_UP = 0.6f, LAMP_ON = 0.35f;

    /** Its light: round the lamp itself, which is seen from as far as it can be, and on the rock under it. */
    private static void shines(Piece p, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Vector3f at = p.turn.transform(new Vector3f(-p.arm * LAMP_OUT, LAMP_UP, LAMP_ON));
        float beat = (1 - p.shuts) * (1 + 0.06f * Mth.sin(p.sways * 0.31f + p.which) + 0.04f * Mth.sin(p.sways * 0.83f));
        Vec3 there = p.at.add(at.x, at.y, at.z).add(p.from);
        // Far off it's a point of light, and never less than one.
        float far = (float) there.distanceTo(camera.pos), big = Math.max(1, far / 45) * beat;
        pose.pushPose();
        pose.translate(p.at.x + at.x, p.at.y + at.y, p.at.z + at.z);
        pose.rotate(camera.orientation);
        collector.order(2).submitCustomGeometry(pose, FeltBody.LAMP, (q, out) -> {
            disc(q, out, 2.1f * big, 0xB04A10, 0.34f);
            disc(q, out, 0.62f * big, 0xFF9C38, 0.6f);
            disc(q, out, 0.22f * big, 0xFFE8B0, 0.9f);
        });
        pose.popPose();
        pose.pushPose();
        pose.translate(p.at.x, p.at.y, p.at.z);
        pose.rotate(p.turn);
        pose.translate(-p.arm * LAMP_OUT, 0.06f, LAMP_ON);
        pose.scale(1, 1, 1);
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
