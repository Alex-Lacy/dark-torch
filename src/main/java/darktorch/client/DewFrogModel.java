package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class DewFrogModel extends EntityModel<LivingEntityRenderState> {
    public DewFrogModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -2F, -2F, 5F, 4F, 6F)
                .texOffs(22, 0).addBox(-2F, -0.6F, -2.2F, 4F, 3F, 5F),
                PartPose.offset(0F, 21F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-3F, -2F, -3F, 6F, 3F, 4F),
                PartPose.offset(0F, -1F, -1F));
        body.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-2.5F, 0F, -2.86F, 5F, 1F, 2F),
                PartPose.offset(0F, -0.1F, -1.3F));
        body.addOrReplaceChild("throat", CubeListBuilder.create()
                .texOffs(14, 10).addBox(-1.5F, -1F, -2F, 3F, 2F, 2F),
                PartPose.offset(0F, 0.8F, -2.08F));
        head.addOrReplaceChild("leftEye", CubeListBuilder.create()
                .texOffs(24, 10).addBox(-1F, -1.6F, -1F, 2F, 2F, 2F),
                PartPose.offset(2.12F, -2F, -1.5F));
        body.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(32, 10).addBox(-1F, -1F, -2F, 2F, 3F, 4F)
                .texOffs(44, 10).addBox(-1F, 2F, -2.6F, 2F, 1F, 3F),
                PartPose.offset(2.52F, 0F, 2.24F));
        body.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(54, 10).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F)
                .texOffs(0, 17).addBox(-1F, 1.9F, -1.7F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(2.35F, 0F, -1F, 0F, 0F, -0.22F));
        head.addOrReplaceChild("rightEye", CubeListBuilder.create()
                .texOffs(24, 10).addBox(-1F, -1.6F, -1F, 2F, 2F, 2F),
                PartPose.offset(-2.12F, -2F, -1.5F));
        body.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(32, 10).addBox(-1F, -1F, -2F, 2F, 3F, 4F)
                .texOffs(44, 10).addBox(-1F, 2F, -2.6F, 2F, 1F, 3F),
                PartPose.offset(-2.52F, 0F, 2.24F));
        body.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(54, 10).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F)
                .texOffs(0, 17).addBox(-1F, 1.9F, -1.7F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(-2.35F, 0F, -1F, 0F, 0F, 0.22F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
