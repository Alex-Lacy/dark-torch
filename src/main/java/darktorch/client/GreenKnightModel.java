package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GreenKnightModel extends EntityModel<LivingEntityRenderState> {
    public GreenKnightModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk", CubeListBuilder.create()
            .texOffs(216, 22).addBox(-8.0F, -16.0F, -2.0F, 16.0F, 4.0F, 4.0F, new CubeDeformation(-0.08F))
            .texOffs(8, 0).addBox(-4.0F, -14.0F, -2.5F, 8.0F, 14.0F, 5.0F)
            .texOffs(66, 0).addBox(-6.0F, -16.0F, -3.5F, 12.0F, 8.0F, 7.0F, new CubeDeformation(0.022F))
            .texOffs(146, 13).addBox(-5.0F, -9.0F, -4.0F, 10.0F, 2.0F, 8.0F, new CubeDeformation(0.039F))
            .texOffs(182, 13).addBox(-5.0F, -3.0F, -3.5F, 10.0F, 3.0F, 7.0F, new CubeDeformation(0.018F))
            .texOffs(62, 25).addBox(-1.5F, -3.0F, -4.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.027F))
            .texOffs(196, 23).addBox(-2.0F, -15.0F, -4.1F, 4.0F, 6.0F, 1.0F, new CubeDeformation(0.011F))
            .texOffs(136, 23).addBox(-4.0F, -18.0F, -3.0F, 8.0F, 2.0F, 6.0F, new CubeDeformation(0.016F)),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        trunk.addOrReplaceChild("collar", CubeListBuilder.create()
            .texOffs(82, 25).addBox(-4.0F, -2.0F, -3.0F, 8.0F, 2.0F, 1.0F)
            .texOffs(82, 25).addBox(-4.0F, -2.0F, 2.0F, 8.0F, 2.0F, 1.0F)
            .texOffs(130, 24).addBox(-4.0F, -2.0F, -1.0F, 1.0F, 2.0F, 2.0F)
            .texOffs(130, 24).addBox(3.0F, -2.0F, -1.0F, 1.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, -18.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftLeg = body.addOrReplaceChild("leftLeg", CubeListBuilder.create()
            .texOffs(130, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 10.0F, 4.0F)
            .texOffs(66, 15).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.022F)),
            PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftShin = leftLeg.addOrReplaceChild("leftShin", CubeListBuilder.create()
            .texOffs(146, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(-0.02F))
            .texOffs(8, 19).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.058F))
            .texOffs(86, 15).addBox(-2.5F, 7.0F, -5.0F, 5.0F, 3.0F, 7.0F, new CubeDeformation(0.012F)),
            PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftShin.addOrReplaceChild("leftKnee", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(2.0F, 1.0F, -2.0F, -0.2618F, 0.0F, 0.55851F));
        PartDefinition leftArm = trunk.addOrReplaceChild("leftArm", CubeListBuilder.create()
            .texOffs(104, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 11.0F, 4.0F)
            .texOffs(162, 0).addBox(-3.5F, -2.5F, -4.0F, 7.0F, 5.0F, 8.0F, new CubeDeformation(0.022F))
            .texOffs(110, 15).addBox(-3.0F, 2.0F, -3.5F, 6.0F, 2.0F, 7.0F, new CubeDeformation(0.039F)),
            PartPose.offsetAndRotation(10.0F, -15.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftArm.addOrReplaceChild("leftSprig", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(2.0F, -1.0F, 0.0F, -0.34907F, 0.0F, 0.92502F));
        leftArm.addOrReplaceChild("leftBud", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(0.4F, -1.0F, 1.0F, -0.57596F, 0.34907F, 0.33161F));
        PartDefinition leftElbow = leftArm.addOrReplaceChild("leftElbow", CubeListBuilder.create()
            .texOffs(206, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(-0.015F))
            .texOffs(34, 16).addBox(-2.0F, 1.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.022F))
            .texOffs(110, 24).addBox(-2.5F, 5.0F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.039F)),
            PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, -0.73304F, 0.0F, 0.0F));
        PartDefinition leftFist = leftElbow.addOrReplaceChild("leftFist", CubeListBuilder.create()
            .texOffs(50, 16).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.012F)),
            PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.73304F, 0.0F, 0.0F));
        leftElbow.addOrReplaceChild("leftShoot", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(1.6F, 2.0F, 0.0F, 0.5236F, 0.0F, 0.90757F));
        PartDefinition rightLeg = body.addOrReplaceChild("rightLeg", CubeListBuilder.create()
            .texOffs(130, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 10.0F, 4.0F)
            .texOffs(66, 15).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.022F)),
            PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightShin = rightLeg.addOrReplaceChild("rightShin", CubeListBuilder.create()
            .texOffs(146, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(-0.02F))
            .texOffs(8, 19).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.058F))
            .texOffs(86, 15).addBox(-2.5F, 7.0F, -5.0F, 5.0F, 3.0F, 7.0F, new CubeDeformation(0.012F)),
            PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightShin.addOrReplaceChild("rightKnee", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(-2.0F, 1.0F, -2.0F, -0.2618F, 0.0F, -0.55851F));
        PartDefinition rightArm = trunk.addOrReplaceChild("rightArm", CubeListBuilder.create()
            .texOffs(104, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 11.0F, 4.0F)
            .texOffs(162, 0).addBox(-3.5F, -2.5F, -4.0F, 7.0F, 5.0F, 8.0F, new CubeDeformation(0.022F))
            .texOffs(110, 15).addBox(-3.0F, 2.0F, -3.5F, 6.0F, 2.0F, 7.0F, new CubeDeformation(0.039F)),
            PartPose.offsetAndRotation(-10.0F, -15.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("rightSprig", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(-2.0F, -1.0F, 0.0F, -0.34907F, 0.0F, -0.92502F));
        rightArm.addOrReplaceChild("rightBud", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(-0.4F, -1.0F, 1.0F, -0.57596F, 0.34907F, -0.33161F));
        PartDefinition rightElbow = rightArm.addOrReplaceChild("rightElbow", CubeListBuilder.create()
            .texOffs(206, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(-0.015F))
            .texOffs(34, 16).addBox(-2.0F, 1.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.022F))
            .texOffs(110, 24).addBox(-2.5F, 5.0F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.039F)),
            PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, -1.36136F, 0.0F, 0.0F));
        PartDefinition rightFist = rightElbow.addOrReplaceChild("rightFist", CubeListBuilder.create()
            .texOffs(50, 16).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.012F)),
            PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 1.36136F, 0.0F, 0.0F));
        rightElbow.addOrReplaceChild("rightShoot", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(-1.6F, 2.0F, 0.0F, 0.5236F, 0.0F, -0.90757F));
        rightFist.addOrReplaceChild("axe", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-1.0F, -15.0F, -1.0F, 2.0F, 24.0F, 2.0F)
            .texOffs(36, 25).addBox(-1.5F, 8.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.027F))
            .texOffs(164, 23).addBox(-1.5F, -14.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.027F))
            .texOffs(218, 0).addBox(-1.0F, -14.0F, -6.0F, 2.0F, 6.0F, 5.0F, new CubeDeformation(0.018F))
            .texOffs(120, 0).addBox(-0.5F, -15.0F, -9.0F, 1.0F, 11.0F, 4.0F)
            .texOffs(50, 24).addBox(-1.0F, -13.0F, 1.0F, 2.0F, 3.0F, 4.0F, new CubeDeformation(0.018F)),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition head = leftFist.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(28, 25).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.021F))
            .texOffs(34, 0).addBox(-4.0F, 5.0F, -4.0F, 8.0F, 8.0F, 8.0F)
            .texOffs(218, 11).addBox(-4.5F, 4.0F, -3.5F, 9.0F, 3.0F, 8.0F, new CubeDeformation(0.021F))
            .texOffs(176, 23).addBox(-3.0F, 11.0F, -4.5F, 6.0F, 4.0F, 4.0F)
            .texOffs(70, 25).addBox(-1.5F, 2.0F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.027F))
            .texOffs(100, 25).addBox(-1.0F, 9.0F, -5.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.032F)),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("leftLock", CubeListBuilder.create()
            .texOffs(192, 0).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 8.0F, 5.0F, new CubeDeformation(0.021F)),
            PartPose.offsetAndRotation(3.7F, 6.0F, 0.0F, 0.17453F, 0.0F, -0.17453F));
        head.addOrReplaceChild("rightLock", CubeListBuilder.create()
            .texOffs(192, 0).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 8.0F, 5.0F, new CubeDeformation(0.021F)),
            PartPose.offsetAndRotation(-3.7F, 6.0F, 0.0F, 0.17453F, 0.0F, 0.17453F));
        PartDefinition litter = root.addOrReplaceChild("litter", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        litter.addOrReplaceChild("drift0", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 2.0F, -1.0F, 0.0F, 0.0F, 0.0F));
        litter.addOrReplaceChild("drift1", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 2.0F, -0.7F, 0.0F, 0.0F, 0.0F));
        litter.addOrReplaceChild("drift2", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 2.0F, -0.4F, 0.0F, 0.0F, 0.0F));
        litter.addOrReplaceChild("drift3", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 2.0F, -0.1F, 0.0F, 0.0F, 0.0F));
        litter.addOrReplaceChild("drift4", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 2.0F, 0.2F, 0.0F, 0.0F, 0.0F));
        litter.addOrReplaceChild("drift5", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 2.0F, 0.5F, 0.0F, 0.0F, 0.0F));
        litter.addOrReplaceChild("drift6", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 2.0F, 0.8F, 0.0F, 0.0F, 0.0F));
        litter.addOrReplaceChild("drift7", CubeListBuilder.create()
            .texOffs(206, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 2.0F, 1.1F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
