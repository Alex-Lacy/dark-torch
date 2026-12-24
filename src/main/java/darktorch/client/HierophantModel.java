package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HierophantModel extends EntityModel<LivingEntityRenderState> {
    public HierophantModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -6.0F, -2.5F, 8.0F, 7.0F, 5.0F)
                .texOffs(26, 0).addBox(-3.0F, 1.0F, -2.0F, 6.0F, 3.0F, 4.0F)
                .texOffs(46, 0).addBox(-2.0F, -6.0F, -3.5F, 4.0F, 5.0F, 1.0F)
                .texOffs(56, 0).addBox(-1.0F, -5.0F, -4.0F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-3.0F, -7.0F, -3.0F, 6.0F, 7.0F, 6.0F)
                .texOffs(86, 0).addBox(-2.0F, -5.0F, -3.5F, 4.0F, 4.0F, 1.0F)
                .texOffs(96, 0).addBox(-0.5F, -6.0F, -4.0F, 1.0F, 5.0F, 1.0F)
                .texOffs(100, 0).addBox(-2.0F, -4.0F, -4.1F, 4.0F, 1.0F, 1.0F)
                .texOffs(110, 0).addBox(-4.0F, -8.0F, -3.5F, 8.0F, 2.0F, 7.0F)
                .texOffs(140, 0).addBox(-2.0F, -11.0F, -2.9F, 4.0F, 3.0F, 6.0F),
                PartPose.offset(0.0F, -6.0F, 0.0F));
        PartDefinition train = body.addOrReplaceChild("train", CubeListBuilder.create()
                .texOffs(160, 0).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F)
                .texOffs(188, 0).addBox(-2.0F, 0.04F, -4.0F, 4.0F, 16.0F, 1.0F)
                .texOffs(198, 0).addBox(-1.0F, 0.1F, -4.5F, 2.0F, 10.0F, 1.0F)
                .texOffs(204, 0).addBox(-2.0F, 0.04F, 3.0F, 4.0F, 15.0F, 1.0F),
                PartPose.offset(0.0F, 2.0F, 0.0F));
        PartDefinition leftPeak = head.addOrReplaceChild("leftPeak", CubeListBuilder.create()
                .texOffs(214, 0).addBox(-1.5F, -5.0F, -3.2F, 3.0F, 5.0F, 6.0F)
                .texOffs(232, 0).addBox(-1.0F, -7.0F, -2.0F, 2.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(2.5F, -7.0F, 0.0F, 0.0F, 0.0F, 0.20944F));
        PartDefinition leftMantle = body.addOrReplaceChild("leftMantle", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-2.0F, -1.0F, -3.0F, 4.0F, 4.0F, 6.0F)
                .texOffs(20, 18).addBox(-1.5F, -4.0F, 1.2F, 3.0F, 4.0F, 2.0F)
                .texOffs(30, 18).addBox(-1.0F, -5.0F, 1.2F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, -5.0F, 0.0F, 0.0F, 0.0F, -0.48869F));
        PartDefinition leftFold = train.addOrReplaceChild("leftFold", CubeListBuilder.create()
                .texOffs(38, 18).addBox(-1.5F, 0.0F, -3.7F, 3.0F, 14.0F, 7.0F)
                .texOffs(58, 18).addBox(1.0F, 1.0F, -2.0F, 2.0F, 10.0F, 4.0F),
                PartPose.offsetAndRotation(3.0F, 0.12F, 0.0F, 0.0F, 0.0F, -0.17453F));
        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(70, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(78, 18).addBox(-1.5F, 3.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(6.0F, -3.0F, 0.0F, -0.24435F, 0.0F, -0.40143F));
        PartDefinition leftHand = body.addOrReplaceChild("leftHand", CubeListBuilder.create()
                .texOffs(90, 18).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 5.0F, 2.0F)
                .texOffs(102, 18).addBox(-1.0F, -0.5F, -1.5F, 2.0F, 2.0F, 1.0F)
                .texOffs(108, 18).addBox(-1.5F, -3.0F, -1.1F, 3.0F, 1.0F, 2.0F)
                .texOffs(118, 18).addBox(-1.6F, 3.0F, -0.9F, 1.0F, 3.0F, 2.0F)
                .texOffs(124, 18).addBox(-0.5F, 3.0F, -0.9F, 1.0F, 4.0F, 2.0F)
                .texOffs(130, 18).addBox(0.6F, 3.0F, -0.9F, 1.0F, 3.0F, 2.0F)
                .texOffs(136, 18).addBox(-2.8F, 0.87F, -1.3F, 1.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(10.0F, 4.0F, -3.0F, 0.0F, 0.0F, -0.20944F));
        PartDefinition rightPeak = head.addOrReplaceChild("rightPeak", CubeListBuilder.create()
                .texOffs(142, 18).addBox(-1.5F, -5.0F, -3.2F, 3.0F, 5.0F, 6.0F)
                .texOffs(160, 18).addBox(-1.0F, -7.0F, -2.0F, 2.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(-2.5F, -7.0F, 0.0F, 0.0F, 0.0F, -0.20944F));
        PartDefinition rightMantle = body.addOrReplaceChild("rightMantle", CubeListBuilder.create()
                .texOffs(172, 18).addBox(-2.0F, -1.0F, -3.0F, 4.0F, 4.0F, 6.0F)
                .texOffs(192, 18).addBox(-1.5F, -4.0F, 1.2F, 3.0F, 4.0F, 2.0F)
                .texOffs(202, 18).addBox(-1.0F, -5.0F, 1.2F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, -5.0F, 0.0F, 0.0F, 0.0F, 0.48869F));
        PartDefinition rightFold = train.addOrReplaceChild("rightFold", CubeListBuilder.create()
                .texOffs(210, 18).addBox(-1.5F, 0.0F, -3.7F, 3.0F, 14.0F, 7.0F)
                .texOffs(230, 18).addBox(-3.0F, 1.0F, -2.0F, 2.0F, 10.0F, 4.0F),
                PartPose.offsetAndRotation(-3.0F, 0.12F, 0.0F, 0.0F, 0.0F, 0.17453F));
        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(242, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(0, 39).addBox(-1.5F, 3.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(-6.0F, -3.0F, 0.0F, -0.24435F, 0.0F, 0.40143F));
        PartDefinition rightHand = body.addOrReplaceChild("rightHand", CubeListBuilder.create()
                .texOffs(12, 39).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 5.0F, 2.0F)
                .texOffs(24, 39).addBox(-1.0F, -0.5F, -1.5F, 2.0F, 2.0F, 1.0F)
                .texOffs(30, 39).addBox(-1.5F, -3.0F, -1.1F, 3.0F, 1.0F, 2.0F)
                .texOffs(40, 39).addBox(-1.6F, 3.0F, -0.9F, 1.0F, 3.0F, 2.0F)
                .texOffs(46, 39).addBox(-0.5F, 3.0F, -0.9F, 1.0F, 4.0F, 2.0F)
                .texOffs(52, 39).addBox(0.6F, 3.0F, -0.9F, 1.0F, 3.0F, 2.0F)
                .texOffs(58, 39).addBox(1.8F, 0.87F, -1.3F, 1.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(-10.0F, 4.0F, -3.0F, 0.0F, 0.0F, 0.20944F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
