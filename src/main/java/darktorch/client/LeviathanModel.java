// Written by tools/sculpt.py from tools/creatures/leviathan.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** His eyes are like the eyelids of the morning. */
public class LeviathanModel extends EntityModel<LivingEntityRenderState> {
    public LeviathanModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("link_0",
                CubeListBuilder.create()
                        .texOffs(652, 195).addBox(-9.5F, -6.84F, -1F, 19F, 14F, 18F)
                        .texOffs(762, 154).addBox(-7.22F, -9.5F, -1F, 14F, 19F, 18F)
                        .texOffs(0, 260).addBox(-2F, -11.9F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, -24.5F));
        root.addOrReplaceChild("link_1",
                CubeListBuilder.create()
                        .texOffs(406, 195).addBox(-10.5F, -7.56F, -1F, 21F, 15F, 18F)
                        .texOffs(528, 154).addBox(-7.98F, -10.5F, -1F, 16F, 21F, 18F)
                        .texOffs(44, 260).addBox(-2F, -12.9F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, -9F));
        root.addOrReplaceChild("link_2",
                CubeListBuilder.create()
                        .texOffs(182, 195).addBox(-12F, -8.64F, -1F, 24F, 17F, 18F)
                        .texOffs(394, 106).addBox(-9.12F, -12F, -1F, 18F, 24F, 18F)
                        .texOffs(88, 260).addBox(-2F, -14.4F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 6.5F));
        PartDefinition link3 = root.addOrReplaceChild("link_3",
                CubeListBuilder.create()
                        .texOffs(826, 154).addBox(-13.5F, -9.72F, -1F, 27F, 19F, 18F)
                        .texOffs(242, 106).addBox(-10.26F, -13.5F, -1F, 21F, 27F, 18F)
                        .texOffs(132, 260).addBox(-2F, -15.9F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 22F));
        PartDefinition link4 = root.addOrReplaceChild("link_4",
                CubeListBuilder.create()
                        .texOffs(178, 154).addBox(-15F, -10.8F, -1F, 30F, 22F, 18F)
                        .texOffs(0, 106).addBox(-11.4F, -15F, -1F, 23F, 30F, 18F)
                        .texOffs(176, 260).addBox(-2F, -17.4F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 37.5F));
        root.addOrReplaceChild("link_5",
                CubeListBuilder.create()
                        .texOffs(878, 106).addBox(-16F, -11.52F, -1F, 32F, 23F, 18F)
                        .texOffs(798, 0).addBox(-12.16F, -16F, -1F, 24F, 32F, 18F)
                        .texOffs(220, 260).addBox(-2F, -18.4F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 53F));
        root.addOrReplaceChild("link_6",
                CubeListBuilder.create()
                        .texOffs(466, 106).addBox(-16.5F, -11.88F, -1F, 33F, 24F, 18F)
                        .texOffs(528, 0).addBox(-12.54F, -16.5F, -1F, 25F, 33F, 18F)
                        .texOffs(264, 260).addBox(-2F, -18.9F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 68.5F));
        root.addOrReplaceChild("link_7",
                CubeListBuilder.create()
                        .texOffs(568, 106).addBox(-17F, -12.24F, -1F, 34F, 24F, 18F)
                        .texOffs(352, 0).addBox(-12.92F, -17F, -1F, 26F, 34F, 18F)
                        .texOffs(308, 260).addBox(-2F, -19.4F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 84F));
        PartDefinition link8 = root.addOrReplaceChild("link_8",
                CubeListBuilder.create()
                        .texOffs(672, 106).addBox(-17F, -12.24F, -1F, 34F, 24F, 18F)
                        .texOffs(440, 0).addBox(-12.92F, -17F, -1F, 26F, 34F, 18F)
                        .texOffs(352, 260).addBox(-2F, -19.4F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 99.5F));
        root.addOrReplaceChild("link_9",
                CubeListBuilder.create()
                        .texOffs(776, 106).addBox(-16.5F, -11.88F, -1F, 33F, 24F, 18F)
                        .texOffs(614, 0).addBox(-12.54F, -16.5F, -1F, 25F, 33F, 18F)
                        .texOffs(396, 260).addBox(-2F, -18.9F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 115F));
        root.addOrReplaceChild("link_10",
                CubeListBuilder.create()
                        .texOffs(0, 154).addBox(-16F, -11.52F, -1F, 32F, 23F, 18F)
                        .texOffs(882, 0).addBox(-12.16F, -16F, -1F, 24F, 32F, 18F)
                        .texOffs(440, 260).addBox(-2F, -18.4F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 130.5F));
        PartDefinition link11 = root.addOrReplaceChild("link_11",
                CubeListBuilder.create()
                        .texOffs(274, 154).addBox(-15F, -10.8F, -1F, 30F, 22F, 18F)
                        .texOffs(82, 106).addBox(-11.4F, -15F, -1F, 23F, 30F, 18F)
                        .texOffs(484, 260).addBox(-2F, -17.4F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 146F));
        PartDefinition link12 = root.addOrReplaceChild("link_12",
                CubeListBuilder.create()
                        .texOffs(670, 154).addBox(-14F, -10.08F, -1F, 28F, 20F, 18F)
                        .texOffs(164, 106).addBox(-10.64F, -14F, -1F, 21F, 28F, 18F)
                        .texOffs(528, 260).addBox(-2F, -16.4F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 161.5F));
        root.addOrReplaceChild("link_13",
                CubeListBuilder.create()
                        .texOffs(0, 195).addBox(-12.5F, -9F, -1F, 25F, 18F, 18F)
                        .texOffs(320, 106).addBox(-9.5F, -12.5F, -1F, 19F, 25F, 18F)
                        .texOffs(572, 260).addBox(-2F, -14.9F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 177F));
        root.addOrReplaceChild("link_14",
                CubeListBuilder.create()
                        .texOffs(266, 195).addBox(-11F, -7.92F, -1F, 22F, 16F, 18F)
                        .texOffs(370, 154).addBox(-8.36F, -11F, -1F, 17F, 22F, 18F)
                        .texOffs(616, 260).addBox(-2F, -13.4F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 192.5F));
        root.addOrReplaceChild("link_15",
                CubeListBuilder.create()
                        .texOffs(726, 195).addBox(-9.5F, -6.84F, -1F, 19F, 14F, 18F)
                        .texOffs(916, 154).addBox(-7.22F, -9.5F, -1F, 14F, 19F, 18F)
                        .texOffs(660, 260).addBox(-2F, -11.9F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 208F));
        PartDefinition link16 = root.addOrReplaceChild("link_16",
                CubeListBuilder.create()
                        .texOffs(940, 195).addBox(-8F, -5.76F, -1F, 16F, 12F, 18F)
                        .texOffs(346, 195).addBox(-6.08F, -8F, -1F, 12F, 16F, 18F)
                        .texOffs(704, 260).addBox(-2F, -10.4F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 223.5F));
        root.addOrReplaceChild("link_17",
                CubeListBuilder.create()
                        .texOffs(106, 231).addBox(-6.5F, -4.68F, -1F, 13F, 9F, 18F)
                        .texOffs(800, 195).addBox(-4.94F, -6.5F, -1F, 10F, 13F, 18F)
                        .texOffs(748, 260).addBox(-2F, -8.9F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 239F));
        root.addOrReplaceChild("link_18",
                CubeListBuilder.create()
                        .texOffs(272, 231).addBox(-5.5F, -3.96F, -1F, 11F, 8F, 18F)
                        .texOffs(0, 231).addBox(-4.18F, -5.5F, -1F, 8F, 11F, 18F)
                        .texOffs(792, 260).addBox(-2F, -7.9F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 254.5F));
        root.addOrReplaceChild("link_19",
                CubeListBuilder.create()
                        .texOffs(784, 231).addBox(-4.5F, -3.24F, -1F, 9F, 6F, 18F)
                        .texOffs(168, 231).addBox(-3.42F, -4.5F, -1F, 7F, 9F, 18F)
                        .texOffs(836, 260).addBox(-2F, -6.9F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 270F));
        PartDefinition link20 = root.addOrReplaceChild("link_20",
                CubeListBuilder.create()
                        .texOffs(908, 231).addBox(-3.5F, -2.52F, -1F, 7F, 5F, 18F)
                        .texOffs(330, 231).addBox(-2.66F, -3.5F, -1F, 5F, 7F, 18F)
                        .texOffs(880, 260).addBox(-2F, -5.9F, -1F, 4F, 3F, 18F),
                PartPose.offset(0F, -2F, 285.5F));
        link4.addOrReplaceChild("back_0",
                CubeListBuilder.create()
                        .texOffs(200, 0).addBox(-1.5F, -38F, -20F, 3F, 38F, 40F)
                        .texOffs(596, 154).addBox(-2.5F, -7F, -18F, 5F, 7F, 32F),
                PartPose.offsetAndRotation(0F, -12F, 8F, -0.069813F, 0F, 0F));
        link8.addOrReplaceChild("back_1",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.5F, -54F, -26F, 3F, 54F, 52F)
                        .texOffs(700, 0).addBox(-2.5F, -7F, -24F, 5F, 7F, 44F),
                PartPose.offsetAndRotation(0F, -14F, 8F, -0.069813F, 0F, 0F));
        link12.addOrReplaceChild("back_2",
                CubeListBuilder.create()
                        .texOffs(110, 0).addBox(-1.5F, -40F, -21F, 3F, 40F, 42F)
                        .texOffs(100, 154).addBox(-2.5F, -7F, -19F, 5F, 7F, 34F),
                PartPose.offsetAndRotation(0F, -11F, 8F, -0.069813F, 0F, 0F));
        link16.addOrReplaceChild("back_3",
                CubeListBuilder.create()
                        .texOffs(286, 0).addBox(-1.5F, -26F, -15F, 3F, 26F, 30F)
                        .texOffs(52, 231).addBox(-2.5F, -7F, -13F, 5F, 7F, 22F),
                PartPose.offsetAndRotation(0F, -5F, 8F, -0.069813F, 0F, 0F));
        link3.addOrReplaceChild("fin_3_left",
                CubeListBuilder.create()
                        .texOffs(376, 231).addBox(0F, -1F, -4F, 34F, 1F, 24F)
                        .texOffs(558, 281).addBox(0F, -2.4F, -5F, 30F, 4F, 5F),
                PartPose.offsetAndRotation(12.42F, 6F, 6F, 0F, -0.48869F, 0.41888F));
        link3.addOrReplaceChild("fin_3_right",
                CubeListBuilder.create()
                        .texOffs(492, 231).addBox(-34F, -1F, -4F, 34F, 1F, 24F)
                        .texOffs(558, 281).addBox(-30F, -2.4F, -5F, 30F, 4F, 5F),
                PartPose.offsetAndRotation(-12.42F, 6F, 6F, 0F, 0.48869F, -0.41888F));
        link11.addOrReplaceChild("fin_11_left",
                CubeListBuilder.create()
                        .texOffs(0, 281).addBox(0F, -1F, -4F, 24F, 1F, 18F)
                        .texOffs(628, 281).addBox(0F, -2.4F, -5F, 20F, 4F, 5F),
                PartPose.offsetAndRotation(13.8F, 6F, 6F, 0F, -0.48869F, 0.41888F));
        link11.addOrReplaceChild("fin_11_right",
                CubeListBuilder.create()
                        .texOffs(84, 281).addBox(-24F, -1F, -4F, 24F, 1F, 18F)
                        .texOffs(628, 281).addBox(-20F, -2.4F, -5F, 20F, 4F, 5F),
                PartPose.offsetAndRotation(-13.8F, 6F, 6F, 0F, 0.48869F, -0.41888F));
        link20.addOrReplaceChild("fluke",
                CubeListBuilder.create()
                        .texOffs(980, 154).addBox(-1F, -4F, -1F, 2F, 8F, 16F)
                        .texOffs(608, 231).addBox(0F, -0.6F, 2F, 20F, 1F, 24F)
                        .texOffs(696, 231).addBox(-20F, -0.6F, 2F, 20F, 1F, 24F),
                PartPose.offset(0F, 0F, 15F));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(440, 154).addBox(-11F, -10F, -14F, 22F, 18F, 22F)
                        .texOffs(484, 195).addBox(-9.6F, -5F, -34F, 19F, 11F, 22F)
                        .texOffs(838, 231).addBox(-7.4F, -8F, -31F, 15F, 4F, 20F)
                        .texOffs(230, 281).addBox(-8.4F, -3.6F, -42F, 17F, 9F, 9F)
                        .texOffs(958, 231).addBox(-6F, -13F, -10F, 12F, 4F, 18F),
                PartPose.offset(0F, -2F, -34F));
        head.addOrReplaceChild("fangs",
                CubeListBuilder.create()
                        .texOffs(856, 195).addBox(-8F, 0F, -15.4F, 16F, 5F, 26F),
                PartPose.offset(0F, 5F, -26F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(86, 195).addBox(-9F, 0F, -27F, 18F, 6F, 30F)
                        .texOffs(484, 281).addBox(-7F, 1F, -35F, 14F, 5F, 9F),
                PartPose.offset(0F, 5F, -6F));
        jaw.addOrReplaceChild("teeth",
                CubeListBuilder.create()
                        .texOffs(566, 195).addBox(-7.4F, -4F, -34F, 15F, 5F, 28F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("brow_left",
                CubeListBuilder.create()
                        .texOffs(924, 260).addBox(-3F, -3F, -8F, 6F, 5F, 15F),
                PartPose.offsetAndRotation(9.6F, -6.6F, -13F, 0.10472F, -0.13963F, 0.20944F));
        head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(282, 281).addBox(-1F, -3F, -4.5F, 2F, 8F, 9F),
                PartPose.offset(11F, -3F, -13F));
        head.addOrReplaceChild("lid_left",
                CubeListBuilder.create()
                        .texOffs(996, 0).addBox(-1F, 0F, -5F, 2F, 9F, 10F),
                PartPose.offset(11.5F, -7F, -13F));
        PartDefinition hornLeft = head.addOrReplaceChild("horn_left",
                CubeListBuilder.create()
                        .texOffs(168, 281).addBox(-2.5F, -2.5F, -2F, 5F, 5F, 14F),
                PartPose.offsetAndRotation(8F, -9F, 2F, 0.48869F, 0.34907F, 0F));
        PartDefinition hornBLeft = hornLeft.addOrReplaceChild("horn_b_left",
                CubeListBuilder.create()
                        .texOffs(304, 281).addBox(-2F, -2F, -1F, 4F, 4F, 13F),
                PartPose.offsetAndRotation(0F, 0F, 11F, -0.38397F, -0.24435F, 0F));
        hornBLeft.addOrReplaceChild("horn_c_left",
                CubeListBuilder.create()
                        .texOffs(530, 281).addBox(-1F, -1F, -1F, 2F, 2F, 12F),
                PartPose.offsetAndRotation(0F, 0F, 11F, -0.45379F, -0.24435F, 0F));
        head.addOrReplaceChild("frill_left",
                CubeListBuilder.create()
                        .texOffs(966, 0).addBox(-0.5F, -9F, -1F, 1F, 20F, 14F),
                PartPose.offsetAndRotation(10F, 1F, 4F, 0F, 0.59341F, 0F));
        PartDefinition barb0Left = head.addOrReplaceChild("barb_0_left",
                CubeListBuilder.create()
                        .texOffs(360, 281).addBox(-1F, -1F, 0F, 2F, 2F, 14F),
                PartPose.offsetAndRotation(7.4F, 3F, -38F, -0.10472F, 0.41888F, 0F));
        barb0Left.addOrReplaceChild("barb_1_left",
                CubeListBuilder.create()
                        .texOffs(424, 281).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 13F, -0.10472F, -0.41888F, 0F));
        head.addOrReplaceChild("brow_right",
                CubeListBuilder.create()
                        .texOffs(966, 260).addBox(-3F, -3F, -8F, 6F, 5F, 15F),
                PartPose.offsetAndRotation(-9.6F, -6.6F, -13F, 0.10472F, 0.13963F, -0.20944F));
        head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(338, 281).addBox(-1F, -3F, -4.5F, 2F, 8F, 9F),
                PartPose.offset(-11F, -3F, -13F));
        head.addOrReplaceChild("lid_right",
                CubeListBuilder.create()
                        .texOffs(206, 281).addBox(-1F, 0F, -5F, 2F, 9F, 10F),
                PartPose.offset(-11.5F, -7F, -13F));
        PartDefinition hornRight = head.addOrReplaceChild("horn_right",
                CubeListBuilder.create()
                        .texOffs(168, 281).addBox(-2.5F, -2.5F, -2F, 5F, 5F, 14F),
                PartPose.offsetAndRotation(-8F, -9F, 2F, 0.48869F, -0.34907F, 0F));
        PartDefinition hornBRight = hornRight.addOrReplaceChild("horn_b_right",
                CubeListBuilder.create()
                        .texOffs(304, 281).addBox(-2F, -2F, -1F, 4F, 4F, 13F),
                PartPose.offsetAndRotation(0F, 0F, 11F, -0.38397F, 0.24435F, 0F));
        hornBRight.addOrReplaceChild("horn_c_right",
                CubeListBuilder.create()
                        .texOffs(530, 281).addBox(-1F, -1F, -1F, 2F, 2F, 12F),
                PartPose.offsetAndRotation(0F, 0F, 11F, -0.45379F, 0.24435F, 0F));
        head.addOrReplaceChild("frill_right",
                CubeListBuilder.create()
                        .texOffs(978, 106).addBox(-0.5F, -9F, -1F, 1F, 20F, 14F),
                PartPose.offsetAndRotation(-10F, 1F, 4F, 0F, -0.59341F, 0F));
        PartDefinition barb0Right = head.addOrReplaceChild("barb_0_right",
                CubeListBuilder.create()
                        .texOffs(392, 281).addBox(-1F, -1F, 0F, 2F, 2F, 14F),
                PartPose.offsetAndRotation(-7.4F, 3F, -38F, -0.10472F, -0.41888F, 0F));
        barb0Right.addOrReplaceChild("barb_1_right",
                CubeListBuilder.create()
                        .texOffs(454, 281).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 13F, -0.10472F, 0.41888F, 0F));
        PartDefinition hook = jaw.addOrReplaceChild("hook",
                CubeListBuilder.create()
                        .texOffs(1008, 106).addBox(-2F, -1F, -1F, 2F, 9F, 2F)
                        .texOffs(678, 281).addBox(-2F, 7F, -1F, 2F, 2F, 7F)
                        .texOffs(1016, 106).addBox(-2F, 3F, 5F, 2F, 5F, 2F),
                PartPose.offset(-9F, 2F, -20F));
        hook.addOrReplaceChild("line",
                CubeListBuilder.create()
                        .texOffs(218, 231).addBox(-0.5F, -1F, 0F, 1F, 1F, 26F),
                PartPose.offsetAndRotation(-1F, -1F, 0F, 0.10472F, -0.24435F, 0F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
}
