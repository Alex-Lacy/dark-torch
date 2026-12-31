package darktorch.garden.makeshift.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.MakeshiftGarden;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.client.pose.ActPose;
import darktorch.garden.makeshift.client.pose.ActPoses;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.client.pose.WalkPoses;
import darktorch.garden.makeshift.walk.Walk;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Draws a makeshift: the real blocks it wears, small, and its soot. How it is held comes from its walk's pose and then its act's, each a class
 * in {@code pose}: a new walk goes in {@code WalkPoses}, a new act in {@code ActPoses}, and neither needs anything here.
 */
public final class MakeshiftRenderer extends EntityRenderer<Makeshift, MakeshiftRenderer.State> {
    private static final float PIXEL = 1 / 16f;
    /** Its dots can be seen where there is hardly any light, and don't shine. */
    private static final int DIMMEST = 4;
    private static final float MITT = 3, TUCKED = 2;
    /** Blinks last this long, and come about this often. */
    private static final int BLINK = 4, OFTEN = 90;

    @EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
    static final class Events {
        @SubscribeEvent
        static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(MakeshiftGarden.MAKESHIFT.get(), MakeshiftRenderer::new);
        }
    }

    public static final class State extends EntityRenderState {
        final BlockModelRenderState[] blocks = {new BlockModelRenderState(), new BlockModelRenderState(), new BlockModelRenderState()};
        final boolean[] has = new boolean[3];
        final Body body = new Body();
        final Vector3f ride = new Vector3f();
        Mark mark = Mark.NONE;
        int dots;
        float yaw;
        boolean wet;
    }

    private final BlockModelResolver resolver;

    MakeshiftRenderer(EntityRendererProvider.Context context) {
        super(context);
        resolver = context.getBlockModelResolver();
        shadowRadius = 0.25f;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    /** A block that has shot out ahead is still part of it. */
    @Override
    protected AABB getBoundingBoxForCulling(Makeshift m, float partial) {
        return super.getBoundingBoxForCulling(m, partial).inflate(1);
    }

    @Override
    public void extractRenderState(Makeshift m, State s, float partial) {
        super.extractRenderState(m, s, partial);
        for (int i = 0; i < 3; i++) {
            BlockState b = m.block(i);
            s.has[i] = b != null && !(i == Makeshift.HEAD && m.headOut());
            if (s.has[i]) resolver.update(s.blocks[i], m.grey() ? Blocks.CONCRETE.lightGray().defaultBlockState() : b, EndermanRenderer.BLOCK_DISPLAY_CONTEXT);
            else s.blocks[i].clear();
        }
        s.dots = m.dots();
        s.mark = m.mark();
        s.yaw = Mth.rotLerp(partial, m.yBodyRotO, m.yBodyRot);
        s.wet = m.isInWaterOrRain();
        s.ride.set(m.ride());

        Body b = s.body;
        Walk walk = m.walk();
        b.stand();
        WalkPoses.of(m.family(Makeshift.FEET)).pose(b, m.stride.phase(partial), new WalkPose.Going(m.stride.going(partial), m.stride.air(partial), m.stride.landed(partial)));
        b.forward += m.stride.back(partial, walk);
        float look = Mth.wrapDegrees(Mth.rotLerp(partial, m.yHeadRotO, m.yHeadRot) - s.yaw);
        b.lookX = Math.clamp(-look / 40, -1, 1);
        b.lookY = Math.clamp(-m.getXRot(partial) / 30, -1, 1);
        float blink = (s.ageInTicks + m.getId() * 37) % OFTEN;
        b.shut = blink < BLINK ? Body.bump(blink / BLINK) : 0;
        ActPoses.always(b, m, partial);
        ActPose act = ActPoses.of(m.act());
        if (act != null) act.pose(b, m.into(partial), m);
        b.stack(s.has);
        // The whole of it is drawn that far on, so its shadow stays under it.
        float yaw = s.yaw * Mth.DEG_TO_RAD, on = b.forward * PIXEL;
        s.x -= Mth.sin(yaw) * on;
        s.z += Mth.cos(yaw) * on;
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector to, CameraRenderState camera) {
        super.submit(s, pose, to, camera);
        Body b = s.body;
        int light = s.lightCoords, soot = LightCoordsUtil.pack(Math.max(DIMMEST, LightCoordsUtil.block(light)), LightCoordsUtil.sky(light));
        pose.pushPose();
        pose.translate(s.ride.x, s.ride.y, s.ride.z);
        pose.rotate(Axis.YP.rotationDegrees(-s.yaw));
        pose.scale(PIXEL, PIXEL, PIXEL);
        if (b.tip != 0) {
            pose.translate(b.edge, 0, 0);
            pose.rotate(Axis.ZP.rotationDegrees(-b.tip));
            pose.translate(-b.edge, 0, 0);
        }
        if (b.turn != 0) pose.rotate(Axis.YP.rotationDegrees(b.turn));
        if (b.lean != 0) pose.rotate(Axis.XP.rotationDegrees(b.lean));
        if (b.pour != 0) stretch(pose, new Matrix4f().m12(b.pour));

        int top = -1, low = -1;
        for (int i = 0; i < 3; i++) {
            if (!s.has[i]) continue;
            if (low < 0) low = i;
            top = i;
            pose.pushPose();
            place(pose, b, i);
            float wide = Body.SIZE[i] * b.wide[i], tall = Body.SIZE[i] * b.tall[i];
            stretch(pose, new Matrix4f().scaling(wide, tall, wide));
            // A block with a front faces north, and it goes the way its face does.
            pose.rotate(Axis.YP.rotationDegrees(180));
            pose.translate(-0.5f, 0, -0.5f);
            s.blocks[i].submit(pose, to, light, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
        }

        if (low >= 0 && b.stub > 0.05f) {
            pose.pushPose();
            place(pose, b, low);
            for (int k = 0; k < 2; k++) {
                float x = k == 0 ? 1.6f : -1.6f, y = b.stubUp[k];
                Soot.nub(pose, to, soot, x - 1, y - b.stub, b.stubZ[k] - 1.2f, x + 1, y, b.stubZ[k] + 1.2f);
            }
            pose.popPose();
        }
        // Someone is home only where its head is.
        if (!s.has[Makeshift.HEAD] && top < 0) Soot.dots(pose, to, soot, s.dots, Body.SIZE[Body.HEAD], b, s.wet);
        if (s.has[Makeshift.HEAD]) {
            pose.pushPose();
            place(pose, b, Body.HEAD);
            stretch(pose, new Matrix4f().scaling(b.wide[Body.HEAD], b.tall[Body.HEAD], b.wide[Body.HEAD]));
            Soot.dots(pose, to, soot, s.dots, Body.SIZE[Body.HEAD], b, s.wet);
            Soot.mark(pose, to, soot, s.mark, Body.SIZE[Body.HEAD]);
            pose.popPose();
        }
        if (s.has[Makeshift.BELLY]) {
            pose.pushPose();
            place(pose, b, Body.BELLY);
            float half = Body.SIZE[Body.BELLY] * b.wide[Body.BELLY] / 2, mid = Body.SIZE[Body.BELLY] * b.tall[Body.BELLY] / 2;
            for (int k = 0; k < 2; k++) {
                // Tucked, only the back of it shows, low on the side of its belly.
                float side = k == 0 ? 1 : -1, out = b.mittOut[k], r = Mth.lerp(out, TUCKED, MITT) / 2;
                float x = Mth.lerp(out, side * (half - r + 0.6f), b.mittX[k]), y = Mth.lerp(out, mid - 0.8f, mid + b.mittY[k]), z = Mth.lerp(out, half - r - 0.8f, b.mittZ[k]);
                Soot.nub(pose, to, soot, x - r, y - r, z - r, x + r, y + r, z + r);
            }
            pose.popPose();
        }
        pose.popPose();
    }

    /**
     * Puts a block out of shape and keeps the light on it as it was. Its sides still face the way they did, and the game leaves a block's own
     * normals as long or short as the shape makes them, which would draw a squashed block nearly black.
     */
    private static void stretch(PoseStack pose, Matrix4f by) {
        Matrix3f lit = new Matrix3f(pose.last().normal());
        pose.mulPose(by);
        pose.last().normal().set(lit);
    }

    /** To the middle of a block's bottom, turned as it is. */
    private static void place(PoseStack pose, Body b, int i) {
        pose.translate(b.x[i], b.bottom[i], b.z[i]);
        if (b.turned[i] != 0) pose.rotate(Axis.YP.rotationDegrees(b.turned[i]));
        if (b.pitched[i] != 0) pose.rotate(Axis.XP.rotationDegrees(b.pitched[i]));
        if (b.rolled[i] != 0) pose.rotate(Axis.ZP.rotationDegrees(b.rolled[i]));
    }
}
