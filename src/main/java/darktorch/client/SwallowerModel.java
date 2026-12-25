// Written by tools/sculpt.py from tools/creatures/swallower.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A lead-grey giant with a mouth down to his chest. */
public class SwallowerModel extends EntityModel<LivingEntityRenderState> {
    public SwallowerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(188, 55).addBox(-15F, -8F, -9F, 30F, 15F, 20F)
                        .texOffs(320, 93).addBox(-16F, -9F, -10F, 32F, 8F, 22F),
                PartPose.offset(0F, 10F, 7F));
        body.addOrReplaceChild("rag_0",
                CubeListBuilder.create()
                        .texOffs(164, 208).addBox(-12F, 0F, -0.5F, 24F, 16F, 1F),
                PartPose.offsetAndRotation(0F, -3F, -10F, -0.27925F, 0F, 0F));
        body.addOrReplaceChild("rag_1",
                CubeListBuilder.create()
                        .texOffs(392, 55).addBox(-0.5F, 0F, -10F, 1F, 14F, 20F),
                PartPose.offsetAndRotation(-16F, -3F, 0F, 0F, 0F, 0.24435F));
        body.addOrReplaceChild("rag_2",
                CubeListBuilder.create()
                        .texOffs(434, 55).addBox(-0.5F, 0F, -10F, 1F, 14F, 20F),
                PartPose.offsetAndRotation(16F, -3F, 0F, 0F, 0F, -0.24435F));
        PartDefinition belly = body.addOrReplaceChild("belly",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-16F, -30F, -11F, 32F, 32F, 23F)
                        .texOffs(0, 127).addBox(-17F, -3F, -13F, 34F, 3F, 27F),
                PartPose.offset(0F, -6F, 1F));
        belly.addOrReplaceChild("yoke_0",
                CubeListBuilder.create()
                        .texOffs(204, 242).addBox(-2F, 0F, -1.5F, 4F, 2F, 2F)
                        .texOffs(216, 242).addBox(-2F, 2F, -1F, 1F, 3F, 1F)
                        .texOffs(220, 242).addBox(1F, 2F, -1F, 1F, 3F, 1F)
                        .texOffs(318, 242).addBox(-1F, 4F, -1F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(-13.2F, -1F, -13F, 0.069813F, 0F, -0.05236F));
        belly.addOrReplaceChild("yoke_1",
                CubeListBuilder.create()
                        .texOffs(224, 242).addBox(-2F, 0F, -1.5F, 4F, 2F, 2F)
                        .texOffs(236, 242).addBox(-2F, 2F, -1F, 1F, 3F, 1F)
                        .texOffs(240, 242).addBox(1F, 2F, -1F, 1F, 3F, 1F)
                        .texOffs(324, 242).addBox(-1F, 4F, -1F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(-6.6F, -1F, -13F, 0.069813F, 0F, 0.05236F));
        belly.addOrReplaceChild("yoke_2",
                CubeListBuilder.create()
                        .texOffs(244, 242).addBox(-2F, 0F, -1.5F, 4F, 2F, 2F)
                        .texOffs(256, 242).addBox(-2F, 2F, -1F, 1F, 3F, 1F)
                        .texOffs(260, 242).addBox(1F, 2F, -1F, 1F, 3F, 1F)
                        .texOffs(330, 242).addBox(-1F, 4F, -1F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -1F, -13F, 0.069813F, 0F, -0.05236F));
        belly.addOrReplaceChild("yoke_3",
                CubeListBuilder.create()
                        .texOffs(264, 242).addBox(-2F, 0F, -1.5F, 4F, 2F, 2F)
                        .texOffs(276, 242).addBox(-2F, 2F, -1F, 1F, 3F, 1F)
                        .texOffs(280, 242).addBox(1F, 2F, -1F, 1F, 3F, 1F)
                        .texOffs(336, 242).addBox(-1F, 4F, -1F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(6.6F, -1F, -13F, 0.069813F, 0F, 0.05236F));
        belly.addOrReplaceChild("yoke_4",
                CubeListBuilder.create()
                        .texOffs(284, 242).addBox(-2F, 0F, -1.5F, 4F, 2F, 2F)
                        .texOffs(296, 242).addBox(-2F, 2F, -1F, 1F, 3F, 1F)
                        .texOffs(300, 242).addBox(1F, 2F, -1F, 1F, 3F, 1F)
                        .texOffs(342, 242).addBox(-1F, 4F, -1F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(13.2F, -1F, -13F, 0.069813F, 0F, -0.05236F));
        PartDefinition paunch = belly.addOrReplaceChild("paunch",
                CubeListBuilder.create()
                        .texOffs(312, 0).addBox(-14F, -12F, -12F, 28F, 25F, 16F)
                        .texOffs(242, 0).addBox(-11F, -14F, -9F, 22F, 29F, 13F)
                        .texOffs(62, 184).addBox(-9F, -9F, -14F, 18F, 19F, 4F)
                        .texOffs(312, 242).addBox(-1F, 5F, -14.6F, 2F, 2F, 1F),
                PartPose.offset(0F, -13F, -7F));
        paunch.addOrReplaceChild("hands",
                CubeListBuilder.create()
                        .texOffs(446, 184).addBox(-9F, -9F, -0.5F, 18F, 19F, 1F),
                PartPose.offset(0F, 0F, -14.7F));
        PartDefinition chest = belly.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(110, 0).addBox(-21F, -16F, -11F, 42F, 19F, 24F)
                        .texOffs(436, 208).addBox(-19F, -5F, -13F, 17F, 9F, 5F)
                        .texOffs(0, 228).addBox(2F, -5F, -13F, 17F, 9F, 5F)
                        .texOffs(272, 127).addBox(-24F, -17F, -7F, 48F, 9F, 18F)
                        .texOffs(106, 184).addBox(-13F, -21F, -4F, 26F, 7F, 16F)
                        .texOffs(0, 208).addBox(-16F, -23F, 2F, 32F, 9F, 11F),
                PartPose.offset(0F, -28F, 1F));
        PartDefinition neck = chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(118, 93).addBox(-11F, -9F, -9F, 22F, 16F, 15F),
                PartPose.offset(0F, -11F, -6F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(400, 0).addBox(-13F, -17F, -13F, 26F, 17F, 21F)
                        .texOffs(440, 228).addBox(-14F, -12F, -14.5F, 28F, 3F, 5F)
                        .texOffs(44, 228).addBox(-3F, -10F, -17F, 6F, 7F, 5F)
                        .texOffs(304, 228).addBox(-4.5F, -5F, -17F, 9F, 4F, 5F)
                        .texOffs(494, 0).addBox(-16F, -10F, -3F, 3F, 8F, 5F)
                        .texOffs(488, 93).addBox(13F, -10F, -3F, 3F, 8F, 5F)
                        .texOffs(362, 184).addBox(-12F, -1F, -12F, 24F, 3F, 18F)
                        .texOffs(270, 184).addBox(-14F, -18.5F, -9F, 28F, 4F, 18F)
                        .texOffs(404, 127).addBox(-14.5F, -15F, -4F, 29F, 14F, 13F),
                PartPose.offset(0F, -5F, -7F));
        head.addOrReplaceChild("lock_left",
                CubeListBuilder.create()
                        .texOffs(0, 55).addBox(-3F, 0F, -5F, 5F, 26F, 12F),
                PartPose.offsetAndRotation(12F, -9F, 0F, 0F, 0F, -0.087266F));
        head.addOrReplaceChild("cheek_left",
                CubeListBuilder.create()
                        .texOffs(190, 184).addBox(-4F, -5F, -6F, 8F, 11F, 12F),
                PartPose.offset(10F, -2F, -7F));
        head.addOrReplaceChild("lock_right",
                CubeListBuilder.create()
                        .texOffs(34, 55).addBox(-3F, 0F, -5F, 5F, 26F, 12F),
                PartPose.offsetAndRotation(-12F, -9F, 0F, 0F, 0F, 0.087266F));
        head.addOrReplaceChild("cheek_right",
                CubeListBuilder.create()
                        .texOffs(230, 184).addBox(-4F, -5F, -6F, 8F, 11F, 12F),
                PartPose.offset(-10F, -2F, -7F));
        head.addOrReplaceChild("upper_0",
                CubeListBuilder.create()
                        .texOffs(332, 228).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(-10.5F, 1F, -9.5F, 0F, 0F, -0.087266F));
        head.addOrReplaceChild("upper_1",
                CubeListBuilder.create()
                        .texOffs(0, 242).addBox(-1.5F, 0F, -1.5F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(-7F, 1F, -10F, 0F, 0F, -0.017453F));
        head.addOrReplaceChild("upper_2",
                CubeListBuilder.create()
                        .texOffs(12, 242).addBox(-1.5F, 0F, -1.5F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(-3.5F, 1F, -10.5F, 0F, 0F, 0.05236F));
        head.addOrReplaceChild("upper_3",
                CubeListBuilder.create()
                        .texOffs(344, 228).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(0F, 1F, -11F, 0F, 0F, -0.069813F));
        head.addOrReplaceChild("upper_4",
                CubeListBuilder.create()
                        .texOffs(24, 242).addBox(-1.5F, 0F, -1.5F, 3F, 5F, 3F),
                PartPose.offset(3.5F, 1F, -10.5F));
        head.addOrReplaceChild("upper_5",
                CubeListBuilder.create()
                        .texOffs(36, 242).addBox(-1.5F, 0F, -1.5F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(7F, 1F, -10F, 0F, 0F, 0.069813F));
        head.addOrReplaceChild("upper_6",
                CubeListBuilder.create()
                        .texOffs(356, 228).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(10.5F, 1F, -9.5F, 0F, 0F, -0.05236F));
        head.addOrReplaceChild("bell",
                CubeListBuilder.create()
                        .texOffs(504, 93).addBox(-1F, 0F, -1F, 2F, 3F, 2F)
                        .texOffs(66, 228).addBox(-3F, 2F, -3F, 6F, 5F, 6F)
                        .texOffs(104, 228).addBox(-4F, 6F, -4F, 8F, 2F, 8F)
                        .texOffs(304, 242).addBox(-1F, 8F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 1F, 0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(122, 127).addBox(-13F, 0F, -17F, 26F, 9F, 19F)
                        .texOffs(86, 208).addBox(-11.5F, -1.2F, -15F, 23F, 2F, 16F)
                        .texOffs(318, 208).addBox(-13.5F, 5F, -18F, 27F, 7F, 9F)
                        .texOffs(390, 208).addBox(-5F, -2.4F, -13F, 10F, 2F, 13F),
                PartPose.offset(0F, 0F, 3F));
        jaw.addOrReplaceChild("lower_0",
                CubeListBuilder.create()
                        .texOffs(368, 228).addBox(-1.5F, -5F, -1F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(-9.5F, 0.5F, -15F, 0F, 0F, -0.10472F));
        jaw.addOrReplaceChild("lower_1",
                CubeListBuilder.create()
                        .texOffs(380, 228).addBox(-1.5F, -4F, -1F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(-5.7F, 0.5F, -15F, 0F, 0F, -0.087266F));
        jaw.addOrReplaceChild("lower_2",
                CubeListBuilder.create()
                        .texOffs(392, 228).addBox(-1.5F, -5F, -1F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(-1.9F, 0.5F, -15F, 0F, 0F, -0.069813F));
        jaw.addOrReplaceChild("lower_3",
                CubeListBuilder.create()
                        .texOffs(404, 228).addBox(-1.5F, -4F, -1F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(1.9F, 0.5F, -15F, 0F, 0F, -0.05236F));
        jaw.addOrReplaceChild("lower_4",
                CubeListBuilder.create()
                        .texOffs(416, 228).addBox(-1.5F, -5F, -1F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(5.7F, 0.5F, -15F, 0F, 0F, -0.034907F));
        jaw.addOrReplaceChild("lower_5",
                CubeListBuilder.create()
                        .texOffs(428, 228).addBox(-1.5F, -4F, -1F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(9.5F, 0.5F, -15F, 0F, 0F, -0.017453F));
        jaw.addOrReplaceChild("beard",
                CubeListBuilder.create()
                        .texOffs(428, 93).addBox(-13F, 0F, -4F, 9F, 22F, 6F)
                        .texOffs(458, 93).addBox(4F, 0F, -4F, 9F, 22F, 6F)
                        .texOffs(476, 55).addBox(-12F, 0F, -5F, 6F, 28F, 5F)
                        .texOffs(96, 93).addBox(6F, 0F, -5F, 6F, 28F, 5F)
                        .texOffs(484, 184).addBox(-5F, 0F, -4F, 10F, 11F, 4F),
                PartPose.offset(0F, 9F, -13F));
        neck.addOrReplaceChild("gorge",
                CubeListBuilder.create()
                        .texOffs(212, 127).addBox(-11F, 0F, -2F, 22F, 20F, 8F),
                PartPose.offset(0F, -4F, -8F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(192, 93).addBox(-8F, -6F, -8F, 16F, 15F, 16F)
                        .texOffs(288, 55).addBox(-6.5F, 6F, -6.5F, 13F, 22F, 13F)
                        .texOffs(80, 157).addBox(2F, 9F, -5F, 5F, 14F, 10F),
                PartPose.offset(24F, -11F, 1F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(110, 157).addBox(-6.5F, -5F, -6.5F, 13F, 11F, 13F)
                        .texOffs(0, 93).addBox(-6F, 4F, -6F, 12F, 22F, 12F)
                        .texOffs(214, 208).addBox(-6.5F, 21F, -6.5F, 13F, 4F, 13F),
                PartPose.offset(0F, 27F, 0F));
        PartDefinition handLeft = foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(0, 157).addBox(-3F, -1F, -7F, 6F, 13F, 14F),
                PartPose.offset(0F, 26F, 0F));
        PartDefinition fingerLeft0 = handLeft.addOrReplaceChild("finger_left_0",
                CubeListBuilder.create()
                        .texOffs(136, 228).addBox(-2F, 0F, -1.6F, 4F, 7F, 3F),
                PartPose.offset(0F, 11F, -5.4F));
        fingerLeft0.addOrReplaceChild("tip_left_0",
                CubeListBuilder.create()
                        .texOffs(150, 228).addBox(-1.8F, -0.5F, -1.5F, 4F, 7F, 3F)
                        .texOffs(504, 127).addBox(-2.2F, 3.4F, -1F, 1F, 3F, 2F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition fingerLeft1 = handLeft.addOrReplaceChild("finger_left_1",
                CubeListBuilder.create()
                        .texOffs(498, 55).addBox(-2F, 0F, -1.6F, 4F, 8F, 3F),
                PartPose.offset(0F, 11F, -1.8F));
        fingerLeft1.addOrReplaceChild("tip_left_1",
                CubeListBuilder.create()
                        .texOffs(164, 228).addBox(-1.8F, -0.5F, -1.5F, 4F, 7F, 3F)
                        .texOffs(506, 228).addBox(-2.2F, 3.4F, -1F, 1F, 3F, 2F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition fingerLeft2 = handLeft.addOrReplaceChild("finger_left_2",
                CubeListBuilder.create()
                        .texOffs(498, 157).addBox(-2F, 0F, -1.6F, 4F, 8F, 3F),
                PartPose.offset(0F, 11F, 1.8F));
        fingerLeft2.addOrReplaceChild("tip_left_2",
                CubeListBuilder.create()
                        .texOffs(178, 228).addBox(-1.8F, -0.5F, -1.5F, 4F, 7F, 3F)
                        .texOffs(168, 242).addBox(-2.2F, 3.4F, -1F, 1F, 3F, 2F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition fingerLeft3 = handLeft.addOrReplaceChild("finger_left_3",
                CubeListBuilder.create()
                        .texOffs(192, 228).addBox(-2F, 0F, -1.6F, 4F, 7F, 3F),
                PartPose.offset(0F, 11F, 5.4F));
        fingerLeft3.addOrReplaceChild("tip_left_3",
                CubeListBuilder.create()
                        .texOffs(206, 228).addBox(-1.8F, -0.5F, -1.5F, 4F, 7F, 3F)
                        .texOffs(174, 242).addBox(-2.2F, 3.4F, -1F, 1F, 3F, 2F),
                PartPose.offset(0F, 7F, 0F));
        handLeft.addOrReplaceChild("thumb_left",
                CubeListBuilder.create()
                        .texOffs(488, 127).addBox(-2F, 0F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(0F, 3F, -7F, -0.76794F, 0F, 0F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(68, 55).addBox(-7.5F, -5F, -7.5F, 15F, 23F, 15F),
                PartPose.offset(9F, 0F, 0F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(162, 157).addBox(-6.5F, -5F, -6.5F, 13F, 11F, 13F)
                        .texOffs(214, 157).addBox(-5.5F, 3F, -5.5F, 11F, 13F, 11F),
                PartPose.offset(0F, 16F, 0F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(258, 157).addBox(-6F, -1F, -13F, 12F, 5F, 19F)
                        .texOffs(48, 242).addBox(-6F, 0F, -16F, 2F, 4F, 4F)
                        .texOffs(60, 242).addBox(-3.5F, 0F, -16F, 2F, 4F, 4F)
                        .texOffs(72, 242).addBox(-1F, 0F, -16F, 2F, 4F, 4F)
                        .texOffs(84, 242).addBox(1.5F, 0F, -16F, 2F, 4F, 4F)
                        .texOffs(96, 242).addBox(4F, 0F, -16F, 2F, 4F, 4F),
                PartPose.offset(0F, 14F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(256, 93).addBox(-8F, -6F, -8F, 16F, 15F, 16F)
                        .texOffs(340, 55).addBox(-6.5F, 6F, -6.5F, 13F, 22F, 13F)
                        .texOffs(320, 157).addBox(-7F, 9F, -5F, 5F, 14F, 10F),
                PartPose.offset(-24F, -11F, 1F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(350, 157).addBox(-6.5F, -5F, -6.5F, 13F, 11F, 13F)
                        .texOffs(48, 93).addBox(-6F, 4F, -6F, 12F, 22F, 12F)
                        .texOffs(266, 208).addBox(-6.5F, 21F, -6.5F, 13F, 4F, 13F),
                PartPose.offset(0F, 27F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(40, 157).addBox(-3F, -1F, -7F, 6F, 13F, 14F),
                PartPose.offset(0F, 26F, 0F));
        PartDefinition fingerRight0 = handRight.addOrReplaceChild("finger_right_0",
                CubeListBuilder.create()
                        .texOffs(220, 228).addBox(-2F, 0F, -1.6F, 4F, 7F, 3F),
                PartPose.offset(0F, 11F, -5.4F));
        fingerRight0.addOrReplaceChild("tip_right_0",
                CubeListBuilder.create()
                        .texOffs(234, 228).addBox(-1.8F, -0.5F, -1.5F, 4F, 7F, 3F)
                        .texOffs(180, 242).addBox(1F, 3.4F, -1F, 1F, 3F, 2F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition fingerRight1 = handRight.addOrReplaceChild("finger_right_1",
                CubeListBuilder.create()
                        .texOffs(496, 208).addBox(-2F, 0F, -1.6F, 4F, 8F, 3F),
                PartPose.offset(0F, 11F, -1.8F));
        fingerRight1.addOrReplaceChild("tip_right_1",
                CubeListBuilder.create()
                        .texOffs(248, 228).addBox(-1.8F, -0.5F, -1.5F, 4F, 7F, 3F)
                        .texOffs(186, 242).addBox(1F, 3.4F, -1F, 1F, 3F, 2F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition fingerRight2 = handRight.addOrReplaceChild("finger_right_2",
                CubeListBuilder.create()
                        .texOffs(90, 228).addBox(-2F, 0F, -1.6F, 4F, 8F, 3F),
                PartPose.offset(0F, 11F, 1.8F));
        fingerRight2.addOrReplaceChild("tip_right_2",
                CubeListBuilder.create()
                        .texOffs(262, 228).addBox(-1.8F, -0.5F, -1.5F, 4F, 7F, 3F)
                        .texOffs(192, 242).addBox(1F, 3.4F, -1F, 1F, 3F, 2F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition fingerRight3 = handRight.addOrReplaceChild("finger_right_3",
                CubeListBuilder.create()
                        .texOffs(276, 228).addBox(-2F, 0F, -1.6F, 4F, 7F, 3F),
                PartPose.offset(0F, 11F, 5.4F));
        fingerRight3.addOrReplaceChild("tip_right_3",
                CubeListBuilder.create()
                        .texOffs(290, 228).addBox(-1.8F, -0.5F, -1.5F, 4F, 7F, 3F)
                        .texOffs(198, 242).addBox(1F, 3.4F, -1F, 1F, 3F, 2F),
                PartPose.offset(0F, 7F, 0F));
        handRight.addOrReplaceChild("thumb_right",
                CubeListBuilder.create()
                        .texOffs(480, 208).addBox(-2F, 0F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(0F, 3F, -7F, -0.76794F, 0F, 0F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(128, 55).addBox(-7.5F, -5F, -7.5F, 15F, 23F, 15F),
                PartPose.offset(-9F, 0F, 0F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(402, 157).addBox(-6.5F, -5F, -6.5F, 13F, 11F, 13F)
                        .texOffs(454, 157).addBox(-5.5F, 3F, -5.5F, 11F, 13F, 11F),
                PartPose.offset(0F, 16F, 0F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(0, 184).addBox(-6F, -1F, -13F, 12F, 5F, 19F)
                        .texOffs(108, 242).addBox(-6F, 0F, -16F, 2F, 4F, 4F)
                        .texOffs(120, 242).addBox(-3.5F, 0F, -16F, 2F, 4F, 4F)
                        .texOffs(132, 242).addBox(-1F, 0F, -16F, 2F, 4F, 4F)
                        .texOffs(144, 242).addBox(1.5F, 0F, -16F, 2F, 4F, 4F)
                        .texOffs(156, 242).addBox(4F, 0F, -16F, 2F, 4F, 4F),
                PartPose.offset(0F, 14F, 0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
