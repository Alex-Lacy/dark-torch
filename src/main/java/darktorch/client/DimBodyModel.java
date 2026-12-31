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
                        .texOffs(844, 255).addBox(-5F, -2F, -6.5F, 10F, 2F, 13F)
                        .texOffs(484, 328).addBox(-7F, -2F, -4.5F, 14F, 2F, 9F)
                        .texOffs(980, 0).addBox(-4F, -16F, -6F, 8F, 14F, 12F)
                        .texOffs(68, 116).addBox(-6F, -16F, -4F, 12F, 14F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_long1",
                CubeListBuilder.create()
                        .texOffs(40, 238).addBox(-6F, -2F, -7F, 12F, 2F, 14F)
                        .texOffs(134, 315).addBox(-8F, -2F, -5F, 16F, 2F, 10F)
                        .texOffs(220, 40).addBox(-5F, -14F, -7F, 10F, 12F, 14F)
                        .texOffs(108, 116).addBox(-7F, -14F, -5F, 14F, 12F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_plain",
                CubeListBuilder.create()
                        .texOffs(136, 220).addBox(-7F, -1F, -8F, 14F, 1F, 16F)
                        .texOffs(228, 301).addBox(-9F, -1F, -6F, 18F, 1F, 12F)
                        .texOffs(268, 40).addBox(-8F, -9F, -9F, 16F, 8F, 18F)
                        .texOffs(156, 116).addBox(-10F, -9F, -7F, 20F, 8F, 14F)
                        .texOffs(454, 201).addBox(-7F, -11F, -8F, 14F, 2F, 16F)
                        .texOffs(140, 286).addBox(-9F, -11F, -6F, 18F, 2F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_round1",
                CubeListBuilder.create()
                        .texOffs(514, 201).addBox(-9F, -1F, -8.5F, 18F, 1F, 17F)
                        .texOffs(200, 286).addBox(-11F, -1F, -6.5F, 22F, 1F, 13F)
                        .texOffs(248, 160).addBox(-10F, -2F, -9.5F, 20F, 1F, 19F)
                        .texOffs(92, 238).addBox(-12F, -2F, -7.5F, 24F, 1F, 15F)
                        .texOffs(668, 0).addBox(-11F, -10F, -10F, 22F, 8F, 20F)
                        .texOffs(624, 67).addBox(-13F, -10F, -8F, 26F, 8F, 16F)
                        .texOffs(326, 160).addBox(-9F, -12F, -9F, 18F, 2F, 18F)
                        .texOffs(170, 238).addBox(-11F, -12F, -7F, 22F, 2F, 14F)
                        .texOffs(196, 220).addBox(-7F, -13F, -8F, 14F, 1F, 16F)
                        .texOffs(288, 301).addBox(-9F, -13F, -6F, 18F, 1F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_round2",
                CubeListBuilder.create()
                        .texOffs(208, 181).addBox(-10F, -1F, -9F, 20F, 1F, 18F)
                        .texOffs(890, 255).addBox(-12F, -1F, -7F, 24F, 1F, 14F)
                        .texOffs(906, 116).addBox(-11F, -2F, -10F, 22F, 1F, 20F)
                        .texOffs(256, 220).addBox(-13F, -2F, -8F, 26F, 1F, 16F)
                        .texOffs(352, 0).addBox(-12F, -12F, -11F, 24F, 10F, 22F)
                        .texOffs(752, 0).addBox(-14F, -12F, -9F, 28F, 10F, 18F)
                        .texOffs(0, 139).addBox(-10F, -14F, -9.5F, 20F, 2F, 19F)
                        .texOffs(340, 220).addBox(-12F, -14F, -7.5F, 24F, 2F, 15F)
                        .texOffs(418, 220).addBox(-7F, -15F, -8F, 14F, 1F, 16F)
                        .texOffs(348, 301).addBox(-9F, -15F, -6F, 18F, 1F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_long2",
                CubeListBuilder.create()
                        .texOffs(186, 315).addBox(-3F, -11F, -7F, 6F, 11F, 1F)
                        .texOffs(170, 387).addBox(-2F, -12F, -7F, 4F, 1F, 1F)
                        .texOffs(180, 387).addBox(-1F, -13F, -7F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_long1",
                CubeListBuilder.create()
                        .texOffs(1008, 328).addBox(-3F, -9F, -8F, 6F, 9F, 1F)
                        .texOffs(186, 387).addBox(-2F, -10F, -8F, 4F, 1F, 1F)
                        .texOffs(196, 387).addBox(-1F, -11F, -8F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_plain",
                CubeListBuilder.create()
                        .texOffs(406, 369).addBox(-6F, -5F, -10F, 12F, 5F, 1F)
                        .texOffs(802, 382).addBox(-5F, -7F, -10F, 10F, 2F, 1F)
                        .texOffs(202, 387).addBox(-3F, -8F, -10F, 6F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_round1",
                CubeListBuilder.create()
                        .texOffs(794, 351).addBox(-9F, -7F, -11F, 18F, 7F, 1F)
                        .texOffs(824, 382).addBox(-8F, -9F, -11F, 16F, 2F, 1F)
                        .texOffs(216, 387).addBox(-6F, -10F, -11F, 12F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_round2",
                CubeListBuilder.create()
                        .texOffs(292, 340).addBox(-10F, -9F, -12F, 20F, 9F, 1F)
                        .texOffs(858, 382).addBox(-9F, -11F, -12F, 18F, 2F, 1F)
                        .texOffs(242, 387).addBox(-7F, -12F, -12F, 14F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_stub",
                CubeListBuilder.create()
                        .texOffs(686, 40).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(78, 139).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(966, 255).addBox(-7F, 2F, -7F, 14F, 1F, 14F)
                        .texOffs(408, 301).addBox(-8F, 2F, -6F, 16F, 1F, 12F)
                        .texOffs(464, 301).addBox(-5F, 1F, -6F, 10F, 1F, 12F)
                        .texOffs(92, 351).addBox(-7F, 1F, -4F, 14F, 1F, 8F)
                        .texOffs(136, 351).addBox(-3F, 0F, -4F, 6F, 1F, 8F)
                        .texOffs(364, 376).addBox(-5F, 0F, -2F, 10F, 1F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_fork",
                CubeListBuilder.create()
                        .texOffs(224, 116).addBox(-8F, 6F, -8F, 16F, 6F, 16F)
                        .texOffs(584, 201).addBox(-10F, 6F, -6F, 20F, 6F, 12F)
                        .texOffs(398, 160).addBox(-7F, 2F, -8F, 14F, 4F, 16F)
                        .texOffs(242, 238).addBox(-9F, 2F, -6F, 18F, 4F, 12F)
                        .texOffs(270, 286).addBox(-5F, 0F, -6F, 10F, 2F, 12F)
                        .texOffs(334, 340).addBox(-7F, 0F, -4F, 14F, 2F, 8F)
                        .texOffs(378, 340).addBox(-3F, -2F, -4F, 6F, 2F, 8F)
                        .texOffs(432, 369).addBox(-5F, -2F, -2F, 10F, 2F, 4F)
                        .texOffs(832, 351).addBox(-2F, -4F, -3F, 4F, 2F, 6F)
                        .texOffs(460, 369).addBox(-3F, -4F, -2F, 6F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_fan",
                CubeListBuilder.create()
                        .texOffs(302, 238).addBox(-8F, 10F, -7F, 16F, 2F, 14F)
                        .texOffs(200, 315).addBox(-10F, 10F, -5F, 20F, 2F, 10F)
                        .texOffs(648, 201).addBox(-11F, 8F, -8F, 22F, 2F, 16F)
                        .texOffs(314, 286).addBox(-13F, 8F, -6F, 26F, 2F, 12F)
                        .texOffs(138, 139).addBox(-13F, 3F, -8F, 26F, 5F, 16F)
                        .texOffs(478, 220).addBox(-15F, 3F, -6F, 30F, 5F, 12F)
                        .texOffs(362, 238).addBox(-11F, 1F, -7F, 22F, 2F, 14F)
                        .texOffs(260, 315).addBox(-13F, 1F, -5F, 26F, 2F, 10F)
                        .texOffs(530, 328).addBox(-7F, 0F, -5F, 14F, 1F, 10F)
                        .texOffs(462, 361).addBox(-9F, 0F, -3F, 18F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_vee",
                CubeListBuilder.create()
                        .texOffs(746, 40).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(272, 92).addBox(-8F, 3F, -7F, 16F, 9F, 14F)
                        .texOffs(434, 238).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(332, 315).addBox(-7F, 1F, -5F, 14F, 2F, 10F)
                        .texOffs(578, 328).addBox(-2F, 0F, -5F, 4F, 1F, 10F)
                        .texOffs(510, 361).addBox(-4F, 0F, -3F, 8F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_hoop",
                CubeListBuilder.create()
                        .texOffs(844, 0).addBox(-9F, 0F, -8F, 18F, 12F, 16F)
                        .texOffs(336, 40).addBox(-10F, 0F, -7F, 20F, 12F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_stair",
                CubeListBuilder.create()
                        .texOffs(332, 92).addBox(-10F, 3F, -7F, 7F, 9F, 14F)
                        .texOffs(572, 0).addBox(-3F, -1F, -8F, 6F, 13F, 16F)
                        .texOffs(488, 0).addBox(3F, -5F, -7F, 7F, 17F, 14F)
                        .texOffs(806, 40).addBox(-9F, 3F, -8F, 18F, 9F, 16F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_plume",
                CubeListBuilder.create()
                        .texOffs(374, 92).addBox(-9F, 5F, -8F, 18F, 7F, 16F)
                        .texOffs(284, 181).addBox(-11F, 5F, -6F, 22F, 7F, 12F)
                        .texOffs(352, 181).addBox(-8F, 2F, -8F, 16F, 3F, 16F)
                        .texOffs(0, 271).addBox(-10F, 2F, -6F, 20F, 3F, 12F)
                        .texOffs(508, 301).addBox(-5F, 1F, -6F, 10F, 1F, 12F)
                        .texOffs(164, 351).addBox(-7F, 1F, -4F, 14F, 1F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_spire",
                CubeListBuilder.create()
                        .texOffs(708, 67).addBox(-6F, 4F, -8F, 12F, 8F, 16F)
                        .texOffs(288, 116).addBox(-7F, 4F, -7F, 14F, 8F, 14F)
                        .texOffs(390, 286).addBox(-4.5F, 2F, -6F, 9F, 2F, 12F)
                        .texOffs(380, 315).addBox(-5.5F, 2F, -5F, 11F, 2F, 10F)
                        .texOffs(606, 328).addBox(-3F, 0F, -4.5F, 6F, 2F, 9F)
                        .texOffs(208, 351).addBox(-4F, 0F, -3.5F, 8F, 2F, 7F)
                        .texOffs(238, 351).addBox(-2F, -2F, -3.5F, 4F, 2F, 7F)
                        .texOffs(538, 361).addBox(-3F, -2F, -2.5F, 6F, 2F, 5F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_crown",
                CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-8F, 1F, -8F, 16F, 11F, 16F)
                        .texOffs(442, 92).addBox(-10F, 1F, -6F, 20F, 11F, 12F)
                        .texOffs(64, 271).addBox(-7F, 0F, -7F, 14F, 1F, 14F)
                        .texOffs(636, 328).addBox(-9F, 0F, -5F, 18F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_fin",
                CubeListBuilder.create()
                        .texOffs(482, 238).addBox(-6F, 10F, -7F, 12F, 2F, 14F)
                        .texOffs(422, 315).addBox(-8F, 10F, -5F, 16F, 2F, 10F)
                        .texOffs(506, 92).addBox(-7F, 3F, -8F, 14F, 7F, 16F)
                        .texOffs(416, 181).addBox(-9F, 3F, -6F, 18F, 7F, 12F)
                        .texOffs(534, 238).addBox(-6F, 1F, -7F, 12F, 2F, 14F)
                        .texOffs(474, 315).addBox(-8F, 1F, -5F, 16F, 2F, 10F)
                        .texOffs(692, 328).addBox(-3F, 0F, -5F, 6F, 1F, 10F)
                        .texOffs(560, 361).addBox(-5F, 0F, -3F, 10F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_cap",
                CubeListBuilder.create()
                        .texOffs(404, 40).addBox(-6F, 2F, -8F, 12F, 10F, 16F)
                        .texOffs(764, 67).addBox(-7F, 2F, -7F, 14F, 10F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_grin",
                CubeListBuilder.create()
                        .texOffs(460, 40).addBox(-4.5F, 3F, -8F, 9F, 10F, 16F)
                        .texOffs(344, 116).addBox(-6.5F, 3F, -6F, 13F, 10F, 12F)
                        .texOffs(562, 220).addBox(-3.5F, 0F, -7F, 7F, 3F, 14F)
                        .texOffs(552, 301).addBox(-5.5F, 0F, -5F, 11F, 3F, 10F)
                        .texOffs(566, 92).addBox(-13.5F, 4F, -7F, 7F, 9F, 14F)
                        .texOffs(120, 271).addBox(-13.5F, 1F, -6F, 6F, 3F, 12F)
                        .texOffs(608, 92).addBox(6.5F, 4F, -7F, 7F, 9F, 14F)
                        .texOffs(156, 271).addBox(7.5F, 1F, -6F, 6F, 3F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_croak",
                CubeListBuilder.create()
                        .texOffs(586, 238).addBox(-9F, 10F, -7F, 18F, 2F, 14F)
                        .texOffs(526, 315).addBox(-11F, 10F, -5F, 22F, 2F, 10F)
                        .texOffs(650, 92).addBox(-11F, 3F, -8F, 22F, 7F, 16F)
                        .texOffs(476, 181).addBox(-13F, 3F, -6F, 26F, 7F, 12F)
                        .texOffs(982, 139).addBox(-11F, -4F, -8F, 8F, 7F, 12F)
                        .texOffs(552, 181).addBox(3F, -4F, -8F, 8F, 7F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_tear",
                CubeListBuilder.create()
                        .texOffs(650, 238).addBox(-5F, 11F, -7F, 10F, 2F, 14F)
                        .texOffs(590, 315).addBox(-7F, 11F, -5F, 14F, 2F, 10F)
                        .texOffs(592, 181).addBox(-8F, 8F, -8F, 16F, 3F, 16F)
                        .texOffs(192, 271).addBox(-10F, 8F, -6F, 20F, 3F, 12F)
                        .texOffs(656, 181).addBox(-10F, 5F, -8F, 20F, 3F, 16F)
                        .texOffs(256, 271).addBox(-12F, 5F, -6F, 24F, 3F, 12F)
                        .texOffs(724, 201).addBox(-8F, 3F, -8F, 16F, 2F, 16F)
                        .texOffs(432, 286).addBox(-10F, 3F, -6F, 20F, 2F, 12F)
                        .texOffs(698, 238).addBox(-5.5F, 1F, -7F, 11F, 2F, 14F)
                        .texOffs(638, 315).addBox(-7.5F, 1F, -5F, 15F, 2F, 10F)
                        .texOffs(594, 301).addBox(-3F, 0F, -6F, 6F, 1F, 12F)
                        .texOffs(260, 351).addBox(-5F, 0F, -4F, 10F, 1F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_coal",
                CubeListBuilder.create()
                        .texOffs(604, 220).addBox(-8F, 10F, -7F, 16F, 3F, 14F)
                        .texOffs(328, 271).addBox(-9F, 10F, -6F, 18F, 3F, 12F)
                        .texOffs(394, 116).addBox(-12F, 4F, -8F, 24F, 6F, 16F)
                        .texOffs(728, 181).addBox(-12.5F, -1F, -7F, 13F, 5F, 14F)
                        .texOffs(496, 286).addBox(-11.5F, -4F, -5.5F, 7F, 3F, 11F)
                        .texOffs(532, 286).addBox(2.5F, 2F, -5F, 7F, 2F, 12F)
                        .texOffs(630, 301).addBox(10.5F, 5F, -5.5F, 3F, 4F, 9F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_twin",
                CubeListBuilder.create()
                        .texOffs(510, 40).addBox(-9F, 2F, -8F, 18F, 10F, 16F)
                        .texOffs(474, 116).addBox(-11F, 2F, -6F, 22F, 10F, 12F)
                        .texOffs(388, 271).addBox(-7F, 1F, -7F, 14F, 1F, 14F)
                        .texOffs(724, 328).addBox(-9F, 1F, -5F, 18F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_drift",
                CubeListBuilder.create()
                        .texOffs(578, 40).addBox(-6F, 2F, -8F, 12F, 10F, 16F)
                        .texOffs(542, 116).addBox(-8F, 2F, -6F, 16F, 10F, 12F)
                        .texOffs(444, 271).addBox(-5F, 1F, -7F, 10F, 1F, 14F)
                        .texOffs(780, 328).addBox(-7F, 1F, -5F, 14F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_glint",
                CubeListBuilder.create()
                        .texOffs(748, 238).addBox(-6F, 10F, -7F, 12F, 2F, 14F)
                        .texOffs(688, 315).addBox(-8F, 10F, -5F, 16F, 2F, 10F)
                        .texOffs(726, 92).addBox(-8F, 3F, -8F, 16F, 7F, 16F)
                        .texOffs(782, 181).addBox(-10F, 3F, -6F, 20F, 7F, 12F)
                        .texOffs(800, 238).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(740, 315).addBox(-7F, 1F, -5F, 14F, 2F, 10F)
                        .texOffs(828, 328).addBox(-2F, 0F, -5F, 4F, 1F, 10F)
                        .texOffs(592, 361).addBox(-4F, 0F, -3F, 8F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_soot",
                CubeListBuilder.create()
                        .texOffs(820, 67).addBox(-10.5F, 4F, -8F, 11F, 8F, 16F)
                        .texOffs(616, 0).addBox(-0.5F, -2F, -7.5F, 11F, 14F, 15F)
                        .texOffs(598, 116).addBox(-10F, 4F, -7F, 20F, 8F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_bell",
                CubeListBuilder.create()
                        .texOffs(788, 201).addBox(-13F, 11F, -8F, 26F, 2F, 16F)
                        .texOffs(570, 286).addBox(-15F, 11F, -6F, 30F, 2F, 12F)
                        .texOffs(872, 201).addBox(-10.5F, 9F, -8F, 21F, 2F, 16F)
                        .texOffs(654, 286).addBox(-12.5F, 9F, -6F, 25F, 2F, 12F)
                        .texOffs(222, 139).addBox(-8F, 4F, -8F, 16F, 5F, 16F)
                        .texOffs(664, 220).addBox(-10F, 4F, -6F, 20F, 5F, 12F)
                        .texOffs(846, 181).addBox(-7F, 1F, -8F, 14F, 3F, 16F)
                        .texOffs(492, 271).addBox(-9F, 1F, -6F, 18F, 3F, 12F)
                        .texOffs(728, 286).addBox(-4.5F, -1F, -6F, 9F, 2F, 12F)
                        .texOffs(406, 340).addBox(-6.5F, -1F, -4F, 13F, 2F, 8F)
                        .texOffs(296, 351).addBox(-1.5F, -2F, -4F, 3F, 1F, 8F)
                        .texOffs(392, 376).addBox(-3.5F, -2F, -2F, 7F, 1F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_moss",
                CubeListBuilder.create()
                        .texOffs(790, 92).addBox(-8F, 5F, -8F, 16F, 7F, 16F)
                        .texOffs(906, 181).addBox(-10F, 5F, -6F, 20F, 7F, 12F)
                        .texOffs(458, 160).addBox(-10F, 1F, -8F, 20F, 4F, 16F)
                        .texOffs(848, 238).addBox(-12F, 1F, -6F, 24F, 4F, 12F)
                        .texOffs(552, 271).addBox(-8F, 0F, -7F, 16F, 1F, 14F)
                        .texOffs(856, 328).addBox(-10F, 0F, -5F, 20F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_smoulder",
                CubeListBuilder.create()
                        .texOffs(530, 160).addBox(-12F, 9F, -8F, 24F, 4F, 16F)
                        .texOffs(920, 238).addBox(-14F, 9F, -6F, 28F, 4F, 12F)
                        .texOffs(0, 201).addBox(-10F, 6F, -8F, 20F, 3F, 16F)
                        .texOffs(612, 271).addBox(-12F, 6F, -6F, 24F, 3F, 12F)
                        .texOffs(72, 201).addBox(-8F, 3F, -8F, 16F, 3F, 16F)
                        .texOffs(684, 271).addBox(-10F, 3F, -6F, 20F, 3F, 12F)
                        .texOffs(728, 220).addBox(-6F, 0F, -7F, 12F, 3F, 14F)
                        .texOffs(654, 301).addBox(-8F, 0F, -5F, 16F, 3F, 10F)
                        .texOffs(788, 315).addBox(-8F, -2F, -5F, 4F, 2F, 10F)
                        .texOffs(916, 328).addBox(4F, -1F, -5F, 4F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_frost",
                CubeListBuilder.create()
                        .texOffs(874, 40).addBox(-6.5F, 3F, -8F, 13F, 9F, 16F)
                        .texOffs(854, 92).addBox(-7.5F, 3F, -7F, 15F, 9F, 14F)
                        .texOffs(748, 271).addBox(-5F, 0F, -6F, 10F, 3F, 12F)
                        .texOffs(706, 301).addBox(-6F, 0F, -5F, 12F, 3F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_echo_ear",
                CubeListBuilder.create()
                        .texOffs(932, 40).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(286, 139).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(0, 255).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(816, 315).addBox(-7F, 1F, -5F, 14F, 2F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_lump",
                CubeListBuilder.create()
                        .texOffs(48, 255).addBox(-10F, 11F, -7F, 20F, 2F, 14F)
                        .texOffs(864, 315).addBox(-12F, 11F, -5F, 24F, 2F, 10F)
                        .texOffs(666, 116).addBox(-12F, 5F, -8F, 24F, 6F, 16F)
                        .texOffs(0, 220).addBox(-14F, 5F, -6F, 28F, 6F, 12F)
                        .texOffs(136, 201).addBox(-10F, 2F, -8F, 20F, 3F, 16F)
                        .texOffs(792, 271).addBox(-12F, 2F, -6F, 24F, 3F, 12F)
                        .texOffs(864, 271).addBox(-6F, 1F, -7F, 12F, 1F, 14F)
                        .texOffs(944, 328).addBox(-8F, 1F, -5F, 16F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_needle",
                CubeListBuilder.create()
                        .texOffs(634, 40).addBox(-6F, 0F, -7F, 12F, 12F, 14F)
                        .texOffs(874, 67).addBox(-7F, 0F, -6F, 14F, 12F, 12F)
                        .texOffs(990, 116).addBox(-8F, -1F, -5F, 4F, 6F, 10F)
                        .texOffs(994, 67).addBox(3F, 2F, -5F, 5F, 7F, 10F)
                        .texOffs(448, 340).addBox(-3F, -2F, -4F, 6F, 2F, 8F)
                        .texOffs(852, 351).addBox(-4F, -2F, -3F, 8F, 2F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_weep",
                CubeListBuilder.create()
                        .texOffs(0, 67).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(346, 139).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(780, 220).addBox(-5F, 0F, -7F, 10F, 3F, 14F)
                        .texOffs(750, 301).addBox(-7F, 0F, -5F, 14F, 3F, 10F)
                        .texOffs(476, 340).addBox(-2F, -2F, -4F, 4F, 2F, 8F)
                        .texOffs(480, 369).addBox(-4F, -2F, -2F, 8F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_knot",
                CubeListBuilder.create()
                        .texOffs(60, 67).addBox(-6F, 3F, -8F, 12F, 9F, 16F)
                        .texOffs(406, 139).addBox(-8F, 3F, -6F, 16F, 9F, 12F)
                        .texOffs(770, 286).addBox(-4F, 1F, -6F, 8F, 2F, 12F)
                        .texOffs(500, 340).addBox(-6F, 1F, -4F, 12F, 2F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_blot",
                CubeListBuilder.create()
                        .texOffs(116, 67).addBox(-8F, 3F, -8F, 16F, 9F, 16F)
                        .texOffs(462, 139).addBox(-10F, 3F, -6F, 20F, 9F, 12F)
                        .texOffs(946, 201).addBox(-10.5F, -1F, -7F, 11F, 4F, 14F)
                        .texOffs(810, 286).addBox(3F, 1F, -6F, 6F, 2F, 12F)
                        .texOffs(932, 315).addBox(-14.5F, 5F, -4F, 5F, 4F, 8F)
                        .texOffs(798, 301).addBox(9.5F, 1F, -4F, 5F, 5F, 8F)
                        .texOffs(540, 340).addBox(-10.5F, -5F, -3F, 3F, 4F, 6F)
                        .texOffs(620, 361).addBox(12F, 8F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_hush",
                CubeListBuilder.create()
                        .texOffs(912, 0).addBox(-9F, 1F, -8F, 18F, 12F, 16F)
                        .texOffs(926, 67).addBox(-11F, 1F, -6F, 22F, 12F, 12F)
                        .texOffs(208, 201).addBox(-7F, -3F, -7.5F, 14F, 4F, 15F)
                        .texOffs(916, 271).addBox(-9F, -3F, -5.5F, 18F, 4F, 11F)
                        .texOffs(974, 271).addBox(-3F, -6F, -5F, 12F, 3F, 12F)
                        .texOffs(0, 340).addBox(4F, -8F, -3F, 8F, 3F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_stray",
                CubeListBuilder.create()
                        .texOffs(180, 67).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(526, 139).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(116, 255).addBox(-8.5F, 1F, -7F, 9F, 2F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_star_counter",
                CubeListBuilder.create()
                        .texOffs(240, 67).addBox(-6F, 3F, -8F, 12F, 9F, 16F)
                        .texOffs(586, 139).addBox(-8F, 3F, -6F, 16F, 9F, 12F)
                        .texOffs(846, 286).addBox(-4F, 1F, -6F, 8F, 2F, 12F)
                        .texOffs(558, 340).addBox(-6F, 1F, -4F, 12F, 2F, 8F)
                        .texOffs(318, 351).addBox(-1.5F, 0F, -4F, 3F, 1F, 8F)
                        .texOffs(414, 376).addBox(-3.5F, 0F, -2F, 7F, 1F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_sitter",
                CubeListBuilder.create()
                        .texOffs(912, 92).addBox(-11F, 6F, -8F, 22F, 7F, 16F)
                        .texOffs(266, 201).addBox(-13F, 6F, -6F, 26F, 7F, 12F)
                        .texOffs(828, 220).addBox(-8F, 3F, -7F, 16F, 3F, 14F)
                        .texOffs(824, 301).addBox(-10F, 3F, -5F, 20F, 3F, 10F)
                        .texOffs(958, 315).addBox(-4F, 1F, -5F, 8F, 2F, 10F)
                        .texOffs(880, 351).addBox(-6F, 1F, -3F, 12F, 2F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_drip",
                CubeListBuilder.create()
                        .texOffs(0, 92).addBox(-6F, 4F, -8F, 12F, 8F, 16F)
                        .texOffs(610, 160).addBox(-8F, 4F, -6F, 16F, 8F, 12F)
                        .texOffs(162, 255).addBox(-4F, 2F, -7F, 8F, 2F, 14F)
                        .texOffs(0, 328).addBox(-6F, 2F, -5F, 12F, 2F, 10F)
                        .texOffs(598, 340).addBox(-1.5F, 0F, -4F, 3F, 2F, 8F)
                        .texOffs(504, 369).addBox(-3.5F, 0F, -2F, 7F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_cinder",
                CubeListBuilder.create()
                        .texOffs(296, 67).addBox(-9F, 3F, -8F, 18F, 9F, 16F)
                        .texOffs(0, 116).addBox(-10F, 3F, -7F, 20F, 9F, 14F)
                        .texOffs(206, 255).addBox(-7F, 1F, -7F, 14F, 2F, 14F)
                        .texOffs(44, 328).addBox(-9F, 1F, -5F, 18F, 2F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_little_sun",
                CubeListBuilder.create()
                        .texOffs(262, 255).addBox(-4F, 13F, -7F, 8F, 2F, 14F)
                        .texOffs(100, 328).addBox(-6F, 13F, -5F, 12F, 2F, 10F)
                        .texOffs(80, 220).addBox(-6F, 11F, -8F, 12F, 2F, 16F)
                        .texOffs(886, 286).addBox(-8F, 11F, -6F, 16F, 2F, 12F)
                        .texOffs(56, 92).addBox(-8F, 3F, -8F, 16F, 8F, 16F)
                        .texOffs(666, 160).addBox(-10F, 3F, -6F, 20F, 8F, 12F)
                        .texOffs(306, 255).addBox(-6F, 1F, -7F, 12F, 2F, 14F)
                        .texOffs(144, 328).addBox(-8F, 1F, -5F, 16F, 2F, 10F)
                        .texOffs(32, 340).addBox(-4F, 0F, -5F, 8F, 1F, 10F)
                        .texOffs(634, 361).addBox(-6F, 0F, -3F, 12F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_sprout",
                CubeListBuilder.create()
                        .texOffs(120, 92).addBox(-8F, 4F, -8F, 16F, 8F, 16F)
                        .texOffs(730, 160).addBox(-10F, 4F, -6F, 20F, 8F, 12F)
                        .texOffs(358, 255).addBox(-7F, 2F, -7F, 14F, 2F, 14F)
                        .texOffs(196, 328).addBox(-9F, 2F, -5F, 18F, 2F, 10F)
                        .texOffs(68, 340).addBox(-4F, 1F, -5F, 8F, 1F, 10F)
                        .texOffs(670, 361).addBox(-6F, 1F, -3F, 12F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_echo",
                CubeListBuilder.create()
                        .texOffs(64, 40).addBox(-8F, 1F, -8F, 16F, 11F, 16F)
                        .texOffs(364, 67).addBox(-9F, 1F, -7F, 18F, 11F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_moon_calf",
                CubeListBuilder.create()
                        .texOffs(428, 67).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(642, 139).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(414, 255).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(252, 328).addBox(-7F, 1F, -5F, 14F, 2F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_last_one",
                CubeListBuilder.create()
                        .texOffs(488, 67).addBox(-6F, 3F, -8F, 12F, 9F, 16F)
                        .texOffs(702, 139).addBox(-8F, 3F, -6F, 16F, 9F, 12F)
                        .texOffs(884, 301).addBox(-4F, 2F, -6F, 8F, 1F, 12F)
                        .texOffs(340, 351).addBox(-6F, 2F, -4F, 12F, 1F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_stub_0",
                CubeListBuilder.create()
                        .texOffs(380, 351).addBox(-2F, -4F, -2F, 4F, 5F, 4F)
                        .texOffs(526, 369).addBox(-1F, -6F, -2F, 4F, 2F, 4F)
                        .texOffs(542, 369).addBox(1F, -8F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_fork_0",
                CubeListBuilder.create()
                        .texOffs(706, 361).addBox(-1.5F, -3F, -1.5F, 3F, 4F, 3F)
                        .texOffs(718, 361).addBox(-2.5F, -7F, -1.5F, 3F, 4F, 3F)
                        .texOffs(254, 382).addBox(-3F, -9F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.5F, -3F, 0F, 0F, 0F, -0.20944F));
        root.addOrReplaceChild("glow_fork_1",
                CubeListBuilder.create()
                        .texOffs(730, 361).addBox(-1.5F, -3F, -1.5F, 3F, 4F, 3F)
                        .texOffs(556, 369).addBox(-0.5F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(262, 382).addBox(1F, -8F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(1.5F, -3F, 0F, 0F, 0F, 0.20944F));
        root.addOrReplaceChild("glow_fan_0",
                CubeListBuilder.create()
                        .texOffs(742, 361).addBox(-1.5F, -5F, -1F, 3F, 5F, 2F),
                PartPose.offsetAndRotation(-3.2F, 0.5F, 0F, 0F, 0F, -0.94248F));
        root.addOrReplaceChild("glow_fan_1",
                CubeListBuilder.create()
                        .texOffs(916, 351).addBox(-1.5F, -6F, -1F, 3F, 6F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.5F, 0.4F, 0F, 0F, -0.47124F));
        root.addOrReplaceChild("glow_fan_2",
                CubeListBuilder.create()
                        .texOffs(396, 351).addBox(-1.5F, -7F, -1F, 3F, 7F, 2F),
                PartPose.offset(0F, 0.5F, 0F));
        root.addOrReplaceChild("glow_fan_3",
                CubeListBuilder.create()
                        .texOffs(926, 351).addBox(-1.5F, -6F, -1F, 3F, 6F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.5F, 0.4F, 0F, 0F, 0.47124F));
        root.addOrReplaceChild("glow_fan_4",
                CubeListBuilder.create()
                        .texOffs(752, 361).addBox(-1.5F, -5F, -1F, 3F, 5F, 2F),
                PartPose.offsetAndRotation(3.2F, 0.5F, 0F, 0F, 0F, 0.94248F));
        root.addOrReplaceChild("horn_vee_0",
                CubeListBuilder.create()
                        .texOffs(762, 361).addBox(-2.5F, -4F, -1.5F, 5F, 4F, 3F)
                        .texOffs(936, 351).addBox(-3F, -9F, -1.5F, 6F, 5F, 3F)
                        .texOffs(568, 369).addBox(-2F, -12F, -1.5F, 4F, 3F, 3F)
                        .texOffs(436, 376).addBox(-1F, -14F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.41888F));
        root.addOrReplaceChild("glow_vee_0",
                CubeListBuilder.create()
                        .texOffs(1016, 181).addBox(-1.5F, -10F, -2.3F, 3F, 8F, 1F)
                        .texOffs(270, 382).addBox(-1F, -13F, -2.3F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.41888F));
        root.addOrReplaceChild("horn_vee_1",
                CubeListBuilder.create()
                        .texOffs(778, 361).addBox(-2.5F, -4F, -1.5F, 5F, 4F, 3F)
                        .texOffs(954, 351).addBox(-3F, -9F, -1.5F, 6F, 5F, 3F)
                        .texOffs(582, 369).addBox(-2F, -12F, -1.5F, 4F, 3F, 3F)
                        .texOffs(446, 376).addBox(-1F, -14F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(5F, 4F, 1F, 0F, 0F, 0.41888F));
        root.addOrReplaceChild("glow_vee_1",
                CubeListBuilder.create()
                        .texOffs(1016, 340).addBox(-1.5F, -10F, -2.3F, 3F, 8F, 1F)
                        .texOffs(276, 382).addBox(-1F, -13F, -2.3F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(5F, 4F, 1F, 0F, 0F, 0.41888F));
        root.addOrReplaceChild("glow_hoop_0",
                CubeListBuilder.create()
                        .texOffs(620, 340).addBox(-6F, -6F, -1.5F, 2F, 7F, 3F)
                        .texOffs(630, 340).addBox(4F, -6F, -1.5F, 2F, 7F, 3F)
                        .texOffs(456, 376).addBox(-5F, -7F, -1.5F, 2F, 2F, 3F)
                        .texOffs(466, 376).addBox(3F, -7F, -1.5F, 2F, 2F, 3F)
                        .texOffs(476, 376).addBox(-4F, -8F, -1.5F, 8F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_stair_0",
                CubeListBuilder.create()
                        .texOffs(498, 376).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(896, 382).addBox(-0.5F, -4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-6.5F, 3F, 0F));
        root.addOrReplaceChild("glow_stair_1",
                CubeListBuilder.create()
                        .texOffs(510, 376).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(900, 382).addBox(-0.5F, -4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_stair_2",
                CubeListBuilder.create()
                        .texOffs(522, 376).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(904, 382).addBox(-0.5F, -4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(6.5F, -5F, 0F));
        root.addOrReplaceChild("glow_plume_0",
                CubeListBuilder.create()
                        .texOffs(406, 351).addBox(-2F, -3F, -3F, 4F, 3F, 6F)
                        .texOffs(794, 361).addBox(-3F, -3F, -2F, 6F, 3F, 4F),
                PartPose.offset(0F, 1F, 0F));
        root.addOrReplaceChild("glow_plume_1",
                CubeListBuilder.create()
                        .texOffs(640, 340).addBox(-3.5F, -3F, -3.5F, 7F, 3F, 7F)
                        .texOffs(972, 351).addBox(-4.5F, -3F, -2.5F, 9F, 3F, 5F),
                PartPose.offset(1.5F, -2F, 0F));
        root.addOrReplaceChild("glow_plume_2",
                CubeListBuilder.create()
                        .texOffs(668, 340).addBox(-2.5F, -3F, -3.5F, 5F, 3F, 7F)
                        .texOffs(1000, 351).addBox(-3.5F, -3F, -2.5F, 7F, 3F, 5F),
                PartPose.offset(-1.5F, -5F, 0F));
        root.addOrReplaceChild("glow_plume_3",
                CubeListBuilder.create()
                        .texOffs(596, 369).addBox(-1F, -2F, -2F, 2F, 2F, 4F)
                        .texOffs(282, 382).addBox(-2F, -2F, -1F, 4F, 2F, 2F),
                PartPose.offset(1F, -8F, 0F));
        root.addOrReplaceChild("glow_spire_0",
                CubeListBuilder.create()
                        .texOffs(0, 361).addBox(-2F, -4F, -2F, 4F, 4F, 4F)
                        .texOffs(814, 361).addBox(-1.5F, -8F, -1.5F, 3F, 4F, 3F)
                        .texOffs(534, 376).addBox(-1F, -11F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_crown_0",
                CubeListBuilder.create()
                        .texOffs(826, 361).addBox(-1.5F, -1F, -2F, 3F, 3F, 4F)
                        .texOffs(608, 369).addBox(-2F, -3F, -2F, 4F, 2F, 4F)
                        .texOffs(542, 376).addBox(-1F, -5F, -1.5F, 2F, 2F, 3F)
                        .texOffs(294, 382).addBox(-0.5F, -7F, -1F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-8F, 0F, -1F, 0F, 0F, -0.5236F));
        root.addOrReplaceChild("glow_crown_1",
                CubeListBuilder.create()
                        .texOffs(840, 361).addBox(-2F, -1F, -2F, 4F, 3F, 4F)
                        .texOffs(16, 361).addBox(-2.5F, -5F, -2F, 5F, 4F, 4F)
                        .texOffs(552, 376).addBox(-1.5F, -7F, -1.5F, 3F, 2F, 3F)
                        .texOffs(300, 382).addBox(-1F, -9F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-4.5F, 0F, 1F, 0F, 0F, -0.20944F));
        root.addOrReplaceChild("glow_crown_2",
                CubeListBuilder.create()
                        .texOffs(856, 361).addBox(-2.5F, -1F, -2F, 5F, 3F, 4F)
                        .texOffs(692, 340).addBox(-3F, -7F, -2F, 6F, 6F, 4F)
                        .texOffs(564, 376).addBox(-2F, -9F, -1.5F, 4F, 2F, 3F)
                        .texOffs(308, 382).addBox(-1.5F, -11F, -1F, 3F, 2F, 2F),
                PartPose.offset(0F, 0F, -1F));
        root.addOrReplaceChild("glow_crown_3",
                CubeListBuilder.create()
                        .texOffs(874, 361).addBox(-2F, -1F, -2F, 4F, 3F, 4F)
                        .texOffs(890, 361).addBox(-2.5F, -4F, -2F, 5F, 3F, 4F)
                        .texOffs(578, 376).addBox(-1.5F, -6F, -1.5F, 3F, 2F, 3F)
                        .texOffs(318, 382).addBox(-1F, -8F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(5F, 0F, 1F, 0F, 0F, 0.24435F));
        root.addOrReplaceChild("glow_crown_4",
                CubeListBuilder.create()
                        .texOffs(908, 361).addBox(-1.5F, -1F, -2F, 3F, 3F, 4F)
                        .texOffs(624, 369).addBox(-2F, -3F, -2F, 4F, 2F, 4F)
                        .texOffs(590, 376).addBox(-1F, -5F, -1.5F, 2F, 2F, 3F)
                        .texOffs(326, 382).addBox(-0.5F, -7F, -1F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(8.5F, 0F, -1F, 0F, 0F, 0.55851F));
        root.addOrReplaceChild("glow_fin_0",
                CubeListBuilder.create()
                        .texOffs(922, 361).addBox(-2F, -1F, -1F, 2F, 5F, 2F)
                        .texOffs(34, 361).addBox(-4F, 0F, 0F, 2F, 6F, 2F)
                        .texOffs(42, 361).addBox(-6F, 2F, 1F, 2F, 6F, 2F),
                PartPose.offset(-8.5F, 7F, 0F));
        root.addOrReplaceChild("glow_fin_1",
                CubeListBuilder.create()
                        .texOffs(930, 361).addBox(0F, -1F, -1F, 2F, 5F, 2F)
                        .texOffs(50, 361).addBox(2F, 0F, 0F, 2F, 6F, 2F)
                        .texOffs(58, 361).addBox(4F, 2F, 1F, 2F, 6F, 2F),
                PartPose.offset(8.5F, 7F, 0F));
        root.addOrReplaceChild("glow_fin_2",
                CubeListBuilder.create()
                        .texOffs(640, 369).addBox(-1F, -2F, -4.5F, 2F, 3F, 3F)
                        .texOffs(426, 351).addBox(-1.5F, -5F, -1.5F, 3F, 6F, 3F)
                        .texOffs(996, 328).addBox(-1.5F, -7F, 1.5F, 3F, 8F, 3F)
                        .texOffs(66, 361).addBox(-1F, -5F, 4.5F, 2F, 5F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("horn_cap_0",
                CubeListBuilder.create()
                        .texOffs(184, 92).addBox(-11F, -2F, -11F, 22F, 2F, 22F)
                        .texOffs(794, 160).addBox(-13F, -2F, -9F, 26F, 2F, 18F)
                        .texOffs(128, 40).addBox(-11F, -5F, -12F, 22F, 3F, 24F)
                        .texOffs(758, 139).addBox(-14F, -5F, -9F, 28F, 3F, 18F)
                        .texOffs(746, 116).addBox(-8F, -7F, -10F, 16F, 2F, 20F)
                        .texOffs(462, 255).addBox(-11F, -7F, -7F, 22F, 2F, 14F)
                        .texOffs(0, 286).addBox(-4F, -8F, -7F, 8F, 1F, 14F)
                        .texOffs(438, 351).addBox(-7F, -8F, -4F, 14F, 1F, 8F),
                PartPose.offset(0F, 3F, 0F));
        root.addOrReplaceChild("glow_cap_0",
                CubeListBuilder.create()
                        .texOffs(332, 382).addBox(-10.5F, -5F, -12.5F, 5F, 3F, 1F)
                        .texOffs(908, 382).addBox(-1F, -5F, -12.5F, 4F, 2F, 1F)
                        .texOffs(344, 382).addBox(7.5F, -4F, -12F, 3F, 2F, 2F)
                        .texOffs(76, 361).addBox(1F, -9F, -3F, 6F, 2F, 6F)
                        .texOffs(938, 361).addBox(-8.5F, -8F, -6.5F, 5F, 2F, 5F)
                        .texOffs(272, 387).addBox(-10F, 0F, -11F, 20F, 1F, 1F),
                PartPose.offset(0F, 3F, 0F));
        root.addOrReplaceChild("glow_grin_0",
                CubeListBuilder.create()
                        .texOffs(100, 361).addBox(-2.5F, 0F, -2.5F, 5F, 3F, 5F)
                        .texOffs(958, 361).addBox(-2F, -3F, -2F, 4F, 3F, 4F)
                        .texOffs(600, 376).addBox(-4F, -4F, -1.5F, 4F, 2F, 3F)
                        .texOffs(650, 369).addBox(2F, -1F, -2F, 6F, 2F, 4F)
                        .texOffs(614, 376).addBox(6.5F, 0F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_grin_1",
                CubeListBuilder.create()
                        .texOffs(918, 382).addBox(-3F, -2F, -0.5F, 3F, 2F, 1F)
                        .texOffs(926, 382).addBox(-6F, -3F, -0.5F, 3F, 2F, 1F)
                        .texOffs(934, 382).addBox(-8F, -4F, -0.5F, 2F, 2F, 1F),
                PartPose.offset(0F, 13F, -8F));
        root.addOrReplaceChild("glow_grin_2",
                CubeListBuilder.create()
                        .texOffs(940, 382).addBox(0F, -2F, -0.5F, 3F, 2F, 1F)
                        .texOffs(948, 382).addBox(3F, -3F, -0.5F, 3F, 2F, 1F)
                        .texOffs(956, 382).addBox(6F, -4F, -0.5F, 2F, 2F, 1F),
                PartPose.offset(0F, 13F, -8F));
        root.addOrReplaceChild("glow_croak_0",
                CubeListBuilder.create()
                        .texOffs(120, 361).addBox(-2F, -2F, -3F, 4F, 2F, 6F)
                        .texOffs(670, 369).addBox(-3F, -2F, -2F, 6F, 2F, 4F),
                PartPose.offset(-7F, -4F, -1F));
        root.addOrReplaceChild("glow_croak_1",
                CubeListBuilder.create()
                        .texOffs(140, 361).addBox(-2F, -2F, -3F, 4F, 2F, 6F)
                        .texOffs(690, 369).addBox(-3F, -2F, -2F, 6F, 2F, 4F),
                PartPose.offset(7F, -4F, -1F));
        root.addOrReplaceChild("glow_tear_0",
                CubeListBuilder.create()
                        .texOffs(482, 351).addBox(-2F, -4F, -2F, 4F, 5F, 4F)
                        .texOffs(710, 369).addBox(-1F, -5F, -2F, 8F, 2F, 4F)
                        .texOffs(734, 369).addBox(6.5F, -4F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_tear_1",
                CubeListBuilder.create()
                        .texOffs(962, 382).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F)
                        .texOffs(746, 369).addBox(-1.5F, 2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(8F, -1F, 0F));
        root.addOrReplaceChild("glow_coal_0",
                CubeListBuilder.create()
                        .texOffs(966, 382).addBox(-9.5F, 2F, -8.6F, 1F, 2F, 1F)
                        .texOffs(354, 382).addBox(-8.5F, 3F, -8.6F, 1F, 3F, 1F)
                        .texOffs(970, 382).addBox(-9.5F, 6F, -8.6F, 1F, 2F, 1F)
                        .texOffs(358, 382).addBox(-8.5F, 8F, -8.6F, 1F, 3F, 1F)
                        .texOffs(314, 387).addBox(-10.5F, 6F, -8.6F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_coal_1",
                CubeListBuilder.create()
                        .texOffs(362, 382).addBox(-0.5F, 1F, -8.6F, 1F, 3F, 1F)
                        .texOffs(974, 382).addBox(0.5F, 4F, -8.6F, 1F, 2F, 1F)
                        .texOffs(978, 382).addBox(-0.5F, 6F, -8.6F, 1F, 2F, 1F)
                        .texOffs(318, 387).addBox(0F, 0F, -8.1F, 2F, 1F, 1F)
                        .texOffs(324, 387).addBox(-2F, 9F, -8.6F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_coal_2",
                CubeListBuilder.create()
                        .texOffs(982, 382).addBox(8.5F, 3F, -8.6F, 1F, 2F, 1F)
                        .texOffs(366, 382).addBox(7.5F, 5F, -8.6F, 1F, 3F, 1F)
                        .texOffs(370, 382).addBox(8.5F, 8F, -8.6F, 1F, 3F, 1F)
                        .texOffs(330, 387).addBox(9.5F, 7F, -8.6F, 1F, 1F, 1F)
                        .texOffs(334, 387).addBox(6.5F, 5F, -8.6F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_coal_3",
                CubeListBuilder.create()
                        .texOffs(974, 361).addBox(5F, 0F, -1F, 4F, 3F, 4F)
                        .texOffs(374, 382).addBox(7F, -2F, 0F, 2F, 2F, 2F)
                        .texOffs(626, 376).addBox(-1.5F, -3F, -1.5F, 3F, 2F, 3F)
                        .texOffs(758, 369).addBox(-10F, -5F, -2.5F, 4F, 1F, 5F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_twin_0",
                CubeListBuilder.create()
                        .texOffs(160, 361).addBox(-2F, -3F, -2F, 4F, 4F, 4F)
                        .texOffs(776, 369).addBox(-3F, -5F, -2F, 4F, 2F, 4F)
                        .texOffs(792, 369).addBox(-5F, -7F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(-4.5F, 1F, 0F));
        root.addOrReplaceChild("glow_twin_1",
                CubeListBuilder.create()
                        .texOffs(176, 361).addBox(-2F, -3F, -2F, 4F, 4F, 4F)
                        .texOffs(806, 369).addBox(-1F, -5F, -2F, 4F, 2F, 4F)
                        .texOffs(822, 369).addBox(1F, -7F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(4.5F, 1F, 0F));
        root.addOrReplaceChild("glow_drift_0",
                CubeListBuilder.create()
                        .texOffs(850, 139).addBox(-10F, 0F, -9F, 20F, 3F, 18F)
                        .texOffs(888, 220).addBox(-12F, 0F, -7F, 24F, 3F, 14F)
                        .texOffs(942, 286).addBox(6F, 3F, -6F, 6F, 2F, 12F)
                        .texOffs(924, 301).addBox(-12F, 3F, -5F, 4F, 3F, 10F)
                        .texOffs(534, 255).addBox(-6F, -2F, -7F, 14F, 2F, 14F)
                        .texOffs(300, 328).addBox(-8F, -2F, -5F, 18F, 2F, 10F)
                        .texOffs(356, 328).addBox(-1F, -4F, -5F, 8F, 2F, 10F)
                        .texOffs(192, 361).addBox(-3F, -4F, -3F, 12F, 2F, 6F)
                        .texOffs(228, 361).addBox(3F, -6F, -3F, 4F, 2F, 6F)
                        .texOffs(836, 369).addBox(2F, -6F, -2F, 6F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_drift_1",
                CubeListBuilder.create()
                        .texOffs(338, 387).addBox(-1.5F, 0F, -0.5F, 3F, 1F, 1F)
                        .texOffs(382, 382).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-9F, -3F, -2F));
        root.addOrReplaceChild("glow_drift_2",
                CubeListBuilder.create()
                        .texOffs(346, 387).addBox(-1.5F, 0F, -0.5F, 3F, 1F, 1F)
                        .texOffs(386, 382).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(9F, -5F, -2F));
        root.addOrReplaceChild("glow_drift_3",
                CubeListBuilder.create()
                        .texOffs(354, 387).addBox(-1.5F, 0F, -0.5F, 3F, 1F, 1F)
                        .texOffs(390, 382).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(3F, -8F, -2F));
        root.addOrReplaceChild("glow_glint_0",
                CubeListBuilder.create()
                        .texOffs(638, 376).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F)
                        .texOffs(856, 369).addBox(-3F, -3F, -2F, 6F, 2F, 4F)
                        .texOffs(248, 361).addBox(-4.5F, -6F, -2.5F, 9F, 3F, 5F)
                        .texOffs(876, 369).addBox(-3F, -8F, -2F, 6F, 2F, 4F)
                        .texOffs(650, 376).addBox(-1.5F, -10F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_glint_1",
                CubeListBuilder.create()
                        .texOffs(662, 376).addBox(-1F, -2F, -1F, 2F, 3F, 2F)
                        .texOffs(670, 376).addBox(-1.5F, -5F, -1F, 3F, 3F, 2F)
                        .texOffs(986, 382).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-8F, 3F, 0F, 0F, 0F, -0.66323F));
        root.addOrReplaceChild("glow_glint_2",
                CubeListBuilder.create()
                        .texOffs(680, 376).addBox(-1F, -2F, -1F, 2F, 3F, 2F)
                        .texOffs(688, 376).addBox(-1.5F, -5F, -1F, 3F, 3F, 2F)
                        .texOffs(990, 382).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(8F, 3F, 0F, 0F, 0F, 0.66323F));
        root.addOrReplaceChild("glow_soot_0",
                CubeListBuilder.create()
                        .texOffs(952, 301).addBox(-4.5F, -4F, -4.5F, 9F, 4F, 9F)
                        .texOffs(498, 351).addBox(-6.5F, -4F, -2.5F, 13F, 4F, 5F)
                        .texOffs(712, 340).addBox(-4.5F, -7F, -3.5F, 7F, 3F, 7F)
                        .texOffs(276, 361).addBox(-5.5F, -7F, -2.5F, 9F, 3F, 5F)
                        .texOffs(896, 369).addBox(-5.5F, -9F, -2F, 5F, 2F, 4F),
                PartPose.offset(-7F, 4F, 0F));
        root.addOrReplaceChild("glow_soot_1",
                CubeListBuilder.create()
                        .texOffs(362, 387).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F)
                        .texOffs(914, 369).addBox(-1.5F, -4F, -1.5F, 3F, 3F, 3F)
                        .texOffs(994, 382).addBox(-0.5F, -6F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(5F, -2F, 0F));
        root.addOrReplaceChild("glow_bell_0",
                CubeListBuilder.create()
                        .texOffs(304, 361).addBox(-4.5F, -4F, -1.5F, 2F, 5F, 3F)
                        .texOffs(314, 361).addBox(2.5F, -4F, -1.5F, 2F, 5F, 3F)
                        .texOffs(698, 376).addBox(-3.5F, -6F, -1.5F, 7F, 2F, 3F),
                PartPose.offset(0F, -2F, 0F));
        root.addOrReplaceChild("glow_bell_1",
                CubeListBuilder.create()
                        .texOffs(366, 387).addBox(-12F, 11F, -8.6F, 24F, 1F, 1F)
                        .texOffs(416, 387).addBox(-7F, 3F, -8.6F, 14F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_moss_0",
                CubeListBuilder.create()
                        .texOffs(104, 340).addBox(-9.5F, -3F, -3.5F, 7F, 4F, 7F)
                        .texOffs(740, 340).addBox(2.5F, -2F, -3.5F, 7F, 3F, 7F)
                        .texOffs(768, 340).addBox(-3F, -1F, -4F, 6F, 2F, 8F)
                        .texOffs(718, 376).addBox(-8F, -4F, -2F, 4F, 1F, 4F)
                        .texOffs(734, 376).addBox(0F, -4F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_moss_1",
                CubeListBuilder.create()
                        .texOffs(796, 340).addBox(-2.5F, -1F, -1.5F, 3F, 7F, 3F)
                        .texOffs(926, 369).addBox(-2F, 6F, -1F, 2F, 4F, 2F)
                        .texOffs(990, 361).addBox(0.5F, -1F, -6F, 3F, 5F, 2F)
                        .texOffs(534, 351).addBox(-4F, -1F, -0.5F, 2F, 6F, 3F),
                PartPose.offset(-11F, 3F, -2F));
        root.addOrReplaceChild("glow_moss_2",
                CubeListBuilder.create()
                        .texOffs(808, 340).addBox(-0.5F, -1F, -1.5F, 3F, 7F, 3F)
                        .texOffs(1000, 361).addBox(0F, 6F, -1F, 2F, 5F, 2F)
                        .texOffs(1008, 361).addBox(-3.5F, -1F, -6F, 3F, 5F, 2F)
                        .texOffs(820, 340).addBox(2F, -1F, -0.5F, 2F, 7F, 3F),
                PartPose.offset(11F, 3F, -2F));
        root.addOrReplaceChild("glow_smoulder_0",
                CubeListBuilder.create()
                        .texOffs(0, 369).addBox(-1.5F, -3F, -2F, 5F, 3F, 4F)
                        .texOffs(742, 376).addBox(1.5F, -5F, -1.5F, 5F, 2F, 3F)
                        .texOffs(758, 376).addBox(-1.5F, -6F, -1.5F, 5F, 2F, 3F)
                        .texOffs(774, 376).addBox(-4F, -8F, -1.5F, 4F, 2F, 3F)
                        .texOffs(998, 382).addBox(-1.5F, -9F, -1F, 3F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_smoulder_1",
                CubeListBuilder.create()
                        .texOffs(1020, 369).addBox(-10.5F, 7F, -8.6F, 1F, 4F, 1F)
                        .texOffs(1008, 382).addBox(-9.5F, 6F, -8.6F, 1F, 2F, 1F)
                        .texOffs(394, 382).addBox(9.5F, 8F, -8.6F, 1F, 3F, 1F)
                        .texOffs(398, 382).addBox(8.5F, 6F, -8.6F, 1F, 3F, 1F)
                        .texOffs(446, 387).addBox(-9.5F, 11F, -8.6F, 3F, 1F, 1F)
                        .texOffs(454, 387).addBox(6F, 11F, -8.6F, 2F, 1F, 1F)
                        .texOffs(402, 382).addBox(-2.5F, -1F, -7.6F, 1F, 3F, 1F)
                        .texOffs(406, 382).addBox(2.5F, 0F, -7.6F, 1F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_frost_0",
                CubeListBuilder.create()
                        .texOffs(1006, 220).addBox(-1.5F, -10F, -1.5F, 3F, 11F, 3F)
                        .texOffs(410, 382).addBox(-4.5F, -7F, -1F, 9F, 2F, 2F)
                        .texOffs(1012, 382).addBox(-4.5F, -8F, -1F, 1F, 1F, 2F)
                        .texOffs(1018, 382).addBox(3.5F, -8F, -1F, 1F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_frost_1",
                CubeListBuilder.create()
                        .texOffs(1012, 238).addBox(-1.5F, -9F, -1.5F, 3F, 9F, 3F)
                        .texOffs(432, 382).addBox(-3.5F, -7F, -1F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(-4F, 4F, 0F, 0F, 0F, -1.1868F));
        root.addOrReplaceChild("glow_frost_2",
                CubeListBuilder.create()
                        .texOffs(994, 315).addBox(-1.5F, -9F, -1.5F, 3F, 9F, 3F)
                        .texOffs(450, 382).addBox(-3.5F, -7F, -1F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(4F, 4F, 0F, 0F, 0F, 1.1868F));
        root.addOrReplaceChild("horn_echo_ear_0",
                CubeListBuilder.create()
                        .texOffs(18, 369).addBox(-3F, -4F, -1.5F, 6F, 4F, 3F)
                        .texOffs(324, 361).addBox(-3.5F, -9F, -1.5F, 7F, 5F, 3F)
                        .texOffs(934, 369).addBox(-2.5F, -12F, -1.5F, 5F, 3F, 3F)
                        .texOffs(468, 382).addBox(-1.5F, -13F, -1.5F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.17453F));
        root.addOrReplaceChild("glow_echo_ear_0",
                CubeListBuilder.create()
                        .texOffs(788, 376).addBox(-2.5F, -5F, -2.3F, 5F, 4F, 1F)
                        .texOffs(950, 369).addBox(-2.5F, -9F, -2.3F, 5F, 5F, 1F)
                        .texOffs(480, 382).addBox(-2F, -12F, -2.3F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.17453F));
        root.addOrReplaceChild("horn_echo_ear_1",
                CubeListBuilder.create()
                        .texOffs(962, 369).addBox(-2.5F, -2F, -1.5F, 5F, 3F, 3F)
                        .texOffs(132, 340).addBox(-4.5F, -10F, -1.5F, 9F, 8F, 3F)
                        .texOffs(544, 351).addBox(-6.5F, -10F, 0.5F, 13F, 8F, 1F)
                        .texOffs(800, 376).addBox(-4.5F, -12F, -1.5F, 9F, 2F, 3F),
                PartPose.offsetAndRotation(6F, 5F, 1F, 0F, 0F, 1.0821F));
        root.addOrReplaceChild("glow_echo_ear_1",
                CubeListBuilder.create()
                        .texOffs(1018, 116).addBox(-1F, -11F, -2.3F, 2F, 10F, 1F)
                        .texOffs(1020, 0).addBox(-3.5F, -10F, -2.3F, 1F, 7F, 1F)
                        .texOffs(1018, 220).addBox(2.5F, -10F, -2.3F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(6F, 5F, 1F, 0F, 0F, 1.0821F));
        root.addOrReplaceChild("horn_lump_0",
                CubeListBuilder.create()
                        .texOffs(964, 220).addBox(-4.5F, -5F, -6F, 9F, 5F, 12F)
                        .texOffs(0, 315).addBox(-6.5F, -5F, -4F, 13F, 5F, 8F)
                        .texOffs(830, 340).addBox(-2.5F, -7F, -4F, 5F, 2F, 8F)
                        .texOffs(978, 369).addBox(-4.5F, -7F, -2F, 9F, 2F, 4F),
                PartPose.offsetAndRotation(6F, 2F, 0F, 0F, 0F, 0.15708F));
        root.addOrReplaceChild("glow_lump_0",
                CubeListBuilder.create()
                        .texOffs(824, 376).addBox(-3F, -9F, -1F, 2F, 3F, 2F)
                        .texOffs(36, 369).addBox(-5F, -10F, -2.5F, 6F, 2F, 5F)
                        .texOffs(490, 382).addBox(2F, -7F, -3F, 2F, 2F, 2F)
                        .texOffs(832, 376).addBox(1F, -8F, -4F, 4F, 1F, 4F),
                PartPose.offsetAndRotation(6F, 2F, 0F, 0F, 0F, 0.15708F));
        root.addOrReplaceChild("glow_lump_1",
                CubeListBuilder.create()
                        .texOffs(0, 387).addBox(-8.5F, 0F, -0.5F, 3F, 2F, 1F)
                        .texOffs(8, 387).addBox(-6F, -1F, -0.5F, 3F, 2F, 1F)
                        .texOffs(16, 387).addBox(-3F, 0F, -0.5F, 3F, 2F, 1F)
                        .texOffs(24, 387).addBox(0F, -1F, -0.5F, 3F, 2F, 1F)
                        .texOffs(32, 387).addBox(3F, -2F, -0.5F, 3F, 2F, 1F)
                        .texOffs(40, 387).addBox(6F, -3F, -0.5F, 2F, 2F, 1F),
                PartPose.offset(0F, 12F, -8F));
        root.addOrReplaceChild("glow_needle_0",
                CubeListBuilder.create()
                        .texOffs(1004, 369).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(0F, -2F, 0F));
        root.addOrReplaceChild("glow_needle_1",
                CubeListBuilder.create()
                        .texOffs(498, 382).addBox(-1.5F, 0F, -1.5F, 3F, 1F, 3F)
                        .texOffs(0, 376).addBox(-2.5F, -2F, -2F, 5F, 2F, 4F)
                        .texOffs(510, 382).addBox(-1.5F, -3F, -1.5F, 3F, 1F, 3F)
                        .texOffs(460, 387).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, -6F, 0F));
        root.addOrReplaceChild("glow_weep_0",
                CubeListBuilder.create()
                        .texOffs(58, 369).addBox(-7F, -3F, -2F, 7F, 3F, 4F)
                        .texOffs(80, 369).addBox(-11.5F, -2F, -2F, 5F, 3F, 4F)
                        .texOffs(572, 351).addBox(-14F, -1F, -2F, 3F, 5F, 4F)
                        .texOffs(1006, 315).addBox(-14.5F, 3F, -2F, 2F, 8F, 4F)
                        .texOffs(522, 382).addBox(-14F, 11F, -1F, 1F, 2F, 2F),
                PartPose.offset(0F, -2F, 0F));
        root.addOrReplaceChild("glow_weep_1",
                CubeListBuilder.create()
                        .texOffs(98, 369).addBox(0F, -3F, -2F, 7F, 3F, 4F)
                        .texOffs(120, 369).addBox(6.5F, -2F, -2F, 5F, 3F, 4F)
                        .texOffs(586, 351).addBox(11F, -1F, -2F, 3F, 5F, 4F)
                        .texOffs(1000, 238).addBox(12.5F, 3F, -2F, 2F, 10F, 4F)
                        .texOffs(528, 382).addBox(13F, 13F, -1F, 1F, 2F, 2F),
                PartPose.offset(0F, -2F, 0F));
        root.addOrReplaceChild("glow_knot_0",
                CubeListBuilder.create()
                        .texOffs(1008, 369).addBox(-4.5F, -4F, -1.5F, 3F, 3F, 3F)
                        .texOffs(18, 376).addBox(-6.5F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(848, 376).addBox(-11F, -7F, -1.5F, 6F, 2F, 3F)
                        .texOffs(600, 351).addBox(-12F, -6F, -1.5F, 2F, 6F, 3F)
                        .texOffs(866, 376).addBox(-11F, 0F, -1.5F, 6F, 2F, 3F)
                        .texOffs(30, 376).addBox(-6.5F, -2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_knot_1",
                CubeListBuilder.create()
                        .texOffs(42, 376).addBox(1.5F, -4F, -1.5F, 3F, 3F, 3F)
                        .texOffs(54, 376).addBox(3.5F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(884, 376).addBox(5F, -7F, -1.5F, 6F, 2F, 3F)
                        .texOffs(610, 351).addBox(10F, -6F, -1.5F, 2F, 6F, 3F)
                        .texOffs(902, 376).addBox(5F, 0F, -1.5F, 6F, 2F, 3F)
                        .texOffs(66, 376).addBox(3.5F, -2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_knot_2",
                CubeListBuilder.create()
                        .texOffs(392, 328).addBox(-2.5F, -5F, -3F, 5F, 6F, 6F)
                        .texOffs(138, 369).addBox(-4F, -2F, -6F, 2F, 5F, 2F)
                        .texOffs(146, 369).addBox(2F, -1F, -6F, 2F, 5F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_blot_0",
                CubeListBuilder.create()
                        .texOffs(78, 376).addBox(-1.5F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(464, 387).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-3F, -5F, 0F));
        root.addOrReplaceChild("glow_blot_1",
                CubeListBuilder.create()
                        .texOffs(344, 361).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F)
                        .texOffs(534, 382).addBox(-2.5F, -5F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(5F, -1F, 0F));
        root.addOrReplaceChild("glow_blot_2",
                CubeListBuilder.create()
                        .texOffs(546, 382).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offset(11F, -6F, 0F));
        root.addOrReplaceChild("glow_blot_3",
                CubeListBuilder.create()
                        .texOffs(46, 387).addBox(-7.5F, 0F, -8.6F, 3F, 2F, 1F)
                        .texOffs(54, 387).addBox(-8F, 1F, -8.6F, 2F, 2F, 1F)
                        .texOffs(60, 387).addBox(7F, 8F, -8.6F, 2F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_hush_0",
                CubeListBuilder.create()
                        .texOffs(856, 340).addBox(-2.5F, -5F, -2.5F, 5F, 5F, 5F)
                        .texOffs(920, 376).addBox(-1.5F, 0F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(12.5F, -1F, 1F));
        root.addOrReplaceChild("glow_stray_0",
                CubeListBuilder.create()
                        .texOffs(154, 369).addBox(-2.5F, -3F, -2F, 5F, 3F, 4F)
                        .texOffs(932, 376).addBox(-1F, -5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(554, 382).addBox(1F, -7F, -1F, 2F, 2F, 2F),
                PartPose.offset(5F, -3F, 0F));
        root.addOrReplaceChild("horn_stray_1",
                CubeListBuilder.create()
                        .texOffs(172, 369).addBox(-2.5F, -4F, -1.5F, 5F, 4F, 3F)
                        .texOffs(188, 369).addBox(-3F, -8F, -1.5F, 6F, 4F, 3F)
                        .texOffs(946, 376).addBox(-2F, -10F, -1.5F, 4F, 2F, 3F),
                PartPose.offsetAndRotation(-7F, 4F, 1F, 0F, 0F, -0.59341F));
        root.addOrReplaceChild("glow_stray_1",
                CubeListBuilder.create()
                        .texOffs(206, 369).addBox(-1.5F, -8F, -2.3F, 3F, 6F, 1F),
                PartPose.offsetAndRotation(-7F, 4F, 1F, 0F, 0F, -0.59341F));
        root.addOrReplaceChild("glow_stray_2",
                CubeListBuilder.create()
                        .texOffs(214, 369).addBox(0F, -5F, -1F, 2F, 5F, 2F)
                        .texOffs(222, 369).addBox(2F, -3F, 0F, 2F, 5F, 2F),
                PartPose.offset(9F, 9F, 0F));
        root.addOrReplaceChild("glow_star_counter_0",
                CubeListBuilder.create()
                        .texOffs(1018, 315).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(66, 387).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(960, 376).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(-13F, 1F, 0F));
        root.addOrReplaceChild("glow_star_counter_1",
                CubeListBuilder.create()
                        .texOffs(1018, 361).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(80, 387).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(970, 376).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(-7.5F, -4F, 0F));
        root.addOrReplaceChild("glow_star_counter_2",
                CubeListBuilder.create()
                        .texOffs(230, 369).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(94, 387).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(980, 376).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(0F, -6F, 0F));
        root.addOrReplaceChild("glow_star_counter_3",
                CubeListBuilder.create()
                        .texOffs(236, 369).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(108, 387).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(990, 376).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(7.5F, -4F, 0F));
        root.addOrReplaceChild("glow_star_counter_4",
                CubeListBuilder.create()
                        .texOffs(242, 369).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(122, 387).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(1000, 376).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(13F, 1F, 0F));
        root.addOrReplaceChild("glow_sitter_0",
                CubeListBuilder.create()
                        .texOffs(156, 340).addBox(-9.5F, -5F, -3F, 15F, 5F, 6F)
                        .texOffs(0, 382).addBox(-6.5F, -6F, -2F, 9F, 1F, 4F)
                        .texOffs(26, 382).addBox(-6.5F, 0F, -2F, 9F, 1F, 4F)
                        .texOffs(248, 369).addBox(-12.5F, -4F, -2F, 3F, 3F, 4F)
                        .texOffs(1010, 376).addBox(5F, -3.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(90, 376).addBox(9F, -7F, -1F, 3F, 4F, 2F)
                        .texOffs(52, 382).addBox(12F, -8F, -1F, 2F, 3F, 2F)
                        .texOffs(100, 376).addBox(9F, -2F, -1F, 3F, 4F, 2F)
                        .texOffs(60, 382).addBox(12F, 0F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("horn_sitter_1",
                CubeListBuilder.create()
                        .texOffs(468, 387).addBox(-8.5F, -3F, -3.7F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_drip_0",
                CubeListBuilder.create()
                        .texOffs(110, 376).addBox(-1.5F, -2F, -1.5F, 3F, 3F, 3F)
                        .texOffs(876, 340).addBox(-6F, -4F, -4F, 12F, 2F, 8F)
                        .texOffs(198, 340).addBox(-8F, -7F, -4F, 3F, 3F, 8F)
                        .texOffs(220, 340).addBox(5F, -7F, -4F, 3F, 3F, 8F)
                        .texOffs(362, 361).addBox(-9F, -8F, -3F, 2F, 2F, 6F)
                        .texOffs(378, 361).addBox(7F, -8F, -3F, 2F, 2F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_drip_1",
                CubeListBuilder.create()
                        .texOffs(262, 369).addBox(-2F, -3F, -2F, 4F, 3F, 4F)
                        .texOffs(562, 382).addBox(-1F, -5F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, -5F, 0F));
        root.addOrReplaceChild("glow_cinder_0",
                CubeListBuilder.create()
                        .texOffs(978, 286).addBox(-6.5F, -2F, -5F, 13F, 4F, 10F)
                        .texOffs(916, 340).addBox(-5F, -4F, -4F, 12F, 2F, 8F)
                        .texOffs(394, 361).addBox(-1F, -6F, -3F, 8F, 2F, 6F)
                        .texOffs(122, 376).addBox(2.5F, -8F, -2F, 5F, 2F, 4F)
                        .texOffs(570, 382).addBox(5.5F, -9F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(-2F, 0F, 0F));
        root.addOrReplaceChild("glow_cinder_1",
                CubeListBuilder.create()
                        .texOffs(620, 351).addBox(-2F, -3F, -2.5F, 4F, 4F, 5F)
                        .texOffs(68, 382).addBox(-2.5F, -5F, -1.5F, 3F, 2F, 3F)
                        .texOffs(136, 387).addBox(-2.5F, -6F, -1F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-8F, 1F, 0F, 0F, 0F, -0.24435F));
        root.addOrReplaceChild("glow_cinder_2",
                CubeListBuilder.create()
                        .texOffs(80, 382).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(9F, 2F, 0F));
        root.addOrReplaceChild("glow_cinder_3",
                CubeListBuilder.create()
                        .texOffs(582, 382).addBox(-14F, -3F, -1F, 2F, 2F, 2F)
                        .texOffs(590, 382).addBox(11F, -6F, -1F, 2F, 2F, 2F)
                        .texOffs(472, 387).addBox(-10.5F, -7F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_little_sun_0",
                CubeListBuilder.create()
                        .texOffs(92, 382).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(598, 382).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, -1.9897F));
        root.addOrReplaceChild("glow_little_sun_1",
                CubeListBuilder.create()
                        .texOffs(106, 382).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(606, 382).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, -1.3265F));
        root.addOrReplaceChild("glow_little_sun_2",
                CubeListBuilder.create()
                        .texOffs(120, 382).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(614, 382).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, -0.66323F));
        root.addOrReplaceChild("glow_little_sun_3",
                CubeListBuilder.create()
                        .texOffs(134, 382).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(622, 382).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 6F, 1F));
        root.addOrReplaceChild("glow_little_sun_4",
                CubeListBuilder.create()
                        .texOffs(148, 382).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(630, 382).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, 0.66323F));
        root.addOrReplaceChild("glow_little_sun_5",
                CubeListBuilder.create()
                        .texOffs(162, 382).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(638, 382).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, 1.3265F));
        root.addOrReplaceChild("glow_little_sun_6",
                CubeListBuilder.create()
                        .texOffs(176, 382).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(646, 382).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, 1.9897F));
        root.addOrReplaceChild("glow_sprout_0",
                CubeListBuilder.create()
                        .texOffs(278, 369).addBox(-1F, -4F, -1F, 2F, 5F, 2F)
                        .texOffs(190, 382).addBox(0F, -7F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_sprout_1",
                CubeListBuilder.create()
                        .texOffs(142, 387).addBox(-3.5F, -1F, -1F, 3F, 1F, 2F)
                        .texOffs(140, 376).addBox(-9F, -3F, -1.5F, 6F, 3F, 3F)
                        .texOffs(654, 382).addBox(-9F, -4F, -1.5F, 4F, 1F, 3F)
                        .texOffs(668, 382).addBox(-11F, -3F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_sprout_2",
                CubeListBuilder.create()
                        .texOffs(676, 382).addBox(1F, -2F, -1F, 4F, 2F, 2F)
                        .texOffs(286, 369).addBox(4F, -5F, -1.5F, 6F, 4F, 3F)
                        .texOffs(688, 382).addBox(6F, -6F, -1.5F, 4F, 1F, 3F)
                        .texOffs(702, 382).addBox(10F, -5F, -1F, 2F, 2F, 2F),
                PartPose.offset(1F, -3F, 0F));
        root.addOrReplaceChild("glow_echo_0",
                CubeListBuilder.create()
                        .texOffs(158, 376).addBox(-9F, -2F, -2F, 18F, 2F, 4F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_echo_1",
                CubeListBuilder.create()
                        .texOffs(202, 376).addBox(-6.5F, -2F, -2F, 13F, 2F, 4F),
                PartPose.offset(0F, -4F, 0F));
        root.addOrReplaceChild("glow_echo_2",
                CubeListBuilder.create()
                        .texOffs(236, 376).addBox(-4F, -2F, -2F, 8F, 2F, 4F),
                PartPose.offset(0F, -7F, 0F));
        root.addOrReplaceChild("glow_moon_calf_0",
                CubeListBuilder.create()
                        .texOffs(304, 369).addBox(-5F, -3F, -2F, 10F, 3F, 4F)
                        .texOffs(332, 369).addBox(-9F, -4F, -2F, 5F, 3F, 4F)
                        .texOffs(350, 369).addBox(4F, -4F, -2F, 5F, 3F, 4F)
                        .texOffs(260, 376).addBox(-11F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(272, 376).addBox(8F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(198, 382).addBox(-11F, -9F, -1F, 2F, 3F, 2F)
                        .texOffs(206, 382).addBox(9F, -9F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 1F, 0F));
        root.addOrReplaceChild("horn_moon_calf_1",
                CubeListBuilder.create()
                        .texOffs(284, 376).addBox(-4.5F, -1F, -1.5F, 5F, 3F, 3F)
                        .texOffs(300, 376).addBox(-6.5F, 1F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-9F, 4F, 1F));
        root.addOrReplaceChild("horn_moon_calf_2",
                CubeListBuilder.create()
                        .texOffs(312, 376).addBox(-0.5F, -1F, -1.5F, 5F, 3F, 3F)
                        .texOffs(328, 376).addBox(3.5F, 1F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(9F, 4F, 1F));
        root.addOrReplaceChild("horn_last_one_0",
                CubeListBuilder.create()
                        .texOffs(242, 340).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F)
                        .texOffs(818, 116).addBox(-12F, -3F, -10F, 24F, 2F, 20F)
                        .texOffs(590, 255).addBox(-15F, -3F, -7F, 30F, 2F, 14F)
                        .texOffs(678, 255).addBox(-8F, -5F, -7F, 16F, 2F, 14F)
                        .texOffs(956, 340).addBox(-11F, -5F, -4F, 22F, 2F, 8F)
                        .texOffs(638, 351).addBox(-4F, -6F, -4F, 8F, 1F, 8F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0F, 0F, 0.22689F));
        root.addOrReplaceChild("glow_last_one_0",
                CubeListBuilder.create()
                        .texOffs(710, 382).addBox(-13.5F, -1F, -9F, 3F, 2F, 2F)
                        .texOffs(476, 387).addBox(-6.5F, -1F, -9.9F, 3F, 1F, 1F)
                        .texOffs(484, 387).addBox(1.5F, -1F, -9.9F, 3F, 1F, 1F)
                        .texOffs(720, 382).addBox(9.5F, -1F, -9F, 3F, 2F, 2F)
                        .texOffs(214, 382).addBox(-8F, -6F, -2F, 4F, 1F, 4F)
                        .texOffs(152, 387).addBox(3F, -5F, -7.9F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0F, 0F, 0.22689F));
        root.addOrReplaceChild("glow_tip_0",
                CubeListBuilder.create()
                        .texOffs(230, 382).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(162, 387).addBox(0F, -3F, -1F, 2F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("eye",
                CubeListBuilder.create()
                        .texOffs(368, 369).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("pupil",
                CubeListBuilder.create()
                        .texOffs(242, 382).addBox(-1F, -2F, -0.5F, 2F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("mouth",
                CubeListBuilder.create()
                        .texOffs(730, 382).addBox(-2F, -2F, -0.5F, 4F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(378, 369).addBox(-2F, 0F, -0.5F, 4F, 6F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("bubble",
                CubeListBuilder.create()
                        .texOffs(340, 376).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("smoke",
                CubeListBuilder.create()
                        .texOffs(422, 361).addBox(-4.5F, -3.5F, -0.5F, 9F, 7F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("mote",
                CubeListBuilder.create()
                        .texOffs(740, 382).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("happy",
                CubeListBuilder.create()
                        .texOffs(748, 382).addBox(-3F, -1.5F, -0.5F, 6F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("page",
                CubeListBuilder.create()
                        .texOffs(996, 201).addBox(-6F, -7F, -0.5F, 12F, 14F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("ribbon",
                CubeListBuilder.create()
                        .texOffs(342, 201).addBox(-7F, -2F, -8.5F, 14F, 2F, 17F)
                        .texOffs(44, 286).addBox(-9F, -2F, -6.5F, 18F, 2F, 13F)
                        .texOffs(762, 382).addBox(4.5F, -2F, -10F, 2F, 2F, 2F)
                        .texOffs(770, 382).addBox(1.5F, -3F, -9.5F, 3F, 3F, 1F)
                        .texOffs(778, 382).addBox(6.5F, -3F, -9.5F, 3F, 3F, 1F)
                        .texOffs(786, 382).addBox(3F, 0F, -9.5F, 2F, 3F, 1F)
                        .texOffs(248, 382).addBox(6F, 0F, -9.5F, 2F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("paw",
                CubeListBuilder.create()
                        .texOffs(670, 351).addBox(-2F, 0F, -2.5F, 4F, 6F, 3F)
                        .texOffs(792, 382).addBox(-1F, 6F, -2.5F, 2F, 1F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_flank_0",
                CubeListBuilder.create()
                        .texOffs(926, 139).addBox(0F, -1F, -10F, 8F, 1F, 20F)
                        .texOffs(0, 0).addBox(0F, -19F, -11F, 8F, 18F, 22F)
                        .texOffs(882, 160).addBox(0F, -21F, -9F, 8F, 2F, 18F)
                        .texOffs(0, 301).addBox(0F, -23F, -6F, 8F, 2F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_flank_1",
                CubeListBuilder.create()
                        .texOffs(0, 160).addBox(0F, -1F, -10F, 8F, 1F, 20F)
                        .texOffs(60, 0).addBox(0F, -19F, -11F, 8F, 18F, 22F)
                        .texOffs(934, 160).addBox(0F, -21F, -9F, 8F, 2F, 18F)
                        .texOffs(40, 301).addBox(0F, -23F, -6F, 8F, 2F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_flank_2",
                CubeListBuilder.create()
                        .texOffs(56, 160).addBox(0F, -1F, -10F, 8F, 1F, 20F)
                        .texOffs(120, 0).addBox(0F, -19F, -11F, 8F, 18F, 22F)
                        .texOffs(0, 181).addBox(0F, -21F, -9F, 8F, 2F, 18F)
                        .texOffs(80, 301).addBox(0F, -23F, -6F, 8F, 2F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_flank_3",
                CubeListBuilder.create()
                        .texOffs(112, 160).addBox(0F, -1F, -10F, 8F, 1F, 20F)
                        .texOffs(180, 0).addBox(0F, -19F, -11F, 8F, 18F, 22F)
                        .texOffs(52, 181).addBox(0F, -21F, -9F, 8F, 2F, 18F)
                        .texOffs(120, 301).addBox(0F, -23F, -6F, 8F, 2F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_chest",
                CubeListBuilder.create()
                        .texOffs(104, 181).addBox(-6F, -1F, -9.5F, 6F, 1F, 19F)
                        .texOffs(240, 0).addBox(-6F, -18F, -10.5F, 6F, 17F, 21F)
                        .texOffs(970, 181).addBox(-6F, -20F, -8.5F, 6F, 2F, 17F)
                        .texOffs(988, 301).addBox(-6F, -22F, -5.5F, 6F, 2F, 11F)
                        .texOffs(986, 160).addBox(-10F, -1F, -7.5F, 4F, 1F, 15F)
                        .texOffs(530, 0).addBox(-10F, -14F, -8.5F, 4F, 13F, 17F)
                        .texOffs(106, 286).addBox(-10F, -16F, -6.5F, 4F, 2F, 13F)
                        .texOffs(684, 351).addBox(-10F, -18F, -3.5F, 4F, 2F, 7F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_rump",
                CubeListBuilder.create()
                        .texOffs(154, 181).addBox(0F, -1F, -9.5F, 8F, 1F, 19F)
                        .texOffs(294, 0).addBox(0F, -18F, -10.5F, 8F, 17F, 21F)
                        .texOffs(404, 201).addBox(0F, -20F, -8.5F, 8F, 2F, 17F)
                        .texOffs(42, 315).addBox(0F, -22F, -5.5F, 8F, 2F, 11F)
                        .texOffs(0, 238).addBox(8F, -1F, -8F, 4F, 1F, 16F)
                        .texOffs(444, 0).addBox(8F, -15F, -9F, 4F, 14F, 18F)
                        .texOffs(738, 255).addBox(8F, -17F, -7F, 4F, 2F, 14F)
                        .texOffs(0, 351).addBox(8F, -19F, -4F, 4F, 2F, 8F)
                        .texOffs(992, 40).addBox(12F, -13F, -6.5F, 3F, 11F, 13F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_tail",
                CubeListBuilder.create()
                        .texOffs(988, 92).addBox(12.5F, -6F, -12F, 5F, 6F, 12F)
                        .texOffs(706, 351).addBox(2.5F, -5F, -15F, 13F, 5F, 4F)
                        .texOffs(388, 369).addBox(-3F, -4F, -14.5F, 6F, 4F, 3F)
                        .texOffs(352, 376).addBox(-6F, -3F, -14.5F, 3F, 3F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_head",
                CubeListBuilder.create()
                        .texOffs(160, 301).addBox(-11F, -2F, -6F, 22F, 2F, 12F)
                        .texOffs(24, 351).addBox(-13F, -2F, -4F, 26F, 2F, 8F)
                        .texOffs(544, 67).addBox(-13F, -13F, -7F, 26F, 11F, 14F)
                        .texOffs(168, 160).addBox(-15F, -13F, -5F, 30F, 11F, 10F)
                        .texOffs(774, 255).addBox(-11F, -16F, -6.5F, 22F, 3F, 13F)
                        .texOffs(414, 328).addBox(-13F, -16F, -4.5F, 26F, 3F, 9F)
                        .texOffs(80, 315).addBox(-8F, -18F, -5.5F, 16F, 2F, 11F)
                        .texOffs(740, 351).addBox(-10F, -18F, -3.5F, 20F, 2F, 7F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_paw",
                CubeListBuilder.create()
                        .texOffs(262, 340).addBox(-4F, -4F, -3.5F, 8F, 4F, 7F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_light",
                CubeListBuilder.create()
                        .texOffs(442, 361).addBox(-4.5F, -3.5F, -0.5F, 9F, 7F, 1F),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
}
