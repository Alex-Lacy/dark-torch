package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.WornGear;
import darktorch.client.abyss.OpenEye;
import darktorch.endgame.Endgame;
import darktorch.relic.Relics;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/** Relics on the body, for everyone to see: the Hollow Crown, the Mourner's Veil, the Sandal, the Thread, the Graeae's Eye, the Tear, the scarabs, halos and wings, and the eyes the Blind Eye grows. */
public final class WornRelics<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    private static final ModelLayerLocation CROWN = new ModelLayerLocation(DarkTorchMod.id("hollow_crown"), "main"), VEIL = new ModelLayerLocation(DarkTorchMod.id("mourners_veil"), "main");
    /** The worn looks added after AL's review of 24 December (placeholder textures from tools/draw_worn_relics.py). */
    private static final ModelLayerLocation SANDAL = new ModelLayerLocation(DarkTorchMod.id("empedocles_sandal"), "main"), THREAD = new ModelLayerLocation(DarkTorchMod.id("ariadnes_thread"), "main"),
            GRAEAE = new ModelLayerLocation(DarkTorchMod.id("graeaes_eye"), "main"), TEAR = new ModelLayerLocation(DarkTorchMod.id("mothers_tear"), "main"),
            SCARAB = new ModelLayerLocation(DarkTorchMod.id("heart_scarab"), "main"), SCARABS = new ModelLayerLocation(DarkTorchMod.id("heart_scarabs"), "main");
    private static final ContextKey<List<Item>> WORN = new ContextKey<>(DarkTorchMod.id("worn_relics"));
    private static final ContextKey<Integer> EYES = new ContextKey<>(DarkTorchMod.id("blind_eyes"));

    private final ModelPart crown, veil;
    /** The Sandal, the Thread, the Graeae's Eye, the Tear, one scarab and two. */
    private final ModelPart[] more;

    private WornRelics(RenderLayerParent<S, M> parent, ModelPart crown, ModelPart veil, ModelPart[] more) {
        super(parent);
        this.crown = crown;
        this.veil = veil;
        this.more = more;
    }

    @EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
    static final class Setup {
        private Setup() {}

        @SubscribeEvent
        public static void shapes(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(CROWN, WornRelics::crownShape);
            event.registerLayerDefinition(VEIL, WornRelics::veilShape);
            event.registerLayerDefinition(SANDAL, () -> shape("sandal", c -> c.addBox(-2.3f, 11.4f, -2.7f, 4.6f, 0.6f, 5f)
                    .addBox(-2, 9.6f, -2, 4, 0.5f, 4, new CubeDeformation(0.3f)).addBox(-2, 7.8f, -2, 4, 0.4f, 4, new CubeDeformation(0.3f))));
            event.registerLayerDefinition(THREAD, () -> shape("thread", c -> c.addBox(-1, 7.6f, -2, 4, 0.4f, 4, new CubeDeformation(0.25f))
                    .addBox(-1, 8.4f, -2, 4, 0.4f, 4, new CubeDeformation(0.28f))));
            event.registerLayerDefinition(GRAEAE, () -> shape("eye", c -> c.addBox(-3.3f, -4.5f, -4.12f, 2.4f, 1.8f, 0.1f)));
            event.registerLayerDefinition(TEAR, () -> shape("tear", c -> c.addBox(-4, 0, -2, 8, 0.4f, 4, new CubeDeformation(0.12f))
                    .addBox(-0.7f, 1.2f, -2.6f, 1.4f, 2, 0.6f)));
            event.registerLayerDefinition(SCARAB, () -> shape("scarab", c -> c.addBox(1, 2, -2.6f, 1.6f, 2.2f, 0.6f)));
            event.registerLayerDefinition(SCARABS, () -> shape("scarab", c -> c.addBox(0.6f, 2, -2.6f, 1.6f, 2.2f, 0.6f).addBox(2.5f, 2, -2.6f, 1.6f, 2.2f, 0.6f)));
        }

        @SubscribeEvent
        public static void layers(EntityRenderersEvent.AddLayers event) {
            ModelPart crown = event.getContext().bakeLayer(CROWN), veil = event.getContext().bakeLayer(VEIL);
            ModelPart[] more = {event.getContext().bakeLayer(SANDAL), event.getContext().bakeLayer(THREAD), event.getContext().bakeLayer(GRAEAE),
                    event.getContext().bakeLayer(TEAR), event.getContext().bakeLayer(SCARAB), event.getContext().bakeLayer(SCARABS)};
            for (var skin : event.getSkins()) {
                net.minecraft.client.renderer.entity.player.AvatarRenderer<net.minecraft.client.player.AbstractClientPlayer> player = event.getPlayerRenderer(skin);
                if (player != null) player.addLayer(new WornRelics<>(player, crown, veil, more));
            }
        }

        @SubscribeEvent
        public static void states(RegisterRenderStateModifiersEvent event) {
            event.registerAvatarEntityModifier(new net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier() {
                @Override
                public <T extends net.minecraft.world.entity.Avatar & net.minecraft.client.entity.ClientAvatarEntity> void accept(T avatar, net.minecraft.client.renderer.entity.state.AvatarRenderState state) {
                    // The game leaves chest items without an armor texture out of the state, and the wings have none: they draw themselves.
                    ItemStack chest = avatar.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
                    if (chest.is(Endgame.DIVINE_WINGS.get())) state.chestEquipment = chest.copy();
                    state.setRenderData(darktorch.client.AngelGearLayer.GAUGE, darktorch.endgame.WingGauge.CLIENT.get(avatar.getId()));
                    if (!(avatar instanceof Player p)) return;
                    // Curios draws the halos and wings in its slots itself (CuriosRenderers).
                    state.setRenderData(WORN, Relics.worn(p).stream().filter(s -> Relics.ours() ? !s.isEmpty() : s.getItem() instanceof darktorch.relic.RelicItem).map(ItemStack::getItem).toList());
                    state.setRenderData(EYES, Relics.blindEyes(p));
                }
            });
        }
    }

    /** A thin band round the brow with eight uneven points, as if it had been bent and straightened. */
    private static LayerDefinition crownShape() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        CubeListBuilder band = CubeListBuilder.create();
        band.texOffs(0, 0).addBox(-4.9f, -7.6f, -4.9f, 9.8f, 1.4f, 0.4f).texOffs(0, 2).addBox(-4.9f, -7.6f, 4.5f, 9.8f, 1.4f, 0.4f);
        band.texOffs(0, 4).addBox(-4.9f, -7.6f, -4.5f, 0.4f, 1.4f, 9f).mirror().addBox(4.5f, -7.6f, -4.5f, 0.4f, 1.4f, 9f).mirror(false);
        float[] high = {2.6f, 1.5f, 2.1f, 0.7f, 2.4f, 1.8f, 1.1f, 2.2f};
        float[][] at = {{-0.3f, -5}, {-5, -5}, {4.4f, -5}, {-5, -0.3f}, {4.4f, -0.3f}, {-5, 4.4f}, {-0.3f, 4.4f}, {4.4f, 4.4f}};
        for (int i = 0; i < 8; i++) band.texOffs(20, 4).addBox(at[i][0], -7.6f - high[i], at[i][1], 0.6f, high[i], 0.6f);
        root.addOrReplaceChild("crown", band, PartPose.rotation(-0.06f, 0, 0.05f));
        return LayerDefinition.create(mesh, 32, 16);
    }

    /** One small shape, from boxes in the coordinates of the body part it's drawn on. */
    private static LayerDefinition shape(String name, java.util.function.UnaryOperator<CubeListBuilder> boxes) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild(name, boxes.apply(CubeListBuilder.create().texOffs(0, 0)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16);
    }

    /** A black veil: over the brow, down the face to the breast, and a little way round the sides. */
    private static LayerDefinition veilShape() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("veil", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 11, 8, new CubeDeformation(0.55f)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32);
    }

    /** Where the eight eyes open, in order: a part, a point on it in model pixels, which way it looks, and its size. */
    private record Spot(int part, float x, float y, float z, float yaw, float pitch, float size) {}

    private static final List<Spot> SPOTS = List.of(new Spot(0, 0, -6.4f, -4.7f, 180, 0, 1.7f), new Spot(1, 0, 5, 2.3f, 0, 0, 2.6f), new Spot(2, -3.3f, 1, 0, -90, 0, 1.7f), new Spot(1, 1.8f, 3.4f, -2.3f, 180, 0, 1.7f),
            new Spot(0, 0, -3.6f, 4.7f, 0, 0, 2.2f), new Spot(3, 3.3f, 5, 0, 90, 0, 1.6f), new Spot(4, -0.2f, 5, -2.3f, 180, 0, 1.6f), new Spot(5, 0.2f, 3, 2.3f, 0, 0, 1.6f));

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S s, float yRot, float xRot) {
        if (s.isInvisible) return;
        M model = getParentModel();
        List<Item> worn = s.getRenderDataOrDefault(WORN, List.of());
        if (worn.contains(Relics.HOLLOW_CROWN.get())) onHead(pose, collector, model, crown, "hollow_crown", light);
        if (worn.contains(Relics.MOURNERS_VEIL.get())) onHead(pose, collector, model, veil, "mourners_veil", light);
        // One bronze sandal, on the right foot only; the Thread twice round the left wrist (the hand it's drawn from);
        // one of the eyes put out for the Graeae's; the Tear at the throat; scarabs over the heart.
        if (worn.contains(Relics.EMPEDOCLES_SANDAL.get())) on(pose, collector, model.rightLeg, more[0], "empedocles_sandal", light);
        if (worn.contains(Relics.ARIADNES_THREAD.get())) on(pose, collector, model.leftArm, more[1], "ariadnes_thread", light);
        if (worn.contains(Relics.GRAEAES_EYE.get())) on(pose, collector, model.head, more[2], "graeaes_eye", light);
        if (worn.contains(Relics.MOTHERS_TEAR.get())) on(pose, collector, model.body, more[3], "mothers_tear", light);
        long scarabs = worn.stream().filter(i -> i == Relics.HEART_SCARAB.get()).count();
        if (scarabs > 0) on(pose, collector, model.body, more[scarabs > 1 ? 5 : 4], "heart_scarab", light);
        if (worn.contains(Endgame.HALO_OF_FLAME.get())) WornGear.halo(pose, collector, model, s, false);
        else if (worn.contains(Endgame.ABYSSAL_HALO.get())) WornGear.halo(pose, collector, model, s, true);
        if (worn.contains(Endgame.DIVINE_WINGS.get())) WornGear.wings(pose, collector, model, s);
        int eyes = Math.min(SPOTS.size(), s.getRenderDataOrDefault(EYES, 0));
        ModelPart[] parts = {model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg};
        for (int i = 0; i < eyes; i++) {
            Spot spot = SPOTS.get(i);
            pose.pushPose();
            parts[spot.part].translateAndRotate(pose);
            pose.translate(spot.x / 16, spot.y / 16, spot.z / 16);
            pose.rotate(Axis.YP.rotationDegrees(spot.yaw));
            pose.rotate(Axis.XP.rotationDegrees(spot.pitch));
            pose.rotate(Axis.ZP.rotationDegrees(180));
            OpenEye.submit(collector.order(2), pose, spot.size / 16, s.ageInTicks, i * 37L, light);
            pose.popPose();
        }
    }

    private static void on(PoseStack pose, SubmitNodeCollector collector, ModelPart body, ModelPart part, String name, int light) {
        pose.pushPose();
        body.translateAndRotate(pose);
        collector.order(1).submitModelPart(part, pose, RenderTypes.entityCutout(DarkTorchMod.id("textures/entity/relic/" + name + ".png")), light, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();
    }

    private static void onHead(PoseStack pose, SubmitNodeCollector collector, HumanoidModel<?> model, ModelPart part, String name, int light) {
        pose.pushPose();
        model.head.translateAndRotate(pose);
        collector.order(1).submitModelPart(part, pose, RenderTypes.entityTranslucent(DarkTorchMod.id("textures/entity/relic/" + name + ".png")), light, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();
    }
}
