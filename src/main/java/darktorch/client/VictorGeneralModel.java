// Written by tools/sculpt.py from tools/creatures/general.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** He has never lost twice to the same thing. */
public class VictorGeneralModel extends EntityModel<LivingEntityRenderState> {
    public VictorGeneralModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(58, 85).addBox(-3.5F, -3F, -2F, 7F, 4F, 4F)
                        .texOffs(32, 62).addBox(-4F, -1.5F, -2.5F, 8F, 6F, 5F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(24, 33).addBox(-4F, -12F, -2.2F, 8F, 9F, 5F)
                        .texOffs(80, 85).addBox(-3F, -4F, -1.8F, 6F, 4F, 4F)
                        .texOffs(68, 95).addBox(-5F, -12.6F, -2F, 10F, 3F, 4F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(82, 103).addBox(-1.5F, -2F, -1.5F, 3F, 3F, 3F)
                        .texOffs(24, 48).addBox(-3F, -9F, -3.4F, 6F, 7F, 6F)
                        .texOffs(58, 62).addBox(-3.4F, -9.6F, -2.8F, 7F, 5F, 6F)
                        .texOffs(124, 110).addBox(-0.6F, -6.4F, -4.4F, 1F, 2F, 1F)
                        .texOffs(94, 110).addBox(-2F, -2.6F, -3.8F, 4F, 1F, 3F),
                PartPose.offset(0F, -12F, 0F));
        PartDefinition helm = head.addOrReplaceChild("helm",
                CubeListBuilder.create()
                        .texOffs(48, 48).addBox(-4F, -5.4F, -4.4F, 8F, 5F, 8F)
                        .texOffs(84, 62).addBox(-4F, -0.4F, -4.4F, 2F, 5F, 6F)
                        .texOffs(100, 62).addBox(2F, -0.4F, -4.4F, 2F, 5F, 6F)
                        .texOffs(100, 85).addBox(-4F, -0.4F, 1F, 8F, 5F, 3F)
                        .texOffs(76, 110).addBox(-0.6F, -0.6F, -5F, 1F, 4F, 1F)
                        .texOffs(70, 74).addBox(-4.4F, -1.4F, -4.8F, 9F, 1F, 9F),
                PartPose.offset(0F, -5F, 0F));
        helm.addOrReplaceChild("crest",
                CubeListBuilder.create()
                        .texOffs(0, 74).addBox(-0.8F, -2F, -4F, 2F, 2F, 9F)
                        .texOffs(50, 33).addBox(-1F, -6F, -5F, 2F, 4F, 10F)
                        .texOffs(74, 33).addBox(-0.9F, -4F, 4.6F, 2F, 11F, 3F),
                PartPose.offset(0F, -5F, 0F));
        PartDefinition cuirass = chest.addOrReplaceChild("cuirass",
                CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-5F, -6.4F, -3.6F, 10F, 12F, 7F)
                        .texOffs(0, 85).addBox(-5.4F, 4.6F, -4F, 11F, 2F, 8F)
                        .texOffs(96, 95).addBox(-5F, 6F, -3.7F, 2F, 6F, 1F)
                        .texOffs(122, 85).addBox(-2.98F, 6F, -3.7F, 2F, 7F, 1F)
                        .texOffs(102, 95).addBox(-0.96F, 6F, -3.7F, 2F, 6F, 1F)
                        .texOffs(0, 95).addBox(1.06F, 6F, -3.7F, 2F, 7F, 1F)
                        .texOffs(108, 95).addBox(3.08F, 6F, -3.7F, 2F, 6F, 1F)
                        .texOffs(114, 95).addBox(-5F, 6F, 2.8F, 2F, 6F, 1F)
                        .texOffs(6, 95).addBox(-2.98F, 6F, 2.8F, 2F, 7F, 1F)
                        .texOffs(120, 95).addBox(-0.96F, 6F, 2.8F, 2F, 6F, 1F)
                        .texOffs(12, 95).addBox(1.06F, 6F, 2.8F, 2F, 7F, 1F)
                        .texOffs(0, 103).addBox(3.08F, 6F, 2.8F, 2F, 6F, 1F)
                        .texOffs(114, 48).addBox(-5.2F, 6F, -2.6F, 1F, 6F, 5F)
                        .texOffs(116, 62).addBox(4.2F, 6F, -2.6F, 1F, 6F, 5F)
                        .texOffs(0, 116).addBox(-1F, -5F, -4.4F, 2F, 2F, 1F),
                PartPose.offset(0F, -6.5F, 0.2F));
        PartDefinition cape = cuirass.addOrReplaceChild("cape",
                CubeListBuilder.create()
                        .texOffs(92, 48).addBox(-5F, 0F, 0F, 10F, 11F, 1F)
                        .texOffs(94, 103).addBox(-3.6F, -2.4F, -2.4F, 7F, 3F, 3F),
                PartPose.offsetAndRotation(0F, -6F, 3.6F, 0.12217F, 0F, 0F));
        cape.addOrReplaceChild("cape_low",
                CubeListBuilder.create()
                        .texOffs(0, 33).addBox(-5.5F, 0F, -0.5F, 11F, 14F, 1F),
                PartPose.offsetAndRotation(0F, 11F, 0.5F, 0.069813F, 0F, 0F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(116, 33).addBox(-1.5F, -1.4F, -1.5F, 3F, 10F, 3F),
                PartPose.offset(6F, -11F, 0F));
        armLeft.addOrReplaceChild("pauldron_left",
                CubeListBuilder.create()
                        .texOffs(106, 74).addBox(-2.4F, -2.6F, -2.6F, 5F, 4F, 5F)
                        .texOffs(6, 103).addBox(-2.1F, 1.4F, -2.2F, 4F, 3F, 4F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(22, 74).addBox(-1.4F, -0.6F, -1.4F, 3F, 8F, 3F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition handLeft = foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(114, 103).addBox(-1.4F, -0.4F, -1.6F, 3F, 3F, 3F),
                PartPose.offset(0F, 7.4F, 0F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(84, 33).addBox(-1.8F, 0F, -1.9F, 4F, 10F, 4F),
                PartPose.offset(2.2F, 0F, 0F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(0, 110).addBox(-1.8F, -1.2F, -2F, 4F, 3F, 3F)
                        .texOffs(34, 74).addBox(-1.4F, 1F, -1.4F, 3F, 8F, 3F),
                PartPose.offset(0F, 9.5F, 0F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(18, 95).addBox(-1.6F, 0F, -3.8F, 3F, 2F, 6F)
                        .texOffs(22, 103).addBox(-1.8F, 1.2F, -4F, 4F, 1F, 6F)
                        .texOffs(6, 116).addBox(-1.7F, -0.4F, -0.8F, 3F, 1F, 2F),
                PartPose.offset(0F, 8.5F, 0F));
        shinLeft.addOrReplaceChild("greaves_left",
                CubeListBuilder.create()
                        .texOffs(14, 110).addBox(-2.2F, -2.4F, -2.6F, 4F, 3F, 3F)
                        .texOffs(0, 62).addBox(-2F, 0.8F, -2.2F, 4F, 8F, 4F)
                        .texOffs(124, 0).addBox(-0.5F, 1F, -2.7F, 1F, 6F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(80, 48).addBox(-1.5F, -1.4F, -1.5F, 3F, 10F, 3F),
                PartPose.offset(-6F, -11F, 0F));
        armRight.addOrReplaceChild("pauldron_right",
                CubeListBuilder.create()
                        .texOffs(38, 85).addBox(-2.4F, -2.6F, -2.6F, 5F, 4F, 5F)
                        .texOffs(42, 103).addBox(-2.1F, 1.4F, -2.2F, 4F, 3F, 4F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(46, 74).addBox(-1.4F, -0.6F, -1.4F, 3F, 8F, 3F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(28, 110).addBox(-1.4F, -0.4F, -1.6F, 3F, 3F, 3F),
                PartPose.offset(0F, 7.4F, 0F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(100, 33).addBox(-1.8F, 0F, -1.9F, 4F, 10F, 4F),
                PartPose.offset(-2.2F, 0F, 0F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(40, 110).addBox(-1.8F, -1.2F, -2F, 4F, 3F, 3F)
                        .texOffs(58, 74).addBox(-1.4F, 1F, -1.4F, 3F, 8F, 3F),
                PartPose.offset(0F, 9.5F, 0F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(36, 95).addBox(-1.6F, 0F, -3.8F, 3F, 2F, 6F)
                        .texOffs(58, 103).addBox(-1.8F, 1.2F, -4F, 4F, 1F, 6F)
                        .texOffs(16, 116).addBox(-1.7F, -0.4F, -0.8F, 3F, 1F, 2F),
                PartPose.offset(0F, 8.5F, 0F));
        shinRight.addOrReplaceChild("greaves_right",
                CubeListBuilder.create()
                        .texOffs(54, 110).addBox(-2.2F, -2.4F, -2.6F, 4F, 3F, 3F)
                        .texOffs(16, 62).addBox(-2F, 0.8F, -2.2F, 4F, 8F, 4F)
                        .texOffs(78, 103).addBox(-0.5F, 1F, -2.7F, 1F, 6F, 1F),
                PartPose.offset(0F, 0F, 0F));
        handLeft.addOrReplaceChild("shield",
                CubeListBuilder.create()
                        .texOffs(66, 0).addBox(-1F, -9F, -5.5F, 1F, 20F, 11F)
                        .texOffs(68, 110).addBox(0F, -1.6F, -1.6F, 1F, 3F, 3F),
                PartPose.offset(1.6F, 0F, 0F));
        handRight.addOrReplaceChild("sword",
                CubeListBuilder.create()
                        .texOffs(108, 110).addBox(-0.8F, -0.8F, 1.2F, 2F, 2F, 2F)
                        .texOffs(116, 110).addBox(-0.7F, -0.7F, -2F, 1F, 1F, 3F)
                        .texOffs(80, 110).addBox(-0.8F, -2F, -3F, 2F, 4F, 1F)
                        .texOffs(0, 48).addBox(-0.4F, -1.4F, -14F, 1F, 3F, 11F)
                        .texOffs(86, 110).addBox(-0.4F, -0.8F, -17F, 1F, 2F, 3F),
                PartPose.offset(0F, 1.4F, 0F));
        handRight.addOrReplaceChild("javelin",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.5F, -0.5F, -16F, 1F, 1F, 32F)
                        .texOffs(54, 95).addBox(-0.6F, -1.2F, -22F, 1F, 2F, 6F)
                        .texOffs(26, 116).addBox(-0.5F, -0.5F, -24F, 1F, 1F, 2F),
                PartPose.offset(0F, 1.4F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
