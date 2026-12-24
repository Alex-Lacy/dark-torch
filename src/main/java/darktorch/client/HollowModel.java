package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HollowModel extends EntityModel<LivingEntityRenderState> {
    public HollowModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -12.0F, -2.0F, 8.0F, 2.0F, 4.0F)
                .texOffs(24, 0).addBox(-3.95F, -10.0F, -1.7F, 2.0F, 8.0F, 3.0F)
                .texOffs(34, 0).addBox(3.0F, -10.0F, -1.0F, 1.0F, 8.0F, 2.0F)
                .texOffs(40, 0).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 2.0F, 4.0F)
                .texOffs(64, 0).addBox(-2.0F, -9.0F, -1.24F, 2.0F, 1.0F, 2.0F)
                .texOffs(72, 0).addBox(-2.0F, -6.0F, -1.31F, 1.0F, 1.0F, 2.0F)
                .texOffs(78, 0).addBox(1.0F, -5.0F, -0.86F, 2.0F, 1.0F, 1.0F)
                .texOffs(84, 0).addBox(2.11F, -10.0F, -1.37F, 2.0F, 2.0F, 3.0F)
                .texOffs(94, 0).addBox(-4.2F, -4.0F, -2.1F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.31416F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 11).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 2.0F, 8.0F)
                .texOffs(32, 11).addBox(-4.0F, -6.0F, -3.98F, 3.0F, 4.0F, 7.0F)
                .texOffs(52, 11).addBox(3.0F, -6.0F, -3.0F, 1.0F, 5.0F, 6.0F)
                .texOffs(66, 11).addBox(-1.1F, -6.13F, -3.6F, 1.0F, 1.0F, 6.0F)
                .texOffs(80, 11).addBox(-3.8F, -2.0F, -3.8F, 5.0F, 1.0F, 7.0F)
                .texOffs(104, 11).addBox(2.0F, -3.0F, -2.0F, 1.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -12.0F, -1.0F, -0.20944F, 0.0F, -0.12217F));

        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-3.0F, 0.0F, -5.0F, 7.0F, 1.0F, 6.0F)
                .texOffs(26, 22).addBox(-2.9F, -0.94F, -4.9F, 1.0F, 1.0F, 1.0F)
                .texOffs(30, 22).addBox(2.0F, -0.94F, -4.8F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-0.3F, -1.35F, 1.0F, 0.31416F, 0.0F, 0.0F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(34, 22).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F)
                .texOffs(46, 22).addBox(-1.0F, 2.0F, -0.8F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, -10.0F, 0.0F, -0.47124F, 0.0F, 0.27925F));

        PartDefinition rightHand = right_arm.addOrReplaceChild("rightHand", CubeListBuilder.create()
                .texOffs(54, 22).addBox(-1.5F, -0.3F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(66, 22).addBox(-1.48F, 5.63F, -1.4F, 1.0F, 3.0F, 1.0F)
                .texOffs(70, 22).addBox(0.43F, 5.63F, -1.3F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.57596F, 0.0F, 0.0F));

        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(74, 22).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F)
                .texOffs(86, 22).addBox(-1.0F, 5.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-1.8F, 12.0F, 0.0F, -0.20944F, 0.0F, 0.06981F));

        PartDefinition rightShin = right_leg.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(94, 22).addBox(-1.03F, -0.12F, -1.06F, 2.0F, 5.0F, 2.0F)
                .texOffs(102, 22).addBox(-1.5F, 4.5F, -2.4F, 3.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.40143F, 0.0F, 0.0F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(116, 22).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F)
                .texOffs(0, 31).addBox(-1.0F, 2.0F, -0.8F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, -10.0F, 0.0F, -0.47124F, 0.0F, -0.27925F));

        PartDefinition leftHand = left_arm.addOrReplaceChild("leftHand", CubeListBuilder.create()
                .texOffs(8, 31).addBox(-1.5F, -0.3F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(20, 31).addBox(-1.48F, 5.63F, -1.4F, 1.0F, 3.0F, 1.0F)
                .texOffs(24, 31).addBox(0.43F, 5.63F, -1.3F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.57596F, 0.0F, 0.0F));

        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(28, 31).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F)
                .texOffs(40, 31).addBox(-1.0F, 5.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(1.8F, 12.0F, 0.0F, -0.20944F, 0.0F, -0.06981F));

        PartDefinition leftShin = left_leg.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(48, 31).addBox(-1.03F, -0.12F, -1.06F, 2.0F, 5.0F, 2.0F)
                .texOffs(56, 31).addBox(-1.5F, 4.5F, -2.4F, 3.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.40143F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
