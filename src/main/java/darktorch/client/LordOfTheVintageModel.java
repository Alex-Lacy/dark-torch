// Written by tools/sculpt.py from tools/creatures/lord_of_the_vintage.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A broad host under a crown of vine, with a cup and a pruning hook. */
public class LordOfTheVintageModel extends EntityModel<LivingEntityRenderState> {
    public LordOfTheVintageModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(430, 0).addBox(-12F, -6F, -9F, 24F, 9F, 17F)
                        .texOffs(206, 56).addBox(-13F, -5F, -10F, 26F, 3F, 19F)
                        .texOffs(330, 142).addBox(-3F, -6F, -11F, 6F, 5F, 2F),
                PartPose.offset(0F, -4F, 0F));
        PartDefinition skirtFront = body.addOrReplaceChild("skirt_front",
                CubeListBuilder.create()
                        .texOffs(378, 101).addBox(-10F, -1F, -0.5F, 20F, 13F, 1F),
                PartPose.offsetAndRotation(0F, 2F, -8.5F, -0.10472F, 0F, 0F));
        body.addOrReplaceChild("skirt_back",
                CubeListBuilder.create()
                        .texOffs(420, 101).addBox(-11F, -1F, -0.5F, 22F, 13F, 1F),
                PartPose.offsetAndRotation(0F, 2F, 7.5F, 0.10472F, 0F, 0F));
        body.addOrReplaceChild("skirt_left",
                CubeListBuilder.create()
                        .texOffs(366, 0).addBox(-0.5F, -1F, -7.5F, 1F, 13F, 15F),
                PartPose.offsetAndRotation(11.5F, 2F, 0F, 0F, 0F, -0.12217F));
        body.addOrReplaceChild("skirt_right",
                CubeListBuilder.create()
                        .texOffs(398, 0).addBox(-0.5F, -1F, -7.5F, 1F, 13F, 15F),
                PartPose.offsetAndRotation(-11.5F, 2F, 0F, 0F, 0F, 0.12217F));
        skirtFront.addOrReplaceChild("apron",
                CubeListBuilder.create()
                        .texOffs(466, 101).addBox(-7F, 0F, -0.5F, 14F, 13F, 1F),
                PartPose.offset(0F, -3F, -1F));
        PartDefinition belly = body.addOrReplaceChild("belly",
                CubeListBuilder.create()
                        .texOffs(8, 0).addBox(-12F, -15F, -10F, 24F, 14F, 19F)
                        .texOffs(64, 101).addBox(-10F, -13F, -13F, 20F, 11F, 4F)
                        .texOffs(0, 56).addBox(-13F, -14F, -7F, 26F, 12F, 13F)
                        .texOffs(504, 131).addBox(-1F, -7F, -13.4F, 2F, 2F, 1F)
                        .texOffs(94, 0).addBox(-13F, -15F, -8F, 5F, 15F, 17F)
                        .texOffs(138, 0).addBox(8F, -15F, -8F, 5F, 15F, 17F)
                        .texOffs(66, 81).addBox(-12F, -15F, 6F, 24F, 15F, 4F),
                PartPose.offset(0F, -5F, 0F));
        PartDefinition chest = belly.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(278, 0).addBox(-14F, -13F, -8F, 28F, 14F, 16F)
                        .texOffs(182, 0).addBox(-15F, -14F, -7F, 8F, 15F, 16F)
                        .texOffs(230, 0).addBox(7F, -14F, -7F, 8F, 15F, 16F)
                        .texOffs(0, 81).addBox(-14F, -14F, 4F, 28F, 15F, 5F)
                        .texOffs(482, 142).addBox(-8F, -3F, -9.5F, 7F, 4F, 2F)
                        .texOffs(0, 151).addBox(1F, -3F, -9.5F, 7F, 4F, 2F)
                        .texOffs(112, 101).addBox(-8F, -15F, -6F, 16F, 3F, 12F),
                PartPose.offset(0F, -14F, 0F));
        chest.addOrReplaceChild("fawn",
                CubeListBuilder.create()
                        .texOffs(296, 56).addBox(-4F, -1F, -9F, 7F, 3F, 19F)
                        .texOffs(346, 142).addBox(-15F, 1F, -9.6F, 14F, 6F, 1F),
                PartPose.offsetAndRotation(9F, -14F, 0F, 0F, 0F, -0.24435F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(158, 56).addBox(-6F, -11F, -7F, 12F, 12F, 12F)
                        .texOffs(438, 81).addBox(-7F, -10F, -3F, 14F, 8F, 8F)
                        .texOffs(376, 142).addBox(-2F, -7F, -9F, 4F, 4F, 3F)
                        .texOffs(390, 142).addBox(-7F, -5.5F, -8F, 5F, 4F, 3F)
                        .texOffs(406, 142).addBox(2F, -5.5F, -8F, 5F, 4F, 3F)
                        .texOffs(66, 151).addBox(-7F, -9.4F, -8F, 14F, 2F, 3F),
                PartPose.offset(0F, -14F, -1F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(332, 117).addBox(-6F, 0F, -7F, 12F, 3F, 8F)
                        .texOffs(422, 142).addBox(-5F, -0.6F, -6F, 10F, 1F, 6F)
                        .texOffs(212, 117).addBox(-6.5F, 2F, -8F, 13F, 6F, 6F)
                        .texOffs(270, 142).addBox(-4F, 7F, -7F, 8F, 4F, 4F)
                        .texOffs(464, 151).addBox(-4F, -1F, -6.6F, 8F, 1F, 1F),
                PartPose.offset(0F, -2F, -1F));
        PartDefinition crown = head.addOrReplaceChild("crown",
                CubeListBuilder.create()
                        .texOffs(100, 151).addBox(-11F, -2F, -10F, 22F, 2F, 3F)
                        .texOffs(150, 151).addBox(-11F, -3F, 7F, 22F, 2F, 3F)
                        .texOffs(194, 81).addBox(-11F, -3F, -8F, 3F, 2F, 16F)
                        .texOffs(232, 81).addBox(8F, -2F, -8F, 3F, 2F, 16F)
                        .texOffs(232, 151).addBox(-9F, 0F, -11F, 18F, 2F, 2F)
                        .texOffs(272, 151).addBox(-9F, 0F, 9F, 18F, 2F, 2F)
                        .texOffs(0, 101).addBox(-12F, 0F, -7F, 2F, 2F, 14F)
                        .texOffs(32, 101).addBox(10F, 0F, -7F, 2F, 2F, 14F)
                        .texOffs(318, 81).addBox(-7F, -2.5F, -7F, 14F, 3F, 14F),
                PartPose.offsetAndRotation(0F, -10F, 0F, 0.087266F, 0F, 0F));
        crown.addOrReplaceChild("leaf_0",
                CubeListBuilder.create()
                        .texOffs(200, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(2.18536F, 1F, -9.91827F, 0.38397F, -0.2F, 0F));
        crown.addOrReplaceChild("leaf_1",
                CubeListBuilder.create()
                        .texOffs(216, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(8.78472F, 1F, -6.0907F, 0.25324F, -0.92498F, 0.0087086F));
        crown.addOrReplaceChild("leaf_2",
                CubeListBuilder.create()
                        .texOffs(232, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(10.1138F, 1F, -3.97958F, 0.93715F, -1.1666F, -0.017402F));
        crown.addOrReplaceChild("leaf_3",
                CubeListBuilder.create()
                        .texOffs(248, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(10.4387F, 1F, 3.19139F, 1.0521F, -1.8916F, 0.026066F));
        crown.addOrReplaceChild("leaf_4",
                CubeListBuilder.create()
                        .texOffs(264, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(9.30522F, 1F, 5.39695F, 1.1938F, -2.1333F, -0.034684F));
        crown.addOrReplaceChild("leaf_5",
                CubeListBuilder.create()
                        .texOffs(280, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(3.07501F, 1F, 9.71654F, 1.2359F, -2.8583F, 0.043242F));
        crown.addOrReplaceChild("leaf_6",
                CubeListBuilder.create()
                        .texOffs(296, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(0.458138F, 1F, 10.1112F, 1.141F, -3.0999F, -0.051726F));
        crown.addOrReplaceChild("leaf_7",
                CubeListBuilder.create()
                        .texOffs(312, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-6.9451F, 1F, 7.84785F, 0.99353F, -3.8249F, 0.06012F));
        crown.addOrReplaceChild("leaf_8",
                CubeListBuilder.create()
                        .texOffs(328, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-8.78472F, 1F, 6.0907F, 0.92503F, -4.0666F, -0.06841F));
        crown.addOrReplaceChild("leaf_9",
                CubeListBuilder.create()
                        .texOffs(344, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-10.9655F, 1F, -0.800359F, 0.99653F, -4.7916F, 0.076582F));
        crown.addOrReplaceChild("leaf_10",
                CubeListBuilder.create()
                        .texOffs(360, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-10.4387F, 1F, -3.19139F, 1.1443F, -5.0332F, -0.084621F));
        crown.addOrReplaceChild("leaf_11",
                CubeListBuilder.create()
                        .texOffs(376, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-5.51318F, 1F, -8.75716F, 0.5385F, -5.7582F, 0.092514F));
        crown.addOrReplaceChild("leaf_12",
                CubeListBuilder.create()
                        .texOffs(392, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-3.07501F, 1F, -9.71654F, 0.49311F, -5.9999F, -0.10025F));
        crown.addOrReplaceChild("leaf_13",
                CubeListBuilder.create()
                        .texOffs(408, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(4.66738F, -1F, -8.13644F, -0.17453F, -0.4856F, 0F));
        crown.addOrReplaceChild("leaf_14",
                CubeListBuilder.create()
                        .texOffs(424, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(6.96995F, -1F, -6.5971F, -0.30527F, -0.7712F, 0.0087086F));
        crown.addOrReplaceChild("leaf_15",
                CubeListBuilder.create()
                        .texOffs(440, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(9.98365F, -1F, 0.525956F, 0.37865F, -1.628F, -0.017402F));
        crown.addOrReplaceChild("leaf_16",
                CubeListBuilder.create()
                        .texOffs(456, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(9.41817F, -1F, 3.09235F, 0.49362F, -1.9136F, 0.026066F));
        crown.addOrReplaceChild("leaf_17",
                CubeListBuilder.create()
                        .texOffs(472, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(3.62733F, -1F, 8.57342F, 0.63531F, -2.7704F, -0.034684F));
        crown.addOrReplaceChild("leaf_18",
                CubeListBuilder.create()
                        .texOffs(488, 131).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(0.854948F, -1F, 9.16632F, 0.67744F, -3.056F, 0.043242F));
        crown.addOrReplaceChild("leaf_19",
                CubeListBuilder.create()
                        .texOffs(0, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-6.96995F, -1F, 6.5971F, 0.58246F, -3.9128F, -0.051726F));
        crown.addOrReplaceChild("leaf_20",
                CubeListBuilder.create()
                        .texOffs(16, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-8.70786F, -1F, 4.5233F, 0.43502F, -4.1984F, 0.06012F));
        crown.addOrReplaceChild("leaf_21",
                CubeListBuilder.create()
                        .texOffs(32, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-9.41817F, -1F, -3.09235F, 0.36653F, -5.0552F, -0.06841F));
        crown.addOrReplaceChild("leaf_22",
                CubeListBuilder.create()
                        .texOffs(48, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-8.0897F, -1F, -5.40822F, 0.43803F, -5.3408F, 0.076582F));
        crown.addOrReplaceChild("leaf_23",
                CubeListBuilder.create()
                        .texOffs(64, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-0.854948F, -1F, -9.16632F, -0.11234F, -6.1976F, -0.084621F));
        crown.addOrReplaceChild("leaf_24",
                CubeListBuilder.create()
                        .texOffs(80, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(1.68869F, -2F, -7.66412F, -0.62832F, -0.2F, 0F));
        crown.addOrReplaceChild("leaf_25",
                CubeListBuilder.create()
                        .texOffs(96, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(8.05883F, -2F, -2.48661F, -0.060919F, -1.2472F, 0.0087086F));
        crown.addOrReplaceChild("leaf_26",
                CubeListBuilder.create()
                        .texOffs(112, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(8.49724F, -2F, 0.199131F, -0.075136F, -1.5963F, -0.017402F));
        crown.addOrReplaceChild("leaf_27",
                CubeListBuilder.create()
                        .texOffs(128, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(4.06117F, -2F, 6.86969F, 0.039833F, -2.6435F, 0.026066F));
        crown.addOrReplaceChild("leaf_28",
                CubeListBuilder.create()
                        .texOffs(144, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(1.26237F, -2F, 7.73328F, 0.18152F, -2.9925F, -0.034684F));
        crown.addOrReplaceChild("leaf_29",
                CubeListBuilder.create()
                        .texOffs(160, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-6.6484F, -2F, 4.87243F, 0.22365F, -4.0397F, 0.043242F));
        crown.addOrReplaceChild("leaf_30",
                CubeListBuilder.create()
                        .texOffs(176, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-8.05883F, -2F, 2.48661F, 0.12867F, -4.3888F, -0.051726F));
        crown.addOrReplaceChild("leaf_31",
                CubeListBuilder.create()
                        .texOffs(192, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-6.37014F, -2F, -5.17751F, -0.7169F, -5.436F, 0.06012F));
        crown.addOrReplaceChild("leaf_32",
                CubeListBuilder.create()
                        .texOffs(208, 142).addBox(-3.5F, -7F, 0F, 7F, 8F, 1F),
                PartPose.offsetAndRotation(-4.06117F, -2F, -6.86969F, -0.78539F, -5.7851F, -0.06841F));
        crown.addOrReplaceChild("bunch_0",
                CubeListBuilder.create()
                        .texOffs(372, 117).addBox(-3F, 0F, -3F, 6F, 5F, 6F)
                        .texOffs(454, 142).addBox(-2F, 5F, -2F, 4F, 3F, 4F)
                        .texOffs(352, 151).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-11F, 0F, -3F));
        crown.addOrReplaceChild("bunch_1",
                CubeListBuilder.create()
                        .texOffs(396, 117).addBox(-3F, 0F, -3F, 6F, 5F, 6F)
                        .texOffs(18, 151).addBox(-2F, 5F, -2F, 4F, 2F, 4F)
                        .texOffs(356, 151).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(11F, 0F, -2F));
        crown.addOrReplaceChild("bunch_2",
                CubeListBuilder.create()
                        .texOffs(420, 117).addBox(-3F, 0F, -3F, 6F, 5F, 6F)
                        .texOffs(200, 151).addBox(-2F, 5F, -2F, 4F, 1F, 4F)
                        .texOffs(360, 151).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-10F, 0F, 7F));
        crown.addOrReplaceChild("bunch_3",
                CubeListBuilder.create()
                        .texOffs(444, 117).addBox(-3F, 0F, -3F, 6F, 5F, 6F)
                        .texOffs(34, 151).addBox(-2F, 5F, -2F, 4F, 2F, 4F)
                        .texOffs(364, 151).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(10F, 0F, 7F));
        crown.addOrReplaceChild("bunch_4",
                CubeListBuilder.create()
                        .texOffs(468, 117).addBox(-3F, 0F, -3F, 6F, 5F, 6F)
                        .texOffs(216, 151).addBox(-2F, 5F, -2F, 4F, 1F, 4F)
                        .texOffs(368, 151).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(4F, 0F, 11F));
        crown.addOrReplaceChild("bunch_5",
                CubeListBuilder.create()
                        .texOffs(0, 131).addBox(-3F, 0F, -3F, 6F, 5F, 6F)
                        .texOffs(50, 151).addBox(-2F, 5F, -2F, 4F, 2F, 4F)
                        .texOffs(372, 151).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-5F, 0F, 11F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(374, 81).addBox(-4F, -4F, -4F, 8F, 9F, 8F)
                        .texOffs(250, 117).addBox(-4.5F, 3F, -4.5F, 9F, 3F, 9F)
                        .texOffs(270, 81).addBox(-3F, 4F, -3F, 6F, 12F, 6F),
                PartPose.offset(16F, -10F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(468, 56).addBox(-3F, -2F, -3F, 6F, 13F, 6F)
                        .texOffs(144, 131).addBox(-3.5F, 7F, -3.5F, 7F, 3F, 7F),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition handLeft = foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(24, 131).addBox(-3F, -2F, -3F, 6F, 5F, 6F),
                PartPose.offset(0F, 13F, 0F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(78, 56).addBox(-5F, -3F, -5F, 10F, 15F, 10F),
                PartPose.offset(6.5F, 3F, 0F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(348, 56).addBox(-4F, -2F, -4F, 8F, 13F, 8F),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition footLeft = shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(0, 117).addBox(-4F, -1F, -7F, 8F, 3F, 11F),
                PartPose.offset(0F, 11F, 0F));
        footLeft.addOrReplaceChild("sandal_left",
                CubeListBuilder.create()
                        .texOffs(38, 117).addBox(-4.5F, 0F, -8F, 9F, 1F, 13F)
                        .texOffs(376, 151).addBox(-4.5F, -3.4F, -4F, 9F, 1F, 2F)
                        .texOffs(398, 151).addBox(-4.5F, -3.6F, 1F, 9F, 1F, 2F),
                PartPose.offset(0F, 2F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(406, 81).addBox(-4F, -4F, -4F, 8F, 9F, 8F)
                        .texOffs(286, 117).addBox(-4.5F, 3F, -4.5F, 9F, 3F, 9F)
                        .texOffs(294, 81).addBox(-3F, 4F, -3F, 6F, 12F, 6F),
                PartPose.offset(-16F, -10F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(122, 81).addBox(-3F, -2F, -3F, 6F, 13F, 6F)
                        .texOffs(172, 131).addBox(-3.5F, 7F, -3.5F, 7F, 3F, 7F),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(48, 131).addBox(-3F, -2F, -3F, 6F, 5F, 6F),
                PartPose.offset(0F, 13F, 0F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(118, 56).addBox(-5F, -3F, -5F, 10F, 15F, 10F),
                PartPose.offset(-6.5F, 3F, 0F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(380, 56).addBox(-4F, -2F, -4F, 8F, 13F, 8F),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition footRight = shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(82, 117).addBox(-4F, -1F, -7F, 8F, 3F, 11F),
                PartPose.offset(0F, 11F, 0F));
        footRight.addOrReplaceChild("sandal_right",
                CubeListBuilder.create()
                        .texOffs(120, 117).addBox(-4.5F, 0F, -8F, 9F, 1F, 13F)
                        .texOffs(420, 151).addBox(-4.5F, -3.4F, -4F, 9F, 1F, 2F)
                        .texOffs(442, 151).addBox(-4.5F, -3.6F, 1F, 9F, 1F, 2F),
                PartPose.offset(0F, 2F, 0F));
        PartDefinition cup = handLeft.addOrReplaceChild("cup",
                CubeListBuilder.create()
                        .texOffs(492, 56).addBox(-1.5F, -5F, -1.5F, 3F, 9F, 3F)
                        .texOffs(224, 142).addBox(-4F, 4F, -4F, 8F, 1F, 8F)
                        .texOffs(164, 117).addBox(-6F, -7F, -6F, 12F, 2F, 12F)
                        .texOffs(72, 131).addBox(-8F, -16F, -8F, 16F, 9F, 2F)
                        .texOffs(108, 131).addBox(-8F, -16F, 6F, 16F, 9F, 2F)
                        .texOffs(412, 56).addBox(-8F, -16F, -6F, 2F, 9F, 12F)
                        .texOffs(440, 56).addBox(6F, -16F, -6F, 2F, 9F, 12F)
                        .texOffs(504, 56).addBox(-11F, -18F, -1F, 2F, 10F, 2F)
                        .texOffs(496, 101).addBox(9F, -18F, -1F, 2F, 10F, 2F)
                        .texOffs(312, 151).addBox(-10F, -18F, -1F, 3F, 2F, 2F)
                        .texOffs(322, 151).addBox(7F, -18F, -1F, 3F, 2F, 2F)
                        .texOffs(332, 151).addBox(-10F, -9F, -1F, 3F, 2F, 2F)
                        .texOffs(342, 151).addBox(7F, -9F, -1F, 3F, 2F, 2F),
                PartPose.offset(0F, 1F, -1F));
        cup.addOrReplaceChild("band_0",
                CubeListBuilder.create()
                        .texOffs(482, 151).addBox(-7F, 0F, -8.4F, 14F, 1F, 1F)
                        .texOffs(0, 157).addBox(-7F, 0F, 7.4F, 14F, 1F, 1F)
                        .texOffs(482, 81).addBox(-8.4F, 0F, -7F, 1F, 1F, 14F)
                        .texOffs(168, 101).addBox(7.4F, 0F, -7F, 1F, 1F, 14F),
                PartPose.offset(0F, -9F, 0F));
        cup.addOrReplaceChild("band_1",
                CubeListBuilder.create()
                        .texOffs(30, 157).addBox(-7F, 0F, -8.4F, 14F, 1F, 1F)
                        .texOffs(60, 157).addBox(-7F, 0F, 7.4F, 14F, 1F, 1F)
                        .texOffs(198, 101).addBox(-8.4F, 0F, -7F, 1F, 1F, 14F)
                        .texOffs(228, 101).addBox(7.4F, 0F, -7F, 1F, 1F, 14F),
                PartPose.offset(0F, -11F, 0F));
        cup.addOrReplaceChild("band_2",
                CubeListBuilder.create()
                        .texOffs(90, 157).addBox(-7F, 0F, -8.4F, 14F, 1F, 1F)
                        .texOffs(120, 157).addBox(-7F, 0F, 7.4F, 14F, 1F, 1F)
                        .texOffs(258, 101).addBox(-8.4F, 0F, -7F, 1F, 1F, 14F)
                        .texOffs(288, 101).addBox(7.4F, 0F, -7F, 1F, 1F, 14F),
                PartPose.offset(0F, -13F, 0F));
        cup.addOrReplaceChild("band_3",
                CubeListBuilder.create()
                        .texOffs(150, 157).addBox(-7F, 0F, -8.4F, 14F, 1F, 1F)
                        .texOffs(180, 157).addBox(-7F, 0F, 7.4F, 14F, 1F, 1F)
                        .texOffs(318, 101).addBox(-8.4F, 0F, -7F, 1F, 1F, 14F)
                        .texOffs(348, 101).addBox(7.4F, 0F, -7F, 1F, 1F, 14F),
                PartPose.offset(0F, -15F, 0F));
        cup.addOrReplaceChild("wine",
                CubeListBuilder.create()
                        .texOffs(146, 81).addBox(-6F, 0F, -6F, 12F, 7F, 12F),
                PartPose.offset(0F, -14F, 0F));
        handRight.addOrReplaceChild("hook",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1F, -34F, -1F, 2F, 54F, 2F)
                        .texOffs(294, 142).addBox(-1.5F, -36F, -1.5F, 3F, 5F, 3F)
                        .texOffs(500, 142).addBox(-1.5F, 18F, -1.5F, 3F, 3F, 3F)
                        .texOffs(322, 117).addBox(-1F, -44F, -1.5F, 2F, 9F, 3F)
                        .texOffs(306, 142).addBox(-1F, -46F, -5F, 2F, 3F, 5F)
                        .texOffs(492, 117).addBox(-1F, -47F, -11F, 2F, 3F, 7F)
                        .texOffs(256, 142).addBox(-1F, -46F, -15F, 2F, 4F, 5F)
                        .texOffs(320, 142).addBox(-1F, -43F, -17F, 2F, 5F, 3F)
                        .texOffs(504, 101).addBox(-1F, -39F, -17F, 2F, 3F, 2F)
                        .texOffs(470, 142).addBox(-1F, -42F, 1F, 2F, 3F, 4F),
                PartPose.offset(0F, 1F, 0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
