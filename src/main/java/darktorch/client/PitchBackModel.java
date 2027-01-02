package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PitchBackModel extends EntityModel<LivingEntityRenderState> {
    public PitchBackModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition mass = root.addOrReplaceChild("mass",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-12.5F, -14F, -7.5F, 25F, 16F, 15F)
                        .texOffs(134, 0).addBox(-14.5F, -11.25F, -9F, 29F, 13F, 16F)
                        .texOffs(42, 31).addBox(-10F, -8.4F, -10F, 20F, 10F, 16F),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        mass.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(168, 31).addBox(-6.5F, -9F, -6F, 13F, 11F, 12F)
                        .texOffs(0, 59).addBox(-8.5F, -7F, -7.5F, 17F, 5F, 15F)
                        .texOffs(42, 93).addBox(-6.85F, -6F, -8.8F, 2F, 2F, 2F)
                        .texOffs(42, 93).addBox(-9.6F, -5.6F, 0F, 2F, 2F, 2F)
                        .texOffs(42, 93).addBox(4.85F, -6F, -8.8F, 2F, 2F, 2F)
                        .texOffs(42, 93).addBox(7.6F, -5.6F, 0F, 2F, 2F, 2F)
                        .texOffs(154, 79).addBox(-2F, -6F, -9F, 4F, 6F, 2F)
                        .texOffs(50, 93).addBox(-1F, -5F, -9.5F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -13F, 0F, 0F, 0F, 0F));
        PartDefinition shoulder_left = mass.addOrReplaceChild("shoulder_left",
                CubeListBuilder.create()
                        .texOffs(80, 0).addBox(-4.5F, -3F, -7.6F, 11F, 15F, 16F)
                        .texOffs(0, 31).addBox(0F, 0.3F, -6.5F, 8F, 15F, 13F)
                        .texOffs(116, 59).addBox(-3.5F, -4.75F, -5.8F, 9F, 4F, 12F)
                        .texOffs(70, 79).addBox(-2.72F, -1F, -9.25F, 9F, 8F, 4F),
                PartPose.offsetAndRotation(12F, -14F, 0F, 0F, 0F, 0F));
        shoulder_left.addOrReplaceChild("nail_left",
                CubeListBuilder.create()
                        .texOffs(106, 79).addBox(-1F, -6F, -1F, 2F, 9F, 2F)
                        .texOffs(200, 79).addBox(-2F, -7F, -2F, 4F, 2F, 4F),
                PartPose.offsetAndRotation(3.15F, -1F, -4F, 0.331613F, 0F, 0.418879F));
        shoulder_left.addOrReplaceChild("rope_left_0",
                CubeListBuilder.create()
                        .texOffs(222, 59).addBox(-1.5F, 0F, -1F, 3F, 12F, 2F)
                        .texOffs(216, 79).addBox(-0.22F, 11F, -0.36F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(6F, 1F, -7.1F, 0F, 0F, 0F));
        shoulder_left.addOrReplaceChild("rope_left_1",
                CubeListBuilder.create()
                        .texOffs(114, 79).addBox(-2.5F, 0F, -1F, 5F, 9F, 2F)
                        .texOffs(220, 79).addBox(-1.22F, 8F, -0.36F, 3F, 4F, 1F),
                PartPose.offsetAndRotation(2F, 0F, -9F, 0F, 0F, 0F));
        shoulder_left.addOrReplaceChild("rope_left_2",
                CubeListBuilder.create()
                        .texOffs(200, 59).addBox(-1F, 0F, -1F, 2F, 13F, 2F)
                        .texOffs(216, 79).addBox(-0.22F, 12F, -0.36F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(-1F, 3.2F, -9.4F, 0F, 0F, 0F));
        shoulder_left.addOrReplaceChild("rope_left_3",
                CubeListBuilder.create()
                        .texOffs(158, 59).addBox(-1.5F, 0F, -1F, 3F, 14F, 2F)
                        .texOffs(216, 79).addBox(-0.22F, 13F, -0.36F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(6.45F, 2F, 3F, 0F, 0F, 0F));
        shoulder_left.addOrReplaceChild("rope_left_4",
                CubeListBuilder.create()
                        .texOffs(208, 59).addBox(-2.5F, 0F, -1F, 5F, 13F, 2F)
                        .texOffs(220, 79).addBox(-1.22F, 12F, -0.36F, 3F, 4F, 1F),
                PartPose.offsetAndRotation(2F, -1.2F, 8F, 0F, 0F, 0F));
        PartDefinition shoulder_right = mass.addOrReplaceChild("shoulder_right",
                CubeListBuilder.create()
                        .texOffs(80, 0).addBox(-6.5F, -3F, -7.6F, 11F, 15F, 16F)
                        .texOffs(0, 31).addBox(-8F, 0.3F, -6.5F, 8F, 15F, 13F)
                        .texOffs(116, 59).addBox(-5.5F, -4.75F, -5.8F, 9F, 4F, 12F)
                        .texOffs(70, 79).addBox(-6.28F, -1F, -9.25F, 9F, 8F, 4F),
                PartPose.offsetAndRotation(-12F, -14F, 0F, 0F, 0F, 0F));
        shoulder_right.addOrReplaceChild("nail_right",
                CubeListBuilder.create()
                        .texOffs(106, 79).addBox(-1F, -6F, -1F, 2F, 9F, 2F)
                        .texOffs(200, 79).addBox(-2F, -7F, -2F, 4F, 2F, 4F),
                PartPose.offsetAndRotation(-3.15F, -1F, -4F, 0.331613F, 0F, -0.418879F));
        shoulder_right.addOrReplaceChild("rope_right_0",
                CubeListBuilder.create()
                        .texOffs(222, 59).addBox(-1.5F, 0F, -1F, 3F, 12F, 2F)
                        .texOffs(216, 79).addBox(-0.78F, 11F, -0.36F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(-6F, 1F, -7.1F, 0F, 0F, 0F));
        shoulder_right.addOrReplaceChild("rope_right_1",
                CubeListBuilder.create()
                        .texOffs(114, 79).addBox(-2.5F, 0F, -1F, 5F, 9F, 2F)
                        .texOffs(220, 79).addBox(-1.78F, 8F, -0.36F, 3F, 4F, 1F),
                PartPose.offsetAndRotation(-2F, 0F, -9F, 0F, 0F, 0F));
        shoulder_right.addOrReplaceChild("rope_right_2",
                CubeListBuilder.create()
                        .texOffs(200, 59).addBox(-1F, 0F, -1F, 2F, 13F, 2F)
                        .texOffs(216, 79).addBox(-0.78F, 12F, -0.36F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(1F, 3.2F, -9.4F, 0F, 0F, 0F));
        shoulder_right.addOrReplaceChild("rope_right_3",
                CubeListBuilder.create()
                        .texOffs(158, 59).addBox(-1.5F, 0F, -1F, 3F, 14F, 2F)
                        .texOffs(216, 79).addBox(-0.78F, 13F, -0.36F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(-6.45F, 2F, 3F, 0F, 0F, 0F));
        shoulder_right.addOrReplaceChild("rope_right_4",
                CubeListBuilder.create()
                        .texOffs(208, 59).addBox(-2.5F, 0F, -1F, 5F, 13F, 2F)
                        .texOffs(220, 79).addBox(-1.78F, 12F, -0.36F, 3F, 4F, 1F),
                PartPose.offsetAndRotation(-2F, -1.2F, 8F, 0F, 0F, 0F));
        PartDefinition head = mass.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(114, 31).addBox(-7F, -12F, -6.5F, 14F, 13F, 13F)
                        .texOffs(64, 59).addBox(-8F, -10F, -4.4F, 16F, 10F, 10F)
                        .texOffs(168, 59).addBox(-6F, -9.7F, -8F, 12F, 12F, 4F)
                        .texOffs(0, 79).addBox(-5.5F, -13F, -5.5F, 11F, 3F, 11F),
                PartPose.offsetAndRotation(0F, -20F, -2F, 0.837758F, 0F, 0F));
        head.addOrReplaceChild("diadem",
                CubeListBuilder.create()
                        .texOffs(0, 93).addBox(-7.5F, -2F, -6.9F, 15F, 3F, 2F)
                        .texOffs(44, 79).addBox(-7.9F, -2.1F, -5.3F, 2F, 3F, 11F)
                        .texOffs(182, 79).addBox(-8F, -5F, 0.5F, 2F, 4F, 3F)
                        .texOffs(192, 79).addBox(-7F, -6F, -6.8F, 2F, 5F, 2F)
                        .texOffs(44, 79).addBox(5.9F, -2.1F, -5.3F, 2F, 3F, 11F)
                        .texOffs(182, 79).addBox(6F, -5F, 0.5F, 2F, 4F, 3F)
                        .texOffs(192, 79).addBox(5F, -6F, -6.8F, 2F, 5F, 2F)
                        .texOffs(34, 93).addBox(-4F, -4F, -7F, 2F, 3F, 2F)
                        .texOffs(166, 79).addBox(-0.5F, -7F, -7F, 3F, 6F, 2F)
                        .texOffs(56, 93).addBox(0.5F, -4F, -7.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -10F, 0F, 0.10472F, 0F, -0.15708F));
        head.addOrReplaceChild("veil_0",
                CubeListBuilder.create()
                        .texOffs(138, 79).addBox(-1.5F, 0F, -1F, 3F, 8F, 2F)
                        .texOffs(176, 79).addBox(-0.05F, 6F, -1.18F, 1F, 6F, 2F),
                PartPose.offsetAndRotation(-5F, -4F, -7.9F, -0.837758F, 0F, 0F));
        head.addOrReplaceChild("veil_1",
                CubeListBuilder.create()
                        .texOffs(128, 79).addBox(-1.5F, 0F, -1.1F, 3F, 9F, 2F)
                        .texOffs(148, 79).addBox(-0.05F, 6F, -1.28F, 1F, 7F, 2F),
                PartPose.offsetAndRotation(-2F, -4F, -7.9F, -0.837758F, 0F, 0F));
        head.addOrReplaceChild("veil_2",
                CubeListBuilder.create()
                        .texOffs(96, 79).addBox(-1.5F, 0F, -1.2F, 3F, 10F, 2F)
                        .texOffs(176, 79).addBox(-0.05F, 6F, -1.38F, 1F, 6F, 2F),
                PartPose.offsetAndRotation(1F, -4F, -7.9F, -0.837758F, 0F, 0F));
        head.addOrReplaceChild("veil_3",
                CubeListBuilder.create()
                        .texOffs(138, 79).addBox(-1.5F, 0F, -1.3F, 3F, 8F, 2F)
                        .texOffs(148, 79).addBox(-0.05F, 6F, -1.48F, 1F, 7F, 2F),
                PartPose.offsetAndRotation(4F, -4F, -7.9F, -0.837758F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
