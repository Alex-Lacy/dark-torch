// Written by tools/sculpt.py from tools/creatures/moon_man.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** He gathered sticks upon the sabbath day. */
public class MoonManModel extends EntityModel<LivingEntityRenderState> {
    public MoonManModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition frame = root.addOrReplaceChild("frame",
                CubeListBuilder.create(),
                PartPose.offset(0F, -20F, 0F));
        PartDefinition chest = frame.addOrReplaceChild("chest",
                CubeListBuilder.create(),
                PartPose.offset(0F, -4F, 0F));
        PartDefinition back = frame.addOrReplaceChild("back",
                CubeListBuilder.create()
                        .texOffs(264, 89).addBox(-9F, -5F, -6F, 18F, 9F, 12F)
                        .texOffs(418, 116).addBox(-9.6F, -4F, -6.6F, 19F, 2F, 13F)
                        .texOffs(132, 151).addBox(4F, -3F, -7.4F, 3F, 8F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition trunk = back.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(62, 89).addBox(-8.6F, -14F, -6F, 17F, 14F, 12F)
                        .texOffs(252, 0).addBox(-10.4F, -30F, -7F, 21F, 17F, 14F)
                        .texOffs(132, 89).addBox(10.2F, -29F, -5.6F, 1F, 11F, 11F)
                        .texOffs(156, 89).addBox(-11.2F, -29F, -5.6F, 1F, 11F, 11F)
                        .texOffs(438, 136).addBox(-4.6F, -31F, -4.6F, 9F, 1F, 9F)
                        .texOffs(120, 89).addBox(-7.4F, -29F, -7.8F, 2F, 25F, 1F)
                        .texOffs(126, 89).addBox(5F, -29F, -7.8F, 2F, 25F, 1F),
                PartPose.offset(0F, -4F, 0F));
        back.addOrReplaceChild("skirt",
                CubeListBuilder.create()
                        .texOffs(386, 0).addBox(-9.8F, 0F, -7F, 20F, 13F, 14F),
                PartPose.offset(0F, 3F, 0F));
        PartDefinition thighLeft = back.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(322, 0).addBox(-4F, 0F, -4F, 8F, 22F, 8F),
                PartPose.offset(5F, 2F, 0F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(332, 116).addBox(-3.4F, -1F, -3.4F, 7F, 9F, 7F)
                        .texOffs(180, 89).addBox(-2.8F, 3F, -2.8F, 6F, 16F, 6F)
                        .texOffs(248, 136).addBox(-3.2F, 9F, -3.2F, 6F, 7F, 6F),
                PartPose.offset(0F, 20F, 0F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(162, 116).addBox(-3.6F, -2F, -7F, 7F, 6F, 11F)
                        .texOffs(474, 161).addBox(-3F, 0F, -9F, 6F, 4F, 3F),
                PartPose.offset(0F, 18F, 0F));
        PartDefinition thighRight = back.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(354, 0).addBox(-4F, 0F, -4F, 8F, 22F, 8F),
                PartPose.offset(-5F, 2F, 0F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(360, 116).addBox(-3.4F, -1F, -3.4F, 7F, 9F, 7F)
                        .texOffs(204, 89).addBox(-2.8F, 3F, -2.8F, 6F, 16F, 6F)
                        .texOffs(272, 136).addBox(-3.2F, 9F, -3.2F, 6F, 7F, 6F),
                PartPose.offset(0F, 20F, 0F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(198, 116).addBox(-3.6F, -2F, -7F, 7F, 6F, 11F)
                        .texOffs(492, 161).addBox(-3F, 0F, -9F, 6F, 4F, 3F),
                PartPose.offset(0F, 18F, 0F));
        PartDefinition bundle = trunk.addOrReplaceChild("bundle",
                CubeListBuilder.create()
                        .texOffs(166, 0).addBox(-15F, -11F, 1F, 30F, 20F, 13F)
                        .texOffs(94, 0).addBox(-9F, -13F, -0.4F, 2F, 25F, 16F)
                        .texOffs(130, 0).addBox(7F, -13F, -0.4F, 2F, 25F, 16F),
                PartPose.offset(0F, -20F, 7F));
        bundle.addOrReplaceChild("bush_0",
                CubeListBuilder.create()
                        .texOffs(208, 151).addBox(-23F, -14F, 1F, 46F, 5F, 3F)
                        .texOffs(42, 169).addBox(-20F, -5F, 7F, 41F, 3F, 3F)
                        .texOffs(306, 151).addBox(-22F, 3F, 2F, 44F, 5F, 3F)
                        .texOffs(130, 169).addBox(-18F, 8F, 8F, 38F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.069813F, 0.12217F));
        bundle.addOrReplaceChild("bush_1",
                CubeListBuilder.create()
                        .texOffs(400, 151).addBox(-24F, -10F, 9F, 45F, 5F, 3F)
                        .texOffs(212, 169).addBox(-19F, -1F, 0F, 40F, 3F, 3F)
                        .texOffs(0, 161).addBox(-22F, 6F, 11F, 43F, 5F, 3F)
                        .texOffs(298, 169).addBox(-18F, -17F, 5F, 38F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.10472F, -0.15708F));
        bundle.addOrReplaceChild("bush_2",
                CubeListBuilder.create()
                        .texOffs(92, 161).addBox(-21F, -7F, 2F, 44F, 5F, 3F)
                        .texOffs(380, 169).addBox(-24F, 2F, 10F, 47F, 3F, 3F)
                        .texOffs(186, 161).addBox(-19F, -15F, 10F, 39F, 5F, 3F)
                        .texOffs(0, 176).addBox(-17F, 10F, 3F, 36F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.15708F, -0.05236F));
        bundle.addOrReplaceChild("bush_3",
                CubeListBuilder.create()
                        .texOffs(270, 161).addBox(-22F, -3F, 12F, 43F, 5F, 3F)
                        .texOffs(78, 176).addBox(-18F, -12F, 4F, 40F, 3F, 3F)
                        .texOffs(362, 161).addBox(-23F, 9F, 6F, 45F, 5F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.069813F, 0.22689F));
        PartDefinition lanternArm = chest.addOrReplaceChild("lantern_arm",
                CubeListBuilder.create()
                        .texOffs(324, 89).addBox(-3.4F, -4.6F, -5F, 8F, 11F, 10F)
                        .texOffs(486, 89).addBox(-4F, -4F, -5F, 1F, 10F, 10F)
                        .texOffs(360, 89).addBox(-3F, 5F, -3.6F, 7F, 14F, 7F),
                PartPose.offset(14.4F, -25F, 0F));
        PartDefinition lanternFore = lanternArm.addOrReplaceChild("lantern_fore",
                CubeListBuilder.create()
                        .texOffs(234, 116).addBox(-3.8F, -2F, -4F, 8F, 9F, 8F)
                        .texOffs(22, 116).addBox(-2.4F, 4F, -2.5F, 5F, 14F, 5F),
                PartPose.offset(0F, 18F, 0F));
        PartDefinition lanternHand = lanternFore.addOrReplaceChild("lantern_hand",
                CubeListBuilder.create()
                        .texOffs(474, 136).addBox(-2.2F, 0F, -3F, 4F, 4F, 6F)
                        .texOffs(0, 151).addBox(-1.8F, 3.4F, -3F, 4F, 4F, 6F)
                        .texOffs(0, 169).addBox(-3F, 1F, -4.6F, 2F, 5F, 2F),
                PartPose.offset(0F, 17F, 0F));
        PartDefinition forkArm = chest.addOrReplaceChild("fork_arm",
                CubeListBuilder.create()
                        .texOffs(388, 89).addBox(-4.6F, -4.6F, -5F, 8F, 11F, 10F)
                        .texOffs(0, 116).addBox(3F, -4F, -5F, 1F, 10F, 10F)
                        .texOffs(424, 89).addBox(-3F, 5F, -3.6F, 6F, 14F, 7F),
                PartPose.offset(-14.4F, -25F, 0F));
        PartDefinition forkFore = forkArm.addOrReplaceChild("fork_fore",
                CubeListBuilder.create()
                        .texOffs(266, 116).addBox(-3.8F, -2F, -4F, 8F, 9F, 8F)
                        .texOffs(42, 116).addBox(-2.4F, 4F, -2.5F, 5F, 14F, 5F),
                PartPose.offset(0F, 18F, 0F));
        PartDefinition forkHand = forkFore.addOrReplaceChild("fork_hand",
                CubeListBuilder.create()
                        .texOffs(20, 151).addBox(-2.2F, 0F, -3F, 4F, 4F, 6F)
                        .texOffs(40, 151).addBox(-1.8F, 3.4F, -3F, 4F, 4F, 6F)
                        .texOffs(8, 169).addBox(1F, 1F, -4.6F, 2F, 5F, 2F),
                PartPose.offset(0F, 17F, 0F));
        lanternHand.addOrReplaceChild("chain",
                CubeListBuilder.create()
                        .texOffs(296, 136).addBox(-0.6F, 0F, -0.6F, 1F, 12F, 1F),
                PartPose.offset(0F, 5F, 0F));
        lanternHand.addOrReplaceChild("lantern",
                CubeListBuilder.create()
                        .texOffs(228, 89).addBox(-4.6F, 1F, -4.6F, 9F, 13F, 9F)
                        .texOffs(0, 136).addBox(-6.6F, -1F, -6.6F, 13F, 2F, 13F)
                        .texOffs(140, 151).addBox(-3.6F, -3.4F, -3.6F, 7F, 2F, 7F)
                        .texOffs(52, 136).addBox(-6.6F, 14F, -6.6F, 13F, 2F, 13F)
                        .texOffs(508, 89).addBox(-6F, 1F, -6F, 1F, 13F, 1F)
                        .texOffs(500, 116).addBox(-6F, 1F, 4.6F, 1F, 13F, 1F)
                        .texOffs(504, 116).addBox(4.6F, 1F, -6F, 1F, 13F, 1F)
                        .texOffs(508, 116).addBox(4.6F, 1F, 4.6F, 1F, 13F, 1F),
                PartPose.offset(0F, 17F, 0F));
        lanternHand.addOrReplaceChild("twig",
                CubeListBuilder.create()
                        .texOffs(8, 0).addBox(-1.5F, -1.5F, -24F, 3F, 3F, 40F)
                        .texOffs(0, 89).addBox(-2.5F, -0.5F, -18F, 5F, 1F, 26F),
                PartPose.offset(0F, 5F, 0F));
        forkHand.addOrReplaceChild("hook",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.2F, -46F, -1.2F, 2F, 87F, 2F)
                        .texOffs(496, 151).addBox(-1.6F, -48F, -1.6F, 3F, 5F, 3F)
                        .texOffs(300, 136).addBox(-0.9F, -58F, -1F, 2F, 11F, 2F)
                        .texOffs(380, 136).addBox(-0.9F, -58F, -10F, 2F, 2F, 9F)
                        .texOffs(168, 151).addBox(-0.9F, -57F, -11.6F, 2F, 7F, 2F)
                        .texOffs(502, 169).addBox(-0.9F, -51F, -10.4F, 2F, 2F, 3F)
                        .texOffs(16, 169).addBox(-0.9F, -54F, 1F, 2F, 2F, 5F)
                        .texOffs(30, 169).addBox(-1.7F, 38F, -1.7F, 3F, 4F, 3F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition skull = chest.addOrReplaceChild("skull",
                CubeListBuilder.create()
                        .texOffs(146, 136).addBox(-3.8F, -5F, -3.8F, 8F, 6F, 8F)
                        .texOffs(60, 151).addBox(-4.4F, 0.4F, -4.4F, 9F, 1F, 9F),
                PartPose.offset(0F, -30F, -2F));
        PartDefinition face = skull.addOrReplaceChild("face",
                CubeListBuilder.create()
                        .texOffs(454, 0).addBox(-7F, -16F, -8F, 14F, 13F, 14F)
                        .texOffs(104, 136).addBox(-5.6F, -4F, -9F, 11F, 5F, 10F)
                        .texOffs(402, 136).addBox(-1.6F, -11F, -13F, 3F, 6F, 5F)
                        .texOffs(480, 169).addBox(-1.2F, -12.4F, -10.4F, 2F, 3F, 3F)
                        .texOffs(200, 176).addBox(-7.4F, -13.4F, -9.2F, 15F, 2F, 3F)
                        .texOffs(62, 116).addBox(-7.8F, -12F, 2F, 16F, 13F, 5F)
                        .texOffs(176, 151).addBox(-8.4F, -10F, -2F, 2F, 5F, 4F)
                        .texOffs(188, 151).addBox(6.8F, -10F, -2F, 2F, 5F, 4F)
                        .texOffs(104, 116).addBox(-7.6F, -18F, -7F, 15F, 4F, 14F)
                        .texOffs(178, 136).addBox(-6F, -20.6F, -4F, 12F, 3F, 11F),
                PartPose.offset(0F, -4F, -1F));
        face.addOrReplaceChild("beard",
                CubeListBuilder.create()
                        .texOffs(354, 136).addBox(-5F, -1F, -2.6F, 10F, 9F, 3F),
                PartPose.offset(0F, 0F, -7F));
        skull.addOrReplaceChild("whistle",
                CubeListBuilder.create()
                        .texOffs(200, 151).addBox(-3.6F, 0F, -0.6F, 1F, 8F, 1F)
                        .texOffs(204, 151).addBox(2.6F, 0F, -0.6F, 1F, 8F, 1F)
                        .texOffs(236, 176).addBox(-3F, 7F, -1.6F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 1F, -5F, 0.10472F, 0F, 0F));
        PartDefinition dog = root.addOrReplaceChild("dog",
                CubeListBuilder.create()
                        .texOffs(450, 89).addBox(-3F, -5F, -9F, 6F, 9F, 12F)
                        .texOffs(388, 116).addBox(-2.4F, -4F, 2F, 5F, 6F, 10F)
                        .texOffs(308, 136).addBox(-2.7F, -4.4F, 10F, 5F, 7F, 6F),
                PartPose.offset(-37F, 7F, -9F));
        PartDefinition dogNeck = dog.addOrReplaceChild("dog_neck",
                CubeListBuilder.create()
                        .texOffs(482, 116).addBox(-2F, -8F, -2.4F, 4F, 10F, 5F),
                PartPose.offsetAndRotation(0F, -3F, -8F, 0.59341F, 0F, 0F));
        PartDefinition dogHead = dogNeck.addOrReplaceChild("dog_head",
                CubeListBuilder.create()
                        .texOffs(418, 136).addBox(-2.2F, -4F, -4F, 4F, 5F, 6F)
                        .texOffs(96, 151).addBox(-1.4F, -2F, -11F, 3F, 3F, 7F)
                        .texOffs(252, 176).addBox(-1F, -2.4F, -11.8F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -7F, -0.6F, -0.45379F, 0F, 0F));
        dog.addOrReplaceChild("dog_tail",
                CubeListBuilder.create()
                        .texOffs(298, 116).addBox(-0.8F, -0.6F, 0F, 2F, 2F, 15F),
                PartPose.offsetAndRotation(0F, -3F, 15F, -0.90757F, 0F, 0F));
        dogHead.addOrReplaceChild("dog_ear_left",
                CubeListBuilder.create()
                        .texOffs(458, 161).addBox(-0.6F, -0.4F, -1.4F, 1F, 5F, 3F),
                PartPose.offsetAndRotation(1.8F, -3.6F, 0F, 0.17453F, 0F, -0.20944F));
        PartDefinition dogForeLeft = dog.addOrReplaceChild("dog_fore_left",
                CubeListBuilder.create()
                        .texOffs(330, 136).addBox(-1.2F, -2F, -1.7F, 2F, 9F, 4F),
                PartPose.offset(1.9F, 2F, -7F));
        dogForeLeft.addOrReplaceChild("dog_fore_shin_left",
                CubeListBuilder.create()
                        .texOffs(494, 136).addBox(-1F, -0.6F, -1F, 2F, 8F, 2F)
                        .texOffs(490, 169).addBox(-1.2F, 6F, -2.4F, 2F, 2F, 4F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition dogHindLeft = dog.addOrReplaceChild("dog_hind_left",
                CubeListBuilder.create()
                        .texOffs(224, 136).addBox(-1.2F, -2F, -1.7F, 2F, 10F, 4F),
                PartPose.offset(1.9F, 2F, 13F));
        dogHindLeft.addOrReplaceChild("dog_hind_shin_left",
                CubeListBuilder.create()
                        .texOffs(502, 136).addBox(-1F, -0.6F, -1F, 2F, 8F, 2F)
                        .texOffs(164, 176).addBox(-1.2F, 6F, -2.4F, 2F, 2F, 4F),
                PartPose.offset(0F, 7F, 0F));
        dogHead.addOrReplaceChild("dog_ear_right",
                CubeListBuilder.create()
                        .texOffs(466, 161).addBox(-0.6F, -0.4F, -1.4F, 1F, 5F, 3F),
                PartPose.offsetAndRotation(-1.8F, -3.6F, 0F, 0.17453F, 0F, 0.20944F));
        PartDefinition dogForeRight = dog.addOrReplaceChild("dog_fore_right",
                CubeListBuilder.create()
                        .texOffs(342, 136).addBox(-1.2F, -2F, -1.7F, 2F, 9F, 4F),
                PartPose.offset(-1.9F, 2F, -7F));
        dogForeRight.addOrReplaceChild("dog_fore_shin_right",
                CubeListBuilder.create()
                        .texOffs(116, 151).addBox(-1F, -0.6F, -1F, 2F, 8F, 2F)
                        .texOffs(176, 176).addBox(-1.2F, 6F, -2.4F, 2F, 2F, 4F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition dogHindRight = dog.addOrReplaceChild("dog_hind_right",
                CubeListBuilder.create()
                        .texOffs(236, 136).addBox(-1.2F, -2F, -1.7F, 2F, 10F, 4F),
                PartPose.offset(-1.9F, 2F, 13F));
        dogHindRight.addOrReplaceChild("dog_hind_shin_right",
                CubeListBuilder.create()
                        .texOffs(124, 151).addBox(-1F, -0.6F, -1F, 2F, 8F, 2F)
                        .texOffs(188, 176).addBox(-1.2F, 6F, -2.4F, 2F, 2F, 4F),
                PartPose.offset(0F, 7F, 0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
