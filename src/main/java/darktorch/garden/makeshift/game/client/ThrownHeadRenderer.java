package darktorch.garden.makeshift.game.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.HeadSoot;
import darktorch.garden.makeshift.game.GameActs;
import darktorch.garden.makeshift.game.ThrownHead;
import darktorch.garden.makeshift.parts.GameParts;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/**
 * Draws a makeshift's head while it's off: the block, its dots wide open with joy, one tumble in the air and then its face to you, and a ring of
 * soot that closes on the place it will come down.
 */
public final class ThrownHeadRenderer extends EntityRenderer<ThrownHead, ThrownHeadRenderer.State> {
    private static final float PIXEL = 1 / 16f, SIZE = Body.SIZE[Body.HEAD];
    private static final int DIMMEST = 4;
    /** It has finished its tumble this long before it lands. */
    private static final int FACES = 6;
    /** Degrees a head that bends in the air tips over to the side it's going to, and how flat one that has stuck to something is. */
    private static final float TIPS = 24, SPLAT = 0.75f;
    /** The ring, in pixels: how wide it starts and ends, and how many dabs it is made of. */
    private static final float WIDE = 11, CLOSED = 3.5f;
    private static final int DABS = 10;

    @EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
    static final class Events {
        @SubscribeEvent
        static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(GameParts.HEAD.get(), ThrownHeadRenderer::new);
        }
    }

    public static final class State extends EntityRenderState {
        final BlockModelRenderState block = new BlockModelRenderState();
        Mark mark = Mark.NONE;
        int dots;
        float yaw, tumble, tips, squash = 1, shut, lookY, big = 1, closes;
        @Nullable Vec3 landing;
    }

    private final BlockModelResolver resolver;

    ThrownHeadRenderer(EntityRendererProvider.Context context) {
        super(context);
        resolver = context.getBlockModelResolver();
        shadowRadius = 0.26f;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    /** The place it's going to must be seen even when it can't be. */
    @Override
    protected AABB getBoundingBoxForCulling(ThrownHead h, float partial) {
        AABB box = super.getBoundingBoxForCulling(h, partial).inflate(0.5);
        return h.landing == null ? box : box.minmax(AABB.ofSize(h.landing, 1.5, 0.5, 1.5));
    }

    @Override
    public void extractRenderState(ThrownHead h, State s, float partial) {
        super.extractRenderState(h, s, partial);
        BlockState b = h.block();
        if (b == null) s.block.clear();
        else resolver.update(s.block, b, EndermanRenderer.BLOCK_DISPLAY_CONTEXT);
        s.dots = h.dots();
        s.mark = h.mark();
        s.yaw = Mth.rotLerp(partial, h.yRotO, h.getYRot());
        float t = h.flown + partial;
        int doing = h.doing();
        boolean up = doing == ThrownHead.FLYING;
        s.tumble = up || doing == ThrownHead.HOMING ? 360 * Body.smooth(Body.part(t, 0, Math.max(4, h.flight() - FACES))) : 0;
        s.squash = doing == ThrownHead.CAUGHT ? 1 - 0.3f * Body.bump(Body.part(s.ageInTicks % GameActs.CAUGHT, 0, GameActs.CAUGHT)) : doing == ThrownHead.STUCK ? SPLAT : 1;
        s.tips = up ? Math.signum(h.bends()) * (h.getDeltaMovement().dot(Vec3.directionFromRotation(0, s.yaw)) < 0 ? -TIPS : TIPS) * Body.part(t, 0, 4) : 0;
        s.big = up ? 1.12f : 1;
        // Lying there, it watches with its dots half shut, and blinks now and then.
        float blink = s.ageInTicks % 34;
        s.shut = doing == ThrownHead.LYING && !h.open() ? blink < 4 ? 1 : 0.45f : 0;
        s.lookY = up ? 0.6f : doing == ThrownHead.LOOSE ? 0.4f : 0;
        s.landing = up && h.landing != null ? h.landing.subtract(s.x, s.y, s.z) : null;
        s.closes = Body.part(t, 0, h.flight());
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector to, CameraRenderState camera) {
        super.submit(s, pose, to, camera);
        int light = s.lightCoords, soot = LightCoordsUtil.pack(Math.max(DIMMEST, LightCoordsUtil.block(light)), LightCoordsUtil.sky(light));
        if (s.landing != null) {
            pose.pushPose();
            pose.translate(s.landing.x, s.landing.y + 0.01, s.landing.z);
            pose.scale(PIXEL, PIXEL, PIXEL);
            float r = Mth.lerp(s.closes, WIDE, CLOSED);
            // First draft by Opus: needs Astra review
            for (int i = 0; i < DABS; i++) {
                float a = i * Mth.TWO_PI / DABS + s.closes, x = Mth.cos(a) * r, z = Mth.sin(a) * r;
                HeadSoot.nub(pose, to, soot, x - 0.7f, 0, z - 0.7f, x + 0.7f, 0.25f, z + 0.7f);
            }
            pose.popPose();
        }
        pose.pushPose();
        pose.scale(PIXEL, PIXEL, PIXEL);
        pose.rotate(Axis.YP.rotationDegrees(-s.yaw));
        if (s.tumble != 0) {
            pose.translate(0, SIZE / 2, 0);
            pose.rotate(Axis.XP.rotationDegrees(s.tumble));
            pose.translate(0, -SIZE / 2, 0);
        }
        if (s.tips != 0) {
            pose.translate(0, SIZE / 2, 0);
            pose.rotate(Axis.ZP.rotationDegrees(s.tips));
            pose.translate(0, -SIZE / 2, 0);
        }
        pose.pushPose();
        pose.scale(SIZE, SIZE * s.squash, SIZE);
        pose.rotate(Axis.YP.rotationDegrees(180));
        pose.translate(-0.5f, 0, -0.5f);
        s.block.submit(pose, to, light, OverlayTexture.NO_OVERLAY, s.outlineColor);
        pose.popPose();
        if (s.big != 1) {
            pose.translate(0, SIZE * 0.3f * (1 - s.big), 0);
            pose.scale(s.big, s.big, 1);
        }
        HeadSoot.face(pose, to, soot, s.dots, s.mark, s.shut, 0, s.lookY);
        pose.popPose();
    }
}
