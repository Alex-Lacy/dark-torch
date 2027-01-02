package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class VeiledHillModel extends EntityModel<LivingEntityRenderState> {
    public VeiledHillModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition skirt = root.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(172, 76).addBox(-14F, -24.2F, -8.5F, 14F, 24F, 19F)
                .texOffs(0, 108).addBox(-22F, -13.1F, -16F, 22F, 13F, 22F)
                .texOffs(0, 79).addBox(-26F, -7.05F, -2F, 26F, 7F, 22F)
                .texOffs(0, 108).addBox(-22F, -13.1F, 6F, 22F, 13F, 22F)
                .texOffs(0, 79).addBox(-26F, -7.05F, 20F, 26F, 7F, 22F)
                .texOffs(172, 76).addBox(0F, -24.2F, -8.5F, 14F, 24F, 19F)
                .texOffs(0, 108).addBox(0F, -13.1F, -16F, 22F, 13F, 22F)
                .texOffs(0, 79).addBox(0F, -7.05F, -2F, 26F, 7F, 22F)
                .texOffs(0, 108).addBox(0F, -13.1F, 6F, 22F, 13F, 22F)
                .texOffs(0, 79).addBox(0F, -7.05F, 20F, 26F, 7F, 22F)
                .texOffs(0, 108).addBox(1F, -13.3F, -27F, 22F, 13F, 22F)
                .texOffs(0, 79).addBox(0F, -7.2F, -34F, 26F, 7F, 22F)
                .texOffs(0, 79).addBox(14F, -6.9F, -7F, 26F, 7F, 22F)
                .texOffs(0, 108).addBox(-23F, -13.3F, -27F, 22F, 13F, 22F)
                .texOffs(0, 79).addBox(-26F, -7.2F, -34F, 26F, 7F, 22F)
                .texOffs(0, 79).addBox(-40F, -6.9F, -7F, 26F, 7F, 22F),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("leftPleat", CubeListBuilder.create()
                .texOffs(198, 119).addBox(-7F, 0F, -4.5F, 14F, 26F, 9F),
                PartPose.offsetAndRotation(8F, -24.2F, -7F, -0.645772F, 0F, -0.174533F));
        skirt.addOrReplaceChild("leftBank", CubeListBuilder.create()
                .texOffs(88, 115).addBox(-5F, -1F, -11F, 10F, 24F, 22F),
                PartPose.offsetAndRotation(18F, -17.2F, 3F, 0F, 0F, -1.012291F));
        skirt.addOrReplaceChild("leftFold", CubeListBuilder.create()
                .texOffs(88, 115).addBox(-5F, -1F, -11F, 10F, 24F, 22F),
                PartPose.offsetAndRotation(13F, -23F, 1F, 0F, 0F, -0.593412F));
        skirt.addOrReplaceChild("leftTrain", CubeListBuilder.create()
                .texOffs(198, 119).addBox(-7F, -1F, -4.5F, 14F, 26F, 9F),
                PartPose.offsetAndRotation(12F, -22F, 13F, 0.837758F, 0F, -0.331613F));
        skirt.addOrReplaceChild("rightPleat", CubeListBuilder.create()
                .texOffs(198, 119).addBox(-7F, 0F, -4.5F, 14F, 26F, 9F),
                PartPose.offsetAndRotation(-8F, -24.2F, -7F, -0.645772F, 0F, 0.174533F));
        skirt.addOrReplaceChild("rightBank", CubeListBuilder.create()
                .texOffs(88, 115).addBox(-5F, -1F, -11F, 10F, 24F, 22F),
                PartPose.offsetAndRotation(-18F, -17.2F, 3F, 0F, 0F, 1.012291F));
        skirt.addOrReplaceChild("rightFold", CubeListBuilder.create()
                .texOffs(88, 115).addBox(-5F, -1F, -11F, 10F, 24F, 22F),
                PartPose.offsetAndRotation(-13F, -23F, 1F, 0F, 0F, 0.593412F));
        skirt.addOrReplaceChild("rightTrain", CubeListBuilder.create()
                .texOffs(198, 119).addBox(-7F, -1F, -4.5F, 14F, 26F, 9F),
                PartPose.offsetAndRotation(-12F, -22F, 13F, 0.837758F, 0F, 0.331613F));
        PartDefinition waist = root.addOrReplaceChild("waist", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 2F, 0F, 0F, 0F, 0F));
        PartDefinition spine = waist.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-12.85F, -25F, -9F, 26F, 27F, 18F)
                .texOffs(108, 0).addBox(-16F, -27F, -8.7F, 32F, 11F, 20F)
                .texOffs(0, 0).addBox(-13F, -29.1F, -12F, 26F, 6F, 28F)
                .texOffs(34, 177).addBox(-4F, -25F, -12.5F, 8F, 25F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.453786F, 0F, 0F));
        PartDefinition mantle = spine.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(172, 31).addBox(-15.85F, 0F, -0.5F, 32F, 38F, 7F)
                .texOffs(60, 177).addBox(-6.5F, 1F, 5F, 13F, 41F, 4F),
                PartPose.offsetAndRotation(0F, -26F, 10F, -0.05236F, 0F, 0F));
        mantle.addOrReplaceChild("leftWing", CubeListBuilder.create()
                .texOffs(94, 161).addBox(-6F, 0F, -3F, 12F, 38F, 6F)
                .texOffs(130, 216).addBox(1.5F, 5F, -5.5F, 7F, 30F, 5F),
                PartPose.offsetAndRotation(11F, 1F, 3F, 0.087266F, 0F, -0.331613F));
        mantle.addOrReplaceChild("rightWing", CubeListBuilder.create()
                .texOffs(94, 161).addBox(-6F, 0F, -3F, 12F, 38F, 6F)
                .texOffs(130, 216).addBox(-8.5F, 5F, -5.5F, 7F, 30F, 5F),
                PartPose.offsetAndRotation(-11F, 1F, 3F, 0.087266F, 0F, 0.331613F));
        PartDefinition hood = spine.addOrReplaceChild("hood", CubeListBuilder.create()
                .texOffs(0, 143).addBox(-10F, -19F, -2.2F, 20F, 20F, 14F)
                .texOffs(0, 0).addBox(-13F, -22F, -16F, 26F, 6F, 28F)
                .texOffs(152, 154).addBox(-8F, -24F, -9.5F, 16F, 4F, 17F)
                .texOffs(0, 245).addBox(-12F, -18.9F, -17.5F, 24F, 3F, 3F)
                .texOffs(152, 119).addBox(-9.5F, -16F, -6F, 19F, 19F, 4F)
                .texOffs(108, 31).addBox(8F, -18F, -15F, 6F, 23F, 26F)
                .texOffs(108, 31).addBox(-14F, -18F, -15F, 6F, 23F, 26F),
                PartPose.offsetAndRotation(0F, -25F, -3F, 0.314159F, -0.994838F, 0F));
        hood.addOrReplaceChild("leftVeil", CubeListBuilder.create()
                .texOffs(88, 34).addBox(-2.5F, 0F, -2.5F, 5F, 32F, 5F)
                .texOffs(218, 154).addBox(-1F, 1F, 1F, 6F, 37F, 8F)
                .texOffs(94, 205).addBox(-0.5F, 2F, 7.5F, 7F, 31F, 11F)
                .texOffs(246, 76).addBox(-3F, 1F, -3F, 2F, 25F, 2F),
                PartPose.offsetAndRotation(11F, -18F, -14F, 0.139626F, 0F, -0.191986F));
        hood.addOrReplaceChild("leftFall", CubeListBuilder.create()
                .texOffs(0, 177).addBox(-5.5F, 0F, -1F, 11F, 36F, 6F)
                .texOffs(152, 80).addBox(1F, 3F, 4F, 6F, 30F, 4F),
                PartPose.offsetAndRotation(9F, -17F, 9F, 0.401426F, 0F, -0.279253F));
        hood.addOrReplaceChild("rightVeil", CubeListBuilder.create()
                .texOffs(88, 34).addBox(-2.5F, 0F, -2.5F, 5F, 32F, 5F)
                .texOffs(218, 154).addBox(-5F, 1F, 1F, 6F, 37F, 8F)
                .texOffs(94, 205).addBox(-6.5F, 2F, 7.5F, 7F, 31F, 11F)
                .texOffs(246, 76).addBox(1F, 1F, -3F, 2F, 25F, 2F),
                PartPose.offsetAndRotation(-11F, -18F, -14F, 0.139626F, 0F, 0.191986F));
        hood.addOrReplaceChild("rightFall", CubeListBuilder.create()
                .texOffs(0, 177).addBox(-5.5F, 0F, -1F, 11F, 36F, 6F)
                .texOffs(152, 80).addBox(-7F, 3F, 4F, 6F, 30F, 4F),
                PartPose.offsetAndRotation(-9F, -17F, 9F, 0.401426F, 0F, 0.279253F));
        PartDefinition bell = hood.addOrReplaceChild("bell", CubeListBuilder.create()
                .texOffs(130, 175).addBox(-7.5F, -7F, -2.5F, 15F, 15F, 3F)
                .texOffs(32, 251).addBox(-6F, -6F, -4F, 12F, 2F, 2F)
                .texOffs(246, 164).addBox(-6F, -4F, -4F, 2F, 8F, 2F)
                .texOffs(32, 251).addBox(-6F, 4F, -4F, 12F, 2F, 2F)
                .texOffs(246, 164).addBox(4F, -4F, -4F, 2F, 8F, 2F)
                .texOffs(0, 252).addBox(-7F, -7F, -6F, 14F, 2F, 2F)
                .texOffs(246, 119).addBox(-7F, -5F, -6F, 2F, 10F, 2F)
                .texOffs(0, 252).addBox(-7F, 5F, -6F, 14F, 2F, 2F)
                .texOffs(246, 119).addBox(5F, -5F, -6F, 2F, 10F, 2F)
                .texOffs(130, 193).addBox(-8F, -8F, -8F, 16F, 2F, 2F)
                .texOffs(238, 76).addBox(-8F, -6F, -8F, 2F, 12F, 2F)
                .texOffs(130, 193).addBox(-8F, 6F, -8F, 16F, 2F, 2F)
                .texOffs(238, 76).addBox(6F, -6F, -8F, 2F, 12F, 2F),
                PartPose.offsetAndRotation(0F, -7F, -6F, 0F, 0F, 0F));
        bell.addOrReplaceChild("tongue", CubeListBuilder.create()
                .texOffs(176, 142).addBox(-1F, -1F, -9.5F, 2F, 2F, 9F)
                .texOffs(96, 71).addBox(-1.5F, -2F, -11.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition leftArm = spine.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(96, 80).addBox(-6F, -4F, -7F, 12F, 21F, 14F)
                .texOffs(0, 219).addBox(-7F, -6F, -6.75F, 14F, 10F, 16F)
                .texOffs(60, 222).addBox(2F, -1F, -3.5F, 6F, 19F, 11F),
                PartPose.offsetAndRotation(17F, -21F, 0F, -0.959931F, 0F, -0.20944F));
        PartDefinition leftElbow = leftArm.addOrReplaceChild("leftElbow", CubeListBuilder.create()
                .texOffs(212, 0).addBox(-5F, -3F, -5.5F, 10F, 18F, 11F)
                .texOffs(130, 199).addBox(-5.5F, 10.2F, -6F, 11F, 5F, 12F),
                PartPose.offsetAndRotation(0F, 15F, 0F, -0.715585F, 0F, 0.20944F));
        PartDefinition leftHand = leftElbow.addOrReplaceChild("leftHand", CubeListBuilder.create()
                .texOffs(152, 142).addBox(-4F, -2F, -4.2F, 8F, 8F, 4F),
                PartPose.offsetAndRotation(0F, 15F, 0F, 1.22173F, 0F, 0F));
        leftHand.addOrReplaceChild("leftFinger0", CubeListBuilder.create()
                .texOffs(238, 90).addBox(-1F, 0.1F, -1F, 2F, 8F, 2F)
                .texOffs(88, 71).addBox(-0.87F, 7F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-3F, 5F, -3F, -0.20944F, 0F, 0.139626F));
        leftHand.addOrReplaceChild("leftFinger1", CubeListBuilder.create()
                .texOffs(246, 152).addBox(-1F, 0.1F, -1F, 2F, 10F, 2F)
                .texOffs(88, 71).addBox(-0.87F, 9F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-1F, 5F, -3F, -0.10472F, 0F, 0.069813F));
        leftHand.addOrReplaceChild("leftFinger2", CubeListBuilder.create()
                .texOffs(246, 131).addBox(-1F, 0.1F, -1F, 2F, 9F, 2F)
                .texOffs(88, 71).addBox(-0.87F, 8F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1F, 5F, -3F, 0F, 0F, 0F));
        leftHand.addOrReplaceChild("leftFinger3", CubeListBuilder.create()
                .texOffs(94, 247).addBox(-1F, 0.1F, -1F, 2F, 7F, 2F)
                .texOffs(88, 71).addBox(-0.87F, 6F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(3F, 5F, -3F, 0.10472F, 0F, -0.069813F));
        leftHand.addOrReplaceChild("leftThumb", CubeListBuilder.create()
                .texOffs(244, 142).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F),
                PartPose.offsetAndRotation(-3F, 0F, 0F, 0.20944F, 0F, 0.558505F));
        leftHand.addOrReplaceChild("leftShroud", CubeListBuilder.create()
                .texOffs(166, 175).addBox(-7.5F, 0F, 0.5F, 15F, 16F, 3F)
                .texOffs(154, 216).addBox(2.5F, 0.15F, 2F, 7F, 18F, 4F)
                .texOffs(238, 103).addBox(-9F, 1F, 0F, 4F, 14F, 2F),
                PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, -0.122173F));
        PartDefinition rightArm = spine.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(96, 80).addBox(-6F, -4F, -7F, 12F, 21F, 14F)
                .texOffs(0, 219).addBox(-7F, -6F, -6.75F, 14F, 10F, 16F)
                .texOffs(60, 222).addBox(-8F, -1F, -3.5F, 6F, 19F, 11F),
                PartPose.offsetAndRotation(-17F, -21F, 0F, -0.959931F, 0F, 0.20944F));
        PartDefinition rightElbow = rightArm.addOrReplaceChild("rightElbow", CubeListBuilder.create()
                .texOffs(212, 0).addBox(-5F, -3F, -5.5F, 10F, 18F, 11F)
                .texOffs(130, 199).addBox(-5.5F, 10.2F, -6F, 11F, 5F, 12F),
                PartPose.offsetAndRotation(0F, 15F, 0F, -0.715585F, 0F, -0.20944F));
        PartDefinition rightHand = rightElbow.addOrReplaceChild("rightHand", CubeListBuilder.create()
                .texOffs(152, 142).addBox(-4F, -2F, -4.2F, 8F, 8F, 4F),
                PartPose.offsetAndRotation(0F, 15F, 0F, 1.22173F, 0F, 0F));
        rightHand.addOrReplaceChild("rightFinger0", CubeListBuilder.create()
                .texOffs(238, 90).addBox(-1F, 0.1F, -1F, 2F, 8F, 2F)
                .texOffs(88, 71).addBox(-1.13F, 7F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(3F, 5F, -3F, -0.20944F, 0F, -0.139626F));
        rightHand.addOrReplaceChild("rightFinger1", CubeListBuilder.create()
                .texOffs(246, 152).addBox(-1F, 0.1F, -1F, 2F, 10F, 2F)
                .texOffs(88, 71).addBox(-1.13F, 9F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1F, 5F, -3F, -0.10472F, 0F, -0.069813F));
        rightHand.addOrReplaceChild("rightFinger2", CubeListBuilder.create()
                .texOffs(246, 131).addBox(-1F, 0.1F, -1F, 2F, 9F, 2F)
                .texOffs(88, 71).addBox(-1.13F, 8F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-1F, 5F, -3F, 0F, 0F, 0F));
        rightHand.addOrReplaceChild("rightFinger3", CubeListBuilder.create()
                .texOffs(94, 247).addBox(-1F, 0.1F, -1F, 2F, 7F, 2F)
                .texOffs(88, 71).addBox(-1.13F, 6F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-3F, 5F, -3F, 0.10472F, 0F, 0.069813F));
        rightHand.addOrReplaceChild("rightThumb", CubeListBuilder.create()
                .texOffs(244, 142).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F),
                PartPose.offsetAndRotation(3F, 0F, 0F, 0.20944F, 0F, -0.558505F));
        rightHand.addOrReplaceChild("rightShroud", CubeListBuilder.create()
                .texOffs(166, 175).addBox(-7.5F, 0F, 0.5F, 15F, 16F, 3F)
                .texOffs(154, 216).addBox(-9.5F, 0.15F, 2F, 7F, 18F, 4F)
                .texOffs(238, 103).addBox(5F, 1F, 0F, 4F, 14F, 2F),
                PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0.122173F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
