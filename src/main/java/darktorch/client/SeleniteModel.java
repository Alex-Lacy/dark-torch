package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SeleniteModel extends EntityModel<LivingEntityRenderState> {
    public SeleniteModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -3F, -3F, 8F, 6F, 7F)
                .texOffs(30, 0).addBox(-2F, 2F, -2F, 4F, 3F, 4F),
                PartPose.offsetAndRotation(0F, 14F, 0F, 0F, 0F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(46, 0).addBox(-5.5F, -6F, -3.5F, 11F, 11F, 7F)
                .texOffs(82, 0).addBox(-3.5F, -7F, -2.5F, 7F, 1F, 5F)
                .texOffs(106, 0).addBox(-4.5F, -5F, -4.5F, 9F, 9F, 1F)
                .texOffs(0, 18).addBox(-3.5F, -4F, 3.5F, 7F, 7F, 2F),
                PartPose.offsetAndRotation(0F, -5F, 0F, 0F, 0F, 0F));
        PartDefinition rightRim = head.addOrReplaceChild("rightRim", CubeListBuilder.create()
                .texOffs(18, 18).addBox(-2F, -3.5F, -3F, 2F, 7F, 6F)
                .texOffs(34, 18).addBox(-1.5F, -8F, -1F, 1F, 5F, 2F),
                PartPose.offsetAndRotation(-5F, -1F, 0F, 0F, 0F, 0F));
        PartDefinition rightPalp = head.addOrReplaceChild("rightPalp", CubeListBuilder.create()
                .texOffs(40, 18).addBox(-0.5F, 0F, -1F, 1F, 7F, 2F)
                .texOffs(46, 18).addBox(-1F, 6F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(-3F, 4F, -3F, -0.2618F, 0F, 0.2443F));
        PartDefinition rightFore = body.addOrReplaceChild("rightFore", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-3F, 0F, -2.6F, 0F, -0.9599F, 0F));
        PartDefinition rightForeArm = rightFore.addOrReplaceChild("rightForeArm", CubeListBuilder.create()
                .texOffs(56, 18).addBox(-9F, -1F, -1F, 10F, 2F, 2F)
                .texOffs(80, 18).addBox(-11F, -1.5F, -1.5F, 4F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        PartDefinition rightForeBlade = rightForeArm.addOrReplaceChild("rightForeBlade", CubeListBuilder.create()
                .texOffs(94, 18).addBox(-1.5F, -1F, -1F, 3F, 10F, 2F)
                .texOffs(104, 18).addBox(-1F, 9F, -0.5F, 2F, 7F, 1F),
                PartPose.offsetAndRotation(-10F, 0F, 0F, 0F, 0F, -0.1745F));
        PartDefinition rightMid = body.addOrReplaceChild("rightMid", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-3F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition rightMidArm = rightMid.addOrReplaceChild("rightMidArm", CubeListBuilder.create()
                .texOffs(56, 18).addBox(-9F, -1F, -1F, 10F, 2F, 2F)
                .texOffs(80, 18).addBox(-11F, -1.5F, -1.5F, 4F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        PartDefinition rightMidBlade = rightMidArm.addOrReplaceChild("rightMidBlade", CubeListBuilder.create()
                .texOffs(94, 18).addBox(-1.5F, -1F, -1F, 3F, 10F, 2F)
                .texOffs(104, 18).addBox(-1F, 9F, -0.5F, 2F, 7F, 1F),
                PartPose.offsetAndRotation(-10F, 0F, 0F, 0F, 0F, -0.1745F));
        PartDefinition rightHind = body.addOrReplaceChild("rightHind", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-3F, 0F, 2.6F, 0F, 0.9599F, 0F));
        PartDefinition rightHindArm = rightHind.addOrReplaceChild("rightHindArm", CubeListBuilder.create()
                .texOffs(56, 18).addBox(-9F, -1F, -1F, 10F, 2F, 2F)
                .texOffs(80, 18).addBox(-11F, -1.5F, -1.5F, 4F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        PartDefinition rightHindBlade = rightHindArm.addOrReplaceChild("rightHindBlade", CubeListBuilder.create()
                .texOffs(94, 18).addBox(-1.5F, -1F, -1F, 3F, 10F, 2F)
                .texOffs(104, 18).addBox(-1F, 9F, -0.5F, 2F, 7F, 1F),
                PartPose.offsetAndRotation(-10F, 0F, 0F, 0F, 0F, -0.1745F));
        PartDefinition leftRim = head.addOrReplaceChild("leftRim", CubeListBuilder.create()
                .texOffs(18, 18).addBox(0F, -3.5F, -3F, 2F, 7F, 6F)
                .texOffs(34, 18).addBox(0.5F, -8F, -1F, 1F, 5F, 2F),
                PartPose.offsetAndRotation(5F, -1F, 0F, 0F, 0F, 0F));
        PartDefinition leftPalp = head.addOrReplaceChild("leftPalp", CubeListBuilder.create()
                .texOffs(40, 18).addBox(-0.5F, 0F, -1F, 1F, 7F, 2F)
                .texOffs(46, 18).addBox(-1F, 6F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(3F, 4F, -3F, -0.2618F, 0F, -0.2443F));
        PartDefinition leftFore = body.addOrReplaceChild("leftFore", CubeListBuilder.create(),
                PartPose.offsetAndRotation(3F, 0F, -2.6F, 0F, 0.9599F, 0F));
        PartDefinition leftForeArm = leftFore.addOrReplaceChild("leftForeArm", CubeListBuilder.create()
                .texOffs(56, 18).addBox(-1F, -1F, -1F, 10F, 2F, 2F)
                .texOffs(80, 18).addBox(7F, -1.5F, -1.5F, 4F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.5236F));
        PartDefinition leftForeBlade = leftForeArm.addOrReplaceChild("leftForeBlade", CubeListBuilder.create()
                .texOffs(94, 18).addBox(-1.5F, -1F, -1F, 3F, 10F, 2F)
                .texOffs(104, 18).addBox(-1F, 9F, -0.5F, 2F, 7F, 1F),
                PartPose.offsetAndRotation(10F, 0F, 0F, 0F, 0F, 0.1745F));
        PartDefinition leftMid = body.addOrReplaceChild("leftMid", CubeListBuilder.create(),
                PartPose.offsetAndRotation(3F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition leftMidArm = leftMid.addOrReplaceChild("leftMidArm", CubeListBuilder.create()
                .texOffs(56, 18).addBox(-1F, -1F, -1F, 10F, 2F, 2F)
                .texOffs(80, 18).addBox(7F, -1.5F, -1.5F, 4F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.5236F));
        PartDefinition leftMidBlade = leftMidArm.addOrReplaceChild("leftMidBlade", CubeListBuilder.create()
                .texOffs(94, 18).addBox(-1.5F, -1F, -1F, 3F, 10F, 2F)
                .texOffs(104, 18).addBox(-1F, 9F, -0.5F, 2F, 7F, 1F),
                PartPose.offsetAndRotation(10F, 0F, 0F, 0F, 0F, 0.1745F));
        PartDefinition leftHind = body.addOrReplaceChild("leftHind", CubeListBuilder.create(),
                PartPose.offsetAndRotation(3F, 0F, 2.6F, 0F, -0.9599F, 0F));
        PartDefinition leftHindArm = leftHind.addOrReplaceChild("leftHindArm", CubeListBuilder.create()
                .texOffs(56, 18).addBox(-1F, -1F, -1F, 10F, 2F, 2F)
                .texOffs(80, 18).addBox(7F, -1.5F, -1.5F, 4F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.5236F));
        PartDefinition leftHindBlade = leftHindArm.addOrReplaceChild("leftHindBlade", CubeListBuilder.create()
                .texOffs(94, 18).addBox(-1.5F, -1F, -1F, 3F, 10F, 2F)
                .texOffs(104, 18).addBox(-1F, 9F, -0.5F, 2F, 7F, 1F),
                PartPose.offsetAndRotation(10F, 0F, 0F, 0F, 0F, 0.1745F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
