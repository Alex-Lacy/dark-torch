package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LeanKineModel extends EntityModel<LivingEntityRenderState> {
    public LeanKineModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition belly = body.addOrReplaceChild("belly", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -10.0F, -14.0F, 12.0F, 19.0F, 33.0F)
                .texOffs(0, 52).addBox(-4.0F, -13.2F, -15.0F, 8.0F, 5.0F, 33.0F)
                .texOffs(72, 129).addBox(-5.0F, 7.0F, -13.0F, 10.0F, 7.0F, 18.0F)
                .texOffs(0, 90).addBox(-2.0F, -14.6F, -14.7F, 4.0F, 3.0F, 34.0F)
                .texOffs(72, 224).addBox(-1.5F, -16.6F, -9.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(72, 224).addBox(-1.5F, -16.2F, -3.5F, 3.0F, 3.0F, 3.0F)
                .texOffs(72, 224).addBox(-1.5F, -16.0F, 2.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(72, 224).addBox(-1.5F, -16.2F, 7.5F, 3.0F, 3.0F, 3.0F)
                .texOffs(72, 224).addBox(-1.5F, -16.6F, 13.0F, 3.0F, 3.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition chest = body.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-10.0F, -14.0F, -10.0F, 20.0F, 30.0F, 20.0F)
                .texOffs(198, 158).addBox(-7.0F, -17.0F, -7.0F, 14.0F, 6.0F, 15.0F)
                .texOffs(198, 135).addBox(-6.5F, 13.0F, -9.0F, 13.0F, 8.0F, 15.0F)
                .texOffs(134, 196).addBox(-3.0F, -19.0F, -5.0F, 6.0F, 4.0F, 12.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -19.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition hips = body.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(182, 0).addBox(-9.0F, -12.0F, -7.0F, 18.0F, 23.0F, 15.0F)
                .texOffs(168, 179).addBox(-6.5F, -14.2F, -5.7F, 13.0F, 5.0F, 12.0F)
                .texOffs(92, 195).addBox(-5.0F, 8.0F, -5.0F, 10.0F, 6.0F, 11.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 20.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition tail = hips.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(248, 0).addBox(-1.0F, -1.0F, -0.2F, 2.0F, 23.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, -10.0F, 7.0F, 0.1745F, 0.0F, 0.0F));

        tail.addOrReplaceChild("switchHair", CubeListBuilder.create()
                .texOffs(48, 178).addBox(-1.5F, 0.2F, -1.0F, 3.0F, 15.0F, 2.0F)
                .texOffs(42, 195).addBox(-2.0F, 13.0F, -2.0F, 4.0F, 9.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 21.1F, 1.0F, -0.2269F, 0.0F, 0.0F));

        PartDefinition neck = chest.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(90, 50).addBox(-6.0F, -7.0F, -31.0F, 12.0F, 14.0F, 34.0F)
                .texOffs(76, 98).addBox(-4.0F, -9.0F, -27.0F, 8.0F, 4.0F, 27.0F)
                .texOffs(182, 73).addBox(-3.0F, 6.0F, -26.0F, 6.0F, 7.0F, 25.0F)
                .texOffs(158, 135).addBox(-1.0F, 11.0F, -21.0F, 2.0F, 6.0F, 18.0F),
            PartPose.offsetAndRotation(0.0F, -4.0F, -6.0F, 0.3491F, 0.0F, 0.0F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(182, 105).addBox(-8.0F, -8.0F, -11.0F, 16.0F, 15.0F, 15.0F)
                .texOffs(170, 196).addBox(-6.5F, -10.0F, -9.0F, 13.0F, 4.0F, 11.0F)
                .texOffs(0, 157).addBox(-5.5F, -4.0F, -22.0F, 11.0F, 9.0F, 13.0F)
                .texOffs(0, 197).addBox(-7.0F, 0.0F, -26.0F, 14.0F, 6.0F, 7.0F)
                .texOffs(96, 212).addBox(-6.0F, 5.0F, -25.0F, 12.0F, 3.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -31.0F, -0.1745F, 0.0F, 0.0F));

        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 127).addBox(-5.0F, 1.0F, -24.0F, 10.0F, 4.0F, 26.0F)
                .texOffs(72, 154).addBox(-4.0F, 0.8F, -23.0F, 8.0F, 2.0F, 21.0F)
                .texOffs(170, 211).addBox(-5.5F, -1.0F, -25.0F, 11.0F, 4.0F, 4.0F)
                .texOffs(146, 212).addBox(-4.5F, -2.0F, -24.0F, 9.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 6.0F, -4.0F, 0.0349F, 0.0F, 0.0F));

        head.addOrReplaceChild("tongue", CubeListBuilder.create()
                .texOffs(20, 210).addBox(-2.5F, -0.75F, -8.0F, 5.0F, 2.0F, 8.0F),
            PartPose.offsetAndRotation(0.0F, 9.25F, -13.0F, 0.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("earLeft", CubeListBuilder.create()
                .texOffs(66, 212).addBox(0.0F, -1.0F, -2.0F, 10.0F, 3.0F, 5.0F)
                .texOffs(128, 212).addBox(6.0F, -0.6F, -1.0F, 6.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(7.0F, -4.0F, -2.0F, 0.0F, -0.384F, 0.5411F));

        head.addOrReplaceChild("hornLeft", CubeListBuilder.create()
                .texOffs(0, 210).addBox(-2.5F, -4.0F, -2.5F, 5.0F, 6.0F, 5.0F)
                .texOffs(200, 211).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 4.0F, 4.0F),
            PartPose.offsetAndRotation(6.0F, -7.0F, -4.0F, 0.1396F, 0.0F, 0.6109F));

        head.addOrReplaceChild("cheekLeft", CubeListBuilder.create()
                .texOffs(218, 179).addBox(-2.0F, -3.0F, -3.0F, 4.0F, 9.0F, 8.0F),
            PartPose.offsetAndRotation(6.6F, 3.0F, -6.0F, 0.3142F, 0.0F, 0.0F));

        belly.addOrReplaceChild("ragLeft", CubeListBuilder.create()
                .texOffs(0, 200).addBox(0.0F, 0.0F, -12.0F, 0.0F, 17.0F, 24.0F),
            PartPose.offsetAndRotation(8.6F, 1.0F, 1.0F, 0.0F, 0.0F, -0.07F));

        belly.addOrReplaceChild("ribLeft0", CubeListBuilder.create()
                .texOffs(48, 157).addBox(-2.0F, -1.0F, -1.5F, 4.0F, 18.0F, 3.0F),
            PartPose.offsetAndRotation(7.2F, -9.0F, -10.0F, 0.1571F, 0.0F, 0.0175F));

        belly.addOrReplaceChild("ribLeft1", CubeListBuilder.create()
                .texOffs(168, 159).addBox(-2.0F, -1.0F, -1.5F, 4.0F, 17.0F, 3.0F),
            PartPose.offsetAndRotation(6.82F, -9.0F, -5.6F, 0.2094F, 0.0F, 0.0524F));

        belly.addOrReplaceChild("ribLeft2", CubeListBuilder.create()
                .texOffs(130, 176).addBox(-2.0F, -1.0F, -1.5F, 4.0F, 16.0F, 3.0F),
            PartPose.offsetAndRotation(6.44F, -9.0F, -1.2F, 0.2618F, 0.0F, 0.0873F));

        belly.addOrReplaceChild("ribLeft3", CubeListBuilder.create()
                .texOffs(92, 177).addBox(-2.0F, -1.0F, -1.5F, 4.0F, 15.0F, 3.0F),
            PartPose.offsetAndRotation(6.06F, -9.0F, 3.2F, 0.3142F, 0.0F, 0.1222F));

        belly.addOrReplaceChild("ribLeft4", CubeListBuilder.create()
                .texOffs(28, 179).addBox(-2.0F, -1.0F, -1.5F, 4.0F, 14.0F, 3.0F),
            PartPose.offsetAndRotation(5.68F, -9.0F, 7.6F, 0.3665F, 0.0F, 0.1571F));

        PartDefinition foreLeft = chest.addOrReplaceChild("foreLeft", CubeListBuilder.create()
                .texOffs(146, 98).addBox(-4.0F, -10.0F, -5.0F, 8.0F, 21.0F, 10.0F)
                .texOffs(128, 129).addBox(-3.5F, 8.0F, -4.0F, 7.0F, 17.0F, 8.0F)
                .texOffs(0, 179).addBox(-2.5F, -14.4F, -4.3F, 5.0F, 9.0F, 9.0F),
            PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        foreLeft.addOrReplaceChild("wristLeft", CubeListBuilder.create()
                .texOffs(218, 209).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(130, 154).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 18.0F, 4.0F)
                .texOffs(46, 210).addBox(-2.5F, 17.0F, -2.5F, 5.0F, 5.0F, 5.0F)
                .texOffs(218, 196).addBox(-3.0F, 20.0F, -5.0F, 6.0F, 5.0F, 8.0F),
            PartPose.offsetAndRotation(0.0F, 23.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition hindLeft = hips.addOrReplaceChild("hindLeft", CubeListBuilder.create()
                .texOffs(182, 38).addBox(-4.0F, -13.0F, -5.8F, 8.0F, 23.0F, 12.0F)
                .texOffs(62, 177).addBox(-3.0F, 6.0F, -7.3F, 6.0F, 11.0F, 9.0F)
                .texOffs(146, 159).addBox(-2.5F, 13.0F, -3.0F, 5.0F, 15.0F, 6.0F),
            PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        hindLeft.addOrReplaceChild("haunchLeft", CubeListBuilder.create()
                .texOffs(48, 212).addBox(0.0F, 0.0F, -6.5F, 0.0F, 21.0F, 13.0F),
            PartPose.offsetAndRotation(4.4F, -9.0F, 0.0F, 0.0F, 0.0F, -0.06F));

        hindLeft.addOrReplaceChild("hockLeft", CubeListBuilder.create()
                .texOffs(58, 197).addBox(-3.0F, -2.0F, -3.5F, 6.0F, 6.0F, 7.0F)
                .texOffs(182, 159).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 16.0F, 4.0F)
                .texOffs(46, 210).addBox(-2.5F, 15.0F, -2.5F, 5.0F, 5.0F, 5.0F)
                .texOffs(218, 196).addBox(-3.0F, 17.0F, -5.0F, 6.0F, 5.0F, 8.0F),
            PartPose.offsetAndRotation(0.0F, 26.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("earRight", CubeListBuilder.create()
                .texOffs(66, 212).addBox(-10.0F, -1.0F, -2.0F, 10.0F, 3.0F, 5.0F)
                .texOffs(128, 212).addBox(-12.0F, -0.6F, -1.0F, 6.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(-7.0F, -4.0F, -2.0F, 0.0F, 0.384F, -0.5411F));

        head.addOrReplaceChild("hornRight", CubeListBuilder.create()
                .texOffs(0, 210).addBox(-2.5F, -4.0F, -2.5F, 5.0F, 6.0F, 5.0F)
                .texOffs(200, 211).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 4.0F, 4.0F),
            PartPose.offsetAndRotation(-6.0F, -7.0F, -4.0F, 0.1396F, 0.0F, -0.6109F));

        head.addOrReplaceChild("cheekRight", CubeListBuilder.create()
                .texOffs(218, 179).addBox(-2.0F, -3.0F, -3.0F, 4.0F, 9.0F, 8.0F),
            PartPose.offsetAndRotation(-6.6F, 3.0F, -6.0F, 0.3142F, 0.0F, 0.0F));

        belly.addOrReplaceChild("ragRight", CubeListBuilder.create()
                .texOffs(0, 200).addBox(0.0F, 0.0F, -12.0F, 0.0F, 17.0F, 24.0F),
            PartPose.offsetAndRotation(-8.6F, 1.0F, 1.0F, 0.0F, 0.0F, 0.07F));

        belly.addOrReplaceChild("ribRight0", CubeListBuilder.create()
                .texOffs(48, 157).addBox(-2.0F, -1.0F, -1.5F, 4.0F, 18.0F, 3.0F),
            PartPose.offsetAndRotation(-7.2F, -9.0F, -10.0F, 0.1571F, 0.0F, -0.0175F));

        belly.addOrReplaceChild("ribRight1", CubeListBuilder.create()
                .texOffs(168, 159).addBox(-2.0F, -1.0F, -1.5F, 4.0F, 17.0F, 3.0F),
            PartPose.offsetAndRotation(-6.82F, -9.0F, -5.6F, 0.2094F, 0.0F, -0.0524F));

        belly.addOrReplaceChild("ribRight2", CubeListBuilder.create()
                .texOffs(130, 176).addBox(-2.0F, -1.0F, -1.5F, 4.0F, 16.0F, 3.0F),
            PartPose.offsetAndRotation(-6.44F, -9.0F, -1.2F, 0.2618F, 0.0F, -0.0873F));

        belly.addOrReplaceChild("ribRight3", CubeListBuilder.create()
                .texOffs(92, 177).addBox(-2.0F, -1.0F, -1.5F, 4.0F, 15.0F, 3.0F),
            PartPose.offsetAndRotation(-6.06F, -9.0F, 3.2F, 0.3142F, 0.0F, -0.1222F));

        belly.addOrReplaceChild("ribRight4", CubeListBuilder.create()
                .texOffs(28, 179).addBox(-2.0F, -1.0F, -1.5F, 4.0F, 14.0F, 3.0F),
            PartPose.offsetAndRotation(-5.68F, -9.0F, 7.6F, 0.3665F, 0.0F, -0.1571F));

        PartDefinition foreRight = chest.addOrReplaceChild("foreRight", CubeListBuilder.create()
                .texOffs(146, 98).addBox(-4.0F, -10.0F, -5.0F, 8.0F, 21.0F, 10.0F)
                .texOffs(128, 129).addBox(-3.5F, 8.0F, -4.0F, 7.0F, 17.0F, 8.0F)
                .texOffs(0, 179).addBox(-2.5F, -14.4F, -4.3F, 5.0F, 9.0F, 9.0F),
            PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        foreRight.addOrReplaceChild("wristRight", CubeListBuilder.create()
                .texOffs(218, 209).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(130, 154).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 18.0F, 4.0F)
                .texOffs(46, 210).addBox(-2.5F, 17.0F, -2.5F, 5.0F, 5.0F, 5.0F)
                .texOffs(218, 196).addBox(-3.0F, 20.0F, -5.0F, 6.0F, 5.0F, 8.0F),
            PartPose.offsetAndRotation(0.0F, 23.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition hindRight = hips.addOrReplaceChild("hindRight", CubeListBuilder.create()
                .texOffs(182, 38).addBox(-4.0F, -13.0F, -5.8F, 8.0F, 23.0F, 12.0F)
                .texOffs(62, 177).addBox(-3.0F, 6.0F, -7.3F, 6.0F, 11.0F, 9.0F)
                .texOffs(146, 159).addBox(-2.5F, 13.0F, -3.0F, 5.0F, 15.0F, 6.0F),
            PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        hindRight.addOrReplaceChild("haunchRight", CubeListBuilder.create()
                .texOffs(48, 212).addBox(0.0F, 0.0F, -6.5F, 0.0F, 21.0F, 13.0F),
            PartPose.offsetAndRotation(-4.4F, -9.0F, 0.0F, 0.0F, 0.0F, 0.06F));

        hindRight.addOrReplaceChild("hockRight", CubeListBuilder.create()
                .texOffs(58, 197).addBox(-3.0F, -2.0F, -3.5F, 6.0F, 6.0F, 7.0F)
                .texOffs(182, 159).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 16.0F, 4.0F)
                .texOffs(46, 210).addBox(-2.5F, 15.0F, -2.5F, 5.0F, 5.0F, 5.0F)
                .texOffs(218, 196).addBox(-3.0F, 17.0F, -5.0F, 6.0F, 5.0F, 8.0F),
            PartPose.offsetAndRotation(0.0F, 26.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
