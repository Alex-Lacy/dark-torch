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
public class HermitBathhouseModel extends EntityModel<LivingEntityRenderState> {
    public HermitBathhouseModel(ModelPart root) {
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
                        .texOffs(584, 236).addBox(-17F, -8F, -14F, 34F, 16F, 30F)
                        .texOffs(288, 365).addBox(-20F, -5F, -8F, 40F, 11F, 20F)
                        .texOffs(202, 397).addBox(-12F, -10F, -10F, 24F, 4F, 20F)
                        .texOffs(0, 461).addBox(-10F, -2F, -18F, 20F, 8F, 5F)
                        .texOffs(660, 461).addBox(-7F, 5F, -17F, 14F, 4F, 4F),
                PartPose.offset(0F, 0F, -20F));
        PartDefinition stalkLeft = crab.addOrReplaceChild("stalk_left",
                CubeListBuilder.create()
                        .texOffs(1012, 329).addBox(-1.5F, -16F, -1.5F, 3F, 17F, 3F),
                PartPose.offsetAndRotation(6F, -8F, -13F, 0.27925F, 0F, 0.20944F));
        stalkLeft.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(990, 443).addBox(-3F, -6F, -3F, 6F, 7F, 6F)
                        .texOffs(1018, 110).addBox(-1.5F, -5F, -3.6F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        crab.addOrReplaceChild("feeler_left",
                CubeListBuilder.create()
                        .texOffs(560, 286).addBox(-0.5F, -0.5F, -34F, 1F, 1F, 35F),
                PartPose.offsetAndRotation(10F, -4F, -17F, -0.41888F, -0.41888F, 0F));
        PartDefinition leg0Left = crab.addOrReplaceChild("leg_0_left",
                CubeListBuilder.create()
                        .texOffs(24, 424).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(976, 286).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, -8F, 0F, 0.5236F, -0.62832F));
        PartDefinition shin0Left = leg0Left.addOrReplaceChild("shin_0_left",
                CubeListBuilder.create()
                        .texOffs(144, 443).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(970, 461).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(978, 461).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(986, 461).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(994, 461).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin0Left.addOrReplaceChild("toe_0_left",
                CubeListBuilder.create()
                        .texOffs(148, 461).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(712, 461).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg1Left = crab.addOrReplaceChild("leg_1_left",
                CubeListBuilder.create()
                        .texOffs(134, 424).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(550, 397).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 0F, 0F, 0.13963F, -0.62832F));
        PartDefinition shin1Left = leg1Left.addOrReplaceChild("shin_1_left",
                CubeListBuilder.create()
                        .texOffs(246, 443).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(1002, 461).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(1010, 461).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(0, 474).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(8, 474).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin1Left.addOrReplaceChild("toe_1_left",
                CubeListBuilder.create()
                        .texOffs(210, 461).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(738, 461).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg2Left = crab.addOrReplaceChild("leg_2_left",
                CubeListBuilder.create()
                        .texOffs(244, 424).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(592, 397).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 8F, 0F, -0.24435F, -0.62832F));
        PartDefinition shin2Left = leg2Left.addOrReplaceChild("shin_2_left",
                CubeListBuilder.create()
                        .texOffs(348, 443).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(16, 474).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(24, 474).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(32, 474).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(40, 474).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin2Left.addOrReplaceChild("toe_2_left",
                CubeListBuilder.create()
                        .texOffs(272, 461).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(764, 461).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition leg3Left = crab.addOrReplaceChild("leg_3_left",
                CubeListBuilder.create()
                        .texOffs(354, 424).addBox(-2F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(634, 397).addBox(40F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(16F, 2F, 16F, 0F, -0.62832F, -0.62832F));
        PartDefinition shin3Left = leg3Left.addOrReplaceChild("shin_3_left",
                CubeListBuilder.create()
                        .texOffs(450, 443).addBox(-2F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(48, 474).addBox(6F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(56, 474).addBox(15F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(64, 474).addBox(24F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(72, 474).addBox(33F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin3Left.addOrReplaceChild("toe_3_left",
                CubeListBuilder.create()
                        .texOffs(334, 461).addBox(-1F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(790, 461).addBox(24F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition stalkRight = crab.addOrReplaceChild("stalk_right",
                CubeListBuilder.create()
                        .texOffs(998, 365).addBox(-1.5F, -16F, -1.5F, 3F, 17F, 3F),
                PartPose.offsetAndRotation(-6F, -8F, -13F, 0.27925F, 0F, -0.20944F));
        stalkRight.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(50, 461).addBox(-3F, -6F, -3F, 6F, 7F, 6F)
                        .texOffs(1018, 286).addBox(-1.5F, -5F, -3.6F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        crab.addOrReplaceChild("feeler_right",
                CubeListBuilder.create()
                        .texOffs(632, 286).addBox(-0.5F, -0.5F, -34F, 1F, 1F, 35F),
                PartPose.offsetAndRotation(-10F, -4F, -17F, -0.41888F, 0.41888F, 0F));
        PartDefinition leg0Right = crab.addOrReplaceChild("leg_0_right",
                CubeListBuilder.create()
                        .texOffs(464, 424).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(676, 397).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, -8F, 0F, -0.5236F, 0.62832F));
        PartDefinition shin0Right = leg0Right.addOrReplaceChild("shin_0_right",
                CubeListBuilder.create()
                        .texOffs(552, 443).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(80, 474).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(88, 474).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(96, 474).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(104, 474).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin0Right.addOrReplaceChild("toe_0_right",
                CubeListBuilder.create()
                        .texOffs(396, 461).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(816, 461).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg1Right = crab.addOrReplaceChild("leg_1_right",
                CubeListBuilder.create()
                        .texOffs(574, 424).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(718, 397).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 0F, 0F, -0.13963F, 0.62832F));
        PartDefinition shin1Right = leg1Right.addOrReplaceChild("shin_1_right",
                CubeListBuilder.create()
                        .texOffs(654, 443).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(112, 474).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(120, 474).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(128, 474).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(136, 474).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin1Right.addOrReplaceChild("toe_1_right",
                CubeListBuilder.create()
                        .texOffs(458, 461).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(842, 461).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg2Right = crab.addOrReplaceChild("leg_2_right",
                CubeListBuilder.create()
                        .texOffs(684, 424).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(760, 397).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 8F, 0F, 0.24435F, 0.62832F));
        PartDefinition shin2Right = leg2Right.addOrReplaceChild("shin_2_right",
                CubeListBuilder.create()
                        .texOffs(756, 443).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(144, 474).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(152, 474).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(160, 474).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(168, 474).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin2Right.addOrReplaceChild("toe_2_right",
                CubeListBuilder.create()
                        .texOffs(520, 461).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(868, 461).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition leg3Right = crab.addOrReplaceChild("leg_3_right",
                CubeListBuilder.create()
                        .texOffs(794, 424).addBox(-44F, -5F, -4.5F, 46F, 9F, 9F)
                        .texOffs(802, 397).addBox(-50F, -6F, -5.5F, 10F, 11F, 11F),
                PartPose.offsetAndRotation(-16F, 2F, 16F, 0F, 0.62832F, 0.62832F));
        PartDefinition shin3Right = leg3Right.addOrReplaceChild("shin_3_right",
                CubeListBuilder.create()
                        .texOffs(858, 443).addBox(-42F, -4F, -3.5F, 44F, 7F, 7F)
                        .texOffs(176, 474).addBox(-8F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(184, 474).addBox(-17F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(192, 474).addBox(-26F, -6F, -1F, 2F, 3F, 2F)
                        .texOffs(200, 474).addBox(-35F, -6F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin3Right.addOrReplaceChild("toe_3_right",
                CubeListBuilder.create()
                        .texOffs(582, 461).addBox(-25F, -2.5F, -2.5F, 26F, 5F, 5F)
                        .texOffs(894, 461).addBox(-34F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition arm = crab.addOrReplaceChild("arm",
                CubeListBuilder.create()
                        .texOffs(424, 329).addBox(-3F, -5F, -20F, 11F, 10F, 24F),
                PartPose.offsetAndRotation(15F, 1F, -13F, 0F, -0.59341F, 0F));
        PartDefinition greatClaw = arm.addOrReplaceChild("great_claw",
                CubeListBuilder.create()
                        .texOffs(924, 0).addBox(-6F, -18F, -14F, 14F, 32F, 16F)
                        .texOffs(924, 110).addBox(-5F, -20F, -26F, 12F, 26F, 14F)
                        .texOffs(976, 110).addBox(-4F, -21F, -36F, 9F, 18F, 12F)
                        .texOffs(904, 424).addBox(-3F, -21F, -42F, 6F, 10F, 8F)
                        .texOffs(920, 461).addBox(-7.6F, -14F, -10F, 2F, 3F, 3F)
                        .texOffs(930, 461).addBox(-7.6F, -8F, -6F, 2F, 3F, 3F)
                        .texOffs(940, 461).addBox(-7.6F, -2F, -10F, 2F, 3F, 3F)
                        .texOffs(950, 461).addBox(-7.6F, 4F, -6F, 2F, 3F, 3F)
                        .texOffs(960, 461).addBox(-7.6F, 10F, -10F, 2F, 3F, 3F),
                PartPose.offsetAndRotation(3F, 0F, -19F, 0F, 0.87266F, 0F));
        greatClaw.addOrReplaceChild("thumb",
                CubeListBuilder.create()
                        .texOffs(408, 365).addBox(-4F, -1F, -20F, 9F, 9F, 22F)
                        .texOffs(932, 424).addBox(-3F, -4F, -26F, 7F, 9F, 9F),
                PartPose.offsetAndRotation(1F, 5F, -15F, -0.17453F, 0F, 0F));
        PartDefinition littleArm = crab.addOrReplaceChild("little_arm",
                CubeListBuilder.create()
                        .texOffs(968, 236).addBox(-5F, -4F, -16F, 8F, 8F, 18F),
                PartPose.offsetAndRotation(-14F, 2F, -13F, 0F, 0.45379F, 0F));
        PartDefinition littleClaw = littleArm.addOrReplaceChild("little_claw",
                CubeListBuilder.create()
                        .texOffs(984, 177).addBox(-4F, -5F, -11F, 8F, 9F, 12F)
                        .texOffs(74, 461).addBox(-3F, -5F, -18F, 5F, 4F, 8F),
                PartPose.offsetAndRotation(-1F, 0F, -16F, 0F, -0.69813F, 0F));
        littleClaw.addOrReplaceChild("little_thumb",
                CubeListBuilder.create()
                        .texOffs(960, 443).addBox(-3F, -1F, -9F, 5F, 4F, 10F),
                PartPose.offsetAndRotation(0F, 2F, -9F, -0.13963F, 0F, 0F));
        PartDefinition coil0 = body.addOrReplaceChild("coil_0",
                CubeListBuilder.create()
                        .texOffs(472, 286).addBox(-13F, -10F, -2F, 26F, 20F, 18F),
                PartPose.offsetAndRotation(0F, 0F, -6F, 0.13963F, 0F, 0F));
        PartDefinition coil1 = coil0.addOrReplaceChild("coil_1",
                CubeListBuilder.create()
                        .texOffs(798, 329).addBox(-10.5F, -8.82F, -2F, 21F, 18F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 15F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil2 = coil1.addOrReplaceChild("coil_2",
                CubeListBuilder.create()
                        .texOffs(598, 365).addBox(-9F, -7.56F, -2F, 18F, 15F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil3 = coil2.addOrReplaceChild("coil_3",
                CubeListBuilder.create()
                        .texOffs(0, 397).addBox(-7.5F, -6.3F, -2F, 15F, 13F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil4 = coil3.addOrReplaceChild("coil_4",
                CubeListBuilder.create()
                        .texOffs(290, 397).addBox(-6F, -5.04F, -2F, 12F, 10F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil5 = coil4.addOrReplaceChild("coil_5",
                CubeListBuilder.create()
                        .texOffs(844, 397).addBox(-4.5F, -3.78F, -2F, 9F, 8F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        PartDefinition coil6 = coil5.addOrReplaceChild("coil_6",
                CubeListBuilder.create()
                        .texOffs(970, 397).addBox(-3F, -2.52F, -2F, 6F, 5F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        coil6.addOrReplaceChild("hook",
                CubeListBuilder.create()
                        .texOffs(644, 461).addBox(-3F, -2F, 0F, 3F, 5F, 5F)
                        .texOffs(1012, 424).addBox(1F, -2F, 0F, 2F, 4F, 4F),
                PartPose.offset(0F, 0F, 11F));
        PartDefinition house = body.addOrReplaceChild("house",
                CubeListBuilder.create()
                        .texOffs(0, 110).addBox(-86F, -4F, -30F, 172F, 5F, 62F),
                PartPose.offset(0F, 14F, 8F));
        PartDefinition middle = house.addOrReplaceChild("middle",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-30F, -50F, -30F, 60F, 50F, 60F)
                        .texOffs(672, 0).addBox(-31.5F, -53F, -31.5F, 63F, 4F, 63F),
                PartPose.offset(0F, -3F, 0F));
        middle.addOrReplaceChild("middle_dome",
                CubeListBuilder.create()
                        .texOffs(662, 365).addBox(-8F, -28F, -12F, 16F, 5F, 24F)
                        .texOffs(890, 397).addBox(-12F, -28F, -8F, 24F, 5F, 16F)
                        .texOffs(0, 286).addBox(-13F, -23F, -19F, 26F, 5F, 38F)
                        .texOffs(470, 365).addBox(-19F, -23F, -13F, 38F, 5F, 26F)
                        .texOffs(152, 236).addBox(-14F, -18F, -22F, 28F, 4F, 44F)
                        .texOffs(868, 329).addBox(-22F, -18F, -14F, 44F, 4F, 28F)
                        .texOffs(344, 177).addBox(-17F, -14F, -25F, 34F, 5F, 50F)
                        .texOffs(128, 286).addBox(-25F, -14F, -17F, 50F, 5F, 34F)
                        .texOffs(176, 177).addBox(-16F, -9F, -26F, 32F, 4F, 52F)
                        .texOffs(704, 286).addBox(-26F, -9F, -16F, 52F, 4F, 32F)
                        .texOffs(0, 177).addBox(-17F, -5F, -27F, 34F, 5F, 54F)
                        .texOffs(296, 286).addBox(-27F, -5F, -17F, 54F, 5F, 34F)
                        .texOffs(100, 461).addBox(-2F, -35.6F, -2F, 4F, 8F, 4F)
                        .texOffs(1014, 443).addBox(-1F, -41.6F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, -53F, 0F));
        PartDefinition east = house.addOrReplaceChild("east",
                CubeListBuilder.create()
                        .texOffs(240, 0).addBox(-27F, -38F, -27F, 54F, 38F, 54F)
                        .texOffs(468, 110).addBox(-28.5F, -41F, -28.5F, 57F, 4F, 57F),
                PartPose.offset(57F, -3F, 2F));
        east.addOrReplaceChild("east_dome",
                CubeListBuilder.create()
                        .texOffs(58, 397).addBox(-7F, -25F, -11F, 14F, 4F, 22F)
                        .texOffs(0, 443).addBox(-11F, -25F, -7F, 22F, 4F, 14F)
                        .texOffs(872, 286).addBox(-10F, -21F, -16F, 20F, 4F, 32F)
                        .texOffs(342, 397).addBox(-16F, -21F, -10F, 32F, 4F, 20F)
                        .texOffs(712, 236).addBox(-12F, -17F, -20F, 24F, 5F, 40F)
                        .texOffs(742, 365).addBox(-20F, -17F, -12F, 40F, 5F, 24F)
                        .texOffs(296, 236).addBox(-14F, -12F, -22F, 28F, 4F, 44F)
                        .texOffs(0, 365).addBox(-22F, -12F, -14F, 44F, 4F, 28F)
                        .texOffs(832, 177).addBox(-15F, -8F, -23F, 30F, 4F, 46F)
                        .texOffs(494, 329).addBox(-23F, -8F, -15F, 46F, 4F, 30F)
                        .texOffs(512, 177).addBox(-16F, -4F, -24F, 32F, 4F, 48F)
                        .texOffs(0, 329).addBox(-24F, -4F, -16F, 48F, 4F, 32F)
                        .texOffs(116, 461).addBox(-2F, -32.84F, -2F, 4F, 8F, 4F)
                        .texOffs(696, 461).addBox(-1F, -38.84F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, -41F, 0F));
        PartDefinition west = house.addOrReplaceChild("west",
                CubeListBuilder.create()
                        .texOffs(456, 0).addBox(-27F, -38F, -27F, 54F, 38F, 54F)
                        .texOffs(696, 110).addBox(-28.5F, -41F, -28.5F, 57F, 4F, 57F),
                PartPose.offset(-57F, -3F, 2F));
        west.addOrReplaceChild("west_dome",
                CubeListBuilder.create()
                        .texOffs(130, 397).addBox(-7F, -25F, -11F, 14F, 4F, 22F)
                        .texOffs(72, 443).addBox(-11F, -25F, -7F, 22F, 4F, 14F)
                        .texOffs(160, 329).addBox(-10F, -21F, -16F, 20F, 4F, 32F)
                        .texOffs(446, 397).addBox(-16F, -21F, -10F, 32F, 4F, 20F)
                        .texOffs(840, 236).addBox(-12F, -17F, -20F, 24F, 5F, 40F)
                        .texOffs(870, 365).addBox(-20F, -17F, -12F, 40F, 5F, 24F)
                        .texOffs(440, 236).addBox(-14F, -12F, -22F, 28F, 4F, 44F)
                        .texOffs(144, 365).addBox(-22F, -12F, -14F, 44F, 4F, 28F)
                        .texOffs(0, 236).addBox(-15F, -8F, -23F, 30F, 4F, 46F)
                        .texOffs(646, 329).addBox(-23F, -8F, -15F, 46F, 4F, 30F)
                        .texOffs(672, 177).addBox(-16F, -4F, -24F, 32F, 4F, 48F)
                        .texOffs(264, 329).addBox(-24F, -4F, -16F, 48F, 4F, 32F)
                        .texOffs(132, 461).addBox(-2F, -32.84F, -2F, 4F, 8F, 4F)
                        .texOffs(704, 461).addBox(-1F, -38.84F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, -41F, 0F));
        house.addOrReplaceChild("weed_0",
                CubeListBuilder.create()
                        .texOffs(1010, 365).addBox(0F, -2F, 0F, 5F, 18F, 1F),
                PartPose.offset(-84F, 0F, -30F));
        house.addOrReplaceChild("weed_54",
                CubeListBuilder.create()
                        .texOffs(1010, 397).addBox(0F, -2F, 0F, 5F, 18F, 1F),
                PartPose.offset(-30F, 0F, -30F));
        house.addOrReplaceChild("weed_112",
                CubeListBuilder.create()
                        .texOffs(0, 424).addBox(0F, -2F, 0F, 5F, 18F, 1F),
                PartPose.offset(28F, 0F, -30F));
        house.addOrReplaceChild("weed_164",
                CubeListBuilder.create()
                        .texOffs(12, 424).addBox(0F, -2F, 0F, 5F, 18F, 1F),
                PartPose.offset(80F, 0F, -30F));
        house.addOrReplaceChild("chimney",
                CubeListBuilder.create()
                        .texOffs(984, 0).addBox(-5F, -22F, -5F, 10F, 24F, 10F)
                        .texOffs(964, 424).addBox(-6F, -25F, -6F, 12F, 4F, 12F),
                PartPose.offset(24F, -52F, 22F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
}
