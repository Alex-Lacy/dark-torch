package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.CovererAnimations;
import darktorch.client.CovererModel;
import darktorch.fight.Coverer;
import darktorch.fight.Coverer.Act;
import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.jspecify.annotations.Nullable;

/** The Coverer, its mounds, whoever mourns them, and what it lays over your own screen. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class CovererBody {
    private CovererBody() {}

    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/binah/coverer.png"), MOURNER_SKIN = DarkTorchMod.id("textures/entity/binah/mourner.png");
    private static final String CLOTH = "black_wool";

    static final Played.Look<Coverer> LOOK = new Played.Look<Coverer>("binah/coverer", CovererModel::createBodyLayer).sized(1.15, 1).dull()
            .stands(CovererAnimations.IDLE, CovererAnimations.MOVE, 1)
            .on(Act.STUNS, CovererAnimations.STUNNED).on(Act.ENDS, CovererAnimations.STUNNED).on(Act.CASTS, CovererAnimations.CAST, Coverer.CAST, 1.08).on(Act.SMOTHERS, CovererAnimations.SMOTHER, Coverer.SMOTHER, 1.12)
            .on(Act.FOLDS, CovererAnimations.FOLDS_AWAY).on(Act.SPLITS, CovererAnimations.FOLDS_AWAY, Coverer.SPLIT, 1.4).on(Act.WORKS, CovererAnimations.AT_WORK).on(Act.GOES, CovererAnimations.DEATH)
            .reads((e, s) -> s.isInvisible |= e.covered());

    /** One mound, turned so, and so far up out of the ground. */
    static void mound(Mounds.Mound model, FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector, float turn, float up, float breath, int light) {
        pose.pushPose();
        pose.rotate(Axis.YP.rotationDegrees(turn));
        pose.scale(-1.1f * (1 + 0.05f * breath), -up * (1 + 0.16f * breath), 1.1f * (1 + 0.05f * breath));
        pose.translate(0, -1.501f, 0);
        collector.submitModel(model, s, pose, model.renderType(SKIN), light, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
        pose.popPose();
    }

    /** What a mound looks like, and a Mourner. */
    static final class Mounds {
        private static final ModelLayerLocation MOURNER = new ModelLayerLocation(DarkTorchMod.id("mourner"), "main");

        static final class Mound extends EntityModel<FightRenderers.PropState> {
            private final KeyframeAnimation still, flinch;

            Mound(ModelPart root) {
                super(root);
                still = CovererAnimations.MOUND_STILL.bake(root);
                flinch = CovererAnimations.FLINCH.bake(root);
            }

            @Override
            public void setupAnim(FightRenderers.PropState s) {
                super.setupAnim(s);
                if ((s.state & 4) != 0) flinch.apply((long) (Math.min(0.99f, s.since / 20) * 1000), 1);
                else still.apply(0, 1);
            }
        }

        private final Mound mound;
        private final ModelPart mourner, head;

        Mounds(EntityRendererProvider.Context context) {
            mound = new Mound(context.bakeLayer(LOOK.layer));
            mourner = context.bakeLayer(MOURNER);
            head = mourner.getChild("head");
        }

        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.COVERER.get()) return false;
            if (s.kind.equals("mourner")) {
                kneels(s, pose, collector);
                return true;
            }
            if (!s.kind.equals("mound")) return false;
            // Down into the ground, and up out of it.
            float up = (s.state & 2) != 0 ? 1 - s.since / Coverer.SINK : (s.state & 16) != 0 ? s.since / Coverer.SINK : 1;
            up = Mth.clamp(up, 0, 1);
            if (up <= 0.02f) return true;
            float breath = (s.state & 1) != 0 ? 0.5f - 0.5f * Mth.cos(s.age * 0.08f) : 0;
            mound(mound, s, pose, collector, 180 - s.yaw, up, breath, s.lightCoords);
            return true;
        }

        /** Her head goes after whatever she's mourning. At the last there's a cloth over it. */
        private void kneels(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            float yaw = 0;
            if (s.tied != null) yaw = Mth.clamp(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-s.tied.x, s.tied.z)) - s.yaw), -85, 85);
            float turn = yaw;
            int light = s.lightCoords;
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(MOURNER_SKIN), (p, out) -> {
                PoseStack own = new PoseStack();
                own.last().set(p);
                head.yRot = -turn * Mth.DEG_TO_RAD;
                head.xRot = -16 * Mth.DEG_TO_RAD;
                mourner.render(own, out, light, OverlayTexture.NO_OVERLAY);
            });
            pose.popPose();
            if (s.state == 0) return;
            Rig r = new Rig();
            r.turn(-s.yaw).tint(0xFF6A6A78).move(0, 0.78, 0.04).round(CLOTH, 0.62, 0.6, 0.62).push().move(0, -0.3, 0).round(CLOTH, 0.74, 0.5, 0.74).pop();
            r.submit(pose, collector, light, false);
        }
    }

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            // Black earth where something went by underneath.
            case "seam" -> {
                double run = s.state / 20.0, wide = 0.42 * Mth.clamp((110 - s.age) / 60, 0.1f, 1);
                r.tint(0xFFFFFFFF);
                int n = (int) Math.ceil(run * 1.4);
                for (int k = -n; k < n; k++) {
                    double at = (k + 0.5) / 1.4, w = wide * (0.7 + 0.3 * Mth.sin(k * 2.7f));
                    if (Math.abs(at) < run) r.push().move(Mth.sin(k * 1.9f) * 0.1, 0, at).turn(Mth.sin(k * 3.1f) * 16).box("black_concrete_powder", -w, 0, -0.42, w, 0.02 + 0.03 * (k & 1), 0.42).pop();
                }
            }
            case "pall" -> r.push().move(0, 0.4, 0).turn(s.age * 24).lean(12 * Mth.sin(s.age)).box(CLOTH, -0.9, 0, -0.9, 0.9, 0.12, 0.9).turn(45).box(CLOTH, -0.7, -0.1, -0.7, 0.7, 0.02, 0.7).pop();
            default -> {}
        }
    }

    // ---- What it covers of yours ----

    /** What's laid over somebody's screen: its state, or -1. */
    private static int veil() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return -1;
        for (Prop p : mc.level.getEntitiesOfClass(Prop.class, mc.player.getBoundingBox().inflate(3), p -> p.kind().equals("veil") && p.tied() == mc.player)) return p.state();
        return -1;
    }

    /** Black cloth with folds in it, frayed along the bottom. */
    private static void cloth(GuiGraphicsExtractor g, int x, int y, int wide, int high) {
        g.fill(x, y, x + wide, y + high, 0xFF0B0B10);
        for (int k = 0; k < wide; k++) {
            int fold = (int) (14 + 12 * Math.sin(k * 0.55) + 6 * Math.sin(k * 1.7));
            int hem = (k * 7919 >> 3 & 3) - 1;
            g.fill(x + k, y, x + k + 1, y + high + Math.max(0, hem), 0xFF000000 | fold << 16 | fold << 8 | fold + 8);
        }
        g.fill(x, y, x + wide, y + 1, 0xFF34343E);
    }

    @SubscribeEvent
    public static void layers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, DarkTorchMod.id("coverer_slots"), (g, delta) -> {
            int is = veil();
            if (is < 0 || (is & 3) != 0 || Minecraft.getInstance().gui.hud.isHidden()) return;
            cloth(g, g.guiWidth() / 2 - 91 + (is >> 2) * 20, g.guiHeight() - 23, 62, 23);
        });
        event.registerAbove(VanillaGuiLayers.PLAYER_HEALTH, DarkTorchMod.id("coverer_hearts"), (g, delta) -> {
            int is = veil();
            Minecraft mc = Minecraft.getInstance();
            if (is < 0 || (is & 3) != 1 || mc.gui.hud.isHidden()) return;
            int rows = Mth.ceil((mc.player.getMaxHealth() + mc.player.getAbsorptionAmount()) / 20), high = 9 + (rows - 1) * Math.max(10 - (rows - 2), 3);
            cloth(g, g.guiWidth() / 2 - 93, g.guiHeight() - 32 - high, 85, high + 3);
        });
    }

    @SubscribeEvent
    public static void names(RenderNameTagEvent.CanRender event) {
        int is = veil();
        if (is >= 0 && (is & 3) == 2) event.setCanRender(net.minecraft.util.TriState.FALSE);
    }
}
