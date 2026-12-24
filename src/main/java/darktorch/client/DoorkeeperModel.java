package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class DoorkeeperModel extends EntityModel<LivingEntityRenderState> {
    public DoorkeeperModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition keeper = root.addOrReplaceChild("keeper", CubeListBuilder.create(),
                PartPose.offset(0F, -20F, 0F));

        PartDefinition right_hem = keeper.addOrReplaceChild("right_hem", CubeListBuilder.create()
                .texOffs(154, 0).addBox(-5F, 0F, -6.5F, 10F, 21F, 13F)
                .texOffs(82, 57).addBox(-7F, 8.85F, -7F, 4F, 12F, 16F)
                .texOffs(188, 155).addBox(-3F, 9.7F, -8.5F, 6F, 11F, 3F)
                .texOffs(192, 88).addBox(-4.5F, 3.55F, 5.5F, 9F, 17F, 5F)
                .texOffs(172, 113).addBox(-3.5F, 2.4F, 10F, 7F, 18F, 2F),
                PartPose.offset(-5F, 0F, 0F));

        PartDefinition right_knee = right_hem.addOrReplaceChild("right_knee", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-5F, 0F, -6.5F, 10F, 18F, 13F)
                .texOffs(114, 0).addBox(-7F, -0.15F, -7F, 4F, 20F, 16F)
                .texOffs(72, 0).addBox(-9F, 1F, -6.5F, 4F, 20F, 17F)
                .texOffs(122, 57).addBox(-11F, 10.7F, -6F, 4F, 10F, 18F)
                .texOffs(220, 88).addBox(-3F, -0.3F, -8.5F, 6F, 19F, 3F)
                .texOffs(222, 57).addBox(-4.5F, -0.45F, 5.5F, 9F, 20F, 5F)
                .texOffs(168, 135).addBox(-3.5F, -0.6F, 10F, 7F, 14F, 2F)
                .texOffs(140, 184).addBox(-1.5F, 13.4F, 10F, 3F, 3F, 2F),
                PartPose.offset(0F, 21F, 0F));

        right_knee.addOrReplaceChild("right_boot", CubeListBuilder.create()
                .texOffs(82, 113).addBox(-4F, -2F, -9F, 8F, 7F, 14F),
                PartPose.offset(0F, 18F, 0F));

        PartDefinition left_hem = keeper.addOrReplaceChild("left_hem", CubeListBuilder.create()
                .texOffs(154, 0).addBox(-5F, 0F, -6.5F, 10F, 21F, 13F)
                .texOffs(82, 57).addBox(3F, 8.85F, -7F, 4F, 12F, 16F)
                .texOffs(188, 155).addBox(-3F, 9.7F, -8.5F, 6F, 11F, 3F)
                .texOffs(192, 88).addBox(-4.5F, 3.55F, 5.5F, 9F, 17F, 5F)
                .texOffs(172, 113).addBox(-3.5F, 2.4F, 10F, 7F, 18F, 2F),
                PartPose.offset(5F, 0F, 0F));

        PartDefinition left_knee = left_hem.addOrReplaceChild("left_knee", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-5F, 0F, -6.5F, 10F, 18F, 13F)
                .texOffs(114, 0).addBox(3F, -0.15F, -7F, 4F, 20F, 16F)
                .texOffs(72, 0).addBox(5F, 1F, -6.5F, 4F, 20F, 17F)
                .texOffs(122, 57).addBox(7F, 10.7F, -6F, 4F, 10F, 18F)
                .texOffs(220, 88).addBox(-3F, -0.3F, -8.5F, 6F, 19F, 3F)
                .texOffs(222, 57).addBox(-4.5F, -0.45F, 5.5F, 9F, 20F, 5F)
                .texOffs(168, 135).addBox(-3.5F, -0.6F, 10F, 7F, 14F, 2F)
                .texOffs(140, 184).addBox(-1.5F, 13.4F, 10F, 3F, 3F, 2F),
                PartPose.offset(0F, 21F, 0F));

        left_knee.addOrReplaceChild("left_boot", CubeListBuilder.create()
                .texOffs(82, 113).addBox(-4F, -2F, -9F, 8F, 7F, 14F),
                PartPose.offset(0F, 18F, 0F));

        PartDefinition body = keeper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-9F, -28F, -6F, 18F, 29F, 12F)
                .texOffs(0, 135).addBox(-10.5F, -2F, -7.5F, 21F, 5F, 15F)
                .texOffs(0, 88).addBox(-12.5F, -31F, -8.5F, 25F, 8F, 17F)
                .texOffs(72, 135).addBox(-10.5F, -34F, -7.5F, 21F, 5F, 15F)
                .texOffs(96, 171).addBox(-4.5F, -27F, -10.5F, 9F, 9F, 3F)
                .texOffs(144, 135).addBox(-3F, -19F, -7.5F, 6F, 17F, 2F)
                .texOffs(126, 88).addBox(-5.5F, -24F, 6F, 11F, 21F, 2F)
                .texOffs(0, 171).addBox(-5F, -26F, 7.5F, 10F, 10F, 3F)
                .texOffs(230, 171).addBox(-1.5F, -16F, 7.5F, 3F, 6F, 2F)
                .texOffs(188, 171).addBox(-3.5F, -3F, -9F, 7F, 7F, 2F)
                .texOffs(206, 171).addBox(4F, -1F, -12.7F, 6F, 3F, 6F),
                PartPose.offset(0F, 0F, 0F));

        body.addOrReplaceChild("apron", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-4F, 0F, -1F, 8F, 32F, 2F)
                .texOffs(160, 184).addBox(-2F, 32F, -1F, 4F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 2F, -9F, -0.0523599F, 0F, 0F));

        body.addOrReplaceChild("keys", CubeListBuilder.create()
                .texOffs(150, 184).addBox(-4F, 1F, 0.5F, 4F, 4F, 1F)
                .texOffs(140, 171).addBox(-2.5F, 5F, 0.5F, 1F, 9F, 1F)
                .texOffs(180, 184).addBox(-2.3F, 14F, 0.5F, 3F, 2F, 1F)
                .texOffs(150, 184).addBox(0F, 1F, -0.5F, 4F, 4F, 1F)
                .texOffs(120, 184).addBox(1.5F, 5F, -0.5F, 1F, 5F, 1F)
                .texOffs(180, 184).addBox(1.7F, 10F, -0.5F, 3F, 2F, 1F)
                .texOffs(150, 184).addBox(-2F, 1F, -2F, 4F, 4F, 1F)
                .texOffs(26, 171).addBox(-0.5F, 5F, -2F, 1F, 12F, 1F)
                .texOffs(180, 184).addBox(-0.3F, 17F, -2F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(7F, 0F, -11F, -0.0872665F, 0F, 0F));

        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(166, 57).addBox(-8F, -16.2F, -3.7F, 16F, 16F, 12F)
                .texOffs(206, 155).addBox(-6F, -14F, -5F, 12F, 13F, 1F)
                .texOffs(0, 113).addBox(-8.5F, -15F, -10.7F, 3F, 15F, 7F)
                .texOffs(144, 171).addBox(-7F, -16F, -11F, 2F, 4F, 6F)
                .texOffs(0, 113).addBox(5.5F, -15F, -10.7F, 3F, 15F, 7F)
                .texOffs(144, 171).addBox(5F, -16F, -11F, 2F, 4F, 6F)
                .texOffs(20, 113).addBox(-6.5F, -19F, -10F, 13F, 4F, 18F)
                .texOffs(186, 135).addBox(-4.5F, -21F, -9F, 9F, 2F, 14F)
                .texOffs(74, 184).addBox(-3.5F, -20.3F, -11F, 7F, 5F, 2F)
                .texOffs(172, 184).addBox(-1.5F, -16F, -11.5F, 3F, 3F, 1F),
                PartPose.offset(0F, -32F, 0F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(46, 57).addBox(-4F, -3F, -5F, 8F, 19F, 10F)
                .texOffs(126, 113).addBox(-6.3F, -4F, -6.5F, 10F, 8F, 13F),
                PartPose.offset(-14F, -26F, 0F));

        PartDefinition right_elbow = right_arm.addOrReplaceChild("right_elbow", CubeListBuilder.create()
                .texOffs(152, 88).addBox(-4.5F, 0F, -5.5F, 9F, 12F, 11F)
                .texOffs(0, 155).addBox(-5F, 10F, -6F, 10F, 4F, 12F)
                .texOffs(0, 184).addBox(-2.5F, 14F, -2.5F, 5F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 15F, 0F, -1.5708F, 0F, 0F));

        PartDefinition right_wrist = right_elbow.addOrReplaceChild("right_wrist", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 19F, 0F, 1.5708F, 0F, 0F));

        PartDefinition right_hand = right_wrist.addOrReplaceChild("right_hand", CubeListBuilder.create()
                .texOffs(30, 171).addBox(-3F, -3F, -3F, 6F, 7F, 6F)
                .texOffs(20, 184).addBox(2F, -2F, -3.3F, 2F, 4F, 4F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(46, 57).addBox(-4F, -3F, -5F, 8F, 19F, 10F)
                .texOffs(126, 113).addBox(-3.7F, -4F, -6.5F, 10F, 8F, 13F),
                PartPose.offset(14F, -26F, 0F));

        PartDefinition left_elbow = left_arm.addOrReplaceChild("left_elbow", CubeListBuilder.create()
                .texOffs(152, 88).addBox(-4.5F, 0F, -5.5F, 9F, 12F, 11F)
                .texOffs(0, 155).addBox(-5F, 10F, -6F, 10F, 4F, 12F)
                .texOffs(0, 184).addBox(-2.5F, 14F, -2.5F, 5F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 15F, 0F, -0.436332F, 0F, 0F));

        PartDefinition left_wrist = left_elbow.addOrReplaceChild("left_wrist", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 19F, 0F, 0.436332F, 0F, 0F));

        left_wrist.addOrReplaceChild("left_hand", CubeListBuilder.create()
                .texOffs(30, 171).addBox(-3F, -3F, -3F, 6F, 7F, 6F)
                .texOffs(20, 184).addBox(-4F, -2F, -3.3F, 2F, 4F, 4F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition staff = right_hand.addOrReplaceChild("staff", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -19F, -1.5F, 3F, 54F, 3F)
                .texOffs(120, 171).addBox(-2.5F, 33F, -2.5F, 5F, 6F, 5F)
                .texOffs(92, 184).addBox(-2F, 38F, -2F, 4F, 3F, 4F)
                .texOffs(124, 184).addBox(-2F, -16F, -2F, 4F, 2F, 4F)
                .texOffs(124, 184).addBox(-2F, -6F, -2F, 4F, 2F, 4F)
                .texOffs(124, 184).addBox(-2F, 5F, -2F, 4F, 2F, 4F)
                .texOffs(124, 184).addBox(-2F, 29F, -2F, 4F, 2F, 4F)
                .texOffs(160, 171).addBox(-3.5F, -20F, -3.5F, 7F, 3F, 7F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition lantern = staff.addOrReplaceChild("lantern", CubeListBuilder.create()
                .texOffs(84, 88).addBox(-5.5F, -7F, -5F, 11F, 14F, 10F)
                .texOffs(44, 155).addBox(-7.5F, 7F, -7F, 15F, 2F, 14F)
                .texOffs(102, 155).addBox(-7.5F, -9F, -7F, 15F, 2F, 14F)
                .texOffs(54, 171).addBox(-5.5F, -12F, -5F, 11F, 3F, 10F)
                .texOffs(32, 184).addBox(-3.5F, -14F, -3F, 7F, 2F, 6F)
                .texOffs(108, 184).addBox(-1.5F, -18F, -1.5F, 3F, 4F, 3F)
                .texOffs(160, 135).addBox(5F, -7.5F, 4F, 2F, 15F, 2F)
                .texOffs(160, 135).addBox(5F, -7.5F, -6F, 2F, 15F, 2F)
                .texOffs(160, 135).addBox(-7F, -7.5F, 4F, 2F, 15F, 2F)
                .texOffs(160, 135).addBox(-7F, -7.5F, -6F, 2F, 15F, 2F),
                PartPose.offset(0F, -28F, 0F));

        lantern.addOrReplaceChild("shutter", CubeListBuilder.create()
                .texOffs(160, 155).addBox(-6F, 0F, -1F, 12F, 14F, 2F)
                .texOffs(58, 184).addBox(-3F, 4F, -2F, 6F, 6F, 2F),
                PartPose.offsetAndRotation(0F, -7F, -6.2F, -1.65806F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
