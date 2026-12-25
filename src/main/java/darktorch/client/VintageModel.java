package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class VintageModel extends EntityModel<LivingEntityRenderState> {
    public VintageModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(84, 25).addBox(-10.0F, -4.8F, -6.5F, 20.0F, 10.0F, 13.0F)
                .texOffs(12, 48).addBox(-11.5F, -5.0F, -7.5F, 23.0F, 5.0F, 15.0F)
                .texOffs(224, 109).addBox(-3.5F, -5.2F, -9.0F, 7.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition body = hips.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-11.0F, -15.0F, -7.0F, 22.0F, 15.0F, 14.0F)
                .texOffs(84, 0).addBox(-13.0F, -19.0F, -6.5F, 26.0F, 10.0F, 15.0F)
                .texOffs(150, 25).addBox(-14.5F, -21.0F, -7.5F, 29.0F, 6.0F, 17.0F)
                .texOffs(0, 68).addBox(-15.0F, -16.0F, -8.0F, 30.0F, 2.0F, 18.0F)
                .texOffs(180, 97).addBox(-5.0F, -18.0F, -9.5F, 10.0F, 9.0F, 3.0F)
                .texOffs(118, 102).addBox(-2.5F, -14.0F, -11.3F, 5.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(166, 0).addBox(-7.0F, -12.0F, -6.0F, 14.0F, 13.0F, 12.0F)
                .texOffs(60, 101).addBox(-1.5F, -7.0F, -9.0F, 3.0F, 5.0F, 4.0F)
                .texOffs(88, 102).addBox(-4.5F, 0.0F, -7.0F, 9.0F, 5.0F, 6.0F)
                .texOffs(60, 110).addBox(-3.0F, 3.0F, -7.3F, 6.0F, 4.0F, 4.0F)
                .texOffs(96, 68).addBox(-8.5F, -14.0F, -7.5F, 17.0F, 4.0F, 15.0F)
                .texOffs(80, 113).addBox(-8.0F, -11.0F, -8.7F, 16.0F, 2.0F, 2.0F)
                .texOffs(132, 102).addBox(-2.0F, -13.3F, -10.0F, 4.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -20.3F, -3.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("leftBrow", CubeListBuilder.create()
                .texOffs(22, 112).addBox(-3.0F, -2.0F, -1.5F, 6.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(4.0F, -7.5F, -6.2F, 0.0F, 0.0F, 0.24435F));
        head.addOrReplaceChild("leftWhisker", CubeListBuilder.create()
                .texOffs(40, 112).addBox(-3.5F, -1.0F, -1.5F, 7.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(4.0F, -3.3F, -7.0F, 0.0F, 0.0F, -0.33161F));
        head.addOrReplaceChild("leftVine", CubeListBuilder.create()
                .texOffs(166, 109).addBox(-1.0F, -3.0F, -2.5F, 16.0F, 4.0F, 5.0F)
                .texOffs(146, 87).addBox(12.5F, -8.0F, -2.0F, 3.0F, 6.0F, 4.0F)
                .texOffs(0, 112).addBox(7.0F, -4.2F, -0.5F, 6.0F, 2.0F, 5.0F)
                .texOffs(154, 109).addBox(4.5F, -7.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(6.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.36652F));
        head.addOrReplaceChild("leftFruit", CubeListBuilder.create()
                .texOffs(234, 65).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 6.0F, 6.0F)
                .texOffs(242, 109).addBox(-1.5F, 5.0F, -2.0F, 3.0F, 4.0F, 4.0F)
                .texOffs(66, 44).addBox(-1.0F, 9.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(9.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftThigh = hips.addOrReplaceChild("leftThigh", CubeListBuilder.create()
                .texOffs(164, 48).addBox(-4.5F, 0.0F, -5.0F, 9.0F, 10.0F, 10.0F)
                .texOffs(208, 82).addBox(-5.0F, 7.0F, -5.5F, 10.0F, 4.0F, 11.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftShin = leftThigh.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(134, 48).addBox(-3.5F, -2.0F, -4.0F, 7.0F, 12.0F, 8.0F)
                .texOffs(146, 97).addBox(-4.0F, 5.0F, -4.5F, 8.0F, 3.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftShin.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(202, 48).addBox(-4.5F, -1.0F, -8.5F, 9.0F, 4.0F, 13.0F)
                .texOffs(234, 77).addBox(-4.0F, 0.0F, -10.5F, 8.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftTurn = body.addOrReplaceChild("leftTurn", CubeListBuilder.create(),
                PartPose.offsetAndRotation(16.0F, -15.0F, 0.0F, 0.0F, -0.38397F, 0.0F));
        PartDefinition leftArm = leftTurn.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(218, 0).addBox(-4.0F, -3.0F, -4.5F, 8.0F, 15.0F, 9.0F)
                .texOffs(88, 48).addBox(-5.5F, -5.0F, -6.0F, 11.0F, 8.0F, 12.0F)
                .texOffs(96, 87).addBox(-6.0F, 2.0F, -6.5F, 12.0F, 2.0F, 13.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.38397F, 0.0F, 0.0F));
        PartDefinition leftElbow = leftArm.addOrReplaceChild("leftElbow", CubeListBuilder.create()
                .texOffs(40, 29).addBox(-3.0F, -1.0F, -3.5F, 6.0F, 12.0F, 7.0F)
                .texOffs(160, 68).addBox(-4.5F, -2.0F, -4.5F, 9.0F, 5.0F, 9.0F)
                .texOffs(28, 101).addBox(-4.0F, 7.0F, -4.0F, 8.0F, 3.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, -1.44862F, 0.0F, 0.0F));
        PartDefinition leftWrist = leftElbow.addOrReplaceChild("leftWrist", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 1.8326F, 0.0F, 0.0F));
        PartDefinition leftHand = leftWrist.addOrReplaceChild("leftHand", CubeListBuilder.create()
                .texOffs(0, 88).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(242, 40).addBox(-4.5F, -2.0F, -4.0F, 3.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("rightBrow", CubeListBuilder.create()
                .texOffs(22, 112).addBox(-3.0F, -2.0F, -1.5F, 6.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(-4.0F, -7.5F, -6.2F, 0.0F, 0.0F, -0.24435F));
        head.addOrReplaceChild("rightWhisker", CubeListBuilder.create()
                .texOffs(40, 112).addBox(-3.5F, -1.0F, -1.5F, 7.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(-4.0F, -3.3F, -7.0F, 0.0F, 0.0F, 0.33161F));
        head.addOrReplaceChild("rightVine", CubeListBuilder.create()
                .texOffs(166, 109).addBox(-15.0F, -3.0F, -2.5F, 16.0F, 4.0F, 5.0F)
                .texOffs(146, 87).addBox(-15.5F, -8.0F, -2.0F, 3.0F, 6.0F, 4.0F)
                .texOffs(0, 112).addBox(-13.0F, -4.2F, -0.5F, 6.0F, 2.0F, 5.0F)
                .texOffs(154, 109).addBox(-7.5F, -7.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(-6.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.36652F));
        head.addOrReplaceChild("rightFruit", CubeListBuilder.create()
                .texOffs(234, 65).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 6.0F, 6.0F)
                .texOffs(242, 109).addBox(-1.5F, 5.0F, -2.0F, 3.0F, 4.0F, 4.0F)
                .texOffs(66, 44).addBox(-1.0F, 9.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-9.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightThigh = hips.addOrReplaceChild("rightThigh", CubeListBuilder.create()
                .texOffs(164, 48).addBox(-4.5F, 0.0F, -5.0F, 9.0F, 10.0F, 10.0F)
                .texOffs(208, 82).addBox(-5.0F, 7.0F, -5.5F, 10.0F, 4.0F, 11.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightShin = rightThigh.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(134, 48).addBox(-3.5F, -2.0F, -4.0F, 7.0F, 12.0F, 8.0F)
                .texOffs(146, 97).addBox(-4.0F, 5.0F, -4.5F, 8.0F, 3.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightShin.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(202, 48).addBox(-4.5F, -1.0F, -8.5F, 9.0F, 4.0F, 13.0F)
                .texOffs(234, 77).addBox(-4.0F, 0.0F, -10.5F, 8.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightTurn = body.addOrReplaceChild("rightTurn", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-16.0F, -15.0F, 0.0F, 0.0F, 0.27925F, 0.0F));
        PartDefinition rightArm = rightTurn.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(218, 0).addBox(-4.0F, -3.0F, -4.5F, 8.0F, 15.0F, 9.0F)
                .texOffs(88, 48).addBox(-5.5F, -5.0F, -6.0F, 11.0F, 8.0F, 12.0F)
                .texOffs(96, 87).addBox(-6.0F, 2.0F, -6.5F, 12.0F, 2.0F, 13.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.17453F, 0.0F, 0.0F));
        PartDefinition rightElbow = rightArm.addOrReplaceChild("rightElbow", CubeListBuilder.create()
                .texOffs(40, 29).addBox(-3.0F, -1.0F, -3.5F, 6.0F, 12.0F, 7.0F)
                .texOffs(160, 68).addBox(-4.5F, -2.0F, -4.5F, 9.0F, 5.0F, 9.0F)
                .texOffs(28, 101).addBox(-4.0F, 7.0F, -4.0F, 8.0F, 3.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, -1.32645F, 0.0F, 0.0F));
        PartDefinition rightWrist = rightElbow.addOrReplaceChild("rightWrist", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 1.50098F, 0.0F, 0.0F));
        // Aim the shaft, incline it, then turn the fist to present the cutting edge.
        PartDefinition aim = rightWrist.addOrReplaceChild("aim", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition cant = aim.addOrReplaceChild("cant", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.20944F, 0.0F, -0.13963F));
        PartDefinition rightHand = cant.addOrReplaceChild("rightHand", CubeListBuilder.create()
                .texOffs(0, 88).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(242, 40).addBox(1.5F, -2.0F, -4.0F, 3.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition cup = leftHand.addOrReplaceChild("cup", CubeListBuilder.create()
                .texOffs(242, 24).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 13.0F, 3.0F)
                .texOffs(206, 97).addBox(-5.0F, 5.0F, -5.0F, 10.0F, 2.0F, 10.0F)
                .texOffs(160, 82).addBox(-6.0F, -8.0F, -6.0F, 12.0F, 3.0F, 12.0F)
                .texOffs(118, 109).addBox(-8.0F, -14.0F, -8.0F, 16.0F, 7.0F, 2.0F)
                .texOffs(118, 109).addBox(-8.0F, -14.0F, 6.0F, 16.0F, 7.0F, 2.0F)
                .texOffs(12, 29).addBox(6.0F, -14.0F, -6.0F, 2.0F, 7.0F, 12.0F)
                .texOffs(12, 29).addBox(-8.0F, -14.0F, -6.0F, 2.0F, 7.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        // Full is one unit below the rim. The bowl floor is five units below that.
        cup.addOrReplaceChild("wine", CubeListBuilder.create()
                .texOffs(28, 88).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 1.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, -13.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightHand.addOrReplaceChild("hook", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -34.0F, -1.5F, 3.0F, 61.0F, 3.0F)
                .texOffs(208, 109).addBox(-2.0F, 24.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(76, 88).addBox(-2.5F, -31.0F, -2.5F, 5.0F, 6.0F, 5.0F)
                .texOffs(66, 29).addBox(-1.0F, -39.0F, -3.0F, 2.0F, 9.0F, 6.0F)
                .texOffs(202, 65).addBox(-2.0F, -41.0F, -11.0F, 4.0F, 5.0F, 12.0F)
                .texOffs(0, 102).addBox(-0.5F, -36.0F, -10.0F, 1.0F, 2.0F, 8.0F)
                .texOffs(76, 99).addBox(-1.0F, -39.0F, -14.0F, 2.0F, 7.0F, 4.0F)
                .texOffs(246, 48).addBox(-0.5F, -33.0F, -13.0F, 1.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
