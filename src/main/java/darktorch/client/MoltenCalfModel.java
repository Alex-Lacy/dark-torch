package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It has no life of its own. */
public class MoltenCalfModel extends EntityModel<LivingEntityRenderState> {
    public MoltenCalfModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-14.0F, -17.0F, -34.0F, 28.0F, 30.0F, 23.0F)
                        .texOffs(102, 0).addBox(-11.0F, -14.0F, -13.0F, 22.0F, 25.0F, 28.0F)
                        .texOffs(202, 0).addBox(-12.0F, -16.0F, 11.0F, 24.0F, 28.0F, 22.0F)
                        .texOffs(294, 0).addBox(-9.0F, -19.125F, -30.0F, 18.0F, 5.0F, 18.0F)
                        .texOffs(366, 0).addBox(-8.0F, -12.0F, -36.0F, 16.0F, 22.0F, 5.0F)
                        .texOffs(408, 0).addBox(-0.5F, -20.125F, -29.75F, 1.0F, 3.0F, 18.0F)
                        .texOffs(446, 0).addBox(-0.5F, -15.0F, -11.875F, 1.0F, 3.0F, 23.0F)
                        .texOffs(0, 53).addBox(-0.5F, -17.125F, 11.5F, 1.0F, 3.0F, 22.0F)
                        .texOffs(46, 53).addBox(-0.625F, -16.25F, 32.0F, 1.0F, 29.0F, 2.0F)
                        .texOffs(52, 53).addBox(-1.0F, -9.0F, 33.25F, 2.0F, 12.0F, 4.0F)
                        .texOffs(64, 53).addBox(-0.5F, -9.0F, -37.125F, 1.0F, 21.0F, 3.0F)
                        .texOffs(72, 53).addBox(-0.5F, 12.0F, -33.75F, 1.0F, 3.0F, 23.0F)
                        .texOffs(120, 53).addBox(-0.5F, 11.125F, 11.25F, 1.0F, 3.0F, 20.0F),
                PartPose.offset(0F, -38F, 0F));

        body.addOrReplaceChild("sprue",
                CubeListBuilder.create()
                        .texOffs(162, 53).addBox(-3.0F, -16.0F, -3.0F, 6.0F, 22.0F, 6.0F)
                        .texOffs(186, 53).addBox(-5.0F, -20.0F, -5.0F, 10.0F, 5.0F, 10.0F)
                        .texOffs(226, 53).addBox(-4.0F, -22.0F, 1.0F, 6.0F, 3.0F, 3.0F)
                        .texOffs(244, 53).addBox(-2.0F, -9.0F, -13.0F, 4.0F, 4.0F, 11.0F)
                        .texOffs(274, 53).addBox(-2.25F, -8.0F, -14.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(3F, -16F, 2F, -0.15708F, 0F, 0.20944F));

        body.addOrReplaceChild("vent",
                CubeListBuilder.create()
                        .texOffs(290, 53).addBox(-1.5F, -15.0F, -1.5F, 3.0F, 19.0F, 3.0F)
                        .texOffs(302, 53).addBox(-2.0F, -16.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-6F, -15F, 25F, 0.27925F, 0F, -0.24435F));

        body.addOrReplaceChild("ring",
                CubeListBuilder.create()
                        .texOffs(318, 53).addBox(-1.0F, -6.0F, -4.0F, 3.0F, 2.0F, 8.0F)
                        .texOffs(340, 53).addBox(-1.0F, 4.0F, -4.0F, 3.0F, 2.0F, 8.0F)
                        .texOffs(362, 53).addBox(-1.0F, -4.0F, -6.0F, 3.0F, 8.0F, 2.0F)
                        .texOffs(372, 53).addBox(-1.0F, -4.0F, 4.0F, 3.0F, 8.0F, 2.0F)
                        .texOffs(382, 53).addBox(-3.0F, -8.25F, -2.0F, 7.0F, 4.0F, 4.0F)
                        .texOffs(404, 53).addBox(-0.25F, 3.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(12.4F, -4F, -2F, 0.41888F, 0F, -0.27925F));

        body.addOrReplaceChild("belly",
                CubeListBuilder.create()
                        .texOffs(412, 53).addBox(-10.0F, -6.25F, -10.625F, 20.0F, 12.0F, 23.0F)
                        .texOffs(0, 88).addBox(-8.0F, 4.0F, -8.0F, 16.0F, 5.0F, 17.0F)
                        .texOffs(66, 88).addBox(-0.5F, 8.0F, -7.0F, 1.0F, 3.0F, 15.0F)
                        .texOffs(98, 88).addBox(4.0F, 8.0F, 3.0F, 2.0F, 11.0F, 2.0F)
                        .texOffs(106, 88).addBox(3.0F, 17.0F, 2.0F, 4.0F, 4.0F, 4.0F)
                        .texOffs(300, 390).addBox(-6.5F, 7.75F, -6.5F, 13.0F, 5.0F, 13.0F)
                        .texOffs(365, 390).addBox(-6.25F, 11.5F, -6.25F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(0F, 8F, 0F));

        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(154, 88).addBox(-8.25F, -19.0F, -9.0F, 16.0F, 28.0F, 17.0F)
                        .texOffs(220, 88).addBox(-6.0F, -14.0F, -12.0F, 12.0F, 20.0F, 6.0F)
                        .texOffs(256, 88).addBox(-0.625F, -20.0F, 7.0F, 1.0F, 26.0F, 3.0F)
                        .texOffs(264, 88).addBox(-0.625F, -11.0F, -14.0F, 1.0F, 18.0F, 3.0F),
                PartPose.offsetAndRotation(0F, -8F, -31F, 0.62832F, 0F, 0F));

        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(272, 88).addBox(-10.0F, -11.0F, -15.0F, 20.0F, 15.0F, 19.0F)
                        .texOffs(350, 88).addBox(-7.0F, -3.625F, -18.0F, 14.0F, 8.0F, 5.0F)
                        .texOffs(388, 88).addBox(-8.0F, -1.0F, -21.0F, 16.0F, 6.0F, 5.0F)
                        .texOffs(430, 88).addBox(-7.0F, -13.0F, -11.0F, 14.0F, 3.0F, 12.0F)
                        .texOffs(482, 88).addBox(-0.5F, -14.0F, -10.75F, 1.0F, 2.0F, 12.0F)
                        .texOffs(0, 133).addBox(-0.5F, -12.0F, -15.75F, 1.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(0F, -17F, -3F, -0.41888F, 0F, 0F));

        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(8, 133).addBox(-7.0F, 0.0F, -15.0F, 14.0F, 5.0F, 16.0F)
                        .texOffs(68, 133).addBox(-3.0F, 4.0F, -12.0F, 2.0F, 7.0F, 2.0F)
                        .texOffs(76, 133).addBox(-4.0F, 10.0F, -13.0F, 4.0F, 3.0F, 4.0F)
                        .texOffs(250, 390).addBox(-5.25F, 4.25F, -14.25F, 11.0F, 4.0F, 9.0F),
                PartPose.offset(0F, 5F, -5F));

        head.addOrReplaceChild("horn_left",
                CubeListBuilder.create()
                        .texOffs(164, 133).addBox(-2.0F, -4.0F, -3.0F, 6.0F, 6.0F, 6.0F)
                        .texOffs(188, 133).addBox(0.0F, -7.75F, -2.0F, 3.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(6F, -9F, -3F, 0.13963F, 0F, 0.5236F));

        head.addOrReplaceChild("horn_right",
                CubeListBuilder.create()
                        .texOffs(436, 184).addBox(-4.0F, -4.0F, -3.0F, 6.0F, 6.0F, 6.0F)
                        .texOffs(460, 184).addBox(-3.0F, -7.75F, -2.0F, 3.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(-6F, -9F, -3F, 0.13963F, 0F, -0.5236F));

        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(202, 133).addBox(-1.0F, -4.0F, -2.0F, 12.0F, 6.0F, 4.0F)
                        .texOffs(234, 133).addBox(8.4F, -3.75F, -1.5F, 5.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(8F, -6F, 1F, 0.20944F, -0.31416F, 0.76794F));

        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(474, 184).addBox(-11.0F, -4.0F, -2.0F, 12.0F, 6.0F, 4.0F)
                        .texOffs(0, 211).addBox(-13.4F, -3.75F, -1.5F, 5.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(-8F, -6F, 1F, 0.20944F, 0.31416F, -0.76794F));

        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(100, 133).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 17.0F, 4.0F),
                PartPose.offsetAndRotation(0F, -13F, 32F, 0.27925F, 0F, 0F));

        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(116, 133).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                        .texOffs(128, 133).addBox(-3.0F, 8.0F, -3.0F, 6.0F, 9.0F, 6.0F)
                        .texOffs(152, 133).addBox(-2.0F, 16.0F, -2.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0F, 16F, 1F, -0.17453F, 0F, 0F));

        PartDefinition fore_left = body.addOrReplaceChild("fore_left",
                CubeListBuilder.create(),
                PartPose.offset(9.5F, 13F, -23F));

        PartDefinition fore_shin_left = fore_left.addOrReplaceChild("fore_shin_left",
                CubeListBuilder.create(),
                PartPose.offset(0F, 22.5F, 0F));

        fore_shin_left.addOrReplaceChild("fore_hoof_left",
                CubeListBuilder.create()
                        .texOffs(102, 184).addBox(-4.0F, -5.0F, -4.5F, 9.0F, 8.0F, 9.0F)
                        .texOffs(138, 184).addBox(-6.5F, 1.0F, -9.0F, 6.0F, 5.0F, 14.0F)
                        .texOffs(178, 184).addBox(0.5F, 1.0F, -9.0F, 6.0F, 5.0F, 14.0F),
                PartPose.offset(0F, 21F, 0F));

        fore_shin_left.addOrReplaceChild("fore_shin_left_knee",
                CubeListBuilder.create()
                        .texOffs(0, 184).addBox(-3.75F, -4.0F, -5.75F, 8.0F, 9.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.192F, 0.0F, 0.0F));

        fore_shin_left.addOrReplaceChild("fore_shin_left_cannon",
                CubeListBuilder.create()
                        .texOffs(48, 184).addBox(-3.0F, -9.0F, -4.0F, 7.0F, 17.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.0873F, 0.0F, 0.0F));

        fore_shin_left.addOrReplaceChild("fore_shin_left_point",
                CubeListBuilder.create()
                        .texOffs(76, 184).addBox(-2.1F, -2.5F, -7.25F, 5.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.192F, 0.0F, 0.0F));

        fore_shin_left.addOrReplaceChild("fore_shin_left_flash",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.0873F, 0.0F, 0.0F));

        fore_left.addOrReplaceChild("fore_left_thigh",
                CubeListBuilder.create()
                        .texOffs(250, 133).addBox(-6.9F, -21.0F, -8.0F, 12.0F, 31.0F, 15.0F)
                        .texOffs(0, 390).addBox(1.35F, 7.0F, -5.5F, 4.0F, 7.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1222F, 0.0F, 0.0F));

        fore_left.addOrReplaceChild("fore_left_tendon",
                CubeListBuilder.create()
                        .texOffs(304, 133).addBox(-4.0F, -7.0F, -6.0F, 9.0F, 15.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, -0.2094F, 0.0F, 0.0F));

        fore_left.addOrReplaceChild("fore_left_ridge",
                CubeListBuilder.create()
                        .texOffs(342, 133).addBox(3.6F, -16.0F, -5.0F, 2.0F, 21.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1222F, 0.0F, 0.0F));

        PartDefinition hind_left = body.addOrReplaceChild("hind_left",
                CubeListBuilder.create(),
                PartPose.offset(9F, 11F, 21F));

        PartDefinition hind_shin_left = hind_left.addOrReplaceChild("hind_shin_left",
                CubeListBuilder.create(),
                PartPose.offset(0F, 22F, 0F));

        hind_shin_left.addOrReplaceChild("hind_hoof_left",
                CubeListBuilder.create()
                        .texOffs(320, 184).addBox(-4.0F, -5.0F, -4.5F, 9.0F, 8.0F, 9.0F)
                        .texOffs(356, 184).addBox(-6.5F, 1.0F, -9.0F, 6.0F, 5.0F, 14.0F)
                        .texOffs(396, 184).addBox(0.5F, 1.0F, -9.0F, 6.0F, 5.0F, 14.0F),
                PartPose.offset(0F, 24F, 0F));

        hind_shin_left.addOrReplaceChild("hind_shin_left_knee",
                CubeListBuilder.create()
                        .texOffs(218, 184).addBox(-3.75F, -4.0F, -2.75F, 8.0F, 9.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2269F, 0.0F, 0.0F));

        hind_shin_left.addOrReplaceChild("hind_shin_left_cannon",
                CubeListBuilder.create()
                        .texOffs(266, 184).addBox(-3.0F, -9.0F, -2.0F, 7.0F, 20.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, -0.1047F, 0.0F, 0.0F));

        hind_shin_left.addOrReplaceChild("hind_shin_left_point",
                CubeListBuilder.create()
                        .texOffs(294, 184).addBox(-2.4F, -2.5F, 4.75F, 5.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2269F, 0.0F, 0.0F));

        hind_shin_left.addOrReplaceChild("hind_shin_left_flash",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, -0.1047F, 0.0F, 0.0F));

        hind_left.addOrReplaceChild("hind_left_thigh",
                CubeListBuilder.create()
                        .texOffs(360, 133).addBox(-7.15F, -20.0F, -9.0F, 11.0F, 31.0F, 20.0F)
                        .texOffs(40, 390).addBox(0.45F, 7.5F, -3.5F, 4.0F, 8.0F, 13.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2094F, 0.0F, 0.0F));

        hind_left.addOrReplaceChild("hind_left_tendon",
                CubeListBuilder.create()
                        .texOffs(426, 133).addBox(-4.2F, -7.0F, -4.0F, 8.0F, 15.0F, 11.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.3316F, 0.0F, 0.0F));

        hind_left.addOrReplaceChild("hind_left_ridge",
                CubeListBuilder.create()
                        .texOffs(466, 133).addBox(2.35F, -16.0F, 1.0F, 2.0F, 21.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2094F, 0.0F, 0.0F));

        PartDefinition fore_right = body.addOrReplaceChild("fore_right",
                CubeListBuilder.create(),
                PartPose.offset(-9.5F, 13F, -23F));

        PartDefinition fore_shin_right = fore_right.addOrReplaceChild("fore_shin_right",
                CubeListBuilder.create(),
                PartPose.offset(0F, 22.5F, 0F));

        PartDefinition fore_hoof_right = fore_shin_right.addOrReplaceChild("fore_hoof_right",
                CubeListBuilder.create()
                        .texOffs(354, 211).addBox(-5.0F, -5.0F, -4.5F, 9.0F, 8.0F, 9.0F)
                        .texOffs(390, 211).addBox(0.5F, 1.0F, -9.0F, 6.0F, 5.0F, 14.0F)
                        .texOffs(430, 211).addBox(-6.5F, 1.0F, -9.0F, 6.0F, 5.0F, 14.0F),
                PartPose.offset(0F, 21F, 0F));

        fore_hoof_right.addOrReplaceChild("spill",
                CubeListBuilder.create()
                        .texOffs(218, 262).addBox(-9.0F, 4.0F, -5.75F, 6.0F, 2.0F, 9.0F)
                        .texOffs(248, 262).addBox(-3.0F, 4.375F, 4.0F, 9.0F, 1.0F, 6.0F),
                PartPose.offset(0F, 0F, 0F));

        fore_shin_right.addOrReplaceChild("fore_shin_right_knee",
                CubeListBuilder.create()
                        .texOffs(252, 211).addBox(-4.25F, -4.0F, -5.75F, 8.0F, 9.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.192F, 0.0F, 0.0F));

        fore_shin_right.addOrReplaceChild("fore_shin_right_cannon",
                CubeListBuilder.create()
                        .texOffs(300, 211).addBox(-4.0F, -9.0F, -4.0F, 7.0F, 17.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.0873F, 0.0F, 0.0F));

        fore_shin_right.addOrReplaceChild("fore_shin_right_point",
                CubeListBuilder.create()
                        .texOffs(328, 211).addBox(-2.9F, -2.5F, -7.25F, 5.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.192F, 0.0F, 0.0F));

        fore_shin_right.addOrReplaceChild("fore_shin_right_flash",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.0873F, 0.0F, 0.0F));

        fore_right.addOrReplaceChild("fore_right_thigh",
                CubeListBuilder.create()
                        .texOffs(16, 211).addBox(-5.1F, -21.0F, -8.0F, 12.0F, 31.0F, 15.0F)
                        .texOffs(120, 390).addBox(-5.35F, 7.0F, -5.5F, 4.0F, 7.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1222F, 0.0F, 0.0F));

        fore_right.addOrReplaceChild("fore_right_tendon",
                CubeListBuilder.create()
                        .texOffs(70, 211).addBox(-5.0F, -7.0F, -6.0F, 9.0F, 15.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, -0.2094F, 0.0F, 0.0F));

        fore_right.addOrReplaceChild("fore_right_ridge",
                CubeListBuilder.create()
                        .texOffs(108, 211).addBox(-5.6F, -16.0F, -5.0F, 2.0F, 21.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1222F, 0.0F, 0.0F));

        PartDefinition hind_right = body.addOrReplaceChild("hind_right",
                CubeListBuilder.create(),
                PartPose.offset(-9F, 11F, 21F));

        PartDefinition hind_shin_right = hind_right.addOrReplaceChild("hind_shin_right",
                CubeListBuilder.create(),
                PartPose.offset(0F, 22F, 0F));

        hind_shin_right.addOrReplaceChild("hind_hoof_right",
                CubeListBuilder.create()
                        .texOffs(102, 262).addBox(-5.0F, -5.0F, -4.5F, 9.0F, 8.0F, 9.0F)
                        .texOffs(138, 262).addBox(0.5F, 1.0F, -9.0F, 6.0F, 5.0F, 14.0F)
                        .texOffs(178, 262).addBox(-6.5F, 1.0F, -9.0F, 6.0F, 5.0F, 14.0F),
                PartPose.offset(0F, 24F, 0F));

        hind_shin_right.addOrReplaceChild("hind_shin_right_knee",
                CubeListBuilder.create()
                        .texOffs(0, 262).addBox(-4.25F, -4.0F, -2.75F, 8.0F, 9.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2269F, 0.0F, 0.0F));

        hind_shin_right.addOrReplaceChild("hind_shin_right_cannon",
                CubeListBuilder.create()
                        .texOffs(48, 262).addBox(-4.0F, -9.0F, -2.0F, 7.0F, 20.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, -0.1047F, 0.0F, 0.0F));

        hind_shin_right.addOrReplaceChild("hind_shin_right_point",
                CubeListBuilder.create()
                        .texOffs(76, 262).addBox(-2.6F, -2.5F, 4.75F, 5.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2269F, 0.0F, 0.0F));

        hind_shin_right.addOrReplaceChild("hind_shin_right_flash",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, -0.1047F, 0.0F, 0.0F));

        hind_right.addOrReplaceChild("hind_right_thigh",
                CubeListBuilder.create()
                        .texOffs(126, 211).addBox(-3.85F, -20.0F, -9.0F, 11.0F, 31.0F, 20.0F)
                        .texOffs(160, 390).addBox(-4.45F, 7.5F, -3.5F, 4.0F, 8.0F, 13.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2094F, 0.0F, 0.0F));

        hind_right.addOrReplaceChild("hind_right_tendon",
                CubeListBuilder.create()
                        .texOffs(192, 211).addBox(-3.8F, -7.0F, -4.0F, 8.0F, 15.0F, 11.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.3316F, 0.0F, 0.0F));

        hind_right.addOrReplaceChild("hind_right_ridge",
                CubeListBuilder.create()
                        .texOffs(232, 211).addBox(-4.35F, -16.0F, 1.0F, 2.0F, 21.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2094F, 0.0F, 0.0F));

        root.addOrReplaceChild("melt",
                CubeListBuilder.create()
                        .texOffs(278, 262).addBox(-18.17F, -1.97F, -31.83F, 36.0F, 2.0F, 59.0F)
                        .texOffs(0, 323).addBox(-13.17F, -3.32F, -23.83F, 27.0F, 2.0F, 43.0F)
                        .texOffs(140, 323).addBox(-10.17F, -1.74F, -41.83F, 17.0F, 2.0F, 13.0F)
                        .texOffs(200, 323).addBox(3.83F, -1.84F, -36.83F, 10.0F, 2.0F, 12.0F)
                        .texOffs(244, 323).addBox(-25.17F, -1.84F, -23.83F, 10.0F, 2.0F, 29.0F)
                        .texOffs(322, 323).addBox(15.83F, -1.84F, -15.83F, 10.0F, 2.0F, 35.0F)
                        .texOffs(412, 323).addBox(-13.17F, -1.84F, 23.17F, 20.0F, 2.0F, 10.0F)
                        .texOffs(472, 323).addBox(20.33F, -1.69F, 14.17F, 8.0F, 2.0F, 8.0F)
                        .texOffs(0, 368).addBox(-28.17F, -1.67F, -29.83F, 6.0F, 2.0F, 9.0F),
                PartPose.offset(0F, 24F, 0F));

        return LayerDefinition.create(mesh, 512, 512);
    }
}
