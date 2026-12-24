package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssNet;
import darktorch.abyss.mob.YesodMobs;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** How Yesod's creatures look, and what a sleeper sees. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class YesodRenderers {
    private YesodRenderers() {}

    private static final ModelLayerLocation CRAB = layer("hermit_crab"), HARE = layer("moon_hare"), SELENITE = layer("selenite"), EEL = layer("tide_eel"), MARE = layer("mare");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(DarkTorchMod.id(name), "main");
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CRAB, sheet(YesodRenderers::crab));
        event.registerLayerDefinition(HARE, sheet(YesodRenderers::hare));
        event.registerLayerDefinition(SELENITE, sheet(YesodRenderers::selenite));
        event.registerLayerDefinition(EEL, sheet(YesodRenderers::eel));
        event.registerLayerDefinition(MARE, sheet(YesodRenderers::mare));
    }

    private static Supplier<LayerDefinition> sheet(Consumer<PartDefinition> make) {
        return () -> {
            MeshDefinition mesh = new MeshDefinition();
            make.accept(mesh.getRoot());
            return LayerDefinition.create(mesh, 64, 64);
        };
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(YesodMobs.CRAB.get(), c -> new Plain<>(c, new CrabModel(c.bakeLayer(CRAB)), "hermit_crab", 0.6f));
        event.registerEntityRenderer(YesodMobs.HARE.get(), c -> new Plain<>(c, new HareModel(c.bakeLayer(HARE)), "moon_hare", 0.4f));
        event.registerEntityRenderer(YesodMobs.SELENITE.get(), c -> new Plain<>(c, new SeleniteModel(c.bakeLayer(SELENITE)), "selenite", 0.5f));
        event.registerEntityRenderer(YesodMobs.EEL.get(), c -> new Plain<>(c, new EelModel(c.bakeLayer(EEL)), "tide_eel", 0));
        event.registerEntityRenderer(YesodMobs.MARE.get(), c -> new Plain<>(c, new MareModel(c.bakeLayer(MARE)), "mare", 0.5f));
        event.registerEntityRenderer(YesodMobs.ENDERMAN.get(), c -> new EndermanRenderer(c) {
            private static final Identifier SKIN = skin("pale_enderman");

            @Override
            public Identifier getTextureLocation(EndermanRenderState state) {
                return SKIN;
            }
        });
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/yesod/" + name + ".png");
    }

    private static final class Plain<T extends Mob> extends MobRenderer<T, LivingEntityRenderState, EntityModel<LivingEntityRenderState>> {
        private final Identifier skin;

        Plain(EntityRendererProvider.Context context, EntityModel<LivingEntityRenderState> model, String name, float shadow) {
            super(context, model, shadow);
            skin = skin(name);
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return skin;
        }

        @Override
        protected void setupRotations(LivingEntityRenderState state, PoseStack pose, float bodyRot, float scale) {
            super.setupRotations(state, pose, bodyRot, scale);
        }
    }

    // ---- The models. Every skin is one cloth, so where a box is cut from it doesn't matter. ----

    private static CubeListBuilder box(float x, float y, float z, float w, float h, float d) {
        return CubeListBuilder.create().addBox(x, y, z, w, h, d);
    }

    private static void crab(PartDefinition root) {
        for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 3; k++) {
                var leg = root.addOrReplaceChild("leg" + side + k, box(-1, -1, -1, 2, 5, 2), PartPose.offsetAndRotation(side * 6, 19, -3 + k * 4, 0, 0, side * -1.1f));
                leg.addOrReplaceChild("low", box(-0.8f, 0, -0.8f, 1.6f, 6, 1.6f), PartPose.offsetAndRotation(0, 3.6f, 0, 0, 0, side * 1.2f));
            }
            var arm = root.addOrReplaceChild("arm" + side, box(-1.5f, -1.5f, -5, 3, 3, 5), PartPose.offsetAndRotation(side * 5, 19.5f, -5, 0, side * -0.5f, 0));
            float big = side > 0 ? 1.35f : 1;
            arm.addOrReplaceChild("palm", box(-2.4f * big, -2 * big, -6 * big, 4.8f * big, 4 * big, 5 * big), PartPose.offset(0, 0, -4));
            arm.addOrReplaceChild("claw", box(-1 * big, -2.6f * big, -11 * big, 2 * big, 2 * big, 6 * big), PartPose.offset(0, 0, -4));
            root.addOrReplaceChild("eye" + side, box(-0.6f, -4, -0.6f, 1.2f, 4, 1.2f).addBox(-1, -5.5f, -1, 2, 2, 2), PartPose.offset(side * 2, 18, -7.4f));
        }
        root.addOrReplaceChild("body", box(-5, -3, -8, 10, 5, 12), PartPose.offset(0, 20, 0));
        // The stone it lives in.
        root.addOrReplaceChild("stone", box(-8, -16, -8, 16, 16, 16), PartPose.offset(0, 18, 1));
    }

    private static final class CrabModel extends EntityModel<LivingEntityRenderState> {
        CrabModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState s) {
            super.setupAnim(s);
            float t = s.ageInTicks;
            for (int side = -1; side <= 1; side += 2) {
                for (int k = 0; k < 3; k++) {
                    ModelPart leg = root().getChild("leg" + side + k);
                    float a = t * 0.55f + k * 2.1f + (side > 0 ? 1 : 0);
                    leg.yRot = Mth.sin(a) * 0.4f;
                    leg.zRot = side * (-1.1f - Math.max(0, Mth.cos(a)) * 0.25f);
                }
                ModelPart arm = root().getChild("arm" + side);
                arm.xRot = Mth.sin(t * 0.09f + side) * 0.08f;
                arm.getChild("claw").xRot = -0.12f - 0.12f * Math.max(0, Mth.sin(t * 0.13f + side * 2));
            }
            root().getChild("stone").zRot = Mth.sin(t * 0.55f) * 0.03f;
        }
    }

    private static void hare(PartDefinition root) {
        var body = root.addOrReplaceChild("body", box(-3.5f, -4, -5, 7, 8, 11), PartPose.offsetAndRotation(0, 15, 1, -0.45f, 0, 0));
        body.addOrReplaceChild("tail", box(-1.5f, -1.5f, 0, 3, 3, 3), PartPose.offset(0, 1, 5.5f));
        var head = root.addOrReplaceChild("head", box(-2.5f, -4, -5, 5, 5, 7), PartPose.offset(0, 11, -4));
        for (int side = -1; side <= 1; side += 2) {
            head.addOrReplaceChild("ear" + side, box(-1.2f, -11, -0.5f, 2.4f, 11, 1), PartPose.offsetAndRotation(side * 1.5f, -3.5f, 0.5f, -0.35f, 0, side * 0.16f));
            root.addOrReplaceChild("front" + side, box(-1.1f, 0, -1.1f, 2.2f, 9, 2.2f), PartPose.offset(side * 2.2f, 15, -3.5f));
            var hind = root.addOrReplaceChild("hind" + side, box(-1.5f, -2, -3, 3, 7, 6), PartPose.offset(side * 3.2f, 16, 4));
            hind.addOrReplaceChild("foot", box(-1.4f, 0, -7, 2.8f, 2, 9), PartPose.offset(0, 6, 1.5f));
        }
    }

    private static final class HareModel extends EntityModel<LivingEntityRenderState> {
        HareModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState s) {
            super.setupAnim(s);
            float go = Math.min(1, s.walkAnimationSpeed), a = s.walkAnimationPos * 0.9f;
            ModelPart head = root().getChild("head");
            head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.7f;
            head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.7f;
            for (int side = -1; side <= 1; side += 2) {
                head.getChild("ear" + side).xRot = -0.35f - go * 0.5f + Mth.sin(s.ageInTicks * 0.07f + side) * 0.06f;
                root().getChild("front" + side).xRot = Mth.sin(a) * go;
                root().getChild("hind" + side).xRot = Mth.sin(a + 2.6f) * go * 0.9f;
            }
        }
    }

    private static void selenite(PartDefinition root) {
        // Cut, not grown: every edge of it is square, and there's no face, only a crescent where one would be.
        root.addOrReplaceChild("body", box(-4, -16, -2.5f, 8, 16, 5).addBox(-5.5f, -16.5f, -3, 11, 6, 6), PartPose.offset(0, 4, 0));
        var head = root.addOrReplaceChild("head", box(-3, -9, -3, 6, 9, 6), PartPose.offset(0, -12.5f, 0));
        head.addOrReplaceChild("low", box(-4, -1.5f, -0.8f, 8, 2, 1.6f), PartPose.offset(0, -10, 0));
        for (int side = -1; side <= 1; side += 2) {
            head.addOrReplaceChild("tip" + side, box(-1, -5, -0.8f, 2, 5, 1.6f), PartPose.offsetAndRotation(side * 4, -10, 0, 0, 0, side * -0.2f));
            root.addOrReplaceChild("arm" + side, box(-1.5f, -1, -1.5f, 3, 13, 3).addBox(-2, 11, -2, 4, 8, 4), PartPose.offset(side * 7, -11, 0));
            root.addOrReplaceChild("leg" + side, box(-1.8f, 0, -1.8f, 3.6f, 20, 3.6f), PartPose.offset(side * 2.1f, 4, 0));
        }
    }

    private static final class SeleniteModel extends EntityModel<LivingEntityRenderState> {
        SeleniteModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState s) {
            super.setupAnim(s);
            float go = Math.min(1, s.walkAnimationSpeed), a = s.walkAnimationPos * 0.45f, hit = Mth.sin(s.ageInTicks * 0.05f) * 0.03f;
            ModelPart head = root().getChild("head");
            head.yRot = s.yRot * Mth.DEG_TO_RAD;
            head.xRot = s.xRot * Mth.DEG_TO_RAD;
            for (int side = -1; side <= 1; side += 2) {
                root().getChild("leg" + side).xRot = Mth.sin(a) * go * 0.8f * side;
                root().getChild("arm" + side).xRot = -Mth.sin(a) * go * 0.6f * side - 0.12f;
                root().getChild("arm" + side).zRot = side * (-0.06f + hit);
            }
        }
    }

    private static final int LINKS = 10;

    private static void eel(PartDefinition root) {
        PartDefinition at = root;
        for (int k = 0; k < LINKS; k++) {
            float w = k == 0 ? 6 : 6.5f - k * 0.5f, h = k == 0 ? 5 : 7 - k * 0.55f;
            var b = box(-w / 2, -h / 2, 0, w, h, 7).addBox(-0.4f, -h / 2 - 2.4f, 0.5f, 0.8f, 2.6f, 6);
            if (k == 0) b.addBox(-2.4f, 1, -5, 4.8f, 1.6f, 6).addBox(-2.6f, -2.4f, -6, 5.2f, 3, 6.4f);
            at = at.addOrReplaceChild("link", b, k == 0 ? PartPose.offset(0, 20, -10) : PartPose.offset(0, 0, 6.6f));
        }
    }

    private static final class EelModel extends EntityModel<LivingEntityRenderState> {
        EelModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState s) {
            super.setupAnim(s);
            ModelPart at = root();
            for (int k = 0; k < LINKS; k++) {
                at = at.getChild("link");
                at.yRot = Mth.sin(s.ageInTicks * 0.28f - k * 0.75f) * (0.1f + k * 0.03f);
                if (k == 0) at.xRot = s.xRot * Mth.DEG_TO_RAD;
            }
        }
    }

    private static void mare(PartDefinition root) {
        // Hunched, with its knees up by its ears: it sits more than it stands.
        var body = root.addOrReplaceChild("body", box(-4.5f, -9, -3, 9, 10, 8), PartPose.offsetAndRotation(0, 19, 1, 0.55f, 0, 0));
        body.addOrReplaceChild("mane", box(-1, -10, 4, 2, 11, 3), PartPose.ZERO);
        var head = root.addOrReplaceChild("head", box(-3, -4, -4, 6, 6, 6).addBox(-2, -2, -10, 4, 4.5f, 7), PartPose.offset(0, 10, -4));
        for (int side = -1; side <= 1; side += 2) {
            head.addOrReplaceChild("ear" + side, box(-0.8f, -4, -0.5f, 1.6f, 4, 1), PartPose.offsetAndRotation(side * 2.2f, -3.5f, 0, 0, 0, side * 0.35f));
            root.addOrReplaceChild("arm" + side, box(-1.2f, 0, -1.2f, 2.4f, 12, 2.4f), PartPose.offset(side * 4.8f, 12, -3));
            var leg = root.addOrReplaceChild("leg" + side, box(-1.6f, -8, -1.6f, 3.2f, 9, 3.2f), PartPose.offsetAndRotation(side * 5, 18, 3, 0.7f, 0, side * 0.25f));
            leg.addOrReplaceChild("low", box(-1.2f, 0, -1.2f, 2.4f, 12, 2.4f), PartPose.offsetAndRotation(0, -7.4f, 0, -0.95f, 0, 0));
        }
    }

    private static final class MareModel extends EntityModel<LivingEntityRenderState> {
        MareModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState s) {
            super.setupAnim(s);
            float go = Math.min(1, s.walkAnimationSpeed), a = s.walkAnimationPos * 0.8f;
            ModelPart head = root().getChild("head");
            head.yRot = s.yRot * Mth.DEG_TO_RAD;
            head.xRot = s.xRot * Mth.DEG_TO_RAD;
            head.zRot = Mth.sin(s.ageInTicks * 0.06f) * 0.12f;
            for (int side = -1; side <= 1; side += 2) {
                root().getChild("arm" + side).xRot = Mth.sin(a) * go * 1.1f * side;
                root().getChild("leg" + side).xRot = 0.7f - Mth.sin(a) * go * 0.7f * side;
            }
        }
    }

    // ---- Dreams ----

    private static final long SHOWN = 5000, FADE = 700;
    private static AbyssNet.Dream now;
    private static long since;

    @SubscribeEvent
    public static void overlay(RegisterGuiLayersEvent event) {
        AbyssNet.dream = d -> {
            now = d;
            since = System.currentTimeMillis();
        };
        event.registerAbove(VanillaGuiLayers.SLEEP_OVERLAY, DarkTorchMod.id("dream"), (g, delta) -> {
            if (now == null) return;
            long at = System.currentTimeMillis() - since;
            if (at > SHOWN || Minecraft.getInstance().level == null) {
                now = null;
                return;
            }
            float shut = Math.clamp(Math.min(at, SHOWN - at) / (float) FADE, 0, 1), seen = Math.clamp(Math.min(at - FADE, SHOWN - FADE / 2f - at) / (float) FADE, 0, 1);
            int w = g.guiWidth(), h = g.guiHeight();
            g.fill(0, 0, w, h, (int) (shut * 255) << 24 | 0x08060F);
            if (seen <= 0) return;
            int high = Math.min(h * 3 / 4, w * 9 / 16 * 3 / 4), wide = high * 16 / 9, x = (w - wide) / 2, y = (h - high) / 2;
            // What it came through: horn is brown and you can nearly see through it, ivory is white.
            int[] rim = now.horn() ? new int[] {0x5A3A1E, 0x8A5E34, 0xB98A56} : new int[] {0xA89E88, 0xD8D0BC, 0xF6F1E4};
            for (int k = 0; k < 3; k++) g.fill(x - 7 + k * 2, y - 7 + k * 2, x + wide + 7 - k * 2, y + high + 7 - k * 2, (int) (seen * 255) << 24 | rim[k]);
            g.blit(RenderPipelines.GUI_TEXTURED, DarkTorchMod.id("textures/gui/dream/" + now.of() + ".png"), x, y, 0, 0, wide, high, wide, high, (int) (seen * 255) << 24 | 0xFFFFFF);
        });
    }
}
