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

public class PaleEndermanModel extends EntityModel<LivingEntityRenderState> {
    public PaleEndermanModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, -13.0F, 0.0F));
        head.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(-0.5F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, -14.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 30.0F, 2.0F),
                PartPose.offset(-5.0F, -12.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(8, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 30.0F, 2.0F),
                PartPose.offset(-2.0F, -5.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 30.0F, 2.0F),
                PartPose.offset(5.0F, -12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(24, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 30.0F, 2.0F),
                PartPose.offset(2.0F, -5.0F, 0.0F));
        head.addOrReplaceChild("crescent", CubeListBuilder.create()
                .texOffs(0, 48).addBox(0.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F)
                .texOffs(6, 48).addBox(1.0F, -2.5F, -0.5F, 2.0F, 1.0F, 1.0F)
                .texOffs(6, 48).addBox(1.0F, 1.5F, -0.5F, 2.0F, 1.0F, 1.0F)
                .texOffs(12, 48).addBox(2.0F, -3.5F, -0.5F, 3.0F, 1.0F, 1.0F)
                .texOffs(12, 48).addBox(2.0F, 2.5F, -0.5F, 3.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(4.75F, -8.0F, 0.0F, 0.0F, -0.32F, 0.13F));
        head.addOrReplaceChild("shard", CubeListBuilder.create()
                .texOffs(24, 48).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(6.0F, -3.6F, -1.6F, 0.0F, 0.0F, 0.35F));
        head.addOrReplaceChild("mote", CubeListBuilder.create()
                .texOffs(20, 48).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(8.4F, -1.8F, 0.5F, 0.0F, 0.0F, -0.5F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
