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
public class HermitOvenModel extends EntityModel<LivingEntityRenderState> {
    public HermitOvenModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, -14F, 0F));
        PartDefinition crab = body.addOrReplaceChild("crab",
                CubeListBuilder.create()
                        .texOffs(168, 137).addBox(-17F, -8F, -14F, 34F, 16F, 30F)
                        .texOffs(70, 273).addBox(-20F, -5F, -8F, 40F, 11F, 20F)
                        .texOffs(254, 305).addBox(-12F, -10F, -10F, 24F, 4F, 20F)
                        .texOffs(306, 408).addBox(-10F, -2F, -18F, 20F, 8F, 5F)
                        .texOffs(372, 422).addBox(-7F, 5F, -17F, 14F, 4F, 4F),
                PartPose.offset(0F, 0F, -20F));
        PartDefinition stalkLeft = crab.addOrReplaceChild("stalk_left",
                CubeListBuilder.create()
                        .texOffs(488, 76).addBox(-1.5F, -16F, -1.5F, 3F, 17F, 3F),
                PartPose.offsetAndRotation(6F, -8F, -13F, 0.27925F, 0F, 0.20944F));
        stalkLeft.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(486, 305).addBox(-3F, -6F, -3F, 6F, 7F, 6F)
                        .texOffs(506, 233).addBox(-1.5F, -5F, -3.6F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        crab.addOrReplaceChild("feeler_left",
                CubeListBuilder.create()
                        .texOffs(428, 137).addBox(-0.5F, -0.5F, -34F, 1F, 1F, 35F),
                PartPose.offsetAndRotation(10F, -4F, -17F, -0.41888F, -0.41888F, 0F));
        PartDefinition leg0Left = crab.addOrReplaceChild("leg_0_left",
                CubeListBuilder.create()
                        .texOffs(40, 357).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(72, 334).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, -8F, 0F, 0.5236F, -0.62832F));
        PartDefinition shin0Left = leg0Left.addOrReplaceChild("shin_0_left",
                CubeListBuilder.create()
                        .texOffs(0, 394).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(504, 334).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(504, 376).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(134, 432).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(142, 432).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin0Left.addOrReplaceChild("toe_0_left",
                CubeListBuilder.create()
                        .texOffs(382, 408).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(408, 422).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg1Left = crab.addOrReplaceChild("leg_1_left",
                CubeListBuilder.create()
                        .texOffs(150, 357).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(114, 334).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 0F, 0F, 0.13963F, -0.62832F));
        PartDefinition shin1Left = leg1Left.addOrReplaceChild("shin_1_left",
                CubeListBuilder.create()
                        .texOffs(102, 394).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(150, 432).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(158, 432).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(166, 432).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(174, 432).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin1Left.addOrReplaceChild("toe_1_left",
                CubeListBuilder.create()
                        .texOffs(444, 408).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(434, 422).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg2Left = crab.addOrReplaceChild("leg_2_left",
                CubeListBuilder.create()
                        .texOffs(260, 357).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(156, 334).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 8F, 0F, -0.24435F, -0.62832F));
        PartDefinition shin2Left = leg2Left.addOrReplaceChild("shin_2_left",
                CubeListBuilder.create()
                        .texOffs(204, 394).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(182, 432).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(190, 432).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(198, 432).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(206, 432).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin2Left.addOrReplaceChild("toe_2_left",
                CubeListBuilder.create()
                        .texOffs(0, 422).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(460, 422).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg3Left = crab.addOrReplaceChild("leg_3_left",
                CubeListBuilder.create()
                        .texOffs(370, 357).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(198, 334).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 16F, 0F, -0.62832F, -0.62832F));
        PartDefinition shin3Left = leg3Left.addOrReplaceChild("shin_3_left",
                CubeListBuilder.create()
                        .texOffs(306, 394).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(214, 432).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(222, 432).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(230, 432).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(238, 432).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin3Left.addOrReplaceChild("toe_3_left",
                CubeListBuilder.create()
                        .texOffs(62, 422).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(486, 422).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition stalkRight = crab.addOrReplaceChild("stalk_right",
                CubeListBuilder.create()
                        .texOffs(500, 76).addBox(-1.5F, -16F, -1.5F, 3F, 17F, 3F),
                PartPose.offsetAndRotation(-6F, -8F, -13F, 0.27925F, 0F, -0.20944F));
        stalkRight.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(470, 376).addBox(-3F, -6F, -3F, 6F, 7F, 6F)
                        .texOffs(506, 408).addBox(-1.5F, -5F, -3.6F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        crab.addOrReplaceChild("feeler_right",
                CubeListBuilder.create()
                        .texOffs(348, 233).addBox(-0.5F, -0.5F, -34F, 1F, 1F, 35F),
                PartPose.offsetAndRotation(-10F, -4F, -17F, -0.41888F, 0.41888F, 0F));
        PartDefinition leg0Right = crab.addOrReplaceChild("leg_0_right",
                CubeListBuilder.create()
                        .texOffs(0, 376).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(240, 334).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, -8F, 0F, -0.5236F, 0.62832F));
        PartDefinition shin0Right = leg0Right.addOrReplaceChild("shin_0_right",
                CubeListBuilder.create()
                        .texOffs(408, 394).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(246, 432).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(254, 432).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(262, 432).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(270, 432).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin0Right.addOrReplaceChild("toe_0_right",
                CubeListBuilder.create()
                        .texOffs(124, 422).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(0, 432).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg1Right = crab.addOrReplaceChild("leg_1_right",
                CubeListBuilder.create()
                        .texOffs(110, 376).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(282, 334).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 0F, 0F, -0.13963F, 0.62832F));
        PartDefinition shin1Right = leg1Right.addOrReplaceChild("shin_1_right",
                CubeListBuilder.create()
                        .texOffs(0, 408).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(278, 432).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(286, 432).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(294, 432).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(302, 432).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin1Right.addOrReplaceChild("toe_1_right",
                CubeListBuilder.create()
                        .texOffs(186, 422).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(26, 432).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg2Right = crab.addOrReplaceChild("leg_2_right",
                CubeListBuilder.create()
                        .texOffs(220, 376).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(324, 334).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 8F, 0F, 0.24435F, 0.62832F));
        PartDefinition shin2Right = leg2Right.addOrReplaceChild("shin_2_right",
                CubeListBuilder.create()
                        .texOffs(102, 408).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(310, 432).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(318, 432).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(326, 432).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(334, 432).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin2Right.addOrReplaceChild("toe_2_right",
                CubeListBuilder.create()
                        .texOffs(248, 422).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(52, 432).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg3Right = crab.addOrReplaceChild("leg_3_right",
                CubeListBuilder.create()
                        .texOffs(330, 376).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(366, 334).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 16F, 0F, 0.62832F, 0.62832F));
        PartDefinition shin3Right = leg3Right.addOrReplaceChild("shin_3_right",
                CubeListBuilder.create()
                        .texOffs(204, 408).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(342, 432).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(350, 432).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(358, 432).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(366, 432).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin3Right.addOrReplaceChild("toe_3_right",
                CubeListBuilder.create()
                        .texOffs(310, 422).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(78, 432).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition arm = crab.addOrReplaceChild("arm",
                CubeListBuilder.create()
                        .texOffs(420, 233).addBox(-3F, -5F, -20F, 11F, 10F, 24F),
                PartPose.offsetAndRotation(15F, 1F, -13F, 0F, -0.59341F, 0F));
        PartDefinition greatClaw = arm.addOrReplaceChild("great_claw",
                CubeListBuilder.create()
                        .texOffs(372, 76).addBox(-6F, -18F, -14F, 14F, 32F, 16F)
                        .texOffs(460, 0).addBox(-5F, -20F, -26F, 12F, 26F, 14F)
                        .texOffs(344, 273).addBox(-4F, -21F, -36F, 9F, 18F, 12F)
                        .texOffs(480, 190).addBox(-3F, -21F, -42F, 6F, 10F, 8F)
                        .texOffs(494, 334).addBox(-7.6F, -14F, -10F, 2F, 3F, 3F)
                        .texOffs(494, 376).addBox(-7.6F, -8F, -6F, 2F, 3F, 3F)
                        .texOffs(104, 432).addBox(-7.6F, -2F, -10F, 2F, 3F, 3F)
                        .texOffs(114, 432).addBox(-7.6F, 4F, -6F, 2F, 3F, 3F)
                        .texOffs(124, 432).addBox(-7.6F, 10F, -10F, 2F, 3F, 3F),
                PartPose.offsetAndRotation(3F, 0F, -19F, 0F, 0.87266F, 0F));
        greatClaw.addOrReplaceChild("thumb",
                CubeListBuilder.create()
                        .texOffs(190, 273).addBox(-4F, -1F, -20F, 9F, 9F, 22F)
                        .texOffs(480, 357).addBox(-3F, -4F, -26F, 7F, 9F, 9F),
                PartPose.offsetAndRotation(1F, 5F, -15F, -0.17453F, 0F, 0F));
        PartDefinition littleArm = crab.addOrReplaceChild("little_arm",
                CubeListBuilder.create()
                        .texOffs(458, 273).addBox(-5F, -4F, -16F, 8F, 8F, 18F),
                PartPose.offsetAndRotation(-14F, 2F, -13F, 0F, 0.45379F, 0F));
        PartDefinition littleClaw = littleArm.addOrReplaceChild("little_claw",
                CubeListBuilder.create()
                        .texOffs(454, 334).addBox(-4F, -5F, -11F, 8F, 9F, 12F)
                        .texOffs(356, 408).addBox(-3F, -5F, -18F, 5F, 4F, 8F),
                PartPose.offsetAndRotation(-1F, 0F, -16F, 0F, -0.69813F, 0F));
        littleClaw.addOrReplaceChild("little_thumb",
                CubeListBuilder.create()
                        .texOffs(440, 376).addBox(-3F, -1F, -9F, 5F, 4F, 10F),
                PartPose.offsetAndRotation(0F, 2F, -9F, -0.13963F, 0F, 0F));
        PartDefinition coil0 = body.addOrReplaceChild("coil_0",
                CubeListBuilder.create()
                        .texOffs(392, 190).addBox(-13F, -10F, -2F, 26F, 20F, 18F),
                PartPose.offsetAndRotation(0F, 0F, -6F, 0.13963F, 0F, 0F));
        PartDefinition coil1 = coil0.addOrReplaceChild("coil_1",
                CubeListBuilder.create()
                        .texOffs(0, 273).addBox(-10.5F, -8.82F, -2F, 21F, 18F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 15F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil2 = coil1.addOrReplaceChild("coil_2",
                CubeListBuilder.create()
                        .texOffs(0, 305).addBox(-9F, -7.56F, -2F, 18F, 15F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil3 = coil2.addOrReplaceChild("coil_3",
                CubeListBuilder.create()
                        .texOffs(196, 305).addBox(-7.5F, -6.3F, -2F, 15F, 13F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil4 = coil3.addOrReplaceChild("coil_4",
                CubeListBuilder.create()
                        .texOffs(342, 305).addBox(-6F, -5.04F, -2F, 12F, 10F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil5 = coil4.addOrReplaceChild("coil_5",
                CubeListBuilder.create()
                        .texOffs(408, 334).addBox(-4.5F, -3.78F, -2F, 9F, 8F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil6 = coil5.addOrReplaceChild("coil_6",
                CubeListBuilder.create()
                        .texOffs(0, 357).addBox(-3F, -2.52F, -2F, 6F, 5F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        coil6.addOrReplaceChild("hook",
                CubeListBuilder.create()
                        .texOffs(490, 233).addBox(-3F, -2F, 0F, 3F, 5F, 5F)
                        .texOffs(500, 137).addBox(1F, -2F, 0F, 2F, 4F, 4F),
                PartPose.offset(0F, 0F, 11F));
        body.addOrReplaceChild("house",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-34F, -8F, -28F, 68F, 14F, 62F)
                        .texOffs(252, 273).addBox(-10F, -39F, -9F, 20F, 5F, 26F)
                        .texOffs(394, 305).addBox(-14F, -39F, -5F, 28F, 5F, 18F)
                        .texOffs(296, 137).addBox(-13F, -34F, -16F, 26F, 5F, 40F)
                        .texOffs(64, 305).addBox(-21F, -34F, -8F, 42F, 5F, 24F)
                        .texOffs(0, 137).addBox(-18F, -29F, -20F, 36F, 5F, 48F)
                        .texOffs(180, 233).addBox(-26F, -29F, -12F, 52F, 5F, 32F)
                        .texOffs(192, 76).addBox(-18F, -24F, -23F, 36F, 6F, 54F)
                        .texOffs(0, 233).addBox(-28F, -24F, -13F, 56F, 6F, 34F)
                        .texOffs(0, 76).addBox(-20F, -18F, -24F, 40F, 5F, 56F)
                        .texOffs(200, 190).addBox(-30F, -18F, -14F, 60F, 5F, 36F)
                        .texOffs(260, 0).addBox(-21F, -13F, -25F, 42F, 5F, 58F)
                        .texOffs(0, 190).addBox(-31F, -13F, -15F, 62F, 5F, 38F)
                        .texOffs(386, 273).addBox(-14F, -28F, -30F, 28F, 22F, 8F)
                        .texOffs(432, 76).addBox(-7F, -56F, 14F, 14F, 26F, 14F)
                        .texOffs(0, 334).addBox(-9F, -60F, 12F, 18F, 5F, 18F),
                PartPose.offsetAndRotation(0F, 10F, 14F, -0.069813F, 0F, 0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
