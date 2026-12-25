package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SwallowerModel extends EntityModel<LivingEntityRenderState> {
    public SwallowerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(276, 0).addBox(-20F, -1F, -10.5F, 40F, 17F, 29F, new CubeDeformation(-0.034F))
            .texOffs(100, 275).addBox(-23F, 9F, -5F, 46F, 7F, 27F, new CubeDeformation(-0.09F))
            .texOffs(250, 275).addBox(-21F, 3F, -6F, 42F, 9F, 26F, new CubeDeformation(-0.06F))
            .texOffs(154, 0).addBox(-18F, -19F, -9.5F, 36F, 24F, 25F, new CubeDeformation(-0.023F))
            .texOffs(114, 207).addBox(-14.5F, -14F, 10F, 29F, 13F, 8F, new CubeDeformation(-0.100F)),
            PartPose.offset(0F, 8F, 0F));

        // Keep the stomach on its own pivot so swelling leaves the throat and hips in place.
        PartDefinition belly = body.addOrReplaceChild("belly", CubeListBuilder.create()
            .texOffs(228, 106).addBox(-11F, -5F, -8F, 22F, 12F, 17F, new CubeDeformation(-0.067F))
            .texOffs(32, 275).addBox(-6.5F, 4F, -10F, 13F, 4F, 12F, new CubeDeformation(-0.04F))
            .texOffs(188, 207).addBox(-8.5F, -3F, -12F, 17F, 10F, 8F, new CubeDeformation(-0.111F)),
            PartPose.offset(0F, 0F, -17F));

        // The two impressions share one visibility toggle. Their relief scales with the stomach.
        belly.addOrReplaceChild("hands", CubeListBuilder.create()
            .texOffs(0, 275).addBox(-23F, -9F, -1F, 7F, 8F, 1F)
            .texOffs(16, 275).addBox(12F, -17F, -1F, 7F, 8F, 1F),
            PartPose.offset(0F, 1F, -12F).withScale(0.18F));

        PartDefinition chest = body.addOrReplaceChild("chest", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-19F, -26F, -12.5F, 38F, 32F, 26F, new CubeDeformation(-0.012F)),
            PartPose.offset(0F, -14F, 0F));

        chest.addOrReplaceChild("hump", CubeListBuilder.create()
            .texOffs(324, 106).addBox(-17.5F, -7F, -10F, 35F, 12F, 23F, new CubeDeformation(-0.078F))
            .texOffs(0, 320).addBox(-12F, -11F, -6F, 24F, 9F, 16F, new CubeDeformation(-0.051F)),
            PartPose.offsetAndRotation(0F, -26F, 4F, -0.36F, 0F, 0.06F));

        chest.addOrReplaceChild("back", CubeListBuilder.create()
            .texOffs(224, 63).addBox(-19F, -14F, -6F, 38F, 28F, 10F, new CubeDeformation(-0.089F))
            .texOffs(360, 320).addBox(-4F, -17F, 0F, 8F, 32F, 7F, new CubeDeformation(-0.034F))
            .texOffs(90, 320).addBox(-14F, -12F, 2F, 28F, 18F, 5F, new CubeDeformation(-0.12F)),
            PartPose.offsetAndRotation(0F, -12F, 15F, -0.22F, 0F, 0F));

        PartDefinition gullet = chest.addOrReplaceChild("gullet", CubeListBuilder.create()
            .texOffs(324, 63).addBox(-13F, -29F, 0F, 26F, 30F, 10F, new CubeDeformation(-0.100F))
            .texOffs(466, 178).addBox(-10F, -26F, -1F, 20F, 25F, 2F, new CubeDeformation(-0.045F))
            .texOffs(250, 207).addBox(-7F, -23F, -2F, 14F, 19F, 2F, new CubeDeformation(-0.122F))
            .texOffs(0, 251).addBox(-2F, -27F, -4F, 4F, 8F, 4F, new CubeDeformation(-0.111F)),
            PartPose.offset(0F, 0F, -21F));

        PartDefinition head = gullet.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(142, 178).addBox(-10.5F, -12F, -7.5F, 21F, 13F, 15F, new CubeDeformation(-0.111F))
            .texOffs(40, 234).addBox(-8F, -14F, -3.5F, 16F, 5F, 11F, new CubeDeformation(-0.078F))
            .texOffs(52, 251).addBox(-9.5F, -8F, -9F, 19F, 5F, 4F, new CubeDeformation(-0.023F))
            .texOffs(482, 234).addBox(-2F, -7F, -12.5F, 4F, 7F, 5F, new CubeDeformation(-0.100F))
            .texOffs(134, 234).addBox(-12F, -2F, -10.5F, 24F, 4F, 11F, new CubeDeformation(-0.111F)),
            PartPose.offsetAndRotation(0F, -28F, 0F, 0.1570796F, 0.0000000F, 0.0000000F));

        PartDefinition jaw = gullet.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(440, 106).addBox(-12.5F, -26F, -3F, 25F, 27F, 6F, new CubeDeformation(-0.089F))
            .texOffs(412, 234).addBox(-13.5F, -27F, -4F, 27F, 5F, 8F, new CubeDeformation(-0.089F))
            .texOffs(32, 207).addBox(-9.5F, -22F, 1.5F, 19F, 21F, 3F, new CubeDeformation(-0.078F))
            .texOffs(76, 207).addBox(-7.5F, -21F, -5F, 15F, 18F, 4F, new CubeDeformation(-0.089F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 1.0122910F, 0F, 0F).scaled(1F, 0.27F, 1F));

        head.addOrReplaceChild("incisor0", CubeListBuilder.create()
            .texOffs(432, 251).addBox(-1F, 0F, -1.5F, 2F, 2F, 3F, new CubeDeformation(-0.067F)),
            PartPose.offset(-9F, 1F, -8F));

        jaw.addOrReplaceChild("peg0", CubeListBuilder.create()
            .texOffs(282, 251).addBox(-1F, -3F, -1.5F, 2F, 4F, 3F, new CubeDeformation(-0.023F)),
            PartPose.offset(-9F, -26F, 2F));

        head.addOrReplaceChild("incisor1", CubeListBuilder.create()
            .texOffs(382, 251).addBox(-1F, 0F, -1.5F, 2F, 3F, 3F, new CubeDeformation(-0.012F)),
            PartPose.offset(-6F, 1F, -8F));

        jaw.addOrReplaceChild("peg1", CubeListBuilder.create()
            .texOffs(362, 251).addBox(-1F, -2F, -1.5F, 2F, 3F, 3F, new CubeDeformation(-0.111F)),
            PartPose.offset(-6F, -26F, 2F));

        head.addOrReplaceChild("incisor2", CubeListBuilder.create()
            .texOffs(342, 251).addBox(-1F, 0F, -1.5F, 2F, 4F, 3F, new CubeDeformation(-0.089F)),
            PartPose.offset(-3F, 1F, -8F));

        jaw.addOrReplaceChild("peg2", CubeListBuilder.create()
            .texOffs(402, 251).addBox(-1F, -1F, -1.5F, 2F, 2F, 3F, new CubeDeformation(-0.034F)),
            PartPose.offset(-3F, -26F, 2F));

        head.addOrReplaceChild("incisor3", CubeListBuilder.create()
            .texOffs(422, 251).addBox(-1F, 0F, -1.5F, 2F, 2F, 3F, new CubeDeformation(-0.056F)),
            PartPose.offset(0F, 1F, -8F));

        jaw.addOrReplaceChild("peg3", CubeListBuilder.create()
            .texOffs(272, 251).addBox(-1F, -3F, -1.5F, 2F, 4F, 3F, new CubeDeformation(-0.012F)),
            PartPose.offset(0F, -26F, 2F));

        head.addOrReplaceChild("incisor4", CubeListBuilder.create()
            .texOffs(372, 251).addBox(-1F, 0F, -1.5F, 2F, 3F, 3F, new CubeDeformation(-0.122F)),
            PartPose.offset(3F, 1F, -8F));

        jaw.addOrReplaceChild("peg4", CubeListBuilder.create()
            .texOffs(352, 251).addBox(-1F, -2F, -1.5F, 2F, 3F, 3F, new CubeDeformation(-0.100F)),
            PartPose.offset(3F, -26F, 2F));

        head.addOrReplaceChild("incisor5", CubeListBuilder.create()
            .texOffs(332, 251).addBox(-1F, 0F, -1.5F, 2F, 4F, 3F, new CubeDeformation(-0.078F)),
            PartPose.offset(6F, 1F, -8F));

        jaw.addOrReplaceChild("peg5", CubeListBuilder.create()
            .texOffs(392, 251).addBox(-1F, -1F, -1.5F, 2F, 2F, 3F, new CubeDeformation(-0.023F)),
            PartPose.offset(6F, -26F, 2F));

        head.addOrReplaceChild("incisor6", CubeListBuilder.create()
            .texOffs(412, 251).addBox(-1F, 0F, -1.5F, 2F, 2F, 3F, new CubeDeformation(-0.045F)),
            PartPose.offset(9F, 1F, -8F));

        jaw.addOrReplaceChild("peg6", CubeListBuilder.create()
            .texOffs(262, 251).addBox(-1F, -3F, -1.5F, 2F, 4F, 3F, new CubeDeformation(-0.122F)),
            PartPose.offset(9F, -26F, 2F));

        head.addOrReplaceChild("left_brow", CubeListBuilder.create()
            .texOffs(128, 251).addBox(-5F, -3F, -2.5F, 10F, 4F, 5F, new CubeDeformation(-0.045F)),
            PartPose.offsetAndRotation(6F, -8F, -9F, 0.0000000F, 0.0000000F, 0.2443461F));

        gullet.addOrReplaceChild("left_cheek", CubeListBuilder.create()
            .texOffs(104, 178).addBox(-3.5F, -3F, -6F, 7F, 17F, 12F, new CubeDeformation(-0.100F))
            .texOffs(408, 146).addBox(-2F, 5F, -3F, 8F, 20F, 10F, new CubeDeformation(-0.056F))
            .texOffs(16, 207).addBox(-4.5F, 1F, -6.5F, 3F, 22F, 5F, new CubeDeformation(-0.067F)),
            PartPose.offset(14F, -25F, 0F));

        chest.addOrReplaceChild("left_fold", CubeListBuilder.create()
            .texOffs(46, 106).addBox(-4.5F, -2F, -15F, 9F, 26F, 14F, new CubeDeformation(-0.023F))
            .texOffs(452, 63).addBox(-6F, -3F, 1F, 12F, 24F, 16F, new CubeDeformation(-0.122F)),
            PartPose.offsetAndRotation(18F, -28F, 0F, 0.18F, -0.14F, -0.16F));

        chest.addOrReplaceChild("left_mantle", CubeListBuilder.create()
            .texOffs(170, 320).addBox(-9F, -6F, -11F, 18F, 11F, 22F, new CubeDeformation(-0.05F)),
            PartPose.offsetAndRotation(22F, -26F, 1F, -0.12F, 0F, 0.41F));

        body.addOrReplaceChild("left_flank", CubeListBuilder.create()
            .texOffs(170, 360).addBox(-5F, -10F, -10F, 10F, 20F, 22F, new CubeDeformation(-0.07F)),
            PartPose.offsetAndRotation(17F, -5F, 4F, -0.16F, 0F, -0.31F));

        PartDefinition left_arm = chest.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(154, 63).addBox(-8.5F, -8F, -9F, 17F, 24F, 18F, new CubeDeformation(-0.078F)),
            PartPose.offsetAndRotation(30F, -21F, 0F, -0.2094395F, 0.0000000F, -0.1570796F));

        left_arm.addOrReplaceChild("left_shoulder", CubeListBuilder.create()
            .texOffs(0, 178).addBox(-6F, -9F, -7.5F, 16F, 12F, 17F, new CubeDeformation(-0.078F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.15F, 0F, 0.63F));

        PartDefinition left_ulna = left_arm.addOrReplaceChild("left_ulna", CubeListBuilder.create()
            .texOffs(174, 106).addBox(-6.5F, -6F, -7F, 13F, 24F, 14F, new CubeDeformation(-0.056F))
            .texOffs(196, 146).addBox(-5F, 1F, -9F, 14F, 14F, 16F, new CubeDeformation(-0.012F))
            .texOffs(342, 207).addBox(-7.5F, 12F, -7.5F, 15F, 5F, 15F, new CubeDeformation(-0.023F)),
            PartPose.offsetAndRotation(0F, 17F, 0F, -0.3141593F, 0.0000000F, 0.0872665F));

        PartDefinition left_hand = left_ulna.addOrReplaceChild("left_hand", CubeListBuilder.create()
            .texOffs(456, 207).addBox(-9.5F, -2F, -4F, 19F, 12F, 8F, new CubeDeformation(-0.045F))
            .texOffs(330, 234).addBox(-8F, 0F, 0.5F, 16F, 9F, 5F, new CubeDeformation(-0.056F)),
            PartPose.offsetAndRotation(0F, 16F, 0F, 0.2094395F, 0.0000000F, 0.0000000F));

        left_hand.addOrReplaceChild("left_thumb", CubeListBuilder.create()
            .texOffs(226, 234).addBox(-2.5F, -1F, -3F, 5F, 9F, 6F, new CubeDeformation(-0.012F))
            .texOffs(34, 251).addBox(-2F, 6F, -3.5F, 4F, 5F, 5F, new CubeDeformation(-0.012F)),
            PartPose.offset(9F, 2F, 0F));

        left_hand.addOrReplaceChild("left_digit0", CubeListBuilder.create()
            .texOffs(268, 234).addBox(-2F, 0F, -3F, 4F, 9F, 6F, new CubeDeformation(-0.034F))
            .texOffs(322, 251).addBox(-1.5F, 5F, -4F, 3F, 5F, 2F, new CubeDeformation(-0.067F)),
            PartPose.offset(6F, 9F, 0F));

        left_hand.addOrReplaceChild("left_digit1", CubeListBuilder.create()
            .texOffs(20, 234).addBox(-2F, 0F, -3F, 4F, 11F, 6F, new CubeDeformation(-0.067F))
            .texOffs(312, 251).addBox(-1.5F, 7F, -4F, 3F, 5F, 2F, new CubeDeformation(-0.056F)),
            PartPose.offset(2F, 9F, 0F));

        left_hand.addOrReplaceChild("left_digit2", CubeListBuilder.create()
            .texOffs(114, 234).addBox(-2F, 0F, -3F, 4F, 10F, 6F, new CubeDeformation(-0.100F))
            .texOffs(302, 251).addBox(-1.5F, 6F, -4F, 3F, 5F, 2F, new CubeDeformation(-0.045F)),
            PartPose.offset(-2F, 9F, 0F));

        left_hand.addOrReplaceChild("left_digit3", CubeListBuilder.create()
            .texOffs(392, 234).addBox(-2F, 0F, -3F, 4F, 8F, 6F, new CubeDeformation(-0.078F))
            .texOffs(292, 251).addBox(-1.5F, 4F, -4F, 3F, 5F, 2F, new CubeDeformation(-0.034F)),
            PartPose.offset(-6F, 9F, 0F));

        PartDefinition left_hip = root.addOrReplaceChild("left_hip", CubeListBuilder.create()
            .texOffs(0, 63).addBox(-7.5F, -8F, -23.5F, 15F, 16F, 27F, new CubeDeformation(-0.056F))
            .texOffs(314, 146).addBox(-8F, -10F, -27.5F, 16F, 17F, 13F, new CubeDeformation(-0.034F)),
            PartPose.offset(18F, 14F, 4F));

        left_hip.addOrReplaceChild("left_shin", CubeListBuilder.create()
            .texOffs(68, 146).addBox(-6F, -5F, -2F, 12F, 10F, 22F, new CubeDeformation(-0.111F)),
            PartPose.offset(0F, 4F, -19F));

        root.addOrReplaceChild("left_foot", CubeListBuilder.create()
            .texOffs(412, 178).addBox(-6.5F, -14F, -7F, 13F, 13F, 14F, new CubeDeformation(-0.034F))
            .texOffs(286, 178).addBox(-7.5F, -6F, -15.5F, 15F, 6F, 21F, new CubeDeformation(-0.012F))
            .texOffs(190, 251).addBox(-6F, -4F, -17F, 12F, 4F, 4F, new CubeDeformation(-0.067F)),
            PartPose.offsetAndRotation(20F, 24F, -16F, 0.0000000F, -0.1570796F, 0.0000000F));

        head.addOrReplaceChild("right_brow", CubeListBuilder.create()
            .texOffs(98, 251).addBox(-5F, -3F, -2.5F, 10F, 4F, 5F, new CubeDeformation(-0.034F)),
            PartPose.offsetAndRotation(-6F, -8F, -9F, 0.0000000F, 0.0000000F, -0.2443461F));

        gullet.addOrReplaceChild("right_cheek", CubeListBuilder.create()
            .texOffs(66, 178).addBox(-3.5F, -3F, -6F, 7F, 17F, 12F, new CubeDeformation(-0.089F))
            .texOffs(372, 146).addBox(-6F, 5F, -3F, 8F, 20F, 10F, new CubeDeformation(-0.045F))
            .texOffs(0, 207).addBox(1.5F, 1F, -6.5F, 3F, 22F, 5F, new CubeDeformation(-0.056F)),
            PartPose.offset(-14F, -25F, 0F));

        chest.addOrReplaceChild("right_fold", CubeListBuilder.create()
            .texOffs(0, 106).addBox(-4.5F, -2F, -15F, 9F, 26F, 14F, new CubeDeformation(-0.012F))
            .texOffs(396, 63).addBox(-6F, -3F, 1F, 12F, 24F, 16F, new CubeDeformation(-0.111F)),
            PartPose.offsetAndRotation(-18F, -28F, 0F, 0.18F, 0.14F, 0.16F));

        chest.addOrReplaceChild("right_mantle", CubeListBuilder.create()
            .texOffs(260, 320).addBox(-9F, -6F, -11F, 18F, 11F, 22F, new CubeDeformation(-0.05F)),
            PartPose.offsetAndRotation(-22F, -26F, 1F, -0.12F, 0F, -0.41F));

        body.addOrReplaceChild("right_flank", CubeListBuilder.create()
            .texOffs(260, 360).addBox(-5F, -10F, -10F, 10F, 20F, 22F, new CubeDeformation(-0.07F)),
            PartPose.offsetAndRotation(-17F, -5F, 4F, -0.16F, 0F, 0.31F));

        PartDefinition right_arm = chest.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(84, 63).addBox(-8.5F, -8F, -9F, 17F, 24F, 18F, new CubeDeformation(-0.067F)),
            PartPose.offsetAndRotation(-30F, -21F, 0F, -0.2094395F, 0.0000000F, 0.1570796F));

        right_arm.addOrReplaceChild("right_shoulder", CubeListBuilder.create()
            .texOffs(444, 146).addBox(-10F, -9F, -7.5F, 16F, 12F, 17F, new CubeDeformation(-0.067F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.15F, 0F, -0.63F));

        PartDefinition right_ulna = right_arm.addOrReplaceChild("right_ulna", CubeListBuilder.create()
            .texOffs(120, 106).addBox(-6.5F, -6F, -7F, 13F, 24F, 14F, new CubeDeformation(-0.045F))
            .texOffs(136, 146).addBox(-9F, 1F, -9F, 14F, 14F, 16F, new CubeDeformation(-0.122F))
            .texOffs(282, 207).addBox(-7.5F, 12F, -7.5F, 15F, 5F, 15F, new CubeDeformation(-0.012F)),
            PartPose.offsetAndRotation(0F, 17F, 0F, -0.3141593F, 0.0000000F, -0.0872665F));

        PartDefinition right_hand = right_ulna.addOrReplaceChild("right_hand", CubeListBuilder.create()
            .texOffs(402, 207).addBox(-9.5F, -2F, -4F, 19F, 12F, 8F, new CubeDeformation(-0.034F))
            .texOffs(288, 234).addBox(-8F, 0F, 0.5F, 16F, 9F, 5F, new CubeDeformation(-0.045F)),
            PartPose.offsetAndRotation(0F, 16F, 0F, 0.2094395F, 0.0000000F, 0.0000000F));

        right_hand.addOrReplaceChild("right_thumb", CubeListBuilder.create()
            .texOffs(204, 234).addBox(-2.5F, -1F, -3F, 5F, 9F, 6F, new CubeDeformation(-0.122F))
            .texOffs(16, 251).addBox(-2F, 6F, -3.5F, 4F, 5F, 5F, new CubeDeformation(-0.122F)),
            PartPose.offset(-9F, 2F, 0F));

        right_hand.addOrReplaceChild("right_digit0", CubeListBuilder.create()
            .texOffs(248, 234).addBox(-2F, 0F, -3F, 4F, 9F, 6F, new CubeDeformation(-0.023F))
            .texOffs(252, 251).addBox(-1.5F, 5F, -4F, 3F, 5F, 2F, new CubeDeformation(-0.111F)),
            PartPose.offset(-6F, 9F, 0F));

        right_hand.addOrReplaceChild("right_digit1", CubeListBuilder.create()
            .texOffs(0, 234).addBox(-2F, 0F, -3F, 4F, 11F, 6F, new CubeDeformation(-0.056F))
            .texOffs(242, 251).addBox(-1.5F, 7F, -4F, 3F, 5F, 2F, new CubeDeformation(-0.100F)),
            PartPose.offset(-2F, 9F, 0F));

        right_hand.addOrReplaceChild("right_digit2", CubeListBuilder.create()
            .texOffs(94, 234).addBox(-2F, 0F, -3F, 4F, 10F, 6F, new CubeDeformation(-0.089F))
            .texOffs(232, 251).addBox(-1.5F, 6F, -4F, 3F, 5F, 2F, new CubeDeformation(-0.089F)),
            PartPose.offset(2F, 9F, 0F));

        right_hand.addOrReplaceChild("right_digit3", CubeListBuilder.create()
            .texOffs(372, 234).addBox(-2F, 0F, -3F, 4F, 8F, 6F, new CubeDeformation(-0.067F))
            .texOffs(222, 251).addBox(-1.5F, 4F, -4F, 3F, 5F, 2F, new CubeDeformation(-0.078F)),
            PartPose.offset(6F, 9F, 0F));

        PartDefinition right_hip = root.addOrReplaceChild("right_hip", CubeListBuilder.create()
            .texOffs(414, 0).addBox(-7.5F, -8F, -23.5F, 15F, 16F, 27F, new CubeDeformation(-0.045F))
            .texOffs(256, 146).addBox(-8F, -10F, -27.5F, 16F, 17F, 13F, new CubeDeformation(-0.023F)),
            PartPose.offset(-18F, 14F, 4F));

        right_hip.addOrReplaceChild("right_shin", CubeListBuilder.create()
            .texOffs(0, 146).addBox(-6F, -5F, -2F, 12F, 10F, 22F, new CubeDeformation(-0.100F)),
            PartPose.offset(0F, 4F, -19F));

        root.addOrReplaceChild("right_foot", CubeListBuilder.create()
            .texOffs(358, 178).addBox(-6.5F, -14F, -7F, 13F, 13F, 14F, new CubeDeformation(-0.023F))
            .texOffs(214, 178).addBox(-7.5F, -6F, -15.5F, 15F, 6F, 21F, new CubeDeformation(-0.122F))
            .texOffs(158, 251).addBox(-6F, -4F, -17F, 12F, 4F, 4F, new CubeDeformation(-0.056F)),
            PartPose.offsetAndRotation(-20F, 24F, -16F, 0.0000000F, 0.1570796F, 0.0000000F));

        return LayerDefinition.create(mesh, 512, 512);
    }
}
