package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.CrucibleBlock;
import darktorch.abyss.MaidenBlock;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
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
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/** The parts of Gevurah's traps that move: the Maiden's two walls, and the pot that tips. Their models stand the right way up, y upwards. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class GevurahTraps {
    private GevurahTraps() {}

    private static final ModelLayerLocation WALL = new ModelLayerLocation(DarkTorchMod.id("maiden"), "main"), POT = new ModelLayerLocation(DarkTorchMod.id("crucible"), "main"), LAVA = new ModelLayerLocation(DarkTorchMod.id("crucible"), "lava");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(WALL, GevurahTraps::wall);
        event.registerLayerDefinition(POT, GevurahTraps::pot);
        event.registerLayerDefinition(LAVA, () -> {
            MeshDefinition mesh = new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("lava", CubeListBuilder.create().texOffs(0, 0).addBox(-20, 8, -20, 40, 1, 40), PartPose.ZERO);
            return LayerDefinition.create(mesh, 16, 16);
        });
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AbyssBlocks.MAIDEN_ENTITY.get(), c -> new Maiden(c.entityModelSet().bakeLayer(WALL)));
        event.registerBlockEntityRenderer(AbyssBlocks.CRUCIBLE_ENTITY.get(), c -> new Crucible(c.entityModelSet().bakeLayer(POT), c.entityModelSet().bakeLayer(LAVA)));
    }

    private static LayerDefinition wall() {
        MeshDefinition mesh = new MeshDefinition();
        CubeListBuilder all = CubeListBuilder.create().texOffs(0, 0).addBox(-24, 0, -4, 48, 48, 4);
        // The two walls' spikes pass between each other: this one's are off to its own left.
        for (int row = 0; row < 5; row++) for (int k = 0; k < 5; k++) all.texOffs(0, 52).addBox(-21 + k * 9 + (row & 1) * 4, 5 + row * 9, 0, 2, 2, 5);
        mesh.getRoot().addOrReplaceChild("wall", all, PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Hung by its middle, so that it turns about there. */
    private static LayerDefinition pot() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("pot", CubeListBuilder.create().texOffs(0, 0).addBox(-21, -14, -21, 42, 4, 42).texOffs(0, 48).addBox(-24, -12, -24, 48, 26, 4).texOffs(0, 48).addBox(-24, -12, 20, 48, 26, 4)
                .texOffs(104, 48).addBox(-24, -12, -20, 4, 26, 40).texOffs(104, 48).addBox(20, -12, -20, 4, 26, 40), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 128);
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/gevurah/" + name + ".png");
    }

    private static void draw(ModelPart part, String skin, PoseStack pose, SubmitNodeCollector collector, int light) {
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(skin(skin)), (p, out) -> {
            PoseStack own = new PoseStack();
            own.last().set(p);
            part.render(own, out, light, OverlayTexture.NO_OVERLAY);
        });
    }

    private static final class State extends BlockEntityRenderState {
        float since, turn, drop;
        boolean empty;
    }

    private record Maiden(ModelPart wall) implements BlockEntityRenderer<MaidenBlock.Jaws, State> {
        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(MaidenBlock.Jaws jaws, State state, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
            BlockEntityRenderer.super.extractRenderState(jaws, state, partial, camera, breaking);
            state.since = Math.clamp(jaws.getLevel().getGameTime() - jaws.since, 0, 1000) + partial;
            state.turn = jaws.getBlockState().getValue(MaidenBlock.AXIS) == Direction.Axis.X ? 0 : 90;
            state.lightCoords = LightCoordsUtil.getLightCoords(jaws.getLevel(), jaws.getBlockPos().above());
        }

        @Override
        public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            float t = state.since;
            if (t >= MaidenBlock.GONE) return;
            // Up out of the holes leaning back, then in with a snap. Afterwards they draw apart and sink.
            float up = Math.min(1, t / MaidenBlock.UP), in = Mth.clamp((t - MaidenBlock.UP) / (MaidenBlock.SHUT - MaidenBlock.UP), 0, 1), back = Mth.clamp((t - MaidenBlock.OPENS) / (MaidenBlock.GONE - MaidenBlock.OPENS), 0, 1);
            float high = up * (1 - Math.max(0, back * 2 - 1)), shut = in * in * (1 - Math.min(1, back * 2));
            for (int side = 0; side < 2; side++) {
                pose.pushPose();
                pose.translate(0.5, 1 - 3.02 * (1 - high), 0.5);
                pose.rotate(Axis.YP.rotationDegrees(state.turn + side * 180));
                pose.translate(0, 0, -Mth.lerp(shut, 1.3f, 0.3f));
                pose.rotate(Axis.XP.rotationDegrees(-16 * high * (1 - shut)));
                draw(wall, "maiden", pose, collector, state.lightCoords);
                pose.popPose();
            }
        }

        @Override
        public AABB getRenderBoundingBox(MaidenBlock.Jaws jaws) {
            return new AABB(jaws.getBlockPos()).inflate(2.5, 4, 2.5);
        }
    }

    private record Crucible(ModelPart pot, ModelPart lava) implements BlockEntityRenderer<CrucibleBlock.Pot, State> {
        /** How far over it goes, and where the middle of it and the beam are over the bottom of its block. */
        private static final float OVER = 118, MIDDLE = 0.95f, BEAM = 4;
        /** When it starts to run out over the lip, in ticks, and when the last of it has. */
        private static final float RUNS = 9, STOPS = 34;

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
            if (state.empty && state.since < STOPS) {
                var p = pot.getBlockPos().mutable();
                for (int k = 1; k < 14 && pot.getLevel().getBlockState(p.move(0, -1, 0)).getCollisionShape(pot.getLevel(), p).isEmpty(); k++) state.drop = k;
            }
        }

        @Override
        public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            float t = state.since, go = state.empty ? Math.min(1, t / CrucibleBlock.TIPS) : 0;
            // Once it's over it swings a little and settles.
            float over = OVER * go * go + (go < 1 ? 0 : 14 * (float) Math.sin((t - CrucibleBlock.TIPS) * 0.35) * (float) Math.exp(-(t - CrucibleBlock.TIPS) * 0.06));
            pose.pushPose();
            pose.translate(0.5, MIDDLE, 0.5);
            pose.rotate(Axis.YP.rotationDegrees(state.turn));
            for (int side = -1; side <= 1; side += 2) {
                float reach = 1.56f, rise = BEAM - MIDDLE;
                pose.pushPose();
                pose.translate(side * reach, 0, 0);
                pose.rotate(Axis.ZP.rotation(side * (float) Math.atan2(reach - 0.2, rise)));
                float length = (float) Math.hypot(reach - 0.2, rise);
                collector.submitCustomGeometry(pose, RenderTypes.entityCutout(skin("crucible")), (p, out) -> chain(p, out, length, state.lightCoords));
                pose.popPose();
            }
            if (state.drop > 0 && t > RUNS) {
                // Its foot gets to the floor as the spill does, and its head comes away from the pot at the end.
                float from = Math.min(0, 0.3f - Math.max(0, t - STOPS + 8) * state.drop / 8), to = -MIDDLE - state.drop * Math.min(1, (t - RUNS) / (CrucibleBlock.TIPS - RUNS));
                if (to < from) collector.submitCustomGeometry(pose, RenderTypes.entityCutout(skin("crucible_lava")), (p, out) -> stream(p, out, from, to, t));
            }
            pose.rotate(Axis.XP.rotationDegrees(over));
            draw(pot, "crucible", pose, collector, state.lightCoords);
            if (go < 1) draw(lava, "crucible_lava", pose, collector, LightCoordsUtil.FULL_BRIGHT);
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

        /** Links one after another, each turned a quarter from the last. */
        private static void chain(PoseStack.Pose p, com.mojang.blaze3d.vertex.VertexConsumer out, float length, int light) {
            for (float y = 0; y < length; y += 0.22f) {
                boolean flat = Math.round(y / 0.22f) % 2 == 0;
                for (int face = -1; face <= 1; face += 2) for (float[] c : new float[][] {{-0.09f, 0}, {0.09f, 0}, {0.09f, 0.28f}, {-0.09f, 0.28f}}) {
                    float w = c[0] * face;
                    out.addVertex(p, flat ? w : 0, Math.min(length, y + c[1]), flat ? 0 : w).setColor(-1).setUv(0.02f + c[0] * 0.05f, 0.42f + c[1] * 0.1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
                }
            }
        }

        @Override
        public AABB getRenderBoundingBox(CrucibleBlock.Pot pot) {
            return new AABB(pot.getBlockPos()).inflate(2, 4, 2);
        }
    }
}
