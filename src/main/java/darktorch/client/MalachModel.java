package darktorch.client;

import darktorch.abyss.CityPlan.Arms;
import darktorch.abyss.mob.Malach;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * A stand-in for the stone angels until the finished model comes: a robed figure with folded wings and whatever it was
 * carved holding. Everything it needs to know is in {@link State}, so a new model can take this one's place.
 */
public class MalachModel extends EntityModel<MalachModel.State> {
    public static class State extends LivingEntityRenderState {
        public Arms arms = Arms.SWORD;
        public Malach.State does = Malach.State.STONE;
        public int wear;
        public boolean living;
        /** How far from stone it is, 0 to 1, and how far through a blow, in ticks (0 for none). */
        public float warm, blow;
        /** Which of the four ways it was carved to stand. */
        public int stance;
    }

    private final ModelPart body, head, left, right, leftWing, rightWing, sword, shield, spear, bow, trumpet, censer;

    public MalachModel(ModelPart root) {
        super(root);
        body = root.getChild("body");
        head = body.getChild("head");
        left = body.getChild("left_arm");
        right = body.getChild("right_arm");
        leftWing = body.getChild("left_wing");
        rightWing = body.getChild("right_wing");
        sword = right.getChild("sword");
        spear = right.getChild("spear");
        trumpet = right.getChild("trumpet");
        censer = right.getChild("censer");
        shield = left.getChild("shield");
        bow = left.getChild("bow");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6, 0, -5, 12, 14, 10)
                .texOffs(0, 26).addBox(-7, 12, -6, 14, 12, 12)
                .texOffs(56, 0).addBox(-6, -16, -4, 12, 16, 8)
                .texOffs(56, 26).addBox(-6.5f, -2, -4.5f, 13, 3, 9), PartPose.ZERO);
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-4, -9, -4, 8, 9, 8)
                .texOffs(104, 20).addBox(-4.5f, -10, -3.5f, 9, 9, 8.5f - 0.5f)
                .texOffs(140, 0).addBox(-2, 0, -2, 4, 2, 4), PartPose.offset(0, -18, 0));
        head.addOrReplaceChild("halo", CubeListBuilder.create()
                .texOffs(140, 10).addBox(-6, -17, 4.5f, 12, 1, 1).texOffs(140, 10).addBox(-6, -5, 4.5f, 12, 1, 1)
                .texOffs(140, 14).addBox(-7, -16, 4.5f, 1, 11, 1).texOffs(140, 14).addBox(6, -16, 4.5f, 1, 11, 1), PartPose.ZERO);
        for (int side = -1; side <= 1; side += 2) {
            String name = side > 0 ? "left" : "right";
            PartDefinition arm = body.addOrReplaceChild(name + "_arm", CubeListBuilder.create().mirror(side > 0)
                    .texOffs(160, 0).addBox(-2.5f, -3, -3, 5, 6, 6)
                    .texOffs(160, 14).addBox(-2, 3, -2.5f, 4, 13, 5)
                    .texOffs(184, 0).addBox(-1.5f, 16, -1.5f, 3, 3, 3), PartPose.offset(side * 8, -13, 0));
            PartDefinition wing = body.addOrReplaceChild(name + "_wing", CubeListBuilder.create().mirror(side > 0)
                    .texOffs(0, 52).addBox(side > 0 ? 0 : -10, -9, 0, 10, 8, 2), PartPose.offset(side * 2, -10, 4));
            for (int f = 0; f < 5; f++)
                wing.addOrReplaceChild("feather" + f, CubeListBuilder.create().mirror(side > 0).texOffs(26 + (f % 2) * 12, 52).addBox(-2.5f, 0, 0, 5, 34 - f * 5, 1),
                        PartPose.offsetAndRotation(side * (9 - f * 1.9f), -5 + f * 0.6f, 0.4f + f * 0.3f, 0.05f, 0, side * (-0.13f + f * 0.07f)));
            if (side < 0) {
                arm.addOrReplaceChild("sword", CubeListBuilder.create()
                        .texOffs(200, 0).addBox(-1, -8, -1, 2, 7, 2).texOffs(200, 10).addBox(-6, -1, -1, 12, 2, 2)
                        .texOffs(230, 0).addBox(-1.5f, 1, -0.5f, 3, 34, 1), PartPose.offset(0, 17.5f, 0));
                arm.addOrReplaceChild("spear", CubeListBuilder.create()
                        .texOffs(240, 0).addBox(-0.5f, -44, -0.5f, 1, 62, 1).texOffs(200, 16).addBox(-2, -52, -0.5f, 4, 9, 1), PartPose.offset(0, 17.5f, 0));
                arm.addOrReplaceChild("trumpet", CubeListBuilder.create()
                        .texOffs(246, 0).addBox(-0.5f, -30, -0.5f, 1, 34, 1).texOffs(200, 28).addBox(-2.5f, -35, -2.5f, 5, 5, 5), PartPose.offset(0, 17.5f, 0));
                arm.addOrReplaceChild("censer", CubeListBuilder.create()
                        .texOffs(250, 0).addBox(-0.5f, 0, -0.5f, 1, 14, 1).texOffs(200, 40).addBox(-2.5f, 14, -2.5f, 5, 5, 5), PartPose.offset(0, 18, 0));
            } else {
                arm.addOrReplaceChild("shield", CubeListBuilder.create().mirror(false)
                        .texOffs(64, 52).addBox(-7, -18, -2, 14, 34, 2), PartPose.offset(-3, 14, -4));
                arm.addOrReplaceChild("bow", CubeListBuilder.create().mirror(false)
                        .texOffs(98, 52).addBox(-0.5f, -7, -1, 1, 14, 2).texOffs(106, 52).addBox(-0.5f, -19, 0, 1, 13, 2).texOffs(106, 52).addBox(-0.5f, 6, 0, 1, 13, 2)
                        .texOffs(114, 52).addBox(0, -19, 2, 0.2f, 38, 0.2f), PartPose.offsetAndRotation(0, 18, 0, 1.4f, 0, 0));
            }
        }
        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public void setupAnim(State s) {
        super.setupAnim(s);
        head.visible = s.wear < 2;
        head.getChild("halo").visible = s.living || s.warm > 0.8f;
        // Time and weather take a wing first.
        boolean cropped = s.wear > 0 && s.stance % 2 == 1;
        for (int f = 0; f < 4; f++) (s.stance < 2 ? leftWing : rightWing).getChild("feather" + f).visible = !cropped || f > 2;
        sword.visible = s.arms == Arms.SWORD;
        spear.visible = s.arms == Arms.SPEAR;
        trumpet.visible = s.arms == Arms.TRUMPET;
        censer.visible = s.arms == Arms.CENSER;
        shield.visible = s.arms == Arms.SHIELD;
        bow.visible = s.arms == Arms.BOW;
        boolean moving = s.does == Malach.State.AWAKE || s.does == Malach.State.HOME;
        float t = s.ageInTicks, wide = moving ? 1 : 0;
        // As carved.
        switch (s.arms) {
            case SWORD -> {
                right.xRot = -0.72f;
                right.yRot = -0.42f;
                left.xRot = -0.72f;
                left.yRot = 0.5f;
                sword.xRot = 0.72f;
                sword.zRot = -0.1f;
            }
            case SHIELD -> {
                left.xRot = -0.3f;
                left.yRot = 0.3f;
                right.xRot = -0.15f;
            }
            case SPEAR -> {
                right.xRot = -0.55f;
                right.zRot = 0.12f;
                spear.xRot = 0.55f;
            }
            case BOW -> {
                left.xRot = -1.45f;
                left.yRot = -0.1f;
                right.xRot = -1.35f;
                right.yRot = -0.55f;
            }
            case TRUMPET -> {
                right.xRot = s.stance % 2 == 0 ? -2.4f : -0.3f;
                right.yRot = -0.3f;
                trumpet.xRot = s.stance % 2 == 0 ? 0.9f : 0.3f;
            }
            case CENSER -> {
                right.xRot = -0.9f;
                censer.xRot = 0.9f;
                left.xRot = -0.5f;
                left.yRot = 0.5f;
            }
        }
        head.xRot = s.does == Malach.State.KNEEL ? 0.6f : moving ? s.xRot * 0.015f : 0.12f + s.stance * 0.07f;
        head.yRot = moving ? s.yRot * 0.0174f * 0.6f : (s.stance - 1.5f) * 0.12f;
        float beat = (float) Math.sin(t * 0.2f);
        leftWing.yRot = -0.35f - wide * (0.45f + beat * 0.35f);
        rightWing.yRot = -leftWing.yRot;
        leftWing.zRot = -wide * (0.35f + beat * 0.12f);
        rightWing.zRot = -leftWing.zRot;
        if (moving) body.xRot = 0.12f;
        if (s.does == Malach.State.KNEEL) {
            body.xRot = 0.32f;
            body.y = 7;
        }
        if (s.does == Malach.State.STIRRING) {
            float shake = (float) Math.sin(t * 2.6f) * 0.02f;
            body.zRot = shake;
            head.yRot += shake * 3;
        }
        if (moving && s.blow <= 0 && s.arms == Arms.SWORD) {
            right.xRot = -1.0f + beat * 0.06f;
            right.yRot = -0.1f;
            sword.xRot = -1.0f;
            left.xRot = 0.2f;
            left.yRot = 0;
        }
        if (moving && s.blow <= 0 && s.arms == Arms.SPEAR) {
            right.xRot = -0.9f;
            spear.xRot = 2.3f;
        }
        if (s.blow > 0) blow(s);
    }

    /** Drawn back slowly, then through all at once. */
    private void blow(State s) {
        float back = Math.min(1, s.blow / (Malach.WIND - 3f)), hit = net.minecraft.util.Mth.clamp((s.blow - Malach.WIND + 3) / 5f, 0, 1), after = net.minecraft.util.Mth.clamp((s.blow - Malach.SWING) / 12f, 0, 1);
        back = back * back * (3 - 2 * back);
        switch (s.arms) {
            case SWORD -> {
                right.xRot = net.minecraft.util.Mth.lerp(hit, -1 - 1.9f * back, -0.5f);
                right.yRot = net.minecraft.util.Mth.lerp(hit, 0.6f * back, -1.0f);
                sword.xRot = net.minecraft.util.Mth.lerp(hit, -1.0f - 0.5f * back, -1.6f);
                body.yRot = net.minecraft.util.Mth.lerp(hit, 0.5f * back, -0.5f) * (1 - after);
                left.xRot = 0.2f;
                left.yRot = 0;
            }
            case SPEAR -> {
                right.xRot = net.minecraft.util.Mth.lerp(hit, -0.4f + 0.6f * back, -1.5f);
                spear.xRot = -right.xRot + 1.6f;
                spear.z = net.minecraft.util.Mth.lerp(hit, 10 * back, -12) * (1 - after);
                body.yRot = net.minecraft.util.Mth.lerp(hit, 0.35f * back, -0.25f) * (1 - after);
            }
            case SHIELD -> {
                left.xRot = net.minecraft.util.Mth.lerp(hit, -0.3f + 0.4f * back, -1.3f) * (1 - after * 0.6f);
                shield.xRot = -left.xRot;
                body.xRot = 0.12f + hit * 0.25f * (1 - after);
            }
            case TRUMPET -> {
                right.xRot = -1.9f;
                trumpet.xRot = 0.4f;
                head.xRot = -0.35f;
            }
            default -> {}
        }
    }
}
