package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.fight.Lame;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/** How somebody lame looks: they hop (HumanoidModelMixin sees to that), and where the leg was, what's left of it is cut like one of her apples. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class OneLeg {
    private OneLeg() {}

    public static final ContextKey<Boolean> GONE = new ContextKey<>(DarkTorchMod.id("one_leg"));

    @SubscribeEvent
    public static void states(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends net.minecraft.world.entity.Avatar & net.minecraft.client.entity.ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
                state.setRenderData(GONE, avatar instanceof Player p && Lame.is(p));
            }
        });
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            net.minecraft.client.renderer.entity.player.AvatarRenderer<net.minecraft.client.player.AbstractClientPlayer> player = event.getPlayerRenderer(skin);
            if (player != null) player.addLayer(new Stump(player));
        }
    }

    /** A hand's breadth of thigh in their own skin, longer behind than before, so that the cut shows: a gold peel, pale flesh, and five pips in a star. */
    private static final class Stump extends RenderLayer<AvatarRenderState, PlayerModel> {
        private static final Identifier CUT = DarkTorchMod.id("textures/entity/fight/apple_cut.png");
        /** Where the cut meets the front of the leg and the back of it, in pixels down from the hip. */
        private static final float FORE = 3.5f, BACK = 7.5f, HALF = 2;

        private Stump(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState s, float yRot, float xRot) {
            if (s.isInvisible || !Boolean.TRUE.equals(s.getRenderData(GONE))) return;
            int over = LivingEntityRenderer.getOverlayCoords(s, 0);
            pose.pushPose();
            getParentModel().leftLeg.translateAndRotate(pose);
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(s.skin.body().texturePath()), (at, out) -> {
                thigh(at, out, 0, 48, HALF, light, over);
                if (s.showLeftPants) thigh(at, out, -16, 48, HALF + 0.25f, light, over);
            });
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(CUT), (at, out) -> cut(at, out, light, over));
            pose.popPose();
        }

        /** The top of the leg from a skin, whose own corner of it is at u + 16, v. */
        private static void thigh(PoseStack.Pose at, VertexConsumer out, int u, int v, float w, int light, int over) {
            float t = v + 4, a = u + 16, z = -w;
            // Its front, its back, and its two sides, which are the shape of the cut.
            quad(at, out, light, over, 64, 0, 0, -1, -w, 0, z, a + 4, t, w, 0, z, a + 8, t, w, FORE, z, a + 8, t + FORE, -w, FORE, z, a + 4, t + FORE);
            quad(at, out, light, over, 64, 0, 0, 1, w, 0, w, a + 12, t, -w, 0, w, a + 16, t, -w, BACK, w, a + 16, t + BACK, w, BACK, w, a + 12, t + BACK);
            quad(at, out, light, over, 64, -1, 0, 0, -w, 0, w, a, t, -w, 0, z, a + 4, t, -w, FORE, z, a + 4, t + FORE, -w, BACK, w, a, t + BACK);
            quad(at, out, light, over, 64, 1, 0, 0, w, 0, z, a + 8, t, w, 0, w, a + 12, t, w, BACK, w, a + 12, t + BACK, w, FORE, z, a + 8, t + FORE);
        }

        /** The cut is the left 10 by 14 of its picture, and the peel that laps up round it is the strip on the right. */
        private static void cut(PoseStack.Pose at, VertexConsumer out, int light, int over) {
            float w = HALF + 0.27f, z = -w, lip = 1.2f, slope = (BACK - FORE) / (2 * HALF), fore = FORE - 0.27f * slope, back = BACK + 0.27f * slope, d = 0.02f;
            quad(at, out, light, over, 16, 0, 0.7f, -0.7f, -w, fore + d, z, 0, 0, w, fore + d, z, 10, 0, w, back + d, w, 10, 14, -w, back + d, w, 0, 14);
            quad(at, out, light, over, 16, 0, 0, -1, -w, fore - lip, z, 13, 0, w, fore - lip, z, 13, 10, w, fore, z, 16, 10, -w, fore, z, 16, 0);
            quad(at, out, light, over, 16, 0, 0, 1, w, back - lip, w, 13, 0, -w, back - lip, w, 13, 10, -w, back, w, 16, 10, w, back, w, 16, 0);
            quad(at, out, light, over, 16, -1, 0, 0, -w, back - lip, w, 10, 0, -w, fore - lip, z, 10, 14, -w, fore, z, 13, 14, -w, back, w, 13, 0);
            quad(at, out, light, over, 16, 1, 0, 0, w, fore - lip, z, 10, 0, w, back - lip, w, 10, 14, w, back, w, 13, 14, w, fore, z, 13, 0);
        }

        /** Four corners in pixels, each with its place on a picture so many pixels across. */
        private static void quad(PoseStack.Pose at, VertexConsumer out, int light, int over, float size, float nx, float ny, float nz, float... p) {
            for (int k = 0; k < 20; k += 5) out.addVertex(at, p[k] / 16, p[k + 1] / 16, p[k + 2] / 16).setColor(-1).setUv(p[k + 3] / size, p[k + 4] / size).setOverlay(over).setLight(light).setNormal(at, nx, ny, nz);
        }
    }

    /** Up and down on the one that's left, a hop for every step the other would have taken. */
    public static void hops(HumanoidModel<?> model, HumanoidRenderState state) {
        if (state.isPassenger || state.isFallFlying || state.swimAmount > 0) return;
        float goes = Math.min(1, state.walkAnimationSpeed);
        model.root().y -= Math.abs(Mth.sin(state.walkAnimationPos * 0.6662f)) * goes * 4;
        model.rightLeg.xRot *= 0.6f;
    }
}
