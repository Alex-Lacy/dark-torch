// Written by tools/sculpt.py from tools/creatures/giant_of_the_mill.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A post mill that stood up. */
public class GiantOfTheMillModel extends EntityModel<LivingEntityRenderState> {
    public GiantOfTheMillModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, -52F, 0F));
        PartDefinition buck = body.addOrReplaceChild("buck",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-28F, -62F, -34F, 56F, 62F, 68F)
                        .texOffs(0, 130).addBox(-30F, -3F, -36F, 60F, 5F, 72F)
                        .texOffs(664, 207).addBox(-30F, -34F, -36F, 3F, 33F, 3F)
                        .texOffs(676, 207).addBox(27F, -34F, -36F, 3F, 33F, 3F)
                        .texOffs(848, 207).addBox(-30F, -62F, -36F, 3F, 28F, 3F)
                        .texOffs(860, 207).addBox(27F, -62F, -36F, 3F, 28F, 3F)
                        .texOffs(592, 130).addBox(-29F, -36F, -35F, 58F, 3F, 70F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition cap = buck.addOrReplaceChild("cap",
                CubeListBuilder.create()
                        .texOffs(248, 0).addBox(-32F, -6F, -38F, 64F, 7F, 76F)
                        .texOffs(528, 0).addBox(-26F, -14F, -37F, 52F, 9F, 74F)
                        .texOffs(780, 0).addBox(-18F, -21F, -36F, 36F, 8F, 72F)
                        .texOffs(264, 130).addBox(-9F, -27F, -35F, 18F, 7F, 70F)
                        .texOffs(440, 130).addBox(-2F, -30F, -36F, 4F, 4F, 72F),
                PartPose.offset(0F, -62F, 0F));
        cap.addOrReplaceChild("finial",
                CubeListBuilder.create()
                        .texOffs(1002, 207).addBox(-1F, -14F, -1F, 2F, 14F, 2F)
                        .texOffs(720, 273).addBox(-1F, -13F, 0F, 1F, 5F, 12F),
                PartPose.offset(0F, -28F, 30F));
        PartDefinition eyeLeft = buck.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(136, 296).addBox(-5F, -6F, -1F, 10F, 11F, 2F)
                        .texOffs(544, 311).addBox(-6F, -7F, -2F, 12F, 2F, 3F)
                        .texOffs(574, 311).addBox(-6F, 4F, -2F, 12F, 2F, 3F)
                        .texOffs(1010, 207).addBox(-0.5F, -6F, -2F, 1F, 11F, 2F),
                PartPose.offset(14F, -47F, -34F));
        eyeLeft.addOrReplaceChild("lid_left",
                CubeListBuilder.create()
                        .texOffs(604, 311).addBox(-6F, 0F, -1F, 12F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -6F, -2F, -0.45379F, 0F, 0.13963F));
        PartDefinition eyeRight = buck.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(160, 296).addBox(-5F, -6F, -1F, 10F, 11F, 2F)
                        .texOffs(630, 311).addBox(-6F, -7F, -2F, 12F, 2F, 3F)
                        .texOffs(660, 311).addBox(-6F, 4F, -2F, 12F, 2F, 3F)
                        .texOffs(1016, 207).addBox(-0.5F, -6F, -2F, 1F, 11F, 2F),
                PartPose.offset(-14F, -47F, -34F));
        eyeRight.addOrReplaceChild("lid_right",
                CubeListBuilder.create()
                        .texOffs(690, 311).addBox(-6F, 0F, -1F, 12F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -6F, -2F, -0.45379F, 0F, -0.13963F));
        buck.addOrReplaceChild("door",
                CubeListBuilder.create()
                        .texOffs(928, 207).addBox(-9F, -20F, -2F, 18F, 20F, 3F)
                        .texOffs(496, 311).addBox(-10F, -22F, -3F, 20F, 3F, 4F),
                PartPose.offset(0F, -2F, -34F));
        buck.addOrReplaceChild("steps",
                CubeListBuilder.create()
                        .texOffs(860, 296).addBox(-9F, 4F, 4F, 18F, 2F, 6F)
                        .texOffs(908, 296).addBox(-9F, 11F, 12F, 18F, 2F, 6F)
                        .texOffs(956, 296).addBox(-9F, 18F, 20F, 18F, 2F, 6F)
                        .texOffs(0, 311).addBox(-9F, 25F, 28F, 18F, 2F, 6F)
                        .texOffs(48, 311).addBox(-9F, 32F, 36F, 18F, 2F, 6F)
                        .texOffs(96, 311).addBox(-9F, 39F, 44F, 18F, 2F, 6F)
                        .texOffs(1004, 296).addBox(-11F, 2F, 2F, 2F, 3F, 4F),
                PartPose.offset(0F, 0F, 34F));
        PartDefinition pole = buck.addOrReplaceChild("pole",
                CubeListBuilder.create()
                        .texOffs(848, 130).addBox(-3F, -3F, 0F, 6F, 6F, 66F)
                        .texOffs(48, 296).addBox(-4F, -4F, 60F, 8F, 8F, 6F),
                PartPose.offsetAndRotation(0F, -4F, 34F, -0.59341F, 0F, 0F));
        pole.addOrReplaceChild("pole_end",
                CubeListBuilder.create()
                        .texOffs(144, 311).addBox(-10F, -2F, -2F, 20F, 4F, 4F),
                PartPose.offset(0F, 0F, 66F));
        PartDefinition shaft = buck.addOrReplaceChild("shaft",
                CubeListBuilder.create()
                        .texOffs(872, 207).addBox(-5F, -5F, -16F, 10F, 10F, 18F)
                        .texOffs(492, 273).addBox(-6F, -6F, -18F, 12F, 12F, 6F),
                PartPose.offsetAndRotation(0F, -44F, -34F, -0.10472F, 0F, 0F));
        PartDefinition sails = shaft.addOrReplaceChild("sails",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, -15F));
        PartDefinition sail0 = sails.addOrReplaceChild("sail_0",
                CubeListBuilder.create()
                        .texOffs(996, 0).addBox(-2F, -62F, -2F, 4F, 62F, 4F)
                        .texOffs(176, 207).addBox(1F, -60F, 0F, 15F, 46F, 1F)
                        .texOffs(208, 207).addBox(-6F, -60F, 0F, 5F, 46F, 1F),
                PartPose.offset(0F, 0F, 0F));
        sail0.addOrReplaceChild("cloth_0",
                CubeListBuilder.create()
                        .texOffs(352, 207).addBox(0F, 0F, -0.5F, 15F, 45F, 1F),
                PartPose.offset(1F, -60F, -1F));
        PartDefinition sail1 = sails.addOrReplaceChild("sail_1",
                CubeListBuilder.create()
                        .texOffs(992, 130).addBox(-2F, -62F, -2F, 4F, 62F, 4F)
                        .texOffs(220, 207).addBox(1F, -60F, 0F, 15F, 46F, 1F)
                        .texOffs(252, 207).addBox(-6F, -60F, 0F, 5F, 46F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        sail1.addOrReplaceChild("cloth_1",
                CubeListBuilder.create()
                        .texOffs(384, 207).addBox(0F, 0F, -0.5F, 15F, 45F, 1F),
                PartPose.offset(1F, -60F, -1F));
        PartDefinition sail2 = sails.addOrReplaceChild("sail_2",
                CubeListBuilder.create()
                        .texOffs(1008, 130).addBox(-2F, -62F, -2F, 4F, 62F, 4F)
                        .texOffs(264, 207).addBox(1F, -60F, 0F, 15F, 46F, 1F)
                        .texOffs(296, 207).addBox(-6F, -60F, 0F, 5F, 46F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        sail2.addOrReplaceChild("cloth_2",
                CubeListBuilder.create()
                        .texOffs(416, 207).addBox(0F, 0F, -0.5F, 15F, 45F, 1F),
                PartPose.offset(1F, -60F, -1F));
        PartDefinition sail3 = sails.addOrReplaceChild("sail_3",
                CubeListBuilder.create()
                        .texOffs(0, 207).addBox(-2F, -62F, -2F, 4F, 62F, 4F)
                        .texOffs(308, 207).addBox(1F, -60F, 0F, 15F, 46F, 1F)
                        .texOffs(340, 207).addBox(-6F, -60F, 0F, 5F, 46F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        sail3.addOrReplaceChild("cloth_3",
                CubeListBuilder.create()
                        .texOffs(448, 207).addBox(0F, 0F, -0.5F, 15F, 45F, 1F),
                PartPose.offset(1F, -60F, -1F));
        PartDefinition legFrontLeft = body.addOrReplaceChild("leg_front_left",
                CubeListBuilder.create()
                        .texOffs(16, 207).addBox(-5F, -4F, -5F, 10F, 40F, 10F)
                        .texOffs(528, 273).addBox(-6F, 30F, -6F, 12F, 6F, 12F),
                PartPose.offsetAndRotation(20F, 2F, -24F, -0.31416F, 0F, -0.45379F));
        legFrontLeft.addOrReplaceChild("shin_front_left",
                CubeListBuilder.create()
                        .texOffs(480, 207).addBox(-4F, 0F, -4F, 8F, 38F, 8F)
                        .texOffs(132, 273).addBox(-7F, 34F, -7F, 14F, 7F, 14F),
                PartPose.offsetAndRotation(0F, 34F, 0F, 0.38397F, 0F, 0.41888F));
        legFrontLeft.addOrReplaceChild("brace_front_left",
                CubeListBuilder.create()
                        .texOffs(192, 311).addBox(-34F, -2F, -2F, 34F, 4F, 4F),
                PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, -0.5236F));
        PartDefinition legBackLeft = body.addOrReplaceChild("leg_back_left",
                CubeListBuilder.create()
                        .texOffs(56, 207).addBox(-5F, -4F, -5F, 10F, 40F, 10F)
                        .texOffs(576, 273).addBox(-6F, 30F, -6F, 12F, 6F, 12F),
                PartPose.offsetAndRotation(20F, 2F, 24F, 0.31416F, 0F, -0.45379F));
        legBackLeft.addOrReplaceChild("shin_back_left",
                CubeListBuilder.create()
                        .texOffs(512, 207).addBox(-4F, 0F, -4F, 8F, 38F, 8F)
                        .texOffs(188, 273).addBox(-7F, 34F, -7F, 14F, 7F, 14F),
                PartPose.offsetAndRotation(0F, 34F, 0F, -0.38397F, 0F, 0.41888F));
        legBackLeft.addOrReplaceChild("brace_back_left",
                CubeListBuilder.create()
                        .texOffs(268, 311).addBox(-34F, -2F, -2F, 34F, 4F, 4F),
                PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, -0.5236F));
        PartDefinition legFrontRight = body.addOrReplaceChild("leg_front_right",
                CubeListBuilder.create()
                        .texOffs(96, 207).addBox(-5F, -4F, -5F, 10F, 40F, 10F)
                        .texOffs(624, 273).addBox(-6F, 30F, -6F, 12F, 6F, 12F),
                PartPose.offsetAndRotation(-20F, 2F, -24F, -0.31416F, 0F, 0.45379F));
        legFrontRight.addOrReplaceChild("shin_front_right",
                CubeListBuilder.create()
                        .texOffs(544, 207).addBox(-4F, 0F, -4F, 8F, 38F, 8F)
                        .texOffs(244, 273).addBox(-7F, 34F, -7F, 14F, 7F, 14F),
                PartPose.offsetAndRotation(0F, 34F, 0F, 0.38397F, 0F, -0.41888F));
        legFrontRight.addOrReplaceChild("brace_front_right",
                CubeListBuilder.create()
                        .texOffs(344, 311).addBox(0F, -2F, -2F, 34F, 4F, 4F),
                PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0.5236F));
        PartDefinition legBackRight = body.addOrReplaceChild("leg_back_right",
                CubeListBuilder.create()
                        .texOffs(136, 207).addBox(-5F, -4F, -5F, 10F, 40F, 10F)
                        .texOffs(672, 273).addBox(-6F, 30F, -6F, 12F, 6F, 12F),
                PartPose.offsetAndRotation(-20F, 2F, 24F, 0.31416F, 0F, 0.45379F));
        legBackRight.addOrReplaceChild("shin_back_right",
                CubeListBuilder.create()
                        .texOffs(576, 207).addBox(-4F, 0F, -4F, 8F, 38F, 8F)
                        .texOffs(300, 273).addBox(-7F, 34F, -7F, 14F, 7F, 14F),
                PartPose.offsetAndRotation(0F, 34F, 0F, -0.38397F, 0F, -0.41888F));
        legBackRight.addOrReplaceChild("brace_back_right",
                CubeListBuilder.create()
                        .texOffs(420, 311).addBox(0F, -2F, -2F, 34F, 4F, 4F),
                PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0.5236F));
        body.addOrReplaceChild("post",
                CubeListBuilder.create()
                        .texOffs(608, 207).addBox(-7F, 0F, -7F, 14F, 26F, 14F)
                        .texOffs(0, 273).addBox(-9F, 22F, -9F, 18F, 5F, 18F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition shutterCloth = buck.addOrReplaceChild("shutter_cloth",
                CubeListBuilder.create()
                        .texOffs(688, 207).addBox(0F, -9F, -9F, 2F, 18F, 18F)
                        .texOffs(970, 207).addBox(1F, -9F, -1F, 2F, 18F, 2F),
                PartPose.offset(28F, -50F, -14F));
        PartDefinition armCloth = shutterCloth.addOrReplaceChild("arm_cloth",
                CubeListBuilder.create()
                        .texOffs(184, 296).addBox(0F, -3F, -3F, 34F, 6F, 6F)
                        .texOffs(842, 273).addBox(30F, -4F, -4F, 6F, 8F, 8F),
                PartPose.offset(1F, 0F, 0F));
        PartDefinition foreCloth = armCloth.addOrReplaceChild("fore_cloth",
                CubeListBuilder.create()
                        .texOffs(528, 296).addBox(0F, -2.5F, -2.5F, 32F, 5F, 5F),
                PartPose.offset(34F, 0F, 0F));
        foreCloth.addOrReplaceChild("hand_cloth",
                CubeListBuilder.create()
                        .texOffs(954, 273).addBox(0F, -6F, -1.5F, 9F, 12F, 3F)
                        .texOffs(716, 311).addBox(9F, -6F, -1F, 9F, 2F, 2F)
                        .texOffs(738, 311).addBox(9F, -2.7F, -1F, 11F, 2F, 2F)
                        .texOffs(764, 311).addBox(9F, 0.6F, -1F, 11F, 2F, 2F)
                        .texOffs(790, 311).addBox(9F, 3.9F, -1F, 9F, 2F, 2F)
                        .texOffs(1002, 273).addBox(2F, 6F, -1F, 3F, 7F, 2F),
                PartPose.offset(32F, 0F, 0F));
        PartDefinition shutterSack = buck.addOrReplaceChild("shutter_sack",
                CubeListBuilder.create()
                        .texOffs(728, 207).addBox(-2F, -9F, -9F, 2F, 18F, 18F)
                        .texOffs(978, 207).addBox(-3F, -9F, -1F, 2F, 18F, 2F),
                PartPose.offset(-28F, -50F, -14F));
        PartDefinition armSack = shutterSack.addOrReplaceChild("arm_sack",
                CubeListBuilder.create()
                        .texOffs(264, 296).addBox(-34F, -3F, -3F, 34F, 6F, 6F)
                        .texOffs(870, 273).addBox(-36F, -4F, -4F, 6F, 8F, 8F),
                PartPose.offset(-1F, 0F, 0F));
        PartDefinition foreSack = armSack.addOrReplaceChild("fore_sack",
                CubeListBuilder.create()
                        .texOffs(602, 296).addBox(-32F, -2.5F, -2.5F, 32F, 5F, 5F),
                PartPose.offset(-34F, 0F, 0F));
        PartDefinition handSack = foreSack.addOrReplaceChild("hand_sack",
                CubeListBuilder.create()
                        .texOffs(978, 273).addBox(-9F, -6F, -1.5F, 9F, 12F, 3F)
                        .texOffs(812, 311).addBox(-18.5F, -6F, -1F, 9F, 2F, 2F)
                        .texOffs(834, 311).addBox(-19.5F, -2.7F, -1F, 11F, 2F, 2F)
                        .texOffs(860, 311).addBox(-19.5F, 0.6F, -1F, 11F, 2F, 2F)
                        .texOffs(886, 311).addBox(-18.5F, 3.9F, -1F, 9F, 2F, 2F)
                        .texOffs(1012, 273).addBox(-5F, 6F, -1F, 3F, 7F, 2F),
                PartPose.offset(-32F, 0F, 0F));
        PartDefinition shutterBrake = buck.addOrReplaceChild("shutter_brake",
                CubeListBuilder.create()
                        .texOffs(768, 207).addBox(0F, -9F, -9F, 2F, 18F, 18F)
                        .texOffs(986, 207).addBox(1F, -9F, -1F, 2F, 18F, 2F),
                PartPose.offset(28F, -28F, 14F));
        PartDefinition armBrake = shutterBrake.addOrReplaceChild("arm_brake",
                CubeListBuilder.create()
                        .texOffs(344, 296).addBox(0F, -3F, -3F, 34F, 6F, 6F)
                        .texOffs(898, 273).addBox(30F, -4F, -4F, 6F, 8F, 8F),
                PartPose.offset(1F, 0F, 0F));
        PartDefinition foreBrake = armBrake.addOrReplaceChild("fore_brake",
                CubeListBuilder.create()
                        .texOffs(676, 296).addBox(0F, -2.5F, -2.5F, 32F, 5F, 5F),
                PartPose.offset(34F, 0F, 0F));
        PartDefinition handBrake = foreBrake.addOrReplaceChild("hand_brake",
                CubeListBuilder.create()
                        .texOffs(0, 296).addBox(0F, -6F, -1.5F, 9F, 12F, 3F)
                        .texOffs(908, 311).addBox(9F, -6F, -1F, 9F, 2F, 2F)
                        .texOffs(930, 311).addBox(9F, -2.7F, -1F, 11F, 2F, 2F)
                        .texOffs(956, 311).addBox(9F, 0.6F, -1F, 11F, 2F, 2F)
                        .texOffs(982, 311).addBox(9F, 3.9F, -1F, 9F, 2F, 2F)
                        .texOffs(824, 296).addBox(2F, 6F, -1F, 3F, 7F, 2F),
                PartPose.offset(32F, 0F, 0F));
        PartDefinition shutterFree = buck.addOrReplaceChild("shutter_free",
                CubeListBuilder.create()
                        .texOffs(808, 207).addBox(-2F, -9F, -9F, 2F, 18F, 18F)
                        .texOffs(994, 207).addBox(-3F, -9F, -1F, 2F, 18F, 2F),
                PartPose.offset(-28F, -28F, 14F));
        PartDefinition armFree = shutterFree.addOrReplaceChild("arm_free",
                CubeListBuilder.create()
                        .texOffs(424, 296).addBox(-34F, -3F, -3F, 34F, 6F, 6F)
                        .texOffs(926, 273).addBox(-36F, -4F, -4F, 6F, 8F, 8F),
                PartPose.offset(-1F, 0F, 0F));
        PartDefinition foreFree = armFree.addOrReplaceChild("fore_free",
                CubeListBuilder.create()
                        .texOffs(750, 296).addBox(-32F, -2.5F, -2.5F, 32F, 5F, 5F),
                PartPose.offset(-34F, 0F, 0F));
        foreFree.addOrReplaceChild("hand_free",
                CubeListBuilder.create()
                        .texOffs(24, 296).addBox(-9F, -6F, -1.5F, 9F, 12F, 3F)
                        .texOffs(0, 319).addBox(-18.5F, -6F, -1F, 9F, 2F, 2F)
                        .texOffs(22, 319).addBox(-19.5F, -2.7F, -1F, 11F, 2F, 2F)
                        .texOffs(48, 319).addBox(-19.5F, 0.6F, -1F, 11F, 2F, 2F)
                        .texOffs(74, 319).addBox(-18.5F, 3.9F, -1F, 9F, 2F, 2F)
                        .texOffs(834, 296).addBox(-5F, 6F, -1F, 3F, 7F, 2F),
                PartPose.offset(-32F, 0F, 0F));
        handSack.addOrReplaceChild("sack",
                CubeListBuilder.create()
                        .texOffs(746, 273).addBox(-6F, -12F, -6F, 12F, 5F, 12F)
                        .texOffs(356, 273).addBox(-9F, -7F, -8F, 18F, 5F, 16F)
                        .texOffs(72, 273).addBox(-6F, -2F, -9F, 12F, 4F, 18F)
                        .texOffs(76, 296).addBox(-10F, -2F, -5F, 20F, 4F, 10F)
                        .texOffs(424, 273).addBox(-9F, 2F, -8F, 18F, 5F, 16F)
                        .texOffs(794, 273).addBox(-6F, 7F, -6F, 12F, 5F, 12F)
                        .texOffs(504, 296).addBox(-3F, -17F, -3F, 6F, 6F, 6F),
                PartPose.offset(-10F, 2F, -6F));
        handBrake.addOrReplaceChild("rope",
                CubeListBuilder.create()
                        .texOffs(1012, 0).addBox(-1F, 0F, -1F, 2F, 46F, 2F)
                        .texOffs(844, 296).addBox(-2F, 44F, -2F, 4F, 5F, 4F),
                PartPose.offset(10F, 0F, 0F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
}
