package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SamaelModel extends EntityModel<LivingEntityRenderState> {
    public SamaelModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition desk = root.addOrReplaceChild("desk", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-20F, 0F, -8F, 40F, 3F, 16F)
            .texOffs(112, 0).addBox(-17.5F, 3F, -7.25F, 35F, 5F, 3F)
            .texOffs(0, 19).addBox(-17F, 17F, 1.5F, 34F, 2F, 2F),
            PartPose.offsetAndRotation(0F, 0F, -16F, 0.0F, 0.0F, 0.0F));
        desk.addOrReplaceChild("rightFront", CubeListBuilder.create()
            .texOffs(72, 19).addBox(-2F, 0F, -1F, 4F, 21F, 4F)
            .texOffs(88, 19).addBox(-2.5F, 16F, -1.5F, 5F, 2F, 5F),
            PartPose.offsetAndRotation(-16F, 3F, -6F, 0.0F, 0.0F, 0.0F));
        desk.addOrReplaceChild("rightRear", CubeListBuilder.create()
            .texOffs(72, 19).addBox(-2F, 0F, -1F, 4F, 21F, 4F)
            .texOffs(88, 19).addBox(-2.5F, 16F, -1.5F, 5F, 2F, 5F),
            PartPose.offsetAndRotation(-16F, 3F, 3F, 0.0F, 0.0F, 0.0F));
        desk.addOrReplaceChild("leftFront", CubeListBuilder.create()
            .texOffs(72, 19).addBox(-2F, 0F, -1F, 4F, 21F, 4F)
            .texOffs(88, 19).addBox(-2.5F, 16F, -1.5F, 5F, 2F, 5F),
            PartPose.offsetAndRotation(16F, 3F, -6F, 0.0F, 0.0F, 0.0F));
        desk.addOrReplaceChild("leftRear", CubeListBuilder.create()
            .texOffs(72, 19).addBox(-2F, 0F, -1F, 4F, 21F, 4F)
            .texOffs(88, 19).addBox(-2.5F, 16F, -1.5F, 5F, 2F, 5F),
            PartPose.offsetAndRotation(16F, 3F, 3F, 0.0F, 0.0F, 0.0F));
        desk.addOrReplaceChild("ledger", CubeListBuilder.create()
            .texOffs(108, 19).addBox(-11F, -1F, -6F, 22F, 1F, 12F)
            .texOffs(176, 19).addBox(-10F, -2F, -5F, 10F, 1F, 10F)
            .texOffs(176, 19).addBox(0.15F, -2F, -5F, 10F, 1F, 10F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        desk.addOrReplaceChild("lamp", CubeListBuilder.create()
            .texOffs(216, 19).addBox(-3F, -2F, -3F, 6F, 2F, 6F)
            .texOffs(240, 19).addBox(-2F, -8F, -2F, 4F, 6F, 4F)
            .texOffs(0, 44).addBox(-2.5F, -9F, -2.5F, 5F, 1F, 5F)
            .texOffs(20, 44).addBox(-1F, -11F, -1F, 2F, 2F, 2F),
            PartPose.offsetAndRotation(16F, 0F, -3F, 0.0F, 0.0F, 0.0F));
        desk.addOrReplaceChild("files", CubeListBuilder.create()
            .texOffs(28, 44).addBox(-4F, -3F, -5F, 8F, 3F, 10F)
            .texOffs(64, 44).addBox(-3.5F, -6F, -4F, 7F, 3F, 9F),
            PartPose.offsetAndRotation(-15F, 0F, 0F, 0.0F, 0.13963F, 0.0F));
        PartDefinition chair = root.addOrReplaceChild("chair", CubeListBuilder.create()
            .texOffs(96, 44).addBox(-10F, 0F, -7F, 20F, 3F, 16F)
            .texOffs(168, 44).addBox(-7F, -23F, 6F, 14F, 23F, 3F),
            PartPose.offsetAndRotation(0F, 9F, 0F, 0.0F, 0.0F, 0.0F));
        chair.addOrReplaceChild("rightSupport", CubeListBuilder.create()
            .texOffs(202, 44).addBox(-1.5F, 0F, -6F, 3F, 12F, 3F)
            .texOffs(202, 44).addBox(-1.5F, 0F, 5F, 3F, 12F, 3F),
            PartPose.offsetAndRotation(-8F, 3F, 0F, 0.0F, 0.0F, 0.0F));
        chair.addOrReplaceChild("leftSupport", CubeListBuilder.create()
            .texOffs(202, 44).addBox(-1.5F, 0F, -6F, 3F, 12F, 3F)
            .texOffs(202, 44).addBox(-1.5F, 0F, 5F, 3F, 12F, 3F),
            PartPose.offsetAndRotation(8F, 3F, 0F, 0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("robe", CubeListBuilder.create()
            .texOffs(0, 70).addBox(-7F, 2F, -7F, 14F, 7F, 12F)
            .texOffs(52, 70).addBox(-6.5F, 8F, -10F, 13F, 15F, 5F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(88, 70).addBox(-6F, -17F, -4F, 12F, 18F, 9F)
            .texOffs(130, 70).addBox(-6.5F, -2F, -4.5F, 13F, 2F, 10F)
            .texOffs(176, 70).addBox(-8F, -19F, -5F, 16F, 4F, 11F)
            .texOffs(230, 70).addBox(-3F, -21F, -3F, 6F, 4F, 6F),
            PartPose.offsetAndRotation(0F, 2F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 97).addBox(-6F, -11F, -6F, 12F, 11F, 10F)
            .texOffs(44, 97).addBox(-7F, -13F, -6.5F, 14F, 3F, 12F)
            .texOffs(96, 97).addBox(-6.5F, -11F, 2.8F, 13F, 13F, 4F)
            .texOffs(130, 97).addBox(-1F, -11F, -7F, 2F, 4F, 1F),
            PartPose.offsetAndRotation(0F, -20F, -1F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("rightLock", CubeListBuilder.create()
            .texOffs(136, 97).addBox(-1F, 0F, -2.5F, 2F, 11F, 5F)
            .texOffs(150, 97).addBox(-0.5F, 11F, -1.2F, 1F, 2F, 2F),
            PartPose.offsetAndRotation(-6F, -10F, -3F, 0.0F, 0.0F, 0.15708F));
        head.addOrReplaceChild("leftLock", CubeListBuilder.create()
            .texOffs(136, 97).addBox(-1F, 0F, -2.5F, 2F, 11F, 5F)
            .texOffs(150, 97).addBox(-0.5F, 11F, -1.2F, 1F, 2F, 2F),
            PartPose.offsetAndRotation(6F, -10F, -3F, 0.0F, 0.0F, -0.15708F));
        body.addOrReplaceChild("halo", CubeListBuilder.create()
            .texOffs(156, 97).addBox(-10F, -10F, -0.5F, 20F, 1F, 1F)
            .texOffs(156, 97).addBox(-10F, 9F, -0.5F, 20F, 1F, 1F)
            .texOffs(198, 97).addBox(-10F, -9F, -0.5F, 1F, 18F, 1F)
            .texOffs(198, 97).addBox(9F, -9F, -0.5F, 1F, 18F, 1F),
            PartPose.offsetAndRotation(0F, -29F, 10.8F, 0.0F, 0.0F, 0.7854F));
        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
            .texOffs(202, 97).addBox(-2.5F, -2F, -3F, 5F, 12F, 6F)
            .texOffs(224, 97).addBox(-3F, -2.5F, -3.5F, 6F, 5F, 7F),
            PartPose.offsetAndRotation(-8F, -15F, -1F, -0.24435F, 0.0F, 0.0F));
        PartDefinition rightSleeve = rightArm.addOrReplaceChild("rightSleeve", CubeListBuilder.create()
            .texOffs(0, 118).addBox(-2.5F, -2.5F, -9F, 5F, 5F, 10F)
            .texOffs(30, 118).addBox(-3F, -3F, -10F, 6F, 6F, 3F),
            PartPose.offsetAndRotation(0F, 9F, 0F, 0.24435F, -0.17453F, 0.0F));
        rightSleeve.addOrReplaceChild("rightHand", CubeListBuilder.create()
            .texOffs(48, 118).addBox(-2F, -1F, -5F, 4F, 2F, 6F)
            .texOffs(68, 118).addBox(1.5F, -0.65F, -3F, 1F, 2F, 3F),
            PartPose.offsetAndRotation(0F, 0F, -10F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("rightWing0", CubeListBuilder.create()
            .texOffs(76, 118).addBox(-5F, 0F, -1.5F, 10F, 19F, 3F)
            .texOffs(102, 118).addBox(-2F, 19F, -1F, 4F, 12F, 2F)
            .texOffs(114, 118).addBox(-5F, 19F, -0.8F, 3F, 10F, 2F)
            .texOffs(124, 118).addBox(2F, 19F, -1.2F, 3F, 7F, 2F),
            PartPose.offsetAndRotation(-7.0F, -18.0F, 13.0F, 0.0F, 0.0F, 0.89012F));
        body.addOrReplaceChild("rightWing1", CubeListBuilder.create()
            .texOffs(76, 118).addBox(-5F, 0F, -1.5F, 10F, 19F, 3F)
            .texOffs(102, 118).addBox(-2F, 19F, -1F, 4F, 12F, 2F)
            .texOffs(114, 118).addBox(-5F, 19F, -0.8F, 3F, 10F, 2F)
            .texOffs(124, 118).addBox(2F, 19F, -1.2F, 3F, 7F, 2F),
            PartPose.offsetAndRotation(-8.55F, -16.35F, 9.4F, 0.0F, 0.0F, 0.71558F));
        body.addOrReplaceChild("rightWing2", CubeListBuilder.create()
            .texOffs(76, 118).addBox(-5F, 0F, -1.5F, 10F, 19F, 3F)
            .texOffs(102, 118).addBox(-2F, 19F, -1F, 4F, 12F, 2F)
            .texOffs(114, 118).addBox(-5F, 19F, -0.8F, 3F, 10F, 2F)
            .texOffs(124, 118).addBox(2F, 19F, -1.2F, 3F, 7F, 2F),
            PartPose.offsetAndRotation(-10.1F, -14.7F, 5.8F, 0.0F, 0.0F, 0.54105F));
        body.addOrReplaceChild("rightWing3", CubeListBuilder.create()
            .texOffs(76, 118).addBox(-5F, 0F, -1.5F, 10F, 19F, 3F)
            .texOffs(102, 118).addBox(-2F, 19F, -1F, 4F, 12F, 2F)
            .texOffs(114, 118).addBox(-5F, 19F, -0.8F, 3F, 10F, 2F)
            .texOffs(124, 118).addBox(2F, 19F, -1.2F, 3F, 7F, 2F),
            PartPose.offsetAndRotation(-11.65F, -13.05F, 2.2F, 0.0F, 0.0F, 0.38397F));
        body.addOrReplaceChild("rightWing4", CubeListBuilder.create()
            .texOffs(76, 118).addBox(-5F, 0F, -1.5F, 10F, 19F, 3F)
            .texOffs(102, 118).addBox(-2F, 19F, -1F, 4F, 12F, 2F)
            .texOffs(114, 118).addBox(-5F, 19F, -0.8F, 3F, 10F, 2F)
            .texOffs(124, 118).addBox(2F, 19F, -1.2F, 3F, 7F, 2F),
            PartPose.offsetAndRotation(-13.2F, -11.4F, -1.4F, 0.0F, 0.0F, 0.22689F));
        body.addOrReplaceChild("rightWing5", CubeListBuilder.create()
            .texOffs(76, 118).addBox(-5F, 0F, -1.5F, 10F, 19F, 3F)
            .texOffs(102, 118).addBox(-2F, 19F, -1F, 4F, 12F, 2F)
            .texOffs(114, 118).addBox(-5F, 19F, -0.8F, 3F, 10F, 2F)
            .texOffs(124, 118).addBox(2F, 19F, -1.2F, 3F, 7F, 2F),
            PartPose.offsetAndRotation(-14.75F, -9.75F, -5.0F, 0.0F, 0.0F, 0.06981F));
        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
            .texOffs(202, 97).addBox(-2.5F, -2F, -3F, 5F, 12F, 6F)
            .texOffs(224, 97).addBox(-3F, -2.5F, -3.5F, 6F, 5F, 7F),
            PartPose.offsetAndRotation(8F, -15F, -1F, -0.24435F, 0.0F, 0.0F));
        PartDefinition leftSleeve = leftArm.addOrReplaceChild("leftSleeve", CubeListBuilder.create()
            .texOffs(0, 118).addBox(-2.5F, -2.5F, -9F, 5F, 5F, 10F)
            .texOffs(30, 118).addBox(-3F, -3F, -10F, 6F, 6F, 3F),
            PartPose.offsetAndRotation(0F, 9F, 0F, 0.24435F, 0.17453F, 0.0F));
        leftSleeve.addOrReplaceChild("leftHand", CubeListBuilder.create()
            .texOffs(48, 118).addBox(-2F, -1F, -5F, 4F, 2F, 6F)
            .texOffs(68, 118).addBox(-2.5F, -0.65F, -3F, 1F, 2F, 3F),
            PartPose.offsetAndRotation(0F, 0F, -10F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("leftWing0", CubeListBuilder.create()
            .texOffs(76, 118).addBox(-5F, 0F, -1.5F, 10F, 19F, 3F)
            .texOffs(102, 118).addBox(-2F, 19F, -1F, 4F, 12F, 2F)
            .texOffs(114, 118).addBox(-5F, 19F, -0.8F, 3F, 10F, 2F)
            .texOffs(124, 118).addBox(2F, 19F, -1.2F, 3F, 7F, 2F),
            PartPose.offsetAndRotation(7.0F, -18.0F, 13.0F, 0.0F, 0.0F, -0.89012F));
        body.addOrReplaceChild("leftWing1", CubeListBuilder.create()
            .texOffs(76, 118).addBox(-5F, 0F, -1.5F, 10F, 19F, 3F)
            .texOffs(102, 118).addBox(-2F, 19F, -1F, 4F, 12F, 2F)
            .texOffs(114, 118).addBox(-5F, 19F, -0.8F, 3F, 10F, 2F)
            .texOffs(124, 118).addBox(2F, 19F, -1.2F, 3F, 7F, 2F),
            PartPose.offsetAndRotation(8.55F, -16.35F, 9.4F, 0.0F, 0.0F, -0.71558F));
        body.addOrReplaceChild("leftWing2", CubeListBuilder.create()
            .texOffs(76, 118).addBox(-5F, 0F, -1.5F, 10F, 19F, 3F)
            .texOffs(102, 118).addBox(-2F, 19F, -1F, 4F, 12F, 2F)
            .texOffs(114, 118).addBox(-5F, 19F, -0.8F, 3F, 10F, 2F)
            .texOffs(124, 118).addBox(2F, 19F, -1.2F, 3F, 7F, 2F),
            PartPose.offsetAndRotation(10.1F, -14.7F, 5.8F, 0.0F, 0.0F, -0.54105F));
        body.addOrReplaceChild("leftWing3", CubeListBuilder.create()
            .texOffs(76, 118).addBox(-5F, 0F, -1.5F, 10F, 19F, 3F)
            .texOffs(102, 118).addBox(-2F, 19F, -1F, 4F, 12F, 2F)
            .texOffs(114, 118).addBox(-5F, 19F, -0.8F, 3F, 10F, 2F)
            .texOffs(124, 118).addBox(2F, 19F, -1.2F, 3F, 7F, 2F),
            PartPose.offsetAndRotation(11.65F, -13.05F, 2.2F, 0.0F, 0.0F, -0.38397F));
        body.addOrReplaceChild("leftWing4", CubeListBuilder.create()
            .texOffs(76, 118).addBox(-5F, 0F, -1.5F, 10F, 19F, 3F)
            .texOffs(102, 118).addBox(-2F, 19F, -1F, 4F, 12F, 2F)
            .texOffs(114, 118).addBox(-5F, 19F, -0.8F, 3F, 10F, 2F)
            .texOffs(124, 118).addBox(2F, 19F, -1.2F, 3F, 7F, 2F),
            PartPose.offsetAndRotation(13.2F, -11.4F, -1.4F, 0.0F, 0.0F, -0.22689F));
        body.addOrReplaceChild("leftWing5", CubeListBuilder.create()
            .texOffs(76, 118).addBox(-5F, 0F, -1.5F, 10F, 19F, 3F)
            .texOffs(102, 118).addBox(-2F, 19F, -1F, 4F, 12F, 2F)
            .texOffs(114, 118).addBox(-5F, 19F, -0.8F, 3F, 10F, 2F)
            .texOffs(124, 118).addBox(2F, 19F, -1.2F, 3F, 7F, 2F),
            PartPose.offsetAndRotation(14.75F, -9.75F, -5.0F, 0.0F, 0.0F, -0.06981F));
        body.addOrReplaceChild("rightMantle", CubeListBuilder.create()
            .texOffs(134, 118).addBox(-2.5F, -1.5F, -5F, 5F, 6F, 12F)
            .texOffs(168, 118).addBox(-5.5F, 2F, -11F, 5F, 5F, 12F),
            PartPose.offsetAndRotation(-9F, -15F, 6F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("leftMantle", CubeListBuilder.create()
            .texOffs(134, 118).addBox(-2.5F, -1.5F, -5F, 5F, 6F, 12F)
            .texOffs(168, 118).addBox(0.5F, 2F, -11F, 5F, 5F, 12F),
            PartPose.offsetAndRotation(9F, -15F, 6F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
