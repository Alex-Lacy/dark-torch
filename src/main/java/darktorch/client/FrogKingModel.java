package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class FrogKingModel extends EntityModel<LivingEntityRenderState> {
    public FrogKingModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
            PartPose.offset(0F, 12F, 0F));

        PartDefinition trunk = body.addOrReplaceChild("trunk", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-18F, -11F, -9F, 36F, 20F, 30F)
            .texOffs(132, 39).addBox(-16F, 4F, -11F, 32F, 8F, 30F)
            .texOffs(0, 87).addBox(-14F, -7F, 16F, 28F, 15F, 10F)
            .texOffs(0, 112).addBox(-13F, -14F, -5F, 26F, 5F, 24F),
            PartPose.offset(0F, 0F, 0F));

        PartDefinition head = trunk.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(100, 140).addBox(-20F, -8F, -17F, 40F, 8F, 18F)
            .texOffs(130, 209).addBox(-16F, -6.2F, -19F, 32F, 6F, 4F)
            .texOffs(114, 188).addBox(-17F, -11F, -14.5F, 34F, 6F, 15F)
            .texOffs(0, 207).addBox(-12F, -12F, -11F, 24F, 3F, 14F),
            PartPose.offset(0F, -8F, -5F));

        head.addOrReplaceChild("gullet", CubeListBuilder.create()
            .texOffs(130, 219).addBox(-18F, -3.8F, -9.6F, 36F, 8F, 2F),
            PartPose.offset(0F, 0F, 0F));

        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(0, 166).addBox(-19.5F, 0.25F, -17F, 39F, 5F, 18F)
            .texOffs(0, 224).addBox(-15.5F, 0.45F, -19F, 31F, 4F, 4F)
            .texOffs(166, 166).addBox(-15F, 3F, -16.6F, 30F, 5F, 14F),
            PartPose.offset(0F, 0F, 0F));

        jaw.addOrReplaceChild("throat", CubeListBuilder.create()
            .texOffs(0, 141).addBox(-7F, -2F, -7F, 14F, 10F, 14F)
            .texOffs(0, 144).addBox(-11F, -1.2F, -5.6F, 22F, 8F, 11F)
            .texOffs(216, 141).addBox(-5F, 0.2F, -8.6F, 10F, 6F, 4F)
            .texOffs(0, 191).addBox(-12.6F, 0F, -3.8F, 25F, 6F, 8F)
            .texOffs(76, 209).addBox(-6F, 5F, -4.4F, 12F, 4F, 9F),
            PartPose.offset(0F, 7F, -13F));

        jaw.addOrReplaceChild("tongue", CubeListBuilder.create()
            .texOffs(212, 195).addBox(-2.5F, -1F, -5F, 5F, 2F, 5F)
            .texOffs(76, 72).addBox(-4F, -1.5F, -6F, 8F, 3F, 2F),
            PartPose.offset(0F, 0.1F, -10.5F));

        head.addOrReplaceChild("nostril_left", CubeListBuilder.create()
            .texOffs(96, 72).addBox(-2F, -1F, -1.5F, 4F, 2F, 3F),
            PartPose.offsetAndRotation(8F, -6.35F, -18F, 0F, -0.20944F, 0F));

        head.addOrReplaceChild("ridge_left", CubeListBuilder.create()
            .texOffs(206, 0).addBox(-5.5F, -6F, -5F, 11F, 8F, 12F),
            PartPose.offsetAndRotation(12F, -9F, -8F, -0.139626F, -0.174533F, 0F));

        PartDefinition eye_left = head.addOrReplaceChild("eye_left", CubeListBuilder.create()
            .texOffs(206, 20).addBox(-4F, -4F, -3.5F, 8F, 8F, 7F),
            PartPose.offsetAndRotation(12F, -12F, -12F, 0F, -0.261799F, 0F));

        eye_left.addOrReplaceChild("lid_left", CubeListBuilder.create()
            .texOffs(212, 185).addBox(-4.5F, 0F, -4F, 9F, 2F, 8F),
            PartPose.offset(0F, -4.6F, 0F));

        PartDefinition mantle_left = trunk.addOrReplaceChild("mantle_left", CubeListBuilder.create()
            .texOffs(76, 77).addBox(-14.8F, -6F, -13.38F, 15F, 8F, 27F)
            .texOffs(0, 50).addBox(-5.5F, -4.2F, -15.5F, 7F, 6F, 31F)
            .texOffs(76, 50).addBox(-13F, -8F, -8F, 10F, 4F, 18F)
            .texOffs(100, 134).addBox(-5.7F, -6.5F, -10F, 3F, 2F, 4F)
            .texOffs(114, 134).addBox(-12F, -9F, 4F, 4F, 2F, 4F)
            .texOffs(130, 134).addBox(-2.5F, -5F, 7.5F, 3F, 3F, 3F)
            .texOffs(110, 72).addBox(-7.5F, -9F, -3.5F, 3F, 2F, 3F),
            PartPose.offsetAndRotation(15F, -9F, 7F, 0F, 0F, 0.15708F));

        mantle_left.addOrReplaceChild("shoot_left", CubeListBuilder.create()
            .texOffs(216, 117).addBox(-1.5F, -10F, -1.5F, 3F, 11F, 3F)
            .texOffs(206, 35).addBox(-1F, -11F, -1.1F, 2F, 2F, 2F)
            .texOffs(216, 131).addBox(1.4F, -6.85F, 0F, 2F, 8F, 2F),
            PartPose.offsetAndRotation(-11F, -7F, -8F, 0.174533F, 0F, 0.174533F));

        trunk.addOrReplaceChild("brood_left", CubeListBuilder.create()
            .texOffs(72, 141).addBox(-3.5F, -3F, -3.5F, 7F, 4F, 7F)
            .texOffs(90, 189).addBox(-4F, -4.1F, -5F, 8F, 4F, 4F)
            .texOffs(214, 35).addBox(-3F, -5F, -5.2F, 2F, 2F, 2F)
            .texOffs(232, 195).addBox(-4.6F, -2F, -1.2F, 2F, 3F, 4F)
            .texOffs(214, 35).addBox(1F, -5F, -5.2F, 2F, 2F, 2F)
            .texOffs(232, 195).addBox(2.6F, -2F, -1.2F, 2F, 3F, 4F),
            PartPose.offsetAndRotation(7F, -16F, 10F, -0.15708F, -0.418879F, 0F));

        PartDefinition thigh_left = body.addOrReplaceChild("thigh_left", CubeListBuilder.create()
            .texOffs(132, 0).addBox(-7F, -8F, -19.5F, 14F, 16F, 23F)
            .texOffs(100, 112).addBox(-5F, -10F, -15.5F, 10F, 5F, 17F)
            .texOffs(160, 111).addBox(-2F, -5F, -20F, 10F, 11F, 18F)
            .texOffs(228, 117).addBox(2.5F, -7F, -17F, 5F, 4F, 8F)
            .texOffs(122, 72).addBox(5.35F, -8.45F, -16.5F, 2F, 2F, 3F)
            .texOffs(72, 152).addBox(4.3F, -6F, -7F, 4F, 5F, 6F),
            PartPose.offsetAndRotation(17F, -2.8F, 15F, 0.314159F, -0.20944F, 0F));

        PartDefinition shin_left = thigh_left.addOrReplaceChild("shin_left", CubeListBuilder.create()
            .texOffs(160, 77).addBox(-4F, -4F, -2.5F, 8F, 9F, 25F),
            PartPose.offsetAndRotation(5F, 2F, -15F, -0.418879F, 0.244346F, 0F));

        shin_left.addOrReplaceChild("foot_left", CubeListBuilder.create()
            .texOffs(114, 166).addBox(-4F, -2F, -16F, 8F, 4F, 18F)
            .texOffs(228, 129).addBox(-3.8F, -1.12F, -23.5F, 2F, 3F, 9F)
            .texOffs(228, 129).addBox(-1F, -1.12F, -22.5F, 2F, 3F, 9F)
            .texOffs(228, 129).addBox(1.8F, -1.12F, -21.5F, 2F, 3F, 9F),
            PartPose.offsetAndRotation(0F, 4F, 20F, 0.11397F, -0.118857F, -0.0888373F));

        PartDefinition arm_left = body.addOrReplaceChild("arm_left", CubeListBuilder.create()
            .texOffs(226, 77).addBox(-3.5F, -3F, -4F, 7F, 12F, 8F),
            PartPose.offsetAndRotation(16F, -3F, -8F, -0.453786F, 0F, -0.418879F));

        PartDefinition wrist_left = arm_left.addOrReplaceChild("wrist_left", CubeListBuilder.create()
            .texOffs(226, 97).addBox(-3F, -2F, -3.5F, 6F, 13F, 7F),
            PartPose.offsetAndRotation(0F, 7F, 0F, -0.541052F, 0F, 0.680678F));

        PartDefinition hand_left = wrist_left.addOrReplaceChild("hand_left", CubeListBuilder.create()
            .texOffs(216, 152).addBox(-4F, -2F, -5.5F, 8F, 4F, 7F),
            PartPose.offsetAndRotation(0F, 11.5F, -0.9F, 0.938638F, -0.0858702F, -0.460592F));

        hand_left.addOrReplaceChild("finger0_left", CubeListBuilder.create()
            .texOffs(72, 189).addBox(-1F, -1F, -6.5F, 2F, 2F, 7F)
            .texOffs(142, 134).addBox(-1.5F, -0.8F, -8F, 3F, 2F, 3F),
            PartPose.offsetAndRotation(-2.8F, 0.6F, -4F, 0.226893F, 0.314159F, 0F));

        hand_left.addOrReplaceChild("finger1_left", CubeListBuilder.create()
            .texOffs(72, 189).addBox(-1F, -1F, -6.5F, 2F, 2F, 7F)
            .texOffs(142, 134).addBox(-1.5F, -0.8F, -8F, 3F, 2F, 3F),
            PartPose.offsetAndRotation(0F, 0.6F, -4F, 0.226893F, 0F, 0F));

        hand_left.addOrReplaceChild("finger2_left", CubeListBuilder.create()
            .texOffs(72, 189).addBox(-1F, -1F, -6.5F, 2F, 2F, 7F)
            .texOffs(142, 134).addBox(-1.5F, -0.8F, -8F, 3F, 2F, 3F),
            PartPose.offsetAndRotation(2.8F, 0.6F, -4F, 0.226893F, -0.314159F, 0F));

        head.addOrReplaceChild("nostril_right", CubeListBuilder.create()
            .texOffs(96, 72).addBox(-2F, -1F, -1.5F, 4F, 2F, 3F),
            PartPose.offsetAndRotation(-8F, -6.35F, -18F, 0F, 0.20944F, 0F));

        head.addOrReplaceChild("ridge_right", CubeListBuilder.create()
            .texOffs(206, 0).addBox(-5.5F, -6F, -5F, 11F, 8F, 12F),
            PartPose.offsetAndRotation(-12F, -9F, -8F, -0.139626F, 0.174533F, 0F));

        PartDefinition eye_right = head.addOrReplaceChild("eye_right", CubeListBuilder.create()
            .texOffs(206, 20).addBox(-4F, -4F, -3.5F, 8F, 8F, 7F),
            PartPose.offsetAndRotation(-12F, -12F, -12F, 0F, 0.261799F, 0F));

        eye_right.addOrReplaceChild("lid_right", CubeListBuilder.create()
            .texOffs(212, 185).addBox(-4.5F, 0F, -4F, 9F, 2F, 8F),
            PartPose.offset(0F, -4.6F, 0F));

        PartDefinition mantle_right = trunk.addOrReplaceChild("mantle_right", CubeListBuilder.create()
            .texOffs(76, 77).addBox(-0.2F, -6F, -13.62F, 15F, 8F, 27F)
            .texOffs(0, 50).addBox(-1.5F, -4.2F, -15.5F, 7F, 6F, 31F)
            .texOffs(76, 50).addBox(3F, -8F, -8F, 10F, 4F, 18F)
            .texOffs(100, 134).addBox(2.7F, -6.5F, -10F, 3F, 2F, 4F)
            .texOffs(114, 134).addBox(8F, -9F, 4F, 4F, 2F, 4F)
            .texOffs(130, 134).addBox(-0.5F, -5F, 7.5F, 3F, 3F, 3F)
            .texOffs(110, 72).addBox(4.5F, -9F, -3.5F, 3F, 2F, 3F),
            PartPose.offsetAndRotation(-15F, -9F, 7F, 0F, 0F, -0.15708F));

        mantle_right.addOrReplaceChild("shoot_right", CubeListBuilder.create()
            .texOffs(216, 117).addBox(-1.5F, -10F, -1.5F, 3F, 11F, 3F)
            .texOffs(206, 35).addBox(-1F, -11F, -1.1F, 2F, 2F, 2F)
            .texOffs(216, 131).addBox(-3.4F, -6.85F, 0F, 2F, 8F, 2F),
            PartPose.offsetAndRotation(11F, -7F, -8F, 0.174533F, 0F, -0.174533F));

        trunk.addOrReplaceChild("brood_right", CubeListBuilder.create()
            .texOffs(72, 141).addBox(-3.5F, -3F, -3.5F, 7F, 4F, 7F)
            .texOffs(90, 189).addBox(-4F, -4.1F, -5F, 8F, 4F, 4F)
            .texOffs(214, 35).addBox(-3F, -5F, -5.2F, 2F, 2F, 2F)
            .texOffs(232, 195).addBox(-4.6F, -2F, -1.2F, 2F, 3F, 4F)
            .texOffs(214, 35).addBox(1F, -5F, -5.2F, 2F, 2F, 2F)
            .texOffs(232, 195).addBox(2.6F, -2F, -1.2F, 2F, 3F, 4F),
            PartPose.offsetAndRotation(-7F, -16F, 10F, -0.15708F, 0.418879F, 0F));

        PartDefinition thigh_right = body.addOrReplaceChild("thigh_right", CubeListBuilder.create()
            .texOffs(132, 0).addBox(-7F, -8F, -19.5F, 14F, 16F, 23F)
            .texOffs(100, 112).addBox(-5F, -10F, -15.5F, 10F, 5F, 17F)
            .texOffs(160, 111).addBox(-8F, -5F, -20F, 10F, 11F, 18F)
            .texOffs(228, 117).addBox(-7.5F, -7F, -17F, 5F, 4F, 8F)
            .texOffs(122, 72).addBox(-7.35F, -8.45F, -16.5F, 2F, 2F, 3F)
            .texOffs(72, 152).addBox(-8.3F, -6F, -7F, 4F, 5F, 6F),
            PartPose.offsetAndRotation(-17F, -2.8F, 15F, 0.314159F, 0.20944F, 0F));

        PartDefinition shin_right = thigh_right.addOrReplaceChild("shin_right", CubeListBuilder.create()
            .texOffs(160, 77).addBox(-4F, -4F, -2.5F, 8F, 9F, 25F),
            PartPose.offsetAndRotation(-5F, 2F, -15F, -0.418879F, -0.244346F, 0F));

        shin_right.addOrReplaceChild("foot_right", CubeListBuilder.create()
            .texOffs(114, 166).addBox(-4F, -2F, -16F, 8F, 4F, 18F)
            .texOffs(228, 129).addBox(1.8F, -1.12F, -23.5F, 2F, 3F, 9F)
            .texOffs(228, 129).addBox(-1F, -1.12F, -22.5F, 2F, 3F, 9F)
            .texOffs(228, 129).addBox(-3.8F, -1.12F, -21.5F, 2F, 3F, 9F),
            PartPose.offsetAndRotation(0F, 4F, 20F, 0.11397F, 0.118857F, 0.0888373F));

        PartDefinition arm_right = body.addOrReplaceChild("arm_right", CubeListBuilder.create()
            .texOffs(226, 77).addBox(-3.5F, -3F, -4F, 7F, 12F, 8F),
            PartPose.offsetAndRotation(-16F, -3F, -8F, -0.453786F, 0F, 0.418879F));

        PartDefinition wrist_right = arm_right.addOrReplaceChild("wrist_right", CubeListBuilder.create()
            .texOffs(226, 97).addBox(-3F, -2F, -3.5F, 6F, 13F, 7F),
            PartPose.offsetAndRotation(0F, 7F, 0F, -0.541052F, 0F, -0.680678F));

        PartDefinition hand_right = wrist_right.addOrReplaceChild("hand_right", CubeListBuilder.create()
            .texOffs(216, 152).addBox(-4F, -2F, -5.5F, 8F, 4F, 7F),
            PartPose.offsetAndRotation(0F, 11.5F, -0.9F, 0.938638F, 0.0858702F, 0.460592F));

        hand_right.addOrReplaceChild("finger0_right", CubeListBuilder.create()
            .texOffs(72, 189).addBox(-1F, -1F, -6.5F, 2F, 2F, 7F)
            .texOffs(142, 134).addBox(-1.5F, -0.8F, -8F, 3F, 2F, 3F),
            PartPose.offsetAndRotation(2.8F, 0.6F, -4F, 0.226893F, -0.314159F, 0F));

        hand_right.addOrReplaceChild("finger1_right", CubeListBuilder.create()
            .texOffs(72, 189).addBox(-1F, -1F, -6.5F, 2F, 2F, 7F)
            .texOffs(142, 134).addBox(-1.5F, -0.8F, -8F, 3F, 2F, 3F),
            PartPose.offsetAndRotation(-0F, 0.6F, -4F, 0.226893F, 0F, 0F));

        hand_right.addOrReplaceChild("finger2_right", CubeListBuilder.create()
            .texOffs(72, 189).addBox(-1F, -1F, -6.5F, 2F, 2F, 7F)
            .texOffs(142, 134).addBox(-1.5F, -0.8F, -8F, 3F, 2F, 3F),
            PartPose.offsetAndRotation(-2.8F, 0.6F, -4F, 0.226893F, 0.314159F, 0F));

        head.addOrReplaceChild("spire", CubeListBuilder.create()
            .texOffs(236, 20).addBox(-2F, -10F, -2F, 4F, 11F, 4F)
            .texOffs(130, 134).addBox(-1.5F, -12F, -1.5F, 3F, 3F, 3F),
            PartPose.offsetAndRotation(0F, -11F, 0F, 0.418879F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
