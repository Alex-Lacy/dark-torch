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

public class StargazersGlassModel extends EntityModel<LivingEntityRenderState> {
    public StargazersGlassModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition stand = root.addOrReplaceChild("stand", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2F, -1F, -2F, 4F, 2F, 4F),
                PartPose.offset(0F, 11.15F, 0F));

        PartDefinition yoke = stand.addOrReplaceChild("yoke", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-1F, 0F, -1F, 2F, 3F, 2F)
                .texOffs(24, 0).addBox(-4F, -1F, -1F, 8F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -2.75F, 0F, 0F, 1.11701F, 0F));

        PartDefinition barrel = yoke.addOrReplaceChild("barrel", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-2.5F, -2.5F, -3F, 5F, 5F, 7F)
                .texOffs(68, 0).addBox(-3F, -3F, -3.5F, 6F, 6F, 1F)
                .texOffs(82, 0).addBox(-2F, -2F, 4F, 4F, 4F, 2F)
                .texOffs(94, 0).addBox(-1.5F, -1.5F, 6F, 3F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.593412F, 0F, 0F));

        PartDefinition drawtube = barrel.addOrReplaceChild("drawtube", CubeListBuilder.create()
                .texOffs(102, 0).addBox(-2F, -2F, -7F, 4F, 4F, 6F)
                .texOffs(0, 12).addBox(-3F, -3F, -7.5F, 6F, 6F, 2F)
                .texOffs(16, 12).addBox(-4F, -4F, -9F, 8F, 8F, 2F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition iris = drawtube.addOrReplaceChild("iris", CubeListBuilder.create()
                .texOffs(36, 12).addBox(-3.5F, -3.5F, -8.8F, 7F, 7F, 1F, new CubeDeformation(-0.08F)),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition thigh0 = stand.addOrReplaceChild("thigh0", CubeListBuilder.create()
                .texOffs(52, 12).addBox(-1F, 0F, 0.6F, 2F, 7F, 2F, new CubeDeformation(-0.03F))
                .texOffs(60, 12).addBox(-1.5F, 5.8F, 0.1F, 3F, 2F, 3F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.558505F, 0F, 0F));

        PartDefinition shin0 = thigh0.addOrReplaceChild("shin0", CubeListBuilder.create()
                .texOffs(72, 12).addBox(-0.5F, 0F, -0.5F, 1F, 7F, 1F)
                .texOffs(76, 12).addBox(-1F, 6F, -1F, 2F, 2F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, 7F, 1.6F, -0.349066F, 0F, 0F));

        PartDefinition thigh1 = stand.addOrReplaceChild("thigh1", CubeListBuilder.create()
                .texOffs(84, 12).addBox(-1F, 0F, 0.6F, 2F, 7F, 2F, new CubeDeformation(-0.03F))
                .texOffs(92, 12).addBox(-1.5F, 5.8F, 0.1F, 3F, 2F, 3F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.558505F, 2.0944F, 0F));

        PartDefinition shin1 = thigh1.addOrReplaceChild("shin1", CubeListBuilder.create()
                .texOffs(104, 12).addBox(-0.5F, 0F, -0.5F, 1F, 7F, 1F)
                .texOffs(108, 12).addBox(-1F, 6F, -1F, 2F, 2F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, 7F, 1.6F, -0.349066F, 0F, 0F));

        PartDefinition thigh2 = stand.addOrReplaceChild("thigh2", CubeListBuilder.create()
                .texOffs(116, 12).addBox(-1F, 0F, 0.6F, 2F, 7F, 2F, new CubeDeformation(-0.03F))
                .texOffs(0, 22).addBox(-1.5F, 5.8F, 0.1F, 3F, 2F, 3F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.558505F, -2.0944F, 0F));

        PartDefinition shin2 = thigh2.addOrReplaceChild("shin2", CubeListBuilder.create()
                .texOffs(12, 22).addBox(-0.5F, 0F, -0.5F, 1F, 7F, 1F)
                .texOffs(16, 22).addBox(-1F, 6F, -1F, 2F, 2F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, 7F, 1.6F, -0.349066F, 0F, 0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
