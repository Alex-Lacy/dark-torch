package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LocustModel extends EntityModel<LivingEntityRenderState> {
    public LocustModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-1.5F, -1.5F, -2F, 3F, 3F, 4F),
            PartPose.offset(0F, 20F, 0F));
        body.addOrReplaceChild("abdomen", CubeListBuilder.create()
            .texOffs(0, 8).addBox(-1F, -1F, 0F, 2F, 2F, 4F)
            .texOffs(14, 8).addBox(-0.5F, -0.5F, 4F, 1F, 1F, 2F),
            PartPose.offset(0F, 0F, 1.7F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(16, 0).addBox(-1.5F, -1.3F, -2F, 3F, 3F, 2F)
            .texOffs(26, 0).addBox(-1F, 1.7F, -2F, 2F, 1F, 1F),
            PartPose.offset(0F, 0F, -2F));
        head.addOrReplaceChild("rightHorn", CubeListBuilder.create()
            .texOffs(22, 8).addBox(-0.5F, -0.5F, -2F, 1F, 1F, 2F),
            PartPose.offsetAndRotation(-1F, -1F, -1.6F, -0.5585F, 0.384F, 0F));
        body.addOrReplaceChild("rightWing", CubeListBuilder.create()
            .texOffs(0, 16).addBox(-5F, -0.5F, 0F, 5F, 1F, 7F),
            PartPose.offset(-1.25F, -1.15F, -1F));
        PartDefinition rightHip = body.addOrReplaceChild("rightHip", CubeListBuilder.create()
            .texOffs(0, 26).addBox(-0.5F, -1F, 0F, 1F, 2F, 4F),
            PartPose.offsetAndRotation(-1.65F, 0.6F, 0F, 0.5934F, -0.2793F, 0F));
        rightHip.addOrReplaceChild("rightShin", CubeListBuilder.create()
            .texOffs(12, 25).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
            PartPose.offsetAndRotation(0F, 0F, 3.8F, -1.0472F, 0F, 0.1396F));
        body.addOrReplaceChild("rightFoot", CubeListBuilder.create()
            .texOffs(18, 26).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
            PartPose.offsetAndRotation(-1.25F, 1F, -1.3F, -0.4014F, 0F, 0.4887F));
        head.addOrReplaceChild("leftHorn", CubeListBuilder.create()
            .texOffs(22, 8).addBox(-0.5F, -0.5F, -2F, 1F, 1F, 2F),
            PartPose.offsetAndRotation(1F, -1F, -1.6F, -0.5585F, -0.384F, 0F));
        body.addOrReplaceChild("leftWing", CubeListBuilder.create()
            .texOffs(0, 16).addBox(0F, -0.5F, 0F, 5F, 1F, 7F),
            PartPose.offset(1.25F, -1.15F, -1F));
        PartDefinition leftHip = body.addOrReplaceChild("leftHip", CubeListBuilder.create()
            .texOffs(0, 26).addBox(-0.5F, -1F, 0F, 1F, 2F, 4F),
            PartPose.offsetAndRotation(1.65F, 0.6F, 0F, 0.5934F, 0.2793F, 0F));
        leftHip.addOrReplaceChild("leftShin", CubeListBuilder.create()
            .texOffs(12, 25).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
            PartPose.offsetAndRotation(0F, 0F, 3.8F, -1.0472F, 0F, -0.1396F));
        body.addOrReplaceChild("leftFoot", CubeListBuilder.create()
            .texOffs(18, 26).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
            PartPose.offsetAndRotation(1.25F, 1F, -1.3F, -0.4014F, 0F, -0.4887F));
        return LayerDefinition.create(mesh, 32, 32);
    }
}
