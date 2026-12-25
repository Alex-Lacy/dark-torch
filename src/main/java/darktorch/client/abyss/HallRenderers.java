package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.Disputer;
import darktorch.abyss.mob.GreatScales;
import darktorch.abyss.mob.HallThrone;
import darktorch.abyss.mob.RebukeBolt;
import darktorch.client.ScalesModel;
import darktorch.client.ThroneModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What's in the Disputers' hall besides them: the scales, the thrones, and the Younger's bolts. */
final class HallRenderers {
    private HallRenderers() {}

    static final ModelLayerLocation SCALES = layer("great_scales"), THRONE = layer("hall_throne");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(DarkTorchMod.id(name), "main");
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/tiferet/" + name + ".png");
    }

    /** A flat four-cornered piece of light, or of dark. The first two points are as bright as {@code a}, and the last two as {@code b}. */
    static void quad(PoseStack.Pose p, VertexConsumer out, int[] c, float a, float b, Vec3... at) {
        for (int k = 0; k < 4; k++) AbyssSky.vertex(p, out, at[k].x, at[k].y, at[k].z, c[0], c[1], c[2], k < 2 ? a : b);
    }

    // ---- The scales ----

    static final class ScalesState extends EntityRenderState {
        double beam, swing;
        float tilt, glow, red, dims, verdict, cut;
        Vec3 left = Vec3.ZERO, right = Vec3.ZERO, shadow = Vec3.ZERO, from = Vec3.ZERO, to = Vec3.ZERO;
        float shade;
    }

    static final class HungModel extends ScalesModel {
        private final ModelPart beam, left, right, leftPan, rightPan;

        HungModel(ModelPart root) {
            super(root);
            var part = root.createPartLookup();
            beam = part.apply("beam");
            left = part.apply("left_chain");
            right = part.apply("right_chain");
            leftPan = part.apply("left_pan");
            rightPan = part.apply("right_pan");
        }

        @Override
        public void setupAnim(EntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof ScalesState s)) return;
            beam.zRot = s.tilt;
            hang(left, leftPan, s.left, s.tilt);
            hang(right, rightPan, s.right, s.tilt);
        }

        /** Straight down whatever the beam does, and then out to wherever it has been knocked. */
        private static void hang(ModelPart chain, ModelPart pan, Vec3 stray, float tilt) {
            double down = GreatScales.HANG - stray.y;
            chain.zRot = -tilt - (float) Math.atan2(stray.x, down);
            chain.xRot = -(float) Math.atan2(stray.z, down);
            chain.yScale = (float) (Math.sqrt(down * down + stray.x * stray.x + stray.z * stray.z) / GreatScales.HANG);
            pan.yScale = 1 / chain.yScale;
        }
    }

    static final class Scales extends EntityRenderer<GreatScales, ScalesState> {
        private static final Identifier SKIN = skin("scales"), GLOW = skin("scales_glow");
        private static final int[] BLADE = {255, 224, 140}, WHITE = {255, 250, 232}, SHADOW = {4, 2, 2};
        private final HungModel model;

        Scales(EntityRendererProvider.Context context) {
            super(context);
            model = new HungModel(context.bakeLayer(SCALES));
        }

        @Override
        public ScalesState createRenderState() {
            return new ScalesState();
        }

        @Override
        protected AABB getBoundingBoxForCulling(GreatScales e, float partial) {
            return e.getBoundingBox().inflate(24);
        }

        @Override
        public void extractRenderState(GreatScales e, ScalesState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.beam = e.beam(partial);
            s.swing = e.swing(partial);
            s.tilt = e.tilt(partial);
            s.glow = e.glow(partial);
            s.red = e.red(partial);
            s.dims = e.dims(partial);
            s.verdict = e.verdict(partial);
            s.left = e.strays(true, partial);
            s.right = e.strays(false, partial);
            // The falling pan's own shadow, which is what tells you to be somewhere else.
            boolean left = s.verdict >= 0 ? e.verdictLeft() : s.tilt > 0;
            Vec3 pan = e.pan(left, partial);
            s.shadow = new Vec3(pan.x, 0.03, pan.z);
            s.shade = s.verdict >= 0 && s.verdict < GreatScales.FALLS ? 0.5f + 0.5f * Mth.clamp(s.verdict / GreatScales.HOLDS, 0, 1) : s.verdict >= 0 ? 0 : e.clicks(partial);
            s.cut = e.cut(partial);
            s.from = e.cutFrom();
            s.to = e.cutTo();
        }

        @Override
        public void submit(ScalesState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            pose.pushPose();
            pose.translate(0, GreatScales.CEILING, 0);
            pose.rotate(Axis.XP.rotation((float) s.swing));
            pose.translate(0, s.beam - GreatScales.CEILING, 0);
            // Turned over and not mirrored: the Elder's end stays the Elder's.
            pose.scale(1, -1, -1);
            float dim = 1 - 0.8f * s.dims, g = s.glow;
            collector.submitModel(model, s, pose, RenderTypes.entityCutout(SKIN), g > 0.3f && s.dims < 0.3f ? LightCoordsUtil.FULL_BRIGHT : s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            if (g > 0.02f) {
                int red = (int) (255 * g * dim), green = (int) (Mth.lerp(s.red, 255, 92) * g * dim), blue = (int) (Mth.lerp(s.red, 255, 74) * g * dim);
                collector.order(1).submitModel(model, s, pose, RenderTypes.entityTranslucentEmissive(GLOW), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFF000000 | red << 16 | green << 8 | blue, null, 0);
            }
            pose.popPose();
            if (s.shade > 0.01f) collector.submitCustomGeometry(pose, AbyssSky.CLOUD, (p, out) -> {
                double r = (0.35 + 0.65 * s.shade) * (GreatScales.PAN + 0.7);
                for (int k = 0; k < 8; k++) {
                    double a = Math.PI / 4 * k + Math.PI / 8, b = a + Math.PI / 4;
                    Vec3 one = s.shadow.add(Math.cos(a) * r, 0, Math.sin(a) * r), two = s.shadow.add(Math.cos(b) * r, 0, Math.sin(b) * r);
                    quad(p, out, SHADOW, 0.8f * s.shade, 0.55f * s.shade, s.shadow, s.shadow, two, one);
                }
            });
            if (s.cut >= 0 && s.cut < 16) collector.submitCustomGeometry(pose, AbyssSky.GLOW, (p, out) -> blade(p, out, s));
        }

        /** A blade as long as the hall, standing on its edge. It goes down the line from the staff and is gone. */
        private static void blade(PoseStack.Pose p, VertexConsumer out, ScalesState s) {
            Vec3 way = s.to.subtract(s.from), up = new Vec3(0, 1.5, 0), side = way.normalize().cross(new Vec3(0, 1, 0)).scale(0.1);
            float gone = Mth.clamp((s.cut - 4) / 12, 0, 1), a = 1 - gone * gone;
            double front = Mth.clamp(s.cut / 3, 0, 1), back = Mth.clamp((s.cut - 5) / 9, 0, 1) * 0.6;
            int n = 14;
            for (int k = 0; k < n; k++) {
                double t0 = Mth.lerp((double) k / n, back, front), t1 = Mth.lerp((k + 1.0) / n, back, front);
                double h0 = Math.sin(Math.PI * Math.pow((double) k / n, 0.7)), h1 = Math.sin(Math.PI * Math.pow((k + 1.0) / n, 0.7));
                Vec3 at0 = s.from.add(way.scale(t0)), at1 = s.from.add(way.scale(t1));
                for (int v = -1; v <= 1; v += 2) {
                    quad(p, out, BLADE, a, 0, at0, at1, at1.add(up.scale(v * h1 * 1.25)), at0.add(up.scale(v * h0 * 1.25)));
                    quad(p, out, WHITE, a, a * 0.2f, at0, at1, at1.add(up.scale(v * h1 * 0.35)).add(side), at0.add(up.scale(v * h0 * 0.35)).add(side));
                }
            }
        }
    }

    // ---- The thrones ----

    static final class ThroneState extends EntityRenderState {
        float yaw, pitch;
    }

    static final class Throne extends EntityRenderer<HallThrone, ThroneState> {
        private static final Identifier SKIN = skin("throne");
        private final ThroneModel model;

        Throne(EntityRendererProvider.Context context) {
            super(context);
            model = new ThroneModel(context.bakeLayer(THRONE));
        }

        @Override
        public ThroneState createRenderState() {
            return new ThroneState();
        }

        @Override
        public void extractRenderState(HallThrone e, ThroneState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.yaw = e.getYRot(partial);
            s.pitch = e.flies() ? e.getXRot(partial) : 0;
            // Over his head it lies on its back.
            if (e.held() instanceof Disputer d) s.pitch = -80 * (float) d.lift(partial);
        }

        @Override
        public void submit(ThroneState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            pose.pushPose();
            pose.rotateDegrees(Axis.YP, 180 - s.yaw);
            if (s.pitch != 0) {
                pose.translate(0, 1, 0);
                pose.rotateDegrees(Axis.XP, -s.pitch);
                pose.translate(0, -1, 0);
            }
            pose.scale(-1, -1, 1);
            pose.translate(0, -1.501f, 0);
            collector.submitModel(model, s, pose, RenderTypes.entityCutout(SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
        }
    }

    // ---- The bolts ----

    static final class BoltState extends EntityRenderState {
        Vec3 way = Vec3.ZERO;
    }

    static final class Bolt extends EntityRenderer<RebukeBolt, BoltState> {
        private static final int[] GOLD = {255, 206, 104}, WHITE = {255, 248, 222};

        Bolt(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public BoltState createRenderState() {
            return new BoltState();
        }

        @Override
        public void extractRenderState(RebukeBolt e, BoltState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.way = e.getDeltaMovement().lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : e.getDeltaMovement().normalize();
        }

        @Override
        public void submit(BoltState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            collector.submitCustomGeometry(pose, AbyssSky.GLOW, (p, out) -> {
                Vec3 mid = new Vec3(0, 0.2, 0), side = s.way.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(s.way);
                for (int k = 0; k < 4; k++) {
                    double a = Math.PI / 4 * k;
                    Vec3 off = side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                    // A point of light, with a tail.
                    quad(p, out, GOLD, 0.9f, 0, mid, mid.add(s.way.scale(0.35)), mid.add(off.scale(0.32)), mid.subtract(s.way.scale(1.5)));
                    quad(p, out, GOLD, 0.9f, 0, mid, mid.add(s.way.scale(0.35)), mid.subtract(off.scale(0.32)), mid.subtract(s.way.scale(1.5)));
                    quad(p, out, WHITE, 1, 0.5f, mid.add(s.way.scale(0.22)), mid.add(off.scale(0.1)), mid.subtract(s.way.scale(0.3)), mid.subtract(off.scale(0.1)));
                }
            });
        }
    }

    // ---- The light of the room ----

    /** How much of the scales' light is on somebody, how much of that is the second half's, and both eased by whoever asks. */
    static float light, red;

    static void tick(net.minecraft.client.Minecraft mc) {
        light = red = 0;
        for (GreatScales s : GreatScales.all(mc.level)) if (s.holds(mc.player.getEyePosition(), 2.5)) {
            light = s.glow(1) * (1 - 0.82f * s.dims(1));
            red = s.red(1);
        }
    }
}
