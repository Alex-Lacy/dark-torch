package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class FatKineModel extends EntityModel<LivingEntityRenderState> {
    public FatKineModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10.0F, -10.0F, -14.0F, 20.0F, 19.0F, 28.0F)
                .texOffs(144, 0).addBox(-8.0F, -12.0F, -12.0F, 16.0F, 3.0F, 24.0F)
                .texOffs(144, 27).addBox(-8.0F, 7.8F, -11.0F, 16.0F, 3.0F, 22.0F)
                .texOffs(0, 47).addBox(-9.0F, -8.0F, 13.0F, 18.0F, 16.0F, 4.0F)
                .texOffs(0, 47).addBox(-9.0F, -8.0F, -17.0F, 18.0F, 16.0F, 4.0F)
                .texOffs(220, 27).addBox(-5.0F, 9.0F, 5.0F, 10.0F, 4.0F, 7.0F),
            PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(96, 35).addBox(-6.0F, -6.0F, -10.0F, 12.0F, 12.0F, 11.0F)
                .texOffs(44, 47).addBox(-5.0F, -7.0F, -9.0F, 10.0F, 2.0F, 7.0F)
                .texOffs(220, 38).addBox(-5.0F, 0.3F, -14.0F, 10.0F, 6.0F, 5.0F)
                .texOffs(142, 52).addBox(-4.0F, 5.0F, -12.2F, 8.0F, 2.0F, 5.0F),
            PartPose.offsetAndRotation(0.0F, -4.0F, -15.0F, 0.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("earLeft", CubeListBuilder.create()
                .texOffs(168, 52).addBox(0.0F, -1.0F, -1.5F, 5.0F, 3.0F, 3.0F),
            PartPose.offsetAndRotation(5.0F, -3.0F, -5.0F, 0.0F, 0.0F, 0.2443F));

        head.addOrReplaceChild("hornLeft", CubeListBuilder.create()
                .texOffs(184, 52).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(4.0F, -5.0F, -4.0F, 0.0F, 0.0F, 0.4189F));

        body.addOrReplaceChild("flankLeft", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-1.0F, -7.0F, -11.0F, 2.0F, 13.0F, 22.0F),
            PartPose.offsetAndRotation(10.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("foreLeft", CubeListBuilder.create()
                .texOffs(232, 0).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(78, 47).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 5.0F, 4.0F)
                .texOffs(236, 49).addBox(-2.5F, 9.0F, -2.75F, 5.0F, 3.0F, 5.0F),
            PartPose.offsetAndRotation(6.0F, 6.0F, -10.0F, 0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("hindLeft", CubeListBuilder.create()
                .texOffs(232, 0).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(78, 47).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 5.0F, 4.0F)
                .texOffs(236, 49).addBox(-2.5F, 9.0F, -2.75F, 5.0F, 3.0F, 5.0F),
            PartPose.offsetAndRotation(6.0F, 6.0F, 11.0F, 0.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("earRight", CubeListBuilder.create()
                .texOffs(168, 52).addBox(-5.0F, -1.0F, -1.5F, 5.0F, 3.0F, 3.0F),
            PartPose.offsetAndRotation(-5.0F, -3.0F, -5.0F, 0.0F, 0.0F, -0.2443F));

        head.addOrReplaceChild("hornRight", CubeListBuilder.create()
                .texOffs(184, 52).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(-4.0F, -5.0F, -4.0F, 0.0F, 0.0F, -0.4189F));

        body.addOrReplaceChild("flankRight", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-1.0F, -7.0F, -11.0F, 2.0F, 13.0F, 22.0F),
            PartPose.offsetAndRotation(-10.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("foreRight", CubeListBuilder.create()
                .texOffs(232, 0).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(78, 47).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 5.0F, 4.0F)
                .texOffs(236, 49).addBox(-2.5F, 9.0F, -2.75F, 5.0F, 3.0F, 5.0F),
            PartPose.offsetAndRotation(-6.0F, 6.0F, -10.0F, 0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("hindRight", CubeListBuilder.create()
                .texOffs(232, 0).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(78, 47).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 5.0F, 4.0F)
                .texOffs(236, 49).addBox(-2.5F, 9.0F, -2.75F, 5.0F, 3.0F, 5.0F),
            PartPose.offsetAndRotation(-6.0F, 6.0F, 11.0F, 0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(224, 0).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 14.0F, 2.0F)
                .texOffs(220, 49).addBox(-2.0F, 13.0F, -1.5F, 4.0F, 5.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, -6.0F, 17.0F, 0.2094F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
