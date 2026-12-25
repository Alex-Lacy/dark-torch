package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BrambleModel extends EntityModel<LivingEntityRenderState> {
    public BrambleModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition head_dummy = head.addOrReplaceChild("head_dummy", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition body_dummy = body.addOrReplaceChild("body_dummy", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition right_arm_dummy = right_arm.addOrReplaceChild("right_arm_dummy", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition right_arm_coil = right_arm.addOrReplaceChild("right_arm_coil", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-2.45F, -1.0F, -2.85F, 5.0F, 2.0F, 2.0F)
                .texOffs(86, 0).addBox(-2.55F, 0.15F, 0.82F, 5.0F, 2.0F, 2.0F)
                .texOffs(100, 0).addBox(-2.95F, -0.8F, -2.5F, 2.0F, 2.0F, 5.0F)
                .texOffs(114, 0).addBox(-2.85F, -3.4F, -2.61F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, 3.0F, -0.09F, 0.0F, 0.0F, -0.40143F));

        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(),
                PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition left_arm_dummy = left_arm.addOrReplaceChild("left_arm_dummy", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition left_arm_coil = left_arm.addOrReplaceChild("left_arm_coil", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-2.45F, -1.0F, -2.85F, 5.0F, 2.0F, 2.0F)
                .texOffs(30, 16).addBox(-2.55F, 0.15F, 0.82F, 5.0F, 2.0F, 2.0F)
                .texOffs(44, 16).addBox(0.95F, -0.8F, -2.5F, 2.0F, 2.0F, 5.0F)
                .texOffs(58, 16).addBox(1.85F, -3.4F, -2.61F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, 3.0F, 0.09F, 0.0F, 0.0F, 0.40143F));

        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition right_leg_dummy = right_leg.addOrReplaceChild("right_leg_dummy", CubeListBuilder.create()
                .texOffs(62, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition right_leg_coil = right_leg.addOrReplaceChild("right_leg_coil", CubeListBuilder.create()
                .texOffs(78, 16).addBox(-2.45F, -1.0F, -2.85F, 5.0F, 2.0F, 2.0F)
                .texOffs(92, 16).addBox(-2.55F, 0.15F, 0.82F, 5.0F, 2.0F, 2.0F)
                .texOffs(106, 16).addBox(-2.95F, -0.8F, -2.5F, 2.0F, 2.0F, 5.0F)
                .texOffs(120, 16).addBox(-2.85F, -3.4F, -2.61F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.2F, -0.09F, 0.0F, 0.0F, -0.40143F));

        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(),
                PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition left_leg_dummy = left_leg.addOrReplaceChild("left_leg_dummy", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition left_leg_coil = left_leg.addOrReplaceChild("left_leg_coil", CubeListBuilder.create()
                .texOffs(16, 32).addBox(-2.45F, -1.0F, -2.85F, 5.0F, 2.0F, 2.0F)
                .texOffs(30, 32).addBox(-2.55F, 0.15F, 0.82F, 5.0F, 2.0F, 2.0F)
                .texOffs(44, 32).addBox(0.95F, -0.8F, -2.5F, 2.0F, 2.0F, 5.0F)
                .texOffs(58, 32).addBox(1.85F, -3.4F, -2.61F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 6.8F, 0.09F, 0.0F, 0.0F, 0.40143F));

        PartDefinition rootstock = body.addOrReplaceChild("rootstock", CubeListBuilder.create()
                .texOffs(62, 32).addBox(-5.0F, -1.0F, -3.3F, 10.0F, 3.0F, 2.0F)
                .texOffs(86, 32).addBox(-5.0F, -1.0F, 1.25F, 10.0F, 3.0F, 2.0F)
                .texOffs(110, 32).addBox(-4.0F, -3.0F, -3.6F, 2.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, -0.59341F));

        PartDefinition runner = body.addOrReplaceChild("runner", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-1.0F, -1.0F, -3.12F, 7.0F, 2.0F, 2.0F)
                .texOffs(18, 48).addBox(-1.0F, -1.0F, 1.4F, 7.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-3.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.54105F));

        PartDefinition mask = head.addOrReplaceChild("mask", CubeListBuilder.create()
                .texOffs(36, 48).addBox(-5.0F, -1.0F, -1.2F, 10.0F, 2.0F, 2.0F)
                .texOffs(60, 48).addBox(-3.0F, -2.0F, -1.4F, 1.0F, 2.0F, 1.0F)
                .texOffs(64, 48).addBox(1.0F, -2.5F, -1.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, -4.0F, 0.0F, 0.0F, -0.22689F));

        PartDefinition westBough = head.addOrReplaceChild("westBough", CubeListBuilder.create()
                .texOffs(68, 48).addBox(-1.0F, -8.0F, -2.0F, 2.0F, 9.0F, 3.0F)
                .texOffs(78, 48).addBox(-2.0F, -2.0F, -4.5F, 4.0F, 2.0F, 4.0F)
                .texOffs(94, 48).addBox(-0.5F, -9.0F, -1.5F, 1.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, -3.0F, 0.0F, 0.0F, 0.0F, -0.61087F));

        PartDefinition westFork = westBough.addOrReplaceChild("westFork", CubeListBuilder.create()
                .texOffs(100, 48).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(108, 48).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, -1.16F, 0.0F, 0.0F, 0.99484F));

        PartDefinition westHook = westBough.addOrReplaceChild("westHook", CubeListBuilder.create()
                .texOffs(112, 48).addBox(-0.5F, -4.0F, -1.0F, 1.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.18F, 0.0F, 0.0F, -1.27409F));

        PartDefinition eastBough = head.addOrReplaceChild("eastBough", CubeListBuilder.create()
                .texOffs(118, 48).addBox(-1.0F, -8.0F, -2.0F, 2.0F, 9.0F, 3.0F)
                .texOffs(0, 60).addBox(-2.0F, -2.0F, -4.5F, 4.0F, 2.0F, 4.0F)
                .texOffs(16, 60).addBox(-0.5F, -9.0F, -1.5F, 1.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.61087F));

        PartDefinition eastFork = eastBough.addOrReplaceChild("eastFork", CubeListBuilder.create()
                .texOffs(22, 60).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(30, 60).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, -1.16F, 0.0F, 0.0F, -0.99484F));

        PartDefinition eastHook = eastBough.addOrReplaceChild("eastHook", CubeListBuilder.create()
                .texOffs(34, 60).addBox(-0.5F, -4.0F, -1.0F, 1.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.18F, 0.0F, 0.0F, 1.27409F));

        PartDefinition fruit = eastBough.addOrReplaceChild("fruit", CubeListBuilder.create()
                .texOffs(40, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F)
                .texOffs(44, 60).addBox(-1.5F, 4.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -7.0F, -1.27F, 0.0F, 0.0F, -0.69813F));

        PartDefinition lash = westBough.addOrReplaceChild("lash", CubeListBuilder.create()
                .texOffs(56, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F)
                .texOffs(60, 60).addBox(-1.0F, 6.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.31F, 0.0F, 0.0F, -0.31416F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
