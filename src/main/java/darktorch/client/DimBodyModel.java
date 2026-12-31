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
                        .texOffs(812, 643).addBox(-5F, -2F, -6.5F, 10F, 2F, 13F)
                        .texOffs(370, 796).addBox(-7F, -2F, -4.5F, 14F, 2F, 9F)
                        .texOffs(568, 70).addBox(-4F, -16F, -6F, 8F, 14F, 12F)
                        .texOffs(786, 221).addBox(-6F, -16F, -4F, 12F, 14F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_long1",
                CubeListBuilder.create()
                        .texOffs(420, 578).addBox(-6F, -2F, -7F, 12F, 2F, 14F)
                        .texOffs(408, 759).addBox(-8F, -2F, -5F, 16F, 2F, 10F)
                        .texOffs(608, 70).addBox(-5F, -14F, -7F, 10F, 12F, 14F)
                        .texOffs(826, 221).addBox(-7F, -14F, -5F, 14F, 12F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_plain",
                CubeListBuilder.create()
                        .texOffs(564, 526).addBox(-7F, -1F, -8F, 14F, 1F, 16F)
                        .texOffs(524, 732).addBox(-9F, -1F, -6F, 18F, 1F, 12F)
                        .texOffs(656, 70).addBox(-8F, -9F, -9F, 16F, 8F, 18F)
                        .texOffs(874, 221).addBox(-10F, -9F, -7F, 20F, 8F, 14F)
                        .texOffs(886, 471).addBox(-7F, -11F, -8F, 14F, 2F, 16F)
                        .texOffs(808, 689).addBox(-9F, -11F, -6F, 18F, 2F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_round1",
                CubeListBuilder.create()
                        .texOffs(946, 471).addBox(-9F, -1F, -8.5F, 18F, 1F, 17F)
                        .texOffs(868, 689).addBox(-11F, -1F, -6.5F, 22F, 1F, 13F)
                        .texOffs(622, 352).addBox(-10F, -2F, -9.5F, 20F, 1F, 19F)
                        .texOffs(472, 578).addBox(-12F, -2F, -7.5F, 24F, 1F, 15F)
                        .texOffs(492, 40).addBox(-11F, -10F, -10F, 22F, 8F, 20F)
                        .texOffs(140, 149).addBox(-13F, -10F, -8F, 26F, 8F, 16F)
                        .texOffs(700, 352).addBox(-9F, -12F, -9F, 18F, 2F, 18F)
                        .texOffs(550, 578).addBox(-11F, -12F, -7F, 22F, 2F, 14F)
                        .texOffs(624, 526).addBox(-7F, -13F, -8F, 14F, 1F, 16F)
                        .texOffs(584, 732).addBox(-9F, -13F, -6F, 18F, 1F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_round2",
                CubeListBuilder.create()
                        .texOffs(312, 413).addBox(-10F, -1F, -9F, 20F, 1F, 18F)
                        .texOffs(858, 643).addBox(-12F, -1F, -7F, 24F, 1F, 14F)
                        .texOffs(352, 288).addBox(-11F, -2F, -10F, 22F, 1F, 20F)
                        .texOffs(684, 526).addBox(-13F, -2F, -8F, 26F, 1F, 16F)
                        .texOffs(480, 0).addBox(-12F, -12F, -11F, 24F, 10F, 22F)
                        .texOffs(576, 40).addBox(-14F, -12F, -9F, 28F, 10F, 18F)
                        .texOffs(436, 288).addBox(-10F, -14F, -9.5F, 20F, 2F, 19F)
                        .texOffs(768, 526).addBox(-12F, -14F, -7.5F, 24F, 2F, 15F)
                        .texOffs(846, 526).addBox(-7F, -15F, -8F, 14F, 1F, 16F)
                        .texOffs(644, 732).addBox(-9F, -15F, -6F, 18F, 1F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_long2",
                CubeListBuilder.create()
                        .texOffs(1010, 310).addBox(-3F, -11F, -7F, 6F, 11F, 1F)
                        .texOffs(894, 916).addBox(-2F, -12F, -7F, 4F, 1F, 1F)
                        .texOffs(904, 916).addBox(-1F, -13F, -7F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_long1",
                CubeListBuilder.create()
                        .texOffs(154, 819).addBox(-3F, -9F, -8F, 6F, 9F, 1F)
                        .texOffs(910, 916).addBox(-2F, -10F, -8F, 4F, 1F, 1F)
                        .texOffs(920, 916).addBox(-1F, -11F, -8F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_plain",
                CubeListBuilder.create()
                        .texOffs(356, 883).addBox(-6F, -5F, -10F, 12F, 5F, 1F)
                        .texOffs(204, 912).addBox(-5F, -7F, -10F, 10F, 2F, 1F)
                        .texOffs(926, 916).addBox(-3F, -8F, -10F, 6F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_round1",
                CubeListBuilder.create()
                        .texOffs(88, 859).addBox(-9F, -7F, -11F, 18F, 7F, 1F)
                        .texOffs(226, 912).addBox(-8F, -9F, -11F, 16F, 2F, 1F)
                        .texOffs(940, 916).addBox(-6F, -10F, -11F, 12F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_round2",
                CubeListBuilder.create()
                        .texOffs(168, 819).addBox(-10F, -9F, -12F, 20F, 9F, 1F)
                        .texOffs(260, 912).addBox(-9F, -11F, -12F, 18F, 2F, 1F)
                        .texOffs(966, 916).addBox(-7F, -12F, -12F, 14F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_stub",
                CubeListBuilder.create()
                        .texOffs(536, 98).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(514, 288).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(934, 643).addBox(-7F, 2F, -7F, 14F, 1F, 14F)
                        .texOffs(704, 732).addBox(-8F, 2F, -6F, 16F, 1F, 12F)
                        .texOffs(760, 732).addBox(-5F, 1F, -6F, 10F, 1F, 12F)
                        .texOffs(950, 840).addBox(-7F, 1F, -4F, 14F, 1F, 8F)
                        .texOffs(994, 840).addBox(-3F, 0F, -4F, 6F, 1F, 8F)
                        .texOffs(784, 896).addBox(-5F, 0F, -2F, 10F, 1F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_fork",
                CubeListBuilder.create()
                        .texOffs(942, 221).addBox(-8F, 6F, -8F, 16F, 6F, 16F)
                        .texOffs(0, 490).addBox(-10F, 6F, -6F, 20F, 6F, 12F)
                        .texOffs(772, 352).addBox(-7F, 2F, -8F, 14F, 4F, 16F)
                        .texOffs(622, 578).addBox(-9F, 2F, -6F, 18F, 4F, 12F)
                        .texOffs(938, 689).addBox(-5F, 0F, -6F, 10F, 2F, 12F)
                        .texOffs(210, 819).addBox(-7F, 0F, -4F, 14F, 2F, 8F)
                        .texOffs(254, 819).addBox(-3F, -2F, -4F, 6F, 2F, 8F)
                        .texOffs(382, 883).addBox(-5F, -2F, -2F, 10F, 2F, 4F)
                        .texOffs(126, 859).addBox(-2F, -4F, -3F, 4F, 2F, 6F)
                        .texOffs(410, 883).addBox(-3F, -4F, -2F, 6F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_fan",
                CubeListBuilder.create()
                        .texOffs(682, 578).addBox(-8F, 10F, -7F, 16F, 2F, 14F)
                        .texOffs(460, 759).addBox(-10F, 10F, -5F, 20F, 2F, 10F)
                        .texOffs(64, 490).addBox(-11F, 8F, -8F, 22F, 2F, 16F)
                        .texOffs(0, 704).addBox(-13F, 8F, -6F, 26F, 2F, 12F)
                        .texOffs(574, 288).addBox(-13F, 3F, -8F, 26F, 5F, 16F)
                        .texOffs(906, 526).addBox(-15F, 3F, -6F, 30F, 5F, 12F)
                        .texOffs(742, 578).addBox(-11F, 1F, -7F, 22F, 2F, 14F)
                        .texOffs(520, 759).addBox(-13F, 1F, -5F, 26F, 2F, 10F)
                        .texOffs(416, 796).addBox(-7F, 0F, -5F, 14F, 1F, 10F)
                        .texOffs(778, 868).addBox(-9F, 0F, -3F, 18F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_vee",
                CubeListBuilder.create()
                        .texOffs(596, 98).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(464, 174).addBox(-8F, 3F, -7F, 16F, 9F, 14F)
                        .texOffs(814, 578).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(592, 759).addBox(-7F, 1F, -5F, 14F, 2F, 10F)
                        .texOffs(986, 784).addBox(-2F, 0F, -5F, 4F, 1F, 10F)
                        .texOffs(826, 868).addBox(-4F, 0F, -3F, 8F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_hoop",
                CubeListBuilder.create()
                        .texOffs(668, 40).addBox(-9F, 0F, -8F, 18F, 12F, 16F)
                        .texOffs(724, 70).addBox(-10F, 0F, -7F, 20F, 12F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_stair",
                CubeListBuilder.create()
                        .texOffs(524, 174).addBox(-10F, 3F, -7F, 7F, 9F, 14F)
                        .texOffs(196, 40).addBox(-3F, -1F, -8F, 6F, 13F, 16F)
                        .texOffs(754, 0).addBox(3F, -5F, -7F, 7F, 17F, 14F)
                        .texOffs(656, 98).addBox(-9F, 3F, -8F, 18F, 9F, 16F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_plume",
                CubeListBuilder.create()
                        .texOffs(566, 174).addBox(-9F, 5F, -8F, 18F, 7F, 16F)
                        .texOffs(388, 413).addBox(-11F, 5F, -6F, 22F, 7F, 12F)
                        .texOffs(456, 413).addBox(-8F, 2F, -8F, 16F, 3F, 16F)
                        .texOffs(0, 659).addBox(-10F, 2F, -6F, 20F, 3F, 12F)
                        .texOffs(804, 732).addBox(-5F, 1F, -6F, 10F, 1F, 12F)
                        .texOffs(0, 850).addBox(-7F, 1F, -4F, 14F, 1F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_spire",
                CubeListBuilder.create()
                        .texOffs(224, 149).addBox(-6F, 4F, -8F, 12F, 8F, 16F)
                        .texOffs(0, 244).addBox(-7F, 4F, -7F, 14F, 8F, 14F)
                        .texOffs(982, 689).addBox(-4.5F, 2F, -6F, 9F, 2F, 12F)
                        .texOffs(640, 759).addBox(-5.5F, 2F, -5F, 11F, 2F, 10F)
                        .texOffs(464, 796).addBox(-3F, 0F, -4.5F, 6F, 2F, 9F)
                        .texOffs(44, 850).addBox(-4F, 0F, -3.5F, 8F, 2F, 7F)
                        .texOffs(74, 850).addBox(-2F, -2F, -3.5F, 4F, 2F, 7F)
                        .texOffs(854, 868).addBox(-3F, -2F, -2.5F, 6F, 2F, 5F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_crown",
                CubeListBuilder.create()
                        .texOffs(72, 70).addBox(-8F, 1F, -8F, 16F, 11F, 16F)
                        .texOffs(634, 174).addBox(-10F, 1F, -6F, 20F, 11F, 12F)
                        .texOffs(64, 659).addBox(-7F, 0F, -7F, 14F, 1F, 14F)
                        .texOffs(494, 796).addBox(-9F, 0F, -5F, 18F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_fin",
                CubeListBuilder.create()
                        .texOffs(862, 578).addBox(-6F, 10F, -7F, 12F, 2F, 14F)
                        .texOffs(682, 759).addBox(-8F, 10F, -5F, 16F, 2F, 10F)
                        .texOffs(698, 174).addBox(-7F, 3F, -8F, 14F, 7F, 16F)
                        .texOffs(520, 413).addBox(-9F, 3F, -6F, 18F, 7F, 12F)
                        .texOffs(914, 578).addBox(-6F, 1F, -7F, 12F, 2F, 14F)
                        .texOffs(734, 759).addBox(-8F, 1F, -5F, 16F, 2F, 10F)
                        .texOffs(550, 796).addBox(-3F, 0F, -5F, 6F, 1F, 10F)
                        .texOffs(876, 868).addBox(-5F, 0F, -3F, 10F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_cap",
                CubeListBuilder.create()
                        .texOffs(792, 70).addBox(-6F, 2F, -8F, 12F, 10F, 16F)
                        .texOffs(280, 149).addBox(-7F, 2F, -7F, 14F, 10F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_grin",
                CubeListBuilder.create()
                        .texOffs(848, 70).addBox(-4.5F, 3F, -8F, 9F, 10F, 16F)
                        .texOffs(56, 244).addBox(-6.5F, 3F, -6F, 13F, 10F, 12F)
                        .texOffs(0, 544).addBox(-3.5F, 0F, -7F, 7F, 3F, 14F)
                        .texOffs(848, 732).addBox(-5.5F, 0F, -5F, 11F, 3F, 10F)
                        .texOffs(758, 174).addBox(-13.5F, 4F, -7F, 7F, 9F, 14F)
                        .texOffs(120, 659).addBox(-13.5F, 1F, -6F, 6F, 3F, 12F)
                        .texOffs(800, 174).addBox(6.5F, 4F, -7F, 7F, 9F, 14F)
                        .texOffs(156, 659).addBox(7.5F, 1F, -6F, 6F, 3F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_croak",
                CubeListBuilder.create()
                        .texOffs(0, 595).addBox(-9F, 10F, -7F, 18F, 2F, 14F)
                        .texOffs(786, 759).addBox(-11F, 10F, -5F, 22F, 2F, 10F)
                        .texOffs(842, 174).addBox(-11F, 3F, -8F, 22F, 7F, 16F)
                        .texOffs(580, 413).addBox(-13F, 3F, -6F, 26F, 7F, 12F)
                        .texOffs(656, 413).addBox(-11F, -4F, -8F, 8F, 7F, 12F)
                        .texOffs(696, 413).addBox(3F, -4F, -8F, 8F, 7F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_tear",
                CubeListBuilder.create()
                        .texOffs(966, 578).addBox(-5F, 11F, -7F, 10F, 2F, 14F)
                        .texOffs(850, 759).addBox(-7F, 11F, -5F, 14F, 2F, 10F)
                        .texOffs(736, 413).addBox(-8F, 8F, -8F, 16F, 3F, 16F)
                        .texOffs(192, 659).addBox(-10F, 8F, -6F, 20F, 3F, 12F)
                        .texOffs(800, 413).addBox(-10F, 5F, -8F, 20F, 3F, 16F)
                        .texOffs(256, 659).addBox(-12F, 5F, -6F, 24F, 3F, 12F)
                        .texOffs(140, 490).addBox(-8F, 3F, -8F, 16F, 2F, 16F)
                        .texOffs(76, 704).addBox(-10F, 3F, -6F, 20F, 2F, 12F)
                        .texOffs(64, 595).addBox(-5.5F, 1F, -7F, 11F, 2F, 14F)
                        .texOffs(898, 759).addBox(-7.5F, 1F, -5F, 15F, 2F, 10F)
                        .texOffs(890, 732).addBox(-3F, 0F, -6F, 6F, 1F, 12F)
                        .texOffs(96, 850).addBox(-5F, 0F, -4F, 10F, 1F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_coal",
                CubeListBuilder.create()
                        .texOffs(42, 544).addBox(-8F, 10F, -7F, 16F, 3F, 14F)
                        .texOffs(328, 659).addBox(-9F, 10F, -6F, 18F, 3F, 12F)
                        .texOffs(106, 244).addBox(-12F, 4F, -8F, 24F, 6F, 16F)
                        .texOffs(872, 413).addBox(-12.5F, -1F, -7F, 13F, 5F, 14F)
                        .texOffs(140, 704).addBox(-11.5F, -4F, -5.5F, 7F, 3F, 11F)
                        .texOffs(176, 704).addBox(2.5F, 2F, -5F, 7F, 2F, 12F)
                        .texOffs(926, 732).addBox(10.5F, 5F, -5.5F, 3F, 4F, 9F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_twin",
                CubeListBuilder.create()
                        .texOffs(898, 70).addBox(-9F, 2F, -8F, 18F, 10F, 16F)
                        .texOffs(186, 244).addBox(-11F, 2F, -6F, 22F, 10F, 12F)
                        .texOffs(388, 659).addBox(-7F, 1F, -7F, 14F, 1F, 14F)
                        .texOffs(582, 796).addBox(-9F, 1F, -5F, 18F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_drift",
                CubeListBuilder.create()
                        .texOffs(966, 70).addBox(-6F, 2F, -8F, 12F, 10F, 16F)
                        .texOffs(254, 244).addBox(-8F, 2F, -6F, 16F, 10F, 12F)
                        .texOffs(444, 659).addBox(-5F, 1F, -7F, 10F, 1F, 14F)
                        .texOffs(638, 796).addBox(-7F, 1F, -5F, 14F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_glint",
                CubeListBuilder.create()
                        .texOffs(114, 595).addBox(-6F, 10F, -7F, 12F, 2F, 14F)
                        .texOffs(948, 759).addBox(-8F, 10F, -5F, 16F, 2F, 10F)
                        .texOffs(918, 174).addBox(-8F, 3F, -8F, 16F, 7F, 16F)
                        .texOffs(926, 413).addBox(-10F, 3F, -6F, 20F, 7F, 12F)
                        .texOffs(166, 595).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(0, 772).addBox(-7F, 1F, -5F, 14F, 2F, 10F)
                        .texOffs(686, 796).addBox(-2F, 0F, -5F, 4F, 1F, 10F)
                        .texOffs(908, 868).addBox(-4F, 0F, -3F, 8F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_soot",
                CubeListBuilder.create()
                        .texOffs(336, 149).addBox(-10.5F, 4F, -8F, 11F, 8F, 16F)
                        .texOffs(240, 40).addBox(-0.5F, -2F, -7.5F, 11F, 14F, 15F)
                        .texOffs(310, 244).addBox(-10F, 4F, -7F, 20F, 8F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_bell",
                CubeListBuilder.create()
                        .texOffs(204, 490).addBox(-13F, 11F, -8F, 26F, 2F, 16F)
                        .texOffs(214, 704).addBox(-15F, 11F, -6F, 30F, 2F, 12F)
                        .texOffs(288, 490).addBox(-10.5F, 9F, -8F, 21F, 2F, 16F)
                        .texOffs(298, 704).addBox(-12.5F, 9F, -6F, 25F, 2F, 12F)
                        .texOffs(658, 288).addBox(-8F, 4F, -8F, 16F, 5F, 16F)
                        .texOffs(102, 544).addBox(-10F, 4F, -6F, 20F, 5F, 12F)
                        .texOffs(0, 433).addBox(-7F, 1F, -8F, 14F, 3F, 16F)
                        .texOffs(492, 659).addBox(-9F, 1F, -6F, 18F, 3F, 12F)
                        .texOffs(372, 704).addBox(-4.5F, -1F, -6F, 9F, 2F, 12F)
                        .texOffs(282, 819).addBox(-6.5F, -1F, -4F, 13F, 2F, 8F)
                        .texOffs(132, 850).addBox(-1.5F, -2F, -4F, 3F, 1F, 8F)
                        .texOffs(812, 896).addBox(-3.5F, -2F, -2F, 7F, 1F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_moss",
                CubeListBuilder.create()
                        .texOffs(0, 198).addBox(-8F, 5F, -8F, 16F, 7F, 16F)
                        .texOffs(60, 433).addBox(-10F, 5F, -6F, 20F, 7F, 12F)
                        .texOffs(832, 352).addBox(-10F, 1F, -8F, 20F, 4F, 16F)
                        .texOffs(214, 595).addBox(-12F, 1F, -6F, 24F, 4F, 12F)
                        .texOffs(552, 659).addBox(-8F, 0F, -7F, 16F, 1F, 14F)
                        .texOffs(714, 796).addBox(-10F, 0F, -5F, 20F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_smoulder",
                CubeListBuilder.create()
                        .texOffs(904, 352).addBox(-12F, 9F, -8F, 24F, 4F, 16F)
                        .texOffs(286, 595).addBox(-14F, 9F, -6F, 28F, 4F, 12F)
                        .texOffs(124, 433).addBox(-10F, 6F, -8F, 20F, 3F, 16F)
                        .texOffs(612, 659).addBox(-12F, 6F, -6F, 24F, 3F, 12F)
                        .texOffs(196, 433).addBox(-8F, 3F, -8F, 16F, 3F, 16F)
                        .texOffs(684, 659).addBox(-10F, 3F, -6F, 20F, 3F, 12F)
                        .texOffs(166, 544).addBox(-6F, 0F, -7F, 12F, 3F, 14F)
                        .texOffs(950, 732).addBox(-8F, 0F, -5F, 16F, 3F, 10F)
                        .texOffs(48, 772).addBox(-8F, -2F, -5F, 4F, 2F, 10F)
                        .texOffs(774, 796).addBox(4F, -1F, -5F, 4F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_frost",
                CubeListBuilder.create()
                        .texOffs(724, 98).addBox(-6.5F, 3F, -8F, 13F, 9F, 16F)
                        .texOffs(64, 198).addBox(-7.5F, 3F, -7F, 15F, 9F, 14F)
                        .texOffs(748, 659).addBox(-5F, 0F, -6F, 10F, 3F, 12F)
                        .texOffs(0, 746).addBox(-6F, 0F, -5F, 12F, 3F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_echo_ear",
                CubeListBuilder.create()
                        .texOffs(782, 98).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(722, 288).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(366, 595).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(76, 772).addBox(-7F, 1F, -5F, 14F, 2F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_lump",
                CubeListBuilder.create()
                        .texOffs(414, 595).addBox(-10F, 11F, -7F, 20F, 2F, 14F)
                        .texOffs(124, 772).addBox(-12F, 11F, -5F, 24F, 2F, 10F)
                        .texOffs(378, 244).addBox(-12F, 5F, -8F, 24F, 6F, 16F)
                        .texOffs(362, 490).addBox(-14F, 5F, -6F, 28F, 6F, 12F)
                        .texOffs(260, 433).addBox(-10F, 2F, -8F, 20F, 3F, 16F)
                        .texOffs(792, 659).addBox(-12F, 2F, -6F, 24F, 3F, 12F)
                        .texOffs(864, 659).addBox(-6F, 1F, -7F, 12F, 1F, 14F)
                        .texOffs(802, 796).addBox(-8F, 1F, -5F, 16F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_needle",
                CubeListBuilder.create()
                        .texOffs(0, 98).addBox(-6F, 0F, -7F, 12F, 12F, 14F)
                        .texOffs(390, 149).addBox(-7F, 0F, -6F, 14F, 12F, 12F)
                        .texOffs(482, 595).addBox(-8F, -1F, -5F, 4F, 6F, 10F)
                        .texOffs(990, 526).addBox(3F, 2F, -5F, 5F, 7F, 10F)
                        .texOffs(324, 819).addBox(-3F, -2F, -4F, 6F, 2F, 8F)
                        .texOffs(146, 859).addBox(-4F, -2F, -3F, 8F, 2F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_weep",
                CubeListBuilder.create()
                        .texOffs(842, 98).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(782, 288).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(218, 544).addBox(-5F, 0F, -7F, 10F, 3F, 14F)
                        .texOffs(44, 746).addBox(-7F, 0F, -5F, 14F, 3F, 10F)
                        .texOffs(352, 819).addBox(-2F, -2F, -4F, 4F, 2F, 8F)
                        .texOffs(430, 883).addBox(-4F, -2F, -2F, 8F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_knot",
                CubeListBuilder.create()
                        .texOffs(902, 98).addBox(-6F, 3F, -8F, 12F, 9F, 16F)
                        .texOffs(842, 288).addBox(-8F, 3F, -6F, 16F, 9F, 12F)
                        .texOffs(414, 704).addBox(-4F, 1F, -6F, 8F, 2F, 12F)
                        .texOffs(376, 819).addBox(-6F, 1F, -4F, 12F, 2F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_blot",
                CubeListBuilder.create()
                        .texOffs(958, 98).addBox(-8F, 3F, -8F, 16F, 9F, 16F)
                        .texOffs(898, 288).addBox(-10F, 3F, -6F, 20F, 9F, 12F)
                        .texOffs(442, 490).addBox(-10.5F, -1F, -7F, 11F, 4F, 14F)
                        .texOffs(454, 704).addBox(3F, 1F, -6F, 6F, 2F, 12F)
                        .texOffs(192, 772).addBox(-14.5F, 5F, -4F, 5F, 4F, 8F)
                        .texOffs(92, 746).addBox(9.5F, 1F, -4F, 5F, 5F, 8F)
                        .texOffs(416, 819).addBox(-10.5F, -5F, -3F, 3F, 4F, 6F)
                        .texOffs(936, 868).addBox(12F, 8F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_hush",
                CubeListBuilder.create()
                        .texOffs(736, 40).addBox(-9F, 1F, -8F, 18F, 12F, 16F)
                        .texOffs(442, 149).addBox(-11F, 1F, -6F, 22F, 12F, 12F)
                        .texOffs(332, 433).addBox(-7F, -3F, -7.5F, 14F, 4F, 15F)
                        .texOffs(916, 659).addBox(-9F, -3F, -5.5F, 18F, 4F, 11F)
                        .texOffs(974, 659).addBox(-3F, -6F, -5F, 12F, 3F, 12F)
                        .texOffs(854, 796).addBox(4F, -8F, -3F, 8F, 3F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_stray",
                CubeListBuilder.create()
                        .texOffs(0, 124).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(962, 288).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(510, 595).addBox(-8.5F, 1F, -7F, 9F, 2F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_star_counter",
                CubeListBuilder.create()
                        .texOffs(60, 124).addBox(-6F, 3F, -8F, 12F, 9F, 16F)
                        .texOffs(0, 310).addBox(-8F, 3F, -6F, 16F, 9F, 12F)
                        .texOffs(490, 704).addBox(-4F, 1F, -6F, 8F, 2F, 12F)
                        .texOffs(434, 819).addBox(-6F, 1F, -4F, 12F, 2F, 8F)
                        .texOffs(154, 850).addBox(-1.5F, 0F, -4F, 3F, 1F, 8F)
                        .texOffs(834, 896).addBox(-3.5F, 0F, -2F, 7F, 1F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_sitter",
                CubeListBuilder.create()
                        .texOffs(122, 198).addBox(-11F, 6F, -8F, 22F, 7F, 16F)
                        .texOffs(390, 433).addBox(-13F, 6F, -6F, 26F, 7F, 12F)
                        .texOffs(266, 544).addBox(-8F, 3F, -7F, 16F, 3F, 14F)
                        .texOffs(118, 746).addBox(-10F, 3F, -5F, 20F, 3F, 10F)
                        .texOffs(218, 772).addBox(-4F, 1F, -5F, 8F, 2F, 10F)
                        .texOffs(174, 859).addBox(-6F, 1F, -3F, 12F, 2F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_drip",
                CubeListBuilder.create()
                        .texOffs(510, 149).addBox(-6F, 4F, -8F, 12F, 8F, 16F)
                        .texOffs(0, 373).addBox(-8F, 4F, -6F, 16F, 8F, 12F)
                        .texOffs(556, 595).addBox(-4F, 2F, -7F, 8F, 2F, 14F)
                        .texOffs(254, 772).addBox(-6F, 2F, -5F, 12F, 2F, 10F)
                        .texOffs(474, 819).addBox(-1.5F, 0F, -4F, 3F, 2F, 8F)
                        .texOffs(454, 883).addBox(-3.5F, 0F, -2F, 7F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_cinder",
                CubeListBuilder.create()
                        .texOffs(116, 124).addBox(-9F, 3F, -8F, 18F, 9F, 16F)
                        .texOffs(198, 198).addBox(-10F, 3F, -7F, 20F, 9F, 14F)
                        .texOffs(600, 595).addBox(-7F, 1F, -7F, 14F, 2F, 14F)
                        .texOffs(298, 772).addBox(-9F, 1F, -5F, 18F, 2F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_little_sun",
                CubeListBuilder.create()
                        .texOffs(656, 595).addBox(-4F, 13F, -7F, 8F, 2F, 14F)
                        .texOffs(354, 772).addBox(-6F, 13F, -5F, 12F, 2F, 10F)
                        .texOffs(492, 490).addBox(-6F, 11F, -8F, 12F, 2F, 16F)
                        .texOffs(530, 704).addBox(-8F, 11F, -6F, 16F, 2F, 12F)
                        .texOffs(566, 149).addBox(-8F, 3F, -8F, 16F, 8F, 16F)
                        .texOffs(56, 373).addBox(-10F, 3F, -6F, 20F, 8F, 12F)
                        .texOffs(700, 595).addBox(-6F, 1F, -7F, 12F, 2F, 14F)
                        .texOffs(398, 772).addBox(-8F, 1F, -5F, 16F, 2F, 10F)
                        .texOffs(886, 796).addBox(-4F, 0F, -5F, 8F, 1F, 10F)
                        .texOffs(950, 868).addBox(-6F, 0F, -3F, 12F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_sprout",
                CubeListBuilder.create()
                        .texOffs(630, 149).addBox(-8F, 4F, -8F, 16F, 8F, 16F)
                        .texOffs(120, 373).addBox(-10F, 4F, -6F, 20F, 8F, 12F)
                        .texOffs(752, 595).addBox(-7F, 2F, -7F, 14F, 2F, 14F)
                        .texOffs(450, 772).addBox(-9F, 2F, -5F, 18F, 2F, 10F)
                        .texOffs(922, 796).addBox(-4F, 1F, -5F, 8F, 1F, 10F)
                        .texOffs(986, 868).addBox(-6F, 1F, -3F, 12F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_echo",
                CubeListBuilder.create()
                        .texOffs(136, 70).addBox(-8F, 1F, -8F, 16F, 11F, 16F)
                        .texOffs(184, 124).addBox(-9F, 1F, -7F, 18F, 11F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_moon_calf",
                CubeListBuilder.create()
                        .texOffs(248, 124).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(56, 310).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(808, 595).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(506, 772).addBox(-7F, 1F, -5F, 14F, 2F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_last_one",
                CubeListBuilder.create()
                        .texOffs(308, 124).addBox(-6F, 3F, -8F, 12F, 9F, 16F)
                        .texOffs(116, 310).addBox(-8F, 3F, -6F, 16F, 9F, 12F)
                        .texOffs(178, 746).addBox(-4F, 2F, -6F, 8F, 1F, 12F)
                        .texOffs(176, 850).addBox(-6F, 2F, -4F, 12F, 1F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_stub_0",
                CubeListBuilder.create()
                        .texOffs(216, 850).addBox(-2F, -4F, -2F, 4F, 5F, 4F)
                        .texOffs(476, 883).addBox(-1F, -6F, -2F, 4F, 2F, 4F)
                        .texOffs(492, 883).addBox(1F, -8F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_fork_0",
                CubeListBuilder.create()
                        .texOffs(0, 876).addBox(-1.5F, -3F, -1.5F, 3F, 4F, 3F)
                        .texOffs(12, 876).addBox(-2.5F, -7F, -1.5F, 3F, 4F, 3F)
                        .texOffs(112, 907).addBox(-3F, -9F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.5F, -3F, 0F, 0F, 0F, -0.20944F));
        root.addOrReplaceChild("glow_fork_1",
                CubeListBuilder.create()
                        .texOffs(24, 876).addBox(-1.5F, -3F, -1.5F, 3F, 4F, 3F)
                        .texOffs(506, 883).addBox(-0.5F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(120, 907).addBox(1F, -8F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(1.5F, -3F, 0F, 0F, 0F, 0.20944F));
        root.addOrReplaceChild("glow_fan_0",
                CubeListBuilder.create()
                        .texOffs(36, 876).addBox(-1.5F, -5F, -1F, 3F, 5F, 2F),
                PartPose.offsetAndRotation(-3.2F, 0.5F, 0F, 0F, 0F, -0.94248F));
        root.addOrReplaceChild("glow_fan_1",
                CubeListBuilder.create()
                        .texOffs(1012, 850).addBox(-1.5F, -6F, -1F, 3F, 6F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.5F, 0.4F, 0F, 0F, -0.47124F));
        root.addOrReplaceChild("glow_fan_2",
                CubeListBuilder.create()
                        .texOffs(1014, 674).addBox(-1.5F, -7F, -1F, 3F, 7F, 2F),
                PartPose.offset(0F, 0.5F, 0F));
        root.addOrReplaceChild("glow_fan_3",
                CubeListBuilder.create()
                        .texOffs(210, 859).addBox(-1.5F, -6F, -1F, 3F, 6F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.5F, 0.4F, 0F, 0F, 0.47124F));
        root.addOrReplaceChild("glow_fan_4",
                CubeListBuilder.create()
                        .texOffs(46, 876).addBox(-1.5F, -5F, -1F, 3F, 5F, 2F),
                PartPose.offsetAndRotation(3.2F, 0.5F, 0F, 0F, 0F, 0.94248F));
        root.addOrReplaceChild("horn_vee_0",
                CubeListBuilder.create()
                        .texOffs(56, 876).addBox(-2.5F, -4F, -1.5F, 5F, 4F, 3F)
                        .texOffs(220, 859).addBox(-3F, -9F, -1.5F, 6F, 5F, 3F)
                        .texOffs(518, 883).addBox(-2F, -12F, -1.5F, 4F, 3F, 3F)
                        .texOffs(856, 896).addBox(-1F, -14F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.41888F));
        root.addOrReplaceChild("glow_vee_0",
                CubeListBuilder.create()
                        .texOffs(1016, 373).addBox(-1.5F, -10F, -2.3F, 3F, 8F, 1F)
                        .texOffs(128, 907).addBox(-1F, -13F, -2.3F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.41888F));
        root.addOrReplaceChild("horn_vee_1",
                CubeListBuilder.create()
                        .texOffs(72, 876).addBox(-2.5F, -4F, -1.5F, 5F, 4F, 3F)
                        .texOffs(238, 859).addBox(-3F, -9F, -1.5F, 6F, 5F, 3F)
                        .texOffs(532, 883).addBox(-2F, -12F, -1.5F, 4F, 3F, 3F)
                        .texOffs(866, 896).addBox(-1F, -14F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(5F, 4F, 1F, 0F, 0F, 0.41888F));
        root.addOrReplaceChild("glow_vee_1",
                CubeListBuilder.create()
                        .texOffs(1016, 471).addBox(-1.5F, -10F, -2.3F, 3F, 8F, 1F)
                        .texOffs(134, 907).addBox(-1F, -13F, -2.3F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(5F, 4F, 1F, 0F, 0F, 0.41888F));
        root.addOrReplaceChild("glow_hoop_0",
                CubeListBuilder.create()
                        .texOffs(1014, 413).addBox(-6F, -6F, -1.5F, 2F, 7F, 3F)
                        .texOffs(1014, 433).addBox(4F, -6F, -1.5F, 2F, 7F, 3F)
                        .texOffs(876, 896).addBox(-5F, -7F, -1.5F, 2F, 2F, 3F)
                        .texOffs(886, 896).addBox(3F, -7F, -1.5F, 2F, 2F, 3F)
                        .texOffs(896, 896).addBox(-4F, -8F, -1.5F, 8F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_stair_0",
                CubeListBuilder.create()
                        .texOffs(918, 896).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(298, 912).addBox(-0.5F, -4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-6.5F, 3F, 0F));
        root.addOrReplaceChild("glow_stair_1",
                CubeListBuilder.create()
                        .texOffs(930, 896).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(302, 912).addBox(-0.5F, -4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_stair_2",
                CubeListBuilder.create()
                        .texOffs(942, 896).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(306, 912).addBox(-0.5F, -4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(6.5F, -5F, 0F));
        root.addOrReplaceChild("glow_plume_0",
                CubeListBuilder.create()
                        .texOffs(232, 850).addBox(-2F, -3F, -3F, 4F, 3F, 6F)
                        .texOffs(88, 876).addBox(-3F, -3F, -2F, 6F, 3F, 4F),
                PartPose.offset(0F, 1F, 0F));
        root.addOrReplaceChild("glow_plume_1",
                CubeListBuilder.create()
                        .texOffs(496, 819).addBox(-3.5F, -3F, -3.5F, 7F, 3F, 7F)
                        .texOffs(256, 859).addBox(-4.5F, -3F, -2.5F, 9F, 3F, 5F),
                PartPose.offset(1.5F, -2F, 0F));
        root.addOrReplaceChild("glow_plume_2",
                CubeListBuilder.create()
                        .texOffs(524, 819).addBox(-2.5F, -3F, -3.5F, 5F, 3F, 7F)
                        .texOffs(284, 859).addBox(-3.5F, -3F, -2.5F, 7F, 3F, 5F),
                PartPose.offset(-1.5F, -5F, 0F));
        root.addOrReplaceChild("glow_plume_3",
                CubeListBuilder.create()
                        .texOffs(546, 883).addBox(-1F, -2F, -2F, 2F, 2F, 4F)
                        .texOffs(140, 907).addBox(-2F, -2F, -1F, 4F, 2F, 2F),
                PartPose.offset(1F, -8F, 0F));
        root.addOrReplaceChild("glow_spire_0",
                CubeListBuilder.create()
                        .texOffs(308, 859).addBox(-2F, -4F, -2F, 4F, 4F, 4F)
                        .texOffs(108, 876).addBox(-1.5F, -8F, -1.5F, 3F, 4F, 3F)
                        .texOffs(954, 896).addBox(-1F, -11F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_crown_0",
                CubeListBuilder.create()
                        .texOffs(120, 876).addBox(-1.5F, -1F, -2F, 3F, 3F, 4F)
                        .texOffs(558, 883).addBox(-2F, -3F, -2F, 4F, 2F, 4F)
                        .texOffs(962, 896).addBox(-1F, -5F, -1.5F, 2F, 2F, 3F)
                        .texOffs(152, 907).addBox(-0.5F, -7F, -1F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-8F, 0F, -1F, 0F, 0F, -0.5236F));
        root.addOrReplaceChild("glow_crown_1",
                CubeListBuilder.create()
                        .texOffs(134, 876).addBox(-2F, -1F, -2F, 4F, 3F, 4F)
                        .texOffs(324, 859).addBox(-2.5F, -5F, -2F, 5F, 4F, 4F)
                        .texOffs(972, 896).addBox(-1.5F, -7F, -1.5F, 3F, 2F, 3F)
                        .texOffs(158, 907).addBox(-1F, -9F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-4.5F, 0F, 1F, 0F, 0F, -0.20944F));
        root.addOrReplaceChild("glow_crown_2",
                CubeListBuilder.create()
                        .texOffs(150, 876).addBox(-2.5F, -1F, -2F, 5F, 3F, 4F)
                        .texOffs(548, 819).addBox(-3F, -7F, -2F, 6F, 6F, 4F)
                        .texOffs(984, 896).addBox(-2F, -9F, -1.5F, 4F, 2F, 3F)
                        .texOffs(166, 907).addBox(-1.5F, -11F, -1F, 3F, 2F, 2F),
                PartPose.offset(0F, 0F, -1F));
        root.addOrReplaceChild("glow_crown_3",
                CubeListBuilder.create()
                        .texOffs(168, 876).addBox(-2F, -1F, -2F, 4F, 3F, 4F)
                        .texOffs(184, 876).addBox(-2.5F, -4F, -2F, 5F, 3F, 4F)
                        .texOffs(998, 896).addBox(-1.5F, -6F, -1.5F, 3F, 2F, 3F)
                        .texOffs(176, 907).addBox(-1F, -8F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(5F, 0F, 1F, 0F, 0F, 0.24435F));
        root.addOrReplaceChild("glow_crown_4",
                CubeListBuilder.create()
                        .texOffs(202, 876).addBox(-1.5F, -1F, -2F, 3F, 3F, 4F)
                        .texOffs(574, 883).addBox(-2F, -3F, -2F, 4F, 2F, 4F)
                        .texOffs(1010, 896).addBox(-1F, -5F, -1.5F, 2F, 2F, 3F)
                        .texOffs(184, 907).addBox(-0.5F, -7F, -1F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(8.5F, 0F, -1F, 0F, 0F, 0.55851F));
        root.addOrReplaceChild("glow_fin_0",
                CubeListBuilder.create()
                        .texOffs(216, 876).addBox(-2F, -1F, -1F, 2F, 5F, 2F)
                        .texOffs(1016, 561).addBox(-4F, 0F, 0F, 2F, 6F, 2F)
                        .texOffs(1016, 611).addBox(-6F, 2F, 1F, 2F, 6F, 2F),
                PartPose.offset(-8.5F, 7F, 0F));
        root.addOrReplaceChild("glow_fin_1",
                CubeListBuilder.create()
                        .texOffs(224, 876).addBox(0F, -1F, -1F, 2F, 5F, 2F)
                        .texOffs(1016, 718).addBox(2F, 0F, 0F, 2F, 6F, 2F)
                        .texOffs(342, 859).addBox(4F, 2F, 1F, 2F, 6F, 2F),
                PartPose.offset(8.5F, 7F, 0F));
        root.addOrReplaceChild("glow_fin_2",
                CubeListBuilder.create()
                        .texOffs(590, 883).addBox(-1F, -2F, -4.5F, 2F, 3F, 3F)
                        .texOffs(252, 850).addBox(-1.5F, -5F, -1.5F, 3F, 6F, 3F)
                        .texOffs(958, 796).addBox(-1.5F, -7F, 1.5F, 3F, 8F, 3F)
                        .texOffs(350, 859).addBox(-1F, -5F, 4.5F, 2F, 5F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("horn_cap_0",
                CubeListBuilder.create()
                        .texOffs(694, 149).addBox(-11F, -2F, -11F, 22F, 2F, 22F)
                        .texOffs(184, 373).addBox(-13F, -2F, -9F, 26F, 2F, 18F)
                        .texOffs(200, 70).addBox(-11F, -5F, -12F, 22F, 3F, 24F)
                        .texOffs(172, 310).addBox(-14F, -5F, -9F, 28F, 3F, 18F)
                        .texOffs(458, 244).addBox(-8F, -7F, -10F, 16F, 2F, 20F)
                        .texOffs(856, 595).addBox(-11F, -7F, -7F, 22F, 2F, 14F)
                        .texOffs(0, 674).addBox(-4F, -8F, -7F, 8F, 1F, 14F)
                        .texOffs(264, 850).addBox(-7F, -8F, -4F, 14F, 1F, 8F),
                PartPose.offset(0F, 3F, 0F));
        root.addOrReplaceChild("glow_cap_0",
                CubeListBuilder.create()
                        .texOffs(190, 907).addBox(-10.5F, -5F, -12.5F, 5F, 3F, 1F)
                        .texOffs(310, 912).addBox(-1F, -5F, -12.5F, 4F, 2F, 1F)
                        .texOffs(202, 907).addBox(7.5F, -4F, -12F, 3F, 2F, 2F)
                        .texOffs(360, 859).addBox(1F, -9F, -3F, 6F, 2F, 6F)
                        .texOffs(232, 876).addBox(-8.5F, -8F, -6.5F, 5F, 2F, 5F)
                        .texOffs(0, 919).addBox(-10F, 0F, -11F, 20F, 1F, 1F),
                PartPose.offset(0F, 3F, 0F));
        root.addOrReplaceChild("glow_grin_0",
                CubeListBuilder.create()
                        .texOffs(384, 859).addBox(-2.5F, 0F, -2.5F, 5F, 3F, 5F)
                        .texOffs(252, 876).addBox(-2F, -3F, -2F, 4F, 3F, 4F)
                        .texOffs(0, 902).addBox(-4F, -4F, -1.5F, 4F, 2F, 3F)
                        .texOffs(600, 883).addBox(2F, -1F, -2F, 6F, 2F, 4F)
                        .texOffs(14, 902).addBox(6.5F, 0F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_grin_1",
                CubeListBuilder.create()
                        .texOffs(320, 912).addBox(-3F, -2F, -0.5F, 3F, 2F, 1F)
                        .texOffs(328, 912).addBox(-6F, -3F, -0.5F, 3F, 2F, 1F)
                        .texOffs(336, 912).addBox(-8F, -4F, -0.5F, 2F, 2F, 1F),
                PartPose.offset(0F, 13F, -8F));
        root.addOrReplaceChild("glow_grin_2",
                CubeListBuilder.create()
                        .texOffs(342, 912).addBox(0F, -2F, -0.5F, 3F, 2F, 1F)
                        .texOffs(350, 912).addBox(3F, -3F, -0.5F, 3F, 2F, 1F)
                        .texOffs(358, 912).addBox(6F, -4F, -0.5F, 2F, 2F, 1F),
                PartPose.offset(0F, 13F, -8F));
        root.addOrReplaceChild("glow_croak_0",
                CubeListBuilder.create()
                        .texOffs(404, 859).addBox(-2F, -2F, -3F, 4F, 2F, 6F)
                        .texOffs(620, 883).addBox(-3F, -2F, -2F, 6F, 2F, 4F),
                PartPose.offset(-7F, -4F, -1F));
        root.addOrReplaceChild("glow_croak_1",
                CubeListBuilder.create()
                        .texOffs(424, 859).addBox(-2F, -2F, -3F, 4F, 2F, 6F)
                        .texOffs(640, 883).addBox(-3F, -2F, -2F, 6F, 2F, 4F),
                PartPose.offset(7F, -4F, -1F));
        root.addOrReplaceChild("glow_tear_0",
                CubeListBuilder.create()
                        .texOffs(308, 850).addBox(-2F, -4F, -2F, 4F, 5F, 4F)
                        .texOffs(660, 883).addBox(-1F, -5F, -2F, 8F, 2F, 4F)
                        .texOffs(684, 883).addBox(6.5F, -4F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_tear_1",
                CubeListBuilder.create()
                        .texOffs(364, 912).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F)
                        .texOffs(696, 883).addBox(-1.5F, 2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(8F, -1F, 0F));
        root.addOrReplaceChild("glow_coal_0",
                CubeListBuilder.create()
                        .texOffs(368, 912).addBox(-9.5F, 2F, -8.6F, 1F, 2F, 1F)
                        .texOffs(1020, 544).addBox(-8.5F, 3F, -8.6F, 1F, 3F, 1F)
                        .texOffs(372, 912).addBox(-9.5F, 6F, -8.6F, 1F, 2F, 1F)
                        .texOffs(1020, 704).addBox(-8.5F, 8F, -8.6F, 1F, 3F, 1F)
                        .texOffs(996, 916).addBox(-10.5F, 6F, -8.6F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_coal_1",
                CubeListBuilder.create()
                        .texOffs(1020, 883).addBox(-0.5F, 1F, -8.6F, 1F, 3F, 1F)
                        .texOffs(376, 912).addBox(0.5F, 4F, -8.6F, 1F, 2F, 1F)
                        .texOffs(380, 912).addBox(-0.5F, 6F, -8.6F, 1F, 2F, 1F)
                        .texOffs(1000, 916).addBox(0F, 0F, -8.1F, 2F, 1F, 1F)
                        .texOffs(1006, 916).addBox(-2F, 9F, -8.6F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_coal_2",
                CubeListBuilder.create()
                        .texOffs(384, 912).addBox(8.5F, 3F, -8.6F, 1F, 2F, 1F)
                        .texOffs(1020, 896).addBox(7.5F, 5F, -8.6F, 1F, 3F, 1F)
                        .texOffs(212, 907).addBox(8.5F, 8F, -8.6F, 1F, 3F, 1F)
                        .texOffs(1012, 916).addBox(9.5F, 7F, -8.6F, 1F, 1F, 1F)
                        .texOffs(1016, 916).addBox(6.5F, 5F, -8.6F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_coal_3",
                CubeListBuilder.create()
                        .texOffs(268, 876).addBox(5F, 0F, -1F, 4F, 3F, 4F)
                        .texOffs(216, 907).addBox(7F, -2F, 0F, 2F, 2F, 2F)
                        .texOffs(26, 902).addBox(-1.5F, -3F, -1.5F, 3F, 2F, 3F)
                        .texOffs(708, 883).addBox(-10F, -5F, -2.5F, 4F, 1F, 5F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_twin_0",
                CubeListBuilder.create()
                        .texOffs(444, 859).addBox(-2F, -3F, -2F, 4F, 4F, 4F)
                        .texOffs(726, 883).addBox(-3F, -5F, -2F, 4F, 2F, 4F)
                        .texOffs(742, 883).addBox(-5F, -7F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(-4.5F, 1F, 0F));
        root.addOrReplaceChild("glow_twin_1",
                CubeListBuilder.create()
                        .texOffs(460, 859).addBox(-2F, -3F, -2F, 4F, 4F, 4F)
                        .texOffs(756, 883).addBox(-1F, -5F, -2F, 4F, 2F, 4F)
                        .texOffs(772, 883).addBox(1F, -7F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(4.5F, 1F, 0F));
        root.addOrReplaceChild("glow_drift_0",
                CubeListBuilder.create()
                        .texOffs(264, 310).addBox(-10F, 0F, -9F, 20F, 3F, 18F)
                        .texOffs(326, 544).addBox(-12F, 0F, -7F, 24F, 3F, 14F)
                        .texOffs(586, 704).addBox(6F, 3F, -6F, 6F, 2F, 12F)
                        .texOffs(218, 746).addBox(-12F, 3F, -5F, 4F, 3F, 10F)
                        .texOffs(928, 595).addBox(-6F, -2F, -7F, 14F, 2F, 14F)
                        .texOffs(554, 772).addBox(-8F, -2F, -5F, 18F, 2F, 10F)
                        .texOffs(610, 772).addBox(-1F, -4F, -5F, 8F, 2F, 10F)
                        .texOffs(476, 859).addBox(-3F, -4F, -3F, 12F, 2F, 6F)
                        .texOffs(512, 859).addBox(3F, -6F, -3F, 4F, 2F, 6F)
                        .texOffs(786, 883).addBox(2F, -6F, -2F, 6F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_drift_1",
                CubeListBuilder.create()
                        .texOffs(42, 919).addBox(-1.5F, 0F, -0.5F, 3F, 1F, 1F)
                        .texOffs(224, 907).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-9F, -3F, -2F));
        root.addOrReplaceChild("glow_drift_2",
                CubeListBuilder.create()
                        .texOffs(50, 919).addBox(-1.5F, 0F, -0.5F, 3F, 1F, 1F)
                        .texOffs(228, 907).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(9F, -5F, -2F));
        root.addOrReplaceChild("glow_drift_3",
                CubeListBuilder.create()
                        .texOffs(58, 919).addBox(-1.5F, 0F, -0.5F, 3F, 1F, 1F)
                        .texOffs(232, 907).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(3F, -8F, -2F));
        root.addOrReplaceChild("glow_glint_0",
                CubeListBuilder.create()
                        .texOffs(38, 902).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F)
                        .texOffs(806, 883).addBox(-3F, -3F, -2F, 6F, 2F, 4F)
                        .texOffs(532, 859).addBox(-4.5F, -6F, -2.5F, 9F, 3F, 5F)
                        .texOffs(826, 883).addBox(-3F, -8F, -2F, 6F, 2F, 4F)
                        .texOffs(50, 902).addBox(-1.5F, -10F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_glint_1",
                CubeListBuilder.create()
                        .texOffs(62, 902).addBox(-1F, -2F, -1F, 2F, 3F, 2F)
                        .texOffs(70, 902).addBox(-1.5F, -5F, -1F, 3F, 3F, 2F)
                        .texOffs(388, 912).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-8F, 3F, 0F, 0F, 0F, -0.66323F));
        root.addOrReplaceChild("glow_glint_2",
                CubeListBuilder.create()
                        .texOffs(80, 902).addBox(-1F, -2F, -1F, 2F, 3F, 2F)
                        .texOffs(88, 902).addBox(-1.5F, -5F, -1F, 3F, 3F, 2F)
                        .texOffs(392, 912).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(8F, 3F, 0F, 0F, 0F, 0.66323F));
        root.addOrReplaceChild("glow_soot_0",
                CubeListBuilder.create()
                        .texOffs(246, 746).addBox(-4.5F, -4F, -4.5F, 9F, 4F, 9F)
                        .texOffs(324, 850).addBox(-6.5F, -4F, -2.5F, 13F, 4F, 5F)
                        .texOffs(568, 819).addBox(-4.5F, -7F, -3.5F, 7F, 3F, 7F)
                        .texOffs(560, 859).addBox(-5.5F, -7F, -2.5F, 9F, 3F, 5F)
                        .texOffs(846, 883).addBox(-5.5F, -9F, -2F, 5F, 2F, 4F),
                PartPose.offset(-7F, 4F, 0F));
        root.addOrReplaceChild("glow_soot_1",
                CubeListBuilder.create()
                        .texOffs(1020, 916).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F)
                        .texOffs(864, 883).addBox(-1.5F, -4F, -1.5F, 3F, 3F, 3F)
                        .texOffs(396, 912).addBox(-0.5F, -6F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(5F, -2F, 0F));
        root.addOrReplaceChild("glow_bell_0",
                CubeListBuilder.create()
                        .texOffs(588, 859).addBox(-4.5F, -4F, -1.5F, 2F, 5F, 3F)
                        .texOffs(598, 859).addBox(2.5F, -4F, -1.5F, 2F, 5F, 3F)
                        .texOffs(98, 902).addBox(-3.5F, -6F, -1.5F, 7F, 2F, 3F),
                PartPose.offset(0F, -2F, 0F));
        root.addOrReplaceChild("glow_bell_1",
                CubeListBuilder.create()
                        .texOffs(66, 919).addBox(-12F, 11F, -8.6F, 24F, 1F, 1F)
                        .texOffs(116, 919).addBox(-7F, 3F, -8.6F, 14F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_moss_0",
                CubeListBuilder.create()
                        .texOffs(970, 796).addBox(-9.5F, -3F, -3.5F, 7F, 4F, 7F)
                        .texOffs(596, 819).addBox(2.5F, -2F, -3.5F, 7F, 3F, 7F)
                        .texOffs(624, 819).addBox(-3F, -1F, -4F, 6F, 2F, 8F)
                        .texOffs(118, 902).addBox(-8F, -4F, -2F, 4F, 1F, 4F)
                        .texOffs(134, 902).addBox(0F, -4F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_moss_1",
                CubeListBuilder.create()
                        .texOffs(652, 819).addBox(-2.5F, -1F, -1.5F, 3F, 7F, 3F)
                        .texOffs(876, 883).addBox(-2F, 6F, -1F, 2F, 4F, 2F)
                        .texOffs(284, 876).addBox(0.5F, -1F, -6F, 3F, 5F, 2F)
                        .texOffs(1014, 784).addBox(-4F, -1F, -0.5F, 2F, 6F, 3F),
                PartPose.offset(-11F, 3F, -2F));
        root.addOrReplaceChild("glow_moss_2",
                CubeListBuilder.create()
                        .texOffs(664, 819).addBox(-0.5F, -1F, -1.5F, 3F, 7F, 3F)
                        .texOffs(294, 876).addBox(0F, 6F, -1F, 2F, 5F, 2F)
                        .texOffs(302, 876).addBox(-3.5F, -1F, -6F, 3F, 5F, 2F)
                        .texOffs(1014, 578).addBox(2F, -1F, -0.5F, 2F, 7F, 3F),
                PartPose.offset(11F, 3F, -2F));
        root.addOrReplaceChild("glow_smoulder_0",
                CubeListBuilder.create()
                        .texOffs(312, 876).addBox(-1.5F, -3F, -2F, 5F, 3F, 4F)
                        .texOffs(142, 902).addBox(1.5F, -5F, -1.5F, 5F, 2F, 3F)
                        .texOffs(158, 902).addBox(-1.5F, -6F, -1.5F, 5F, 2F, 3F)
                        .texOffs(174, 902).addBox(-4F, -8F, -1.5F, 4F, 2F, 3F)
                        .texOffs(400, 912).addBox(-1.5F, -9F, -1F, 3F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_smoulder_1",
                CubeListBuilder.create()
                        .texOffs(1020, 508).addBox(-10.5F, 7F, -8.6F, 1F, 4F, 1F)
                        .texOffs(410, 912).addBox(-9.5F, 6F, -8.6F, 1F, 2F, 1F)
                        .texOffs(236, 907).addBox(9.5F, 8F, -8.6F, 1F, 3F, 1F)
                        .texOffs(240, 907).addBox(8.5F, 6F, -8.6F, 1F, 3F, 1F)
                        .texOffs(146, 919).addBox(-9.5F, 11F, -8.6F, 3F, 1F, 1F)
                        .texOffs(154, 919).addBox(6F, 11F, -8.6F, 2F, 1F, 1F)
                        .texOffs(244, 907).addBox(-2.5F, -1F, -7.6F, 1F, 3F, 1F)
                        .texOffs(248, 907).addBox(2.5F, 0F, -7.6F, 1F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_frost_0",
                CubeListBuilder.create()
                        .texOffs(1006, 174).addBox(-1.5F, -10F, -1.5F, 3F, 11F, 3F)
                        .texOffs(252, 907).addBox(-4.5F, -7F, -1F, 9F, 2F, 2F)
                        .texOffs(414, 912).addBox(-4.5F, -8F, -1F, 1F, 1F, 2F)
                        .texOffs(420, 912).addBox(3.5F, -8F, -1F, 1F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_frost_1",
                CubeListBuilder.create()
                        .texOffs(1004, 373).addBox(-1.5F, -9F, -1.5F, 3F, 9F, 3F)
                        .texOffs(274, 907).addBox(-3.5F, -7F, -1F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(-4F, 4F, 0F, 0F, 0F, -1.1868F));
        root.addOrReplaceChild("glow_frost_2",
                CubeListBuilder.create()
                        .texOffs(1008, 490).addBox(-1.5F, -9F, -1.5F, 3F, 9F, 3F)
                        .texOffs(292, 907).addBox(-3.5F, -7F, -1F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(4F, 4F, 0F, 0F, 0F, 1.1868F));
        root.addOrReplaceChild("horn_echo_ear_0",
                CubeListBuilder.create()
                        .texOffs(330, 876).addBox(-3F, -4F, -1.5F, 6F, 4F, 3F)
                        .texOffs(608, 859).addBox(-3.5F, -9F, -1.5F, 7F, 5F, 3F)
                        .texOffs(884, 883).addBox(-2.5F, -12F, -1.5F, 5F, 3F, 3F)
                        .texOffs(310, 907).addBox(-1.5F, -13F, -1.5F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.17453F));
        root.addOrReplaceChild("glow_echo_ear_0",
                CubeListBuilder.create()
                        .texOffs(188, 902).addBox(-2.5F, -5F, -2.3F, 5F, 4F, 1F)
                        .texOffs(900, 883).addBox(-2.5F, -9F, -2.3F, 5F, 5F, 1F)
                        .texOffs(322, 907).addBox(-2F, -12F, -2.3F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.17453F));
        root.addOrReplaceChild("horn_echo_ear_1",
                CubeListBuilder.create()
                        .texOffs(912, 883).addBox(-2.5F, -2F, -1.5F, 5F, 3F, 3F)
                        .texOffs(998, 796).addBox(-4.5F, -10F, -1.5F, 9F, 8F, 3F)
                        .texOffs(360, 850).addBox(-6.5F, -10F, 0.5F, 13F, 8F, 1F)
                        .texOffs(200, 902).addBox(-4.5F, -12F, -1.5F, 9F, 2F, 3F),
                PartPose.offsetAndRotation(6F, 5F, 1F, 0F, 0F, 1.0821F));
        root.addOrReplaceChild("glow_echo_ear_1",
                CubeListBuilder.create()
                        .texOffs(1016, 124).addBox(-1F, -11F, -2.3F, 2F, 10F, 1F)
                        .texOffs(1018, 198).addBox(-3.5F, -10F, -2.3F, 1F, 7F, 1F)
                        .texOffs(1018, 221).addBox(2.5F, -10F, -2.3F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(6F, 5F, 1F, 0F, 0F, 1.0821F));
        root.addOrReplaceChild("horn_lump_0",
                CubeListBuilder.create()
                        .texOffs(402, 544).addBox(-4.5F, -5F, -6F, 9F, 5F, 12F)
                        .texOffs(282, 746).addBox(-6.5F, -5F, -4F, 13F, 5F, 8F)
                        .texOffs(676, 819).addBox(-2.5F, -7F, -4F, 5F, 2F, 8F)
                        .texOffs(928, 883).addBox(-4.5F, -7F, -2F, 9F, 2F, 4F),
                PartPose.offsetAndRotation(6F, 2F, 0F, 0F, 0F, 0.15708F));
        root.addOrReplaceChild("glow_lump_0",
                CubeListBuilder.create()
                        .texOffs(224, 902).addBox(-3F, -9F, -1F, 2F, 3F, 2F)
                        .texOffs(348, 876).addBox(-5F, -10F, -2.5F, 6F, 2F, 5F)
                        .texOffs(332, 907).addBox(2F, -7F, -3F, 2F, 2F, 2F)
                        .texOffs(232, 902).addBox(1F, -8F, -4F, 4F, 1F, 4F),
                PartPose.offsetAndRotation(6F, 2F, 0F, 0F, 0F, 0.15708F));
        root.addOrReplaceChild("glow_lump_1",
                CubeListBuilder.create()
                        .texOffs(426, 912).addBox(-8.5F, 0F, -0.5F, 3F, 2F, 1F)
                        .texOffs(434, 912).addBox(-6F, -1F, -0.5F, 3F, 2F, 1F)
                        .texOffs(442, 912).addBox(-3F, 0F, -0.5F, 3F, 2F, 1F)
                        .texOffs(450, 912).addBox(0F, -1F, -0.5F, 3F, 2F, 1F)
                        .texOffs(458, 912).addBox(3F, -2F, -0.5F, 3F, 2F, 1F)
                        .texOffs(466, 912).addBox(6F, -3F, -0.5F, 2F, 2F, 1F),
                PartPose.offset(0F, 12F, -8F));
        root.addOrReplaceChild("glow_needle_0",
                CubeListBuilder.create()
                        .texOffs(1020, 490).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(0F, -2F, 0F));
        root.addOrReplaceChild("glow_needle_1",
                CubeListBuilder.create()
                        .texOffs(340, 907).addBox(-1.5F, 0F, -1.5F, 3F, 1F, 3F)
                        .texOffs(954, 883).addBox(-2.5F, -2F, -2F, 5F, 2F, 4F)
                        .texOffs(352, 907).addBox(-1.5F, -3F, -1.5F, 3F, 1F, 3F)
                        .texOffs(160, 919).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, -6F, 0F));
        root.addOrReplaceChild("glow_weep_0",
                CubeListBuilder.create()
                        .texOffs(370, 876).addBox(-7F, -3F, -2F, 7F, 3F, 4F)
                        .texOffs(392, 876).addBox(-11.5F, -2F, -2F, 5F, 3F, 4F)
                        .texOffs(388, 850).addBox(-14F, -1F, -2F, 3F, 5F, 4F)
                        .texOffs(1004, 561).addBox(-14.5F, 3F, -2F, 2F, 8F, 4F)
                        .texOffs(364, 907).addBox(-14F, 11F, -1F, 1F, 2F, 2F),
                PartPose.offset(0F, -2F, 0F));
        root.addOrReplaceChild("glow_weep_1",
                CubeListBuilder.create()
                        .texOffs(410, 876).addBox(0F, -3F, -2F, 7F, 3F, 4F)
                        .texOffs(432, 876).addBox(6.5F, -2F, -2F, 5F, 3F, 4F)
                        .texOffs(402, 850).addBox(11F, -1F, -2F, 3F, 5F, 4F)
                        .texOffs(1006, 221).addBox(12.5F, 3F, -2F, 2F, 10F, 4F)
                        .texOffs(370, 907).addBox(13F, 13F, -1F, 1F, 2F, 2F),
                PartPose.offset(0F, -2F, 0F));
        root.addOrReplaceChild("glow_knot_0",
                CubeListBuilder.create()
                        .texOffs(972, 883).addBox(-4.5F, -4F, -1.5F, 3F, 3F, 3F)
                        .texOffs(984, 883).addBox(-6.5F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(248, 902).addBox(-11F, -7F, -1.5F, 6F, 2F, 3F)
                        .texOffs(416, 850).addBox(-12F, -6F, -1.5F, 2F, 6F, 3F)
                        .texOffs(266, 902).addBox(-11F, 0F, -1.5F, 6F, 2F, 3F)
                        .texOffs(996, 883).addBox(-6.5F, -2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_knot_1",
                CubeListBuilder.create()
                        .texOffs(1008, 883).addBox(1.5F, -4F, -1.5F, 3F, 3F, 3F)
                        .texOffs(0, 890).addBox(3.5F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(284, 902).addBox(5F, -7F, -1.5F, 6F, 2F, 3F)
                        .texOffs(426, 850).addBox(10F, -6F, -1.5F, 2F, 6F, 3F)
                        .texOffs(302, 902).addBox(5F, 0F, -1.5F, 6F, 2F, 3F)
                        .texOffs(12, 890).addBox(3.5F, -2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_knot_2",
                CubeListBuilder.create()
                        .texOffs(1000, 759).addBox(-2.5F, -5F, -3F, 5F, 6F, 6F)
                        .texOffs(450, 876).addBox(-4F, -2F, -6F, 2F, 5F, 2F)
                        .texOffs(458, 876).addBox(2F, -1F, -6F, 2F, 5F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_blot_0",
                CubeListBuilder.create()
                        .texOffs(24, 890).addBox(-1.5F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(164, 919).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-3F, -5F, 0F));
        root.addOrReplaceChild("glow_blot_1",
                CubeListBuilder.create()
                        .texOffs(628, 859).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F)
                        .texOffs(376, 907).addBox(-2.5F, -5F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(5F, -1F, 0F));
        root.addOrReplaceChild("glow_blot_2",
                CubeListBuilder.create()
                        .texOffs(388, 907).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offset(11F, -6F, 0F));
        root.addOrReplaceChild("glow_blot_3",
                CubeListBuilder.create()
                        .texOffs(472, 912).addBox(-7.5F, 0F, -8.6F, 3F, 2F, 1F)
                        .texOffs(480, 912).addBox(-8F, 1F, -8.6F, 2F, 2F, 1F)
                        .texOffs(486, 912).addBox(7F, 8F, -8.6F, 2F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_hush_0",
                CubeListBuilder.create()
                        .texOffs(702, 819).addBox(-2.5F, -5F, -2.5F, 5F, 5F, 5F)
                        .texOffs(320, 902).addBox(-1.5F, 0F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(12.5F, -1F, 1F));
        root.addOrReplaceChild("glow_stray_0",
                CubeListBuilder.create()
                        .texOffs(466, 876).addBox(-2.5F, -3F, -2F, 5F, 3F, 4F)
                        .texOffs(332, 902).addBox(-1F, -5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(396, 907).addBox(1F, -7F, -1F, 2F, 2F, 2F),
                PartPose.offset(5F, -3F, 0F));
        root.addOrReplaceChild("horn_stray_1",
                CubeListBuilder.create()
                        .texOffs(484, 876).addBox(-2.5F, -4F, -1.5F, 5F, 4F, 3F)
                        .texOffs(500, 876).addBox(-3F, -8F, -1.5F, 6F, 4F, 3F)
                        .texOffs(346, 902).addBox(-2F, -10F, -1.5F, 4F, 2F, 3F),
                PartPose.offsetAndRotation(-7F, 4F, 1F, 0F, 0F, -0.59341F));
        root.addOrReplaceChild("glow_stray_1",
                CubeListBuilder.create()
                        .texOffs(518, 876).addBox(-1.5F, -8F, -2.3F, 3F, 6F, 1F),
                PartPose.offsetAndRotation(-7F, 4F, 1F, 0F, 0F, -0.59341F));
        root.addOrReplaceChild("glow_stray_2",
                CubeListBuilder.create()
                        .texOffs(526, 876).addBox(0F, -5F, -1F, 2F, 5F, 2F)
                        .texOffs(534, 876).addBox(2F, -3F, 0F, 2F, 5F, 2F),
                PartPose.offset(9F, 9F, 0F));
        root.addOrReplaceChild("glow_star_counter_0",
                CubeListBuilder.create()
                        .texOffs(1018, 331).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(492, 912).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(360, 902).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(-13F, 1F, 0F));
        root.addOrReplaceChild("glow_star_counter_1",
                CubeListBuilder.create()
                        .texOffs(1018, 772).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(506, 912).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(370, 902).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(-7.5F, -4F, 0F));
        root.addOrReplaceChild("glow_star_counter_2",
                CubeListBuilder.create()
                        .texOffs(1018, 859).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(520, 912).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(380, 902).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(0F, -6F, 0F));
        root.addOrReplaceChild("glow_star_counter_3",
                CubeListBuilder.create()
                        .texOffs(542, 876).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(534, 912).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(390, 902).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(7.5F, -4F, 0F));
        root.addOrReplaceChild("glow_star_counter_4",
                CubeListBuilder.create()
                        .texOffs(548, 876).addBox(-0.5F, -2.5F, -1F, 1F, 5F, 2F)
                        .texOffs(548, 912).addBox(-2.5F, -0.5F, -1F, 5F, 1F, 2F)
                        .texOffs(400, 902).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(13F, 1F, 0F));
        root.addOrReplaceChild("glow_sitter_0",
                CubeListBuilder.create()
                        .texOffs(0, 808).addBox(-9.5F, -5F, -3F, 15F, 5F, 6F)
                        .texOffs(410, 902).addBox(-6.5F, -6F, -2F, 9F, 1F, 4F)
                        .texOffs(436, 902).addBox(-6.5F, 0F, -2F, 9F, 1F, 4F)
                        .texOffs(554, 876).addBox(-12.5F, -4F, -2F, 3F, 3F, 4F)
                        .texOffs(462, 902).addBox(5F, -3.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(36, 890).addBox(9F, -7F, -1F, 3F, 4F, 2F)
                        .texOffs(476, 902).addBox(12F, -8F, -1F, 2F, 3F, 2F)
                        .texOffs(46, 890).addBox(9F, -2F, -1F, 3F, 4F, 2F)
                        .texOffs(484, 902).addBox(12F, 0F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("horn_sitter_1",
                CubeListBuilder.create()
                        .texOffs(168, 919).addBox(-8.5F, -3F, -3.7F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_drip_0",
                CubeListBuilder.create()
                        .texOffs(56, 890).addBox(-1.5F, -2F, -1.5F, 3F, 3F, 3F)
                        .texOffs(722, 819).addBox(-6F, -4F, -4F, 12F, 2F, 8F)
                        .texOffs(42, 808).addBox(-8F, -7F, -4F, 3F, 3F, 8F)
                        .texOffs(64, 808).addBox(5F, -7F, -4F, 3F, 3F, 8F)
                        .texOffs(646, 859).addBox(-9F, -8F, -3F, 2F, 2F, 6F)
                        .texOffs(662, 859).addBox(7F, -8F, -3F, 2F, 2F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_drip_1",
                CubeListBuilder.create()
                        .texOffs(568, 876).addBox(-2F, -3F, -2F, 4F, 3F, 4F)
                        .texOffs(404, 907).addBox(-1F, -5F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, -5F, 0F));
        root.addOrReplaceChild("glow_cinder_0",
                CubeListBuilder.create()
                        .texOffs(622, 704).addBox(-6.5F, -2F, -5F, 13F, 4F, 10F)
                        .texOffs(762, 819).addBox(-5F, -4F, -4F, 12F, 2F, 8F)
                        .texOffs(678, 859).addBox(-1F, -6F, -3F, 8F, 2F, 6F)
                        .texOffs(68, 890).addBox(2.5F, -8F, -2F, 5F, 2F, 4F)
                        .texOffs(412, 907).addBox(5.5F, -9F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(-2F, 0F, 0F));
        root.addOrReplaceChild("glow_cinder_1",
                CubeListBuilder.create()
                        .texOffs(436, 850).addBox(-2F, -3F, -2.5F, 4F, 4F, 5F)
                        .texOffs(492, 902).addBox(-2.5F, -5F, -1.5F, 3F, 2F, 3F)
                        .texOffs(562, 912).addBox(-2.5F, -6F, -1F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-8F, 1F, 0F, 0F, 0F, -0.24435F));
        root.addOrReplaceChild("glow_cinder_2",
                CubeListBuilder.create()
                        .texOffs(504, 902).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(9F, 2F, 0F));
        root.addOrReplaceChild("glow_cinder_3",
                CubeListBuilder.create()
                        .texOffs(424, 907).addBox(-14F, -3F, -1F, 2F, 2F, 2F)
                        .texOffs(432, 907).addBox(11F, -6F, -1F, 2F, 2F, 2F)
                        .texOffs(172, 919).addBox(-10.5F, -7F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_little_sun_0",
                CubeListBuilder.create()
                        .texOffs(516, 902).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(440, 907).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, -1.9897F));
        root.addOrReplaceChild("glow_little_sun_1",
                CubeListBuilder.create()
                        .texOffs(530, 902).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(448, 907).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, -1.3265F));
        root.addOrReplaceChild("glow_little_sun_2",
                CubeListBuilder.create()
                        .texOffs(544, 902).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(456, 907).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, -0.66323F));
        root.addOrReplaceChild("glow_little_sun_3",
                CubeListBuilder.create()
                        .texOffs(558, 902).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(464, 907).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 6F, 1F));
        root.addOrReplaceChild("glow_little_sun_4",
                CubeListBuilder.create()
                        .texOffs(572, 902).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(472, 907).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, 0.66323F));
        root.addOrReplaceChild("glow_little_sun_5",
                CubeListBuilder.create()
                        .texOffs(586, 902).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(480, 907).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, 1.3265F));
        root.addOrReplaceChild("glow_little_sun_6",
                CubeListBuilder.create()
                        .texOffs(600, 902).addBox(-2F, -12.5F, -1.5F, 4F, 2F, 3F)
                        .texOffs(488, 907).addBox(-1F, -14.5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 1F, 0F, 0F, 1.9897F));
        root.addOrReplaceChild("glow_sprout_0",
                CubeListBuilder.create()
                        .texOffs(584, 876).addBox(-1F, -4F, -1F, 2F, 5F, 2F)
                        .texOffs(614, 902).addBox(0F, -7F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_sprout_1",
                CubeListBuilder.create()
                        .texOffs(568, 912).addBox(-3.5F, -1F, -1F, 3F, 1F, 2F)
                        .texOffs(86, 890).addBox(-9F, -3F, -1.5F, 6F, 3F, 3F)
                        .texOffs(496, 907).addBox(-9F, -4F, -1.5F, 4F, 1F, 3F)
                        .texOffs(510, 907).addBox(-11F, -3F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_sprout_2",
                CubeListBuilder.create()
                        .texOffs(518, 907).addBox(1F, -2F, -1F, 4F, 2F, 2F)
                        .texOffs(592, 876).addBox(4F, -5F, -1.5F, 6F, 4F, 3F)
                        .texOffs(530, 907).addBox(6F, -6F, -1.5F, 4F, 1F, 3F)
                        .texOffs(544, 907).addBox(10F, -5F, -1F, 2F, 2F, 2F),
                PartPose.offset(1F, -3F, 0F));
        root.addOrReplaceChild("glow_echo_0",
                CubeListBuilder.create()
                        .texOffs(104, 890).addBox(-9F, -2F, -2F, 18F, 2F, 4F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_echo_1",
                CubeListBuilder.create()
                        .texOffs(148, 890).addBox(-6.5F, -2F, -2F, 13F, 2F, 4F),
                PartPose.offset(0F, -4F, 0F));
        root.addOrReplaceChild("glow_echo_2",
                CubeListBuilder.create()
                        .texOffs(182, 890).addBox(-4F, -2F, -2F, 8F, 2F, 4F),
                PartPose.offset(0F, -7F, 0F));
        root.addOrReplaceChild("glow_moon_calf_0",
                CubeListBuilder.create()
                        .texOffs(610, 876).addBox(-5F, -3F, -2F, 10F, 3F, 4F)
                        .texOffs(638, 876).addBox(-9F, -4F, -2F, 5F, 3F, 4F)
                        .texOffs(656, 876).addBox(4F, -4F, -2F, 5F, 3F, 4F)
                        .texOffs(206, 890).addBox(-11F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(218, 890).addBox(8F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(622, 902).addBox(-11F, -9F, -1F, 2F, 3F, 2F)
                        .texOffs(630, 902).addBox(9F, -9F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 1F, 0F));
        root.addOrReplaceChild("horn_moon_calf_1",
                CubeListBuilder.create()
                        .texOffs(230, 890).addBox(-4.5F, -1F, -1.5F, 5F, 3F, 3F)
                        .texOffs(246, 890).addBox(-6.5F, 1F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-9F, 4F, 1F));
        root.addOrReplaceChild("horn_moon_calf_2",
                CubeListBuilder.create()
                        .texOffs(258, 890).addBox(-0.5F, -1F, -1.5F, 5F, 3F, 3F)
                        .texOffs(274, 890).addBox(3.5F, 1F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(9F, 4F, 1F));
        root.addOrReplaceChild("horn_last_one_0",
                CubeListBuilder.create()
                        .texOffs(86, 808).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F)
                        .texOffs(530, 244).addBox(-12F, -3F, -10F, 24F, 2F, 20F)
                        .texOffs(0, 611).addBox(-15F, -3F, -7F, 30F, 2F, 14F)
                        .texOffs(88, 611).addBox(-8F, -5F, -7F, 16F, 2F, 14F)
                        .texOffs(802, 819).addBox(-11F, -5F, -4F, 22F, 2F, 8F)
                        .texOffs(454, 850).addBox(-4F, -6F, -4F, 8F, 1F, 8F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0F, 0F, 0.22689F));
        root.addOrReplaceChild("glow_last_one_0",
                CubeListBuilder.create()
                        .texOffs(552, 907).addBox(-13.5F, -1F, -9F, 3F, 2F, 2F)
                        .texOffs(176, 919).addBox(-6.5F, -1F, -9.9F, 3F, 1F, 1F)
                        .texOffs(184, 919).addBox(1.5F, -1F, -9.9F, 3F, 1F, 1F)
                        .texOffs(562, 907).addBox(9.5F, -1F, -9F, 3F, 2F, 2F)
                        .texOffs(638, 902).addBox(-8F, -6F, -2F, 4F, 1F, 4F)
                        .texOffs(578, 912).addBox(3F, -5F, -7.9F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0F, 0F, 0.22689F));
        root.addOrReplaceChild("grown_leaper_long2",
                CubeListBuilder.create()
                        .texOffs(992, 40).addBox(-3F, -16F, -5F, 6F, 16F, 10F)
                        .texOffs(618, 244).addBox(-5F, -16F, -3F, 10F, 16F, 6F)
                        .texOffs(548, 490).addBox(-10F, -7F, -6F, 6F, 6F, 12F)
                        .texOffs(668, 704).addBox(-12F, -7F, -4F, 10F, 6F, 8F)
                        .texOffs(704, 704).addBox(-11.5F, -1F, -6.5F, 9F, 1F, 13F)
                        .texOffs(646, 772).addBox(-12.5F, -1F, -5.5F, 11F, 1F, 11F)
                        .texOffs(862, 819).addBox(-8F, -9F, -4F, 4F, 2F, 8F)
                        .texOffs(706, 859).addBox(-9F, -9F, -3F, 6F, 2F, 6F)
                        .texOffs(286, 890).addBox(-12F, -2F, -9F, 7F, 2F, 4F)
                        .texOffs(584, 490).addBox(4F, -7F, -6F, 6F, 6F, 12F)
                        .texOffs(748, 704).addBox(2F, -7F, -4F, 10F, 6F, 8F)
                        .texOffs(784, 704).addBox(2.5F, -1F, -6.5F, 9F, 1F, 13F)
                        .texOffs(690, 772).addBox(1.5F, -1F, -5.5F, 11F, 1F, 11F)
                        .texOffs(886, 819).addBox(4F, -9F, -4F, 4F, 2F, 8F)
                        .texOffs(730, 859).addBox(3F, -9F, -3F, 6F, 2F, 6F)
                        .texOffs(308, 890).addBox(5F, -2F, -9F, 7F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_leaper_long2",
                CubeListBuilder.create()
                        .texOffs(106, 808).addBox(-3F, -10F, -8.9F, 6F, 10F, 1F)
                        .texOffs(192, 919).addBox(-2F, -11F, -8.9F, 4F, 1F, 1F)
                        .texOffs(202, 919).addBox(-1F, -12F, -8.9F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_leaper_long2_0",
                CubeListBuilder.create()
                        .texOffs(754, 859).addBox(-3F, -2F, -3F, 6F, 2F, 6F)
                        .texOffs(778, 859).addBox(-3F, -6F, -3F, 6F, 2F, 6F)
                        .texOffs(802, 859).addBox(-3F, -10F, -3F, 6F, 2F, 6F)
                        .texOffs(826, 859).addBox(-3F, -14F, -3F, 6F, 2F, 6F)
                        .texOffs(330, 890).addBox(-3F, -4F, -2F, 2F, 2F, 4F)
                        .texOffs(342, 890).addBox(1F, -8F, -2F, 2F, 2F, 4F)
                        .texOffs(354, 890).addBox(-3F, -12F, -2F, 2F, 2F, 4F)
                        .texOffs(366, 890).addBox(1F, -16F, -2F, 2F, 2F, 4F),
                PartPose.offset(13F, -7F, 2F));
        root.addOrReplaceChild("limb_leaper_long2_1",
                CubeListBuilder.create()
                        .texOffs(486, 850).addBox(-1.5F, -20F, -2.5F, 3F, 4F, 5F)
                        .texOffs(674, 876).addBox(-2.5F, -20F, -1.5F, 5F, 4F, 3F),
                PartPose.offset(13F, -7F, 2F));
        root.addOrReplaceChild("grown_leaper_long1",
                CubeListBuilder.create()
                        .texOffs(52, 98).addBox(-4F, -14F, -6F, 8F, 14F, 12F)
                        .texOffs(650, 244).addBox(-6F, -14F, -4F, 12F, 14F, 8F)
                        .texOffs(978, 331).addBox(-10.5F, -7F, -7F, 6F, 6F, 14F)
                        .texOffs(984, 595).addBox(-12.5F, -7F, -5F, 10F, 6F, 10F)
                        .texOffs(148, 611).addBox(-12F, -1F, -7.5F, 9F, 1F, 15F)
                        .texOffs(828, 704).addBox(-13F, -1F, -6.5F, 11F, 1F, 13F)
                        .texOffs(734, 772).addBox(-8.5F, -9F, -5F, 4F, 2F, 10F)
                        .texOffs(910, 819).addBox(-9.5F, -9F, -4F, 6F, 2F, 8F)
                        .texOffs(378, 890).addBox(-12.5F, -2F, -10F, 7F, 2F, 4F)
                        .texOffs(984, 352).addBox(4.5F, -7F, -7F, 6F, 6F, 14F)
                        .texOffs(196, 611).addBox(2.5F, -7F, -5F, 10F, 6F, 10F)
                        .texOffs(236, 611).addBox(3F, -1F, -7.5F, 9F, 1F, 15F)
                        .texOffs(876, 704).addBox(2F, -1F, -6.5F, 11F, 1F, 13F)
                        .texOffs(762, 772).addBox(4.5F, -9F, -5F, 4F, 2F, 10F)
                        .texOffs(938, 819).addBox(3.5F, -9F, -4F, 6F, 2F, 8F)
                        .texOffs(400, 890).addBox(5.5F, -2F, -10F, 7F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_leaper_long1",
                CubeListBuilder.create()
                        .texOffs(966, 819).addBox(-3F, -9F, -9.9F, 6F, 9F, 1F)
                        .texOffs(208, 919).addBox(-2F, -10F, -9.9F, 4F, 1F, 1F)
                        .texOffs(218, 919).addBox(-1F, -11F, -9.9F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_leaper_long1_0",
                CubeListBuilder.create()
                        .texOffs(850, 859).addBox(-3F, -2F, -3F, 6F, 2F, 6F)
                        .texOffs(874, 859).addBox(-3F, -6F, -3F, 6F, 2F, 6F)
                        .texOffs(898, 859).addBox(-3F, -10F, -3F, 6F, 2F, 6F)
                        .texOffs(922, 859).addBox(-3F, -14F, -3F, 6F, 2F, 6F)
                        .texOffs(422, 890).addBox(-3F, -4F, -2F, 2F, 2F, 4F)
                        .texOffs(434, 890).addBox(1F, -8F, -2F, 2F, 2F, 4F)
                        .texOffs(446, 890).addBox(-3F, -12F, -2F, 2F, 2F, 4F)
                        .texOffs(458, 890).addBox(1F, -16F, -2F, 2F, 2F, 4F),
                PartPose.offset(13F, -7F, 2F));
        root.addOrReplaceChild("limb_leaper_long1_1",
                CubeListBuilder.create()
                        .texOffs(502, 850).addBox(-1.5F, -20F, -2.5F, 3F, 4F, 5F)
                        .texOffs(690, 876).addBox(-2.5F, -20F, -1.5F, 5F, 4F, 3F),
                PartPose.offset(13F, -7F, 2F));
        root.addOrReplaceChild("grown_leaper_plain",
                CubeListBuilder.create()
                        .texOffs(92, 98).addBox(-6F, -11F, -7.5F, 12F, 11F, 15F)
                        .texOffs(690, 244).addBox(-8F, -11F, -5.5F, 16F, 11F, 11F)
                        .texOffs(744, 244).addBox(-12F, -6F, -8.5F, 6F, 5F, 17F)
                        .texOffs(620, 490).addBox(-14F, -6F, -6.5F, 10F, 5F, 13F)
                        .texOffs(466, 433).addBox(-13.5F, -1F, -9F, 9F, 1F, 18F)
                        .texOffs(444, 544).addBox(-14.5F, -1F, -8F, 11F, 1F, 16F)
                        .texOffs(990, 643).addBox(-10F, -8F, -6.5F, 4F, 2F, 13F)
                        .texOffs(324, 746).addBox(-11F, -8F, -5.5F, 6F, 2F, 11F)
                        .texOffs(470, 890).addBox(-14F, -2F, -11.5F, 7F, 2F, 4F)
                        .texOffs(790, 244).addBox(6F, -6F, -8.5F, 6F, 5F, 17F)
                        .texOffs(666, 490).addBox(4F, -6F, -6.5F, 10F, 5F, 13F)
                        .texOffs(520, 433).addBox(4.5F, -1F, -9F, 9F, 1F, 18F)
                        .texOffs(498, 544).addBox(3.5F, -1F, -8F, 11F, 1F, 16F)
                        .texOffs(44, 674).addBox(6F, -8F, -6.5F, 4F, 2F, 13F)
                        .texOffs(358, 746).addBox(5F, -8F, -5.5F, 6F, 2F, 11F)
                        .texOffs(492, 890).addBox(7F, -2F, -11.5F, 7F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_leaper_plain",
                CubeListBuilder.create()
                        .texOffs(514, 890).addBox(-5F, -5F, -11.4F, 10F, 5F, 1F)
                        .texOffs(588, 912).addBox(-4F, -7F, -11.4F, 8F, 2F, 1F)
                        .texOffs(224, 919).addBox(-2F, -8F, -11.4F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_leaper_plain_0",
                CubeListBuilder.create()
                        .texOffs(946, 859).addBox(-3F, -2F, -3F, 6F, 2F, 6F)
                        .texOffs(970, 859).addBox(-3F, -6F, -3F, 6F, 2F, 6F)
                        .texOffs(994, 859).addBox(-3F, -10F, -3F, 6F, 2F, 6F)
                        .texOffs(536, 890).addBox(-3F, -4F, -2F, 2F, 2F, 4F)
                        .texOffs(548, 890).addBox(1F, -8F, -2F, 2F, 2F, 4F)
                        .texOffs(560, 890).addBox(-3F, -12F, -2F, 2F, 2F, 4F),
                PartPose.offset(13F, -6F, 2F));
        root.addOrReplaceChild("limb_leaper_plain_1",
                CubeListBuilder.create()
                        .texOffs(518, 850).addBox(-1.5F, -16F, -2.5F, 3F, 4F, 5F)
                        .texOffs(706, 876).addBox(-2.5F, -16F, -1.5F, 5F, 4F, 3F),
                PartPose.offset(13F, -6F, 2F));
        root.addOrReplaceChild("grown_leaper_round1",
                CubeListBuilder.create()
                        .texOffs(864, 0).addBox(-6F, -13F, -8.5F, 12F, 13F, 17F)
                        .texOffs(146, 98).addBox(-8F, -13F, -6.5F, 16F, 13F, 13F)
                        .texOffs(364, 124).addBox(-12.5F, -7F, -9.5F, 6F, 6F, 19F)
                        .texOffs(340, 310).addBox(-14.5F, -7F, -7.5F, 10F, 6F, 15F)
                        .texOffs(390, 310).addBox(-14F, -1F, -10F, 9F, 1F, 20F)
                        .texOffs(574, 433).addBox(-15F, -1F, -9F, 11F, 1F, 18F)
                        .texOffs(552, 544).addBox(-10.5F, -9F, -7.5F, 4F, 2F, 15F)
                        .texOffs(78, 674).addBox(-11.5F, -9F, -6.5F, 6F, 2F, 13F)
                        .texOffs(572, 890).addBox(-14.5F, -2F, -12.5F, 7F, 2F, 4F)
                        .texOffs(414, 124).addBox(6.5F, -7F, -9.5F, 6F, 6F, 19F)
                        .texOffs(448, 310).addBox(4.5F, -7F, -7.5F, 10F, 6F, 15F)
                        .texOffs(498, 310).addBox(5F, -1F, -10F, 9F, 1F, 20F)
                        .texOffs(632, 433).addBox(4F, -1F, -9F, 11F, 1F, 18F)
                        .texOffs(590, 544).addBox(6.5F, -9F, -7.5F, 4F, 2F, 15F)
                        .texOffs(116, 674).addBox(5.5F, -9F, -6.5F, 6F, 2F, 13F)
                        .texOffs(594, 890).addBox(7.5F, -2F, -12.5F, 7F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_leaper_round1",
                CubeListBuilder.create()
                        .texOffs(722, 876).addBox(-6.5F, -6F, -12.4F, 13F, 6F, 1F)
                        .texOffs(606, 912).addBox(-5.5F, -8F, -12.4F, 11F, 2F, 1F)
                        .texOffs(234, 919).addBox(-3.5F, -9F, -12.4F, 7F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_leaper_round1_0",
                CubeListBuilder.create()
                        .texOffs(0, 868).addBox(-3F, -2F, -3F, 6F, 2F, 6F)
                        .texOffs(24, 868).addBox(-3F, -6F, -3F, 6F, 2F, 6F)
                        .texOffs(48, 868).addBox(-3F, -10F, -3F, 6F, 2F, 6F)
                        .texOffs(616, 890).addBox(-3F, -4F, -2F, 2F, 2F, 4F)
                        .texOffs(628, 890).addBox(1F, -8F, -2F, 2F, 2F, 4F)
                        .texOffs(640, 890).addBox(-3F, -12F, -2F, 2F, 2F, 4F),
                PartPose.offset(13F, -7F, 2F));
        root.addOrReplaceChild("limb_leaper_round1_1",
                CubeListBuilder.create()
                        .texOffs(534, 850).addBox(-1.5F, -16F, -2.5F, 3F, 4F, 5F)
                        .texOffs(750, 876).addBox(-2.5F, -16F, -1.5F, 5F, 4F, 3F),
                PartPose.offset(13F, -7F, 2F));
        root.addOrReplaceChild("grown_leaper_round2",
                CubeListBuilder.create()
                        .texOffs(420, 0).addBox(-6F, -15F, -9F, 12F, 15F, 18F)
                        .texOffs(292, 40).addBox(-8F, -15F, -7F, 16F, 15F, 14F)
                        .texOffs(204, 98).addBox(-13F, -7F, -10F, 6F, 6F, 20F)
                        .texOffs(836, 244).addBox(-15F, -7F, -8F, 10F, 6F, 16F)
                        .texOffs(888, 244).addBox(-14.5F, -1F, -10.5F, 9F, 1F, 21F)
                        .texOffs(272, 373).addBox(-15.5F, -1F, -9.5F, 11F, 1F, 19F)
                        .texOffs(712, 490).addBox(-11F, -9F, -8F, 4F, 2F, 16F)
                        .texOffs(284, 611).addBox(-12F, -9F, -7F, 6F, 2F, 14F)
                        .texOffs(652, 890).addBox(-15F, -2F, -13F, 7F, 2F, 4F)
                        .texOffs(256, 98).addBox(7F, -7F, -10F, 6F, 6F, 20F)
                        .texOffs(948, 244).addBox(5F, -7F, -8F, 10F, 6F, 16F)
                        .texOffs(0, 266).addBox(5.5F, -1F, -10.5F, 9F, 1F, 21F)
                        .texOffs(332, 373).addBox(4.5F, -1F, -9.5F, 11F, 1F, 19F)
                        .texOffs(752, 490).addBox(7F, -9F, -8F, 4F, 2F, 16F)
                        .texOffs(324, 611).addBox(6F, -9F, -7F, 6F, 2F, 14F)
                        .texOffs(674, 890).addBox(8F, -2F, -13F, 7F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_leaper_round2",
                CubeListBuilder.create()
                        .texOffs(550, 850).addBox(-7F, -8F, -12.9F, 14F, 8F, 1F)
                        .texOffs(630, 912).addBox(-6F, -10F, -12.9F, 12F, 2F, 1F)
                        .texOffs(250, 919).addBox(-4F, -11F, -12.9F, 8F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_leaper_round2_0",
                CubeListBuilder.create()
                        .texOffs(72, 868).addBox(-3F, -2F, -3F, 6F, 2F, 6F)
                        .texOffs(96, 868).addBox(-3F, -6F, -3F, 6F, 2F, 6F)
                        .texOffs(120, 868).addBox(-3F, -10F, -3F, 6F, 2F, 6F)
                        .texOffs(144, 868).addBox(-3F, -14F, -3F, 6F, 2F, 6F)
                        .texOffs(696, 890).addBox(-3F, -4F, -2F, 2F, 2F, 4F)
                        .texOffs(708, 890).addBox(1F, -8F, -2F, 2F, 2F, 4F)
                        .texOffs(720, 890).addBox(-3F, -12F, -2F, 2F, 2F, 4F)
                        .texOffs(732, 890).addBox(1F, -16F, -2F, 2F, 2F, 4F),
                PartPose.offset(13F, -7F, 2F));
        root.addOrReplaceChild("limb_leaper_round2_1",
                CubeListBuilder.create()
                        .texOffs(580, 850).addBox(-1.5F, -20F, -2.5F, 3F, 4F, 5F)
                        .texOffs(766, 876).addBox(-2.5F, -20F, -1.5F, 5F, 4F, 3F),
                PartPose.offset(13F, -7F, 2F));
        root.addOrReplaceChild("grown_beacon_long2",
                CubeListBuilder.create()
                        .texOffs(154, 674).addBox(-10.5F, -2F, -6.5F, 21F, 2F, 13F)
                        .texOffs(120, 808).addBox(-12.5F, -2F, -4.5F, 25F, 2F, 9F)
                        .texOffs(392, 746).addBox(-6.5F, -3F, -6F, 13F, 1F, 12F)
                        .texOffs(596, 850).addBox(-8.5F, -3F, -4F, 17F, 1F, 8F)
                        .texOffs(556, 310).addBox(-5F, -11F, -6F, 10F, 9F, 12F)
                        .texOffs(690, 433).addBox(-6F, -11F, -5F, 12F, 9F, 10F)
                        .texOffs(222, 674).addBox(-6F, -16F, -6F, 12F, 3F, 12F)
                        .texOffs(188, 808).addBox(-8F, -16F, -4F, 16F, 3F, 8F)
                        .texOffs(364, 611).addBox(-13.5F, -12F, -7F, 27F, 2F, 14F)
                        .texOffs(790, 772).addBox(-15.5F, -12F, -5F, 31F, 2F, 10F)
                        .texOffs(924, 704).addBox(-10.5F, -14F, -6F, 21F, 2F, 12F)
                        .texOffs(0, 830).addBox(-12.5F, -14F, -4F, 25F, 2F, 8F)
                        .texOffs(744, 890).addBox(-15.5F, -10F, -2F, 2F, 2F, 4F)
                        .texOffs(756, 890).addBox(13.5F, -10F, -2F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_beacon_long2",
                CubeListBuilder.create()
                        .texOffs(646, 850).addBox(-4F, -10F, -8.9F, 8F, 8F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("grown_beacon_long1",
                CubeListBuilder.create()
                        .texOffs(628, 544).addBox(-10.5F, -2F, -7.5F, 21F, 2F, 15F)
                        .texOffs(442, 746).addBox(-12.5F, -2F, -5.5F, 25F, 2F, 11F)
                        .texOffs(270, 674).addBox(-6.5F, -3F, -7F, 13F, 1F, 14F)
                        .texOffs(236, 808).addBox(-8.5F, -3F, -5F, 17F, 1F, 10F)
                        .texOffs(734, 433).addBox(-5F, -9F, -6F, 10F, 7F, 12F)
                        .texOffs(700, 544).addBox(-6F, -9F, -5F, 12F, 7F, 10F)
                        .texOffs(744, 544).addBox(-6F, -14F, -7F, 12F, 3F, 14F)
                        .texOffs(514, 746).addBox(-8F, -14F, -5F, 16F, 3F, 10F)
                        .texOffs(792, 490).addBox(-13.5F, -10F, -8F, 27F, 2F, 16F)
                        .texOffs(0, 718).addBox(-15.5F, -10F, -6F, 31F, 2F, 12F)
                        .texOffs(446, 611).addBox(-10.5F, -12F, -7F, 21F, 2F, 14F)
                        .texOffs(872, 772).addBox(-12.5F, -12F, -5F, 25F, 2F, 10F)
                        .texOffs(768, 890).addBox(-15.5F, -8F, -2F, 2F, 2F, 4F)
                        .texOffs(780, 890).addBox(13.5F, -8F, -2F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_beacon_long1",
                CubeListBuilder.create()
                        .texOffs(782, 876).addBox(-4F, -8F, -9.9F, 8F, 6F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("grown_beacon_plain",
                CubeListBuilder.create()
                        .texOffs(392, 373).addBox(-12F, -2F, -9F, 24F, 2F, 18F)
                        .texOffs(516, 611).addBox(-14F, -2F, -7F, 28F, 2F, 14F)
                        .texOffs(878, 490).addBox(-8.5F, -3F, -8.5F, 17F, 1F, 17F)
                        .texOffs(86, 718).addBox(-10.5F, -3F, -6.5F, 21F, 1F, 13F)
                        .texOffs(600, 310).addBox(-6F, -6F, -8.5F, 12F, 4F, 17F)
                        .texOffs(796, 544).addBox(-8F, -6F, -6.5F, 16F, 4F, 13F)
                        .texOffs(476, 373).addBox(-6F, -11F, -8.5F, 12F, 3F, 17F)
                        .texOffs(600, 611).addBox(-8F, -11F, -6.5F, 16F, 3F, 13F)
                        .texOffs(658, 310).addBox(-13.5F, -7F, -9.5F, 27F, 2F, 19F)
                        .texOffs(854, 544).addBox(-15.5F, -7F, -7.5F, 31F, 2F, 15F)
                        .texOffs(778, 433).addBox(-10.5F, -9F, -8.5F, 21F, 2F, 17F)
                        .texOffs(324, 674).addBox(-12.5F, -9F, -6.5F, 25F, 2F, 13F)
                        .texOffs(792, 890).addBox(-15.5F, -5F, -2F, 2F, 2F, 4F)
                        .texOffs(804, 890).addBox(13.5F, -5F, -2F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_beacon_plain",
                CubeListBuilder.create()
                        .texOffs(654, 902).addBox(-6F, -6F, -11.4F, 12F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("grown_beacon_round1",
                CubeListBuilder.create()
                        .texOffs(60, 266).addBox(-12F, -2F, -10F, 24F, 2F, 20F)
                        .texOffs(0, 508).addBox(-14F, -2F, -8F, 28F, 2F, 16F)
                        .texOffs(534, 373).addBox(-8.5F, -3F, -9.5F, 17F, 1F, 19F)
                        .texOffs(658, 611).addBox(-10.5F, -3F, -7.5F, 21F, 1F, 15F)
                        .texOffs(464, 124).addBox(-6F, -8F, -9.5F, 12F, 6F, 19F)
                        .texOffs(750, 310).addBox(-8F, -8F, -7.5F, 16F, 6F, 15F)
                        .texOffs(148, 266).addBox(-6F, -13F, -9.5F, 12F, 3F, 19F)
                        .texOffs(946, 490).addBox(-8F, -13F, -7.5F, 16F, 3F, 15F)
                        .texOffs(266, 198).addBox(-13.5F, -9F, -10.5F, 27F, 2F, 21F)
                        .texOffs(854, 433).addBox(-15.5F, -9F, -8.5F, 31F, 2F, 17F)
                        .texOffs(812, 310).addBox(-10.5F, -11F, -9.5F, 21F, 2F, 19F)
                        .texOffs(0, 561).addBox(-12.5F, -11F, -7.5F, 25F, 2F, 15F)
                        .texOffs(816, 890).addBox(-15.5F, -7F, -2F, 2F, 2F, 4F)
                        .texOffs(828, 890).addBox(13.5F, -7F, -2F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_beacon_round1",
                CubeListBuilder.create()
                        .texOffs(840, 890).addBox(-6F, -7F, -12.4F, 12F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("grown_beacon_round2",
                CubeListBuilder.create()
                        .texOffs(362, 198).addBox(-12F, -2F, -10.5F, 24F, 2F, 21F)
                        .texOffs(0, 452).addBox(-14F, -2F, -8.5F, 28F, 2F, 17F)
                        .texOffs(892, 310).addBox(-8.5F, -3F, -10F, 17F, 1F, 20F)
                        .texOffs(946, 544).addBox(-10.5F, -3F, -8F, 21F, 1F, 16F)
                        .texOffs(804, 40).addBox(-6F, -10F, -10F, 12F, 8F, 20F)
                        .texOffs(782, 149).addBox(-8F, -10F, -8F, 16F, 8F, 16F)
                        .texOffs(452, 198).addBox(-6F, -15F, -10F, 12F, 3F, 20F)
                        .texOffs(950, 433).addBox(-8F, -15F, -8F, 16F, 3F, 16F)
                        .texOffs(846, 149).addBox(-13.5F, -11F, -11F, 27F, 2F, 22F)
                        .texOffs(606, 373).addBox(-15.5F, -11F, -9F, 31F, 2F, 18F)
                        .texOffs(210, 266).addBox(-10.5F, -13F, -10F, 21F, 2F, 20F)
                        .texOffs(88, 508).addBox(-12.5F, -13F, -8F, 25F, 2F, 16F)
                        .texOffs(866, 890).addBox(-15.5F, -9F, -2F, 2F, 2F, 4F)
                        .texOffs(878, 890).addBox(13.5F, -9F, -2F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_beacon_round2",
                CubeListBuilder.create()
                        .texOffs(168, 868).addBox(-6F, -9F, -12.9F, 12F, 7F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("grown_cowl_long2",
                CubeListBuilder.create()
                        .texOffs(154, 718).addBox(-10F, -5F, -6F, 20F, 2F, 12F)
                        .texOffs(66, 830).addBox(-12F, -5F, -4F, 24F, 2F, 8F)
                        .texOffs(218, 718).addBox(-9F, -7F, -6F, 18F, 2F, 12F)
                        .texOffs(130, 830).addBox(-11F, -7F, -4F, 22F, 2F, 8F)
                        .texOffs(278, 718).addBox(-8F, -9F, -6F, 16F, 2F, 12F)
                        .texOffs(190, 830).addBox(-10F, -9F, -4F, 20F, 2F, 8F)
                        .texOffs(334, 718).addBox(-7.5F, -11F, -6F, 15F, 2F, 12F)
                        .texOffs(246, 830).addBox(-9.5F, -11F, -4F, 19F, 2F, 8F)
                        .texOffs(388, 718).addBox(-6.5F, -13F, -6F, 13F, 2F, 12F)
                        .texOffs(300, 830).addBox(-8.5F, -13F, -4F, 17F, 2F, 8F)
                        .texOffs(438, 718).addBox(-6F, -15F, -6F, 12F, 2F, 12F)
                        .texOffs(350, 830).addBox(-8F, -15F, -4F, 16F, 2F, 8F)
                        .texOffs(290, 808).addBox(-5.5F, -3F, -3F, 11F, 3F, 8F)
                        .texOffs(990, 704).addBox(-12.5F, -3F, -5.5F, 4F, 3F, 11F)
                        .texOffs(980, 819).addBox(-12.5F, -1F, -4.5F, 2F, 1F, 9F)
                        .texOffs(942, 772).addBox(-8.5F, -3F, -5.5F, 4F, 1F, 11F)
                        .texOffs(486, 718).addBox(8.5F, -3F, -5.5F, 4F, 3F, 11F)
                        .texOffs(1002, 819).addBox(10.5F, -1F, -4.5F, 2F, 1F, 9F)
                        .texOffs(972, 772).addBox(4.5F, -3F, -5.5F, 4F, 1F, 11F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_cowl_long2",
                CubeListBuilder.create()
                        .texOffs(328, 808).addBox(-3F, -10F, -8F, 6F, 10F, 1F)
                        .texOffs(268, 919).addBox(-2F, -11F, -8F, 4F, 1F, 1F)
                        .texOffs(278, 919).addBox(-1F, -12F, -8F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_cowl_long2_0",
                CubeListBuilder.create()
                        .texOffs(0, 784).addBox(-4F, -3F, -4.5F, 5F, 3F, 9F)
                        .texOffs(398, 830).addBox(-5F, -6F, -3.5F, 4F, 3F, 7F)
                        .texOffs(800, 876).addBox(-5.5F, -8F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(-8.5F, -12F, 0F));
        root.addOrReplaceChild("limb_cowl_long2_1",
                CubeListBuilder.create()
                        .texOffs(28, 784).addBox(-1F, -3F, -4.5F, 5F, 3F, 9F)
                        .texOffs(420, 830).addBox(1F, -6F, -3.5F, 4F, 3F, 7F)
                        .texOffs(814, 876).addBox(3.5F, -8F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(8.5F, -12F, 0F));
        root.addOrReplaceChild("grown_cowl_long1",
                CubeListBuilder.create()
                        .texOffs(730, 611).addBox(-11F, -5F, -7F, 22F, 2F, 14F)
                        .texOffs(56, 784).addBox(-13F, -5F, -5F, 26F, 2F, 10F)
                        .texOffs(802, 611).addBox(-9F, -7F, -7F, 18F, 2F, 14F)
                        .texOffs(128, 784).addBox(-11F, -7F, -5F, 22F, 2F, 10F)
                        .texOffs(866, 611).addBox(-8F, -9F, -7F, 16F, 2F, 14F)
                        .texOffs(192, 784).addBox(-10F, -9F, -5F, 20F, 2F, 10F)
                        .texOffs(926, 611).addBox(-7F, -11F, -7F, 14F, 2F, 14F)
                        .texOffs(252, 784).addBox(-9F, -11F, -5F, 18F, 2F, 10F)
                        .texOffs(0, 627).addBox(-6F, -13F, -7F, 12F, 2F, 14F)
                        .texOffs(308, 784).addBox(-8F, -13F, -5F, 16F, 2F, 10F)
                        .texOffs(566, 746).addBox(-6.5F, -3F, -4F, 13F, 3F, 10F)
                        .texOffs(982, 611).addBox(-13.5F, -3F, -6.5F, 4F, 3F, 13F)
                        .texOffs(360, 784).addBox(-13.5F, -1F, -5.5F, 2F, 1F, 11F)
                        .texOffs(516, 718).addBox(-9.5F, -3F, -6.5F, 4F, 1F, 13F)
                        .texOffs(52, 627).addBox(9.5F, -3F, -6.5F, 4F, 3F, 13F)
                        .texOffs(386, 784).addBox(11.5F, -1F, -5.5F, 2F, 1F, 11F)
                        .texOffs(550, 718).addBox(5.5F, -3F, -6.5F, 4F, 1F, 13F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_cowl_long1",
                CubeListBuilder.create()
                        .texOffs(664, 850).addBox(-3F, -8F, -9F, 6F, 8F, 1F)
                        .texOffs(284, 919).addBox(-2F, -9F, -9F, 4F, 1F, 1F)
                        .texOffs(294, 919).addBox(-1F, -10F, -9F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_cowl_long1_0",
                CubeListBuilder.create()
                        .texOffs(412, 784).addBox(-4F, -3F, -4.5F, 5F, 3F, 9F)
                        .texOffs(442, 830).addBox(-5F, -6F, -3.5F, 4F, 3F, 7F)
                        .texOffs(828, 876).addBox(-5.5F, -8F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(-8.5F, -10F, 0F));
        root.addOrReplaceChild("limb_cowl_long1_1",
                CubeListBuilder.create()
                        .texOffs(440, 784).addBox(-1F, -3F, -4.5F, 5F, 3F, 9F)
                        .texOffs(464, 830).addBox(1F, -6F, -3.5F, 4F, 3F, 7F)
                        .texOffs(842, 876).addBox(3.5F, -8F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(8.5F, -10F, 0F));
        root.addOrReplaceChild("grown_cowl_plain",
                CubeListBuilder.create()
                        .texOffs(90, 452).addBox(-12.5F, -5F, -8.5F, 25F, 2F, 17F)
                        .texOffs(400, 674).addBox(-14.5F, -5F, -6.5F, 29F, 2F, 13F)
                        .texOffs(704, 373).addBox(-8.5F, -8F, -8.5F, 17F, 3F, 17F)
                        .texOffs(86, 627).addBox(-10.5F, -8F, -6.5F, 21F, 3F, 13F)
                        .texOffs(174, 452).addBox(-6F, -10F, -8.5F, 12F, 2F, 17F)
                        .texOffs(484, 674).addBox(-8F, -10F, -6.5F, 16F, 2F, 13F)
                        .texOffs(154, 627).addBox(-8F, -3F, -5.5F, 16F, 3F, 13F)
                        .texOffs(232, 452).addBox(-15F, -3F, -8F, 4F, 3F, 16F)
                        .texOffs(542, 674).addBox(-15F, -1F, -7F, 2F, 1F, 14F)
                        .texOffs(80, 561).addBox(-11F, -3F, -8F, 4F, 1F, 16F)
                        .texOffs(272, 452).addBox(11F, -3F, -8F, 4F, 3F, 16F)
                        .texOffs(574, 674).addBox(13F, -1F, -7F, 2F, 1F, 14F)
                        .texOffs(120, 561).addBox(7F, -3F, -8F, 4F, 1F, 16F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_cowl_plain",
                CubeListBuilder.create()
                        .texOffs(890, 890).addBox(-5F, -5F, -10.5F, 10F, 5F, 1F)
                        .texOffs(656, 912).addBox(-4F, -7F, -10.5F, 8F, 2F, 1F)
                        .texOffs(300, 919).addBox(-2F, -8F, -10.5F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_cowl_plain_0",
                CubeListBuilder.create()
                        .texOffs(468, 784).addBox(-4F, -3F, -4.5F, 5F, 3F, 9F)
                        .texOffs(486, 830).addBox(-5F, -6F, -3.5F, 4F, 3F, 7F)
                        .texOffs(856, 876).addBox(-5.5F, -8F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(-8.5F, -7F, 0F));
        root.addOrReplaceChild("limb_cowl_plain_1",
                CubeListBuilder.create()
                        .texOffs(496, 784).addBox(-1F, -3F, -4.5F, 5F, 3F, 9F)
                        .texOffs(508, 830).addBox(1F, -6F, -3.5F, 4F, 3F, 7F)
                        .texOffs(870, 876).addBox(3.5F, -8F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(8.5F, -7F, 0F));
        root.addOrReplaceChild("grown_cowl_round1",
                CubeListBuilder.create()
                        .texOffs(0, 331).addBox(-13F, -5F, -9.5F, 26F, 2F, 19F)
                        .texOffs(160, 561).addBox(-15F, -5F, -7.5F, 30F, 2F, 15F)
                        .texOffs(90, 331).addBox(-10F, -7F, -9.5F, 20F, 2F, 19F)
                        .texOffs(250, 561).addBox(-12F, -7F, -7.5F, 24F, 2F, 15F)
                        .texOffs(292, 266).addBox(-8F, -10F, -9.5F, 16F, 3F, 19F)
                        .texOffs(170, 508).addBox(-10F, -10F, -7.5F, 20F, 3F, 15F)
                        .texOffs(168, 331).addBox(-6F, -12F, -9.5F, 12F, 2F, 19F)
                        .texOffs(328, 561).addBox(-8F, -12F, -7.5F, 16F, 2F, 15F)
                        .texOffs(240, 508).addBox(-8.5F, -3F, -6.5F, 17F, 3F, 15F)
                        .texOffs(966, 310).addBox(-15.5F, -3F, -9F, 4F, 3F, 18F)
                        .texOffs(390, 561).addBox(-15.5F, -1F, -8F, 2F, 1F, 16F)
                        .texOffs(312, 452).addBox(-11.5F, -3F, -9F, 4F, 1F, 18F)
                        .texOffs(230, 331).addBox(11.5F, -3F, -9F, 4F, 3F, 18F)
                        .texOffs(426, 561).addBox(13.5F, -1F, -8F, 2F, 1F, 16F)
                        .texOffs(356, 452).addBox(7.5F, -3F, -9F, 4F, 1F, 18F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_cowl_round1",
                CubeListBuilder.create()
                        .texOffs(884, 876).addBox(-7F, -6F, -11.5F, 14F, 6F, 1F)
                        .texOffs(674, 912).addBox(-6F, -8F, -11.5F, 12F, 2F, 1F)
                        .texOffs(310, 919).addBox(-4F, -9F, -11.5F, 8F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_cowl_round1_0",
                CubeListBuilder.create()
                        .texOffs(524, 784).addBox(-4F, -3F, -4.5F, 5F, 3F, 9F)
                        .texOffs(530, 830).addBox(-5F, -6F, -3.5F, 4F, 3F, 7F)
                        .texOffs(914, 876).addBox(-5.5F, -8F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(-8.5F, -9F, 0F));
        root.addOrReplaceChild("limb_cowl_round1_1",
                CubeListBuilder.create()
                        .texOffs(552, 784).addBox(-1F, -3F, -4.5F, 5F, 3F, 9F)
                        .texOffs(552, 830).addBox(1F, -6F, -3.5F, 4F, 3F, 7F)
                        .texOffs(928, 876).addBox(3.5F, -8F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(8.5F, -9F, 0F));
        root.addOrReplaceChild("grown_cowl_round2",
                CubeListBuilder.create()
                        .texOffs(362, 266).addBox(-13F, -5F, -10F, 26F, 2F, 20F)
                        .texOffs(304, 508).addBox(-15F, -5F, -8F, 30F, 2F, 16F)
                        .texOffs(454, 266).addBox(-10.5F, -7F, -10F, 21F, 2F, 20F)
                        .texOffs(396, 508).addBox(-12.5F, -7F, -8F, 25F, 2F, 16F)
                        .texOffs(516, 198).addBox(-9F, -10F, -10F, 18F, 3F, 20F)
                        .texOffs(400, 452).addBox(-11F, -10F, -8F, 22F, 3F, 16F)
                        .texOffs(536, 266).addBox(-7.5F, -12F, -10F, 15F, 2F, 20F)
                        .texOffs(478, 508).addBox(-9.5F, -12F, -8F, 19F, 2F, 16F)
                        .texOffs(606, 266).addBox(-6F, -14F, -10F, 12F, 2F, 20F)
                        .texOffs(548, 508).addBox(-8F, -14F, -8F, 16F, 2F, 16F)
                        .texOffs(476, 452).addBox(-8.5F, -3F, -7F, 17F, 3F, 16F)
                        .texOffs(670, 266).addBox(-15.5F, -3F, -9.5F, 4F, 3F, 19F)
                        .texOffs(612, 508).addBox(-15.5F, -1F, -8.5F, 2F, 1F, 17F)
                        .texOffs(772, 373).addBox(-11.5F, -3F, -9.5F, 4F, 1F, 19F)
                        .texOffs(716, 266).addBox(11.5F, -3F, -9.5F, 4F, 3F, 19F)
                        .texOffs(650, 508).addBox(13.5F, -1F, -8.5F, 2F, 1F, 17F)
                        .texOffs(818, 373).addBox(7.5F, -3F, -9.5F, 4F, 1F, 19F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_cowl_round2",
                CubeListBuilder.create()
                        .texOffs(678, 850).addBox(-8F, -8F, -12F, 16F, 8F, 1F)
                        .texOffs(700, 912).addBox(-7F, -10F, -12F, 14F, 2F, 1F)
                        .texOffs(328, 919).addBox(-5F, -11F, -12F, 10F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_cowl_round2_0",
                CubeListBuilder.create()
                        .texOffs(580, 784).addBox(-4F, -3F, -4.5F, 5F, 3F, 9F)
                        .texOffs(574, 830).addBox(-5F, -6F, -3.5F, 4F, 3F, 7F)
                        .texOffs(942, 876).addBox(-5.5F, -8F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(-8.5F, -11F, 0F));
        root.addOrReplaceChild("limb_cowl_round2_1",
                CubeListBuilder.create()
                        .texOffs(608, 784).addBox(-1F, -3F, -4.5F, 5F, 3F, 9F)
                        .texOffs(596, 830).addBox(1F, -6F, -3.5F, 4F, 3F, 7F)
                        .texOffs(956, 876).addBox(3.5F, -8F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(8.5F, -11F, 0F));
        root.addOrReplaceChild("grown_cask_long2",
                CubeListBuilder.create()
                        .texOffs(308, 98).addBox(-4F, -16F, -5F, 8F, 16F, 10F)
                        .texOffs(944, 149).addBox(-5F, -16F, -4F, 10F, 16F, 8F)
                        .texOffs(526, 124).addBox(-5F, -14F, -6F, 10F, 13F, 12F)
                        .texOffs(592, 198).addBox(-6F, -14F, -5F, 12F, 13F, 10F)
                        .texOffs(636, 198).addBox(-5F, -15F, -6F, 10F, 11F, 12F)
                        .texOffs(542, 452).addBox(-7F, -15F, -4F, 14F, 11F, 8F)
                        .texOffs(606, 674).addBox(-5.5F, -4F, -6.5F, 11F, 2F, 13F)
                        .texOffs(342, 808).addBox(-7.5F, -4F, -4.5F, 15F, 2F, 9F)
                        .texOffs(654, 674).addBox(-5.5F, -14F, -6.5F, 11F, 2F, 13F)
                        .texOffs(390, 808).addBox(-7.5F, -14F, -4.5F, 15F, 2F, 9F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_cask_long2",
                CubeListBuilder.create()
                        .texOffs(438, 808).addBox(-3F, -10F, -8.9F, 6F, 10F, 1F)
                        .texOffs(350, 919).addBox(-2F, -11F, -8.9F, 4F, 1F, 1F)
                        .texOffs(360, 919).addBox(-1F, -12F, -8.9F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_cask_long2_0",
                CubeListBuilder.create()
                        .texOffs(970, 876).addBox(-0.5F, -3F, -2F, 5F, 3F, 4F)
                        .texOffs(712, 850).addBox(3.5F, -2F, -1.5F, 3F, 6F, 3F)
                        .texOffs(912, 890).addBox(2.5F, 3F, -2F, 5F, 2F, 4F)
                        .texOffs(572, 907).addBox(2F, -5F, -1F, 1F, 2F, 2F)
                        .texOffs(578, 907).addBox(0F, -7F, -1F, 5F, 2F, 2F),
                PartPose.offset(7F, -7F, 0F));
        root.addOrReplaceChild("grown_cask_long1",
                CubeListBuilder.create()
                        .texOffs(344, 98).addBox(-5F, -14F, -6F, 10F, 14F, 12F)
                        .texOffs(980, 149).addBox(-6F, -14F, -5F, 12F, 14F, 10F)
                        .texOffs(570, 124).addBox(-5F, -12F, -7F, 10F, 11F, 14F)
                        .texOffs(274, 331).addBox(-7F, -12F, -5F, 14F, 11F, 10F)
                        .texOffs(680, 198).addBox(-6F, -12F, -7F, 12F, 9F, 14F)
                        .texOffs(586, 452).addBox(-8F, -12F, -5F, 16F, 9F, 10F)
                        .texOffs(462, 561).addBox(-6.5F, -4F, -7.5F, 13F, 2F, 15F)
                        .texOffs(612, 746).addBox(-8.5F, -4F, -5.5F, 17F, 2F, 11F)
                        .texOffs(518, 561).addBox(-6.5F, -12F, -7.5F, 13F, 2F, 15F)
                        .texOffs(668, 746).addBox(-8.5F, -12F, -5.5F, 17F, 2F, 11F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_cask_long1",
                CubeListBuilder.create()
                        .texOffs(618, 830).addBox(-4F, -9F, -9.9F, 8F, 9F, 1F)
                        .texOffs(366, 919).addBox(-3F, -10F, -9.9F, 6F, 1F, 1F)
                        .texOffs(380, 919).addBox(-2F, -11F, -9.9F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_cask_long1_0",
                CubeListBuilder.create()
                        .texOffs(988, 876).addBox(-0.5F, -3F, -2F, 5F, 3F, 4F)
                        .texOffs(724, 850).addBox(3.5F, -2F, -1.5F, 3F, 6F, 3F)
                        .texOffs(930, 890).addBox(2.5F, 3F, -2F, 5F, 2F, 4F)
                        .texOffs(592, 907).addBox(2F, -5F, -1F, 1F, 2F, 2F)
                        .texOffs(598, 907).addBox(0F, -7F, -1F, 5F, 2F, 2F),
                PartPose.offset(8F, -6F, 0F));
        root.addOrReplaceChild("grown_cask_plain",
                CubeListBuilder.create()
                        .texOffs(868, 40).addBox(-6F, -11F, -8.5F, 12F, 11F, 17F)
                        .texOffs(0, 174).addBox(-8F, -11F, -6.5F, 16F, 11F, 13F)
                        .texOffs(618, 124).addBox(-7F, -9F, -8.5F, 14F, 8F, 17F)
                        .texOffs(322, 331).addBox(-9F, -9F, -6.5F, 18F, 8F, 13F)
                        .texOffs(732, 198).addBox(-8F, -9F, -8.5F, 16F, 6F, 17F)
                        .texOffs(638, 452).addBox(-10F, -9F, -6.5F, 20F, 6F, 13F)
                        .texOffs(864, 373).addBox(-8.5F, -4F, -9F, 17F, 2F, 18F)
                        .texOffs(212, 627).addBox(-10.5F, -4F, -7F, 21F, 2F, 14F)
                        .texOffs(934, 373).addBox(-8.5F, -9F, -9F, 17F, 2F, 18F)
                        .texOffs(282, 627).addBox(-10.5F, -9F, -7F, 21F, 2F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_cask_plain",
                CubeListBuilder.create()
                        .texOffs(948, 890).addBox(-6F, -5F, -11.4F, 12F, 5F, 1F)
                        .texOffs(730, 912).addBox(-5F, -7F, -11.4F, 10F, 2F, 1F)
                        .texOffs(390, 919).addBox(-3F, -8F, -11.4F, 6F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_cask_plain_0",
                CubeListBuilder.create()
                        .texOffs(1006, 876).addBox(-0.5F, -3F, -2F, 5F, 3F, 4F)
                        .texOffs(736, 850).addBox(3.5F, -2F, -1.5F, 3F, 6F, 3F)
                        .texOffs(974, 890).addBox(2.5F, 3F, -2F, 5F, 2F, 4F)
                        .texOffs(612, 907).addBox(2F, -5F, -1F, 1F, 2F, 2F)
                        .texOffs(618, 907).addBox(0F, -7F, -1F, 5F, 2F, 2F),
                PartPose.offset(10F, -5F, 0F));
        root.addOrReplaceChild("grown_cask_round1",
                CubeListBuilder.create()
                        .texOffs(572, 0).addBox(-7F, -13F, -9.5F, 14F, 13F, 19F)
                        .texOffs(926, 40).addBox(-9F, -13F, -7.5F, 18F, 13F, 15F)
                        .texOffs(352, 40).addBox(-8F, -11F, -9.5F, 16F, 10F, 19F)
                        .texOffs(680, 124).addBox(-10F, -11F, -7.5F, 20F, 10F, 15F)
                        .texOffs(292, 70).addBox(-9F, -11F, -9.5F, 18F, 8F, 19F)
                        .texOffs(798, 198).addBox(-11F, -11F, -7.5F, 22F, 8F, 15F)
                        .texOffs(762, 266).addBox(-9.5F, -4F, -10F, 19F, 2F, 20F)
                        .texOffs(688, 508).addBox(-11.5F, -4F, -8F, 23F, 2F, 16F)
                        .texOffs(840, 266).addBox(-9.5F, -11F, -10F, 19F, 2F, 20F)
                        .texOffs(766, 508).addBox(-11.5F, -11F, -8F, 23F, 2F, 16F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_cask_round1",
                CubeListBuilder.create()
                        .texOffs(194, 868).addBox(-7F, -7F, -12.4F, 14F, 7F, 1F)
                        .texOffs(752, 912).addBox(-6F, -9F, -12.4F, 12F, 2F, 1F)
                        .texOffs(404, 919).addBox(-4F, -10F, -12.4F, 8F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_cask_round1_0",
                CubeListBuilder.create()
                        .texOffs(0, 883).addBox(-0.5F, -3F, -2F, 5F, 3F, 4F)
                        .texOffs(748, 850).addBox(2F, -2F, -1.5F, 3F, 6F, 3F)
                        .texOffs(992, 890).addBox(1.5F, 3F, -2F, 4F, 2F, 4F)
                        .texOffs(632, 907).addBox(2F, -5F, -1F, 1F, 2F, 2F)
                        .texOffs(638, 907).addBox(0F, -7F, -1F, 5F, 2F, 2F),
                PartPose.offset(11F, -6F, 0F));
        root.addOrReplaceChild("grown_cask_round2",
                CubeListBuilder.create()
                        .texOffs(352, 0).addBox(-7F, -15F, -10F, 14F, 15F, 20F)
                        .texOffs(796, 0).addBox(-9F, -15F, -8F, 18F, 15F, 16F)
                        .texOffs(638, 0).addBox(-8F, -13F, -10F, 16F, 12F, 20F)
                        .texOffs(0, 70).addBox(-10F, -13F, -8F, 20F, 12F, 16F)
                        .texOffs(922, 0).addBox(-9F, -13F, -10F, 18F, 10F, 20F)
                        .texOffs(388, 98).addBox(-11F, -13F, -8F, 22F, 10F, 16F)
                        .texOffs(872, 198).addBox(-9.5F, -4F, -10.5F, 19F, 2F, 21F)
                        .texOffs(704, 452).addBox(-11.5F, -4F, -8.5F, 23F, 2F, 17F)
                        .texOffs(0, 221).addBox(-9.5F, -13F, -10.5F, 19F, 2F, 21F)
                        .texOffs(784, 452).addBox(-11.5F, -13F, -8.5F, 23F, 2F, 17F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_cask_round2",
                CubeListBuilder.create()
                        .texOffs(636, 830).addBox(-8F, -9F, -12.9F, 16F, 9F, 1F)
                        .texOffs(778, 912).addBox(-7F, -11F, -12.9F, 14F, 2F, 1F)
                        .texOffs(422, 919).addBox(-5F, -12F, -12.9F, 10F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_cask_round2_0",
                CubeListBuilder.create()
                        .texOffs(18, 883).addBox(-0.5F, -3F, -2F, 5F, 3F, 4F)
                        .texOffs(760, 850).addBox(2F, -2F, -1.5F, 3F, 6F, 3F)
                        .texOffs(1008, 890).addBox(1.5F, 3F, -2F, 4F, 2F, 4F)
                        .texOffs(652, 907).addBox(2F, -5F, -1F, 1F, 2F, 2F)
                        .texOffs(658, 907).addBox(0F, -7F, -1F, 5F, 2F, 2F),
                PartPose.offset(11F, -7F, 0F));
        root.addOrReplaceChild("grown_flicker_long2",
                CubeListBuilder.create()
                        .texOffs(998, 0).addBox(-2F, -16F, -4F, 4F, 16F, 8F)
                        .texOffs(0, 393).addBox(-4F, -16F, -2F, 8F, 16F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_flicker_long2",
                CubeListBuilder.create()
                        .texOffs(452, 808).addBox(-3F, -10F, -8F, 6F, 10F, 1F)
                        .texOffs(444, 919).addBox(-2F, -11F, -8F, 4F, 1F, 1F)
                        .texOffs(454, 919).addBox(-1F, -12F, -8F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_flicker_long2_0",
                CubeListBuilder.create()
                        .texOffs(702, 674).addBox(-5.5F, -5F, -5F, 11F, 5F, 10F)
                        .texOffs(724, 746).addBox(-6.5F, -5F, -4F, 13F, 5F, 8F)
                        .texOffs(224, 868).addBox(6.5F, -5F, -3F, 2F, 2F, 6F),
                PartPose.offset(5F, 0F, 0F));
        root.addOrReplaceChild("limb_flicker_long2_1",
                CubeListBuilder.create()
                        .texOffs(584, 718).addBox(-5.5F, -4F, -5F, 11F, 4F, 10F)
                        .texOffs(636, 784).addBox(-6.5F, -4F, -4F, 13F, 4F, 8F)
                        .texOffs(240, 868).addBox(-8.5F, -4F, -3F, 2F, 2F, 6F),
                PartPose.offset(-5F, -6F, 0F));
        root.addOrReplaceChild("limb_flicker_long2_2",
                CubeListBuilder.create()
                        .texOffs(744, 674).addBox(-4F, -5F, -5F, 8F, 5F, 10F)
                        .texOffs(766, 746).addBox(-5F, -5F, -4F, 10F, 5F, 8F)
                        .texOffs(256, 868).addBox(5F, -5F, -3F, 2F, 2F, 6F),
                PartPose.offset(5F, -11F, 0F));
        root.addOrReplaceChild("grown_flicker_long1",
                CubeListBuilder.create()
                        .texOffs(1000, 244).addBox(-2F, -14F, -4F, 4F, 14F, 8F)
                        .texOffs(844, 508).addBox(-4F, -14F, -2F, 8F, 14F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_flicker_long1",
                CubeListBuilder.create()
                        .texOffs(670, 830).addBox(-3F, -9F, -9F, 6F, 9F, 1F)
                        .texOffs(460, 919).addBox(-2F, -10F, -9F, 4F, 1F, 1F)
                        .texOffs(470, 919).addBox(-1F, -11F, -9F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_flicker_long1_0",
                CubeListBuilder.create()
                        .texOffs(352, 627).addBox(-6.5F, -4F, -6F, 13F, 4F, 12F)
                        .texOffs(626, 718).addBox(-7.5F, -4F, -5F, 15F, 4F, 10F)
                        .texOffs(684, 830).addBox(7.5F, -4F, -4F, 2F, 2F, 8F),
                PartPose.offset(5F, 0F, 0F));
        root.addOrReplaceChild("limb_flicker_long1_1",
                CubeListBuilder.create()
                        .texOffs(402, 627).addBox(-6.5F, -4F, -6F, 13F, 4F, 12F)
                        .texOffs(676, 718).addBox(-7.5F, -4F, -5F, 15F, 4F, 10F)
                        .texOffs(704, 830).addBox(-9.5F, -4F, -4F, 2F, 2F, 8F),
                PartPose.offset(-5F, -5F, 0F));
        root.addOrReplaceChild("limb_flicker_long1_2",
                CubeListBuilder.create()
                        .texOffs(452, 627).addBox(-5F, -4F, -6F, 10F, 4F, 12F)
                        .texOffs(726, 718).addBox(-6F, -4F, -5F, 12F, 4F, 10F)
                        .texOffs(724, 830).addBox(6F, -4F, -4F, 2F, 2F, 8F),
                PartPose.offset(5F, -10F, 0F));
        root.addOrReplaceChild("grown_flicker_plain",
                CubeListBuilder.create()
                        .texOffs(990, 413).addBox(-2F, -11F, -4F, 4F, 11F, 8F)
                        .texOffs(780, 674).addBox(-4F, -11F, -2F, 8F, 11F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_flicker_plain",
                CubeListBuilder.create()
                        .texOffs(36, 883).addBox(-4F, -6F, -10.5F, 8F, 6F, 1F)
                        .texOffs(476, 919).addBox(-3F, -7F, -10.5F, 6F, 1F, 1F)
                        .texOffs(490, 919).addBox(-2F, -8F, -10.5F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_flicker_plain_0",
                CubeListBuilder.create()
                        .texOffs(868, 508).addBox(-8.5F, -3F, -7.5F, 17F, 3F, 15F)
                        .texOffs(496, 627).addBox(-9.5F, -3F, -6.5F, 19F, 3F, 13F)
                        .texOffs(802, 746).addBox(9.5F, -3F, -5.5F, 2F, 2F, 11F),
                PartPose.offset(5F, 0F, 0F));
        root.addOrReplaceChild("limb_flicker_plain_1",
                CubeListBuilder.create()
                        .texOffs(932, 508).addBox(-8.5F, -3F, -7.5F, 17F, 3F, 15F)
                        .texOffs(560, 627).addBox(-9.5F, -3F, -6.5F, 19F, 3F, 13F)
                        .texOffs(828, 746).addBox(-11.5F, -3F, -5.5F, 2F, 2F, 11F),
                PartPose.offset(-5F, -4F, 0F));
        root.addOrReplaceChild("limb_flicker_plain_2",
                CubeListBuilder.create()
                        .texOffs(0, 526).addBox(-7F, -3F, -7.5F, 14F, 3F, 15F)
                        .texOffs(624, 627).addBox(-8F, -3F, -6.5F, 16F, 3F, 13F)
                        .texOffs(854, 746).addBox(8F, -3F, -5.5F, 2F, 2F, 11F),
                PartPose.offset(5F, -8F, 0F));
        root.addOrReplaceChild("grown_flicker_round1",
                CubeListBuilder.create()
                        .texOffs(990, 266).addBox(-2F, -13F, -4F, 4F, 13F, 8F)
                        .texOffs(996, 508).addBox(-4F, -13F, -2F, 8F, 13F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_flicker_round1",
                CubeListBuilder.create()
                        .texOffs(272, 868).addBox(-5F, -7F, -11.5F, 10F, 7F, 1F)
                        .texOffs(808, 912).addBox(-4F, -9F, -11.5F, 8F, 2F, 1F)
                        .texOffs(500, 919).addBox(-2F, -10F, -11.5F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_flicker_round1_0",
                CubeListBuilder.create()
                        .texOffs(384, 331).addBox(-9F, -4F, -8.5F, 18F, 4F, 17F)
                        .texOffs(864, 452).addBox(-10F, -4F, -7.5F, 20F, 4F, 15F)
                        .texOffs(804, 674).addBox(10F, -4F, -6.5F, 2F, 2F, 13F),
                PartPose.offset(5F, 0F, 0F));
        root.addOrReplaceChild("limb_flicker_round1_1",
                CubeListBuilder.create()
                        .texOffs(24, 393).addBox(-9F, -3F, -8.5F, 18F, 3F, 17F)
                        .texOffs(58, 526).addBox(-10F, -3F, -7.5F, 20F, 3F, 15F)
                        .texOffs(834, 674).addBox(-12F, -3F, -6.5F, 2F, 2F, 13F),
                PartPose.offset(-5F, -5F, 0F));
        root.addOrReplaceChild("limb_flicker_round1_2",
                CubeListBuilder.create()
                        .texOffs(454, 331).addBox(-7.5F, -4F, -8.5F, 15F, 4F, 17F)
                        .texOffs(934, 452).addBox(-8.5F, -4F, -7.5F, 17F, 4F, 15F)
                        .texOffs(864, 674).addBox(8.5F, -4F, -6.5F, 2F, 2F, 13F),
                PartPose.offset(5F, -9F, 0F));
        root.addOrReplaceChild("grown_flicker_round2",
                CubeListBuilder.create()
                        .texOffs(982, 174).addBox(-2F, -15F, -4F, 4F, 15F, 8F)
                        .texOffs(998, 452).addBox(-4F, -15F, -2F, 8F, 15F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_flicker_round2",
                CubeListBuilder.create()
                        .texOffs(744, 830).addBox(-6F, -9F, -12F, 12F, 9F, 1F)
                        .texOffs(826, 912).addBox(-5F, -11F, -12F, 10F, 2F, 1F)
                        .texOffs(510, 919).addBox(-3F, -12F, -12F, 6F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_flicker_round2_0",
                CubeListBuilder.create()
                        .texOffs(918, 266).addBox(-9F, -4F, -9F, 18F, 4F, 18F)
                        .texOffs(94, 393).addBox(-10F, -4F, -8F, 20F, 4F, 16F)
                        .texOffs(682, 627).addBox(10F, -4F, -7F, 2F, 2F, 14F),
                PartPose.offset(5F, 0F, 0F));
        root.addOrReplaceChild("limb_flicker_round2_1",
                CubeListBuilder.create()
                        .texOffs(0, 288).addBox(-9F, -4F, -9F, 18F, 4F, 18F)
                        .texOffs(166, 393).addBox(-10F, -4F, -8F, 20F, 4F, 16F)
                        .texOffs(714, 627).addBox(-12F, -4F, -7F, 2F, 2F, 14F),
                PartPose.offset(-5F, -5F, 0F));
        root.addOrReplaceChild("limb_flicker_round2_2",
                CubeListBuilder.create()
                        .texOffs(952, 198).addBox(-7.5F, -5F, -9F, 15F, 5F, 18F)
                        .texOffs(518, 331).addBox(-8.5F, -5F, -8F, 17F, 5F, 16F)
                        .texOffs(746, 627).addBox(8.5F, -5F, -7F, 2F, 2F, 14F),
                PartPose.offset(5F, -10F, 0F));
        root.addOrReplaceChild("grown_geyser_long2",
                CubeListBuilder.create()
                        .texOffs(894, 674).addBox(-8F, -1F, -7F, 16F, 1F, 14F)
                        .texOffs(466, 808).addBox(-10F, -1F, -5F, 20F, 1F, 10F)
                        .texOffs(584, 331).addBox(-5F, -16F, -6F, 10F, 9F, 12F)
                        .texOffs(574, 561).addBox(-7F, -16F, -4F, 14F, 9F, 8F)
                        .texOffs(618, 561).addBox(-6F, -13F, -6F, 12F, 5F, 12F)
                        .texOffs(880, 746).addBox(-8F, -13F, -4F, 16F, 5F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_geyser_long2",
                CubeListBuilder.create()
                        .texOffs(0, 896).addBox(-3F, -12F, -8F, 6F, 5F, 1F)
                        .texOffs(524, 919).addBox(-2F, -13F, -8F, 4F, 1F, 1F)
                        .texOffs(534, 919).addBox(-1F, -14F, -8F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_geyser_long2_0",
                CubeListBuilder.create()
                        .texOffs(770, 830).addBox(-4.5F, -2F, -4.5F, 9F, 1F, 9F)
                        .texOffs(806, 830).addBox(-0.5F, -3F, -4.5F, 5F, 1F, 9F)
                        .texOffs(834, 830).addBox(-4.5F, -4F, -4.5F, 9F, 1F, 9F)
                        .texOffs(870, 830).addBox(-4.5F, -5F, -4.5F, 5F, 1F, 9F)
                        .texOffs(898, 830).addBox(-4.5F, -6F, -4.5F, 9F, 1F, 9F)
                        .texOffs(934, 830).addBox(-0.5F, -7F, -4.5F, 5F, 1F, 9F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_geyser_long2_1",
                CubeListBuilder.create()
                        .texOffs(294, 868).addBox(-2.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(680, 902).addBox(-9F, -6F, -1.5F, 9F, 2F, 3F)
                        .texOffs(14, 896).addBox(-9F, -5F, -1F, 2F, 4F, 2F)
                        .texOffs(848, 912).addBox(-8.5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-7F, -11F, 0F));
        root.addOrReplaceChild("limb_geyser_long2_2",
                CubeListBuilder.create()
                        .texOffs(306, 868).addBox(-0.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(704, 902).addBox(0F, -6F, -1.5F, 9F, 2F, 3F)
                        .texOffs(22, 896).addBox(7F, -5F, -1F, 2F, 4F, 2F)
                        .texOffs(852, 912).addBox(7.5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(7F, -11F, 0F));
        root.addOrReplaceChild("grown_geyser_long1",
                CubeListBuilder.create()
                        .texOffs(954, 674).addBox(-8F, -1F, -7F, 16F, 1F, 14F)
                        .texOffs(526, 808).addBox(-10F, -1F, -5F, 20F, 1F, 10F)
                        .texOffs(80, 221).addBox(-5F, -14F, -7F, 10F, 9F, 14F)
                        .texOffs(0, 471).addBox(-7F, -14F, -5F, 14F, 9F, 10F)
                        .texOffs(48, 471).addBox(-6F, -11F, -7F, 12F, 5F, 14F)
                        .texOffs(0, 689).addBox(-8F, -11F, -5F, 16F, 5F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_geyser_long1",
                CubeListBuilder.create()
                        .texOffs(30, 896).addBox(-4F, -10F, -9F, 8F, 5F, 1F)
                        .texOffs(540, 919).addBox(-3F, -11F, -9F, 6F, 1F, 1F)
                        .texOffs(554, 919).addBox(-2F, -12F, -9F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_geyser_long1_0",
                CubeListBuilder.create()
                        .texOffs(962, 830).addBox(-4.5F, -2F, -4.5F, 9F, 1F, 9F)
                        .texOffs(0, 840).addBox(-0.5F, -3F, -4.5F, 5F, 1F, 9F)
                        .texOffs(28, 840).addBox(-4.5F, -4F, -4.5F, 9F, 1F, 9F)
                        .texOffs(64, 840).addBox(-4.5F, -5F, -4.5F, 5F, 1F, 9F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_geyser_long1_1",
                CubeListBuilder.create()
                        .texOffs(318, 868).addBox(-2.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(728, 902).addBox(-9F, -6F, -1.5F, 9F, 2F, 3F)
                        .texOffs(48, 896).addBox(-9F, -5F, -1F, 2F, 4F, 2F)
                        .texOffs(856, 912).addBox(-8.5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-7F, -9F, 0F));
        root.addOrReplaceChild("limb_geyser_long1_2",
                CubeListBuilder.create()
                        .texOffs(330, 868).addBox(-0.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(752, 902).addBox(0F, -6F, -1.5F, 9F, 2F, 3F)
                        .texOffs(56, 896).addBox(7F, -5F, -1F, 2F, 4F, 2F)
                        .texOffs(860, 912).addBox(7.5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(7F, -9F, 0F));
        root.addOrReplaceChild("grown_geyser_plain",
                CubeListBuilder.create()
                        .texOffs(52, 689).addBox(-8F, -1F, -7F, 16F, 1F, 14F)
                        .texOffs(586, 808).addBox(-10F, -1F, -5F, 20F, 1F, 10F)
                        .texOffs(58, 174).addBox(-6F, -11F, -8.5F, 12F, 7F, 17F)
                        .texOffs(238, 393).addBox(-8F, -11F, -6.5F, 16F, 7F, 13F)
                        .texOffs(296, 393).addBox(-7F, -8F, -8.5F, 14F, 3F, 17F)
                        .texOffs(778, 627).addBox(-9F, -8F, -6.5F, 18F, 3F, 13F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_geyser_plain",
                CubeListBuilder.create()
                        .texOffs(864, 912).addBox(-6F, -6F, -10.5F, 12F, 2F, 1F)
                        .texOffs(890, 912).addBox(-5F, -8F, -10.5F, 10F, 2F, 1F)
                        .texOffs(564, 919).addBox(-3F, -9F, -10.5F, 6F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_geyser_plain_0",
                CubeListBuilder.create()
                        .texOffs(92, 840).addBox(-4.5F, -2F, -4.5F, 9F, 1F, 9F)
                        .texOffs(128, 840).addBox(-0.5F, -3F, -4.5F, 5F, 1F, 9F)
                        .texOffs(156, 840).addBox(-4.5F, -4F, -4.5F, 9F, 1F, 9F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_geyser_plain_1",
                CubeListBuilder.create()
                        .texOffs(342, 868).addBox(-2.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(776, 902).addBox(-8F, -6F, -1.5F, 8F, 2F, 3F)
                        .texOffs(64, 896).addBox(-8F, -5F, -1F, 2F, 4F, 2F)
                        .texOffs(912, 912).addBox(-7.5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-8F, -6F, 0F));
        root.addOrReplaceChild("limb_geyser_plain_2",
                CubeListBuilder.create()
                        .texOffs(354, 868).addBox(-0.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(798, 902).addBox(0F, -6F, -1.5F, 8F, 2F, 3F)
                        .texOffs(72, 896).addBox(6F, -5F, -1F, 2F, 4F, 2F)
                        .texOffs(916, 912).addBox(6.5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(8F, -6F, 0F));
        root.addOrReplaceChild("grown_geyser_round1",
                CubeListBuilder.create()
                        .texOffs(112, 689).addBox(-8F, -1F, -7F, 16F, 1F, 14F)
                        .texOffs(646, 808).addBox(-10F, -1F, -5F, 20F, 1F, 10F)
                        .texOffs(366, 70).addBox(-7.5F, -13F, -9.5F, 15F, 8F, 19F)
                        .texOffs(128, 221).addBox(-9.5F, -13F, -7.5F, 19F, 8F, 15F)
                        .texOffs(196, 221).addBox(-8.5F, -10F, -9.5F, 17F, 4F, 19F)
                        .texOffs(100, 471).addBox(-10.5F, -10F, -7.5F, 21F, 4F, 15F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_geyser_round1",
                CubeListBuilder.create()
                        .texOffs(672, 907).addBox(-8F, -8F, -11.5F, 16F, 3F, 1F)
                        .texOffs(920, 912).addBox(-7F, -10F, -11.5F, 14F, 2F, 1F)
                        .texOffs(578, 919).addBox(-5F, -11F, -11.5F, 10F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_geyser_round1_0",
                CubeListBuilder.create()
                        .texOffs(192, 840).addBox(-4.5F, -2F, -4.5F, 9F, 1F, 9F)
                        .texOffs(228, 840).addBox(-0.5F, -3F, -4.5F, 5F, 1F, 9F)
                        .texOffs(256, 840).addBox(-4.5F, -4F, -4.5F, 9F, 1F, 9F)
                        .texOffs(292, 840).addBox(-4.5F, -5F, -4.5F, 5F, 1F, 9F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_geyser_round1_1",
                CubeListBuilder.create()
                        .texOffs(366, 868).addBox(-2.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(820, 902).addBox(-6.75F, -6F, -1.5F, 7F, 2F, 3F)
                        .texOffs(80, 896).addBox(-6.5F, -5F, -1F, 2F, 4F, 2F)
                        .texOffs(950, 912).addBox(-6F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-9.5F, -8F, 0F));
        root.addOrReplaceChild("limb_geyser_round1_2",
                CubeListBuilder.create()
                        .texOffs(378, 868).addBox(-0.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(840, 902).addBox(-0.25F, -6F, -1.5F, 7F, 2F, 3F)
                        .texOffs(88, 896).addBox(4.5F, -5F, -1F, 2F, 4F, 2F)
                        .texOffs(954, 912).addBox(5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(9.5F, -8F, 0F));
        root.addOrReplaceChild("grown_geyser_round2",
                CubeListBuilder.create()
                        .texOffs(172, 689).addBox(-8F, -1F, -7F, 16F, 1F, 14F)
                        .texOffs(706, 808).addBox(-10F, -1F, -5F, 20F, 1F, 10F)
                        .texOffs(422, 40).addBox(-7.5F, -15F, -10F, 15F, 9F, 20F)
                        .texOffs(750, 124).addBox(-9.5F, -15F, -8F, 19F, 9F, 16F)
                        .texOffs(820, 124).addBox(-8.5F, -12F, -10F, 17F, 5F, 20F)
                        .texOffs(628, 331).addBox(-10.5F, -12F, -8F, 21F, 5F, 16F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_geyser_round2",
                CubeListBuilder.create()
                        .texOffs(860, 902).addBox(-9F, -10F, -12F, 18F, 4F, 1F)
                        .texOffs(958, 912).addBox(-8F, -12F, -12F, 16F, 2F, 1F)
                        .texOffs(600, 919).addBox(-6F, -13F, -12F, 12F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_geyser_round2_0",
                CubeListBuilder.create()
                        .texOffs(320, 840).addBox(-4.5F, -2F, -4.5F, 9F, 1F, 9F)
                        .texOffs(356, 840).addBox(-0.5F, -3F, -4.5F, 5F, 1F, 9F)
                        .texOffs(384, 840).addBox(-4.5F, -4F, -4.5F, 9F, 1F, 9F)
                        .texOffs(420, 840).addBox(-4.5F, -5F, -4.5F, 5F, 1F, 9F)
                        .texOffs(448, 840).addBox(-4.5F, -6F, -4.5F, 9F, 1F, 9F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_geyser_round2_1",
                CubeListBuilder.create()
                        .texOffs(390, 868).addBox(-2.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(898, 902).addBox(-6.75F, -6F, -1.5F, 7F, 2F, 3F)
                        .texOffs(96, 896).addBox(-6.5F, -5F, -1F, 2F, 4F, 2F)
                        .texOffs(992, 912).addBox(-6F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-9.5F, -10F, 0F));
        root.addOrReplaceChild("limb_geyser_round2_2",
                CubeListBuilder.create()
                        .texOffs(402, 868).addBox(-0.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(918, 902).addBox(-0.25F, -6F, -1.5F, 7F, 2F, 3F)
                        .texOffs(104, 896).addBox(4.5F, -5F, -1F, 2F, 4F, 2F)
                        .texOffs(996, 912).addBox(5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(9.5F, -10F, 0F));
        root.addOrReplaceChild("grown_lighthouse_long2",
                CubeListBuilder.create()
                        .texOffs(770, 718).addBox(-8F, -2F, -6F, 16F, 2F, 12F)
                        .texOffs(484, 840).addBox(-10F, -2F, -4F, 20F, 2F, 8F)
                        .texOffs(678, 784).addBox(-6.5F, -4F, -5F, 13F, 2F, 10F)
                        .texOffs(414, 868).addBox(-8.5F, -4F, -3F, 17F, 2F, 6F)
                        .texOffs(724, 784).addBox(-5.5F, -6F, -5F, 11F, 2F, 10F)
                        .texOffs(460, 868).addBox(-7.5F, -6F, -3F, 15F, 2F, 6F)
                        .texOffs(928, 746).addBox(-5F, -9F, -5F, 10F, 3F, 10F)
                        .texOffs(772, 850).addBox(-7F, -9F, -3F, 14F, 3F, 6F)
                        .texOffs(766, 784).addBox(-4F, -11F, -5F, 8F, 2F, 10F)
                        .texOffs(502, 868).addBox(-6F, -11F, -3F, 12F, 2F, 6F)
                        .texOffs(840, 627).addBox(-13.5F, -13F, -7F, 27F, 2F, 14F)
                        .texOffs(802, 784).addBox(-15.5F, -13F, -5F, 31F, 2F, 10F)
                        .texOffs(968, 746).addBox(-5.5F, -16F, -5F, 11F, 3F, 10F)
                        .texOffs(812, 850).addBox(-7.5F, -16F, -3F, 15F, 3F, 6F)
                        .texOffs(538, 868).addBox(-15.5F, -19F, -1F, 2F, 6F, 2F)
                        .texOffs(546, 868).addBox(13.5F, -19F, -1F, 2F, 6F, 2F)
                        .texOffs(112, 896).addBox(-11.5F, -17F, -1F, 1F, 4F, 2F)
                        .texOffs(118, 896).addBox(10.5F, -17F, -1F, 1F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_lighthouse_long2",
                CubeListBuilder.create()
                        .texOffs(854, 850).addBox(-3F, -8F, -8F, 6F, 8F, 1F)
                        .texOffs(626, 919).addBox(-2F, -9F, -8F, 4F, 1F, 1F)
                        .texOffs(636, 919).addBox(-1F, -10F, -8F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("grown_lighthouse_long1",
                CubeListBuilder.create()
                        .texOffs(922, 627).addBox(-8.5F, -2F, -7F, 17F, 2F, 14F)
                        .texOffs(884, 784).addBox(-10.5F, -2F, -5F, 21F, 2F, 10F)
                        .texOffs(826, 718).addBox(-7F, -4F, -6F, 14F, 2F, 12F)
                        .texOffs(540, 840).addBox(-9F, -4F, -4F, 18F, 2F, 8F)
                        .texOffs(232, 689).addBox(-5.5F, -7F, -6F, 11F, 3F, 12F)
                        .texOffs(766, 808).addBox(-7.5F, -7F, -4F, 15F, 3F, 8F)
                        .texOffs(878, 718).addBox(-4F, -9F, -6F, 8F, 2F, 12F)
                        .texOffs(592, 840).addBox(-6F, -9F, -4F, 12F, 2F, 8F)
                        .texOffs(128, 526).addBox(-13.5F, -11F, -8F, 27F, 2F, 16F)
                        .texOffs(918, 718).addBox(-15.5F, -11F, -6F, 31F, 2F, 12F)
                        .texOffs(278, 689).addBox(-5.5F, -14F, -6F, 11F, 3F, 12F)
                        .texOffs(812, 808).addBox(-7.5F, -14F, -4F, 15F, 3F, 8F)
                        .texOffs(554, 868).addBox(-15.5F, -17F, -1F, 2F, 6F, 2F)
                        .texOffs(562, 868).addBox(13.5F, -17F, -1F, 2F, 6F, 2F)
                        .texOffs(124, 896).addBox(-11.5F, -15F, -1F, 1F, 4F, 2F)
                        .texOffs(130, 896).addBox(10.5F, -15F, -1F, 1F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_lighthouse_long1",
                CubeListBuilder.create()
                        .texOffs(54, 883).addBox(-3F, -6F, -9F, 6F, 6F, 1F)
                        .texOffs(642, 919).addBox(-2F, -7F, -9F, 4F, 1F, 1F)
                        .texOffs(652, 919).addBox(-1F, -8F, -9F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("grown_lighthouse_plain",
                CubeListBuilder.create()
                        .texOffs(172, 471).addBox(-9.5F, -2F, -8.5F, 19F, 2F, 17F)
                        .texOffs(324, 689).addBox(-11.5F, -2F, -6.5F, 23F, 2F, 13F)
                        .texOffs(666, 561).addBox(-8F, -4F, -7.5F, 16F, 2F, 15F)
                        .texOffs(0, 759).addBox(-10F, -4F, -5.5F, 20F, 2F, 11F)
                        .texOffs(728, 561).addBox(-4F, -6F, -7.5F, 8F, 2F, 15F)
                        .texOffs(62, 759).addBox(-6F, -6F, -5.5F, 12F, 2F, 11F)
                        .texOffs(702, 331).addBox(-13.5F, -8F, -9.5F, 27F, 2F, 19F)
                        .texOffs(774, 561).addBox(-15.5F, -8F, -7.5F, 31F, 2F, 15F)
                        .texOffs(214, 526).addBox(-5.5F, -11F, -7.5F, 11F, 3F, 15F)
                        .texOffs(0, 732).addBox(-7.5F, -11F, -5.5F, 15F, 3F, 11F)
                        .texOffs(570, 868).addBox(-15.5F, -14F, -1F, 2F, 6F, 2F)
                        .texOffs(578, 868).addBox(13.5F, -14F, -1F, 2F, 6F, 2F)
                        .texOffs(136, 896).addBox(-11.5F, -12F, -1F, 1F, 4F, 2F)
                        .texOffs(142, 896).addBox(10.5F, -12F, -1F, 1F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_lighthouse_plain",
                CubeListBuilder.create()
                        .texOffs(938, 902).addBox(-4F, -4F, -10.5F, 8F, 4F, 1F)
                        .texOffs(658, 919).addBox(-3F, -5F, -10.5F, 6F, 1F, 1F)
                        .texOffs(672, 919).addBox(-2F, -6F, -10.5F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("grown_lighthouse_round1",
                CubeListBuilder.create()
                        .texOffs(794, 331).addBox(-10.5F, -2F, -9.5F, 21F, 2F, 19F)
                        .texOffs(866, 561).addBox(-12.5F, -2F, -7.5F, 25F, 2F, 15F)
                        .texOffs(244, 471).addBox(-9F, -4F, -8.5F, 18F, 2F, 17F)
                        .texOffs(396, 689).addBox(-11F, -4F, -6.5F, 22F, 2F, 13F)
                        .texOffs(314, 471).addBox(-6.5F, -6F, -8.5F, 13F, 2F, 17F)
                        .texOffs(466, 689).addBox(-8.5F, -6F, -6.5F, 17F, 2F, 13F)
                        .texOffs(374, 471).addBox(-4F, -8F, -8.5F, 8F, 2F, 17F)
                        .texOffs(526, 689).addBox(-6F, -8F, -6.5F, 12F, 2F, 13F)
                        .texOffs(268, 221).addBox(-13.5F, -10F, -10.5F, 27F, 2F, 21F)
                        .texOffs(424, 471).addBox(-15.5F, -10F, -8.5F, 31F, 2F, 17F)
                        .texOffs(358, 393).addBox(-5.5F, -13F, -8.5F, 11F, 3F, 17F)
                        .texOffs(0, 643).addBox(-7.5F, -13F, -6.5F, 15F, 3F, 13F)
                        .texOffs(586, 868).addBox(-15.5F, -16F, -1F, 2F, 6F, 2F)
                        .texOffs(594, 868).addBox(13.5F, -16F, -1F, 2F, 6F, 2F)
                        .texOffs(148, 896).addBox(-11.5F, -14F, -1F, 1F, 4F, 2F)
                        .texOffs(154, 896).addBox(10.5F, -14F, -1F, 1F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_lighthouse_round1",
                CubeListBuilder.create()
                        .texOffs(956, 902).addBox(-5F, -4F, -11.5F, 10F, 4F, 1F)
                        .texOffs(1000, 912).addBox(-4F, -6F, -11.5F, 8F, 2F, 1F)
                        .texOffs(682, 919).addBox(-2F, -7F, -11.5F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("grown_lighthouse_round2",
                CubeListBuilder.create()
                        .texOffs(72, 288).addBox(-11F, -2F, -10F, 22F, 2F, 20F)
                        .texOffs(266, 526).addBox(-13F, -2F, -8F, 26F, 2F, 16F)
                        .texOffs(414, 393).addBox(-9.5F, -4F, -9F, 19F, 2F, 18F)
                        .texOffs(56, 643).addBox(-11.5F, -4F, -7F, 23F, 2F, 14F)
                        .texOffs(488, 393).addBox(-7.5F, -6F, -9F, 15F, 2F, 18F)
                        .texOffs(130, 643).addBox(-9.5F, -6F, -7F, 19F, 2F, 14F)
                        .texOffs(554, 393).addBox(-6F, -8F, -9F, 12F, 2F, 18F)
                        .texOffs(196, 643).addBox(-8F, -8F, -7F, 16F, 2F, 14F)
                        .texOffs(614, 393).addBox(-4F, -10F, -9F, 8F, 2F, 18F)
                        .texOffs(256, 643).addBox(-6F, -10F, -7F, 12F, 2F, 14F)
                        .texOffs(116, 174).addBox(-13.5F, -12F, -11F, 27F, 2F, 22F)
                        .texOffs(666, 393).addBox(-15.5F, -12F, -9F, 31F, 2F, 18F)
                        .texOffs(874, 331).addBox(-5.5F, -15F, -9F, 11F, 3F, 18F)
                        .texOffs(946, 561).addBox(-7.5F, -15F, -7F, 15F, 3F, 14F)
                        .texOffs(602, 868).addBox(-15.5F, -18F, -1F, 2F, 6F, 2F)
                        .texOffs(610, 868).addBox(13.5F, -18F, -1F, 2F, 6F, 2F)
                        .texOffs(160, 896).addBox(-11.5F, -16F, -1F, 1F, 4F, 2F)
                        .texOffs(166, 896).addBox(10.5F, -16F, -1F, 1F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_lighthouse_round2",
                CubeListBuilder.create()
                        .texOffs(68, 883).addBox(-5F, -6F, -12F, 10F, 6F, 1F)
                        .texOffs(0, 916).addBox(-4F, -8F, -12F, 8F, 2F, 1F)
                        .texOffs(692, 919).addBox(-2F, -9F, -12F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("grown_corona_long2",
                CubeListBuilder.create()
                        .texOffs(632, 840).addBox(-3.5F, -1F, -4.5F, 7F, 1F, 9F)
                        .texOffs(618, 868).addBox(-4.5F, -1F, -3.5F, 9F, 1F, 7F)
                        .texOffs(946, 784).addBox(-4.5F, -2F, -5.5F, 9F, 1F, 11F)
                        .texOffs(664, 840).addBox(-5.5F, -2F, -4.5F, 11F, 1F, 9F)
                        .texOffs(364, 221).addBox(-5.5F, -13F, -6F, 11F, 11F, 12F)
                        .texOffs(932, 331).addBox(-6.5F, -13F, -5F, 13F, 11F, 10F)
                        .texOffs(108, 759).addBox(-4F, -16F, -5F, 8F, 3F, 10F)
                        .texOffs(858, 808).addBox(-5F, -16F, -4F, 10F, 3F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_corona_long2",
                CubeListBuilder.create()
                        .texOffs(868, 850).addBox(-5F, -9F, -8F, 10F, 8F, 1F)
                        .texOffs(18, 916).addBox(-4F, -11F, -8F, 8F, 2F, 1F)
                        .texOffs(702, 919).addBox(-2F, -12F, -8F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_long2_0",
                CubeListBuilder.create()
                        .texOffs(172, 896).addBox(-5F, -3F, -1.5F, 5F, 3F, 3F)
                        .texOffs(36, 916).addBox(-8F, -1F, -1F, 8F, 1F, 2F)
                        .texOffs(56, 916).addBox(-10F, -1F, -1F, 9F, 1F, 2F),
                PartPose.offset(-5.5F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_long2_1",
                CubeListBuilder.create()
                        .texOffs(188, 896).addBox(0F, -3F, -1.5F, 5F, 3F, 3F)
                        .texOffs(78, 916).addBox(0F, -1F, -1F, 8F, 1F, 2F)
                        .texOffs(98, 916).addBox(1F, -1F, -1F, 9F, 1F, 2F),
                PartPose.offset(5.5F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_long2_2",
                CubeListBuilder.create()
                        .texOffs(204, 896).addBox(-5F, -3F, -1.5F, 5F, 3F, 3F)
                        .texOffs(706, 907).addBox(-8F, -3F, -1F, 8F, 2F, 2F)
                        .texOffs(120, 916).addBox(-10F, -3F, -1F, 9F, 1F, 2F),
                PartPose.offset(-5.5F, -6F, 0F));
        root.addOrReplaceChild("limb_corona_long2_3",
                CubeListBuilder.create()
                        .texOffs(220, 896).addBox(0F, -3F, -1.5F, 5F, 3F, 3F)
                        .texOffs(726, 907).addBox(0F, -3F, -1F, 8F, 2F, 2F)
                        .texOffs(142, 916).addBox(1F, -3F, -1F, 9F, 1F, 2F),
                PartPose.offset(5.5F, -6F, 0F));
        root.addOrReplaceChild("limb_corona_long2_4",
                CubeListBuilder.create()
                        .texOffs(236, 896).addBox(-5F, -3F, -1.5F, 5F, 3F, 3F)
                        .texOffs(746, 907).addBox(-8F, -3F, -1F, 8F, 2F, 2F)
                        .texOffs(164, 916).addBox(-10F, -3F, -1F, 9F, 1F, 2F),
                PartPose.offset(-5.5F, -12F, 0F));
        root.addOrReplaceChild("limb_corona_long2_5",
                CubeListBuilder.create()
                        .texOffs(252, 896).addBox(0F, -3F, -1.5F, 5F, 3F, 3F)
                        .texOffs(766, 907).addBox(0F, -3F, -1F, 8F, 2F, 2F)
                        .texOffs(186, 916).addBox(1F, -3F, -1F, 9F, 1F, 2F),
                PartPose.offset(5.5F, -12F, 0F));
        root.addOrReplaceChild("grown_corona_long1",
                CubeListBuilder.create()
                        .texOffs(0, 796).addBox(-4.5F, -1F, -5.5F, 9F, 1F, 11F)
                        .texOffs(704, 840).addBox(-5.5F, -1F, -4.5F, 11F, 1F, 9F)
                        .texOffs(52, 732).addBox(-5.5F, -2F, -6.5F, 11F, 1F, 13F)
                        .texOffs(40, 796).addBox(-6.5F, -2F, -5.5F, 13F, 1F, 11F)
                        .texOffs(410, 221).addBox(-5.5F, -11F, -7F, 11F, 9F, 14F)
                        .texOffs(520, 471).addBox(-7.5F, -11F, -5F, 15F, 9F, 10F)
                        .texOffs(576, 689).addBox(-5F, -14F, -6F, 10F, 3F, 12F)
                        .texOffs(144, 759).addBox(-6F, -14F, -5F, 12F, 3F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_corona_long1",
                CubeListBuilder.create()
                        .texOffs(90, 883).addBox(-5F, -7F, -9F, 10F, 6F, 1F)
                        .texOffs(208, 916).addBox(-4F, -9F, -9F, 8F, 2F, 1F)
                        .texOffs(712, 919).addBox(-2F, -10F, -9F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_long1_0",
                CubeListBuilder.create()
                        .texOffs(268, 896).addBox(-5F, -3F, -1.5F, 5F, 3F, 3F)
                        .texOffs(226, 916).addBox(-7F, -1F, -1F, 7F, 1F, 2F)
                        .texOffs(244, 916).addBox(-9F, -1F, -1F, 8F, 1F, 2F),
                PartPose.offset(-6.5F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_long1_1",
                CubeListBuilder.create()
                        .texOffs(284, 896).addBox(0F, -3F, -1.5F, 5F, 3F, 3F)
                        .texOffs(264, 916).addBox(0F, -1F, -1F, 7F, 1F, 2F)
                        .texOffs(282, 916).addBox(1F, -1F, -1F, 8F, 1F, 2F),
                PartPose.offset(6.5F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_long1_2",
                CubeListBuilder.create()
                        .texOffs(300, 896).addBox(-5F, -3F, -1.5F, 5F, 3F, 3F)
                        .texOffs(786, 907).addBox(-7F, -3F, -1F, 7F, 2F, 2F)
                        .texOffs(302, 916).addBox(-9F, -3F, -1F, 8F, 1F, 2F),
                PartPose.offset(-6.5F, -5F, 0F));
        root.addOrReplaceChild("limb_corona_long1_3",
                CubeListBuilder.create()
                        .texOffs(316, 896).addBox(0F, -3F, -1.5F, 5F, 3F, 3F)
                        .texOffs(804, 907).addBox(0F, -3F, -1F, 7F, 2F, 2F)
                        .texOffs(322, 916).addBox(1F, -3F, -1F, 8F, 1F, 2F),
                PartPose.offset(6.5F, -5F, 0F));
        root.addOrReplaceChild("limb_corona_long1_4",
                CubeListBuilder.create()
                        .texOffs(332, 896).addBox(-5F, -3F, -1.5F, 5F, 3F, 3F)
                        .texOffs(822, 907).addBox(-7F, -3F, -1F, 7F, 2F, 2F)
                        .texOffs(342, 916).addBox(-9F, -3F, -1F, 8F, 1F, 2F),
                PartPose.offset(-6.5F, -10F, 0F));
        root.addOrReplaceChild("limb_corona_long1_5",
                CubeListBuilder.create()
                        .texOffs(348, 896).addBox(0F, -3F, -1.5F, 5F, 3F, 3F)
                        .texOffs(840, 907).addBox(0F, -3F, -1F, 7F, 2F, 2F)
                        .texOffs(362, 916).addBox(1F, -3F, -1F, 8F, 1F, 2F),
                PartPose.offset(6.5F, -10F, 0F));
        root.addOrReplaceChild("grown_corona_plain",
                CubeListBuilder.create()
                        .texOffs(350, 526).addBox(-5.5F, -1F, -8.5F, 11F, 1F, 17F)
                        .texOffs(100, 732).addBox(-7.5F, -1F, -6.5F, 15F, 1F, 13F)
                        .texOffs(406, 526).addBox(-6.5F, -2F, -8.5F, 13F, 1F, 17F)
                        .texOffs(156, 732).addBox(-8.5F, -2F, -6.5F, 17F, 1F, 13F)
                        .texOffs(460, 221).addBox(-7.5F, -8F, -8.5F, 15F, 6F, 17F)
                        .texOffs(570, 471).addBox(-9.5F, -8F, -6.5F, 19F, 6F, 13F)
                        .texOffs(764, 393).addBox(-6F, -11F, -8.5F, 12F, 3F, 17F)
                        .texOffs(308, 643).addBox(-8F, -11F, -6.5F, 16F, 3F, 13F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_corona_plain",
                CubeListBuilder.create()
                        .texOffs(364, 896).addBox(-6F, -5F, -10.5F, 12F, 5F, 1F)
                        .texOffs(382, 916).addBox(-5F, -7F, -10.5F, 10F, 2F, 1F)
                        .texOffs(722, 919).addBox(-3F, -8F, -10.5F, 6F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_plain_0",
                CubeListBuilder.create()
                        .texOffs(390, 896).addBox(-4F, -3F, -1.5F, 4F, 3F, 3F)
                        .texOffs(404, 916).addBox(-6F, -1F, -1F, 6F, 1F, 2F)
                        .texOffs(420, 916).addBox(-7F, -1F, -1F, 6F, 1F, 2F),
                PartPose.offset(-8.5F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_plain_1",
                CubeListBuilder.create()
                        .texOffs(404, 896).addBox(0F, -3F, -1.5F, 4F, 3F, 3F)
                        .texOffs(436, 916).addBox(0F, -1F, -1F, 6F, 1F, 2F)
                        .texOffs(452, 916).addBox(1F, -1F, -1F, 6F, 1F, 2F),
                PartPose.offset(8.5F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_plain_2",
                CubeListBuilder.create()
                        .texOffs(418, 896).addBox(-4F, -3F, -1.5F, 4F, 3F, 3F)
                        .texOffs(858, 907).addBox(-6F, -3F, -1F, 6F, 2F, 2F)
                        .texOffs(468, 916).addBox(-7F, -3F, -1F, 6F, 1F, 2F),
                PartPose.offset(-8.5F, -4F, 0F));
        root.addOrReplaceChild("limb_corona_plain_3",
                CubeListBuilder.create()
                        .texOffs(432, 896).addBox(0F, -3F, -1.5F, 4F, 3F, 3F)
                        .texOffs(874, 907).addBox(0F, -3F, -1F, 6F, 2F, 2F)
                        .texOffs(484, 916).addBox(1F, -3F, -1F, 6F, 1F, 2F),
                PartPose.offset(8.5F, -4F, 0F));
        root.addOrReplaceChild("limb_corona_plain_4",
                CubeListBuilder.create()
                        .texOffs(446, 896).addBox(-4F, -3F, -1.5F, 4F, 3F, 3F)
                        .texOffs(890, 907).addBox(-6F, -3F, -1F, 6F, 2F, 2F)
                        .texOffs(500, 916).addBox(-7F, -3F, -1F, 6F, 1F, 2F),
                PartPose.offset(-8.5F, -7F, 0F));
        root.addOrReplaceChild("limb_corona_plain_5",
                CubeListBuilder.create()
                        .texOffs(460, 896).addBox(0F, -3F, -1.5F, 4F, 3F, 3F)
                        .texOffs(906, 907).addBox(0F, -3F, -1F, 6F, 2F, 2F)
                        .texOffs(516, 916).addBox(1F, -3F, -1F, 6F, 1F, 2F),
                PartPose.offset(8.5F, -7F, 0F));
        root.addOrReplaceChild("grown_corona_round1",
                CubeListBuilder.create()
                        .texOffs(822, 393).addBox(-6F, -1F, -9.5F, 12F, 1F, 19F)
                        .texOffs(366, 643).addBox(-8F, -1F, -7.5F, 16F, 1F, 15F)
                        .texOffs(884, 393).addBox(-7F, -2F, -9.5F, 14F, 1F, 19F)
                        .texOffs(428, 643).addBox(-9F, -2F, -7.5F, 18F, 1F, 15F)
                        .texOffs(434, 70).addBox(-8F, -10F, -9.5F, 16F, 8F, 19F)
                        .texOffs(524, 221).addBox(-10F, -10F, -7.5F, 20F, 8F, 15F)
                        .texOffs(156, 288).addBox(-6.5F, -13F, -9.5F, 13F, 3F, 19F)
                        .texOffs(466, 526).addBox(-8.5F, -13F, -7.5F, 17F, 3F, 15F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_corona_round1",
                CubeListBuilder.create()
                        .texOffs(650, 868).addBox(-7F, -7F, -11.5F, 14F, 7F, 1F)
                        .texOffs(532, 916).addBox(-6F, -9F, -11.5F, 12F, 2F, 1F)
                        .texOffs(736, 919).addBox(-4F, -10F, -11.5F, 8F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_round1_0",
                CubeListBuilder.create()
                        .texOffs(474, 896).addBox(-3F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(558, 916).addBox(-5F, -1F, -1F, 5F, 1F, 2F)
                        .texOffs(572, 916).addBox(-6.5F, -1F, -1F, 6F, 1F, 2F),
                PartPose.offset(-9F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_round1_1",
                CubeListBuilder.create()
                        .texOffs(486, 896).addBox(0F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(588, 916).addBox(0F, -1F, -1F, 5F, 1F, 2F)
                        .texOffs(602, 916).addBox(1F, -1F, -1F, 6F, 1F, 2F),
                PartPose.offset(9F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_round1_2",
                CubeListBuilder.create()
                        .texOffs(498, 896).addBox(-3F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(922, 907).addBox(-5F, -3F, -1F, 5F, 2F, 2F)
                        .texOffs(618, 916).addBox(-6.5F, -3F, -1F, 6F, 1F, 2F),
                PartPose.offset(-9F, -4F, 0F));
        root.addOrReplaceChild("limb_corona_round1_3",
                CubeListBuilder.create()
                        .texOffs(510, 896).addBox(0F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(936, 907).addBox(0F, -3F, -1F, 5F, 2F, 2F)
                        .texOffs(634, 916).addBox(1F, -3F, -1F, 6F, 1F, 2F),
                PartPose.offset(9F, -4F, 0F));
        root.addOrReplaceChild("limb_corona_round1_4",
                CubeListBuilder.create()
                        .texOffs(522, 896).addBox(-3F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(950, 907).addBox(-5F, -3F, -1F, 5F, 2F, 2F)
                        .texOffs(650, 916).addBox(-6.5F, -3F, -1F, 6F, 1F, 2F),
                PartPose.offset(-9F, -9F, 0F));
        root.addOrReplaceChild("limb_corona_round1_5",
                CubeListBuilder.create()
                        .texOffs(534, 896).addBox(0F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(964, 907).addBox(0F, -3F, -1F, 5F, 2F, 2F)
                        .texOffs(666, 916).addBox(1F, -3F, -1F, 6F, 1F, 2F),
                PartPose.offset(9F, -9F, 0F));
        root.addOrReplaceChild("grown_corona_round2",
                CubeListBuilder.create()
                        .texOffs(0, 352).addBox(-6F, -1F, -10F, 12F, 1F, 20F)
                        .texOffs(0, 578).addBox(-8F, -1F, -8F, 16F, 1F, 16F)
                        .texOffs(64, 352).addBox(-7F, -2F, -10F, 14F, 1F, 20F)
                        .texOffs(64, 578).addBox(-9F, -2F, -8F, 18F, 1F, 16F)
                        .texOffs(0, 40).addBox(-8F, -12F, -10F, 16F, 10F, 20F)
                        .texOffs(464, 98).addBox(-10F, -12F, -8F, 20F, 10F, 16F)
                        .texOffs(594, 221).addBox(-6.5F, -15F, -10F, 13F, 3F, 20F)
                        .texOffs(634, 471).addBox(-8.5F, -15F, -8F, 17F, 3F, 16F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_corona_round2",
                CubeListBuilder.create()
                        .texOffs(744, 840).addBox(-8F, -9F, -12F, 16F, 9F, 1F)
                        .texOffs(682, 916).addBox(-7F, -11F, -12F, 14F, 2F, 1F)
                        .texOffs(754, 919).addBox(-5F, -12F, -12F, 10F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_round2_0",
                CubeListBuilder.create()
                        .texOffs(546, 896).addBox(-3F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(712, 916).addBox(-5F, -1F, -1F, 5F, 1F, 2F)
                        .texOffs(726, 916).addBox(-6.5F, -1F, -1F, 6F, 1F, 2F),
                PartPose.offset(-9F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_round2_1",
                CubeListBuilder.create()
                        .texOffs(558, 896).addBox(0F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(742, 916).addBox(0F, -1F, -1F, 5F, 1F, 2F)
                        .texOffs(756, 916).addBox(1F, -1F, -1F, 6F, 1F, 2F),
                PartPose.offset(9F, 0F, 0F));
        root.addOrReplaceChild("limb_corona_round2_2",
                CubeListBuilder.create()
                        .texOffs(570, 896).addBox(-3F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(978, 907).addBox(-5F, -3F, -1F, 5F, 2F, 2F)
                        .texOffs(772, 916).addBox(-6.5F, -3F, -1F, 6F, 1F, 2F),
                PartPose.offset(-9F, -6F, 0F));
        root.addOrReplaceChild("limb_corona_round2_3",
                CubeListBuilder.create()
                        .texOffs(582, 896).addBox(0F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(992, 907).addBox(0F, -3F, -1F, 5F, 2F, 2F)
                        .texOffs(788, 916).addBox(1F, -3F, -1F, 6F, 1F, 2F),
                PartPose.offset(9F, -6F, 0F));
        root.addOrReplaceChild("limb_corona_round2_4",
                CubeListBuilder.create()
                        .texOffs(594, 896).addBox(-3F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(1006, 907).addBox(-5F, -3F, -1F, 5F, 2F, 2F)
                        .texOffs(804, 916).addBox(-6.5F, -3F, -1F, 6F, 1F, 2F),
                PartPose.offset(-9F, -11F, 0F));
        root.addOrReplaceChild("limb_corona_round2_5",
                CubeListBuilder.create()
                        .texOffs(606, 896).addBox(0F, -3F, -1.5F, 3F, 3F, 3F)
                        .texOffs(0, 912).addBox(0F, -3F, -1F, 5F, 2F, 2F)
                        .texOffs(820, 916).addBox(1F, -3F, -1F, 6F, 1F, 2F),
                PartPose.offset(9F, -11F, 0F));
        root.addOrReplaceChild("horn_wick_0",
                CubeListBuilder.create()
                        .texOffs(680, 868).addBox(-2F, -3F, -2F, 4F, 4F, 4F)
                        .texOffs(978, 902).addBox(-0.5F, -5F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("flame_warm_0",
                CubeListBuilder.create()
                        .texOffs(990, 902).addBox(-2F, -1F, -2F, 4F, 1F, 4F)
                        .texOffs(696, 868).addBox(-3F, -4F, -2.5F, 6F, 3F, 5F)
                        .texOffs(618, 896).addBox(-2F, -6F, -2F, 4F, 2F, 4F)
                        .texOffs(14, 912).addBox(-1F, -8F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("flame_cold_0",
                CubeListBuilder.create()
                        .texOffs(1006, 902).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(0, 907).addBox(-3F, -4F, -1.5F, 3F, 2F, 3F)
                        .texOffs(22, 912).addBox(-4F, -6F, -1F, 2F, 2F, 2F)
                        .texOffs(1018, 912).addBox(-4.5F, -8F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("flame_cold_1",
                CubeListBuilder.create()
                        .texOffs(12, 907).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(24, 907).addBox(0F, -4F, -1.5F, 3F, 2F, 3F)
                        .texOffs(30, 912).addBox(2F, -6F, -1F, 2F, 2F, 2F)
                        .texOffs(836, 916).addBox(3.5F, -8F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("flame_strange_0",
                CubeListBuilder.create()
                        .texOffs(38, 912).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_tip_0",
                CubeListBuilder.create()
                        .texOffs(36, 907).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(840, 916).addBox(0F, -3F, -1F, 2F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_bend_0",
                CubeListBuilder.create()
                        .texOffs(890, 850).addBox(-2F, -4F, -2F, 4F, 5F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_bend_1",
                CubeListBuilder.create()
                        .texOffs(634, 896).addBox(-2F, -6F, -2F, 4F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_bend_2",
                CubeListBuilder.create()
                        .texOffs(650, 896).addBox(-2F, -8F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_streak_0",
                CubeListBuilder.create()
                        .texOffs(1020, 526).addBox(0F, -4F, -2.7F, 1F, 4F, 1F)
                        .texOffs(1020, 907).addBox(1F, -6F, -2.7F, 1F, 3F, 1F)
                        .texOffs(848, 916).addBox(3F, -7F, -2.2F, 1F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_c_hopper",
                CubeListBuilder.create()
                        .texOffs(894, 124).addBox(-7.5F, 3F, -8F, 15F, 9F, 16F)
                        .texOffs(660, 221).addBox(-8.5F, 3F, -7F, 17F, 9F, 14F)
                        .texOffs(620, 689).addBox(-4.5F, 1F, -6.5F, 9F, 2F, 13F)
                        .texOffs(894, 808).addBox(-6.5F, 1F, -4.5F, 13F, 2F, 9F)
                        .texOffs(998, 830).addBox(-2F, 0F, -4.5F, 4F, 1F, 9F)
                        .texOffs(664, 896).addBox(-4F, 0F, -2.5F, 8F, 1F, 5F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("horn_c_hopper_0",
                CubeListBuilder.create()
                        .texOffs(112, 883).addBox(-1F, -4F, -1F, 2F, 5F, 2F)
                        .texOffs(48, 907).addBox(-2F, -7F, -1F, 2F, 3F, 2F)
                        .texOffs(852, 916).addBox(-5F, -7F, -1F, 4F, 1F, 2F),
                PartPose.offset(-4F, 0F, 0F));
        root.addOrReplaceChild("glow_c_hopper_0",
                CubeListBuilder.create()
                        .texOffs(690, 896).addBox(-6.5F, -8F, -1.5F, 1F, 3F, 3F)
                        .texOffs(46, 912).addBox(-7.5F, -8F, -0.5F, 3F, 3F, 1F),
                PartPose.offset(-4F, 0F, 0F));
        root.addOrReplaceChild("horn_c_hopper_1",
                CubeListBuilder.create()
                        .texOffs(120, 883).addBox(-1F, -4F, -1F, 2F, 5F, 2F)
                        .texOffs(56, 907).addBox(0F, -7F, -1F, 2F, 3F, 2F)
                        .texOffs(864, 916).addBox(1F, -7F, -1F, 4F, 1F, 2F),
                PartPose.offset(4F, 0F, 0F));
        root.addOrReplaceChild("glow_c_hopper_1",
                CubeListBuilder.create()
                        .texOffs(698, 896).addBox(5.5F, -8F, -1.5F, 1F, 3F, 3F)
                        .texOffs(54, 912).addBox(4.5F, -8F, -0.5F, 3F, 3F, 1F),
                PartPose.offset(4F, 0F, 0F));
        root.addOrReplaceChild("head_c_bright",
                CubeListBuilder.create()
                        .texOffs(132, 578).addBox(-8F, 10F, -7F, 16F, 3F, 14F)
                        .texOffs(188, 759).addBox(-10F, 10F, -5F, 20F, 3F, 10F)
                        .texOffs(214, 174).addBox(-10F, 3F, -8F, 20F, 8F, 16F)
                        .texOffs(950, 393).addBox(-12F, 3F, -6F, 24F, 8F, 12F)
                        .texOffs(494, 643).addBox(-8F, 1F, -7F, 16F, 2F, 14F)
                        .texOffs(88, 796).addBox(-10F, 1F, -5F, 20F, 2F, 10F)
                        .texOffs(938, 808).addBox(-4F, 0F, -5F, 8F, 1F, 10F)
                        .texOffs(128, 883).addBox(-6F, 0F, -3F, 12F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("horn_c_bright_0",
                CubeListBuilder.create()
                        .texOffs(164, 883).addBox(-1F, -4F, 1F, 2F, 5F, 2F)
                        .texOffs(62, 912).addBox(-0.5F, -6F, 0F, 3F, 2F, 2F)
                        .texOffs(172, 883).addBox(1.5F, -7F, -3.5F, 4F, 2F, 5F)
                        .texOffs(190, 883).addBox(5F, -7F, -7.5F, 2F, 2F, 5F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_c_bright_0",
                CubeListBuilder.create()
                        .texOffs(1002, 732).addBox(3.5F, -5F, -11F, 5F, 7F, 6F)
                        .texOffs(974, 808).addBox(2.5F, -5F, -10F, 7F, 7F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_c_shy",
                CubeListBuilder.create()
                        .texOffs(286, 174).addBox(-7F, 3F, -7.5F, 14F, 9F, 15F)
                        .texOffs(220, 288).addBox(-8F, 3F, -6.5F, 16F, 9F, 13F)
                        .texOffs(216, 732).addBox(-4F, 1F, -6F, 8F, 2F, 12F)
                        .texOffs(778, 840).addBox(-6F, 1F, -4F, 12F, 2F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_c_sponge",
                CubeListBuilder.create()
                        .texOffs(72, 40).addBox(-12.5F, -1F, -8F, 25F, 14F, 16F)
                        .texOffs(248, 759).addBox(-11.5F, -2F, -6F, 5F, 1F, 12F)
                        .texOffs(0, 819).addBox(-1.5F, -2F, -5F, 9F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_c_pair_a",
                CubeListBuilder.create()
                        .texOffs(956, 124).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(132, 352).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(554, 643).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(148, 796).addBox(-7F, 1F, -5F, 14F, 2F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("horn_c_pair_a_0",
                CubeListBuilder.create()
                        .texOffs(996, 808).addBox(-3.5F, -3F, -3F, 7F, 5F, 6F)
                        .texOffs(906, 850).addBox(-3.5F, -7F, -2.5F, 5F, 4F, 5F)
                        .texOffs(706, 896).addBox(-5F, -9F, -2F, 4F, 2F, 4F),
                PartPose.offset(5F, 1F, 0F));
        root.addOrReplaceChild("glow_c_pair_a_0",
                CubeListBuilder.create()
                        .texOffs(204, 883).addBox(-6F, -11F, -2F, 4F, 3F, 4F)
                        .texOffs(1018, 902).addBox(-2F, -5F, -3.7F, 2F, 4F, 1F),
                PartPose.offset(5F, 1F, 0F));
        root.addOrReplaceChild("head_c_pair_b",
                CubeListBuilder.create()
                        .texOffs(0, 149).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(192, 352).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(602, 643).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(196, 796).addBox(-7F, 1F, -5F, 14F, 2F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("horn_c_pair_b_0",
                CubeListBuilder.create()
                        .texOffs(38, 819).addBox(-3.5F, -3F, -3F, 7F, 5F, 6F)
                        .texOffs(926, 850).addBox(-1.5F, -7F, -2.5F, 5F, 4F, 5F)
                        .texOffs(722, 896).addBox(1F, -9F, -2F, 4F, 2F, 4F),
                PartPose.offset(-5F, 1F, 0F));
        root.addOrReplaceChild("glow_c_pair_b_0",
                CubeListBuilder.create()
                        .texOffs(220, 883).addBox(2F, -11F, -2F, 4F, 3F, 4F)
                        .texOffs(64, 907).addBox(0F, -5F, -3.7F, 2F, 4F, 1F),
                PartPose.offset(-5F, 1F, 0F));
        root.addOrReplaceChild("head_c_unlit",
                CubeListBuilder.create()
                        .texOffs(504, 70).addBox(-8F, 2F, -8F, 16F, 11F, 16F)
                        .texOffs(722, 221).addBox(-10F, 2F, -6F, 20F, 11F, 12F)
                        .texOffs(650, 643).addBox(-7F, 1F, -7F, 14F, 2F, 14F)
                        .texOffs(244, 796).addBox(-9F, 1F, -5F, 18F, 2F, 10F)
                        .texOffs(64, 819).addBox(-4F, 0F, -5F, 8F, 1F, 10F)
                        .texOffs(236, 883).addBox(-6F, 0F, -3F, 12F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("horn_c_unlit_0",
                CubeListBuilder.create()
                        .texOffs(946, 850).addBox(-1.5F, -4F, -1.5F, 3F, 6F, 3F)
                        .texOffs(72, 912).addBox(0F, -6F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-6F, 0F, 0F, 0F, 0F, -0.27925F));
        root.addOrReplaceChild("glow_c_unlit_0",
                CubeListBuilder.create()
                        .texOffs(876, 916).addBox(1F, -6F, -1F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-6F, 0F, 0F, 0F, 0F, -0.27925F));
        root.addOrReplaceChild("horn_c_unlit_1",
                CubeListBuilder.create()
                        .texOffs(1004, 718).addBox(-1.5F, -7F, -1.5F, 3F, 9F, 3F)
                        .texOffs(80, 912).addBox(0F, -9F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.069813F));
        root.addOrReplaceChild("glow_c_unlit_1",
                CubeListBuilder.create()
                        .texOffs(882, 916).addBox(1F, -9F, -1F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.069813F));
        root.addOrReplaceChild("horn_c_unlit_2",
                CubeListBuilder.create()
                        .texOffs(718, 868).addBox(-1.5F, -3F, -1.5F, 3F, 5F, 3F)
                        .texOffs(88, 912).addBox(0F, -5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(6F, 0F, 0F, 0F, 0F, 0.34907F));
        root.addOrReplaceChild("glow_c_unlit_2",
                CubeListBuilder.create()
                        .texOffs(888, 916).addBox(1F, -5F, -1F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(6F, 0F, 0F, 0F, 0F, 0.34907F));
        root.addOrReplaceChild("eye",
                CubeListBuilder.create()
                        .texOffs(272, 883).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("pupil",
                CubeListBuilder.create()
                        .texOffs(70, 907).addBox(-1F, -2F, -0.5F, 2F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("mouth",
                CubeListBuilder.create()
                        .texOffs(96, 912).addBox(-2F, -2F, -0.5F, 4F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(282, 883).addBox(-2F, 0F, -0.5F, 4F, 6F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("bubble",
                CubeListBuilder.create()
                        .texOffs(738, 896).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("smoke",
                CubeListBuilder.create()
                        .texOffs(730, 868).addBox(-4.5F, -3.5F, -0.5F, 9F, 7F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("mote",
                CubeListBuilder.create()
                        .texOffs(106, 912).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("happy",
                CubeListBuilder.create()
                        .texOffs(114, 912).addBox(-3F, -1.5F, -0.5F, 6F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("page",
                CubeListBuilder.create()
                        .texOffs(664, 689).addBox(-6F, -7F, -0.5F, 12F, 14F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("ribbon",
                CubeListBuilder.create()
                        .texOffs(700, 471).addBox(-7F, -2F, -8.5F, 14F, 2F, 17F)
                        .texOffs(690, 689).addBox(-9F, -2F, -6.5F, 18F, 2F, 13F)
                        .texOffs(128, 912).addBox(4.5F, -2F, -10F, 2F, 2F, 2F)
                        .texOffs(136, 912).addBox(1.5F, -3F, -9.5F, 3F, 3F, 1F)
                        .texOffs(144, 912).addBox(6.5F, -3F, -9.5F, 3F, 3F, 1F)
                        .texOffs(152, 912).addBox(3F, 0F, -9.5F, 2F, 3F, 1F)
                        .texOffs(76, 907).addBox(6F, 0F, -9.5F, 2F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("paw",
                CubeListBuilder.create()
                        .texOffs(958, 850).addBox(-2F, 0F, -2.5F, 4F, 6F, 3F)
                        .texOffs(158, 912).addBox(-1F, 6F, -2.5F, 2F, 1F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("wick_ring",
                CubeListBuilder.create()
                        .texOffs(292, 883).addBox(-3F, -1F, -3F, 6F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("wax",
                CubeListBuilder.create()
                        .texOffs(256, 732).addBox(-4F, -1F, -6F, 8F, 2F, 12F)
                        .texOffs(818, 840).addBox(-6F, -1F, -4F, 12F, 2F, 8F)
                        .texOffs(192, 578).addBox(-8.5F, -1F, -6.5F, 3F, 4F, 13F)
                        .texOffs(224, 578).addBox(5.5F, -1F, -6F, 3F, 5F, 12F)
                        .texOffs(1002, 772).addBox(-9.5F, 2F, -5F, 2F, 6F, 6F)
                        .texOffs(1010, 746).addBox(7.5F, 3F, -3.5F, 2F, 7F, 5F)
                        .texOffs(750, 896).addBox(-6F, 0F, -8.5F, 2F, 4F, 2F)
                        .texOffs(168, 912).addBox(-2.5F, 0F, -9F, 3F, 2F, 2F)
                        .texOffs(82, 907).addBox(4.5F, 0F, -8.5F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("candle",
                CubeListBuilder.create()
                        .texOffs(762, 471).addBox(-3.5F, -12F, -3.5F, 7F, 12F, 7F)
                        .texOffs(750, 868).addBox(-4F, -11F, -2.5F, 1F, 5F, 3F)
                        .texOffs(1018, 174).addBox(1F, -8F, -4.5F, 2F, 8F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("candle_wick",
                CubeListBuilder.create()
                        .texOffs(178, 912).addBox(-0.5F, -15F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("pot",
                CubeListBuilder.create()
                        .texOffs(344, 174).addBox(-12F, 1F, -10F, 24F, 4F, 20F)
                        .texOffs(278, 288).addBox(-10F, -4F, -8.5F, 20F, 5F, 17F)
                        .texOffs(254, 578).addBox(-8F, -7F, -7F, 16F, 3F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("scarf",
                CubeListBuilder.create()
                        .texOffs(252, 352).addBox(-7.5F, -3F, -9F, 15F, 3F, 18F)
                        .texOffs(314, 578).addBox(-9.5F, -3F, -7F, 19F, 3F, 14F)
                        .texOffs(758, 896).addBox(2.5F, -3F, -10.5F, 5F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("scarf_tail",
                CubeListBuilder.create()
                        .texOffs(90, 907).addBox(-4.5F, -2F, -1F, 5F, 3F, 2F)
                        .texOffs(182, 912).addBox(-8.5F, -1F, -0.5F, 5F, 3F, 1F)
                        .texOffs(194, 912).addBox(-12F, -1F, -0.5F, 4F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hind",
                CubeListBuilder.create()
                        .texOffs(100, 819).addBox(-2.5F, -4F, -3.5F, 5F, 4F, 7F)
                        .texOffs(752, 689).addBox(-1.5F, -12F, -3F, 5F, 9F, 6F)
                        .texOffs(972, 850).addBox(0F, -15F, -2.5F, 4F, 4F, 5F)
                        .texOffs(1014, 266).addBox(3.5F, -13F, -3.5F, 2F, 11F, 3F)
                        .texOffs(316, 883).addBox(0F, -2F, -6.5F, 6F, 2F, 5F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("drop",
                CubeListBuilder.create()
                        .texOffs(104, 907).addBox(-1F, 0F, -1F, 2F, 3F, 2F)
                        .texOffs(776, 919).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_flank_0",
                CubeListBuilder.create()
                        .texOffs(318, 352).addBox(0F, -1F, -10F, 8F, 1F, 20F)
                        .texOffs(0, 0).addBox(0F, -19F, -11F, 8F, 18F, 22F)
                        .texOffs(0, 413).addBox(0F, -21F, -9F, 8F, 2F, 18F)
                        .texOffs(296, 732).addBox(0F, -23F, -6F, 8F, 2F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_flank_1",
                CubeListBuilder.create()
                        .texOffs(374, 352).addBox(0F, -1F, -10F, 8F, 1F, 20F)
                        .texOffs(60, 0).addBox(0F, -19F, -11F, 8F, 18F, 22F)
                        .texOffs(52, 413).addBox(0F, -21F, -9F, 8F, 2F, 18F)
                        .texOffs(336, 732).addBox(0F, -23F, -6F, 8F, 2F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_flank_2",
                CubeListBuilder.create()
                        .texOffs(430, 352).addBox(0F, -1F, -10F, 8F, 1F, 20F)
                        .texOffs(120, 0).addBox(0F, -19F, -11F, 8F, 18F, 22F)
                        .texOffs(104, 413).addBox(0F, -21F, -9F, 8F, 2F, 18F)
                        .texOffs(376, 732).addBox(0F, -23F, -6F, 8F, 2F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_flank_3",
                CubeListBuilder.create()
                        .texOffs(486, 352).addBox(0F, -1F, -10F, 8F, 1F, 20F)
                        .texOffs(180, 0).addBox(0F, -19F, -11F, 8F, 18F, 22F)
                        .texOffs(156, 413).addBox(0F, -21F, -9F, 8F, 2F, 18F)
                        .texOffs(416, 732).addBox(0F, -23F, -6F, 8F, 2F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_chest",
                CubeListBuilder.create()
                        .texOffs(208, 413).addBox(-6F, -1F, -9.5F, 6F, 1F, 19F)
                        .texOffs(240, 0).addBox(-6F, -18F, -10.5F, 6F, 17F, 21F)
                        .texOffs(790, 471).addBox(-6F, -20F, -8.5F, 6F, 2F, 17F)
                        .texOffs(282, 759).addBox(-6F, -22F, -5.5F, 6F, 2F, 11F)
                        .texOffs(984, 627).addBox(-10F, -1F, -7.5F, 4F, 1F, 15F)
                        .texOffs(154, 40).addBox(-10F, -14F, -8.5F, 4F, 13F, 17F)
                        .texOffs(774, 689).addBox(-10F, -16F, -6.5F, 4F, 2F, 13F)
                        .texOffs(990, 850).addBox(-10F, -18F, -3.5F, 4F, 2F, 7F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_rump",
                CubeListBuilder.create()
                        .texOffs(258, 413).addBox(0F, -1F, -9.5F, 8F, 1F, 19F)
                        .texOffs(294, 0).addBox(0F, -18F, -10.5F, 8F, 17F, 21F)
                        .texOffs(836, 471).addBox(0F, -20F, -8.5F, 8F, 2F, 17F)
                        .texOffs(316, 759).addBox(0F, -22F, -5.5F, 8F, 2F, 11F)
                        .texOffs(380, 578).addBox(8F, -1F, -8F, 4F, 1F, 16F)
                        .texOffs(710, 0).addBox(8F, -15F, -9F, 4F, 14F, 18F)
                        .texOffs(706, 643).addBox(8F, -17F, -7F, 4F, 2F, 14F)
                        .texOffs(858, 840).addBox(8F, -19F, -4F, 4F, 2F, 8F)
                        .texOffs(432, 174).addBox(12F, -13F, -6.5F, 3F, 11F, 13F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_tail",
                CubeListBuilder.create()
                        .texOffs(530, 526).addBox(12.5F, -6F, -12F, 5F, 6F, 12F)
                        .texOffs(0, 859).addBox(2.5F, -5F, -15F, 13F, 5F, 4F)
                        .texOffs(338, 883).addBox(-3F, -4F, -14.5F, 6F, 4F, 3F)
                        .texOffs(772, 896).addBox(-6F, -3F, -14.5F, 3F, 3F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_head",
                CubeListBuilder.create()
                        .texOffs(456, 732).addBox(-11F, -2F, -6F, 22F, 2F, 12F)
                        .texOffs(882, 840).addBox(-13F, -2F, -4F, 26F, 2F, 8F)
                        .texOffs(60, 149).addBox(-13F, -13F, -7F, 26F, 11F, 14F)
                        .texOffs(542, 352).addBox(-15F, -13F, -5F, 30F, 11F, 10F)
                        .texOffs(742, 643).addBox(-11F, -16F, -6.5F, 22F, 3F, 13F)
                        .texOffs(300, 796).addBox(-13F, -16F, -4.5F, 26F, 3F, 9F)
                        .texOffs(354, 759).addBox(-8F, -18F, -5.5F, 16F, 2F, 11F)
                        .texOffs(34, 859).addBox(-10F, -18F, -3.5F, 20F, 2F, 7F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_paw",
                CubeListBuilder.create()
                        .texOffs(124, 819).addBox(-4F, -4F, -3.5F, 8F, 4F, 7F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("sleeper_light",
                CubeListBuilder.create()
                        .texOffs(758, 868).addBox(-4.5F, -3.5F, -0.5F, 9F, 7F, 1F),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 1024, 1024);
    }
}
