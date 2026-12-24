package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HoundModel extends EntityModel<LivingEntityRenderState> {
    public HoundModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -3F, -5F, 6F, 5F, 13F)
                .texOffs(38, 0).addBox(-3.5F, -4F, -7F, 7F, 8F, 8F)
                .texOffs(68, 0).addBox(-3.5F, -3.5F, 4F, 7F, 6F, 6F),
                PartPose.offsetAndRotation(0F, 14F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition collar = body.addOrReplaceChild("collar", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-2.5F, -5F, -3F, 5F, 7F, 6F)
                .texOffs(0, 18).addBox(-4F, -3F, -4F, 8F, 2F, 8F)
                .texOffs(32, 18).addBox(-4F, -0.8F, -3.5F, 8F, 2F, 7F),
                PartPose.offsetAndRotation(0F, -2F, -6F, -0.59341F, 0.0F, 0.0F));
        PartDefinition seal = collar.addOrReplaceChild("seal", CubeListBuilder.create()
                .texOffs(62, 18).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 1F)
                .texOffs(70, 18).addBox(-0.5F, -0.5F, -0.7F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -1F, -4F, 0.0F, 0.0F, 0.7854F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(74, 18).addBox(-3F, -3F, -4F, 6F, 5F, 6F)
                .texOffs(98, 18).addBox(-2F, -1.4F, -9F, 4F, 3F, 6F)
                .texOffs(118, 18).addBox(-1.5F, -1.8F, -9.6F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -4F, -8F, 0.0F, 0.0F, 0.0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 29).addBox(-1.5F, 0F, -6F, 3F, 1F, 7F)
                .texOffs(20, 29).addBox(-1.6F, 0.8F, -5.8F, 3F, 1F, 6F),
                PartPose.offsetAndRotation(0F, 1.4F, -3F, 0.08727F, 0.0F, 0.0F));
        PartDefinition rightEar = head.addOrReplaceChild("rightEar", CubeListBuilder.create()
                .texOffs(38, 29).addBox(-1.5F, -4F, -1F, 3F, 5F, 2F)
                .texOffs(48, 29).addBox(-1F, -5F, -0.9F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-2.2F, -2F, 0F, -0.69813F, 0.0F, -0.38397F));
        PartDefinition rightBrow = head.addOrReplaceChild("rightBrow", CubeListBuilder.create()
                .texOffs(56, 29).addBox(-1F, -0.4F, -0.5F, 2F, 2F, 1F)
                .texOffs(62, 29).addBox(-1.5F, -1F, -0.7F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-2F, -1F, -4F, 0.0F, 0.34907F, 0.2618F));
        PartDefinition rightFang = head.addOrReplaceChild("rightFang", CubeListBuilder.create()
                .texOffs(72, 29).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1.55F, 1.3F, -7F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightShoulder = body.addOrReplaceChild("rightShoulder", CubeListBuilder.create()
                .texOffs(76, 29).addBox(-1.5F, -2F, -2.15F, 3F, 7F, 4F),
                PartPose.offsetAndRotation(-3F, 0F, -5F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightWrist = rightShoulder.addOrReplaceChild("rightWrist", CubeListBuilder.create()
                .texOffs(90, 29).addBox(-1F, 0F, -1F, 2F, 5F, 2F)
                .texOffs(98, 29).addBox(-1.5F, 3F, -1.5F, 3F, 1F, 3F)
                .texOffs(110, 29).addBox(-1.6F, 4F, -3.1F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 4F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightHip = body.addOrReplaceChild("rightHip", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-2F, -2F, -2.5F, 4F, 7F, 5F),
                PartPose.offsetAndRotation(-3F, 0F, 7F, -0.34907F, 0.0F, 0.0F));
        PartDefinition rightHock = rightHip.addOrReplaceChild("rightHock", CubeListBuilder.create()
                .texOffs(18, 40).addBox(-1.5F, -1F, -1.5F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(0F, 4F, 0F, 0.8203F, 0.0F, 0.0F));
        PartDefinition rightPaw = rightHock.addOrReplaceChild("rightPaw", CubeListBuilder.create()
                .texOffs(30, 40).addBox(-1F, 0F, -1F, 2F, 2F, 2F)
                .texOffs(38, 40).addBox(-1.5F, 1F, -2.85F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 3.6F, 0F, -0.47124F, 0.0F, 0.0F));
        PartDefinition leftEar = head.addOrReplaceChild("leftEar", CubeListBuilder.create()
                .texOffs(52, 40).addBox(-1.5F, -4F, -1F, 3F, 5F, 2F)
                .texOffs(62, 40).addBox(-1F, -5F, -0.9F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(2.2F, -2F, 0F, -0.69813F, 0.0F, 0.38397F));
        PartDefinition leftBrow = head.addOrReplaceChild("leftBrow", CubeListBuilder.create()
                .texOffs(70, 40).addBox(-1F, -0.4F, -0.5F, 2F, 2F, 1F)
                .texOffs(76, 40).addBox(-1.5F, -1F, -0.7F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(2F, -1F, -4F, 0.0F, -0.34907F, -0.2618F));
        PartDefinition leftFang = head.addOrReplaceChild("leftFang", CubeListBuilder.create()
                .texOffs(86, 40).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1.55F, 1.3F, -7F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftShoulder = body.addOrReplaceChild("leftShoulder", CubeListBuilder.create()
                .texOffs(90, 40).addBox(-1.5F, -2F, -2.15F, 3F, 7F, 4F),
                PartPose.offsetAndRotation(3F, 0F, -5F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftWrist = leftShoulder.addOrReplaceChild("leftWrist", CubeListBuilder.create()
                .texOffs(104, 40).addBox(-1F, 0F, -1F, 2F, 5F, 2F)
                .texOffs(112, 40).addBox(-1.5F, 3F, -1.5F, 3F, 1F, 3F)
                .texOffs(0, 52).addBox(-1.6F, 4F, -3.1F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 4F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftHip = body.addOrReplaceChild("leftHip", CubeListBuilder.create()
                .texOffs(14, 52).addBox(-2F, -2F, -2.5F, 4F, 7F, 5F),
                PartPose.offsetAndRotation(3F, 0F, 7F, -0.34907F, 0.0F, 0.0F));
        PartDefinition leftHock = leftHip.addOrReplaceChild("leftHock", CubeListBuilder.create()
                .texOffs(32, 52).addBox(-1.5F, -1F, -1.5F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(0F, 4F, 0F, 0.8203F, 0.0F, 0.0F));
        PartDefinition leftPaw = leftHock.addOrReplaceChild("leftPaw", CubeListBuilder.create()
                .texOffs(44, 52).addBox(-1F, 0F, -1F, 2F, 2F, 2F)
                .texOffs(52, 52).addBox(-1.5F, 1F, -2.85F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 3.6F, 0F, -0.47124F, 0.0F, 0.0F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(66, 52).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 6F),
                PartPose.offsetAndRotation(0F, -2F, 9F, 0.33161F, 0.0F, 0.0F));
        PartDefinition tip = tail.addOrReplaceChild("tip", CubeListBuilder.create()
                .texOffs(84, 52).addBox(-1F, -1F, 0F, 2F, 2F, 6F)
                .texOffs(100, 52).addBox(-0.5F, -0.5F, 5F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 4F, 0.61087F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
