package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GardenQueenModel extends EntityModel<LivingEntityRenderState> {
    public GardenQueenModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("bole", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -6.5F, -3F, 6F, 13F, 6F),
                PartPose.offsetAndRotation(-0.5F, 6F, 0.5F, -0.0807F, 0F, -2.8966F));
        root.addOrReplaceChild("stump", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-2.5F, -6.5F, -2.5F, 5F, 13F, 5F),
                PartPose.offsetAndRotation(-0.5F, 17F, 1.5F, -0.0807F, 0F, 2.8966F));
        root.addOrReplaceChild("knee0", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-1.5F, -7F, -1.5F, 3F, 14F, 3F),
                PartPose.offsetAndRotation(3.1542F, 14F, 2.1269F, 0.1717F, 0F, -0.6933F));
        root.addOrReplaceChild("root0", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1F, -4F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(10.049F, 20.9F, 4.4741F, 0.3508F, 0F, -0.9646F));
        root.addOrReplaceChild("knee1", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.5F, -6.5F, -1.5F, 3F, 13F, 3F),
                PartPose.offsetAndRotation(-0.0296F, 14.5F, 4.9753F, 0.7123F, 0F, -0.2124F));
        root.addOrReplaceChild("root1", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1F, -4F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(1.2543F, 20.9F, 11.9343F, 0.9976F, 0F, -0.1636F));
        root.addOrReplaceChild("spur1", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-0.5F, -3.5F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(1.0035F, 15.5F, 9.5474F, 1.0035F, 0F, -2.9759F));
        root.addOrReplaceChild("knee2", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.5F, -6.5F, -1.5F, 3F, 13F, 3F),
                PartPose.offsetAndRotation(-4.5451F, 15F, 3.4389F, 0.4281F, 0F, 0.7252F));
        root.addOrReplaceChild("root2", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1F, -4F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(-10.5172F, 20.9F, 7.6412F, 0.5196F, 0F, 0.9066F));
        root.addOrReplaceChild("knee3", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.5F, -6.5F, -1.5F, 3F, 13F, 3F),
                PartPose.offsetAndRotation(-4.1542F, 14F, -1.1269F, -0.3454F, 0F, 0.5628F));
        root.addOrReplaceChild("root3", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1F, -4F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(-10.049F, 20.9F, -4.4741F, -0.3508F, 0F, 0.9646F));
        root.addOrReplaceChild("spur3", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-0.5F, -3F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(-7.9478F, 15.5F, -3.5386F, -0.3476F, 0F, 2.1908F));
        root.addOrReplaceChild("knee4", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-1.5F, -7F, -1.5F, 3F, 14F, 3F),
                PartPose.offsetAndRotation(-0.9704F, 14.5F, -3.9753F, -0.8355F, 0F, -0.0066F));
        root.addOrReplaceChild("root4", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1F, -4F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(-1.2543F, 20.9F, -11.9343F, -0.9976F, 0F, 0.1636F));
        root.addOrReplaceChild("knee5", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-1.5F, -7.5F, -1.5F, 3F, 15F, 3F),
                PartPose.offsetAndRotation(3.5451F, 15F, -2.4389F, -0.5165F, 0F, -0.8491F));
        root.addOrReplaceChild("root5", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1F, -4F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(10.5172F, 20.9F, -7.6412F, -0.5196F, 0F, -0.9066F));
        root.addOrReplaceChild("spur5", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-0.5F, -3.5F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(8.4947F, 15.5F, -6.1717F, -0.5282F, 0F, -2.2089F));
        root.addOrReplaceChild("rightArch", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-1.5F, -7F, -1.5F, 3F, 14F, 3F),
                PartPose.offsetAndRotation(-4.5F, 4.5F, 1F, 0.1559F, 0F, 0.7854F));
        root.addOrReplaceChild("rightFork", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-1F, -5.5F, -1F, 2F, 11F, 2F),
                PartPose.offsetAndRotation(-8F, 13.5F, 3.5F, 0.3146F, 0F, -0.2187F));
        root.addOrReplaceChild("rightSpine", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-0.5F, -2.5F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(-10F, 7F, 2F, 0F, 0F, 2.0344F));
        root.addOrReplaceChild("rightBough", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.5F, -9F, -1.5F, 3F, 18F, 3F),
                PartPose.offsetAndRotation(-7.5F, 5F, 3.5F, 0.1747F, 0F, 2.0608F));
        root.addOrReplaceChild("rightHook", CubeListBuilder.create()
                .texOffs(120, 0).addBox(-1F, -6.5F, -1F, 2F, 13F, 2F),
                PartPose.offsetAndRotation(-18F, -4.5F, 5F, 0F, 0F, 2.6422F));
        root.addOrReplaceChild("rightThorn", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-0.5F, -3.5F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(-21F, -6F, 4.5F, -0.1568F, 0F, 1.8925F));
        root.addOrReplaceChild("rightTip", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-1F, -4.5F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(-19.5F, -13.5F, 4.5F, -0.1306F, 0F, -2.7367F));
        root.addOrReplaceChild("rightBud", CubeListBuilder.create()
                .texOffs(8, 21).addBox(-0.5F, -3.5F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(-22F, -15.5F, 5.5F, 0.1549F, 0F, 2.4669F));
        root.addOrReplaceChild("rightSpray", CubeListBuilder.create()
                .texOffs(12, 21).addBox(-1.5F, -5.5F, -1.5F, 3F, 7F, 3F)
                .texOffs(24, 21).addBox(-0.5F, -0.5F, -3.15F, 3F, 3F, 3F)
                .texOffs(36, 21).addBox(0.4F, 1.5F, -2.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(-18F, -17F, 4F, 0F, 0F, 0.55F));
        root.addOrReplaceChild("leftArch", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-1.5F, -7F, -1.5F, 3F, 14F, 3F),
                PartPose.offsetAndRotation(4.5F, 4.5F, -1F, -0.1559F, 0F, -0.7854F));
        root.addOrReplaceChild("leftFork", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-1F, -5.5F, -1F, 2F, 11F, 2F),
                PartPose.offsetAndRotation(8F, 13.5F, -3.5F, -0.3146F, 0F, 0.2187F));
        root.addOrReplaceChild("leftSpine", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-0.5F, -2.5F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(10F, 7F, -2F, 0F, 0F, -2.0344F));
        root.addOrReplaceChild("leftBough", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.5F, -9F, -1.5F, 3F, 18F, 3F),
                PartPose.offsetAndRotation(7.5F, 5F, 3.5F, 0.1747F, 0F, -2.0608F));
        root.addOrReplaceChild("leftHook", CubeListBuilder.create()
                .texOffs(120, 0).addBox(-1F, -6.5F, -1F, 2F, 13F, 2F),
                PartPose.offsetAndRotation(18F, -4.5F, 5F, 0F, 0F, -2.6422F));
        root.addOrReplaceChild("leftThorn", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-0.5F, -3.5F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(21F, -6F, 4.5F, -0.1568F, 0F, -1.8925F));
        root.addOrReplaceChild("leftTip", CubeListBuilder.create()
                .texOffs(40, 21).addBox(-1F, -6F, -1F, 2F, 12F, 2F),
                PartPose.offsetAndRotation(19.5F, -15.5F, 4.5F, -0.0875F, 0F, 2.8753F));
        root.addOrReplaceChild("leftBud", CubeListBuilder.create()
                .texOffs(8, 21).addBox(-0.5F, -3.5F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(22F, -15.5F, 5.5F, 0.1549F, 0F, -2.4669F));
        root.addOrReplaceChild("leftSpray", CubeListBuilder.create()
                .texOffs(12, 21).addBox(-1.5F, -5.5F, -1.5F, 3F, 7F, 3F)
                .texOffs(24, 21).addBox(-2.5F, -0.5F, -3.15F, 3F, 3F, 3F)
                .texOffs(36, 21).addBox(-1.4F, 1.5F, -2.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(18F, -21F, 4F, 0F, 0F, -0.55F));
        PartDefinition heart = root.addOrReplaceChild("heart", CubeListBuilder.create()
                .texOffs(48, 21).addBox(-3F, -7F, -2.5F, 5F, 8F, 5F)
                .texOffs(68, 21).addBox(-5F, -13F, -3F, 8F, 8F, 6F)
                .texOffs(96, 21).addBox(-2.5F, -17F, -1.5F, 3F, 6F, 3F)
                .texOffs(108, 21).addBox(-2.5F, -12F, -4F, 3F, 4F, 2F),
                PartPose.offsetAndRotation(1F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition head = heart.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 35).addBox(-4F, -8.5F, -3.5F, 8F, 9F, 7F)
                .texOffs(30, 35).addBox(-3.5F, -7.32F, -5F, 7F, 8F, 2F)
                .texOffs(48, 35).addBox(-4.5F, -10F, -4F, 9F, 4F, 8F),
                PartPose.offsetAndRotation(-1F, -16F, -0.5F, 0.15F, 0F, 0F));
        head.addOrReplaceChild("veil", CubeListBuilder.create()
                .texOffs(82, 35).addBox(-3.82F, -1F, -2F, 8F, 14F, 4F)
                .texOffs(106, 35).addBox(-1F, 10.5F, -0.22F, 4F, 11F, 2F),
                PartPose.offsetAndRotation(0F, -7F, 3F, 0.23F, 0F, 0F));
        head.addOrReplaceChild("rightLock", CubeListBuilder.create()
                .texOffs(118, 35).addBox(-1F, -1.5F, -1.5F, 2F, 11F, 3F)
                .texOffs(0, 53).addBox(-0.5F, 8.5F, -1F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(-4F, -7F, -2F, 0.06F, 0F, 0.14F));
        head.addOrReplaceChild("rightCalyx", CubeListBuilder.create()
                .texOffs(4, 53).addBox(-1F, -7.5F, -1F, 2F, 9F, 2F)
                .texOffs(12, 53).addBox(-2F, -8F, -2F, 4F, 4F, 4F)
                .texOffs(28, 53).addBox(-1F, -7F, -2.5F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(-3F, -8F, -2F, 0F, 0F, -0.65F));
        head.addOrReplaceChild("rightSepal", CubeListBuilder.create()
                .texOffs(34, 53).addBox(-1.5F, -7F, -2F, 3F, 8F, 4F),
                PartPose.offsetAndRotation(-4F, -7F, 1F, 0F, 0F, -1.15F));
        head.addOrReplaceChild("rightTendril", CubeListBuilder.create()
                .texOffs(48, 53).addBox(-1F, -1F, -1F, 2F, 8F, 2F)
                .texOffs(36, 21).addBox(-0.5F, 6.5F, -0.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(-6F, -7F, 1F, 0.32F, 0F, 0.31F));
        root.addOrReplaceChild("rightBriar", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-0.5F, -5F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(-12F, 2F, 5F, 0F, 0F, 0.38F));
        heart.addOrReplaceChild("rightMantle", CubeListBuilder.create()
                .texOffs(56, 53).addBox(-2F, -8F, -3F, 4F, 10F, 6F)
                .texOffs(24, 21).addBox(-1.5F, -4.5F, -4.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(-3F, -12F, 1F, 0.1F, 0F, -0.98F));
        PartDefinition rightArm = heart.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(76, 53).addBox(-1.5F, -1F, -1.5F, 3F, 10F, 3F),
                PartPose.offsetAndRotation(-5F, -11F, -0.6F, -0.16F, 0F, 0.36F));
        PartDefinition rightWrist = rightArm.addOrReplaceChild("rightWrist", CubeListBuilder.create()
                .texOffs(88, 53).addBox(-1F, -0.5F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 8.5F, 0F, -1.15F, -0.32F, -0.35F));
        PartDefinition rightHand = rightWrist.addOrReplaceChild("rightHand", CubeListBuilder.create()
                .texOffs(96, 53).addBox(-1.5F, -0.5F, -0.5F, 3F, 4F, 1F)
                .texOffs(104, 53).addBox(0.38F, 2.5F, -0.25F, 1F, 3F, 1F)
                .texOffs(108, 53).addBox(-1.36F, 2.5F, -0.1F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 8F, 0F, -0.28F, 0F, 0F));
        head.addOrReplaceChild("leftLock", CubeListBuilder.create()
                .texOffs(118, 35).addBox(-1F, -1.5F, -1.5F, 2F, 11F, 3F)
                .texOffs(0, 53).addBox(-0.5F, 8.5F, -1F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(4F, -7F, -2F, 0.06F, 0F, -0.14F));
        head.addOrReplaceChild("leftCalyx", CubeListBuilder.create()
                .texOffs(4, 53).addBox(-1F, -7.5F, -1F, 2F, 9F, 2F)
                .texOffs(12, 53).addBox(-2F, -8F, -2F, 4F, 4F, 4F)
                .texOffs(28, 53).addBox(-1F, -7F, -2.5F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(3F, -8F, -2F, 0F, 0F, 0.65F));
        head.addOrReplaceChild("leftSepal", CubeListBuilder.create()
                .texOffs(34, 53).addBox(-1.5F, -7F, -2F, 3F, 8F, 4F),
                PartPose.offsetAndRotation(4F, -7F, 1F, 0F, 0F, 1.15F));
        head.addOrReplaceChild("leftTendril", CubeListBuilder.create()
                .texOffs(48, 53).addBox(-1F, -1F, -1F, 2F, 8F, 2F)
                .texOffs(36, 21).addBox(-0.5F, 6.5F, -0.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(6F, -7F, 1F, 0.32F, 0F, -0.31F));
        root.addOrReplaceChild("leftBriar", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-0.5F, -5F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(12F, 2F, 5F, 0F, 0F, -0.38F));
        heart.addOrReplaceChild("leftMantle", CubeListBuilder.create()
                .texOffs(56, 53).addBox(-2F, -8F, -3F, 4F, 10F, 6F)
                .texOffs(24, 21).addBox(-1.5F, -4.5F, -4.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(3F, -12F, 1F, 0.1F, 0F, 0.98F));
        PartDefinition leftArm = heart.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(76, 53).addBox(-1.5F, -1F, -1.5F, 3F, 10F, 3F),
                PartPose.offsetAndRotation(5F, -11F, -0.6F, -0.16F, 0F, -0.36F));
        PartDefinition leftWrist = leftArm.addOrReplaceChild("leftWrist", CubeListBuilder.create()
                .texOffs(88, 53).addBox(-1F, -0.5F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 8.5F, 0F, -0.62F, 0.32F, 0.35F));
        leftWrist.addOrReplaceChild("leftHand", CubeListBuilder.create()
                .texOffs(96, 53).addBox(-1.5F, -0.5F, -0.5F, 3F, 4F, 1F)
                .texOffs(104, 53).addBox(-1.38F, 2.5F, -0.25F, 1F, 3F, 1F)
                .texOffs(108, 53).addBox(0.36F, 2.5F, -0.1F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 8F, 0F, -0.22F, 0F, 0F));
        head.addOrReplaceChild("blossom", CubeListBuilder.create()
                .texOffs(0, 69).addBox(-2.5F, -4.5F, -2F, 5F, 5F, 4F)
                .texOffs(24, 21).addBox(-1.5F, -6.5F, -1.5F, 3F, 3F, 3F)
                .texOffs(18, 69).addBox(-1.5F, -3F, -2.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -9F, -3F, -0.15F, 0F, 0F));
        rightHand.addOrReplaceChild("fruit", CubeListBuilder.create()
                .texOffs(26, 69).addBox(-2F, -2F, -2F, 4F, 4F, 4F)
                .texOffs(42, 69).addBox(-1F, -3F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 2.95F, -2.52F, 1.59F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
