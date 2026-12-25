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
public class HermitBoatModel extends EntityModel<LivingEntityRenderState> {
    public HermitBoatModel(ModelPart root) {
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
                        .texOffs(0, 202).addBox(-17F, -8F, -14F, 34F, 16F, 30F)
                        .texOffs(70, 248).addBox(-20F, -5F, -8F, 40F, 11F, 20F)
                        .texOffs(52, 280).addBox(-12F, -10F, -10F, 24F, 4F, 20F)
                        .texOffs(440, 328).addBox(-10F, -2F, -18F, 20F, 8F, 5F)
                        .texOffs(274, 392).addBox(-7F, 5F, -17F, 14F, 4F, 4F),
                PartPose.offset(0F, 0F, -20F));
        PartDefinition stalkLeft = crab.addOrReplaceChild("stalk_left",
                CubeListBuilder.create()
                        .texOffs(498, 0).addBox(-1.5F, -16F, -1.5F, 3F, 17F, 3F),
                PartPose.offsetAndRotation(6F, -8F, -13F, 0.27925F, 0F, 0.20944F));
        stalkLeft.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(432, 346).addBox(-3F, -6F, -3F, 6F, 7F, 6F)
                        .texOffs(506, 328).addBox(-1.5F, -5F, -3.6F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        crab.addOrReplaceChild("feeler_left",
                CubeListBuilder.create()
                        .texOffs(268, 202).addBox(-0.5F, -0.5F, -34F, 1F, 1F, 35F),
                PartPose.offsetAndRotation(10F, -4F, -17F, -0.41888F, -0.41888F, 0F));
        PartDefinition leg0Left = crab.addOrReplaceChild("leg_0_left",
                CubeListBuilder.create()
                        .texOffs(294, 306).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(342, 280).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, -8F, 0F, 0.5236F, -0.62832F));
        PartDefinition shin0Left = leg0Left.addOrReplaceChild("shin_0_left",
                CubeListBuilder.create()
                        .texOffs(330, 346).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(504, 378).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(214, 402).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(222, 402).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(230, 402).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin0Left.addOrReplaceChild("toe_0_left",
                CubeListBuilder.create()
                        .texOffs(204, 378).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(358, 392).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg1Left = crab.addOrReplaceChild("leg_1_left",
                CubeListBuilder.create()
                        .texOffs(0, 328).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(384, 280).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 0F, 0F, 0.13963F, -0.62832F));
        PartDefinition shin1Left = leg1Left.addOrReplaceChild("shin_1_left",
                CubeListBuilder.create()
                        .texOffs(0, 364).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(238, 402).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(246, 402).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(254, 402).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(262, 402).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin1Left.addOrReplaceChild("toe_1_left",
                CubeListBuilder.create()
                        .texOffs(266, 378).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(384, 392).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg2Left = crab.addOrReplaceChild("leg_2_left",
                CubeListBuilder.create()
                        .texOffs(110, 328).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(426, 280).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 8F, 0F, -0.24435F, -0.62832F));
        PartDefinition shin2Left = leg2Left.addOrReplaceChild("shin_2_left",
                CubeListBuilder.create()
                        .texOffs(102, 364).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(270, 402).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(278, 402).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(286, 402).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(294, 402).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin2Left.addOrReplaceChild("toe_2_left",
                CubeListBuilder.create()
                        .texOffs(328, 378).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(410, 392).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg3Left = crab.addOrReplaceChild("leg_3_left",
                CubeListBuilder.create()
                        .texOffs(220, 328).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(468, 280).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 16F, 0F, -0.62832F, -0.62832F));
        PartDefinition shin3Left = leg3Left.addOrReplaceChild("shin_3_left",
                CubeListBuilder.create()
                        .texOffs(204, 364).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(302, 402).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(310, 402).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(318, 402).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(326, 402).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin3Left.addOrReplaceChild("toe_3_left",
                CubeListBuilder.create()
                        .texOffs(390, 378).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(436, 392).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition stalkRight = crab.addOrReplaceChild("stalk_right",
                CubeListBuilder.create()
                        .texOffs(490, 106).addBox(-1.5F, -16F, -1.5F, 3F, 17F, 3F),
                PartPose.offsetAndRotation(-6F, -8F, -13F, 0.27925F, 0F, -0.20944F));
        stalkRight.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(456, 346).addBox(-3F, -6F, -3F, 6F, 7F, 6F)
                        .texOffs(506, 346).addBox(-1.5F, -5F, -3.6F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        crab.addOrReplaceChild("feeler_right",
                CubeListBuilder.create()
                        .texOffs(340, 202).addBox(-0.5F, -0.5F, -34F, 1F, 1F, 35F),
                PartPose.offsetAndRotation(-10F, -4F, -17F, -0.41888F, 0.41888F, 0F));
        PartDefinition leg0Right = crab.addOrReplaceChild("leg_0_right",
                CubeListBuilder.create()
                        .texOffs(330, 328).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(0, 306).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, -8F, 0F, -0.5236F, 0.62832F));
        PartDefinition shin0Right = leg0Right.addOrReplaceChild("shin_0_right",
                CubeListBuilder.create()
                        .texOffs(306, 364).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(334, 402).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(342, 402).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(350, 402).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(358, 402).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin0Right.addOrReplaceChild("toe_0_right",
                CubeListBuilder.create()
                        .texOffs(0, 392).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(462, 392).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg1Right = crab.addOrReplaceChild("leg_1_right",
                CubeListBuilder.create()
                        .texOffs(0, 346).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(42, 306).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 0F, 0F, -0.13963F, 0.62832F));
        PartDefinition shin1Right = leg1Right.addOrReplaceChild("shin_1_right",
                CubeListBuilder.create()
                        .texOffs(408, 364).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(366, 402).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(374, 402).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(382, 402).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(390, 402).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin1Right.addOrReplaceChild("toe_1_right",
                CubeListBuilder.create()
                        .texOffs(62, 392).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(0, 402).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg2Right = crab.addOrReplaceChild("leg_2_right",
                CubeListBuilder.create()
                        .texOffs(110, 346).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(84, 306).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 8F, 0F, 0.24435F, 0.62832F));
        PartDefinition shin2Right = leg2Right.addOrReplaceChild("shin_2_right",
                CubeListBuilder.create()
                        .texOffs(0, 378).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(398, 402).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(406, 402).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(414, 402).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(422, 402).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin2Right.addOrReplaceChild("toe_2_right",
                CubeListBuilder.create()
                        .texOffs(124, 392).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(26, 402).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg3Right = crab.addOrReplaceChild("leg_3_right",
                CubeListBuilder.create()
                        .texOffs(220, 346).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(126, 306).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 16F, 0F, 0.62832F, 0.62832F));
        PartDefinition shin3Right = leg3Right.addOrReplaceChild("shin_3_right",
                CubeListBuilder.create()
                        .texOffs(102, 378).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(430, 402).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(438, 402).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(446, 402).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(454, 402).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin3Right.addOrReplaceChild("toe_3_right",
                CubeListBuilder.create()
                        .texOffs(186, 392).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(52, 402).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition arm = crab.addOrReplaceChild("arm",
                CubeListBuilder.create()
                        .texOffs(412, 202).addBox(-3F, -5F, -20F, 11F, 10F, 24F),
                PartPose.offsetAndRotation(15F, 1F, -13F, 0F, -0.59341F, 0F));
        PartDefinition greatClaw = arm.addOrReplaceChild("great_claw",
                CubeListBuilder.create()
                        .texOffs(430, 106).addBox(-6F, -18F, -14F, 14F, 32F, 16F)
                        .texOffs(128, 202).addBox(-5F, -20F, -26F, 12F, 26F, 14F)
                        .texOffs(252, 248).addBox(-4F, -21F, -36F, 9F, 18F, 12F)
                        .texOffs(482, 202).addBox(-3F, -21F, -42F, 6F, 10F, 8F)
                        .texOffs(502, 106).addBox(-7.6F, -14F, -10F, 2F, 3F, 3F)
                        .texOffs(488, 392).addBox(-7.6F, -8F, -6F, 2F, 3F, 3F)
                        .texOffs(498, 392).addBox(-7.6F, -2F, -10F, 2F, 3F, 3F)
                        .texOffs(78, 402).addBox(-7.6F, 4F, -6F, 2F, 3F, 3F)
                        .texOffs(88, 402).addBox(-7.6F, 10F, -10F, 2F, 3F, 3F),
                PartPose.offsetAndRotation(3F, 0F, -19F, 0F, 0.87266F, 0F));
        greatClaw.addOrReplaceChild("thumb",
                CubeListBuilder.create()
                        .texOffs(190, 248).addBox(-4F, -1F, -20F, 9F, 9F, 22F)
                        .texOffs(404, 306).addBox(-3F, -4F, -26F, 7F, 9F, 9F),
                PartPose.offsetAndRotation(1F, 5F, -15F, -0.17453F, 0F, 0F));
        PartDefinition littleArm = crab.addOrReplaceChild("little_arm",
                CubeListBuilder.create()
                        .texOffs(0, 280).addBox(-5F, -4F, -16F, 8F, 8F, 18F),
                PartPose.offsetAndRotation(-14F, 2F, -13F, 0F, 0.45379F, 0F));
        PartDefinition littleClaw = littleArm.addOrReplaceChild("little_claw",
                CubeListBuilder.create()
                        .texOffs(214, 306).addBox(-4F, -5F, -11F, 8F, 9F, 12F)
                        .texOffs(480, 346).addBox(-3F, -5F, -18F, 5F, 4F, 8F),
                PartPose.offsetAndRotation(-1F, 0F, -16F, 0F, -0.69813F, 0F));
        littleClaw.addOrReplaceChild("little_thumb",
                CubeListBuilder.create()
                        .texOffs(482, 306).addBox(-3F, -1F, -9F, 5F, 4F, 10F),
                PartPose.offsetAndRotation(0F, 2F, -9F, -0.13963F, 0F, 0F));
        PartDefinition coil0 = body.addOrReplaceChild("coil_0",
                CubeListBuilder.create()
                        .texOffs(180, 202).addBox(-13F, -10F, -2F, 26F, 20F, 18F),
                PartPose.offsetAndRotation(0F, 0F, -6F, 0.13963F, 0F, 0F));
        PartDefinition coil1 = coil0.addOrReplaceChild("coil_1",
                CubeListBuilder.create()
                        .texOffs(0, 248).addBox(-10.5F, -8.82F, -2F, 21F, 18F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 15F, -0.27925F, 0.22689F, 0F));
        PartDefinition coil2 = coil1.addOrReplaceChild("coil_2",
                CubeListBuilder.create()
                        .texOffs(378, 248).addBox(-9F, -7.56F, -2F, 18F, 15F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, -0.27925F, 0.27925F, 0F));
        PartDefinition coil3 = coil2.addOrReplaceChild("coil_3",
                CubeListBuilder.create()
                        .texOffs(442, 248).addBox(-7.5F, -6.3F, -2F, 15F, 13F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, -0.27925F, 0.33161F, 0F));
        PartDefinition coil4 = coil3.addOrReplaceChild("coil_4",
                CubeListBuilder.create()
                        .texOffs(140, 280).addBox(-6F, -5.04F, -2F, 12F, 10F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, -0.27925F, 0.38397F, 0F));
        PartDefinition coil5 = coil4.addOrReplaceChild("coil_5",
                CubeListBuilder.create()
                        .texOffs(168, 306).addBox(-4.5F, -3.78F, -2F, 9F, 8F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, -0.27925F, 0.43633F, 0F));
        PartDefinition coil6 = coil5.addOrReplaceChild("coil_6",
                CubeListBuilder.create()
                        .texOffs(254, 306).addBox(-3F, -2.52F, -2F, 6F, 5F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, -0.27925F, 0.48869F, 0F));
        coil6.addOrReplaceChild("hook",
                CubeListBuilder.create()
                        .texOffs(490, 328).addBox(-3F, -2F, 0F, 3F, 5F, 5F)
                        .texOffs(500, 248).addBox(1F, -2F, 0F, 2F, 4F, 4F),
                PartPose.offset(0F, 0F, 11F));
        PartDefinition house = body.addOrReplaceChild("house",
                CubeListBuilder.create()
                        .texOffs(166, 106).addBox(-22F, -16F, -42F, 44F, 5F, 88F)
                        .texOffs(208, 0).addBox(-27F, -12F, -36F, 5F, 18F, 78F)
                        .texOffs(0, 106).addBox(22F, -12F, -36F, 5F, 18F, 78F)
                        .texOffs(294, 248).addBox(-15F, -14F, -52F, 30F, 18F, 12F)
                        .texOffs(192, 280).addBox(-8F, -12F, -60F, 16F, 14F, 10F)
                        .texOffs(244, 280).addBox(-22F, -12F, 40F, 44F, 18F, 5F)
                        .texOffs(0, 0).addBox(-2F, -21F, -54F, 4F, 6F, 100F)
                        .texOffs(98, 402).addBox(-27F, 4F, -36F, 54F, 2F, 4F),
                PartPose.offsetAndRotation(0F, -2F, 8F, -0.10472F, 0F, 0.12217F));
        house.addOrReplaceChild("barnacle_0",
                CubeListBuilder.create()
                        .texOffs(452, 378).addBox(-4F, -3F, -4F, 7F, 4F, 6F)
                        .texOffs(310, 392).addBox(2F, -2F, 1F, 4F, 3F, 4F),
                PartPose.offset(-14F, -16F, -20F));
        house.addOrReplaceChild("barnacle_34",
                CubeListBuilder.create()
                        .texOffs(478, 378).addBox(-4F, -3F, -4F, 7F, 4F, 6F)
                        .texOffs(326, 392).addBox(2F, -2F, 1F, 4F, 3F, 4F),
                PartPose.offset(6F, -16F, 14F));
        house.addOrReplaceChild("barnacle_52",
                CubeListBuilder.create()
                        .texOffs(248, 392).addBox(-4F, -3F, -4F, 7F, 4F, 6F)
                        .texOffs(342, 392).addBox(2F, -2F, 1F, 4F, 3F, 4F),
                PartPose.offset(-4F, -16F, 32F));
        house.addOrReplaceChild("oar",
                CubeListBuilder.create()
                        .texOffs(374, 0).addBox(-1F, -1F, -34F, 2F, 2F, 60F)
                        .texOffs(436, 306).addBox(-3F, -0.5F, -50F, 6F, 1F, 17F),
                PartPose.offsetAndRotation(28F, -2F, 0F, 0.20944F, 0.17453F, 0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
