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
public class HermitTowerModel extends EntityModel<LivingEntityRenderState> {
    public HermitTowerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, -16F, 0F));
        PartDefinition crab = body.addOrReplaceChild("crab",
                CubeListBuilder.create()
                        .texOffs(0, 241).addBox(-17F, -8F, -14F, 34F, 16F, 30F)
                        .texOffs(140, 287).addBox(-20F, -5F, -8F, 40F, 11F, 20F)
                        .texOffs(198, 321).addBox(-12F, -10F, -10F, 24F, 4F, 20F)
                        .texOffs(432, 388).addBox(-10F, -2F, -18F, 20F, 8F, 5F)
                        .texOffs(264, 434).addBox(-7F, 5F, -17F, 14F, 4F, 4F),
                PartPose.offset(0F, 0F, -20F));
        PartDefinition stalkLeft = crab.addOrReplaceChild("stalk_left",
                CubeListBuilder.create()
                        .texOffs(500, 182).addBox(-1.5F, -16F, -1.5F, 3F, 17F, 3F),
                PartPose.offsetAndRotation(6F, -8F, -13F, 0.27925F, 0F, 0.20944F));
        stalkLeft.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(488, 370).addBox(-3F, -6F, -3F, 6F, 7F, 6F)
                        .texOffs(506, 321).addBox(-1.5F, -5F, -3.6F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        crab.addOrReplaceChild("feeler_left",
                CubeListBuilder.create()
                        .texOffs(328, 241).addBox(-0.5F, -0.5F, -34F, 1F, 1F, 35F),
                PartPose.offsetAndRotation(10F, -4F, -17F, -0.41888F, -0.41888F, 0F));
        PartDefinition leg0Left = crab.addOrReplaceChild("leg_0_left",
                CubeListBuilder.create()
                        .texOffs(302, 348).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(338, 321).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, -8F, 0F, 0.5236F, -0.62832F));
        PartDefinition shin0Left = leg0Left.addOrReplaceChild("shin_0_left",
                CubeListBuilder.create()
                        .texOffs(330, 388).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(504, 434).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(66, 444).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(74, 444).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(82, 444).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin0Left.addOrReplaceChild("toe_0_left",
                CubeListBuilder.create()
                        .texOffs(262, 420).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(312, 434).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg1Left = crab.addOrReplaceChild("leg_1_left",
                CubeListBuilder.create()
                        .texOffs(0, 370).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(380, 321).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 0F, 0F, 0.13963F, -0.62832F));
        PartDefinition shin1Left = leg1Left.addOrReplaceChild("shin_1_left",
                CubeListBuilder.create()
                        .texOffs(0, 406).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(90, 444).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(98, 444).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(106, 444).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(114, 444).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin1Left.addOrReplaceChild("toe_1_left",
                CubeListBuilder.create()
                        .texOffs(324, 420).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(338, 434).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg2Left = crab.addOrReplaceChild("leg_2_left",
                CubeListBuilder.create()
                        .texOffs(110, 370).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(422, 321).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 8F, 0F, -0.24435F, -0.62832F));
        PartDefinition shin2Left = leg2Left.addOrReplaceChild("shin_2_left",
                CubeListBuilder.create()
                        .texOffs(102, 406).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(122, 444).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(130, 444).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(138, 444).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(146, 444).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin2Left.addOrReplaceChild("toe_2_left",
                CubeListBuilder.create()
                        .texOffs(386, 420).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(364, 434).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg3Left = crab.addOrReplaceChild("leg_3_left",
                CubeListBuilder.create()
                        .texOffs(220, 370).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(464, 321).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 16F, 0F, -0.62832F, -0.62832F));
        PartDefinition shin3Left = leg3Left.addOrReplaceChild("shin_3_left",
                CubeListBuilder.create()
                        .texOffs(204, 406).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(154, 444).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(162, 444).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(170, 444).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(178, 444).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin3Left.addOrReplaceChild("toe_3_left",
                CubeListBuilder.create()
                        .texOffs(448, 420).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(390, 434).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition stalkRight = crab.addOrReplaceChild("stalk_right",
                CubeListBuilder.create()
                        .texOffs(500, 287).addBox(-1.5F, -16F, -1.5F, 3F, 17F, 3F),
                PartPose.offsetAndRotation(-6F, -8F, -13F, 0.27925F, 0F, -0.20944F));
        stalkRight.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(482, 388).addBox(-3F, -6F, -3F, 6F, 7F, 6F)
                        .texOffs(506, 388).addBox(-1.5F, -5F, -3.6F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        crab.addOrReplaceChild("feeler_right",
                CubeListBuilder.create()
                        .texOffs(400, 241).addBox(-0.5F, -0.5F, -34F, 1F, 1F, 35F),
                PartPose.offsetAndRotation(-10F, -4F, -17F, -0.41888F, 0.41888F, 0F));
        PartDefinition leg0Right = crab.addOrReplaceChild("leg_0_right",
                CubeListBuilder.create()
                        .texOffs(330, 370).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(0, 348).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, -8F, 0F, -0.5236F, 0.62832F));
        PartDefinition shin0Right = leg0Right.addOrReplaceChild("shin_0_right",
                CubeListBuilder.create()
                        .texOffs(306, 406).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(186, 444).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(194, 444).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(202, 444).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(210, 444).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin0Right.addOrReplaceChild("toe_0_right",
                CubeListBuilder.create()
                        .texOffs(0, 434).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(416, 434).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg1Right = crab.addOrReplaceChild("leg_1_right",
                CubeListBuilder.create()
                        .texOffs(0, 388).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(42, 348).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 0F, 0F, -0.13963F, 0.62832F));
        PartDefinition shin1Right = leg1Right.addOrReplaceChild("shin_1_right",
                CubeListBuilder.create()
                        .texOffs(408, 406).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(218, 444).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(226, 444).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(234, 444).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(242, 444).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin1Right.addOrReplaceChild("toe_1_right",
                CubeListBuilder.create()
                        .texOffs(62, 434).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(442, 434).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg2Right = crab.addOrReplaceChild("leg_2_right",
                CubeListBuilder.create()
                        .texOffs(110, 388).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(84, 348).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 8F, 0F, 0.24435F, 0.62832F));
        PartDefinition shin2Right = leg2Right.addOrReplaceChild("shin_2_right",
                CubeListBuilder.create()
                        .texOffs(0, 420).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(250, 444).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(258, 444).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(266, 444).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(274, 444).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin2Right.addOrReplaceChild("toe_2_right",
                CubeListBuilder.create()
                        .texOffs(124, 434).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(468, 434).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg3Right = crab.addOrReplaceChild("leg_3_right",
                CubeListBuilder.create()
                        .texOffs(220, 388).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(126, 348).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 16F, 0F, 0.62832F, 0.62832F));
        PartDefinition shin3Right = leg3Right.addOrReplaceChild("shin_3_right",
                CubeListBuilder.create()
                        .texOffs(102, 420).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(282, 444).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(290, 444).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(298, 444).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(306, 444).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin3Right.addOrReplaceChild("toe_3_right",
                CubeListBuilder.create()
                        .texOffs(186, 434).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(0, 444).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition arm = crab.addOrReplaceChild("arm",
                CubeListBuilder.create()
                        .texOffs(0, 287).addBox(-3F, -5F, -20F, 11F, 10F, 24F),
                PartPose.offsetAndRotation(15F, 1F, -13F, 0F, -0.59341F, 0F));
        PartDefinition greatClaw = arm.addOrReplaceChild("great_claw",
                CubeListBuilder.create()
                        .texOffs(424, 0).addBox(-6F, -18F, -14F, 14F, 32F, 16F)
                        .texOffs(392, 182).addBox(-5F, -20F, -26F, 12F, 26F, 14F)
                        .texOffs(394, 287).addBox(-4F, -21F, -36F, 9F, 18F, 12F)
                        .texOffs(412, 348).addBox(-3F, -21F, -42F, 6F, 10F, 8F)
                        .texOffs(494, 434).addBox(-7.6F, -14F, -10F, 2F, 3F, 3F)
                        .texOffs(26, 444).addBox(-7.6F, -8F, -6F, 2F, 3F, 3F)
                        .texOffs(36, 444).addBox(-7.6F, -2F, -10F, 2F, 3F, 3F)
                        .texOffs(46, 444).addBox(-7.6F, 4F, -6F, 2F, 3F, 3F)
                        .texOffs(56, 444).addBox(-7.6F, 10F, -10F, 2F, 3F, 3F),
                PartPose.offsetAndRotation(3F, 0F, -19F, 0F, 0.87266F, 0F));
        greatClaw.addOrReplaceChild("thumb",
                CubeListBuilder.create()
                        .texOffs(260, 287).addBox(-4F, -1F, -20F, 9F, 9F, 22F)
                        .texOffs(440, 348).addBox(-3F, -4F, -26F, 7F, 9F, 9F),
                PartPose.offsetAndRotation(1F, 5F, -15F, -0.17453F, 0F, 0F));
        PartDefinition littleArm = crab.addOrReplaceChild("little_arm",
                CubeListBuilder.create()
                        .texOffs(146, 321).addBox(-5F, -4F, -16F, 8F, 8F, 18F),
                PartPose.offsetAndRotation(-14F, 2F, -13F, 0F, 0.45379F, 0F));
        PartDefinition littleClaw = littleArm.addOrReplaceChild("little_claw",
                CubeListBuilder.create()
                        .texOffs(472, 241).addBox(-4F, -5F, -11F, 8F, 9F, 12F)
                        .texOffs(212, 420).addBox(-3F, -5F, -18F, 5F, 4F, 8F),
                PartPose.offsetAndRotation(-1F, 0F, -16F, 0F, -0.69813F, 0F));
        littleClaw.addOrReplaceChild("little_thumb",
                CubeListBuilder.create()
                        .texOffs(480, 348).addBox(-3F, -1F, -9F, 5F, 4F, 10F),
                PartPose.offsetAndRotation(0F, 2F, -9F, -0.13963F, 0F, 0F));
        PartDefinition coil0 = body.addOrReplaceChild("coil_0",
                CubeListBuilder.create()
                        .texOffs(128, 241).addBox(-13F, -10F, -2F, 26F, 20F, 18F),
                PartPose.offsetAndRotation(0F, 0F, -6F, 0.13963F, 0F, 0F));
        PartDefinition coil1 = coil0.addOrReplaceChild("coil_1",
                CubeListBuilder.create()
                        .texOffs(70, 287).addBox(-10.5F, -8.82F, -2F, 21F, 18F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 15F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil2 = coil1.addOrReplaceChild("coil_2",
                CubeListBuilder.create()
                        .texOffs(436, 287).addBox(-9F, -7.56F, -2F, 18F, 15F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil3 = coil2.addOrReplaceChild("coil_3",
                CubeListBuilder.create()
                        .texOffs(0, 321).addBox(-7.5F, -6.3F, -2F, 15F, 13F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil4 = coil3.addOrReplaceChild("coil_4",
                CubeListBuilder.create()
                        .texOffs(286, 321).addBox(-6F, -5.04F, -2F, 12F, 10F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil5 = coil4.addOrReplaceChild("coil_5",
                CubeListBuilder.create()
                        .texOffs(168, 348).addBox(-4.5F, -3.78F, -2F, 9F, 8F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil6 = coil5.addOrReplaceChild("coil_6",
                CubeListBuilder.create()
                        .texOffs(262, 348).addBox(-3F, -2.52F, -2F, 6F, 5F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        coil6.addOrReplaceChild("hook",
                CubeListBuilder.create()
                        .texOffs(248, 434).addBox(-3F, -2F, 0F, 3F, 5F, 5F)
                        .texOffs(300, 434).addBox(1F, -2F, 0F, 2F, 4F, 4F),
                PartPose.offset(0F, 0F, 11F));
        PartDefinition house = body.addOrReplaceChild("house",
                CubeListBuilder.create()
                        .texOffs(0, 112).addBox(-32F, -5F, -32F, 64F, 6F, 64F),
                PartPose.offsetAndRotation(0F, 14F, 12F, -0.10472F, 0F, 0F));
        PartDefinition shaft = house.addOrReplaceChild("shaft",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-28F, -56F, -28F, 56F, 56F, 56F)
                        .texOffs(224, 0).addBox(-25F, -96F, -25F, 50F, 41F, 50F),
                PartPose.offset(0F, -4F, 0F));
        PartDefinition belfry = shaft.addOrReplaceChild("belfry",
                CubeListBuilder.create()
                        .texOffs(256, 112).addBox(-28F, -4F, -28F, 56F, 5F, 56F)
                        .texOffs(484, 0).addBox(-25F, -32F, -25F, 7F, 29F, 7F)
                        .texOffs(480, 112).addBox(-25F, -32F, 18F, 7F, 29F, 7F)
                        .texOffs(444, 182).addBox(18F, -32F, -25F, 7F, 29F, 7F)
                        .texOffs(472, 182).addBox(18F, -32F, 18F, 7F, 29F, 7F)
                        .texOffs(0, 182).addBox(-27F, -36F, -27F, 54F, 5F, 54F),
                PartPose.offset(0F, -96F, 0F));
        belfry.addOrReplaceChild("roof",
                CubeListBuilder.create()
                        .texOffs(216, 182).addBox(-22F, -8F, -22F, 44F, 9F, 44F)
                        .texOffs(216, 241).addBox(-14F, -17F, -14F, 28F, 10F, 28F)
                        .texOffs(214, 348).addBox(-6F, -26F, -6F, 12F, 10F, 12F)
                        .texOffs(204, 420).addBox(-1F, -36F, -1F, 2F, 11F, 2F),
                PartPose.offset(0F, -36F, 0F));
        PartDefinition bell = belfry.addOrReplaceChild("bell",
                CubeListBuilder.create()
                        .texOffs(322, 287).addBox(-9F, 4F, -9F, 18F, 13F, 18F)
                        .texOffs(58, 321).addBox(-11F, 16F, -11F, 22F, 5F, 22F)
                        .texOffs(440, 370).addBox(-6F, 0F, -6F, 12F, 5F, 12F),
                PartPose.offset(0F, -30F, 0F));
        bell.addOrReplaceChild("clapper",
                CubeListBuilder.create()
                        .texOffs(472, 348).addBox(-1F, 0F, -1F, 2F, 13F, 2F)
                        .texOffs(238, 420).addBox(-3F, 12F, -3F, 6F, 6F, 6F),
                PartPose.offset(0F, 6F, 0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
