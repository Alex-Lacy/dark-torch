// Written by tools/sculpt.py from tools/creatures/lilith.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** The screech owl also shall rest there. */
public class LilithMonarchModel extends EntityModel<LivingEntityRenderState> {
    public LilithMonarchModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 55).addBox(-12F, -26F, -10F, 24F, 28F, 19F)
                        .texOffs(86, 102).addBox(-14.4F, -23F, -8F, 29F, 19F, 18F)
                        .texOffs(0, 175).addBox(-9F, -4F, -8F, 18F, 9F, 15F)
                        .texOffs(66, 175).addBox(-9F, -29F, -7F, 18F, 8F, 14F),
                PartPose.offset(0F, 10.4F, 2F));
        body.addOrReplaceChild("tail_0",
                CubeListBuilder.create()
                        .texOffs(268, 140).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 26F),
                PartPose.offsetAndRotation(-5F, 2F, 6.8F, -0.90757F, -0.27925F, 0F));
        body.addOrReplaceChild("tail_1",
                CubeListBuilder.create()
                        .texOffs(268, 140).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 26F),
                PartPose.offsetAndRotation(-2.5F, 2F, 6.4F, -0.90757F, -0.13963F, 0F));
        body.addOrReplaceChild("tail_2",
                CubeListBuilder.create()
                        .texOffs(268, 140).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 26F),
                PartPose.offsetAndRotation(0F, 2F, 6F, -0.90757F, 0F, 0F));
        body.addOrReplaceChild("tail_3",
                CubeListBuilder.create()
                        .texOffs(268, 140).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 26F),
                PartPose.offsetAndRotation(2.5F, 2F, 6.4F, -0.90757F, 0.13963F, 0F));
        body.addOrReplaceChild("tail_4",
                CubeListBuilder.create()
                        .texOffs(268, 140).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 26F),
                PartPose.offsetAndRotation(5F, 2F, 6.8F, -0.90757F, 0.27925F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(162, 175).addBox(-8F, -5F, -6F, 16F, 9F, 12F)
                        .texOffs(218, 175).addBox(-10F, -2F, -8F, 20F, 6F, 15F),
                PartPose.offset(0F, -26F, -2F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 102).addBox(-13F, -20F, -8F, 26F, 21F, 17F)
                        .texOffs(0, 199).addBox(-11F, -23F, -6F, 22F, 4F, 14F)
                        .texOffs(402, 140).addBox(-14.4F, -16F, -5F, 29F, 14F, 12F),
                PartPose.offset(0F, -3F, -1F));
        PartDefinition dishLeft = head.addOrReplaceChild("dish_left",
                CubeListBuilder.create()
                        .texOffs(476, 102).addBox(0F, -9.5F, -1F, 14F, 20F, 2F),
                PartPose.offsetAndRotation(0F, -9.6F, -8F, 0F, 0.15708F, 0F));
        dishLeft.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(486, 199).addBox(-3.5F, -3.5F, -0.6F, 7F, 7F, 1F),
                PartPose.offset(7.4F, 0.3F, -1.2F));
        dishLeft.addOrReplaceChild("lid_left",
                CubeListBuilder.create()
                        .texOffs(492, 175).addBox(-3.9F, 0F, 0F, 8F, 8F, 1F),
                PartPose.offset(7.3F, -3.6F, -2.2F));
        PartDefinition lockLeft = head.addOrReplaceChild("lock_left",
                CubeListBuilder.create()
                        .texOffs(476, 0).addBox(-2F, 0F, -2F, 4F, 26F, 4F),
                PartPose.offsetAndRotation(12.6F, -17F, -5F, 0F, 0F, -0.15708F));
        lockLeft.addOrReplaceChild("lock_b_left",
                CubeListBuilder.create()
                        .texOffs(480, 55).addBox(-1.5F, 0F, -1.5F, 3F, 20F, 3F),
                PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0.10472F));
        PartDefinition dishRight = head.addOrReplaceChild("dish_right",
                CubeListBuilder.create()
                        .texOffs(130, 175).addBox(-14F, -9.5F, -1F, 14F, 20F, 2F),
                PartPose.offsetAndRotation(0F, -9.6F, -8F, 0F, -0.15708F, 0F));
        dishRight.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(52, 230).addBox(-3.5F, -3.5F, -0.6F, 7F, 7F, 1F),
                PartPose.offset(-7.4F, 0.3F, -1.2F));
        dishRight.addOrReplaceChild("lid_right",
                CubeListBuilder.create()
                        .texOffs(456, 199).addBox(-3.9F, 0F, 0F, 8F, 8F, 1F),
                PartPose.offset(-7.3F, -3.6F, -2.2F));
        PartDefinition lockRight = head.addOrReplaceChild("lock_right",
                CubeListBuilder.create()
                        .texOffs(492, 0).addBox(-2F, 0F, -2F, 4F, 26F, 4F),
                PartPose.offsetAndRotation(-12.6F, -17F, -5F, 0F, 0F, 0.15708F));
        lockRight.addOrReplaceChild("lock_b_right",
                CubeListBuilder.create()
                        .texOffs(492, 55).addBox(-1.5F, 0F, -1.5F, 3F, 20F, 3F),
                PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, -0.10472F));
        head.addOrReplaceChild("beak",
                CubeListBuilder.create()
                        .texOffs(474, 199).addBox(-1.6F, -1F, -2.6F, 3F, 6F, 3F)
                        .texOffs(504, 55).addBox(-1F, 4F, -2.4F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -9.4F, -9.6F, 0.17453F, 0F, 0F));
        PartDefinition crown = head.addOrReplaceChild("crown",
                CubeListBuilder.create()
                        .texOffs(288, 175).addBox(-12F, -20F, -12F, 24F, 20F, 1F)
                        .texOffs(338, 175).addBox(-12F, -20F, 11F, 24F, 20F, 1F)
                        .texOffs(296, 55).addBox(-12F, -20F, -11F, 1F, 20F, 22F)
                        .texOffs(342, 55).addBox(11F, -20F, -11F, 1F, 20F, 22F),
                PartPose.offsetAndRotation(0F, -18.6F, 0F, 0.087266F, 0F, 0F));
        crown.addOrReplaceChild("gem",
                CubeListBuilder.create()
                        .texOffs(68, 230).addBox(-2.5F, -3.5F, -0.7F, 5F, 7F, 1F),
                PartPose.offset(0F, -3F, -12F));
        PartDefinition wingLeft = body.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(124, 217).addBox(-3F, -2.4F, -4F, 33F, 5F, 7F)
                        .texOffs(72, 199).addBox(-3F, -1.6F, 1F, 33F, 2F, 13F)
                        .texOffs(0, 140).addBox(-3F, -0.6F, 4F, 33F, 1F, 34F),
                PartPose.offset(12.6F, -22F, 1F));
        PartDefinition foreLeft = wingLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(284, 217).addBox(-2F, -2F, -3.4F, 38F, 4F, 6F)
                        .texOffs(256, 199).addBox(-2F, -1.4F, 1F, 38F, 2F, 12F)
                        .texOffs(180, 102).addBox(-2F, -0.4F, 4F, 38F, 1F, 36F),
                PartPose.offset(29F, 0F, -0.6F));
        PartDefinition palmLeft = foreLeft.addOrReplaceChild("palm_left",
                CubeListBuilder.create()
                        .texOffs(460, 217).addBox(-2F, -1.6F, -2.8F, 20F, 3F, 6F)
                        .texOffs(0, 217).addBox(-2F, -1F, 1F, 20F, 2F, 11F),
                PartPose.offset(35F, 0F, -0.6F));
        palmLeft.addOrReplaceChild("pinion_0_left",
                CubeListBuilder.create()
                        .texOffs(388, 55).addBox(-4F, -0.4F, 0F, 8F, 1F, 38F),
                PartPose.offsetAndRotation(1F, 0.2F, 1F, 0F, 0.069813F, 0F));
        palmLeft.addOrReplaceChild("pinion_1_left",
                CubeListBuilder.create()
                        .texOffs(194, 55).addBox(-4F, -0.4F, 0F, 8F, 1F, 43F),
                PartPose.offsetAndRotation(3.7F, 0.32F, 0.7F, 0F, 0.30369F, 0F));
        palmLeft.addOrReplaceChild("pinion_2_left",
                CubeListBuilder.create()
                        .texOffs(364, 0).addBox(-4F, -0.4F, 0F, 8F, 1F, 48F),
                PartPose.offsetAndRotation(6.4F, 0.44F, 0.4F, 0F, 0.53756F, 0F));
        palmLeft.addOrReplaceChild("pinion_3_left",
                CubeListBuilder.create()
                        .texOffs(124, 0).addBox(-4F, -0.4F, 0F, 8F, 1F, 52F),
                PartPose.offsetAndRotation(9.1F, 0.56F, 0.1F, 0F, 0.77144F, 0F));
        palmLeft.addOrReplaceChild("pinion_4_left",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4F, -0.4F, 0F, 8F, 1F, 54F),
                PartPose.offsetAndRotation(11.8F, 0.68F, -0.2F, 0F, 1.0053F, 0F));
        palmLeft.addOrReplaceChild("pinion_5_left",
                CubeListBuilder.create()
                        .texOffs(244, 0).addBox(-4F, -0.4F, 0F, 8F, 1F, 52F),
                PartPose.offsetAndRotation(14.5F, 0.8F, -0.5F, 0F, 1.2392F, 0F));
        palmLeft.addOrReplaceChild("pinion_6_left",
                CubeListBuilder.create()
                        .texOffs(86, 55).addBox(-4F, -0.4F, 0F, 8F, 1F, 46F),
                PartPose.offsetAndRotation(17.2F, 0.92F, -0.8F, 0F, 1.4731F, 0F));
        PartDefinition legLeft = body.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(388, 175).addBox(-4F, -3F, -4F, 8F, 12F, 8F)
                        .texOffs(484, 140).addBox(-2.4F, 7F, -2.4F, 5F, 6F, 5F),
                PartPose.offset(6F, -1F, -1F));
        PartDefinition footLeft = legLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(80, 230).addBox(-2.6F, -1F, -2.6F, 5F, 3F, 5F),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition toe0Left = footLeft.addOrReplaceChild("toe_0_left",
                CubeListBuilder.create()
                        .texOffs(472, 175).addBox(-1.2F, -1F, -7F, 2F, 2F, 8F),
                PartPose.offsetAndRotation(-2F, 0.4F, -2F, 0F, 0.41888F, 0F));
        toe0Left.addOrReplaceChild("claw_0_left",
                CubeListBuilder.create()
                        .texOffs(100, 230).addBox(-0.9F, -0.8F, -5.4F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -0.4F, -6.6F, 0.41888F, 0F, 0F));
        PartDefinition toe1Left = footLeft.addOrReplaceChild("toe_1_left",
                CubeListBuilder.create()
                        .texOffs(472, 175).addBox(-1.2F, -1F, -7F, 2F, 2F, 8F),
                PartPose.offset(0F, 0.4F, -2.6F));
        toe1Left.addOrReplaceChild("claw_1_left",
                CubeListBuilder.create()
                        .texOffs(100, 230).addBox(-0.9F, -0.8F, -5.4F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -0.4F, -6.6F, 0.41888F, 0F, 0F));
        PartDefinition toe2Left = footLeft.addOrReplaceChild("toe_2_left",
                CubeListBuilder.create()
                        .texOffs(472, 175).addBox(-1.2F, -1F, -7F, 2F, 2F, 8F),
                PartPose.offsetAndRotation(2F, 0.4F, -2F, 0F, -0.41888F, 0F));
        toe2Left.addOrReplaceChild("claw_2_left",
                CubeListBuilder.create()
                        .texOffs(100, 230).addBox(-0.9F, -0.8F, -5.4F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -0.4F, -6.6F, 0.41888F, 0F, 0F));
        PartDefinition toe3Left = footLeft.addOrReplaceChild("toe_3_left",
                CubeListBuilder.create()
                        .texOffs(472, 175).addBox(-1.2F, -1F, -7F, 2F, 2F, 8F),
                PartPose.offsetAndRotation(0F, 0.4F, 2F, 0F, 3.1416F, 0F));
        toe3Left.addOrReplaceChild("claw_3_left",
                CubeListBuilder.create()
                        .texOffs(100, 230).addBox(-0.9F, -0.8F, -5.4F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -0.4F, -6.6F, 0.41888F, 0F, 0F));
        PartDefinition wingRight = body.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(204, 217).addBox(-30F, -2.4F, -4F, 33F, 5F, 7F)
                        .texOffs(164, 199).addBox(-30F, -1.6F, 1F, 33F, 2F, 13F)
                        .texOffs(134, 140).addBox(-30F, -0.6F, 4F, 33F, 1F, 34F),
                PartPose.offset(-12.6F, -22F, 1F));
        PartDefinition foreRight = wingRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(372, 217).addBox(-36F, -2F, -3.4F, 38F, 4F, 6F)
                        .texOffs(356, 199).addBox(-36F, -1.4F, 1F, 38F, 2F, 12F)
                        .texOffs(328, 102).addBox(-36F, -0.4F, 4F, 38F, 1F, 36F),
                PartPose.offset(-29F, 0F, -0.6F));
        PartDefinition palmRight = foreRight.addOrReplaceChild("palm_right",
                CubeListBuilder.create()
                        .texOffs(0, 230).addBox(-18F, -1.6F, -2.8F, 20F, 3F, 6F)
                        .texOffs(62, 217).addBox(-18F, -1F, 1F, 20F, 2F, 11F),
                PartPose.offset(-35F, 0F, -0.6F));
        palmRight.addOrReplaceChild("pinion_0_right",
                CubeListBuilder.create()
                        .texOffs(388, 55).addBox(-4F, -0.4F, 0F, 8F, 1F, 38F),
                PartPose.offsetAndRotation(-1F, 0.2F, 1F, 0F, -0.069813F, 0F));
        palmRight.addOrReplaceChild("pinion_1_right",
                CubeListBuilder.create()
                        .texOffs(194, 55).addBox(-4F, -0.4F, 0F, 8F, 1F, 43F),
                PartPose.offsetAndRotation(-3.7F, 0.32F, 0.7F, 0F, -0.30369F, 0F));
        palmRight.addOrReplaceChild("pinion_2_right",
                CubeListBuilder.create()
                        .texOffs(364, 0).addBox(-4F, -0.4F, 0F, 8F, 1F, 48F),
                PartPose.offsetAndRotation(-6.4F, 0.44F, 0.4F, 0F, -0.53756F, 0F));
        palmRight.addOrReplaceChild("pinion_3_right",
                CubeListBuilder.create()
                        .texOffs(124, 0).addBox(-4F, -0.4F, 0F, 8F, 1F, 52F),
                PartPose.offsetAndRotation(-9.1F, 0.56F, 0.1F, 0F, -0.77144F, 0F));
        palmRight.addOrReplaceChild("pinion_4_right",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4F, -0.4F, 0F, 8F, 1F, 54F),
                PartPose.offsetAndRotation(-11.8F, 0.68F, -0.2F, 0F, -1.0053F, 0F));
        palmRight.addOrReplaceChild("pinion_5_right",
                CubeListBuilder.create()
                        .texOffs(244, 0).addBox(-4F, -0.4F, 0F, 8F, 1F, 52F),
                PartPose.offsetAndRotation(-14.5F, 0.8F, -0.5F, 0F, -1.2392F, 0F));
        palmRight.addOrReplaceChild("pinion_6_right",
                CubeListBuilder.create()
                        .texOffs(86, 55).addBox(-4F, -0.4F, 0F, 8F, 1F, 46F),
                PartPose.offsetAndRotation(-17.2F, 0.92F, -0.8F, 0F, -1.4731F, 0F));
        PartDefinition legRight = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(420, 175).addBox(-4F, -3F, -4F, 8F, 12F, 8F)
                        .texOffs(452, 175).addBox(-2.4F, 7F, -2.4F, 5F, 6F, 5F),
                PartPose.offset(-6F, -1F, -1F));
        PartDefinition footRight = legRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(116, 230).addBox(-2.6F, -1F, -2.6F, 5F, 3F, 5F),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition toe0Right = footRight.addOrReplaceChild("toe_0_right",
                CubeListBuilder.create()
                        .texOffs(472, 175).addBox(-1.2F, -1F, -7F, 2F, 2F, 8F),
                PartPose.offsetAndRotation(-2F, 0.4F, -2F, 0F, 0.41888F, 0F));
        toe0Right.addOrReplaceChild("claw_0_right",
                CubeListBuilder.create()
                        .texOffs(100, 230).addBox(-0.9F, -0.8F, -5.4F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -0.4F, -6.6F, 0.41888F, 0F, 0F));
        PartDefinition toe1Right = footRight.addOrReplaceChild("toe_1_right",
                CubeListBuilder.create()
                        .texOffs(472, 175).addBox(-1.2F, -1F, -7F, 2F, 2F, 8F),
                PartPose.offset(0F, 0.4F, -2.6F));
        toe1Right.addOrReplaceChild("claw_1_right",
                CubeListBuilder.create()
                        .texOffs(100, 230).addBox(-0.9F, -0.8F, -5.4F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -0.4F, -6.6F, 0.41888F, 0F, 0F));
        PartDefinition toe2Right = footRight.addOrReplaceChild("toe_2_right",
                CubeListBuilder.create()
                        .texOffs(472, 175).addBox(-1.2F, -1F, -7F, 2F, 2F, 8F),
                PartPose.offsetAndRotation(2F, 0.4F, -2F, 0F, -0.41888F, 0F));
        toe2Right.addOrReplaceChild("claw_2_right",
                CubeListBuilder.create()
                        .texOffs(100, 230).addBox(-0.9F, -0.8F, -5.4F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -0.4F, -6.6F, 0.41888F, 0F, 0F));
        PartDefinition toe3Right = footRight.addOrReplaceChild("toe_3_right",
                CubeListBuilder.create()
                        .texOffs(472, 175).addBox(-1.2F, -1F, -7F, 2F, 2F, 8F),
                PartPose.offsetAndRotation(0F, 0.4F, 2F, 0F, 3.1416F, 0F));
        toe3Right.addOrReplaceChild("claw_3_right",
                CubeListBuilder.create()
                        .texOffs(100, 230).addBox(-0.9F, -0.8F, -5.4F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -0.4F, -6.6F, 0.41888F, 0F, 0F));
        root.addOrReplaceChild("loose_0",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offset(0F, 10F, 9F));
        root.addOrReplaceChild("loose_1",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(6.07917F, 3F, -6.63654F, 0F, 2.4F, 0F));
        root.addOrReplaceChild("loose_2",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(-8.96548F, -4F, 0.787491F, 0F, 4.8F, 0F));
        root.addOrReplaceChild("loose_3",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(7.14301F, -11F, 5.47516F, 0F, 7.2F, 0F));
        root.addOrReplaceChild("loose_4",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(-1.56894F, -18F, -8.86219F, 0F, 9.6F, 0F));
        root.addOrReplaceChild("loose_5",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(-4.82916F, 9F, 7.59469F, 0F, 12F, 0F));
        root.addOrReplaceChild("loose_6",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(8.69092F, 2F, -2.33836F, 0F, 14.4F, 0F));
        root.addOrReplaceChild("loose_7",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(-7.9881F, -5F, -4.14611F, 0F, 16.8F, 0F));
        root.addOrReplaceChild("loose_8",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(3.08983F, -12F, 8.45298F, 0F, 19.2F, 0F));
        root.addOrReplaceChild("loose_9",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(3.43125F, -19F, -8.32025F, 0F, 21.6F, 0F));
        root.addOrReplaceChild("loose_10",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(-8.15021F, 8F, 3.81761F, 0F, 24F, 0F));
        root.addOrReplaceChild("loose_11",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(8.58857F, 1F, 2.69008F, 0F, 26.4F, 0F));
        root.addOrReplaceChild("loose_12",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(-4.5161F, -6F, -7.78491F, 0F, 28.8F, 0F));
        root.addOrReplaceChild("loose_13",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(-1.92827F, -13F, 8.791F, 0F, 31.2F, 0F));
        root.addOrReplaceChild("loose_14",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(7.3599F, -20F, -5.17995F, 0F, 33.6F, 0F));
        root.addOrReplaceChild("loose_15",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(-8.92601F, 7F, -1.15167F, 0F, 36F, 0F));
        root.addOrReplaceChild("loose_16",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(5.80407F, 0F, 6.87843F, 0F, 38.4F, 0F));
        root.addOrReplaceChild("loose_17",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(0.366239F, -7F, -8.99255F, 0F, 40.8F, 0F));
        root.addOrReplaceChild("loose_18",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(-6.3442F, -14F, 6.38367F, 0F, 43.2F, 0F));
        root.addOrReplaceChild("loose_19",
                CubeListBuilder.create()
                        .texOffs(334, 140).addBox(-4F, -0.4F, -13F, 8F, 1F, 26F),
                PartPose.offsetAndRotation(8.9901F, -21F, -0.422004F, 0F, 45.6F, 0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
