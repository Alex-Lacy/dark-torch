// Written by tools/sculpt.py from tools/creatures/callers.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** One of the Two Who Call. */
public class CallerDarkModel extends EntityModel<LivingEntityRenderState> {
    public CallerDarkModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition hips = body.addOrReplaceChild("hips",
                CubeListBuilder.create()
                        .texOffs(142, 26).addBox(-7.5F, -5F, -5F, 15F, 9F, 10F)
                        .texOffs(24, 26).addBox(-8.5F, 0F, -6F, 17F, 8F, 12F),
                PartPose.offset(0F, -21F, 2F));
        PartDefinition torso = hips.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(40, 47).addBox(-7F, -9F, -4F, 14F, 10F, 8F)
                        .texOffs(54, 0).addBox(-10F, -21F, -6F, 20F, 13F, 12F)
                        .texOffs(158, 0).addBox(-11F, -23F, -4F, 22F, 10F, 11F)
                        .texOffs(104, 47).addBox(-4F, -20F, -7F, 8F, 14F, 2F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.24435F, 0F, 0F));
        PartDefinition neck = torso.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(192, 26).addBox(-4.5F, -8F, -4F, 9F, 10F, 9F)
                        .texOffs(118, 0).addBox(-5.5F, -7F, -1F, 11F, 15F, 9F),
                PartPose.offsetAndRotation(0F, -20F, -2F, 0.13963F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 47).addBox(-5F, -7F, -6F, 10F, 9F, 10F)
                        .texOffs(220, 47).addBox(-3.5F, -4F, -13F, 7F, 6F, 8F)
                        .texOffs(48, 80).addBox(-3F, -5F, -10F, 6F, 2F, 6F)
                        .texOffs(172, 80).addBox(-2.5F, -3.5F, -14F, 5F, 4F, 1F)
                        .texOffs(170, 66).addBox(-5.5F, -9F, -4F, 11F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -7F, -1F, -0.38397F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(92, 66).addBox(-3F, 0F, -9F, 6F, 2F, 10F)
                        .texOffs(220, 80).addBox(-2.5F, -1F, -9F, 5F, 1F, 1F)
                        .texOffs(124, 66).addBox(-2F, 2F, -8F, 4F, 9F, 3F),
                PartPose.offset(0F, 2F, -3F));
        head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(120, 80).addBox(-1F, -1.5F, -1.5F, 2F, 3F, 3F),
                PartPose.offset(4.6F, -3.5F, -5F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(184, 80).addBox(0F, -1F, -1.5F, 7F, 3F, 2F),
                PartPose.offsetAndRotation(5F, -4F, 0F, 0F, 0F, 0.24435F));
        PartDefinition horn0Left = head.addOrReplaceChild("horn_0_left",
                CubeListBuilder.create()
                        .texOffs(44, 66).addBox(-1.5F, -9F, -1.5F, 3F, 10F, 3F),
                PartPose.offsetAndRotation(3F, -8F, -1F, -0.59341F, 0F, 0.27925F));
        PartDefinition horn1Left = horn0Left.addOrReplaceChild("horn_1_left",
                CubeListBuilder.create()
                        .texOffs(56, 66).addBox(-1.5F, -9F, -1.5F, 3F, 10F, 3F),
                PartPose.offsetAndRotation(0F, -9F, 0F, 0.17104F, 0F, -0.13963F));
        PartDefinition horn2Left = horn1Left.addOrReplaceChild("horn_2_left",
                CubeListBuilder.create()
                        .texOffs(248, 0).addBox(-1F, -9F, -1F, 2F, 10F, 2F),
                PartPose.offsetAndRotation(0F, -9F, 0F, 0.17104F, 0F, -0.17453F));
        horn2Left.addOrReplaceChild("horn_3_left",
                CubeListBuilder.create()
                        .texOffs(250, 47).addBox(-0.5F, -8F, -0.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(0F, -9F, 0F, 0.10472F, 0F, -0.24435F));
        PartDefinition armLeft = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(224, 0).addBox(-3F, -3F, -3F, 6F, 15F, 6F)
                        .texOffs(124, 47).addBox(-3.5F, -4F, -3.5F, 7F, 8F, 7F),
                PartPose.offsetAndRotation(12F, -19F, 0F, -0.13963F, 0F, -0.13963F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(228, 26).addBox(-2.5F, 0F, -2.5F, 5F, 12F, 5F)
                        .texOffs(0, 66).addBox(-3F, 5F, -2F, 6F, 9F, 5F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -0.38397F, 0F, 0F));
        foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(72, 80).addBox(-3F, 0F, -2F, 6F, 4F, 4F)
                        .texOffs(130, 80).addBox(-3F, 4F, -2F, 2F, 4F, 2F)
                        .texOffs(242, 66).addBox(-1F, 4F, -2.5F, 2F, 5F, 2F)
                        .texOffs(138, 80).addBox(1F, 4F, -2F, 2F, 4F, 2F),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition thighLeft = hips.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(82, 26).addBox(-3.5F, -2F, -4F, 7F, 12F, 8F),
                PartPose.offsetAndRotation(5F, 2F, 0F, -0.55851F, 0F, -0.069813F));
        PartDefinition shankLeft = thighLeft.addOrReplaceChild("shank_left",
                CubeListBuilder.create()
                        .texOffs(152, 47).addBox(-2.5F, -1F, -2.5F, 5F, 10F, 5F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 1.1519F, 0F, 0.069813F));
        shankLeft.addOrReplaceChild("hoof_left",
                CubeListBuilder.create()
                        .texOffs(138, 66).addBox(-2F, -1F, -2F, 4F, 8F, 4F)
                        .texOffs(226, 66).addBox(-2.5F, 6F, -4F, 2F, 3F, 6F)
                        .texOffs(0, 80).addBox(0.5F, 6F, -4F, 2F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 8F, 0F, -0.59341F, 0F, 0F));
        head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(146, 80).addBox(-1F, -1.5F, -1.5F, 2F, 3F, 3F),
                PartPose.offset(-4.6F, -3.5F, -5F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(202, 80).addBox(-7F, -1F, -1.5F, 7F, 3F, 2F),
                PartPose.offsetAndRotation(-5F, -4F, 0F, 0F, 0F, -0.24435F));
        PartDefinition horn0Right = head.addOrReplaceChild("horn_0_right",
                CubeListBuilder.create()
                        .texOffs(68, 66).addBox(-1.5F, -9F, -1.5F, 3F, 10F, 3F),
                PartPose.offsetAndRotation(-3F, -8F, -1F, -0.59341F, 0F, -0.27925F));
        PartDefinition horn1Right = horn0Right.addOrReplaceChild("horn_1_right",
                CubeListBuilder.create()
                        .texOffs(80, 66).addBox(-1.5F, -9F, -1.5F, 3F, 10F, 3F),
                PartPose.offsetAndRotation(0F, -9F, 0F, 0.17104F, 0F, 0.13963F));
        PartDefinition horn2Right = horn1Right.addOrReplaceChild("horn_2_right",
                CubeListBuilder.create()
                        .texOffs(248, 26).addBox(-1F, -9F, -1F, 2F, 10F, 2F),
                PartPose.offsetAndRotation(0F, -9F, 0F, 0.17104F, 0F, 0.17453F));
        horn2Right.addOrReplaceChild("horn_3_right",
                CubeListBuilder.create()
                        .texOffs(206, 66).addBox(-0.5F, -8F, -0.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(0F, -9F, 0F, 0.10472F, 0F, 0.24435F));
        PartDefinition armRight = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(0, 26).addBox(-3F, -3F, -3F, 6F, 15F, 6F)
                        .texOffs(172, 47).addBox(-3.5F, -4F, -3.5F, 7F, 8F, 7F),
                PartPose.offsetAndRotation(-12F, -19F, 0F, -0.13963F, 0F, 0.13963F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(84, 47).addBox(-2.5F, 0F, -2.5F, 5F, 12F, 5F)
                        .texOffs(22, 66).addBox(-3F, 5F, -2F, 6F, 9F, 5F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -0.38397F, 0F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(92, 80).addBox(-3F, 0F, -2F, 6F, 4F, 4F)
                        .texOffs(156, 80).addBox(-3F, 4F, -2F, 2F, 4F, 2F)
                        .texOffs(112, 80).addBox(-1F, 4F, -2.5F, 2F, 5F, 2F)
                        .texOffs(164, 80).addBox(1F, 4F, -2F, 2F, 4F, 2F),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition thighRight = hips.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(112, 26).addBox(-3.5F, -2F, -4F, 7F, 12F, 8F),
                PartPose.offsetAndRotation(-5F, 2F, 0F, -0.55851F, 0F, 0.069813F));
        PartDefinition shankRight = thighRight.addOrReplaceChild("shank_right",
                CubeListBuilder.create()
                        .texOffs(200, 47).addBox(-2.5F, -1F, -2.5F, 5F, 10F, 5F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 1.1519F, 0F, -0.069813F));
        shankRight.addOrReplaceChild("hoof_right",
                CubeListBuilder.create()
                        .texOffs(154, 66).addBox(-2F, -1F, -2F, 4F, 8F, 4F)
                        .texOffs(16, 80).addBox(-2.5F, 6F, -4F, 2F, 3F, 6F)
                        .texOffs(32, 80).addBox(0.5F, 6F, -4F, 2F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 8F, 0F, -0.59341F, 0F, 0F));
        hips.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(210, 66).addBox(-2F, -5F, 0F, 4F, 6F, 4F),
                PartPose.offsetAndRotation(0F, -3F, 5F, -0.5236F, 0F, 0F));
        handRight.addOrReplaceChild("stone",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7F, -6F, -7F, 14F, 13F, 13F),
                PartPose.offset(0F, 9F, -3F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
