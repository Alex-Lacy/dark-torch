package darktorch.client.court;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.court.Court;
import darktorch.court.FireMark;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The court's writing on the floor. A mark's bright ring closes on its middle, and the fire comes up when it gets there. The pillar is as
 * wide as what it burns, from the floor to the roof. A brand lies smouldering, and is white before it erupts.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class FireMarkClient {
    private FireMarkClient() {}

    private static final Identifier NARROW = skin("accuser_mark"), WIDE = skin("accuser_mark_wide"), WRATH = skin("accuser_mark_wrath"),
            BRAND = skin("accuser_brand"), FIRE = skin("judgment_fire");
    /** Pictures of a closing ring down a mark's sheet, sides to a pillar, and blocks to one picture of fire. */
    private static final int FRAMES = 15, SIDES = 16, TILE = 4;
    private static final int LIGHT = 0xF000F0;

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/gevurah/" + name + ".png");
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Court.FIRE_MARK.get(), Drawn::new);
    }

    static final class State extends EntityRenderState {
        int kind;
        float radius, height, age, near, burning, left, lift;
        boolean flaring;
    }

    static final class Drawn extends EntityRenderer<FireMark, State> {
        Drawn(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override public State createRenderState() { return new State(); }
        @Override public boolean shouldRender(FireMark mark, Frustum frustum, double x, double y, double z, float partial) { return true; }

        @Override
        public void extractRenderState(FireMark m, State s, float partial) {
            super.extractRenderState(m, s, partial);
            s.kind = m.kind();
            s.radius = m.radius();
            s.height = m.height();
            s.age = m.age(partial);
            s.near = m.nearness(partial);
            s.burning = m.burning(partial);
            s.left = m.left(partial);
            s.flaring = m.flaring();
            // Marks lie over brands, and no two lie at the same height.
            s.lift = (s.kind == FireMark.BRAND ? 0.01f : 0.06f) + (m.getId() & 7) * 0.003f;
        }

        @Override
        public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            if (s.kind == FireMark.BRAND) {
                // It goes down white, and cools over a second; and before it erupts it is white again.
                float hot = s.flaring ? 0.7f + 0.3f * Mth.sin(s.age * 1.6f) : 1 - s.age / 20;
                collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(BRAND), (p, out) -> {
                    floor(p, out, s.radius, s.lift, 0, 0.5f, 1);
                    if (hot > 0) floor(p, out, s.radius, s.lift + 0.004f, 0.5f, 1, hot);
                });
                return;
            }
            boolean wrath = s.kind == FireMark.WRATH;
            // The thorns on a red mark stand outside its ring, and the ring is what burns.
            float half = wrath ? s.radius * 24 / 21 : s.radius;
            int frame = Math.min(FRAMES - 1, (int) (s.near * FRAMES));
            float fade = Math.clamp(s.left / 4, 0, 1);
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(wrath ? WRATH : s.radius > 2 ? WIDE : NARROW),
                    (p, out) -> floor(p, out, half, s.lift, (float) frame / FRAMES, (frame + 1f) / FRAMES, fade));
            if (s.burning < 0 || s.left <= 0) return;
            // Up to the roof in a fifth of a second; and when it goes it thins, and goes out from the floor up.
            float top = s.height * Math.min(1, (s.burning + 1) / 4), foot = s.height * (1 - fade) * 0.6f, wide = s.radius * (0.55f + 0.45f * fade);
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(FIRE), (p, out) -> {
                pillar(p, out, wide * 0.6f, foot, top, s.age * 0.42f, fade);
                pillar(p, out, wide, foot, top, s.age * 0.26f + 1.7f, fade * 0.72f);
            });
        }

        private static void floor(PoseStack.Pose p, VertexConsumer out, float half, float y, float v0, float v1, float alpha) {
            corner(p, out, -half, y, -half, 0, v0, alpha);
            corner(p, out, -half, y, half, 0, v1, alpha);
            corner(p, out, half, y, half, 1, v1, alpha);
            corner(p, out, half, y, -half, 1, v0, alpha);
        }

        /** A round wall of fire, climbing. It is cut wherever the picture starts again. */
        private static void pillar(PoseStack.Pose p, VertexConsumer out, float r, float from, float to, float climbed, float alpha) {
            int round = Math.max(1, Math.round(Mth.TWO_PI * r / TILE));
            for (int k = 0; k < SIDES; k++) {
                float a = Mth.TWO_PI * k / SIDES, b = Mth.TWO_PI * (k + 1) / SIDES, u = (float) k * round / SIDES % 1, w = u + (float) round / SIDES;
                float x0 = Mth.cos(a) * r, z0 = Mth.sin(a) * r, x1 = Mth.cos(b) * r, z1 = Mth.sin(b) * r;
                for (float y = from; y < to - 0.001f; ) {
                    float at = Mth.positiveModulo(y - climbed, TILE), up = Math.min(to - y, Math.max(0.01f, TILE - at));
                    float low = 1 - at / TILE, high = Math.max(0, 1 - (at + up) / TILE);
                    corner(p, out, x0, y, z0, u, low, alpha);
                    corner(p, out, x0, y + up, z0, u, high, alpha);
                    corner(p, out, x1, y + up, z1, w, high, alpha);
                    corner(p, out, x1, y, z1, w, low, alpha);
                    y += up;
                }
            }
        }

        private static void corner(PoseStack.Pose p, VertexConsumer out, float x, float y, float z, float u, float v, float alpha) {
            out.addVertex(p, x, y, z).setColor(255, 255, 255, Math.clamp((int) (alpha * 255), 0, 255)).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LIGHT).setNormal(p, 0, 1, 0);
        }
    }
}
