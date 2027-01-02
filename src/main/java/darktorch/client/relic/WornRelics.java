package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.WornGear;
import darktorch.client.abyss.OpenEye;
import darktorch.endgame.Endgame;
import darktorch.relic.RelicSlot;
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

/** Relics on the body, for everyone to see: the Hollow Crown, the Mourner's Veil, the Sandal, the Thread, the Graeae's Eye, the Tear, the scarabs, the Soot Jar, the Red Death, the Breastplate of Judgment, halos and wings, and the eyes the Blind Eye grows. */
public final class WornRelics<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    private static final ModelLayerLocation CROWN = new ModelLayerLocation(DarkTorchMod.id("hollow_crown"), "main"), VEIL = new ModelLayerLocation(DarkTorchMod.id("mourners_veil"), "main");
    private static final ContextKey<List<Item>> WORN = new ContextKey<>(DarkTorchMod.id("worn_relics"));
    /** What the Thunder Band holds. */
    private static final ContextKey<Integer> SPARKS = new ContextKey<>(DarkTorchMod.id("thunder_sparks"));
    /** How long the Breastplate has been dull, in ticks; less than 0 if it isn't. */
    private static final ContextKey<Float> DULL = new ContextKey<>(DarkTorchMod.id("breastplate_dull"));
    private static final ContextKey<Integer> EYES = new ContextKey<>(DarkTorchMod.id("blind_eyes"));

    private final ModelPart crown, veil;
    private final RelicLooks looks;
    private final SootShapes soot;

    private WornRelics(RenderLayerParent<S, M> parent, ModelPart crown, ModelPart veil, RelicLooks looks, SootShapes soot) {
        super(parent);
        this.crown = crown;
        this.veil = veil;
        this.looks = looks;
        this.soot = soot;
    }

    /** The same layer for somebody who only looks like a player. What they wear is told to it with {@link #wear}. */
    public static <S extends HumanoidRenderState, M extends HumanoidModel<S>> WornRelics<S, M> of(RenderLayerParent<S, M> parent, net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) {
        return new WornRelics<>(parent, context.bakeLayer(CROWN), context.bakeLayer(VEIL), new RelicLooks(context.getModelSet(), false), new SootShapes(context.getModelSet()));
    }

    public static void wear(HumanoidRenderState state, List<Item> worn) {
        state.setRenderData(WORN, worn);
        state.setRenderData(DULL, -1f);
    }

    @EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
    static final class Setup {
        private Setup() {}

        @SubscribeEvent
        public static void shapes(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(CROWN, WornRelics::crownShape);
            event.registerLayerDefinition(VEIL, WornRelics::veilShape);
            RelicLooks.register(event);
            CarpsTailLook.register(event);
            SootShapes.register(event);
        }

        @SubscribeEvent
        public static void layers(EntityRenderersEvent.AddLayers event) {
            WornShapes.load(net.minecraft.client.Minecraft.getInstance().getResourceManager());
            CarpsTailLook.baked(event.getContext().getModelSet());
            ModelPart crown = event.getContext().bakeLayer(CROWN), veil = event.getContext().bakeLayer(VEIL);
            for (var skin : event.getSkins()) {
                net.minecraft.client.renderer.entity.player.AvatarRenderer<net.minecraft.client.player.AbstractClientPlayer> player = event.getPlayerRenderer(skin);
                if (player != null) player.addLayer(new WornRelics<>(player, crown, veil, new RelicLooks(event.getContext().getModelSet(), skin == net.minecraft.world.entity.player.PlayerModelType.SLIM), new SootShapes(event.getContext().getModelSet())));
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
                    state.setRenderData(DULL, chest.is(Relics.BREASTPLATE_OF_JUDGMENT.get()) ? RelicLooks.dull(avatar, chest, state.partialTick) : -1);
                    state.setRenderData(SootShapes.LOOK, SootShapes.look(avatar));
                    state.setRenderData(darktorch.client.AngelGearLayer.GAUGE, darktorch.endgame.WingGauge.CLIENT.get(avatar.getId()));
                    if (!(avatar instanceof Player p)) return;
                    // Curios draws the halos and wings in its slots itself (CuriosRenderers).
                    state.setRenderData(WORN, Relics.worn(p).stream().filter(s -> Relics.ours() ? !s.isEmpty() : s.getItem() instanceof darktorch.relic.RelicItem).map(ItemStack::getItem).toList());
                    List<String> names = new java.util.ArrayList<>(Relics.worn(p).stream().filter(i -> i.getItem() instanceof darktorch.relic.RelicItem).map(i -> WornShapes.name(i, p)).toList());
                    if (chest.is(Relics.COAT_OF_MANY_COLOURS.get())) names.addFirst(WornShapes.name(chest, p));
                    ItemStack legs = avatar.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS);
                    if (legs.is(Relics.CARPS_TAIL.get())) names.addFirst(WornShapes.name(legs, p));
                    state.setRenderData(WornShapes.NAMES, names);
                    CarpsTailLook.state(p, state, names);
                    ArchangelLook.state(p, state, names);
                    ArchangelLook.Lit lit = state.getRenderData(ArchangelLook.LOOK);
                    // Nothing else shows through a harness of fire.
                    if (lit != null && ArchangelLook.covers(lit)) state.setRenderData(WORN, List.of());
                    BatteryClient.state(p, state);
                    state.setRenderData(WornShapes.WORK, RelicShows.works(p.getId()));
                    state.setRenderData(SPARKS, darktorch.relic.ThunderBand.charges(p));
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
        if (worn.contains(Relics.HOLLOW_CROWN.get())) onHead(pose, collector, model, crown, "hollow_crown", light, worn.contains(Relics.MOURNERS_VEIL.get()) ? 1.13f : 1);
        if (worn.contains(Relics.MOURNERS_VEIL.get())) onHead(pose, collector, model, veil, "mourners_veil", light, 1);
        // One bronze sandal, on the right foot only; the Thread twice round the left wrist (the hand it's drawn from);
        // one of the eyes put out for the Graeae's; the Tear at the throat; scarabs over the heart.
        if (worn.contains(Relics.EMPEDOCLES_SANDAL.get()) && s.getRenderData(CarpsTailLook.TAIL) == null) looks.sandal(pose, collector, model, s, light);
        if (worn.contains(Relics.ARIADNES_THREAD.get())) looks.thread(pose, collector, model, s, light);
        if (worn.contains(Relics.GRAEAES_EYE.get())) looks.eye(pose, collector, model, s, light);
        if (worn.contains(Relics.MOTHERS_TEAR.get())) looks.tear(pose, collector, model, s, light, worn.contains(Relics.SOOT_JAR.get()));
        if (worn.contains(Relics.QUALITY_OF_MERCY.get())) looks.mercy(pose, collector, model, s, light, worn.contains(Relics.SOOT_JAR.get()));
        if (worn.contains(Relics.TALION.get())) looks.talion(pose, collector, model, s, light);
        if (worn.contains(Relics.RED_DEATH.get())) looks.scars(pose, collector, model, s, light);
        if (s.chestEquipment.is(Relics.BREASTPLATE_OF_JUDGMENT.get())) looks.judgment(pose, collector, model, s, light, s.getRenderDataOrDefault(DULL, -1f));
        if (worn.contains(Relics.SOOT_JAR.get())) looks.jar(pose, collector, model, s, light);
        SootShapes.Look shapes = s.getRenderData(SootShapes.LOOK);
        if (shapes != null) soot.submit(pose, collector, model, s, shapes, light);
        if (worn.contains(Relics.THUNDER_BAND.get())) looks.thunder(pose, collector, model, s, light, s.getRenderDataOrDefault(SPARKS, 0));
        CarpsTailLook.submit(pose, collector, model, s, light);
        ArchangelLook.submit(pose, collector, model, s, looks.slim());
        for (String name : s.getRenderDataOrDefault(WornShapes.NAMES, List.of())) WornShapes.submit(pose, collector, model, s, name, looks.slim(), light);
        boolean second = false;
        for (Item i : worn) {
            if (!i.builtInRegistryHolder().is(RelicSlot.RING.tag) || WornShapes.has(i)) continue;
            looks.ring(pose, collector, model, s, light, net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i).getPath(), second);
            second = true;
        }
        long scarabs = worn.stream().filter(i -> i == Relics.HEART_SCARAB.get()).count();
        if (scarabs > 0) looks.scarabs(pose, collector, model, s, light, scarabs > 1, worn.contains(Relics.MOTHERS_TEAR.get()) || worn.contains(Relics.QUALITY_OF_MERCY.get()));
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

    private static void onHead(PoseStack pose, SubmitNodeCollector collector, HumanoidModel<?> model, ModelPart part, String name, int light, float wide) {
        pose.pushPose();
        model.head.translateAndRotate(pose);
        // A crown goes over a veil, and holds it down.
        pose.scale(wide, 1, wide);
        collector.order(1).submitModelPart(part, pose, RenderTypes.entityTranslucent(DarkTorchMod.id("textures/entity/relic/" + name + ".png")), light, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();
    }
}
