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
import darktorch.garden.yard.Part;
import darktorch.garden.yard.Poses;
import darktorch.garden.yard.RollingHoop;
import darktorch.garden.yard.Scratch;
import darktorch.garden.yard.Toy;
import darktorch.garden.yard.YardToys;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.animation.AnimationDefinition;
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
        // Its own movement if she has one by that name, and if not the nearest there is to it.
        moves(Poses.SKIP, "SKIP", YardChildAnimations.HOP);
        moves(Poses.SNATCH, "SNATCH", YardChildAnimations.CLAP);
        moves(Poses.SKIM, "SKIM", YardChildAnimations.ROLL);
        moves(Poses.COPY, "COPY", YardChildAnimations.GLAD);
        moves(Poses.KING, "KING", YardChildAnimations.CHEER);
        moves(Poses.STATUE, "STATUE", YardChildAnimations.WOBBLE);
        moves(Poses.THROW, "THROW", YardChildAnimations.ROLL);
        moves(Poses.SLEEPWALK, "SLEEPWALK", YardChildAnimations.HOLD);
        moves(Poses.KNEAD, "KNEAD", YardChildAnimations.PAT);
        moves(Poses.POUR, "POUR", YardChildAnimations.REACH);
        moves(Poses.PEER, "PEER", YardChildAnimations.FEEL);
        moves(Poses.STRIKE, "STRIKE", YardChildAnimations.PAT);
        moves(Poses.STAMP_LEFT, "STAMP_LEFT", YardChildAnimations.HOP);
        moves(Poses.STAMP_RIGHT, "STAMP_RIGHT", YardChildAnimations.HOP);
        moves(Poses.RING, "RING", YardChildAnimations.CHEER);
        moves(Poses.WAVE_LEFT, "WAVE_LEFT", YardChildAnimations.WAVE);
        ActMoves.put(Poses.FLOP, YardChildAnimations.FLOP);
        ActMoves.put(Poses.FLOPPED, YardChildAnimations.FLOPPED);
        moves(Poses.NOD, "NOD", YardChildAnimations.SHAKE);
        moves(Poses.PAT_SAND, "PAT_SAND", YardChildAnimations.PAT);
    }

    private static void moves(int act, String name, AnimationDefinition nearest) {
        try {
            ActMoves.put(act, (AnimationDefinition) YardChildAnimations.class.getField(name).get(null));
        } catch (ReflectiveOperationException e) {
            ActMoves.put(act, nearest);
        }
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
            if (s.of == Scratch.Of.PRINT) {
                prints(s, pose, collector);
                super.submit(s, pose, collector, camera);
                return;
            }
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

        /** Two feet, side by side, as white as ash. */
        private static void prints(Flat s, PoseStack pose, SubmitNodeCollector collector) {
            int colour = (int) (230 * s.shows) << 24 | 0xF2F0EA;
            pose.pushPose();
            pose.translate(0, OVER, 0);
            pose.rotate(Axis.YP.rotationDegrees(-s.yaw));
            for (int side = -1; side <= 1; side += 2) {
                float x = 0.11f * side;
                collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(Shaders.WHITE), (p, vc) -> {
                    corner(p, vc, x + 0.07f, 0.12f, 0, 0, colour, s.lightCoords);
                    corner(p, vc, x + 0.07f, -0.12f, 0, 1, colour, s.lightCoords);
                    corner(p, vc, x - 0.07f, -0.12f, 1, 1, colour, s.lightCoords);
                    corner(p, vc, x - 0.07f, 0.12f, 1, 0, colour, s.lightCoords);
                });
            }
            pose.popPose();
        }

        private static void corner(PoseStack.Pose p, VertexConsumer vc, float x, float z, float u, float v, int colour, int light) {
            vc.addVertex(p, x, 0, z).setColor(colour).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
        }
    }

    static final class Held extends LivingEntityRenderState {
        Toy.What what = Toy.What.BOAT;
        Part part = Part.BOAT;
        float yaw, bob;
        final BlockModelRenderState flower = new BlockModelRenderState();
    }

    /** One thing of hers by itself: the very part of her own model that it is when she has it. */
    private static final class Only extends EntityModel<LivingEntityRenderState> {
        /** How far under its own middle the bottom of it is, in sixteenths. */
        private final float under;

        Only(ModelPart part, boolean flat) {
            super(part);
            part.setPos(0, 0, 0);
            part.setRotation(flat ? Mth.HALF_PI : 0, 0, 0);
            float[] low = {0};
            part.getExtentsForGui(new PoseStack(), v -> low[0] = Math.max(low[0], v.y()));
            under = low[0];
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {}
    }

    private static final class Out extends EntityRenderer<Toy, Held> {
        private static final Identifier CHILD = DarkTorchMod.id("textures/entity/garden_yard/child.png");
        private static final Identifier PENNANT = DarkTorchMod.id("textures/item/garden_yard_pennant.png");
        private static final BlockDisplayContext CONTEXT = BlockDisplayContext.create();
        private final Map<Part, Only> parts = new EnumMap<>(Part.class);
        private final BlockModelResolver blocks;

        Out(EntityRendererProvider.Context context) {
            super(context);
            Function<String, ModelPart> named = context.bakeLayer(YardChildRenderer.LAYER).createPartLookup();
            for (Part p : Part.values()) {
                // A hoop's under another name when it's in her mitten, and lies flat when it isn't.
                ModelPart it = named.apply(p == Part.HOOP ? "hoop_held" : p.id());
                if (it != null) parts.put(p, new Only(it, p == Part.HOOP));
            }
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
            s.part = s.what == Toy.What.SNAIL ? Part.SNAIL : s.what == Toy.What.PART ? t.part() : Part.BOAT;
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
            } else if (s.what == Toy.What.PENNANT) {
                // Both sides of it, a head above hers, the way she's going.
                pose.rotate(Axis.YP.rotationDegrees(90 - s.yaw));
                collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(PENNANT), (p, vc) -> {
                    for (float[] c : new float[][] {{-0.45f, 0.9f, 0, 0}, {-0.45f, 0, 0, 1}, {0.45f, 0, 1, 1}, {0.45f, 0.9f, 1, 0}})
                        vc.addVertex(p, c[0], c[1], 0).setColor(-1).setUv(c[2], c[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(s.lightCoords).setNormal(p, 0, 0, 1);
                });
            } else if (parts.get(s.part) instanceof Only it) {
                if (s.part == Part.BOAT) pose.translate(0, 0.02f * s.bob, 0);
                // They're made going along x: the snail's horns are at that end, and so is the boat's prow.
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
