package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BrambleHuskModel extends EntityModel<LivingEntityRenderState> {
    public BrambleHuskModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("hat", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(16, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        head.addOrReplaceChild("runner", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-4.6F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F)
                .texOffs(12, 48).addBox(-3.0F, -2.35F, -0.43F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(3.8F, -6.0F, -4.1F, 0.0F, 0.0F, -0.18F));
        head.addOrReplaceChild("cane", CubeListBuilder.create()
                .texOffs(16, 48).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F)
                .texOffs(12, 48).addBox(-1.28F, -4.8F, -0.41F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(3.7F, -5.6F, -3.8F, 0.0F, 0.0F, 0.44F));
        head.addOrReplaceChild("sprig", CubeListBuilder.create()
                .texOffs(20, 48).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F)
                .texOffs(24, 48).addBox(-1.0F, 2.7F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(4.5F, -7.2F, -3.95F, 0.0F, 0.0F, -0.44F));
        body.addOrReplaceChild("burr", CubeListBuilder.create()
                .texOffs(16, 48).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F)
                .texOffs(12, 48).addBox(0.23F, -3.0F, -0.42F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 5.0F, 1.9F, -0.9F, 0.0F, -0.45F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
