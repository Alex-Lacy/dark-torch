package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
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
                .texOffs(0, 153).addBox(-14F, 1F, -16F, 28F, 7F, 2F)
                .texOffs(60, 153).addBox(-14F, 1F, 14F, 28F, 7F, 2F),
                PartPose.offset(0F, 13F, 0F));
        ball.addOrReplaceChild("outerWest", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-9F, 1F, -11F, 9F, 7F, 22F),
                PartPose.offset(-14F, 0F, 0F));
        ball.addOrReplaceChild("outerEast", CubeListBuilder.create()
                .texOffs(0, 37).addBox(0F, 1F, -11F, 9F, 7F, 22F),
                PartPose.offset(14F, 0F, 0F));

        // Each panel pivots at its outer edge so the shaft can expand through it.
        PartDefinition iris = ball.addOrReplaceChild("iris", CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        iris.addOrReplaceChild("north", CubeListBuilder.create()
                .texOffs(76, 135).addBox(0F, 0F, 0F, 28F, 8F, 9F),
                PartPose.offset(-14F, 0F, -14F));
        iris.addOrReplaceChild("south", CubeListBuilder.create()
                .texOffs(150, 135).addBox(0F, 0F, -9F, 28F, 8F, 9F),
                PartPose.offset(-14F, 0F, 14F));
        iris.addOrReplaceChild("west", CubeListBuilder.create()
                .texOffs(0, 135).addBox(0F, 0F, -5F, 9F, 8F, 10F),
                PartPose.offset(-14F, 0F, 0F));
        iris.addOrReplaceChild("east", CubeListBuilder.create()
                .texOffs(38, 135).addBox(-9F, 0F, -5F, 9F, 8F, 10F),
                PartPose.offset(14F, 0F, 0F));

        ball.addOrReplaceChild("pupil", CubeListBuilder.create()
                .texOffs(174, 153).addBox(-5F, 0F, -5F, 10F, 3F, 1F)
                .texOffs(228, 135).addBox(-5F, 0F, -4F, 1F, 3F, 8F)
                .texOffs(174, 153).addBox(-5F, 0F, 4F, 10F, 3F, 1F)
                .texOffs(228, 135).addBox(4F, 0F, -4F, 1F, 3F, 8F)
                .texOffs(196, 153).addBox(-4F, 3F, -4F, 8F, 3F, 1F)
                .texOffs(120, 153).addBox(-4F, 3F, -3F, 1F, 3F, 6F)
                .texOffs(196, 153).addBox(-4F, 3F, 3F, 8F, 3F, 1F)
                .texOffs(120, 153).addBox(3F, 3F, -3F, 1F, 3F, 6F)
                .texOffs(138, 153).addBox(-3F, 6F, -3F, 6F, 2F, 6F),
                PartPose.offset(0F, 0F, 0F));

        // Nested strips subtract travel towards the corners of the eye.
        PartDefinition lid_upper = root.addOrReplaceChild("lid_upper", CubeListBuilder.create()
                .texOffs(0, 113).addBox(-10F, 9F, -20F, 10F, 3F, 19F)
                .texOffs(100, 66).addBox(0F, 9F, -20F, 10F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition shelf_upper = lid_upper.addOrReplaceChild("shelf_upper", CubeListBuilder.create()
                .texOffs(116, 37).addBox(-15F, 9.13F, -20F, 5F, 3F, 21F)
                .texOffs(62, 37).addBox(10F, 9.13F, -20F, 5F, 3F, 22F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition bank_upper = shelf_upper.addOrReplaceChild("bank_upper", CubeListBuilder.create()
                .texOffs(160, 66).addBox(-20F, 9.26F, -20F, 5F, 3F, 20F)
                .texOffs(0, 90).addBox(15F, 9.26F, -20F, 5F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        bank_upper.addOrReplaceChild("corner_upper", CubeListBuilder.create()
                .texOffs(58, 113).addBox(-24F, 9.39F, -20F, 4F, 3F, 19F)
                .texOffs(104, 113).addBox(20F, 9.39F, -20F, 4F, 3F, 19F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition snag_upper0 = bank_upper.addOrReplaceChild("snag_upper0", CubeListBuilder.create()
                .texOffs(166, 153).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(-18F, 9.46F, -2F, 0.39F, 0.04F, 0.13F));
        snag_upper0.addOrReplaceChild("snag_upper0Fork", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-0.25F, -4F, 0F, 0.34F, 0.26F, -0.66F));
        snag_upper0.addOrReplaceChild("snag_upper0Spur", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -2F, 0F, 0.34F, -0.26F, 0.66F));
        PartDefinition snag_upper1 = shelf_upper.addOrReplaceChild("snag_upper1", CubeListBuilder.create()
                .texOffs(246, 135).addBox(-0.5F, -10F, -0.5F, 1F, 10F, 1F),
                PartPose.offsetAndRotation(-12F, 9.33F, -2F, 0.21F, -0.32F, -0.13F));
        snag_upper1.addOrReplaceChild("snag_upper1Crown", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -9.75F, 0F, 0.57F, 0.19F, 0.61F));
        snag_upper1.addOrReplaceChild("snag_upper1Fork", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(218, 153).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -8F, 0F, 0.34F, 0.26F, -0.77F));
        snag_upper1.addOrReplaceChild("snag_upper1Spur", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -6F, 0F, 0.34F, -0.26F, 0.77F));
        PartDefinition snag_upper2 = lid_upper.addOrReplaceChild("snag_upper2", CubeListBuilder.create()
                .texOffs(162, 153).addBox(-0.5F, -7F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(-5F, 9.2F, -3F, 0.32F, 0.04F, 0.13F));
        snag_upper2.addOrReplaceChild("snag_upper2Fork", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(218, 153).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -5F, 0F, 0.34F, 0.26F, -0.88F));
        snag_upper2.addOrReplaceChild("snag_upper2Spur", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -3F, 0F, 0.34F, -0.26F, 0.88F));
        PartDefinition snag_upper3 = lid_upper.addOrReplaceChild("snag_upper3", CubeListBuilder.create()
                .texOffs(224, 135).addBox(-0.5F, -11F, -0.5F, 1F, 11F, 1F),
                PartPose.offsetAndRotation(6F, 9.2F, -3F, 0.26F, -0.32F, -0.13F));
        snag_upper3.addOrReplaceChild("snag_upper3Crown", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -10.75F, 0F, 0.57F, 0.19F, 0.61F));
        snag_upper3.addOrReplaceChild("snag_upper3Fork", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(218, 153).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -9F, 0F, 0.34F, 0.26F, -0.66F));
        snag_upper3.addOrReplaceChild("snag_upper3Spur", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -7F, 0F, 0.34F, -0.26F, 0.66F));
        PartDefinition snag_upper4 = bank_upper.addOrReplaceChild("snag_upper4", CubeListBuilder.create()
                .texOffs(162, 153).addBox(-0.5F, -7F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(16F, 9.46F, -2F, 0.42F, 0.04F, 0.13F));
        snag_upper4.addOrReplaceChild("snag_upper4Fork", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(218, 153).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -5F, 0F, 0.34F, 0.26F, -0.77F));
        snag_upper4.addOrReplaceChild("snag_upper4Spur", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -3F, 0F, 0.34F, -0.26F, 0.77F));

        PartDefinition lid_lower = root.addOrReplaceChild("lid_lower", CubeListBuilder.create()
                .texOffs(168, 37).addBox(-10F, 9F, -1F, 10F, 3F, 21F)
                .texOffs(50, 90).addBox(0F, 9F, 0F, 10F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition shelf_lower = lid_lower.addOrReplaceChild("shelf_lower", CubeListBuilder.create()
                .texOffs(150, 113).addBox(-15F, 9.13F, 1F, 5F, 3F, 19F)
                .texOffs(198, 113).addBox(10F, 9.13F, 2F, 5F, 3F, 18F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition bank_lower = shelf_lower.addOrReplaceChild("bank_lower", CubeListBuilder.create()
                .texOffs(110, 90).addBox(-20F, 9.26F, 0F, 5F, 3F, 20F)
                .texOffs(160, 90).addBox(15F, 9.26F, 0F, 5F, 3F, 20F),
                PartPose.offset(0F, 0F, 0F));
        bank_lower.addOrReplaceChild("corner_lower", CubeListBuilder.create()
                .texOffs(0, 66).addBox(-24F, 9.39F, -1F, 4F, 3F, 21F)
                .texOffs(50, 66).addBox(20F, 9.39F, -1F, 4F, 3F, 21F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition snag_lower0 = bank_lower.addOrReplaceChild("snag_lower0", CubeListBuilder.create()
                .texOffs(134, 153).addBox(-0.5F, -8F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(-17F, 9.46F, 2F, -0.39F, 0.32F, 0.13F));
        snag_lower0.addOrReplaceChild("snag_lower0Crown", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -7.75F, 0F, -0.57F, 0.19F, -0.61F));
        snag_lower0.addOrReplaceChild("snag_lower0Fork", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(218, 153).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -6F, 0F, -0.34F, -0.26F, -0.66F));
        snag_lower0.addOrReplaceChild("snag_lower0Spur", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -4F, 0F, -0.34F, 0.26F, 0.66F));
        PartDefinition snag_lower1 = lid_lower.addOrReplaceChild("snag_lower1", CubeListBuilder.create()
                .texOffs(166, 153).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(-8F, 9.2F, 2F, -0.21F, -0.04F, -0.13F));
        snag_lower1.addOrReplaceChild("snag_lower1Fork", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-0.25F, -4F, 0F, -0.34F, -0.26F, -0.77F));
        snag_lower1.addOrReplaceChild("snag_lower1Spur", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -2F, 0F, -0.34F, 0.26F, 0.77F));
        PartDefinition snag_lower2 = lid_lower.addOrReplaceChild("snag_lower2", CubeListBuilder.create()
                .texOffs(250, 135).addBox(-0.5F, -9F, -0.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(2F, 9.2F, 2F, -0.32F, 0.32F, 0.13F));
        snag_lower2.addOrReplaceChild("snag_lower2Crown", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -8.75F, 0F, -0.57F, 0.19F, -0.61F));
        snag_lower2.addOrReplaceChild("snag_lower2Fork", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(218, 153).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -7F, 0F, -0.34F, -0.26F, -0.88F));
        snag_lower2.addOrReplaceChild("snag_lower2Spur", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -5F, 0F, -0.34F, 0.26F, 0.88F));
        PartDefinition snag_lower3 = shelf_lower.addOrReplaceChild("snag_lower3", CubeListBuilder.create()
                .texOffs(162, 153).addBox(-0.5F, -7F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(11F, 9.33F, 5F, -0.26F, -0.04F, -0.13F));
        snag_lower3.addOrReplaceChild("snag_lower3Fork", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                .texOffs(218, 153).addBox(-0.46F, -3.2F, 0.4F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.25F, -5F, 0F, -0.34F, -0.26F, -0.66F));
        snag_lower3.addOrReplaceChild("snag_lower3Spur", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -3F, 0F, -0.34F, 0.26F, 0.66F));
        PartDefinition snag_lower4 = bank_lower.addOrReplaceChild("snag_lower4", CubeListBuilder.create()
                .texOffs(170, 153).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(18F, 9.46F, 2F, -0.42F, 0.32F, 0.13F));
        snag_lower4.addOrReplaceChild("snag_lower4Fork", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-0.25F, -3F, 0F, -0.34F, -0.26F, -0.77F));
        snag_lower4.addOrReplaceChild("snag_lower4Spur", CubeListBuilder.create()
                .texOffs(214, 153).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.25F, -1F, 0F, -0.34F, 0.26F, 0.77F));

        shelf_upper.addOrReplaceChild("grit0", CubeListBuilder.create()
                .texOffs(224, 153).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-13F, 9.75F, 0.2F));
        lid_lower.addOrReplaceChild("grit1", CubeListBuilder.create()
                .texOffs(224, 153).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-6F, 9.75F, -0.2F));
        lid_upper.addOrReplaceChild("grit2", CubeListBuilder.create()
                .texOffs(224, 153).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-3F, 9.75F, -1.8F));
        lid_lower.addOrReplaceChild("grit3", CubeListBuilder.create()
                .texOffs(224, 153).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(4F, 9.75F, 0.8F));
        shelf_upper.addOrReplaceChild("grit4", CubeListBuilder.create()
                .texOffs(224, 153).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(12F, 9.75F, 1.2F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
