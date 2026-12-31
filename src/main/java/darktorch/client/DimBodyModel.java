// Written by tools/sculpt.py from tools/creatures/garden_dim_dim.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A Dim (the Dark Room spec, section 2): every torso, belly, head and tuft. DimLook chooses and moves them. */
public class DimBodyModel extends EntityModel<LivingEntityRenderState> {
    public DimBodyModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("torso_long2",
                CubeListBuilder.create()
                        .texOffs(380, 221).addBox(-5F, -2F, -6.5F, 10F, 2F, 13F)
                        .texOffs(606, 279).addBox(-7F, -2F, -4.5F, 14F, 2F, 9F)
                        .texOffs(762, 0).addBox(-4F, -16F, -6F, 8F, 14F, 12F)
                        .texOffs(550, 83).addBox(-6F, -16F, -4F, 12F, 14F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_long1",
                CubeListBuilder.create()
                        .texOffs(708, 188).addBox(-6F, -2F, -7F, 12F, 2F, 14F)
                        .texOffs(350, 266).addBox(-8F, -2F, -5F, 16F, 2F, 10F)
                        .texOffs(802, 0).addBox(-5F, -14F, -7F, 10F, 12F, 14F)
                        .texOffs(590, 83).addBox(-7F, -14F, -5F, 14F, 12F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_plain",
                CubeListBuilder.create()
                        .texOffs(874, 169).addBox(-7F, -1F, -8F, 14F, 1F, 16F)
                        .texOffs(556, 252).addBox(-9F, -1F, -6F, 18F, 1F, 12F)
                        .texOffs(850, 0).addBox(-8F, -9F, -9F, 16F, 8F, 18F)
                        .texOffs(638, 83).addBox(-10F, -9F, -7F, 20F, 8F, 14F)
                        .texOffs(196, 169).addBox(-7F, -11F, -8F, 14F, 2F, 16F)
                        .texOffs(684, 237).addBox(-9F, -11F, -6F, 18F, 2F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_round1",
                CubeListBuilder.create()
                        .texOffs(256, 169).addBox(-9F, -1F, -8.5F, 18F, 1F, 17F)
                        .texOffs(744, 237).addBox(-11F, -1F, -6.5F, 22F, 1F, 13F)
                        .texOffs(400, 128).addBox(-10F, -2F, -9.5F, 20F, 1F, 19F)
                        .texOffs(760, 188).addBox(-12F, -2F, -7.5F, 24F, 1F, 15F)
                        .texOffs(230, 0).addBox(-11F, -10F, -10F, 22F, 8F, 20F)
                        .texOffs(116, 58).addBox(-13F, -10F, -8F, 26F, 8F, 16F)
                        .texOffs(478, 128).addBox(-9F, -12F, -9F, 18F, 2F, 18F)
                        .texOffs(838, 188).addBox(-11F, -12F, -7F, 22F, 2F, 14F)
                        .texOffs(934, 169).addBox(-7F, -13F, -8F, 14F, 1F, 16F)
                        .texOffs(616, 252).addBox(-9F, -13F, -6F, 18F, 1F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_round2",
                CubeListBuilder.create()
                        .texOffs(946, 128).addBox(-10F, -1F, -9F, 20F, 1F, 18F)
                        .texOffs(426, 221).addBox(-12F, -1F, -7F, 24F, 1F, 14F)
                        .texOffs(364, 106).addBox(-11F, -2F, -10F, 22F, 1F, 20F)
                        .texOffs(0, 188).addBox(-13F, -2F, -8F, 26F, 1F, 16F)
                        .texOffs(0, 0).addBox(-12F, -12F, -11F, 24F, 10F, 22F)
                        .texOffs(314, 0).addBox(-14F, -12F, -9F, 28F, 10F, 18F)
                        .texOffs(448, 106).addBox(-10F, -14F, -9.5F, 20F, 2F, 19F)
                        .texOffs(84, 188).addBox(-12F, -14F, -7.5F, 24F, 2F, 15F)
                        .texOffs(162, 188).addBox(-7F, -15F, -8F, 14F, 1F, 16F)
                        .texOffs(676, 252).addBox(-9F, -15F, -6F, 18F, 1F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_long2",
                CubeListBuilder.create()
                        .texOffs(1002, 221).addBox(-3F, -11F, -7F, 6F, 11F, 1F)
                        .texOffs(0, 338).addBox(-2F, -12F, -7F, 4F, 1F, 1F)
                        .texOffs(1018, 333).addBox(-1F, -13F, -7F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_long1",
                CubeListBuilder.create()
                        .texOffs(388, 291).addBox(-3F, -9F, -8F, 6F, 9F, 1F)
                        .texOffs(10, 338).addBox(-2F, -10F, -8F, 4F, 1F, 1F)
                        .texOffs(20, 338).addBox(-1F, -11F, -8F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_plain",
                CubeListBuilder.create()
                        .texOffs(248, 320).addBox(-6F, -5F, -10F, 12F, 5F, 1F)
                        .texOffs(626, 333).addBox(-5F, -7F, -10F, 10F, 2F, 1F)
                        .texOffs(26, 338).addBox(-3F, -8F, -10F, 6F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_round1",
                CubeListBuilder.create()
                        .texOffs(664, 302).addBox(-9F, -7F, -11F, 18F, 7F, 1F)
                        .texOffs(648, 333).addBox(-8F, -9F, -11F, 16F, 2F, 1F)
                        .texOffs(40, 338).addBox(-6F, -10F, -11F, 12F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_round2",
                CubeListBuilder.create()
                        .texOffs(402, 291).addBox(-10F, -9F, -12F, 20F, 9F, 1F)
                        .texOffs(682, 333).addBox(-9F, -11F, -12F, 18F, 2F, 1F)
                        .texOffs(66, 338).addBox(-7F, -12F, -12F, 14F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_stub",
                CubeListBuilder.create()
                        .texOffs(282, 32).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(526, 106).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(502, 221).addBox(-7F, 2F, -7F, 14F, 1F, 14F)
                        .texOffs(736, 252).addBox(-8F, 2F, -6F, 16F, 1F, 12F)
                        .texOffs(792, 252).addBox(-5F, 1F, -6F, 10F, 1F, 12F)
                        .texOffs(100, 302).addBox(-7F, 1F, -4F, 14F, 1F, 8F)
                        .texOffs(144, 302).addBox(-3F, 0F, -4F, 6F, 1F, 8F)
                        .texOffs(194, 327).addBox(-5F, 0F, -2F, 10F, 1F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_fork",
                CubeListBuilder.create()
                        .texOffs(706, 83).addBox(-8F, 6F, -8F, 16F, 6F, 16F)
                        .texOffs(326, 169).addBox(-10F, 6F, -6F, 20F, 6F, 12F)
                        .texOffs(550, 128).addBox(-7F, 2F, -8F, 14F, 4F, 16F)
                        .texOffs(910, 188).addBox(-9F, 2F, -6F, 18F, 4F, 12F)
                        .texOffs(814, 237).addBox(-5F, 0F, -6F, 10F, 2F, 12F)
                        .texOffs(444, 291).addBox(-7F, 0F, -4F, 14F, 2F, 8F)
                        .texOffs(488, 291).addBox(-3F, -2F, -4F, 6F, 2F, 8F)
                        .texOffs(274, 320).addBox(-5F, -2F, -2F, 10F, 2F, 4F)
                        .texOffs(702, 302).addBox(-2F, -4F, -3F, 4F, 2F, 6F)
                        .texOffs(302, 320).addBox(-3F, -4F, -2F, 6F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_fan",
                CubeListBuilder.create()
                        .texOffs(0, 205).addBox(-8F, 10F, -7F, 16F, 2F, 14F)
                        .texOffs(402, 266).addBox(-10F, 10F, -5F, 20F, 2F, 10F)
                        .texOffs(390, 169).addBox(-11F, 8F, -8F, 22F, 2F, 16F)
                        .texOffs(858, 237).addBox(-13F, 8F, -6F, 26F, 2F, 12F)
                        .texOffs(586, 106).addBox(-13F, 3F, -8F, 26F, 5F, 16F)
                        .texOffs(222, 188).addBox(-15F, 3F, -6F, 30F, 5F, 12F)
                        .texOffs(60, 205).addBox(-11F, 1F, -7F, 22F, 2F, 14F)
                        .texOffs(462, 266).addBox(-13F, 1F, -5F, 26F, 2F, 10F)
                        .texOffs(652, 279).addBox(-7F, 0F, -5F, 14F, 1F, 10F)
                        .texOffs(338, 312).addBox(-9F, 0F, -3F, 18F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_vee",
                CubeListBuilder.create()
                        .texOffs(342, 32).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(758, 58).addBox(-8F, 3F, -7F, 16F, 9F, 14F)
                        .texOffs(970, 188).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(534, 266).addBox(-7F, 1F, -5F, 14F, 2F, 10F)
                        .texOffs(700, 279).addBox(-2F, 0F, -5F, 4F, 1F, 10F)
                        .texOffs(386, 312).addBox(-4F, 0F, -3F, 8F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_hoop",
                CubeListBuilder.create()
                        .texOffs(406, 0).addBox(-9F, 0F, -8F, 18F, 12F, 16F)
                        .texOffs(918, 0).addBox(-10F, 0F, -7F, 20F, 12F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_stair",
                CubeListBuilder.create()
                        .texOffs(818, 58).addBox(-10F, 3F, -7F, 7F, 9F, 14F)
                        .texOffs(134, 0).addBox(-3F, -1F, -8F, 6F, 13F, 16F)
                        .texOffs(92, 0).addBox(3F, -5F, -7F, 7F, 17F, 14F)
                        .texOffs(402, 32).addBox(-9F, 3F, -8F, 18F, 9F, 16F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_plume",
                CubeListBuilder.create()
                        .texOffs(860, 58).addBox(-9F, 5F, -8F, 18F, 7F, 16F)
                        .texOffs(88, 149).addBox(-11F, 5F, -6F, 22F, 7F, 12F)
                        .texOffs(156, 149).addBox(-8F, 2F, -8F, 16F, 3F, 16F)
                        .texOffs(558, 221).addBox(-10F, 2F, -6F, 20F, 3F, 12F)
                        .texOffs(836, 252).addBox(-5F, 1F, -6F, 10F, 1F, 12F)
                        .texOffs(172, 302).addBox(-7F, 1F, -4F, 14F, 1F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_spire",
                CubeListBuilder.create()
                        .texOffs(200, 58).addBox(-6F, 4F, -8F, 12F, 8F, 16F)
                        .texOffs(770, 83).addBox(-7F, 4F, -7F, 14F, 8F, 14F)
                        .texOffs(934, 237).addBox(-4.5F, 2F, -6F, 9F, 2F, 12F)
                        .texOffs(582, 266).addBox(-5.5F, 2F, -5F, 11F, 2F, 10F)
                        .texOffs(728, 279).addBox(-3F, 0F, -4.5F, 6F, 2F, 9F)
                        .texOffs(216, 302).addBox(-4F, 0F, -3.5F, 8F, 2F, 7F)
                        .texOffs(246, 302).addBox(-2F, -2F, -3.5F, 4F, 2F, 7F)
                        .texOffs(414, 312).addBox(-3F, -2F, -2.5F, 6F, 2F, 5F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_crown",
                CubeListBuilder.create()
                        .texOffs(542, 0).addBox(-8F, 1F, -8F, 16F, 11F, 16F)
                        .texOffs(928, 58).addBox(-10F, 1F, -6F, 20F, 11F, 12F)
                        .texOffs(622, 221).addBox(-7F, 0F, -7F, 14F, 1F, 14F)
                        .texOffs(758, 279).addBox(-9F, 0F, -5F, 18F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_fin",
                CubeListBuilder.create()
                        .texOffs(132, 205).addBox(-6F, 10F, -7F, 12F, 2F, 14F)
                        .texOffs(624, 266).addBox(-8F, 10F, -5F, 16F, 2F, 10F)
                        .texOffs(0, 83).addBox(-7F, 3F, -8F, 14F, 7F, 16F)
                        .texOffs(220, 149).addBox(-9F, 3F, -6F, 18F, 7F, 12F)
                        .texOffs(184, 205).addBox(-6F, 1F, -7F, 12F, 2F, 14F)
                        .texOffs(676, 266).addBox(-8F, 1F, -5F, 16F, 2F, 10F)
                        .texOffs(814, 279).addBox(-3F, 0F, -5F, 6F, 1F, 10F)
                        .texOffs(436, 312).addBox(-5F, 0F, -3F, 10F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_cap",
                CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-6F, 2F, -8F, 12F, 10F, 16F)
                        .texOffs(256, 58).addBox(-7F, 2F, -7F, 14F, 10F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_grin",
                CubeListBuilder.create()
                        .texOffs(56, 32).addBox(-4.5F, 3F, -8F, 9F, 10F, 16F)
                        .texOffs(826, 83).addBox(-6.5F, 3F, -6F, 13F, 10F, 12F)
                        .texOffs(982, 149).addBox(-3.5F, 0F, -7F, 7F, 3F, 14F)
                        .texOffs(880, 252).addBox(-5.5F, 0F, -5F, 11F, 3F, 10F)
                        .texOffs(60, 83).addBox(-13.5F, 4F, -7F, 7F, 9F, 14F)
                        .texOffs(678, 221).addBox(-13.5F, 1F, -6F, 6F, 3F, 12F)
                        .texOffs(102, 83).addBox(6.5F, 4F, -7F, 7F, 9F, 14F)
                        .texOffs(714, 221).addBox(7.5F, 1F, -6F, 6F, 3F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_croak",
                CubeListBuilder.create()
                        .texOffs(236, 205).addBox(-9F, 10F, -7F, 18F, 2F, 14F)
                        .texOffs(728, 266).addBox(-11F, 10F, -5F, 22F, 2F, 10F)
                        .texOffs(144, 83).addBox(-11F, 3F, -8F, 22F, 7F, 16F)
                        .texOffs(280, 149).addBox(-13F, 3F, -6F, 26F, 7F, 12F)
                        .texOffs(974, 106).addBox(-11F, -4F, -8F, 8F, 7F, 12F)
                        .texOffs(356, 149).addBox(3F, -4F, -8F, 8F, 7F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_tear",
                CubeListBuilder.create()
                        .texOffs(300, 205).addBox(-5F, 11F, -7F, 10F, 2F, 14F)
                        .texOffs(792, 266).addBox(-7F, 11F, -5F, 14F, 2F, 10F)
                        .texOffs(396, 149).addBox(-8F, 8F, -8F, 16F, 3F, 16F)
                        .texOffs(750, 221).addBox(-10F, 8F, -6F, 20F, 3F, 12F)
                        .texOffs(460, 149).addBox(-10F, 5F, -8F, 20F, 3F, 16F)
                        .texOffs(814, 221).addBox(-12F, 5F, -6F, 24F, 3F, 12F)
                        .texOffs(466, 169).addBox(-8F, 3F, -8F, 16F, 2F, 16F)
                        .texOffs(0, 252).addBox(-10F, 3F, -6F, 20F, 2F, 12F)
                        .texOffs(348, 205).addBox(-5.5F, 1F, -7F, 11F, 2F, 14F)
                        .texOffs(840, 266).addBox(-7.5F, 1F, -5F, 15F, 2F, 10F)
                        .texOffs(922, 252).addBox(-3F, 0F, -6F, 6F, 1F, 12F)
                        .texOffs(268, 302).addBox(-5F, 0F, -4F, 10F, 1F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_coal",
                CubeListBuilder.create()
                        .texOffs(306, 188).addBox(-8F, 10F, -7F, 16F, 3F, 14F)
                        .texOffs(886, 221).addBox(-9F, 10F, -6F, 18F, 3F, 12F)
                        .texOffs(876, 83).addBox(-12F, 4F, -8F, 24F, 6F, 16F)
                        .texOffs(532, 149).addBox(-12.5F, -1F, -7F, 13F, 5F, 14F)
                        .texOffs(976, 237).addBox(-11.5F, -4F, -5.5F, 7F, 3F, 11F)
                        .texOffs(64, 252).addBox(2.5F, 2F, -5F, 7F, 2F, 12F)
                        .texOffs(958, 252).addBox(10.5F, 5F, -5.5F, 3F, 4F, 9F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_twin",
                CubeListBuilder.create()
                        .texOffs(106, 32).addBox(-9F, 2F, -8F, 18F, 10F, 16F)
                        .texOffs(956, 83).addBox(-11F, 2F, -6F, 22F, 10F, 12F)
                        .texOffs(946, 221).addBox(-7F, 1F, -7F, 14F, 1F, 14F)
                        .texOffs(846, 279).addBox(-9F, 1F, -5F, 18F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_drift",
                CubeListBuilder.create()
                        .texOffs(174, 32).addBox(-6F, 2F, -8F, 12F, 10F, 16F)
                        .texOffs(0, 106).addBox(-8F, 2F, -6F, 16F, 10F, 12F)
                        .texOffs(0, 237).addBox(-5F, 1F, -7F, 10F, 1F, 14F)
                        .texOffs(902, 279).addBox(-7F, 1F, -5F, 14F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_glint",
                CubeListBuilder.create()
                        .texOffs(398, 205).addBox(-6F, 10F, -7F, 12F, 2F, 14F)
                        .texOffs(890, 266).addBox(-8F, 10F, -5F, 16F, 2F, 10F)
                        .texOffs(220, 83).addBox(-8F, 3F, -8F, 16F, 7F, 16F)
                        .texOffs(586, 149).addBox(-10F, 3F, -6F, 20F, 7F, 12F)
                        .texOffs(450, 205).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(942, 266).addBox(-7F, 1F, -5F, 14F, 2F, 10F)
                        .texOffs(950, 279).addBox(-2F, 0F, -5F, 4F, 1F, 10F)
                        .texOffs(468, 312).addBox(-4F, 0F, -3F, 8F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_soot",
                CubeListBuilder.create()
                        .texOffs(312, 58).addBox(-10.5F, 4F, -8F, 11F, 8F, 16F)
                        .texOffs(178, 0).addBox(-0.5F, -2F, -7.5F, 11F, 14F, 15F)
                        .texOffs(56, 106).addBox(-10F, 4F, -7F, 20F, 8F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_bell",
                CubeListBuilder.create()
                        .texOffs(530, 169).addBox(-13F, 11F, -8F, 26F, 2F, 16F)
                        .texOffs(102, 252).addBox(-15F, 11F, -6F, 30F, 2F, 12F)
                        .texOffs(614, 169).addBox(-10.5F, 9F, -8F, 21F, 2F, 16F)
                        .texOffs(186, 252).addBox(-12.5F, 9F, -6F, 25F, 2F, 12F)
                        .texOffs(670, 106).addBox(-8F, 4F, -8F, 16F, 5F, 16F)
                        .texOffs(366, 188).addBox(-10F, 4F, -6F, 20F, 5F, 12F)
                        .texOffs(650, 149).addBox(-7F, 1F, -8F, 14F, 3F, 16F)
                        .texOffs(48, 237).addBox(-9F, 1F, -6F, 18F, 3F, 12F)
                        .texOffs(260, 252).addBox(-4.5F, -1F, -6F, 9F, 2F, 12F)
                        .texOffs(516, 291).addBox(-6.5F, -1F, -4F, 13F, 2F, 8F)
                        .texOffs(304, 302).addBox(-1.5F, -2F, -4F, 3F, 1F, 8F)
                        .texOffs(222, 327).addBox(-3.5F, -2F, -2F, 7F, 1F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_moss",
                CubeListBuilder.create()
                        .texOffs(284, 83).addBox(-8F, 5F, -8F, 16F, 7F, 16F)
                        .texOffs(710, 149).addBox(-10F, 5F, -6F, 20F, 7F, 12F)
                        .texOffs(610, 128).addBox(-10F, 1F, -8F, 20F, 4F, 16F)
                        .texOffs(498, 205).addBox(-12F, 1F, -6F, 24F, 4F, 12F)
                        .texOffs(108, 237).addBox(-8F, 0F, -7F, 16F, 1F, 14F)
                        .texOffs(0, 291).addBox(-10F, 0F, -5F, 20F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_smoulder",
                CubeListBuilder.create()
                        .texOffs(682, 128).addBox(-12F, 9F, -8F, 24F, 4F, 16F)
                        .texOffs(570, 205).addBox(-14F, 9F, -6F, 28F, 4F, 12F)
                        .texOffs(774, 149).addBox(-10F, 6F, -8F, 20F, 3F, 16F)
                        .texOffs(168, 237).addBox(-12F, 6F, -6F, 24F, 3F, 12F)
                        .texOffs(846, 149).addBox(-8F, 3F, -8F, 16F, 3F, 16F)
                        .texOffs(240, 237).addBox(-10F, 3F, -6F, 20F, 3F, 12F)
                        .texOffs(430, 188).addBox(-6F, 0F, -7F, 12F, 3F, 14F)
                        .texOffs(0, 266).addBox(-8F, 0F, -5F, 16F, 3F, 10F)
                        .texOffs(990, 266).addBox(-8F, -2F, -5F, 4F, 2F, 10F)
                        .texOffs(978, 279).addBox(4F, -1F, -5F, 4F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_frost",
                CubeListBuilder.create()
                        .texOffs(470, 32).addBox(-6.5F, 3F, -8F, 13F, 9F, 16F)
                        .texOffs(348, 83).addBox(-7.5F, 3F, -7F, 15F, 9F, 14F)
                        .texOffs(304, 237).addBox(-5F, 0F, -6F, 10F, 3F, 12F)
                        .texOffs(52, 266).addBox(-6F, 0F, -5F, 12F, 3F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_echo_ear",
                CubeListBuilder.create()
                        .texOffs(528, 32).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(734, 106).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(650, 205).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(0, 279).addBox(-7F, 1F, -5F, 14F, 2F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_lump",
                CubeListBuilder.create()
                        .texOffs(698, 205).addBox(-10F, 11F, -7F, 20F, 2F, 14F)
                        .texOffs(48, 279).addBox(-12F, 11F, -5F, 24F, 2F, 10F)
                        .texOffs(124, 106).addBox(-12F, 5F, -8F, 24F, 6F, 16F)
                        .texOffs(688, 169).addBox(-14F, 5F, -6F, 28F, 6F, 12F)
                        .texOffs(910, 149).addBox(-10F, 2F, -8F, 20F, 3F, 16F)
                        .texOffs(348, 237).addBox(-12F, 2F, -6F, 24F, 3F, 12F)
                        .texOffs(420, 237).addBox(-6F, 1F, -7F, 12F, 1F, 14F)
                        .texOffs(60, 291).addBox(-8F, 1F, -5F, 16F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_needle",
                CubeListBuilder.create()
                        .texOffs(230, 32).addBox(-6F, 0F, -7F, 12F, 12F, 14F)
                        .texOffs(366, 58).addBox(-7F, 0F, -6F, 14F, 12F, 12F)
                        .texOffs(992, 58).addBox(-8F, -1F, -5F, 4F, 6F, 10F)
                        .texOffs(986, 0).addBox(3F, 2F, -5F, 5F, 7F, 10F)
                        .texOffs(558, 291).addBox(-3F, -2F, -4F, 6F, 2F, 8F)
                        .texOffs(722, 302).addBox(-4F, -2F, -3F, 8F, 2F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_weep",
                CubeListBuilder.create()
                        .texOffs(588, 32).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(794, 106).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(482, 188).addBox(-5F, 0F, -7F, 10F, 3F, 14F)
                        .texOffs(96, 266).addBox(-7F, 0F, -5F, 14F, 3F, 10F)
                        .texOffs(586, 291).addBox(-2F, -2F, -4F, 4F, 2F, 8F)
                        .texOffs(322, 320).addBox(-4F, -2F, -2F, 8F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_knot",
                CubeListBuilder.create()
                        .texOffs(648, 32).addBox(-6F, 3F, -8F, 12F, 9F, 16F)
                        .texOffs(854, 106).addBox(-8F, 3F, -6F, 16F, 9F, 12F)
                        .texOffs(302, 252).addBox(-4F, 1F, -6F, 8F, 2F, 12F)
                        .texOffs(610, 291).addBox(-6F, 1F, -4F, 12F, 2F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_blot",
                CubeListBuilder.create()
                        .texOffs(704, 32).addBox(-8F, 3F, -8F, 16F, 9F, 16F)
                        .texOffs(910, 106).addBox(-10F, 3F, -6F, 20F, 9F, 12F)
                        .texOffs(768, 169).addBox(-10.5F, -1F, -7F, 11F, 4F, 14F)
                        .texOffs(342, 252).addBox(3F, 1F, -6F, 6F, 2F, 12F)
                        .texOffs(116, 279).addBox(-14.5F, 5F, -4F, 5F, 4F, 8F)
                        .texOffs(982, 252).addBox(9.5F, 1F, -4F, 5F, 5F, 8F)
                        .texOffs(650, 291).addBox(-10.5F, -5F, -3F, 3F, 4F, 6F)
                        .texOffs(496, 312).addBox(12F, 8F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_hush",
                CubeListBuilder.create()
                        .texOffs(474, 0).addBox(-9F, 1F, -8F, 18F, 12F, 16F)
                        .texOffs(418, 58).addBox(-11F, 1F, -6F, 22F, 12F, 12F)
                        .texOffs(0, 169).addBox(-7F, -3F, -7.5F, 14F, 4F, 15F)
                        .texOffs(472, 237).addBox(-9F, -3F, -5.5F, 18F, 4F, 11F)
                        .texOffs(530, 237).addBox(-3F, -6F, -5F, 12F, 3F, 12F)
                        .texOffs(112, 291).addBox(4F, -8F, -3F, 8F, 3F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_stray",
                CubeListBuilder.create()
                        .texOffs(768, 32).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(0, 128).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(766, 205).addBox(-8.5F, 1F, -7F, 9F, 2F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_star_counter",
                CubeListBuilder.create()
                        .texOffs(828, 32).addBox(-6F, 3F, -8F, 12F, 9F, 16F)
                        .texOffs(60, 128).addBox(-8F, 3F, -6F, 16F, 9F, 12F)
                        .texOffs(378, 252).addBox(-4F, 1F, -6F, 8F, 2F, 12F)
                        .texOffs(668, 291).addBox(-6F, 1F, -4F, 12F, 2F, 8F)
                        .texOffs(326, 302).addBox(-1.5F, 0F, -4F, 3F, 1F, 8F)
                        .texOffs(244, 327).addBox(-3.5F, 0F, -2F, 7F, 1F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_sitter",
                CubeListBuilder.create()
                        .texOffs(406, 83).addBox(-11F, 6F, -8F, 22F, 7F, 16F)
                        .texOffs(58, 169).addBox(-13F, 6F, -6F, 26F, 7F, 12F)
                        .texOffs(530, 188).addBox(-8F, 3F, -7F, 16F, 3F, 14F)
                        .texOffs(144, 266).addBox(-10F, 3F, -5F, 20F, 3F, 10F)
                        .texOffs(142, 279).addBox(-4F, 1F, -5F, 8F, 2F, 10F)
                        .texOffs(750, 302).addBox(-6F, 1F, -3F, 12F, 2F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_drip",
                CubeListBuilder.create()
                        .texOffs(486, 58).addBox(-6F, 4F, -8F, 12F, 8F, 16F)
                        .texOffs(762, 128).addBox(-8F, 4F, -6F, 16F, 8F, 12F)
                        .texOffs(812, 205).addBox(-4F, 2F, -7F, 8F, 2F, 14F)
                        .texOffs(178, 279).addBox(-6F, 2F, -5F, 12F, 2F, 10F)
                        .texOffs(708, 291).addBox(-1.5F, 0F, -4F, 3F, 2F, 8F)
                        .texOffs(346, 320).addBox(-3.5F, 0F, -2F, 7F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_cinder",
                CubeListBuilder.create()
                        .texOffs(884, 32).addBox(-9F, 3F, -8F, 18F, 9F, 16F)
                        .texOffs(482, 83).addBox(-10F, 3F, -7F, 20F, 9F, 14F)
                        .texOffs(856, 205).addBox(-7F, 1F, -7F, 14F, 2F, 14F)
                        .texOffs(222, 279).addBox(-9F, 1F, -5F, 18F, 2F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_little_sun",
                CubeListBuilder.create()
                        .texOffs(912, 205).addBox(-4F, 13F, -7F, 8F, 2F, 14F)
                        .texOffs(278, 279).addBox(-6F, 13F, -5F, 12F, 2F, 10F)
                        .texOffs(818, 169).addBox(-6F, 11F, -8F, 12F, 2F, 16F)
                        .texOffs(418, 252).addBox(-8F, 11F, -6F, 16F, 2F, 12F)
                        .texOffs(542, 58).addBox(-8F, 3F, -8F, 16F, 8F, 16F)
                        .texOffs(818, 128).addBox(-10F, 3F, -6F, 20F, 8F, 12F)
                        .texOffs(956, 205).addBox(-6F, 1F, -7F, 12F, 2F, 14F)
                        .texOffs(322, 279).addBox(-8F, 1F, -5F, 16F, 2F, 10F)
                        .texOffs(144, 291).addBox(-4F, 0F, -5F, 8F, 1F, 10F)
                        .texOffs(510, 312).addBox(-6F, 0F, -3F, 12F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_sprout",
                CubeListBuilder.create()
                        .texOffs(606, 58).addBox(-8F, 4F, -8F, 16F, 8F, 16F)
                        .texOffs(882, 128).addBox(-10F, 4F, -6F, 20F, 8F, 12F)
                        .texOffs(0, 221).addBox(-7F, 2F, -7F, 14F, 2F, 14F)
                        .texOffs(374, 279).addBox(-9F, 2F, -5F, 18F, 2F, 10F)
                        .texOffs(180, 291).addBox(-4F, 1F, -5F, 8F, 1F, 10F)
                        .texOffs(546, 312).addBox(-6F, 1F, -3F, 12F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_echo",
                CubeListBuilder.create()
                        .texOffs(606, 0).addBox(-8F, 1F, -8F, 16F, 11F, 16F)
                        .texOffs(952, 32).addBox(-9F, 1F, -7F, 18F, 11F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_moon_calf",
                CubeListBuilder.create()
                        .texOffs(0, 58).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(116, 128).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(56, 221).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(430, 279).addBox(-7F, 1F, -5F, 14F, 2F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_last_one",
                CubeListBuilder.create()
                        .texOffs(60, 58).addBox(-6F, 3F, -8F, 12F, 9F, 16F)
                        .texOffs(176, 128).addBox(-8F, 3F, -6F, 16F, 9F, 12F)
                        .texOffs(204, 266).addBox(-4F, 2F, -6F, 8F, 1F, 12F)
                        .texOffs(348, 302).addBox(-6F, 2F, -4F, 12F, 1F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_stub_0",
                CubeListBuilder.create()
                        .texOffs(388, 302).addBox(-2F, -4F, -2F, 4F, 5F, 4F)
                        .texOffs(368, 320).addBox(-1F, -6F, -2F, 4F, 2F, 4F)
                        .texOffs(384, 320).addBox(1F, -8F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_fork_0",
                CubeListBuilder.create()
                        .texOffs(582, 312).addBox(-1.5F, -3F, -1.5F, 3F, 4F, 3F)
                        .texOffs(594, 312).addBox(-2.5F, -7F, -1.5F, 3F, 4F, 3F)
                        .texOffs(78, 333).addBox(-3F, -9F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.5F, -3F, 0F, 0F, 0F, -0.20944F));
        root.addOrReplaceChild("glow_fork_1",
                CubeListBuilder.create()
                        .texOffs(606, 312).addBox(-1.5F, -3F, -1.5F, 3F, 4F, 3F)
                        .texOffs(398, 320).addBox(-0.5F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(86, 333).addBox(1F, -8F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(1.5F, -3F, 0F, 0F, 0F, 0.20944F));
        root.addOrReplaceChild("glow_fan_0",
                CubeListBuilder.create()
                        .texOffs(618, 312).addBox(-1.5F, -5F, -1F, 3F, 5F, 2F),
                PartPose.offsetAndRotation(-3.2F, 0.5F, 0F, 0F, 0F, -0.94248F));
        root.addOrReplaceChild("glow_fan_1",
                CubeListBuilder.create()
                        .texOffs(786, 302).addBox(-1.5F, -6F, -1F, 3F, 6F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.5F, 0.4F, 0F, 0F, -0.47124F));
        root.addOrReplaceChild("glow_fan_2",
                CubeListBuilder.create()
                        .texOffs(404, 302).addBox(-1.5F, -7F, -1F, 3F, 7F, 2F),
                PartPose.offset(0F, 0.5F, 0F));
        root.addOrReplaceChild("glow_fan_3",
                CubeListBuilder.create()
                        .texOffs(796, 302).addBox(-1.5F, -6F, -1F, 3F, 6F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.5F, 0.4F, 0F, 0F, 0.47124F));
        root.addOrReplaceChild("glow_fan_4",
                CubeListBuilder.create()
                        .texOffs(628, 312).addBox(-1.5F, -5F, -1F, 3F, 5F, 2F),
                PartPose.offsetAndRotation(3.2F, 0.5F, 0F, 0F, 0F, 0.94248F));
        root.addOrReplaceChild("horn_vee_0",
                CubeListBuilder.create()
                        .texOffs(638, 312).addBox(-2.5F, -4F, -1.5F, 5F, 4F, 3F)
                        .texOffs(806, 302).addBox(-3F, -9F, -1.5F, 6F, 5F, 3F)
                        .texOffs(410, 320).addBox(-2F, -12F, -1.5F, 4F, 3F, 3F)
                        .texOffs(266, 327).addBox(-1F, -14F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.41888F));
        root.addOrReplaceChild("glow_vee_0",
                CubeListBuilder.create()
                        .texOffs(1016, 32).addBox(-1.5F, -10F, -2.3F, 3F, 8F, 1F)
                        .texOffs(94, 333).addBox(-1F, -13F, -2.3F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.41888F));
        root.addOrReplaceChild("horn_vee_1",
                CubeListBuilder.create()
                        .texOffs(654, 312).addBox(-2.5F, -4F, -1.5F, 5F, 4F, 3F)
                        .texOffs(824, 302).addBox(-3F, -9F, -1.5F, 6F, 5F, 3F)
                        .texOffs(424, 320).addBox(-2F, -12F, -1.5F, 4F, 3F, 3F)
                        .texOffs(276, 327).addBox(-1F, -14F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(5F, 4F, 1F, 0F, 0F, 0.41888F));
        root.addOrReplaceChild("glow_vee_1",
                CubeListBuilder.create()
                        .texOffs(1016, 221).addBox(-1.5F, -10F, -2.3F, 3F, 8F, 1F)
                        .texOffs(100, 333).addBox(-1F, -13F, -2.3F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(5F, 4F, 1F, 0F, 0F, 0.41888F));
        root.addOrReplaceChild("glow_hoop_0",
                CubeListBuilder.create()
                        .texOffs(1014, 106).addBox(-6F, -6F, -1.5F, 2F, 7F, 3F)
                        .texOffs(730, 291).addBox(4F, -6F, -1.5F, 2F, 7F, 3F)
                        .texOffs(286, 327).addBox(-5F, -7F, -1.5F, 2F, 2F, 3F)
                        .texOffs(296, 327).addBox(3F, -7F, -1.5F, 2F, 2F, 3F)
                        .texOffs(306, 327).addBox(-4F, -8F, -1.5F, 8F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_stair_0",
                CubeListBuilder.create()
                        .texOffs(328, 327).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(720, 333).addBox(-0.5F, -4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-6.5F, 3F, 0F));
        root.addOrReplaceChild("glow_stair_1",
                CubeListBuilder.create()
                        .texOffs(340, 327).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(724, 333).addBox(-0.5F, -4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_stair_2",
                CubeListBuilder.create()
                        .texOffs(352, 327).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(728, 333).addBox(-0.5F, -4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(6.5F, -5F, 0F));
        root.addOrReplaceChild("glow_plume_0",
                CubeListBuilder.create()
                        .texOffs(414, 302).addBox(-2F, -3F, -3F, 4F, 3F, 6F)
                        .texOffs(670, 312).addBox(-3F, -3F, -2F, 6F, 3F, 4F),
                PartPose.offset(0F, 1F, 0F));
        root.addOrReplaceChild("glow_plume_1",
                CubeListBuilder.create()
                        .texOffs(740, 291).addBox(-3.5F, -3F, -3.5F, 7F, 3F, 7F)
                        .texOffs(842, 302).addBox(-4.5F, -3F, -2.5F, 9F, 3F, 5F),
                PartPose.offset(1.5F, -2F, 0F));
        root.addOrReplaceChild("glow_plume_2",
                CubeListBuilder.create()
                        .texOffs(768, 291).addBox(-2.5F, -3F, -3.5F, 5F, 3F, 7F)
                        .texOffs(870, 302).addBox(-3.5F, -3F, -2.5F, 7F, 3F, 5F),
                PartPose.offset(-1.5F, -5F, 0F));
        root.addOrReplaceChild("glow_plume_3",
                CubeListBuilder.create()
                        .texOffs(438, 320).addBox(-1F, -2F, -2F, 2F, 2F, 4F)
                        .texOffs(106, 333).addBox(-2F, -2F, -1F, 4F, 2F, 2F),
                PartPose.offset(1F, -8F, 0F));
        root.addOrReplaceChild("glow_spire_0",
                CubeListBuilder.create()
                        .texOffs(894, 302).addBox(-2F, -4F, -2F, 4F, 4F, 4F)
                        .texOffs(690, 312).addBox(-1.5F, -8F, -1.5F, 3F, 4F, 3F)
                        .texOffs(1016, 320).addBox(-1F, -11F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_crown_0",
                CubeListBuilder.create()
                        .texOffs(702, 312).addBox(-1.5F, -1F, -2F, 3F, 3F, 4F)
                        .texOffs(450, 320).addBox(-2F, -3F, -2F, 4F, 2F, 4F)
                        .texOffs(364, 327).addBox(-1F, -5F, -1.5F, 2F, 2F, 3F)
                        .texOffs(118, 333).addBox(-0.5F, -7F, -1F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-8F, 0F, -1F, 0F, 0F, -0.5236F));
        root.addOrReplaceChild("glow_crown_1",
                CubeListBuilder.create()
                        .texOffs(716, 312).addBox(-2F, -1F, -2F, 4F, 3F, 4F)
                        .texOffs(910, 302).addBox(-2.5F, -5F, -2F, 5F, 4F, 4F)
                        .texOffs(374, 327).addBox(-1.5F, -7F, -1.5F, 3F, 2F, 3F)
                        .texOffs(124, 333).addBox(-1F, -9F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-4.5F, 0F, 1F, 0F, 0F, -0.20944F));
        root.addOrReplaceChild("glow_crown_2",
                CubeListBuilder.create()
                        .texOffs(732, 312).addBox(-2.5F, -1F, -2F, 5F, 3F, 4F)
                        .texOffs(792, 291).addBox(-3F, -7F, -2F, 6F, 6F, 4F)
                        .texOffs(386, 327).addBox(-2F, -9F, -1.5F, 4F, 2F, 3F)
                        .texOffs(132, 333).addBox(-1.5F, -11F, -1F, 3F, 2F, 2F),
                PartPose.offset(0F, 0F, -1F));
        root.addOrReplaceChild("glow_crown_3",
                CubeListBuilder.create()
                        .texOffs(750, 312).addBox(-2F, -1F, -2F, 4F, 3F, 4F)
                        .texOffs(766, 312).addBox(-2.5F, -4F, -2F, 5F, 3F, 4F)
                        .texOffs(400, 327).addBox(-1.5F, -6F, -1.5F, 3F, 2F, 3F)
                        .texOffs(142, 333).addBox(-1F, -8F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(5F, 0F, 1F, 0F, 0F, 0.24435F));
        root.addOrReplaceChild("glow_crown_4",
                CubeListBuilder.create()
                        .texOffs(784, 312).addBox(-1.5F, -1F, -2F, 3F, 3F, 4F)
                        .texOffs(466, 320).addBox(-2F, -3F, -2F, 4F, 2F, 4F)
                        .texOffs(412, 327).addBox(-1F, -5F, -1.5F, 2F, 2F, 3F)
                        .texOffs(150, 333).addBox(-0.5F, -7F, -1F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(8.5F, 0F, -1F, 0F, 0F, 0.55851F));
        root.addOrReplaceChild("glow_fin_0",
                CubeListBuilder.create()
                        .texOffs(798, 312).addBox(-2F, -1F, -1F, 2F, 5F, 2F)
                        .texOffs(1016, 291).addBox(-4F, 0F, 0F, 2F, 6F, 2F)
                        .texOffs(928, 302).addBox(-6F, 2F, 1F, 2F, 6F, 2F),
                PartPose.offset(-8.5F, 7F, 0F));
        root.addOrReplaceChild("glow_fin_1",
                CubeListBuilder.create()
                        .texOffs(806, 312).addBox(0F, -1F, -1F, 2F, 5F, 2F)
                        .texOffs(936, 302).addBox(2F, 0F, 0F, 2F, 6F, 2F)
                        .texOffs(944, 302).addBox(4F, 2F, 1F, 2F, 6F, 2F),
                PartPose.offset(8.5F, 7F, 0F));
        root.addOrReplaceChild("glow_fin_2",
                CubeListBuilder.create()
                        .texOffs(482, 320).addBox(-1F, -2F, -4.5F, 2F, 3F, 3F)
                        .texOffs(434, 302).addBox(-1.5F, -5F, -1.5F, 3F, 6F, 3F)
                        .texOffs(1006, 279).addBox(-1.5F, -7F, 1.5F, 3F, 8F, 3F)
                        .texOffs(952, 302).addBox(-1F, -5F, 4.5F, 2F, 5F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("horn_cap_0",
                CubeListBuilder.create()
                        .texOffs(670, 58).addBox(-11F, -2F, -11F, 22F, 2F, 22F)
                        .texOffs(0, 149).addBox(-13F, -2F, -9F, 26F, 2F, 18F)
                        .texOffs(670, 0).addBox(-11F, -5F, -12F, 22F, 3F, 24F)
                        .texOffs(232, 128).addBox(-14F, -5F, -9F, 28F, 3F, 18F)
                        .texOffs(204, 106).addBox(-8F, -7F, -10F, 16F, 2F, 20F)
                        .texOffs(104, 221).addBox(-11F, -7F, -7F, 22F, 2F, 14F)
                        .texOffs(578, 237).addBox(-4F, -8F, -7F, 8F, 1F, 14F)
                        .texOffs(446, 302).addBox(-7F, -8F, -4F, 14F, 1F, 8F),
                PartPose.offset(0F, 3F, 0F));
        root.addOrReplaceChild("glow_cap_0",
                CubeListBuilder.create()
                        .texOffs(156, 333).addBox(-10.5F, -5F, -12.5F, 5F, 3F, 1F)
                        .texOffs(732, 333).addBox(-1F, -5F, -12.5F, 4F, 2F, 1F)
                        .texOffs(168, 333).addBox(7.5F, -4F, -12F, 3F, 2F, 2F)
                        .texOffs(962, 302).addBox(1F, -9F, -3F, 6F, 2F, 6F)
                        .texOffs(814, 312).addBox(-8.5F, -8F, -6.5F, 5F, 2F, 5F)
                        .texOffs(96, 338).addBox(-10F, 0F, -11F, 20F, 1F, 1F),
                PartPose.offset(0F, 3F, 0F));
        root.addOrReplaceChild("glow_grin_0",
                CubeListBuilder.create()
                        .texOffs(986, 302).addBox(-2.5F, 0F, -2.5F, 5F, 3F, 5F)
                        .texOffs(834, 312).addBox(-2F, -3F, -2F, 4F, 3F, 4F)
                        .texOffs(422, 327).addBox(-4F, -4F, -1.5F, 4F, 2F, 3F)
                        .texOffs(492, 320).addBox(2F, -1F, -2F, 6F, 2F, 4F)
                        .texOffs(436, 327).addBox(6.5F, 0F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_grin_1",
                CubeListBuilder.create()
                        .texOffs(742, 333).addBox(-3F, -2F, -0.5F, 3F, 2F, 1F)
                        .texOffs(750, 333).addBox(-6F, -3F, -0.5F, 3F, 2F, 1F)
                        .texOffs(758, 333).addBox(-8F, -4F, -0.5F, 2F, 2F, 1F),
                PartPose.offset(0F, 13F, -8F));
        root.addOrReplaceChild("glow_grin_2",
                CubeListBuilder.create()
                        .texOffs(764, 333).addBox(0F, -2F, -0.5F, 3F, 2F, 1F)
                        .texOffs(772, 333).addBox(3F, -3F, -0.5F, 3F, 2F, 1F)
                        .texOffs(780, 333).addBox(6F, -4F, -0.5F, 2F, 2F, 1F),
                PartPose.offset(0F, 13F, -8F));
        root.addOrReplaceChild("glow_croak_0",
                CubeListBuilder.create()
                        .texOffs(0, 312).addBox(-2F, -2F, -3F, 4F, 2F, 6F)
                        .texOffs(512, 320).addBox(-3F, -2F, -2F, 6F, 2F, 4F),
                PartPose.offset(-7F, -4F, -1F));
        root.addOrReplaceChild("glow_croak_1",
                CubeListBuilder.create()
                        .texOffs(20, 312).addBox(-2F, -2F, -3F, 4F, 2F, 6F)
                        .texOffs(532, 320).addBox(-3F, -2F, -2F, 6F, 2F, 4F),
                PartPose.offset(7F, -4F, -1F));
        root.addOrReplaceChild("glow_tear_0",
                CubeListBuilder.create()
                        .texOffs(490, 302).addBox(-2F, -4F, -2F, 4F, 5F, 4F)
                        .texOffs(552, 320).addBox(-1F, -5F, -2F, 8F, 2F, 4F)
                        .texOffs(576, 320).addBox(6.5F, -4F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_tear_1",
                CubeListBuilder.create()
                        .texOffs(786, 333).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F)
                        .texOffs(588, 320).addBox(-1.5F, 2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(8F, -1F, 0F));
        root.addOrReplaceChild("glow_coal_0",
                CubeListBuilder.create()
                        .texOffs(790, 333).addBox(-9.5F, 2F, -8.6F, 1F, 2F, 1F)
                        .texOffs(178, 333).addBox(-8.5F, 3F, -8.6F, 1F, 3F, 1F)
                        .texOffs(794, 333).addBox(-9.5F, 6F, -8.6F, 1F, 2F, 1F)
                        .texOffs(182, 333).addBox(-8.5F, 8F, -8.6F, 1F, 3F, 1F)
                        .texOffs(138, 338).addBox(-10.5F, 6F, -8.6F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_coal_1",
                CubeListBuilder.create()
                        .texOffs(186, 333).addBox(-0.5F, 1F, -8.6F, 1F, 3F, 1F)
                        .texOffs(798, 333).addBox(0.5F, 4F, -8.6F, 1F, 2F, 1F)
                        .texOffs(802, 333).addBox(-0.5F, 6F, -8.6F, 1F, 2F, 1F)
                        .texOffs(142, 338).addBox(0F, 0F, -8.1F, 2F, 1F, 1F)
                        .texOffs(148, 338).addBox(-2F, 9F, -8.6F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_coal_2",
                CubeListBuilder.create()
                        .texOffs(806, 333).addBox(8.5F, 3F, -8.6F, 1F, 2F, 1F)
                        .texOffs(190, 333).addBox(7.5F, 5F, -8.6F, 1F, 3F, 1F)
                        .texOffs(194, 333).addBox(8.5F, 8F, -8.6F, 1F, 3F, 1F)
                        .texOffs(154, 338).addBox(9.5F, 7F, -8.6F, 1F, 1F, 1F)
                        .texOffs(158, 338).addBox(6.5F, 5F, -8.6F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_coal_3",
                CubeListBuilder.create()
                        .texOffs(850, 312).addBox(5F, 0F, -1F, 4F, 3F, 4F)
                        .texOffs(198, 333).addBox(7F, -2F, 0F, 2F, 2F, 2F)
                        .texOffs(448, 327).addBox(-1.5F, -3F, -1.5F, 3F, 2F, 3F)
                        .texOffs(600, 320).addBox(-10F, -5F, -2.5F, 4F, 1F, 5F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_twin_0",
                CubeListBuilder.create()
                        .texOffs(1006, 302).addBox(-2F, -3F, -2F, 4F, 4F, 4F)
                        .texOffs(618, 320).addBox(-3F, -5F, -2F, 4F, 2F, 4F)
                        .texOffs(634, 320).addBox(-5F, -7F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(-4.5F, 1F, 0F));
        root.addOrReplaceChild("glow_twin_1",
                CubeListBuilder.create()
                        .texOffs(40, 312).addBox(-2F, -3F, -2F, 4F, 4F, 4F)
                        .texOffs(648, 320).addBox(-1F, -5F, -2F, 4F, 2F, 4F)
                        .texOffs(664, 320).addBox(1F, -7F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(4.5F, 1F, 0F));
        root.addOrReplaceChild("glow_drift_0",
                CubeListBuilder.create()
                        .texOffs(324, 128).addBox(-10F, 0F, -9F, 20F, 3F, 18F)
                        .texOffs(590, 188).addBox(-12F, 0F, -7F, 24F, 3F, 14F)
                        .texOffs(474, 252).addBox(6F, 3F, -6F, 6F, 2F, 12F)
                        .texOffs(244, 266).addBox(-12F, 3F, -5F, 4F, 3F, 10F)
                        .texOffs(176, 221).addBox(-6F, -2F, -7F, 14F, 2F, 14F)
                        .texOffs(478, 279).addBox(-8F, -2F, -5F, 18F, 2F, 10F)
                        .texOffs(534, 279).addBox(-1F, -4F, -5F, 8F, 2F, 10F)
                        .texOffs(56, 312).addBox(-3F, -4F, -3F, 12F, 2F, 6F)
                        .texOffs(92, 312).addBox(3F, -6F, -3F, 4F, 2F, 6F)
                        .texOffs(678, 320).addBox(2F, -6F, -2F, 6F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_drift_1",
                CubeListBuilder.create()
                        .texOffs(162, 338).addBox(-1.5F, 0F, -0.5F, 3F, 1F, 1F)
                        .texOffs(206, 333).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-9F, -3F, -2F));
        root.addOrReplaceChild("glow_drift_2",
                CubeListBuilder.create()
                        .texOffs(170, 338).addBox(-1.5F, 0F, -0.5F, 3F, 1F, 1F)
                        .texOffs(210, 333).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(9F, -5F, -2F));
        root.addOrReplaceChild("glow_drift_3",
                CubeListBuilder.create()
                        .texOffs(178, 338).addBox(-1.5F, 0F, -0.5F, 3F, 1F, 1F)
                        .texOffs(214, 333).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(3F, -8F, -2F));
        root.addOrReplaceChild("glow_glint_0",
                CubeListBuilder.create()
                        .texOffs(460, 327).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F)
                        .texOffs(698, 320).addBox(-3F, -3F, -2F, 6F, 2F, 4F)
                        .texOffs(112, 312).addBox(-4.5F, -6F, -2.5F, 9F, 3F, 5F)
                        .texOffs(718, 320).addBox(-3F, -8F, -2F, 6F, 2F, 4F)
                        .texOffs(472, 327).addBox(-1.5F, -10F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_glint_1",
                CubeListBuilder.create()
                        .texOffs(484, 327).addBox(-1F, -2F, -1F, 2F, 3F, 2F)
                        .texOffs(492, 327).addBox(-1.5F, -5F, -1F, 3F, 3F, 2F)
                        .texOffs(810, 333).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-8F, 3F, 0F, 0F, 0F, -0.66323F));
        root.addOrReplaceChild("glow_glint_2",
                CubeListBuilder.create()
                        .texOffs(502, 327).addBox(-1F, -2F, -1F, 2F, 3F, 2F)
                        .texOffs(510, 327).addBox(-1.5F, -5F, -1F, 3F, 3F, 2F)
                        .texOffs(814, 333).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(8F, 3F, 0F, 0F, 0F, 0.66323F));
        root.addOrReplaceChild("glow_soot_0",
                CubeListBuilder.create()
                        .texOffs(272, 266).addBox(-4.5F, -4F, -4.5F, 9F, 4F, 9F)
                        .texOffs(506, 302).addBox(-6.5F, -4F, -2.5F, 13F, 4F, 5F)
                        .texOffs(812, 291).addBox(-4.5F, -7F, -3.5F, 7F, 3F, 7F)
                        .texOffs(140, 312).addBox(-5.5F, -7F, -2.5F, 9F, 3F, 5F)
                        .texOffs(738, 320).addBox(-5.5F, -9F, -2F, 5F, 2F, 4F),
                PartPose.offset(-7F, 4F, 0F));
        root.addOrReplaceChild("glow_soot_1",
                CubeListBuilder.create()
                        .texOffs(186, 338).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F)
                        .texOffs(756, 320).addBox(-1.5F, -4F, -1.5F, 3F, 3F, 3F)
                        .texOffs(818, 333).addBox(-0.5F, -6F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(5F, -2F, 0F));
        root.addOrReplaceChild("glow_bell_0",
                CubeListBuilder.create()
                        .texOffs(168, 312).addBox(-4.5F, -4F, -1.5F, 2F, 5F, 3F)
                        .texOffs(178, 312).addBox(2.5F, -4F, -1.5F, 2F, 5F, 3F)
                        .texOffs(520, 327).addBox(-3.5F, -6F, -1.5F, 7F, 2F, 3F),
                PartPose.offset(0F, -2F, 0F));
        root.addOrReplaceChild("glow_bell_1",
                CubeListBuilder.create()
                        .texOffs(190, 338).addBox(-12F, 11F, -8.6F, 24F, 1F, 1F)
                        .texOffs(240, 338).addBox(-7F, 3F, -8.6F, 14F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_moss_0",
                CubeListBuilder.create()
                        .texOffs(216, 291).addBox(-9.5F, -3F, -3.5F, 7F, 4F, 7F)
                        .texOffs(840, 291).addBox(2.5F, -2F, -3.5F, 7F, 3F, 7F)
                        .texOffs(868, 291).addBox(-3F, -1F, -4F, 6F, 2F, 8F)
                        .texOffs(540, 327).addBox(-8F, -4F, -2F, 4F, 1F, 4F)
                        .texOffs(556, 327).addBox(0F, -4F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_moss_1",
                CubeListBuilder.create()
                        .texOffs(896, 291).addBox(-2.5F, -1F, -1.5F, 3F, 7F, 3F)
                        .texOffs(768, 320).addBox(-2F, 6F, -1F, 2F, 4F, 2F)
                        .texOffs(866, 312).addBox(0.5F, -1F, -6F, 3F, 5F, 2F)
                        .texOffs(542, 302).addBox(-4F, -1F, -0.5F, 2F, 6F, 3F),
                PartPose.offset(-11F, 3F, -2F));
        root.addOrReplaceChild("glow_moss_2",
                CubeListBuilder.create()
                        .texOffs(908, 291).addBox(-0.5F, -1F, -1.5F, 3F, 7F, 3F)
                        .texOffs(876, 312).addBox(0F, 6F, -1F, 2F, 5F, 2F)
                        .texOffs(884, 312).addBox(-3.5F, -1F, -6F, 3F, 5F, 2F)
                        .texOffs(920, 291).addBox(2F, -1F, -0.5F, 2F, 7F, 3F),
                PartPose.offset(11F, 3F, -2F));
        root.addOrReplaceChild("glow_smoulder_0",
                CubeListBuilder.create()
                        .texOffs(894, 312).addBox(-1.5F, -3F, -2F, 5F, 3F, 4F)
                        .texOffs(564, 327).addBox(1.5F, -5F, -1.5F, 5F, 2F, 3F)
                        .texOffs(580, 327).addBox(-1.5F, -6F, -1.5F, 5F, 2F, 3F)
                        .texOffs(596, 327).addBox(-4F, -8F, -1.5F, 4F, 2F, 3F)
                        .texOffs(822, 333).addBox(-1.5F, -9F, -1F, 3F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_smoulder_1",
                CubeListBuilder.create()
                        .texOffs(1020, 252).addBox(-10.5F, 7F, -8.6F, 1F, 4F, 1F)
                        .texOffs(832, 333).addBox(-9.5F, 6F, -8.6F, 1F, 2F, 1F)
                        .texOffs(218, 333).addBox(9.5F, 8F, -8.6F, 1F, 3F, 1F)
                        .texOffs(222, 333).addBox(8.5F, 6F, -8.6F, 1F, 3F, 1F)
                        .texOffs(270, 338).addBox(-9.5F, 11F, -8.6F, 3F, 1F, 1F)
                        .texOffs(278, 338).addBox(6F, 11F, -8.6F, 2F, 1F, 1F)
                        .texOffs(226, 333).addBox(-2.5F, -1F, -7.6F, 1F, 3F, 1F)
                        .texOffs(230, 333).addBox(2.5F, 0F, -7.6F, 1F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_frost_0",
                CubeListBuilder.create()
                        .texOffs(1008, 205).addBox(-1.5F, -10F, -1.5F, 3F, 11F, 3F)
                        .texOffs(234, 333).addBox(-4.5F, -7F, -1F, 9F, 2F, 2F)
                        .texOffs(836, 333).addBox(-4.5F, -8F, -1F, 1F, 1F, 2F)
                        .texOffs(842, 333).addBox(3.5F, -8F, -1F, 1F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_frost_1",
                CubeListBuilder.create()
                        .texOffs(1012, 237).addBox(-1.5F, -9F, -1.5F, 3F, 9F, 3F)
                        .texOffs(256, 333).addBox(-3.5F, -7F, -1F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(-4F, 4F, 0F, 0F, 0F, -1.1868F));
        root.addOrReplaceChild("glow_frost_2",
                CubeListBuilder.create()
                        .texOffs(1008, 252).addBox(-1.5F, -9F, -1.5F, 3F, 9F, 3F)
                        .texOffs(274, 333).addBox(-3.5F, -7F, -1F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(4F, 4F, 0F, 0F, 0F, 1.1868F));
        root.addOrReplaceChild("horn_echo_ear_0",
                CubeListBuilder.create()
                        .texOffs(912, 312).addBox(-3F, -4F, -1.5F, 6F, 4F, 3F)
                        .texOffs(188, 312).addBox(-3.5F, -9F, -1.5F, 7F, 5F, 3F)
                        .texOffs(776, 320).addBox(-2.5F, -12F, -1.5F, 5F, 3F, 3F)
                        .texOffs(292, 333).addBox(-1.5F, -13F, -1.5F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.17453F));
        root.addOrReplaceChild("glow_echo_ear_0",
                CubeListBuilder.create()
                        .texOffs(610, 327).addBox(-2.5F, -5F, -2.3F, 5F, 4F, 1F)
                        .texOffs(792, 320).addBox(-2.5F, -9F, -2.3F, 5F, 5F, 1F)
                        .texOffs(304, 333).addBox(-2F, -12F, -2.3F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.17453F));
        root.addOrReplaceChild("horn_echo_ear_1",
                CubeListBuilder.create()
                        .texOffs(804, 320).addBox(-2.5F, -2F, -1.5F, 5F, 3F, 3F)
                        .texOffs(244, 291).addBox(-4.5F, -10F, -1.5F, 9F, 8F, 3F)
                        .texOffs(552, 302).addBox(-6.5F, -10F, 0.5F, 13F, 8F, 1F)
                        .texOffs(622, 327).addBox(-4.5F, -12F, -1.5F, 9F, 2F, 3F),
                PartPose.offsetAndRotation(6F, 5F, 1F, 0F, 0F, 1.0821F));
        root.addOrReplaceChild("glow_echo_ear_1",
                CubeListBuilder.create()
                        .texOffs(1016, 0).addBox(-1F, -11F, -2.3F, 2F, 10F, 1F)
                        .texOffs(1020, 58).addBox(-3.5F, -10F, -2.3F, 1F, 7F, 1F)
                        .texOffs(1020, 169).addBox(2.5F, -10F, -2.3F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(6F, 5F, 1F, 0F, 0F, 1.0821F));
        root.addOrReplaceChild("horn_lump_0",
                CubeListBuilder.create()
                        .texOffs(666, 188).addBox(-4.5F, -5F, -6F, 9F, 5F, 12F)
                        .texOffs(308, 266).addBox(-6.5F, -5F, -4F, 13F, 5F, 8F)
                        .texOffs(930, 291).addBox(-2.5F, -7F, -4F, 5F, 2F, 8F)
                        .texOffs(820, 320).addBox(-4.5F, -7F, -2F, 9F, 2F, 4F),
                PartPose.offsetAndRotation(6F, 2F, 0F, 0F, 0F, 0.15708F));
        root.addOrReplaceChild("glow_lump_0",
                CubeListBuilder.create()
                        .texOffs(646, 327).addBox(-3F, -9F, -1F, 2F, 3F, 2F)
                        .texOffs(930, 312).addBox(-5F, -10F, -2.5F, 6F, 2F, 5F)
                        .texOffs(314, 333).addBox(2F, -7F, -3F, 2F, 2F, 2F)
                        .texOffs(654, 327).addBox(1F, -8F, -4F, 4F, 1F, 4F),
                PartPose.offsetAndRotation(6F, 2F, 0F, 0F, 0F, 0.15708F));
        root.addOrReplaceChild("glow_lump_1",
                CubeListBuilder.create()
                        .texOffs(848, 333).addBox(-8.5F, 0F, -0.5F, 3F, 2F, 1F)
                        .texOffs(856, 333).addBox(-6F, -1F, -0.5F, 3F, 2F, 1F)
                        .texOffs(864, 333).addBox(-3F, 0F, -0.5F, 3F, 2F, 1F)
                        .texOffs(872, 333).addBox(0F, -1F, -0.5F, 3F, 2F, 1F)
                        .texOffs(880, 333).addBox(3F, -2F, -0.5F, 3F, 2F, 1F)
                        .texOffs(888, 333).addBox(6F, -3F, -0.5F, 2F, 2F, 1F),
                PartPose.offset(0F, 12F, -8F));
        root.addOrReplaceChild("glow_needle_0",
                CubeListBuilder.create()
                        .texOffs(1020, 205).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(0F, -2F, 0F));
        root.addOrReplaceChild("glow_needle_1",
                CubeListBuilder.create()
                        .texOffs(322, 333).addBox(-1.5F, 0F, -1.5F, 3F, 1F, 3F)
                        .texOffs(846, 320).addBox(-2.5F, -2F, -2F, 5F, 2F, 4F)
                        .texOffs(334, 333).addBox(-1.5F, -3F, -1.5F, 3F, 1F, 3F)
                        .texOffs(284, 338).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, -6F, 0F));
        root.addOrReplaceChild("glow_weep_0",
                CubeListBuilder.create()
                        .texOffs(952, 312).addBox(-6F, -3F, -2F, 6F, 3F, 4F)
                        .texOffs(972, 312).addBox(-10.5F, -1F, -2F, 5F, 3F, 4F)
                        .texOffs(208, 312).addBox(-12.5F, 1F, -2F, 4F, 4F, 4F)
                        .texOffs(268, 291).addBox(-12.5F, 4F, -2F, 3F, 7F, 4F)
                        .texOffs(346, 333).addBox(-11.5F, 11F, -1F, 1F, 2F, 2F),
                PartPose.offset(0F, -2F, 0F));
        root.addOrReplaceChild("glow_weep_1",
                CubeListBuilder.create()
                        .texOffs(990, 312).addBox(0F, -3F, -2F, 6F, 3F, 4F)
                        .texOffs(0, 320).addBox(5.5F, -1F, -2F, 5F, 3F, 4F)
                        .texOffs(224, 312).addBox(8.5F, 1F, -2F, 4F, 4F, 4F)
                        .texOffs(570, 279).addBox(9.5F, 4F, -2F, 3F, 8F, 4F)
                        .texOffs(352, 333).addBox(10.5F, 12F, -1F, 1F, 2F, 2F),
                PartPose.offset(0F, -2F, 0F));
        root.addOrReplaceChild("glow_knot_0",
                CubeListBuilder.create()
                        .texOffs(864, 320).addBox(-4.5F, -4F, -1.5F, 3F, 3F, 3F)
                        .texOffs(876, 320).addBox(-6.5F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(670, 327).addBox(-11F, -7F, -1.5F, 6F, 2F, 3F)
                        .texOffs(580, 302).addBox(-12F, -6F, -1.5F, 2F, 6F, 3F)
                        .texOffs(688, 327).addBox(-11F, 0F, -1.5F, 6F, 2F, 3F)
                        .texOffs(888, 320).addBox(-6.5F, -2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_knot_1",
                CubeListBuilder.create()
                        .texOffs(900, 320).addBox(1.5F, -4F, -1.5F, 3F, 3F, 3F)
                        .texOffs(912, 320).addBox(3.5F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(706, 327).addBox(5F, -7F, -1.5F, 6F, 2F, 3F)
                        .texOffs(590, 302).addBox(10F, -6F, -1.5F, 2F, 6F, 3F)
                        .texOffs(724, 327).addBox(5F, 0F, -1.5F, 6F, 2F, 3F)
                        .texOffs(924, 320).addBox(3.5F, -2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_knot_2",
                CubeListBuilder.create()
                        .texOffs(584, 279).addBox(-2.5F, -5F, -3F, 5F, 6F, 6F)
                        .texOffs(1010, 312).addBox(-4F, -2F, -6F, 2F, 5F, 2F)
                        .texOffs(18, 320).addBox(2F, -1F, -6F, 2F, 5F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_blot_0",
                CubeListBuilder.create()
                        .texOffs(936, 320).addBox(-1.5F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(288, 338).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-3F, -5F, 0F));
        root.addOrReplaceChild("glow_blot_1",
                CubeListBuilder.create()
                        .texOffs(240, 312).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F)
                        .texOffs(358, 333).addBox(-2.5F, -5F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(5F, -1F, 0F));
        root.addOrReplaceChild("glow_blot_2",
                CubeListBuilder.create()
                        .texOffs(370, 333).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offset(11F, -6F, 0F));
        root.addOrReplaceChild("glow_blot_3",
                CubeListBuilder.create()
                        .texOffs(894, 333).addBox(-7.5F, 0F, -8.6F, 3F, 2F, 1F)
                        .texOffs(902, 333).addBox(-8F, 1F, -8.6F, 2F, 2F, 1F)
                        .texOffs(908, 333).addBox(7F, 8F, -8.6F, 2F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_hush_0",
                CubeListBuilder.create()
                        .texOffs(956, 291).addBox(-2.5F, -5F, -2.5F, 5F, 5F, 5F)
                        .texOffs(742, 327).addBox(-1.5F, 0F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(12.5F, -1F, 1F));
        root.addOrReplaceChild("glow_stray_0",
                CubeListBuilder.create()
                        .texOffs(26, 320).addBox(-2.5F, -3F, -2F, 5F, 3F, 4F)
                        .texOffs(754, 327).addBox(-1F, -5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(378, 333).addBox(1F, -7F, -1F, 2F, 2F, 2F),
                PartPose.offset(5F, -3F, 0F));
        root.addOrReplaceChild("horn_stray_1",
                CubeListBuilder.create()
                        .texOffs(44, 320).addBox(-2.5F, -4F, -1.5F, 5F, 4F, 3F)
                        .texOffs(60, 320).addBox(-3F, -8F, -1.5F, 6F, 4F, 3F)
                        .texOffs(768, 327).addBox(-2F, -10F, -1.5F, 4F, 2F, 3F),
                PartPose.offsetAndRotation(-7F, 4F, 1F, 0F, 0F, -0.59341F));
        root.addOrReplaceChild("glow_stray_1",
                CubeListBuilder.create()
                        .texOffs(78, 320).addBox(-1.5F, -8F, -2.3F, 3F, 6F, 1F),
                PartPose.offsetAndRotation(-7F, 4F, 1F, 0F, 0F, -0.59341F));
        root.addOrReplaceChild("glow_stray_2",
                CubeListBuilder.create()
                        .texOffs(86, 320).addBox(0F, -5F, -1F, 2F, 5F, 2F)
                        .texOffs(94, 320).addBox(2F, -3F, 0F, 2F, 5F, 2F),
                PartPose.offset(9F, 9F, 0F));
        root.addOrReplaceChild("glow_star_counter_0",
                CubeListBuilder.create()
                        .texOffs(1018, 188).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(914, 333).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(782, 327).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(-13F, 1F, 0F));
        root.addOrReplaceChild("glow_star_counter_1",
                CubeListBuilder.create()
                        .texOffs(1018, 266).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(928, 333).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(792, 327).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(-7.5F, -4F, 0F));
        root.addOrReplaceChild("glow_star_counter_2",
                CubeListBuilder.create()
                        .texOffs(1018, 279).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(942, 333).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(802, 327).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(0F, -6F, 0F));
        root.addOrReplaceChild("glow_star_counter_3",
                CubeListBuilder.create()
                        .texOffs(1018, 312).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(956, 333).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(812, 327).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(7.5F, -4F, 0F));
        root.addOrReplaceChild("glow_star_counter_4",
                CubeListBuilder.create()
                        .texOffs(102, 320).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(970, 333).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(822, 327).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(13F, 1F, 0F));
        root.addOrReplaceChild("glow_sitter_0",
                CubeListBuilder.create()
                        .texOffs(282, 291).addBox(-9.5F, -5F, -3F, 15F, 5F, 6F)
                        .texOffs(832, 327).addBox(-6.5F, -6F, -2F, 9F, 1F, 4F)
                        .texOffs(858, 327).addBox(-6.5F, 0F, -2F, 9F, 1F, 4F)
                        .texOffs(108, 320).addBox(-12.5F, -4F, -2F, 3F, 3F, 4F)
                        .texOffs(884, 327).addBox(5F, -3.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(948, 320).addBox(9F, -7F, -1F, 3F, 4F, 2F)
                        .texOffs(898, 327).addBox(12F, -8F, -1F, 2F, 3F, 2F)
                        .texOffs(958, 320).addBox(9F, -2F, -1F, 3F, 4F, 2F)
                        .texOffs(906, 327).addBox(12F, 0F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("horn_sitter_1",
                CubeListBuilder.create()
                        .texOffs(292, 338).addBox(-8.5F, -3F, -3.7F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_drip_0",
                CubeListBuilder.create()
                        .texOffs(968, 320).addBox(-1.5F, -2F, -1.5F, 3F, 3F, 3F)
                        .texOffs(976, 291).addBox(-6F, -4F, -4F, 12F, 2F, 8F)
                        .texOffs(324, 291).addBox(-8F, -7F, -4F, 3F, 3F, 8F)
                        .texOffs(346, 291).addBox(5F, -7F, -4F, 3F, 3F, 8F)
                        .texOffs(258, 312).addBox(-9F, -8F, -3F, 2F, 2F, 6F)
                        .texOffs(274, 312).addBox(7F, -8F, -3F, 2F, 2F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_drip_1",
                CubeListBuilder.create()
                        .texOffs(122, 320).addBox(-2F, -3F, -2F, 4F, 3F, 4F)
                        .texOffs(386, 333).addBox(-1F, -5F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, -5F, 0F));
        root.addOrReplaceChild("glow_cinder_0",
                CubeListBuilder.create()
                        .texOffs(510, 252).addBox(-6.5F, -2F, -5F, 13F, 4F, 10F)
                        .texOffs(0, 302).addBox(-5F, -4F, -4F, 12F, 2F, 8F)
                        .texOffs(290, 312).addBox(-1F, -6F, -3F, 8F, 2F, 6F)
                        .texOffs(980, 320).addBox(2.5F, -8F, -2F, 5F, 2F, 4F)
                        .texOffs(394, 333).addBox(5.5F, -9F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(-2F, 0F, 0F));
        root.addOrReplaceChild("glow_cinder_1",
                CubeListBuilder.create()
                        .texOffs(600, 302).addBox(-2F, -3F, -2.5F, 4F, 4F, 5F)
                        .texOffs(914, 327).addBox(-2.5F, -5F, -1.5F, 3F, 2F, 3F)
                        .texOffs(984, 333).addBox(-2.5F, -6F, -1F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-8F, 1F, 0F, 0F, 0F, -0.24435F));
        root.addOrReplaceChild("glow_cinder_2",
                CubeListBuilder.create()
                        .texOffs(926, 327).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(9F, 2F, 0F));
        root.addOrReplaceChild("glow_cinder_3",
                CubeListBuilder.create()
                        .texOffs(406, 333).addBox(-14F, -3F, -1F, 2F, 2F, 2F)
                        .texOffs(414, 333).addBox(11F, -6F, -1F, 2F, 2F, 2F)
                        .texOffs(296, 338).addBox(-10.5F, -7F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_little_sun_0",
                CubeListBuilder.create()
                        .texOffs(938, 327).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(422, 333).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, -1.9897F));
        root.addOrReplaceChild("glow_little_sun_1",
                CubeListBuilder.create()
                        .texOffs(952, 327).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(430, 333).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, -1.3265F));
        root.addOrReplaceChild("glow_little_sun_2",
                CubeListBuilder.create()
                        .texOffs(966, 327).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(438, 333).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, -0.66323F));
        root.addOrReplaceChild("glow_little_sun_3",
                CubeListBuilder.create()
                        .texOffs(980, 327).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(446, 333).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 6F, 1F));
        root.addOrReplaceChild("glow_little_sun_4",
                CubeListBuilder.create()
                        .texOffs(994, 327).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(454, 333).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, 0.66323F));
        root.addOrReplaceChild("glow_little_sun_5",
                CubeListBuilder.create()
                        .texOffs(1008, 327).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(462, 333).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, 1.3265F));
        root.addOrReplaceChild("glow_little_sun_6",
                CubeListBuilder.create()
                        .texOffs(0, 333).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(470, 333).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, 1.9897F));
        root.addOrReplaceChild("glow_sprout_0",
                CubeListBuilder.create()
                        .texOffs(138, 320).addBox(-1F, -4F, -1F, 2F, 5F, 2F)
                        .texOffs(14, 333).addBox(0F, -7F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_sprout_1",
                CubeListBuilder.create()
                        .texOffs(990, 333).addBox(-3.5F, -1F, -1F, 3F, 1F, 2F)
                        .texOffs(998, 320).addBox(-9F, -3F, -1.5F, 6F, 3F, 3F)
                        .texOffs(478, 333).addBox(-9F, -4F, -1.5F, 4F, 1F, 3F)
                        .texOffs(492, 333).addBox(-11F, -3F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_sprout_2",
                CubeListBuilder.create()
                        .texOffs(500, 333).addBox(1F, -2F, -1F, 4F, 2F, 2F)
                        .texOffs(146, 320).addBox(4F, -5F, -1.5F, 6F, 4F, 3F)
                        .texOffs(512, 333).addBox(6F, -6F, -1.5F, 4F, 1F, 3F)
                        .texOffs(526, 333).addBox(10F, -5F, -1F, 2F, 2F, 2F),
                PartPose.offset(1F, -3F, 0F));
        root.addOrReplaceChild("glow_echo_0",
                CubeListBuilder.create()
                        .texOffs(0, 327).addBox(-9F, -2F, -2F, 18F, 2F, 4F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_echo_1",
                CubeListBuilder.create()
                        .texOffs(44, 327).addBox(-6.5F, -2F, -2F, 13F, 2F, 4F),
                PartPose.offset(0F, -4F, 0F));
        root.addOrReplaceChild("glow_echo_2",
                CubeListBuilder.create()
                        .texOffs(78, 327).addBox(-4F, -2F, -2F, 8F, 2F, 4F),
                PartPose.offset(0F, -7F, 0F));
        root.addOrReplaceChild("glow_moon_calf_0",
                CubeListBuilder.create()
                        .texOffs(164, 320).addBox(-5F, -3F, -2F, 10F, 3F, 4F)
                        .texOffs(192, 320).addBox(-9F, -4F, -2F, 5F, 3F, 4F)
                        .texOffs(210, 320).addBox(4F, -4F, -2F, 5F, 3F, 4F)
                        .texOffs(102, 327).addBox(-11F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(114, 327).addBox(8F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(22, 333).addBox(-11F, -9F, -1F, 2F, 3F, 2F)
                        .texOffs(30, 333).addBox(9F, -9F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 1F, 0F));
        root.addOrReplaceChild("horn_moon_calf_1",
                CubeListBuilder.create()
                        .texOffs(126, 327).addBox(-4.5F, -1F, -1.5F, 5F, 3F, 3F)
                        .texOffs(142, 327).addBox(-6.5F, 1F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-9F, 4F, 1F));
        root.addOrReplaceChild("horn_moon_calf_2",
                CubeListBuilder.create()
                        .texOffs(154, 327).addBox(-0.5F, -1F, -1.5F, 5F, 3F, 3F)
                        .texOffs(170, 327).addBox(3.5F, 1F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(9F, 4F, 1F));
        root.addOrReplaceChild("horn_last_one_0",
                CubeListBuilder.create()
                        .texOffs(368, 291).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F)
                        .texOffs(276, 106).addBox(-12F, -3F, -10F, 24F, 2F, 20F)
                        .texOffs(232, 221).addBox(-15F, -3F, -7F, 30F, 2F, 14F)
                        .texOffs(320, 221).addBox(-8F, -5F, -7F, 16F, 2F, 14F)
                        .texOffs(40, 302).addBox(-11F, -5F, -4F, 22F, 2F, 8F)
                        .texOffs(618, 302).addBox(-4F, -6F, -4F, 8F, 1F, 8F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0F, 0F, 0.22689F));
        root.addOrReplaceChild("glow_last_one_0",
                CubeListBuilder.create()
                        .texOffs(534, 333).addBox(-13.5F, -1F, -9F, 3F, 2F, 2F)
                        .texOffs(300, 338).addBox(-6.5F, -1F, -9.9F, 3F, 1F, 1F)
                        .texOffs(308, 338).addBox(1.5F, -1F, -9.9F, 3F, 1F, 1F)
                        .texOffs(544, 333).addBox(9.5F, -1F, -9F, 3F, 2F, 2F)
                        .texOffs(38, 333).addBox(-8F, -6F, -2F, 4F, 1F, 4F)
                        .texOffs(1000, 333).addBox(3F, -5F, -7.9F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0F, 0F, 0.22689F));
        root.addOrReplaceChild("glow_tip_0",
                CubeListBuilder.create()
                        .texOffs(54, 333).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(1010, 333).addBox(0F, -3F, -1F, 2F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("eye",
                CubeListBuilder.create()
                        .texOffs(228, 320).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("pupil",
                CubeListBuilder.create()
                        .texOffs(66, 333).addBox(-1F, -2F, -0.5F, 2F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("mouth",
                CubeListBuilder.create()
                        .texOffs(554, 333).addBox(-2F, -2F, -0.5F, 4F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(238, 320).addBox(-2F, 0F, -0.5F, 4F, 6F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("bubble",
                CubeListBuilder.create()
                        .texOffs(182, 327).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("smoke",
                CubeListBuilder.create()
                        .texOffs(318, 312).addBox(-4.5F, -3.5F, -0.5F, 9F, 7F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("mote",
                CubeListBuilder.create()
                        .texOffs(564, 333).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("happy",
                CubeListBuilder.create()
                        .texOffs(572, 333).addBox(-3F, -1.5F, -0.5F, 6F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("page",
                CubeListBuilder.create()
                        .texOffs(994, 169).addBox(-6F, -7F, -0.5F, 12F, 14F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("ribbon",
                CubeListBuilder.create()
                        .texOffs(134, 169).addBox(-7F, -2F, -8.5F, 14F, 2F, 17F)
                        .texOffs(622, 237).addBox(-9F, -2F, -6.5F, 18F, 2F, 13F)
                        .texOffs(586, 333).addBox(4.5F, -2F, -10F, 2F, 2F, 2F)
                        .texOffs(594, 333).addBox(1.5F, -3F, -9.5F, 3F, 3F, 1F)
                        .texOffs(602, 333).addBox(6.5F, -3F, -9.5F, 3F, 3F, 1F)
                        .texOffs(610, 333).addBox(3F, 0F, -9.5F, 2F, 3F, 1F)
                        .texOffs(72, 333).addBox(6F, 0F, -9.5F, 2F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("paw",
                CubeListBuilder.create()
                        .texOffs(650, 302).addBox(-2F, 0F, -2.5F, 4F, 6F, 3F)
                        .texOffs(616, 333).addBox(-1F, 6F, -2.5F, 2F, 1F, 3F),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
}
