// Written by tools/sculpt.py from tools/creatures/grim.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It walks the graves, and then it walks with you. */
public class GrimModel extends EntityModel<LivingEntityRenderState> {
    public GrimModel(ModelPart root) {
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
                        .texOffs(0, 0).addBox(-4.5F, -5F, -9F, 9F, 10F, 10F)
                        .texOffs(78, 0).addBox(-3.5F, -4.4F, 0F, 7F, 7F, 10F)
                        .texOffs(0, 20).addBox(-5F, -1F, -8.5F, 10F, 9F, 8F)
                        .texOffs(0, 37).addBox(-4F, 0F, -0.5F, 8F, 5F, 10F)
                        .texOffs(36, 37).addBox(-2.5F, -6.4F, -9.5F, 5F, 3F, 12F)
                        .texOffs(56, 52).addBox(-1.5F, -5.4F, 2F, 3F, 2F, 8F),
                PartPose.offset(0F, -20F, 0F));
        trunk.addOrReplaceChild("fungus",
                CubeListBuilder.create()
                        .texOffs(20, 80).addBox(-0.4F, -3.4F, -1.5F, 3F, 1F, 4F)
                        .texOffs(34, 80).addBox(-0.4F, -1F, -3F, 2F, 1F, 4F)
                        .texOffs(46, 80).addBox(-0.4F, 1.2F, -0.4F, 2F, 1F, 3F),
                PartPose.offset(5F, 0F, -5F));
        PartDefinition neck = trunk.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(36, 20).addBox(-3F, -3.5F, -9F, 6F, 7F, 10F)
                        .texOffs(68, 20).addBox(-4.5F, -4.6F, -4.5F, 9F, 11F, 6F),
                PartPose.offsetAndRotation(0F, -2.5F, -7.5F, -0.10472F, 0F, 0F));
        neck.addOrReplaceChild("rope",
                CubeListBuilder.create()
                        .texOffs(40, 63).addBox(-3.4F, -4F, -0.6F, 7F, 8F, 1F)
                        .texOffs(56, 80).addBox(-0.9F, 3.4F, -1.1F, 2F, 2F, 2F)
                        .texOffs(124, 37).addBox(-0.6F, 4.6F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 0F, -6F, -0.20944F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(70, 37).addBox(-3.5F, -4F, -6F, 7F, 7F, 8F)
                        .texOffs(0, 73).addBox(-2.5F, -4.6F, -5F, 5F, 1F, 6F)
                        .texOffs(78, 52).addBox(-2F, -1F, -12.5F, 4F, 3F, 7F)
                        .texOffs(64, 80).addBox(-1.5F, -1.6F, -13F, 3F, 2F, 1F)
                        .texOffs(78, 63).addBox(-2.5F, 0.6F, -11.6F, 1F, 3F, 5F)
                        .texOffs(90, 63).addBox(1.5F, 0.6F, -11.6F, 1F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -1.5F, -8F, 0.20944F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(56, 63).addBox(-1.5F, 0F, -7.6F, 3F, 1F, 8F)
                        .texOffs(94, 73).addBox(-1F, -0.4F, -7F, 2F, 1F, 5F)
                        .texOffs(122, 63).addBox(-1.4F, -1F, -7.4F, 1F, 1F, 1F)
                        .texOffs(72, 80).addBox(0.6F, -1F, -7.4F, 1F, 1F, 1F),
                PartPose.offset(0F, 2F, -4F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(102, 63).addBox(0F, 0F, -2F, 1F, 4F, 4F)
                        .texOffs(100, 37).addBox(0.2F, 3F, -2.6F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(3.2F, -4F, -2.6F, 0.069813F, 0F, -0.34907F));
        PartDefinition legFrontLeft = trunk.addOrReplaceChild("leg_front_left",
                CubeListBuilder.create()
                        .texOffs(112, 0).addBox(-1.7F, -4F, -2F, 3F, 12F, 4F)
                        .texOffs(100, 52).addBox(-2.2F, 2F, 0.5F, 4F, 7F, 3F),
                PartPose.offset(2.7F, 3F, -6F));
        PartDefinition shinFrontLeft = legFrontLeft.addOrReplaceChild("shin_front_left",
                CubeListBuilder.create()
                        .texOffs(112, 37).addBox(-1.3F, -0.6F, -1.3F, 3F, 8F, 3F)
                        .texOffs(108, 73).addBox(-1.6F, 0F, 0.6F, 3F, 4F, 2F),
                PartPose.offset(0F, 7.8F, 0F));
        shinFrontLeft.addOrReplaceChild("paw_front_left",
                CubeListBuilder.create()
                        .texOffs(22, 73).addBox(-1.8F, 0F, -3F, 4F, 2F, 5F),
                PartPose.offset(0F, 7.2F, 0F));
        PartDefinition legBackLeft = trunk.addOrReplaceChild("leg_back_left",
                CubeListBuilder.create()
                        .texOffs(38, 0).addBox(-1.8F, -4.6F, -3F, 4F, 12F, 6F)
                        .texOffs(114, 52).addBox(-2.2F, 2F, 0.5F, 4F, 7F, 3F),
                PartPose.offsetAndRotation(2.7F, 3F, 7F, -0.24435F, 0F, 0F));
        PartDefinition shinBackLeft = legBackLeft.addOrReplaceChild("shin_back_left",
                CubeListBuilder.create()
                        .texOffs(0, 52).addBox(-1.3F, -0.6F, -1.3F, 3F, 8F, 3F)
                        .texOffs(118, 73).addBox(-1.6F, 0F, 0.6F, 3F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 7.8F, 0F, 0.5236F, 0F, 0F));
        shinBackLeft.addOrReplaceChild("paw_back_left",
                CubeListBuilder.create()
                        .texOffs(40, 73).addBox(-1.8F, 0F, -3F, 4F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 7.2F, 0F, -0.27925F, 0F, 0F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(112, 63).addBox(-1.2F, 0F, -2F, 1F, 4F, 4F)
                        .texOffs(12, 52).addBox(-1.6F, 3F, -2.6F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(-3.2F, -4F, -2.6F, 0.069813F, 0F, 0.34907F));
        PartDefinition legFrontRight = trunk.addOrReplaceChild("leg_front_right",
                CubeListBuilder.create()
                        .texOffs(98, 20).addBox(-1.7F, -4F, -2F, 3F, 12F, 4F)
                        .texOffs(0, 63).addBox(-2.2F, 2F, 0.5F, 4F, 7F, 3F),
                PartPose.offset(-2.7F, 3F, -6F));
        PartDefinition shinFrontRight = legFrontRight.addOrReplaceChild("shin_front_right",
                CubeListBuilder.create()
                        .texOffs(24, 52).addBox(-1.3F, -0.6F, -1.3F, 3F, 8F, 3F)
                        .texOffs(0, 80).addBox(-1.6F, 0F, 0.6F, 3F, 4F, 2F),
                PartPose.offset(0F, 7.8F, 0F));
        shinFrontRight.addOrReplaceChild("paw_front_right",
                CubeListBuilder.create()
                        .texOffs(58, 73).addBox(-1.8F, 0F, -3F, 4F, 2F, 5F),
                PartPose.offset(0F, 7.2F, 0F));
        PartDefinition legBackRight = trunk.addOrReplaceChild("leg_back_right",
                CubeListBuilder.create()
                        .texOffs(58, 0).addBox(-1.8F, -4.6F, -3F, 4F, 12F, 6F)
                        .texOffs(14, 63).addBox(-2.2F, 2F, 0.5F, 4F, 7F, 3F),
                PartPose.offsetAndRotation(-2.7F, 3F, 7F, -0.24435F, 0F, 0F));
        PartDefinition shinBackRight = legBackRight.addOrReplaceChild("shin_back_right",
                CubeListBuilder.create()
                        .texOffs(36, 52).addBox(-1.3F, -0.6F, -1.3F, 3F, 8F, 3F)
                        .texOffs(10, 80).addBox(-1.6F, 0F, 0.6F, 3F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 7.8F, 0F, 0.5236F, 0F, 0F));
        shinBackRight.addOrReplaceChild("paw_back_right",
                CubeListBuilder.create()
                        .texOffs(76, 73).addBox(-1.8F, 0F, -3F, 4F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 7.2F, 0F, -0.27925F, 0F, 0F));
        PartDefinition tail = trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(48, 52).addBox(-1.2F, 0F, -1.2F, 2F, 9F, 2F)
                        .texOffs(112, 20).addBox(-1.8F, 2F, -0.4F, 4F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -3F, 9.5F, 0.59341F, 0F, 0F));
        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(28, 63).addBox(-1.4F, 0F, -1.4F, 3F, 7F, 3F),
                PartPose.offsetAndRotation(0F, 8.5F, 0F, 0.27925F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
