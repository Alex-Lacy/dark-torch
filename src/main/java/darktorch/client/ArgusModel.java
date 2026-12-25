// Written by tools/sculpt.py from tools/creatures/argus.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** His eyes sleep in shifts. */
public class ArgusModel extends EntityModel<LivingEntityRenderState> {
    public ArgusModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(136, 103).addBox(-9F, -6F, -5.5F, 18F, 10F, 11F)
                        .texOffs(8, 0).addBox(-10F, -1F, -6.5F, 20F, 15F, 13F)
                        .texOffs(0, 148).addBox(-9.6F, -3.4F, -6.2F, 19F, 3F, 12F)
                        .texOffs(138, 163).addBox(-1.5F, -4F, -7F, 3F, 4F, 1F),
                PartPose.offset(0F, -6F, 0F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(410, 0).addBox(-11F, -19F, -6F, 22F, 14F, 13F)
                        .texOffs(118, 127).addBox(-9.5F, -6F, -6.4F, 19F, 7F, 12F)
                        .texOffs(346, 148).addBox(-8F, -21F, -4F, 16F, 3F, 10F),
                PartPose.offset(0F, -5F, 0F));
        chest.addOrReplaceChild("mantle",
                CubeListBuilder.create()
                        .texOffs(194, 103).addBox(1.5F, -20.6F, -6.8F, 10F, 6F, 15F)
                        .texOffs(244, 103).addBox(-12F, -8F, -6.9F, 14F, 6F, 15F),
                PartPose.offset(0F, 0F, 0F));
        chest.addOrReplaceChild("sash",
                CubeListBuilder.create()
                        .texOffs(180, 127).addBox(-14.6F, -2.6F, -6.6F, 27F, 5F, 14F),
                PartPose.offsetAndRotation(0F, -11F, 0F, 0F, 0F, -0.71558F));
        PartDefinition neck = chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(462, 127).addBox(-4.5F, -4F, -4.5F, 9F, 6F, 9F),
                PartPose.offset(0F, -19F, -1F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-7F, -14F, -7F, 14F, 14F, 14F)
                        .texOffs(54, 163).addBox(-7.8F, -9F, -2F, 1F, 5F, 4F)
                        .texOffs(64, 163).addBox(6.8F, -9F, -2F, 1F, 5F, 4F)
                        .texOffs(18, 163).addBox(-5F, -1.4F, -7.6F, 10F, 2F, 8F),
                PartPose.offset(0F, -3F, -0.5F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(280, 76).addBox(-3F, -4F, -4.5F, 8F, 15F, 9F),
                PartPose.offset(12.5F, -16F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(480, 0).addBox(-3.5F, -2F, -3.8F, 7F, 13F, 8F)
                        .texOffs(424, 148).addBox(-4F, 9F, -4.2F, 8F, 4F, 8F),
                PartPose.offset(1F, 13F, 0F));
        foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(486, 103).addBox(-3F, -1F, -3.5F, 6F, 6F, 7F)
                        .texOffs(74, 163).addBox(-1.2F, 0F, -5F, 3F, 3F, 3F),
                PartPose.offset(0F, 13F, 0F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(302, 103).addBox(-4F, 0F, -4F, 8F, 13F, 8F)
                        .texOffs(262, 127).addBox(-4.6F, -1F, -4.8F, 9F, 9F, 10F),
                PartPose.offset(5F, 3F, 0F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(484, 76).addBox(-3.4F, -1F, -3.6F, 7F, 13F, 7F)
                        .texOffs(62, 148).addBox(-3.8F, 4F, -4F, 8F, 7F, 8F),
                PartPose.offset(0F, 12F, 0F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(270, 148).addBox(-4F, 0F, -7F, 8F, 3F, 11F),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(314, 76).addBox(-5F, -4F, -4.5F, 8F, 15F, 9F),
                PartPose.offset(-12.5F, -16F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(334, 103).addBox(-3.5F, -2F, -3.8F, 7F, 13F, 8F)
                        .texOffs(456, 148).addBox(-4F, 9F, -4.2F, 8F, 4F, 8F),
                PartPose.offset(-1F, 13F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(398, 148).addBox(-3F, -1F, -3.5F, 6F, 6F, 7F)
                        .texOffs(86, 163).addBox(-1.8F, 0F, -5F, 3F, 3F, 3F),
                PartPose.offset(0F, 13F, 0F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(364, 103).addBox(-4F, 0F, -4F, 8F, 13F, 8F)
                        .texOffs(300, 127).addBox(-4.6F, -1F, -4.8F, 9F, 9F, 10F),
                PartPose.offset(-5F, 3F, 0F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(90, 127).addBox(-3.4F, -1F, -3.6F, 7F, 13F, 7F)
                        .texOffs(94, 148).addBox(-3.8F, 4F, -4F, 8F, 7F, 8F),
                PartPose.offset(0F, 12F, 0F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(308, 148).addBox(-4F, 0F, -7F, 8F, 3F, 11F),
                PartPose.offset(0F, 12F, 0F));
        chest.addOrReplaceChild("eyes_front_chest",
                CubeListBuilder.create()
                        .texOffs(0, 76).addBox(-11F, -19F, -6F, 22F, 14F, 13F, new CubeDeformation(0.15F))
                        .texOffs(338, 127).addBox(-9.5F, -6F, -6.4F, 19F, 7F, 12F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        chest.addOrReplaceChild("eyes_back_chest",
                CubeListBuilder.create()
                        .texOffs(70, 76).addBox(-11F, -19F, -6F, 22F, 14F, 13F, new CubeDeformation(0.15F))
                        .texOffs(400, 127).addBox(-9.5F, -6F, -6.4F, 19F, 7F, 12F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        chest.addOrReplaceChild("eyes_left_chest",
                CubeListBuilder.create()
                        .texOffs(140, 76).addBox(-11F, -19F, -6F, 22F, 14F, 13F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        chest.addOrReplaceChild("eyes_right_chest",
                CubeListBuilder.create()
                        .texOffs(210, 76).addBox(-11F, -19F, -6F, 22F, 14F, 13F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        neck.addOrReplaceChild("eyes_front_neck",
                CubeListBuilder.create()
                        .texOffs(126, 148).addBox(-4.5F, -4F, -4.5F, 9F, 6F, 9F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        neck.addOrReplaceChild("eyes_left_neck",
                CubeListBuilder.create()
                        .texOffs(162, 148).addBox(-4.5F, -4F, -4.5F, 9F, 6F, 9F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        neck.addOrReplaceChild("eyes_right_neck",
                CubeListBuilder.create()
                        .texOffs(198, 148).addBox(-4.5F, -4F, -4.5F, 9F, 6F, 9F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        neck.addOrReplaceChild("eyes_back_neck",
                CubeListBuilder.create()
                        .texOffs(234, 148).addBox(-4.5F, -4F, -4.5F, 9F, 6F, 9F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("eyes_front",
                CubeListBuilder.create()
                        .texOffs(130, 0).addBox(-7F, -14F, -7F, 14F, 14F, 14F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("eyes_left",
                CubeListBuilder.create()
                        .texOffs(186, 0).addBox(-7F, -14F, -7F, 14F, 14F, 14F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("eyes_right",
                CubeListBuilder.create()
                        .texOffs(242, 0).addBox(-7F, -14F, -7F, 14F, 14F, 14F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("eyes_back",
                CubeListBuilder.create()
                        .texOffs(298, 0).addBox(-7F, -14F, -7F, 14F, 14F, 14F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("eyes_crown",
                CubeListBuilder.create()
                        .texOffs(354, 0).addBox(-7F, -14F, -7F, 14F, 14F, 14F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        armLeft.addOrReplaceChild("eyes_left_arm_left",
                CubeListBuilder.create()
                        .texOffs(348, 76).addBox(-3F, -4F, -4.5F, 8F, 15F, 9F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        armLeft.addOrReplaceChild("eyes_front_arm_left",
                CubeListBuilder.create()
                        .texOffs(382, 76).addBox(-3F, -4F, -4.5F, 8F, 15F, 9F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        armLeft.addOrReplaceChild("eyes_back_arm_left",
                CubeListBuilder.create()
                        .texOffs(416, 76).addBox(-3F, -4F, -4.5F, 8F, 15F, 9F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        armLeft.addOrReplaceChild("eyes_crown_arm_left",
                CubeListBuilder.create()
                        .texOffs(450, 76).addBox(-3F, -4F, -4.5F, 8F, 15F, 9F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        foreLeft.addOrReplaceChild("eyes_left_fore_left",
                CubeListBuilder.create()
                        .texOffs(396, 103).addBox(-3.5F, -2F, -3.8F, 7F, 13F, 8F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        foreLeft.addOrReplaceChild("eyes_front_fore_left",
                CubeListBuilder.create()
                        .texOffs(426, 103).addBox(-3.5F, -2F, -3.8F, 7F, 13F, 8F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        foreLeft.addOrReplaceChild("eyes_back_fore_left",
                CubeListBuilder.create()
                        .texOffs(456, 103).addBox(-3.5F, -2F, -3.8F, 7F, 13F, 8F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        armRight.addOrReplaceChild("eyes_right_arm_right",
                CubeListBuilder.create()
                        .texOffs(0, 103).addBox(-5F, -4F, -4.5F, 8F, 15F, 9F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        armRight.addOrReplaceChild("eyes_front_arm_right",
                CubeListBuilder.create()
                        .texOffs(34, 103).addBox(-5F, -4F, -4.5F, 8F, 15F, 9F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        armRight.addOrReplaceChild("eyes_back_arm_right",
                CubeListBuilder.create()
                        .texOffs(68, 103).addBox(-5F, -4F, -4.5F, 8F, 15F, 9F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        armRight.addOrReplaceChild("eyes_crown_arm_right",
                CubeListBuilder.create()
                        .texOffs(102, 103).addBox(-5F, -4F, -4.5F, 8F, 15F, 9F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        foreRight.addOrReplaceChild("eyes_right_fore_right",
                CubeListBuilder.create()
                        .texOffs(0, 127).addBox(-3.5F, -2F, -3.8F, 7F, 13F, 8F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        foreRight.addOrReplaceChild("eyes_front_fore_right",
                CubeListBuilder.create()
                        .texOffs(30, 127).addBox(-3.5F, -2F, -3.8F, 7F, 13F, 8F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        foreRight.addOrReplaceChild("eyes_back_fore_right",
                CubeListBuilder.create()
                        .texOffs(60, 127).addBox(-3.5F, -2F, -3.8F, 7F, 13F, 8F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition crook = handRight.addOrReplaceChild("crook",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1F, -44F, -1F, 2F, 74F, 2F)
                        .texOffs(488, 148).addBox(-1F, -47F, -8F, 2F, 3F, 9F)
                        .texOffs(498, 127).addBox(-1F, -46F, -10F, 2F, 9F, 2F)
                        .texOffs(98, 163).addBox(-1F, -39F, -8.4F, 2F, 2F, 4F)
                        .texOffs(110, 163).addBox(-1.3F, -34F, -1.3F, 3F, 3F, 3F)
                        .texOffs(122, 163).addBox(-1.3F, 27F, -1.3F, 3F, 3F, 3F),
                PartPose.offset(0F, 2.5F, -1F));
        crook.addOrReplaceChild("clapper",
                CubeListBuilder.create()
                        .texOffs(146, 163).addBox(-0.4F, 0F, -0.4F, 1F, 3F, 1F)
                        .texOffs(0, 163).addBox(-2.5F, 3F, -2F, 5F, 7F, 4F)
                        .texOffs(506, 127).addBox(-3F, 4F, -0.7F, 1F, 5F, 1F)
                        .texOffs(134, 163).addBox(2F, 4F, -0.7F, 1F, 5F, 1F)
                        .texOffs(150, 163).addBox(-0.6F, 9F, -0.6F, 1F, 3F, 1F),
                PartPose.offset(0F, -37F, -7F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
