package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A crab that wears a house. */
public class HermitBathhouseModel extends EntityModel<LivingEntityRenderState> {
    public HermitBathhouseModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, -16F, 0F));
        PartDefinition crab = body.addOrReplaceChild("crab",
                CubeListBuilder.create()
                        .texOffs(72, 0).addBox(-17.0F, -7.0F, -14.0F, 34.0F, 15.0F, 28.0F)
                        .texOffs(258, 81).addBox(-12.0F, 5.8F, -12.0F, 24.0F, 5.0F, 22.0F)
                        .texOffs(94, 136).addBox(-7.0F, -3.0F, -18.0F, 14.0F, 12.0F, 7.0F),
                PartPose.offset(0F, 0F, -20F));
        crab.addOrReplaceChild("crab_red",
                CubeListBuilder.create()
                        .texOffs(500, 136).addBox(-1.5F, -4.5F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(-5.5F, 8.5F, -19.5F, -0.5411F, 0.0F, -0.5585F));
        crab.addOrReplaceChild("crab_bone",
                CubeListBuilder.create()
                        .texOffs(268, 156).addBox(-2.0F, -4.5F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offsetAndRotation(-3.0F, 3.5F, -18.0F, 0.1745F, 0.0F, -0.4014F));
        crab.addOrReplaceChild("crab_ridge",
                CubeListBuilder.create()
                        .texOffs(248, 136).addBox(-4.5F, -4.5F, -4.0F, 9.0F, 9.0F, 8.0F),
                PartPose.offsetAndRotation(-8.5F, -0.5F, -15.0F, 0.0F, 0.3142F, -0.4189F));
        crab.addOrReplaceChild("crab_shield",
                CubeListBuilder.create()
                        .texOffs(270, 0).addBox(-4.5F, -7.0F, -13.0F, 9.0F, 14.0F, 26.0F),
                PartPose.offsetAndRotation(-15.5F, -1.0F, -1.35F, 0.0F, 0.0F, -0.3142F));
        crab.addOrReplaceChild("crab_red_1",
                CubeListBuilder.create()
                        .texOffs(500, 136).addBox(-1.5F, -4.5F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(5.5F, 8.5F, -19.5F, -0.5411F, 0.0F, 0.5585F));
        crab.addOrReplaceChild("crab_bone_1",
                CubeListBuilder.create()
                        .texOffs(268, 156).addBox(-2.0F, -4.5F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offsetAndRotation(3.0F, 3.5F, -18.0F, 0.1745F, 0.0F, 0.4014F));
        crab.addOrReplaceChild("crab_ridge_1",
                CubeListBuilder.create()
                        .texOffs(248, 136).addBox(-4.5F, -4.5F, -4.0F, 9.0F, 9.0F, 8.0F),
                PartPose.offsetAndRotation(8.5F, -0.5F, -15.0F, 0.0F, -0.3142F, 0.4189F));
        crab.addOrReplaceChild("crab_shield_1",
                CubeListBuilder.create()
                        .texOffs(270, 0).addBox(-4.5F, -7.0F, -13.0F, 9.0F, 14.0F, 26.0F),
                PartPose.offsetAndRotation(15.5F, -1.0F, -1.35F, 0.0F, 0.0F, 0.3142F));
        crab.addOrReplaceChild("crab_ridge_2",
                CubeListBuilder.create()
                        .texOffs(470, 136).addBox(-4.0F, -4.5F, -3.5F, 8.0F, 9.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, -5.5F, -14.5F, -0.384F, 0.0F, 0.0F));
        crab.addOrReplaceChild("crab_shield_2",
                CubeListBuilder.create()
                        .texOffs(214, 46).addBox(-14.0F, -3.5F, -12.0F, 28.0F, 7.0F, 24.0F),
                PartPose.offsetAndRotation(0.0F, -7.5F, -1.0F, -0.1047F, 0.0F, 0.0349F));

        PartDefinition stalk_left = crab.addOrReplaceChild("stalk_left",
                CubeListBuilder.create()
                        .texOffs(456, 111).addBox(-1.5F, -17.0F, -1.5F, 3.0F, 18.0F, 3.0F)
                        .texOffs(284, 156).addBox(-2.5F, -6.0F, -2.5F, 5.0F, 8.0F, 5.0F),
                PartPose.offsetAndRotation(6F, -8F, -13F, 0.27925F, 0F, 0.20944F));

        PartDefinition eye_left = stalk_left.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(304, 156).addBox(-4.0F, -4.0F, -3.0F, 8.0F, 6.0F, 7.0F)
                        .texOffs(138, 156).addBox(-3.5F, -7.0F, -4.0F, 7.0F, 7.0F, 7.0F),
                PartPose.offset(0F, -16F, 0F));
        eye_left.addOrReplaceChild("eye_left_ridge",
                CubeListBuilder.create()
                        .texOffs(192, 172).addBox(-3.0F, -1.5F, -2.5F, 6.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -6.5F, -0.5F, 0.0F, 0.0F, -0.2094F));
        crab.addOrReplaceChild("feeler_left",
                CubeListBuilder.create()
                        .texOffs(430, 0).addBox(-0.5F, -0.5F, -34.0F, 1.0F, 1.0F, 35.0F)
                        .texOffs(32, 156).addBox(-1.5F, -1.5F, -10.0F, 3.0F, 3.0F, 12.0F),
                PartPose.offsetAndRotation(10F, -4F, -17F, -0.41888F, -0.41888F, 0F));

        PartDefinition leg_0_left = crab.addOrReplaceChild("leg_0_left",
                CubeListBuilder.create()
                        .texOffs(282, 136).addBox(-3.0F, -5.0F, -3.5F, 49.0F, 10.0F, 7.0F),
                PartPose.offsetAndRotation(16F, 2F, -8F, 0F, 0.5236F, -0.62832F));
        leg_0_left.addOrReplaceChild("leg_0_left_cuff",
                CubeListBuilder.create()
                        .texOffs(218, 111).addBox(-6.0F, -6.5F, -5.0F, 12.0F, 13.0F, 10.0F),
                PartPose.offsetAndRotation(44.0F, -1.0F, 0.0F, 0.0F, 0.0F, -0.1745F));
        leg_0_left.addOrReplaceChild("leg_0_left_ridge",
                CubeListBuilder.create()
                        .texOffs(90, 172).addBox(-18.0F, -2.5F, -2.5F, 36.0F, 5.0F, 5.0F),
                PartPose.offsetAndRotation(23.0F, -4.5F, 0.0F, 0.0F, 0.0F, -0.1047F));

        PartDefinition shin_0_left = leg_0_left.addOrReplaceChild("shin_0_left",
                CubeListBuilder.create()
                        .texOffs(166, 156).addBox(-2.0F, -4.0F, -3.0F, 45.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin_0_left.addOrReplaceChild("shin_0_left_cuff",
                CubeListBuilder.create()
                        .texOffs(168, 136).addBox(-6.0F, -5.0F, -4.0F, 12.0F, 10.0F, 8.0F),
                PartPose.offsetAndRotation(39.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1571F));
        shin_0_left.addOrReplaceChild("shin_0_left_ridge",
                CubeListBuilder.create()
                        .texOffs(214, 172).addBox(-16.0F, -2.0F, -2.0F, 32.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(18.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.1047F));

        PartDefinition toe_0_left = shin_0_left.addOrReplaceChild("toe_0_left",
                CubeListBuilder.create()
                        .texOffs(0, 172).addBox(-2.0F, -3.0F, -2.5F, 20.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        toe_0_left.addOrReplaceChild("toe_0_left_point",
                CubeListBuilder.create()
                        .texOffs(340, 172).addBox(-5.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(29.0F, 0.2F, 0.0F, 0.0F, 0.0F, 0.192F));
        toe_0_left.addOrReplaceChild("toe_0_left_bone",
                CubeListBuilder.create()
                        .texOffs(304, 172).addBox(-7.5F, -2.0F, -1.5F, 15.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(20.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1047F));

        PartDefinition leg_1_left = crab.addOrReplaceChild("leg_1_left",
                CubeListBuilder.create()
                        .texOffs(282, 136).addBox(-3.0F, -4.88F, -3.5F, 49.0F, 10.0F, 7.0F),
                PartPose.offsetAndRotation(16F, 2F, 0F, 0F, 0.13963F, -0.62832F));
        leg_1_left.addOrReplaceChild("leg_1_left_cuff",
                CubeListBuilder.create()
                        .texOffs(218, 111).addBox(-6.0F, -6.5F, -5.0F, 12.0F, 13.0F, 10.0F),
                PartPose.offsetAndRotation(44.0F, -1.0F, 0.0F, 0.0F, 0.0F, -0.1745F));
        leg_1_left.addOrReplaceChild("leg_1_left_ridge",
                CubeListBuilder.create()
                        .texOffs(90, 172).addBox(-18.0F, -2.5F, -2.5F, 36.0F, 5.0F, 5.0F),
                PartPose.offsetAndRotation(23.0F, -4.5F, 0.0F, 0.0F, 0.0F, -0.1047F));

        PartDefinition shin_1_left = leg_1_left.addOrReplaceChild("shin_1_left",
                CubeListBuilder.create()
                        .texOffs(166, 156).addBox(-2.0F, -4.0F, -3.0F, 45.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin_1_left.addOrReplaceChild("shin_1_left_cuff",
                CubeListBuilder.create()
                        .texOffs(168, 136).addBox(-6.0F, -5.0F, -4.0F, 12.0F, 10.0F, 8.0F),
                PartPose.offsetAndRotation(39.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1571F));
        shin_1_left.addOrReplaceChild("shin_1_left_ridge",
                CubeListBuilder.create()
                        .texOffs(214, 172).addBox(-16.0F, -2.0F, -2.0F, 32.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(18.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.1047F));

        PartDefinition toe_1_left = shin_1_left.addOrReplaceChild("toe_1_left",
                CubeListBuilder.create()
                        .texOffs(0, 172).addBox(-2.0F, -3.0F, -2.5F, 20.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        toe_1_left.addOrReplaceChild("toe_1_left_point",
                CubeListBuilder.create()
                        .texOffs(340, 172).addBox(-5.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(29.0F, 0.2F, 0.0F, 0.0F, 0.0F, 0.192F));
        toe_1_left.addOrReplaceChild("toe_1_left_bone",
                CubeListBuilder.create()
                        .texOffs(304, 172).addBox(-7.5F, -2.0F, -1.5F, 15.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(20.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1047F));

        PartDefinition leg_2_left = crab.addOrReplaceChild("leg_2_left",
                CubeListBuilder.create()
                        .texOffs(282, 136).addBox(-3.0F, -4.76F, -3.5F, 49.0F, 10.0F, 7.0F),
                PartPose.offsetAndRotation(16F, 2F, 8F, 0F, -0.24435F, -0.62832F));
        leg_2_left.addOrReplaceChild("leg_2_left_ridge", CubeListBuilder.create(), PartPose.offsetAndRotation(23.0F, -4.5F, 0.0F, 0.0F, 0.0F, -0.1047F));
        leg_2_left.addOrReplaceChild("leg_2_left_cuff",
                CubeListBuilder.create()
                        .texOffs(218, 111).addBox(-6.0F, -6.5F, -5.0F, 12.0F, 13.0F, 10.0F),
                PartPose.offsetAndRotation(44.0F, -1.0F, 0.0F, 0.0F, 0.0F, -0.1745F));

        PartDefinition shin_2_left = leg_2_left.addOrReplaceChild("shin_2_left",
                CubeListBuilder.create()
                        .texOffs(166, 156).addBox(-2.0F, -4.0F, -3.0F, 45.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin_2_left.addOrReplaceChild("shin_2_left_cuff",
                CubeListBuilder.create()
                        .texOffs(168, 136).addBox(-6.0F, -5.0F, -4.0F, 12.0F, 10.0F, 8.0F),
                PartPose.offsetAndRotation(39.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1571F));
        shin_2_left.addOrReplaceChild("shin_2_left_ridge",
                CubeListBuilder.create()
                        .texOffs(214, 172).addBox(-16.0F, -2.0F, -2.0F, 32.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(18.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.1047F));

        PartDefinition toe_2_left = shin_2_left.addOrReplaceChild("toe_2_left",
                CubeListBuilder.create()
                        .texOffs(0, 172).addBox(-2.0F, -3.0F, -2.5F, 20.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        toe_2_left.addOrReplaceChild("toe_2_left_point",
                CubeListBuilder.create()
                        .texOffs(340, 172).addBox(-5.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(29.0F, 0.2F, 0.0F, 0.0F, 0.0F, 0.192F));
        toe_2_left.addOrReplaceChild("toe_2_left_bone",
                CubeListBuilder.create()
                        .texOffs(304, 172).addBox(-7.5F, -2.0F, -1.5F, 15.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(20.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1047F));

        PartDefinition leg_3_left = crab.addOrReplaceChild("leg_3_left",
                CubeListBuilder.create()
                        .texOffs(282, 136).addBox(-3.0F, -4.64F, -3.5F, 49.0F, 10.0F, 7.0F),
                PartPose.offsetAndRotation(16F, 2F, 16F, 0F, -0.62832F, -0.62832F));
        leg_3_left.addOrReplaceChild("leg_3_left_ridge", CubeListBuilder.create(), PartPose.offsetAndRotation(23.0F, -4.5F, 0.0F, 0.0F, 0.0F, -0.1047F));
        leg_3_left.addOrReplaceChild("leg_3_left_cuff",
                CubeListBuilder.create()
                        .texOffs(218, 111).addBox(-6.0F, -6.5F, -5.0F, 12.0F, 13.0F, 10.0F),
                PartPose.offsetAndRotation(44.0F, -1.0F, 0.0F, 0.0F, 0.0F, -0.1745F));

        PartDefinition shin_3_left = leg_3_left.addOrReplaceChild("shin_3_left",
                CubeListBuilder.create()
                        .texOffs(166, 156).addBox(-2.0F, -4.0F, -3.0F, 45.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(45F, 0F, 0F, 0F, 0F, 1.5708F));
        shin_3_left.addOrReplaceChild("shin_3_left_cuff",
                CubeListBuilder.create()
                        .texOffs(168, 136).addBox(-6.0F, -5.0F, -4.0F, 12.0F, 10.0F, 8.0F),
                PartPose.offsetAndRotation(39.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1571F));
        shin_3_left.addOrReplaceChild("shin_3_left_ridge",
                CubeListBuilder.create()
                        .texOffs(214, 172).addBox(-16.0F, -2.0F, -2.0F, 32.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(18.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.1047F));

        PartDefinition toe_3_left = shin_3_left.addOrReplaceChild("toe_3_left",
                CubeListBuilder.create()
                        .texOffs(0, 172).addBox(-2.0F, -3.0F, -2.5F, 20.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(41F, 0F, 0F, 0F, 0F, 0.24435F));
        toe_3_left.addOrReplaceChild("toe_3_left_point",
                CubeListBuilder.create()
                        .texOffs(340, 172).addBox(-5.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(29.0F, 0.2F, 0.0F, 0.0F, 0.0F, 0.192F));
        toe_3_left.addOrReplaceChild("toe_3_left_bone",
                CubeListBuilder.create()
                        .texOffs(304, 172).addBox(-7.5F, -2.0F, -1.5F, 15.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(20.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1047F));

        PartDefinition stalk_right = crab.addOrReplaceChild("stalk_right",
                CubeListBuilder.create()
                        .texOffs(456, 111).addBox(-1.5F, -17.0F, -1.5F, 3.0F, 18.0F, 3.0F)
                        .texOffs(284, 156).addBox(-2.5F, -6.0F, -2.5F, 5.0F, 8.0F, 5.0F),
                PartPose.offsetAndRotation(-6F, -8F, -13F, 0.27925F, 0F, -0.20944F));

        PartDefinition eye_right = stalk_right.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(304, 156).addBox(-4.0F, -4.0F, -3.0F, 8.0F, 6.0F, 7.0F)
                        .texOffs(138, 156).addBox(-3.5F, -7.0F, -4.0F, 7.0F, 7.0F, 7.0F),
                PartPose.offset(0F, -16F, 0F));
        eye_right.addOrReplaceChild("eye_right_ridge",
                CubeListBuilder.create()
                        .texOffs(192, 172).addBox(-3.0F, -1.5F, -2.5F, 6.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -6.5F, -0.5F, 0.0F, 0.0F, 0.2094F));
        crab.addOrReplaceChild("feeler_right",
                CubeListBuilder.create()
                        .texOffs(430, 0).addBox(-0.5F, -0.5F, -34.0F, 1.0F, 1.0F, 35.0F)
                        .texOffs(32, 156).addBox(-1.5F, -1.5F, -10.0F, 3.0F, 3.0F, 12.0F),
                PartPose.offsetAndRotation(-10F, -4F, -17F, -0.41888F, 0.41888F, 0F));

        PartDefinition leg_0_right = crab.addOrReplaceChild("leg_0_right",
                CubeListBuilder.create()
                        .texOffs(282, 136).addBox(-46.0F, -5.0F, -3.5F, 49.0F, 10.0F, 7.0F),
                PartPose.offsetAndRotation(-16F, 2F, -8F, 0F, -0.5236F, 0.62832F));
        leg_0_right.addOrReplaceChild("leg_0_right_cuff",
                CubeListBuilder.create()
                        .texOffs(218, 111).addBox(-6.0F, -6.5F, -5.0F, 12.0F, 13.0F, 10.0F),
                PartPose.offsetAndRotation(-44.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.1745F));
        leg_0_right.addOrReplaceChild("leg_0_right_ridge",
                CubeListBuilder.create()
                        .texOffs(90, 172).addBox(-18.0F, -2.5F, -2.5F, 36.0F, 5.0F, 5.0F),
                PartPose.offsetAndRotation(-23.0F, -4.5F, 0.0F, 0.0F, 0.0F, 0.1047F));

        PartDefinition shin_0_right = leg_0_right.addOrReplaceChild("shin_0_right",
                CubeListBuilder.create()
                        .texOffs(166, 156).addBox(-43.0F, -4.0F, -3.0F, 45.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin_0_right.addOrReplaceChild("shin_0_right_cuff",
                CubeListBuilder.create()
                        .texOffs(168, 136).addBox(-6.0F, -5.0F, -4.0F, 12.0F, 10.0F, 8.0F),
                PartPose.offsetAndRotation(-39.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1571F));
        shin_0_right.addOrReplaceChild("shin_0_right_ridge",
                CubeListBuilder.create()
                        .texOffs(214, 172).addBox(-16.0F, -2.0F, -2.0F, 32.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(-18.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.1047F));

        PartDefinition toe_0_right = shin_0_right.addOrReplaceChild("toe_0_right",
                CubeListBuilder.create()
                        .texOffs(0, 172).addBox(-18.0F, -3.0F, -2.5F, 20.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        toe_0_right.addOrReplaceChild("toe_0_right_point",
                CubeListBuilder.create()
                        .texOffs(340, 172).addBox(-5.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-29.0F, 0.2F, 0.0F, 0.0F, 0.0F, -0.192F));
        toe_0_right.addOrReplaceChild("toe_0_right_bone",
                CubeListBuilder.create()
                        .texOffs(304, 172).addBox(-7.5F, -2.0F, -1.5F, 15.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(-20.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1047F));

        PartDefinition leg_1_right = crab.addOrReplaceChild("leg_1_right",
                CubeListBuilder.create()
                        .texOffs(282, 136).addBox(-46.0F, -4.88F, -3.5F, 49.0F, 10.0F, 7.0F),
                PartPose.offsetAndRotation(-16F, 2F, 0F, 0F, -0.13963F, 0.62832F));
        leg_1_right.addOrReplaceChild("leg_1_right_cuff",
                CubeListBuilder.create()
                        .texOffs(218, 111).addBox(-6.0F, -6.5F, -5.0F, 12.0F, 13.0F, 10.0F),
                PartPose.offsetAndRotation(-44.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.1745F));
        leg_1_right.addOrReplaceChild("leg_1_right_ridge",
                CubeListBuilder.create()
                        .texOffs(90, 172).addBox(-18.0F, -2.5F, -2.5F, 36.0F, 5.0F, 5.0F),
                PartPose.offsetAndRotation(-23.0F, -4.5F, 0.0F, 0.0F, 0.0F, 0.1047F));

        PartDefinition shin_1_right = leg_1_right.addOrReplaceChild("shin_1_right",
                CubeListBuilder.create()
                        .texOffs(166, 156).addBox(-43.0F, -4.0F, -3.0F, 45.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin_1_right.addOrReplaceChild("shin_1_right_cuff",
                CubeListBuilder.create()
                        .texOffs(168, 136).addBox(-6.0F, -5.0F, -4.0F, 12.0F, 10.0F, 8.0F),
                PartPose.offsetAndRotation(-39.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1571F));
        shin_1_right.addOrReplaceChild("shin_1_right_ridge",
                CubeListBuilder.create()
                        .texOffs(214, 172).addBox(-16.0F, -2.0F, -2.0F, 32.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(-18.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.1047F));

        PartDefinition toe_1_right = shin_1_right.addOrReplaceChild("toe_1_right",
                CubeListBuilder.create()
                        .texOffs(0, 172).addBox(-18.0F, -3.0F, -2.5F, 20.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        toe_1_right.addOrReplaceChild("toe_1_right_point",
                CubeListBuilder.create()
                        .texOffs(340, 172).addBox(-5.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-29.0F, 0.2F, 0.0F, 0.0F, 0.0F, -0.192F));
        toe_1_right.addOrReplaceChild("toe_1_right_bone",
                CubeListBuilder.create()
                        .texOffs(304, 172).addBox(-7.5F, -2.0F, -1.5F, 15.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(-20.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1047F));

        PartDefinition leg_2_right = crab.addOrReplaceChild("leg_2_right",
                CubeListBuilder.create()
                        .texOffs(282, 136).addBox(-46.0F, -4.76F, -3.5F, 49.0F, 10.0F, 7.0F),
                PartPose.offsetAndRotation(-16F, 2F, 8F, 0F, 0.24435F, 0.62832F));
        leg_2_right.addOrReplaceChild("leg_2_right_ridge", CubeListBuilder.create(), PartPose.offsetAndRotation(-23.0F, -4.5F, 0.0F, 0.0F, 0.0F, 0.1047F));
        leg_2_right.addOrReplaceChild("leg_2_right_cuff",
                CubeListBuilder.create()
                        .texOffs(218, 111).addBox(-6.0F, -6.5F, -5.0F, 12.0F, 13.0F, 10.0F),
                PartPose.offsetAndRotation(-44.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

        PartDefinition shin_2_right = leg_2_right.addOrReplaceChild("shin_2_right",
                CubeListBuilder.create()
                        .texOffs(166, 156).addBox(-43.0F, -4.0F, -3.0F, 45.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin_2_right.addOrReplaceChild("shin_2_right_cuff",
                CubeListBuilder.create()
                        .texOffs(168, 136).addBox(-6.0F, -5.0F, -4.0F, 12.0F, 10.0F, 8.0F),
                PartPose.offsetAndRotation(-39.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1571F));
        shin_2_right.addOrReplaceChild("shin_2_right_ridge",
                CubeListBuilder.create()
                        .texOffs(214, 172).addBox(-16.0F, -2.0F, -2.0F, 32.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(-18.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.1047F));

        PartDefinition toe_2_right = shin_2_right.addOrReplaceChild("toe_2_right",
                CubeListBuilder.create()
                        .texOffs(0, 172).addBox(-18.0F, -3.0F, -2.5F, 20.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        toe_2_right.addOrReplaceChild("toe_2_right_point",
                CubeListBuilder.create()
                        .texOffs(340, 172).addBox(-5.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-29.0F, 0.2F, 0.0F, 0.0F, 0.0F, -0.192F));
        toe_2_right.addOrReplaceChild("toe_2_right_bone",
                CubeListBuilder.create()
                        .texOffs(304, 172).addBox(-7.5F, -2.0F, -1.5F, 15.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(-20.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1047F));

        PartDefinition leg_3_right = crab.addOrReplaceChild("leg_3_right",
                CubeListBuilder.create()
                        .texOffs(282, 136).addBox(-46.0F, -4.64F, -3.5F, 49.0F, 10.0F, 7.0F),
                PartPose.offsetAndRotation(-16F, 2F, 16F, 0F, 0.62832F, 0.62832F));
        leg_3_right.addOrReplaceChild("leg_3_right_ridge", CubeListBuilder.create(), PartPose.offsetAndRotation(-23.0F, -4.5F, 0.0F, 0.0F, 0.0F, 0.1047F));
        leg_3_right.addOrReplaceChild("leg_3_right_cuff",
                CubeListBuilder.create()
                        .texOffs(218, 111).addBox(-6.0F, -6.5F, -5.0F, 12.0F, 13.0F, 10.0F),
                PartPose.offsetAndRotation(-44.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

        PartDefinition shin_3_right = leg_3_right.addOrReplaceChild("shin_3_right",
                CubeListBuilder.create()
                        .texOffs(166, 156).addBox(-43.0F, -4.0F, -3.0F, 45.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(-45F, 0F, 0F, 0F, 0F, -1.5708F));
        shin_3_right.addOrReplaceChild("shin_3_right_cuff",
                CubeListBuilder.create()
                        .texOffs(168, 136).addBox(-6.0F, -5.0F, -4.0F, 12.0F, 10.0F, 8.0F),
                PartPose.offsetAndRotation(-39.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1571F));
        shin_3_right.addOrReplaceChild("shin_3_right_ridge",
                CubeListBuilder.create()
                        .texOffs(214, 172).addBox(-16.0F, -2.0F, -2.0F, 32.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(-18.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.1047F));

        PartDefinition toe_3_right = shin_3_right.addOrReplaceChild("toe_3_right",
                CubeListBuilder.create()
                        .texOffs(0, 172).addBox(-18.0F, -3.0F, -2.5F, 20.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(-41F, 0F, 0F, 0F, 0F, -0.24435F));
        toe_3_right.addOrReplaceChild("toe_3_right_point",
                CubeListBuilder.create()
                        .texOffs(340, 172).addBox(-5.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-29.0F, 0.2F, 0.0F, 0.0F, 0.0F, -0.192F));
        toe_3_right.addOrReplaceChild("toe_3_right_bone",
                CubeListBuilder.create()
                        .texOffs(304, 172).addBox(-7.5F, -2.0F, -1.5F, 15.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(-20.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1047F));

        PartDefinition arm = crab.addOrReplaceChild("arm",
                CubeListBuilder.create()
                        .texOffs(0, 46).addBox(-3.0F, -5.0F, -20.0F, 11.0F, 11.0F, 24.0F)
                        .texOffs(304, 111).addBox(-4.0F, -6.0F, -21.0F, 13.0F, 13.0F, 9.0F),
                PartPose.offsetAndRotation(15F, 1F, -13F, 0F, -0.59341F, 0F));

        PartDefinition great_claw = arm.addOrReplaceChild("great_claw",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.0F, -13.0F, -19.0F, 16.0F, 22.0F, 20.0F),
                PartPose.offsetAndRotation(3F, 0F, -19F, 0F, 0.87266F, 0F));
        great_claw.addOrReplaceChild("great_claw_shield", CubeListBuilder.create(), PartPose.offsetAndRotation(1.0F, -10.0F, -11.5F, -0.2094F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_ridge_3", CubeListBuilder.create(), PartPose.offsetAndRotation(1.0F, 9.0F, -8.5F, 0.1745F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_palm", CubeListBuilder.create(), PartPose.offsetAndRotation(1.0F, -6.5F, -20.5F, -0.4014F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_red", CubeListBuilder.create(), PartPose.offsetAndRotation(1.0F, -15.0F, -27.5F, -0.0873F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_bone_1", CubeListBuilder.create(), PartPose.offsetAndRotation(1.0F, -14.5F, -33.5F, 0.4014F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_point", CubeListBuilder.create(), PartPose.offsetAndRotation(1.0F, -10.5F, -37.0F, 0.3316F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_bone", CubeListBuilder.create(), PartPose.offsetAndRotation(1.0F, -9.5F, -30.0F, 0.2094F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_ridge_2", CubeListBuilder.create(), PartPose.offsetAndRotation(-6.4F, -9.5F, -9.0F, 0.4363F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_ridge_1", CubeListBuilder.create(), PartPose.offsetAndRotation(-6.4F, -2.5F, -7.0F, 0.4363F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_ridge", CubeListBuilder.create(), PartPose.offsetAndRotation(-6.4F, 4.5F, -5.0F, 0.4363F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_grit",
                CubeListBuilder.create()
                        .texOffs(220, 29).addBox(-3.0F, -2.5F, -3.0F, 6.0F, 5.0F, 6.0F),
                PartPose.offsetAndRotation(1.0F, -10.0F, -30.0F, 0.2094F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_grit_1",
                CubeListBuilder.create()
                        .texOffs(220, 29).addBox(-3.0F, -2.5F, -3.0F, 6.0F, 5.0F, 6.0F),
                PartPose.offsetAndRotation(1.0F, -8.0F, -23.0F, -0.2094F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_hooktip",
                CubeListBuilder.create()
                        .texOffs(196, 29).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(1.3F, -8.0F, -37.0F, -0.2094F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_knuckle",
                CubeListBuilder.create()
                        .texOffs(0, 135).addBox(-4.0F, -4.5F, -5.5F, 8.0F, 9.0F, 11.0F),
                PartPose.offsetAndRotation(1.0F, -14.0F, -33.0F, 0.4189F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_finger",
                CubeListBuilder.create()
                        .texOffs(452, 36).addBox(-5.0F, -5.0F, -9.5F, 10.0F, 10.0F, 19.0F),
                PartPose.offsetAndRotation(1.0F, -15.0F, -25.0F, -0.192F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_bridge",
                CubeListBuilder.create()
                        .texOffs(0, 111).addBox(-7.0F, -7.0F, -5.0F, 14.0F, 14.0F, 10.0F),
                PartPose.offsetAndRotation(1.25F, 4.0F, -16.0F, 0.3142F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_bridge_1",
                CubeListBuilder.create()
                        .texOffs(0, 111).addBox(-7.0F, -7.0F, -5.0F, 14.0F, 14.0F, 10.0F),
                PartPose.offsetAndRotation(1.0F, -7.0F, -17.0F, -0.4189F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_cheek",
                CubeListBuilder.create()
                        .texOffs(196, 0).addBox(-9.0F, -7.5F, -7.0F, 18.0F, 15.0F, 14.0F),
                PartPose.offsetAndRotation(1.0F, -2.0F, -10.0F, -0.4712F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_cap",
                CubeListBuilder.create()
                        .texOffs(340, 176).addBox(-5.5F, -4.0F, -7.0F, 11.0F, 8.0F, 14.0F),
                PartPose.offsetAndRotation(1.0F, 11.0F, -14.0F, 0.1571F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_cap_1",
                CubeListBuilder.create()
                        .texOffs(340, 176).addBox(-5.5F, -4.0F, -7.0F, 11.0F, 8.0F, 14.0F),
                PartPose.offsetAndRotation(1.0F, -15.0F, -14.0F, -0.1571F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_edge",
                CubeListBuilder.create()
                        .texOffs(412, 168).addBox(-6.5F, -5.0F, -7.5F, 13.0F, 10.0F, 15.0F),
                PartPose.offsetAndRotation(1.0F, 7.0F, -8.0F, 0.576F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_edge_1",
                CubeListBuilder.create()
                        .texOffs(412, 168).addBox(-6.5F, -5.0F, -7.5F, 13.0F, 10.0F, 15.0F),
                PartPose.offsetAndRotation(1.0F, -11.0F, -8.0F, -0.576F, 0.0F, 0.0F));
        great_claw.addOrReplaceChild("great_claw_back",
                CubeListBuilder.create()
                        .texOffs(318, 40).addBox(-6.0F, -7.5F, -6.5F, 12.0F, 15.0F, 13.0F),
                PartPose.offsetAndRotation(1.0F, -2.0F, -2.0F, -0.0524F, 0.0F, 0.0F));

        PartDefinition thumb = great_claw.addOrReplaceChild("thumb",
                CubeListBuilder.create()
                        .texOffs(244, 29).addBox(-2.0F, -3.0F, -10.5F, 5.0F, 4.0F, 5.0F),
                PartPose.offsetAndRotation(1F, 5F, -15F, -0.17453F, 0F, 0F));
        thumb.addOrReplaceChild("thumb_red", CubeListBuilder.create(), PartPose.offsetAndRotation(0.8F, 4.0F, -7.5F, 0.0873F, 0.0F, 0.0F));
        thumb.addOrReplaceChild("thumb_bone", CubeListBuilder.create(), PartPose.offsetAndRotation(0.5F, 2.0F, -18.5F, -0.2793F, 0.0F, 0.0F));
        thumb.addOrReplaceChild("thumb_point", CubeListBuilder.create(), PartPose.offsetAndRotation(0.5F, 0.0F, -21.5F, -0.3665F, 0.0F, 0.0F));
        thumb.addOrReplaceChild("thumb_stud",
                CubeListBuilder.create()
                        .texOffs(244, 29).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F),
                PartPose.offsetAndRotation(0.5F, -2.0F, -14.0F, -0.1571F, 0.0F, 0.0F));
        thumb.addOrReplaceChild("thumb_hooktip",
                CubeListBuilder.create()
                        .texOffs(196, 29).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(0.6F, 0.5F, -18.0F, -0.384F, 0.0F, 0.0F));
        thumb.addOrReplaceChild("thumb_knuckle",
                CubeListBuilder.create()
                        .texOffs(0, 135).addBox(-4.0F, -4.5F, -5.5F, 8.0F, 9.0F, 11.0F),
                PartPose.offsetAndRotation(0.6F, 3.0F, -14.0F, -0.192F, 0.0F, 0.0F));
        thumb.addOrReplaceChild("thumb_lower",
                CubeListBuilder.create()
                        .texOffs(80, 80).addBox(-5.5F, -5.0F, -9.0F, 11.0F, 10.0F, 18.0F),
                PartPose.offsetAndRotation(0.4F, 4.0F, -6.0F, 0.1396F, 0.0F, 0.0F));

        PartDefinition little_arm = crab.addOrReplaceChild("little_arm",
                CubeListBuilder.create()
                        .texOffs(350, 81).addBox(-5.0F, -4.0F, -16.0F, 8.0F, 8.0F, 18.0F),
                PartPose.offsetAndRotation(-14F, 2F, -13F, 0F, 0.45379F, 0F));

        PartDefinition little_claw = little_arm.addOrReplaceChild("little_claw",
                CubeListBuilder.create()
                        .texOffs(262, 111).addBox(-4.0F, -5.0F, -11.0F, 8.0F, 10.0F, 13.0F),
                PartPose.offsetAndRotation(-1F, 0F, -16F, 0F, -0.69813F, 0F));
        little_claw.addOrReplaceChild("little_claw_bone",
                CubeListBuilder.create()
                        .texOffs(62, 156).addBox(-2.5F, -2.0F, -5.5F, 5.0F, 4.0F, 11.0F),
                PartPose.offsetAndRotation(-0.5F, -4.0F, -13.5F, 0.1396F, 0.0F, 0.0F));
        little_claw.addOrReplaceChild("little_thumb",
                CubeListBuilder.create()
                        .texOffs(0, 156).addBox(-2.0F, -1.0F, -10.0F, 4.0F, 4.0F, 12.0F),
                PartPose.offsetAndRotation(0F, 2F, -9F, -0.13963F, 0F, 0F));

        PartDefinition coil_0 = body.addOrReplaceChild("coil_0",
                CubeListBuilder.create()
                        .texOffs(340, 0).addBox(-13.0F, -10.5F, -3.0F, 26.0F, 21.0F, 19.0F),
                PartPose.offsetAndRotation(0F, 0F, -6F, 0.13963F, 0F, 0F));
        coil_0.addOrReplaceChild("coil_0_wet",
                CubeListBuilder.create()
                        .texOffs(70, 46).addBox(-12.0F, -12.0F, -5.0F, 24.0F, 24.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.5F, 0.0F, 0.0F, -0.1222F));
        coil_0.addOrReplaceChild("coil_0_wet_1",
                CubeListBuilder.create()
                        .texOffs(0, 81).addBox(-14.5F, -9.5F, -5.5F, 29.0F, 19.0F, 11.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.5F, 0.0F, 0.0F, 0.1571F));

        PartDefinition coil_1 = coil_0.addOrReplaceChild("coil_1",
                CubeListBuilder.create()
                        .texOffs(138, 46).addBox(-11.0F, -9.0F, -3.0F, 22.0F, 18.0F, 16.0F),
                PartPose.offsetAndRotation(0F, 0F, 15F, 0.5236F, 0.59341F, 0F));
        coil_1.addOrReplaceChild("coil_1_bone",
                CubeListBuilder.create()
                        .texOffs(70, 172).addBox(-1.5F, -2.0F, -3.5F, 3.0F, 4.0F, 7.0F),
                PartPose.offsetAndRotation(-12.5F, 9.0F, 9.5F, -0.3491F, -0.3142F, 0.0F));
        coil_1.addOrReplaceChild("coil_1_bud",
                CubeListBuilder.create()
                        .texOffs(358, 156).addBox(-2.0F, -4.5F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offsetAndRotation(-12.0F, 5.5F, 5.0F, 0.4189F, 0.0F, 0.4887F));
        coil_1.addOrReplaceChild("coil_1_wet",
                CubeListBuilder.create()
                        .texOffs(138, 81).addBox(-10.0F, -10.5F, -4.0F, 20.0F, 21.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.0F, 0.0F, -0.1222F));
        coil_1.addOrReplaceChild("coil_1_wet_1",
                CubeListBuilder.create()
                        .texOffs(54, 111).addBox(-12.5F, -8.0F, -4.5F, 25.0F, 16.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.0F, 0.0F, 0.1571F));

        PartDefinition coil_2 = coil_1.addOrReplaceChild("coil_2",
                CubeListBuilder.create()
                        .texOffs(382, 46).addBox(-9.5F, -7.5F, -3.0F, 19.0F, 15.0F, 16.0F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        coil_2.addOrReplaceChild("coil_2_bone",
                CubeListBuilder.create()
                        .texOffs(70, 172).addBox(-1.5F, -2.0F, -3.5F, 3.0F, 4.0F, 7.0F),
                PartPose.offsetAndRotation(-11.0F, 9.0F, 9.5F, -0.3491F, -0.3142F, 0.0F));
        coil_2.addOrReplaceChild("coil_2_bud",
                CubeListBuilder.create()
                        .texOffs(358, 156).addBox(-2.0F, -4.5F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offsetAndRotation(-10.5F, 5.5F, 5.0F, 0.4189F, 0.0F, 0.4887F));
        coil_2.addOrReplaceChild("coil_2_wet",
                CubeListBuilder.create()
                        .texOffs(402, 81).addBox(-8.5F, -9.0F, -4.0F, 17.0F, 18.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.0F, 0.0F, -0.1222F));
        coil_2.addOrReplaceChild("coil_2_wet_1",
                CubeListBuilder.create()
                        .texOffs(348, 111).addBox(-11.0F, -6.5F, -4.5F, 22.0F, 13.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.0F, 0.0F, 0.1571F));

        PartDefinition coil_3 = coil_2.addOrReplaceChild("coil_3",
                CubeListBuilder.create()
                        .texOffs(194, 81).addBox(-8.0F, -6.5F, -3.0F, 16.0F, 13.0F, 16.0F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        coil_3.addOrReplaceChild("coil_3_bone",
                CubeListBuilder.create()
                        .texOffs(70, 172).addBox(-1.5F, -2.0F, -3.5F, 3.0F, 4.0F, 7.0F),
                PartPose.offsetAndRotation(-9.5F, 9.0F, 9.5F, -0.3491F, -0.3142F, 0.0F));
        coil_3.addOrReplaceChild("coil_3_bud",
                CubeListBuilder.create()
                        .texOffs(358, 156).addBox(-2.0F, -4.5F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offsetAndRotation(-9.0F, 5.5F, 5.0F, 0.4189F, 0.0F, 0.4887F));
        coil_3.addOrReplaceChild("coil_3_wet",
                CubeListBuilder.create()
                        .texOffs(122, 111).addBox(-7.0F, -8.0F, -4.0F, 14.0F, 16.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.0F, 0.0F, -0.1222F));
        coil_3.addOrReplaceChild("coil_3_wet_1",
                CubeListBuilder.create()
                        .texOffs(38, 136).addBox(-9.5F, -5.5F, -4.5F, 19.0F, 11.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.0F, 0.0F, 0.1571F));

        PartDefinition coil_4 = coil_3.addOrReplaceChild("coil_4",
                CubeListBuilder.create()
                        .texOffs(452, 81).addBox(-6.5F, -5.0F, -3.0F, 13.0F, 10.0F, 16.0F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        coil_4.addOrReplaceChild("coil_4_wet",
                CubeListBuilder.create()
                        .texOffs(468, 111).addBox(-5.5F, -6.5F, -4.0F, 11.0F, 13.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.0F, 0.0F, -0.1222F));
        coil_4.addOrReplaceChild("coil_4_wet_1",
                CubeListBuilder.create()
                        .texOffs(394, 136).addBox(-8.0F, -4.0F, -4.5F, 16.0F, 8.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.0F, 0.0F, 0.1571F));

        PartDefinition coil_5 = coil_4.addOrReplaceChild("coil_5",
                CubeListBuilder.create()
                        .texOffs(166, 111).addBox(-5.0F, -4.0F, -3.0F, 10.0F, 8.0F, 16.0F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        coil_5.addOrReplaceChild("coil_5_wet",
                CubeListBuilder.create()
                        .texOffs(136, 136).addBox(-4.0F, -5.5F, -4.0F, 8.0F, 11.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.0F, 0.0F, -0.1222F));
        coil_5.addOrReplaceChild("coil_5_wet_1",
                CubeListBuilder.create()
                        .texOffs(94, 156).addBox(-6.5F, -3.0F, -4.5F, 13.0F, 6.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.0F, 0.0F, 0.1571F));

        PartDefinition coil_6 = coil_5.addOrReplaceChild("coil_6",
                CubeListBuilder.create()
                        .texOffs(410, 111).addBox(-3.5F, -3.0F, -3.0F, 7.0F, 6.0F, 16.0F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.5236F, 0.59341F, 0F));
        coil_6.addOrReplaceChild("coil_6_wet",
                CubeListBuilder.create()
                        .texOffs(444, 136).addBox(-2.5F, -4.5F, -4.0F, 5.0F, 9.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.0F, 0.0F, -0.1222F));
        coil_6.addOrReplaceChild("coil_6_wet_1",
                CubeListBuilder.create()
                        .texOffs(374, 156).addBox(-5.0F, -2.0F, -4.5F, 10.0F, 4.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.0F, 0.0F, 0.1571F));

        PartDefinition hook = coil_6.addOrReplaceChild("hook",
                CubeListBuilder.create()
                        .texOffs(438, 156).addBox(-3.0F, -2.8F, -1.0F, 6.0F, 6.0F, 6.0F),
                PartPose.offset(0F, 0F, 11F));
        hook.addOrReplaceChild("hook_point",
                CubeListBuilder.create()
                        .texOffs(286, 172).addBox(-2.0F, -1.5F, -2.5F, 4.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(-5.0F, -0.1F, 8.5F, 0.0F, 0.4887F, 0.0F));
        hook.addOrReplaceChild("hook_bone",
                CubeListBuilder.create()
                        .texOffs(462, 156).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 8.0F),
                PartPose.offsetAndRotation(-2.0F, 0.0F, 6.0F, 0.0F, -0.5585F, 0.0F));
        PartDefinition house = body.addOrReplaceChild("house",
                CubeListBuilder.create()
                        .texOffs(0, 310).addBox(-86F, -4F, -30F, 172F, 5F, 62F),
                PartPose.offset(0F, 14F, 8F));
        PartDefinition middle = house.addOrReplaceChild("middle",
                CubeListBuilder.create()
                        .texOffs(0, 200).addBox(-30F, -50F, -30F, 60F, 50F, 60F)
                        .texOffs(672, 200).addBox(-31.5F, -53F, -31.5F, 63F, 4F, 63F),
                PartPose.offset(0F, -3F, 0F));
        middle.addOrReplaceChild("middle_dome",
                CubeListBuilder.create()
                        .texOffs(924, 310).addBox(-8F, -28F, -12F, 16F, 5F, 24F)
                        .texOffs(480, 561).addBox(-12F, -28F, -8F, 24F, 5F, 16F)
                        .texOffs(840, 436).addBox(-13F, -23F, -19F, 26F, 5F, 38F)
                        .texOffs(752, 525).addBox(-19F, -23F, -13F, 38F, 5F, 26F)
                        .texOffs(152, 436).addBox(-14F, -18F, -22F, 28F, 4F, 44F)
                        .texOffs(880, 486).addBox(-22F, -18F, -14F, 44F, 4F, 28F)
                        .texOffs(344, 377).addBox(-17F, -14F, -25F, 34F, 5F, 50F)
                        .texOffs(0, 486).addBox(-25F, -14F, -17F, 50F, 5F, 34F)
                        .texOffs(176, 377).addBox(-16F, -9F, -26F, 32F, 4F, 52F)
                        .texOffs(344, 486).addBox(-26F, -9F, -16F, 52F, 4F, 32F)
                        .texOffs(0, 377).addBox(-17F, -5F, -27F, 34F, 5F, 54F)
                        .texOffs(168, 486).addBox(-27F, -5F, -17F, 54F, 5F, 34F)
                        .texOffs(1004, 310).addBox(-2F, -35.6F, -2F, 4F, 8F, 4F)
                        .texOffs(1012, 200).addBox(-1F, -41.6F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, -53F, 0F));
        PartDefinition east = house.addOrReplaceChild("east",
                CubeListBuilder.create()
                        .texOffs(240, 200).addBox(-27F, -38F, -27F, 54F, 38F, 54F)
                        .texOffs(468, 310).addBox(-28.5F, -41F, -28.5F, 57F, 4F, 57F),
                PartPose.offset(57F, -3F, 2F));
        east.addOrReplaceChild("east_dome",
                CubeListBuilder.create()
                        .texOffs(128, 561).addBox(-7F, -25F, -11F, 14F, 4F, 22F)
                        .texOffs(560, 561).addBox(-11F, -25F, -7F, 22F, 4F, 14F)
                        .texOffs(512, 486).addBox(-10F, -21F, -16F, 20F, 4F, 32F)
                        .texOffs(272, 561).addBox(-16F, -21F, -10F, 32F, 4F, 20F)
                        .texOffs(584, 436).addBox(-12F, -17F, -20F, 24F, 5F, 40F)
                        .texOffs(880, 525).addBox(-20F, -17F, -12F, 40F, 5F, 24F)
                        .texOffs(296, 436).addBox(-14F, -12F, -22F, 28F, 4F, 44F)
                        .texOffs(464, 525).addBox(-22F, -12F, -14F, 44F, 4F, 28F)
                        .texOffs(832, 377).addBox(-15F, -8F, -23F, 30F, 4F, 46F)
                        .texOffs(160, 525).addBox(-23F, -8F, -15F, 46F, 4F, 30F)
                        .texOffs(512, 377).addBox(-16F, -4F, -24F, 32F, 4F, 48F)
                        .texOffs(616, 486).addBox(-24F, -4F, -16F, 48F, 4F, 32F)
                        .texOffs(984, 377).addBox(-2F, -32.84F, -2F, 4F, 8F, 4F)
                        .texOffs(1016, 377).addBox(-1F, -38.84F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, -41F, 0F));
        PartDefinition west = house.addOrReplaceChild("west",
                CubeListBuilder.create()
                        .texOffs(456, 200).addBox(-27F, -38F, -27F, 54F, 38F, 54F)
                        .texOffs(696, 310).addBox(-28.5F, -41F, -28.5F, 57F, 4F, 57F),
                PartPose.offset(-57F, -3F, 2F));
        west.addOrReplaceChild("west_dome",
                CubeListBuilder.create()
                        .texOffs(200, 561).addBox(-7F, -25F, -11F, 14F, 4F, 22F)
                        .texOffs(632, 561).addBox(-11F, -25F, -7F, 22F, 4F, 14F)
                        .texOffs(776, 486).addBox(-10F, -21F, -16F, 20F, 4F, 32F)
                        .texOffs(376, 561).addBox(-16F, -21F, -10F, 32F, 4F, 20F)
                        .texOffs(712, 436).addBox(-12F, -17F, -20F, 24F, 5F, 40F)
                        .texOffs(0, 561).addBox(-20F, -17F, -12F, 40F, 5F, 24F)
                        .texOffs(440, 436).addBox(-14F, -12F, -22F, 28F, 4F, 44F)
                        .texOffs(608, 525).addBox(-22F, -12F, -14F, 44F, 4F, 28F)
                        .texOffs(0, 436).addBox(-15F, -8F, -23F, 30F, 4F, 46F)
                        .texOffs(312, 525).addBox(-23F, -8F, -15F, 46F, 4F, 30F)
                        .texOffs(672, 377).addBox(-16F, -4F, -24F, 32F, 4F, 48F)
                        .texOffs(0, 525).addBox(-24F, -4F, -16F, 48F, 4F, 32F)
                        .texOffs(1000, 377).addBox(-2F, -32.84F, -2F, 4F, 8F, 4F)
                        .texOffs(1016, 436).addBox(-1F, -38.84F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, -41F, 0F));
        house.addOrReplaceChild("weed_0",
                CubeListBuilder.create()
                        .texOffs(964, 200).addBox(0F, -2F, 0F, 5F, 18F, 1F),
                PartPose.offset(-84F, 0F, -30F));
        house.addOrReplaceChild("weed_54",
                CubeListBuilder.create()
                        .texOffs(976, 200).addBox(0F, -2F, 0F, 5F, 18F, 1F),
                PartPose.offset(-30F, 0F, -30F));
        house.addOrReplaceChild("weed_112",
                CubeListBuilder.create()
                        .texOffs(988, 200).addBox(0F, -2F, 0F, 5F, 18F, 1F),
                PartPose.offset(28F, 0F, -30F));
        house.addOrReplaceChild("weed_164",
                CubeListBuilder.create()
                        .texOffs(1000, 200).addBox(0F, -2F, 0F, 5F, 18F, 1F),
                PartPose.offset(80F, 0F, -30F));
        house.addOrReplaceChild("chimney",
                CubeListBuilder.create()
                        .texOffs(924, 200).addBox(-5F, -22F, -5F, 10F, 24F, 10F)
                        .texOffs(968, 436).addBox(-6F, -25F, -6F, 12F, 4F, 12F),
                PartPose.offset(24F, -52F, 22F));
        return LayerDefinition.create(mesh, 1024, 1024);
    }
}
