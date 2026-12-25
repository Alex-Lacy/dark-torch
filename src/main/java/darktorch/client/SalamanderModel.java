package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SalamanderModel extends EntityModel<LivingEntityRenderState> {
    public SalamanderModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -1.5F, -4.0F, 5.0F, 3.0F, 9.0F)
                .texOffs(28, 0).addBox(-2.0F, -0.95F, -3.0F, 4.0F, 3.0F, 7.0F)
                .texOffs(50, 0).addBox(-1.5F, -1.8F, -3.0F, 3.0F, 1.0F, 7.0F),
                PartPose.offset(0.0F, 21.85F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-3.0F, -1.45F, -4.0F, 6.0F, 3.0F, 4.0F)
                .texOffs(90, 0).addBox(-2.5F, -0.9F, -5.0F, 5.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, -3.6F));
        PartDefinition chin = head.addOrReplaceChild("chin", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-2.0F, 0.7F, -4.6F, 4.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-2.0F, -1.4F, -0.4F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.5F, 0.0F, 0.15708F, 0.0F));
        PartDefinition bend = tail.addOrReplaceChild("bend", CubeListBuilder.create()
                .texOffs(16, 12).addBox(-1.5F, -1.0F, -0.4F, 3.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.2F, 3.3F, 0.0F, 0.20944F, 0.0F));
        PartDefinition taper = bend.addOrReplaceChild("taper", CubeListBuilder.create()
                .texOffs(30, 12).addBox(-1.0F, -0.9F, -0.4F, 2.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.3F, 3.35F, 0.0F, 0.24435F, 0.0F));
        PartDefinition spark = taper.addOrReplaceChild("spark", CubeListBuilder.create()
                .texOffs(42, 12).addBox(-0.5F, -0.5F, -0.25F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.35F, 3.25F, 0.0F, 0.15708F, 0.0F));
        PartDefinition leftEye = head.addOrReplaceChild("leftEye", CubeListBuilder.create()
                .texOffs(50, 12).addBox(-1.1F, -1.25F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(2.0F, -1.05F, -2.65F));
        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(58, 12).addBox(-0.4F, -0.8F, -1.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(2.0F, 0.0F, -2.45F, 0.0F, -0.41888F, 0.2618F));
        PartDefinition leftArmFoot = leftArm.addOrReplaceChild("leftArmFoot", CubeListBuilder.create()
                .texOffs(68, 12).addBox(-0.45F, 0.08F, -1.0F, 2.0F, 1.0F, 2.0F)
                .texOffs(76, 12).addBox(0.7F, 0.14F, -1.55F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(2.0F, 0.45F, 0.0F, 0.0F, 0.80285F, -0.2618F));
        PartDefinition leftLeg = body.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(84, 12).addBox(-0.4F, -0.8F, -1.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(2.0F, 0.0F, 3.0F, 0.0F, 0.47124F, 0.2618F));
        PartDefinition leftLegFoot = leftLeg.addOrReplaceChild("leftLegFoot", CubeListBuilder.create()
                .texOffs(94, 12).addBox(-0.45F, 0.08F, -1.0F, 2.0F, 1.0F, 2.0F)
                .texOffs(102, 12).addBox(0.7F, 0.14F, -1.55F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(2.0F, 0.45F, 0.0F, 0.0F, -0.83776F, -0.2618F));
        PartDefinition rightEye = head.addOrReplaceChild("rightEye", CubeListBuilder.create()
                .texOffs(110, 12).addBox(-1.1F, -1.25F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(-2.0F, -1.05F, -2.65F));
        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(118, 12).addBox(-2.6F, -0.8F, -1.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-2.0F, 0.0F, -2.45F, 0.0F, 0.41888F, -0.2618F));
        PartDefinition rightArmFoot = rightArm.addOrReplaceChild("rightArmFoot", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-1.55F, 0.08F, -1.0F, 2.0F, 1.0F, 2.0F)
                .texOffs(8, 19).addBox(-1.7F, 0.14F, -1.55F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(-2.0F, 0.45F, 0.0F, 0.0F, -0.80285F, 0.2618F));
        PartDefinition rightLeg = body.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(16, 19).addBox(-2.6F, -0.8F, -1.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-2.0F, 0.0F, 3.0F, 0.0F, -0.47124F, -0.2618F));
        PartDefinition rightLegFoot = rightLeg.addOrReplaceChild("rightLegFoot", CubeListBuilder.create()
                .texOffs(26, 19).addBox(-1.55F, 0.08F, -1.0F, 2.0F, 1.0F, 2.0F)
                .texOffs(34, 19).addBox(-1.7F, 0.14F, -1.55F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(-2.0F, 0.45F, 0.0F, 0.0F, 0.83776F, 0.2618F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
