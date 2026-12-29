package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** The dark itself, thick enough to touch. */
public class FeltDarkModel extends EntityModel<LivingEntityRenderState> {
    public FeltDarkModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));

        PartDefinition hem = body.addOrReplaceChild("hem",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));

        hem.addOrReplaceChild("cloth11_r1",
                CubeListBuilder.create()
                        .texOffs(208, 23).addBox(-2.5F, -8.5F, -2.0F, 5.0F, 17.0F, 4.0F),
                PartPose.offsetAndRotation(-7.4359F, -9.5F, 5.3576F, 0.2404F, 5.5552F, 0.4441F));

        hem.addOrReplaceChild("cloth10_r1",
                CubeListBuilder.create()
                        .texOffs(170, 76).addBox(-2.5F, -5.5F, -2.0F, 5.0F, 11.0F, 4.0F),
                PartPose.offsetAndRotation(-10.8497F, -8.5F, 1.2092F, 0.0543F, 4.8608F, 0.5871F));

        hem.addOrReplaceChild("cloth9_r1",
                CubeListBuilder.create()
                        .texOffs(36, 32).addBox(-2.5F, -8.0F, -2.0F, 5.0F, 16.0F, 4.0F),
                PartPose.offsetAndRotation(-9.6563F, -8.0F, -3.5048F, -0.1573F, 4.1664F, 0.5371F));

        hem.addOrReplaceChild("cloth8_r1",
                CubeListBuilder.create()
                        .texOffs(76, 59).addBox(-2.5F, -6.5F, -2.0F, 5.0F, 13.0F, 4.0F),
                PartPose.offsetAndRotation(-4.414F, -10.5F, -6.5794F, -0.2953F, 3.472F, 0.3175F));

        hem.addOrReplaceChild("cloth7_r1",
                CubeListBuilder.create()
                        .texOffs(226, 22).addBox(-2.5F, -9.0F, -2.0F, 5.0F, 18.0F, 4.0F),
                PartPose.offsetAndRotation(2.4252F, -10.0F, -6.5766F, -0.2952F, 2.7776F, 0.0311F));

        hem.addOrReplaceChild("cloth6_r1",
                CubeListBuilder.create()
                        .texOffs(226, 44).addBox(-2.5F, -7.5F, -2.0F, 5.0F, 15.0F, 4.0F),
                PartPose.offsetAndRotation(7.6622F, -9.5F, -3.4976F, -0.157F, 2.0832F, -0.1883F));

        hem.addOrReplaceChild("cloth5_r1",
                CubeListBuilder.create()
                        .texOffs(24, 70).addBox(-2.5F, -6.0F, -2.0F, 5.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(8.8476F, -9.0F, 1.2174F, 0.0546F, 1.3888F, -0.238F));

        hem.addOrReplaceChild("cloth4_r1",
                CubeListBuilder.create()
                        .texOffs(208, 0).addBox(-2.5F, -9.5F, -2.0F, 5.0F, 19.0F, 4.0F),
                PartPose.offsetAndRotation(5.4269F, -9.5F, 5.3629F, 0.2407F, 0.6944F, -0.0947F));

        hem.addOrReplaceChild("cloth3_r1",
                CubeListBuilder.create()
                        .texOffs(36, 52).addBox(-2.5F, -7.0F, -2.0F, 5.0F, 14.0F, 4.0F),
                PartPose.offsetAndRotation(-1.0F, -9.0F, 7.0F, 0.3142F, 0.0F, 0.1745F));

        hem.addOrReplaceChild("cloth2_r1",
                CubeListBuilder.create()
                        .texOffs(206, 63).addBox(-5.0F, -6.0F, -4.5F, 10.0F, 12.0F, 9.0F),
                PartPose.offsetAndRotation(4.0F, -8.0F, -3.0F, -0.2793F, 0.0F, -0.4712F));

        hem.addOrReplaceChild("cloth1_r1",
                CubeListBuilder.create()
                        .texOffs(90, 83).addBox(-5.5F, -5.0F, -5.0F, 11.0F, 10.0F, 10.0F),
                PartPose.offsetAndRotation(-5.0F, -6.0F, 3.0F, 0.2443F, 0.0F, 0.4189F));

        hem.addOrReplaceChild("cloth0_r1",
                CubeListBuilder.create()
                        .texOffs(114, 56).addBox(-8.0F, -7.5F, -6.0F, 16.0F, 15.0F, 12.0F),
                PartPose.offsetAndRotation(-2.0F, -11.0F, 1.0F, 0.1571F, 0.0F, -0.2443F));

        PartDefinition low = hem.addOrReplaceChild("low",
                CubeListBuilder.create(),
                PartPose.offset(0F, -12F, 0F));

        low.addOrReplaceChild("cloth63_r1",
                CubeListBuilder.create()
                        .texOffs(102, 0).addBox(-3.5F, -10.5F, -2.5F, 7.0F, 21.0F, 5.0F),
                PartPose.offsetAndRotation(3.0F, -9.0F, -7.0F, 0.1571F, 0.0F, 0.4189F));

        low.addOrReplaceChild("cloth48_r1",
                CubeListBuilder.create()
                        .texOffs(78, 0).addBox(-3.0F, -11.0F, -3.0F, 6.0F, 22.0F, 6.0F),
                PartPose.offsetAndRotation(7.0F, -9.0F, 5.0F, -0.1571F, 0.0F, 0.2269F));

        low.addOrReplaceChild("cloth32_r1",
                CubeListBuilder.create()
                        .texOffs(78, 0).addBox(-3.0F, -11.0F, -3.0F, 6.0F, 22.0F, 6.0F),
                PartPose.offsetAndRotation(-7.0F, -9.0F, 5.0F, -0.1571F, 0.0F, -0.2269F));

        low.addOrReplaceChild("cloth28_r1",
                CubeListBuilder.create()
                        .texOffs(146, 24).addBox(-9.0F, -9.5F, -6.5F, 18.0F, 19.0F, 13.0F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, -0.1571F, 0.0F, 0.192F));

        PartDefinition high = low.addOrReplaceChild("high",
                CubeListBuilder.create(),
                PartPose.offset(0F, -15F, 0F));

        high.addOrReplaceChild("cloth62_r1",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-4.0F, -10.0F, -2.0F, 8.0F, 20.0F, 4.0F),
                PartPose.offsetAndRotation(-3.0F, -4.0F, -7.0F, -0.2094F, 0.0F, -0.4538F));

        high.addOrReplaceChild("cloth47_r1",
                CubeListBuilder.create()
                        .texOffs(102, 0).addBox(-3.5F, -10.5F, -2.5F, 7.0F, 21.0F, 5.0F),
                PartPose.offsetAndRotation(5.0F, -5.0F, 6.0F, 0.2793F, 0.0F, -0.3665F));

        high.addOrReplaceChild("cloth46_r1",
                CubeListBuilder.create()
                        .texOffs(0, 33).addBox(-3.5F, -8.5F, -5.5F, 7.0F, 17.0F, 11.0F),
                PartPose.offsetAndRotation(8.0F, -7.0F, 0.0F, 0.2094F, 0.0F, -0.5411F));

        high.addOrReplaceChild("cloth31_r1",
                CubeListBuilder.create()
                        .texOffs(102, 0).addBox(-3.5F, -10.5F, -2.5F, 7.0F, 21.0F, 5.0F),
                PartPose.offsetAndRotation(-5.0F, -5.0F, 6.0F, 0.2793F, 0.0F, 0.3665F));

        high.addOrReplaceChild("cloth30_r1",
                CubeListBuilder.create()
                        .texOffs(0, 33).addBox(-3.5F, -8.5F, -5.5F, 7.0F, 17.0F, 11.0F),
                PartPose.offsetAndRotation(-8.0F, -7.0F, 0.0F, 0.2094F, 0.0F, 0.5411F));

        high.addOrReplaceChild("cloth29_r1",
                CubeListBuilder.create()
                        .texOffs(54, 28).addBox(-8.5F, -9.0F, -6.5F, 17.0F, 18.0F, 13.0F),
                PartPose.offsetAndRotation(2.0F, -6.0F, 0.0F, 0.2094F, 0.0F, -0.2443F));

        PartDefinition crown = high.addOrReplaceChild("crown",
                CubeListBuilder.create(),
                PartPose.offset(0F, -14F, 0F));

        crown.addOrReplaceChild("cloth21_r1",
                CubeListBuilder.create()
                        .texOffs(54, 59).addBox(-3.5F, -7.0F, -2.0F, 7.0F, 14.0F, 4.0F),
                PartPose.offsetAndRotation(-2.0F, 0.0F, 6.0F, -0.384F, 0.0F, -0.4189F));

        crown.addOrReplaceChild("cloth20_r1",
                CubeListBuilder.create()
                        .texOffs(0, 61).addBox(-2.5F, -6.5F, -3.5F, 5.0F, 13.0F, 7.0F),
                PartPose.offsetAndRotation(5.0F, 0.0F, 3.0F, -0.192F, 0.0F, -0.6458F));

        crown.addOrReplaceChild("cloth19_r1",
                CubeListBuilder.create()
                        .texOffs(94, 59).addBox(-1.5F, -6.5F, -3.5F, 3.0F, 13.0F, 7.0F),
                PartPose.offsetAndRotation(-8.0F, -4.0F, -2.0F, 0.2967F, 0.0F, -0.2269F));

        crown.addOrReplaceChild("cloth18_r1",
                CubeListBuilder.create()
                        .texOffs(170, 56).addBox(-2.0F, -7.0F, -3.0F, 4.0F, 14.0F, 6.0F),
                PartPose.offsetAndRotation(3.0F, -4.0F, -4.0F, 0.3316F, 0.0F, -0.4363F));

        crown.addOrReplaceChild("void17_r1",
                CubeListBuilder.create()
                        .texOffs(0, 81).addBox(-4.0F, -4.5F, -2.0F, 8.0F, 9.0F, 4.0F),
                PartPose.offsetAndRotation(-3.0F, -6.0F, -6.0F, 0.1396F, 0.0F, -0.1745F));

        crown.addOrReplaceChild("cloth16_r1",
                CubeListBuilder.create()
                        .texOffs(244, 51).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(-5.0F, -11.0F, -12.0F, -0.2443F, 0.0F, -0.3142F));

        crown.addOrReplaceChild("cloth15_r1",
                CubeListBuilder.create()
                        .texOffs(162, 91).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F),
                PartPose.offsetAndRotation(-6.0F, -15.0F, -10.0F, -0.2443F, 0.0F, 0.3665F));

        crown.addOrReplaceChild("cloth14_r1",
                CubeListBuilder.create()
                        .texOffs(132, 83).addBox(-3.5F, -2.5F, -4.0F, 7.0F, 5.0F, 8.0F),
                PartPose.offsetAndRotation(-6.0F, -15.0F, -6.0F, 0.5934F, 0.0F, -0.3142F));

        crown.addOrReplaceChild("cloth13_r1",
                CubeListBuilder.create()
                        .texOffs(204, 84).addBox(-5.0F, -4.5F, -5.0F, 10.0F, 9.0F, 10.0F),
                PartPose.offsetAndRotation(-4.0F, -11.0F, -3.0F, 0.4538F, 0.0F, -0.5061F));

        crown.addOrReplaceChild("cloth12_r1",
                CubeListBuilder.create()
                        .texOffs(42, 77).addBox(-6.5F, -6.0F, -5.5F, 13.0F, 12.0F, 11.0F),
                PartPose.offsetAndRotation(-1.0F, -5.0F, 0.0F, 0.3316F, 0.0F, -0.2967F));

        PartDefinition fold_left = low.addOrReplaceChild("fold_left",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(9F, -2F, 0F, 0F, 1.3614F, 0F));

        fold_left.addOrReplaceChild("cloth55_r1",
                CubeListBuilder.create()
                        .texOffs(190, 56).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 14.0F, 4.0F),
                PartPose.offsetAndRotation(18.0F, 4.0F, 0.6F, 0.4189F, 0.0F, -0.2269F));

        fold_left.addOrReplaceChild("cloth54_r1",
                CubeListBuilder.create()
                        .texOffs(166, 0).addBox(-2.5F, -10.0F, -2.0F, 5.0F, 20.0F, 4.0F),
                PartPose.offsetAndRotation(12.0F, 4.0F, 0.6F, 0.4189F, 0.0F, -0.2967F));

        fold_left.addOrReplaceChild("cloth53_r1",
                CubeListBuilder.create()
                        .texOffs(126, 25).addBox(-3.0F, -9.0F, -2.0F, 6.0F, 18.0F, 4.0F),
                PartPose.offsetAndRotation(5.0F, 5.0F, 0.6F, 0.4189F, 0.0F, -0.2443F));

        fold_left.addOrReplaceChild("cloth52_r1",
                CubeListBuilder.create()
                        .texOffs(126, 0).addBox(-3.0F, -10.5F, -2.0F, 6.0F, 21.0F, 4.0F),
                PartPose.offsetAndRotation(20.0F, -4.0F, -0.4F, -0.2094F, 0.0F, 0.1222F));

        fold_left.addOrReplaceChild("cloth51_r1",
                CubeListBuilder.create()
                        .texOffs(168, 186).addBox(-4.0F, -7.0F, -2.0F, 8.0F, 19.0F, 4.0F)
                        .texOffs(168, 140).addBox(-1.25F, -12.0F, -1.5F, 5.0F, 8.0F, 3.0F),
                PartPose.offsetAndRotation(16.0F, -6.0F, -1.4F, -0.2094F, 0.0F, 0.2269F));

        fold_left.addOrReplaceChild("cloth50_r1",
                CubeListBuilder.create()
                        .texOffs(126, 186).addBox(-4.5F, -11.5F, -2.0F, 9.0F, 26.0F, 4.0F)
                        .texOffs(126, 140).addBox(-4.25F, -14.5F, -1.5F, 6.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(10.0F, -7.0F, -0.4F, -0.2094F, 0.0F, 0.192F));

        fold_left.addOrReplaceChild("cloth49_r1",
                CubeListBuilder.create()
                        .texOffs(26, 0).addBox(-5.0F, -14.0F, -2.0F, 10.0F, 28.0F, 4.0F),
                PartPose.offsetAndRotation(4.0F, -10.0F, -1.4F, -0.2094F, 0.0F, 0.1047F));

        PartDefinition edge_left = fold_left.addOrReplaceChild("edge_left",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(22F, 0F, 0F, 0F, 0.5236F, 0F));

        edge_left.addOrReplaceChild("cloth61_r1",
                CubeListBuilder.create()
                        .texOffs(244, 36).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offsetAndRotation(10.0F, 9.0F, 0.0F, 0.3316F, 0.0F, -0.2793F));

        edge_left.addOrReplaceChild("cloth60_r1",
                CubeListBuilder.create()
                        .texOffs(244, 0).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offsetAndRotation(3.0F, 7.0F, -1.0F, 0.3316F, 0.0F, -0.192F));

        edge_left.addOrReplaceChild("cloth59_r1",
                CubeListBuilder.create()
                        .texOffs(190, 74).addBox(-2.0F, -5.0F, -1.5F, 4.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(16.0F, 7.0F, 0.0F, 0.3316F, 0.0F, 0.4189F));

        edge_left.addOrReplaceChild("cloth58_r1",
                CubeListBuilder.create()
                        .texOffs(0, 218).addBox(-3.0F, -4.0F, -1.5F, 6.0F, 12.0F, 3.0F)
                        .texOffs(0, 164).addBox(-2.75F, -8.0F, -1.0F, 4.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(12.0F, 2.0F, -1.0F, -0.2443F, 0.0F, 0.3316F));

        edge_left.addOrReplaceChild("cloth57_r1",
                CubeListBuilder.create()
                        .texOffs(226, 0).addBox(-3.0F, -9.5F, -1.5F, 6.0F, 19.0F, 3.0F),
                PartPose.offsetAndRotation(7.0F, -1.0F, 0.0F, -0.2443F, 0.0F, 0.2094F));

        edge_left.addOrReplaceChild("cloth56_r1",
                CubeListBuilder.create()
                        .texOffs(146, 0).addBox(-3.5F, -10.5F, -1.5F, 7.0F, 21.0F, 3.0F),
                PartPose.offsetAndRotation(2.0F, -3.0F, 1.0F, -0.2443F, 0.0F, -0.0524F));

        PartDefinition fold_right = low.addOrReplaceChild("fold_right",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-9F, -2F, 0F, 0F, -1.3614F, 0F));

        fold_right.addOrReplaceChild("cloth39_r1",
                CubeListBuilder.create()
                        .texOffs(190, 56).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 14.0F, 4.0F),
                PartPose.offsetAndRotation(-18.0F, 5.0F, -0.6F, -0.4189F, 0.0F, 0.2269F));

        fold_right.addOrReplaceChild("cloth38_r1",
                CubeListBuilder.create()
                        .texOffs(166, 0).addBox(-2.5F, -10.0F, -2.0F, 5.0F, 20.0F, 4.0F),
                PartPose.offsetAndRotation(-12.0F, 5.0F, -0.6F, -0.4189F, 0.0F, 0.2967F));

        fold_right.addOrReplaceChild("cloth37_r1",
                CubeListBuilder.create()
                        .texOffs(126, 25).addBox(-3.0F, -9.0F, -2.0F, 6.0F, 18.0F, 4.0F),
                PartPose.offsetAndRotation(-5.0F, 6.0F, -0.6F, -0.4189F, 0.0F, 0.2443F));

        fold_right.addOrReplaceChild("cloth36_r1",
                CubeListBuilder.create()
                        .texOffs(126, 0).addBox(-3.0F, -10.5F, -2.0F, 6.0F, 21.0F, 4.0F),
                PartPose.offsetAndRotation(-20.0F, -3.0F, 0.4F, 0.2094F, 0.0F, -0.1222F));

        fold_right.addOrReplaceChild("cloth35_r1",
                CubeListBuilder.create()
                        .texOffs(42, 186).addBox(-4.0F, -6.0F, -2.0F, 8.0F, 18.0F, 4.0F)
                        .texOffs(42, 140).addBox(-3.75F, -12.0F, -1.5F, 5.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(-16.0F, -5.0F, 1.4F, 0.2094F, 0.0F, -0.2269F));

        fold_right.addOrReplaceChild("cloth34_r1",
                CubeListBuilder.create()
                        .texOffs(0, 186).addBox(-4.5F, -10.5F, -2.0F, 9.0F, 25.0F, 4.0F)
                        .texOffs(0, 140).addBox(-1.75F, -14.5F, -1.5F, 6.0F, 7.0F, 3.0F),
                PartPose.offsetAndRotation(-10.0F, -6.0F, 0.4F, 0.2094F, 0.0F, -0.192F));

        fold_right.addOrReplaceChild("cloth33_r1",
                CubeListBuilder.create()
                        .texOffs(26, 0).addBox(-5.0F, -14.0F, -2.0F, 10.0F, 28.0F, 4.0F),
                PartPose.offsetAndRotation(-4.0F, -9.0F, 1.4F, 0.2094F, 0.0F, -0.1047F));

        PartDefinition edge_right = fold_right.addOrReplaceChild("edge_right",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-22F, 0F, 0F, 0F, -0.5236F, 0F));

        edge_right.addOrReplaceChild("cloth45_r1",
                CubeListBuilder.create()
                        .texOffs(244, 36).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offsetAndRotation(-10.0F, 7.0F, 0.0F, -0.3316F, 0.0F, 0.2793F));

        edge_right.addOrReplaceChild("cloth44_r1",
                CubeListBuilder.create()
                        .texOffs(244, 0).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offsetAndRotation(-3.0F, 5.0F, 1.0F, -0.3316F, 0.0F, 0.192F));

        edge_right.addOrReplaceChild("cloth43_r1",
                CubeListBuilder.create()
                        .texOffs(190, 74).addBox(-2.0F, -5.0F, -1.5F, 4.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(-16.0F, 5.0F, 0.0F, -0.3316F, 0.0F, -0.4189F));

        edge_right.addOrReplaceChild("cloth42_r1",
                CubeListBuilder.create()
                        .texOffs(84, 186).addBox(-3.0F, -3.0F, -1.5F, 6.0F, 11.0F, 3.0F)
                        .texOffs(84, 140).addBox(-1.25F, -8.0F, -1.0F, 4.0F, 8.0F, 2.0F),
                PartPose.offsetAndRotation(-12.0F, 0.0F, 1.0F, 0.2443F, 0.0F, -0.3316F));

        edge_right.addOrReplaceChild("cloth41_r1",
                CubeListBuilder.create()
                        .texOffs(226, 0).addBox(-3.0F, -9.5F, -1.5F, 6.0F, 19.0F, 3.0F),
                PartPose.offsetAndRotation(-7.0F, -3.0F, 0.0F, 0.2443F, 0.0F, -0.2094F));

        edge_right.addOrReplaceChild("cloth40_r1",
                CubeListBuilder.create()
                        .texOffs(146, 0).addBox(-3.5F, -10.5F, -1.5F, 7.0F, 21.0F, 3.0F),
                PartPose.offsetAndRotation(-2.0F, -5.0F, -1.0F, 0.2443F, 0.0F, 0.0524F));

        PartDefinition wisp_0 = hem.addOrReplaceChild("wisp_0",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(14.0954F, -3F, 3.4202F, 0.11939F, 0F, -0.32801F));

        wisp_0.addOrReplaceChild("cloth22_r1",
                CubeListBuilder.create()
                        .texOffs(244, 19).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, -0.1571F));

        PartDefinition wisp_1 = hem.addOrReplaceChild("wisp_1",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(2.60472F, -3F, 9.84808F, 0.34376F, 0F, -0.060615F));

        wisp_1.addOrReplaceChild("cloth23_r1",
                CubeListBuilder.create()
                        .texOffs(244, 19).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, 0.1571F));

        PartDefinition wisp_2 = hem.addOrReplaceChild("wisp_2",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-11.4907F, -3F, 6.42788F, 0.22438F, 0F, 0.2674F));

        wisp_2.addOrReplaceChild("cloth24_r1",
                CubeListBuilder.create()
                        .texOffs(244, 19).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, -0.1571F));

        PartDefinition wisp_3 = hem.addOrReplaceChild("wisp_3",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-14.0954F, -3F, -3.4202F, -0.11939F, 0F, 0.32801F));

        wisp_3.addOrReplaceChild("cloth25_r1",
                CubeListBuilder.create()
                        .texOffs(244, 19).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, 0.1571F));

        PartDefinition wisp_4 = hem.addOrReplaceChild("wisp_4",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-2.60472F, -3F, -9.84808F, -0.34376F, 0F, 0.060615F));

        wisp_4.addOrReplaceChild("cloth26_r1",
                CubeListBuilder.create()
                        .texOffs(244, 19).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, -0.1571F));

        PartDefinition wisp_5 = hem.addOrReplaceChild("wisp_5",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(11.4907F, -3F, -6.42788F, -0.22438F, 0F, -0.2674F));

        wisp_5.addOrReplaceChild("cloth27_r1",
                CubeListBuilder.create()
                        .texOffs(244, 19).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, 0.1571F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
