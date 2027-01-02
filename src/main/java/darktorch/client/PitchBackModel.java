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
                        .texOffs(0, 0).addBox(-9F, -23F, -5F, 18F, 26F, 10F)
                        .texOffs(92, 0).addBox(-11.5F, -26F, -5.28F, 23F, 15F, 11F)
                        .texOffs(160, 0).addBox(-10F, -10.25F, -5.4F, 20F, 13F, 11F)
                        .texOffs(158, 77).addBox(-1.5F, -29.1F, 3.35F, 3F, 3F, 4F)
                        .texOffs(158, 77).addBox(-1.18866F, -24.9F, 3.26F, 3F, 3F, 4F)
                        .texOffs(158, 77).addBox(-1.16356F, -20.7F, 3.17F, 3F, 3F, 4F)
                        .texOffs(158, 77).addBox(-1.44779F, -16.5F, 3.08F, 3F, 3F, 4F)
                        .texOffs(172, 77).addBox(-1.28002F, -12.3F, 2.99F, 2F, 3F, 4F)
                        .texOffs(172, 77).addBox(-1.3548F, -8.1F, 2.9F, 2F, 3F, 4F)
                        .texOffs(172, 77).addBox(-1.10338F, -3.9F, 2.81F, 2F, 3F, 4F),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        mass.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(0, 36).addBox(-4.88F, -11F, -5F, 10F, 13F, 10F)
                        .texOffs(68, 59).addBox(-6.5F, -10F, -5.5F, 13F, 4F, 11F)
                        .texOffs(166, 89).addBox(-5F, -9F, 5.1F, 2F, 2F, 1F)
                        .texOffs(122, 89).addBox(-7.12F, -9.2F, -1F, 1F, 2F, 2F)
                        .texOffs(166, 89).addBox(3F, -9F, 5.1F, 2F, 2F, 1F)
                        .texOffs(122, 89).addBox(6.12F, -9.2F, -1F, 1F, 2F, 2F)
                        .texOffs(114, 77).addBox(-2F, -9F, 4.43F, 4F, 6F, 2F)
                        .texOffs(172, 89).addBox(-0.5F, -8F, 6.01F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -24F, 1F, 0.418879F, 0F, 0F));
        PartDefinition shoulder_left = mass.addOrReplaceChild("shoulder_left",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(11F, -26.5F, 0F, 0F, 0F, 0F));
        shoulder_left.addOrReplaceChild("slope_left",
                CubeListBuilder.create()
                        .texOffs(0, 59).addBox(-1.5F, -3F, -4.7F, 15F, 8F, 10F)
                        .texOffs(64, 77).addBox(0F, -1.6F, 2.75F, 10F, 6F, 3F),
                PartPose.offsetAndRotation(-7F, -2F, 0F, 0F, 0F, 0.383972F));
        shoulder_left.addOrReplaceChild("blade_left",
                CubeListBuilder.create()
                        .texOffs(194, 59).addBox(-4.5F, -3F, -1.5F, 9F, 11F, 3F)
                        .texOffs(126, 77).addBox(-3.6F, 5F, -0.95F, 6F, 6F, 2F),
                PartPose.offsetAndRotation(-3F, 3F, 4.8F, 0F, 0F, 0.296706F));
        shoulder_left.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(74, 36).addBox(-4.5F, -2.7F, -5.4F, 9F, 11F, 11F)
                        .texOffs(40, 36).addBox(-3F, 4F, -4.5F, 8F, 14F, 9F)
                        .texOffs(56, 0).addBox(-4.1F, 11F, -4.3F, 9F, 18F, 9F)
                        .texOffs(114, 36).addBox(-6.5F, 15F, -3.05F, 7F, 15F, 7F)
                        .texOffs(142, 36).addBox(-6.38F, 20.3F, -4.68F, 11F, 10F, 10F)
                        .texOffs(116, 59).addBox(0.5F, 17.2F, 3.7F, 4F, 13F, 2F)
                        .texOffs(228, 59).addBox(-5.15F, 19.1F, 4.13F, 5F, 11F, 2F)
                        .texOffs(90, 77).addBox(-3.75F, 23.5F, 4.24F, 7F, 7F, 2F),
                PartPose.offsetAndRotation(4F, 0F, 0F, 0F, 0F, 0F));
        shoulder_left.addOrReplaceChild("nail_left",
                CubeListBuilder.create()
                        .texOffs(22, 77).addBox(-1F, -6F, -1F, 2F, 9F, 2F)
                        .texOffs(230, 77).addBox(-2F, -7F, -2F, 4F, 2F, 4F),
                PartPose.offsetAndRotation(3.15F, -1F, 2F, -0.331613F, 0F, 0.418879F));
        shoulder_left.addOrReplaceChild("rope_left_0",
                CubeListBuilder.create()
                        .texOffs(50, 59).addBox(-1.5F, 0F, -1F, 3F, 15F, 2F)
                        .texOffs(184, 77).addBox(-0.22F, 14F, -0.36F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(6F, 1F, -4.8F, 0F, 0F, 0F));
        shoulder_left.addOrReplaceChild("rope_left_1",
                CubeListBuilder.create()
                        .texOffs(128, 59).addBox(-2.5F, 0F, -1F, 5F, 13F, 2F)
                        .texOffs(188, 77).addBox(-1.22F, 12F, -0.36F, 3F, 6F, 1F),
                PartPose.offsetAndRotation(2.12F, 0F, -5.4F, 0F, 0F, 0F));
        shoulder_left.addOrReplaceChild("rope_left_2",
                CubeListBuilder.create()
                        .texOffs(60, 59).addBox(-1F, 0F, -1F, 2F, 15F, 2F)
                        .texOffs(184, 77).addBox(-0.22F, 14F, -0.36F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(-1F, 3.2F, -5.2F, 0F, 0F, 0F));
        shoulder_left.addOrReplaceChild("rope_left_3",
                CubeListBuilder.create()
                        .texOffs(184, 36).addBox(-1.5F, 0F, -1F, 3F, 18F, 2F)
                        .texOffs(184, 77).addBox(-0.22F, 17F, -0.36F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(6.92F, 2F, 4.2F, 0F, 0F, 0F));
        shoulder_left.addOrReplaceChild("rope_left_4",
                CubeListBuilder.create()
                        .texOffs(236, 36).addBox(-2F, 0F, -1F, 4F, 17F, 2F)
                        .texOffs(196, 77).addBox(-0.72F, 16F, -0.36F, 2F, 6F, 1F),
                PartPose.offsetAndRotation(3F, 0.2F, 5.5F, 0F, 0F, 0F));
        PartDefinition shoulder_right = mass.addOrReplaceChild("shoulder_right",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-11F, -23F, 0F, 0F, 0F, 0F));
        shoulder_right.addOrReplaceChild("slope_right",
                CubeListBuilder.create()
                        .texOffs(0, 59).addBox(-13.5F, -3F, -4.7F, 15F, 8F, 10F)
                        .texOffs(64, 77).addBox(-10F, -1.6F, 2.75F, 10F, 6F, 3F),
                PartPose.offsetAndRotation(7F, -2F, 0F, 0F, 0F, -0.383972F));
        shoulder_right.addOrReplaceChild("blade_right",
                CubeListBuilder.create()
                        .texOffs(194, 59).addBox(-4.5F, -3F, -1.5F, 9F, 11F, 3F)
                        .texOffs(126, 77).addBox(-2.4F, 5F, -0.95F, 6F, 6F, 2F),
                PartPose.offsetAndRotation(3F, 3F, 4.8F, 0F, 0F, -0.296706F));
        shoulder_right.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(74, 36).addBox(-4.5F, -2.7F, -5.4F, 9F, 11F, 11F)
                        .texOffs(40, 36).addBox(-5F, 4F, -4.5F, 8F, 14F, 9F)
                        .texOffs(56, 0).addBox(-4.9F, 11F, -4.3F, 9F, 18F, 9F)
                        .texOffs(114, 36).addBox(-0.5F, 15F, -3.05F, 7F, 15F, 7F)
                        .texOffs(142, 36).addBox(-4.62F, 20.3F, -4.68F, 11F, 10F, 10F)
                        .texOffs(116, 59).addBox(-4.5F, 17.2F, 3.7F, 4F, 13F, 2F)
                        .texOffs(228, 59).addBox(0.15F, 19.1F, 4.13F, 5F, 11F, 2F)
                        .texOffs(90, 77).addBox(-3.25F, 23.5F, 4.24F, 7F, 7F, 2F),
                PartPose.offsetAndRotation(-4F, 0F, 0F, 0F, 0F, 0F));
        shoulder_right.addOrReplaceChild("nail_right",
                CubeListBuilder.create()
                        .texOffs(22, 77).addBox(-1F, -6F, -1F, 2F, 9F, 2F)
                        .texOffs(230, 77).addBox(-2F, -7F, -2F, 4F, 2F, 4F),
                PartPose.offsetAndRotation(-3.15F, -1F, 2F, -0.331613F, 0F, -0.418879F));
        shoulder_right.addOrReplaceChild("rope_right_0",
                CubeListBuilder.create()
                        .texOffs(50, 59).addBox(-1.5F, 0F, -1F, 3F, 15F, 2F)
                        .texOffs(184, 77).addBox(-0.78F, 14F, -0.36F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(-6F, 1F, -4.8F, 0F, 0F, 0F));
        shoulder_right.addOrReplaceChild("rope_right_1",
                CubeListBuilder.create()
                        .texOffs(128, 59).addBox(-2.5F, 0F, -1F, 5F, 13F, 2F)
                        .texOffs(188, 77).addBox(-1.78F, 12F, -0.36F, 3F, 6F, 1F),
                PartPose.offsetAndRotation(-2.12F, 0F, -5.4F, 0F, 0F, 0F));
        shoulder_right.addOrReplaceChild("rope_right_2",
                CubeListBuilder.create()
                        .texOffs(60, 59).addBox(-1F, 0F, -1F, 2F, 15F, 2F)
                        .texOffs(184, 77).addBox(-0.78F, 14F, -0.36F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(1F, 3.2F, -5.2F, 0F, 0F, 0F));
        shoulder_right.addOrReplaceChild("rope_right_3",
                CubeListBuilder.create()
                        .texOffs(184, 36).addBox(-1.5F, 0F, -1F, 3F, 18F, 2F)
                        .texOffs(184, 77).addBox(-0.78F, 17F, -0.36F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(-6.92F, 2F, 4.2F, 0F, 0F, 0F));
        shoulder_right.addOrReplaceChild("rope_right_4",
                CubeListBuilder.create()
                        .texOffs(236, 36).addBox(-2F, 0F, -1F, 4F, 17F, 2F)
                        .texOffs(196, 77).addBox(-1.28F, 16F, -0.36F, 2F, 6F, 1F),
                PartPose.offsetAndRotation(-3F, 0.2F, 5.5F, 0F, 0F, 0F));
        PartDefinition head = mass.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(194, 36).addBox(-6F, -10F, -4.5F, 12F, 11F, 9F)
                        .texOffs(142, 59).addBox(-7F, -8F, -3.15F, 14F, 8F, 7F)
                        .texOffs(30, 77).addBox(-5F, -11F, -3.5F, 10F, 3F, 7F)
                        .texOffs(24, 89).addBox(-5.5F, -8.7F, -5.6F, 11F, 2F, 3F)
                        .texOffs(142, 77).addBox(-1F, -6.9F, -5.88F, 2F, 5F, 3F)
                        .texOffs(128, 89).addBox(-5F, -6.7F, -4.79F, 4F, 3F, 1F)
                        .texOffs(52, 89).addBox(-5.4F, -3.9F, -5.36F, 4F, 3F, 2F)
                        .texOffs(128, 89).addBox(1F, -6.7F, -4.79F, 4F, 3F, 1F)
                        .texOffs(52, 89).addBox(1.4F, -3.9F, -5.36F, 4F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -30.3F, 4F, 1.15192F, 0F, 0F));
        head.addOrReplaceChild("chin",
                CubeListBuilder.create()
                        .texOffs(0, 89).addBox(-4.5F, 0F, -2.83F, 9F, 3F, 3F)
                        .texOffs(64, 89).addBox(-3.5F, 1.6F, -2.26F, 7F, 2F, 3F),
                PartPose.offsetAndRotation(0F, -2.15F, -3F, 0F, 0F, 0F));
        head.addOrReplaceChild("diadem",
                CubeListBuilder.create()
                        .texOffs(84, 89).addBox(-6.5F, -2F, -5.32F, 13F, 3F, 2F)
                        .texOffs(138, 89).addBox(-6F, -1.8F, 3.04F, 12F, 2F, 2F)
                        .texOffs(0, 77).addBox(-6.8F, -2.1F, -4.3F, 2F, 3F, 9F)
                        .texOffs(202, 77).addBox(-7F, -5F, 0.5F, 2F, 4F, 3F)
                        .texOffs(212, 77).addBox(-6F, -6F, -5.15F, 2F, 5F, 2F)
                        .texOffs(0, 77).addBox(4.8F, -2.1F, -4.3F, 2F, 3F, 9F)
                        .texOffs(202, 77).addBox(5F, -5F, 0.5F, 2F, 4F, 3F)
                        .texOffs(212, 77).addBox(4F, -6F, -5.15F, 2F, 5F, 2F)
                        .texOffs(114, 89).addBox(-3.8F, -4F, -5.42F, 2F, 3F, 2F)
                        .texOffs(220, 77).addBox(-0.5F, -6F, -5.5F, 3F, 5F, 2F)
                        .texOffs(172, 89).addBox(0.5F, -4F, -6F, 1F, 2F, 1F)
                        .texOffs(114, 89).addBox(-3F, -4F, 3.1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -9F, 0F, 0.069813F, 0F, -0.191986F));
        head.addOrReplaceChild("veil_0",
                CubeListBuilder.create()
                        .texOffs(218, 59).addBox(-1.5F, 0F, -1F, 3F, 12F, 2F)
                        .texOffs(152, 77).addBox(-0.05F, 10F, -1.18F, 1F, 6F, 2F),
                PartPose.offsetAndRotation(-4.42F, -8F, -5.67F, -1.15192F, 0F, 0F));
        head.addOrReplaceChild("veil_1",
                CubeListBuilder.create()
                        .texOffs(184, 59).addBox(-1.5F, 0F, -1F, 3F, 13F, 2F)
                        .texOffs(108, 77).addBox(-0.05F, 10F, -1.18F, 1F, 7F, 2F),
                PartPose.offsetAndRotation(-1.42F, -8.04F, -5.79F, -1.15192F, 0F, 0F));
        head.addOrReplaceChild("veil_2",
                CubeListBuilder.create()
                        .texOffs(218, 59).addBox(-1.5F, 0F, -1F, 3F, 12F, 2F)
                        .texOffs(152, 77).addBox(-0.05F, 10F, -1.18F, 1F, 6F, 2F),
                PartPose.offsetAndRotation(1.58F, -8.08F, -5.91F, -1.15192F, 0F, 0F));
        head.addOrReplaceChild("veil_3",
                CubeListBuilder.create()
                        .texOffs(184, 59).addBox(-1.5F, 0F, -1F, 3F, 13F, 2F)
                        .texOffs(108, 77).addBox(-0.05F, 10F, -1.18F, 1F, 7F, 2F),
                PartPose.offsetAndRotation(4.58F, -8.12F, -6.03F, -1.15192F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
