package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class CentipedeHeadModel extends EntityModel<LivingEntityRenderState> {
    public CentipedeHeadModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(0, 52).addBox(-16F, -6F, -19F, 32F, 18F, 30F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0F, 3F, 23F, 0F, 0F, 0F));
        // These sleeves slide back relative to the advancing head to cover the joint.
        neck.addOrReplaceChild("neck_middle", CubeListBuilder.create()
                .texOffs(0, 164).addBox(-15F, -5F, -16F, 30F, 16F, 26F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        neck.addOrReplaceChild("neck_base", CubeListBuilder.create()
                .texOffs(112, 164).addBox(-14F, -4F, -14F, 28F, 14F, 24F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition skull = neck.addOrReplaceChild("skull", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-18F, -4F, -15F, 36F, 18F, 34F, new CubeDeformation(-0.05F, 0F, 0F))
                .texOffs(140, 0).addBox(-14F, 12F, -12F, 28F, 6F, 28F)
                .texOffs(168, 140).addBox(-13F, 3.35F, -18.7F, 26F, 10F, 6F)
                .texOffs(140, 34).addBox(-14F, -8F, -13F, 28F, 9F, 24F),
                PartPose.offsetAndRotation(0F, 0F, -23F, 0F, 0F, 0F));
        skull.addOrReplaceChild("crest", CubeListBuilder.create()
                .texOffs(124, 98).addBox(-21F, -2F, 0F, 42F, 7F, 18F),
                PartPose.offsetAndRotation(0F, -6F, 6F, 0.15708F, 0F, 0F));
        skull.addOrReplaceChild("brow", CubeListBuilder.create()
                .texOffs(0, 122).addBox(-17F, -1F, -2F, 34F, 6F, 13F),
                PartPose.offsetAndRotation(0F, -4F, -18F, 0.261799F, 0F, 0F));
        PartDefinition left_leg = skull.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(112, 202).addBox(-1F, -2.5F, -2.5F, 23F, 5F, 5F)
                .texOffs(232, 123).addBox(0F, -3F, -3F, 5F, 6F, 6F),
                PartPose.offsetAndRotation(16F, 1F, 9F, 0F, 0F, -0.41231F));
        PartDefinition left_knee = left_leg.addOrReplaceChild("left_knee", CubeListBuilder.create()
                .texOffs(168, 202).addBox(-2F, -2F, -2F, 25F, 4F, 4F)
                .texOffs(216, 164).addBox(-2.7F, -2.6F, -2.5F, 6F, 5F, 5F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(21F, 0F, 0F, 0F, 0F, 1.43117F));
        left_knee.addOrReplaceChild("left_claw", CubeListBuilder.create()
                .texOffs(238, 164).addBox(-0.5F, -1.5F, -1.5F, 5F, 3F, 3F)
                .texOffs(238, 170).addBox(4F, -1F, -1F, 4F, 2F, 2F)
                .texOffs(226, 174).addBox(7F, -0.5F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(22F, 0F, 0F, 0F, 0F, 0.244346F));
        PartDefinition right_leg = skull.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(112, 202).addBox(-22F, -2.5F, -2.5F, 23F, 5F, 5F)
                .texOffs(232, 123).addBox(-5F, -3F, -3F, 5F, 6F, 6F),
                PartPose.offsetAndRotation(-16F, 1F, 9F, 0F, 0F, 0.41231F));
        PartDefinition right_knee = right_leg.addOrReplaceChild("right_knee", CubeListBuilder.create()
                .texOffs(168, 202).addBox(-23F, -2F, -2F, 25F, 4F, 4F)
                .texOffs(216, 164).addBox(-3.3F, -2.6F, -2.5F, 6F, 5F, 5F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-21F, 0F, 0F, 0F, 0F, -1.43117F));
        right_knee.addOrReplaceChild("right_claw", CubeListBuilder.create()
                .texOffs(238, 164).addBox(-4.5F, -1.5F, -1.5F, 5F, 3F, 3F)
                .texOffs(238, 170).addBox(-8F, -1F, -1F, 4F, 2F, 2F)
                .texOffs(226, 174).addBox(-10F, -0.5F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(-22F, 0F, 0F, 0F, 0F, -0.244346F));
        skull.addOrReplaceChild("left_cheek", CubeListBuilder.create()
                .texOffs(124, 67).addBox(-3F, -6F, -14F, 10F, 9F, 22F),
                PartPose.offsetAndRotation(15F, 0F, 0F, 0F, 0F, 0.401426F));
        skull.addOrReplaceChild("left_mask", CubeListBuilder.create()
                .texOffs(132, 141).addBox(1F, -1F, -19F, 8F, 6F, 5F)
                .texOffs(134, 152).addBox(2F, 0F, -20F, 6F, 4F, 2F)
                .texOffs(232, 135).addBox(10F, 1F, -16F, 7F, 6F, 5F)
                .texOffs(232, 146).addBox(11F, 2F, -17F, 5F, 4F, 2F)
                .texOffs(158, 141).addBox(2F, 10F, -20F, 2F, 4F, 3F)
                .texOffs(158, 141).addBox(6F, 10F, -20F, 2F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition left_jaw = skull.addOrReplaceChild("left_jaw", CubeListBuilder.create()
                .texOffs(30, 141).addBox(-4F, -3.5F, -4F, 8F, 7F, 8F)
                .texOffs(168, 123).addBox(-3F, -3F, -12F, 6F, 6F, 11F),
                PartPose.offsetAndRotation(12F, 10.55F, -14F, 0F, -0.20944F, 0F));
        PartDefinition left_hook = left_jaw.addOrReplaceChild("left_hook", CubeListBuilder.create()
                .texOffs(0, 141).addBox(-2.5F, -2.5F, -9F, 5F, 5F, 10F),
                PartPose.offsetAndRotation(0F, 0F, -11F, 0F, 0.698132F, 0F));
        left_hook.addOrReplaceChild("left_point", CubeListBuilder.create()
                .texOffs(62, 141).addBox(-1.5F, -1.5F, -10F, 3F, 3F, 11F),
                PartPose.offsetAndRotation(0F, 0F, -8F, 0F, 0.593412F, 0F));
        PartDefinition left_feeler = skull.addOrReplaceChild("left_feeler", CubeListBuilder.create()
                .texOffs(90, 142).addBox(-2F, -2F, -5F, 4F, 4F, 6F)
                .texOffs(94, 123).addBox(-1.5F, -1.5F, -19F, 3F, 3F, 16F),
                PartPose.offsetAndRotation(10F, -6F, -8F, -0.837758F, -0.488692F, 0F));
        PartDefinition left_whisker = left_feeler.addOrReplaceChild("left_whisker", CubeListBuilder.create()
                .texOffs(0, 100).addBox(-1F, -1F, -19F, 2F, 2F, 20F),
                PartPose.offsetAndRotation(0F, 0F, -18F, 0.558505F, 0F, 0F));
        left_whisker.addOrReplaceChild("left_filament", CubeListBuilder.create()
                .texOffs(132, 123).addBox(-0.5F, -0.5F, -16F, 1F, 1F, 17F),
                PartPose.offsetAndRotation(0F, 0F, -18F, 0.593412F, 0F, 0F));
        skull.addOrReplaceChild("right_cheek", CubeListBuilder.create()
                .texOffs(124, 67).addBox(-7F, -6F, -14F, 10F, 9F, 22F),
                PartPose.offsetAndRotation(-15F, 0F, 0F, 0F, 0F, -0.401426F));
        skull.addOrReplaceChild("right_mask", CubeListBuilder.create()
                .texOffs(132, 141).addBox(-9F, -1F, -19F, 8F, 6F, 5F)
                .texOffs(134, 152).addBox(-8F, 0F, -20F, 6F, 4F, 2F)
                .texOffs(232, 135).addBox(-17F, 1F, -16F, 7F, 6F, 5F)
                .texOffs(232, 146).addBox(-16F, 2F, -17F, 5F, 4F, 2F)
                .texOffs(158, 141).addBox(-4F, 10F, -20F, 2F, 4F, 3F)
                .texOffs(158, 141).addBox(-8F, 10F, -20F, 2F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition right_jaw = skull.addOrReplaceChild("right_jaw", CubeListBuilder.create()
                .texOffs(30, 141).addBox(-4F, -3.5F, -4F, 8F, 7F, 8F)
                .texOffs(168, 123).addBox(-3F, -3F, -12F, 6F, 6F, 11F),
                PartPose.offsetAndRotation(-12F, 10.55F, -14F, 0F, 0.20944F, 0F));
        PartDefinition right_hook = right_jaw.addOrReplaceChild("right_hook", CubeListBuilder.create()
                .texOffs(0, 141).addBox(-2.5F, -2.5F, -9F, 5F, 5F, 10F),
                PartPose.offsetAndRotation(0F, 0F, -11F, 0F, -0.698132F, 0F));
        right_hook.addOrReplaceChild("right_point", CubeListBuilder.create()
                .texOffs(62, 141).addBox(-1.5F, -1.5F, -10F, 3F, 3F, 11F),
                PartPose.offsetAndRotation(0F, 0F, -8F, 0F, -0.593412F, 0F));
        PartDefinition right_feeler = skull.addOrReplaceChild("right_feeler", CubeListBuilder.create()
                .texOffs(90, 142).addBox(-2F, -2F, -5F, 4F, 4F, 6F)
                .texOffs(94, 123).addBox(-1.5F, -1.5F, -19F, 3F, 3F, 16F),
                PartPose.offsetAndRotation(-10F, -6F, -8F, -0.837758F, 0.488692F, 0F));
        PartDefinition right_whisker = right_feeler.addOrReplaceChild("right_whisker", CubeListBuilder.create()
                .texOffs(0, 100).addBox(-1F, -1F, -19F, 2F, 2F, 20F),
                PartPose.offsetAndRotation(0F, 0F, -18F, 0.558505F, 0F, 0F));
        right_whisker.addOrReplaceChild("right_filament", CubeListBuilder.create()
                .texOffs(132, 123).addBox(-0.5F, -0.5F, -16F, 1F, 1F, 17F),
                PartPose.offsetAndRotation(0F, 0F, -18F, 0.593412F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
