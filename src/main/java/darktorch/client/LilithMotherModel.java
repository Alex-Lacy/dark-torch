package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LilithMotherModel extends EntityModel<LivingEntityRenderState> {
    public LilithMotherModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -42F, 0F, 0F, 0F, 0F));
        PartDefinition mantle = body.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(158, 86).addBox(-11F, -5F, -6.5F, 22F, 14F, 13F)
                .texOffs(0, 63).addBox(-8F, 7F, -5.5F, 16F, 18F, 11F)
                .texOffs(194, 135).addBox(-8.5F, 15F, -6F, 17F, 2F, 12F)
                .texOffs(0, 118).addBox(-4F, -12F, -4F, 8F, 9F, 8F)
                .texOffs(146, 113).addBox(-14F, -6F, -6.7F, 28F, 6F, 16F)
                .texOffs(88, 149).addBox(-2.5F, -4F, -8.6F, 5F, 6F, 2F)
                .texOffs(252, 84).addBox(-0.5F, 2F, -7.8F, 1F, 10F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition skirt = mantle.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(150, 0).addBox(-8.5F, 0F, -6F, 17F, 32F, 12F)
                .texOffs(82, 51).addBox(-11F, 23F, -8F, 22F, 23F, 16F),
                PartPose.offsetAndRotation(0F, 17F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("seed", CubeListBuilder.create()
                .texOffs(50, 151).addBox(-4F, -4F, -4F, 8F, 8F, 8F)
                .texOffs(224, 149).addBox(-3F, -6F, -3F, 6F, 12F, 6F),
                PartPose.offsetAndRotation(0F, 34F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("train", CubeListBuilder.create()
                .texOffs(82, 0).addBox(-12F, 0F, -2F, 24F, 47F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 5F, 0.24F, 0F, 0F));
        skirt.addOrReplaceChild("apron", CubeListBuilder.create()
                .texOffs(208, 0).addBox(-6F, 0F, -1.5F, 12F, 40F, 3F),
                PartPose.offsetAndRotation(0F, 0F, -6F, -0.14F, 0F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -10F, -1F, -0.11F, 0F, 0F));
        PartDefinition hollow = head.addOrReplaceChild("hollow", CubeListBuilder.create()
                .texOffs(96, 90).addBox(-6.5F, -12F, -6F, 13F, 14F, 12F)
                .texOffs(54, 90).addBox(-8F, -11.7F, 3.8F, 16F, 22F, 5F)
                .texOffs(232, 69).addBox(-8.5F, -11F, -6.5F, 3F, 17F, 7F)
                .texOffs(252, 69).addBox(-6.7F, -10F, -7.1F, 1F, 14F, 1F)
                .texOffs(252, 106).addBox(-6.7F, 4F, -7.1F, 1F, 3F, 1F)
                .texOffs(232, 69).addBox(5.5F, -11F, -6.5F, 3F, 17F, 7F)
                .texOffs(252, 69).addBox(5.7F, -10F, -7.1F, 1F, 14F, 1F)
                .texOffs(252, 106).addBox(5.7F, 4F, -7.1F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition crown = head.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(34, 117).addBox(-9F, -3F, -8.5F, 18F, 5F, 17F)
                .texOffs(0, 149).addBox(-2F, -4F, -10F, 4F, 7F, 2F)
                .texOffs(8, 135).addBox(-1F, -15F, -8.7F, 2F, 11F, 2F)
                .texOffs(50, 139).addBox(-1F, -12F, 7F, 2F, 10F, 2F),
                PartPose.offsetAndRotation(0F, -11F, 0F, 0F, 0F, 0F));
        crown.addOrReplaceChild("right_spire0", CubeListBuilder.create()
                .texOffs(58, 139).addBox(-1.5F, -8F, -1.5F, 3F, 9F, 3F)
                .texOffs(252, 101).addBox(-0.5F, -11F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(-5F, -2F, -8F, 0F, 0F, -0.24F));
        crown.addOrReplaceChild("right_spire1", CubeListBuilder.create()
                .texOffs(234, 93).addBox(-1.5F, -15F, -1.5F, 3F, 16F, 3F)
                .texOffs(252, 95).addBox(-0.5F, -19F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(-8F, -2F, -2F, 0F, 0F, -0.46F));
        crown.addOrReplaceChild("right_spire2", CubeListBuilder.create()
                .texOffs(234, 112).addBox(-1.5F, -11F, -1.5F, 3F, 12F, 3F)
                .texOffs(252, 101).addBox(-0.5F, -14F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(-7F, -2F, 6F, 0F, 0F, -0.32F));
        hollow.addOrReplaceChild("right_hair", CubeListBuilder.create()
                .texOffs(208, 43).addBox(-3.5F, 0F, -2.5F, 7F, 38F, 5F)
                .texOffs(138, 0).addBox(-5.5F, 6F, -0.2F, 3F, 42F, 3F)
                .texOffs(238, 0).addBox(1.5F, 15F, 0.5F, 3F, 38F, 3F),
                PartPose.offsetAndRotation(-6F, -6F, 7F, 0.25F, 0F, 0.22F));
        mantle.addOrReplaceChild("right_collar", CubeListBuilder.create()
                .texOffs(246, 93).addBox(-1F, 0F, -0.5F, 2F, 14F, 1F),
                PartPose.offsetAndRotation(-2F, 0F, -7.4F, 0F, 0F, 2.05F));
        skirt.addOrReplaceChild("right_gore", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, 0F, -7F, 7F, 49F, 14F),
                PartPose.offsetAndRotation(-6F, 0F, 0F, 0F, 0F, 0.24F));
        skirt.addOrReplaceChild("right_stole", CubeListBuilder.create()
                .texOffs(42, 0).addBox(-3F, 0F, -1.5F, 6F, 50F, 3F),
                PartPose.offsetAndRotation(-6F, 0F, -6F, -0.2F, 0F, 0.21F));
        skirt.addOrReplaceChild("right_tail", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-2.5F, 0F, -3F, 5F, 46F, 6F),
                PartPose.offsetAndRotation(-7F, 0F, 4F, 0.18F, 0F, 0.39F));
        PartDefinition right_arm = mantle.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(104, 135).addBox(-5F, -2F, -6F, 10F, 9F, 12F)
                .texOffs(0, 92).addBox(-4F, 5F, -4.5F, 8F, 17F, 9F)
                .texOffs(148, 135).addBox(-5.5F, 15F, -6F, 11F, 9F, 12F),
                PartPose.offsetAndRotation(-13F, -2F, 0F, -0.32F, 0F, 0.46F));
        right_arm.addOrReplaceChild("right_drape", CubeListBuilder.create()
                .texOffs(232, 43).addBox(-4.5F, 0F, -1.5F, 9F, 23F, 3F),
                PartPose.offsetAndRotation(0F, 18F, 5F, 0.54F, 0F, -0.24F));
        PartDefinition right_forearm = right_arm.addOrReplaceChild("right_forearm", CubeListBuilder.create()
                .texOffs(34, 92).addBox(-2.5F, 0F, -2.5F, 5F, 18F, 5F)
                .texOffs(194, 149).addBox(-3F, 14F, -3F, 6F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 22F, 0F, -0.62F, 0F, -0.24F));
        PartDefinition right_hand = right_forearm.addOrReplaceChild("right_hand", CubeListBuilder.create()
                .texOffs(16, 139).addBox(-4.5F, 0F, -2F, 9F, 9F, 4F),
                PartPose.offsetAndRotation(0F, 17F, 0F, 0.28F, 0F, -0.26F));
        right_hand.addOrReplaceChild("right_thumb", CubeListBuilder.create()
                .texOffs(78, 139).addBox(-1F, 0F, -1.5F, 2F, 8F, 3F),
                PartPose.offsetAndRotation(4F, 2F, 0F, -0.45F, 0F, -0.63F));
        right_hand.addOrReplaceChild("right_index", CubeListBuilder.create()
                .texOffs(70, 139).addBox(-1F, 0F, -1F, 2F, 10F, 2F)
                .texOffs(218, 149).addBox(-1F, 10F, -1F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(3.375F, 8F, 0F, -0.14F, 0F, -0.18F));
        right_hand.addOrReplaceChild("right_middle", CubeListBuilder.create()
                .texOffs(0, 135).addBox(-1F, 0F, -1F, 2F, 12F, 2F)
                .texOffs(218, 149).addBox(-1F, 12F, -1F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(1.125F, 8F, 0F, -0.14F, 0F, -0.06F));
        right_hand.addOrReplaceChild("right_ring", CubeListBuilder.create()
                .texOffs(42, 139).addBox(-1F, 0F, -1F, 2F, 11F, 2F)
                .texOffs(218, 149).addBox(-1F, 11F, -1F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(-1.125F, 8F, 0F, -0.14F, 0F, 0.06F));
        right_hand.addOrReplaceChild("right_little", CubeListBuilder.create()
                .texOffs(88, 139).addBox(-1F, 0F, -1F, 2F, 8F, 2F)
                .texOffs(218, 149).addBox(-1F, 8F, -1F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(-3.375F, 8F, 0F, -0.14F, 0F, 0.18F));
        crown.addOrReplaceChild("left_spire0", CubeListBuilder.create()
                .texOffs(58, 139).addBox(-1.5F, -8F, -1.5F, 3F, 9F, 3F)
                .texOffs(252, 101).addBox(-0.5F, -11F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(5F, -2F, -8F, 0F, 0F, 0.24F));
        crown.addOrReplaceChild("left_spire1", CubeListBuilder.create()
                .texOffs(234, 93).addBox(-1.5F, -15F, -1.5F, 3F, 16F, 3F)
                .texOffs(252, 95).addBox(-0.5F, -19F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(8F, -2F, -2F, 0F, 0F, 0.46F));
        crown.addOrReplaceChild("left_spire2", CubeListBuilder.create()
                .texOffs(234, 112).addBox(-1.5F, -11F, -1.5F, 3F, 12F, 3F)
                .texOffs(252, 101).addBox(-0.5F, -14F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(7F, -2F, 6F, 0F, 0F, 0.32F));
        hollow.addOrReplaceChild("left_hair", CubeListBuilder.create()
                .texOffs(208, 43).addBox(-3.5F, 0F, -2.5F, 7F, 38F, 5F)
                .texOffs(138, 0).addBox(2.5F, 6F, -0.2F, 3F, 42F, 3F)
                .texOffs(238, 0).addBox(-4.5F, 15F, 0.5F, 3F, 38F, 3F),
                PartPose.offsetAndRotation(6F, -6F, 7F, 0.25F, 0F, -0.22F));
        mantle.addOrReplaceChild("left_collar", CubeListBuilder.create()
                .texOffs(246, 93).addBox(-1F, 0F, -0.5F, 2F, 14F, 1F),
                PartPose.offsetAndRotation(2F, 0F, -7.4F, 0F, 0F, -2.05F));
        skirt.addOrReplaceChild("left_gore", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, 0F, -7F, 7F, 49F, 14F),
                PartPose.offsetAndRotation(6F, 0F, 0F, 0F, 0F, -0.24F));
        skirt.addOrReplaceChild("left_stole", CubeListBuilder.create()
                .texOffs(42, 0).addBox(-3F, 0F, -1.5F, 6F, 50F, 3F),
                PartPose.offsetAndRotation(6F, 0F, -6F, -0.2F, 0F, -0.21F));
        skirt.addOrReplaceChild("left_tail", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-2.5F, 0F, -3F, 5F, 46F, 6F),
                PartPose.offsetAndRotation(7F, 0F, 4F, 0.18F, 0F, -0.39F));
        PartDefinition left_arm = mantle.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(104, 135).addBox(-5F, -2F, -6F, 10F, 9F, 12F)
                .texOffs(0, 92).addBox(-4F, 5F, -4.5F, 8F, 17F, 9F)
                .texOffs(148, 135).addBox(-5.5F, 15F, -6F, 11F, 9F, 12F),
                PartPose.offsetAndRotation(13F, -2F, 0F, -0.32F, 0F, -0.46F));
        left_arm.addOrReplaceChild("left_drape", CubeListBuilder.create()
                .texOffs(232, 43).addBox(-4.5F, 0F, -1.5F, 9F, 23F, 3F),
                PartPose.offsetAndRotation(0F, 18F, 5F, 0.54F, 0F, 0.24F));
        PartDefinition left_forearm = left_arm.addOrReplaceChild("left_forearm", CubeListBuilder.create()
                .texOffs(34, 92).addBox(-2.5F, 0F, -2.5F, 5F, 18F, 5F)
                .texOffs(194, 149).addBox(-3F, 14F, -3F, 6F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 22F, 0F, -0.62F, 0F, 0.24F));
        PartDefinition left_hand = left_forearm.addOrReplaceChild("left_hand", CubeListBuilder.create()
                .texOffs(16, 139).addBox(-4.5F, 0F, -2F, 9F, 9F, 4F),
                PartPose.offsetAndRotation(0F, 17F, 0F, 0.28F, 0F, 0.26F));
        left_hand.addOrReplaceChild("left_thumb", CubeListBuilder.create()
                .texOffs(78, 139).addBox(-1F, 0F, -1.5F, 2F, 8F, 3F),
                PartPose.offsetAndRotation(-4F, 2F, 0F, -0.45F, 0F, 0.63F));
        left_hand.addOrReplaceChild("left_index", CubeListBuilder.create()
                .texOffs(70, 139).addBox(-1F, 0F, -1F, 2F, 10F, 2F)
                .texOffs(218, 149).addBox(-1F, 10F, -1F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(-3.375F, 8F, 0F, -0.14F, 0F, 0.18F));
        left_hand.addOrReplaceChild("left_middle", CubeListBuilder.create()
                .texOffs(0, 135).addBox(-1F, 0F, -1F, 2F, 12F, 2F)
                .texOffs(218, 149).addBox(-1F, 12F, -1F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(-1.125F, 8F, 0F, -0.14F, 0F, 0.06F));
        left_hand.addOrReplaceChild("left_ring", CubeListBuilder.create()
                .texOffs(42, 139).addBox(-1F, 0F, -1F, 2F, 11F, 2F)
                .texOffs(218, 149).addBox(-1F, 11F, -1F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(1.125F, 8F, 0F, -0.14F, 0F, -0.06F));
        left_hand.addOrReplaceChild("left_little", CubeListBuilder.create()
                .texOffs(88, 139).addBox(-1F, 0F, -1F, 2F, 8F, 2F)
                .texOffs(218, 149).addBox(-1F, 8F, -1F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(3.375F, 8F, 0F, -0.14F, 0F, -0.18F));
        return LayerDefinition.create(mesh, 256, 176);
    }
}
