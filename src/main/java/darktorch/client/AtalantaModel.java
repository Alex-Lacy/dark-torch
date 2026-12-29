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
                        .texOffs(96, 49).addBox(-3.5F, -2.3F, -2F, 7F, 4F, 4F),
                PartPose.offset(0F, 4F, 0F));

        PartDefinition skirt = body.addOrReplaceChild("skirt",
                CubeListBuilder.create()
                        .texOffs(16, 49).addBox(-4F, -1.4F, -2.45F, 8F, 3F, 5F)
                        .texOffs(70, 75).addBox(2.9F, -1.9F, -2.8F, 2F, 2F, 3F)
                        .texOffs(28, 67).addBox(3.25F, -0.3F, -2.65F, 1F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-2.5F, -5F, -1.9F, 5F, 6F, 4F)
                        .texOffs(78, 59).addBox(-3F, -6F, -2.25F, 6F, 3F, 4F)
                        .texOffs(102, 0).addBox(-3.5F, -9.4F, -2.6F, 7F, 5F, 5F)
                        .texOffs(80, 75).addBox(-4F, -10F, -1.55F, 8F, 2F, 3F),
                PartPose.offset(0F, -3F, 0F));

        PartDefinition hide = chest.addOrReplaceChild("hide",
                CubeListBuilder.create()
                        .texOffs(4, 0).addBox(-1.35F, -6.33F, -2.95F, 3F, 11F, 6F)
                        .texOffs(72, 81).addBox(-0.9F, -5.95F, -3.22F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0.4F, -5F, 0F, 0F, 0F, 0.57596F));

        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(34, 67).addBox(-1.5F, -2F, -1.45F, 3F, 3F, 3F)
                        .texOffs(50, 0).addBox(-3F, -8.45F, -3F, 6F, 7F, 6F)
                        .texOffs(42, 49).addBox(-3.5F, -9.2F, -2.7F, 7F, 3F, 6F)
                        .texOffs(98, 59).addBox(-3.4F, -7.75F, 1.45F, 7F, 5F, 2F)
                        .texOffs(40, 81).addBox(-3.1F, -8.68F, -3.22F, 6F, 2F, 2F)
                        .texOffs(78, 81).addBox(-0.5F, -4.72F, -3.53F, 1F, 1F, 1F)
                        .texOffs(0, 59).addBox(-3.55F, -7.64F, -3.37F, 7F, 1F, 7F)
                        .texOffs(46, 67).addBox(-3.37F, -6.85F, -2.77F, 1F, 4F, 2F)
                        .texOffs(82, 81).addBox(-3.62F, -4.23F, -0.66F, 1F, 2F, 1F)
                        .texOffs(102, 75).addBox(2.37F, -6.85F, -2.77F, 1F, 3F, 2F)
                        .texOffs(86, 81).addBox(2.62F, -4.23F, -0.66F, 1F, 2F, 1F),
                PartPose.offset(0F, -10F, 0F));

        PartDefinition mouth = head.addOrReplaceChild("mouth",
                CubeListBuilder.create()
                        .texOffs(4, 86).addBox(-1F, -0.1F, -0.15F, 2F, 1F, 1F),
                PartPose.offset(0F, -2.7F, -3F));

        PartDefinition knot = head.addOrReplaceChild("knot",
                CubeListBuilder.create()
                        .texOffs(0, 67).addBox(-2F, -2.9F, -0.53F, 4F, 4F, 3F)
                        .texOffs(108, 75).addBox(-1.5F, -1.5F, 1.29F, 3F, 3F, 2F),
                PartPose.offset(0F, -7.4F, 3F));

        PartDefinition tail = knot.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-1.43F, -0.5F, -0.55F, 3F, 10F, 2F)
                        .texOffs(118, 75).addBox(-0.37F, 9.2F, -0.34F, 2F, 4F, 1F)
                        .texOffs(68, 49).addBox(-2.19F, 0.25F, 0.04F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 2F, 0.27925F, 0F, 0F));

        PartDefinition arm_left = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(28, 59).addBox(-1.5F, -1.1F, -1.45F, 3F, 5F, 3F)
                        .texOffs(52, 67).addBox(-1F, 3.65F, -1.12F, 2F, 4F, 2F),
                PartPose.offset(5F, -9F, 0F));

        PartDefinition fore_left = arm_left.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(0, 49).addBox(-1.07F, -0.56F, -1.04F, 2F, 8F, 2F)
                        .texOffs(0, 81).addBox(-0.95F, -0.35F, 0.3F, 2F, 4F, 1F),
                PartPose.offset(0F, 7.6F, 0F));

        PartDefinition hand_left = fore_left.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(60, 67).addBox(-1F, -0.42F, -1.45F, 2F, 3F, 3F)
                        .texOffs(90, 81).addBox(-1.35F, 0.03F, -1.62F, 1F, 2F, 1F),
                PartPose.offset(0F, 7F, 0F));

        PartDefinition apple = hand_left.addOrReplaceChild("apple",
                CubeListBuilder.create()
                        .texOffs(70, 67).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F)
                        .texOffs(88, 73).addBox(-0.4F, -2.4F, -0.4F, 1F, 1F, 1F)
                        .texOffs(92, 73).addBox(0.2F, -2.4F, -0.4F, 2F, 1F, 1F),
                PartPose.offset(0F, 3F, -0.4F));

        PartDefinition arm_right = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(40, 59).addBox(-1.5F, -1.1F, -1.45F, 3F, 5F, 3F)
                        .texOffs(22, 75).addBox(-1F, 3.65F, -1.12F, 2F, 4F, 2F),
                PartPose.offset(-5F, -9F, 0F));

        PartDefinition fore_right = arm_right.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(8, 49).addBox(-1.07F, -0.56F, -1.04F, 2F, 8F, 2F)
                        .texOffs(14, 81).addBox(-0.95F, -0.35F, 0.3F, 2F, 4F, 1F),
                PartPose.offset(0F, 7.6F, 0F));

        PartDefinition hand_right = fore_right.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(30, 75).addBox(-1F, -0.42F, -1.45F, 2F, 3F, 3F)
                        .texOffs(104, 81).addBox(0.35F, 0.03F, -1.62F, 1F, 2F, 1F),
                PartPose.offset(0F, 7F, 0F));

        PartDefinition spear = hand_right.addOrReplaceChild("spear",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.5F, -29F, -0.5F, 1F, 48F, 1F)
                        .texOffs(62, 75).addBox(-1F, -31F, -1F, 2F, 4F, 2F)
                        .texOffs(10, 86).addBox(-4F, -29.5F, -0.52F, 8F, 1F, 1F)
                        .texOffs(118, 81).addBox(-4.1F, -30.74F, -0.58F, 1F, 2F, 1F)
                        .texOffs(122, 81).addBox(3.1F, -30.74F, -0.58F, 1F, 2F, 1F)
                        .texOffs(28, 81).addBox(-2.5F, -35.5F, -0.49F, 5F, 4F, 1F)
                        .texOffs(56, 81).addBox(-1.5F, -38.3F, -0.53F, 3F, 3F, 1F)
                        .texOffs(0, 86).addBox(-0.5F, -40.27F, -0.55F, 1F, 2F, 1F)
                        .texOffs(28, 86).addBox(-1.5F, -31.6F, -0.51F, 3F, 1F, 1F)
                        .texOffs(52, 59).addBox(-0.5F, -36F, -0.95F, 1F, 6F, 2F)
                        .texOffs(64, 81).addBox(-1F, 17.8F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 1.2F, -0.2F));

        PartDefinition thigh_left = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(22, 0).addBox(-1.5F, -0.45F, -1.97F, 3F, 10F, 4F),
                PartPose.offset(1.9F, 0.4F, 0F));

        PartDefinition shin_left = thigh_left.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(72, 49).addBox(-1.48F, -0.89F, -1.6F, 3F, 6F, 3F)
                        .texOffs(6, 81).addBox(-1.45F, 0.4F, 0.92F, 3F, 4F, 1F)
                        .texOffs(0, 75).addBox(-1F, 4.71F, -0.93F, 2F, 4F, 2F),
                PartPose.offset(0F, 9.6F, 0F));

        PartDefinition foot_left = shin_left.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(8, 75).addBox(-1.5F, -0.4F, -2.54F, 3F, 2F, 4F)
                        .texOffs(94, 81).addBox(-1.49F, 0.59F, -4.42F, 3F, 1F, 2F),
                PartPose.offset(0F, 8.4F, 0F));

        PartDefinition thigh_right = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.5F, -0.45F, -1.97F, 3F, 10F, 4F)
                        .texOffs(0, 92).addBox(-2.25F, 0F, -2.56F, 4F, 4F, 5F)
                        .texOffs(14, 67).addBox(-2.34F, 3.8F, -2.63F, 2F, 1F, 5F),
                PartPose.offset(-1.9F, 0.4F, 0F));

        PartDefinition shin_right = thigh_right.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(84, 49).addBox(-1.48F, -0.89F, -1.6F, 3F, 6F, 3F)
                        .texOffs(20, 81).addBox(-1.45F, 0.4F, 0.92F, 3F, 4F, 1F)
                        .texOffs(40, 75).addBox(-1F, 4.71F, -0.93F, 2F, 4F, 2F),
                PartPose.offset(0F, 9.6F, 0F));

        PartDefinition foot_right = shin_right.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(48, 75).addBox(-1.5F, -0.4F, -2.54F, 3F, 2F, 4F)
                        .texOffs(108, 81).addBox(-1.49F, 0.59F, -4.42F, 3F, 1F, 2F),
                PartPose.offset(0F, 8.4F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
