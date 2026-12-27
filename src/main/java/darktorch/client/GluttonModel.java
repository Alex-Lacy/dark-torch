package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GluttonModel extends EntityModel<LivingEntityRenderState> {
    public GluttonModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
            PartPose.offset(0F, 24F, 0F));
        PartDefinition hip_left = body.addOrReplaceChild("hip_left", CubeListBuilder.create()
            .texOffs(0, 2).addBox(-10F, -3.2F, -16F, 20F, 7F, 27F),
            PartPose.offset(21F, -16F, -13F));
        PartDefinition hip_right = body.addOrReplaceChild("hip_right", CubeListBuilder.create()
            .texOffs(0, 2).addBox(-10F, -3.2F, -16F, 20F, 7F, 27F),
            PartPose.offset(-21F, -16F, -13F));
        PartDefinition belly = body.addOrReplaceChild("belly", CubeListBuilder.create(),
            PartPose.offset(0F, -9F, 0F));
        PartDefinition rags = belly.addOrReplaceChild("rags", CubeListBuilder.create()
            .texOffs(0, 100).addBox(-23.84F, -48.22F, -22.18F, 48F, 7F, 42F)
            .texOffs(0, 103).addBox(-11.84F, -44.22F, -28.18F, 22F, 9F, 6F)
            .texOffs(0, 101).addBox(-7.84F, -38.22F, -32.18F, 13F, 10F, 5F)
            .texOffs(0, 100).addBox(-5.84F, -30.22F, -35.18F, 6F, 8F, 4F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition fold_left = belly.addOrReplaceChild("fold_left", CubeListBuilder.create()
            .texOffs(0, 0).addBox(0F, -4F, -28F, 27F, 12F, 52F)
            .texOffs(2, 1).addBox(0F, -14.985F, -33.975F, 35F, 14F, 64F)
            .texOffs(4, 2).addBox(0F, -25.97F, -26.95F, 40F, 17F, 52F)
            .texOffs(6, 3).addBox(0F, -29.955F, -36.925F, 32F, 18F, 69F)
            .texOffs(8, 4).addBox(0F, -38.94F, -29.9F, 37F, 16F, 56F)
            .texOffs(10, 5).addBox(0F, -41.925F, -31.875F, 29F, 13F, 60F)
            .texOffs(12, 6).addBox(0F, -48.91F, -24.85F, 25F, 11F, 46F)
            .texOffs(14, 7).addBox(0F, -55.895F, -16.825F, 17F, 10F, 32F)
            .texOffs(0, 152).addBox(0F, -19.13F, -38.8F, 14F, 3F, 3F)
            .texOffs(0, 152).addBox(0F, -14.115F, -38.775F, 12F, 3F, 3F)
            .texOffs(0, 106).addBox(0F, -16.2F, -37.75F, 13F, 2F, 2F)
            .texOffs(1, 103).addBox(2F, -18.835F, -39.725F, 1F, 7F, 3F)
            .texOffs(1, 103).addBox(7F, -17.82F, -39.7F, 1F, 7F, 3F)
            .texOffs(1, 103).addBox(10F, -18.805F, -39.675F, 1F, 7F, 3F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition leg_left = body.addOrReplaceChild("leg_left", CubeListBuilder.create()
            .texOffs(2, 3).addBox(-4F, 0F, -5F, 9F, 16F, 10F)
            .texOffs(0, 152).addBox(-5F, 13F, -13F, 12F, 6F, 16F)
            .texOffs(3, 4).addBox(-4.15F, 14.8F, -17F, 3F, 4F, 6F)
            .texOffs(3, 4).addBox(-0.15F, 14.8F, -17F, 3F, 4F, 6F)
            .texOffs(3, 4).addBox(3.85F, 14.8F, -17F, 3F, 4F, 6F),
            PartPose.offset(29F, -19F, -13F));
        PartDefinition tatters_left = rags.addOrReplaceChild("tatters_left", CubeListBuilder.create()
            .texOffs(1, 101).addBox(22.16F, -46.22F, -19.18F, 7F, 13F, 38F)
            .texOffs(2, 100).addBox(28.16F, -40.22F, -16.18F, 8F, 12F, 28F)
            .texOffs(0, 101).addBox(35.16F, -33.22F, -9.18F, 5F, 11F, 18F)
            .texOffs(2, 102).addBox(39.16F, -27.22F, -8.18F, 3F, 13F, 8F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition fold_right = belly.addOrReplaceChild("fold_right", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-27F, -4F, -28F, 27F, 12F, 52F)
            .texOffs(2, 1).addBox(-35F, -14.985F, -33.975F, 35F, 14F, 64F)
            .texOffs(4, 2).addBox(-40F, -25.97F, -26.95F, 40F, 17F, 52F)
            .texOffs(6, 3).addBox(-32F, -29.955F, -36.925F, 32F, 18F, 69F)
            .texOffs(8, 4).addBox(-37F, -38.94F, -29.9F, 37F, 16F, 56F)
            .texOffs(10, 5).addBox(-29F, -41.925F, -31.875F, 29F, 13F, 60F)
            .texOffs(12, 6).addBox(-25F, -48.91F, -24.85F, 25F, 11F, 46F)
            .texOffs(14, 7).addBox(-17F, -55.895F, -16.825F, 17F, 10F, 32F)
            .texOffs(0, 152).addBox(-14F, -19.13F, -38.8F, 14F, 3F, 3F)
            .texOffs(0, 152).addBox(-12F, -14.115F, -38.775F, 12F, 3F, 3F)
            .texOffs(0, 106).addBox(-13F, -16.2F, -37.75F, 13F, 2F, 2F)
            .texOffs(1, 103).addBox(-3F, -18.835F, -39.725F, 1F, 7F, 3F)
            .texOffs(1, 103).addBox(-8F, -17.82F, -39.7F, 1F, 7F, 3F)
            .texOffs(1, 103).addBox(-11F, -18.805F, -39.675F, 1F, 7F, 3F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition leg_right = body.addOrReplaceChild("leg_right", CubeListBuilder.create()
            .texOffs(2, 3).addBox(-5F, 0F, -5F, 9F, 16F, 10F)
            .texOffs(0, 152).addBox(-7F, 13F, -13F, 12F, 6F, 16F)
            .texOffs(3, 4).addBox(0.85F, 14.8F, -17F, 3F, 4F, 6F)
            .texOffs(3, 4).addBox(-3.15F, 14.8F, -17F, 3F, 4F, 6F)
            .texOffs(3, 4).addBox(-7.15F, 14.8F, -17F, 3F, 4F, 6F),
            PartPose.offset(-29F, -19F, -13F));
        PartDefinition tatters_right = rags.addOrReplaceChild("tatters_right", CubeListBuilder.create()
            .texOffs(1, 101).addBox(-28.84F, -46.22F, -19.18F, 7F, 13F, 38F)
            .texOffs(2, 100).addBox(-35.84F, -40.22F, -16.18F, 8F, 12F, 28F)
            .texOffs(0, 101).addBox(-39.84F, -33.22F, -9.18F, 5F, 11F, 18F)
            .texOffs(2, 102).addBox(-41.84F, -27.22F, -8.18F, 3F, 9F, 8F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition chest = body.addOrReplaceChild("chest", CubeListBuilder.create()
            .texOffs(0, 151).addBox(-9F, -13F, -7F, 18F, 19F, 14F)
            .texOffs(10, 2).addBox(-16F, -12F, -5F, 32F, 5F, 10F)
            .texOffs(0, 3).addBox(-3F, -14F, -9F, 6F, 18F, 4F)
            .texOffs(0, 100).addBox(-6F, -15F, -6F, 12F, 4F, 12F),
            PartPose.offset(0F, -65F, -5F));
        PartDefinition ribs_left = chest.addOrReplaceChild("ribs_left", CubeListBuilder.create()
            .texOffs(7, 2).addBox(2F, -11.17F, -8.14F, 12F, 2F, 10F)
            .texOffs(7, 2).addBox(2F, -7.17F, -8.14F, 11F, 2F, 10F)
            .texOffs(7, 2).addBox(2F, -3.17F, -8.14F, 10F, 2F, 10F)
            .texOffs(7, 2).addBox(2F, 0.83F, -8.14F, 9F, 2F, 10F)
            .texOffs(0, 3).addBox(12F, -14.17F, -6.14F, 7F, 8F, 11F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition arm_left = chest.addOrReplaceChild("arm_left", CubeListBuilder.create()
            .texOffs(0, 2).addBox(-3F, -2F, -3F, 6F, 29F, 6F)
            .texOffs(0, 100).addBox(-4F, 5F, -4F, 8F, 6F, 8F)
            .texOffs(0, 151).addBox(-4F, 24F, -4F, 8F, 7F, 8F),
            PartPose.offsetAndRotation(16F, -10F, 0F, -0.12F, 0F, -1.08F));
        PartDefinition fore_left = arm_left.addOrReplaceChild("fore_left", CubeListBuilder.create()
            .texOffs(0, 1).addBox(-3F, 0F, -3F, 6F, 12F, 6F)
            .texOffs(0, 4).addBox(-2.12F, 9F, -2.1F, 4F, 16F, 4F)
            .texOffs(0, 103).addBox(-2.87F, 19F, -3.18F, 6F, 4F, 6F),
            PartPose.offsetAndRotation(0F, 27F, 0F, -0.12F, 0F, 0.99F));
        PartDefinition hand_left = fore_left.addOrReplaceChild("hand_left", CubeListBuilder.create()
            .texOffs(0, 4).addBox(-4F, 0F, -3F, 8F, 8F, 5F)
            .texOffs(0, 151).addBox(-6F, 3F, -5F, 3F, 7F, 4F)
            .texOffs(2, 151).addBox(-3.9F, 7F, -4.3F, 2F, 8F, 3F)
            .texOffs(2, 151).addBox(-0.9F, 7F, -4.45F, 2F, 10F, 3F)
            .texOffs(2, 151).addBox(2.1F, 7F, -4.6F, 2F, 7F, 3F),
            PartPose.offset(0F, 24F, 0F));
        PartDefinition ribs_right = chest.addOrReplaceChild("ribs_right", CubeListBuilder.create()
            .texOffs(7, 2).addBox(-14F, -11.17F, -8.14F, 12F, 2F, 10F)
            .texOffs(7, 2).addBox(-13F, -7.17F, -8.14F, 11F, 2F, 10F)
            .texOffs(7, 2).addBox(-12F, -3.17F, -8.14F, 10F, 2F, 10F)
            .texOffs(7, 2).addBox(-11F, 0.83F, -8.14F, 9F, 2F, 10F)
            .texOffs(0, 3).addBox(-19F, -14.17F, -6.14F, 7F, 8F, 11F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition arm_right = chest.addOrReplaceChild("arm_right", CubeListBuilder.create()
            .texOffs(0, 2).addBox(-3F, -2F, -3F, 6F, 29F, 6F)
            .texOffs(0, 100).addBox(-4F, 5F, -4F, 8F, 6F, 8F)
            .texOffs(0, 151).addBox(-4F, 24F, -4F, 8F, 7F, 8F),
            PartPose.offsetAndRotation(-16F, -10F, 0F, -0.12F, 0F, 1.08F));
        PartDefinition fore_right = arm_right.addOrReplaceChild("fore_right", CubeListBuilder.create()
            .texOffs(0, 1).addBox(-3F, 0F, -3F, 6F, 12F, 6F)
            .texOffs(0, 4).addBox(-1.88F, 9F, -2.1F, 4F, 16F, 4F)
            .texOffs(0, 103).addBox(-2.87F, 19F, -3.18F, 6F, 4F, 6F),
            PartPose.offsetAndRotation(0F, 27F, 0F, -0.12F, 0F, -0.99F));
        PartDefinition hand_right = fore_right.addOrReplaceChild("hand_right", CubeListBuilder.create()
            .texOffs(0, 4).addBox(-4F, 0F, -3F, 8F, 8F, 5F)
            .texOffs(0, 151).addBox(3F, 3F, -5F, 3F, 7F, 4F)
            .texOffs(2, 151).addBox(2.1F, 7F, -4.3F, 2F, 8F, 3F)
            .texOffs(2, 151).addBox(-0.9F, 7F, -4.45F, 2F, 10F, 3F)
            .texOffs(2, 151).addBox(-3.9F, 7F, -4.6F, 2F, 7F, 3F),
            PartPose.offset(0F, 24F, 0F));
        PartDefinition neck_0 = chest.addOrReplaceChild("neck_0", CubeListBuilder.create()
            .texOffs(183, 100).addBox(-2F, -15F, -2F, 4F, 22F, 4F)
            .texOffs(0, 151).addBox(-2.5F, -6F, -2.5F, 5F, 2F, 5F),
            PartPose.offset(0F, -13F, 0F));
        PartDefinition lump_0 = neck_0.addOrReplaceChild("lump_0", CubeListBuilder.create()
            .texOffs(0, 195).addBox(-6.85F, -5.88F, -6.87F, 14F, 12F, 14F)
            .texOffs(60, 195).addBox(-4.85F, -7.88F, -4.87F, 10F, 16F, 10F),
            PartPose.offset(0F, -5F, 0F));
        PartDefinition neck_1 = neck_0.addOrReplaceChild("neck_1", CubeListBuilder.create()
            .texOffs(205, 100).addBox(-2.077F, -15F, -2.077F, 4F, 22F, 4F)
            .texOffs(0, 151).addBox(-2.5F, -6F, -2.5F, 5F, 2F, 5F),
            PartPose.offset(0F, -10F, 0F));
        PartDefinition lump_1 = neck_1.addOrReplaceChild("lump_1", CubeListBuilder.create()
            .texOffs(0, 195).addBox(-6.73F, -5.88F, -6.75F, 14F, 12F, 14F)
            .texOffs(60, 195).addBox(-4.73F, -7.88F, -4.75F, 10F, 16F, 10F),
            PartPose.offset(0F, -5F, 0F));
        PartDefinition neck_2 = neck_1.addOrReplaceChild("neck_2", CubeListBuilder.create()
            .texOffs(227, 100).addBox(-2.154F, -15F, -2.154F, 4F, 22F, 4F)
            .texOffs(0, 151).addBox(-2.5F, -6F, -2.5F, 5F, 2F, 5F),
            PartPose.offset(0F, -10F, 0F));
        PartDefinition lump_2 = neck_2.addOrReplaceChild("lump_2", CubeListBuilder.create()
            .texOffs(0, 195).addBox(-6.61F, -5.88F, -6.63F, 14F, 12F, 14F)
            .texOffs(60, 195).addBox(-4.61F, -7.88F, -4.63F, 10F, 16F, 10F),
            PartPose.offset(0F, -5F, 0F));
        PartDefinition neck_3 = neck_2.addOrReplaceChild("neck_3", CubeListBuilder.create()
            .texOffs(183, 100).addBox(-2.231F, -15F, -2.231F, 4F, 22F, 4F)
            .texOffs(0, 151).addBox(-2.5F, -6F, -2.5F, 5F, 2F, 5F),
            PartPose.offset(0F, -10F, 0F));
        PartDefinition lump_3 = neck_3.addOrReplaceChild("lump_3", CubeListBuilder.create()
            .texOffs(0, 195).addBox(-6.49F, -5.88F, -6.51F, 14F, 12F, 14F)
            .texOffs(60, 195).addBox(-4.49F, -7.88F, -4.51F, 10F, 16F, 10F),
            PartPose.offset(0F, -5F, 0F));
        PartDefinition neck_4 = neck_3.addOrReplaceChild("neck_4", CubeListBuilder.create()
            .texOffs(205, 100).addBox(-2.308F, -15F, -2.308F, 4F, 22F, 4F)
            .texOffs(0, 151).addBox(-2.5F, -6F, -2.5F, 5F, 2F, 5F),
            PartPose.offset(0F, -10F, 0F));
        PartDefinition lump_4 = neck_4.addOrReplaceChild("lump_4", CubeListBuilder.create()
            .texOffs(0, 195).addBox(-6.37F, -5.88F, -6.39F, 14F, 12F, 14F)
            .texOffs(60, 195).addBox(-4.37F, -7.88F, -4.39F, 10F, 16F, 10F),
            PartPose.offset(0F, -5F, 0F));
        PartDefinition neck_5 = neck_4.addOrReplaceChild("neck_5", CubeListBuilder.create()
            .texOffs(227, 100).addBox(-2.385F, -10F, -2.385F, 4F, 22F, 4F)
            .texOffs(0, 151).addBox(-2.5F, -6F, -2.5F, 5F, 2F, 5F),
            PartPose.offset(0F, -10F, 0F));
        PartDefinition lump_5 = neck_5.addOrReplaceChild("lump_5", CubeListBuilder.create()
            .texOffs(0, 195).addBox(-6.25F, -5.88F, -6.27F, 14F, 12F, 14F)
            .texOffs(60, 195).addBox(-4.25F, -7.88F, -4.27F, 10F, 16F, 10F),
            PartPose.offset(0F, -5F, 0F));
        PartDefinition head = neck_5.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(100, 155).addBox(-7F, -11F, -10F, 14F, 11F, 13F)
            .texOffs(0, 5).addBox(-6F, -10F, 2F, 12F, 9F, 4F)
            .texOffs(160, 155).addBox(-5F, -2F, -11F, 10F, 3F, 10F)
            .texOffs(0, 152).addBox(-1F, -5F, -12F, 2F, 3F, 2F)
            .texOffs(0, 152).addBox(-9F, -6F, -3F, 2F, 6F, 3F)
            .texOffs(0, 152).addBox(7F, -6F, -3F, 2F, 6F, 3F),
            PartPose.offset(0F, -10F, 0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(100, 182).addBox(-4.92F, 0.19F, -10.11F, 10F, 4F, 11F)
            .texOffs(150, 182).addBox(-3.92F, -0.81F, -9.11F, 8F, 2F, 8F),
            PartPose.offset(0F, 0F, -1F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
