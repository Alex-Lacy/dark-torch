package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class DownMiteModel extends EntityModel<LivingEntityRenderState> {
    public DownMiteModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition flock = root.addOrReplaceChild("flock",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition body = flock.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.5F, -2F, -2.5F, 5F, 4F, 5F)
                        .texOffs(20, 0).addBox(-2F, -2.69F, -2F, 4F, 1F, 4F)
                        .texOffs(36, 0).addBox(-1.5F, -1.45F, -3.1F, 3F, 3F, 1F)
                        .texOffs(44, 0).addBox(-1.5F, -1.36F, 2.25F, 3F, 3F, 1F),
                PartPose.offset(0F, -4F, 0F));
        body.addOrReplaceChild("leftFluff",
                CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-0.2F, -1.61F, -1.5F, 1F, 3F, 3F),
                PartPose.offsetAndRotation(2.4F, 0F, 0F, 0F, 0F, 0.2094F));
        body.addOrReplaceChild("leftEye",
                CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-0.5F, -3F, -0.5F, 1F, 4F, 1F)
                        .texOffs(0, 9).addBox(-1F, -4F, -0.95F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(1.15F, -1.55F, -1.65F, 0F, 0F, 0.1745F));
        flock.addOrReplaceChild("leftFoot",
                CubeListBuilder.create()
                        .texOffs(8, 9).addBox(-0.5F, -0.6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(12, 9).addBox(-0.49F, 1.3F, -1.65F, 1F, 1F, 2F),
                PartPose.offset(1.4F, -2.3F, 0F));
        body.addOrReplaceChild("leftComb",
                CubeListBuilder.create()
                        .texOffs(18, 9).addBox(-0.5F, -0.5F, -2.5F, 1F, 1F, 3F)
                        .texOffs(26, 9).addBox(-0.49F, -0.2F, -3.24F, 1F, 2F, 2F)
                        .texOffs(32, 9).addBox(-0.48F, 1.41F, -3.4F, 1F, 1F, 1F)
                        .texOffs(32, 9).addBox(-0.48F, 1.36F, -2.14F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(2.06F, -0.04F, -1.92F, -0.2443F, -0.1222F, 0F));
        body.addOrReplaceChild("rightFluff",
                CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-0.8F, -1.61F, -1.5F, 1F, 3F, 3F),
                PartPose.offsetAndRotation(-2.4F, 0F, 0F, 0F, 0F, -0.2094F));
        body.addOrReplaceChild("rightEye",
                CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-0.5F, -3F, -0.5F, 1F, 4F, 1F)
                        .texOffs(0, 9).addBox(-1F, -4F, -0.95F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.15F, -1.55F, -1.65F, 0F, 0F, -0.1745F));
        flock.addOrReplaceChild("rightFoot",
                CubeListBuilder.create()
                        .texOffs(8, 9).addBox(-0.5F, -0.6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(12, 9).addBox(-0.49F, 1.3F, -1.65F, 1F, 1F, 2F),
                PartPose.offset(-1.4F, -2.3F, 0F));
        body.addOrReplaceChild("rightComb",
                CubeListBuilder.create()
                        .texOffs(18, 9).addBox(-0.5F, -0.5F, -2.5F, 1F, 1F, 3F)
                        .texOffs(26, 9).addBox(-0.49F, -0.2F, -3.24F, 1F, 2F, 2F)
                        .texOffs(32, 9).addBox(-0.48F, 1.41F, -3.4F, 1F, 1F, 1F)
                        .texOffs(32, 9).addBox(-0.48F, 1.36F, -2.14F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-2.06F, -0.04F, -1.92F, -0.2443F, 0.1222F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
