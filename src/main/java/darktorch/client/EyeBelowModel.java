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

public class EyeBelowModel extends EntityModel<LivingEntityRenderState> {
    public EyeBelowModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("socket", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-24F, 23F, -18F, 48F, 1F, 36F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition ball = root.addOrReplaceChild("ball", CubeListBuilder.create()
                .texOffs(74, 168).addBox(-14F, 1F, -16F, 28F, 7F, 2F)
                .texOffs(134, 168).addBox(-14F, 1F, 14F, 28F, 7F, 2F),
                PartPose.offset(0F, 13F, 0F));
        ball.addOrReplaceChild("outerWest", CubeListBuilder.create()
                .texOffs(132, 0).addBox(-9F, 1F, -11F, 9F, 7F, 22F),
                PartPose.offset(-14F, 0F, 0F));
        ball.addOrReplaceChild("outerEast", CubeListBuilder.create()
                .texOffs(194, 0).addBox(0F, 1F, -11F, 9F, 7F, 22F),
                PartPose.offset(14F, 0F, 0F));

        // Each panel pivots at its outer edge so the shaft can expand through it.
        PartDefinition iris = ball.addOrReplaceChild("iris", CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        iris.addOrReplaceChild("north", CubeListBuilder.create()
                .texOffs(180, 148).addBox(0F, 0F, 0F, 28F, 8F, 9F),
                PartPose.offset(-14F, 0F, -14F));
        iris.addOrReplaceChild("south", CubeListBuilder.create()
                .texOffs(0, 158).addBox(0F, 0F, -9F, 28F, 8F, 9F),
                PartPose.offset(-14F, 0F, 14F));
        iris.addOrReplaceChild("west", CubeListBuilder.create()
                .texOffs(174, 29).addBox(0F, 0F, -5F, 9F, 8F, 10F),
                PartPose.offset(-14F, 0F, 0F));
        iris.addOrReplaceChild("east", CubeListBuilder.create()
                .texOffs(27, 37).addBox(-9F, 0F, -5F, 9F, 8F, 10F),
                PartPose.offset(14F, 0F, 0F));

        // Eight facets carry the fine iris rim and both steps. Offset alternating joins to avoid coplanar faces.
        PartDefinition pupil = ball.addOrReplaceChild("pupil", CubeListBuilder.create()
                .texOffs(12, 3).addBox(-3F, 6F, -3F, 6F, 2F, 6F),
                PartPose.offset(0F, 0F, 0F));
        pupil.addOrReplaceChild("facet0", CubeListBuilder.create()
                .texOffs(234, 0).addBox(-2.5F, -0.055F, 4.35F, 5F, 1F, 1F, new CubeDeformation(-0.37F, 0F, -0.33F))
                .texOffs(176, 0).addBox(-2.5F, 0.82F, 3.64F, 5F, 3F, 2F)
                .texOffs(197, 0).addBox(-2F, 3.56F, 2.7F, 4F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        pupil.addOrReplaceChild("facet1", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-2.5F, 0.06F, 4.55F, 5F, 3F, 3F, new CubeDeformation(0F, 0F, -0.43F))
                .texOffs(234, 0).addBox(-2.5F, -0.02F, 4.35F, 5F, 1F, 1F, new CubeDeformation(-0.37F, 0F, -0.33F))
                .texOffs(176, 0).addBox(-2.5F, 0.855F, 3.64F, 5F, 3F, 2F)
                .texOffs(197, 0).addBox(-2F, 3.595F, 2.7F, 4F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.785398F, 0F));
        pupil.addOrReplaceChild("facet2", CubeListBuilder.create()
                .texOffs(234, 0).addBox(-2.5F, -0.055F, 4.35F, 5F, 1F, 1F, new CubeDeformation(-0.37F, 0F, -0.33F))
                .texOffs(176, 0).addBox(-2.5F, 0.82F, 3.64F, 5F, 3F, 2F)
                .texOffs(197, 0).addBox(-2F, 3.56F, 2.7F, 4F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        pupil.addOrReplaceChild("facet3", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-2.5F, 0.06F, 4.55F, 5F, 3F, 3F, new CubeDeformation(0F, 0F, -0.43F))
                .texOffs(234, 0).addBox(-2.5F, -0.02F, 4.35F, 5F, 1F, 1F, new CubeDeformation(-0.37F, 0F, -0.33F))
                .texOffs(176, 0).addBox(-2.5F, 0.855F, 3.64F, 5F, 3F, 2F)
                .texOffs(197, 0).addBox(-2F, 3.595F, 2.7F, 4F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.35619F, 0F));
        pupil.addOrReplaceChild("facet4", CubeListBuilder.create()
                .texOffs(234, 0).addBox(-2.5F, -0.055F, 4.35F, 5F, 1F, 1F, new CubeDeformation(-0.37F, 0F, -0.33F))
                .texOffs(176, 0).addBox(-2.5F, 0.82F, 3.64F, 5F, 3F, 2F)
                .texOffs(197, 0).addBox(-2F, 3.56F, 2.7F, 4F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.14159F, 0F));
        pupil.addOrReplaceChild("facet5", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-2.5F, 0.06F, 4.55F, 5F, 3F, 3F, new CubeDeformation(0F, 0F, -0.43F))
                .texOffs(234, 0).addBox(-2.5F, -0.02F, 4.35F, 5F, 1F, 1F, new CubeDeformation(-0.37F, 0F, -0.33F))
                .texOffs(176, 0).addBox(-2.5F, 0.855F, 3.64F, 5F, 3F, 2F)
                .texOffs(197, 0).addBox(-2F, 3.595F, 2.7F, 4F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.92699F, 0F));
        pupil.addOrReplaceChild("facet6", CubeListBuilder.create()
                .texOffs(234, 0).addBox(-2.5F, -0.055F, 4.35F, 5F, 1F, 1F, new CubeDeformation(-0.37F, 0F, -0.33F))
                .texOffs(176, 0).addBox(-2.5F, 0.82F, 3.64F, 5F, 3F, 2F)
                .texOffs(197, 0).addBox(-2F, 3.56F, 2.7F, 4F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.71239F, 0F));
        pupil.addOrReplaceChild("facet7", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-2.5F, 0.06F, 4.55F, 5F, 3F, 3F, new CubeDeformation(0F, 0F, -0.43F))
                .texOffs(234, 0).addBox(-2.5F, -0.02F, 4.35F, 5F, 1F, 1F, new CubeDeformation(-0.37F, 0F, -0.33F))
                .texOffs(176, 0).addBox(-2.5F, 0.855F, 3.64F, 5F, 3F, 2F)
                .texOffs(197, 0).addBox(-2F, 3.595F, 2.7F, 4F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.49779F, 0F));

        // Nested strips subtract travel towards the corners of the eye.
        PartDefinition lid_upper = root.addOrReplaceChild("lid_upper", CubeListBuilder.create()
                .texOffs(0, 61).addBox(-4F, 9F, -20F, 4F, 3F, 20F)
                .texOffs(48, 61).addBox(0F, 9F, -20F, 4F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc1_upper = lid_upper.addOrReplaceChild("arc1_upper", CubeListBuilder.create()
                .texOffs(172, 0).addBox(-7F, 9.045F, -20F, 3F, 3F, 19F)
                .texOffs(208, 126).addBox(4F, 9.045F, -20F, 3F, 3F, 19F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc2_upper = arc1_upper.addOrReplaceChild("arc2_upper", CubeListBuilder.create()
                .texOffs(76, 64).addBox(-10F, 9.09F, -20F, 3F, 3F, 20F)
                .texOffs(102, 67).addBox(7F, 9.09F, -20F, 3F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc3_upper = arc2_upper.addOrReplaceChild("arc3_upper", CubeListBuilder.create()
                .texOffs(147, 29).addBox(-13F, 9.135F, -20F, 3F, 3F, 21F)
                .texOffs(195, 29).addBox(10F, 9.135F, -20F, 3F, 3F, 21F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc4_upper = arc3_upper.addOrReplaceChild("arc4_upper", CubeListBuilder.create()
                .texOffs(128, 77).addBox(-16F, 9.18F, -20F, 3F, 3F, 20F)
                .texOffs(174, 77).addBox(13F, 9.18F, -20F, 3F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc5_upper = arc4_upper.addOrReplaceChild("arc5_upper", CubeListBuilder.create()
                .texOffs(0, 130).addBox(-18F, 9.225F, -20F, 2F, 3F, 19F)
                .texOffs(23, 133).addBox(16F, 9.225F, -20F, 2F, 3F, 19F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc6_upper = arc5_upper.addOrReplaceChild("arc6_upper", CubeListBuilder.create()
                .texOffs(200, 80).addBox(-20F, 9.27F, -20F, 2F, 3F, 20F)
                .texOffs(0, 84).addBox(18F, 9.27F, -20F, 2F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc7_upper = arc6_upper.addOrReplaceChild("arc7_upper", CubeListBuilder.create()
                .texOffs(44, 84).addBox(-22F, 9.315F, -20F, 2F, 3F, 20F)
                .texOffs(68, 87).addBox(20F, 9.315F, -20F, 2F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        arc7_upper.addOrReplaceChild("arc8_upper", CubeListBuilder.create()
                .texOffs(46, 136).addBox(-24F, 9.36F, -20F, 2F, 3F, 19F)
                .texOffs(88, 136).addBox(22F, 9.36F, -20F, 2F, 3F, 19F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition snag_upper0 = arc6_upper.addOrReplaceChild("snag_upper0", CubeListBuilder.create()
                .texOffs(132, 0).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(-18F, 9.47F, -2F, 0.39F, 0.04F, 0.13F));
        snag_upper0.addOrReplaceChild("snag_upper0Fork", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-0.25F, -4F, 0F, 0.34F, 0.26F, -0.66F));
        snag_upper0.addOrReplaceChild("snag_upper0Spur", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -2F, 0F, 0.34F, -0.26F, 0.66F));
        PartDefinition snag_upper1 = arc3_upper.addOrReplaceChild("snag_upper1", CubeListBuilder.create()
                .texOffs(4, 0).addBox(-0.5F, -10F, -0.5F, 1F, 10F, 1F),
                PartPose.offsetAndRotation(-12F, 9.335F, -2F, 0.21F, -0.32F, -0.13F));
        snag_upper1.addOrReplaceChild("snag_upper1Crown", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -9.75F, 0F, 0.57F, 0.19F, 0.61F));
        snag_upper1.addOrReplaceChild("snag_upper1Fork", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(16, 0).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -8F, 0F, 0.34F, 0.26F, -0.77F));
        snag_upper1.addOrReplaceChild("snag_upper1Spur", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -6F, 0F, 0.34F, -0.26F, 0.77F));
        PartDefinition snag_upper2 = arc1_upper.addOrReplaceChild("snag_upper2", CubeListBuilder.create()
                .texOffs(30, 0).addBox(-0.5F, -7F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(-5F, 9.245F, -3F, 0.32F, 0.04F, 0.13F));
        snag_upper2.addOrReplaceChild("snag_upper2Fork", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(16, 0).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -5F, 0F, 0.34F, 0.26F, -0.88F));
        snag_upper2.addOrReplaceChild("snag_upper2Spur", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -3F, 0F, 0.34F, -0.26F, 0.88F));
        PartDefinition snag_upper3 = arc1_upper.addOrReplaceChild("snag_upper3", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -11F, -0.5F, 1F, 11F, 1F),
                PartPose.offsetAndRotation(6F, 9.245F, -4F, 0.26F, -0.32F, -0.13F));
        snag_upper3.addOrReplaceChild("snag_upper3Crown", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -10.75F, 0F, 0.57F, 0.19F, 0.61F));
        snag_upper3.addOrReplaceChild("snag_upper3Fork", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(16, 0).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -9F, 0F, 0.34F, 0.26F, -0.66F));
        snag_upper3.addOrReplaceChild("snag_upper3Spur", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -7F, 0F, 0.34F, -0.26F, 0.66F));
        PartDefinition snag_upper4 = arc5_upper.addOrReplaceChild("snag_upper4", CubeListBuilder.create()
                .texOffs(30, 0).addBox(-0.5F, -7F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(16F, 9.425F, -3F, 0.42F, 0.04F, 0.13F));
        snag_upper4.addOrReplaceChild("snag_upper4Fork", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(16, 0).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -5F, 0F, 0.34F, 0.26F, -0.77F));
        snag_upper4.addOrReplaceChild("snag_upper4Spur", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -3F, 0F, 0.34F, -0.26F, 0.77F));

        PartDefinition lid_lower = root.addOrReplaceChild("lid_lower", CubeListBuilder.create()
                .texOffs(92, 90).addBox(-4F, 9F, 0F, 4F, 3F, 20F)
                .texOffs(120, 100).addBox(0F, 9F, 0F, 4F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc1_lower = lid_lower.addOrReplaceChild("arc1_lower", CubeListBuilder.create()
                .texOffs(0, 37).addBox(-7F, 9.045F, -1F, 3F, 3F, 21F)
                .texOffs(48, 37).addBox(4F, 9.045F, -1F, 3F, 3F, 21F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc2_lower = arc1_lower.addOrReplaceChild("arc2_lower", CubeListBuilder.create()
                .texOffs(168, 100).addBox(-10F, 9.09F, 0F, 3F, 3F, 20F)
                .texOffs(194, 103).addBox(7F, 9.09F, 0F, 3F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc3_lower = arc2_lower.addOrReplaceChild("arc3_lower", CubeListBuilder.create()
                .texOffs(111, 146).addBox(-13F, 9.135F, 1F, 3F, 3F, 19F)
                .texOffs(155, 146).addBox(10F, 9.135F, 1F, 3F, 3F, 19F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc4_lower = arc3_lower.addOrReplaceChild("arc4_lower", CubeListBuilder.create()
                .texOffs(0, 107).addBox(-16F, 9.18F, 0F, 3F, 3F, 20F)
                .texOffs(26, 110).addBox(13F, 9.18F, 0F, 3F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc5_lower = arc4_lower.addOrReplaceChild("arc5_lower", CubeListBuilder.create()
                .texOffs(96, 37).addBox(-18F, 9.225F, -1F, 2F, 3F, 21F)
                .texOffs(121, 40).addBox(16F, 9.225F, -1F, 2F, 3F, 21F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc6_lower = arc5_lower.addOrReplaceChild("arc6_lower", CubeListBuilder.create()
                .texOffs(52, 113).addBox(-20F, 9.27F, 0F, 2F, 3F, 20F)
                .texOffs(96, 113).addBox(18F, 9.27F, 0F, 2F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc7_lower = arc6_lower.addOrReplaceChild("arc7_lower", CubeListBuilder.create()
                .texOffs(120, 123).addBox(-22F, 9.315F, 0F, 2F, 3F, 20F)
                .texOffs(164, 123).addBox(20F, 9.315F, 0F, 2F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        arc7_lower.addOrReplaceChild("arc8_lower", CubeListBuilder.create()
                .texOffs(146, 53).addBox(-24F, 9.36F, -1F, 2F, 3F, 21F)
                .texOffs(192, 53).addBox(22F, 9.36F, -1F, 2F, 3F, 21F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition snag_lower0 = arc5_lower.addOrReplaceChild("snag_lower0", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-0.5F, -8F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(-17F, 9.425F, 1F, -0.39F, 0.32F, 0.13F));
        snag_lower0.addOrReplaceChild("snag_lower0Crown", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -7.75F, 0F, -0.57F, 0.19F, -0.61F));
        snag_lower0.addOrReplaceChild("snag_lower0Fork", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(16, 0).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -6F, 0F, -0.34F, -0.26F, -0.66F));
        snag_lower0.addOrReplaceChild("snag_lower0Spur", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -4F, 0F, -0.34F, 0.26F, 0.66F));
        PartDefinition snag_lower1 = arc2_lower.addOrReplaceChild("snag_lower1", CubeListBuilder.create()
                .texOffs(132, 0).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(-8F, 9.29F, 3F, -0.21F, -0.04F, -0.13F));
        snag_lower1.addOrReplaceChild("snag_lower1Fork", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-0.25F, -4F, 0F, -0.34F, -0.26F, -0.77F));
        snag_lower1.addOrReplaceChild("snag_lower1Spur", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -2F, 0F, -0.34F, 0.26F, 0.77F));
        PartDefinition snag_lower2 = lid_lower.addOrReplaceChild("snag_lower2", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-0.5F, -9F, -0.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(2F, 9.2F, 2F, -0.32F, 0.32F, 0.13F));
        snag_lower2.addOrReplaceChild("snag_lower2Crown", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -8.75F, 0F, -0.57F, 0.19F, -0.61F));
        snag_lower2.addOrReplaceChild("snag_lower2Fork", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(16, 0).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -7F, 0F, -0.34F, -0.26F, -0.88F));
        snag_lower2.addOrReplaceChild("snag_lower2Spur", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -5F, 0F, -0.34F, 0.26F, 0.88F));
        PartDefinition snag_lower3 = arc3_lower.addOrReplaceChild("snag_lower3", CubeListBuilder.create()
                .texOffs(30, 0).addBox(-0.5F, -7F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(11F, 9.335F, 4F, -0.26F, -0.04F, -0.13F));
        snag_lower3.addOrReplaceChild("snag_lower3Fork", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(16, 0).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -5F, 0F, -0.34F, -0.26F, -0.66F));
        snag_lower3.addOrReplaceChild("snag_lower3Spur", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -3F, 0F, -0.34F, 0.26F, 0.66F));
        PartDefinition snag_lower4 = arc6_lower.addOrReplaceChild("snag_lower4", CubeListBuilder.create()
                .texOffs(172, 0).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(18F, 9.47F, 2F, -0.42F, 0.32F, 0.13F));
        snag_lower4.addOrReplaceChild("snag_lower4Fork", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-0.25F, -3F, 0F, -0.34F, -0.26F, -0.77F));
        snag_lower4.addOrReplaceChild("snag_lower4Spur", CubeListBuilder.create()
                .texOffs(209, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -1F, 0F, -0.34F, 0.26F, 0.77F));

        arc4_upper.addOrReplaceChild("grit0", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-13F, 9.75F, -0.8F));
        arc1_lower.addOrReplaceChild("grit1", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-6F, 9.75F, -0.2F));
        lid_upper.addOrReplaceChild("grit2", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-3F, 9.75F, -0.8F));
        arc1_lower.addOrReplaceChild("grit3", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(4F, 9.75F, -0.2F));
        arc3_upper.addOrReplaceChild("grit4", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(12F, 9.75F, 0.2F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
