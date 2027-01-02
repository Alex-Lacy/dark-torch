package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.fight.Procession;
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
    }

    private static final class Plates extends EntityModel<Piece> {
        private final ModelPart[] legs = new ModelPart[2], shins = new ModelPart[2], arms = new ModelPart[2], fores = new ModelPart[2], lamps = new ModelPart[2];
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
                lamps[k] = fores[k].getChild("hand" + of).getChild("lamp" + of);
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
                jaws[k].yRot += side * (0.12f + 0.1f * Mth.sin(a * 0.16f));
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
                p.lit = e.lit(h);
            }
            p.ageInTicks = s.ageInTicks;
        }
        s.pieces = pieces;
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
            if (p.which == 0 || p.arm != 0 && p.lit) collector.order(1).submitModel(of, p, pose, RenderTypes.eyes(GLOW), p.light, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.popPose();
            if (p.arm != 0 && p.lit) shines(p, pose, collector, camera);
        }
    }

    /** Where a lamp hangs, from the middle of its plate's foot. */
    private static final float LAMP_OUT = 2.65f, LAMP_UP = 0.6f, LAMP_ON = 0.35f;

    /** Its light: round the lamp itself, which is seen from as far as it can be, and on the rock under it. */
    private static void shines(Piece p, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Vector3f at = p.turn.transform(new Vector3f(-p.arm * LAMP_OUT, LAMP_UP, LAMP_ON));
        float beat = 1 + 0.06f * Mth.sin(p.sways * 0.31f + p.which) + 0.04f * Mth.sin(p.sways * 0.83f);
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
