package darktorch.client.fight;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import darktorch.DarkTorchMod;
import darktorch.client.FeltDarkAnimations;
import darktorch.client.FeltDarkLitAnimations;
import darktorch.client.FeltDarkLitModel;
import darktorch.client.FeltDarkModel;
import darktorch.client.Shaders;
import darktorch.fight.FeltDark;
import darktorch.fight.FeltDark.Act;
import darktorch.fight.FightMobs;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** The Felt Dark in both its bodies, the lamps it's seen against, and how far anybody sees in there. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class FeltBody {
    private FeltBody() {}

    static final Played.Look<FeltDark> DARK = new Played.Look<FeltDark>("binah/felt_dark", FeltDarkModel::createBodyLayer).sized(1, 0)
            .stands(FeltDarkAnimations.IDLE, FeltDarkAnimations.MOVE, 1).dies(FeltDarkAnimations.DEATH, FeltDark.DYING)
            .on(Act.SNUFFS, FeltDarkAnimations.SNUFF, FeltDark.SNUFF, 1.25).on(Act.WALLS, FeltDarkAnimations.WALL, FeltDark.WALL, 0.92).on(Act.FOLDS, FeltDarkAnimations.WALL_FOLDS, FeltDark.WALL, 0.92, FeltDark.FOLD, 1.82)
            .on(Act.WEIGHT, FeltDarkAnimations.WEIGHT, FeltDark.WEIGHT, 1.62).on(Act.TAKES, FeltDarkAnimations.TAKES_THEM)
            .reads(FeltBody::read).thin(s -> s.more[0]).shape((p, s) -> {
                // It gets up out of the coffin from nothing.
                if (s.is(Act.STANDS)) {
                    float up = s.t(4, FeltDark.STAND);
                    p.apply("body").yScale = Math.max(0.02f, up);
                    p.apply("body").xScale = p.apply("body").zScale = 0.5f + 0.5f * up;
                }
            });

    static final Played.Look<FeltDark> LIT = new Played.Look<FeltDark>("binah/felt_dark_lit", FeltDarkLitModel::createBodyLayer).sized(1, 0)
            .stands(FeltDarkLitAnimations.IDLE, FeltDarkLitAnimations.MOVE, 1).dies(FeltDarkLitAnimations.DEATH, FeltDark.DYING)
            .on(Act.WALLS, FeltDarkLitAnimations.WALL, FeltDark.WALL, 0.95).on(Act.FOLDS, FeltDarkLitAnimations.WALL, FeltDark.WALL, 0.95, FeltDark.WALL + 6, 1.1, FeltDark.WALL + 10, 0.7, FeltDark.FOLD, 1)
            .on(Act.WEIGHT, FeltDarkLitAnimations.WEIGHT, FeltDark.WEIGHT, 1.6).on(Act.THROWS, FeltDarkLitAnimations.THROW, FeltDark.THROW, 1.28).on(Act.GATHERS, FeltDarkLitAnimations.GATHER, FeltDark.GATHER, 2.6)
            .on(Act.STAGGERS, FeltDarkLitAnimations.STAGGER)
            .reads(FeltBody::read).thin(s -> s.more[0]).shape((p, s) -> {
                for (int k = 0; k < FeltDark.LAMPS; k++) p.apply("flame_" + k).visible = k < s.more[1];
            });

    private static void read(FeltDark e, FightState s) {
        s.more[0] = e.smoke() && s.dying < 0 ? 0.6f : 0;
        s.more[1] = e.inside();
        s.hasRedOverlay = false;
        // In the coffin there's nothing to see.
        s.isInvisible |= s.is(Act.RESTS);
    }

    private static final List<String> CHEST = List.of("body", "hem", "chest"), FLAMES = IntStream.range(0, FeltDark.LAMPS).mapToObj(k -> "flame_" + k).toList();

    /** One of the two, whichever it is now. */
    static final class Both extends EntityRenderer<FeltDark, FightState> {
        private final Played<FeltDark> dark, lit;

        Both(EntityRendererProvider.Context context) {
            super(context);
            dark = new Played<>(context, DARK);
            lit = new Played<>(context, LIT);
        }

        @Override
        public FightState createRenderState() {
            return new FightState();
        }

        @Override
        protected AABB getBoundingBoxForCulling(FeltDark e, float partial) {
            return e.getBoundingBox().inflate(16);
        }

        private Played<FeltDark> of(int form) {
            return form > 0 ? lit : dark;
        }

        @Override
        public void extractRenderState(FeltDark e, FightState s, float partial) {
            of(e.form()).extractRenderState(e, s, partial);
        }

        @Override
        public void submit(FightState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            of(s.form).submit(s, pose, collector, camera);
            if (s.form == 0 || s.isInvisible) return;
            for (var at : lit.where(s, pose, CHEST, FLAMES)) {
                PoseStack there = new PoseStack();
                there.translate(at.x, at.y, at.z);
                burns(there, collector, camera, 0.62f * (1 + 0.14f * Mth.sin(s.ageInTicks * 0.37f + at.y * 9)));
            }
        }
    }

    // ---- What burns in there ----

    /** Light that no dark thins with distance, so that the lamps can be counted from anywhere in the chamber. What stands in front of one still hides it. */
    private static final RenderPipeline LAMP_PIPELINE = Shaders.plain("felt_dark_lamp").withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING)).build();
    private static final RenderType LAMP = Shaders.type("darktorch_felt_dark_lamp", LAMP_PIPELINE);

    @SubscribeEvent
    public static void pipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(LAMP_PIPELINE);
        Shaders.glowing(LAMP_PIPELINE);
    }

    static void lights(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (s.owner != FightMobs.FELT_DARK.get()) return;
        float beat = 1 + 0.12f * Mth.sin(s.age * 0.31f + s.yaw) + 0.07f * Mth.sin(s.age * 0.83f + s.yaw * 2);
        if (s.kind.equals("glow")) {
            ring(s, pose, collector);
            return;
        }
        boolean niche = s.kind.equals("niche");
        if (niche && s.state == 0) return;
        float grown = Mth.clamp(s.since / 6, 0, 1);
        pose.pushPose();
        pose.translate(0, niche ? 0.42 : 0.15, 0);
        if (!niche) pool(s, pose, collector, 4, 0x9CC8F0, 0.22f * beat);
        burns(pose, collector, camera, grown * beat);
        pose.popPose();
    }

    private static void burns(PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, float big) {
        pose.pushPose();
        pose.rotate(camera.orientation);
        // In front of its own wick.
        pose.translate(0, 0, 0.28f);
        collector.order(2).submitCustomGeometry(pose, LAMP, (p, out) -> {
            flame(p, out, 1.05f * big, 1.6f * big, 0x2A5C9C, 0.6f);
            flame(p, out, 0.26f * big, 0.62f * big, 0x9CC8F0, 1);
            flame(p, out, 0.13f * big, 0.38f * big, 0xFFFFFF, 1);
        });
        pose.popPose();
    }

    /** A tear of light, thinning to nothing at its edge. */
    private static void flame(PoseStack.Pose p, VertexConsumer out, float wide, float high, int colour, float much) {
        int n = 14;
        float mid = high * 0.3f;
        for (int k = 0; k < n; k++) {
            double a = Math.PI * 2 * k / n, b = Math.PI * 2 * (k + 1) / n;
            corner(p, out, 0, mid, 0, colour, much);
            corner(p, out, 0, mid, 0, colour, much);
            corner(p, out, across(a) * wide, up(a, high, mid), 0, colour, 0);
            corner(p, out, across(b) * wide, up(b, high, mid), 0, colour, 0);
        }
    }

    private static float across(double a) {
        // Narrower toward the top.
        return (float) (Math.sin(a) * (0.75 - 0.25 * Math.cos(a)));
    }

    private static float up(double a, float high, float mid) {
        double c = Math.cos(a);
        return (float) (mid + c * (c > 0 ? high - mid : mid + 0.25 * high));
    }

    /** How far a light reaches, on the floor. */
    private static void pool(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector, float reach, int colour, float much) {
        collector.order(2).submitCustomGeometry(pose, LAMP, (p, out) -> {
            int n = 40;
            for (int k = 0; k < n; k++) {
                float a = Mth.TWO_PI * k / n, b = Mth.TWO_PI * (k + 1) / n;
                float ax = Mth.sin(a), az = Mth.cos(a), bx = Mth.sin(b), bz = Mth.cos(b);
                corner(p, out, 0, 0.03f, 0, colour, much);
                corner(p, out, 0, 0.03f, 0, colour, much);
                corner(p, out, ax * reach, 0.03f, az * reach, colour, much * 0.35f);
                corner(p, out, bx * reach, 0.03f, bz * reach, colour, much * 0.35f);
                // And a clear edge to it.
                corner(p, out, ax * (reach - 0.12f), 0.04f, az * (reach - 0.12f), colour, much);
                corner(p, out, bx * (reach - 0.12f), 0.04f, bz * (reach - 0.12f), colour, much);
                corner(p, out, bx * reach, 0.04f, bz * reach, colour, much);
                corner(p, out, ax * reach, 0.04f, az * reach, colour, much);
            }
        });
    }

    /** Somebody's own lamp: how far it shines, or a dull coal under its cover. */
    private static void ring(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
        switch (s.state) {
            case 1 -> pool(s, pose, collector, 4, 0xFFC070, 0.3f * Mth.clamp(s.since / 5, 0, 1));
            // It's a second coming up, and grows as it does.
            case 5 -> pool(s, pose, collector, 0.4f + 2.6f * Mth.clamp(s.since / 20, 0, 1), 0xFF9040, 0.14f);
            case 2 -> pool(s, pose, collector, 0.5f, 0xC06020, 0.16f);
            case 4 -> pool(s, pose, collector, 0.7f, 0x9CC8F0, 0.4f);
            default -> {}
        }
    }

    private static void corner(PoseStack.Pose p, VertexConsumer out, float x, float y, float z, int colour, float much) {
        out.addVertex(p, x, y, z).setColor((int) (Mth.clamp(much, 0, 1) * 255) << 24 | colour).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(p, 0, 1, 0);
    }

    // ---- How far anybody sees ----

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void fog(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 eye = event.getCamera().position();
        for (FeltDark f : mc.level.getEntitiesOfClass(FeltDark.class, new AABB(eye, eye).inflate(17), f -> f.about(eye) && f.deathTime == 0)) {
            float comes = f.act() == Act.STANDS ? 1 - Mth.clamp(f.age(0) / FeltDark.STAND, 0, 1) : 0;
            event.setFarPlaneDistance(Math.min(event.getFarPlaneDistance(), 6.5f + 40 * comes));
            event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(), 1.5f + 8 * comes));
            return;
        }
    }
}
