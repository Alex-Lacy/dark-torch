package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ChrysalisModel extends EntityModel<LivingEntityRenderState> {
    public ChrysalisModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition sac = root.addOrReplaceChild("sac", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -12.25F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition ring0 = sac.addOrReplaceChild("ring0", CubeListBuilder.create()
                .texOffs(0, 111).addBox(-7.0F, -2.6F, 5.7F, 14.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 2.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring0.addOrReplaceChild("left0Wall", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(6.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring0.addOrReplaceChild("left0Fold", CubeListBuilder.create()
                .texOffs(0, 120).addBox(-7.0F, -2.39F, -2.0F, 7.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(8.0F, 0.0F, -5.8F, 0.0F, -0.90757F, 0.0F));
        ring0.addOrReplaceChild("right0Wall", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(-6.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring0.addOrReplaceChild("right0Fold", CubeListBuilder.create()
                .texOffs(8, 92).addBox(0.0F, -2.39F, -2.0F, 9.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-8.0F, 0.0F, -5.8F, 0.0F, 0.90757F, 0.0F));
        PartDefinition ring1 = sac.addOrReplaceChild("ring1", CubeListBuilder.create()
                .texOffs(4, 74).addBox(-9.0F, -2.6F, 5.7F, 18.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring1.addOrReplaceChild("left1Wall", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(8.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left1Fold = ring1.addOrReplaceChild("left1Fold", CubeListBuilder.create()
                .texOffs(12, 21).addBox(-11.0F, -2.39F, -2.0F, 11.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(10.0F, 0.0F, -5.8F, 0.0F, -1.39626F, 0.0F));
        left1Fold.addOrReplaceChild("left1Rib", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-11.32F, -1.0F, -1.0F, 11.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.7F, -2.12F, 0.0F, 0.0F, -0.15708F));
        ring1.addOrReplaceChild("right1Wall", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(-8.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right1Fold = ring1.addOrReplaceChild("right1Fold", CubeListBuilder.create()
                .texOffs(8, 92).addBox(0.0F, -2.39F, -2.0F, 9.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-10.0F, 0.0F, -5.8F, 0.0F, 1.39626F, 0.0F));
        right1Fold.addOrReplaceChild("right1Rib", CubeListBuilder.create()
                .texOffs(20, 120).addBox(0.32F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.7F, -2.12F, 0.0F, 0.0F, 0.15708F));
        PartDefinition ring2 = sac.addOrReplaceChild("ring2", CubeListBuilder.create()
                .texOffs(4, 101).addBox(-10.0F, -2.6F, 5.7F, 20.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 12.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring2.addOrReplaceChild("left2Wall", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(9.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left2Fold = ring2.addOrReplaceChild("left2Fold", CubeListBuilder.create()
                .texOffs(12, 29).addBox(-10.0F, -2.39F, -2.0F, 10.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(11.0F, 0.0F, -5.8F, 0.0F, -1.71042F, 0.0F));
        left2Fold.addOrReplaceChild("left2Rib", CubeListBuilder.create()
                .texOffs(20, 124).addBox(-10.32F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.7F, -2.12F, 0.0F, 0.0F, -0.15708F));
        ring2.addOrReplaceChild("right2Wall", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(-9.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right2Fold = ring2.addOrReplaceChild("right2Fold", CubeListBuilder.create()
                .texOffs(16, 0).addBox(0.0F, -2.39F, -2.0F, 12.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-11.0F, 0.0F, -5.8F, 0.0F, 1.71042F, 0.0F));
        right2Fold.addOrReplaceChild("right2Rib", CubeListBuilder.create()
                .texOffs(30, 37).addBox(0.32F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.7F, -2.12F, 0.0F, 0.0F, 0.15708F));
        PartDefinition ring3 = sac.addOrReplaceChild("ring3", CubeListBuilder.create()
                .texOffs(4, 101).addBox(-10.0F, -2.6F, 5.7F, 20.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 17.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring3.addOrReplaceChild("left3Wall", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(9.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left3Fold = ring3.addOrReplaceChild("left3Fold", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-12.0F, -2.39F, -2.0F, 12.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(11.0F, 0.0F, -5.8F, 0.0F, -1.74533F, 0.0F));
        left3Fold.addOrReplaceChild("left3Rib", CubeListBuilder.create()
                .texOffs(30, 37).addBox(-12.32F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.7F, -2.12F, 0.0F, 0.0F, -0.15708F));
        ring3.addOrReplaceChild("right3Wall", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(-9.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right3Fold = ring3.addOrReplaceChild("right3Fold", CubeListBuilder.create()
                .texOffs(12, 29).addBox(0.0F, -2.39F, -2.0F, 10.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-11.0F, 0.0F, -5.8F, 0.0F, 1.74533F, 0.0F));
        right3Fold.addOrReplaceChild("right3Rib", CubeListBuilder.create()
                .texOffs(20, 124).addBox(0.32F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.7F, -2.12F, 0.0F, 0.0F, 0.15708F));
        PartDefinition ring4 = sac.addOrReplaceChild("ring4", CubeListBuilder.create()
                .texOffs(4, 101).addBox(-10.0F, -2.6F, 5.7F, 20.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 22.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring4.addOrReplaceChild("left4Wall", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(9.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left4Fold = ring4.addOrReplaceChild("left4Fold", CubeListBuilder.create()
                .texOffs(12, 29).addBox(-10.0F, -2.39F, -2.0F, 10.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(11.0F, 0.0F, -5.8F, 0.0F, -1.67552F, 0.0F));
        left4Fold.addOrReplaceChild("left4Rib", CubeListBuilder.create()
                .texOffs(20, 124).addBox(-10.32F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.7F, -2.12F, 0.0F, 0.0F, -0.15708F));
        ring4.addOrReplaceChild("right4Wall", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(-9.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right4Fold = ring4.addOrReplaceChild("right4Fold", CubeListBuilder.create()
                .texOffs(16, 0).addBox(0.0F, -2.39F, -2.0F, 12.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-11.0F, 0.0F, -5.8F, 0.0F, 1.67552F, 0.0F));
        right4Fold.addOrReplaceChild("right4Rib", CubeListBuilder.create()
                .texOffs(30, 37).addBox(0.32F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.7F, -2.12F, 0.0F, 0.0F, 0.15708F));
        PartDefinition ring5 = sac.addOrReplaceChild("ring5", CubeListBuilder.create()
                .texOffs(4, 74).addBox(-9.0F, -2.6F, 5.7F, 18.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 27.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring5.addOrReplaceChild("left5Wall", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(8.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left5Fold = ring5.addOrReplaceChild("left5Fold", CubeListBuilder.create()
                .texOffs(12, 21).addBox(-11.0F, -2.39F, -2.0F, 11.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(10.0F, 0.0F, -5.8F, 0.0F, -1.44862F, 0.0F));
        left5Fold.addOrReplaceChild("left5Rib", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-11.32F, -1.0F, -1.0F, 11.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.7F, -2.12F, 0.0F, 0.0F, -0.15708F));
        ring5.addOrReplaceChild("right5Wall", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(-8.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right5Fold = ring5.addOrReplaceChild("right5Fold", CubeListBuilder.create()
                .texOffs(8, 92).addBox(0.0F, -2.39F, -2.0F, 9.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-10.0F, 0.0F, -5.8F, 0.0F, 1.44862F, 0.0F));
        right5Fold.addOrReplaceChild("right5Rib", CubeListBuilder.create()
                .texOffs(20, 120).addBox(0.32F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.7F, -2.12F, 0.0F, 0.0F, 0.15708F));
        PartDefinition ring6 = sac.addOrReplaceChild("ring6", CubeListBuilder.create()
                .texOffs(8, 83).addBox(-8.0F, -2.6F, 5.7F, 16.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 32.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring6.addOrReplaceChild("left6Wall", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(7.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring6.addOrReplaceChild("left6Fold", CubeListBuilder.create()
                .texOffs(16, 8).addBox(-8.0F, -2.39F, -2.0F, 8.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(9.0F, 0.0F, -5.8F, 0.0F, -1.09956F, 0.0F));
        ring6.addOrReplaceChild("right6Wall", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 5.0F, 12.0F),
                PartPose.offsetAndRotation(-7.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring6.addOrReplaceChild("right6Fold", CubeListBuilder.create()
                .texOffs(12, 29).addBox(0.0F, -2.39F, -2.0F, 10.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-9.0F, 0.0F, -5.8F, 0.0F, 1.09956F, 0.0F));
        PartDefinition horn0 = root.addOrReplaceChild("horn0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        horn0.addOrReplaceChild("horn0Base", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -17.0F, -2.0F, 4.0F, 17.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 14.0F, -0.15708F, 0.0F, 0.0F));
        horn0.addOrReplaceChild("horn0Stem", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-1.5F, -15.0F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -16.0F, 16.6F, 0.06981F, 0.0F, 0.0F));
        horn0.addOrReplaceChild("horn0Hook", CubeListBuilder.create()
                .texOffs(0, 88).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 11.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -30.0F, 15.6F, 0.59341F, 0.0F, 0.0F));
        horn0.addOrReplaceChild("horn0Silk0", CubeListBuilder.create()
                .texOffs(0, 101).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -38.0F, 10.4F, -0.36652F, 0.0F, -0.15708F));
        horn0.addOrReplaceChild("horn0Silk1", CubeListBuilder.create()
                .texOffs(0, 74).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 13.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -30.0F, 15.7F, -0.61087F, 0.0F, 0.34907F));
        PartDefinition horn1 = root.addOrReplaceChild("horn1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 1.62316F, 0.0F));
        horn1.addOrReplaceChild("horn1Base", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -17.0F, -2.0F, 4.0F, 17.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 14.0F, -0.15708F, 0.0F, 0.0F));
        horn1.addOrReplaceChild("horn1Stem", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-1.5F, -15.0F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -16.0F, 16.6F, 0.06981F, 0.0F, 0.0F));
        horn1.addOrReplaceChild("horn1Hook", CubeListBuilder.create()
                .texOffs(0, 88).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 11.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -30.0F, 15.6F, 0.59341F, 0.0F, 0.0F));
        horn1.addOrReplaceChild("horn1Silk0", CubeListBuilder.create()
                .texOffs(0, 101).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -38.0F, 10.4F, -0.36652F, 0.0F, -0.15708F));
        horn1.addOrReplaceChild("horn1Silk1", CubeListBuilder.create()
                .texOffs(0, 74).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 13.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -30.0F, 15.7F, -0.61087F, 0.0F, 0.34907F));
        PartDefinition horn2 = root.addOrReplaceChild("horn2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, -1.62316F, 0.0F));
        horn2.addOrReplaceChild("horn2Base", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -17.0F, -2.0F, 4.0F, 17.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 14.0F, -0.15708F, 0.0F, 0.0F));
        horn2.addOrReplaceChild("horn2Stem", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-1.5F, -15.0F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -16.0F, 16.6F, 0.06981F, 0.0F, 0.0F));
        horn2.addOrReplaceChild("horn2Hook", CubeListBuilder.create()
                .texOffs(0, 88).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 11.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -30.0F, 15.6F, 0.59341F, 0.0F, 0.0F));
        horn2.addOrReplaceChild("horn2Silk0", CubeListBuilder.create()
                .texOffs(0, 101).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -38.0F, 10.4F, -0.36652F, 0.0F, -0.15708F));
        horn2.addOrReplaceChild("horn2Silk1", CubeListBuilder.create()
                .texOffs(0, 74).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 13.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -30.0F, 15.7F, -0.61087F, 0.0F, 0.34907F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
