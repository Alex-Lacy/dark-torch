// Written by tools/sculpt.py from tools/creatures/beasts.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It walks beside you, and it has never bitten anyone. */
public class BlackDogModel extends EntityModel<LivingEntityRenderState> {
    public BlackDogModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5F, -5F, -11F, 10F, 11F, 12F)
                        .texOffs(44, 0).addBox(-4F, -4F, 0F, 8F, 9F, 11F)
                        .texOffs(0, 23).addBox(-5.5F, -6F, -10F, 11F, 8F, 9F)
                        .texOffs(82, 0).addBox(-4.5F, -2F, 0F, 9F, 9F, 9F),
                PartPose.offset(0F, -17F, 0F));
        PartDefinition neck = trunk.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(40, 23).addBox(-3.5F, -7F, -4F, 7F, 9F, 7F),
                PartPose.offsetAndRotation(0F, -2F, -10F, 0.59341F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(80, 23).addBox(-4F, -4F, -5F, 8F, 7F, 7F)
                        .texOffs(0, 53).addBox(-2F, -1F, -11F, 4F, 3F, 7F)
                        .texOffs(52, 63).addBox(-1.5F, -1.4F, -11.4F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -6F, -1F, -0.5236F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(70, 53).addBox(-1.5F, 0F, -6F, 3F, 1F, 7F),
                PartPose.offset(0F, 2F, -4F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(36, 63).addBox(-1.5F, -4F, -0.5F, 3F, 5F, 1F),
                PartPose.offsetAndRotation(3F, -3.5F, 0F, -0.17453F, 0F, 0.24435F));
        PartDefinition legFrontLeft = trunk.addOrReplaceChild("leg_front_left",
                CubeListBuilder.create()
                        .texOffs(110, 23).addBox(-2F, -3F, -2F, 4F, 9F, 4F)
                        .texOffs(48, 40).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F),
                PartPose.offset(3.2F, 3F, -8F));
        legFrontLeft.addOrReplaceChild("shin_front_left",
                CubeListBuilder.create()
                        .texOffs(22, 53).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F)
                        .texOffs(90, 53).addBox(-2F, 6F, -3F, 4F, 2F, 5F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition legBackLeft = trunk.addOrReplaceChild("leg_back_left",
                CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-2F, -3F, -2F, 4F, 9F, 4F)
                        .texOffs(68, 40).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F),
                PartPose.offset(3.2F, 3F, 8F));
        legBackLeft.addOrReplaceChild("shin_back_left",
                CubeListBuilder.create()
                        .texOffs(34, 53).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F)
                        .texOffs(108, 53).addBox(-2F, 6F, -3F, 4F, 2F, 5F),
                PartPose.offset(0F, 6F, 0F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(44, 63).addBox(-1.5F, -4F, -0.5F, 3F, 5F, 1F),
                PartPose.offsetAndRotation(-3F, -3.5F, 0F, -0.17453F, 0F, -0.24435F));
        PartDefinition legFrontRight = trunk.addOrReplaceChild("leg_front_right",
                CubeListBuilder.create()
                        .texOffs(16, 40).addBox(-2F, -3F, -2F, 4F, 9F, 4F)
                        .texOffs(88, 40).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F),
                PartPose.offset(-3.2F, 3F, -8F));
        legFrontRight.addOrReplaceChild("shin_front_right",
                CubeListBuilder.create()
                        .texOffs(46, 53).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F)
                        .texOffs(0, 63).addBox(-2F, 6F, -3F, 4F, 2F, 5F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition legBackRight = trunk.addOrReplaceChild("leg_back_right",
                CubeListBuilder.create()
                        .texOffs(32, 40).addBox(-2F, -3F, -2F, 4F, 9F, 4F)
                        .texOffs(108, 40).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F),
                PartPose.offset(-3.2F, 3F, 8F));
        legBackRight.addOrReplaceChild("shin_back_right",
                CubeListBuilder.create()
                        .texOffs(58, 53).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F)
                        .texOffs(18, 63).addBox(-2F, 6F, -3F, 4F, 2F, 5F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition tail = trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(68, 23).addBox(-1.5F, 0F, -1F, 3F, 12F, 3F),
                PartPose.offsetAndRotation(0F, -3F, 11F, 0.5236F, 0F, 0F));
        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(118, 0).addBox(-1F, 0F, -0.5F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.24435F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
