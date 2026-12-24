package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.LotusHeartBlock;
import darktorch.abyss.mob.ChesedBeasts;
import java.util.Random;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.FrogRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.FrogRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/** Chesed's animals, and the petals over its lotus pools. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ChesedLife {
    private ChesedLife() {}

    private static final ModelLayerLocation HERON = new ModelLayerLocation(DarkTorchMod.id("heron"), "main"), JELLY = new ModelLayerLocation(DarkTorchMod.id("rain_jelly"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HERON, HeronModel::create);
        event.registerLayerDefinition(JELLY, JellyModel::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ChesedBeasts.FROG.get(), Dew::new);
        event.registerEntityRenderer(ChesedBeasts.HERON.get(), Wader::new);
        event.registerEntityRenderer(ChesedBeasts.JELLY.get(), Bell::new);
        event.registerBlockEntityRenderer(AbyssBlocks.LOTUS_HEART_ENTITY.get(), c -> new Petals());
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/chesed/" + name + ".png");
    }

    /** What a bolt leaves on any of them. */
    private static void crackle(ChesedBeastState state, PoseStack pose, SubmitNodeCollector collector, double high, double wide) {
        if (!state.charged) return;
        collector.submitCustomGeometry(pose, AbyssSky.GLOW, (p, out) -> {
            Random r = new Random(state.seed);
            Vec3 toCamera = state.camera;
            for (int k = 0; k < 5; k++) {
                Vec3 was = new Vec3((r.nextDouble() - 0.5) * wide, r.nextDouble() * high, (r.nextDouble() - 0.5) * wide);
                for (int i = 0; i < 3; i++) {
                    Vec3 at = was.add((r.nextDouble() - 0.5) * wide * 0.8, (r.nextDouble() - 0.5) * high * 0.5, (r.nextDouble() - 0.5) * wide * 0.8);
                    arc(p, out, was, at, toCamera, 0.012, 230, 244, 255, 0.95f);
                    arc(p, out, was, at, toCamera, 0.05, 100, 150, 255, 0.4f);
                    was = at;
                }
            }
        });
    }

    /** A ribbon between two points that faces the camera, wherever that is. */
    private static void arc(PoseStack.Pose pose, com.mojang.blaze3d.vertex.VertexConsumer out, Vec3 a, Vec3 b, Vec3 camera, double wide, int red, int green, int blue, float alpha) {
        Vec3 side = b.subtract(a).cross(a.subtract(camera)).normalize().scale(wide);
        AbyssSky.vertex(pose, out, a.x - side.x, a.y - side.y, a.z - side.z, red, green, blue, alpha);
        AbyssSky.vertex(pose, out, b.x - side.x, b.y - side.y, b.z - side.z, red, green, blue, alpha);
        AbyssSky.vertex(pose, out, b.x + side.x, b.y + side.y, b.z + side.z, red, green, blue, alpha);
        AbyssSky.vertex(pose, out, a.x + side.x, a.y + side.y, a.z + side.z, red, green, blue, alpha);
    }

    private static final class ChesedBeastState extends LivingEntityRenderState {
        boolean flying, charged;
        long seed;
        Vec3 camera = Vec3.ZERO;
    }

    // ---- The frog ----

    private static final class Dew extends FrogRenderer {
        Dew(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public Identifier getTextureLocation(FrogRenderState state) {
            return skin("dew_frog");
        }
    }

    // ---- The heron ----

    /** All legs and neck. The wings lie along its back until it goes, and then they're wider than it is tall. */
    private static final class HeronModel extends EntityModel<LivingEntityRenderState> {
        private final ModelPart body, neck, head;
        private final ModelPart[] legs = new ModelPart[2], wings = new ModelPart[2], folded = new ModelPart[2];

        HeronModel(ModelPart root) {
            super(root);
            body = root.getChild("body");
            neck = body.getChild("neck");
            head = neck.getChild("head");
            for (int k = 0; k < 2; k++) {
                legs[k] = root.getChild("leg" + k);
                wings[k] = body.getChild("wing" + k);
                folded[k] = body.getChild("folded" + k);
            }
        }

        static LayerDefinition create() {
            MeshDefinition mesh = new MeshDefinition();
            var body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2, -2.5f, -5, 4, 5, 11), PartPose.offset(0, 9, 0));
            var neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 16).addBox(-1, -10, -1, 2, 10, 2), PartPose.offset(0, -1, -4.5f));
            neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(8, 16).addBox(-1.5f, -2.5f, -3, 3, 3, 4).texOffs(24, 16).addBox(-0.5f, -1.2f, -9, 1, 1, 6), PartPose.offset(0, -10, 0));
            for (int k = 0; k < 2; k++) {
                int side = k == 0 ? 1 : -1;
                mesh.getRoot().addOrReplaceChild("leg" + k, CubeListBuilder.create().texOffs(38, 16).addBox(-0.5f, 0, -0.5f, 1, 13, 1).texOffs(38, 16).addBox(-1.5f, 12.5f, -2.5f, 3, 0.5f, 3), PartPose.offset(side * 1.2f, 11, 1));
                body.addOrReplaceChild("wing" + k, CubeListBuilder.create().texOffs(0, 32).mirror(k == 1).addBox(k == 0 ? 0 : -16, -0.5f, -3, 16, 1, 9), PartPose.offset(side * 1.8f, -2, -2));
                body.addOrReplaceChild("folded" + k, CubeListBuilder.create().texOffs(0, 48).addBox(-0.5f, 0, -1, 1, 4, 11), PartPose.offset(side * 2.2f, -2.8f, -2.5f));
            }
            return LayerDefinition.create(mesh, 64, 64);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            boolean flying = state instanceof ChesedBeastState s && s.flying;
            float t = state.ageInTicks;
            for (int k = 0; k < 2; k++) {
                int side = k == 0 ? 1 : -1;
                wings[k].visible = flying;
                folded[k].visible = !flying;
                wings[k].zRot = -side * (0.15f + Mth.sin(t * 0.55f) * 0.75f);
                legs[k].xRot = flying ? 1.4f : Mth.sin(state.walkAnimationPos * 0.7f + k * Mth.PI) * 0.8f * Math.min(1, state.walkAnimationSpeed);
            }
            if (flying) {
                body.xRot = 0.05f;
                neck.xRot = 0.85f;
                head.xRot = -0.85f;
                return;
            }
            // Now and then it leans down and has a look at the water.
            float look = Math.max(0, Mth.sin(t * 0.013f + 2) - 0.86f) * 7;
            body.xRot = -0.35f + look * 0.3f;
            neck.xRot = 0.25f + look * 1.1f;
            head.xRot = 0.1f + state.xRot * Mth.DEG_TO_RAD * 0.4f;
            head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.7f;
        }
    }

    private static final class Wader extends MobRenderer<ChesedBeasts.Heron, LivingEntityRenderState, HeronModel> {
        Wader(EntityRendererProvider.Context context) {
            super(context, new HeronModel(context.bakeLayer(HERON)), 0.35f);
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new ChesedBeastState();
        }

        @Override
        public void extractRenderState(ChesedBeasts.Heron e, LivingEntityRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            remember((ChesedBeastState) state, e.charged(), e.getId(), e.tickCount);
            ((ChesedBeastState) state).flying = e.flying();
        }

        @Override
        public void submit(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(state, pose, collector, camera);
            ((ChesedBeastState) state).camera = camera.pos.subtract(state.x, state.y, state.z);
            crackle((ChesedBeastState) state, pose, collector, 1.7, 0.9);
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("heron");
        }
    }

    private static void remember(ChesedBeastState state, boolean charged, int id, int ticks) {
        state.charged = charged;
        state.seed = id * 7919L + ticks / 2;
    }

    // ---- The jelly ----

    private static final class JellyModel extends EntityModel<LivingEntityRenderState> {
        private final ModelPart bell, skirt;
        private final ModelPart[] threads = new ModelPart[4];

        JellyModel(ModelPart root) {
            super(root, RenderTypes::entityTranslucent);
            bell = root.getChild("bell");
            skirt = root.getChild("skirt");
            for (int k = 0; k < 4; k++) threads[k] = root.getChild("threads" + k);
        }

        static LayerDefinition create() {
            MeshDefinition mesh = new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("bell", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5f, -4, -4.5f, 9, 4, 9).texOffs(0, 0).addBox(-3, -6, -3, 6, 2, 6), PartPose.offset(0, 17, 0));
            mesh.getRoot().addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 0).addBox(-6, 0, -6, 12, 2, 12), PartPose.offset(0, 17, 0));
            for (int k = 0; k < 4; k++) mesh.getRoot().addOrReplaceChild("threads" + k, CubeListBuilder.create().texOffs(k * 9, 18).addBox(-4, 0, 0, 8, 13, 0), PartPose.offsetAndRotation(k == 0 ? 3 : k == 1 ? -3 : 0, 19, k == 2 ? 3 : k == 3 ? -3 : 0, 0, k < 2 ? Mth.HALF_PI : 0, 0));
            return LayerDefinition.create(mesh, 64, 32);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            // The bell shuts quickly and opens slowly, and everything under it trails.
            float beat = Mth.sin(state.ageInTicks * 0.09f), shut = Math.max(0, beat);
            bell.xScale = bell.zScale = 1 - shut * 0.12f;
            bell.yScale = 1 + shut * 0.18f;
            skirt.xScale = skirt.zScale = 1.05f - shut * 0.3f;
            boolean live = state instanceof ChesedBeastState s && s.charged;
            for (int k = 0; k < 4; k++) {
                threads[k].xRot = Mth.sin(state.ageInTicks * 0.06f + k * 1.7f) * 0.16f;
                threads[k].yScale = live ? 3.6f : 1 + shut * 0.15f;
            }
        }
    }

    private static final class Bell extends MobRenderer<ChesedBeasts.RainJelly, LivingEntityRenderState, JellyModel> {
        Bell(EntityRendererProvider.Context context) {
            super(context, new JellyModel(context.bakeLayer(JELLY)), 0);
            addLayer(new RenderLayer<>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                    if (!state.isInvisible) collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(skin("rain_jelly_glow")), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            });
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new ChesedBeastState();
        }

        @Override
        public void extractRenderState(ChesedBeasts.RainJelly e, LivingEntityRenderState state, float partial) {
            super.extractRenderState(e, state, partial);
            remember((ChesedBeastState) state, e.charged(), e.getId(), e.tickCount);
        }

        @Override
        public void submit(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(state, pose, collector, camera);
            ((ChesedBeastState) state).camera = camera.pos.subtract(state.x, state.y, state.z);
            pose.pushPose();
            pose.translate(0, -2.4, 0);
            ((ChesedBeastState) state).camera = ((ChesedBeastState) state).camera.add(0, 2.4, 0);
            crackle((ChesedBeastState) state, pose, collector, 2.9, 0.6);
            pose.popPose();
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin("rain_jelly");
        }
    }

    // ---- Petals going the wrong way ----

    private static final class PetalState extends BlockEntityRenderState {
        double time;
        long seed;
        Vec3 camera = Vec3.ZERO;
    }

    private static final class Petals implements BlockEntityRenderer<LotusHeartBlock.Heart, PetalState> {
        private static final int MANY = 34;
        private static final double HIGH = 6;

        @Override
        public PetalState createRenderState() {
            return new PetalState();
        }

        @Override
        public void extractRenderState(LotusHeartBlock.Heart heart, PetalState state, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
            BlockEntityRenderer.super.extractRenderState(heart, state, partial, camera, breaking);
            state.time = heart.getLevel().getGameTime() % 1_000_000 + partial;
            state.seed = heart.getBlockPos().asLong();
            state.camera = camera.subtract(Vec3.atLowerCornerOf(heart.getBlockPos()));
        }

        @Override
        public void submit(PetalState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            collector.submitCustomGeometry(pose, AbyssSky.GLOW, (p, out) -> {
                Random r = new Random(state.seed);
                for (int k = 0; k < MANY; k++) {
                    double a = r.nextDouble() * Math.PI * 2, d = Math.sqrt(r.nextDouble()) * 3.4, up = (state.time * (0.0022 + r.nextDouble() * 0.0016) + r.nextDouble()) % 1, own = r.nextDouble() * 6.28;
                    double turn = a + up * 1.6;
                    Vec3 at = new Vec3(0.5 + Math.cos(turn) * d, 2.1 + up * HIGH, 0.5 + Math.sin(turn) * d);
                    // Each one turns over as it goes, so it's a flake and then an edge.
                    double spin = state.time * 0.05 + own;
                    Vec3 u = new Vec3(Math.cos(spin), Math.sin(spin * 0.7) * 0.6, Math.sin(spin)).normalize().scale(0.11), w = u.cross(new Vec3(Math.sin(own), 1, Math.cos(own))).normalize().scale(0.065);
                    float alpha = (float) (Math.sin(up * Math.PI) * 0.9);
                    int shade = r.nextInt(40);
                    AbyssSky.vertex(p, out, at.x - u.x, at.y - u.y, at.z - u.z, 120 + shade, 168 + shade, 250, alpha);
                    AbyssSky.vertex(p, out, at.x + w.x, at.y + w.y, at.z + w.z, 90 + shade, 130 + shade, 236, alpha);
                    AbyssSky.vertex(p, out, at.x + u.x, at.y + u.y, at.z + u.z, 190 + shade, 214 + shade, 255, alpha);
                    AbyssSky.vertex(p, out, at.x - w.x, at.y - w.y, at.z - w.z, 90 + shade, 130 + shade, 236, alpha);
                }
            });
        }

        @Override
        public AABB getRenderBoundingBox(LotusHeartBlock.Heart heart) {
            return new AABB(heart.getBlockPos()).inflate(4, 0, 4).expandTowards(0, HIGH + 2, 0);
        }
    }
}
