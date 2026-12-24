package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class RavenModel extends EntityModel<LivingEntityRenderState> {
    public RavenModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-2F, -2F, -3F, 4F, 4F, 6F),
            PartPose.offsetAndRotation(0F, 19.4F, 0F, -0.4887F, 0F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(20, 0).addBox(-2F, -3F, -2.5F, 4F, 4F, 4F, new CubeDeformation(-0.12F))
            .texOffs(36, 0).addBox(-1F, -1.7F, -5F, 2F, 1F, 3F)
            .texOffs(46, 0).addBox(-0.5F, -1.52F, -5.3F, 1F, 1F, 1F, new CubeDeformation(-0.06F)),
            PartPose.offsetAndRotation(0F, -1.35F, -2.25F, 0.4887F, 0F, 0F));
        PartDefinition bill = head.addOrReplaceChild("bill", CubeListBuilder.create()
            .texOffs(50, 0).addBox(-1F, 0F, -2.8F, 2F, 1F, 3F, new CubeDeformation(-0.13F)),
            PartPose.offsetAndRotation(0F, -0.7F, -2.3F, 0F, 0F, 0F));
        PartDefinition ruff = body.addOrReplaceChild("ruff", CubeListBuilder.create()
            .texOffs(0, 11).addBox(-1.5F, -1F, -1F, 3F, 3F, 2F),
            PartPose.offsetAndRotation(0F, 0F, -2.55F, -0.4014F, 0F, 0F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(12, 11).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F)
            .texOffs(26, 11).addBox(-0.5F, -0.61F, 1.6F, 1F, 1F, 3F),
            PartPose.offsetAndRotation(0F, -0.75F, 2.25F, 0.1047F, 0F, 0F));
        PartDefinition left_foot = root.addOrReplaceChild("left_foot", CubeListBuilder.create()
            .texOffs(36, 11).addBox(-0.5F, -1F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.17F))
            .texOffs(42, 11).addBox(-0.5F, 2F, -1.8F, 1F, 1F, 3F),
            PartPose.offsetAndRotation(1F, 21F, 0F, 0F, 0F, 0F));
        PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create(),
            PartPose.offsetAndRotation(2F, -0.75F, -1.85F, 0F, 0F, 0F));
        PartDefinition left_arm = left_wing.addOrReplaceChild("left_arm", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.0873F, 0F));
        PartDefinition left_fan = left_arm.addOrReplaceChild("left_fan", CubeListBuilder.create()
            .texOffs(0, 20).addBox(-0.28F, -1.35F, -0.5F, 1F, 4F, 6F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition left_tips = left_fan.addOrReplaceChild("left_tips", CubeListBuilder.create()
            .texOffs(16, 20).addBox(-0.5F, -1.18F, -0.5F, 1F, 3F, 4F, new CubeDeformation(-0.04F)),
            PartPose.offsetAndRotation(0.16F, 0F, 4F, 0F, -0.1396F, 0F));
        PartDefinition right_foot = root.addOrReplaceChild("right_foot", CubeListBuilder.create()
            .texOffs(36, 11).addBox(-0.5F, -1F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.17F))
            .texOffs(42, 11).addBox(-0.5F, 2F, -1.8F, 1F, 1F, 3F),
            PartPose.offsetAndRotation(-1F, 21F, 0F, 0F, 0F, 0F));
        PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create(),
            PartPose.offsetAndRotation(-2F, -0.75F, -1.85F, 0F, 0F, 0F));
        PartDefinition right_arm = right_wing.addOrReplaceChild("right_arm", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.0873F, 0F));
        PartDefinition right_fan = right_arm.addOrReplaceChild("right_fan", CubeListBuilder.create()
            .texOffs(0, 20).addBox(-0.72F, -1.35F, -0.5F, 1F, 4F, 6F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition right_tips = right_fan.addOrReplaceChild("right_tips", CubeListBuilder.create()
            .texOffs(16, 20).addBox(-0.5F, -1.18F, -0.5F, 1F, 3F, 4F, new CubeDeformation(-0.04F)),
            PartPose.offsetAndRotation(-0.16F, 0F, 4F, 0F, 0.1396F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
