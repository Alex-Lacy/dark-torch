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
                        .texOffs(80, 75).addBox(-4F, -10.03F, -1.5F, 8F, 2F, 3F, new CubeDeformation(0.16F))
                        .texOffs(20, 92).addBox(-2.5F, -10.62F, -1.46F, 5F, 1F, 3F, new CubeDeformation(0.05F)),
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
                        .texOffs(42, 49).addBox(-3.5F, -9.12F, -2.94F, 7F, 3F, 6F)
                        .texOffs(98, 59).addBox(-3.5F, -7.85F, 1.32F, 7F, 5F, 2F, new CubeDeformation(-0.16F))
                        .texOffs(38, 92).addBox(-0.5F, -5.45F, -3.54F, 1F, 2F, 1F, new CubeDeformation(-0.14F))
                        .texOffs(82, 81).addBox(-3.62F, -4.23F, -0.66F, 1F, 2F, 1F)
                        .texOffs(86, 81).addBox(2.62F, -4.23F, -0.66F, 1F, 2F, 1F)
                        .texOffs(88, 92).addBox(0.48F, -5.91F, -3.41F, 3F, 1F, 1F, new CubeDeformation(-0.31F))
                        .texOffs(104, 92).addBox(1F, -5.23F, -3.49F, 1F, 1F, 1F, new CubeDeformation(-0.31F))
                        .texOffs(96, 92).addBox(-3.48F, -5.91F, -3.41F, 3F, 1F, 1F, new CubeDeformation(-0.31F))
                        .texOffs(108, 92).addBox(-2F, -5.23F, -3.49F, 1F, 1F, 1F, new CubeDeformation(-0.31F)),
                PartPose.offset(0F, -10F, 0F));

        PartDefinition brow1_r1 = head.addOrReplaceChild("brow1_r1",
                CubeListBuilder.create()
                        .texOffs(82, 92).addBox(-1F, -0.5F, -0.5F, 2F, 1F, 1F, new CubeDeformation(-0.33F)),
                PartPose.offsetAndRotation(-1.94F, -5.93F, -2.96F, 0F, 0F, 0.1745F));

        PartDefinition brow0_r1 = head.addOrReplaceChild("brow0_r1",
                CubeListBuilder.create()
                        .texOffs(76, 92).addBox(-1F, -0.5F, -0.5F, 2F, 1F, 1F, new CubeDeformation(-0.33F)),
                PartPose.offsetAndRotation(1.94F, -5.93F, -2.96F, 0F, 0F, -0.1745F));

        PartDefinition part_r1 = head.addOrReplaceChild("part_r1",
                CubeListBuilder.create()
                        .texOffs(44, 92).addBox(-1.5F, -1F, -1F, 3F, 2F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(1.57F, -7.91F, -2.46F, 0F, 0F, 0.1745F));

        PartDefinition hair_21_r1 = head.addOrReplaceChild("hair_21_r1",
                CubeListBuilder.create()
                        .texOffs(64, 92).addBox(-0.5F, -1.5F, -1F, 1F, 3F, 2F, new CubeDeformation(-0.08F)),
                PartPose.offsetAndRotation(2.44F, -2.34F, 2.85F, 0F, 0F, -0.2094F));

        PartDefinition hair_19_r1 = head.addOrReplaceChild("hair_19_r1",
                CubeListBuilder.create()
                        .texOffs(70, 92).addBox(-0.5F, -1.5F, -1F, 1F, 3F, 2F, new CubeDeformation(-0.08F)),
                PartPose.offsetAndRotation(-2.41F, -2.51F, 2.83F, 0F, 0F, 0.192F));

        PartDefinition hair_16_r1 = head.addOrReplaceChild("hair_16_r1",
                CubeListBuilder.create()
                        .texOffs(54, 92).addBox(-1.5F, -1F, -1F, 3F, 2F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-1.57F, -7.91F, -2.46F, 0F, 0F, -0.1745F));

        PartDefinition mouth = head.addOrReplaceChild("mouth",
                CubeListBuilder.create()
                        .texOffs(4, 86).addBox(-1F, -0.78F, -0.48F, 2F, 1F, 1F, new CubeDeformation(-0.31F)),
                PartPose.offset(0F, -2.7F, -3F));

        PartDefinition knot = head.addOrReplaceChild("knot",
                CubeListBuilder.create()
                        .texOffs(0, 67).addBox(-2F, -2.9F, -0.53F, 4F, 4F, 3F)
                        .texOffs(20, 101).addBox(-2F, -0.13F, -0.58F, 4F, 1F, 4F, new CubeDeformation(0.09F))
                        .texOffs(36, 101).addBox(-2F, -1.54F, -0.61F, 4F, 1F, 4F, new CubeDeformation(0.06F)),
                PartPose.offset(0F, -7.4F, 3F));

        PartDefinition tail = knot.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-0.22F, -0.5F, -0.55F, 2F, 10F, 2F)
                        .texOffs(118, 75).addBox(-0.09F, 9.2F, -0.34F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 2F, 0.27925F, 0F, 0F));

        PartDefinition red_28_r1 = tail.addOrReplaceChild("red_28_r1",
                CubeListBuilder.create()
                        .texOffs(52, 101).addBox(-0.5F, -5F, -0.5F, 1F, 10F, 1F),
                PartPose.offsetAndRotation(-1.24F, 4.75F, 0.54F, 0F, 0F, -0.0698F));

        PartDefinition arm_left = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(28, 59).addBox(-1.16F, -0.3F, -1.5F, 2F, 4F, 3F)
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
                        .texOffs(40, 59).addBox(-0.84F, -0.3F, -1.5F, 2F, 4F, 3F)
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
