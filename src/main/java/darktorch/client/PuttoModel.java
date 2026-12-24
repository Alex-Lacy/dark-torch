package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PuttoModel extends EntityModel<LivingEntityRenderState> {
    public PuttoModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-3.0F, -2.0F, -2.5F, 6.0F, 6.0F, 5.0F)
            .texOffs(22, 0).addBox(-3.5F, 1.0F, -3.0F, 7.0F, 2.0F, 6.0F)
            .texOffs(48, 0).addBox(-4.0F, 2.7F, -3.4F, 8.0F, 3.0F, 7.0F)
            .texOffs(78, 0).addBox(-1.5F, -1.0F, -4.0F, 3.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.22689F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(88, 0).addBox(-4.0F, -7.0F, -3.5F, 8.0F, 7.0F, 7.0F)
            .texOffs(118, 0).addBox(-4.5F, -8.0F, -3.3F, 9.0F, 2.0F, 7.0F)
            .texOffs(150, 0).addBox(-3.5F, -7.5F, 1.5F, 7.0F, 5.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, -1.15F, 0.0F, -0.2618F, 0.0F, -0.10472F));

        PartDefinition lock0 = head.addOrReplaceChild("lock0", CubeListBuilder.create()
            .texOffs(170, 0).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(-2.7F, -7.1F, -3.1F, 0.0F, 0.0F, 0.34907F));

        PartDefinition lock1 = head.addOrReplaceChild("lock1", CubeListBuilder.create()
            .texOffs(170, 0).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, -6.98F, -3.25F, 0.0F, 0.0F, -0.08727F));

        PartDefinition lock2 = head.addOrReplaceChild("lock2", CubeListBuilder.create()
            .texOffs(170, 0).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(2.7F, -6.86F, -3.4F, 0.0F, 0.0F, -0.5236F));

        PartDefinition rightCurl = head.addOrReplaceChild("rightCurl", CubeListBuilder.create()
            .texOffs(180, 0).addBox(-1.0F, -0.7F, -2.5F, 2.0F, 4.0F, 5.0F)
            .texOffs(194, 0).addBox(-1.5F, 1.0F, -3.3F, 3.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(-4.0F, -6.0F, 0.5F, 0.13963F, 0.0F, -0.15708F));

        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
            .texOffs(204, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F)
            .texOffs(216, 0).addBox(-2.0F, 2.8F, -2.0F, 4.0F, 1.0F, 4.0F),
            PartPose.offsetAndRotation(-3.8F, -0.5F, 0.0F, -0.68068F, -0.13963F, 0.31416F));

        PartDefinition rightHand = rightArm.addOrReplaceChild("rightHand", CubeListBuilder.create()
            .texOffs(232, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F)
            .texOffs(244, 0).addBox(0.8F, 0.2F, -1.0F, 1.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 3.6F, 0.0F, -0.43633F, -0.29671F, -0.24435F));

        PartDefinition rightFoot = body.addOrReplaceChild("rightFoot", CubeListBuilder.create()
            .texOffs(0, 14).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F)
            .texOffs(12, 14).addBox(-1.4F, 2.3F, -2.6F, 3.0F, 2.0F, 4.0F),
            PartPose.offsetAndRotation(-1.9F, 3.8F, 0.0F, 0.22689F, 0.0F, 0.15708F));

        PartDefinition rightWing = body.addOrReplaceChild("rightWing", CubeListBuilder.create()
            .texOffs(26, 14).addBox(-4.5F, -2.0F, -1.0F, 5.0F, 4.0F, 2.0F)
            .texOffs(40, 14).addBox(-5.0F, -2.5F, -1.6F, 4.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(-2.0F, -1.0F, 2.6F, 0.0F, 0.31416F, 0.50615F));

        PartDefinition rightFan = rightWing.addOrReplaceChild("rightFan", CubeListBuilder.create()
            .texOffs(52, 14).addBox(-6.5F, -1.7F, -1.0F, 7.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 0.15708F, -0.10472F));

        PartDefinition rightQuill0 = rightFan.addOrReplaceChild("rightQuill0", CubeListBuilder.create()
            .texOffs(70, 14).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 7.0F, 1.0F)
            .texOffs(76, 14).addBox(-1.0F, 7.0F, -0.5F, 2.0F, 1.0F, 1.0F),
            PartPose.offsetAndRotation(-0.25F, -0.6F, 0.0F, 0.0F, 0.0F, 0.20944F));

        PartDefinition rightQuill1 = rightFan.addOrReplaceChild("rightQuill1", CubeListBuilder.create()
            .texOffs(82, 14).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 6.0F, 1.0F)
            .texOffs(76, 14).addBox(-1.0F, 6.0F, -0.5F, 2.0F, 1.0F, 1.0F),
            PartPose.offsetAndRotation(-1.95F, -0.6F, 0.28F, 0.0F, 0.0F, 0.31416F));

        PartDefinition rightQuill2 = rightFan.addOrReplaceChild("rightQuill2", CubeListBuilder.create()
            .texOffs(88, 14).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 5.0F, 1.0F)
            .texOffs(76, 14).addBox(-1.0F, 5.0F, -0.5F, 2.0F, 1.0F, 1.0F),
            PartPose.offsetAndRotation(-3.65F, -0.6F, 0.56F, 0.0F, 0.0F, 0.41888F));

        PartDefinition rightQuill3 = rightFan.addOrReplaceChild("rightQuill3", CubeListBuilder.create()
            .texOffs(94, 14).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 4.0F, 1.0F)
            .texOffs(76, 14).addBox(-1.0F, 4.0F, -0.5F, 2.0F, 1.0F, 1.0F),
            PartPose.offsetAndRotation(-5.35F, -0.6F, 0.84F, 0.0F, 0.0F, 0.5236F));

        PartDefinition leftCurl = head.addOrReplaceChild("leftCurl", CubeListBuilder.create()
            .texOffs(180, 0).addBox(-1.0F, -0.7F, -2.5F, 2.0F, 4.0F, 5.0F)
            .texOffs(194, 0).addBox(-1.5F, 1.0F, -3.3F, 3.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(4.0F, -6.0F, 0.5F, 0.13963F, 0.0F, 0.15708F));

        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
            .texOffs(204, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F)
            .texOffs(216, 0).addBox(-2.0F, 2.8F, -2.0F, 4.0F, 1.0F, 4.0F),
            PartPose.offsetAndRotation(3.8F, -0.5F, 0.0F, -0.68068F, 0.13963F, -0.31416F));

        PartDefinition leftHand = leftArm.addOrReplaceChild("leftHand", CubeListBuilder.create()
            .texOffs(232, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F)
            .texOffs(244, 0).addBox(-1.8F, 0.2F, -1.0F, 1.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 3.6F, 0.0F, -0.43633F, 0.29671F, 0.24435F));

        PartDefinition leftFoot = body.addOrReplaceChild("leftFoot", CubeListBuilder.create()
            .texOffs(0, 14).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F)
            .texOffs(12, 14).addBox(-1.4F, 2.3F, -2.6F, 3.0F, 2.0F, 4.0F),
            PartPose.offsetAndRotation(1.9F, 3.8F, 0.0F, 0.85521F, 0.0F, -0.15708F));

        PartDefinition leftWing = body.addOrReplaceChild("leftWing", CubeListBuilder.create()
            .texOffs(26, 14).addBox(-0.5F, -2.0F, -1.0F, 5.0F, 4.0F, 2.0F)
            .texOffs(40, 14).addBox(1.0F, -2.5F, -1.6F, 4.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(2.0F, -1.0F, 2.6F, 0.0F, -0.31416F, -0.50615F));

        PartDefinition leftFan = leftWing.addOrReplaceChild("leftFan", CubeListBuilder.create()
            .texOffs(52, 14).addBox(-0.5F, -1.7F, -1.0F, 7.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, -0.15708F, 0.10472F));

        PartDefinition leftQuill0 = leftFan.addOrReplaceChild("leftQuill0", CubeListBuilder.create()
            .texOffs(70, 14).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 7.0F, 1.0F)
            .texOffs(76, 14).addBox(-1.0F, 7.0F, -0.5F, 2.0F, 1.0F, 1.0F),
            PartPose.offsetAndRotation(0.25F, -0.6F, 0.0F, 0.0F, 0.0F, -0.20944F));

        PartDefinition leftQuill1 = leftFan.addOrReplaceChild("leftQuill1", CubeListBuilder.create()
            .texOffs(82, 14).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 6.0F, 1.0F)
            .texOffs(76, 14).addBox(-1.0F, 6.0F, -0.5F, 2.0F, 1.0F, 1.0F),
            PartPose.offsetAndRotation(1.95F, -0.6F, 0.28F, 0.0F, 0.0F, -0.31416F));

        PartDefinition leftQuill2 = leftFan.addOrReplaceChild("leftQuill2", CubeListBuilder.create()
            .texOffs(88, 14).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 5.0F, 1.0F)
            .texOffs(76, 14).addBox(-1.0F, 5.0F, -0.5F, 2.0F, 1.0F, 1.0F),
            PartPose.offsetAndRotation(3.65F, -0.6F, 0.56F, 0.0F, 0.0F, -0.41888F));

        PartDefinition leftQuill3 = leftFan.addOrReplaceChild("leftQuill3", CubeListBuilder.create()
            .texOffs(94, 14).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 4.0F, 1.0F)
            .texOffs(76, 14).addBox(-1.0F, 4.0F, -0.5F, 2.0F, 1.0F, 1.0F),
            PartPose.offsetAndRotation(5.35F, -0.6F, 0.84F, 0.0F, 0.0F, -0.5236F));

        return LayerDefinition.create(mesh, 256, 128);
    }
}
