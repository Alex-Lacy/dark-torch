package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WrestlerModel extends EntityModel<LivingEntityRenderState> {
    public WrestlerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-5F, -2F, -3.08F, 10F, 5F, 6F),
            PartPose.offset(0F, 5F, 0F));

        PartDefinition body = hips.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(32, 0).addBox(-4.5F, -9F, -3F, 9F, 9F, 6F)
            .texOffs(62, 0).addBox(-6F, -14F, -3.5F, 12F, 8F, 7F)
            .texOffs(100, 0).addBox(-3.5F, -17F, -2.5F, 7F, 5F, 5F)
            .texOffs(124, 0).addBox(-5.5F, -3.15F, -3.4F, 11F, 3F, 7F),
            PartPose.offset(0F, 0F, 0F));

        PartDefinition leftTrap = body.addOrReplaceChild("leftTrap", CubeListBuilder.create()
            .texOffs(160, 0).addBox(-3F, -1.5F, -2.86F, 6F, 3F, 6F),
            PartPose.offsetAndRotation(3.42F, -14F, 0F, 0F, 0F, 0.38F));

        PartDefinition rightTrap = body.addOrReplaceChild("rightTrap", CubeListBuilder.create()
            .texOffs(184, 0).addBox(-3F, -1.5F, -2.86F, 6F, 3F, 6F),
            PartPose.offsetAndRotation(-3.42F, -14F, 0F, 0F, 0F, -0.38F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(208, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F)
            .texOffs(240, 0).addBox(-0.5F, -4F, -4.8F, 1F, 2F, 1F)
            .texOffs(0, 16).addBox(-3F, -2F, -4.15F, 6F, 3F, 4F),
            PartPose.offset(0F, -16F, -0.6F));

        PartDefinition hood = head.addOrReplaceChild("hood", CubeListBuilder.create()
            .texOffs(20, 16).addBox(-5F, -9.5F, -6F, 10F, 2F, 11F)
            .texOffs(62, 16).addBox(-4.93F, -7.8F, 3.6F, 10F, 10F, 2F)
            .texOffs(86, 16).addBox(-5.35F, -7.9F, -6.2F, 2F, 10F, 10F)
            .texOffs(110, 16).addBox(3.35F, -7.9F, -6.2F, 2F, 10F, 10F)
            .texOffs(134, 16).addBox(-5.1F, -8.6F, -6.6F, 10F, 2F, 2F),
            PartPose.offset(0F, 0F, 0F));

        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
            .texOffs(158, 16).addBox(-3F, -2.18F, -3F, 6F, 5F, 6F)
            .texOffs(182, 16).addBox(-2.5F, 1F, -2.5F, 5F, 8F, 5F),
            PartPose.offset(8F, -12F, 0F));

        PartDefinition leftForearm = leftArm.addOrReplaceChild("leftForearm", CubeListBuilder.create()
            .texOffs(202, 16).addBox(-2.43F, -0.5F, -2.6F, 5F, 6F, 5F)
            .texOffs(222, 16).addBox(-2F, 4F, -2F, 4F, 4F, 4F),
            PartPose.offset(0F, 8F, 0F));

        PartDefinition leftHand = leftForearm.addOrReplaceChild("leftHand", CubeListBuilder.create()
            .texOffs(238, 16).addBox(-1.5F, -0.4F, -2.08F, 3F, 3F, 4F)
            .texOffs(0, 36).addBox(-1.95F, 2.3F, -1.95F, 3F, 2F, 4F)
            .texOffs(14, 36).addBox(-2.45F, 0.1F, -2.7F, 2F, 2F, 2F),
            PartPose.offset(0F, 7.5F, 0F));

        PartDefinition light = leftHand.addOrReplaceChild("light", CubeListBuilder.create()
            .texOffs(22, 36).addBox(-1F, -1F, -1.5F, 2F, 2F, 3F),
            PartPose.offset(0F, 1.15F, 0F));

        PartDefinition leftRelic = leftForearm.addOrReplaceChild("leftRelic", CubeListBuilder.create()
            .texOffs(32, 36).addBox(-1F, -2F, -2.12F, 2F, 4F, 4F)
            .texOffs(44, 36).addBox(0.35F, -1.5F, -1.5F, 2F, 3F, 3F)
            .texOffs(54, 36).addBox(-3.45F, -2.1F, -3.41F, 4F, 1F, 2F)
            .texOffs(66, 36).addBox(-3.45F, -1.04F, -3.55F, 4F, 1F, 2F)
            .texOffs(78, 36).addBox(-2.45F, 0.02F, -3.41F, 3F, 1F, 2F)
            .texOffs(88, 36).addBox(-1.45F, 1.08F, -3.27F, 2F, 1F, 2F)
            .texOffs(96, 36).addBox(-1.86F, -1.95F, 1.6F, 2F, 2F, 2F),
            PartPose.offset(2.55F, 2.4F, 0F));

        PartDefinition leftThigh = hips.addOrReplaceChild("leftThigh", CubeListBuilder.create()
            .texOffs(104, 36).addBox(-2.75F, 0F, -3.25F, 5F, 8F, 7F)
            .texOffs(128, 36).addBox(-2.5F, 6F, -2.5F, 5F, 4F, 5F),
            PartPose.offset(2.85F, 0F, 0F));

        PartDefinition leftShin = leftThigh.addOrReplaceChild("leftShin", CubeListBuilder.create()
            .texOffs(148, 36).addBox(-2F, -0.6F, -2F, 4F, 9F, 4F)
            .texOffs(164, 36).addBox(-2.15F, 5F, -2.15F, 4F, 2F, 4F),
            PartPose.offset(0F, 9F, 0F));

        PartDefinition leftFoot = leftShin.addOrReplaceChild("leftFoot", CubeListBuilder.create()
            .texOffs(180, 36).addBox(-1.94F, -0.86F, -4.5F, 4F, 3F, 7F),
            PartPose.offset(0F, 8F, 0F));

        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
            .texOffs(202, 36).addBox(-3F, -2.18F, -3F, 6F, 5F, 6F)
            .texOffs(226, 36).addBox(-2.5F, 1F, -2.5F, 5F, 8F, 5F),
            PartPose.offset(-8F, -12F, 0F));

        PartDefinition rightForearm = rightArm.addOrReplaceChild("rightForearm", CubeListBuilder.create()
            .texOffs(0, 51).addBox(-2.43F, -0.5F, -2.6F, 5F, 6F, 5F)
            .texOffs(20, 51).addBox(-2F, 4F, -2F, 4F, 4F, 4F),
            PartPose.offset(0F, 8F, 0F));

        PartDefinition rightHand = rightForearm.addOrReplaceChild("rightHand", CubeListBuilder.create()
            .texOffs(36, 51).addBox(-1.5F, -0.4F, -2.08F, 3F, 3F, 4F)
            .texOffs(50, 51).addBox(-1.05F, 2.3F, -1.95F, 3F, 2F, 4F)
            .texOffs(64, 51).addBox(0.45F, 0.1F, -2.7F, 2F, 2F, 2F),
            PartPose.offset(0F, 7.5F, 0F));

        PartDefinition rightRelic = rightForearm.addOrReplaceChild("rightRelic", CubeListBuilder.create()
            .texOffs(72, 51).addBox(-1F, -2F, -2.12F, 2F, 4F, 4F)
            .texOffs(84, 51).addBox(-2.35F, -1.5F, -1.5F, 2F, 3F, 3F)
            .texOffs(94, 51).addBox(-0.55F, -2.1F, -3.41F, 4F, 1F, 2F)
            .texOffs(106, 51).addBox(-0.55F, -1.04F, -3.55F, 4F, 1F, 2F)
            .texOffs(118, 51).addBox(-0.55F, 0.02F, -3.41F, 3F, 1F, 2F)
            .texOffs(128, 51).addBox(-0.55F, 1.08F, -3.27F, 2F, 1F, 2F)
            .texOffs(136, 51).addBox(-0.14F, -1.95F, 1.6F, 2F, 2F, 2F),
            PartPose.offset(-2.55F, 2.4F, 0F));

        PartDefinition rightThigh = hips.addOrReplaceChild("rightThigh", CubeListBuilder.create()
            .texOffs(144, 51).addBox(-2.75F, 0F, -3.25F, 5F, 8F, 7F)
            .texOffs(168, 51).addBox(-2.5F, 6F, -2.5F, 5F, 4F, 5F),
            PartPose.offset(-2.85F, 0F, 0F));

        PartDefinition rightShin = rightThigh.addOrReplaceChild("rightShin", CubeListBuilder.create()
            .texOffs(188, 51).addBox(-2F, -0.6F, -2F, 4F, 9F, 4F)
            .texOffs(204, 51).addBox(-2.15F, 5F, -2.15F, 4F, 2F, 4F),
            PartPose.offset(0F, 9F, 0F));

        PartDefinition rightFoot = rightShin.addOrReplaceChild("rightFoot", CubeListBuilder.create()
            .texOffs(220, 51).addBox(-1.94F, -0.86F, -4.5F, 4F, 3F, 7F),
            PartPose.offset(0F, 8F, 0F));

        PartDefinition thirdRelic = body.addOrReplaceChild("thirdRelic", CubeListBuilder.create()
            .texOffs(0, 66).addBox(-2F, -1.4F, -2.5F, 4F, 2F, 5F)
            .texOffs(18, 66).addBox(-1.5F, -3F, -1F, 3F, 2F, 3F)
            .texOffs(30, 66).addBox(-2.1F, -1.25F, -3.95F, 1F, 4F, 2F)
            .texOffs(36, 66).addBox(-1.05F, -1.25F, -4.1F, 1F, 5F, 2F)
            .texOffs(42, 66).addBox(0F, -1.25F, -3.95F, 1F, 5F, 2F)
            .texOffs(48, 66).addBox(1.05F, -1.25F, -3.8F, 1F, 4F, 2F)
            .texOffs(54, 66).addBox(-2.9F, -0.8F, -2F, 2F, 2F, 3F),
            PartPose.offsetAndRotation(-10.15F, -14.4F, -0.5F, -0.05F, 0.04F, -0.23F));

        PartDefinition leftFold = leftThigh.addOrReplaceChild("leftFold", CubeListBuilder.create()
            .texOffs(64, 66).addBox(-2F, 0F, -1F, 4F, 8F, 2F),
            PartPose.offsetAndRotation(0.6F, 0.4F, -3F, 0F, 0F, 0.13F));

        PartDefinition leftTips = leftHand.addOrReplaceChild("leftTips", CubeListBuilder.create()
            .texOffs(76, 66).addBox(-1F, -0.25F, -1.85F, 2F, 1F, 4F),
            PartPose.offsetAndRotation(-0.85F, 4F, 0F, 0F, 0F, 0.52F));

        PartDefinition leftBicep = leftArm.addOrReplaceChild("leftBicep", CubeListBuilder.create()
            .texOffs(88, 66).addBox(-2F, -2F, -3.16F, 4F, 5F, 3F),
            PartPose.offset(0F, 4F, 0F));

        PartDefinition rightFold = rightThigh.addOrReplaceChild("rightFold", CubeListBuilder.create()
            .texOffs(102, 66).addBox(-2F, 0F, -1F, 4F, 8F, 2F),
            PartPose.offsetAndRotation(-0.6F, 0.4F, -3F, 0F, 0F, -0.13F));

        PartDefinition rightTips = rightHand.addOrReplaceChild("rightTips", CubeListBuilder.create()
            .texOffs(114, 66).addBox(-1F, -0.25F, -1.85F, 2F, 1F, 4F),
            PartPose.offsetAndRotation(0.85F, 4F, 0F, 0F, 0F, -0.52F));

        PartDefinition rightBicep = rightArm.addOrReplaceChild("rightBicep", CubeListBuilder.create()
            .texOffs(126, 66).addBox(-2F, -2F, -3.16F, 4F, 5F, 3F),
            PartPose.offset(0F, 4F, 0F));

        PartDefinition knot = body.addOrReplaceChild("knot", CubeListBuilder.create()
            .texOffs(140, 66).addBox(-2F, -1.5F, -1F, 4F, 3F, 2F),
            PartPose.offsetAndRotation(1F, -1F, -3.7F, 0F, 0F, 0.2F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
