// Written by tools/sculpt.py from tools/creatures/behemoth.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** He drinketh up a river, and hasteth not. */
public class BehemothModel extends EntityModel<LivingEntityRenderState> {
    public BehemothModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-26F, -22F, -14F, 52F, 46F, 36F)
                        .texOffs(268, 142).addBox(-22F, -30F, -12F, 44F, 10F, 34F)
                        .texOffs(210, 188).addBox(-20F, 22F, -12F, 40F, 6F, 32F),
                PartPose.offset(0F, -38F, 0F));
        PartDefinition hips = body.addOrReplaceChild("hips",
                CubeListBuilder.create()
                        .texOffs(344, 0).addBox(-24F, -16F, -2F, 48F, 40F, 28F)
                        .texOffs(0, 265).addBox(-19F, -21F, -2F, 38F, 8F, 24F)
                        .texOffs(322, 229).addBox(-16F, -10F, 24F, 32F, 26F, 7F),
                PartPose.offset(0F, -2F, 20F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(176, 0).addBox(-28F, -28F, -24F, 56F, 54F, 28F)
                        .texOffs(354, 188).addBox(-23F, -38F, -20F, 46F, 12F, 26F)
                        .texOffs(124, 297).addBox(-15F, -44F, -14F, 30F, 8F, 18F)
                        .texOffs(0, 297).addBox(-20F, 24F, -20F, 40F, 6F, 22F),
                PartPose.offset(0F, -4F, -14F));
        body.addOrReplaceChild("rib_0_left",
                CubeListBuilder.create()
                        .texOffs(462, 142).addBox(-2F, 0F, -2F, 5F, 22F, 4F)
                        .texOffs(472, 229).addBox(-2F, 20F, -2F, 5F, 16F, 4F),
                PartPose.offsetAndRotation(25F, -18F, -10F, 0F, 0F, 0.087266F));
        body.addOrReplaceChild("rib_1_left",
                CubeListBuilder.create()
                        .texOffs(462, 142).addBox(-2F, 0F, -2F, 5F, 22F, 4F)
                        .texOffs(472, 229).addBox(-2F, 20F, -2F, 5F, 16F, 4F),
                PartPose.offsetAndRotation(25F, -19F, -1F, 0F, 0F, 0.087266F));
        body.addOrReplaceChild("rib_2_left",
                CubeListBuilder.create()
                        .texOffs(462, 142).addBox(-2F, 0F, -2F, 5F, 22F, 4F)
                        .texOffs(472, 229).addBox(-2F, 20F, -2F, 5F, 16F, 4F),
                PartPose.offsetAndRotation(25F, -18F, 8F, 0F, 0F, 0.087266F));
        body.addOrReplaceChild("rib_3_left",
                CubeListBuilder.create()
                        .texOffs(462, 142).addBox(-2F, 0F, -2F, 5F, 22F, 4F)
                        .texOffs(472, 229).addBox(-2F, 20F, -2F, 5F, 16F, 4F),
                PartPose.offsetAndRotation(25F, -17F, 17F, 0F, 0F, 0.087266F));
        chest.addOrReplaceChild("blade_left",
                CubeListBuilder.create()
                        .texOffs(424, 142).addBox(-1.5F, 0F, -8F, 3F, 26F, 16F)
                        .texOffs(496, 0).addBox(-2F, 4F, -2F, 4F, 26F, 4F),
                PartPose.offsetAndRotation(27.4F, -20F, -12F, 0.24435F, 0F, 0.05236F));
        body.addOrReplaceChild("rib_0_right",
                CubeListBuilder.create()
                        .texOffs(462, 142).addBox(-2F, 0F, -2F, 5F, 22F, 4F)
                        .texOffs(472, 229).addBox(-3F, 20F, -2F, 5F, 16F, 4F),
                PartPose.offsetAndRotation(-25F, -18F, -10F, 0F, 0F, -0.087266F));
        body.addOrReplaceChild("rib_1_right",
                CubeListBuilder.create()
                        .texOffs(462, 142).addBox(-2F, 0F, -2F, 5F, 22F, 4F)
                        .texOffs(472, 229).addBox(-3F, 20F, -2F, 5F, 16F, 4F),
                PartPose.offsetAndRotation(-25F, -19F, -1F, 0F, 0F, -0.087266F));
        body.addOrReplaceChild("rib_2_right",
                CubeListBuilder.create()
                        .texOffs(462, 142).addBox(-2F, 0F, -2F, 5F, 22F, 4F)
                        .texOffs(472, 229).addBox(-3F, 20F, -2F, 5F, 16F, 4F),
                PartPose.offsetAndRotation(-25F, -18F, 8F, 0F, 0F, -0.087266F));
        body.addOrReplaceChild("rib_3_right",
                CubeListBuilder.create()
                        .texOffs(462, 142).addBox(-2F, 0F, -2F, 5F, 22F, 4F)
                        .texOffs(472, 229).addBox(-3F, 20F, -2F, 5F, 16F, 4F),
                PartPose.offsetAndRotation(-25F, -17F, 17F, 0F, 0F, -0.087266F));
        chest.addOrReplaceChild("blade_right",
                CubeListBuilder.create()
                        .texOffs(424, 142).addBox(-1.5F, 0F, -8F, 3F, 26F, 16F)
                        .texOffs(496, 0).addBox(-2F, 4F, -2F, 4F, 26F, 4F),
                PartPose.offsetAndRotation(-27.4F, -20F, -12F, 0.24435F, 0F, -0.05236F));
        chest.addOrReplaceChild("knob_0",
                CubeListBuilder.create()
                        .texOffs(136, 350).addBox(-3F, -4F, -3.5F, 6F, 7F, 7F),
                PartPose.offsetAndRotation(0F, -46F, -10F, -0.20944F, 0F, 0F));
        chest.addOrReplaceChild("knob_1",
                CubeListBuilder.create()
                        .texOffs(136, 350).addBox(-3F, -4F, -3.5F, 6F, 7F, 7F),
                PartPose.offsetAndRotation(0F, -45.4F, 0F, -0.20944F, 0F, 0F));
        body.addOrReplaceChild("knob_2",
                CubeListBuilder.create()
                        .texOffs(136, 350).addBox(-3F, -4F, -3.5F, 6F, 7F, 7F),
                PartPose.offsetAndRotation(0F, -31.6F, -4F, -0.20944F, 0F, 0F));
        body.addOrReplaceChild("knob_3",
                CubeListBuilder.create()
                        .texOffs(136, 350).addBox(-3F, -4F, -3.5F, 6F, 7F, 7F),
                PartPose.offsetAndRotation(0F, -31F, 9F, -0.20944F, 0F, 0F));
        hips.addOrReplaceChild("knob_4",
                CubeListBuilder.create()
                        .texOffs(136, 350).addBox(-3F, -4F, -3.5F, 6F, 7F, 7F),
                PartPose.offsetAndRotation(0F, -22.6F, 4F, -0.20944F, 0F, 0F));
        hips.addOrReplaceChild("knob_5",
                CubeListBuilder.create()
                        .texOffs(136, 350).addBox(-3F, -4F, -3.5F, 6F, 7F, 7F),
                PartPose.offsetAndRotation(0F, -21.6F, 16F, -0.20944F, 0F, 0F));
        chest.addOrReplaceChild("grass_0",
                CubeListBuilder.create()
                        .texOffs(256, 325).addBox(-10F, -9F, -5F, 20F, 11F, 10F),
                PartPose.offset(-13F, -43F, 2F));
        chest.addOrReplaceChild("grass_1",
                CubeListBuilder.create()
                        .texOffs(316, 325).addBox(-9F, -9F, -5F, 18F, 11F, 10F),
                PartPose.offset(12F, -40F, -6F));
        body.addOrReplaceChild("grass_2",
                CubeListBuilder.create()
                        .texOffs(372, 325).addBox(-11F, -9F, -5F, 22F, 11F, 10F),
                PartPose.offset(12F, -30F, 6F));
        body.addOrReplaceChild("grass_3",
                CubeListBuilder.create()
                        .texOffs(436, 325).addBox(-9F, -9F, -5F, 18F, 11F, 10F),
                PartPose.offset(-14F, -30F, 14F));
        hips.addOrReplaceChild("grass_4",
                CubeListBuilder.create()
                        .texOffs(0, 350).addBox(-11F, -9F, -5F, 22F, 11F, 10F),
                PartPose.offset(6F, -21F, 12F));
        PartDefinition tree0 = chest.addOrReplaceChild("tree_0",
                CubeListBuilder.create()
                        .texOffs(490, 229).addBox(-2F, -14F, -2F, 4F, 16F, 4F)
                        .texOffs(498, 188).addBox(-1.4F, -24F, -1.4F, 3F, 12F, 3F),
                PartPose.offsetAndRotation(7F, -43F, 1F, 0.069813F, 0F, 0.20944F));
        tree0.addOrReplaceChild("bough_0",
                CubeListBuilder.create()
                        .texOffs(424, 297).addBox(-13F, -22F, 0F, 26F, 24F, 1F),
                PartPose.offsetAndRotation(0F, -15F, 0F, 0F, 0.34907F, 0F));
        tree0.addOrReplaceChild("bough_b_0",
                CubeListBuilder.create()
                        .texOffs(424, 297).addBox(-13F, -22F, 0F, 26F, 24F, 1F),
                PartPose.offsetAndRotation(0F, -13F, 0F, 0F, 1.9199F, 0F));
        PartDefinition tree1 = body.addOrReplaceChild("tree_1",
                CubeListBuilder.create()
                        .texOffs(490, 229).addBox(-2F, -14F, -2F, 4F, 16F, 4F)
                        .texOffs(498, 188).addBox(-1.4F, -24F, -1.4F, 3F, 12F, 3F),
                PartPose.offsetAndRotation(-9F, -30F, 4F, 0.069813F, 0.69813F, -0.24435F));
        tree1.addOrReplaceChild("bough_1",
                CubeListBuilder.create()
                        .texOffs(424, 297).addBox(-13F, -22F, 0F, 26F, 24F, 1F),
                PartPose.offsetAndRotation(0F, -15F, 0F, 0F, 0.34907F, 0F));
        tree1.addOrReplaceChild("bough_b_1",
                CubeListBuilder.create()
                        .texOffs(424, 297).addBox(-13F, -22F, 0F, 26F, 24F, 1F),
                PartPose.offsetAndRotation(0F, -13F, 0F, 0F, 1.9199F, 0F));
        PartDefinition tree2 = hips.addOrReplaceChild("tree_2",
                CubeListBuilder.create()
                        .texOffs(490, 229).addBox(-2F, -14F, -2F, 4F, 16F, 4F)
                        .texOffs(498, 188).addBox(-1.4F, -24F, -1.4F, 3F, 12F, 3F),
                PartPose.offsetAndRotation(9F, -20F, 8F, 0.069813F, 1.3963F, 0.13963F));
        tree2.addOrReplaceChild("bough_2",
                CubeListBuilder.create()
                        .texOffs(424, 297).addBox(-13F, -22F, 0F, 26F, 24F, 1F),
                PartPose.offsetAndRotation(0F, -15F, 0F, 0F, 0.34907F, 0F));
        tree2.addOrReplaceChild("bough_b_2",
                CubeListBuilder.create()
                        .texOffs(424, 297).addBox(-13F, -22F, 0F, 26F, 24F, 1F),
                PartPose.offsetAndRotation(0F, -13F, 0F, 0F, 1.9199F, 0F));
        PartDefinition neck = chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(176, 82).addBox(-19F, -18F, -18F, 38F, 36F, 22F)
                        .texOffs(220, 297).addBox(-14F, 14F, -16F, 28F, 8F, 18F),
                PartPose.offsetAndRotation(0F, 0F, -22F, 0.45379F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 142).addBox(-16F, -14F, -20F, 32F, 24F, 22F)
                        .texOffs(82, 188).addBox(-20F, -8F, -40F, 40F, 16F, 24F)
                        .texOffs(312, 297).addBox(-17F, -11F, -38F, 34F, 4F, 22F),
                PartPose.offsetAndRotation(0F, 0F, -16F, -0.24435F, 0F, 0F));
        PartDefinition brow = head.addOrReplaceChild("brow",
                CubeListBuilder.create()
                        .texOffs(156, 325).addBox(-18F, -5F, -8F, 36F, 8F, 14F)
                        .texOffs(162, 350).addBox(-13F, -9F, -4F, 26F, 5F, 9F),
                PartPose.offsetAndRotation(0F, -13F, -14F, 0.17453F, 0F, 0F));
        head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(494, 297).addBox(-1F, -2F, -2.5F, 2F, 4F, 5F),
                PartPose.offset(16.6F, -6F, -13F));
        head.addOrReplaceChild("nose_left",
                CubeListBuilder.create()
                        .texOffs(324, 350).addBox(-4F, -3F, -3F, 8F, 5F, 7F),
                PartPose.offsetAndRotation(11F, -10.6F, -36F, 0.13963F, 0.17453F, 0F));
        PartDefinition hornLeft = brow.addOrReplaceChild("horn_left",
                CubeListBuilder.create()
                        .texOffs(462, 265).addBox(0F, -4F, -4F, 14F, 8F, 8F),
                PartPose.offsetAndRotation(16F, -1F, 0F, 0F, 0.24435F, 0.31416F));
        PartDefinition hornBLeft = hornLeft.addOrReplaceChild("horn_b_left",
                CubeListBuilder.create()
                        .texOffs(354, 350).addBox(0F, -3F, -3F, 14F, 6F, 6F),
                PartPose.offsetAndRotation(12F, 0F, 0F, 0F, 0.90757F, 0.17453F));
        hornBLeft.addOrReplaceChild("horn_c_left",
                CubeListBuilder.create()
                        .texOffs(0, 371).addBox(0F, -2F, -2F, 11F, 4F, 4F),
                PartPose.offsetAndRotation(12.6F, 0F, 0F, 0F, 0.59341F, -0.48869F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(448, 350).addBox(0F, -3F, -1F, 13F, 8F, 2F),
                PartPose.offsetAndRotation(15F, -9F, -1F, 0F, -0.41888F, 0.48869F));
        head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(492, 325).addBox(-1F, -2F, -2.5F, 2F, 4F, 5F),
                PartPose.offset(-16.6F, -6F, -13F));
        head.addOrReplaceChild("nose_right",
                CubeListBuilder.create()
                        .texOffs(394, 350).addBox(-4F, -3F, -3F, 8F, 5F, 7F),
                PartPose.offsetAndRotation(-11F, -10.6F, -36F, 0.13963F, -0.17453F, 0F));
        PartDefinition hornRight = brow.addOrReplaceChild("horn_right",
                CubeListBuilder.create()
                        .texOffs(462, 265).addBox(-14F, -4F, -4F, 14F, 8F, 8F),
                PartPose.offsetAndRotation(-16F, -1F, 0F, 0F, -0.24435F, -0.31416F));
        PartDefinition hornBRight = hornRight.addOrReplaceChild("horn_b_right",
                CubeListBuilder.create()
                        .texOffs(354, 350).addBox(-14F, -3F, -3F, 14F, 6F, 6F),
                PartPose.offsetAndRotation(-12F, 0F, 0F, 0F, -0.90757F, -0.17453F));
        hornBRight.addOrReplaceChild("horn_c_right",
                CubeListBuilder.create()
                        .texOffs(0, 371).addBox(-11F, -2F, -2F, 11F, 4F, 4F),
                PartPose.offsetAndRotation(-12.6F, 0F, 0F, 0F, -0.59341F, 0.48869F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(478, 350).addBox(-13F, -3F, -1F, 13F, 8F, 2F),
                PartPose.offsetAndRotation(-15F, -9F, -1F, 0F, 0.41888F, -0.48869F));
        head.addOrReplaceChild("gum",
                CubeListBuilder.create()
                        .texOffs(194, 229).addBox(-17F, 0F, -18F, 34F, 4F, 30F),
                PartPose.offset(0F, 8F, -20F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(296, 82).addBox(-18F, 0F, -37F, 36F, 9F, 38F)
                        .texOffs(0, 229).addBox(-15F, -3F, -34F, 30F, 4F, 32F)
                        .texOffs(304, 265).addBox(-12F, 8F, -30F, 24F, 4F, 26F),
                PartPose.offset(0F, 9F, -2F));
        jaw.addOrReplaceChild("beard",
                CubeListBuilder.create()
                        .texOffs(400, 229).addBox(-14F, 0F, -4F, 28F, 24F, 8F),
                PartPose.offset(0F, 9F, -26F));
        PartDefinition tuskLeft = jaw.addOrReplaceChild("tusk_left",
                CubeListBuilder.create()
                        .texOffs(480, 142).addBox(-3F, -13F, -3F, 6F, 16F, 6F),
                PartPose.offsetAndRotation(15.6F, 0F, -32F, 0.41888F, 0F, 0.24435F));
        tuskLeft.addOrReplaceChild("tusk_b_left",
                CubeListBuilder.create()
                        .texOffs(478, 297).addBox(-2F, -11F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(0F, -12F, 0F, -0.59341F, 0F, -0.17453F));
        PartDefinition tuskRight = jaw.addOrReplaceChild("tusk_right",
                CubeListBuilder.create()
                        .texOffs(480, 142).addBox(-3F, -13F, -3F, 6F, 16F, 6F),
                PartPose.offsetAndRotation(-15.6F, 0F, -32F, 0.41888F, 0F, -0.24435F));
        tuskRight.addOrReplaceChild("tusk_b_right",
                CubeListBuilder.create()
                        .texOffs(478, 297).addBox(-2F, -11F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(0F, -12F, 0F, -0.59341F, 0F, 0.17453F));
        PartDefinition tail0 = hips.addOrReplaceChild("tail_0",
                CubeListBuilder.create()
                        .texOffs(108, 142).addBox(-10F, -10F, -2F, 20F, 20F, 26F),
                PartPose.offsetAndRotation(0F, -6F, 27F, -0.59341F, 0F, 0F));
        PartDefinition tail1 = tail0.addOrReplaceChild("tail_1",
                CubeListBuilder.create()
                        .texOffs(0, 188).addBox(-7.5F, -7.5F, -2F, 15F, 15F, 26F),
                PartPose.offsetAndRotation(0F, 0F, 23F, 0.10472F, 0F, 0F));
        tail1.addOrReplaceChild("frond_1_left",
                CubeListBuilder.create()
                        .texOffs(0, 325).addBox(-8F, 0F, 0F, 16F, 1F, 24F),
                PartPose.offsetAndRotation(5.25F, 0F, 6F, -0.17453F, 0.90757F, 0.27925F));
        tail1.addOrReplaceChild("frond_1_right",
                CubeListBuilder.create()
                        .texOffs(0, 325).addBox(-8F, 0F, 0F, 16F, 1F, 24F),
                PartPose.offsetAndRotation(-5.25F, 0F, 6F, -0.17453F, -0.90757F, -0.27925F));
        tail1.addOrReplaceChild("frond_1_top",
                CubeListBuilder.create()
                        .texOffs(0, 325).addBox(-8F, 0F, 0F, 16F, 1F, 24F),
                PartPose.offsetAndRotation(0F, -7.5F, 4F, 0.41888F, 0F, 0F));
        PartDefinition tail2 = tail1.addOrReplaceChild("tail_2",
                CubeListBuilder.create()
                        .texOffs(124, 229).addBox(-5.5F, -5.5F, -2F, 11F, 11F, 24F),
                PartPose.offsetAndRotation(0F, 0F, 23F, 0.17453F, 0F, 0F));
        tail2.addOrReplaceChild("frond_2_left",
                CubeListBuilder.create()
                        .texOffs(80, 325).addBox(-8F, 0F, 0F, 16F, 1F, 22F),
                PartPose.offsetAndRotation(3.85F, 0F, 6F, -0.17453F, 0.90757F, 0.27925F));
        tail2.addOrReplaceChild("frond_2_right",
                CubeListBuilder.create()
                        .texOffs(80, 325).addBox(-8F, 0F, 0F, 16F, 1F, 22F),
                PartPose.offsetAndRotation(-3.85F, 0F, 6F, -0.17453F, -0.90757F, -0.27925F));
        tail2.addOrReplaceChild("frond_2_top",
                CubeListBuilder.create()
                        .texOffs(80, 325).addBox(-8F, 0F, 0F, 16F, 1F, 22F),
                PartPose.offsetAndRotation(0F, -5.5F, 4F, 0.41888F, 0F, 0F));
        PartDefinition tail3 = tail2.addOrReplaceChild("tail_3",
                CubeListBuilder.create()
                        .texOffs(404, 265).addBox(-3.5F, -3.5F, -2F, 7F, 7F, 22F),
                PartPose.offsetAndRotation(0F, 0F, 21F, 0.20944F, 0F, 0F));
        tail3.addOrReplaceChild("frond_3_left",
                CubeListBuilder.create()
                        .texOffs(64, 350).addBox(-8F, 0F, 0F, 16F, 1F, 20F),
                PartPose.offsetAndRotation(2.45F, 0F, 6F, -0.17453F, 0.90757F, 0.27925F));
        tail3.addOrReplaceChild("frond_3_right",
                CubeListBuilder.create()
                        .texOffs(64, 350).addBox(-8F, 0F, 0F, 16F, 1F, 20F),
                PartPose.offsetAndRotation(-2.45F, 0F, 6F, -0.17453F, -0.90757F, -0.27925F));
        tail3.addOrReplaceChild("frond_3_top",
                CubeListBuilder.create()
                        .texOffs(64, 350).addBox(-8F, 0F, 0F, 16F, 1F, 20F),
                PartPose.offsetAndRotation(0F, -3.5F, 4F, 0.41888F, 0F, 0F));
        PartDefinition fLeft = chest.addOrReplaceChild("f_left",
                CubeListBuilder.create()
                        .texOffs(0, 82).addBox(-10F, -10F, -12F, 20F, 36F, 24F),
                PartPose.offset(19F, 10F, -10F));
        PartDefinition fLowLeft = fLeft.addOrReplaceChild("f_low_left",
                CubeListBuilder.create()
                        .texOffs(444, 82).addBox(-8F, -4F, -9F, 16F, 27F, 18F)
                        .texOffs(232, 350).addBox(-8.6F, -5F, -10F, 17F, 8F, 6F),
                PartPose.offset(0F, 24F, 0F));
        fLowLeft.addOrReplaceChild("f_foot_left",
                CubeListBuilder.create()
                        .texOffs(124, 265).addBox(-11F, -4F, -12F, 22F, 8F, 23F)
                        .texOffs(424, 350).addBox(-10F, -2F, -16F, 6F, 6F, 6F)
                        .texOffs(424, 350).addBox(-3F, -2F, -16F, 6F, 6F, 6F)
                        .texOffs(424, 350).addBox(4F, -2F, -16F, 6F, 6F, 6F),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition hLeft = hips.addOrReplaceChild("h_left",
                CubeListBuilder.create()
                        .texOffs(88, 82).addBox(-10F, -10F, -12F, 20F, 36F, 24F),
                PartPose.offset(17F, 10F, 12F));
        PartDefinition hLowLeft = hLeft.addOrReplaceChild("h_low_left",
                CubeListBuilder.create()
                        .texOffs(200, 142).addBox(-8F, -4F, -9F, 16F, 27F, 18F)
                        .texOffs(278, 350).addBox(-8.6F, -5F, -10F, 17F, 8F, 6F),
                PartPose.offset(0F, 24F, 0F));
        hLowLeft.addOrReplaceChild("h_foot_left",
                CubeListBuilder.create()
                        .texOffs(214, 265).addBox(-11F, -4F, -12F, 22F, 8F, 23F)
                        .texOffs(424, 350).addBox(-10F, -2F, -16F, 6F, 6F, 6F)
                        .texOffs(424, 350).addBox(-3F, -2F, -16F, 6F, 6F, 6F)
                        .texOffs(424, 350).addBox(4F, -2F, -16F, 6F, 6F, 6F),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition fRight = chest.addOrReplaceChild("f_right",
                CubeListBuilder.create()
                        .texOffs(0, 82).addBox(-10F, -10F, -12F, 20F, 36F, 24F),
                PartPose.offset(-19F, 10F, -10F));
        PartDefinition fLowRight = fRight.addOrReplaceChild("f_low_right",
                CubeListBuilder.create()
                        .texOffs(444, 82).addBox(-8F, -4F, -9F, 16F, 27F, 18F)
                        .texOffs(232, 350).addBox(-8.6F, -5F, -10F, 17F, 8F, 6F),
                PartPose.offset(0F, 24F, 0F));
        fLowRight.addOrReplaceChild("f_foot_right",
                CubeListBuilder.create()
                        .texOffs(124, 265).addBox(-11F, -4F, -12F, 22F, 8F, 23F)
                        .texOffs(424, 350).addBox(-10F, -2F, -16F, 6F, 6F, 6F)
                        .texOffs(424, 350).addBox(-3F, -2F, -16F, 6F, 6F, 6F)
                        .texOffs(424, 350).addBox(4F, -2F, -16F, 6F, 6F, 6F),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition hRight = hips.addOrReplaceChild("h_right",
                CubeListBuilder.create()
                        .texOffs(88, 82).addBox(-10F, -10F, -12F, 20F, 36F, 24F),
                PartPose.offset(-17F, 10F, 12F));
        PartDefinition hLowRight = hRight.addOrReplaceChild("h_low_right",
                CubeListBuilder.create()
                        .texOffs(200, 142).addBox(-8F, -4F, -9F, 16F, 27F, 18F)
                        .texOffs(278, 350).addBox(-8.6F, -5F, -10F, 17F, 8F, 6F),
                PartPose.offset(0F, 24F, 0F));
        hLowRight.addOrReplaceChild("h_foot_right",
                CubeListBuilder.create()
                        .texOffs(214, 265).addBox(-11F, -4F, -12F, 22F, 8F, 23F)
                        .texOffs(424, 350).addBox(-10F, -2F, -16F, 6F, 6F, 6F)
                        .texOffs(424, 350).addBox(-3F, -2F, -16F, 6F, 6F, 6F)
                        .texOffs(424, 350).addBox(4F, -2F, -16F, 6F, 6F, 6F),
                PartPose.offset(0F, 24F, 0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
