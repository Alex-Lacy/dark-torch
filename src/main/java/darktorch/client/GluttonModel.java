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
            .texOffs(0, 151).addBox(-7F, -3F, -7F, 14F, 8F, 14F),
            PartPose.offset(21F, -16F, -13F));
        PartDefinition hip_right = body.addOrReplaceChild("hip_right", CubeListBuilder.create()
            .texOffs(0, 151).addBox(-7F, -3F, -7F, 14F, 8F, 14F),
            PartPose.offset(-21F, -16F, -13F));
        PartDefinition belly = body.addOrReplaceChild("belly", CubeListBuilder.create(),
            PartPose.offset(0F, -9F, 0F));
        PartDefinition rags = belly.addOrReplaceChild("rags", CubeListBuilder.create(),
            PartPose.offset(0F, 0F, 0F));
        // Both halves share a skin projection across the front and separate on death.
        PartDefinition fold_left = belly.addOrReplaceChild("fold_left", CubeListBuilder.create()
            .texOffs(52, 47).addBox(-1.022F, -5.978F, -26.022F, 23F, 14F, 47F)
            .texOffs(78, 53).addBox(15.044F, -9.956F, -19.044F, 16F, 17F, 36F)
            .texOffs(41, 28).addBox(-1.066F, -13.934F, -32.066F, 17F, 21F, 58F)
            .texOffs(83, 37).addBox(24.088F, -21.912F, -21.088F, 13F, 24F, 40F)
            .texOffs(102, 49).addBox(30.11F, -22.89F, -13.11F, 11F, 20F, 27F)
            .texOffs(55, 19).addBox(11.132F, -24.868F, -29.132F, 21F, 28F, 55F)
            .texOffs(34, 6).addBox(-1.154F, -28.846F, -35.154F, 23F, 30F, 65F)
            .texOffs(28, 3).addBox(-1.176F, -25.824F, -38.176F, 14F, 23F, 71F)
            .texOffs(71, 20).addBox(18.198F, -32.802F, -24.198F, 16F, 22F, 46F)
            .texOffs(51, 5).addBox(9.22F, -36.78F, -30.22F, 17F, 22F, 57F)
            .texOffs(37, 2).addBox(-1.242F, -35.758F, -33.242F, 16F, 16F, 62F)
            .texOffs(48, 5).addBox(-1.264F, -43.736F, -27.264F, 20F, 20F, 51F)
            .texOffs(75, 21).addBox(13.286F, -40.714F, -20.286F, 14F, 19F, 37F)
            .texOffs(59, 10).addBox(-1.308F, -49.692F, -21.308F, 19F, 21F, 40F)
            .texOffs(69, 17).addBox(-1.33F, -52.67F, -16.33F, 15F, 18F, 30F)
            .texOffs(76, 21).addBox(-1.352F, -55.648F, -13.352F, 11F, 12F, 23F)
            .texOffs(94, 39).addBox(26.374F, -28.626F, -16.374F, 12F, 14F, 31F)
            .texOffs(31, 12).addBox(-1.396F, -19.604F, -36.396F, 19F, 19F, 68F)
            .texOffs(0, 152).addBox(-2F, -19.13F, -40.11F, 14F, 3F, 3F)
            .texOffs(0, 152).addBox(-2F, -14.115F, -40.075F, 12F, 3F, 3F)
            .texOffs(0, 116).addBox(-2F, -16.2F, -39.4F, 13F, 2F, 2F)
            .texOffs(1, 114).addBox(2F, -18.835F, -41.025F, 1F, 7F, 3F)
            .texOffs(1, 114).addBox(7F, -17.82F, -41.0F, 1F, 7F, 3F)
            .texOffs(1, 114).addBox(10F, -18.805F, -40.975F, 1F, 7F, 3F),
            PartPose.offsetAndRotation(0F, 0F, 0F, -0.045F, 0F, -0.073F));
        PartDefinition leg_left = body.addOrReplaceChild("leg_left", CubeListBuilder.create()
            .texOffs(0, 152).addBox(-5F, 0F, -4F, 9F, 16F, 9F)
            .texOffs(0, 152).addBox(-7F, 11F, -15F, 13F, 8F, 18F)
            .texOffs(101, 130).addBox(-6.8F, 13.2F, -21.0F, 4F, 5.0F, 8F)
            .texOffs(101, 130).addBox(-2.6F, 13.7F, -19.1F, 4F, 5.0F, 8F)
            .texOffs(101, 130).addBox(1.6F, 14.2F, -17.2F, 4F, 4.0F, 8F),
            PartPose.offset(29F, -19F, -13F));
        PartDefinition tatters_left = rags.addOrReplaceChild("tatters_left", CubeListBuilder.create()
            .texOffs(0, 111).addBox(34.6F, -26.7F, 2F, 7F, 12F, 8F)
            .texOffs(2, 111).addBox(37.9F, -20.4F, 2.2F, 4F, 23F, 3F)
            .texOffs(1, 112).addBox(38.3F, -18.6F, 5.4F, 4F, 13F, 2F)
            .texOffs(4, 111).addBox(38.1F, -17.5F, 7.7F, 4F, 13F, 2F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.38F, 0F, 0F));
        PartDefinition fold_right = belly.addOrReplaceChild("fold_right", CubeListBuilder.create()
            .texOffs(29, 47).addBox(-21.978F, -5.978F, -26.022F, 23F, 14F, 47F)
            .texOffs(32, 51).addBox(-31.044F, -11.956F, -19.044F, 16F, 17F, 36F)
            .texOffs(24, 26).addBox(-15.934F, -15.934F, -32.066F, 17F, 21F, 58F)
            .texOffs(22, 39).addBox(-37.088F, -19.912F, -21.088F, 13F, 24F, 40F)
            .texOffs(31, 47).addBox(-41.11F, -24.89F, -13.11F, 11F, 20F, 27F)
            .texOffs(12, 17).addBox(-32.132F, -26.868F, -29.132F, 21F, 28F, 55F)
            .texOffs(11, 8).addBox(-21.846F, -26.846F, -35.154F, 23F, 30F, 65F)
            .texOffs(14, 3).addBox(-12.824F, -25.824F, -38.176F, 14F, 23F, 71F)
            .texOffs(19, 18).addBox(-34.198F, -34.802F, -24.198F, 16F, 22F, 46F)
            .texOffs(16, 7).addBox(-26.22F, -34.78F, -30.22F, 17F, 22F, 57F)
            .texOffs(21, 0).addBox(-14.758F, -37.758F, -33.242F, 16F, 16F, 62F)
            .texOffs(28, 3).addBox(-18.736F, -45.736F, -27.264F, 20F, 20F, 51F)
            .texOffs(35, 23).addBox(-27.286F, -38.714F, -20.286F, 14F, 19F, 37F)
            .texOffs(40, 8).addBox(-17.692F, -51.692F, -21.308F, 19F, 21F, 40F)
            .texOffs(54, 15).addBox(-13.67F, -54.67F, -16.33F, 15F, 18F, 30F)
            .texOffs(65, 21).addBox(-9.648F, -55.648F, -13.352F, 11F, 12F, 23F)
            .texOffs(30, 37).addBox(-38.374F, -30.626F, -16.374F, 12F, 14F, 31F)
            .texOffs(12, 10).addBox(-17.604F, -21.604F, -36.396F, 19F, 19F, 68F)
            .texOffs(0, 152).addBox(-12.2F, -19.13F, -40.1F, 14F, 3F, 3F)
            .texOffs(0, 152).addBox(-10.2F, -14.115F, -40.075F, 12F, 3F, 3F)
            .texOffs(0, 116).addBox(-11.2F, -16.2F, -39.4F, 13F, 2F, 2F)
            .texOffs(1, 114).addBox(-3F, -18.835F, -41.025F, 1F, 7F, 3F)
            .texOffs(1, 114).addBox(-8F, -17.82F, -41.0F, 1F, 7F, 3F)
            .texOffs(1, 114).addBox(-11F, -18.805F, -40.975F, 1F, 7F, 3F),
            PartPose.offsetAndRotation(0F, 0F, 0F, -0.045F, 0F, 0.052F));
        PartDefinition leg_right = body.addOrReplaceChild("leg_right", CubeListBuilder.create()
            .texOffs(0, 152).addBox(-4F, 0F, -4F, 9F, 16F, 9F)
            .texOffs(0, 152).addBox(-6F, 11F, -15F, 13F, 8F, 18F)
            .texOffs(101, 130).addBox(2.8F, 13.2F, -21.0F, 4F, 5.0F, 8F)
            .texOffs(101, 130).addBox(-1.4F, 13.7F, -19.1F, 4F, 5.0F, 8F)
            .texOffs(101, 130).addBox(-5.6F, 14.2F, -17.2F, 4F, 4.0F, 8F),
            PartPose.offset(-29F, -19F, -13F));
        PartDefinition tatters_right = rags.addOrReplaceChild("tatters_right", CubeListBuilder.create()
            .texOffs(0, 111).addBox(-41.6F, -26.7F, 2F, 7F, 12F, 8F)
            .texOffs(2, 111).addBox(-41.9F, -20.4F, 2.2F, 4F, 23F, 3F)
            .texOffs(1, 112).addBox(-42.3F, -18.6F, 5.4F, 4F, 13F, 2F)
            .texOffs(4, 111).addBox(-42.1F, -17.5F, 7.7F, 4F, 19F, 2F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.29F, 0F, 0F));
        PartDefinition chest = body.addOrReplaceChild("chest", CubeListBuilder.create()
            .texOffs(0, 151).addBox(-9F, -13F, -7F, 18F, 19F, 14F)
            .texOffs(10, 2).addBox(-16F, -12F, -5F, 32F, 5F, 10F)
            .texOffs(0, 3).addBox(-3F, -14F, -9F, 6F, 18F, 4F)
            .texOffs(0, 111).addBox(-6F, -15F, -6F, 12F, 4F, 12F),
            PartPose.offset(0F, -65F, -5F));
        PartDefinition ribs_left = chest.addOrReplaceChild("ribs_left", CubeListBuilder.create()
            .texOffs(7, 2).addBox(2F, -11.17F, -8.14F, 12F, 2F, 10F)
            .texOffs(7, 2).addBox(2F, -7.17F, -8.14F, 11F, 2F, 10F)
            .texOffs(7, 2).addBox(2F, -3.17F, -8.14F, 10F, 2F, 10F)
            .texOffs(7, 2).addBox(2F, 0.83F, -8.14F, 9F, 2F, 10F)
            .texOffs(0, 3).addBox(12F, -14.17F, -6.14F, 7F, 8F, 11F)
            .texOffs(0, 111).addBox(11.8F, -14.6F, -6.5F, 8F, 4F, 12F)
            .texOffs(2, 111).addBox(15.2F, -12.5F, 3.6F, 4F, 15F, 2F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition arm_left = chest.addOrReplaceChild("arm_left", CubeListBuilder.create()
            .texOffs(0, 2).addBox(-3F, -2F, -3F, 6F, 29F, 6F)
            .texOffs(0, 111).addBox(-4F, 5F, -4F, 8F, 6F, 8F)
            .texOffs(0, 151).addBox(-4F, 24F, -4F, 8F, 7F, 8F),
            PartPose.offsetAndRotation(16F, -10F, 0F, -0.12F, 0F, -1.08F));
        PartDefinition fore_left = arm_left.addOrReplaceChild("fore_left", CubeListBuilder.create()
            .texOffs(0, 1).addBox(-3F, 0F, -3F, 6F, 12F, 6F)
            .texOffs(0, 4).addBox(-2.12F, 9F, -2.1F, 4F, 16F, 4F)
            .texOffs(0, 114).addBox(-2.87F, 19F, -3.18F, 6F, 4F, 6F),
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
            .texOffs(0, 3).addBox(-19F, -14.17F, -6.14F, 7F, 8F, 11F)
            .texOffs(0, 111).addBox(-19.8F, -14.6F, -6.5F, 8F, 4F, 12F)
            .texOffs(2, 111).addBox(-19.2F, -12.5F, 3.6F, 4F, 11F, 2F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition arm_right = chest.addOrReplaceChild("arm_right", CubeListBuilder.create()
            .texOffs(0, 2).addBox(-3F, -2F, -3F, 6F, 29F, 6F)
            .texOffs(0, 111).addBox(-4F, 5F, -4F, 8F, 6F, 8F)
            .texOffs(0, 151).addBox(-4F, 24F, -4F, 8F, 7F, 8F),
            PartPose.offsetAndRotation(-16F, -10F, 0F, -0.12F, 0F, 1.08F));
        PartDefinition fore_right = arm_right.addOrReplaceChild("fore_right", CubeListBuilder.create()
            .texOffs(0, 1).addBox(-3F, 0F, -3F, 6F, 12F, 6F)
            .texOffs(0, 4).addBox(-1.88F, 9F, -2.1F, 4F, 16F, 4F)
            .texOffs(0, 114).addBox(-2.87F, 19F, -3.18F, 6F, 4F, 6F),
            PartPose.offsetAndRotation(0F, 27F, 0F, -0.12F, 0F, -0.99F));
        PartDefinition hand_right = fore_right.addOrReplaceChild("hand_right", CubeListBuilder.create()
            .texOffs(0, 4).addBox(-4F, 0F, -3F, 8F, 8F, 5F)
            .texOffs(0, 151).addBox(3F, 3F, -5F, 3F, 7F, 4F)
            .texOffs(2, 151).addBox(2.1F, 7F, -4.3F, 2F, 8F, 3F)
            .texOffs(2, 151).addBox(-0.9F, 7F, -4.45F, 2F, 10F, 3F)
            .texOffs(2, 151).addBox(-3.9F, 7F, -4.6F, 2F, 7F, 3F),
            PartPose.offset(0F, 24F, 0F));
        PartDefinition neck_0 = chest.addOrReplaceChild("neck_0", CubeListBuilder.create()
            .texOffs(183, 120).addBox(-2F, -15F, -2F, 4F, 22F, 4F)
            .texOffs(0, 151).addBox(-2.5F, -6F, -2.5F, 5F, 2F, 5F),
            PartPose.offset(0F, -13F, 0F));
        PartDefinition lump_0 = neck_0.addOrReplaceChild("lump_0", CubeListBuilder.create()
            .texOffs(0, 195).addBox(-6.85F, -5.88F, -6.87F, 14F, 12F, 14F)
            .texOffs(60, 195).addBox(-4.85F, -7.88F, -4.87F, 10F, 16F, 10F),
            PartPose.offset(0F, -5F, 0F));
        PartDefinition neck_1 = neck_0.addOrReplaceChild("neck_1", CubeListBuilder.create()
            .texOffs(205, 120).addBox(-2.077F, -15F, -2.077F, 4F, 22F, 4F)
            .texOffs(0, 151).addBox(-2.5F, -6F, -2.5F, 5F, 2F, 5F),
            PartPose.offset(0F, -10F, 0F));
        PartDefinition lump_1 = neck_1.addOrReplaceChild("lump_1", CubeListBuilder.create()
            .texOffs(0, 195).addBox(-6.73F, -5.88F, -6.75F, 14F, 12F, 14F)
            .texOffs(60, 195).addBox(-4.73F, -7.88F, -4.75F, 10F, 16F, 10F),
            PartPose.offset(0F, -5F, 0F));
        PartDefinition neck_2 = neck_1.addOrReplaceChild("neck_2", CubeListBuilder.create()
            .texOffs(227, 120).addBox(-2.154F, -15F, -2.154F, 4F, 22F, 4F)
            .texOffs(0, 151).addBox(-2.5F, -6F, -2.5F, 5F, 2F, 5F),
            PartPose.offset(0F, -10F, 0F));
        PartDefinition lump_2 = neck_2.addOrReplaceChild("lump_2", CubeListBuilder.create()
            .texOffs(0, 195).addBox(-6.61F, -5.88F, -6.63F, 14F, 12F, 14F)
            .texOffs(60, 195).addBox(-4.61F, -7.88F, -4.63F, 10F, 16F, 10F),
            PartPose.offset(0F, -5F, 0F));
        PartDefinition neck_3 = neck_2.addOrReplaceChild("neck_3", CubeListBuilder.create()
            .texOffs(183, 120).addBox(-2.231F, -15F, -2.231F, 4F, 22F, 4F)
            .texOffs(0, 151).addBox(-2.5F, -6F, -2.5F, 5F, 2F, 5F),
            PartPose.offset(0F, -10F, 0F));
        PartDefinition lump_3 = neck_3.addOrReplaceChild("lump_3", CubeListBuilder.create()
            .texOffs(0, 195).addBox(-6.49F, -5.88F, -6.51F, 14F, 12F, 14F)
            .texOffs(60, 195).addBox(-4.49F, -7.88F, -4.51F, 10F, 16F, 10F),
            PartPose.offset(0F, -5F, 0F));
        PartDefinition neck_4 = neck_3.addOrReplaceChild("neck_4", CubeListBuilder.create()
            .texOffs(205, 120).addBox(-2.308F, -15F, -2.308F, 4F, 22F, 4F)
            .texOffs(0, 151).addBox(-2.5F, -6F, -2.5F, 5F, 2F, 5F),
            PartPose.offset(0F, -10F, 0F));
        PartDefinition lump_4 = neck_4.addOrReplaceChild("lump_4", CubeListBuilder.create()
            .texOffs(0, 195).addBox(-6.37F, -5.88F, -6.39F, 14F, 12F, 14F)
            .texOffs(60, 195).addBox(-4.37F, -7.88F, -4.39F, 10F, 16F, 10F),
            PartPose.offset(0F, -5F, 0F));
        PartDefinition neck_5 = neck_4.addOrReplaceChild("neck_5", CubeListBuilder.create()
            .texOffs(227, 120).addBox(-2.385F, -10F, -2.385F, 4F, 22F, 4F)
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
