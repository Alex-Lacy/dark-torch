package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.HydraGlob;
import darktorch.abyss.mob.HydraHead;
import darktorch.abyss.mob.HydraHead.Act;
import darktorch.abyss.mob.SeveredHead;
import darktorch.client.HydraBodyModel;
import darktorch.client.HydraHeadModel;
import net.minecraft.client.model.EntityModel;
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
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The {@link darktorch.abyss.mob.Hydra Hydra's} heads. A neck is bent by where its head has to be, so it always gets there. */
final class HydraRenderers {
    private HydraRenderers() {}

    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("hydra_head"), "main");
    private static final Identifier SKIN = NetzachRenderers.skin("hydra_head"), GLOW = NetzachRenderers.skin("hydra_head_glow"), BURNED = NetzachRenderers.skin("hydra_stump_burned");
    /** Copper, for the one that won't burn; and every other. */
    private static final int COPPER = 0xFF6FD6B4, PLAIN = -1;
    private static final int NECK = 5;
    /** How much bigger than it was made. */
    private static final float BIG = 1.6f;
    private static final double PART = HydraHeadModel.PART / 16;

    static final class State extends EntityRenderState {
        Act act = Act.SHUT;
        boolean green, severed, neck;
        float age, forward, up, yaw, hurt, charred, bud, sway, gone, lies, ash;
    }

    private static final class Model extends EntityModel<State> {
        private final ModelPart[] neck = new ModelPart[NECK];
        private final ModelPart head, jaw;

        Model(ModelPart root) {
            super(root);
            ModelPart on = root;
            for (int k = 0; k < NECK; k++) on = neck[k] = on.getChild("neck_" + k);
            head = on.getChild("head");
            jaw = head.getChild("jaw");
        }

        @Override
        public void setupAnim(State s) {
            super.setupAnim(s);
            for (int k = 0; k < NECK; k++) {
                neck[k].skipDraw = s.severed && k < 3;
                neck[k].visible = k == 0 || !s.neck;
            }
            head.visible = !s.neck;
            if (s.severed) {
                // Lying along the ground, and going by bending one way and then the other.
                float go = Mth.sin(s.gone * 1.4f) * 0.5f;
                neck[3].xRot = Mth.HALF_PI;
                neck[3].zRot = go + 0.15f;
                neck[4].zRot = -go * 1.7f - 0.4f;
                head.xRot = -Mth.HALF_PI + 0.1f;
                head.zRot = 0;
                head.yRot = go * 0.8f + 0.25f;
                jaw.xRot = 0.25f + 0.2f * Mth.sin(s.age * 0.3f) * s.lies;
                return;
            }
            if (s.neck) return;
            bend(s);
            float open = switch (s.act) {
                case BITE, AGAIN -> s.age < HydraHead.SNAPS - 1 ? Mth.clamp(s.age / 8, 0, 1) * 1.05f : s.age < HydraHead.SNAPS + 5 ? 0.1f : 0.2f;
                case SPIT -> s.age < HydraHead.SPITS - 2 ? 0.15f : Mth.clamp((HydraHead.SPAT - s.age) / 10, 0, 1) * 1.1f;
                case SWEEP -> 0.12f;
                case CHEW, GNAW -> 0.35f + 0.35f * Mth.sin(s.age * 0.55f);
                case SHUT, WITHER, RECOILS -> 0;
                case STUCK -> 0.45f + 0.1f * Mth.sin(s.age * 2.1f);
                default -> 0.22f + 0.1f * Mth.sin(s.sway * 0.085f);
            };
            jaw.xRot = open;
            // A lump goes up its throat before it spits.
            for (int k = 0; k < NECK; k++) {
                float fat = s.act == Act.SPIT ? Math.max(0, 1 - Math.abs(s.age / (HydraHead.SPITS - 2f) * 6 - 0.5f - k)) * 0.55f : 0;
                neck[k].xScale = neck[k].zScale = 1 + fat;
            }
        }

        /** Finds the bend that takes the end of the neck to where the head is, starting from the way it would rather hang. */
        private void bend(State s) {
            double[] f = new double[NECK + 1], h = new double[NECK + 1];
            double[] rest = {-0.35, -0.15, 0.25, 0.75, 1.1};
            for (int k = 0; k < NECK; k++) {
                f[k + 1] = f[k] + Math.sin(rest[k]) * PART;
                h[k + 1] = h[k] + Math.cos(rest[k]) * PART;
            }
            for (int n = 0; n < 12; n++) {
                f[NECK] = s.forward;
                h[NECK] = s.up;
                for (int k = NECK - 1; k >= 0; k--) pull(f, h, k, k + 1);
                f[0] = h[0] = 0;
                for (int k = 1; k <= NECK; k++) {
                    pull(f, h, k, k - 1);
                    h[k] = Math.max(h[k], 0.2);
                }
            }
            double was = 0;
            for (int k = 0; k < NECK; k++) {
                double a = Math.atan2(f[k + 1] - f[k], h[k + 1] - h[k]);
                neck[k].xRot = (float) (a - was);
                was = a;
            }
            boolean calm = s.act == Act.IDLE;
            float w = calm ? 1 : 0.25f;
            for (int k = 0; k < NECK; k++) neck[k].zRot = w * 0.09f * Mth.sin(s.sway * 0.07f - k * 0.8f);
            float level = switch (s.act) {
                case BITE, AGAIN -> s.age < HydraHead.SNAPS - 3 ? -0.25f : 0.35f;
                case STUCK -> 0.6f + 0.12f * Mth.sin(s.age * 1.7f);
                case SPIT -> s.age < HydraHead.SPITS ? -0.55f : 0.3f;
                case SWEEP -> Mth.lerp(Mth.clamp(s.age / HydraHead.LAID, 0, 1) * Mth.clamp((HydraHead.SWEEP_DONE - s.age) / 14, 0, 1), 0.3f, 1.5f);
                case CHEW, GNAW -> 0.9f + 0.15f * Mth.sin(s.age * 0.55f);
                case SHUT, WITHER -> 1.1f;
                default -> 0.3f + 0.08f * Mth.sin(s.sway * 0.05f);
            };
            head.xRot = level - (float) was;
            if (s.act == Act.STUCK) head.yRot = 0.25f * Mth.sin(s.age * 1.3f);
        }

        private static void pull(double[] f, double[] h, int k, int to) {
            double x = f[k] - f[to], y = h[k] - h[to], l = Math.max(1e-4, Math.sqrt(x * x + y * y));
            f[k] = f[to] + x / l * PART;
            h[k] = h[to] + y / l * PART;
        }
    }

    private static int shade(boolean green, float charred) {
        int c = green ? COPPER : PLAIN;
        float k = 1 - 0.55f * charred;
        return 0xFF000000 | (int) ((c >> 16 & 255) * k) << 16 | (int) ((c >> 8 & 255) * k) << 8 | (int) ((c & 255) * k);
    }

    private static void draw(Model model, State s, PoseStack pose, SubmitNodeCollector collector) {
        int over = OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(s.hurt > 0));
        collector.submitModel(model, s, pose, RenderTypes.entityCutout(SKIN), s.lightCoords, over, shade(s.green, 0), null, s.outlineColor);
        if (s.charred > 0) collector.order(1).submitModel(model, s, pose, RenderTypes.entityTranslucent(BURNED), s.lightCoords, over, (int) (Mth.clamp(s.charred, 0, 1) * 255) << 24 | 0xFFFFFF, null, s.outlineColor);
        else if (!s.neck) collector.order(1).submitModel(model, s, pose, RenderTypes.entityTranslucentEmissive(GLOW), s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
    }

    static final class Head extends EntityRenderer<HydraHead, State> {
        private final Model model;

        Head(EntityRendererProvider.Context context) {
            super(context);
            model = new Model(context.bakeLayer(LAYER));
            shadowRadius = 0.7f;
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(HydraHead e, State s, float partial) {
            super.extractRenderState(e, s, partial);
            s.act = e.act();
            s.green = e.green();
            s.age = e.age(partial);
            Vec3 to = e.head(partial);
            s.forward = (float) to.horizontalDistance() / BIG;
            if (to.dot(Vec3.directionFromRotation(0, e.getYRot())) < 0) s.forward = -s.forward;
            s.up = (float) to.y / BIG;
            s.yaw = e.getYRot(partial);
            s.hurt = e.hurtTime;
            s.charred = e.charred();
            s.bud = e.bud();
            s.sway = e.tickCount + partial + e.getId() * 37;
            s.neck = !s.act.headed();
            if (s.act == Act.GROW) s.lies = Mth.clamp(s.age / HydraHead.GROWS, 0.15f, 1);
            else s.lies = 1;
        }

        @Override
        public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            pose.scale(-s.lies * BIG, -s.lies * BIG, s.lies * BIG);
            if (s.bud > 0) {
                float fat = 1 + s.bud * 0.25f * (1 + 0.15f * Mth.sin(s.sway * (0.2f + s.bud * 0.5f)));
                pose.scale(fat, 1 + s.bud * 0.5f, fat);
            }
            draw(model, s, pose, collector);
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }
    }

    static final class Severed extends EntityRenderer<SeveredHead, State> {
        private final Model model;

        Severed(EntityRendererProvider.Context context) {
            super(context);
            model = new Model(context.bakeLayer(LAYER));
            shadowRadius = 0.6f;
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(SeveredHead e, State s, float partial) {
            super.extractRenderState(e, s, partial);
            s.severed = true;
            s.green = e.green();
            s.age = e.tickCount + partial;
            s.yaw = e.getYRot(partial);
            s.gone = Mth.lerp(partial, e.goneWas, e.gone);
            s.charred = e.charred();
            s.lies = e.act() == SeveredHead.Act.PINNED || e.act() == SeveredHead.Act.ASH ? 0 : 1;
            s.isInvisible |= e.act() == SeveredHead.Act.PINNED;
            s.ash = e.act() == SeveredHead.Act.ASH ? 0.35f : 1;
        }

        @Override
        public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            if (s.isInvisible) return;
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            pose.scale(-BIG, -s.ash * BIG, BIG);
            // The neck it lost would have gone straight up from here, so go down by that, and back by half of what's left.
            pose.translate(0, 3 * PART - 0.32, PART);
            draw(model, s, pose, collector);
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }
    }

    static final class Glob extends EntityRenderer<HydraGlob, EntityRenderState> {
        private static final Identifier SPIT = NetzachRenderers.skin("hydra_glob");

        Glob(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public EntityRenderState createRenderState() {
            return new EntityRenderState();
        }

        @Override
        public void submit(EntityRenderState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            pose.translate(0, 0.25, 0);
            pose.rotate(camera.orientation);
            pose.rotate(Axis.ZP.rotationDegrees(s.ageInTicks * 24));
            float r = 0.55f + 0.06f * Mth.sin(s.ageInTicks * 0.9f);
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(SPIT), (at, out) -> {
                float[][] c = {{-r, -r, 0, 1}, {r, -r, 1, 1}, {r, r, 1, 0}, {-r, r, 0, 0}};
                for (float[] v : c) out.addVertex(at, v[0], v[1], 0).setColor(-1).setUv(v[2], v[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(s.lightCoords).setNormal(at, 0, 1, 0);
            });
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }
    }

    // ---- The body they all grow from ----

    static final ModelLayerLocation BODY = new ModelLayerLocation(DarkTorchMod.id("hydra_body"), "main");
    private static final Identifier BODY_SKIN = NetzachRenderers.skin("hydra_body"), BODY_GLOW = NetzachRenderers.skin("hydra_body_glow"), BODY_BURNED = NetzachRenderers.skin("hydra_body_burned");
    /** How long the skin takes to go black all over once it's beaten, and when the pieces start to come off it. */
    private static final int BLACK = 24, FALLS = 26;

    static final class BodyState extends EntityRenderState {
        float yaw, open, dying;
        float[] black = new float[HydraBodyModel.SHOULDERS];
        /** The one shoulder to draw, or -1 for all of it. */
        int only = -1;

        BodyState just(int k) {
            BodyState s = new BodyState();
            s.ageInTicks = ageInTicks;
            s.open = open;
            s.dying = dying;
            s.only = k;
            return s;
        }
    }

    private static final class BodyModel extends EntityModel<BodyState> {
        private final ModelPart[] shoulders = new ModelPart[HydraBodyModel.SHOULDERS], low = new ModelPart[HydraBodyModel.SEPALS], high = new ModelPart[HydraBodyModel.SEPALS],
                thighs = new ModelPart[HydraBodyModel.LEGS], shins = new ModelPart[HydraBodyModel.LEGS], tail = new ModelPart[HydraBodyModel.TAIL];
        private final ModelPart core, heart;

        BodyModel(ModelPart root) {
            super(root);
            for (int k = 0; k < shoulders.length; k++) shoulders[k] = root.getChild("shoulder_" + k);
            for (int k = 0; k < low.length; k++) {
                low[k] = root.getChild("low_" + k).getChild("low_sepal_" + k);
                high[k] = root.getChild("high_" + k).getChild("high_sepal_" + k);
            }
            for (int k = 0; k < thighs.length; k++) shins[k] = (thighs[k] = root.getChild("leg_" + k).getChild("thigh_" + k)).getChild("shin_" + k);
            ModelPart on = root.getChild("tail");
            for (int k = 0; k < tail.length; k++) on = tail[k] = on.getChild("tail_" + k);
            core = root.getChild("core");
            heart = root.getChild("heart");
        }

        /** How far a piece has come away, from 0 to 1, when they go one after another. */
        private static float off(BodyState s, float order, float takes) {
            float t = Mth.clamp((s.dying - FALLS - order) / takes, 0, 1);
            return t * t;
        }

        @Override
        public void setupAnim(BodyState s) {
            super.setupAnim(s);
            boolean all = s.only < 0;
            // It breathes slowly asleep, and quicker with somebody there. The sepals go last, a little behind the shoulders.
            float rate = 0.05f + 0.05f * s.open, still = s.dying > 0 ? 0 : 1;
            for (int k = 0; k < shoulders.length; k++) {
                shoulders[k].visible = all || s.only == k;
                float breath = 1 + still * 0.018f * Mth.sin(s.ageInTicks * rate - k * 0.35f);
                shoulders[k].xScale = shoulders[k].zScale = breath;
                shoulders[k].yScale = 1 + (breath - 1) * 3;
                shoulders[k].y += off(s, 20 + k * 4 % 9 * 4, 30) * 16;
            }
            // It can't get up, but it hasn't stopped trying: one leg after another takes hold of the mud and pulls.
            for (int k = 0; k < thighs.length; k++) {
                thighs[k].visible = all;
                float pull = still * s.open * Math.max(0, Mth.sin(s.ageInTicks * 0.07f - k * 5 % 4 * Mth.HALF_PI)), sag = off(s, 6 + k * 8, 26);
                thighs[k].xRot -= pull * 0.16f - sag * 0.45f;
                shins[k].xRot += pull * 0.3f - sag * 0.6f;
                thighs[k].y += sag * 20;
            }
            for (int k = 0; k < tail.length; k++) {
                tail[k].visible = all;
                tail[k].yRot = 0.16f + still * (0.1f + 0.22f * s.open) * Mth.sin(s.ageInTicks * (0.04f + 0.05f * s.open) - k * 0.75f);
                if (k > 0) tail[k].xRot = still * 0.1f * s.open * Mth.sin(s.ageInTicks * 0.11f - k);
            }
            tail[0].y += off(s, 24, 30) * 18;
            core.visible = heart.visible = all;
            float beat = Math.max(0, Mth.sin(s.ageInTicks * (0.12f + 0.12f * s.open)));
            heart.xScale = heart.zScale = 1 + still * 0.12f * beat * beat * beat * beat;
            core.y += off(s, 30, 40) * 24;
            heart.y += off(s, 10, 40) * 34;
            for (int k = 0; k < low.length; k++) {
                low[k].visible = high[k].visible = all;
                float sway = still * 0.035f * Mth.sin(s.ageInTicks * rate - 0.8f - k);
                // Shut they lean together over the top; awake they part, and the red shows. Beaten, they fall outward.
                float a = off(s, 14 + k * 5 % 6 * 5, 22), b = off(s, k * 5 % 6 * 4, 22);
                low[k].xRot = -0.58f + 0.12f * s.open + sway + a * 2;
                low[k].y += a * 9;
                high[k].xRot = -0.98f + 0.2f * s.open + sway * 1.4f + b * 2.4f;
                high[k].y += b * 26;
                high[k].z -= b * 18;
            }
        }
    }

    static final class Body extends EntityRenderer<darktorch.abyss.mob.Hydra, BodyState> {
        private final BodyModel model;

        Body(EntityRendererProvider.Context context) {
            super(context);
            model = new BodyModel(context.bakeLayer(BODY));
        }

        @Override
        public BodyState createRenderState() {
            return new BodyState();
        }

        @Override
        public void extractRenderState(darktorch.abyss.mob.Hydra e, BodyState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.yaw = e.getYRot();
            s.open = Mth.lerp(partial, e.openWas, e.open);
            s.dying = e.dying == 0 ? 0 : e.dying + partial;
            s.black = e.black.clone();
        }

        /** There's wood where it stands, so it's lit by what's over it. */
        @Override
        protected int getBlockLightLevel(darktorch.abyss.mob.Hydra e, net.minecraft.core.BlockPos pos) {
            return super.getBlockLightLevel(e, e.blockPosition().above(5));
        }

        @Override
        protected int getSkyLightLevel(darktorch.abyss.mob.Hydra e, net.minecraft.core.BlockPos pos) {
            return super.getSkyLightLevel(e, e.blockPosition().above(5));
        }

        @Override
        protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(darktorch.abyss.mob.Hydra e, float partial) {
            return super.getBoundingBoxForCulling(e, partial).inflate(8, 3, 8);
        }

        @Override
        public void submit(BodyState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(-s.yaw - 90));
            pose.scale(-BIG, -BIG, BIG);
            int none = OverlayTexture.NO_OVERLAY;
            collector.submitModel(model, s, pose, RenderTypes.entityCutout(BODY_SKIN), s.lightCoords, none, PLAIN, null, s.outlineColor);
            if (s.dying > 0) burned(s, Mth.clamp(s.dying / BLACK, 0, 1), pose, collector, s.lightCoords);
            else {
                collector.order(1).submitModel(model, s, pose, RenderTypes.entityTranslucentEmissive(BODY_GLOW), s.lightCoords, none, s.outlineColor);
                for (int k = 0; k < s.black.length; k++) if (s.black[k] > 0.1f) burned(s.just(k), s.black[k], pose, collector, s.lightCoords);
            }
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }

        private void burned(BodyState s, float how, PoseStack pose, SubmitNodeCollector collector, int light) {
            collector.order(1).submitModel(model, s, pose, RenderTypes.entityTranslucent(BODY_BURNED), light, OverlayTexture.NO_OVERLAY, (int) (how * 255) << 24 | 0xFFFFFF, null, 0);
        }
    }
}
