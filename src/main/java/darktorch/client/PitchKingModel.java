package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PitchKingModel extends EntityModel<LivingEntityRenderState> {
    public PitchKingModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition spine_low = root.addOrReplaceChild("spine_low",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 24F, 17F, 0.0F, 0.0F, 0.0F));
        PartDefinition spine_high = spine_low.addOrReplaceChild("spine_high",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -24F, -4F, 0.0F, 0.0F, 0.0F));
        spine_low.addOrReplaceChild("belly",
                CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -9.0F, -5.5F, 12F, 18F, 11F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.20944F, 0.0F, 0.0F));
        spine_low.addOrReplaceChild("loin",
                CubeListBuilder.create().texOffs(198, 0).addBox(-7.0F, -6.5F, -6.0F, 14F, 13F, 12F),
                PartPose.offsetAndRotation(0F, -14F, 1F, -0.15708F, 0.0F, 0.0F));
        spine_low.addOrReplaceChild("haunch",
                CubeListBuilder.create().texOffs(84, 29).addBox(-7.5F, -5.5F, -6.5F, 15F, 11F, 13F),
                PartPose.offsetAndRotation(0F, -20F, -1F, -0.59341F, 0.0F, 0.0F));
        spine_high.addOrReplaceChild("hump",
                CubeListBuilder.create().texOffs(114, 76).addBox(-4.0F, -4.0F, -6.0F, 8F, 8F, 12F),
                PartPose.offsetAndRotation(0F, -6F, -3F, -0.20944F, 0.0F, 0.0F));
        spine_high.addOrReplaceChild("vault",
                CubeListBuilder.create().texOffs(76, 0).addBox(-6.5F, -6.5F, -7.5F, 13F, 13F, 15F),
                PartPose.offsetAndRotation(0F, -1F, -4F, -0.31416F, 0.0F, 0.0F));
        spine_high.addOrReplaceChild("chest",
                CubeListBuilder.create().texOffs(0, 29).addBox(-8.5F, -7.0F, -5.5F, 17F, 14F, 11F),
                PartPose.offsetAndRotation(0F, 2F, -10F, 0.24435F, 0.0F, 0.0F));
        spine_high.addOrReplaceChild("sternum",
                CubeListBuilder.create().texOffs(148, 97).addBox(-2.5F, -5.5F, -3.0F, 5F, 11F, 6F),
                PartPose.offsetAndRotation(0F, 6F, -12F, 0.41888F, 0.0F, 0.0F));
        spine_low.addOrReplaceChild("knuckle0",
                CubeListBuilder.create().texOffs(156, 131).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -5F, 6F, 0.12217F, 0.0F, 0.06981F));
        spine_low.addOrReplaceChild("knuckle1",
                CubeListBuilder.create().texOffs(156, 131).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -10F, 7F, 0.0F, 0.0F, -0.06981F));
        spine_low.addOrReplaceChild("knuckle2",
                CubeListBuilder.create().texOffs(156, 131).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -15F, 7F, -0.20944F, 0.0F, 0.06981F));
        spine_low.addOrReplaceChild("knuckle3",
                CubeListBuilder.create().texOffs(156, 131).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -20F, 6F, -0.47124F, 0.0F, -0.06981F));
        spine_low.addOrReplaceChild("knuckle4",
                CubeListBuilder.create().texOffs(156, 131).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -25F, 5F, -0.7854F, 0.0F, 0.06981F));
        spine_high.addOrReplaceChild("knuckle5",
                CubeListBuilder.create().texOffs(156, 131).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -6F, 6F, -1.01229F, 0.0F, -0.06981F));
        spine_high.addOrReplaceChild("knuckle6",
                CubeListBuilder.create().texOffs(156, 131).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -9F, 2F, -1.29154F, 0.0F, 0.06981F));
        spine_high.addOrReplaceChild("knuckle7",
                CubeListBuilder.create().texOffs(156, 131).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -11F, -2F, -1.51844F, 0.0F, -0.06981F));
        spine_high.addOrReplaceChild("knuckle8",
                CubeListBuilder.create().texOffs(156, 131).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -11F, -6F, -1.69297F, 0.0F, 0.06981F));
        spine_high.addOrReplaceChild("knuckle9",
                CubeListBuilder.create().texOffs(156, 131).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -9F, -10F, -2.02458F, 0.0F, -0.06981F));
        spine_low.addOrReplaceChild("flank_left",
                CubeListBuilder.create().texOffs(168, 0).addBox(-2.5F, -8.0F, -5.0F, 5F, 16F, 10F),
                PartPose.offsetAndRotation(6F, -13F, 0F, -0.06981F, 0.20944F, 0.22689F));
        spine_high.addOrReplaceChild("cage_left",
                CubeListBuilder.create().texOffs(132, 0).addBox(-2.5F, -7.0F, -6.5F, 5F, 14F, 13F),
                PartPose.offsetAndRotation(8F, 3F, -5F, -0.20944F, -0.13963F, 0.13963F));
        spine_high.addOrReplaceChild("rib0_left",
                CubeListBuilder.create().texOffs(0, 116).addBox(-1.5F, -1.0F, -6.5F, 3F, 2F, 13F),
                PartPose.offsetAndRotation(9.2F, -1.0F, -6.0F, 0.36652F, -0.12217F, 0.19199F));
        spine_high.addOrReplaceChild("rib1_left",
                CubeListBuilder.create().texOffs(162, 116).addBox(-1.5F, -1.0F, -6.0F, 3F, 2F, 12F),
                PartPose.offsetAndRotation(8.93F, 1.75F, -5.35F, 0.40143F, -0.12217F, 0.19199F));
        spine_high.addOrReplaceChild("rib2_left",
                CubeListBuilder.create().texOffs(0, 131).addBox(-1.5F, -1.0F, -5.5F, 3F, 2F, 11F),
                PartPose.offsetAndRotation(8.66F, 4.5F, -4.7F, 0.43633F, -0.12217F, 0.19199F));
        spine_high.addOrReplaceChild("rib3_left",
                CubeListBuilder.create().texOffs(50, 131).addBox(-1.5F, -1.0F, -5.0F, 3F, 2F, 10F),
                PartPose.offsetAndRotation(8.39F, 7.25F, -4.05F, 0.47124F, -0.12217F, 0.19199F));
        spine_high.addOrReplaceChild("rib4_left",
                CubeListBuilder.create().texOffs(102, 131).addBox(-1.5F, -1.0F, -4.5F, 3F, 2F, 9F),
                PartPose.offsetAndRotation(8.12F, 10.0F, -3.4F, 0.50615F, -0.12217F, 0.19199F));
        spine_high.addOrReplaceChild("blade_left",
                CubeListBuilder.create().texOffs(34, 97).addBox(-4.0F, -2.5F, -6.5F, 8F, 5F, 13F),
                PartPose.offsetAndRotation(6.7F, -5.6F, -5F, -0.12217F, 0.40143F, 0.50615F));
        spine_high.addOrReplaceChild("ridge_left",
                CubeListBuilder.create().texOffs(32, 116).addBox(-1.5F, -1.5F, -6.0F, 3F, 3F, 12F),
                PartPose.offsetAndRotation(7F, -7.6F, -6F, 0.13963F, 0.45379F, 0.31416F));
        PartDefinition shoulder_left = spine_high.addOrReplaceChild("shoulder_left",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(11F, 0F, -12F, 0.0F, 0.0F, 0.0F));
        shoulder_left.addOrReplaceChild("slope_left",
                CubeListBuilder.create().texOffs(122, 116).addBox(-5.5F, -3.0F, -4.5F, 11F, 6F, 9F),
                PartPose.offsetAndRotation(-3F, -2F, 0F, 0.12217F, 0.15708F, 0.40143F));
        shoulder_left.addOrReplaceChild("cap_left",
                CubeListBuilder.create().texOffs(154, 76).addBox(-4.5F, -5.0F, -5.0F, 9F, 10F, 10F),
                PartPose.offsetAndRotation(1.25F, 0.5F, 0F, 0.24435F, 0.2618F, 0.57596F));
        shoulder_left.addOrReplaceChild("deltoid_left",
                CubeListBuilder.create().texOffs(0, 97).addBox(-4.0F, -5.0F, -4.5F, 8F, 10F, 9F),
                PartPose.offsetAndRotation(3.1F, 2F, -0.6F, -0.27925F, -0.17453F, 0.24435F));
        PartDefinition arm_left = shoulder_left.addOrReplaceChild("arm_left",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(1.2F, 2F, -1F, -0.20944F, 0.0F, -0.20944F));
        arm_left.addOrReplaceChild("biceps_left",
                CubeListBuilder.create().texOffs(32, 150).addBox(-3.0F, -6.5F, -3.0F, 6F, 13F, 6F),
                PartPose.offsetAndRotation(0F, 6F, -1F, -0.06981F, 0.15708F, -0.03491F));
        arm_left.addOrReplaceChild("triceps_left",
                CubeListBuilder.create().texOffs(56, 150).addBox(-2.5F, -6.5F, -2.5F, 5F, 13F, 5F),
                PartPose.offsetAndRotation(0.1F, 6F, 1F, 0.05236F, -0.17453F, 0.06981F));
        arm_left.addOrReplaceChild("elbow_left",
                CubeListBuilder.create().texOffs(184, 150).addBox(-2.5F, -3.0F, -3.0F, 5F, 6F, 6F),
                PartPose.offsetAndRotation(0.8F, 12F, 0.2F, -0.33161F, 0.20944F, 0.24435F));
        arm_left.addOrReplaceChild("forearm_left",
                CubeListBuilder.create().texOffs(14, 150).addBox(-2.0F, -8.0F, -2.5F, 4F, 16F, 5F),
                PartPose.offsetAndRotation(-3.7F, 17F, -4F, -0.59341F, 0.0F, 0.62832F));
        PartDefinition hand_left = arm_left.addOrReplaceChild("hand_left",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-8F, 22F, -9F, 0.20944F, 0.0F, 0.20944F));
        hand_left.addOrReplaceChild("palm_left",
                CubeListBuilder.create().texOffs(18, 171).addBox(-3.5F, -1.5F, -3.0F, 7F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.20944F, 0.15708F, 0.06981F));
        hand_left.addOrReplaceChild("digit0_left",
                CubeListBuilder.create().texOffs(114, 171).addBox(-0.5F, -1.0F, -3.0F, 1F, 2F, 6F),
                PartPose.offsetAndRotation(-3.4F, 0.65F, -3.4F, 0.13963F, 0.48869F, 0.0F));
        hand_left.addOrReplaceChild("digit1_left",
                CubeListBuilder.create().texOffs(48, 171).addBox(-0.5F, -1.0F, -3.5F, 1F, 2F, 7F),
                PartPose.offsetAndRotation(-1.7F, 0.65F, -4.05F, 0.13963F, 0.24435F, 0.0F));
        hand_left.addOrReplaceChild("digit2_left",
                CubeListBuilder.create().texOffs(226, 150).addBox(-0.5F, -1.0F, -4.0F, 1F, 2F, 8F),
                PartPose.offsetAndRotation(0.0F, 0.65F, -4.7F, 0.13963F, 0.0F, 0.0F));
        hand_left.addOrReplaceChild("digit3_left",
                CubeListBuilder.create().texOffs(48, 171).addBox(-0.5F, -1.0F, -3.5F, 1F, 2F, 7F),
                PartPose.offsetAndRotation(1.7F, 0.65F, -4.05F, 0.13963F, -0.24435F, 0.0F));
        hand_left.addOrReplaceChild("digit4_left",
                CubeListBuilder.create().texOffs(114, 171).addBox(-0.5F, -1.0F, -3.0F, 1F, 2F, 6F),
                PartPose.offsetAndRotation(3.4F, 0.65F, -3.4F, 0.13963F, -0.48869F, 0.0F));
        arm_left.addOrReplaceChild("trail_left",
                CubeListBuilder.create().texOffs(106, 76).addBox(-1.0F, 0.0F, -1.0F, 2F, 18F, 2F),
                PartPose.offsetAndRotation(-3.2F, 8F, 2F, 0.31416F, 0.0F, -0.03491F));
        arm_left.addOrReplaceChild("thread_left",
                CubeListBuilder.create().texOffs(170, 97).addBox(-0.5F, 0.0F, -0.5F, 1F, 16F, 1F),
                PartPose.offsetAndRotation(3.4F, 11F, 1F, 0.29671F, 0.0F, 0.10472F));
        PartDefinition mount_left = shoulder_left.addOrReplaceChild("mount_left",
                CubeListBuilder.create().texOffs(172, 131).addBox(-2.5F, -1.5F, -2.5F, 5F, 3F, 5F),
                PartPose.offsetAndRotation(3.5F, -4F, 0.5F, 0.0F, 0.0F, 0.43633F));
        mount_left.addOrReplaceChild("nail_left",
                CubeListBuilder.create().texOffs(228, 131).addBox(-1.5F, -2.0F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -2F, 0F, 0.0F, 0.0F, 0.0F));
        mount_left.addOrReplaceChild("headIron_left",
                CubeListBuilder.create().texOffs(0, 144).addBox(-2.0F, -1.0F, -2.0F, 4F, 2F, 4F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.0F, 0.0F, 0.0F));
        mount_left.addOrReplaceChild("link_left",
                CubeListBuilder.create().texOffs(212, 131).addBox(-0.5F, -2.0F, -1.5F, 1F, 4F, 3F),
                PartPose.offsetAndRotation(2.7F, 0.2F, -2.3F, 0.17453F, 0.69813F, -0.45379F));
        mount_left.addOrReplaceChild("broken_left",
                CubeListBuilder.create().texOffs(16, 144).addBox(-1.5F, -2.0F, -0.5F, 3F, 4F, 1F),
                PartPose.offsetAndRotation(3.5F, 3F, -3F, -0.13963F, 0.45379F, -0.2618F));
        spine_low.addOrReplaceChild("flank_right",
                CubeListBuilder.create().texOffs(168, 0).addBox(-2.5F, -8.0F, -5.0F, 5F, 16F, 10F),
                PartPose.offsetAndRotation(-6F, -13F, 0F, -0.06981F, -0.20944F, -0.22689F));
        spine_high.addOrReplaceChild("cage_right",
                CubeListBuilder.create().texOffs(132, 0).addBox(-2.5F, -7.0F, -6.5F, 5F, 14F, 13F),
                PartPose.offsetAndRotation(-8F, 3F, -5F, -0.20944F, 0.13963F, -0.13963F));
        spine_high.addOrReplaceChild("rib0_right",
                CubeListBuilder.create().texOffs(0, 116).addBox(-1.5F, -1.0F, -6.5F, 3F, 2F, 13F),
                PartPose.offsetAndRotation(-9.2F, -1.0F, -6.0F, 0.36652F, 0.12217F, -0.19199F));
        spine_high.addOrReplaceChild("rib1_right",
                CubeListBuilder.create().texOffs(162, 116).addBox(-1.5F, -1.0F, -6.0F, 3F, 2F, 12F),
                PartPose.offsetAndRotation(-8.93F, 1.75F, -5.35F, 0.40143F, 0.12217F, -0.19199F));
        spine_high.addOrReplaceChild("rib2_right",
                CubeListBuilder.create().texOffs(0, 131).addBox(-1.5F, -1.0F, -5.5F, 3F, 2F, 11F),
                PartPose.offsetAndRotation(-8.66F, 4.5F, -4.7F, 0.43633F, 0.12217F, -0.19199F));
        spine_high.addOrReplaceChild("rib3_right",
                CubeListBuilder.create().texOffs(50, 131).addBox(-1.5F, -1.0F, -5.0F, 3F, 2F, 10F),
                PartPose.offsetAndRotation(-8.39F, 7.25F, -4.05F, 0.47124F, 0.12217F, -0.19199F));
        spine_high.addOrReplaceChild("rib4_right",
                CubeListBuilder.create().texOffs(102, 131).addBox(-1.5F, -1.0F, -4.5F, 3F, 2F, 9F),
                PartPose.offsetAndRotation(-8.12F, 10.0F, -3.4F, 0.50615F, 0.12217F, -0.19199F));
        spine_high.addOrReplaceChild("blade_right",
                CubeListBuilder.create().texOffs(34, 97).addBox(-4.0F, -2.5F, -6.5F, 8F, 5F, 13F),
                PartPose.offsetAndRotation(-6.7F, -5.6F, -5F, -0.12217F, -0.40143F, -0.50615F));
        spine_high.addOrReplaceChild("ridge_right",
                CubeListBuilder.create().texOffs(32, 116).addBox(-1.5F, -1.5F, -6.0F, 3F, 3F, 12F),
                PartPose.offsetAndRotation(-7F, -7.6F, -6F, 0.13963F, -0.45379F, -0.31416F));
        PartDefinition shoulder_right = spine_high.addOrReplaceChild("shoulder_right",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-11F, 1F, -12F, 0.0F, 0.0F, 0.0F));
        shoulder_right.addOrReplaceChild("slope_right",
                CubeListBuilder.create().texOffs(122, 116).addBox(-5.5F, -3.0F, -4.5F, 11F, 6F, 9F),
                PartPose.offsetAndRotation(3F, -2F, 0F, 0.12217F, -0.15708F, -0.40143F));
        shoulder_right.addOrReplaceChild("cap_right",
                CubeListBuilder.create().texOffs(154, 76).addBox(-4.5F, -5.0F, -5.0F, 9F, 10F, 10F),
                PartPose.offsetAndRotation(-1.25F, 0.5F, 0F, 0.24435F, -0.2618F, -0.57596F));
        shoulder_right.addOrReplaceChild("deltoid_right",
                CubeListBuilder.create().texOffs(0, 97).addBox(-4.0F, -5.0F, -4.5F, 8F, 10F, 9F),
                PartPose.offsetAndRotation(-3.1F, 2F, -0.6F, -0.27925F, 0.17453F, -0.24435F));
        PartDefinition arm_right = shoulder_right.addOrReplaceChild("arm_right",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-1.2F, 2F, -1F, -0.15708F, 0.0F, 0.20944F));
        arm_right.addOrReplaceChild("biceps_right",
                CubeListBuilder.create().texOffs(32, 150).addBox(-3.0F, -6.5F, -3.0F, 6F, 13F, 6F),
                PartPose.offsetAndRotation(0F, 6F, -1F, -0.06981F, -0.15708F, 0.03491F));
        arm_right.addOrReplaceChild("triceps_right",
                CubeListBuilder.create().texOffs(56, 150).addBox(-2.5F, -6.5F, -2.5F, 5F, 13F, 5F),
                PartPose.offsetAndRotation(-0.1F, 6F, 1F, 0.05236F, 0.17453F, -0.06981F));
        arm_right.addOrReplaceChild("elbow_right",
                CubeListBuilder.create().texOffs(184, 150).addBox(-2.5F, -3.0F, -3.0F, 5F, 6F, 6F),
                PartPose.offsetAndRotation(-0.8F, 12F, 0.2F, -0.33161F, -0.20944F, -0.24435F));
        arm_right.addOrReplaceChild("forearm_right",
                CubeListBuilder.create().texOffs(14, 150).addBox(-2.0F, -8.0F, -2.5F, 4F, 16F, 5F),
                PartPose.offsetAndRotation(3.7F, 17F, -4F, -0.59341F, 0.0F, -0.62832F));
        PartDefinition hand_right = arm_right.addOrReplaceChild("hand_right",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(8F, 20.4F, -9F, 0.15708F, 0.0F, -0.20944F));
        hand_right.addOrReplaceChild("palm_right",
                CubeListBuilder.create().texOffs(18, 171).addBox(-3.5F, -1.5F, -3.0F, 7F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.20944F, -0.15708F, -0.06981F));
        hand_right.addOrReplaceChild("digit0_right",
                CubeListBuilder.create().texOffs(114, 171).addBox(-0.5F, -1.0F, -3.0F, 1F, 2F, 6F),
                PartPose.offsetAndRotation(3.4F, 0.65F, -3.4F, 0.13963F, -0.48869F, 0.0F));
        hand_right.addOrReplaceChild("digit1_right",
                CubeListBuilder.create().texOffs(48, 171).addBox(-0.5F, -1.0F, -3.5F, 1F, 2F, 7F),
                PartPose.offsetAndRotation(1.7F, 0.65F, -4.05F, 0.13963F, -0.24435F, 0.0F));
        hand_right.addOrReplaceChild("digit2_right",
                CubeListBuilder.create().texOffs(226, 150).addBox(-0.5F, -1.0F, -4.0F, 1F, 2F, 8F),
                PartPose.offsetAndRotation(-0.0F, 0.65F, -4.7F, 0.13963F, 0.0F, 0.0F));
        hand_right.addOrReplaceChild("digit3_right",
                CubeListBuilder.create().texOffs(48, 171).addBox(-0.5F, -1.0F, -3.5F, 1F, 2F, 7F),
                PartPose.offsetAndRotation(-1.7F, 0.65F, -4.05F, 0.13963F, 0.24435F, 0.0F));
        hand_right.addOrReplaceChild("digit4_right",
                CubeListBuilder.create().texOffs(114, 171).addBox(-0.5F, -1.0F, -3.0F, 1F, 2F, 6F),
                PartPose.offsetAndRotation(-3.4F, 0.65F, -3.4F, 0.13963F, 0.48869F, 0.0F));
        arm_right.addOrReplaceChild("trail_right",
                CubeListBuilder.create().texOffs(106, 76).addBox(-1.0F, 0.0F, -1.0F, 2F, 18F, 2F),
                PartPose.offsetAndRotation(3.2F, 8F, 2F, 0.31416F, 0.0F, 0.03491F));
        arm_right.addOrReplaceChild("thread_right",
                CubeListBuilder.create().texOffs(170, 97).addBox(-0.5F, 0.0F, -0.5F, 1F, 16F, 1F),
                PartPose.offsetAndRotation(-3.4F, 11F, 1F, 0.29671F, 0.0F, -0.10472F));
        PartDefinition mount_right = shoulder_right.addOrReplaceChild("mount_right",
                CubeListBuilder.create().texOffs(172, 131).addBox(-2.5F, -1.5F, -2.5F, 5F, 3F, 5F),
                PartPose.offsetAndRotation(-3.5F, -4F, 0.5F, 0.0F, 0.0F, -0.43633F));
        mount_right.addOrReplaceChild("nail_right",
                CubeListBuilder.create().texOffs(228, 131).addBox(-1.5F, -2.0F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -2F, 0F, 0.0F, 0.0F, 0.0F));
        mount_right.addOrReplaceChild("headIron_right",
                CubeListBuilder.create().texOffs(0, 144).addBox(-2.0F, -1.0F, -2.0F, 4F, 2F, 4F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.0F, 0.0F, 0.0F));
        mount_right.addOrReplaceChild("link_right",
                CubeListBuilder.create().texOffs(212, 131).addBox(-0.5F, -2.0F, -1.5F, 1F, 4F, 3F),
                PartPose.offsetAndRotation(-2.7F, 0.2F, -2.3F, 0.17453F, -0.69813F, 0.45379F));
        mount_right.addOrReplaceChild("broken_right",
                CubeListBuilder.create().texOffs(16, 144).addBox(-1.5F, -2.0F, -0.5F, 3F, 4F, 1F),
                PartPose.offsetAndRotation(-3.5F, 3F, -3F, -0.13963F, -0.45379F, 0.2618F));
        PartDefinition neck = spine_high.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(192, 76).addBox(-5.0F, -5.0F, -8.0F, 10F, 10F, 10F),
                PartPose.offsetAndRotation(0F, 0F, -15F, 0.66323F, 0.0F, 0.0F));
        neck.addOrReplaceChild("nape",
                CubeListBuilder.create().texOffs(174, 97).addBox(-4.0F, -2.5F, -5.0F, 8F, 5F, 10F),
                PartPose.offsetAndRotation(0F, -4F, -2F, -0.17453F, 0.0F, 0.0F));
        neck.addOrReplaceChild("brand",
                CubeListBuilder.create().texOffs(192, 116).addBox(-5.5F, -5.5F, -1.0F, 11F, 11F, 2F),
                PartPose.offsetAndRotation(0F, 0F, -6F, 0.0F, 0.0F, 0.0F));
        neck.addOrReplaceChild("collar",
                CubeListBuilder.create().texOffs(210, 97).addBox(-6.0F, -6.0F, -1.5F, 12F, 12F, 3F),
                PartPose.offsetAndRotation(0F, 0F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(76, 150).addBox(-4.5F, -6.0F, -8.0F, 9F, 10F, 8F),
                PartPose.offsetAndRotation(0F, 0F, -9F, 0.8203F, 0.0F, -0.10472F));
        head.addOrReplaceChild("occiput",
                CubeListBuilder.create().texOffs(156, 150).addBox(-4.0F, -3.5F, -3.0F, 8F, 7F, 6F),
                PartPose.offsetAndRotation(0F, -3F, -0.3F, 0.41888F, 0.0F, 0.0F));
        head.addOrReplaceChild("scalp",
                CubeListBuilder.create().texOffs(126, 150).addBox(-3.5F, -2.5F, -4.0F, 7F, 5F, 8F),
                PartPose.offsetAndRotation(0F, -5F, -4F, 0.12217F, 0.0F, 0.0F));
        head.addOrReplaceChild("bridge",
                CubeListBuilder.create().texOffs(150, 171).addBox(-0.5F, -1.5F, -1.0F, 1F, 3F, 2F),
                PartPose.offsetAndRotation(-0.2F, 0F, -8.5F, -0.13963F, 0.0F, 0.15708F));
        head.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(14, 181).addBox(-1.0F, -0.5F, -1.0F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0.32F, 1.34F, -9F, -0.20944F, 0.15708F, 0.31416F));
        head.addOrReplaceChild("lip",
                CubeListBuilder.create().texOffs(0, 181).addBox(-2.5F, -0.5F, -1.0F, 5F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 3.25F, -8F, 0.06981F, 0.0F, -0.05236F));
        head.addOrReplaceChild("throat",
                CubeListBuilder.create().texOffs(0, 171).addBox(-3.0F, -3.5F, -1.5F, 6F, 7F, 3F),
                PartPose.offsetAndRotation(0F, 5F, -3.7F, 0.15708F, 0.0F, 0.0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(88, 171).addBox(-3.5F, 0.4F, -6.0F, 7F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 3F, -2.9F, 0.0F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("chin",
                CubeListBuilder.create().texOffs(128, 171).addBox(-2.5F, -1.5F, -1.5F, 5F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 2F, -5.5F, -0.19199F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("beard",
                CubeListBuilder.create().texOffs(218, 116).addBox(-0.5F, 0.0F, -0.5F, 1F, 12F, 1F),
                PartPose.offsetAndRotation(2F, 3F, -5F, -1.48353F, 0.0F, 0.10472F));
        head.addOrReplaceChild("veil",
                CubeListBuilder.create().texOffs(206, 150).addBox(-4.5F, 0.0F, -0.5F, 9F, 10F, 1F),
                PartPose.offsetAndRotation(0F, -4F, -10.25F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("brow_left",
                CubeListBuilder.create().texOffs(172, 171).addBox(-2.0F, -1.0F, -1.0F, 4F, 2F, 2F),
                PartPose.offsetAndRotation(2.34F, -2.15F, -8F, 0.0F, 0.0F, 0.19199F));
        head.addOrReplaceChild("lock_left",
                CubeListBuilder.create().texOffs(116, 150).addBox(-1.0F, -0.5F, -1.5F, 2F, 15F, 3F),
                PartPose.offsetAndRotation(4.8F, -2F, -6F, -1.48353F, 0.0F, -0.05236F));
        head.addOrReplaceChild("mane_left",
                CubeListBuilder.create().texOffs(0, 150).addBox(-1.5F, 0.5F, -2.0F, 3F, 17F, 4F),
                PartPose.offsetAndRotation(4.6F, -2F, -2F, -1.41372F, 0.0F, -0.06981F));
        head.addOrReplaceChild("wisp_left",
                CubeListBuilder.create().texOffs(110, 150).addBox(-0.5F, 1.0F, -1.0F, 1F, 16F, 2F),
                PartPose.offsetAndRotation(5.4F, -2F, -4F, -1.58825F, 0.0F, 0.01745F));
        head.addOrReplaceChild("hollow_left",
                CubeListBuilder.create().texOffs(224, 171).addBox(-1.0F, -1.5F, -0.5F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(3.55F, 2.6F, -7.7F, -0.08727F, 0.2618F, 0.2618F));
        head.addOrReplaceChild("hinge_left",
                CubeListBuilder.create().texOffs(64, 171).addBox(-0.5F, -3.0F, -1.5F, 1F, 6F, 3F),
                PartPose.offsetAndRotation(3.35F, 5F, -4F, -0.12217F, 0.12217F, 0.13963F));
        head.addOrReplaceChild("brow_right",
                CubeListBuilder.create().texOffs(172, 171).addBox(-2.0F, -1.0F, -1.0F, 4F, 2F, 2F),
                PartPose.offsetAndRotation(-2.34F, -2.15F, -8F, 0.0F, 0.0F, -0.19199F));
        head.addOrReplaceChild("lock_right",
                CubeListBuilder.create().texOffs(116, 150).addBox(-1.0F, -0.5F, -1.5F, 2F, 15F, 3F),
                PartPose.offsetAndRotation(-4.8F, -2F, -6F, -1.48353F, 0.0F, 0.05236F));
        head.addOrReplaceChild("mane_right",
                CubeListBuilder.create().texOffs(0, 150).addBox(-1.5F, 0.5F, -2.0F, 3F, 17F, 4F),
                PartPose.offsetAndRotation(-4.6F, -2F, -2F, -1.41372F, 0.0F, 0.06981F));
        head.addOrReplaceChild("wisp_right",
                CubeListBuilder.create().texOffs(110, 150).addBox(-0.5F, 1.0F, -1.0F, 1F, 16F, 2F),
                PartPose.offsetAndRotation(-5.4F, -2F, -4F, -1.58825F, 0.0F, -0.01745F));
        head.addOrReplaceChild("hollow_right",
                CubeListBuilder.create().texOffs(224, 171).addBox(-1.0F, -1.5F, -0.5F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(-3.55F, 2.6F, -7.7F, -0.08727F, -0.2618F, -0.2618F));
        head.addOrReplaceChild("hinge_right",
                CubeListBuilder.create().texOffs(64, 171).addBox(-0.5F, -3.0F, -1.5F, 1F, 6F, 3F),
                PartPose.offsetAndRotation(-3.35F, 5F, -4F, -0.12217F, -0.12217F, -0.13963F));
        PartDefinition crown = head.addOrReplaceChild("crown",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -5.6F, -4F, 0.06981F, 0.01745F, 0.08727F));
        crown.addOrReplaceChild("circletFront",
                CubeListBuilder.create().texOffs(206, 171).addBox(-3.5F, -1.0F, -1.0F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, -4F, 0.0F, 0.0F, 0.0F));
        crown.addOrReplaceChild("circletBack",
                CubeListBuilder.create().texOffs(190, 171).addBox(-3.0F, -1.0F, -1.0F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0.3F, 0.3F, 3.7F, 0.0F, 0.0F, 0.0F));
        crown.addOrReplaceChild("circlet_left",
                CubeListBuilder.create().texOffs(72, 171).addBox(-1.0F, -1.0F, -3.0F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(4.25F, 0.12F, 0F, 0.03491F, 0.0F, 0.05236F));
        crown.addOrReplaceChild("arc_left",
                CubeListBuilder.create().texOffs(162, 171).addBox(-1.0F, -1.0F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(3.55F, 0.1F, -3.25F, 0.0F, 0.73304F, 0.0F));
        spine_high.addOrReplaceChild("tendon_left",
                CubeListBuilder.create().texOffs(90, 97).addBox(-2.0F, -3.0F, -6.0F, 4F, 6F, 12F),
                PartPose.offsetAndRotation(4F, -3F, -13F, 0.47124F, 0.24435F, 0.31416F));
        spine_low.addOrReplaceChild("cord_left",
                CubeListBuilder.create().texOffs(228, 29).addBox(-1.5F, -9.5F, -2.0F, 3F, 19F, 4F),
                PartPose.offsetAndRotation(3.1F, -14F, 5.5F, -0.06981F, 0.05236F, 0.10472F));
        spine_low.addOrReplaceChild("sinew_left",
                CubeListBuilder.create().texOffs(122, 97).addBox(-2.0F, -4.5F, -4.5F, 4F, 9F, 9F),
                PartPose.offsetAndRotation(3F, -25F, 2F, -0.68068F, 0.0F, 0.13963F));
        head.addOrReplaceChild("cheek_left",
                CubeListBuilder.create().texOffs(230, 171).addBox(-1.5F, -0.5F, -1.0F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(3.1F, 1.3F, -8.15F, 0.15708F, 0.20944F, -0.27925F));
        head.addOrReplaceChild("temple_left",
                CubeListBuilder.create().texOffs(44, 171).addBox(-0.5F, 0.0F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(3.4F, -2F, -9.45F, 0.05236F, 0.0F, 0.06981F));
        crown.addOrReplaceChild("circlet_right",
                CubeListBuilder.create().texOffs(72, 171).addBox(-1.0F, -1.0F, -3.0F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(-4.25F, 0.12F, 0F, 0.03491F, 0.0F, -0.05236F));
        crown.addOrReplaceChild("arc_right",
                CubeListBuilder.create().texOffs(162, 171).addBox(-1.0F, -1.0F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(-3.55F, 0.1F, -3.25F, 0.0F, -0.73304F, 0.0F));
        spine_high.addOrReplaceChild("tendon_right",
                CubeListBuilder.create().texOffs(90, 97).addBox(-2.0F, -3.0F, -6.0F, 4F, 6F, 12F),
                PartPose.offsetAndRotation(-4F, -3F, -13F, 0.47124F, -0.24435F, -0.31416F));
        spine_low.addOrReplaceChild("cord_right",
                CubeListBuilder.create().texOffs(228, 29).addBox(-1.5F, -9.5F, -2.0F, 3F, 19F, 4F),
                PartPose.offsetAndRotation(-3.1F, -14F, 5.5F, -0.06981F, -0.05236F, -0.10472F));
        spine_low.addOrReplaceChild("sinew_right",
                CubeListBuilder.create().texOffs(122, 97).addBox(-2.0F, -4.5F, -4.5F, 4F, 9F, 9F),
                PartPose.offsetAndRotation(-3F, -25F, 2F, -0.68068F, 0.0F, -0.13963F));
        head.addOrReplaceChild("cheek_right",
                CubeListBuilder.create().texOffs(230, 171).addBox(-1.5F, -0.5F, -1.0F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-3.1F, 1.3F, -8.15F, 0.15708F, -0.20944F, 0.27925F));
        head.addOrReplaceChild("temple_right",
                CubeListBuilder.create().texOffs(44, 171).addBox(-0.5F, 0.0F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(-3.4F, -2F, -9.45F, 0.05236F, 0.0F, -0.06981F));
        crown.addOrReplaceChild("tooth0",
                CubeListBuilder.create().texOffs(156, 171).addBox(-0.5F, -1.5F, -1.0F, 1F, 3F, 2F),
                PartPose.offsetAndRotation(-3F, -2.3F, -4F, 0.12217F, 0.0F, -0.20944F));
        crown.addOrReplaceChild("tooth1",
                CubeListBuilder.create().texOffs(240, 171).addBox(-0.5F, -0.5F, -1.0F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -1.3F, -4F, 0.08727F, 0.0F, 0.0F));
        crown.addOrReplaceChild("tooth2",
                CubeListBuilder.create().texOffs(144, 171).addBox(-0.5F, -2.0F, -1.0F, 1F, 4F, 2F),
                PartPose.offsetAndRotation(3F, -2.8F, -4F, 0.05236F, 0.0F, 0.20944F));
        crown.addOrReplaceChild("tooth3",
                CubeListBuilder.create().texOffs(240, 171).addBox(-0.5F, -0.5F, -1.0F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(4F, -1.3F, 0F, 0.01745F, 0.0F, 0.27925F));
        crown.addOrReplaceChild("tooth4",
                CubeListBuilder.create().texOffs(184, 171).addBox(-0.5F, -1.0F, -1.0F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(2F, -1.8F, 3.7F, -0.01745F, 0.0F, 0.13963F));
        crown.addOrReplaceChild("tooth5",
                CubeListBuilder.create().texOffs(184, 171).addBox(-0.5F, -1.0F, -1.0F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-3F, -1.8F, 3F, -0.05236F, 0.0F, -0.20944F));
        crown.addOrReplaceChild("tooth6",
                CubeListBuilder.create().texOffs(240, 171).addBox(-0.5F, -0.5F, -1.0F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-4F, -1.3F, 1F, -0.08727F, 0.0F, -0.27925F));
        crown.addOrReplaceChild("tassel",
                CubeListBuilder.create().texOffs(218, 116).addBox(-0.5F, 0.0F, -0.5F, 1F, 12F, 1F),
                PartPose.offsetAndRotation(-3F, -0.7F, -4.5F, -1.55334F, 0.0F, 0.0F));
        PartDefinition skirt = root.addOrReplaceChild("skirt",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0.0F, 0.0F, 0.0F));
        skirt.addOrReplaceChild("slick0",
                CubeListBuilder.create().texOffs(66, 54).addBox(-13.5F, -0.5F, -10.5F, 27F, 1F, 21F),
                PartPose.offsetAndRotation(0F, 0.45F, 17F, 0.0F, 0.15708F, 0.0F));
        skirt.addOrReplaceChild("slick1",
                CubeListBuilder.create().texOffs(140, 29).addBox(-11.0F, -0.5F, -11.0F, 22F, 1F, 22F),
                PartPose.offsetAndRotation(3F, 0.37F, 16F, 0.0F, 0.68068F, 0.0F));
        skirt.addOrReplaceChild("slick2",
                CubeListBuilder.create().texOffs(0, 54).addBox(-6.0F, -0.5F, -10.5F, 12F, 1F, 21F),
                PartPose.offsetAndRotation(14F, 0.29F, -9F, 0.0F, 0.0F, 0.0F));
        skirt.addOrReplaceChild("slick3",
                CubeListBuilder.create().texOffs(0, 76).addBox(-6.0F, -0.5F, -10.0F, 12F, 1F, 20F),
                PartPose.offsetAndRotation(-14F, 0.21F, -7F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
