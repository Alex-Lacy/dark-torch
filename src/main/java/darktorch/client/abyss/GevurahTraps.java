package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.CrucibleBlock;
import darktorch.abyss.MaidenBlock;
import darktorch.client.CrucibleAnimations;
import darktorch.client.CrucibleModel;
import darktorch.client.MaidenAnimations;
import darktorch.client.MaidenModel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/** The parts of Gevurah's traps that move: the Maiden's two walls, and the pot that tips. Both were drawn by Astra. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class GevurahTraps {
    private GevurahTraps() {}

    private static final ModelLayerLocation WALLS = new ModelLayerLocation(DarkTorchMod.id("maiden"), "main"), POT = new ModelLayerLocation(DarkTorchMod.id("crucible"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(WALLS, MaidenModel::createBodyLayer);
        event.registerLayerDefinition(POT, CrucibleModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AbyssBlocks.MAIDEN_ENTITY.get(), c -> new Maiden(new Machine(c.entityModelSet().bakeLayer(WALLS), "maiden"), MaidenAnimations.SPRING));
        event.registerBlockEntityRenderer(AbyssBlocks.CRUCIBLE_ENTITY.get(), c -> new Crucible(new Machine(c.entityModelSet().bakeLayer(POT), "crucible"), CrucibleAnimations.HANG, CrucibleAnimations.TIP, CrucibleAnimations.EMPTY));
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/gevurah/" + name + ".png");
    }

    /** A model and its skins. It is posed when it's drawn, since many blocks share it. */
    private record Machine(ModelPart root, String name) {
        void draw(KeyframeAnimation move, long millis, PoseStack pose, SubmitNodeCollector collector, int light) {
            pose.scale(-1, -1, 1);
            pose.translate(0, -1.5, 0);
            for (boolean glow : new boolean[] {false, true})
                collector.order(glow ? 1 : 0).submitCustomGeometry(pose, glow ? RenderTypes.entityTranslucentEmissive(skin(name + "_glow")) : RenderTypes.entityCutout(skin(name)), (p, out) -> {
                    root.getAllParts().forEach(ModelPart::resetPose);
                    move.apply(millis, 1);
                    PoseStack own = new PoseStack();
                    own.last().set(p);
                    root.render(own, out, glow ? LightCoordsUtil.FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY);
                });
        }
    }

    private static final class State extends BlockEntityRenderState {
        float since, turn, drop;
        long clock;
        boolean empty;
    }

    private record Maiden(Machine walls, KeyframeAnimation spring) implements BlockEntityRenderer<MaidenBlock.Jaws, State> {
        Maiden(Machine walls, AnimationDefinition spring) {
            this(walls, spring.bake(walls.root));
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(MaidenBlock.Jaws jaws, State state, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
            BlockEntityRenderer.super.extractRenderState(jaws, state, partial, camera, breaking);
            state.since = Math.clamp(jaws.getLevel().getGameTime() - jaws.since, 0, 1000) + partial;
            state.turn = jaws.getBlockState().getValue(MaidenBlock.AXIS) == Direction.Axis.X ? 90 : 0;
            state.lightCoords = LightCoordsUtil.getLightCoords(jaws.getLevel(), jaws.getBlockPos().above());
        }

        @Override
        public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            if (state.since >= MaidenBlock.GONE) return;
            // SPRING was made to the block's own times: up at 4 ticks, shut at 7, letting go at 47 and gone by 59.
            pose.pushPose();
            pose.translate(0.5, 1, 0.5);
            pose.rotate(Axis.YP.rotationDegrees(state.turn));
            walls.draw(spring, (long) (state.since * 50), pose, collector, state.lightCoords);
            pose.popPose();
        }

        @Override
        public AABB getRenderBoundingBox(MaidenBlock.Jaws jaws) {
            return new AABB(jaws.getBlockPos()).inflate(2.5, 4, 2.5);
        }
    }

    private record Crucible(Machine pot, KeyframeAnimation hang, KeyframeAnimation tip, KeyframeAnimation empty) implements BlockEntityRenderer<CrucibleBlock.Pot, State> {
        /** Where the axle it turns on is, over the bottom of its block. */
        private static final float MIDDLE = 0.94f;
        /** When it starts to run out over the lip, in ticks, and when the last of it has. */
        private static final float RUNS = 9, STOPS = 34;

        Crucible(Machine pot, AnimationDefinition hang, AnimationDefinition tip, AnimationDefinition empty) {
            this(pot, hang.bake(pot.root), tip.bake(pot.root), empty.bake(pot.root));
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(CrucibleBlock.Pot pot, State state, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
            BlockEntityRenderer.super.extractRenderState(pot, state, partial, camera, breaking);
            state.since = Math.clamp(pot.getLevel().getGameTime() - pot.since, 0, 1000) + partial;
            state.turn = -pot.getBlockState().getValue(CrucibleBlock.FACING).toYRot();
            state.empty = pot.getBlockState().getValue(CrucibleBlock.EMPTY);
            state.drop = 0;
            state.clock = (pot.getLevel().getGameTime() % 24000 + Math.floorMod(pot.getBlockPos().hashCode(), 600)) * 50 + (long) (partial * 50);
            if (state.empty && state.since < STOPS) {
                var p = pot.getBlockPos().mutable();
                for (int k = 1; k < 14 && pot.getLevel().getBlockState(p.move(0, -1, 0)).getCollisionShape(pot.getLevel(), p).isEmpty(); k++) state.drop = k;
            }
        }

        @Override
        public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            float t = state.since;
            pose.pushPose();
            pose.translate(0.5, 0, 0.5);
            pose.rotate(Axis.YP.rotationDegrees(state.turn));
            pose.pushPose();
            pose.translate(0, MIDDLE, 0);
            if (state.drop > 0 && t > RUNS) {
                // Its foot gets to the floor as the spill does, and its head comes away from the pot at the end.
                float from = Math.min(0, 0.3f - Math.max(0, t - STOPS + 8) * state.drop / 8), to = -MIDDLE - state.drop * Math.min(1, (t - RUNS) / (CrucibleBlock.TIPS - RUNS));
                if (to < from) collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(skin("crucible_lava")), (p, out) -> stream(p, out, from, to, t));
            }
            pose.popPose();
            // It was made to tip towards its own front.
            pose.rotate(Axis.YP.rotationDegrees(180));
            long now = (long) (t * 50), tips = (long) (CrucibleAnimations.TIP.lengthInSeconds() * 1000);
            pot.draw(!state.empty ? hang : now < tips ? tip : empty, !state.empty ? state.clock : now < tips ? now : now - tips, pose, collector, state.lightCoords);
            pose.popPose();
        }

        /** What's coming down, wider across the lip than it's deep. */
        private static void stream(PoseStack.Pose p, com.mojang.blaze3d.vertex.VertexConsumer out, float from, float to, float t) {
            float w = 0.95f, near = 0.55f, far = 1.25f, run = t * 0.11f;
            float[][] round = {{-w, near}, {w, near}, {w, far}, {-w, far}};
            for (int k = 0; k < 4; k++) {
                float[] a = round[k], b = round[(k + 1) % 4];
                float wide = Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]);
                // In lengths of a block, so that the picture runs with it and never stretches.
                for (float y = from; y > to; y -= 1) {
                    float low = Math.max(to, y - 1), v = -y - run - (float) Math.floor(-y - run), deep = y - low;
                    for (int side = 0; side < 2; side++) for (int c = 0; c < 4; c++) {
                        int q = side == 0 ? c : 3 - c;
                        boolean end = q == 1 || q == 2, down = q > 1;
                        float[] at = end ? b : a;
                        out.addVertex(p, at[0], down ? low : y, at[1]).setColor(-1).setUv(end ? wide : 0, v + (down ? deep : 0)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(p, 0, 1, 0);
                    }
                }
            }
        }

        @Override
        public AABB getRenderBoundingBox(CrucibleBlock.Pot pot) {
            return new AABB(pot.getBlockPos()).inflate(3, 5, 3);
        }
    }
}
