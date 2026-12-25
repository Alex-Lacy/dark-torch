// Written by tools/sculpt.py from tools/creatures/chained_king.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A king to the waist, in chains, with somewhere for a serpent at each shoulder. */
public class ChainedKingModel extends EntityModel<LivingEntityRenderState> {
    public ChainedKingModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(70, 88).addBox(-14F, -21F, -9F, 28F, 14F, 18F)
                        .texOffs(364, 0).addBox(-17F, -10F, -11F, 34F, 20F, 23F)
                        .texOffs(162, 88).addBox(-18F, -19F, -12F, 36F, 5F, 25F)
                        .texOffs(306, 225).addBox(-4F, -21F, -13F, 8F, 9F, 2F)
                        .texOffs(96, 261).addBox(-2F, -19F, -14F, 4F, 5F, 1F),
                PartPose.offset(0F, 24F, 0F));
        body.addOrReplaceChild("robe_0",
                CubeListBuilder.create()
                        .texOffs(240, 177).addBox(-15F, 0F, -0.5F, 30F, 22F, 1F),
                PartPose.offsetAndRotation(0F, -15F, -12F, -0.34907F, 0F, 0F));
        body.addOrReplaceChild("robe_1",
                CubeListBuilder.create()
                        .texOffs(302, 177).addBox(-16F, 0F, -0.5F, 32F, 22F, 1F),
                PartPose.offsetAndRotation(0F, -15F, 13F, 0.34907F, 0F, 0F));
        body.addOrReplaceChild("robe_2",
                CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-0.5F, 0F, -12F, 1F, 22F, 24F),
                PartPose.offsetAndRotation(-18F, -15F, 0F, 0F, 0F, 0.38397F));
        body.addOrReplaceChild("robe_3",
                CubeListBuilder.create()
                        .texOffs(114, 0).addBox(-0.5F, 0F, -12F, 1F, 22F, 24F),
                PartPose.offsetAndRotation(18F, -15F, 0F, 0F, 0F, -0.38397F));
        PartDefinition belly = body.addOrReplaceChild("belly",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-10F, -36F, -5F, 20F, 36F, 12F)
                        .texOffs(478, 0).addBox(-3F, -36F, 5F, 6F, 36F, 5F)
                        .texOffs(484, 202).addBox(-10F, -9F, -7F, 9F, 9F, 5F)
                        .texOffs(278, 225).addBox(1F, -9F, -7F, 9F, 9F, 5F),
                PartPose.offset(0F, -18F, 0F));
        belly.addOrReplaceChild("ribs_0",
                CubeListBuilder.create()
                        .texOffs(368, 177).addBox(-13F, -2.5F, -9F, 12F, 5F, 18F)
                        .texOffs(428, 177).addBox(1F, -2.5F, -9F, 12F, 5F, 18F)
                        .texOffs(500, 88).addBox(-1.5F, -3F, -10F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(0F, -16F, 1F, 0.087266F, 0F, 0F));
        belly.addOrReplaceChild("ribs_1",
                CubeListBuilder.create()
                        .texOffs(300, 150).addBox(-14.5F, -2.5F, -10F, 14F, 5F, 20F)
                        .texOffs(368, 150).addBox(1F, -2.5F, -10F, 14F, 5F, 20F)
                        .texOffs(344, 242).addBox(-1.5F, -3F, -11F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(0F, -23F, 1F, 0.087266F, 0F, 0F));
        belly.addOrReplaceChild("ribs_2",
                CubeListBuilder.create()
                        .texOffs(362, 121).addBox(-16F, -2.5F, -11F, 15F, 5F, 22F)
                        .texOffs(436, 121).addBox(1F, -2.5F, -11F, 15F, 5F, 22F)
                        .texOffs(356, 242).addBox(-1.5F, -3F, -12F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(0F, -30F, 1F, 0.087266F, 0F, 0F));
        belly.addOrReplaceChild("ribs_3",
                CubeListBuilder.create()
                        .texOffs(284, 88).addBox(-17.5F, -2.5F, -12F, 16F, 5F, 24F)
                        .texOffs(364, 88).addBox(1F, -2.5F, -12F, 16F, 5F, 24F)
                        .texOffs(368, 242).addBox(-1.5F, -3F, -13F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(0F, -37F, 1F, 0.087266F, 0F, 0F));
        PartDefinition chest = belly.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(164, 0).addBox(-26F, -20F, -12F, 25F, 20F, 25F)
                        .texOffs(264, 0).addBox(1F, -20F, -12F, 25F, 20F, 25F)
                        .texOffs(184, 48).addBox(-2F, -18F, -10F, 4F, 17F, 21F)
                        .texOffs(326, 225).addBox(-23F, -5F, -13F, 21F, 7F, 4F)
                        .texOffs(376, 225).addBox(2F, -5F, -13F, 21F, 7F, 4F)
                        .texOffs(144, 150).addBox(-30F, -27F, -8F, 60F, 8F, 18F)
                        .texOffs(290, 202).addBox(-14F, -31F, -5F, 28F, 5F, 13F)
                        .texOffs(476, 48).addBox(-3F, -26F, 11F, 6F, 26F, 4F)
                        .texOffs(0, 225).addBox(-20F, -19F, 12F, 14F, 14F, 3F)
                        .texOffs(34, 225).addBox(6F, -19F, 12F, 14F, 14F, 3F),
                PartPose.offset(0F, -38F, 0F));
        chest.addOrReplaceChild("mound_left",
                CubeListBuilder.create()
                        .texOffs(0, 150).addBox(-9F, -7F, -9F, 18F, 9F, 18F)
                        .texOffs(372, 202).addBox(-7F, -10F, -7F, 14F, 4F, 14F)
                        .texOffs(444, 88).addBox(-10F, 0F, -10F, 8F, 9F, 20F)
                        .texOffs(134, 121).addBox(2F, 1F, -10F, 8F, 8F, 20F),
                PartPose.offsetAndRotation(22F, -24F, 4F, 0F, 0F, 0.10472F));
        chest.addOrReplaceChild("nail_left",
                CubeListBuilder.create()
                        .texOffs(500, 0).addBox(-1.5F, -11F, -1.5F, 3F, 24F, 3F)
                        .texOffs(426, 225).addBox(-4F, -14F, -4F, 8F, 3F, 8F),
                PartPose.offsetAndRotation(12F, -26F, -3F, 0.41888F, 0F, 0.24435F));
        chest.addOrReplaceChild("mound_right",
                CubeListBuilder.create()
                        .texOffs(72, 150).addBox(-9F, -7F, -9F, 18F, 9F, 18F)
                        .texOffs(428, 202).addBox(-7F, -10F, -7F, 14F, 4F, 14F)
                        .texOffs(0, 121).addBox(-10F, 0F, -10F, 8F, 9F, 20F)
                        .texOffs(190, 121).addBox(2F, 1F, -10F, 8F, 8F, 20F),
                PartPose.offsetAndRotation(-22F, -24F, 4F, 0F, 0F, -0.10472F));
        chest.addOrReplaceChild("nail_right",
                CubeListBuilder.create()
                        .texOffs(496, 48).addBox(-1.5F, -11F, -1.5F, 3F, 24F, 3F)
                        .texOffs(458, 225).addBox(-4F, -14F, -4F, 8F, 3F, 8F),
                PartPose.offsetAndRotation(-12F, -26F, -3F, 0.41888F, 0F, -0.24435F));
        chest.addOrReplaceChild("cross_left",
                CubeListBuilder.create()
                        .texOffs(106, 261).addBox(-4F, 0F, -1.5F, 8F, 3F, 3F)
                        .texOffs(128, 261).addBox(-4F, 8F, -1.5F, 8F, 3F, 3F)
                        .texOffs(488, 242).addBox(-4F, 3F, -1.5F, 3F, 5F, 3F)
                        .texOffs(500, 242).addBox(1F, 3F, -1.5F, 3F, 5F, 3F)
                        .texOffs(490, 225).addBox(-1.5F, 7.5F, -4F, 3F, 3F, 8F)
                        .texOffs(0, 242).addBox(-1.5F, 15.5F, -4F, 3F, 3F, 8F)
                        .texOffs(0, 253).addBox(-1.5F, 10.5F, -4F, 3F, 5F, 3F)
                        .texOffs(12, 253).addBox(-1.5F, 10.5F, 1F, 3F, 5F, 3F)
                        .texOffs(150, 261).addBox(-4F, 15F, -1.5F, 8F, 3F, 3F)
                        .texOffs(172, 261).addBox(-4F, 23F, -1.5F, 8F, 3F, 3F)
                        .texOffs(24, 253).addBox(-4F, 18F, -1.5F, 3F, 5F, 3F)
                        .texOffs(36, 253).addBox(1F, 18F, -1.5F, 3F, 5F, 3F)
                        .texOffs(22, 242).addBox(-1.5F, 22.5F, -4F, 3F, 3F, 8F)
                        .texOffs(44, 242).addBox(-1.5F, 30.5F, -4F, 3F, 3F, 8F)
                        .texOffs(48, 253).addBox(-1.5F, 25.5F, -4F, 3F, 5F, 3F)
                        .texOffs(60, 253).addBox(-1.5F, 25.5F, 1F, 3F, 5F, 3F)
                        .texOffs(194, 261).addBox(-4F, 30F, -1.5F, 8F, 3F, 3F)
                        .texOffs(216, 261).addBox(-4F, 38F, -1.5F, 8F, 3F, 3F)
                        .texOffs(72, 253).addBox(-4F, 33F, -1.5F, 3F, 5F, 3F)
                        .texOffs(84, 253).addBox(1F, 33F, -1.5F, 3F, 5F, 3F)
                        .texOffs(66, 242).addBox(-1.5F, 37.5F, -4F, 3F, 3F, 8F)
                        .texOffs(88, 242).addBox(-1.5F, 45.5F, -4F, 3F, 3F, 8F)
                        .texOffs(96, 253).addBox(-1.5F, 40.5F, -4F, 3F, 5F, 3F)
                        .texOffs(108, 253).addBox(-1.5F, 40.5F, 1F, 3F, 5F, 3F)
                        .texOffs(238, 261).addBox(-4F, 45F, -1.5F, 8F, 3F, 3F)
                        .texOffs(260, 261).addBox(-4F, 53F, -1.5F, 8F, 3F, 3F)
                        .texOffs(120, 253).addBox(-4F, 48F, -1.5F, 3F, 5F, 3F)
                        .texOffs(132, 253).addBox(1F, 48F, -1.5F, 3F, 5F, 3F)
                        .texOffs(110, 242).addBox(-1.5F, 52.5F, -4F, 3F, 3F, 8F)
                        .texOffs(132, 242).addBox(-1.5F, 60.5F, -4F, 3F, 3F, 8F)
                        .texOffs(144, 253).addBox(-1.5F, 55.5F, -4F, 3F, 5F, 3F)
                        .texOffs(156, 253).addBox(-1.5F, 55.5F, 1F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(19F, -21F, -13.5F, 0.069813F, 0F, 0.55851F));
        chest.addOrReplaceChild("cross_right",
                CubeListBuilder.create()
                        .texOffs(282, 261).addBox(-4F, 0F, -1.5F, 8F, 3F, 3F)
                        .texOffs(304, 261).addBox(-4F, 8F, -1.5F, 8F, 3F, 3F)
                        .texOffs(168, 253).addBox(-4F, 3F, -1.5F, 3F, 5F, 3F)
                        .texOffs(180, 253).addBox(1F, 3F, -1.5F, 3F, 5F, 3F)
                        .texOffs(154, 242).addBox(-1.5F, 7.5F, -4F, 3F, 3F, 8F)
                        .texOffs(176, 242).addBox(-1.5F, 15.5F, -4F, 3F, 3F, 8F)
                        .texOffs(192, 253).addBox(-1.5F, 10.5F, -4F, 3F, 5F, 3F)
                        .texOffs(204, 253).addBox(-1.5F, 10.5F, 1F, 3F, 5F, 3F)
                        .texOffs(326, 261).addBox(-4F, 15F, -1.5F, 8F, 3F, 3F)
                        .texOffs(348, 261).addBox(-4F, 23F, -1.5F, 8F, 3F, 3F)
                        .texOffs(216, 253).addBox(-4F, 18F, -1.5F, 3F, 5F, 3F)
                        .texOffs(228, 253).addBox(1F, 18F, -1.5F, 3F, 5F, 3F)
                        .texOffs(198, 242).addBox(-1.5F, 22.5F, -4F, 3F, 3F, 8F)
                        .texOffs(220, 242).addBox(-1.5F, 30.5F, -4F, 3F, 3F, 8F)
                        .texOffs(240, 253).addBox(-1.5F, 25.5F, -4F, 3F, 5F, 3F)
                        .texOffs(252, 253).addBox(-1.5F, 25.5F, 1F, 3F, 5F, 3F)
                        .texOffs(370, 261).addBox(-4F, 30F, -1.5F, 8F, 3F, 3F)
                        .texOffs(392, 261).addBox(-4F, 38F, -1.5F, 8F, 3F, 3F)
                        .texOffs(264, 253).addBox(-4F, 33F, -1.5F, 3F, 5F, 3F)
                        .texOffs(276, 253).addBox(1F, 33F, -1.5F, 3F, 5F, 3F)
                        .texOffs(242, 242).addBox(-1.5F, 37.5F, -4F, 3F, 3F, 8F)
                        .texOffs(264, 242).addBox(-1.5F, 45.5F, -4F, 3F, 3F, 8F)
                        .texOffs(288, 253).addBox(-1.5F, 40.5F, -4F, 3F, 5F, 3F)
                        .texOffs(300, 253).addBox(-1.5F, 40.5F, 1F, 3F, 5F, 3F)
                        .texOffs(414, 261).addBox(-4F, 45F, -1.5F, 8F, 3F, 3F)
                        .texOffs(436, 261).addBox(-4F, 53F, -1.5F, 8F, 3F, 3F)
                        .texOffs(312, 253).addBox(-4F, 48F, -1.5F, 3F, 5F, 3F)
                        .texOffs(324, 253).addBox(1F, 48F, -1.5F, 3F, 5F, 3F)
                        .texOffs(286, 242).addBox(-1.5F, 52.5F, -4F, 3F, 3F, 8F)
                        .texOffs(308, 242).addBox(-1.5F, 60.5F, -4F, 3F, 3F, 8F)
                        .texOffs(336, 253).addBox(-1.5F, 55.5F, -4F, 3F, 5F, 3F)
                        .texOffs(348, 253).addBox(-1.5F, 55.5F, 1F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(-19F, -21F, -13.5F, 0.069813F, 0F, -0.55851F));
        PartDefinition neck = chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(80, 202).addBox(-6F, -8F, -5F, 12F, 11F, 11F)
                        .texOffs(172, 225).addBox(-7F, -3F, -6F, 14F, 3F, 13F),
                PartPose.offset(0F, -29F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(112, 48).addBox(-9F, -21F, -10F, 18F, 21F, 18F)
                        .texOffs(234, 48).addBox(-10F, -24F, -7F, 20F, 19F, 18F)
                        .texOffs(56, 121).addBox(-12F, -11F, -3F, 24F, 14F, 15F)
                        .texOffs(126, 202).addBox(-9F, -25F, -9F, 18F, 4F, 16F)
                        .texOffs(0, 202).addBox(-10F, -19.5F, -11F, 20F, 3F, 20F)
                        .texOffs(48, 261).addBox(-10F, -16F, -12F, 20F, 3F, 4F)
                        .texOffs(330, 242).addBox(-2F, -13F, -13F, 4F, 7F, 3F)
                        .texOffs(458, 261).addBox(-8F, -10F, -11F, 5F, 4F, 2F)
                        .texOffs(472, 261).addBox(3F, -10F, -11F, 5F, 4F, 2F)
                        .texOffs(104, 269).addBox(-8F, -5F, -11.5F, 16F, 2F, 3F),
                PartPose.offset(0F, -7F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(226, 225).addBox(-8F, 0F, -9F, 16F, 6F, 10F)
                        .texOffs(436, 150).addBox(-7.5F, 6F, -9.5F, 15F, 18F, 7F)
                        .texOffs(380, 242).addBox(-5.5F, -0.5F, -8F, 11F, 1F, 8F)
                        .texOffs(360, 253).addBox(-5.5F, 24F, -9F, 11F, 2F, 6F),
                PartPose.offset(0F, -5F, -2F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(406, 48).addBox(-9F, -8F, -8F, 18F, 16F, 17F)
                        .texOffs(0, 48).addBox(-7F, 5F, -7F, 14F, 26F, 14F)
                        .texOffs(194, 202).addBox(-6F, 28F, -6F, 12F, 8F, 12F),
                PartPose.offset(31F, -18F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(0, 177).addBox(-7F, -6F, -7F, 14F, 11F, 14F)
                        .texOffs(310, 48).addBox(-6F, 4F, -6F, 12F, 24F, 12F)
                        .texOffs(112, 177).addBox(-8F, 15F, -8F, 16F, 8F, 16F)
                        .texOffs(394, 253).addBox(-3F, 17F, 8F, 6F, 5F, 3F),
                PartPose.offset(0F, 38F, 0F));
        foreLeft.addOrReplaceChild("fist_left",
                CubeListBuilder.create()
                        .texOffs(246, 121).addBox(-7F, -1F, -8F, 14F, 13F, 15F)
                        .texOffs(68, 225).addBox(-8F, 5F, -9F, 16F, 7F, 10F)
                        .texOffs(480, 150).addBox(-10F, 0F, -6F, 4F, 9F, 7F)
                        .texOffs(502, 150).addBox(-7F, 4F, -10F, 3F, 7F, 2F)
                        .texOffs(418, 242).addBox(-3.3F, 4F, -10F, 3F, 7F, 2F)
                        .texOffs(428, 242).addBox(0.4F, 4F, -10F, 3F, 7F, 2F)
                        .texOffs(438, 242).addBox(4.1F, 4F, -10F, 3F, 7F, 2F),
                PartPose.offset(0F, 29F, 0F));
        foreLeft.addOrReplaceChild("chain_left",
                CubeListBuilder.create()
                        .texOffs(142, 269).addBox(-3F, 0F, -1.25F, 6F, 2F, 2F)
                        .texOffs(158, 269).addBox(-3F, 6F, -1.25F, 6F, 2F, 2F)
                        .texOffs(486, 261).addBox(-3F, 2.5F, -1.25F, 2F, 4F, 2F)
                        .texOffs(494, 261).addBox(0.5F, 2.5F, -1.25F, 2F, 4F, 2F)
                        .texOffs(412, 253).addBox(-1.25F, 5.5F, -3F, 2F, 2F, 6F)
                        .texOffs(428, 253).addBox(-1.25F, 11.5F, -3F, 2F, 2F, 6F)
                        .texOffs(502, 261).addBox(-1.25F, 8F, -3F, 2F, 4F, 2F)
                        .texOffs(0, 269).addBox(-1.25F, 8F, 0.5F, 2F, 4F, 2F)
                        .texOffs(174, 269).addBox(-3F, 11F, -1.25F, 6F, 2F, 2F)
                        .texOffs(190, 269).addBox(-3F, 17F, -1.25F, 6F, 2F, 2F)
                        .texOffs(8, 269).addBox(-3F, 13.5F, -1.25F, 2F, 4F, 2F)
                        .texOffs(16, 269).addBox(0.5F, 13.5F, -1.25F, 2F, 4F, 2F)
                        .texOffs(444, 253).addBox(-1.25F, 16.5F, -3F, 2F, 2F, 6F)
                        .texOffs(460, 253).addBox(-1.25F, 22.5F, -3F, 2F, 2F, 6F)
                        .texOffs(24, 269).addBox(-1.25F, 19F, -3F, 2F, 4F, 2F)
                        .texOffs(32, 269).addBox(-1.25F, 19F, 0.5F, 2F, 4F, 2F),
                PartPose.offset(0F, 19F, 10F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(0, 88).addBox(-9F, -8F, -8F, 18F, 16F, 17F)
                        .texOffs(56, 48).addBox(-7F, 5F, -7F, 14F, 26F, 14F)
                        .texOffs(242, 202).addBox(-6F, 28F, -6F, 12F, 8F, 12F),
                PartPose.offset(-31F, -18F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(56, 177).addBox(-7F, -6F, -7F, 14F, 11F, 14F)
                        .texOffs(358, 48).addBox(-6F, 4F, -6F, 12F, 24F, 12F)
                        .texOffs(176, 177).addBox(-8F, 15F, -8F, 16F, 8F, 16F)
                        .texOffs(476, 253).addBox(-3F, 17F, 8F, 6F, 5F, 3F),
                PartPose.offset(0F, 38F, 0F));
        foreRight.addOrReplaceChild("fist_right",
                CubeListBuilder.create()
                        .texOffs(304, 121).addBox(-7F, -1F, -8F, 14F, 13F, 15F)
                        .texOffs(120, 225).addBox(-8F, 5F, -9F, 16F, 7F, 10F)
                        .texOffs(488, 177).addBox(6F, 0F, -6F, 4F, 9F, 7F)
                        .texOffs(448, 242).addBox(-7F, 4F, -10F, 3F, 7F, 2F)
                        .texOffs(458, 242).addBox(-3.3F, 4F, -10F, 3F, 7F, 2F)
                        .texOffs(468, 242).addBox(0.4F, 4F, -10F, 3F, 7F, 2F)
                        .texOffs(478, 242).addBox(4.1F, 4F, -10F, 3F, 7F, 2F),
                PartPose.offset(0F, 29F, 0F));
        foreRight.addOrReplaceChild("chain_right",
                CubeListBuilder.create()
                        .texOffs(206, 269).addBox(-3F, 0F, -1.25F, 6F, 2F, 2F)
                        .texOffs(222, 269).addBox(-3F, 6F, -1.25F, 6F, 2F, 2F)
                        .texOffs(40, 269).addBox(-3F, 2.5F, -1.25F, 2F, 4F, 2F)
                        .texOffs(48, 269).addBox(0.5F, 2.5F, -1.25F, 2F, 4F, 2F)
                        .texOffs(494, 253).addBox(-1.25F, 5.5F, -3F, 2F, 2F, 6F)
                        .texOffs(0, 261).addBox(-1.25F, 11.5F, -3F, 2F, 2F, 6F)
                        .texOffs(56, 269).addBox(-1.25F, 8F, -3F, 2F, 4F, 2F)
                        .texOffs(64, 269).addBox(-1.25F, 8F, 0.5F, 2F, 4F, 2F)
                        .texOffs(238, 269).addBox(-3F, 11F, -1.25F, 6F, 2F, 2F)
                        .texOffs(254, 269).addBox(-3F, 17F, -1.25F, 6F, 2F, 2F)
                        .texOffs(72, 269).addBox(-3F, 13.5F, -1.25F, 2F, 4F, 2F)
                        .texOffs(80, 269).addBox(0.5F, 13.5F, -1.25F, 2F, 4F, 2F)
                        .texOffs(16, 261).addBox(-1.25F, 16.5F, -3F, 2F, 2F, 6F)
                        .texOffs(32, 261).addBox(-1.25F, 22.5F, -3F, 2F, 2F, 6F)
                        .texOffs(88, 269).addBox(-1.25F, 19F, -3F, 2F, 4F, 2F)
                        .texOffs(96, 269).addBox(-1.25F, 19F, 0.5F, 2F, 4F, 2F),
                PartPose.offset(0F, 19F, 10F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
