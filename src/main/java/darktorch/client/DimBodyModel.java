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
                        .texOffs(72, 244).addBox(-5F, -2F, -6.5F, 10F, 2F, 13F)
                        .texOffs(320, 288).addBox(-7F, -2F, -4.5F, 14F, 2F, 9F)
                        .texOffs(92, 32).addBox(-4F, -16F, -6F, 8F, 14F, 12F)
                        .texOffs(472, 59).addBox(-6F, -16F, -4F, 12F, 14F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_long1",
                CubeListBuilder.create()
                        .texOffs(192, 211).addBox(-6F, -2F, -7F, 12F, 2F, 14F)
                        .texOffs(252, 275).addBox(-8F, -2F, -5F, 16F, 2F, 10F)
                        .texOffs(132, 32).addBox(-5F, -14F, -7F, 10F, 12F, 14F)
                        .texOffs(148, 108).addBox(-7F, -14F, -5F, 14F, 12F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_plain",
                CubeListBuilder.create()
                        .texOffs(140, 193).addBox(-7F, -1F, -8F, 14F, 1F, 16F)
                        .texOffs(418, 260).addBox(-9F, -1F, -6F, 18F, 1F, 12F)
                        .texOffs(180, 32).addBox(-8F, -9F, -9F, 16F, 8F, 18F)
                        .texOffs(196, 108).addBox(-10F, -9F, -7F, 20F, 8F, 14F)
                        .texOffs(324, 174).addBox(-7F, -11F, -8F, 14F, 2F, 16F)
                        .texOffs(88, 260).addBox(-9F, -11F, -6F, 18F, 2F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_round1",
                CubeListBuilder.create()
                        .texOffs(384, 174).addBox(-9F, -1F, -8.5F, 18F, 1F, 17F)
                        .texOffs(148, 260).addBox(-11F, -1F, -6.5F, 22F, 1F, 13F)
                        .texOffs(92, 153).addBox(-10F, -2F, -9.5F, 20F, 1F, 19F)
                        .texOffs(244, 211).addBox(-12F, -2F, -7.5F, 24F, 1F, 15F)
                        .texOffs(178, 0).addBox(-11F, -10F, -10F, 22F, 8F, 20F)
                        .texOffs(388, 59).addBox(-13F, -10F, -8F, 26F, 8F, 16F)
                        .texOffs(170, 153).addBox(-9F, -12F, -9F, 18F, 2F, 18F)
                        .texOffs(322, 211).addBox(-11F, -12F, -7F, 22F, 2F, 14F)
                        .texOffs(200, 193).addBox(-7F, -13F, -8F, 14F, 1F, 16F)
                        .texOffs(0, 275).addBox(-9F, -13F, -6F, 18F, 1F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso_round2",
                CubeListBuilder.create()
                        .texOffs(390, 153).addBox(-10F, -1F, -9F, 20F, 1F, 18F)
                        .texOffs(118, 244).addBox(-12F, -1F, -7F, 24F, 1F, 14F)
                        .texOffs(72, 131).addBox(-11F, -2F, -10F, 22F, 1F, 20F)
                        .texOffs(260, 193).addBox(-13F, -2F, -8F, 26F, 1F, 16F)
                        .texOffs(0, 0).addBox(-12F, -12F, -11F, 24F, 10F, 22F)
                        .texOffs(262, 0).addBox(-14F, -12F, -9F, 28F, 10F, 18F)
                        .texOffs(156, 131).addBox(-10F, -14F, -9.5F, 20F, 2F, 19F)
                        .texOffs(344, 193).addBox(-12F, -14F, -7.5F, 24F, 2F, 15F)
                        .texOffs(422, 193).addBox(-7F, -15F, -8F, 14F, 1F, 16F)
                        .texOffs(60, 275).addBox(-9F, -15F, -6F, 18F, 1F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_long2",
                CubeListBuilder.create()
                        .texOffs(494, 84).addBox(-3F, -11F, -7F, 6F, 11F, 1F)
                        .texOffs(430, 333).addBox(-2F, -12F, -7F, 4F, 1F, 1F)
                        .texOffs(440, 333).addBox(-1F, -13F, -7F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_long1",
                CubeListBuilder.create()
                        .texOffs(496, 108).addBox(-3F, -9F, -8F, 6F, 9F, 1F)
                        .texOffs(446, 333).addBox(-2F, -10F, -8F, 4F, 1F, 1F)
                        .texOffs(456, 333).addBox(-1F, -11F, -8F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_plain",
                CubeListBuilder.create()
                        .texOffs(486, 320).addBox(-6F, -5F, -10F, 12F, 5F, 1F)
                        .texOffs(250, 333).addBox(-5F, -7F, -10F, 10F, 2F, 1F)
                        .texOffs(462, 333).addBox(-3F, -8F, -10F, 6F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_round1",
                CubeListBuilder.create()
                        .texOffs(138, 311).addBox(-9F, -7F, -11F, 18F, 7F, 1F)
                        .texOffs(272, 333).addBox(-8F, -9F, -11F, 16F, 2F, 1F)
                        .texOffs(476, 333).addBox(-6F, -10F, -11F, 12F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("belly_round2",
                CubeListBuilder.create()
                        .texOffs(252, 300).addBox(-10F, -9F, -12F, 20F, 9F, 1F)
                        .texOffs(306, 333).addBox(-9F, -11F, -12F, 18F, 2F, 1F)
                        .texOffs(0, 338).addBox(-7F, -12F, -12F, 14F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_stub",
                CubeListBuilder.create()
                        .texOffs(248, 32).addBox(-7F, 2F, -8F, 14F, 10F, 16F)
                        .texOffs(264, 108).addBox(-9F, 2F, -6F, 18F, 10F, 12F)
                        .texOffs(194, 244).addBox(-6F, 1F, -7F, 12F, 1F, 14F)
                        .texOffs(366, 288).addBox(-8F, 1F, -5F, 16F, 1F, 10F)
                        .texOffs(418, 288).addBox(-4F, 0F, -5F, 8F, 1F, 10F)
                        .texOffs(0, 320).addBox(-6F, 0F, -3F, 12F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_fork",
                CubeListBuilder.create()
                        .texOffs(324, 108).addBox(-8F, 6F, -8F, 16F, 6F, 16F)
                        .texOffs(0, 193).addBox(-10F, 6F, -6F, 20F, 6F, 12F)
                        .texOffs(450, 131).addBox(-7F, 2F, -8F, 14F, 4F, 16F)
                        .texOffs(394, 211).addBox(-9F, 2F, -6F, 18F, 4F, 12F)
                        .texOffs(218, 260).addBox(-5F, 0F, -6F, 10F, 2F, 12F)
                        .texOffs(294, 300).addBox(-7F, 0F, -4F, 14F, 2F, 8F)
                        .texOffs(484, 275).addBox(-3F, -2F, -4F, 6F, 2F, 8F)
                        .texOffs(0, 327).addBox(-5F, -2F, -2F, 10F, 2F, 4F)
                        .texOffs(176, 311).addBox(-2F, -4F, -3F, 4F, 2F, 6F)
                        .texOffs(28, 327).addBox(-3F, -4F, -2F, 6F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_fan",
                CubeListBuilder.create()
                        .texOffs(0, 228).addBox(-8F, 10F, -7F, 16F, 2F, 14F)
                        .texOffs(304, 275).addBox(-10F, 10F, -5F, 20F, 2F, 10F)
                        .texOffs(64, 193).addBox(-11F, 8F, -8F, 22F, 2F, 16F)
                        .texOffs(262, 260).addBox(-13F, 8F, -6F, 26F, 2F, 12F)
                        .texOffs(234, 131).addBox(-13F, 3F, -8F, 26F, 5F, 16F)
                        .texOffs(0, 211).addBox(-15F, 3F, -6F, 30F, 5F, 12F)
                        .texOffs(60, 228).addBox(-11F, 1F, -7F, 22F, 2F, 14F)
                        .texOffs(364, 275).addBox(-13F, 1F, -5F, 26F, 2F, 10F)
                        .texOffs(454, 288).addBox(-7F, 0F, -5F, 14F, 1F, 10F)
                        .texOffs(36, 320).addBox(-9F, 0F, -3F, 18F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_vee",
                CubeListBuilder.create()
                        .texOffs(0, 59).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(144, 84).addBox(-8F, 3F, -7F, 16F, 9F, 14F)
                        .texOffs(454, 211).addBox(-5F, 1F, -7F, 10F, 2F, 14F)
                        .texOffs(436, 275).addBox(-7F, 1F, -5F, 14F, 2F, 10F)
                        .texOffs(482, 244).addBox(-2F, 0F, -5F, 4F, 1F, 10F)
                        .texOffs(84, 320).addBox(-4F, 0F, -3F, 8F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_hoop",
                CubeListBuilder.create()
                        .texOffs(354, 0).addBox(-9F, 0F, -8F, 18F, 12F, 16F)
                        .texOffs(308, 32).addBox(-10F, 0F, -7F, 20F, 12F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_stair",
                CubeListBuilder.create()
                        .texOffs(204, 84).addBox(-10F, 3F, -7F, 7F, 9F, 14F)
                        .texOffs(134, 0).addBox(-3F, -1F, -8F, 6F, 13F, 16F)
                        .texOffs(92, 0).addBox(3F, -5F, -7F, 7F, 17F, 14F)
                        .texOffs(60, 59).addBox(-9F, 3F, -8F, 18F, 9F, 16F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_plume",
                CubeListBuilder.create()
                        .texOffs(246, 84).addBox(-9F, 5F, -8F, 18F, 7F, 16F)
                        .texOffs(0, 174).addBox(-11F, 5F, -6F, 22F, 7F, 12F)
                        .texOffs(68, 174).addBox(-8F, 2F, -8F, 16F, 3F, 16F)
                        .texOffs(246, 244).addBox(-10F, 2F, -6F, 20F, 3F, 12F)
                        .texOffs(120, 275).addBox(-5F, 1F, -6F, 10F, 1F, 12F)
                        .texOffs(0, 311).addBox(-7F, 1F, -4F, 14F, 1F, 8F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_spire",
                CubeListBuilder.create()
                        .texOffs(128, 59).addBox(-6F, 3F, -8F, 12F, 9F, 16F)
                        .texOffs(314, 84).addBox(-7F, 3F, -7F, 14F, 9F, 14F)
                        .texOffs(472, 228).addBox(-4F, 0F, -6F, 8F, 3F, 12F)
                        .texOffs(164, 275).addBox(-5F, 0F, -5F, 10F, 3F, 10F)
                        .texOffs(338, 300).addBox(-2F, -2F, -4F, 4F, 2F, 8F)
                        .texOffs(196, 311).addBox(-3F, -2F, -3F, 6F, 2F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_crown",
                CubeListBuilder.create()
                        .texOffs(422, 0).addBox(-8F, 1F, -8F, 16F, 11F, 16F)
                        .texOffs(370, 84).addBox(-10F, 1F, -6F, 20F, 11F, 12F)
                        .texOffs(310, 244).addBox(-7F, 0F, -7F, 14F, 1F, 14F)
                        .texOffs(0, 300).addBox(-9F, 0F, -5F, 18F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_fin",
                CubeListBuilder.create()
                        .texOffs(132, 228).addBox(-6F, 10F, -7F, 12F, 2F, 14F)
                        .texOffs(0, 288).addBox(-8F, 10F, -5F, 16F, 2F, 10F)
                        .texOffs(434, 84).addBox(-7F, 3F, -8F, 14F, 7F, 16F)
                        .texOffs(132, 174).addBox(-9F, 3F, -6F, 18F, 7F, 12F)
                        .texOffs(184, 228).addBox(-6F, 1F, -7F, 12F, 2F, 14F)
                        .texOffs(52, 288).addBox(-8F, 1F, -5F, 16F, 2F, 10F)
                        .texOffs(478, 260).addBox(-3F, 0F, -5F, 6F, 1F, 10F)
                        .texOffs(112, 320).addBox(-5F, 0F, -3F, 10F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_cap",
                CubeListBuilder.create()
                        .texOffs(376, 32).addBox(-6F, 2F, -8F, 12F, 10F, 16F)
                        .texOffs(0, 84).addBox(-7F, 2F, -7F, 14F, 10F, 14F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_grin",
                CubeListBuilder.create()
                        .texOffs(366, 244).addBox(-8F, 12F, -7F, 16F, 1F, 14F)
                        .texOffs(56, 300).addBox(-10F, 12F, -5F, 20F, 1F, 10F)
                        .texOffs(184, 59).addBox(-10F, 3F, -8F, 20F, 9F, 16F)
                        .texOffs(318, 131).addBox(-12F, 3F, -6F, 24F, 9F, 12F)
                        .texOffs(236, 228).addBox(-8F, 1F, -7F, 16F, 2F, 14F)
                        .texOffs(104, 288).addBox(-10F, 1F, -5F, 20F, 2F, 10F)
                        .texOffs(116, 300).addBox(-4F, 0F, -5F, 8F, 1F, 10F)
                        .texOffs(144, 320).addBox(-6F, 0F, -3F, 12F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_croak",
                CubeListBuilder.create()
                        .texOffs(296, 228).addBox(-9F, 10F, -7F, 18F, 2F, 14F)
                        .texOffs(164, 288).addBox(-11F, 10F, -5F, 22F, 2F, 10F)
                        .texOffs(0, 108).addBox(-11F, 3F, -8F, 22F, 7F, 16F)
                        .texOffs(192, 174).addBox(-13F, 3F, -6F, 26F, 7F, 12F)
                        .texOffs(456, 108).addBox(-11F, -4F, -8F, 8F, 7F, 12F)
                        .texOffs(466, 153).addBox(3F, -4F, -8F, 8F, 7F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_tear",
                CubeListBuilder.create()
                        .texOffs(454, 174).addBox(-5F, 9F, -7F, 10F, 3F, 14F)
                        .texOffs(204, 275).addBox(-7F, 9F, -5F, 14F, 3F, 10F)
                        .texOffs(242, 153).addBox(-7F, 5F, -8F, 14F, 4F, 16F)
                        .texOffs(360, 228).addBox(-9F, 5F, -6F, 18F, 4F, 12F)
                        .texOffs(268, 174).addBox(-6F, 2F, -8F, 12F, 3F, 16F)
                        .texOffs(84, 211).addBox(-7F, 2F, -7F, 14F, 3F, 14F)
                        .texOffs(338, 260).addBox(-4F, 0F, -6F, 8F, 2F, 12F)
                        .texOffs(228, 288).addBox(-5F, 0F, -5F, 10F, 2F, 10F)
                        .texOffs(220, 311).addBox(-2F, -2F, -3F, 4F, 2F, 6F)
                        .texOffs(48, 327).addBox(-3F, -2F, -2F, 6F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_coal",
                CubeListBuilder.create()
                        .texOffs(256, 59).addBox(-10F, 3F, -8F, 20F, 9F, 16F)
                        .texOffs(76, 108).addBox(-11F, 3F, -7F, 22F, 9F, 14F)
                        .texOffs(140, 211).addBox(-10F, 0F, -7F, 12F, 3F, 14F)
                        .texOffs(378, 260).addBox(1F, 1F, -5F, 8F, 2F, 12F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_twin",
                CubeListBuilder.create()
                        .texOffs(432, 32).addBox(-9F, 2F, -8F, 18F, 10F, 16F)
                        .texOffs(388, 108).addBox(-11F, 2F, -6F, 22F, 10F, 12F)
                        .texOffs(426, 244).addBox(-7F, 1F, -7F, 14F, 1F, 14F)
                        .texOffs(152, 300).addBox(-9F, 1F, -5F, 18F, 1F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("head_drift",
                CubeListBuilder.create()
                        .texOffs(328, 59).addBox(-7F, 3F, -8F, 14F, 9F, 16F)
                        .texOffs(390, 131).addBox(-9F, 3F, -6F, 18F, 9F, 12F)
                        .texOffs(420, 228).addBox(-6F, 1F, -7F, 12F, 2F, 14F)
                        .texOffs(268, 288).addBox(-8F, 1F, -5F, 16F, 2F, 10F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_stub_0",
                CubeListBuilder.create()
                        .texOffs(470, 300).addBox(-2F, -4F, -2F, 4F, 5F, 4F)
                        .texOffs(68, 327).addBox(-1F, -6F, -2F, 4F, 2F, 4F)
                        .texOffs(84, 327).addBox(1F, -8F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_fork_0",
                CubeListBuilder.create()
                        .texOffs(180, 320).addBox(-1.5F, -3F, -1.5F, 3F, 4F, 3F)
                        .texOffs(192, 320).addBox(-2.5F, -7F, -1.5F, 3F, 4F, 3F)
                        .texOffs(86, 333).addBox(-3F, -9F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.5F, -3F, 0F, 0F, 0F, -0.20944F));
        root.addOrReplaceChild("glow_fork_1",
                CubeListBuilder.create()
                        .texOffs(204, 320).addBox(-1.5F, -3F, -1.5F, 3F, 4F, 3F)
                        .texOffs(98, 327).addBox(-0.5F, -6F, -1.5F, 3F, 3F, 3F)
                        .texOffs(94, 333).addBox(1F, -8F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(1.5F, -3F, 0F, 0F, 0F, 0.20944F));
        root.addOrReplaceChild("glow_fan_0",
                CubeListBuilder.create()
                        .texOffs(502, 311).addBox(-1.5F, -5F, -1F, 3F, 5F, 2F),
                PartPose.offsetAndRotation(-3.2F, 0.5F, 0F, 0F, 0F, -0.94248F));
        root.addOrReplaceChild("glow_fan_1",
                CubeListBuilder.create()
                        .texOffs(240, 311).addBox(-1.5F, -6F, -1F, 3F, 6F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.5F, 0.4F, 0F, 0F, -0.47124F));
        root.addOrReplaceChild("glow_fan_2",
                CubeListBuilder.create()
                        .texOffs(486, 300).addBox(-1.5F, -7F, -1F, 3F, 7F, 2F),
                PartPose.offset(0F, 0.5F, 0F));
        root.addOrReplaceChild("glow_fan_3",
                CubeListBuilder.create()
                        .texOffs(250, 311).addBox(-1.5F, -6F, -1F, 3F, 6F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.5F, 0.4F, 0F, 0F, 0.47124F));
        root.addOrReplaceChild("glow_fan_4",
                CubeListBuilder.create()
                        .texOffs(216, 320).addBox(-1.5F, -5F, -1F, 3F, 5F, 2F),
                PartPose.offsetAndRotation(3.2F, 0.5F, 0F, 0F, 0F, 0.94248F));
        root.addOrReplaceChild("horn_vee_0",
                CubeListBuilder.create()
                        .texOffs(226, 320).addBox(-2.5F, -4F, -1.5F, 5F, 4F, 3F)
                        .texOffs(260, 311).addBox(-3F, -9F, -1.5F, 6F, 5F, 3F)
                        .texOffs(110, 327).addBox(-2F, -12F, -1.5F, 4F, 3F, 3F)
                        .texOffs(404, 327).addBox(-1F, -14F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.41888F));
        root.addOrReplaceChild("glow_vee_0",
                CubeListBuilder.create()
                        .texOffs(496, 300).addBox(-1.5F, -10F, -2.3F, 3F, 8F, 1F)
                        .texOffs(506, 193).addBox(-1F, -13F, -2.3F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(-5F, 4F, 1F, 0F, 0F, -0.41888F));
        root.addOrReplaceChild("horn_vee_1",
                CubeListBuilder.create()
                        .texOffs(242, 320).addBox(-2.5F, -4F, -1.5F, 5F, 4F, 3F)
                        .texOffs(278, 311).addBox(-3F, -9F, -1.5F, 6F, 5F, 3F)
                        .texOffs(124, 327).addBox(-2F, -12F, -1.5F, 4F, 3F, 3F)
                        .texOffs(414, 327).addBox(-1F, -14F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(5F, 4F, 1F, 0F, 0F, 0.41888F));
        root.addOrReplaceChild("glow_vee_1",
                CubeListBuilder.create()
                        .texOffs(504, 300).addBox(-1.5F, -10F, -2.3F, 3F, 8F, 1F)
                        .texOffs(102, 333).addBox(-1F, -13F, -2.3F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(5F, 4F, 1F, 0F, 0F, 0.41888F));
        root.addOrReplaceChild("glow_hoop_0",
                CubeListBuilder.create()
                        .texOffs(502, 174).addBox(-6F, -6F, -1.5F, 2F, 7F, 3F)
                        .texOffs(502, 211).addBox(4F, -6F, -1.5F, 2F, 7F, 3F)
                        .texOffs(424, 327).addBox(-5F, -7F, -1.5F, 2F, 2F, 3F)
                        .texOffs(434, 327).addBox(3F, -7F, -1.5F, 2F, 2F, 3F)
                        .texOffs(444, 327).addBox(-4F, -8F, -1.5F, 8F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_stair_0",
                CubeListBuilder.create()
                        .texOffs(466, 327).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(344, 333).addBox(-0.5F, -4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-6.5F, 3F, 0F));
        root.addOrReplaceChild("glow_stair_1",
                CubeListBuilder.create()
                        .texOffs(478, 327).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(348, 333).addBox(-0.5F, -4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("glow_stair_2",
                CubeListBuilder.create()
                        .texOffs(490, 327).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(352, 333).addBox(-0.5F, -4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(6.5F, -5F, 0F));
        root.addOrReplaceChild("glow_plume_0",
                CubeListBuilder.create()
                        .texOffs(44, 311).addBox(-2F, -3F, -3F, 4F, 3F, 6F)
                        .texOffs(258, 320).addBox(-3F, -3F, -2F, 6F, 3F, 4F),
                PartPose.offset(0F, 1F, 0F));
        root.addOrReplaceChild("glow_plume_1",
                CubeListBuilder.create()
                        .texOffs(362, 300).addBox(-3.5F, -3F, -3.5F, 7F, 3F, 7F)
                        .texOffs(296, 311).addBox(-4.5F, -3F, -2.5F, 9F, 3F, 5F),
                PartPose.offset(1.5F, -2F, 0F));
        root.addOrReplaceChild("glow_plume_2",
                CubeListBuilder.create()
                        .texOffs(390, 300).addBox(-2.5F, -3F, -3.5F, 5F, 3F, 7F)
                        .texOffs(324, 311).addBox(-3.5F, -3F, -2.5F, 7F, 3F, 5F),
                PartPose.offset(-1.5F, -5F, 0F));
        root.addOrReplaceChild("glow_plume_3",
                CubeListBuilder.create()
                        .texOffs(138, 327).addBox(-1F, -2F, -2F, 2F, 2F, 4F)
                        .texOffs(108, 333).addBox(-2F, -2F, -1F, 4F, 2F, 2F),
                PartPose.offset(1F, -8F, 0F));
        root.addOrReplaceChild("glow_spire_0",
                CubeListBuilder.create()
                        .texOffs(278, 320).addBox(-2F, -2F, -2F, 4F, 3F, 4F)
                        .texOffs(294, 320).addBox(-1.5F, -6F, -1.5F, 3F, 4F, 3F)
                        .texOffs(502, 327).addBox(-1F, -9F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_crown_0",
                CubeListBuilder.create()
                        .texOffs(306, 320).addBox(-1.5F, -1F, -2F, 3F, 3F, 4F)
                        .texOffs(150, 327).addBox(-2F, -3F, -2F, 4F, 2F, 4F)
                        .texOffs(0, 333).addBox(-1F, -5F, -1.5F, 2F, 2F, 3F)
                        .texOffs(120, 333).addBox(-0.5F, -7F, -1F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-8F, 0F, -1F, 0F, 0F, -0.5236F));
        root.addOrReplaceChild("glow_crown_1",
                CubeListBuilder.create()
                        .texOffs(320, 320).addBox(-2F, -1F, -2F, 4F, 3F, 4F)
                        .texOffs(348, 311).addBox(-2.5F, -5F, -2F, 5F, 4F, 4F)
                        .texOffs(10, 333).addBox(-1.5F, -7F, -1.5F, 3F, 2F, 3F)
                        .texOffs(126, 333).addBox(-1F, -9F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-4.5F, 0F, 1F, 0F, 0F, -0.20944F));
        root.addOrReplaceChild("glow_crown_2",
                CubeListBuilder.create()
                        .texOffs(336, 320).addBox(-2.5F, -1F, -2F, 5F, 3F, 4F)
                        .texOffs(414, 300).addBox(-3F, -7F, -2F, 6F, 6F, 4F)
                        .texOffs(22, 333).addBox(-2F, -9F, -1.5F, 4F, 2F, 3F)
                        .texOffs(134, 333).addBox(-1.5F, -11F, -1F, 3F, 2F, 2F),
                PartPose.offset(0F, 0F, -1F));
        root.addOrReplaceChild("glow_crown_3",
                CubeListBuilder.create()
                        .texOffs(354, 320).addBox(-2F, -1F, -2F, 4F, 3F, 4F)
                        .texOffs(370, 320).addBox(-2.5F, -4F, -2F, 5F, 3F, 4F)
                        .texOffs(36, 333).addBox(-1.5F, -6F, -1.5F, 3F, 2F, 3F)
                        .texOffs(144, 333).addBox(-1F, -8F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(5F, 0F, 1F, 0F, 0F, 0.24435F));
        root.addOrReplaceChild("glow_crown_4",
                CubeListBuilder.create()
                        .texOffs(388, 320).addBox(-1.5F, -1F, -2F, 3F, 3F, 4F)
                        .texOffs(166, 327).addBox(-2F, -3F, -2F, 4F, 2F, 4F)
                        .texOffs(48, 333).addBox(-1F, -5F, -1.5F, 2F, 2F, 3F)
                        .texOffs(152, 333).addBox(-0.5F, -7F, -1F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(8.5F, 0F, -1F, 0F, 0F, 0.55851F));
        root.addOrReplaceChild("glow_fin_0",
                CubeListBuilder.create()
                        .texOffs(502, 288).addBox(-2F, -4F, -1F, 2F, 8F, 2F)
                        .texOffs(486, 0).addBox(-4F, -6F, -1F, 2F, 11F, 2F)
                        .texOffs(502, 0).addBox(-6F, -7F, -1F, 2F, 10F, 2F)
                        .texOffs(64, 311).addBox(-8F, -8F, -1F, 2F, 7F, 2F),
                PartPose.offset(-8F, 7F, 1F));
        root.addOrReplaceChild("glow_fin_1",
                CubeListBuilder.create()
                        .texOffs(434, 300).addBox(0F, -4F, -1F, 2F, 8F, 2F)
                        .texOffs(494, 0).addBox(2F, -6F, -1F, 2F, 11F, 2F)
                        .texOffs(500, 32).addBox(4F, -7F, -1F, 2F, 10F, 2F)
                        .texOffs(72, 311).addBox(6F, -8F, -1F, 2F, 7F, 2F),
                PartPose.offset(8F, 7F, 1F));
        root.addOrReplaceChild("glow_fin_2",
                CubeListBuilder.create()
                        .texOffs(482, 193).addBox(-1.5F, -2F, -4.5F, 3F, 3F, 9F)
                        .texOffs(182, 327).addBox(-1F, -3F, -1.5F, 2F, 1F, 5F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("horn_cap_0",
                CubeListBuilder.create()
                        .texOffs(56, 84).addBox(-11F, -2F, -11F, 22F, 2F, 22F)
                        .texOffs(302, 153).addBox(-13F, -2F, -9F, 26F, 2F, 18F)
                        .texOffs(0, 32).addBox(-11F, -5F, -12F, 22F, 3F, 24F)
                        .texOffs(0, 153).addBox(-14F, -5F, -9F, 28F, 3F, 18F)
                        .texOffs(0, 131).addBox(-8F, -7F, -10F, 16F, 2F, 20F)
                        .texOffs(0, 244).addBox(-11F, -7F, -7F, 22F, 2F, 14F)
                        .texOffs(0, 260).addBox(-4F, -8F, -7F, 8F, 1F, 14F)
                        .texOffs(80, 311).addBox(-7F, -8F, -4F, 14F, 1F, 8F),
                PartPose.offset(0F, 3F, 0F));
        root.addOrReplaceChild("glow_cap_0",
                CubeListBuilder.create()
                        .texOffs(158, 333).addBox(-10.5F, -5F, -12.5F, 5F, 3F, 1F)
                        .texOffs(356, 333).addBox(-1F, -5F, -12.5F, 4F, 2F, 1F)
                        .texOffs(170, 333).addBox(7.5F, -4F, -12F, 3F, 2F, 2F)
                        .texOffs(366, 311).addBox(1F, -9F, -3F, 6F, 2F, 6F)
                        .texOffs(402, 320).addBox(-8.5F, -8F, -6.5F, 5F, 2F, 5F)
                        .texOffs(30, 338).addBox(-10F, 0F, -11F, 20F, 1F, 1F),
                PartPose.offset(0F, 3F, 0F));
        root.addOrReplaceChild("glow_grin_0",
                CubeListBuilder.create()
                        .texOffs(422, 320).addBox(-2F, -2F, -2F, 4F, 3F, 4F)
                        .texOffs(196, 327).addBox(-0.5F, -5F, -1.5F, 3F, 3F, 3F)
                        .texOffs(180, 333).addBox(1.5F, -6F, -1F, 3F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_grin_1",
                CubeListBuilder.create()
                        .texOffs(366, 333).addBox(-3F, -2F, -0.5F, 3F, 2F, 1F)
                        .texOffs(374, 333).addBox(-6F, -3F, -0.5F, 3F, 2F, 1F)
                        .texOffs(382, 333).addBox(-8F, -4F, -0.5F, 2F, 2F, 1F),
                PartPose.offset(0F, 13F, -8F));
        root.addOrReplaceChild("glow_grin_2",
                CubeListBuilder.create()
                        .texOffs(388, 333).addBox(0F, -2F, -0.5F, 3F, 2F, 1F)
                        .texOffs(396, 333).addBox(3F, -3F, -0.5F, 3F, 2F, 1F)
                        .texOffs(404, 333).addBox(6F, -4F, -0.5F, 2F, 2F, 1F),
                PartPose.offset(0F, 13F, -8F));
        root.addOrReplaceChild("glow_croak_0",
                CubeListBuilder.create()
                        .texOffs(390, 311).addBox(-2F, -2F, -3F, 4F, 2F, 6F)
                        .texOffs(208, 327).addBox(-3F, -2F, -2F, 6F, 2F, 4F),
                PartPose.offset(-7F, -4F, -1F));
        root.addOrReplaceChild("glow_croak_1",
                CubeListBuilder.create()
                        .texOffs(410, 311).addBox(-2F, -2F, -3F, 4F, 2F, 6F)
                        .texOffs(228, 327).addBox(-3F, -2F, -2F, 6F, 2F, 4F),
                PartPose.offset(7F, -4F, -1F));
        root.addOrReplaceChild("glow_tear_0",
                CubeListBuilder.create()
                        .texOffs(438, 320).addBox(-1.5F, -3F, -1.5F, 3F, 4F, 3F)
                        .texOffs(58, 333).addBox(-0.5F, -4F, -1.5F, 5F, 2F, 3F)
                        .texOffs(248, 327).addBox(3.5F, -3F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -2F, 0F));
        root.addOrReplaceChild("glow_tear_1",
                CubeListBuilder.create()
                        .texOffs(502, 333).addBox(-0.5F, 1F, -0.5F, 1F, 1F, 1F)
                        .texOffs(260, 327).addBox(-1.5F, 2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(5F, -2F, 0F));
        root.addOrReplaceChild("glow_coal_0",
                CubeListBuilder.create()
                        .texOffs(410, 333).addBox(-9.5F, 2F, -8.6F, 1F, 2F, 1F)
                        .texOffs(508, 32).addBox(-8.5F, 3F, -8.6F, 1F, 3F, 1F)
                        .texOffs(414, 333).addBox(-9.5F, 6F, -8.6F, 1F, 2F, 1F)
                        .texOffs(508, 84).addBox(-8.5F, 8F, -8.6F, 1F, 3F, 1F)
                        .texOffs(506, 333).addBox(-10.5F, 6F, -8.6F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_coal_1",
                CubeListBuilder.create()
                        .texOffs(190, 333).addBox(-0.5F, 1F, -8.6F, 1F, 3F, 1F)
                        .texOffs(418, 333).addBox(0.5F, 4F, -8.6F, 1F, 2F, 1F)
                        .texOffs(422, 333).addBox(-0.5F, 6F, -8.6F, 1F, 2F, 1F)
                        .texOffs(72, 338).addBox(0F, 0F, -8.1F, 2F, 1F, 1F)
                        .texOffs(78, 338).addBox(-2F, 9F, -8.6F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_coal_2",
                CubeListBuilder.create()
                        .texOffs(426, 333).addBox(8.5F, 3F, -8.6F, 1F, 2F, 1F)
                        .texOffs(194, 333).addBox(7.5F, 5F, -8.6F, 1F, 3F, 1F)
                        .texOffs(198, 333).addBox(8.5F, 8F, -8.6F, 1F, 3F, 1F)
                        .texOffs(84, 338).addBox(9.5F, 7F, -8.6F, 1F, 1F, 1F)
                        .texOffs(88, 338).addBox(6.5F, 5F, -8.6F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_coal_3",
                CubeListBuilder.create()
                        .texOffs(450, 320).addBox(-6F, -2F, -2F, 4F, 3F, 4F)
                        .texOffs(202, 333).addBox(-6F, -4F, -1F, 2F, 2F, 2F)
                        .texOffs(272, 327).addBox(3.5F, -1F, -0.5F, 3F, 3F, 3F)
                        .texOffs(74, 333).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_twin_0",
                CubeListBuilder.create()
                        .texOffs(430, 311).addBox(-2F, -3F, -2F, 4F, 4F, 4F)
                        .texOffs(284, 327).addBox(-3F, -5F, -2F, 4F, 2F, 4F)
                        .texOffs(300, 327).addBox(-5F, -7F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(-4.5F, 1F, 0F));
        root.addOrReplaceChild("glow_twin_1",
                CubeListBuilder.create()
                        .texOffs(446, 311).addBox(-2F, -3F, -2F, 4F, 4F, 4F)
                        .texOffs(314, 327).addBox(-1F, -5F, -2F, 4F, 2F, 4F)
                        .texOffs(330, 327).addBox(1F, -7F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(4.5F, 1F, 0F));
        root.addOrReplaceChild("glow_drift_0",
                CubeListBuilder.create()
                        .texOffs(44, 260).addBox(-5F, -1F, -6F, 10F, 3F, 12F)
                        .texOffs(208, 300).addBox(-7F, -1F, -4F, 14F, 3F, 8F)
                        .texOffs(442, 300).addBox(-3F, -3F, -4F, 6F, 2F, 8F)
                        .texOffs(344, 327).addBox(-5F, -3F, -2F, 10F, 2F, 4F)
                        .texOffs(462, 311).addBox(-2F, -5F, -3F, 4F, 2F, 6F)
                        .texOffs(372, 327).addBox(-3F, -5F, -2F, 6F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("glow_drift_1",
                CubeListBuilder.create()
                        .texOffs(92, 338).addBox(-1.5F, 0F, -0.5F, 3F, 1F, 1F)
                        .texOffs(210, 333).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-9F, -3F, -2F));
        root.addOrReplaceChild("glow_drift_2",
                CubeListBuilder.create()
                        .texOffs(100, 338).addBox(-1.5F, 0F, -0.5F, 3F, 1F, 1F)
                        .texOffs(214, 333).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(9F, -5F, -2F));
        root.addOrReplaceChild("glow_drift_3",
                CubeListBuilder.create()
                        .texOffs(108, 338).addBox(-1.5F, 0F, -0.5F, 3F, 1F, 1F)
                        .texOffs(218, 333).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(3F, -8F, -2F));
        root.addOrReplaceChild("eye",
                CubeListBuilder.create()
                        .texOffs(466, 320).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("pupil",
                CubeListBuilder.create()
                        .texOffs(506, 153).addBox(-1F, -2F, -0.5F, 2F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("mouth",
                CubeListBuilder.create()
                        .texOffs(222, 333).addBox(-2F, -2F, -0.5F, 4F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(476, 320).addBox(-2F, 0F, -0.5F, 4F, 6F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("bubble",
                CubeListBuilder.create()
                        .texOffs(392, 327).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("smoke",
                CubeListBuilder.create()
                        .texOffs(482, 311).addBox(-4.5F, -3.5F, -0.5F, 9F, 7F, 1F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("mote",
                CubeListBuilder.create()
                        .texOffs(232, 333).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("paw",
                CubeListBuilder.create()
                        .texOffs(124, 311).addBox(-2F, 0F, -2.5F, 4F, 6F, 3F)
                        .texOffs(240, 333).addBox(-1F, 6F, -2.5F, 2F, 1F, 3F),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
