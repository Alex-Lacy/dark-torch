package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class CarpsTailModel extends EntityModel<LivingEntityRenderState> {
    public CarpsTailModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition hips = mesh.getRoot().addOrReplaceChild("hips", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4, 0.2F, -2, 8, 4, 4)
            .texOffs(0, 10).addBox(-4, -1, -2, 8, 3, 4, new CubeDeformation(0.14F, 0, 0.14F)),
            PartPose.offset(0, 12, 0));

        hips.addOrReplaceChild("dorsal", CubeListBuilder.create()
            .texOffs(26, 10).addBox(-0.5F, 0, -1, 1, 5, 4, new CubeDeformation(-0.2F, 0, 0)),
            PartPose.offsetAndRotation(0, 0, 1.6F, 0.3F, 0, 0));
        hips.addOrReplaceChild("left_fin", CubeListBuilder.create()
            .texOffs(38, 10).addBox(-1, 0, -0.5F, 3, 6, 1),
            PartPose.offsetAndRotation(3.1F, 1.5F, -0.8F, 0.56F, 0.08F, -0.72F));
        hips.addOrReplaceChild("right_fin", CubeListBuilder.create()
            .texOffs(48, 10).addBox(-2, 0, -0.5F, 3, 6, 1),
            PartPose.offsetAndRotation(-3.1F, 1.5F, -0.8F, 0.56F, -0.08F, 0.72F));

        PartDefinition tail1 = hips.addOrReplaceChild("tail1", CubeListBuilder.create()
            .texOffs(26, 0).addBox(-3.5F, -0.7F, -2, 7, 5, 4, new CubeDeformation(0, 0, -0.23F)),
            PartPose.offset(0, 3.4F, 0));
        PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
            .texOffs(50, 0).addBox(-2.5F, -0.8F, -1.5F, 5, 5, 3),
            PartPose.offset(0, 3.6F, 0));
        PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
            .texOffs(68, 0).addBox(-1.5F, -0.7F, -1, 3, 4, 2),
            PartPose.offset(0, 3.5F, 0));

        PartDefinition fluke = tail3.addOrReplaceChild("fluke", CubeListBuilder.create()
            .texOffs(80, 0).addBox(-2, -0.6F, -1, 4, 2, 2, new CubeDeformation(0, 0, -0.24F))
            .texOffs(0, 22).addBox(-12, 0, -0.5F, 12, 10, 1, new CubeDeformation(0, 0, -0.21F))
            .texOffs(26, 22).addBox(0, 0, -0.5F, 12, 10, 1, new CubeDeformation(0, 0, -0.21F)),
            PartPose.offset(0, 2.6F, 0));
        // Raised leading rays give the web a ridge on both faces.
        fluke.addOrReplaceChild("left_ray", CubeListBuilder.create()
            .texOffs(52, 22).addBox(-0.5F, 0, -0.5F, 1, 10, 1),
            PartPose.offsetAndRotation(1.4F, 0.4F, 0, 0, 0, -0.95F));
        fluke.addOrReplaceChild("right_ray", CubeListBuilder.create()
            .texOffs(52, 22).addBox(-0.5F, 0, -0.5F, 1, 10, 1),
            PartPose.offsetAndRotation(-1.4F, 0.4F, 0, 0, 0, 0.95F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
