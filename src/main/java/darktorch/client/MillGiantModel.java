package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** The Giant of the Great Mill, on its feet. Folded up it is a windmill, and nothing but. */
public class MillGiantModel extends EntityModel<LivingEntityRenderState> {
    public MillGiantModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition tower = root.addOrReplaceChild("tower", CubeListBuilder.create()
                .texOffs(0, 170).addBox(-43F, -38F, -37F, 86F, 38F, 74F)
                .texOffs(0, 0).addBox(-45F, -38.5F, -39F, 90F, 5F, 78F)
                .texOffs(0, 357).addBox(-36F, -76F, -32F, 72F, 38F, 64F)
                .texOffs(0, 282).addBox(-37F, -79.5F, -34F, 74F, 7F, 68F)
                .texOffs(284, 282).addBox(-30F, -99F, -27F, 60F, 22F, 54F)
                .texOffs(20, 123).addBox(-10F, -32.2F, -40F, 20F, 32F, 4F)
                .texOffs(336, 0).addBox(-13F, -34F, -43.5F, 26F, 4F, 7F)
                .texOffs(258, 0).addBox(-16F, -64F, -35F, 32F, 20F, 4F)
                .texOffs(332, 145).addBox(-18F, -45.5F, -38.75F, 36F, 3F, 8F)
                .texOffs(302, 43).addBox(-6F, -68F, 31.5F, 12F, 22F, 3F)
                .texOffs(466, 55).addBox(-22.5F, -94F, -29.5F, 9F, 14F, 3F)
                .texOffs(306, 83).addBox(-35.5F, -73.8F, -34.5F, 5F, 35F, 5F)
                .texOffs(466, 55).addBox(13.5F, -94F, -29.5F, 9F, 14F, 3F)
                .texOffs(306, 83).addBox(30.5F, -73.8F, -34.5F, 5F, 35F, 5F),
                PartPose.offsetAndRotation(0F, -48F, 0F, 0F, 0F, 0F));

        PartDefinition cap = tower.addOrReplaceChild("cap", CubeListBuilder.create()
                .texOffs(0, 83).addBox(-43F, -5.5F, -40F, 86F, 7F, 80F)
                .texOffs(0, 282).addBox(-37F, -12.35F, -34F, 74F, 7F, 68F)
                .texOffs(320, 170).addBox(-25F, -19.2F, -22F, 50F, 7F, 44F)
                .texOffs(332, 110).addBox(-17F, -26.05F, -14F, 34F, 7F, 28F)
                .texOffs(258, 24).addBox(-9F, -32.9F, -6F, 18F, 7F, 12F),
                PartPose.offsetAndRotation(0F, -98F, 0F, 0F, 0F, 0F));

        // The lid over the top of its shaft.
        cap.addOrReplaceChild("lid", CubeListBuilder.create()
                .texOffs(0, 46).addBox(-3.5F, -7.5F, -7F, 7F, 9F, 7F),
                PartPose.offset(0F, -32F, 3.5F));

        tower.addOrReplaceChild("pole", CubeListBuilder.create()
                .texOffs(272, 358).addBox(-3.5F, -119F, -3.5F, 7F, 120F, 7F)
                .texOffs(258, 43).addBox(-5.5F, -121F, -5.5F, 11F, 10F, 11F),
                PartPose.offsetAndRotation(0F, -90F, 24F, -2.303835F, 0F, 0F));

        PartDefinition axle = tower.addOrReplaceChild("axle", CubeListBuilder.create()
                .texOffs(300, 358).addBox(-5F, -5F, -35F, 10F, 10F, 36F),
                PartPose.offsetAndRotation(0F, -80F, -25F, 0F, 0F, 0F));

        axle.addOrReplaceChild("boom", CubeListBuilder.create()
                .texOffs(466, 46).addBox(-3F, 0F, -3.5F, 6F, 2F, 7F),
                PartPose.offsetAndRotation(0F, 0F, -30F, 0F, 0F, 0F));

        PartDefinition wheel = axle.addOrReplaceChild("wheel", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, -36F, 0F, 0F, 0F));

        PartDefinition sails = wheel.addOrReplaceChild("sails", CubeListBuilder.create()
                .texOffs(336, 11).addBox(-8.5F, -8.5F, -6.5F, 17F, 17F, 13F)
                .texOffs(28, 46).addBox(-4.5F, -4.5F, -9.5F, 9F, 9F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7853982F));

        PartDefinition sail0 = sails.addOrReplaceChild("sail0", CubeListBuilder.create()
                .texOffs(0, 83).addBox(-2.5F, -79F, -2.5F, 5F, 74F, 5F)
                .texOffs(478, 451).addBox(2F, -78F, -0.5F, 16F, 60F, 1F)
                .texOffs(402, 0).addBox(17F, -79F, -1.5F, 2F, 62F, 3F)
                .texOffs(466, 42).addBox(0.6F, -21F, -2.3F, 18F, 2F, 2F)
                .texOffs(466, 42).addBox(0.6F, -77F, -2.3F, 18F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        sail0.addOrReplaceChild("cloth0", CubeListBuilder.create()
                .texOffs(430, 0).addBox(2F, -78F, -1F, 16F, 60F, 2F),
                PartPose.ZERO);

        PartDefinition sail1 = sails.addOrReplaceChild("sail1", CubeListBuilder.create()
                .texOffs(0, 83).addBox(-2.5F, -79F, -2.5F, 5F, 74F, 5F)
                .texOffs(478, 451).addBox(2F, -78F, -0.5F, 16F, 60F, 1F)
                .texOffs(402, 0).addBox(17F, -79F, -1.5F, 2F, 62F, 3F)
                .texOffs(466, 42).addBox(0.6F, -21F, -2.3F, 18F, 2F, 2F)
                .texOffs(466, 42).addBox(0.6F, -77F, -2.3F, 18F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.570796F));

        sail1.addOrReplaceChild("cloth1", CubeListBuilder.create()
                .texOffs(430, 0).addBox(2F, -78F, -1F, 16F, 60F, 2F),
                PartPose.ZERO);

        PartDefinition sail2 = sails.addOrReplaceChild("sail2", CubeListBuilder.create()
                .texOffs(0, 83).addBox(-2.5F, -79F, -2.5F, 5F, 74F, 5F)
                .texOffs(478, 451).addBox(2F, -78F, -0.5F, 16F, 60F, 1F)
                .texOffs(402, 0).addBox(17F, -79F, -1.5F, 2F, 62F, 3F)
                .texOffs(466, 42).addBox(0.6F, -21F, -2.3F, 18F, 2F, 2F)
                .texOffs(466, 42).addBox(0.6F, -77F, -2.3F, 18F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.141593F));

        sail2.addOrReplaceChild("cloth2", CubeListBuilder.create()
                .texOffs(430, 0).addBox(2F, -78F, -1F, 16F, 60F, 2F),
                PartPose.ZERO);

        PartDefinition sail3 = sails.addOrReplaceChild("sail3", CubeListBuilder.create()
                .texOffs(0, 83).addBox(-2.5F, -79F, -2.5F, 5F, 74F, 5F)
                .texOffs(478, 451).addBox(2F, -78F, -0.5F, 16F, 60F, 1F)
                .texOffs(402, 0).addBox(17F, -79F, -1.5F, 2F, 62F, 3F)
                .texOffs(466, 42).addBox(0.6F, -21F, -2.3F, 18F, 2F, 2F)
                .texOffs(466, 42).addBox(0.6F, -77F, -2.3F, 18F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.712389F));

        sail3.addOrReplaceChild("cloth3", CubeListBuilder.create()
                .texOffs(430, 0).addBox(2F, -78F, -1F, 16F, 60F, 2F),
                PartPose.ZERO);

        tower.addOrReplaceChild("rightSkirt", CubeListBuilder.create()
                .texOffs(336, 0).addBox(-7F, -0.4F, -38.7F, 8F, 32F, 78F),
                PartPose.offsetAndRotation(-41F, -31.6F, 0F, 0F, 0F, 0.418879F));

        PartDefinition rightHip = root.addOrReplaceChild("rightHip", CubeListBuilder.create()
                .texOffs(0, 460).addBox(-5F, -5F, -5F, 10F, 25F, 10F)
                .texOffs(40, 460).addBox(-4F, 18F, -3.5F, 8F, 21F, 8F),
                PartPose.offsetAndRotation(-25F, -48F, 0F, -0.569621F, 0F, 0F));

        PartDefinition rightKnee = rightHip.addOrReplaceChild("rightKnee", CubeListBuilder.create()
                .texOffs(72, 460).addBox(-6F, -5F, -7F, 12F, 11F, 12F)
                .texOffs(120, 460).addBox(-3.5F, 4F, -4F, 7F, 25F, 8F)
                .texOffs(150, 460).addBox(-4F, 23F, -4.5F, 8F, 17F, 9F)
                .texOffs(184, 460).addBox(-5F, 22F, -5.5F, 10F, 4F, 11F),
                PartPose.offsetAndRotation(0F, 38F, 0F, 1.139243F, 0F, 0F));

        rightKnee.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(300, 460).addBox(-8F, 0F, -16F, 16F, 8F, 25F),
                PartPose.offsetAndRotation(0F, 38F, 0F, -0.569621F, 0F, 0F));

        tower.addOrReplaceChild("rightEye", CubeListBuilder.create()
                .texOffs(382, 460).addBox(-2.5F, -5F, -0.25F, 5F, 10F, 1F),
                PartPose.offset(-18F, -87F, -29.5F));

        PartDefinition rightForePane = tower.addOrReplaceChild("rightForePane", CubeListBuilder.create()
                .texOffs(456, 110).addBox(-2F, -13F, -11F, 4F, 26F, 22F),
                PartPose.offsetAndRotation(-36F, -57F, -16F, 0F, 0F, 0F));

        rightForePane.addOrReplaceChild("rightForeShutter", CubeListBuilder.create()
                .texOffs(252, 83).addBox(-1.5F, 0F, -12F, 3F, 28F, 24F),
                PartPose.offsetAndRotation(-3F, -14F, 0F, 0F, 0F, 0F));

        PartDefinition rightForeArm = rightForePane.addOrReplaceChild("rightForeArm", CubeListBuilder.create()
                .texOffs(0, 170).addBox(-6F, -2F, -6.5F, 12F, 34F, 13F),
                PartPose.offsetAndRotation(2F, 0F, 0F, 0F, 0F, -1.570796F));

        PartDefinition rightForeElbow = rightForeArm.addOrReplaceChild("rightForeElbow", CubeListBuilder.create()
                .texOffs(466, 0).addBox(-5F, -1.5F, -5.5F, 10F, 31F, 11F),
                PartPose.offsetAndRotation(0F, 31F, 0F, 0F, 0F, 3.141593F));

        PartDefinition rightForeWrist = rightForeElbow.addOrReplaceChild("rightForeWrist", CubeListBuilder.create()
                .texOffs(246, 170).addBox(-4F, -1.5F, -4.5F, 8F, 31F, 9F),
                PartPose.offsetAndRotation(0F, 29F, 0F, 0F, 0F, -3.141593F));

        rightForeWrist.addOrReplaceChild("rightForeHand", CubeListBuilder.create()
                .texOffs(336, 41).addBox(-4.5F, -1F, -9.5F, 9F, 16F, 19F)
                .texOffs(56, 46).addBox(-3F, 12F, -8.5F, 6F, 12F, 5F)
                .texOffs(56, 46).addBox(-3F, 13F, -2.5F, 6F, 12F, 5F)
                .texOffs(56, 46).addBox(-3F, 12F, 3.5F, 6F, 12F, 5F)
                .texOffs(56, 46).addBox(2F, 4F, -11.5F, 6F, 12F, 5F),
                PartPose.offsetAndRotation(0F, 29F, 0F, 0F, 0F, 0F));

        PartDefinition rightRearPane = tower.addOrReplaceChild("rightRearPane", CubeListBuilder.create()
                .texOffs(456, 110).addBox(-2F, -13F, -11F, 4F, 26F, 22F),
                PartPose.offsetAndRotation(-36F, -57F, 16F, 0F, 0F, 0F));

        rightRearPane.addOrReplaceChild("rightRearShutter", CubeListBuilder.create()
                .texOffs(252, 83).addBox(-1.5F, 0F, -12F, 3F, 28F, 24F),
                PartPose.offsetAndRotation(-3F, -14F, 0F, 0F, 0F, 0F));

        PartDefinition rightRearArm = rightRearPane.addOrReplaceChild("rightRearArm", CubeListBuilder.create()
                .texOffs(0, 170).addBox(-6F, -2F, -6.5F, 12F, 34F, 13F),
                PartPose.offsetAndRotation(2F, 0F, 0F, 0F, 0F, -1.570796F));

        PartDefinition rightRearElbow = rightRearArm.addOrReplaceChild("rightRearElbow", CubeListBuilder.create()
                .texOffs(466, 0).addBox(-5F, -1.5F, -5.5F, 10F, 31F, 11F),
                PartPose.offsetAndRotation(0F, 31F, 0F, 0F, 0F, 3.141593F));

        PartDefinition rightRearWrist = rightRearElbow.addOrReplaceChild("rightRearWrist", CubeListBuilder.create()
                .texOffs(246, 170).addBox(-4F, -1.5F, -4.5F, 8F, 31F, 9F),
                PartPose.offsetAndRotation(0F, 29F, 0F, 0F, 0F, -3.141593F));

        rightRearWrist.addOrReplaceChild("rightRearHand", CubeListBuilder.create()
                .texOffs(336, 41).addBox(-4.5F, -1F, -9.5F, 9F, 16F, 19F)
                .texOffs(56, 46).addBox(-3F, 12F, -8.5F, 6F, 12F, 5F)
                .texOffs(56, 46).addBox(-3F, 13F, -2.5F, 6F, 12F, 5F)
                .texOffs(56, 46).addBox(-3F, 12F, 3.5F, 6F, 12F, 5F)
                .texOffs(56, 46).addBox(2F, 4F, -11.5F, 6F, 12F, 5F),
                PartPose.offsetAndRotation(0F, 29F, 0F, 0F, 0F, 0F));

        tower.addOrReplaceChild("leftSkirt", CubeListBuilder.create()
                .texOffs(336, 0).addBox(-1F, -0.4F, -38.7F, 8F, 32F, 78F),
                PartPose.offsetAndRotation(41F, -31.6F, 0F, 0F, 0F, -0.418879F));

        PartDefinition leftHip = root.addOrReplaceChild("leftHip", CubeListBuilder.create()
                .texOffs(0, 460).addBox(-5F, -5F, -5F, 10F, 25F, 10F)
                .texOffs(40, 460).addBox(-4F, 18F, -3.5F, 8F, 21F, 8F),
                PartPose.offsetAndRotation(25F, -48F, 0F, -0.569621F, 0F, 0F));

        PartDefinition leftKnee = leftHip.addOrReplaceChild("leftKnee", CubeListBuilder.create()
                .texOffs(72, 460).addBox(-6F, -5F, -7F, 12F, 11F, 12F)
                .texOffs(120, 460).addBox(-3.5F, 4F, -4F, 7F, 25F, 8F)
                .texOffs(150, 460).addBox(-4F, 23F, -4.5F, 8F, 17F, 9F)
                .texOffs(184, 460).addBox(-5F, 22F, -5.5F, 10F, 4F, 11F),
                PartPose.offsetAndRotation(0F, 38F, 0F, 1.139243F, 0F, 0F));

        leftKnee.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(300, 460).addBox(-8F, 0F, -16F, 16F, 8F, 25F),
                PartPose.offsetAndRotation(0F, 38F, 0F, -0.569621F, 0F, 0F));

        tower.addOrReplaceChild("leftEye", CubeListBuilder.create()
                .texOffs(382, 460).addBox(-2.5F, -5F, -0.25F, 5F, 10F, 1F),
                PartPose.offset(18F, -87F, -29.5F));

        PartDefinition leftForePane = tower.addOrReplaceChild("leftForePane", CubeListBuilder.create()
                .texOffs(456, 110).addBox(-2F, -13F, -11F, 4F, 26F, 22F),
                PartPose.offsetAndRotation(36F, -57F, -16F, 0F, 0F, 0F));

        leftForePane.addOrReplaceChild("leftForeShutter", CubeListBuilder.create()
                .texOffs(252, 83).addBox(-1.5F, 0F, -12F, 3F, 28F, 24F),
                PartPose.offsetAndRotation(3F, -14F, 0F, 0F, 0F, 0F));

        PartDefinition leftForeArm = leftForePane.addOrReplaceChild("leftForeArm", CubeListBuilder.create()
                .texOffs(0, 170).addBox(-6F, -2F, -6.5F, 12F, 34F, 13F),
                PartPose.offsetAndRotation(-2F, 0F, 0F, 0F, 0F, 1.570796F));

        PartDefinition leftForeElbow = leftForeArm.addOrReplaceChild("leftForeElbow", CubeListBuilder.create()
                .texOffs(466, 0).addBox(-5F, -1.5F, -5.5F, 10F, 31F, 11F),
                PartPose.offsetAndRotation(0F, 31F, 0F, 0F, 0F, -3.141593F));

        PartDefinition leftForeWrist = leftForeElbow.addOrReplaceChild("leftForeWrist", CubeListBuilder.create()
                .texOffs(246, 170).addBox(-4F, -1.5F, -4.5F, 8F, 31F, 9F),
                PartPose.offsetAndRotation(0F, 29F, 0F, 0F, 0F, 3.141593F));

        leftForeWrist.addOrReplaceChild("leftForeHand", CubeListBuilder.create()
                .texOffs(336, 41).addBox(-4.5F, -1F, -9.5F, 9F, 16F, 19F)
                .texOffs(56, 46).addBox(-3F, 12F, -8.5F, 6F, 12F, 5F)
                .texOffs(56, 46).addBox(-3F, 13F, -2.5F, 6F, 12F, 5F)
                .texOffs(56, 46).addBox(-3F, 12F, 3.5F, 6F, 12F, 5F)
                .texOffs(56, 46).addBox(-8F, 4F, -11.5F, 6F, 12F, 5F),
                PartPose.offsetAndRotation(0F, 29F, 0F, 0F, 0F, 0F));

        PartDefinition leftRearPane = tower.addOrReplaceChild("leftRearPane", CubeListBuilder.create()
                .texOffs(456, 110).addBox(-2F, -13F, -11F, 4F, 26F, 22F),
                PartPose.offsetAndRotation(36F, -57F, 16F, 0F, 0F, 0F));

        leftRearPane.addOrReplaceChild("leftRearShutter", CubeListBuilder.create()
                .texOffs(252, 83).addBox(-1.5F, 0F, -12F, 3F, 28F, 24F),
                PartPose.offsetAndRotation(3F, -14F, 0F, 0F, 0F, 0F));

        PartDefinition leftRearArm = leftRearPane.addOrReplaceChild("leftRearArm", CubeListBuilder.create()
                .texOffs(0, 170).addBox(-6F, -2F, -6.5F, 12F, 34F, 13F),
                PartPose.offsetAndRotation(-2F, 0F, 0F, 0F, 0F, 1.570796F));

        PartDefinition leftRearElbow = leftRearArm.addOrReplaceChild("leftRearElbow", CubeListBuilder.create()
                .texOffs(466, 0).addBox(-5F, -1.5F, -5.5F, 10F, 31F, 11F),
                PartPose.offsetAndRotation(0F, 31F, 0F, 0F, 0F, -3.141593F));

        PartDefinition leftRearWrist = leftRearElbow.addOrReplaceChild("leftRearWrist", CubeListBuilder.create()
                .texOffs(246, 170).addBox(-4F, -1.5F, -4.5F, 8F, 31F, 9F),
                PartPose.offsetAndRotation(0F, 29F, 0F, 0F, 0F, 3.141593F));

        leftRearWrist.addOrReplaceChild("leftRearHand", CubeListBuilder.create()
                .texOffs(336, 41).addBox(-4.5F, -1F, -9.5F, 9F, 16F, 19F)
                .texOffs(56, 46).addBox(-3F, 12F, -8.5F, 6F, 12F, 5F)
                .texOffs(56, 46).addBox(-3F, 13F, -2.5F, 6F, 12F, 5F)
                .texOffs(56, 46).addBox(-3F, 12F, 3.5F, 6F, 12F, 5F)
                .texOffs(56, 46).addBox(-8F, 4F, -11.5F, 6F, 12F, 5F),
                PartPose.offsetAndRotation(0F, 29F, 0F, 0F, 0F, 0F));

        return LayerDefinition.create(mesh, 512, 512);
    }
}
