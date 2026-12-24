package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class MalachModel extends EntityModel<LivingEntityRenderState> {
    public MalachModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition malach = root.addOrReplaceChild("malach", CubeListBuilder.create(),
                PartPose.offset(0F, -9F, 0F));
        PartDefinition body = malach.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(178, 0).addBox(-7F, -24F, -5F, 14F, 26F, 10F)
                .texOffs(16, 94).addBox(-9F, -28F, -6F, 18F, 12F, 12F)
                .texOffs(0, 138).addBox(-7.5F, -6F, -5.5F, 15F, 4F, 11F)
                .texOffs(116, 119).addBox(-10F, -29F, -6.5F, 20F, 3F, 13F)
                .texOffs(120, 94).addBox(-3F, -25F, -7F, 6F, 21F, 2F)
                .texOffs(0, 153).addBox(-4F, -27F, -8F, 8F, 8F, 2F)
                .texOffs(72, 61).addBox(-6F, -23.8F, 4.5F, 12F, 26F, 3F),
                PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("stump", CubeListBuilder.create()
                .texOffs(44, 153).addBox(-4F, -2F, -3F, 8F, 3F, 6F)
                .texOffs(98, 153).addBox(-3F, -3F, -2F, 3F, 2F, 4F)
                .texOffs(182, 153).addBox(1F, -2.6F, -1F, 2F, 2F, 3F),
                PartPose.offset(0F, -29F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(152, 94).addBox(-5F, -12F, -5F, 10F, 12F, 10F)
                .texOffs(12, 119).addBox(-6F, -12.8F, -4.6F, 12F, 5F, 12F)
                .texOffs(52, 138).addBox(-6.5F, -10.9F, -5.8F, 13F, 2F, 13F)
                .texOffs(104, 138).addBox(-5.5F, -10.45F, 3.7F, 11F, 11F, 4F)
                .texOffs(112, 153).addBox(-1F, -7.8F, -6.35F, 2F, 4F, 2F)
                .texOffs(192, 153).addBox(-1.5F, -11.6F, -6.65F, 3F, 4F, 1F)
                .texOffs(0, 230).addBox(-3F, -4.1F, -5.6F, 6F, 4F, 2F),
                PartPose.offset(0F, -29F, 0F));
        head.addOrReplaceChild("right_wave", CubeListBuilder.create()
                .texOffs(16, 230).addBox(-7F, -0.5F, -5.9F, 7F, 3F, 12F),
                PartPose.offsetAndRotation(0F, -13.65F, 0F, -0.04F, 0F, -0.29F));
        head.addOrReplaceChild("right_brow", CubeListBuilder.create()
                .texOffs(54, 230).addBox(-4F, -1F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(-0.4F, -7.05F, -4.9F, 0F, 0F, -0.065F));
        head.addOrReplaceChild("right_lock", CubeListBuilder.create()
                .texOffs(60, 119).addBox(-1.7F, -9.8F, -4.75F, 3F, 10F, 7F)
                .texOffs(120, 153).addBox(-2F, -6.5F, -5.25F, 3F, 4F, 2F),
                PartPose.offsetAndRotation(-5F, 0F, 0F, 0.13F, -0.13F, -0.09F));
        body.addOrReplaceChild("right_drape", CubeListBuilder.create()
                .texOffs(66, 230).addBox(-2F, -1F, -1.5F, 4F, 20F, 3F),
                PartPose.offsetAndRotation(-8F, -26F, -6F, 0.04F, -0.24F, -0.34F));
        PartDefinition right_leg = malach.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(102, 61).addBox(-4F, -1.85F, -4.85F, 8F, 19F, 10F)
                .texOffs(0, 119).addBox(-1F, -1F, -6.5F, 4F, 17F, 2F),
                PartPose.offset(-4.2F, 0F, 0F));
        right_leg.addOrReplaceChild("right_flare", CubeListBuilder.create()
                .texOffs(220, 61).addBox(-4.5F, 0.18F, -4F, 3F, 16F, 10F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.206F));
        PartDefinition right_knee = right_leg.addOrReplaceChild("right_knee", CubeListBuilder.create()
                .texOffs(150, 61).addBox(-4.16F, 0F, -5.5F, 8F, 16F, 12F)
                .texOffs(182, 119).addBox(-3.8F, 1F, -7.35F, 4F, 14F, 2F)
                .texOffs(190, 61).addBox(-6.8F, 0.8F, -4.95F, 3F, 15F, 12F),
                PartPose.offset(0F, 15F, 0F));
        right_knee.addOrReplaceChild("right_foot", CubeListBuilder.create()
                .texOffs(194, 119).addBox(-3.5F, -1F, -9F, 7F, 4F, 12F),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(76, 94).addBox(-3.5F, -3F, -3.5F, 7F, 17F, 7F)
                .texOffs(80, 119).addBox(-4.5F, -5.2F, -4.5F, 9F, 8F, 9F)
                .texOffs(190, 138).addBox(-5F, 2F, -5.2F, 10F, 2F, 10F),
                PartPose.offset(-11F, -24F, 0F));
        PartDefinition right_elbow = right_arm.addOrReplaceChild("right_elbow", CubeListBuilder.create()
                .texOffs(224, 94).addBox(-3F, -2F, -3F, 6F, 14F, 6F)
                .texOffs(162, 138).addBox(-3.5F, 6.15F, -3.5F, 7F, 6F, 7F),
                PartPose.offsetAndRotation(0F, 12F, 0F, -1.5708F, 0F, 0F));
        PartDefinition right_hand = right_elbow.addOrReplaceChild("right_hand", CubeListBuilder.create()
                .texOffs(230, 138).addBox(-3F, -3F, -3F, 6F, 6F, 6F)
                .texOffs(88, 153).addBox(1.6F, -2F, -3.5F, 2F, 4F, 3F),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-10.5F, -10F, 0F, 9F, 40F, 5F),
                PartPose.offset(-5F, -22F, 7F));
        right_wing.addOrReplaceChild("right_arch", CubeListBuilder.create()
                .texOffs(132, 0).addBox(-3.5F, -29F, -1F, 7F, 34F, 7F)
                .texOffs(138, 61).addBox(-2F, -28F, -2F, 4F, 27F, 2F),
                PartPose.offsetAndRotation(-4F, 0F, 0F, 0F, 0F, -0.83776F));
        right_wing.addOrReplaceChild("right_pinion0", CubeListBuilder.create().mirror()
                .texOffs(0, 0).addBox(-2.5F, 0F, 0F, 5F, 57F, 4F)
                .texOffs(208, 94).addBox(-2.68F, -1F, -1.5F, 5F, 18F, 3F),
                PartPose.offsetAndRotation(-10F, -7F, 2.21F, 0F, 0F, -0.12217F));
        right_wing.addOrReplaceChild("right_pinion1", CubeListBuilder.create().mirror()
                .texOffs(18, 0).addBox(-2.5F, 0F, 0F, 5F, 52F, 4F)
                .texOffs(192, 94).addBox(-2.68F, -1F, -1.5F, 5F, 19F, 3F),
                PartPose.offsetAndRotation(-14F, -9.4F, 1.06F, 0F, 0F, -0.06981F));
        right_wing.addOrReplaceChild("right_pinion2", CubeListBuilder.create().mirror()
                .texOffs(44, 0).addBox(-2.5F, 0F, 0F, 5F, 47F, 4F)
                .texOffs(136, 94).addBox(-2.68F, -1F, -1.5F, 5F, 20F, 3F),
                PartPose.offsetAndRotation(-18F, -11.8F, -0.09F, 0F, 0F, -0.01745F));
        right_wing.addOrReplaceChild("right_pinion3", CubeListBuilder.create().mirror()
                .texOffs(78, 0).addBox(-2.5F, 0F, 0F, 5F, 42F, 4F)
                .texOffs(104, 94).addBox(-2.68F, -1F, -1.5F, 5F, 21F, 3F),
                PartPose.offsetAndRotation(-22F, -14.2F, -1.24F, 0F, 0F, 0.03491F));
        right_wing.addOrReplaceChild("right_pinion4", CubeListBuilder.create().mirror()
                .texOffs(160, 0).addBox(-2.5F, 0F, 0F, 5F, 37F, 4F)
                .texOffs(0, 94).addBox(-2.68F, -1F, -1.5F, 5F, 22F, 3F),
                PartPose.offsetAndRotation(-26F, -16.6F, -2.39F, 0F, 0F, 0.08727F));
        head.addOrReplaceChild("left_wave", CubeListBuilder.create()
                .texOffs(16, 230).addBox(0F, -0.5F, -5.9F, 7F, 3F, 12F),
                PartPose.offsetAndRotation(0F, -13.65F, 0F, -0.04F, 0F, 0.29F));
        head.addOrReplaceChild("left_brow", CubeListBuilder.create()
                .texOffs(54, 230).addBox(0F, -1F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0.4F, -7.05F, -4.9F, 0F, 0F, 0.065F));
        head.addOrReplaceChild("left_lock", CubeListBuilder.create()
                .texOffs(60, 119).addBox(-1.3F, -9.8F, -4.75F, 3F, 10F, 7F)
                .texOffs(120, 153).addBox(-1F, -6.5F, -5.25F, 3F, 4F, 2F),
                PartPose.offsetAndRotation(5F, 0F, 0F, 0.13F, 0.13F, 0.09F));
        body.addOrReplaceChild("left_drape", CubeListBuilder.create()
                .texOffs(66, 230).addBox(-2F, -1F, -1.5F, 4F, 20F, 3F),
                PartPose.offsetAndRotation(8F, -26F, -6F, 0.04F, 0.24F, 0.34F));
        PartDefinition left_leg = malach.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(102, 61).addBox(-4F, -1.85F, -4.85F, 8F, 19F, 10F)
                .texOffs(0, 119).addBox(-3F, -1F, -6.5F, 4F, 17F, 2F),
                PartPose.offset(4.2F, 0F, 0F));
        left_leg.addOrReplaceChild("left_flare", CubeListBuilder.create()
                .texOffs(220, 61).addBox(1.5F, 0.18F, -4F, 3F, 16F, 10F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.206F));
        PartDefinition left_knee = left_leg.addOrReplaceChild("left_knee", CubeListBuilder.create()
                .texOffs(150, 61).addBox(-3.84F, 0F, -5.5F, 8F, 16F, 12F)
                .texOffs(182, 119).addBox(-0.2F, 1F, -7.35F, 4F, 14F, 2F)
                .texOffs(190, 61).addBox(3.8F, 0.8F, -4.95F, 3F, 15F, 12F),
                PartPose.offset(0F, 15F, 0F));
        left_knee.addOrReplaceChild("left_foot", CubeListBuilder.create()
                .texOffs(194, 119).addBox(-3.5F, -1F, -9F, 7F, 4F, 12F),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(76, 94).addBox(-3.5F, -3F, -3.5F, 7F, 17F, 7F)
                .texOffs(80, 119).addBox(-4.5F, -5.2F, -4.5F, 9F, 8F, 9F)
                .texOffs(190, 138).addBox(-5F, 2F, -5.2F, 10F, 2F, 10F),
                PartPose.offset(11F, -24F, 0F));
        PartDefinition left_elbow = left_arm.addOrReplaceChild("left_elbow", CubeListBuilder.create()
                .texOffs(224, 94).addBox(-3F, -2F, -3F, 6F, 14F, 6F)
                .texOffs(162, 138).addBox(-3.5F, 6.15F, -3.5F, 7F, 6F, 7F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
        left_elbow.addOrReplaceChild("left_hand", CubeListBuilder.create()
                .texOffs(230, 138).addBox(-3F, -3F, -3F, 6F, 6F, 6F)
                .texOffs(88, 153).addBox(-3.6F, -2F, -3.5F, 2F, 4F, 3F),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(96, 0).addBox(1.5F, -10F, 0F, 9F, 40F, 5F),
                PartPose.offset(5F, -22F, 7F));
        left_wing.addOrReplaceChild("left_arch", CubeListBuilder.create()
                .texOffs(132, 0).addBox(-3.5F, -29F, -1F, 7F, 34F, 7F)
                .texOffs(138, 61).addBox(-2F, -28F, -2F, 4F, 27F, 2F),
                PartPose.offsetAndRotation(4F, 0F, 0F, 0F, 0F, 0.83776F));
        left_wing.addOrReplaceChild("left_pinion0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, 0F, 0F, 5F, 57F, 4F)
                .texOffs(208, 94).addBox(-2.32F, -1F, -1.5F, 5F, 18F, 3F),
                PartPose.offsetAndRotation(10F, -7F, 2.21F, 0F, 0F, 0.12217F));
        left_wing.addOrReplaceChild("left_pinion1", CubeListBuilder.create()
                .texOffs(18, 0).addBox(-2.5F, 0F, 0F, 5F, 52F, 4F)
                .texOffs(192, 94).addBox(-2.32F, -1F, -1.5F, 5F, 19F, 3F),
                PartPose.offsetAndRotation(14F, -9.4F, 1.06F, 0F, 0F, 0.06981F));
        left_wing.addOrReplaceChild("left_pinion2", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-2.5F, 0F, 0F, 5F, 47F, 4F)
                .texOffs(136, 94).addBox(-2.32F, -1F, -1.5F, 5F, 20F, 3F),
                PartPose.offsetAndRotation(18F, -11.8F, -0.09F, 0F, 0F, 0.01745F));
        left_wing.addOrReplaceChild("left_pinion3", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-2.5F, 0F, 0F, 5F, 42F, 4F)
                .texOffs(104, 94).addBox(-2.32F, -1F, -1.5F, 5F, 21F, 3F),
                PartPose.offsetAndRotation(22F, -14.2F, -1.24F, 0F, 0F, -0.03491F));
        left_wing.addOrReplaceChild("left_pinion4", CubeListBuilder.create()
                .texOffs(160, 0).addBox(-2.5F, 0F, 0F, 5F, 37F, 4F)
                .texOffs(0, 94).addBox(-2.32F, -1F, -1.5F, 5F, 22F, 3F),
                PartPose.offsetAndRotation(26F, -16.6F, -2.39F, 0F, 0F, -0.08727F));
        right_hand.addOrReplaceChild("sword", CubeListBuilder.create()
                .texOffs(134, 138).addBox(-1F, -1F, -6F, 2F, 2F, 12F)
                .texOffs(72, 153).addBox(-2F, -2F, -7.5F, 4F, 4F, 4F)
                .texOffs(130, 153).addBox(-8F, -1.5F, 5F, 16F, 3F, 3F)
                .texOffs(20, 153).addBox(-3F, -2F, 4F, 6F, 4F, 6F)
                .texOffs(0, 61).addBox(-2.5F, -1F, 8F, 5F, 2F, 31F)
                .texOffs(168, 153).addBox(-1.5F, -0.9F, 39F, 3F, 2F, 4F)
                .texOffs(200, 153).addBox(-0.5F, -0.8F, 43F, 1F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition light = body.addOrReplaceChild("light", CubeListBuilder.create(),
                PartPose.offset(0F, -20F, 13F));
        // The two faces carry mirrored cutouts so the tracery reads from either side.
        light.addOrReplaceChild("right_aureole", CubeListBuilder.create()
                .texOffs(0, 164).addBox(-54F, -36F, 0F, 54F, 64F, 1F),
                PartPose.offsetAndRotation(-2F, 0F, 0F, 0F, 0.28F, 0F));
        light.addOrReplaceChild("left_aureole", CubeListBuilder.create()
                .texOffs(110, 164).addBox(0F, -36F, 0F, 54F, 64F, 1F),
                PartPose.offsetAndRotation(2F, 0F, 0F, 0F, -0.28F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
