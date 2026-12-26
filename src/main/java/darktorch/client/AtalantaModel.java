// Written by tools/sculpt.py from tools/creatures/atalanta.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It's a race. */
public class AtalantaModel extends EntityModel<LivingEntityRenderState> {
    public AtalantaModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(90, 48).addBox(-3.5F, -3F, -2.2F, 7F, 5F, 4F)
                        .texOffs(22, 59).addBox(-3.8F, -3.6F, -2.5F, 8F, 2F, 5F)
                        .texOffs(122, 67).addBox(-0.8F, -3.8F, -3F, 2F, 2F, 1F),
                PartPose.offset(0F, 4F, 0F));
        body.addOrReplaceChild("skirt",
                CubeListBuilder.create()
                        .texOffs(0, 48).addBox(-4F, -1.4F, -2.6F, 8F, 6F, 5F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(0, 59).addBox(-3.4F, -4F, -2F, 7F, 4F, 4F)
                        .texOffs(26, 48).addBox(-4F, -9.5F, -2.3F, 8F, 6F, 5F)
                        .texOffs(0, 67).addBox(-4.4F, -10F, -1.8F, 9F, 2F, 4F)
                        .texOffs(24, 73).addBox(-1.4F, -10.2F, -2.4F, 3F, 2F, 1F),
                PartPose.offset(0F, -3F, 0F));
        chest.addOrReplaceChild("hide",
                CubeListBuilder.create()
                        .texOffs(4, 0).addBox(-1.6F, -6.4F, -2.8F, 3F, 12F, 6F),
                PartPose.offsetAndRotation(0.4F, -5F, 0F, 0F, 0F, 0.57596F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(26, 67).addBox(-1.3F, -2F, -1.3F, 3F, 3F, 3F)
                        .texOffs(50, 0).addBox(-2.8F, -8.4F, -3F, 6F, 7F, 6F)
                        .texOffs(52, 48).addBox(-3.1F, -8.8F, -2F, 6F, 5F, 5F)
                        .texOffs(106, 67).addBox(-3F, -8.9F, -3.2F, 6F, 2F, 2F)
                        .texOffs(32, 73).addBox(-0.5F, -5.4F, -3.8F, 1F, 2F, 1F)
                        .texOffs(48, 59).addBox(-3.2F, -7.2F, -3.3F, 6F, 1F, 6F),
                PartPose.offset(0F, -10F, 0F));
        head.addOrReplaceChild("mouth",
                CubeListBuilder.create()
                        .texOffs(36, 73).addBox(-1F, -0.7F, -0.2F, 2F, 2F, 1F)
                        .texOffs(52, 73).addBox(-1F, -0.7F, -0.3F, 2F, 1F, 1F),
                PartPose.offset(0F, -2.7F, -3F));
        PartDefinition knot = head.addOrReplaceChild("knot",
                CubeListBuilder.create()
                        .texOffs(38, 67).addBox(-1.6F, -1.8F, -0.6F, 3F, 3F, 3F)
                        .texOffs(42, 73).addBox(-1F, -1.2F, -0.8F, 2F, 2F, 1F),
                PartPose.offset(0F, -7.4F, 3F));
        knot.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(112, 48).addBox(-1F, -0.4F, -0.6F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 2F, 0.27925F, 0F, 0F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(98, 0).addBox(-1.3F, -1.2F, -1.4F, 3F, 9F, 3F),
                PartPose.offset(5F, -9F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(74, 48).addBox(-1.1F, -0.6F, -1.2F, 2F, 8F, 2F)
                        .texOffs(72, 59).addBox(-1.3F, 3.4F, -1.4F, 3F, 4F, 3F),
                PartPose.offset(0F, 7.6F, 0F));
        PartDefinition handLeft = foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(50, 67).addBox(-1F, -0.4F, -1.4F, 2F, 3F, 3F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(22, 0).addBox(-1.7F, 0F, -1.9F, 3F, 10F, 4F),
                PartPose.offset(1.9F, 0.4F, 0F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-1.4F, -1F, -1.6F, 3F, 10F, 3F)
                        .texOffs(82, 67).addBox(-1.3F, 1F, 0.6F, 3F, 4F, 1F)
                        .texOffs(0, 73).addBox(-1.5F, 6.4F, -1.7F, 3F, 1F, 3F),
                PartPose.offset(0F, 9.6F, 0F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(84, 59).addBox(-1.4F, -0.2F, -3.8F, 3F, 2F, 5F)
                        .texOffs(58, 73).addBox(-1.3F, 0.8F, -4.4F, 3F, 1F, 1F),
                PartPose.offset(0F, 8.4F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(110, 0).addBox(-1.3F, -1.2F, -1.4F, 3F, 9F, 3F),
                PartPose.offset(-5F, -9F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(82, 48).addBox(-1.1F, -0.6F, -1.2F, 2F, 8F, 2F)
                        .texOffs(100, 59).addBox(-1.3F, 3.4F, -1.4F, 3F, 4F, 3F),
                PartPose.offset(0F, 7.6F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(60, 67).addBox(-1F, -0.4F, -1.4F, 2F, 3F, 3F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.7F, 0F, -1.9F, 3F, 10F, 4F),
                PartPose.offset(-1.9F, 0.4F, 0F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(86, 0).addBox(-1.4F, -1F, -1.6F, 3F, 10F, 3F)
                        .texOffs(90, 67).addBox(-1.3F, 1F, 0.6F, 3F, 4F, 1F)
                        .texOffs(12, 73).addBox(-1.5F, 6.4F, -1.7F, 3F, 1F, 3F),
                PartPose.offset(0F, 9.6F, 0F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(112, 59).addBox(-1.4F, -0.2F, -3.8F, 3F, 2F, 5F)
                        .texOffs(66, 73).addBox(-1.3F, 0.8F, -4.4F, 3F, 1F, 1F),
                PartPose.offset(0F, 8.4F, 0F));
        handRight.addOrReplaceChild("spear",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.5F, -28F, -0.5F, 1F, 47F, 1F)
                        .texOffs(98, 67).addBox(-0.9F, -30F, -0.9F, 2F, 3F, 2F)
                        .texOffs(74, 73).addBox(-3F, -29F, -0.4F, 6F, 1F, 1F)
                        .texOffs(120, 48).addBox(-1.4F, -37F, -0.4F, 3F, 7F, 1F)
                        .texOffs(122, 0).addBox(-0.7F, -40F, -0.4F, 1F, 3F, 1F)
                        .texOffs(48, 73).addBox(-0.7F, 17.8F, -0.7F, 1F, 2F, 1F),
                PartPose.offset(0F, 1.2F, -0.2F));
        handLeft.addOrReplaceChild("apple",
                CubeListBuilder.create()
                        .texOffs(70, 67).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F)
                        .texOffs(88, 73).addBox(-0.4F, -2.4F, -0.4F, 1F, 1F, 1F)
                        .texOffs(92, 73).addBox(0.2F, -2.4F, -0.4F, 2F, 1F, 1F),
                PartPose.offset(0F, 3F, -0.4F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
