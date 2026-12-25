package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HermitCrabModel extends EntityModel<LivingEntityRenderState> {
    public HermitCrabModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition shell = root.addOrReplaceChild("shell", CubeListBuilder.create(),
                PartPose.offset(0F, 9F, 0F));
        shell.addOrReplaceChild("shell_dummy", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8F, -8F, -8F, 16F, 16F, 16F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition crab = root.addOrReplaceChild("crab", CubeListBuilder.create()
                .texOffs(65, 0).addBox(-6F, -2.1F, -6F, 12F, 3F, 12F)
                .texOffs(0, 33).addBox(-5F, 1F, -5F, 10F, 1F, 9F)
                .texOffs(39, 33).addBox(-4F, -0.9F, -9F, 8F, 3F, 4F),
                PartPose.offset(0F, 19F, 0F));
        crab.addOrReplaceChild("leftEye", CubeListBuilder.create()
                .texOffs(64, 33).addBox(-0.5F, -4F, -1.1F, 1F, 5F, 1F)
                .texOffs(69, 33).addBox(-1.5F, -6F, -2F, 3F, 3F, 2F),
                PartPose.offset(2.6F, 0F, -9F));
        crab.addOrReplaceChild("leftPalp", CubeListBuilder.create()
                .texOffs(80, 33).addBox(-0.5F, 0F, -1.04F, 1F, 2F, 1F),
                PartPose.offset(1F, 1F, -9F));
        PartDefinition leftLeg0 = crab.addOrReplaceChild("leftLeg0", CubeListBuilder.create()
                .texOffs(85, 33).addBox(0F, -1.2F, -1F, 4F, 2F, 2F)
                .texOffs(98, 33).addBox(3F, -0.8F, -0.9F, 2F, 3F, 2F),
                PartPose.offset(5F, 0F, -2.8F));
        leftLeg0.addOrReplaceChild("leftToe0", CubeListBuilder.create()
                .texOffs(107, 33).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(4F, 2F, 0F));
        PartDefinition leftLeg1 = crab.addOrReplaceChild("leftLeg1", CubeListBuilder.create()
                .texOffs(112, 33).addBox(0F, -1.2F, -1F, 4F, 2F, 2F)
                .texOffs(0, 44).addBox(3F, -0.8F, -0.9F, 2F, 3F, 2F),
                PartPose.offset(5F, 0F, 1.2F));
        leftLeg1.addOrReplaceChild("leftToe1", CubeListBuilder.create()
                .texOffs(9, 44).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(4F, 2F, 0F));
        PartDefinition leftLeg2 = crab.addOrReplaceChild("leftLeg2", CubeListBuilder.create()
                .texOffs(14, 44).addBox(0F, -1.2F, -1F, 4F, 2F, 2F)
                .texOffs(27, 44).addBox(3F, -0.8F, -0.9F, 2F, 3F, 2F),
                PartPose.offset(5F, 0F, 5.2F));
        leftLeg2.addOrReplaceChild("leftToe2", CubeListBuilder.create()
                .texOffs(36, 44).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(4F, 2F, 0F));
        PartDefinition leftArm = crab.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(41, 44).addBox(-1.08F, -0.95F, -5F, 2F, 2F, 6F),
                PartPose.offset(5F, 0F, -5F));
        PartDefinition leftClaw = leftArm.addOrReplaceChild("leftClaw", CubeListBuilder.create()
                .texOffs(58, 44).addBox(-2.5F, -2F, -3F, 5F, 4F, 4F)
                .texOffs(77, 44).addBox(-2.4F, 0.96F, -5F, 4F, 1F, 2F),
                PartPose.offset(1F, 0F, -5F));
        leftClaw.addOrReplaceChild("leftJaw", CubeListBuilder.create()
                .texOffs(90, 44).addBox(-1.5F, -1F, -3F, 3F, 1F, 3F),
                PartPose.offset(0F, -1F, -3F));
        crab.addOrReplaceChild("rightEye", CubeListBuilder.create()
                .texOffs(103, 44).addBox(-0.5F, -4F, -1.1F, 1F, 5F, 1F)
                .texOffs(108, 44).addBox(-1.5F, -6F, -2F, 3F, 3F, 2F),
                PartPose.offset(-2.6F, 0F, -9F));
        crab.addOrReplaceChild("rightPalp", CubeListBuilder.create()
                .texOffs(119, 44).addBox(-0.5F, 0F, -1.04F, 1F, 2F, 1F),
                PartPose.offset(-1F, 1F, -9F));
        PartDefinition rightLeg0 = crab.addOrReplaceChild("rightLeg0", CubeListBuilder.create()
                .texOffs(0, 53).addBox(-4F, -1.2F, -1F, 4F, 2F, 2F)
                .texOffs(13, 53).addBox(-5F, -0.8F, -0.9F, 2F, 3F, 2F),
                PartPose.offset(-5F, 0F, -2.8F));
        rightLeg0.addOrReplaceChild("rightToe0", CubeListBuilder.create()
                .texOffs(22, 53).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-4F, 2F, 0F));
        PartDefinition rightLeg1 = crab.addOrReplaceChild("rightLeg1", CubeListBuilder.create()
                .texOffs(27, 53).addBox(-4F, -1.2F, -1F, 4F, 2F, 2F)
                .texOffs(40, 53).addBox(-5F, -0.8F, -0.9F, 2F, 3F, 2F),
                PartPose.offset(-5F, 0F, 1.2F));
        rightLeg1.addOrReplaceChild("rightToe1", CubeListBuilder.create()
                .texOffs(49, 53).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-4F, 2F, 0F));
        PartDefinition rightLeg2 = crab.addOrReplaceChild("rightLeg2", CubeListBuilder.create()
                .texOffs(54, 53).addBox(-4F, -1.2F, -1F, 4F, 2F, 2F)
                .texOffs(67, 53).addBox(-5F, -0.8F, -0.9F, 2F, 3F, 2F),
                PartPose.offset(-5F, 0F, 5.2F));
        rightLeg2.addOrReplaceChild("rightToe2", CubeListBuilder.create()
                .texOffs(76, 53).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-4F, 2F, 0F));
        PartDefinition rightArm = crab.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(81, 53).addBox(-1.08F, -0.95F, -5F, 2F, 2F, 6F),
                PartPose.offset(-5F, 0F, -5F));
        PartDefinition rightClaw = rightArm.addOrReplaceChild("rightClaw", CubeListBuilder.create()
                .texOffs(98, 53).addBox(-2F, -2F, -3F, 4F, 4F, 4F)
                .texOffs(115, 53).addBox(-1.9F, 0.96F, -5F, 3F, 1F, 2F),
                PartPose.offset(-1F, 0F, -5F));
        rightClaw.addOrReplaceChild("rightJaw", CubeListBuilder.create()
                .texOffs(0, 62).addBox(-1.5F, -1F, -3F, 3F, 1F, 3F),
                PartPose.offset(0F, -1F, -3F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
