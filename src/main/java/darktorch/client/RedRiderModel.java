// Written by tools/sculpt.py from tools/creatures/red_rider.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** He rides down whoever is not fighting. */
public class RedRiderModel extends EntityModel<LivingEntityRenderState> {
    public RedRiderModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition horse = root.addOrReplaceChild("horse",
                CubeListBuilder.create()
                        .texOffs(0, 36).addBox(-5.5F, 0F, -14F, 11F, 12F, 11F)
                        .texOffs(58, 36).addBox(-5F, 1F, -4F, 10F, 11F, 11F)
                        .texOffs(100, 36).addBox(-5.5F, 0F, 6F, 11F, 11F, 10F)
                        .texOffs(142, 36).addBox(-4.5F, 10F, -9F, 9F, 3F, 17F)
                        .texOffs(0, 105).addBox(-4F, -1.4F, 7F, 8F, 3F, 8F)
                        .texOffs(196, 78).addBox(-3.5F, 2F, -16F, 7F, 9F, 4F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition neck = horse.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(186, 0).addBox(-3F, -15F, -5F, 6F, 19F, 8F)
                        .texOffs(228, 59).addBox(-2.6F, -8F, -7F, 5F, 12F, 3F),
                PartPose.offsetAndRotation(0F, 4F, -12F, 0.66323F, 0F, 0F));
        neck.addOrReplaceChild("mane",
                CubeListBuilder.create()
                        .texOffs(44, 36).addBox(-1.5F, -3F, -2F, 3F, 19F, 4F)
                        .texOffs(0, 59).addBox(-1F, -1F, 1.6F, 2F, 16F, 3F),
                PartPose.offset(0F, -15F, 2.6F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 78).addBox(-3F, -4F, -6F, 6F, 7F, 8F)
                        .texOffs(0, 93).addBox(-2.5F, -3F, -12F, 5F, 5F, 7F)
                        .texOffs(54, 126).addBox(-2.6F, -2.6F, -14F, 5F, 4F, 3F)
                        .texOffs(70, 126).addBox(-1.5F, -6F, -5F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -13F, -1F, -0.069813F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(24, 93).addBox(-2F, 0F, -10F, 4F, 2F, 10F)
                        .texOffs(128, 116).addBox(-2.5F, -0.5F, -3F, 5F, 3F, 5F),
                PartPose.offset(0F, 2F, -3F));
        head.addOrReplaceChild("bridle",
                CubeListBuilder.create()
                        .texOffs(84, 126).addBox(-3.3F, -3.4F, -8.6F, 7F, 6F, 1F)
                        .texOffs(236, 105).addBox(-3.3F, -4.3F, -1F, 7F, 8F, 1F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(104, 134).addBox(-1F, -4F, -0.5F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(2F, -4F, 0F, -0.24435F, 0F, 0.24435F));
        PartDefinition foreLeft = horse.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(88, 59).addBox(-2F, -2F, -3F, 4F, 10F, 6F)
                        .texOffs(96, 105).addBox(-1.6F, 6F, -2F, 3F, 6F, 4F),
                PartPose.offset(3.6F, 7F, -10F));
        PartDefinition foreShinLeft = foreLeft.addOrReplaceChild("fore_shin_left",
                CubeListBuilder.create()
                        .texOffs(100, 126).addBox(-1.7F, -1.5F, -1.8F, 3F, 3F, 4F)
                        .texOffs(110, 105).addBox(-1.3F, 0F, -1.4F, 3F, 7F, 3F),
                PartPose.offset(0F, 10.5F, 0F));
        foreShinLeft.addOrReplaceChild("fore_hoof_left",
                CubeListBuilder.create()
                        .texOffs(114, 126).addBox(-1.8F, -2F, -1.4F, 4F, 3F, 4F)
                        .texOffs(130, 126).addBox(-2F, 0.5F, -2.6F, 4F, 2F, 5F),
                PartPose.offset(0F, 6.5F, 0F));
        PartDefinition hindLeft = horse.addOrReplaceChild("hind_left",
                CubeListBuilder.create()
                        .texOffs(194, 36).addBox(-2.4F, -3F, -4F, 5F, 11F, 9F)
                        .texOffs(122, 105).addBox(-1.8F, 6F, -2.4F, 4F, 5F, 5F),
                PartPose.offset(3.8F, 5F, 11F));
        PartDefinition hindShinLeft = hindLeft.addOrReplaceChild("hind_shin_left",
                CubeListBuilder.create()
                        .texOffs(148, 116).addBox(-1.8F, -2F, -2F, 4F, 4F, 4F)
                        .texOffs(52, 93).addBox(-1.4F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0F, 11F, 0F));
        hindShinLeft.addOrReplaceChild("hind_hoof_left",
                CubeListBuilder.create()
                        .texOffs(148, 126).addBox(-1.8F, -2F, -1.4F, 4F, 3F, 4F)
                        .texOffs(164, 126).addBox(-2F, 0.5F, -2.6F, 4F, 2F, 5F),
                PartPose.offset(0F, 8.5F, 0F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(110, 134).addBox(-1F, -4F, -0.5F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(-2F, -4F, 0F, -0.24435F, 0F, -0.24435F));
        PartDefinition foreRight = horse.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(108, 59).addBox(-2F, -2F, -3F, 4F, 10F, 6F)
                        .texOffs(140, 105).addBox(-1.6F, 6F, -2F, 3F, 6F, 4F),
                PartPose.offset(-3.6F, 7F, -10F));
        PartDefinition foreShinRight = foreRight.addOrReplaceChild("fore_shin_right",
                CubeListBuilder.create()
                        .texOffs(182, 126).addBox(-1.7F, -1.5F, -1.8F, 3F, 3F, 4F)
                        .texOffs(154, 105).addBox(-1.3F, 0F, -1.4F, 3F, 7F, 3F),
                PartPose.offset(0F, 10.5F, 0F));
        foreShinRight.addOrReplaceChild("fore_hoof_right",
                CubeListBuilder.create()
                        .texOffs(196, 126).addBox(-1.8F, -2F, -1.4F, 4F, 3F, 4F)
                        .texOffs(212, 126).addBox(-2F, 0.5F, -2.6F, 4F, 2F, 5F),
                PartPose.offset(0F, 6.5F, 0F));
        PartDefinition hindRight = horse.addOrReplaceChild("hind_right",
                CubeListBuilder.create()
                        .texOffs(222, 36).addBox(-2.4F, -3F, -4F, 5F, 11F, 9F)
                        .texOffs(166, 105).addBox(-1.8F, 6F, -2.4F, 4F, 5F, 5F),
                PartPose.offset(-3.8F, 5F, 11F));
        PartDefinition hindShinRight = hindRight.addOrReplaceChild("hind_shin_right",
                CubeListBuilder.create()
                        .texOffs(164, 116).addBox(-1.8F, -2F, -2F, 4F, 4F, 4F)
                        .texOffs(64, 93).addBox(-1.4F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0F, 11F, 0F));
        hindShinRight.addOrReplaceChild("hind_hoof_right",
                CubeListBuilder.create()
                        .texOffs(230, 126).addBox(-1.8F, -2F, -1.4F, 4F, 3F, 4F)
                        .texOffs(0, 134).addBox(-2F, 0.5F, -2.6F, 4F, 2F, 5F),
                PartPose.offset(0F, 8.5F, 0F));
        PartDefinition tail = horse.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(76, 93).addBox(-1.5F, -1F, -1F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 1F, 16F, 0.41888F, 0F, 0F));
        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(42, 59).addBox(-2F, 0F, -1.5F, 4F, 13F, 4F),
                PartPose.offsetAndRotation(0F, 7F, 0F, -0.17453F, 0F, 0F));
        head.addOrReplaceChild("chamfron",
                CubeListBuilder.create()
                        .texOffs(218, 78).addBox(-3.4F, -0.6F, -11F, 7F, 2F, 11F)
                        .texOffs(120, 78).addBox(-1F, -1.6F, -11F, 2F, 2F, 12F)
                        .texOffs(250, 36).addBox(-0.7F, -7F, -5.5F, 1F, 6F, 1F),
                PartPose.offset(0F, -4F, -2F));
        neck.addOrReplaceChild("crinet_0",
                CubeListBuilder.create()
                        .texOffs(184, 105).addBox(-3.6F, -2.4F, -3.5F, 7F, 4F, 6F),
                PartPose.offsetAndRotation(0F, -12F, 1F, -0.24435F, 0F, 0F));
        neck.addOrReplaceChild("crinet_1",
                CubeListBuilder.create()
                        .texOffs(210, 105).addBox(-3.6F, -2.4F, -3.5F, 7F, 4F, 6F),
                PartPose.offsetAndRotation(0F, -7.4F, 1F, -0.24435F, 0F, 0F));
        neck.addOrReplaceChild("crinet_2",
                CubeListBuilder.create()
                        .texOffs(0, 116).addBox(-3.6F, -2.4F, -3.5F, 7F, 4F, 6F),
                PartPose.offsetAndRotation(0F, -2.8F, 1F, -0.24435F, 0F, 0F));
        neck.addOrReplaceChild("crinet_3",
                CubeListBuilder.create()
                        .texOffs(26, 116).addBox(-3.6F, -2.4F, -3.5F, 7F, 4F, 6F),
                PartPose.offsetAndRotation(0F, 1.8F, 1F, -0.24435F, 0F, 0F));
        horse.addOrReplaceChild("peytral",
                CubeListBuilder.create()
                        .texOffs(88, 93).addBox(-6.4F, 0F, -2.6F, 13F, 7F, 5F)
                        .texOffs(42, 134).addBox(-1.6F, 1F, -3.4F, 3F, 5F, 1F),
                PartPose.offset(0F, 3F, -14F));
        horse.addOrReplaceChild("cloth_left",
                CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-0.4F, 0F, -5F, 1F, 15F, 15F),
                PartPose.offset(5.6F, 0F, 7F));
        horse.addOrReplaceChild("cloth_right",
                CubeListBuilder.create()
                        .texOffs(106, 0).addBox(-0.6F, 0F, -5F, 1F, 15F, 15F),
                PartPose.offset(-5.6F, 0F, 7F));
        horse.addOrReplaceChild("cloth_back",
                CubeListBuilder.create()
                        .texOffs(128, 59).addBox(-6F, -0.8F, -5F, 12F, 1F, 15F)
                        .texOffs(124, 93).addBox(-6F, -0.8F, 9.6F, 12F, 11F, 1F),
                PartPose.offset(0F, -1F, 7F));
        PartDefinition rider = horse.addOrReplaceChild("rider",
                CubeListBuilder.create()
                        .texOffs(226, 93).addBox(-4F, -4F, -3F, 8F, 5F, 6F)
                        .texOffs(18, 134).addBox(-5F, -2.4F, 2.4F, 10F, 5F, 2F)
                        .texOffs(116, 134).addBox(-4.6F, -2F, -4.6F, 9F, 3F, 2F),
                PartPose.offset(0F, -1F, -1F));
        PartDefinition chest = rider.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(10, 59).addBox(-5F, -12F, -3F, 10F, 12F, 6F)
                        .texOffs(180, 116).addBox(-4F, -10F, -4F, 8F, 6F, 2F)
                        .texOffs(52, 116).addBox(-4.4F, -3F, -3.4F, 9F, 3F, 7F)
                        .texOffs(50, 134).addBox(-1F, -9F, -4.5F, 2F, 5F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition helm = chest.addOrReplaceChild("helm",
                CubeListBuilder.create()
                        .texOffs(58, 59).addBox(-3.5F, -9F, -4F, 7F, 9F, 8F)
                        .texOffs(32, 105).addBox(-1F, -9.6F, -5F, 2F, 9F, 2F)
                        .texOffs(40, 105).addBox(-4F, -2F, -4.4F, 8F, 2F, 9F),
                PartPose.offset(0F, -12F, 0F));
        helm.addOrReplaceChild("plume",
                CubeListBuilder.create()
                        .texOffs(148, 78).addBox(-1F, -4F, -4F, 2F, 5F, 9F)
                        .texOffs(244, 59).addBox(-0.9F, -3F, 4F, 2F, 12F, 3F),
                PartPose.offsetAndRotation(0F, -9F, 1F, 0.10472F, 0F, 0F));
        PartDefinition cloak = chest.addOrReplaceChild("cloak",
                CubeListBuilder.create()
                        .texOffs(170, 78).addBox(-6F, 0F, 0F, 12F, 13F, 1F),
                PartPose.offsetAndRotation(0F, -11F, 3F, 0.24435F, 0F, 0F));
        cloak.addOrReplaceChild("cloak_low",
                CubeListBuilder.create()
                        .texOffs(28, 78).addBox(-6.5F, 0F, -0.5F, 13F, 14F, 1F),
                PartPose.offsetAndRotation(0F, 13F, 0.5F, 0.20944F, 0F, 0F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(56, 78).addBox(-2F, -2F, -2F, 4F, 11F, 4F)
                        .texOffs(150, 93).addBox(-2.2F, -3.2F, -2.8F, 5F, 6F, 6F)
                        .texOffs(56, 134).addBox(-2.6F, -4F, -2F, 5F, 2F, 4F),
                PartPose.offset(6.5F, -10F, 0F));
        PartDefinition lowLeft = armLeft.addOrReplaceChild("low_left",
                CubeListBuilder.create()
                        .texOffs(172, 93).addBox(-1.8F, -0.5F, -1.8F, 4F, 8F, 4F)
                        .texOffs(200, 116).addBox(-2.4F, -1.5F, -2.4F, 5F, 3F, 5F),
                PartPose.offset(0F, 9F, 0F));
        lowLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(220, 116).addBox(-2F, -1F, -2F, 4F, 4F, 4F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition thighLeft = rider.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(182, 59).addBox(-2F, -1F, -2F, 4F, 11F, 5F),
                PartPose.offsetAndRotation(3.6F, -1F, -1F, -1.0123F, 0F, -0.5236F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(72, 78).addBox(-2F, -1F, -2F, 4F, 11F, 4F)
                        .texOffs(236, 116).addBox(-2.4F, -2F, -2.6F, 5F, 4F, 4F),
                PartPose.offsetAndRotation(0F, 10F, 0F, 1.0821F, 0F, 0.31416F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(84, 116).addBox(-2F, -0.5F, -5F, 4F, 3F, 7F)
                        .texOffs(138, 134).addBox(-2.6F, 2F, -2F, 5F, 1F, 2F),
                PartPose.offset(0F, 10F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(88, 78).addBox(-2F, -2F, -2F, 4F, 11F, 4F)
                        .texOffs(188, 93).addBox(-2.8F, -3.2F, -2.8F, 5F, 6F, 6F)
                        .texOffs(74, 134).addBox(-2.4F, -4F, -2F, 5F, 2F, 4F),
                PartPose.offset(-6.5F, -10F, 0F));
        PartDefinition lowRight = armRight.addOrReplaceChild("low_right",
                CubeListBuilder.create()
                        .texOffs(210, 93).addBox(-1.8F, -0.5F, -1.8F, 4F, 8F, 4F)
                        .texOffs(0, 126).addBox(-2.4F, -1.5F, -2.4F, 5F, 3F, 5F),
                PartPose.offset(0F, 9F, 0F));
        PartDefinition handRight = lowRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(20, 126).addBox(-2F, -1F, -2F, 4F, 4F, 4F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition thighRight = rider.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(200, 59).addBox(-2F, -1F, -2F, 4F, 11F, 5F),
                PartPose.offsetAndRotation(-3.6F, -1F, -1F, -1.0123F, 0F, 0.5236F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(104, 78).addBox(-2F, -1F, -2F, 4F, 11F, 4F)
                        .texOffs(36, 126).addBox(-2.4F, -2F, -2.6F, 5F, 4F, 4F),
                PartPose.offsetAndRotation(0F, 10F, 0F, 1.0821F, 0F, -0.31416F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(106, 116).addBox(-2F, -0.5F, -5F, 4F, 3F, 7F)
                        .texOffs(152, 134).addBox(-2.6F, 2F, -2F, 5F, 1F, 2F),
                PartPose.offset(0F, 10F, 0F));
        handRight.addOrReplaceChild("sword",
                CubeListBuilder.create()
                        .texOffs(74, 105).addBox(-1F, -1F, -1.6F, 2F, 2F, 9F)
                        .texOffs(92, 134).addBox(-1.6F, -1.6F, 7F, 3F, 3F, 3F)
                        .texOffs(218, 59).addBox(-1.4F, -7F, -3.6F, 3F, 14F, 2F)
                        .texOffs(138, 0).addBox(-0.6F, -3F, -26F, 1F, 6F, 23F)
                        .texOffs(214, 0).addBox(-0.6F, -2.6F, -46F, 1F, 5F, 20F)
                        .texOffs(246, 126).addBox(-0.6F, -1.6F, -50F, 1F, 3F, 4F)
                        .texOffs(0, 0).addBox(-0.8F, -0.6F, -38F, 2F, 1F, 35F),
                PartPose.offset(0F, 1F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
