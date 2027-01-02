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
                PartPose.offsetAndRotation(0.0F, -11.6F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition ring0 = sac.addOrReplaceChild("ring0", CubeListBuilder.create()
                .texOffs(20, 117).addBox(-6.0F, -2.5F, 4.0F, 12.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring0.addOrReplaceChild("left0Wall", CubeListBuilder.create()
                .texOffs(0, 101).addBox(-1.0F, -2.5F, -4.0F, 2.0F, 5.0F, 8.0F),
                PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring0.addOrReplaceChild("left0Fold", CubeListBuilder.create()
                .texOffs(24, 71).addBox(-5.0F, -2.5F, -2.0F, 5.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, -4.0F, 0.0F, -0.87266F, 0.0F));
        ring0.addOrReplaceChild("right0Wall", CubeListBuilder.create()
                .texOffs(0, 114).addBox(-1.0F, -2.5F, -4.0F, 2.0F, 5.0F, 8.0F),
                PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring0.addOrReplaceChild("right0Fold", CubeListBuilder.create()
                .texOffs(24, 78).addBox(0.0F, -2.5F, -2.0F, 7.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, -4.0F, 0.0F, 0.87266F, 0.0F));
        PartDefinition ring1 = sac.addOrReplaceChild("ring1", CubeListBuilder.create()
                .texOffs(24, 85).addBox(-8.0F, -2.5F, 5.0F, 16.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring1.addOrReplaceChild("left1Wall", CubeListBuilder.create()
                .texOffs(0, 41).addBox(-1.5F, -2.5F, -5.0F, 3.0F, 5.0F, 10.0F),
                PartPose.offsetAndRotation(6.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left1Fold = ring1.addOrReplaceChild("left1Fold", CubeListBuilder.create()
                .texOffs(24, 92).addBox(-9.0F, -2.5F, -2.0F, 9.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(8.0F, 0.0F, -5.0F, 0.0F, -1.25664F, 0.0F));
        left1Fold.addOrReplaceChild("left1Rib", CubeListBuilder.create()
                .texOffs(16, 9).addBox(-9.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.8F, -1.92F, 0.0F, 0.0F, -0.19199F));
        ring1.addOrReplaceChild("right1Wall", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-1.5F, -2.5F, -5.0F, 3.0F, 5.0F, 10.0F),
                PartPose.offsetAndRotation(-6.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right1Fold = ring1.addOrReplaceChild("right1Fold", CubeListBuilder.create()
                .texOffs(24, 78).addBox(0.0F, -2.5F, -2.0F, 7.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-8.0F, 0.0F, -5.0F, 0.0F, 1.25664F, 0.0F));
        right1Fold.addOrReplaceChild("right1Rib", CubeListBuilder.create()
                .texOffs(20, 124).addBox(1.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.8F, -1.92F, 0.0F, 0.0F, 0.19199F));
        PartDefinition ring2 = sac.addOrReplaceChild("ring2", CubeListBuilder.create()
                .texOffs(24, 109).addBox(-9.0F, -2.5F, 5.0F, 18.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 12.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring2.addOrReplaceChild("left2Wall", CubeListBuilder.create()
                .texOffs(0, 71).addBox(-1.0F, -2.5F, -5.0F, 2.0F, 5.0F, 10.0F),
                PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left2Fold = ring2.addOrReplaceChild("left2Fold", CubeListBuilder.create()
                .texOffs(26, 36).addBox(-8.0F, -2.5F, -2.0F, 8.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(9.0F, 0.0F, -5.0F, 0.0F, -1.36136F, 0.0F));
        left2Fold.addOrReplaceChild("left2Rib", CubeListBuilder.create()
                .texOffs(26, 56).addBox(-8.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.8F, -1.92F, 0.0F, 0.0F, -0.19199F));
        ring2.addOrReplaceChild("right2Wall", CubeListBuilder.create()
                .texOffs(0, 86).addBox(-1.0F, -2.5F, -5.0F, 2.0F, 5.0F, 10.0F),
                PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right2Fold = ring2.addOrReplaceChild("right2Fold", CubeListBuilder.create()
                .texOffs(26, 43).addBox(0.0F, -2.5F, -2.0F, 10.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-9.0F, 0.0F, -5.0F, 0.0F, 1.36136F, 0.0F));
        right2Fold.addOrReplaceChild("right2Rib", CubeListBuilder.create()
                .texOffs(26, 60).addBox(1.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.8F, -1.92F, 0.0F, 0.0F, 0.19199F));
        PartDefinition ring3 = sac.addOrReplaceChild("ring3", CubeListBuilder.create()
                .texOffs(24, 109).addBox(-9.0F, -2.5F, 5.0F, 18.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 17.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring3.addOrReplaceChild("left3Wall", CubeListBuilder.create()
                .texOffs(0, 71).addBox(-1.0F, -2.5F, -5.0F, 2.0F, 5.0F, 10.0F),
                PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left3Fold = ring3.addOrReplaceChild("left3Fold", CubeListBuilder.create()
                .texOffs(26, 43).addBox(-10.0F, -2.5F, -2.0F, 10.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(9.0F, 0.0F, -5.0F, 0.0F, -1.37881F, 0.0F));
        left3Fold.addOrReplaceChild("left3Rib", CubeListBuilder.create()
                .texOffs(26, 60).addBox(-10.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.8F, -1.92F, 0.0F, 0.0F, -0.19199F));
        ring3.addOrReplaceChild("right3Wall", CubeListBuilder.create()
                .texOffs(0, 86).addBox(-1.0F, -2.5F, -5.0F, 2.0F, 5.0F, 10.0F),
                PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right3Fold = ring3.addOrReplaceChild("right3Fold", CubeListBuilder.create()
                .texOffs(26, 36).addBox(0.0F, -2.5F, -2.0F, 8.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-9.0F, 0.0F, -5.0F, 0.0F, 1.37881F, 0.0F));
        right3Fold.addOrReplaceChild("right3Rib", CubeListBuilder.create()
                .texOffs(26, 56).addBox(1.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.8F, -1.92F, 0.0F, 0.0F, 0.19199F));
        PartDefinition ring4 = sac.addOrReplaceChild("ring4", CubeListBuilder.create()
                .texOffs(24, 109).addBox(-9.0F, -2.5F, 5.0F, 18.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 22.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring4.addOrReplaceChild("left4Wall", CubeListBuilder.create()
                .texOffs(0, 71).addBox(-1.0F, -2.5F, -5.0F, 2.0F, 5.0F, 10.0F),
                PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left4Fold = ring4.addOrReplaceChild("left4Fold", CubeListBuilder.create()
                .texOffs(26, 36).addBox(-8.0F, -2.5F, -2.0F, 8.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(9.0F, 0.0F, -5.0F, 0.0F, -1.36136F, 0.0F));
        left4Fold.addOrReplaceChild("left4Rib", CubeListBuilder.create()
                .texOffs(26, 56).addBox(-8.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.8F, -1.92F, 0.0F, 0.0F, -0.19199F));
        ring4.addOrReplaceChild("right4Wall", CubeListBuilder.create()
                .texOffs(0, 86).addBox(-1.0F, -2.5F, -5.0F, 2.0F, 5.0F, 10.0F),
                PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right4Fold = ring4.addOrReplaceChild("right4Fold", CubeListBuilder.create()
                .texOffs(26, 43).addBox(0.0F, -2.5F, -2.0F, 10.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-9.0F, 0.0F, -5.0F, 0.0F, 1.36136F, 0.0F));
        right4Fold.addOrReplaceChild("right4Rib", CubeListBuilder.create()
                .texOffs(26, 60).addBox(1.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.8F, -1.92F, 0.0F, 0.0F, 0.19199F));
        PartDefinition ring5 = sac.addOrReplaceChild("ring5", CubeListBuilder.create()
                .texOffs(24, 85).addBox(-8.0F, -2.5F, 5.0F, 16.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 27.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring5.addOrReplaceChild("left5Wall", CubeListBuilder.create()
                .texOffs(0, 41).addBox(-1.5F, -2.5F, -5.0F, 3.0F, 5.0F, 10.0F),
                PartPose.offsetAndRotation(6.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring5.addOrReplaceChild("left5Fold", CubeListBuilder.create()
                .texOffs(24, 92).addBox(-9.0F, -2.5F, -2.0F, 9.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(8.0F, 0.0F, -5.0F, 0.0F, -1.25664F, 0.0F));
        ring5.addOrReplaceChild("right5Wall", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-1.5F, -2.5F, -5.0F, 3.0F, 5.0F, 10.0F),
                PartPose.offsetAndRotation(-6.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring5.addOrReplaceChild("right5Fold", CubeListBuilder.create()
                .texOffs(24, 78).addBox(0.0F, -2.5F, -2.0F, 7.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-8.0F, 0.0F, -5.0F, 0.0F, 1.25664F, 0.0F));
        PartDefinition ring6 = sac.addOrReplaceChild("ring6", CubeListBuilder.create()
                .texOffs(20, 117).addBox(-6.0F, -2.5F, 4.0F, 12.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 32.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring6.addOrReplaceChild("left6Wall", CubeListBuilder.create()
                .texOffs(0, 101).addBox(-1.0F, -2.5F, -4.0F, 2.0F, 5.0F, 8.0F),
                PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring6.addOrReplaceChild("left6Fold", CubeListBuilder.create()
                .texOffs(24, 71).addBox(-5.0F, -2.5F, -2.0F, 5.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, -4.0F, 0.0F, -0.90757F, 0.0F));
        ring6.addOrReplaceChild("right6Wall", CubeListBuilder.create()
                .texOffs(0, 114).addBox(-1.0F, -2.5F, -4.0F, 2.0F, 5.0F, 8.0F),
                PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ring6.addOrReplaceChild("right6Fold", CubeListBuilder.create()
                .texOffs(24, 78).addBox(0.0F, -2.5F, -2.0F, 7.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, -4.0F, 0.0F, 0.90757F, 0.0F));
        PartDefinition crown = sac.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(12, 13).addBox(-5.5F, -0.98F, -5.0F, 11.0F, 2.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition knot = crown.addOrReplaceChild("knot", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-4.0F, -1.7F, -3.5F, 8.0F, 2.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.20944F, 0.0F));
        PartDefinition twist = knot.addOrReplaceChild("twist", CubeListBuilder.create()
                .texOffs(20, 101).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -1.4F, 0.0F, 0.0F, 0.5236F, -0.12217F));
        twist.addOrReplaceChild("stem", CubeListBuilder.create()
                .texOffs(26, 50).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.59341F, 0.17453F));
        sac.addOrReplaceChild("heel", CubeListBuilder.create()
                .texOffs(12, 25).addBox(-5.5F, -0.5F, -5.0F, 11.0F, 1.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 34.74F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition horn0 = root.addOrReplaceChild("horn0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        horn0.addOrReplaceChild("horn0Base", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-1.5F, -17.0F, -1.5F, 3.0F, 17.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 9.15F, -0.06981F, 0.0F, 0.0F));
        horn0.addOrReplaceChild("horn0Stem", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -18.0F, -1.0F, 2.0F, 19.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -16.0F, 10.3F, -0.01745F, 0.0F, 0.0F));
        horn0.addOrReplaceChild("horn0Hook", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 11.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -33.0F, 10.41F, 0.40143F, 0.0F, 0.03491F));
        horn0.addOrReplaceChild("horn0Silk", CubeListBuilder.create()
                .texOffs(20, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -42.0F, 7.0F, -1.32645F, 0.0F, 0.0F));
        PartDefinition horn1 = root.addOrReplaceChild("horn1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 1.67552F, 0.0F));
        horn1.addOrReplaceChild("horn1Base", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-1.5F, -17.0F, -1.5F, 3.0F, 17.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 9.15F, -0.06981F, 0.0F, 0.0F));
        horn1.addOrReplaceChild("horn1Stem", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -18.0F, -1.0F, 2.0F, 19.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -16.0F, 10.3F, -0.01745F, 0.0F, 0.0F));
        horn1.addOrReplaceChild("horn1Hook", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 11.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -33.0F, 10.41F, 0.40143F, 0.0F, 0.03491F));
        horn1.addOrReplaceChild("horn1Silk", CubeListBuilder.create()
                .texOffs(20, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -42.0F, 7.0F, -1.32645F, 0.0F, 0.0F));
        PartDefinition horn2 = root.addOrReplaceChild("horn2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, -1.67552F, 0.0F));
        horn2.addOrReplaceChild("horn2Base", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-1.5F, -17.0F, -1.5F, 3.0F, 17.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 9.15F, -0.06981F, 0.0F, 0.0F));
        horn2.addOrReplaceChild("horn2Stem", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -18.0F, -1.0F, 2.0F, 19.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -16.0F, 10.3F, -0.01745F, 0.0F, 0.0F));
        horn2.addOrReplaceChild("horn2Hook", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 11.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -33.0F, 10.41F, 0.40143F, 0.0F, 0.03491F));
        horn2.addOrReplaceChild("horn2Silk", CubeListBuilder.create()
                .texOffs(20, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -42.0F, 7.0F, -1.32645F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
