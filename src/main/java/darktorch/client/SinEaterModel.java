// Written by tools/sculpt.py from tools/creatures/folk.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It eats the bread left on graves. */
public class SinEaterModel extends EntityModel<LivingEntityRenderState> {
    public SinEaterModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition skirt = body.addOrReplaceChild("skirt",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6F, 0F, -5F, 12F, 12F, 10F)
                        .texOffs(52, 50).addBox(-5F, -1F, -4F, 10F, 3F, 8F),
                PartPose.offset(0F, -13F, 0F));
        body.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(16, 74).addBox(-2F, -2F, -5F, 4F, 2F, 6F),
                PartPose.offset(3F, 0F, -2F));
        body.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(36, 74).addBox(-2F, -2F, -5F, 4F, 2F, 6F),
                PartPose.offset(-3F, 0F, -2F));
        PartDefinition trunk = skirt.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(44, 0).addBox(-6F, -11F, -4F, 12F, 12F, 8F)
                        .texOffs(72, 22).addBox(-7F, -12F, -3F, 14F, 5F, 8F)
                        .texOffs(0, 63).addBox(-6.4F, -2F, -4.4F, 13F, 2F, 9F),
                PartPose.offsetAndRotation(0F, 0F, 1F, 0.83776F, 0F, 0F));
        PartDefinition hump = trunk.addOrReplaceChild("hump",
                CubeListBuilder.create()
                        .texOffs(56, 74).addBox(-5F, -6F, -2F, 10F, 2F, 6F)
                        .texOffs(0, 37).addBox(-8F, -4F, -4F, 16F, 3F, 10F)
                        .texOffs(16, 22).addBox(-8F, -1F, -5F, 16F, 2F, 12F)
                        .texOffs(52, 37).addBox(-8F, 1F, -4F, 16F, 3F, 10F)
                        .texOffs(88, 74).addBox(-5F, 4F, -2F, 10F, 2F, 6F)
                        .texOffs(0, 50).addBox(-7F, -1F, -4F, 14F, 1F, 12F),
                PartPose.offsetAndRotation(0F, -9F, 4F, -0.24435F, 0F, 0F));
        hump.addOrReplaceChild("tag_0",
                CubeListBuilder.create()
                        .texOffs(120, 50).addBox(-1F, 0F, -0.5F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(-6F, -5F, 4F, 0F, 0F, 0.34907F));
        hump.addOrReplaceChild("tag_1",
                CubeListBuilder.create()
                        .texOffs(120, 74).addBox(-1F, 0F, -0.5F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(5F, -6F, 2F, 0F, 0F, -0.45379F));
        hump.addOrReplaceChild("tag_2",
                CubeListBuilder.create()
                        .texOffs(86, 83).addBox(-1F, 0F, -0.5F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(1F, -8F, 5F, 0F, 0F, 0.069813F));
        hump.addOrReplaceChild("sins",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-3F, -4F, -3F, 6F, 4F, 6F)
                        .texOffs(20, 83).addBox(-6F, -2F, -1F, 4F, 3F, 4F)
                        .texOffs(36, 83).addBox(2F, -2F, 1F, 5F, 3F, 4F)
                        .texOffs(100, 83).addBox(-1F, -6F, 0F, 2F, 2F, 2F),
                PartPose.offset(0F, -6F, 0F));
        PartDefinition neck = trunk.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(92, 63).addBox(-2F, -4F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(0F, -11F, -1F, -0.27925F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-3.5F, -7F, -5F, 7F, 8F, 7F)
                        .texOffs(88, 50).addBox(-4F, -8F, -5.5F, 8F, 3F, 8F)
                        .texOffs(0, 83).addBox(-3.8F, -5F, 1F, 8F, 6F, 2F)
                        .texOffs(92, 83).addBox(-1F, -4F, -6.5F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -4F, -0.5F, -0.5236F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(54, 83).addBox(-2.5F, 0F, -4F, 5F, 2F, 5F),
                PartPose.offset(0F, 0F, -1F));
        PartDefinition armLeft = trunk.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(112, 0).addBox(-2F, -1F, -2F, 4F, 11F, 4F),
                PartPose.offsetAndRotation(7F, -9F, -1F, -1.0123F, 0F, -0.10472F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(116, 22).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F)
                        .texOffs(108, 63).addBox(-2F, -1F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(0F, 9F, 0F, -0.38397F, 0F, 0F));
        foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(116, 37).addBox(-1.5F, -0.5F, -1.5F, 3F, 3F, 3F)
                        .texOffs(124, 63).addBox(-1.5F, 2.5F, -1.5F, 1F, 3F, 1F)
                        .texOffs(108, 83).addBox(-0.5F, 2.5F, -0.5F, 1F, 3F, 1F)
                        .texOffs(112, 83).addBox(0.5F, 2.5F, -1.5F, 1F, 3F, 1F),
                PartPose.offset(0F, 9F, 0F));
        PartDefinition armRight = trunk.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(0, 22).addBox(-2F, -1F, -2F, 4F, 11F, 4F),
                PartPose.offsetAndRotation(-7F, -9F, -1F, -1.0123F, 0F, 0.10472F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(104, 37).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F)
                        .texOffs(0, 74).addBox(-2F, -1F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(0F, 9F, 0F, -0.38397F, 0F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(74, 83).addBox(-1.5F, -0.5F, -1.5F, 3F, 3F, 3F)
                        .texOffs(116, 83).addBox(-1.5F, 2.5F, -1.5F, 1F, 3F, 1F)
                        .texOffs(120, 83).addBox(-0.5F, 2.5F, -0.5F, 1F, 3F, 1F)
                        .texOffs(124, 83).addBox(0.5F, 2.5F, -1.5F, 1F, 3F, 1F),
                PartPose.offset(0F, 9F, 0F));
        handRight.addOrReplaceChild("loaf",
                CubeListBuilder.create()
                        .texOffs(44, 63).addBox(-2.5F, -1.5F, -3.5F, 5F, 4F, 7F),
                PartPose.offset(-1F, 3F, -1F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
