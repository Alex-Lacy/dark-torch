// Written by tools/sculpt.py from tools/creatures/great_hermit.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A crab that wears a house. */
public class HermitTubModel extends EntityModel<LivingEntityRenderState> {
    public HermitTubModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, -12F, 0F));
        PartDefinition crab = body.addOrReplaceChild("crab",
                CubeListBuilder.create()
                        .texOffs(166, 74).addBox(-17F, -8F, -14F, 34F, 16F, 30F)
                        .texOffs(212, 127).addBox(-20F, -5F, -8F, 40F, 11F, 20F)
                        .texOffs(110, 163).addBox(-12F, -10F, -10F, 24F, 4F, 20F)
                        .texOffs(454, 230).addBox(-10F, -2F, -18F, 20F, 8F, 5F)
                        .texOffs(310, 276).addBox(-7F, 5F, -17F, 14F, 4F, 4F),
                PartPose.offset(0F, 0F, -20F));
        PartDefinition stalkLeft = crab.addOrReplaceChild("stalk_left",
                CubeListBuilder.create()
                        .texOffs(490, 0).addBox(-1.5F, -16F, -1.5F, 3F, 17F, 3F),
                PartPose.offsetAndRotation(6F, -8F, -13F, 0.27925F, 0F, 0.20944F));
        stalkLeft.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(166, 262).addBox(-3F, -6F, -3F, 6F, 7F, 6F)
                        .texOffs(506, 74).addBox(-1.5F, -5F, -3.6F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        crab.addOrReplaceChild("feeler_left",
                CubeListBuilder.create()
                        .texOffs(434, 74).addBox(-0.5F, -0.5F, -34F, 1F, 1F, 35F),
                PartPose.offsetAndRotation(10F, -4F, -17F, -0.41888F, -0.41888F, 0F));
        PartDefinition leg0Left = crab.addOrReplaceChild("leg_0_left",
                CubeListBuilder.create()
                        .texOffs(274, 190).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(250, 163).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, -8F, 0F, 0.5236F, -0.62832F));
        PartDefinition shin0Left = leg0Left.addOrReplaceChild("shin_0_left",
                CubeListBuilder.create()
                        .texOffs(220, 230).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(504, 230).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(224, 286).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(232, 286).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(240, 286).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin0Left.addOrReplaceChild("toe_0_left",
                CubeListBuilder.create()
                        .texOffs(288, 262).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(430, 276).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg1Left = crab.addOrReplaceChild("leg_1_left",
                CubeListBuilder.create()
                        .texOffs(384, 190).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(292, 163).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 0F, 0F, 0.13963F, -0.62832F));
        PartDefinition shin1Left = leg1Left.addOrReplaceChild("shin_1_left",
                CubeListBuilder.create()
                        .texOffs(322, 230).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(248, 286).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(256, 286).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(264, 286).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(272, 286).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin1Left.addOrReplaceChild("toe_1_left",
                CubeListBuilder.create()
                        .texOffs(350, 262).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(456, 276).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg2Left = crab.addOrReplaceChild("leg_2_left",
                CubeListBuilder.create()
                        .texOffs(0, 212).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(334, 163).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 8F, 0F, -0.24435F, -0.62832F));
        PartDefinition shin2Left = leg2Left.addOrReplaceChild("shin_2_left",
                CubeListBuilder.create()
                        .texOffs(0, 248).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(280, 286).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(288, 286).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(296, 286).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(304, 286).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin2Left.addOrReplaceChild("toe_2_left",
                CubeListBuilder.create()
                        .texOffs(412, 262).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(482, 276).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg3Left = crab.addOrReplaceChild("leg_3_left",
                CubeListBuilder.create()
                        .texOffs(110, 212).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(376, 163).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 16F, 0F, -0.62832F, -0.62832F));
        PartDefinition shin3Left = leg3Left.addOrReplaceChild("shin_3_left",
                CubeListBuilder.create()
                        .texOffs(102, 248).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(312, 286).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(320, 286).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(328, 286).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(336, 286).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin3Left.addOrReplaceChild("toe_3_left",
                CubeListBuilder.create()
                        .texOffs(0, 276).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(84, 286).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition stalkRight = crab.addOrReplaceChild("stalk_right",
                CubeListBuilder.create()
                        .texOffs(500, 127).addBox(-1.5F, -16F, -1.5F, 3F, 17F, 3F),
                PartPose.offsetAndRotation(-6F, -8F, -13F, 0.27925F, 0F, -0.20944F));
        stalkRight.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(190, 262).addBox(-3F, -6F, -3F, 6F, 7F, 6F)
                        .texOffs(472, 286).addBox(-1.5F, -5F, -3.6F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        crab.addOrReplaceChild("feeler_right",
                CubeListBuilder.create()
                        .texOffs(0, 127).addBox(-0.5F, -0.5F, -34F, 1F, 1F, 35F),
                PartPose.offsetAndRotation(-10F, -4F, -17F, -0.41888F, 0.41888F, 0F));
        PartDefinition leg0Right = crab.addOrReplaceChild("leg_0_right",
                CubeListBuilder.create()
                        .texOffs(220, 212).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(418, 163).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, -8F, 0F, -0.5236F, 0.62832F));
        PartDefinition shin0Right = leg0Right.addOrReplaceChild("shin_0_right",
                CubeListBuilder.create()
                        .texOffs(204, 248).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(344, 286).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(352, 286).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(360, 286).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(368, 286).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin0Right.addOrReplaceChild("toe_0_right",
                CubeListBuilder.create()
                        .texOffs(62, 276).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(110, 286).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg1Right = crab.addOrReplaceChild("leg_1_right",
                CubeListBuilder.create()
                        .texOffs(330, 212).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(460, 163).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 0F, 0F, -0.13963F, 0.62832F));
        PartDefinition shin1Right = leg1Right.addOrReplaceChild("shin_1_right",
                CubeListBuilder.create()
                        .texOffs(306, 248).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(376, 286).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(384, 286).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(392, 286).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(400, 286).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin1Right.addOrReplaceChild("toe_1_right",
                CubeListBuilder.create()
                        .texOffs(124, 276).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(136, 286).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg2Right = crab.addOrReplaceChild("leg_2_right",
                CubeListBuilder.create()
                        .texOffs(0, 230).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(0, 190).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 8F, 0F, 0.24435F, 0.62832F));
        PartDefinition shin2Right = leg2Right.addOrReplaceChild("shin_2_right",
                CubeListBuilder.create()
                        .texOffs(408, 248).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(408, 286).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(416, 286).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(424, 286).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(432, 286).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin2Right.addOrReplaceChild("toe_2_right",
                CubeListBuilder.create()
                        .texOffs(186, 276).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(162, 286).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg3Right = crab.addOrReplaceChild("leg_3_right",
                CubeListBuilder.create()
                        .texOffs(110, 230).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(42, 190).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 16F, 0F, 0.62832F, 0.62832F));
        PartDefinition shin3Right = leg3Right.addOrReplaceChild("shin_3_right",
                CubeListBuilder.create()
                        .texOffs(0, 262).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(440, 286).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(448, 286).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(456, 286).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(464, 286).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin3Right.addOrReplaceChild("toe_3_right",
                CubeListBuilder.create()
                        .texOffs(248, 276).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(188, 286).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition arm = crab.addOrReplaceChild("arm",
                CubeListBuilder.create()
                        .texOffs(72, 127).addBox(-3F, -5F, -20F, 11F, 10F, 24F),
                PartPose.offsetAndRotation(15F, 1F, -13F, 0F, -0.59341F, 0F));
        PartDefinition greatClaw = arm.addOrReplaceChild("great_claw",
                CubeListBuilder.create()
                        .texOffs(106, 74).addBox(-6F, -18F, -14F, 14F, 32F, 16F)
                        .texOffs(294, 74).addBox(-5F, -20F, -26F, 12F, 26F, 14F)
                        .texOffs(394, 127).addBox(-4F, -21F, -36F, 9F, 18F, 12F)
                        .texOffs(440, 212).addBox(-3F, -21F, -42F, 6F, 10F, 8F)
                        .texOffs(502, 0).addBox(-7.6F, -14F, -10F, 2F, 3F, 3F)
                        .texOffs(502, 163).addBox(-7.6F, -8F, -6F, 2F, 3F, 3F)
                        .texOffs(490, 262).addBox(-7.6F, -2F, -10F, 2F, 3F, 3F)
                        .texOffs(500, 262).addBox(-7.6F, 4F, -6F, 2F, 3F, 3F)
                        .texOffs(214, 286).addBox(-7.6F, 10F, -10F, 2F, 3F, 3F),
                PartPose.offsetAndRotation(3F, 0F, -19F, 0F, 0.87266F, 0F));
        greatClaw.addOrReplaceChild("thumb",
                CubeListBuilder.create()
                        .texOffs(332, 127).addBox(-4F, -1F, -20F, 9F, 9F, 22F)
                        .texOffs(468, 212).addBox(-3F, -4F, -26F, 7F, 9F, 9F),
                PartPose.offsetAndRotation(1F, 5F, -15F, -0.17453F, 0F, 0F));
        PartDefinition littleArm = crab.addOrReplaceChild("little_arm",
                CubeListBuilder.create()
                        .texOffs(58, 163).addBox(-5F, -4F, -16F, 8F, 8F, 18F),
                PartPose.offsetAndRotation(-14F, 2F, -13F, 0F, 0.45379F, 0F));
        PartDefinition littleClaw = littleArm.addOrReplaceChild("little_claw",
                CubeListBuilder.create()
                        .texOffs(194, 190).addBox(-4F, -5F, -11F, 8F, 9F, 12F)
                        .texOffs(214, 262).addBox(-3F, -5F, -18F, 5F, 4F, 8F),
                PartPose.offsetAndRotation(-1F, 0F, -16F, 0F, -0.69813F, 0F));
        littleClaw.addOrReplaceChild("little_thumb",
                CubeListBuilder.create()
                        .texOffs(424, 230).addBox(-3F, -1F, -9F, 5F, 4F, 10F),
                PartPose.offsetAndRotation(0F, 2F, -9F, -0.13963F, 0F, 0F));
        PartDefinition coil0 = body.addOrReplaceChild("coil_0",
                CubeListBuilder.create()
                        .texOffs(346, 74).addBox(-13F, -10F, -2F, 26F, 20F, 18F),
                PartPose.offsetAndRotation(0F, 0F, -6F, 0.13963F, 0F, 0F));
        PartDefinition coil1 = coil0.addOrReplaceChild("coil_1",
                CubeListBuilder.create()
                        .texOffs(142, 127).addBox(-10.5F, -8.82F, -2F, 21F, 18F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 15F, -0.27925F, 0.22689F, 0F));
        PartDefinition coil2 = coil1.addOrReplaceChild("coil_2",
                CubeListBuilder.create()
                        .texOffs(436, 127).addBox(-9F, -7.56F, -2F, 18F, 15F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, -0.27925F, 0.27925F, 0F));
        PartDefinition coil3 = coil2.addOrReplaceChild("coil_3",
                CubeListBuilder.create()
                        .texOffs(0, 163).addBox(-7.5F, -6.3F, -2F, 15F, 13F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, -0.27925F, 0.33161F, 0F));
        PartDefinition coil4 = coil3.addOrReplaceChild("coil_4",
                CubeListBuilder.create()
                        .texOffs(198, 163).addBox(-6F, -5.04F, -2F, 12F, 10F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, -0.27925F, 0.38397F, 0F));
        PartDefinition coil5 = coil4.addOrReplaceChild("coil_5",
                CubeListBuilder.create()
                        .texOffs(84, 190).addBox(-4.5F, -3.78F, -2F, 9F, 8F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, -0.27925F, 0.43633F, 0F));
        PartDefinition coil6 = coil5.addOrReplaceChild("coil_6",
                CubeListBuilder.create()
                        .texOffs(234, 190).addBox(-3F, -2.52F, -2F, 6F, 5F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, -0.27925F, 0.48869F, 0F));
        coil6.addOrReplaceChild("hook",
                CubeListBuilder.create()
                        .texOffs(474, 262).addBox(-3F, -2F, 0F, 3F, 5F, 5F)
                        .texOffs(500, 212).addBox(1F, -2F, 0F, 2F, 4F, 4F),
                PartPose.offset(0F, 0F, 11F));
        body.addOrReplaceChild("house",
                CubeListBuilder.create()
                        .texOffs(224, 0).addBox(-15F, -12F, -24F, 30F, 3F, 50F)
                        .texOffs(0, 0).addBox(-17F, -11F, -26F, 2F, 20F, 54F)
                        .texOffs(112, 0).addBox(15F, -11F, -26F, 2F, 20F, 54F)
                        .texOffs(130, 190).addBox(-15F, -11F, 26F, 30F, 20F, 2F)
                        .texOffs(102, 262).addBox(-15F, -11F, -26F, 30F, 12F, 2F)
                        .texOffs(346, 276).addBox(-19F, 7F, -28F, 38F, 3F, 4F)
                        .texOffs(0, 286).addBox(-19F, 7F, 26F, 38F, 3F, 4F)
                        .texOffs(384, 0).addBox(-19F, 7F, -24F, 3F, 3F, 50F)
                        .texOffs(0, 74).addBox(16F, 7F, -24F, 3F, 3F, 50F)
                        .texOffs(494, 190).addBox(-14F, -20F, -22F, 4F, 8F, 4F)
                        .texOffs(240, 262).addBox(-14F, -20F, 20F, 4F, 8F, 4F)
                        .texOffs(256, 262).addBox(10F, -20F, -22F, 4F, 8F, 4F)
                        .texOffs(272, 262).addBox(10F, -20F, 20F, 4F, 8F, 4F),
                PartPose.offsetAndRotation(0F, -8F, 12F, -0.24435F, 0F, 0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
