package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class CanopyWeaverModel extends EntityModel<LivingEntityRenderState> {
    public CanopyWeaverModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rig = mesh.getRoot().addOrReplaceChild("rig", CubeListBuilder.create(), PartPose.offset(0, 10, 0));
        PartDefinition body = rig.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, -4, -6, 10, 8, 12, new CubeDeformation(0.15F))
                .texOffs(48, 0).addBox(-4, -5, -5, 8, 10, 9, new CubeDeformation(0.15F)), PartPose.ZERO);
        PartDefinition pod = body.addOrReplaceChild("pod", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-6, -6, 2, 12, 12, 14)
                .texOffs(56, 24).addBox(-5, -5, 0, 10, 10, 19)
                .texOffs(0, 54).addBox(-4, -7, 5, 8, 14, 8)
                .texOffs(36, 54).addBox(-3, -3, 18, 6, 6, 5)
                .texOffs(60, 54).addBox(-1, -1, 22, 2, 2, 6), PartPose.offsetAndRotation(0, 0, 4, 0.65F, 0, 0));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 80).addBox(-4, -4, -7, 8, 9, 8)
                .texOffs(36, 80).addBox(-5, -3, -8, 10, 5, 6)
                .texOffs(72, 80).addBox(-3, 1, -9, 6, 5, 5)
                .texOffs(96, 80).addBox(-1, -5, -9, 2, 5, 6), PartPose.offset(0, 0, -5));
        trim(head, pod, "left", 1);
        trim(head, pod, "right", -1);

        leg(rig, "leftScout", 4, -5, 1.088F, -0.727F, 1.668F);
        leg(rig, "leftHook", 4, -2, 0.335F, -0.703F, 1.625F);
        leg(rig, "leftBrace", 4, 2, -0.335F, -0.703F, 1.625F);
        leg(rig, "leftAnchor", 4, 5, -1.052F, -0.709F, 1.636F);
        leg(rig, "rightScout", -4, -5, 2.053F, -0.727F, 1.668F);
        leg(rig, "rightHook", -4, -2, 2.807F, -0.703F, 1.625F);
        leg(rig, "rightBrace", -4, 2, 3.476F, -0.703F, 1.625F);
        leg(rig, "rightAnchor", -4, 5, 4.193F, -0.709F, 1.636F);
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void trim(PartDefinition head, PartDefinition pod, String side, int sign) {
        pod.addOrReplaceChild(side + "_husk", CubeListBuilder.create()
                .texOffs(80, 54).addBox(-1.5F, -2, -2, 3, 4, 14)
                .texOffs(88, 0).addBox(-0.5F, -1, 11, 1, 2, 6),
                PartPose.offsetAndRotation(6 * sign, 0, 6, 0.24F, sign * 0.28F, 0));
        head.addOrReplaceChild(side + "_crown", CubeListBuilder.create()
                .texOffs(0, 100).addBox(-1, -8, -1, 2, 9, 3)
                .texOffs(12, 100).addBox(-0.5F, -12, -0.5F, 1, 5, 1),
                PartPose.offsetAndRotation(3 * sign, -2, -4, -0.38F, 0, sign * 0.58F));
        PartDefinition jaw = head.addOrReplaceChild(side + "_jaw", CubeListBuilder.create()
                .texOffs(20, 100).addBox(-1.5F, -1, -6, 3, 4, 7),
                PartPose.offsetAndRotation(3 * sign, 4, -5, 0.43F, -sign * 0.24F, 0));
        jaw.addOrReplaceChild(side + "_fang", CubeListBuilder.create()
                .texOffs(42, 100).addBox(-1, -1, -6, 2, 2, 7),
                PartPose.offsetAndRotation(0, 1, -5, -0.27F, sign * 0.87F, 0));
    }

    // Each leg bends in a vertical plane. Yaw turns that plane towards the foot.
    private static void leg(PartDefinition rig, String name, int x, int z, float yaw, float lift, float bend) {
        PartDefinition socket = rig.addOrReplaceChild(name, CubeListBuilder.create(),
                PartPose.offsetAndRotation(x, 0, z, 0, yaw, 0));
        PartDefinition arm = socket.addOrReplaceChild(name + "_arm", CubeListBuilder.create()
                .texOffs(0, 116).addBox(-1, -1.5F, -1.5F, 16, 3, 3)
                .texOffs(40, 116).addBox(11, -2, -2, 5, 4, 4),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, lift));
        arm.addOrReplaceChild(name + "_thorn", CubeListBuilder.create()
                .texOffs(60, 116).addBox(0, -1, -1, 7, 2, 2),
                PartPose.offsetAndRotation(13, 0, 0, 0, 0, -0.65F));
        PartDefinition shin = arm.addOrReplaceChild(name + "_shin", CubeListBuilder.create()
                .texOffs(60, 100).addBox(0, -1, -1, 21, 2, 2),
                PartPose.offsetAndRotation(14, 0, 0, 0, 0, bend));
        shin.addOrReplaceChild(name + "_tip", CubeListBuilder.create()
                .texOffs(80, 116).addBox(0, -0.5F, -0.5F, 7, 1, 1),
                PartPose.offsetAndRotation(20, 0, 0, 0, 0, 0.42F));
    }
}
