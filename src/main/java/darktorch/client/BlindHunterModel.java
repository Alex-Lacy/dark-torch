// Written by tools/sculpt.py from tools/creatures/eels.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Seventy blocks of eel with no eyes, that listens for what falls in. */
public class BlindHunterModel extends EntityModel<LivingEntityRenderState> {
    public BlindHunterModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition middle = body.addOrReplaceChild("middle",
                CubeListBuilder.create()
                        .texOffs(178, 0).addBox(-10F, -16F, -20F, 20F, 32F, 40F)
                        .texOffs(446, 78).addBox(-16F, -10F, -20F, 32F, 20F, 40F)
                        .texOffs(0, 146).addBox(-1F, -38F, -18F, 1F, 23F, 36F)
                        .texOffs(982, 78).addBox(-1.5F, -41.6F, -16F, 2F, 26F, 2F)
                        .texOffs(990, 78).addBox(-1.5F, -41.6F, -3.2F, 2F, 26F, 2F)
                        .texOffs(998, 78).addBox(-1.5F, -41.6F, 9.6F, 2F, 26F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition front1 = middle.addOrReplaceChild("front_1",
                CubeListBuilder.create()
                        .texOffs(298, 0).addBox(-9F, -15F, -41F, 18F, 30F, 42F)
                        .texOffs(590, 78).addBox(-15F, -9F, -41F, 30F, 18F, 42F)
                        .texOffs(372, 78).addBox(-1F, -39.2F, -38F, 1F, 25F, 36F)
                        .texOffs(998, 0).addBox(-1.5F, -43.2F, -36F, 2F, 28F, 2F)
                        .texOffs(1006, 0).addBox(-1.5F, -43.2F, -23.2F, 2F, 28F, 2F)
                        .texOffs(1014, 0).addBox(-1.5F, -43.2F, -10.4F, 2F, 28F, 2F),
                PartPose.offset(0F, 0F, -20F));
        PartDefinition front2 = front1.addOrReplaceChild("front_2",
                CubeListBuilder.create()
                        .texOffs(538, 0).addBox(-8F, -14F, -41F, 16F, 28F, 42F)
                        .texOffs(148, 146).addBox(-14F, -8F, -41F, 28F, 16F, 42F)
                        .texOffs(74, 146).addBox(-1F, -36.4F, -38F, 1F, 23F, 36F)
                        .texOffs(1006, 78).addBox(-1.5F, -40F, -36F, 2F, 26F, 2F)
                        .texOffs(1014, 78).addBox(-1.5F, -40F, -23.2F, 2F, 26F, 2F)
                        .texOffs(988, 146).addBox(-1.5F, -40F, -10.4F, 2F, 26F, 2F),
                PartPose.offset(0F, 0F, -40F));
        PartDefinition front3 = front2.addOrReplaceChild("front_3",
                CubeListBuilder.create()
                        .texOffs(654, 0).addBox(-8F, -14F, -41F, 16F, 28F, 42F)
                        .texOffs(288, 146).addBox(-14F, -8F, -41F, 28F, 16F, 42F)
                        .texOffs(568, 146).addBox(-1F, -32.6F, -38F, 1F, 20F, 36F)
                        .texOffs(996, 146).addBox(-1.5F, -35.8F, -36F, 2F, 22F, 2F)
                        .texOffs(1004, 146).addBox(-1.5F, -35.8F, -23.2F, 2F, 22F, 2F)
                        .texOffs(1012, 146).addBox(-1.5F, -35.8F, -10.4F, 2F, 22F, 2F),
                PartPose.offset(0F, 0F, -40F));
        PartDefinition front4 = front3.addOrReplaceChild("front_4",
                CubeListBuilder.create()
                        .texOffs(886, 0).addBox(-7F, -13F, -41F, 14F, 26F, 42F)
                        .texOffs(642, 146).addBox(-13F, -7F, -41F, 26F, 14F, 42F)
                        .texOffs(232, 205).addBox(-1F, -29.8F, -38F, 1F, 18F, 36F)
                        .texOffs(992, 261).addBox(-1.5F, -32.6F, -36F, 2F, 20F, 2F)
                        .texOffs(1000, 261).addBox(-1.5F, -32.6F, -23.2F, 2F, 20F, 2F)
                        .texOffs(1008, 261).addBox(-1.5F, -32.6F, -10.4F, 2F, 20F, 2F),
                PartPose.offset(0F, 0F, -40F));
        PartDefinition back1 = middle.addOrReplaceChild("back_1",
                CubeListBuilder.create()
                        .texOffs(54, 0).addBox(-10F, -16F, -1F, 20F, 32F, 42F)
                        .texOffs(224, 78).addBox(-16F, -10F, -1F, 32F, 20F, 42F)
                        .texOffs(778, 146).addBox(-1F, -34.6808F, 2F, 1F, 20F, 36F)
                        .texOffs(1002, 205).addBox(-1.5F, -37.8808F, 4F, 2F, 22F, 2F)
                        .texOffs(1010, 205).addBox(-1.5F, -37.8808F, 16.8F, 2F, 22F, 2F)
                        .texOffs(984, 261).addBox(-1.5F, -37.8808F, 29.6F, 2F, 22F, 2F),
                PartPose.offset(0F, 0F, 20F));
        PartDefinition back2 = back1.addOrReplaceChild("back_2",
                CubeListBuilder.create()
                        .texOffs(418, 0).addBox(-9F, -15F, -1F, 18F, 30F, 42F)
                        .texOffs(734, 78).addBox(-15F, -9F, -1F, 30F, 18F, 42F)
                        .texOffs(306, 205).addBox(-1F, -31.9628F, 2F, 1F, 18F, 36F)
                        .texOffs(1016, 261).addBox(-1.5F, -34.7628F, 4F, 2F, 20F, 2F)
                        .texOffs(320, 309).addBox(-1.5F, -34.7628F, 16.8F, 2F, 20F, 2F)
                        .texOffs(328, 309).addBox(-1.5F, -34.7628F, 29.6F, 2F, 20F, 2F),
                PartPose.offset(0F, 0F, 40F));
        PartDefinition back3 = back2.addOrReplaceChild("back_3",
                CubeListBuilder.create()
                        .texOffs(770, 0).addBox(-8F, -14F, -1F, 16F, 28F, 42F)
                        .texOffs(428, 146).addBox(-14F, -8F, -1F, 28F, 16F, 42F)
                        .texOffs(708, 205).addBox(-1F, -27.9335F, 2F, 1F, 15F, 36F)
                        .texOffs(336, 309).addBox(-1.5F, -30.3335F, 4F, 2F, 16F, 2F)
                        .texOffs(344, 309).addBox(-1.5F, -30.3335F, 16.8F, 2F, 16F, 2F)
                        .texOffs(352, 309).addBox(-1.5F, -30.3335F, 29.6F, 2F, 16F, 2F),
                PartPose.offset(0F, 0F, 40F));
        PartDefinition back4 = back3.addOrReplaceChild("back_4",
                CubeListBuilder.create()
                        .texOffs(0, 78).addBox(-7F, -13F, -1F, 14F, 26F, 42F)
                        .texOffs(852, 146).addBox(-13F, -7F, -1F, 26F, 14F, 42F)
                        .texOffs(878, 205).addBox(-1F, -24.6301F, 2F, 1F, 13F, 36F)
                        .texOffs(408, 309).addBox(-1.5F, -26.6301F, 4F, 2F, 14F, 2F)
                        .texOffs(416, 309).addBox(-1.5F, -26.6301F, 16.8F, 2F, 14F, 2F)
                        .texOffs(424, 309).addBox(-1.5F, -26.6301F, 29.6F, 2F, 14F, 2F),
                PartPose.offset(0F, 0F, 40F));
        PartDefinition back5 = back4.addOrReplaceChild("back_5",
                CubeListBuilder.create()
                        .texOffs(112, 78).addBox(-7F, -11F, -1F, 14F, 22F, 42F)
                        .texOffs(0, 205).addBox(-11F, -7F, -1F, 22F, 14F, 42F)
                        .texOffs(220, 261).addBox(-1F, -21.0754F, 2F, 1F, 11F, 36F)
                        .texOffs(492, 309).addBox(-1.5F, -22.6754F, 4F, 2F, 12F, 2F)
                        .texOffs(500, 309).addBox(-1.5F, -22.6754F, 16.8F, 2F, 12F, 2F)
                        .texOffs(508, 309).addBox(-1.5F, -22.6754F, 29.6F, 2F, 12F, 2F),
                PartPose.offset(0F, 0F, 40F));
        PartDefinition back6 = back5.addOrReplaceChild("back_6",
                CubeListBuilder.create()
                        .texOffs(878, 78).addBox(-5F, -9F, -1F, 10F, 18F, 42F)
                        .texOffs(380, 205).addBox(-9F, -5F, -1F, 18F, 10F, 42F)
                        .texOffs(294, 261).addBox(-1F, -16.2861F, 2F, 1F, 8F, 36F)
                        .texOffs(572, 309).addBox(-1.5F, -17.4861F, 4F, 2F, 8F, 2F)
                        .texOffs(580, 309).addBox(-1.5F, -17.4861F, 16.8F, 2F, 8F, 2F)
                        .texOffs(588, 309).addBox(-1.5F, -17.4861F, 29.6F, 2F, 8F, 2F),
                PartPose.offset(0F, 0F, 40F));
        PartDefinition back7 = back6.addOrReplaceChild("back_7",
                CubeListBuilder.create()
                        .texOffs(128, 205).addBox(-5F, -7F, -1F, 10F, 14F, 42F)
                        .texOffs(500, 205).addBox(-7F, -5F, -1F, 14F, 10F, 42F)
                        .texOffs(368, 261).addBox(-1F, -12.2746F, 2F, 1F, 6F, 36F)
                        .texOffs(644, 309).addBox(-1.5F, -13.0746F, 4F, 2F, 6F, 2F)
                        .texOffs(652, 309).addBox(-1.5F, -13.0746F, 16.8F, 2F, 6F, 2F)
                        .texOffs(660, 309).addBox(-1.5F, -13.0746F, 29.6F, 2F, 6F, 2F),
                PartPose.offset(0F, 0F, 40F));
        PartDefinition back8 = back7.addOrReplaceChild("back_8",
                CubeListBuilder.create()
                        .texOffs(612, 205).addBox(-3F, -5F, -1F, 6F, 10F, 42F)
                        .texOffs(0, 261).addBox(-5F, -3F, -1F, 10F, 6F, 42F)
                        .texOffs(442, 261).addBox(-1F, -9.05104F, 2F, 1F, 5F, 36F)
                        .texOffs(668, 309).addBox(-1.5F, -9.77104F, 4F, 2F, 5F, 2F)
                        .texOffs(676, 309).addBox(-1.5F, -9.77104F, 16.8F, 2F, 5F, 2F)
                        .texOffs(684, 309).addBox(-1.5F, -9.77104F, 29.6F, 2F, 5F, 2F),
                PartPose.offset(0F, 0F, 40F));
        PartDefinition back9 = back8.addOrReplaceChild("back_9",
                CubeListBuilder.create()
                        .texOffs(782, 205).addBox(-3F, -4F, -1F, 6F, 8F, 42F)
                        .texOffs(516, 261).addBox(-1F, -7.84F, 2F, 1F, 5F, 36F)
                        .texOffs(692, 309).addBox(-1.5F, -8.56F, 4F, 2F, 5F, 2F)
                        .texOffs(700, 309).addBox(-1.5F, -8.56F, 16.8F, 2F, 5F, 2F)
                        .texOffs(708, 309).addBox(-1.5F, -8.56F, 29.6F, 2F, 5F, 2F),
                PartPose.offset(0F, 0F, 40F));
        PartDefinition head = front4.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(104, 261).addBox(-15F, -14F, -26F, 30F, 20F, 28F)
                        .texOffs(876, 261).addBox(-17F, -9F, -20F, 34F, 14F, 20F)
                        .texOffs(172, 309).addBox(-13F, -12F, -36F, 26F, 16F, 12F)
                        .texOffs(360, 309).addBox(-9F, -10F, -41F, 18F, 12F, 6F)
                        .texOffs(710, 261).addBox(-12F, 2F, -37F, 24F, 4F, 34F),
                PartPose.offset(0F, 0F, -40F));
        head.addOrReplaceChild("socket_left",
                CubeListBuilder.create()
                        .texOffs(248, 309).addBox(-2.5F, -6F, -7F, 5F, 11F, 13F)
                        .texOffs(432, 309).addBox(-3.2F, -4F, -5F, 6F, 7F, 9F),
                PartPose.offset(16F, -5F, -14F));
        PartDefinition frillLeft = head.addOrReplaceChild("frill_left",
                CubeListBuilder.create()
                        .texOffs(780, 309).addBox(-0.5F, -1F, -0.5F, 26F, 2F, 1F)
                        .texOffs(952, 205).addBox(0F, -18F, 0F, 24F, 36F, 1F),
                PartPose.offsetAndRotation(15F, -2F, 0F, 0F, -1.0821F, 0F));
        frillLeft.addOrReplaceChild("ray_a_left",
                CubeListBuilder.create()
                        .texOffs(888, 309).addBox(0F, -1F, -0.6F, 27F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.5236F));
        frillLeft.addOrReplaceChild("ray_b_left",
                CubeListBuilder.create()
                        .texOffs(944, 309).addBox(0F, -1F, -0.6F, 27F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        head.addOrReplaceChild("socket_right",
                CubeListBuilder.create()
                        .texOffs(284, 309).addBox(-2.5F, -6F, -7F, 5F, 11F, 13F)
                        .texOffs(462, 309).addBox(-3.2F, -4F, -5F, 6F, 7F, 9F),
                PartPose.offset(-16F, -5F, -14F));
        PartDefinition frillRight = head.addOrReplaceChild("frill_right",
                CubeListBuilder.create()
                        .texOffs(834, 309).addBox(-25.5F, -1F, -0.5F, 26F, 2F, 1F)
                        .texOffs(826, 261).addBox(-24F, -18F, 0F, 24F, 36F, 1F),
                PartPose.offsetAndRotation(-15F, -2F, 0F, 0F, 1.0821F, 0F));
        frillRight.addOrReplaceChild("ray_a_right",
                CubeListBuilder.create()
                        .texOffs(0, 343).addBox(-27F, -1F, -0.6F, 27F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        frillRight.addOrReplaceChild("ray_b_right",
                CubeListBuilder.create()
                        .texOffs(56, 343).addBox(-27F, -1F, -0.6F, 27F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.5236F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(590, 261).addBox(-14F, 0F, -30F, 28F, 8F, 32F)
                        .texOffs(516, 309).addBox(-10F, 0F, -36F, 20F, 6F, 8F)
                        .texOffs(0, 309).addBox(-12F, -1F, -33F, 24F, 2F, 32F),
                PartPose.offset(0F, 5F, -2F));
        head.addOrReplaceChild("tooth_0",
                CubeListBuilder.create()
                        .texOffs(716, 309).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(-11F, 4F, -31F, 0.13963F, 0F, 0F));
        jaw.addOrReplaceChild("fang_0",
                CubeListBuilder.create()
                        .texOffs(724, 309).addBox(-1F, -4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(-11F, 0F, -29F, -0.13963F, 0F, 0F));
        head.addOrReplaceChild("tooth_1",
                CubeListBuilder.create()
                        .texOffs(596, 309).addBox(-1F, 0F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(-7.4F, 4F, -35F, 0.13963F, 0F, 0F));
        jaw.addOrReplaceChild("fang_1",
                CubeListBuilder.create()
                        .texOffs(604, 309).addBox(-1F, -6F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(-7.4F, 0F, -33F, -0.13963F, 0F, 0F));
        head.addOrReplaceChild("tooth_2",
                CubeListBuilder.create()
                        .texOffs(732, 309).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(-3.8F, 4F, -35F, 0.13963F, 0F, 0F));
        jaw.addOrReplaceChild("fang_2",
                CubeListBuilder.create()
                        .texOffs(740, 309).addBox(-1F, -4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(-3.8F, 0F, -33F, -0.13963F, 0F, 0F));
        head.addOrReplaceChild("tooth_3",
                CubeListBuilder.create()
                        .texOffs(612, 309).addBox(-1F, 0F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(-0.2F, 4F, -35F, 0.13963F, 0F, 0F));
        jaw.addOrReplaceChild("fang_3",
                CubeListBuilder.create()
                        .texOffs(620, 309).addBox(-1F, -6F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(-0.2F, 0F, -33F, -0.13963F, 0F, 0F));
        head.addOrReplaceChild("tooth_4",
                CubeListBuilder.create()
                        .texOffs(748, 309).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(3.4F, 4F, -35F, 0.13963F, 0F, 0F));
        jaw.addOrReplaceChild("fang_4",
                CubeListBuilder.create()
                        .texOffs(756, 309).addBox(-1F, -4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(3.4F, 0F, -33F, -0.13963F, 0F, 0F));
        head.addOrReplaceChild("tooth_5",
                CubeListBuilder.create()
                        .texOffs(628, 309).addBox(-1F, 0F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(7F, 4F, -35F, 0.13963F, 0F, 0F));
        jaw.addOrReplaceChild("fang_5",
                CubeListBuilder.create()
                        .texOffs(636, 309).addBox(-1F, -6F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(7F, 0F, -33F, -0.13963F, 0F, 0F));
        head.addOrReplaceChild("tooth_6",
                CubeListBuilder.create()
                        .texOffs(764, 309).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(10.6F, 4F, -31F, 0.13963F, 0F, 0F));
        jaw.addOrReplaceChild("fang_6",
                CubeListBuilder.create()
                        .texOffs(772, 309).addBox(-1F, -4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(10.6F, 0F, -29F, -0.13963F, 0F, 0F));
        back9.addOrReplaceChild("fan",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.5F, -26F, 0F, 1F, 52F, 26F)
                        .texOffs(112, 309).addBox(-1F, -2F, -4F, 2F, 4F, 28F),
                PartPose.offset(0F, 0F, 40F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
}
