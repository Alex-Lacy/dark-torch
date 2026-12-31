package darktorch.garden.yard.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.StoneChildAnimations;
import darktorch.client.StoneChildModel;
import darktorch.garden.yard.Guest;
import darktorch.garden.yard.Pennant;
import darktorch.garden.yard.YardToys;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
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

/** How a pennant's pole and the guest of honour are drawn. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class FieldDayClient {
    private FieldDayClient() {}

    private static final ModelLayerLocation GUEST = new ModelLayerLocation(DarkTorchMod.id("garden_yard_guest"), "main");

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GUEST, StoneChildModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(YardToys.PENNANT.get(), Pole::new);
        event.registerEntityRenderer(YardToys.GUEST.get(), Honoured::new);
    }

    static final class Flying extends EntityRenderState {
        int won, own;
        boolean ring;
        float yaw, age;
    }

    /** The pole, and the cloths down both sides of it, the first won at the top. Its looks need Astra review. */
    private static final class Pole extends EntityRenderer<Pennant, Flying> {
        private static final Identifier TOP = DarkTorchMod.id("textures/block/garden_yard_pole_top.png"), PLAIN = DarkTorchMod.id("textures/item/garden_yard_pennant.png");
        /** Blocks: where the top of the pole begins, and what {@link Pennant} says of the cloths. */
        private static final float TOPS = 2, THICK = Pennant.THICK, FIRST = Pennant.FIRST, DOWN = Pennant.DOWN, WIDE = Pennant.WIDE, HIGH = Pennant.HIGH;

        Pole(EntityRendererProvider.Context context) {
            super(context);
            shadowRadius = 0.15f;
        }

        @Override
        public Flying createRenderState() {
            return new Flying();
        }

        @Override
        public void extractRenderState(Pennant e, Flying s, float partial) {
            super.extractRenderState(e, s, partial);
            s.won = e.won();
            s.own = e.own();
            s.ring = e.ring();
            s.yaw = e.getYRot();
            s.age = e.tickCount + partial;
        }

        @Override
        public void submit(Flying s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(-s.yaw));
            int light = s.lightCoords;
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(TOP), (p, vc) -> {
                for (int y = 0; y < 4; y++) for (int side = 0; side < 4; side++) {
                    float nx = side == 0 ? 1 : side == 1 ? -1 : 0, nz = side == 2 ? 1 : side == 3 ? -1 : 0;
                    float x0 = nx * THICK - nz * THICK, z0 = nz * THICK + nx * THICK, x1 = nx * THICK + nz * THICK, z1 = nz * THICK - nx * THICK;
                    float low = y * TOPS / 4, high = low + TOPS / 4;
                    quad(p, vc, light, x0, high, z0, x1, low, z1, 7 / 16f, 0.5f, 9 / 16f, 1, nx, nz);
                }
                quad(p, vc, light, -0.5f, TOPS + 1, 0, 0.5f, TOPS, 0, 0, 0, 1, 1, 0, 1);
            });
            if (s.won == 0) cloth(pose, collector, s, PLAIN, 0, 1, 4 / 16f, 1 / 16f, 15 / 16f, 9 / 16f);
            for (int i = 0; i < Math.min(7, s.won); i++) hung(pose, collector, s, DarkTorchMod.id("textures/block/garden_yard_pennant_" + (i + 1) + ".png"), i, 0, 0, 13 / 16f, 11 / 16f);
            // The yard's own comes last. Its mark is to go on it.
            if (s.own > 0) hung(pose, collector, s, PLAIN, Math.min(7, s.won), 4 / 16f, 1 / 16f, 15 / 16f, 9 / 16f);
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }

        /** Where the nth of them goes: down the two sides, or round in a ring. */
        private static void hung(PoseStack pose, SubmitNodeCollector collector, Flying s, Identifier skin, int n, float u0, float v0, float u1, float v1) {
            if (!s.ring) {
                cloth(pose, collector, s, skin, n / 2, n % 2 == 0 ? 1 : -1, u0, v0, u1, v1);
                return;
            }
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(Pennant.round(n, true)));
            cloth(pose, collector, s, skin, 0, 1, u0, v0, u1, v1);
            pose.popPose();
        }

        private static void cloth(PoseStack pose, SubmitNodeCollector collector, Flying s, Identifier skin, int row, int side, float u0, float v0, float u1, float v1) {
            float top = FIRST - row * DOWN;
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(skin), (p, vc) -> {
                // In four strips, so that it can stir.
                for (int i = 0; i < 4; i++) {
                    float a = i / 4f, b = (i + 1) / 4f;
                    float za = stir(s, row, side, a), zb = stir(s, row, side, b);
                    quad(p, vc, s.lightCoords, side * (THICK + a * WIDE), top, za, side * (THICK + b * WIDE), top - HIGH, zb, Mth.lerp(a, u0, u1), v0, Mth.lerp(b, u0, u1), v1, 0, 1);
                }
            });
        }

        private static float stir(Flying s, int row, int side, float out) {
            return 0.06f * out * Mth.sin(s.age * 0.09f + row + side - out * 2.5f);
        }

        /** Upright, from one top corner to the other bottom one. */
        private static void quad(PoseStack.Pose p, VertexConsumer vc, int light, float x0, float top, float z0, float x1, float bottom, float z1, float u0, float v0, float u1, float v1, float nx, float nz) {
            corner(p, vc, light, x0, top, z0, u0, v0, nx, nz);
            corner(p, vc, light, x0, bottom, z0, u0, v1, nx, nz);
            corner(p, vc, light, x1, bottom, z1, u1, v1, nx, nz);
            corner(p, vc, light, x1, top, z1, u1, v0, nx, nz);
        }

        private static void corner(PoseStack.Pose p, VertexConsumer vc, int light, float x, float y, float z, float u, float v, float nx, float nz) {
            vc.addVertex(p, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, nx, 0, nz);
        }
    }

    static final class GuestState extends LivingEntityRenderState {
        Guest.Does does = Guest.Does.IDLE;
        float yaw, into;
    }

    private static final class Body extends StoneChildModel {
        private static final float BLENDS = 4;
        private final Map<Guest.Does, KeyframeAnimation> moves = new EnumMap<>(Guest.Does.class);

        Body(ModelPart root) {
            super(root);
            moves.put(Guest.Does.IDLE, StoneChildAnimations.IDLE.bake(root));
            moves.put(Guest.Does.GLAD, StoneChildAnimations.GLAD.bake(root));
            moves.put(Guest.Does.SIT, StoneChildAnimations.SIT.bake(root));
            moves.put(Guest.Does.POINT, darktorch.client.YardGuestAnimations.POINT.bake(root));
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            GuestState s = (GuestState) state;
            float now = Math.min(1, s.into / BLENDS);
            if (now < 1) moves.get(Guest.Does.IDLE).apply((long) (s.ageInTicks * 50), 1 - now);
            moves.get(s.does).apply((long) ((s.does == Guest.Does.IDLE ? s.ageInTicks : s.into) * 50), now);
        }
    }

    private static final class Honoured extends EntityRenderer<Guest, GuestState> {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/binah/stone_child.png");
        private final Body model;

        Honoured(EntityRendererProvider.Context context) {
            super(context);
            model = new Body(context.bakeLayer(GUEST));
            shadowRadius = 0.3f;
        }

        @Override
        public GuestState createRenderState() {
            return new GuestState();
        }

        @Override
        public void extractRenderState(Guest g, GuestState s, float partial) {
            super.extractRenderState(g, s, partial);
            s.does = g.does();
            s.yaw = g.getYRot();
            s.into = g.tickCount + partial - g.since();
        }

        @Override
        public void submit(GuestState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            pose.scale(-1, -1, 1);
            pose.translate(0, -1.501f, 0);
            collector.submitModel(model, s, pose, SKIN, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }
    }
}
