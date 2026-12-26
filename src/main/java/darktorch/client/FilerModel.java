package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class FilerModel extends EntityModel<LivingEntityRenderState> {
    public FilerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(22, 0).addBox(-3F, -4F, -2F, 6F, 4F, 5F)
                .texOffs(44, 0).addBox(-2F, -5F, -1.8F, 4F, 2F, 4F),
                PartPose.offset(0F, 21F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -5F, -2.5F, 6F, 5F, 5F)
                .texOffs(0, 16).addBox(-2F, -6F, -1.5F, 4F, 2F, 3F),
                PartPose.offset(0F, -4.07F, 0F));
        PartDefinition tag = head.addOrReplaceChild("tag", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-3F, -1F, -1F, 6F, 5F, 1F)
                .texOffs(26, 21).addBox(-0.5F, -1.2F, -1.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -4F, -2.57F, 0F, 0F, 0.07F));
        PartDefinition curl = tag.addOrReplaceChild("curl", CubeListBuilder.create()
                .texOffs(8, 21).addBox(-2F, 0F, -0.5F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 4F, -0.5F, -0.3F, 0F, 0F));
        PartDefinition pinchRight = head.addOrReplaceChild("pinchRight", CubeListBuilder.create()
                .texOffs(14, 16).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-2F, -4F, 0F, 0F, 0F, -0.37F));
        PartDefinition armRight = body.addOrReplaceChild("armRight", CubeListBuilder.create()
                .texOffs(14, 10).addBox(-1F, 0F, -1F, 2F, 4F, 2F)
                .texOffs(22, 16).addBox(-1.5F, 3F, -1.5F, 3F, 2F, 3F)
                .texOffs(18, 21).addBox(-0.5F, 4F, -2F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-3.85F, -3F, -0.2F, 0F, 0F, 0.14F));
        PartDefinition footRight = body.addOrReplaceChild("footRight", CubeListBuilder.create()
                .texOffs(54, 16).addBox(-1F, 0F, -1F, 2F, 2F, 2F)
                .texOffs(22, 10).addBox(-1.5F, 1F, -2.5F, 3F, 2F, 4F),
                PartPose.offset(-1.55F, -0.05F, 0.05F));
        PartDefinition pinchLeft = head.addOrReplaceChild("pinchLeft", CubeListBuilder.create()
                .texOffs(34, 16).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(2F, -4F, 0F, 0F, 0F, 0.37F));
        PartDefinition armLeft = body.addOrReplaceChild("armLeft", CubeListBuilder.create()
                .texOffs(36, 10).addBox(-1F, 0F, -1F, 2F, 4F, 2F)
                .texOffs(42, 16).addBox(-1.5F, 3F, -1.5F, 3F, 2F, 3F)
                .texOffs(22, 21).addBox(-0.5F, 4F, -2F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(3.85F, -3F, -0.2F, 0F, 0F, -0.14F));
        PartDefinition footLeft = body.addOrReplaceChild("footLeft", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-1F, 0F, -1F, 2F, 2F, 2F)
                .texOffs(44, 10).addBox(-1.5F, 1F, -2.5F, 3F, 2F, 4F),
                PartPose.offset(1.55F, -0.05F, 0.05F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
