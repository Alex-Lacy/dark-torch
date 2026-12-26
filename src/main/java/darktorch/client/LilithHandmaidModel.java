package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LilithHandmaidModel extends EntityModel<LivingEntityRenderState> {
    public LilithHandmaidModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition seat = root.addOrReplaceChild("seat", CubeListBuilder.create(),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        PartDefinition lap = seat.addOrReplaceChild("lap", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -1.91F, -13.0F, 10.0F, 4.0F, 13.0F)
                .texOffs(46, 0).addBox(-5.5F, -1.6F, -12.7F, 11.0F, 3.0F, 12.0F),
                PartPose.offset(0.0F, 0.0F, 2.88F));
        PartDefinition skirt = seat.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-6.0F, 0.0F, -4.0F, 12.0F, 9.0F, 8.0F)
                .texOffs(132, 0).addBox(-3.0F, -0.2F, -4.5F, 6.0F, 9.0F, 1.0F),
                PartPose.offset(0.0F, 1.0F, -6.21F));
        PartDefinition body = seat.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(146, 0).addBox(-4.0F, -10.0F, -3.0F, 8.0F, 10.0F, 6.0F)
                .texOffs(174, 0).addBox(-5.0F, -10.4F, -3.5F, 10.0F, 3.0F, 7.0F)
                .texOffs(208, 0).addBox(-4.5F, -3.0F, -3.3F, 9.0F, 1.0F, 7.0F)
                .texOffs(240, 0).addBox(-1.0F, -9.0F, -4.0F, 2.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition mantle = body.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-5.5F, 0.0F, 0.0F, 11.0F, 11.0F, 2.0F),
                PartPose.offset(0.0F, -10.0F, 2.82F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(26, 17).addBox(-3.0F, -7.0F, -3.0F, 6.0F, 7.0F, 6.0F)
                .texOffs(50, 17).addBox(-3.5F, -6.0F, -1.8F, 7.0F, 8.0F, 6.0F),
                PartPose.offset(0.0F, -10.0F, 0.0F));
        PartDefinition veil = head.addOrReplaceChild("veil", CubeListBuilder.create()
                .texOffs(0, 54).addBox(-4.5F, 0.0F, -0.5F, 9.0F, 7.0F, 1.0F)
                .texOffs(20, 54).addBox(3.9F, 0.0F, 0.3F, 1.0F, 7.0F, 4.0F)
                .texOffs(30, 54).addBox(-4.9F, 0.0F, 0.3F, 1.0F, 7.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, -4.4F, -0.05236F, 0.0F, 0.0F));
        PartDefinition veilFall = veil.addOrReplaceChild("veilFall", CubeListBuilder.create()
                .texOffs(40, 54).addBox(-5.0F, 0.0F, -0.55F, 10.0F, 5.0F, 1.0F)
                .texOffs(62, 54).addBox(4.2F, 0.0F, 0.2F, 1.0F, 4.0F, 3.0F)
                .texOffs(70, 54).addBox(-5.2F, 0.0F, 0.2F, 1.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 6.6F, 0.0F, -0.08727F, 0.0F, 0.0F));
        PartDefinition crown = head.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(92, 17).addBox(-5.0F, -1.0F, -5.0F, 10.0F, 2.0F, 10.0F)
                .texOffs(132, 17).addBox(-1.5F, -1.5F, -5.3F, 3.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.03491F, 0.0F, 0.13963F));
        PartDefinition leftPleat = skirt.addOrReplaceChild("leftPleat", CubeListBuilder.create()
                .texOffs(140, 17).addBox(-1.0F, 0.0F, -4.25F, 2.0F, 9.0F, 9.0F),
                PartPose.offsetAndRotation(5.0F, 0.2F, 0.0F, 0.0F, 0.0F, -0.17453F));
        PartDefinition leftCoif = head.addOrReplaceChild("leftCoif", CubeListBuilder.create()
                .texOffs(162, 17).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 8.0F, 7.0F)
                .texOffs(180, 17).addBox(-0.5F, 0.2F, -3.3F, 1.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, -6.0F, 0.0F, 0.0F, 0.0F, -0.15708F));
        PartDefinition leftSpire = crown.addOrReplaceChild("leftSpire", CubeListBuilder.create()
                .texOffs(184, 17).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(192, 17).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, -0.7F, 0.0F, 0.0F, 0.0F, 0.43633F));
        PartDefinition leftFore = crown.addOrReplaceChild("leftFore", CubeListBuilder.create()
                .texOffs(196, 17).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(204, 17).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(3.65F, -0.65F, -3.6F, 0.31416F, 0.0F, 0.36652F));
        PartDefinition leftRear = crown.addOrReplaceChild("leftRear", CubeListBuilder.create()
                .texOffs(208, 17).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(216, 17).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(3.65F, -0.65F, 3.6F, -0.31416F, 0.0F, 0.36652F));
        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(220, 17).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F)
                .texOffs(232, 17).addBox(-2.0F, -1.6F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(6.4F, -9.0F, 0.0F, -0.17453F, 0.0F, -0.15708F));
        PartDefinition leftSleeve = leftArm.addOrReplaceChild("leftSleeve", CubeListBuilder.create()
                .texOffs(0, 35).addBox(-1.5F, -0.4F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(12, 35).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -1.29154F, 0.43633F, 0.0F));
        PartDefinition leftHand = leftSleeve.addOrReplaceChild("leftHand", CubeListBuilder.create()
                .texOffs(28, 35).addBox(-1.5F, -0.12F, -0.6F, 3.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition leftIndex = leftHand.addOrReplaceChild("leftIndex", CubeListBuilder.create()
                .texOffs(36, 35).addBox(-0.5F, 0.0F, -0.55F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, 1.9F, 0.0F, 0.27925F, 0.0F, 0.0F));
        PartDefinition leftFingers = leftHand.addOrReplaceChild("leftFingers", CubeListBuilder.create()
                .texOffs(40, 35).addBox(-1.04F, 0.0F, -0.52F, 2.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.5F, 1.85F, 0.0F, 0.55851F, 0.0F, 0.0F));
        PartDefinition leftThumb = leftHand.addOrReplaceChild("leftThumb", CubeListBuilder.create()
                .texOffs(46, 35).addBox(-0.5F, 0.0F, -0.2F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.37F, 0.6F, 0.0F, 0.61087F, 0.0F, 0.31416F));
        PartDefinition rightPleat = skirt.addOrReplaceChild("rightPleat", CubeListBuilder.create()
                .texOffs(50, 35).addBox(-1.0F, 0.0F, -4.25F, 2.0F, 9.0F, 9.0F),
                PartPose.offsetAndRotation(-5.0F, 0.2F, 0.0F, 0.0F, 0.0F, 0.17453F));
        PartDefinition rightCoif = head.addOrReplaceChild("rightCoif", CubeListBuilder.create()
                .texOffs(72, 35).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 8.0F, 7.0F)
                .texOffs(90, 35).addBox(-0.5F, 0.2F, -3.3F, 1.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, -6.0F, 0.0F, 0.0F, 0.0F, 0.15708F));
        PartDefinition rightSpire = crown.addOrReplaceChild("rightSpire", CubeListBuilder.create()
                .texOffs(94, 35).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(102, 35).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, -0.7F, 0.0F, 0.0F, 0.0F, -0.43633F));
        PartDefinition rightFore = crown.addOrReplaceChild("rightFore", CubeListBuilder.create()
                .texOffs(106, 35).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(114, 35).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-3.65F, -0.65F, -3.6F, 0.31416F, 0.0F, -0.36652F));
        PartDefinition rightRear = crown.addOrReplaceChild("rightRear", CubeListBuilder.create()
                .texOffs(118, 35).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(126, 35).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-3.65F, -0.65F, 3.6F, -0.31416F, 0.0F, -0.36652F));
        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(130, 35).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F)
                .texOffs(142, 35).addBox(-2.0F, -1.6F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(-6.4F, -9.0F, 0.0F, -0.17453F, 0.0F, 0.15708F));
        PartDefinition rightSleeve = rightArm.addOrReplaceChild("rightSleeve", CubeListBuilder.create()
                .texOffs(158, 35).addBox(-1.5F, -0.4F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(170, 35).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -1.29154F, -0.43633F, 0.0F));
        PartDefinition rightHand = rightSleeve.addOrReplaceChild("rightHand", CubeListBuilder.create()
                .texOffs(186, 35).addBox(-1.5F, -0.12F, -0.6F, 3.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition rightIndex = rightHand.addOrReplaceChild("rightIndex", CubeListBuilder.create()
                .texOffs(194, 35).addBox(-0.5F, 0.0F, -0.55F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, 1.9F, 0.0F, 0.27925F, 0.0F, 0.0F));
        PartDefinition rightFingers = rightHand.addOrReplaceChild("rightFingers", CubeListBuilder.create()
                .texOffs(198, 35).addBox(-1.04F, 0.0F, -0.52F, 2.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-0.5F, 1.85F, 0.0F, 0.55851F, 0.0F, 0.0F));
        PartDefinition rightThumb = rightHand.addOrReplaceChild("rightThumb", CubeListBuilder.create()
                .texOffs(204, 35).addBox(-0.5F, 0.0F, -0.2F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.37F, 0.6F, 0.0F, 0.61087F, 0.0F, -0.31416F));
        PartDefinition frontRay = crown.addOrReplaceChild("frontRay", CubeListBuilder.create()
                .texOffs(208, 35).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, -4.0F, 0.27925F, 0.0F, 0.0F));
        PartDefinition backRay = crown.addOrReplaceChild("backRay", CubeListBuilder.create()
                .texOffs(212, 35).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 4.0F, -0.27925F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
