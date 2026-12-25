package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AstrologerModel extends EntityModel<LivingEntityRenderState> {
    public AstrologerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -2.9F, -3.5F, 9F, 7F, 7F),
                PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0F));

        PartDefinition body = hips.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4F, -14F, -3F, 8F, 14F, 6F)
                .texOffs(60, 0).addBox(-6F, -18F, -4F, 12F, 9F, 8F)
                .texOffs(100, 0).addBox(-5.5F, -3.1F, -4.6F, 11F, 3F, 9F)
                .texOffs(140, 0).addBox(-5F, -6F, -3.6F, 10F, 4F, 7F)
                .texOffs(174, 0).addBox(-7F, -19F, -4.5F, 14F, 6F, 9F)
                .texOffs(220, 0).addBox(-2.5F, -17.2F, -5.3F, 5F, 4F, 1F)
                .texOffs(232, 0).addBox(-1.5F, -13F, -4.4F, 3F, 9F, 1F)
                .texOffs(240, 0).addBox(-2F, -24F, -2F, 4F, 7F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-4.5F, -9F, -5F, 9F, 8F, 8F)
                .texOffs(34, 20).addBox(-3F, -2F, -4.6F, 6F, 4F, 5F)
                .texOffs(56, 20).addBox(-0.5F, -5F, -6F, 1F, 3F, 2F)
                .texOffs(62, 20).addBox(-5F, -10.2F, -3F, 10F, 9F, 8F)
                .texOffs(98, 20).addBox(-5.5F, -10.5F, -3.9F, 11F, 2F, 9F)
                .texOffs(138, 20).addBox(-4F, -13F, -2F, 8F, 3F, 6F)
                .texOffs(166, 20).addBox(-6F, -7F, -2F, 2F, 5F, 4F)
                .texOffs(178, 20).addBox(-4.5F, -15F, 0F, 1F, 6F, 2F)
                .texOffs(184, 20).addBox(4F, -7F, -2F, 2F, 5F, 4F)
                .texOffs(196, 20).addBox(3.5F, -15F, 0F, 1F, 6F, 2F),
                PartPose.offsetAndRotation(0F, -22F, 0F, -0.50615F, 0F, 0F));

        PartDefinition rightLeg = hips.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(202, 20).addBox(-3F, -1F, -4F, 6F, 12F, 8F)
                .texOffs(0, 40).addBox(-3.8F, -0.5F, -4.5F, 7F, 9F, 9F),
                PartPose.offsetAndRotation(-3.3F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition rightShin = rightLeg.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(32, 40).addBox(-2.95F, 0F, -3.8F, 6F, 9F, 8F)
                .texOffs(60, 40).addBox(-4.1F, 2F, -4.3F, 7F, 6F, 9F)
                .texOffs(92, 40).addBox(-1.5F, 7F, -2.12F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));

        rightShin.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(106, 40).addBox(-2F, 0F, -5F, 4F, 2F, 7F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));

        body.addOrReplaceChild("rightTrain", CubeListBuilder.create()
                .texOffs(128, 40).addBox(-2.5F, -2F, 0F, 5F, 20F, 2F)
                .texOffs(142, 40).addBox(-2F, 17F, 0.4F, 4F, 12F, 1F),
                PartPose.offsetAndRotation(-3F, -15F, 4F, 0.20944F, 0F, 0.10472F));

        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(152, 40).addBox(-3F, -2F, -3F, 6F, 10F, 6F)
                .texOffs(176, 40).addBox(-3.5F, -2.5F, -3.5F, 7F, 6F, 7F)
                .texOffs(204, 40).addBox(-1.5F, 7F, -1.5F, 3F, 8F, 3F)
                .texOffs(216, 40).addBox(-2F, 8F, -2F, 4F, 2F, 4F),
                PartPose.offsetAndRotation(-9F, -15F, 0F, 0.08727F, 0F, 0.22689F));

        PartDefinition leftLeg = hips.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(0, 62).addBox(-3F, -1F, -4F, 6F, 12F, 8F)
                .texOffs(28, 62).addBox(-3.2F, -0.5F, -4.5F, 7F, 9F, 9F),
                PartPose.offsetAndRotation(3.3F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition leftShin = leftLeg.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(60, 62).addBox(-2.95F, 0F, -3.8F, 6F, 9F, 8F)
                .texOffs(88, 62).addBox(-2.9F, 2F, -4.3F, 7F, 6F, 9F)
                .texOffs(120, 62).addBox(-1.5F, 7F, -2.12F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));

        leftShin.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(134, 62).addBox(-2F, 0F, -5F, 4F, 2F, 7F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));

        body.addOrReplaceChild("leftTrain", CubeListBuilder.create()
                .texOffs(156, 62).addBox(-2.5F, -2F, 0F, 5F, 20F, 2F)
                .texOffs(170, 62).addBox(-2F, 17F, 0.4F, 4F, 9F, 1F),
                PartPose.offsetAndRotation(3F, -15F, 4F, 0.20944F, 0F, -0.10472F));

        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(180, 62).addBox(-3F, -2F, -3F, 6F, 10F, 6F)
                .texOffs(204, 62).addBox(-3.5F, -2.5F, -3.5F, 7F, 6F, 7F)
                .texOffs(232, 62).addBox(-1.5F, 7F, -1.5F, 3F, 4F, 3F)
                .texOffs(0, 84).addBox(-2F, 8F, -2F, 4F, 2F, 4F),
                PartPose.offsetAndRotation(9F, -15F, 0F, -0.13963F, 0F, -0.22689F));

        PartDefinition reach = rightArm.addOrReplaceChild("reach", CubeListBuilder.create()
                .texOffs(16, 84).addBox(-1.45F, -0.5F, -1.5F, 3F, 15F, 3F)
                .texOffs(28, 84).addBox(-2F, 9F, -2F, 4F, 3F, 4F)
                .texOffs(44, 84).addBox(-1F, 1F, -2F, 2F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 14F, 0F, -0.71558F, 0F, 0F));

        PartDefinition palm = reach.addOrReplaceChild("palm", CubeListBuilder.create()
                .texOffs(50, 84).addBox(-2.5F, -0.6F, -1F, 5F, 5F, 2F),
                PartPose.offsetAndRotation(0F, 14F, 0F, 0.17453F, 0F, 0F));

        palm.addOrReplaceChild("thumb", CubeListBuilder.create()
                .texOffs(64, 84).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(2F, 1F, 0F, -0.5236F, 0F, -0.69813F));

        PartDefinition digit0 = palm.addOrReplaceChild("digit0", CubeListBuilder.create()
                .texOffs(68, 84).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1.98F, 4F, 0F, -0.17453F, 0F, 0.15708F));

        digit0.addOrReplaceChild("digit0Tip", CubeListBuilder.create()
                .texOffs(72, 84).addBox(-0.46F, -0.1F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 2F, 0F, -0.24435F, 0F, 0F));

        PartDefinition digit1 = palm.addOrReplaceChild("digit1", CubeListBuilder.create()
                .texOffs(76, 84).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-0.66F, 4F, 0F, -0.17453F, 0F, 0.05236F));

        digit1.addOrReplaceChild("digit1Tip", CubeListBuilder.create()
                .texOffs(80, 84).addBox(-0.46F, -0.1F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 3F, 0F, -0.24435F, 0F, 0F));

        PartDefinition digit2 = palm.addOrReplaceChild("digit2", CubeListBuilder.create()
                .texOffs(84, 84).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0.66F, 4F, 0F, -0.17453F, 0F, -0.05236F));

        digit2.addOrReplaceChild("digit2Tip", CubeListBuilder.create()
                .texOffs(88, 84).addBox(-0.46F, -0.1F, -0.5F, 1F, 3F, 1F)
                .texOffs(92, 84).addBox(-1F, 2.6F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 4F, 0F, -0.24435F, 0F, 0F));

        PartDefinition digit3 = palm.addOrReplaceChild("digit3", CubeListBuilder.create()
                .texOffs(100, 84).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(1.98F, 4F, 0F, -0.17453F, 0F, -0.15708F));

        digit3.addOrReplaceChild("digit3Tip", CubeListBuilder.create()
                .texOffs(104, 84).addBox(-0.46F, -0.1F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 3F, 0F, -0.24435F, 0F, 0F));

        PartDefinition brace = leftArm.addOrReplaceChild("brace", CubeListBuilder.create()
                .texOffs(108, 84).addBox(-2.07F, 0F, -2F, 4F, 8F, 4F)
                .texOffs(124, 84).addBox(-2.5F, 6.1F, -2.5F, 5F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 10F, 0F, -0.75049F, 0F, 0F));

        PartDefinition grip = brace.addOrReplaceChild("grip", CubeListBuilder.create()
                .texOffs(144, 84).addBox(-2F, -2F, -2F, 4F, 4F, 4F)
                .texOffs(160, 84).addBox(-1.5F, -1.5F, -2.4F, 3F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 10F, 0F, 0.89012F, 0F, 0.22689F));

        grip.addOrReplaceChild("rod", CubeListBuilder.create()
                .texOffs(168, 84).addBox(-1F, -15F, -1F, 2F, 32F, 2F)
                .texOffs(176, 84).addBox(-1.5F, 14.1F, -1.5F, 3F, 3F, 3F)
                .texOffs(188, 84).addBox(-2F, -16F, -2F, 4F, 3F, 4F)
                .texOffs(204, 84).addBox(-3F, -21F, -1F, 2F, 6F, 2F)
                .texOffs(212, 84).addBox(1F, -21F, -1F, 2F, 6F, 2F)
                .texOffs(220, 84).addBox(-2F, -22F, -1.5F, 4F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
