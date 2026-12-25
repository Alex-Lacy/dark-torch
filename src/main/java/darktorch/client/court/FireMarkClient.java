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
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The court's writing on the floor. A mark's bright ring closes on its middle, and the fire comes up when it gets there. The pillar is as
 * wide as what it burns, from the floor to the roof. A brand lies smouldering, and is white before it erupts. A line of Judgment closes in
 * the same way, from both its edges.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class FireMarkClient {
    private FireMarkClient() {}

    static final Identifier CRACK = skin("axe_crack");
    private static final Identifier NARROW = skin("accuser_mark"), WIDE = skin("accuser_mark_wide"), WRATH = skin("accuser_mark_wrath"),
            BRAND = skin("accuser_brand"), FIRE = skin("judgment_fire"),
            LINE = skin("judgment_line"), CHAIN = skin("chain_shadow");
    /** Pictures of a closing ring down a mark's sheet, sides to a pillar, and blocks to one picture of fire. */
    private static final int FRAMES = 15, SIDES = 16, TILE = 4;
    private static final int LIGHT = 0xF000F0;

    static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/gevurah/" + name + ".png");
    }

    /** A strip of a picture laid on the floor, from {@code at} along the way for {@code run}. The picture's foot is at the near end. */
    static void strip(PoseStack.Pose p, VertexConsumer out, Vec3 way, float at, float run, float half, float y, float v0, float v1, float alpha) {
        float x = (float) way.x, z = (float) way.z, x0 = x * at, z0 = z * at, x1 = x * (at + run), z1 = z * (at + run), lx = z * half, lz = -x * half;
        corner(p, out, x1 + lx, y, z1 + lz, 0, v0, alpha);
        corner(p, out, x0 + lx, y, z0 + lz, 0, v1, alpha);
        corner(p, out, x0 - lx, y, z0 - lz, 1, v1, alpha);
        corner(p, out, x1 - lx, y, z1 - lz, 1, v0, alpha);
    }

    static void corner(PoseStack.Pose p, VertexConsumer out, float x, float y, float z, float u, float v, float alpha) {
        out.addVertex(p, x, y, z).setColor(255, 255, 255, Math.clamp((int) (alpha * 255), 0, 255)).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LIGHT).setNormal(p, 0, 1, 0);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Court.FIRE_MARK.get(), Drawn::new);
    }

    static final class State extends EntityRenderState {
        int kind;
        float radius, height, age, near, burning, left, lift;
        boolean flaring;
        Vec3 to = Vec3.ZERO;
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
            s.to = m.to();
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
            if (s.kind >= FireMark.LINE) {
                along(s, pose, collector);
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

        /** What is long: laid from where it stands to where it ends. */
        private static void along(State s, PoseStack pose, SubmitNodeCollector collector) {
            float length = (float) s.to.horizontalDistance();
            if (length < 0.01f) return;
            Vec3 way = s.to.scale(1 / length);
            float fade = Math.clamp(s.left / 4, 0, 1);
            switch (s.kind) {
                case FireMark.LINE -> {
                    int frame = Math.min(FRAMES - 1, (int) (s.near * FRAMES));
                    collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(LINE), (p, out) -> {
                        for (float at = 0; at < length; at += 2) {
                            float run = Math.min(2, length - at), v = (frame + 1f) / FRAMES;
                            strip(p, out, way, at, run, s.radius, s.lift, v - run / 2 / FRAMES, v, fade);
                        }
                    });
                    if (s.burning < 0 || s.left <= 0) return;
                    float high = s.height * Math.min(1, (s.burning + 1) / 4) * (0.4f + 0.6f * fade);
                    collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(FIRE), (p, out) -> {
                        for (int k = -1; k <= 1; k++) wall(p, out, way, length, k * s.radius * 0.8f, k == 0 ? high : high * 0.8f, s.age * 0.3f + k * 1.3f, k * 1.7f, fade);
                        across(p, out, way, length, s.radius, 1.2f, high * 0.85f, s.age * 0.3f, fade);
                    });
                }
                case FireMark.GROOVE -> {
                    float dying = Math.clamp(s.left / 20, 0, 1), high = s.height * dying * (0.85f + 0.15f * Mth.sin(s.age * 0.7f + (float) s.x));
                    collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(CRACK), (p, out) -> strip(p, out, way, 0, length, s.radius, s.lift, 0.55f, 0.55f + length / 7, dying));
                    collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(FIRE), (p, out) -> {
                        for (int k = -1; k <= 1; k += 2) wall(p, out, way, length, k * 0.16f, high, s.age * 0.16f + k, (float) s.x + k * 1.1f, 1);
                        across(p, out, way, length, 0.35f, 0.8f, high, s.age * 0.16f, 1);
                    });
                }
                default -> {
                    // It has run the whole way out by the time his hand closes.
                    float out = length * s.near;
                    collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(CHAIN), (p, to) -> {
                        for (float at = 0; at < out; at += 2) {
                            float run = Math.min(2, out - at);
                            strip(p, to, way, at, run, s.radius, s.lift, 0, run / 2, fade);
                        }
                    });
                }
            }
        }

        private static void wall(PoseStack.Pose p, VertexConsumer out, Vec3 way, float length, float side, float high, float climbed, float shift, float alpha) {
            wall(p, out, new Vec3(way.z * side, 0, -way.x * side), way, length, high, climbed, shift, alpha);
        }

        /** An upright sheet of fire from here along the way, going out toward its top. */
        private static void wall(PoseStack.Pose p, VertexConsumer out, Vec3 from, Vec3 way, float length, float high, float climbed, float shift, float alpha) {
            float ox = (float) from.x, oz = (float) from.z;
            for (float at = 0; at < length; ) {
                float u = Mth.positiveModulo(at + shift, TILE) / TILE, run = Math.min(length - at, Math.max(0.01f, TILE * (1 - u))), w = u + run / TILE;
                float x0 = (float) way.x * at + ox, z0 = (float) way.z * at + oz, x1 = x0 + (float) way.x * run, z1 = z0 + (float) way.z * run;
                for (float y = 0; y < high - 0.001f; ) {
                    float v = Mth.positiveModulo(y - climbed, TILE), up = Math.min(high - y, Math.max(0.01f, TILE - v)), low = 1 - v / TILE, top = Math.max(0, 1 - (v + up) / TILE);
                    float a0 = alpha * thin(y / high), a1 = alpha * thin((y + up) / high);
                    corner(p, out, x0, y, z0, u, low, a0);
                    corner(p, out, x0, y + up, z0, u, top, a1);
                    corner(p, out, x1, y + up, z1, w, top, a1);
                    corner(p, out, x1, y, z1, w, low, a0);
                    y += up;
                }
                at += run;
            }
        }

        /** Sheets across the way, so that it is still a fire to someone who stands at the end of it. */
        private static void across(PoseStack.Pose p, VertexConsumer out, Vec3 way, float length, float half, float apart, float high, float climbed, float alpha) {
            Vec3 over = new Vec3(way.z, 0, -way.x);
            int n = Math.max(1, Math.round(length / apart));
            for (int k = 0; k < n; k++) {
                float at = (k + 0.5f) * length / n;
                Vec3 from = way.scale(at).add(over.scale(-half));
                wall(p, out, from, over, 2 * half, high, climbed + k * 0.9f, k * 1.3f, alpha);
            }
        }

        private static float thin(float up) {
            return 1 - up * up;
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
    }
}
