// Written by tools/sculpt.py from tools/creatures/molten_calf.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It has no life of its own. */
public class MoltenCalfModel extends EntityModel<LivingEntityRenderState> {
    public MoltenCalfModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 77).addBox(-14F, -17F, -34F, 28F, 31F, 24F)
                        .texOffs(104, 77).addBox(-10.5F, -14F, -12F, 21F, 26F, 26F)
                        .texOffs(198, 77).addBox(-12F, -16F, 10F, 24F, 28F, 23F)
                        .texOffs(80, 195).addBox(-8F, -19F, -28F, 16F, 4F, 16F)
                        .texOffs(186, 171).addBox(-7F, -17.5F, 14F, 14F, 3F, 20F)
                        .texOffs(202, 132).addBox(-0.5F, -20.4F, -31F, 1F, 3F, 26F)
                        .texOffs(406, 171).addBox(-0.5F, -15.6F, -6F, 1F, 3F, 18F)
                        .texOffs(0, 171).addBox(-0.5F, -18.8F, 13F, 1F, 3F, 21F)
                        .texOffs(272, 132).addBox(-8F, -12F, -36.6F, 16F, 22F, 4F),
                PartPose.offset(0F, -38F, 0F));
        body.addOrReplaceChild("sprue",
                CubeListBuilder.create()
                        .texOffs(312, 132).addBox(-2.5F, -17F, -2.5F, 5F, 20F, 5F)
                        .texOffs(290, 216).addBox(-4F, -21F, -4F, 8F, 5F, 8F)
                        .texOffs(0, 216).addBox(-2.5F, -8F, -14F, 4F, 4F, 12F)
                        .texOffs(476, 195).addBox(-2.5F, -8F, -15F, 4F, 13F, 4F),
                PartPose.offsetAndRotation(3F, -16F, 2F, -0.15708F, 0F, 0.20944F));
        body.addOrReplaceChild("vent",
                CubeListBuilder.create()
                        .texOffs(464, 195).addBox(-1.5F, -13F, -1.5F, 3F, 15F, 3F)
                        .texOffs(198, 232).addBox(-2.2F, -15F, -2.2F, 4F, 3F, 4F),
                PartPose.offsetAndRotation(-6F, -15F, 25F, 0.27925F, 0F, -0.24435F));
        body.addOrReplaceChild("ring",
                CubeListBuilder.create()
                        .texOffs(98, 232).addBox(0F, -5F, -3F, 2F, 2F, 6F)
                        .texOffs(114, 232).addBox(0F, 3F, -3F, 2F, 2F, 6F)
                        .texOffs(130, 232).addBox(0F, -3F, -5F, 2F, 6F, 2F)
                        .texOffs(138, 232).addBox(0F, -3F, 3F, 2F, 6F, 2F)
                        .texOffs(252, 232).addBox(0F, -7.4F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(12.4F, -4F, -2F, 0.41888F, 0F, -0.27925F));
        body.addOrReplaceChild("belly",
                CubeListBuilder.create()
                        .texOffs(52, 132).addBox(-10F, -5F, -11F, 20F, 10F, 24F)
                        .texOffs(332, 132).addBox(-0.5F, 4F, -10F, 1F, 3F, 22F)
                        .texOffs(30, 232).addBox(3F, 4F, 5F, 3F, 7F, 3F)
                        .texOffs(264, 232).addBox(-6F, 4F, -7F, 2F, 4F, 2F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(356, 77).addBox(-7.5F, -19F, -9F, 15F, 27F, 17F)
                        .texOffs(378, 132).addBox(-6F, -14F, -12F, 12F, 20F, 5F)
                        .texOffs(502, 77).addBox(-0.5F, -20F, 7F, 1F, 24F, 3F),
                PartPose.offsetAndRotation(0F, -8F, -31F, 0.62832F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(140, 132).addBox(-8F, -10F, -10F, 16F, 15F, 15F)
                        .texOffs(444, 171).addBox(-6F, -6F, -19F, 12F, 11F, 10F)
                        .texOffs(32, 216).addBox(-7F, -3F, -25F, 14F, 8F, 8F)
                        .texOffs(322, 216).addBox(-6.6F, -11.6F, -9F, 13F, 4F, 9F)
                        .texOffs(220, 216).addBox(-0.5F, -8F, -20F, 1F, 3F, 12F)
                        .texOffs(146, 232).addBox(-8.6F, -5F, -9F, 2F, 3F, 5F)
                        .texOffs(160, 232).addBox(6.6F, -5F, -9F, 2F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -17F, -3F, -0.41888F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(44, 171).addBox(-5.5F, 0F, -18F, 11F, 4F, 20F)
                        .texOffs(214, 232).addBox(-2F, 3F, -15F, 2F, 5F, 2F)
                        .texOffs(272, 232).addBox(2F, 3F, -11F, 1F, 3F, 1F),
                PartPose.offset(0F, 5F, -5F));
        head.addOrReplaceChild("horn_left",
                CubeListBuilder.create()
                        .texOffs(472, 216).addBox(-2F, -5F, -2.5F, 5F, 6F, 5F)
                        .texOffs(174, 232).addBox(-0.5F, -9F, -1.6F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(6F, -9F, -3F, 0.13963F, 0F, 0.5236F));
        head.addOrReplaceChild("horn_right",
                CubeListBuilder.create()
                        .texOffs(492, 216).addBox(-3F, -5F, -2.5F, 5F, 6F, 5F)
                        .texOffs(186, 232).addBox(-2.5F, -9F, -1.6F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(-6F, -9F, -3F, 0.13963F, 0F, -0.5236F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(42, 232).addBox(-1F, -2F, -1.5F, 11F, 6F, 3F),
                PartPose.offsetAndRotation(8F, -6F, 1F, 0.20944F, -0.31416F, 0.76794F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(70, 232).addBox(-10F, -2F, -1.5F, 11F, 6F, 3F),
                PartPose.offsetAndRotation(-8F, -6F, 1F, 0.20944F, 0.31416F, -0.76794F));
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(488, 171).addBox(-2F, 0F, -1F, 4F, 17F, 4F),
                PartPose.offsetAndRotation(0F, -13F, 32F, 0.27925F, 0F, 0F));
        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(498, 195).addBox(-1.5F, 0F, -1.5F, 3F, 11F, 3F)
                        .texOffs(246, 216).addBox(-3F, 9F, -3F, 6F, 9F, 6F),
                PartPose.offsetAndRotation(0F, 16F, 1F, -0.17453F, 0F, 0F));
        PartDefinition foreLeft = body.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(420, 77).addBox(-5.5F, -14F, -8F, 11F, 24F, 15F)
                        .texOffs(254, 171).addBox(-4F, 8F, -5F, 8F, 13F, 9F)
                        .texOffs(256, 132).addBox(3.5F, -10F, 6F, 1F, 24F, 3F),
                PartPose.offset(9.5F, 13F, -23F));
        PartDefinition foreShinLeft = foreLeft.addOrReplaceChild("fore_shin_left",
                CubeListBuilder.create()
                        .texOffs(288, 171).addBox(-5F, -5F, -6F, 10F, 11F, 11F)
                        .texOffs(412, 132).addBox(-3.5F, 4F, -3.8F, 7F, 17F, 8F)
                        .texOffs(504, 171).addBox(-0.5F, 5F, -5.4F, 1F, 14F, 2F),
                PartPose.offset(0F, 22.5F, 0F));
        foreShinLeft.addOrReplaceChild("fore_hoof_left",
                CubeListBuilder.create()
                        .texOffs(76, 216).addBox(-4.5F, -4F, -4F, 9F, 7F, 9F)
                        .texOffs(144, 195).addBox(-6.5F, 1F, -8.5F, 6F, 5F, 14F)
                        .texOffs(184, 195).addBox(0.5F, 1F, -8.5F, 6F, 5F, 14F)
                        .texOffs(366, 216).addBox(-1F, 1F, -5F, 2F, 4F, 9F),
                PartPose.offset(0F, 21F, 0F));
        PartDefinition hindLeft = body.addOrReplaceChild("hind_left",
                CubeListBuilder.create()
                        .texOffs(436, 0).addBox(-6.5F, -15F, -9F, 12F, 27F, 20F)
                        .texOffs(106, 171).addBox(-4.5F, 8F, -5F, 9F, 13F, 11F)
                        .texOffs(442, 132).addBox(4F, -8F, 10F, 1F, 22F, 3F),
                PartPose.offset(9F, 11F, 21F));
        PartDefinition hindShinLeft = hindLeft.addOrReplaceChild("hind_shin_left",
                CubeListBuilder.create()
                        .texOffs(0, 195).addBox(-4.5F, -5F, -5F, 9F, 10F, 11F)
                        .texOffs(450, 132).addBox(-3F, 4F, -3F, 2F, 19F, 6F)
                        .texOffs(454, 216).addBox(-1.5F, 3F, -3F, 3F, 6F, 6F)
                        .texOffs(270, 216).addBox(-1.5F, 16F, -3F, 4F, 8F, 6F)
                        .texOffs(500, 0).addBox(3F, -2F, -1.5F, 3F, 27F, 3F)
                        .texOffs(276, 232).addBox(1F, 10F, -1F, 3F, 2F, 2F),
                PartPose.offset(0F, 22F, 0F));
        hindShinLeft.addOrReplaceChild("hind_hoof_left",
                CubeListBuilder.create()
                        .texOffs(112, 216).addBox(-4.5F, -4F, -4F, 9F, 7F, 9F)
                        .texOffs(224, 195).addBox(-6.5F, 1F, -8.5F, 6F, 5F, 14F)
                        .texOffs(264, 195).addBox(0.5F, 1F, -8.5F, 6F, 5F, 14F)
                        .texOffs(388, 216).addBox(-1F, 1F, -5F, 2F, 4F, 9F),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition foreRight = body.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(0, 132).addBox(-5.5F, -14F, -8F, 11F, 24F, 15F)
                        .texOffs(330, 171).addBox(-4F, 8F, -5F, 8F, 13F, 9F)
                        .texOffs(264, 132).addBox(-4.5F, -10F, 6F, 1F, 24F, 3F),
                PartPose.offset(-9.5F, 13F, -23F));
        PartDefinition foreShinRight = foreRight.addOrReplaceChild("fore_shin_right",
                CubeListBuilder.create()
                        .texOffs(364, 171).addBox(-5F, -5F, -6F, 10F, 11F, 11F)
                        .texOffs(466, 132).addBox(-3.5F, 4F, -3.8F, 7F, 17F, 8F)
                        .texOffs(492, 195).addBox(-0.5F, 5F, -5.4F, 1F, 14F, 2F),
                PartPose.offset(0F, 22.5F, 0F));
        PartDefinition foreHoofRight = foreShinRight.addOrReplaceChild("fore_hoof_right",
                CubeListBuilder.create()
                        .texOffs(148, 216).addBox(-4.5F, -4F, -4F, 9F, 7F, 9F)
                        .texOffs(304, 195).addBox(-6.5F, 1F, -8.5F, 6F, 5F, 14F)
                        .texOffs(344, 195).addBox(0.5F, 1F, -8.5F, 6F, 5F, 14F)
                        .texOffs(410, 216).addBox(-1F, 1F, -5F, 2F, 4F, 9F),
                PartPose.offset(0F, 21F, 0F));
        PartDefinition hindRight = body.addOrReplaceChild("hind_right",
                CubeListBuilder.create()
                        .texOffs(292, 77).addBox(-6.5F, -15F, -9F, 12F, 27F, 20F)
                        .texOffs(146, 171).addBox(-4.5F, 8F, -5F, 9F, 13F, 11F)
                        .texOffs(496, 132).addBox(-5F, -8F, 10F, 1F, 22F, 3F),
                PartPose.offset(-9F, 11F, 21F));
        PartDefinition hindShinRight = hindRight.addOrReplaceChild("hind_shin_right",
                CubeListBuilder.create()
                        .texOffs(40, 195).addBox(-4.5F, -5F, -5F, 9F, 10F, 11F)
                        .texOffs(472, 77).addBox(-3.5F, 4F, -3.8F, 7F, 20F, 8F)
                        .texOffs(504, 132).addBox(-0.5F, 5F, 3.4F, 1F, 16F, 2F),
                PartPose.offset(0F, 22F, 0F));
        hindShinRight.addOrReplaceChild("hind_hoof_right",
                CubeListBuilder.create()
                        .texOffs(184, 216).addBox(-4.5F, -4F, -4F, 9F, 7F, 9F)
                        .texOffs(384, 195).addBox(-6.5F, 1F, -8.5F, 6F, 5F, 14F)
                        .texOffs(424, 195).addBox(0.5F, 1F, -8.5F, 6F, 5F, 14F)
                        .texOffs(432, 216).addBox(-1F, 1F, -5F, 2F, 4F, 9F),
                PartPose.offset(0F, 24F, 0F));
        foreHoofRight.addOrReplaceChild("spill",
                CubeListBuilder.create()
                        .texOffs(0, 232).addBox(-9F, 4.4F, -6F, 6F, 2F, 9F)
                        .texOffs(222, 232).addBox(-3F, 4.8F, 4F, 9F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("melt",
                CubeListBuilder.create()
                        .texOffs(208, 0).addBox(-26F, -2F, -34F, 52F, 2F, 62F)
                        .texOffs(0, 0).addBox(-17F, -3.4F, -42F, 30F, 3F, 74F),
                PartPose.offset(0F, 24F, 0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
