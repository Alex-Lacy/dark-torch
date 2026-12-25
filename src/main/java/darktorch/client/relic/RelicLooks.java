package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.relic.BreastplateItem;
import darktorch.relic.Relics;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The small relics worn on the body: one bronze sandal, the Thread round the left wrist, the Graeae's Eye in place of
 * the right one, the Mother's Tear or the Quality of Mercy at the throat, scarabs over the heart,
 * the Talion across from them, the Soot Jar at the hip, the Red Death's scars on
 * the face, the Breastplate of Judgment's plate and stones, and rings on the hands. What sits where armor goes has a second,
 * wider shape for when there's armor under it. The skins are painted by tools/draw_worn_relics.py.
 */
final class RelicLooks {
    private static final ModelLayerLocation JUDGMENT = new ModelLayerLocation(DarkTorchMod.id("small_relics"), "judgment");
    private static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("small_relics"), "main");
    /** How far off the skin: clear of the second skin layer, or of armor. */
    private static final float BARE = 0.32f, OVER = 1.12f;
    /** How far along the belt the Soot Jar hangs, in half pixels. */
    private static final float JAR_X = 3.6f;
    /** How long the stones flash as they stop a blow, in ticks. */
    private static final float BLOW = 5;
    private static final Map<Integer, Long> DULLED = new HashMap<>();
    private static final CubeDeformation NONE = CubeDeformation.NONE;

    private final ModelPart root, plate;
    private final boolean slim;

    RelicLooks(net.minecraft.client.model.geom.EntityModelSet models, boolean slim) {
        root = models.bakeLayer(LAYER);
        plate = models.bakeLayer(JUDGMENT);
        this.slim = slim;
    }

    boolean slim() {
        return slim;
    }

    static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, RelicLooks::shapes);
        event.registerLayerDefinition(JUDGMENT, RelicLooks::judgmentShapes);
    }

    // ---- Shapes: every relic has its own 64 by 32 sheet, so the boxes of one may share places with those of another ----

    private static LayerDefinition shapes() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        sandal(root, "sandal", BARE, 0);
        sandal(root, "sandal_over", OVER, 0.9f);
        // Armor leaves the wrist bare, so the Thread needs no wider shape.
        thread(root, "thread", 8, 0);
        thread(root, "thread_slim", 6, 16);
        // Half-size texels: an eye three pixels wide has to have an iris.
        small(root, "eye", -2, -3.6f, -4.3f, CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, -2.5f, 0, 7, 5, 1));
        small(root, "iris", -2, -3.6f, -4.36f, CubeListBuilder.create().texOffs(0, 8).addBox(-1.5f, -1.5f, 0, 3, 3, 1));
        small(root, "lid", -2, -3.6f, -4.42f, CubeListBuilder.create().texOffs(0, 14).addBox(-3.5f, -2.5f, 0, 7, 5, 1));
        tear(root, "tear", BARE);
        tear(root, "tear_over", OVER);
        mercy(root, "mercy", BARE);
        mercy(root, "mercy_over", OVER);
        talion(root, "talion", BARE);
        talion(root, "talion_over", OVER);
        // The Breastplate's stones leave no room on the chest, so what's worn there hangs from its sash: the Talion at the right hip, a necklace's drop at the left, a scarab for a buckle.
        pin(root, "talion_sash", -3, 11.2f, -2.7f);
        hang(root, "tear_sash", 2.9f, tearDrop());
        hang(root, "tear_sash_jar", 0.2f, tearDrop());
        hang(root, "mercy_sash", 2.7f, mercyCloud());
        hang(root, "mercy_sash_jar", 0.2f, mercyCloud());
        jar(root, "jar", BARE);
        jar(root, "jar_over", OVER);
        small(root, "mote", 0, 0, 0, CubeListBuilder.create().texOffs(60, 0).addBox(-0.5f, -0.5f, -0.5f, 1, 1, 1));
        // The scars lie on the skin itself, under whatever hair or hat the skin has, in half-size texels all round the head.
        root.addOrReplaceChild("scars", CubeListBuilder.create().texOffs(0, 0).addBox(-8, -16, -8, 16, 16, 16, new CubeDeformation(0.2f)), PartPose.ZERO.withScale(0.5f));
        for (boolean slim : new boolean[] {false, true}) {
            ring(root, slim ? "ring_right_slim" : "ring_right", slim ? 6 : 8, false);
            ring(root, slim ? "ring_left_slim" : "ring_left", slim ? 6 : 8, true);
            thunder(root, slim ? "thunder_slim" : "thunder", slim ? 6 : 8);
        }
        scarab(root, "scarab", 2.2f, 3.9f, BARE);
        scarab(root, "scarab_over", 2.2f, 3.9f, OVER);
        scarab(root, "scarabs", 1.4f, 3.9f, BARE);
        scarab(root, "scarabs_over", 1.4f, 3.9f, OVER);
        scarab(root, "scarab_sash", 0, 10.2f, 1.1f);
        scarab(root, "scarabs_sash", -1.8f, 10.2f, 1.1f);
        // Under a necklace it sits lower, so that the two don't crowd each other.
        scarab(root, "scarab_low", 1.9f, 7.6f, BARE);
        scarab(root, "scarab_over_low", 1.9f, 7.6f, OVER);
        scarab(root, "scarabs_low", -1.8f, 8, BARE);
        scarab(root, "scarabs_over_low", -1.8f, 8, OVER);
        for (String two : new String[] {"scarabs_low", "scarabs_over_low"}) scarab(root.getChild(two), "second", 3.2f, 0, 0);
        scarab(root.getChild("scarabs"), "second", 3.6f, 0, 0);
        scarab(root.getChild("scarabs_over"), "second", 3.6f, 0, 0);
        scarab(root.getChild("scarabs_sash"), "second", 3.6f + 1.4f - 1.8f, 0, 0);
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static void small(PartDefinition root, String name, float x, float y, float z, CubeListBuilder boxes) {
        root.addOrReplaceChild(name, boxes, PartPose.offset(x, y, z).withScale(0.5f));
    }

    /** Laces painted in half-size texels on a sleeve round the shin, a sole that sticks out all round, and a plate up the back of the heel. */
    private static void sandal(PartDefinition root, String name, float off, float wide) {
        root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(32, 0).addBox(-2.5f, 11.2f, -3.2f, 5, 1, 6, new CubeDeformation(0.1f + wide, 0, wide))
                .texOffs(32, 8).addBox(-1.5f, 8.6f, 2 + off, 3, 3, 1, new CubeDeformation(0.1f, 0, -0.2f)), PartPose.ZERO)
                .addOrReplaceChild("laces", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, 0, -4, 8, 14, 8, new CubeDeformation(off * 2, 0, off * 2)), PartPose.offset(0, 5, 0).withScale(0.5f));
    }

    /** Three turns of thread painted on a sleeve, the knot on the back of the wrist, and the end hanging from it, all in half-size texels. */
    private static void thread(PartDefinition root, String name, int wide, int sheet) {
        root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(0, sheet).addBox(-2, 0, -4, wide, 8, 8, new CubeDeformation(BARE * 2, 0, BARE * 2))
                .texOffs(34, 0).addBox(wide - 2.5f + BARE * 2, 3, -1, 1, 2, 2)
                .texOffs(42, 0).addBox(wide - 2 + BARE * 2, 5, -0.5f, 0, 6, 1), PartPose.offset(0, 5, 0).withScale(0.5f));
    }

    /** A cord painted on a sleeve round the neck, coming to a point in front, for something to hang from. */
    private static PartDefinition necklace(PartDefinition root, String name, float off, CubeListBuilder hung) {
        PartDefinition cord = root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(0, 12).addBox(-8, 0, -4, 16, 8, 8, new CubeDeformation(off, 0, off * 2)), PartPose.offset(0, -off * 0.4f, 0).withScale(0.5f));
        cord.addOrReplaceChild("hung", hung, PartPose.offset(0, 4, -4.6f - off * 2));
        return cord;
    }

    /** The drop in its gold cap. */
    private static void tear(PartDefinition root, String name, float off) {
        necklace(root, name, off, tearDrop());
    }

    private static CubeListBuilder tearDrop() {
        return CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1, 0, -1, 2, 1, 2)
                .texOffs(10, 0).addBox(-1, 1, -1, 2, 1, 2)
                .texOffs(20, 0).addBox(-2, 2, -1.5f, 4, 4, 3)
                .texOffs(36, 0).addBox(-1, 6, -1, 2, 1, 2);
    }

    /** A silver cloud with three drops under it, each at its own height. */
    private static void mercy(PartDefinition root, String name, float off) {
        necklace(root, name, off, mercyCloud());
    }

    private static CubeListBuilder mercyCloud() {
        return CubeListBuilder.create()
                .texOffs(20, 0).addBox(-1.5f, 0.2f, -1, 4, 1, 2)
                .texOffs(0, 0).addBox(-3.5f, 1.2f, -1, 7, 2, 2)
                .texOffs(34, 0).addBox(-2.7f, 3.8f, -0.5f, 1, 2, 1)
                .texOffs(40, 0).addBox(-0.5f, 5, -0.5f, 1, 2, 1)
                .texOffs(46, 0).addBox(1.7f, 4.2f, -0.5f, 1, 2, 1);
    }

    /** A necklace's drop without its cord, hung from the Breastplate's sash. */
    private static void hang(PartDefinition root, String name, float x, CubeListBuilder hung) {
        root.addOrReplaceChild(name, hung, PartPose.offset(x, 9.9f, -3.1f).withScale(0.42f));
    }

    /** A loop of cord pinned to the right of the chest, a gold claw, and the glass eye in it. */
    private static void talion(PartDefinition root, String name, float off) {
        pin(root, name, -2.8f, 4.2f, -2.1f - off);
    }

    private static void pin(PartDefinition root, String name, float x, float y, float z) {
        root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2, -5, 0, 4, 5, 0)
                .texOffs(28, 0).addBox(-1.5f, -0.6f, -2.2f, 3, 1, 2)
                .texOffs(10, 0).addBox(-2.5f, 0, -2.6f, 5, 5, 3), PartPose.offset(x, y, z).withScale(0.5f));
    }

    /** The Breastplate, in half-size texels on its own 128 by 64 sheet: the plate on the ephod, a brooch on each shoulder, and twelve stones standing out of it in four rows. */
    private static LayerDefinition judgmentShapes() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartPose front = PartPose.offset(0, 0, -3).withScale(0.5f);
        // The woven square on two chains, and the ends of the sash.
        PartDefinition woven = root.addOrReplaceChild("woven", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.5f, 1.8f, -1.2f, 15, 15, 1)
                .texOffs(72, 16).addBox(-9.4f, -2.8f, -1.4f, 2, 6, 1).texOffs(72, 16).addBox(7.4f, -2.8f, -1.4f, 2, 6, 1), front);
        woven.addOrReplaceChild("sash", CubeListBuilder.create().texOffs(82, 16).addBox(-1, 0, 0, 4, 12, 1), PartPose.offsetAndRotation(1, 19, -0.8f, -0.05f, 0, -0.12f));
        woven.addOrReplaceChild("sash_under", CubeListBuilder.create().texOffs(94, 16).addBox(-3, 0, 0, 4, 9, 1), PartPose.offsetAndRotation(-0.5f, 19, -0.4f, -0.03f, 0, 0.16f));
        for (boolean left : new boolean[] {false, true}) {
            String side = left ? "_left" : "_right";
            float x = left ? 2 : -2;
            root.addOrReplaceChild("brooch" + side, CubeListBuilder.create()
                    .texOffs(102, 38).addBox(-3 - x * 0.5f, -7, -3, 6, 1, 6)
                    .texOffs(102, 30).addBox(-2 - x * 0.5f, -8, -2, 4, 2, 4), PartPose.offset(left ? 1 : -1, 0, 0).withScale(0.5f));
        }
        // Each stone by itself, since they come alight one at a time.
        for (int i = 0; i < 12; i++)
            root.addOrReplaceChild("stone" + i, CubeListBuilder.create().texOffs(i % 6 * 9, 18 + i / 6 * 4).addBox(-5.5f + i % 3 * 4, 3.8f + i / 3 * 3, -2.7f, 3, 2, 1), front);
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** A strap round the waist, and the jar on it at the left hip, clear of the arm: belly, neck and stopper. */
    private static void jar(PartDefinition root, String name, float off) {
        PartDefinition strap = root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(0, 14).addBox(-8, 0, -4, 16, 2, 8, new CubeDeformation(off * 2 + 0.1f, 0, off * 2 + 0.1f)), PartPose.offset(0, 9.6f, 0).withScale(0.5f));
        strap.addOrReplaceChild("jar", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5f, 0, -3, 7, 7, 6)
                .texOffs(28, 0).addBox(-2, -1, -2, 4, 1, 4)
                .texOffs(46, 0).addBox(-1.5f, -2.6f, -1.5f, 3, 2, 3), PartPose.offsetAndRotation(JAR_X, 1.6f, -6.6f - off * 2, 0, 0, 0.1f));
    }

    /** A copper band round the right wrist, painted on a sleeve, and three studs along its outer side. */
    private static void thunder(PartDefinition root, String name, int wide) {
        CubeListBuilder boxes = CubeListBuilder.create().texOffs(0, 0).addBox(2 - wide, 0, -4, wide, 4, 8, new CubeDeformation(BARE * 2, 0, BARE * 2));
        for (int i = 0; i < 3; i++) boxes.texOffs(34 + i * 8, 0).addBox(1.6f - wide - BARE * 2, 1, -3.6f + i * 2.6f, 1, 2, 2);
        root.addOrReplaceChild(name, boxes, PartPose.offset(0, 5.6f, 0).withScale(0.5f));
    }

    /** A band painted on a sleeve round the end of the hand, showing at the outer front corner only, with its stone. */
    private static void ring(PartDefinition root, String name, int wide, boolean left) {
        CubeListBuilder boxes = CubeListBuilder.create().mirror(left);
        // The right arm reaches from its shoulder out to -x, the left one to +x.
        float from = left ? -2 : 2 - wide, gem = left ? wide - 4.4f : 2.4f - wide;
        root.addOrReplaceChild(name, boxes.texOffs(0, 0).addBox(from, 0, -4, wide, 2, 8, new CubeDeformation(BARE * 2, 0, BARE * 2))
                .texOffs(0, 12).addBox(gem, -0.1f, -5.3f, 2, 2, 1), PartPose.offset(0, 8.5f, 0).withScale(0.5f));
    }

    /** Domed wing cases, the plate behind the head, the head, and six legs flat against the chest. */
    private static void scarab(PartDefinition root, String name, float x, float y, float off) {
        // One inside another is measured from its fellow, whose own place already has the distance and the scale in it.
        boolean second = off == 0;
        PartPose at = second ? PartPose.offset((x - 1.4f) * 2, 0, 0) : PartPose.offset(x, y, -2 - off).withScale(0.5f);
        root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -4, -0.1f, 8, 9, 0)
                .texOffs(18, 0).addBox(-2.5f, -1, -1.2f, 5, 5, 1)
                .texOffs(32, 0).addBox(-1.5f, -0.5f, -1.9f, 3, 4, 1)
                .texOffs(18, 8).addBox(-2, -3, -1.3f, 4, 2, 1)
                .texOffs(32, 8).addBox(-1, -4, -1, 2, 1, 1), at);
    }

    // ---- Drawing ----

    void sandal(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, int light) {
        on(pose, out, model.rightLeg, over("sandal", s.feetEquipment, EquipmentSlot.FEET), "empedocles_sandal", light, s);
    }

    void thread(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, int light) {
        on(pose, out, model.leftArm, slim ? "thread_slim" : "thread", "ariadnes_thread", light, s);
    }

    /** It looks about by itself and shuts when it likes. */
    void eye(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, int light) {
        on(pose, out, model.head, "eye", "graeaes_eye", light, s);
        if (s.ageInTicks % 137 < 5 || s.ageInTicks % 211 < 5) {
            on(pose, out, model.head, "lid", "graeaes_eye", light, s);
            return;
        }
        // It holds still, then jumps: a new place to look every two seconds.
        int look = Mth.floor(s.ageInTicks / 41);
        pose.pushPose();
        model.head.translateAndRotate(pose);
        pose.translate((Mth.floor(Mth.frac(look * 0.618f) * 3) - 1) * 0.5f / 16, (Mth.frac(look * 0.377f) < 0.3f ? 0.25f : 0) / 16, 0);
        draw(pose, out, "iris", texture("graeaes_eye"), light, s);
        pose.popPose();
    }

    void tear(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, int light, boolean jar) {
        shining(pose, out, model, "tear", "mothers_tear", light, s, jar);
    }

    void mercy(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, int light, boolean jar) {
        shining(pose, out, model, "mercy", "quality_of_mercy", light, s, jar);
    }

    /** Something on the chest with a little light of its own, slow as breath. {@code jar}: the Soot Jar has the left hip. */
    private void shining(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, String shape, String name, int light, HumanoidRenderState s, boolean jar) {
        shape = onChest(shape, s) + (robed(s) && jar ? "_jar" : "");
        on(pose, out, model.body, shape, name, light, s);
        int bright = Mth.floor(120 + 70 * Mth.sin(s.ageInTicks * 0.07f));
        pose.pushPose();
        model.body.translateAndRotate(pose);
        out.order(2).submitModelPart(root.getChild(shape), pose, RenderTypes.entityTranslucentEmissive(texture(name + "_glow")), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, null, bright << 24 | 0xFFFFFF);
        pose.popPose();
    }

    void talion(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, int light) {
        on(pose, out, model.body, onChest("talion", s), "talion", light, s);
    }

    /** Put on, the mask goes into the face, and only its scars are left. */
    void scars(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, int light) {
        on(pose, out, model.head, "scars", "red_death", light, s);
        // They beat like a heart: twice, and a rest.
        float t = s.ageInTicks % 34, beat = Math.max(0, 1 - Math.abs(t - 4) / 4) + 0.6f * Math.max(0, 1 - Math.abs(t - 13) / 4);
        glow(pose, out, model.head, root.getChild("scars"), "red_death_glow", 0.3f + 0.6f * beat);
    }

    private void glow(PoseStack pose, SubmitNodeCollector out, ModelPart body, ModelPart shape, String name, float bright) {
        pose.pushPose();
        body.translateAndRotate(pose);
        out.order(2).submitModelPart(shape, pose, RenderTypes.entityTranslucentEmissive(texture(name)), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, null, Mth.floor(255 * Math.min(1, bright)) << 24 | 0xFFFFFF);
        pose.popPose();
    }

    void judgment(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, int light, float dull) {
        String sheet = "breastplate_of_judgment";
        plate(pose, out, model.body, "woven", sheet, light, s);
        plate(pose, out, model.rightArm, "brooch_right", sheet, light, s);
        plate(pose, out, model.leftArm, "brooch_left", sheet, light, s);
        // The blow lights every stone at once and puts them all out. Then they come back in the order of the names, each with a flash.
        float each = BreastplateItem.DULL / 12f;
        for (int i = 0; i < 12; i++) {
            float since = dull - each * (i + 1);
            boolean dark = dull >= BLOW && since < 0, flash = dull >= 0 && (dull < BLOW || since >= 0 && since < 8);
            plate(pose, out, model.body, "stone" + i, dark ? "breastplate_of_judgment_dull" : "breastplate_of_judgment_stones", light, s);
            if (dark) continue;
            // Whole, they hold a little light, and a gleam goes down the rows now and then.
            glow(pose, out, model.body, plate.getChild("stone" + i), "breastplate_of_judgment_stones", 0.35f + 0.45f * Math.max(0, 1 - Math.abs(s.ageInTicks % 90 - i / 3 * 5 - i % 3 * 2 - 6) / 6));
            if (flash) glow(pose, out, model.body, plate.getChild("stone" + i), "breastplate_of_judgment_glow", dull < BLOW ? 1 - dull / BLOW * 0.5f : 1 - since / 8);
        }
    }

    private void plate(PoseStack pose, SubmitNodeCollector out, ModelPart body, String shape, String name, int light, HumanoidRenderState s) {
        pose.pushPose();
        body.translateAndRotate(pose);
        out.order(1).submitModelPart(plate.getChild(shape), pose, RenderTypes.entityCutout(texture(name)), light, OverlayTexture.pack(0, s.hasRedOverlay ? 3 : 10), null);
        pose.popPose();
    }

    /** How long this one's Breastplate has been dull, counted from when it was first seen so: the server only says that it is. */
    static float dull(LivingEntity e, ItemStack plate, float partial) {
        if (!plate.getOrDefault(Relics.DULL.get(), false)) {
            DULLED.remove(e.getId());
            return -1;
        }
        long now = e.level().getGameTime(), since = DULLED.computeIfAbsent(e.getId(), id -> now);
        if (now < since || now > since + BreastplateItem.DULL + 40) DULLED.put(e.getId(), since = now);
        return Math.min(now - since + partial, BreastplateItem.DULL - 1);
    }

    /** A thread of soot is always going up from the stopper, and is gone below the heart. */
    void jar(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, int light) {
        String shape = over("jar", s.legsEquipment, EquipmentSlot.LEGS);
        on(pose, out, model.body, shape, "soot_jar", light, s);
        float off = shape.equals("jar") ? BARE : OVER;
        pose.pushPose();
        model.body.translateAndRotate(pose);
        for (int i = 0; i < 7; i++) {
            float up = Mth.frac(s.ageInTicks / 50 + i / 7f), size = (1 - up) * 1.1f + 0.35f;
            pose.pushPose();
            pose.translate((JAR_X / 2 + Mth.sin(up * 7 + s.ageInTicks * 0.05f) * up * 0.8f) / 16, (9 - up * 3.6f) / 16, (-3.3f - off - up * 0.5f) / 16);
            pose.scale(size, size, size);
            draw(pose, out, "mote", texture("soot_jar"), light, s);
            pose.popPose();
        }
        pose.popPose();
    }

    /** With a stud alight for each of the {@code sparks} it holds. */
    void thunder(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, int light, int sparks) {
        String shape = slim ? "thunder_slim" : "thunder";
        on(pose, out, model.rightArm, shape, "thunder_band", light, s);
        if (sparks < 1) return;
        pose.pushPose();
        model.rightArm.translateAndRotate(pose);
        // A spark is never quite still.
        int bright = 215 + Mth.floor(40 * Mth.sin(s.ageInTicks * 1.7f) * Mth.sin(s.ageInTicks * 0.9f));
        out.order(2).submitModelPart(root.getChild(shape), pose, RenderTypes.entityTranslucentEmissive(texture("thunder_band_glow_" + Math.min(3, sparks))), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, null, bright << 24 | 0xFFFFFF);
        pose.popPose();
    }

    /** The first ring goes on the right hand, the second on the left. {@code name} is the ring's own. */
    void ring(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, int light, String name, boolean left) {
        on(pose, out, left ? model.leftArm : model.rightArm, (left ? "ring_left" : "ring_right") + (slim ? "_slim" : ""), name, light, s);
    }

    void scarabs(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, int light, boolean two, boolean necklace) {
        on(pose, out, model.body, onChest(two ? "scarabs" : "scarab", s) + (necklace && !robed(s) ? "_low" : ""), "heart_scarab", light, s);
    }

    private static boolean robed(HumanoidRenderState s) {
        return s.chestEquipment.is(Relics.BREASTPLATE_OF_JUDGMENT.get());
    }

    private static String onChest(String shape, HumanoidRenderState s) {
        return robed(s) ? shape + "_sash" : over(shape, s.chestEquipment, EquipmentSlot.CHEST);
    }

    private static String over(String shape, net.minecraft.world.item.ItemStack armor, EquipmentSlot slot) {
        return HumanoidArmorLayer.shouldRender(armor, slot) ? shape + "_over" : shape;
    }

    private static Identifier texture(String name) {
        return DarkTorchMod.id("textures/entity/relic/" + name + ".png");
    }

    private void on(PoseStack pose, SubmitNodeCollector out, ModelPart body, String shape, String name, int light, HumanoidRenderState s) {
        pose.pushPose();
        body.translateAndRotate(pose);
        draw(pose, out, shape, texture(name), light, s);
        pose.popPose();
    }

    private void draw(PoseStack pose, SubmitNodeCollector out, String shape, Identifier texture, int light, HumanoidRenderState s) {
        RenderType type = RenderTypes.entityCutout(texture);
        out.order(1).submitModelPart(root.getChild(shape), pose, type, light, OverlayTexture.pack(0, s.hasRedOverlay ? 3 : 10), null);
    }
}
