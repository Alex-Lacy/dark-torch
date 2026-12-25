package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WhiteHartModel extends EntityModel<LivingEntityRenderState> {
    public WhiteHartModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.0F, -4.0F, -9.0F, 8.0F, 8.0F, 18.0F),
            PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("chest", CubeListBuilder.create()
            .texOffs(72, 0).addBox(-3.5F, -4.5F, -4.0F, 7.0F, 10.0F, 7.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, -0.13963F, 0.0F, 0.0F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(18, 26).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 5.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, -3.0F, 9.0F, 0.41888F, 0.0F, 0.0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
            .texOffs(52, 0).addBox(-2.5F, -12.0F, -2.5F, 5.0F, 13.0F, 5.0F)
            .texOffs(160, 0).addBox(-2.0F, -9.0F, -3.4F, 4.0F, 10.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, -2.0F, -7.0F, 0.59341F, 0.0F, 0.0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(172, 0).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 6.0F)
            .texOffs(0, 26).addBox(-2.0F, 0.0F, -8.0F, 4.0F, 3.0F, 5.0F)
            .texOffs(120, 26).addBox(-2.04F, -0.1F, -8.6F, 4.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, -11.5F, 0.0F, -0.31416F, 0.0F, 0.0F));
        PartDefinition antlers = head.addOrReplaceChild("antlers", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("leftEar", CubeListBuilder.create()
            .texOffs(52, 26).addBox(-1.0F, -4.0F, -0.5F, 2.0F, 4.0F, 1.0F),
            PartPose.offsetAndRotation(2.6F, -1.0F, 0.9F, -0.45379F, 0.2618F, 0.99484F));
        antlers.addOrReplaceChild("leftBeam", CubeListBuilder.create()
            .texOffs(196, 0).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F),
            PartPose.offsetAndRotation(1.9F, 0.0F, 0.0F, -0.68068F, 0.0F, 0.62832F));
        antlers.addOrReplaceChild("leftCrown", CubeListBuilder.create()
            .texOffs(212, 0).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 8.0F, 1.0F),
            PartPose.offsetAndRotation(5.4F, -4.6F, 4.3F, -0.40143F, 0.0F, 0.27925F));
        antlers.addOrReplaceChild("leftTine0", CubeListBuilder.create()
            .texOffs(36, 26).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F),
            PartPose.offsetAndRotation(3.0F, -1.0F, 1.0F, 0.76794F, 0.0F, 0.40143F));
        antlers.addOrReplaceChild("leftTine1", CubeListBuilder.create()
            .texOffs(28, 26).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(4.6F, -3.0F, 3.0F, 0.27925F, 0.0F, 0.61087F));
        antlers.addOrReplaceChild("leftTine2", CubeListBuilder.create()
            .texOffs(40, 26).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F),
            PartPose.offsetAndRotation(6.2F, -7.0F, 5.4F, 0.22689F, 0.0F, -0.20944F));
        antlers.addOrReplaceChild("leftTine3", CubeListBuilder.create()
            .texOffs(58, 26).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
            PartPose.offsetAndRotation(7.0F, -9.0F, 6.0F, -0.90757F, 0.0F, 0.69813F));
        antlers.addOrReplaceChild("leftTine4", CubeListBuilder.create()
            .texOffs(112, 26).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
            PartPose.offsetAndRotation(7.0F, -10.0F, 6.6F, -0.13963F, 0.0F, 0.05236F));
        PartDefinition leftFront = body.addOrReplaceChild("leftFront", CubeListBuilder.create()
            .texOffs(132, 0).addBox(-1.5F, -2.8F, -2.5F, 3.0F, 9.0F, 4.0F),
            PartPose.offsetAndRotation(2.65F, 0.0F, -6.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftFrontShin = leftFront.addOrReplaceChild("leftFrontShin", CubeListBuilder.create()
            .texOffs(216, 0).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 7.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 5.9F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftFrontShin.addOrReplaceChild("leftFrontFoot", CubeListBuilder.create()
            .texOffs(62, 26).addBox(-1.04F, 0.0F, -2.1F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 6.3F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftRear = body.addOrReplaceChild("leftRear", CubeListBuilder.create()
            .texOffs(100, 0).addBox(-1.5F, -2.8F, -2.5F, 3.0F, 9.0F, 5.0F),
            PartPose.offsetAndRotation(2.65F, 0.0F, 6.0F, -0.20944F, 0.0F, 0.0F));
        PartDefinition leftRearShin = leftRear.addOrReplaceChild("leftRearShin", CubeListBuilder.create()
            .texOffs(224, 0).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 7.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 5.9F, 0.0F, 0.40143F, 0.0F, 0.0F));
        leftRearShin.addOrReplaceChild("leftRearFoot", CubeListBuilder.create()
            .texOffs(72, 26).addBox(-1.04F, 0.0F, -2.1F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 6.3F, 0.0F, -0.19199F, 0.0F, 0.0F));
        head.addOrReplaceChild("rightEar", CubeListBuilder.create()
            .texOffs(82, 26).addBox(-1.0F, -4.0F, -0.5F, 2.0F, 4.0F, 1.0F),
            PartPose.offsetAndRotation(-2.6F, -1.0F, 0.9F, -0.45379F, -0.2618F, -0.99484F));
        antlers.addOrReplaceChild("rightBeam", CubeListBuilder.create()
            .texOffs(204, 0).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F),
            PartPose.offsetAndRotation(-1.9F, 0.0F, 0.0F, -0.68068F, 0.0F, -0.62832F));
        antlers.addOrReplaceChild("rightCrown", CubeListBuilder.create()
            .texOffs(232, 0).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 8.0F, 1.0F),
            PartPose.offsetAndRotation(-5.4F, -4.6F, 4.3F, -0.40143F, 0.0F, -0.27925F));
        antlers.addOrReplaceChild("rightTine0", CubeListBuilder.create()
            .texOffs(44, 26).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F),
            PartPose.offsetAndRotation(-3.0F, -1.0F, 1.0F, 0.76794F, 0.0F, -0.40143F));
        antlers.addOrReplaceChild("rightTine1", CubeListBuilder.create()
            .texOffs(32, 26).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(-4.6F, -3.0F, 3.0F, 0.27925F, 0.0F, -0.61087F));
        antlers.addOrReplaceChild("rightTine2", CubeListBuilder.create()
            .texOffs(48, 26).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F),
            PartPose.offsetAndRotation(-6.2F, -7.0F, 5.4F, 0.22689F, 0.0F, 0.20944F));
        antlers.addOrReplaceChild("rightTine3", CubeListBuilder.create()
            .texOffs(88, 26).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
            PartPose.offsetAndRotation(-7.0F, -9.0F, 6.0F, -0.90757F, 0.0F, -0.69813F));
        antlers.addOrReplaceChild("rightTine4", CubeListBuilder.create()
            .texOffs(116, 26).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
            PartPose.offsetAndRotation(-7.0F, -10.0F, 6.6F, -0.13963F, 0.0F, -0.05236F));
        PartDefinition rightFront = body.addOrReplaceChild("rightFront", CubeListBuilder.create()
            .texOffs(146, 0).addBox(-1.5F, -2.8F, -2.5F, 3.0F, 9.0F, 4.0F),
            PartPose.offsetAndRotation(-2.65F, 0.0F, -6.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightFrontShin = rightFront.addOrReplaceChild("rightFrontShin", CubeListBuilder.create()
            .texOffs(236, 0).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 7.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 5.9F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightFrontShin.addOrReplaceChild("rightFrontFoot", CubeListBuilder.create()
            .texOffs(92, 26).addBox(-1.04F, 0.0F, -2.1F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 6.3F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightRear = body.addOrReplaceChild("rightRear", CubeListBuilder.create()
            .texOffs(116, 0).addBox(-1.5F, -2.8F, -2.5F, 3.0F, 9.0F, 5.0F),
            PartPose.offsetAndRotation(-2.65F, 0.0F, 6.0F, -0.20944F, 0.0F, 0.0F));
        PartDefinition rightRearShin = rightRear.addOrReplaceChild("rightRearShin", CubeListBuilder.create()
            .texOffs(244, 0).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 7.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 5.9F, 0.0F, 0.40143F, 0.0F, 0.0F));
        rightRearShin.addOrReplaceChild("rightRearFoot", CubeListBuilder.create()
            .texOffs(102, 26).addBox(-1.04F, 0.0F, -2.1F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 6.3F, 0.0F, -0.19199F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 64);
    }
}
