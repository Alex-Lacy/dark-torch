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

public class SisterOfMercyModel extends EntityModel<LivingEntityRenderState> {
    public SisterOfMercyModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -3.0F, 8.0F, 10.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(76, 0).addBox(-3.0F, -12.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(30, 7).addBox(-3.0F, -10.0F, -4.0F, 6.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(52, 0).addBox(-5.0F, -11.63F, 3.0F, 10.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(52, 11).addBox(-4.0F, -3.63F, 3.0F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 11.0F, 0.0F));

        PartDefinition skirt = root.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 18).addBox(-5.0F, 0.0F, -4.0F, 10.0F, 12.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(38, 18).addBox(0.25F, 12.0F, -3.5F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(38, 18).addBox(-4.25F, 12.0F, -3.5F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 11.0F, 0.0F));

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 40).addBox(-4.0F, -3.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(34, 40).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 7.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(0, 60).addBox(-1.0F, -3.0F, -5.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(76, 40).addBox(4.0F, -3.0F, -5.0F, 1.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(76, 40).addBox(-5.0F, -3.0F, -5.0F, 1.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 0.0F, 0.0F));

        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 66).addBox(-1.0F, -1.0F, -3.0F, 4.0F, 7.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(20, 66).addBox(-1.0F, 2.0F, -8.0F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(42, 66).addBox(-2.5F, 4.0F, -10.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, 2.0F, 0.0F));

        PartDefinition ewer = left_arm.addOrReplaceChild("ewer", CubeListBuilder.create().texOffs(0, 80).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(22, 80).addBox(-1.5F, 2.0F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(36, 80).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(46, 80).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(60, 80).addBox(-3.5F, -6.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(70, 80).addBox(-4.5F, -7.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(78, 80).addBox(1.0F, -5.0F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(88, 80).addBox(3.0F, -4.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, 6.0F, -9.0F));

        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 66).addBox(-3.0F, -1.0F, -3.0F, 4.0F, 7.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(20, 66).addBox(-4.0F, 2.0F, -8.0F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(42, 66).addBox(-0.5F, 4.0F, -10.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, 2.0F, 0.0F));

        PartDefinition halo = root.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(22, 60).addBox(-0.5F, -2.6F, 7.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(-3.561F, -1.978F, 6.891F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(-6.157F, -1.631F, 5.157F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(-7.891F, -1.112F, 2.561F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(22, 60).addBox(-8.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(-7.891F, 0.112F, -3.561F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(-6.157F, 0.631F, -6.157F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(-3.561F, 0.978F, -7.891F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(22, 60).addBox(-0.5F, 0.6F, -8.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(2.561F, 0.978F, -7.891F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(5.157F, 0.631F, -6.157F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(6.891F, 0.112F, -3.561F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(22, 60).addBox(7.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(6.891F, -1.112F, 2.561F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(5.157F, -1.631F, 5.157F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(2.561F, -1.978F, 6.891F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -14.0F, -1.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
