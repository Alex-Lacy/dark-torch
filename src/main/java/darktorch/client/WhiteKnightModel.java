// Written by tools/sculpt.py from tools/creatures/white_knight.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** He would like you to go home. It's for your own good. */
public class WhiteKnightModel extends EntityModel<LivingEntityRenderState> {
    public WhiteKnightModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition horse = root.addOrReplaceChild("horse",
                CubeListBuilder.create()
                        .texOffs(28, 34).addBox(-5.5F, 0F, -14F, 11F, 12F, 11F)
                        .texOffs(72, 34).addBox(-5F, 1F, -4F, 10F, 11F, 11F)
                        .texOffs(114, 34).addBox(-5.5F, 0F, 6F, 11F, 11F, 10F)
                        .texOffs(156, 34).addBox(-4.5F, 10F, -9F, 9F, 3F, 17F)
                        .texOffs(196, 96).addBox(-4F, -1.4F, 7F, 8F, 3F, 8F)
                        .texOffs(108, 81).addBox(-3.5F, 2F, -16F, 7F, 9F, 4F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition neck = horse.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(0, 34).addBox(-3F, -15F, -5F, 6F, 19F, 8F)
                        .texOffs(0, 81).addBox(-2.6F, -8F, -7F, 5F, 12F, 3F),
                PartPose.offsetAndRotation(0F, 4F, -12F, 0.66323F, 0F, 0F));
        neck.addOrReplaceChild("mane",
                CubeListBuilder.create()
                        .texOffs(234, 0).addBox(-1.5F, -3F, -2F, 3F, 19F, 4F)
                        .texOffs(236, 34).addBox(-1F, -1F, 1.6F, 2F, 16F, 3F),
                PartPose.offset(0F, -15F, 2.6F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(16, 81).addBox(-3F, -4F, -6F, 6F, 7F, 8F)
                        .texOffs(22, 96).addBox(-2.5F, -3F, -12F, 5F, 5F, 7F)
                        .texOffs(236, 130).addBox(-2.6F, -2.6F, -14F, 5F, 4F, 3F)
                        .texOffs(0, 139).addBox(-1.5F, -6F, -5F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -13F, -1F, -0.069813F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(46, 96).addBox(-2F, 0F, -10F, 4F, 2F, 10F)
                        .texOffs(20, 130).addBox(-2.5F, -0.5F, -3F, 5F, 3F, 5F),
                PartPose.offset(0F, 2F, -3F));
        head.addOrReplaceChild("bridle",
                CubeListBuilder.create()
                        .texOffs(14, 139).addBox(-3.3F, -3.4F, -8.6F, 7F, 6F, 1F)
                        .texOffs(118, 120).addBox(-3.3F, -4.3F, -1F, 7F, 8F, 1F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(84, 146).addBox(-1F, -4F, -0.5F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(2F, -4F, 0F, -0.24435F, 0F, 0.24435F));
        PartDefinition foreLeft = horse.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(162, 61).addBox(-2F, -2F, -3F, 4F, 10F, 6F)
                        .texOffs(118, 109).addBox(-1.6F, 6F, -2F, 3F, 6F, 4F),
                PartPose.offset(3.6F, 7F, -10F));
        PartDefinition foreShinLeft = foreLeft.addOrReplaceChild("fore_shin_left",
                CubeListBuilder.create()
                        .texOffs(30, 139).addBox(-1.7F, -1.5F, -1.8F, 3F, 3F, 4F)
                        .texOffs(132, 109).addBox(-1.3F, 0F, -1.4F, 3F, 7F, 3F),
                PartPose.offset(0F, 10.5F, 0F));
        foreShinLeft.addOrReplaceChild("fore_hoof_left",
                CubeListBuilder.create()
                        .texOffs(44, 139).addBox(-1.8F, -2F, -1.4F, 4F, 3F, 4F)
                        .texOffs(60, 139).addBox(-2F, 0.5F, -2.6F, 4F, 2F, 5F),
                PartPose.offset(0F, 6.5F, 0F));
        PartDefinition hindLeft = horse.addOrReplaceChild("hind_left",
                CubeListBuilder.create()
                        .texOffs(208, 34).addBox(-2.4F, -3F, -4F, 5F, 11F, 9F)
                        .texOffs(144, 109).addBox(-1.8F, 6F, -2.4F, 4F, 5F, 5F),
                PartPose.offset(3.8F, 5F, 11F));
        PartDefinition hindShinLeft = hindLeft.addOrReplaceChild("hind_shin_left",
                CubeListBuilder.create()
                        .texOffs(40, 130).addBox(-1.8F, -2F, -2F, 4F, 4F, 4F)
                        .texOffs(74, 96).addBox(-1.4F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0F, 11F, 0F));
        hindShinLeft.addOrReplaceChild("hind_hoof_left",
                CubeListBuilder.create()
                        .texOffs(78, 139).addBox(-1.8F, -2F, -1.4F, 4F, 3F, 4F)
                        .texOffs(94, 139).addBox(-2F, 0.5F, -2.6F, 4F, 2F, 5F),
                PartPose.offset(0F, 8.5F, 0F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(90, 146).addBox(-1F, -4F, -0.5F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(-2F, -4F, 0F, -0.24435F, 0F, -0.24435F));
        PartDefinition foreRight = horse.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(182, 61).addBox(-2F, -2F, -3F, 4F, 10F, 6F)
                        .texOffs(162, 109).addBox(-1.6F, 6F, -2F, 3F, 6F, 4F),
                PartPose.offset(-3.6F, 7F, -10F));
        PartDefinition foreShinRight = foreRight.addOrReplaceChild("fore_shin_right",
                CubeListBuilder.create()
                        .texOffs(112, 139).addBox(-1.7F, -1.5F, -1.8F, 3F, 3F, 4F)
                        .texOffs(176, 109).addBox(-1.3F, 0F, -1.4F, 3F, 7F, 3F),
                PartPose.offset(0F, 10.5F, 0F));
        foreShinRight.addOrReplaceChild("fore_hoof_right",
                CubeListBuilder.create()
                        .texOffs(126, 139).addBox(-1.8F, -2F, -1.4F, 4F, 3F, 4F)
                        .texOffs(142, 139).addBox(-2F, 0.5F, -2.6F, 4F, 2F, 5F),
                PartPose.offset(0F, 6.5F, 0F));
        PartDefinition hindRight = horse.addOrReplaceChild("hind_right",
                CubeListBuilder.create()
                        .texOffs(0, 61).addBox(-2.4F, -3F, -4F, 5F, 11F, 9F)
                        .texOffs(188, 109).addBox(-1.8F, 6F, -2.4F, 4F, 5F, 5F),
                PartPose.offset(-3.8F, 5F, 11F));
        PartDefinition hindShinRight = hindRight.addOrReplaceChild("hind_shin_right",
                CubeListBuilder.create()
                        .texOffs(56, 130).addBox(-1.8F, -2F, -2F, 4F, 4F, 4F)
                        .texOffs(86, 96).addBox(-1.4F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0F, 11F, 0F));
        hindShinRight.addOrReplaceChild("hind_hoof_right",
                CubeListBuilder.create()
                        .texOffs(160, 139).addBox(-1.8F, -2F, -1.4F, 4F, 3F, 4F)
                        .texOffs(176, 139).addBox(-2F, 0.5F, -2.6F, 4F, 2F, 5F),
                PartPose.offset(0F, 8.5F, 0F));
        PartDefinition tail = horse.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(98, 96).addBox(-1.5F, -1F, -1F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 1F, 16F, 0.41888F, 0F, 0F));
        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(108, 61).addBox(-2F, 0F, -1.5F, 4F, 13F, 4F),
                PartPose.offsetAndRotation(0F, 7F, 0F, -0.17453F, 0F, 0F));
        head.addOrReplaceChild("chamfron",
                CubeListBuilder.create()
                        .texOffs(110, 96).addBox(-3.4F, -0.6F, -10F, 7F, 2F, 10F)
                        .texOffs(136, 146).addBox(-1.5F, -1.2F, -7F, 3F, 1F, 3F),
                PartPose.offset(0F, -4F, -2F));
        horse.addOrReplaceChild("cloth_left",
                CubeListBuilder.create()
                        .texOffs(170, 0).addBox(-0.4F, 0F, -5F, 1F, 14F, 15F),
                PartPose.offset(5.6F, 0F, 7F));
        horse.addOrReplaceChild("cloth_right",
                CubeListBuilder.create()
                        .texOffs(202, 0).addBox(-0.6F, 0F, -5F, 1F, 14F, 15F),
                PartPose.offset(-5.6F, 0F, 7F));
        horse.addOrReplaceChild("cloth_back",
                CubeListBuilder.create()
                        .texOffs(202, 61).addBox(-6F, -0.8F, -5F, 12F, 1F, 15F)
                        .texOffs(228, 96).addBox(-6F, -0.8F, 9.6F, 12F, 10F, 1F),
                PartPose.offset(0F, -1F, 7F));
        horse.addOrReplaceChild("peytral",
                CubeListBuilder.create()
                        .texOffs(28, 61).addBox(-7.6F, 0F, -2.8F, 15F, 13F, 6F),
                PartPose.offset(0F, 2F, -14F));
        PartDefinition rider = horse.addOrReplaceChild("rider",
                CubeListBuilder.create()
                        .texOffs(206, 109).addBox(-3.6F, -4F, -2.6F, 7F, 5F, 5F)
                        .texOffs(194, 139).addBox(-5F, -2.6F, 2.6F, 10F, 5F, 2F)
                        .texOffs(96, 146).addBox(-4.4F, -2.4F, -5F, 9F, 3F, 2F),
                PartPose.offset(0F, -1F, -1F));
        PartDefinition chest = rider.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(130, 81).addBox(-3F, -9F, -2F, 6F, 9F, 4F)
                        .texOffs(124, 61).addBox(-5.6F, -11F, -4F, 11F, 9F, 8F)
                        .texOffs(230, 109).addBox(-2.4F, -10.6F, -4.8F, 5F, 9F, 1F)
                        .texOffs(134, 120).addBox(-5F, -2.4F, -3.6F, 10F, 2F, 7F)
                        .texOffs(0, 109).addBox(-5.4F, -0.8F, -4F, 11F, 3F, 8F)
                        .texOffs(28, 146).addBox(-2.4F, -11.4F, -2.4F, 5F, 1F, 5F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition face = chest.addOrReplaceChild("face",
                CubeListBuilder.create()
                        .texOffs(218, 139).addBox(-1.4F, -3F, -1.4F, 3F, 4F, 3F)
                        .texOffs(144, 96).addBox(-2.8F, -8.6F, -3F, 6F, 6F, 6F)
                        .texOffs(252, 34).addBox(-0.7F, -6F, -4F, 1F, 2F, 1F)
                        .texOffs(214, 146).addBox(-2.2F, -4F, -3.8F, 4F, 1F, 1F)
                        .texOffs(156, 146).addBox(-1.2F, -2.6F, -3.6F, 2F, 2F, 1F),
                PartPose.offset(0F, -10F, 0F));
        PartDefinition helm = face.addOrReplaceChild("helm",
                CubeListBuilder.create()
                        .texOffs(150, 81).addBox(-4F, -5.6F, -4F, 8F, 4F, 9F)
                        .texOffs(168, 96).addBox(-4F, -1.4F, -1.6F, 1F, 6F, 6F)
                        .texOffs(182, 96).addBox(2.6F, -1.4F, -1.6F, 1F, 6F, 6F)
                        .texOffs(72, 130).addBox(-4F, -1.4F, 3F, 8F, 6F, 2F)
                        .texOffs(168, 120).addBox(-0.6F, -6.4F, -3.6F, 1F, 1F, 8F),
                PartPose.offsetAndRotation(0F, -5F, 0F, 0.069813F, 0F, 0.05236F));
        helm.addOrReplaceChild("visor",
                CubeListBuilder.create()
                        .texOffs(0, 120).addBox(-4.4F, -2F, -5.6F, 9F, 4F, 6F)
                        .texOffs(118, 146).addBox(-1F, -1.6F, -7F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3F, 0F, -0.94248F, 0F, 0F));
        helm.addOrReplaceChild("crescent",
                CubeListBuilder.create()
                        .texOffs(252, 81).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F)
                        .texOffs(242, 109).addBox(-0.5F, -4F, -3F, 1F, 2F, 6F)
                        .texOffs(248, 0).addBox(-0.5F, -7F, -4F, 1F, 4F, 2F)
                        .texOffs(246, 34).addBox(-0.5F, -7F, 2F, 1F, 4F, 2F),
                PartPose.offset(0F, -6F, 0.6F));
        PartDefinition cape = chest.addOrReplaceChild("cape",
                CubeListBuilder.create()
                        .texOffs(184, 81).addBox(-5F, 0F, 0F, 10F, 12F, 1F),
                PartPose.offsetAndRotation(0F, -10F, 4F, 0.24435F, 0F, 0F));
        cape.addOrReplaceChild("cape_low",
                CubeListBuilder.create()
                        .texOffs(30, 120).addBox(-5.5F, 0F, -0.5F, 11F, 9F, 1F),
                PartPose.offsetAndRotation(0F, 12F, 0.5F, 0.17453F, 0F, 0F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(206, 81).addBox(-1.5F, -1F, -1.5F, 3F, 10F, 3F)
                        .texOffs(38, 109).addBox(-3F, -3F, -3.2F, 6F, 5F, 6F)
                        .texOffs(92, 130).addBox(-2.4F, 2.4F, -2.6F, 5F, 3F, 5F),
                PartPose.offset(6.6F, -9.4F, 0F));
        PartDefinition lowLeft = armLeft.addOrReplaceChild("low_left",
                CubeListBuilder.create()
                        .texOffs(62, 109).addBox(-2.2F, -0.6F, -2.2F, 4F, 7F, 4F)
                        .texOffs(112, 130).addBox(-2.6F, -1.8F, -2.6F, 5F, 3F, 5F),
                PartPose.offset(0F, 9F, 0F));
        PartDefinition handLeft = lowLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(186, 120).addBox(-1.8F, -2F, -1.8F, 4F, 5F, 4F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition thighLeft = rider.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(44, 81).addBox(-1.8F, -1F, -1.8F, 4F, 11F, 4F)
                        .texOffs(218, 81).addBox(-2.4F, 1F, -2.6F, 5F, 7F, 6F),
                PartPose.offsetAndRotation(3.6F, -1F, -1F, -1.0123F, 0F, -0.5236F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(76, 81).addBox(-2.2F, -0.4F, -2.2F, 4F, 10F, 4F)
                        .texOffs(202, 120).addBox(-2.6F, -2.4F, -3F, 5F, 4F, 5F),
                PartPose.offsetAndRotation(0F, 10F, 0F, 1.0821F, 0F, 0.31416F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(54, 120).addBox(-2F, -0.5F, -5F, 4F, 3F, 7F)
                        .texOffs(162, 146).addBox(-2.6F, 2F, -2F, 5F, 1F, 2F),
                PartPose.offset(0F, 10F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(240, 81).addBox(-1.5F, -1F, -1.5F, 3F, 10F, 3F)
                        .texOffs(78, 109).addBox(-2.6F, -3F, -3.2F, 6F, 5F, 6F)
                        .texOffs(132, 130).addBox(-2.4F, 2.4F, -2.6F, 5F, 3F, 5F),
                PartPose.offset(-6.6F, -9.4F, 0F));
        PartDefinition lowRight = armRight.addOrReplaceChild("low_right",
                CubeListBuilder.create()
                        .texOffs(102, 109).addBox(-2.2F, -0.6F, -2.2F, 4F, 7F, 4F)
                        .texOffs(152, 130).addBox(-2.6F, -1.8F, -2.6F, 5F, 3F, 5F),
                PartPose.offset(0F, 9F, 0F));
        lowRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(222, 120).addBox(-1.8F, -2F, -1.8F, 4F, 5F, 4F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition thighRight = rider.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(60, 81).addBox(-1.8F, -1F, -1.8F, 4F, 11F, 4F)
                        .texOffs(0, 96).addBox(-2.4F, 1F, -2.6F, 5F, 7F, 6F),
                PartPose.offsetAndRotation(-3.6F, -1F, -1F, -1.0123F, 0F, 0.5236F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(92, 81).addBox(-2.2F, -0.4F, -2.2F, 4F, 10F, 4F)
                        .texOffs(0, 130).addBox(-2.6F, -2.4F, -3F, 5F, 4F, 5F),
                PartPose.offsetAndRotation(0F, 10F, 0F, 1.0821F, 0F, -0.31416F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(76, 120).addBox(-2F, -0.5F, -5F, 4F, 3F, 7F)
                        .texOffs(176, 146).addBox(-2.6F, 2F, -2F, 5F, 1F, 2F),
                PartPose.offset(0F, 10F, 0F));
        lowLeft.addOrReplaceChild("shield",
                CubeListBuilder.create()
                        .texOffs(136, 0).addBox(-0.6F, -8F, -8F, 1F, 16F, 16F),
                PartPose.offset(2.8F, 3F, 0F));
        PartDefinition lance = handLeft.addOrReplaceChild("lance",
                CubeListBuilder.create()
                        .texOffs(70, 61).addBox(-1F, -1F, -3F, 2F, 2F, 17F)
                        .texOffs(172, 130).addBox(-1.4F, -1.4F, 14F, 3F, 3F, 5F)
                        .texOffs(188, 130).addBox(-3F, -3F, -5F, 6F, 6F, 2F)
                        .texOffs(204, 130).addBox(-2F, -2F, -9F, 4F, 4F, 4F)
                        .texOffs(0, 0).addBox(-1.4F, -1.4F, -40F, 3F, 3F, 31F)
                        .texOffs(68, 0).addBox(-1F, -1F, -72F, 2F, 2F, 32F)
                        .texOffs(220, 130).addBox(-1.3F, -1.3F, -77F, 3F, 3F, 5F)
                        .texOffs(148, 146).addBox(-0.5F, -0.5F, -80F, 1F, 1F, 3F)
                        .texOffs(190, 146).addBox(-1.8F, -0.5F, -79F, 1F, 1F, 2F)
                        .texOffs(196, 146).addBox(0.8F, -0.5F, -79F, 1F, 1F, 2F)
                        .texOffs(202, 146).addBox(-0.5F, -1.8F, -79F, 1F, 1F, 2F)
                        .texOffs(208, 146).addBox(-0.5F, 0.8F, -79F, 1F, 1F, 2F),
                PartPose.offset(0F, 1F, 0F));
        lance.addOrReplaceChild("light",
                CubeListBuilder.create()
                        .texOffs(238, 120).addBox(-3F, -3F, -3F, 6F, 6F, 3F)
                        .texOffs(98, 120).addBox(-2F, -2F, -5F, 4F, 4F, 6F)
                        .texOffs(126, 146).addBox(-1.2F, -1.2F, -8F, 2F, 2F, 3F)
                        .texOffs(244, 139).addBox(-1.7F, -1.7F, 9F, 3F, 3F, 3F)
                        .texOffs(48, 146).addBox(-1.7F, -1.7F, 17F, 3F, 3F, 3F)
                        .texOffs(60, 146).addBox(-1.7F, -1.7F, 25F, 3F, 3F, 3F)
                        .texOffs(72, 146).addBox(-1.7F, -1.7F, 33F, 3F, 3F, 3F)
                        .texOffs(230, 139).addBox(-2.1F, -2.1F, 41F, 4F, 4F, 3F)
                        .texOffs(0, 146).addBox(-2.1F, -2.1F, 49F, 4F, 4F, 3F)
                        .texOffs(14, 146).addBox(-2.1F, -2.1F, 57F, 4F, 4F, 3F),
                PartPose.offset(0F, 0F, -77F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
