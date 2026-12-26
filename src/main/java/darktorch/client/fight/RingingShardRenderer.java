package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.RingingShardModel;
import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import darktorch.fight.RingingShardBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The stones of the Watcher's Court. Each hangs still until it's by; then it trembles, and the gold in it brightens; and it swings when it's struck. */
final class RingingShardRenderer implements BlockEntityRenderer<RingingShardBlock.Hung, RingingShardRenderer.State> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("fight/ringing_shard"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/keter/ringing_shard.png"), GLOW = DarkTorchMod.id("textures/entity/keter/ringing_shard_glow.png");
    private final ModelPart root, chime;

    static final class State extends BlockEntityRenderState {
        float turn, swing, tremble, glow;
    }

    RingingShardRenderer(ModelPart root) {
        this.root = root;
        chime = root.getChild("chime");
    }

    static void register(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(FightMobs.RINGING_SHARD_ENTITY.get(), c -> new RingingShardRenderer(c.entityModelSet().bakeLayer(LAYER)));
    }

    static void layers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, RingingShardModel::createBodyLayer);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RingingShardBlock.Hung e, State s, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(e, s, partial, camera, breaking);
        var level = Minecraft.getInstance().level;
        float now = level.getGameTime() % 100000 + partial, since = Math.clamp((float) (level.getGameTime() - e.struck) + partial, 0, 1000);
        s.turn = e.getBlockState().getValue(RingingShardBlock.FACING).toYRot();
        // It dies away over five seconds or so.
        s.swing = 0.42f * Mth.sin(since * 0.33f) * (float) Math.exp(-since / 34);
        int is = 0;
        for (Prop p : level.getEntitiesOfClass(Prop.class, new AABB(e.getBlockPos()), p -> p.kind().equals("shard"))) is = p.state();
        s.tremble = is == 4 ? 0.1f * Mth.sin(now * 2.6f) : is == 3 ? 0.025f * Mth.sin(now * 2.6f) : 0;
        s.glow = Math.max(is == 1 ? 1 : is == 4 ? 0.75f + 0.25f * Mth.sin(now * 0.9f) : is == 3 ? 0.5f : is == 2 ? 0 : 0.22f, is == 0 ? 1 - since / 60 : 0);
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.rotate(Axis.YP.rotationDegrees(180 - s.turn));
        pose.scale(-1, -1, 1);
        pose.translate(0, -1.501f, 0);
        float swing = s.swing, tremble = s.tremble;
        int light = s.lightCoords, glow = (int) (255 * Mth.clamp(s.glow, 0, 1));
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(SKIN), (p, out) -> draw(p, out, swing, tremble, light, -1));
        if (glow > 0) collector.order(1).submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(GLOW), (p, out) -> draw(p, out, swing, tremble, 0xF000F0, glow << 24 | 0xFFFFFF));
        pose.popPose();
    }

    private void draw(PoseStack.Pose p, com.mojang.blaze3d.vertex.VertexConsumer out, float swing, float tremble, int light, int tint) {
        PoseStack own = new PoseStack();
        own.last().set(p);
        chime.xRot = swing;
        chime.yRot = tremble;
        root.render(own, out, light, OverlayTexture.NO_OVERLAY, tint);
    }

    /** It's taller than the one block it hangs over. */
    @Override
    public AABB getRenderBoundingBox(RingingShardBlock.Hung e) {
        return new AABB(e.getBlockPos()).inflate(1, 0, 1).expandTowards(0, 5, 0);
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
