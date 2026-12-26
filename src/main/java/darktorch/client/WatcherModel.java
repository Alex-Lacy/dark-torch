package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WatcherModel extends EntityModel<LivingEntityRenderState> {
    public WatcherModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2F, -14F, -1.42F, 4F, 15F, 3F)
                .texOffs(14, 0).addBox(-3F, -2F, -1.93F, 6F, 4F, 4F)
                .texOffs(34, 0).addBox(-4.5F, -16.5F, -2F, 9F, 4F, 4F)
                .texOffs(60, 0).addBox(-1.5F, -19F, -1F, 3F, 4F, 2F)
                .texOffs(70, 0).addBox(-2.5F, -15F, -3F, 5F, 7F, 2F)
                .texOffs(84, 0).addBox(-1F, -10F, -3.2F, 2F, 12F, 1F)
                .texOffs(90, 0).addBox(-3F, -15F, 1.5F, 6F, 9F, 1F)
                .texOffs(104, 0).addBox(-1.86F, -9F, 1.16F, 6F, 9F, 1F),
                PartPose.offset(0F, -6F, 0F));

        body.addOrReplaceChild("trail", CubeListBuilder.create()
                .texOffs(118, 0).addBox(-3F, 0F, 0F, 6F, 9F, 1F),
                PartPose.offset(0F, -3F, 2.11F));

        body.addOrReplaceChild("left_fringe", CubeListBuilder.create()
                .texOffs(132, 0).addBox(-1F, 0F, -2.6F, 2F, 10F, 2F)
                .texOffs(140, 0).addBox(-0.6F, 1F, -0.9F, 1F, 17F, 2F)
                .texOffs(146, 0).addBox(-0.9F, 0F, 1.12F, 2F, 11F, 1F)
                .texOffs(152, 0).addBox(0.2F, 2F, -2.2F, 1F, 11F, 1F)
                .texOffs(156, 0).addBox(-1.6F, 3F, -2.45F, 1F, 17F, 1F),
                PartPose.offsetAndRotation(3.5F, -15.8F, 0F, 0F, 0F, 0.08F));

        body.addOrReplaceChild("right_fringe", CubeListBuilder.create()
                .texOffs(160, 0).addBox(-1F, 0F, -2.6F, 2F, 10F, 2F)
                .texOffs(168, 0).addBox(-0.6F, 1F, -0.9F, 1F, 13F, 2F)
                .texOffs(174, 0).addBox(-0.9F, 0F, 1.12F, 2F, 13F, 1F)
                .texOffs(180, 0).addBox(-1.2F, 2F, -2.2F, 1F, 17F, 1F)
                .texOffs(184, 0).addBox(0.6F, 3F, -2.45F, 1F, 15F, 1F),
                PartPose.offsetAndRotation(-3.5F, -15.8F, 0F, 0F, 0F, -0.08F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(188, 0).addBox(-3.5F, -9F, -3.8F, 7F, 7F, 6F)
                .texOffs(214, 0).addBox(-2.5F, -2.4F, -3.55F, 5F, 3F, 5F)
                .texOffs(234, 0).addBox(-2.5F, -9.6F, -3F, 5F, 1F, 5F),
                PartPose.offset(0F, -18F, -0.8F));

        PartDefinition ring = head.addOrReplaceChild("ring", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -5F, 4.7F, -0.13F, 0.25F, -0.21F));

        ring.addOrReplaceChild("ring0", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-2F, -1F, -0.5F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(1.941143F, -7.244444F, 0F, 0F, 0F, 0.261799F));

        ring.addOrReplaceChild("ring1", CubeListBuilder.create()
                .texOffs(10, 20).addBox(-2F, -1F, -0.435F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(5.303301F, -5.303301F, 0F, 0F, 0F, 0.785398F));

        ring.addOrReplaceChild("ring2", CubeListBuilder.create()
                .texOffs(20, 20).addBox(-2F, -1F, -0.5F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(7.244444F, -1.941143F, 0F, 0F, 0F, 1.308997F));

        ring.addOrReplaceChild("ring3", CubeListBuilder.create()
                .texOffs(30, 20).addBox(-2F, -1F, -0.435F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(7.244444F, 1.941143F, 0F, 0F, 0F, 1.832596F));

        ring.addOrReplaceChild("ring4", CubeListBuilder.create()
                .texOffs(40, 20).addBox(-2F, -1F, -0.5F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(5.303301F, 5.303301F, 0F, 0F, 0F, 2.356194F));

        ring.addOrReplaceChild("ring5", CubeListBuilder.create()
                .texOffs(50, 20).addBox(-2F, -1F, -0.435F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(1.941143F, 7.244444F, 0F, 0F, 0F, 2.879793F));

        ring.addOrReplaceChild("ring6", CubeListBuilder.create()
                .texOffs(60, 20).addBox(-2F, -1F, -0.5F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(-1.941143F, 7.244444F, 0F, 0F, 0F, 3.403392F));

        ring.addOrReplaceChild("ring7", CubeListBuilder.create()
                .texOffs(70, 20).addBox(-2F, -1F, -0.435F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(-5.303301F, 5.303301F, 0F, 0F, 0F, 3.926991F));

        ring.addOrReplaceChild("ring8", CubeListBuilder.create()
                .texOffs(80, 20).addBox(-2F, -1F, -0.5F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(-7.244444F, 1.941143F, 0F, 0F, 0F, 4.45059F));

        ring.addOrReplaceChild("ring9", CubeListBuilder.create()
                .texOffs(90, 20).addBox(-2F, -1F, -0.435F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(-7.244444F, -1.941143F, 0F, 0F, 0F, 4.974188F));

        ring.addOrReplaceChild("gap0", CubeListBuilder.create()
                .texOffs(100, 20).addBox(-2F, -1F, -0.5F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(-5.303301F, -5.303301F, 0F, 0F, 0F, 5.497787F));

        ring.addOrReplaceChild("gap1", CubeListBuilder.create()
                .texOffs(110, 20).addBox(-2F, -1F, -0.435F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(-1.941143F, -7.244444F, 0F, 0F, 0F, 6.021386F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(120, 20).addBox(-1F, -1F, -1F, 2F, 17F, 2F)
                .texOffs(128, 20).addBox(-1.5F, -1.4F, -1.5F, 3F, 6F, 3F)
                .texOffs(140, 20).addBox(0.6F, 3F, -1.15F, 1F, 11F, 2F),
                PartPose.offset(5.8F, -15F, 0F));

        left_arm.addOrReplaceChild("left_drift", CubeListBuilder.create()
                .texOffs(146, 20).addBox(-0.5F, 0F, -1F, 1F, 9F, 2F)
                .texOffs(152, 20).addBox(-0.46F, 1F, 0.8F, 1F, 12F, 1F),
                PartPose.offsetAndRotation(1.25F, 0.4F, 0.4F, 0.17F, 0F, -0.19F));

        PartDefinition left_elbow = left_arm.addOrReplaceChild("left_elbow", CubeListBuilder.create()
                .texOffs(156, 20).addBox(-0.93F, 0F, -1.05F, 2F, 17F, 2F)
                .texOffs(164, 20).addBox(-1.5F, 0.6F, -1.5F, 3F, 5F, 3F)
                .texOffs(176, 20).addBox(0.6F, 4F, -1.15F, 1F, 9F, 2F),
                PartPose.offset(0F, 15F, 0F));

        left_elbow.addOrReplaceChild("left_hand", CubeListBuilder.create()
                .texOffs(182, 20).addBox(-2F, -0.4F, -0.8F, 4F, 4F, 2F)
                .texOffs(194, 20).addBox(-2.7F, 1F, -0.6F, 1F, 4F, 1F)
                .texOffs(198, 20).addBox(-2.33F, 3F, -0.65F, 1F, 5F, 1F)
                .texOffs(202, 20).addBox(-1.11F, 3F, -0.65F, 1F, 6F, 1F)
                .texOffs(206, 20).addBox(0.11F, 3F, -0.65F, 1F, 5F, 1F)
                .texOffs(210, 20).addBox(1.33F, 3F, -0.65F, 1F, 4F, 1F),
                PartPose.offset(0F, 17F, 0F));

        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(214, 20).addBox(-1.5F, 0F, -1.5F, 3F, 14F, 3F)
                .texOffs(226, 20).addBox(-1F, 0.12F, -2.07F, 2F, 11F, 1F),
                PartPose.offset(1.85F, -6F, 0F));

        PartDefinition left_knee = left_leg.addOrReplaceChild("left_knee", CubeListBuilder.create()
                .texOffs(232, 20).addBox(-1F, -1F, -1F, 2F, 16F, 2F)
                .texOffs(240, 20).addBox(-1.42F, -0.91F, -1.55F, 3F, 4F, 3F)
                .texOffs(0, 40).addBox(-0.93F, 2F, -1.45F, 2F, 8F, 1F),
                PartPose.offset(0F, 14F, 0F));

        left_knee.addOrReplaceChild("left_foot", CubeListBuilder.create()
                .texOffs(6, 40).addBox(-1.5F, 0F, -4F, 3F, 2F, 6F)
                .texOffs(24, 40).addBox(-1.45F, 0.8F, -6F, 3F, 1F, 3F),
                PartPose.offset(0F, 14F, 0F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(36, 40).addBox(-1F, -1F, -1F, 2F, 17F, 2F)
                .texOffs(44, 40).addBox(-1.5F, -1.4F, -1.5F, 3F, 6F, 3F)
                .texOffs(56, 40).addBox(-1.6F, 3F, -1.15F, 1F, 9F, 2F),
                PartPose.offset(-5.8F, -15F, 0F));

        right_arm.addOrReplaceChild("right_drift", CubeListBuilder.create()
                .texOffs(62, 40).addBox(-0.5F, 0F, -1F, 1F, 7F, 2F)
                .texOffs(68, 40).addBox(-0.46F, 1F, 0.8F, 1F, 10F, 1F),
                PartPose.offsetAndRotation(-1.25F, 0.4F, 0.4F, 0.17F, 0F, 0.19F));

        PartDefinition right_elbow = right_arm.addOrReplaceChild("right_elbow", CubeListBuilder.create()
                .texOffs(72, 40).addBox(-0.93F, 0F, -1.05F, 2F, 17F, 2F)
                .texOffs(80, 40).addBox(-1.5F, 0.6F, -1.5F, 3F, 5F, 3F)
                .texOffs(92, 40).addBox(-1.6F, 4F, -1.15F, 1F, 11F, 2F),
                PartPose.offset(0F, 15F, 0F));

        right_elbow.addOrReplaceChild("right_hand", CubeListBuilder.create()
                .texOffs(98, 40).addBox(-2F, -0.4F, -0.8F, 4F, 4F, 2F)
                .texOffs(110, 40).addBox(1.7F, 1F, -0.6F, 1F, 4F, 1F)
                .texOffs(114, 40).addBox(1.33F, 3F, -0.65F, 1F, 5F, 1F)
                .texOffs(118, 40).addBox(0.11F, 3F, -0.65F, 1F, 6F, 1F)
                .texOffs(122, 40).addBox(-1.11F, 3F, -0.65F, 1F, 5F, 1F)
                .texOffs(126, 40).addBox(-2.33F, 3F, -0.65F, 1F, 4F, 1F),
                PartPose.offset(0F, 17F, 0F));

        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(130, 40).addBox(-1.5F, 0F, -1.5F, 3F, 14F, 3F)
                .texOffs(142, 40).addBox(-1F, 0.12F, -2.07F, 2F, 9F, 1F),
                PartPose.offset(-1.85F, -6F, 0F));

        PartDefinition right_knee = right_leg.addOrReplaceChild("right_knee", CubeListBuilder.create()
                .texOffs(148, 40).addBox(-1F, -1F, -1F, 2F, 16F, 2F)
                .texOffs(156, 40).addBox(-1.42F, -0.91F, -1.55F, 3F, 4F, 3F)
                .texOffs(168, 40).addBox(-0.93F, 2F, -1.45F, 2F, 8F, 1F),
                PartPose.offset(0F, 14F, 0F));

        right_knee.addOrReplaceChild("right_foot", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-1.5F, 0F, -4F, 3F, 2F, 6F)
                .texOffs(192, 40).addBox(-1.45F, 0.8F, -6F, 3F, 1F, 3F),
                PartPose.offset(0F, 14F, 0F));

        return LayerDefinition.create(mesh, 256, 64);
    }
}
