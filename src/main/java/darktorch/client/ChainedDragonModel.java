package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ChainedDragonModel extends EntityModel<LivingEntityRenderState> {
    public ChainedDragonModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-12F, -14F, -8F, 24F, 14F, 16F)
                .texOffs(81, 0).addBox(-13F, -8F, -9F, 26F, 5F, 18F)
                .texOffs(170, 0).addBox(-4F, -9F, -10F, 8F, 7F, 2F),
                PartPose.offset(0F, 24F, 0F));

        PartDefinition chest = body.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(191, 0).addBox(-14F, -15F, -8.5F, 28F, 16F, 17F)
                .texOffs(282, 0).addBox(-17F, -28F, -9F, 34F, 17F, 19F)
                .texOffs(389, 0).addBox(-7F, -33F, -6F, 14F, 8F, 13F)
                .texOffs(444, 0).addBox(-8F, -31F, -7F, 16F, 4F, 15F),
                PartPose.offset(0F, -12F, 0F));

        PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 37).addBox(-7F, -15F, -8F, 14F, 15F, 14F)
                .texOffs(57, 37).addBox(-1.5F, -8F, -10F, 3F, 6F, 3F)
                .texOffs(70, 37).addBox(-7.5F, -12F, 1F, 15F, 16F, 6F),
                PartPose.offset(0F, -31.3F, -4.4F));

        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(113, 37).addBox(-6F, 0F, -4.5F, 12F, 6F, 9F)
                .texOffs(156, 37).addBox(-4F, 5F, -5F, 8F, 5F, 6F)
                .texOffs(185, 37).addBox(-3F, 9F, -4.5F, 6F, 2F, 5F)
                .texOffs(208, 37).addBox(-2F, 10F, -4F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(0F, -3F, -4F, -0.2443F, 0F, 0F));

        head.addOrReplaceChild("brow_left", CubeListBuilder.create()
                .texOffs(225, 37).addBox(-3F, -1F, -1.2F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(3.6F, -8F, -8F, 0F, 0F, -0.2094F));

        head.addOrReplaceChild("temple_left", CubeListBuilder.create()
                .texOffs(242, 37).addBox(-1F, -4F, -6F, 2F, 10F, 5F)
                .texOffs(257, 37).addBox(-0.4F, 4.2F, -5.5F, 2F, 2F, 3F)
                .texOffs(268, 37).addBox(-0.5F, 6F, -5F, 2F, 5F, 3F),
                PartPose.offset(7.2F, -5F, 0F));

        chest.addOrReplaceChild("pec_left", CubeListBuilder.create()
                .texOffs(279, 37).addBox(-8F, -5F, -2F, 16F, 10F, 4F),
                PartPose.offsetAndRotation(8.55F, -22F, -9F, 0F, 0F, -0.1047F));

        chest.addOrReplaceChild("socket_left", CubeListBuilder.create()
                .texOffs(320, 37).addBox(-6F, -3F, -6F, 12F, 11F, 12F)
                .texOffs(369, 37).addBox(-5F, -4F, -5F, 10F, 2F, 10F)
                .texOffs(410, 37).addBox(2.5F, -6F, -4F, 3F, 5F, 8F)
                .texOffs(410, 37).addBox(-5.5F, -5F, -4F, 3F, 5F, 8F)
                .texOffs(433, 37).addBox(-3.5F, -5.35F, -6.4F, 7F, 5F, 3F)
                .texOffs(454, 37).addBox(-3F, -6.35F, 3.4F, 6F, 5F, 3F),
                PartPose.offsetAndRotation(15F, -31F, 1F, -0.1571F, 0F, 0.4189F));

        chest.addOrReplaceChild("chain_left", CubeListBuilder.create()
                .texOffs(473, 37).addBox(-2F, 0F, -1F, 4F, 1F, 2F)
                .texOffs(473, 37).addBox(-2F, 5F, -1F, 4F, 1F, 2F)
                .texOffs(486, 37).addBox(-2F, 1F, -1F, 1F, 4F, 2F)
                .texOffs(486, 37).addBox(1F, 1F, -1F, 1F, 4F, 2F)
                .texOffs(493, 37).addBox(-1F, 3.6F, -1.5F, 2F, 5F, 3F)
                .texOffs(473, 37).addBox(-2F, 8F, -1F, 4F, 1F, 2F)
                .texOffs(473, 37).addBox(-2F, 13F, -1F, 4F, 1F, 2F)
                .texOffs(486, 37).addBox(-2F, 9F, -1F, 1F, 4F, 2F)
                .texOffs(486, 37).addBox(1F, 9F, -1F, 1F, 4F, 2F)
                .texOffs(493, 37).addBox(-1F, 11.6F, -1.5F, 2F, 5F, 3F)
                .texOffs(473, 37).addBox(-2F, 16F, -1F, 4F, 1F, 2F)
                .texOffs(473, 37).addBox(-2F, 21F, -1F, 4F, 1F, 2F)
                .texOffs(486, 37).addBox(-2F, 17F, -1F, 1F, 4F, 2F)
                .texOffs(486, 37).addBox(1F, 17F, -1F, 1F, 4F, 2F)
                .texOffs(493, 37).addBox(-1F, 19.6F, -1.5F, 2F, 5F, 3F),
                PartPose.offsetAndRotation(16F, -28F, -11.88F, 0F, 0F, 0.7505F));

        chest.addOrReplaceChild("fetters_left", CubeListBuilder.create()
                .texOffs(473, 37).addBox(-2F, 0F, -1F, 4F, 1F, 2F)
                .texOffs(473, 37).addBox(-2F, 5F, -1F, 4F, 1F, 2F)
                .texOffs(486, 37).addBox(-2F, 1F, -1F, 1F, 4F, 2F)
                .texOffs(486, 37).addBox(1F, 1F, -1F, 1F, 4F, 2F)
                .texOffs(493, 37).addBox(-1F, 3.6F, -1.5F, 2F, 5F, 3F)
                .texOffs(473, 37).addBox(-2F, 8F, -1F, 4F, 1F, 2F)
                .texOffs(473, 37).addBox(-2F, 13F, -1F, 4F, 1F, 2F)
                .texOffs(486, 37).addBox(-2F, 9F, -1F, 1F, 4F, 2F)
                .texOffs(486, 37).addBox(1F, 9F, -1F, 1F, 4F, 2F)
                .texOffs(493, 37).addBox(-1F, 11.6F, -1.5F, 2F, 5F, 3F)
                .texOffs(0, 67).addBox(-2F, 16F, -1F, 4F, 6F, 2F),
                PartPose.offsetAndRotation(16F, -27F, 11.32F, 0F, 0F, 0.7505F));

        chest.addOrReplaceChild("trapezius_left", CubeListBuilder.create()
                .texOffs(13, 67).addBox(-6F, -3F, -5F, 12F, 6F, 10F),
                PartPose.offsetAndRotation(11F, -27F, 0F, 0F, 0F, 0.3316F));

        chest.addOrReplaceChild("pin_left", CubeListBuilder.create()
                .texOffs(58, 67).addBox(-2.5F, -2.5F, -2F, 5F, 5F, 6F)
                .texOffs(81, 67).addBox(-1.5F, -1.5F, -3F, 3F, 3F, 2F),
                PartPose.offset(14F, -26F, -12F));

        PartDefinition shoulder_left = chest.addOrReplaceChild("shoulder_left", CubeListBuilder.create()
                .texOffs(92, 67).addBox(-6F, -5F, -6F, 12F, 13F, 12F)
                .texOffs(141, 67).addBox(-5F, 6F, -5F, 10F, 12F, 10F)
                .texOffs(182, 67).addBox(-5.5F, 9F, -5.5F, 11F, 3F, 11F),
                PartPose.offsetAndRotation(23F, -22F, 0F, -0.1745F, 0F, -0.2094F));

        PartDefinition elbow_left = shoulder_left.addOrReplaceChild("elbow_left", CubeListBuilder.create()
                .texOffs(227, 67).addBox(-5F, -2F, -5F, 10F, 15F, 10F)
                .texOffs(268, 67).addBox(-6F, 4.2F, -6F, 12F, 9F, 12F)
                .texOffs(317, 67).addBox(4F, 6F, -2F, 4F, 4F, 4F)
                .texOffs(334, 67).addBox(7F, 5F, -3F, 2F, 6F, 6F),
                PartPose.offsetAndRotation(0.12F, 16F, 0F, -0.7156F, 0F, 0F));

        elbow_left.addOrReplaceChild("hand_left", CubeListBuilder.create()
                .texOffs(351, 67).addBox(-4.5F, -2F, -5F, 9F, 9F, 10F)
                .texOffs(390, 67).addBox(-5F, 3F, -5.5F, 6F, 6F, 11F)
                .texOffs(425, 67).addBox(-6F, 0F, -6F, 4F, 5F, 5F),
                PartPose.offset(0F, 14F, -0.3F));

        head.addOrReplaceChild("brow_right", CubeListBuilder.create()
                .texOffs(225, 37).addBox(-3F, -1F, -1.2F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(-3.6F, -8F, -8F, 0F, 0F, 0.2094F));

        head.addOrReplaceChild("temple_right", CubeListBuilder.create()
                .texOffs(242, 37).addBox(-1F, -4F, -6F, 2F, 10F, 5F)
                .texOffs(257, 37).addBox(-1.6F, 4.2F, -5.5F, 2F, 2F, 3F)
                .texOffs(268, 37).addBox(-1.5F, 6F, -5F, 2F, 5F, 3F),
                PartPose.offset(-7.2F, -5F, 0F));

        chest.addOrReplaceChild("pec_right", CubeListBuilder.create()
                .texOffs(279, 37).addBox(-8F, -5F, -2F, 16F, 10F, 4F),
                PartPose.offsetAndRotation(-8.55F, -22F, -9F, 0F, 0F, 0.1047F));

        chest.addOrReplaceChild("socket_right", CubeListBuilder.create()
                .texOffs(320, 37).addBox(-6F, -3F, -6F, 12F, 11F, 12F)
                .texOffs(369, 37).addBox(-5F, -4F, -5F, 10F, 2F, 10F)
                .texOffs(410, 37).addBox(-5.5F, -6F, -4F, 3F, 5F, 8F)
                .texOffs(410, 37).addBox(2.5F, -5F, -4F, 3F, 5F, 8F)
                .texOffs(433, 37).addBox(-3.5F, -5.35F, -6.4F, 7F, 5F, 3F)
                .texOffs(454, 37).addBox(-3F, -6.35F, 3.4F, 6F, 5F, 3F),
                PartPose.offsetAndRotation(-15F, -31F, 1F, -0.1571F, 0F, -0.4189F));

        chest.addOrReplaceChild("chain_right", CubeListBuilder.create()
                .texOffs(473, 37).addBox(-2F, 0F, -1F, 4F, 1F, 2F)
                .texOffs(473, 37).addBox(-2F, 5F, -1F, 4F, 1F, 2F)
                .texOffs(486, 37).addBox(-2F, 1F, -1F, 1F, 4F, 2F)
                .texOffs(486, 37).addBox(1F, 1F, -1F, 1F, 4F, 2F)
                .texOffs(493, 37).addBox(-1F, 3.6F, -1.5F, 2F, 5F, 3F)
                .texOffs(473, 37).addBox(-2F, 8F, -1F, 4F, 1F, 2F)
                .texOffs(473, 37).addBox(-2F, 13F, -1F, 4F, 1F, 2F)
                .texOffs(486, 37).addBox(-2F, 9F, -1F, 1F, 4F, 2F)
                .texOffs(486, 37).addBox(1F, 9F, -1F, 1F, 4F, 2F)
                .texOffs(493, 37).addBox(-1F, 11.6F, -1.5F, 2F, 5F, 3F)
                .texOffs(473, 37).addBox(-2F, 16F, -1F, 4F, 1F, 2F)
                .texOffs(473, 37).addBox(-2F, 21F, -1F, 4F, 1F, 2F)
                .texOffs(486, 37).addBox(-2F, 17F, -1F, 1F, 4F, 2F)
                .texOffs(486, 37).addBox(1F, 17F, -1F, 1F, 4F, 2F)
                .texOffs(493, 37).addBox(-1F, 19.6F, -1.5F, 2F, 5F, 3F),
                PartPose.offsetAndRotation(-16F, -28F, -12.12F, 0F, 0F, -0.7505F));

        chest.addOrReplaceChild("fetters_right", CubeListBuilder.create()
                .texOffs(473, 37).addBox(-2F, 0F, -1F, 4F, 1F, 2F)
                .texOffs(473, 37).addBox(-2F, 5F, -1F, 4F, 1F, 2F)
                .texOffs(486, 37).addBox(-2F, 1F, -1F, 1F, 4F, 2F)
                .texOffs(486, 37).addBox(1F, 1F, -1F, 1F, 4F, 2F)
                .texOffs(493, 37).addBox(-1F, 3.6F, -1.5F, 2F, 5F, 3F)
                .texOffs(473, 37).addBox(-2F, 8F, -1F, 4F, 1F, 2F)
                .texOffs(473, 37).addBox(-2F, 13F, -1F, 4F, 1F, 2F)
                .texOffs(486, 37).addBox(-2F, 9F, -1F, 1F, 4F, 2F)
                .texOffs(486, 37).addBox(1F, 9F, -1F, 1F, 4F, 2F)
                .texOffs(493, 37).addBox(-1F, 11.6F, -1.5F, 2F, 5F, 3F)
                .texOffs(0, 67).addBox(-2F, 16F, -1F, 4F, 6F, 2F),
                PartPose.offsetAndRotation(-16F, -27F, 11.08F, 0F, 0F, -0.7505F));

        chest.addOrReplaceChild("trapezius_right", CubeListBuilder.create()
                .texOffs(13, 67).addBox(-6F, -3F, -5F, 12F, 6F, 10F),
                PartPose.offsetAndRotation(-11F, -27F, 0F, 0F, 0F, -0.3316F));

        chest.addOrReplaceChild("pin_right", CubeListBuilder.create()
                .texOffs(58, 67).addBox(-2.5F, -2.5F, -2F, 5F, 5F, 6F)
                .texOffs(81, 67).addBox(-1.5F, -1.5F, -3F, 3F, 3F, 2F),
                PartPose.offset(-14F, -26F, -12F));

        PartDefinition shoulder_right = chest.addOrReplaceChild("shoulder_right", CubeListBuilder.create()
                .texOffs(92, 67).addBox(-6F, -5F, -6F, 12F, 13F, 12F)
                .texOffs(141, 67).addBox(-5F, 6F, -5F, 10F, 12F, 10F)
                .texOffs(182, 67).addBox(-5.5F, 9F, -5.5F, 11F, 3F, 11F),
                PartPose.offsetAndRotation(-23F, -22F, 0F, -0.1745F, 0F, 0.2094F));

        PartDefinition elbow_right = shoulder_right.addOrReplaceChild("elbow_right", CubeListBuilder.create()
                .texOffs(227, 67).addBox(-5F, -2F, -5F, 10F, 15F, 10F)
                .texOffs(268, 67).addBox(-6F, 4.2F, -6F, 12F, 9F, 12F)
                .texOffs(317, 67).addBox(-8F, 6F, -2F, 4F, 4F, 4F)
                .texOffs(334, 67).addBox(-9F, 5F, -3F, 2F, 6F, 6F),
                PartPose.offsetAndRotation(-0.12F, 16F, 0F, -0.7156F, 0F, 0F));

        elbow_right.addOrReplaceChild("hand_right", CubeListBuilder.create()
                .texOffs(351, 67).addBox(-4.5F, -2F, -5F, 9F, 9F, 10F)
                .texOffs(390, 67).addBox(-1F, 3F, -5.5F, 6F, 6F, 11F)
                .texOffs(425, 67).addBox(2F, 0F, -6F, 4F, 5F, 5F),
                PartPose.offset(0F, 14F, -0.3F));

        chest.addOrReplaceChild("anchor", CubeListBuilder.create()
                .texOffs(444, 67).addBox(-4F, -4F, -3F, 8F, 8F, 5F)
                .texOffs(471, 67).addBox(-3F, -3F, 1.5F, 6F, 6F, 2F),
                PartPose.offset(0F, -11F, 11F));

        chest.addOrReplaceChild("seal", CubeListBuilder.create()
                .texOffs(444, 67).addBox(-4F, -4F, -2F, 8F, 8F, 5F)
                .texOffs(471, 67).addBox(-3F, -3F, -3F, 6F, 6F, 2F)
                .texOffs(81, 67).addBox(-1.5F, -1.5F, -4F, 3F, 3F, 2F),
                PartPose.offset(0F, -11F, -12F));

        chest.addOrReplaceChild("pendant", CubeListBuilder.create()
                .texOffs(488, 67).addBox(-1F, 0F, -1F, 2F, 4F, 3F)
                .texOffs(473, 37).addBox(-2F, 3.5F, -0.5F, 4F, 1F, 2F)
                .texOffs(499, 67).addBox(-2F, 4.5F, -0.5F, 1F, 5F, 2F)
                .texOffs(499, 67).addBox(1F, 4.5F, -0.5F, 1F, 5F, 2F)
                .texOffs(473, 37).addBox(-2F, 9.5F, -0.5F, 4F, 1F, 2F),
                PartPose.offset(0F, -8F, -13.25F));

        return LayerDefinition.create(mesh, 512, 128);
    }
}
