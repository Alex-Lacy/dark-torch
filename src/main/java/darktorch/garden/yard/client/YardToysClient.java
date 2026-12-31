package darktorch.garden.yard.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.Shaders;
import darktorch.client.YardChildAnimations;
import darktorch.client.YardHoopAnimations;
import darktorch.client.YardHoopModel;
import darktorch.garden.yard.Acts;
import darktorch.garden.yard.GateRing;
import darktorch.garden.yard.RollingHoop;
import darktorch.garden.yard.Scratch;
import darktorch.garden.yard.Toy;
import darktorch.garden.yard.YardToys;
import java.util.Locale;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** How the hoop and the rings on a gate's post are drawn. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class YardToysClient {
    private YardToysClient() {}

    private static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("garden_yard_hoop"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/garden_yard/hoop.png");
    /** Blocks it goes for each turn of its rim. */
    private static final float ONCE_ROUND = 0.8f * (float) Math.PI;

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, YardHoopModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(YardToys.HOOP.get(), Rolling::new);
        event.registerEntityRenderer(YardToys.RING.get(), Ring::new);
        event.registerEntityRenderer(YardToys.SCRATCH.get(), Scratched::new);
        event.registerEntityRenderer(YardToys.TOY.get(), Out::new);
        ActMoves.put(Acts.OTHERS, YardChildAnimations.RIDE);
    }

    static final class State extends LivingEntityRenderState {
        float yaw, rolled, fell, wide, age;
        boolean flat;
    }

    private static final class Body extends YardHoopModel {
        private final KeyframeAnimation roll, fall;

        Body(ModelPart root) {
            super(root);
            roll = YardHoopAnimations.ROLL.bake(root);
            fall = YardHoopAnimations.FALL.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            State s = (State) state;
            roll.apply((long) (s.rolled / ONCE_ROUND % 1 * YardHoopAnimations.ROLL.lengthInSeconds() * 1000), 1);
            if (s.flat) fall.apply((long) (s.fell * 50), 1);
        }
    }

    /** As creatures are drawn: a model's upside down, with the ground at 24. */
    private static void upright(PoseStack pose) {
        pose.scale(-1, -1, 1);
        pose.translate(0, -1.501f, 0);
    }

    private static final class Rolling extends EntityRenderer<RollingHoop, State> {
        private final Body model;

        Rolling(EntityRendererProvider.Context context) {
            super(context);
            model = new Body(context.bakeLayer(LAYER));
            shadowRadius = 0.25f;
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(RollingHoop h, State s, float partial) {
            super.extractRenderState(h, s, partial);
            // It turns off a wall at once, as it should.
            s.yaw = h.getYRot();
            s.rolled = h.rolled(partial);
            s.flat = h.flat();
            s.fell = h.fell(partial);
        }

        @Override
        public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            upright(pose);
            collector.submitModel(model, s, pose, SKIN, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }
    }

    static final class Flat extends EntityRenderState {
        Scratch.Of of = Scratch.Of.MARK;
        float yaw, shows;
    }

    /** Lying on the ground, just over it. A mark is a pale line across the way she came: needs Astra review. */
    private static final class Scratched extends EntityRenderer<Scratch, Flat> {
        private static final float OVER = 0.012f;

        Scratched(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public Flat createRenderState() {
            return new Flat();
        }

        @Override
        public void extractRenderState(Scratch e, Flat s, float partial) {
            super.extractRenderState(e, s, partial);
            s.of = e.of();
            s.yaw = e.getYRot();
            s.shows = e.shows(partial);
        }

        @Override
        public void submit(Flat s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            boolean mark = s.of == Scratch.Of.MARK;
            Identifier skin = mark ? Shaders.WHITE : DarkTorchMod.id("textures/block/garden_yard_draw_" + s.of.name().toLowerCase(Locale.ROOT) + ".png");
            float wide = mark ? 0.35f : 0.48f, deep = mark ? 0.035f : 0.48f;
            int colour = (int) (255 * s.shows) << 24 | (mark ? 0xE8E2D6 : 0xFFFFFF);
            pose.pushPose();
            pose.translate(0, OVER, 0);
            // South is away from her at no turn, and the top of the picture with it.
            pose.rotate(Axis.YP.rotationDegrees(-s.yaw));
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(skin), (p, vc) -> {
                corner(p, vc, wide, deep, 0, 0, colour, s.lightCoords);
                corner(p, vc, wide, -deep, 0, 1, colour, s.lightCoords);
                corner(p, vc, -wide, -deep, 1, 1, colour, s.lightCoords);
                corner(p, vc, -wide, deep, 1, 0, colour, s.lightCoords);
            });
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }

        private static void corner(PoseStack.Pose p, VertexConsumer vc, float x, float z, float u, float v, int colour, int light) {
            vc.addVertex(p, x, 0, z).setColor(colour).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
        }
    }

    static final class Held extends LivingEntityRenderState {
        Toy.What what = Toy.What.BOAT;
        float yaw, bob;
        final BlockModelRenderState flower = new BlockModelRenderState();
    }

    /** One thing of hers by itself: the very part of her own model that it is when she has it. */
    private static final class Only extends EntityModel<LivingEntityRenderState> {
        /** How far under its own middle the bottom of it is, in sixteenths. */
        private final float under;

        Only(ModelPart part) {
            super(part);
            part.setPos(0, 0, 0);
            part.setRotation(0, 0, 0);
            float[] low = {0};
            part.getExtentsForGui(new PoseStack(), v -> low[0] = Math.max(low[0], v.y()));
            under = low[0];
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {}
    }

    private static final class Out extends EntityRenderer<Toy, Held> {
        private static final Identifier CHILD = DarkTorchMod.id("textures/entity/garden_yard/child.png");
        private static final BlockDisplayContext CONTEXT = BlockDisplayContext.create();
        private final Only boat, snail;
        private final BlockModelResolver blocks;

        Out(EntityRendererProvider.Context context) {
            super(context);
            boat = new Only(context.bakeLayer(YardChildRenderer.LAYER).createPartLookup().apply("boat"));
            snail = new Only(context.bakeLayer(YardChildRenderer.LAYER).createPartLookup().apply("snail"));
            blocks = context.getBlockModelResolver();
        }

        @Override
        public Held createRenderState() {
            return new Held();
        }

        @Override
        public void extractRenderState(Toy t, Held s, float partial) {
            super.extractRenderState(t, s, partial);
            s.what = t.what();
            s.yaw = Mth.rotLerp(partial, t.yRotO, t.getYRot());
            s.bob = Mth.sin((t.tickCount + partial) * 0.15f);
            if (s.what == Toy.What.FLOWER) blocks.update(s.flower, t.kind(), CONTEXT);
            else s.flower.clear();
        }

        @Override
        public void submit(Held s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            if (s.what == Toy.What.FLOWER) {
                pose.translate(0, 0.03f * s.bob, 0);
                pose.scale(0.5f, 0.5f, 0.5f);
                pose.translate(-0.5f, 0, -0.5f);
                s.flower.submit(pose, collector, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            } else {
                Only it = s.what == Toy.What.BOAT ? boat : snail;
                if (it == boat) pose.translate(0, 0.02f * s.bob, 0);
                // Both are made going along x: the snail's horns are at that end, and so is the boat's prow.
                pose.rotate(Axis.YP.rotationDegrees(90 - s.yaw));
                pose.scale(-1, -1, 1);
                pose.translate(0, -it.under, 0);
                collector.submitModel(it, s, pose, CHILD, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            }
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }
    }

    /** The same hoop, small and flat. It drops onto the post. */
    private static final class Ring extends EntityRenderer<GateRing, State> {
        private static final float LANDS = 6, FROM = 0.7f;
        private final Body model;

        Ring(EntityRendererProvider.Context context) {
            super(context);
            model = new Body(context.bakeLayer(LAYER));
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(GateRing r, State s, float partial) {
            super.extractRenderState(r, s, partial);
            s.yaw = r.getYRot();
            s.wide = r.wide();
            s.age = r.tickCount + partial;
        }

        @Override
        public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            float up = Math.max(0, 1 - s.age / LANDS);
            pose.pushPose();
            pose.translate(0, FROM * up * up, 0);
            pose.rotate(Axis.YP.rotationDegrees(s.yaw));
            // On its side round the post, with its middle where the post is.
            pose.rotate(Axis.ZP.rotationDegrees(90));
            float k = s.wide / 0.8f;
            pose.scale(k, k, k);
            pose.translate(0, -0.4f, 0);
            upright(pose);
            collector.submitModel(model, s, pose, SKIN, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }
    }
}
