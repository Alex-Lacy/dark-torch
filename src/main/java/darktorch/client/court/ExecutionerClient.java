package darktorch.client.court;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.court.Court;
import darktorch.court.Executioner;
import darktorch.court.Shackles;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * How the Executioner and the block's shackles look. He himself is a STAND-IN until the art thread makes him: a giant dark-hooded man with a
 * netherite axe, posed for each action. What his axe will do lies on the floor first as its shadow, all black, because red is only ever Judgment.
 * His Judgment lines, his groove and the summons are {@link darktorch.court.FireMark}s.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ExecutionerClient {
    private ExecutionerClient() {}

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Court.EXECUTIONER.get(), Headsman::new);
        event.registerEntityRenderer(Court.SHACKLES.get(), ShacklesRenderer::new);
    }

    static final class HeadsmanState extends HumanoidRenderState {
        int action;
        float age, yaw;
    }

    static final class Pose extends HumanoidModel<HeadsmanState> {
        Pose(net.minecraft.client.model.geom.ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(HeadsmanState s) {
            super.setupAnim(s);
            switch (s.action) {
                case Executioner.CHOP, Executioner.RAISING -> rightArm.xRot = leftArm.xRot = (float) -Math.PI;
                case Executioner.STUCK, Executioner.BITTEN -> {
                    rightArm.xRot = leftArm.xRot = -0.9f;
                    body.xRot = 0.5f;
                }
                case Executioner.REAP -> {
                    rightArm.xRot = -1.4f;
                    rightArm.yRot = 1.2f;
                }
                case Executioner.RISING -> {
                    rightArm.xRot = 0.6f;
                    body.yRot = 0.8f;
                    rightLeg.xRot = -0.6f;
                }
                case Executioner.HEEL -> rightLeg.xRot = 0.9f;
                case Executioner.SUMMONING -> {
                    leftArm.xRot = -1.57f;
                    rightArm.xRot = 0.3f;
                }
                case Executioner.BLOODING -> {
                    leftArm.xRot = -1.0f;
                    leftArm.yRot = 0.6f;
                    rightArm.xRot = -0.8f;
                }
                case Executioner.KNEELING, Executioner.SENTENCED -> {
                    rightLeg.xRot = leftLeg.xRot = -1.5f;
                    body.xRot = 1.1f * Math.min(1, s.age / Executioner.KNEEL);
                    head.xRot = body.xRot;
                }
                default -> {}
            }
        }
    }

    static final class Headsman extends HumanoidMobRenderer<Executioner, HeadsmanState, Pose> {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/gevurah/executioner.png");

        Headsman(EntityRendererProvider.Context context) {
            super(context, new Pose(context.bakeLayer(ModelLayers.ZOMBIE)), 1.2f);
        }

        @Override public Identifier getTextureLocation(HeadsmanState state) { return SKIN; }
        @Override public HeadsmanState createRenderState() { return new HeadsmanState(); }

        @Override
        protected void scale(HeadsmanState state, PoseStack pose) {
            pose.scale(2.55f, 2.55f, 2.55f);
        }

        @Override
        public void extractRenderState(Executioner e, HeadsmanState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.action = e.action();
            s.age = e.actionAge(partial);
            s.yaw = e.getYRot(partial);
        }

        @Override
        public void submit(HeadsmanState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            warn(s, pose, collector);
        }

        /** What lies on the floor in front of him has to be seen with him out of sight. */
        @Override
        protected AABB getBoundingBoxForCulling(Executioner e, float partial) {
            return super.getBoundingBoxForCulling(e, partial).inflate(Executioner.CHOP_REACH);
        }
    }

    // ---- The shadow of his axe ----

    private static final Identifier AXE = FireMarkClient.skin("axe_shadow"), CUT = FireMarkClient.skin("rising_shadow"), SWEEP = FireMarkClient.skin("reap_shadow");
    private static final float LIFT = 0.05f;
    private static final int ARC = 24;

    /** Faint when he starts and black as it falls. */
    private static float near(float age, int warn) {
        float t = Math.clamp(age / warn, 0, 1);
        return Math.min(1, age / 3) * (0.5f + 0.5f * t * t);
    }

    private static void warn(HeadsmanState s, PoseStack pose, SubmitNodeCollector collector) {
        Vec3 f = Vec3.directionFromRotation(0, s.yaw);
        switch (s.action) {
            case Executioner.CHOP -> strip(pose, collector, AXE, f, (float) Executioner.CHOP_REACH, 1, near(s.age, Executioner.CHOP_WARN));
            case Executioner.RISING -> strip(pose, collector, CUT, f, (float) Executioner.RISING_REACH, 0.8f, near(s.age, Executioner.RISING_WARN));
            // Where it is stuck, the floor is split.
            case Executioner.STUCK -> strip(pose, collector, FireMarkClient.CRACK, f, (float) Executioner.CHOP_REACH, 1, Math.clamp((Executioner.STUCK_FOR - s.age) / 8, 0, 1));
            case Executioner.REAP -> {
                float alpha = near(s.age, Executioner.REAP_WARN), in = (float) Executioner.REAP_INSIDE, out = (float) Executioner.REAP_REACH;
                collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(SWEEP), (p, to) -> {
                    // From his right hand round to his left, as it swings.
                    for (int k = 0; k < ARC; k++) {
                        float u0 = (float) k / ARC, u1 = (k + 1f) / ARC;
                        Vec3 a = f.yRot((u0 - 0.5f) * Mth.PI), b = f.yRot((u1 - 0.5f) * Mth.PI);
                        FireMarkClient.corner(p, to, (float) a.x * out, LIFT, (float) a.z * out, u0, 0, alpha);
                        FireMarkClient.corner(p, to, (float) a.x * in, LIFT, (float) a.z * in, u0, 1, alpha);
                        FireMarkClient.corner(p, to, (float) b.x * in, LIFT, (float) b.z * in, u1, 1, alpha);
                        FireMarkClient.corner(p, to, (float) b.x * out, LIFT, (float) b.z * out, u1, 0, alpha);
                    }
                });
            }
            default -> {}
        }
    }

    private static void strip(PoseStack pose, SubmitNodeCollector collector, Identifier skin, Vec3 way, float length, float half, float alpha) {
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(skin), (p, out) -> FireMarkClient.strip(p, out, way, 0, length, half, LIFT, 0, 1, alpha));
    }

    // ---- The chains on the block ----

    static final class ShacklesState extends EntityRenderState {
        int taut;
        final boolean[] broken = new boolean[Shackles.LINKS];
        /** From the ring to whoever is held. */
        Vec3 to = new Vec3(0, 0, 1);
    }

    /** Four chains across the top of the block to whoever is pinned against it. The taut one strains, and is red: that is the one to strike. */
    static final class ShacklesRenderer extends EntityRenderer<Shackles, ShacklesState> {
        private final BailiffClient.Part link;

        ShacklesRenderer(EntityRendererProvider.Context context) {
            super(context);
            link = new BailiffClient.Part(context.bakeLayer(BailiffClient.LAYER).getChild("link"));
        }

        @Override public ShacklesState createRenderState() { return new ShacklesState(); }

        @Override
        public void extractRenderState(Shackles e, ShacklesState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.taut = e.taut();
            for (int k = 0; k < Shackles.LINKS; k++) s.broken[k] = e.broken(k);
            Player held = e.level().getNearestPlayer(e, 3);
            if (held != null) {
                Vec3 to = held.getPosition(partial).subtract(e.getPosition(partial)).multiply(1, 0, 1);
                if (to.lengthSqr() > 0.01) s.to = to.normalize();
            }
        }

        @Override
        public void submit(ShacklesState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            Vec3 side = new Vec3(s.to.z, 0, -s.to.x);
            for (int k = 0; k < Shackles.LINKS; k++) {
                double across = (k - 1.5) * 0.26;
                Vec3 ring = side.scale(across).add(s.to.scale(-0.4)).add(0, 0.05, 0), edge = side.scale(across * 1.15).add(s.to.scale(0.45)).add(0, 0.06, 0);
                link.hot = 0;
                if (s.broken[k]) {
                    chain(s, pose, collector, ring, ring.lerp(edge, 0.3));
                } else if (k == s.taut) {
                    float shake = Mth.sin(s.ageInTicks * 2.6f) * 0.02f;
                    link.hot = 0.65f + 0.35f * Mth.sin(s.ageInTicks * 0.8f);
                    chain(s, pose, collector, ring, side.scale(across * 1.3 + shake).add(s.to.scale(0.6)).add(0, 0.2 + shake, 0));
                } else {
                    chain(s, pose, collector, ring, edge);
                    chain(s, pose, collector, edge, side.scale(across * 1.3).add(s.to.scale(0.62)).add(0, -0.35, 0));
                }
            }
        }

        private void chain(ShacklesState s, PoseStack pose, SubmitNodeCollector collector, Vec3 from, Vec3 to) {
            BailiffClient.links(s, pose, collector, s.lightCoords, link, from, to);
        }
    }
}
