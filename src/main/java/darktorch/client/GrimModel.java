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
                        .texOffs(0, 0).addBox(-5F, -6F, -10F, 10F, 12F, 10F)
                        .texOffs(40, 0).addBox(-3.5F, -4F, -1F, 7F, 8F, 11F)
                        .texOffs(62, 22).addBox(-5.5F, 0F, -9.4F, 11F, 7F, 9F)
                        .texOffs(0, 39).addBox(-4.2F, 0.2F, -1.2F, 8F, 5F, 11F)
                        .texOffs(86, 39).addBox(-2.5F, -7.2F, -10.4F, 5F, 3F, 11F)
                        .texOffs(38, 55).addBox(-1.5F, -5F, 0F, 3F, 2F, 9F),
                PartPose.offset(0F, -20F, 0F));
        trunk.addOrReplaceChild("hackles",
                CubeListBuilder.create()
                        .texOffs(8, 95).addBox(-0.9F, -2F, -1.6F, 1F, 3F, 2F)
                        .texOffs(108, 88).addBox(-0.55F, -3.4F, 0.6F, 1F, 4F, 2F)
                        .texOffs(64, 79).addBox(-0.2F, -4F, 2.7F, 1F, 5F, 2F)
                        .texOffs(114, 88).addBox(-0.9F, -3.2F, 4.8F, 1F, 4F, 2F)
                        .texOffs(70, 79).addBox(-0.55F, -3.6F, 6.9F, 1F, 5F, 2F)
                        .texOffs(14, 95).addBox(-0.2F, -2F, 9F, 1F, 3F, 2F)
                        .texOffs(50, 95).addBox(-0.9F, -1.2F, 11.1F, 1F, 2F, 2F)
                        .texOffs(0, 79).addBox(-1.9F, -1.45F, 0.2F, 4F, 2F, 7F),
                PartPose.offsetAndRotation(0F, -6.6F, -9F, -0.05236F, 0F, 0F));
        trunk.addOrReplaceChild("fungus",
                CubeListBuilder.create()
                        .texOffs(20, 95).addBox(-0.4F, -3.4F, -1.5F, 3F, 1F, 4F)
                        .texOffs(34, 95).addBox(-0.4F, -1F, -3F, 2F, 1F, 4F)
                        .texOffs(56, 95).addBox(-0.4F, 1.2F, -0.4F, 2F, 1F, 3F),
                PartPose.offset(5.4F, 0F, -5F));
        PartDefinition neck = trunk.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(0, 22).addBox(-3F, -3.5F, -9F, 6F, 7F, 10F)
                        .texOffs(32, 22).addBox(-4.5F, -4.8F, -4.8F, 9F, 11F, 6F)
                        .texOffs(0, 55).addBox(-3.8F, -4.2F, -8F, 8F, 9F, 4F),
                PartPose.offsetAndRotation(0F, -2.5F, -8F, 0.10472F, 0F, 0F));
        neck.addOrReplaceChild("rope",
                CubeListBuilder.create()
                        .texOffs(62, 55).addBox(-4.1F, -4.6F, -0.6F, 8F, 10F, 1F)
                        .texOffs(66, 95).addBox(-0.9F, 4.6F, -1.1F, 2F, 2F, 2F)
                        .texOffs(46, 95).addBox(-0.6F, 5.8F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 0F, -6F, -0.20944F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(54, 39).addBox(-4F, -4F, -6F, 8F, 7F, 8F)
                        .texOffs(76, 79).addBox(-3F, -4.7F, -5.4F, 6F, 1F, 6F)
                        .texOffs(80, 55).addBox(-2F, -1.2F, -12.5F, 4F, 4F, 7F)
                        .texOffs(82, 95).addBox(-1.5F, -1.9F, -13F, 3F, 2F, 1F)
                        .texOffs(120, 88).addBox(-2.4F, 0.6F, -8.4F, 1F, 3F, 3F)
                        .texOffs(0, 95).addBox(1.4F, 0.6F, -8.4F, 1F, 3F, 3F)
                        .texOffs(74, 95).addBox(-2.3F, 1.6F, -11.9F, 1F, 3F, 1F)
                        .texOffs(78, 95).addBox(1.4F, 1.6F, -11.9F, 1F, 3F, 1F)
                        .texOffs(108, 95).addBox(-2.15F, 2F, -10.6F, 1F, 1F, 1F)
                        .texOffs(112, 95).addBox(1.45F, 2F, -10.6F, 1F, 1F, 1F)
                        .texOffs(90, 95).addBox(-4.2F, -3.6F, -6.8F, 8F, 2F, 1F),
                PartPose.offset(0F, -1.5F, -8F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(22, 79).addBox(-1.5F, 0.4F, -7.2F, 3F, 1F, 8F)
                        .texOffs(100, 79).addBox(-1F, 0.1F, -6.8F, 2F, 1F, 6F)
                        .texOffs(116, 95).addBox(-1.5F, -0.6F, -7.3F, 1F, 1F, 1F)
                        .texOffs(120, 95).addBox(0.7F, -0.6F, -7.3F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 2.2F, -4F, 0.15708F, 0F, 0F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(118, 39).addBox(0F, 0F, -1.6F, 1F, 4F, 4F)
                        .texOffs(118, 55).addBox(0.2F, 3F, -1.8F, 1F, 4F, 4F),
                PartPose.offsetAndRotation(3.6F, -3.8F, -1.6F, 0.66323F, 0F, -0.45379F));
        trunk.addOrReplaceChild("blade_left",
                CubeListBuilder.create()
                        .texOffs(102, 55).addBox(-1.6F, -2.2F, -2.4F, 3F, 6F, 5F),
                PartPose.offsetAndRotation(3.4F, -5F, -6.6F, 0F, 0F, 0.10472F));
        PartDefinition legFrontLeft = trunk.addOrReplaceChild("leg_front_left",
                CubeListBuilder.create()
                        .texOffs(102, 22).addBox(-2F, -4F, -2.2F, 4F, 12F, 4F)
                        .texOffs(52, 68).addBox(-2.4F, 2F, 0.2F, 5F, 7F, 3F),
                PartPose.offset(3.1F, 3F, -6F));
        PartDefinition shinFrontLeft = legFrontLeft.addOrReplaceChild("shin_front_left",
                CubeListBuilder.create()
                        .texOffs(116, 0).addBox(-1.5F, -0.8F, -1.5F, 3F, 8F, 3F)
                        .texOffs(116, 79).addBox(-1.8F, 0F, 0.6F, 4F, 5F, 2F),
                PartPose.offset(0F, 7.8F, 0F));
        shinFrontLeft.addOrReplaceChild("paw_front_left",
                CubeListBuilder.create()
                        .texOffs(0, 88).addBox(-2.2F, 0F, -3.4F, 4F, 2F, 5F)
                        .texOffs(124, 95).addBox(-1.9F, 0.9F, -4F, 1F, 1F, 1F)
                        .texOffs(0, 101).addBox(-0.4F, 0.9F, -4.1F, 1F, 1F, 1F)
                        .texOffs(4, 101).addBox(1.1F, 0.9F, -4F, 1F, 1F, 1F),
                PartPose.offset(0F, 7.2F, 0F));
        PartDefinition legBackLeft = trunk.addOrReplaceChild("leg_back_left",
                CubeListBuilder.create()
                        .texOffs(76, 0).addBox(-1.9F, -4.6F, -3F, 4F, 12F, 6F)
                        .texOffs(68, 68).addBox(-2.4F, 2F, 0.2F, 5F, 7F, 3F),
                PartPose.offsetAndRotation(2.6F, 3F, 7F, -0.24435F, 0F, 0F));
        PartDefinition shinBackLeft = legBackLeft.addOrReplaceChild("shin_back_left",
                CubeListBuilder.create()
                        .texOffs(0, 68).addBox(-1.5F, -0.8F, -1.5F, 3F, 8F, 3F)
                        .texOffs(18, 88).addBox(-1.8F, 0F, 0.6F, 4F, 5F, 2F),
                PartPose.offsetAndRotation(0F, 7.8F, 0F, 0.5236F, 0F, 0F));
        shinBackLeft.addOrReplaceChild("paw_back_left",
                CubeListBuilder.create()
                        .texOffs(30, 88).addBox(-2.2F, 0F, -3.4F, 4F, 2F, 5F)
                        .texOffs(8, 101).addBox(-1.9F, 0.9F, -4F, 1F, 1F, 1F)
                        .texOffs(12, 101).addBox(-0.4F, 0.9F, -4.1F, 1F, 1F, 1F)
                        .texOffs(16, 101).addBox(1.1F, 0.9F, -4F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 7.2F, 0F, -0.27925F, 0F, 0F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(44, 79).addBox(-1.2F, 0F, -1.6F, 1F, 4F, 4F)
                        .texOffs(54, 79).addBox(-1.4F, 3F, -1.8F, 1F, 4F, 4F),
                PartPose.offsetAndRotation(-3.6F, -3.8F, -1.6F, 0.66323F, 0F, 0.45379F));
        trunk.addOrReplaceChild("blade_right",
                CubeListBuilder.create()
                        .texOffs(12, 68).addBox(-1.6F, -2.2F, -2.4F, 3F, 6F, 5F),
                PartPose.offsetAndRotation(-3.4F, -5F, -6.6F, 0F, 0F, -0.10472F));
        PartDefinition legFrontRight = trunk.addOrReplaceChild("leg_front_right",
                CubeListBuilder.create()
                        .texOffs(38, 39).addBox(-2F, -4F, -2.2F, 4F, 12F, 4F)
                        .texOffs(84, 68).addBox(-2.4F, 2F, 0.2F, 5F, 7F, 3F),
                PartPose.offset(-3.1F, 3F, -6F));
        PartDefinition shinFrontRight = legFrontRight.addOrReplaceChild("shin_front_right",
                CubeListBuilder.create()
                        .texOffs(28, 68).addBox(-1.5F, -0.8F, -1.5F, 3F, 8F, 3F)
                        .texOffs(48, 88).addBox(-1.8F, 0F, 0.6F, 4F, 5F, 2F),
                PartPose.offset(0F, 7.8F, 0F));
        shinFrontRight.addOrReplaceChild("paw_front_right",
                CubeListBuilder.create()
                        .texOffs(60, 88).addBox(-2.2F, 0F, -3.4F, 4F, 2F, 5F)
                        .texOffs(20, 101).addBox(-1.9F, 0.9F, -4F, 1F, 1F, 1F)
                        .texOffs(24, 101).addBox(-0.4F, 0.9F, -4.1F, 1F, 1F, 1F)
                        .texOffs(28, 101).addBox(1.1F, 0.9F, -4F, 1F, 1F, 1F),
                PartPose.offset(0F, 7.2F, 0F));
        PartDefinition legBackRight = trunk.addOrReplaceChild("leg_back_right",
                CubeListBuilder.create()
                        .texOffs(96, 0).addBox(-1.9F, -4.6F, -3F, 4F, 12F, 6F)
                        .texOffs(100, 68).addBox(-2.4F, 2F, 0.2F, 5F, 7F, 3F),
                PartPose.offsetAndRotation(-2.6F, 3F, 7F, -0.24435F, 0F, 0F));
        PartDefinition shinBackRight = legBackRight.addOrReplaceChild("shin_back_right",
                CubeListBuilder.create()
                        .texOffs(40, 68).addBox(-1.5F, -0.8F, -1.5F, 3F, 8F, 3F)
                        .texOffs(78, 88).addBox(-1.8F, 0F, 0.6F, 4F, 5F, 2F),
                PartPose.offsetAndRotation(0F, 7.8F, 0F, 0.5236F, 0F, 0F));
        shinBackRight.addOrReplaceChild("paw_back_right",
                CubeListBuilder.create()
                        .texOffs(90, 88).addBox(-2.2F, 0F, -3.4F, 4F, 2F, 5F)
                        .texOffs(32, 101).addBox(-1.9F, 0.9F, -4F, 1F, 1F, 1F)
                        .texOffs(36, 101).addBox(-0.4F, 0.9F, -4.1F, 1F, 1F, 1F)
                        .texOffs(40, 101).addBox(1.1F, 0.9F, -4F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 7.2F, 0F, -0.27925F, 0F, 0F));
        PartDefinition tail = trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(118, 22).addBox(-1.2F, 0F, -1.2F, 2F, 9F, 2F)
                        .texOffs(24, 55).addBox(-1.8F, 2F, -0.4F, 4F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -2.4F, 9.5F, 0.38397F, 0F, 0F));
        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(116, 68).addBox(-1.4F, 0F, -1.4F, 3F, 7F, 3F),
                PartPose.offsetAndRotation(0F, 8.5F, 0F, 0.17453F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
