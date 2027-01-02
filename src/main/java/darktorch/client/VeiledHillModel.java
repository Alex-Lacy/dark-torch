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
                .texOffs(0, 146).addBox(-14F, -24.2F, -8.5F, 14F, 24F, 19F)
                .texOffs(0, 189).addBox(-22F, -13.1F, -16F, 22F, 13F, 22F)
                .texOffs(0, 34).addBox(-26F, -7.05F, -2F, 26F, 7F, 22F)
                .texOffs(0, 189).addBox(-22F, -13.1F, 6F, 22F, 13F, 22F)
                .texOffs(0, 34).addBox(-26F, -7.05F, 20F, 26F, 7F, 22F)
                .texOffs(0, 146).addBox(0F, -24.2F, -8.5F, 14F, 24F, 19F)
                .texOffs(0, 189).addBox(0F, -13.1F, -16F, 22F, 13F, 22F)
                .texOffs(0, 34).addBox(0F, -7.05F, -2F, 26F, 7F, 22F)
                .texOffs(0, 189).addBox(0F, -13.1F, 6F, 22F, 13F, 22F)
                .texOffs(0, 34).addBox(0F, -7.05F, 20F, 26F, 7F, 22F)
                .texOffs(0, 189).addBox(1F, -13.3F, -27F, 22F, 13F, 22F)
                .texOffs(0, 34).addBox(0F, -7.2F, -34F, 26F, 7F, 22F)
                .texOffs(0, 34).addBox(10F, -6.9F, -7F, 26F, 7F, 22F)
                .texOffs(0, 189).addBox(-23F, -13.3F, -27F, 22F, 13F, 22F)
                .texOffs(0, 34).addBox(-26F, -7.2F, -34F, 26F, 7F, 22F)
                .texOffs(0, 34).addBox(-36F, -6.9F, -7F, 26F, 7F, 22F),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("leftPleat", CubeListBuilder.create()
                .texOffs(120, 205).addBox(-7F, 0F, -4.5F, 14F, 26F, 9F),
                PartPose.offsetAndRotation(8F, -24.2F, -7F, -0.645772F, 0F, -0.174533F));
        skirt.addOrReplaceChild("leftBank", CubeListBuilder.create()
                .texOffs(68, 111).addBox(-5F, -1F, -11F, 10F, 24F, 22F),
                PartPose.offsetAndRotation(15F, -17.2F, 3F, 0F, 0F, -1.012291F));
        skirt.addOrReplaceChild("leftFold", CubeListBuilder.create()
                .texOffs(68, 111).addBox(-5F, -1F, -11F, 10F, 24F, 22F),
                PartPose.offsetAndRotation(13F, -23F, 1F, 0F, 0F, -0.593412F));
        skirt.addOrReplaceChild("leftTrain", CubeListBuilder.create()
                .texOffs(120, 205).addBox(-7F, -1F, -4.5F, 14F, 26F, 9F),
                PartPose.offsetAndRotation(12F, -22F, 13F, 0.837758F, 0F, -0.331613F));
        skirt.addOrReplaceChild("rightPleat", CubeListBuilder.create()
                .texOffs(120, 205).addBox(-7F, 0F, -4.5F, 14F, 26F, 9F),
                PartPose.offsetAndRotation(-8F, -24.2F, -7F, -0.645772F, 0F, 0.174533F));
        skirt.addOrReplaceChild("rightBank", CubeListBuilder.create()
                .texOffs(68, 111).addBox(-5F, -1F, -11F, 10F, 24F, 22F),
                PartPose.offsetAndRotation(-15F, -17.2F, 3F, 0F, 0F, 1.012291F));
        skirt.addOrReplaceChild("rightFold", CubeListBuilder.create()
                .texOffs(68, 111).addBox(-5F, -1F, -11F, 10F, 24F, 22F),
                PartPose.offsetAndRotation(-13F, -23F, 1F, 0F, 0F, 0.593412F));
        skirt.addOrReplaceChild("rightTrain", CubeListBuilder.create()
                .texOffs(120, 205).addBox(-7F, -1F, -4.5F, 14F, 26F, 9F),
                PartPose.offsetAndRotation(-12F, -22F, 13F, 0.837758F, 0F, 0.331613F));
        PartDefinition waist = root.addOrReplaceChild("waist", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 2F, 0F, 0F, 0F, 0F));
        PartDefinition spine = waist.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(108, 31).addBox(-12.85F, -25F, -9F, 26F, 27F, 18F)
                .texOffs(108, 0).addBox(-16F, -27F, -8.7F, 32F, 11F, 20F)
                .texOffs(0, 0).addBox(-13F, -29.1F, -12F, 26F, 6F, 28F)
                .texOffs(166, 76).addBox(-4F, -25F, -12.5F, 8F, 25F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.453786F, 0F, 0F));
        spine.addOrReplaceChild("nape", CubeListBuilder.create()
                .texOffs(50, 224).addBox(-11F, -8F, -4.5F, 22F, 16F, 13F),
                PartPose.offsetAndRotation(0F, -27F, 7F, -0.541052F, 0F, 0F));
        PartDefinition hood = spine.addOrReplaceChild("hood", CubeListBuilder.create()
                .texOffs(0, 112).addBox(-10F, -19F, -2.2F, 20F, 20F, 14F)
                .texOffs(0, 0).addBox(-13F, -22F, -16F, 26F, 6F, 28F)
                .texOffs(130, 157).addBox(-8F, -24F, -9.5F, 16F, 4F, 17F)
                .texOffs(166, 132).addBox(-12F, -18.9F, -17.5F, 24F, 3F, 3F)
                .texOffs(166, 109).addBox(-9.5F, -16F, -6F, 19F, 19F, 4F)
                .texOffs(0, 63).addBox(8F, -18F, -15F, 6F, 23F, 26F)
                .texOffs(0, 63).addBox(-14F, -18F, -15F, 6F, 23F, 26F),
                PartPose.offsetAndRotation(0F, -25F, -3F, 0.314159F, -0.383972F, 0F));
        PartDefinition bell = hood.addOrReplaceChild("bell", CubeListBuilder.create()
                .texOffs(132, 139).addBox(-7.5F, -7F, -2.5F, 15F, 15F, 3F)
                .texOffs(116, 104).addBox(-6F, -6F, -4F, 12F, 2F, 2F)
                .texOffs(96, 51).addBox(-6F, -4F, -4F, 2F, 8F, 2F)
                .texOffs(116, 104).addBox(-6F, 4F, -4F, 12F, 2F, 2F)
                .texOffs(96, 51).addBox(4F, -4F, -4F, 2F, 8F, 2F)
                .texOffs(88, 205).addBox(-7F, -7F, -6F, 14F, 2F, 2F)
                .texOffs(88, 209).addBox(-7F, -5F, -6F, 2F, 10F, 2F)
                .texOffs(88, 205).addBox(-7F, 5F, -6F, 14F, 2F, 2F)
                .texOffs(88, 209).addBox(5F, -5F, -6F, 2F, 10F, 2F)
                .texOffs(220, 109).addBox(-8F, -8F, -8F, 16F, 2F, 2F)
                .texOffs(188, 88).addBox(-8F, -6F, -8F, 2F, 12F, 2F)
                .texOffs(220, 109).addBox(-8F, 6F, -8F, 16F, 2F, 2F)
                .texOffs(188, 88).addBox(6F, -6F, -8F, 2F, 12F, 2F),
                PartPose.offsetAndRotation(0F, -7F, -6F, 0F, 0F, 0F));
        bell.addOrReplaceChild("tongue", CubeListBuilder.create()
                .texOffs(154, 240).addBox(-1F, -1F, -9.5F, 2F, 2F, 9F)
                .texOffs(96, 44).addBox(-1.5F, -2F, -11.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition leftArm = spine.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(64, 76).addBox(-6F, -4F, -7F, 12F, 21F, 14F)
                .texOffs(196, 83).addBox(-7F, -6F, -6.75F, 14F, 10F, 16F)
                .texOffs(132, 109).addBox(2F, -1F, -3.5F, 6F, 19F, 11F),
                PartPose.offsetAndRotation(17F, -21F, 0F, -0.959931F, 0F, -0.20944F));
        PartDefinition leftElbow = leftArm.addOrReplaceChild("leftElbow", CubeListBuilder.create()
                .texOffs(212, 0).addBox(-5F, -3F, -5.5F, 10F, 18F, 11F)
                .texOffs(152, 178).addBox(-5.5F, 10.2F, -6F, 11F, 5F, 12F),
                PartPose.offsetAndRotation(0F, 15F, 0F, -0.715585F, 0F, 0.20944F));
        PartDefinition leftHand = leftElbow.addOrReplaceChild("leftHand", CubeListBuilder.create()
                .texOffs(168, 138).addBox(-4F, -2F, -4.2F, 8F, 8F, 4F),
                PartPose.offsetAndRotation(0F, 15F, 0F, 1.22173F, 0F, 0F));
        leftHand.addOrReplaceChild("leftFinger0", CubeListBuilder.create()
                .texOffs(212, 120).addBox(-1F, 0.1F, -1F, 2F, 8F, 2F)
                .texOffs(188, 102).addBox(-0.87F, 7F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-3F, 5F, -3F, -0.20944F, 0F, 0.139626F));
        leftHand.addOrReplaceChild("leftFinger1", CubeListBuilder.create()
                .texOffs(188, 76).addBox(-1F, 0.1F, -1F, 2F, 10F, 2F)
                .texOffs(188, 102).addBox(-0.87F, 9F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-1F, 5F, -3F, -0.10472F, 0F, 0.069813F));
        leftHand.addOrReplaceChild("leftFinger2", CubeListBuilder.create()
                .texOffs(212, 109).addBox(-1F, 0.1F, -1F, 2F, 9F, 2F)
                .texOffs(188, 102).addBox(-0.87F, 8F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1F, 5F, -3F, 0F, 0F, 0F));
        leftHand.addOrReplaceChild("leftFinger3", CubeListBuilder.create()
                .texOffs(66, 180).addBox(-1F, 0.1F, -1F, 2F, 7F, 2F)
                .texOffs(188, 102).addBox(-0.87F, 6F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(3F, 5F, -3F, 0.10472F, 0F, -0.069813F));
        leftHand.addOrReplaceChild("leftThumb", CubeListBuilder.create()
                .texOffs(96, 34).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F),
                PartPose.offsetAndRotation(-3F, 0F, 0F, 0.20944F, 0F, 0.558505F));
        PartDefinition rightArm = spine.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(64, 76).addBox(-6F, -4F, -7F, 12F, 21F, 14F)
                .texOffs(196, 83).addBox(-7F, -6F, -6.75F, 14F, 10F, 16F)
                .texOffs(132, 109).addBox(-8F, -1F, -3.5F, 6F, 19F, 11F),
                PartPose.offsetAndRotation(-17F, -21F, 0F, -0.959931F, 0F, 0.20944F));
        PartDefinition rightElbow = rightArm.addOrReplaceChild("rightElbow", CubeListBuilder.create()
                .texOffs(212, 0).addBox(-5F, -3F, -5.5F, 10F, 18F, 11F)
                .texOffs(152, 178).addBox(-5.5F, 10.2F, -6F, 11F, 5F, 12F),
                PartPose.offsetAndRotation(0F, 15F, 0F, -0.715585F, 0F, -0.20944F));
        PartDefinition rightHand = rightElbow.addOrReplaceChild("rightHand", CubeListBuilder.create()
                .texOffs(168, 138).addBox(-4F, -2F, -4.2F, 8F, 8F, 4F),
                PartPose.offsetAndRotation(0F, 15F, 0F, 1.22173F, 0F, 0F));
        rightHand.addOrReplaceChild("rightFinger0", CubeListBuilder.create()
                .texOffs(212, 120).addBox(-1F, 0.1F, -1F, 2F, 8F, 2F)
                .texOffs(188, 102).addBox(-1.13F, 7F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(3F, 5F, -3F, -0.20944F, 0F, -0.139626F));
        rightHand.addOrReplaceChild("rightFinger1", CubeListBuilder.create()
                .texOffs(188, 76).addBox(-1F, 0.1F, -1F, 2F, 10F, 2F)
                .texOffs(188, 102).addBox(-1.13F, 9F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1F, 5F, -3F, -0.10472F, 0F, -0.069813F));
        rightHand.addOrReplaceChild("rightFinger2", CubeListBuilder.create()
                .texOffs(212, 109).addBox(-1F, 0.1F, -1F, 2F, 9F, 2F)
                .texOffs(188, 102).addBox(-1.13F, 8F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-1F, 5F, -3F, 0F, 0F, 0F));
        rightHand.addOrReplaceChild("rightFinger3", CubeListBuilder.create()
                .texOffs(66, 180).addBox(-1F, 0.1F, -1F, 2F, 7F, 2F)
                .texOffs(188, 102).addBox(-1.13F, 6F, 0.3F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-3F, 5F, -3F, 0.10472F, 0F, 0.069813F));
        rightHand.addOrReplaceChild("rightThumb", CubeListBuilder.create()
                .texOffs(96, 34).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F),
                PartPose.offsetAndRotation(3F, 0F, 0F, 0.20944F, 0F, -0.558505F));
        PartDefinition cowl = root.addOrReplaceChild("cowl", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -38F, -25F, 0F, 0F, 0F));
        PartDefinition leftVeil = cowl.addOrReplaceChild("leftVeil", CubeListBuilder.create()
                .texOffs(0, 224).addBox(-11.5F, -1F, -1F, 23F, 24F, 2F),
                PartPose.offsetAndRotation(9F, 0F, -0.7F, -0.750492F, -0.087266F, 0F));
        PartDefinition leftVeilLap = leftVeil.addOrReplaceChild("leftVeilLap", CubeListBuilder.create()
                .texOffs(196, 31).addBox(-13F, -1F, -0.83F, 26F, 24F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.453786F, 0F, 0F));
        leftVeilLap.addOrReplaceChild("leftVeilHem", CubeListBuilder.create()
                .texOffs(66, 157).addBox(-15F, -1F, -1.15F, 30F, 21F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.122173F, 0F, 0F));
        PartDefinition leftGore = cowl.addOrReplaceChild("leftGore", CubeListBuilder.create()
                .texOffs(116, 76).addBox(-11.5F, -1F, -1F, 23F, 24F, 2F),
                PartPose.offsetAndRotation(14F, 2F, 4F, -0.680678F, -0.733038F, 0F));
        PartDefinition leftGoreLap = leftGore.addOrReplaceChild("leftGoreLap", CubeListBuilder.create()
                .texOffs(196, 57).addBox(-13F, -1F, -0.83F, 26F, 24F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.296706F, 0F, 0F));
        leftGoreLap.addOrReplaceChild("leftGoreHem", CubeListBuilder.create()
                .texOffs(88, 180).addBox(-15F, -1F, -1.15F, 30F, 23F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.122173F, 0F, 0F));
        PartDefinition leftFall = cowl.addOrReplaceChild("leftFall", CubeListBuilder.create()
                .texOffs(0, 224).addBox(-11.5F, -1F, -1F, 23F, 24F, 2F),
                PartPose.offsetAndRotation(15F, 3F, 14F, -0.593412F, -1.27409F, 0F));
        PartDefinition leftFallLap = leftFall.addOrReplaceChild("leftFallLap", CubeListBuilder.create()
                .texOffs(196, 31).addBox(-13F, -1F, -0.83F, 26F, 24F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.20944F, 0F, 0F));
        leftFallLap.addOrReplaceChild("leftFallHem", CubeListBuilder.create()
                .texOffs(66, 157).addBox(-15F, -1F, -1.15F, 30F, 21F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.122173F, 0F, 0F));
        PartDefinition leftWing = cowl.addOrReplaceChild("leftWing", CubeListBuilder.create()
                .texOffs(116, 76).addBox(-11.5F, -1F, -1F, 23F, 24F, 2F),
                PartPose.offsetAndRotation(14F, 4F, 24F, -0.628319F, -1.797689F, 0F));
        PartDefinition leftWingLap = leftWing.addOrReplaceChild("leftWingLap", CubeListBuilder.create()
                .texOffs(196, 57).addBox(-13F, -1F, -0.83F, 26F, 24F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.226893F, 0F, 0F));
        leftWingLap.addOrReplaceChild("leftWingHem", CubeListBuilder.create()
                .texOffs(66, 157).addBox(-15F, -1F, -1.15F, 30F, 21F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.122173F, 0F, 0F));
        PartDefinition leftTrainVeil = cowl.addOrReplaceChild("leftTrainVeil", CubeListBuilder.create()
                .texOffs(0, 224).addBox(-11.5F, -1F, -1F, 23F, 24F, 2F),
                PartPose.offsetAndRotation(10F, 5F, 31F, -0.663225F, -2.460914F, 0F));
        PartDefinition leftTrainVeilLap = leftTrainVeil.addOrReplaceChild("leftTrainVeilLap", CubeListBuilder.create()
                .texOffs(196, 31).addBox(-13F, -1F, -0.83F, 26F, 24F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.20944F, 0F, 0F));
        leftTrainVeilLap.addOrReplaceChild("leftTrainVeilHem", CubeListBuilder.create()
                .texOffs(88, 180).addBox(-15F, -1F, -1.15F, 30F, 23F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.122173F, 0F, 0F));
        PartDefinition leftShroud = leftHand.addOrReplaceChild("leftShroud", CubeListBuilder.create()
                .texOffs(120, 240).addBox(-7.5F, -1F, -1F, 15F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 3F, 2.4F, 0F, -0.087266F, 0F));
        PartDefinition leftShroudLap = leftShroud.addOrReplaceChild("leftShroudLap", CubeListBuilder.create()
                .texOffs(64, 63).addBox(-9F, -1F, -0.83F, 18F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 0F, -0.10472F, 0F, 0F));
        leftShroudLap.addOrReplaceChild("leftShroudHem", CubeListBuilder.create()
                .texOffs(152, 195).addBox(-11F, -1F, -1.15F, 22F, 6F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0.122173F, 0F, 0F));
        PartDefinition rightVeil = cowl.addOrReplaceChild("rightVeil", CubeListBuilder.create()
                .texOffs(0, 224).addBox(-11.5F, -1F, -1F, 23F, 24F, 2F),
                PartPose.offsetAndRotation(-9F, 0F, -1.3F, -0.750492F, 0.087266F, 0F));
        PartDefinition rightVeilLap = rightVeil.addOrReplaceChild("rightVeilLap", CubeListBuilder.create()
                .texOffs(196, 31).addBox(-13F, -1F, -0.83F, 26F, 24F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.453786F, 0F, 0F));
        rightVeilLap.addOrReplaceChild("rightVeilHem", CubeListBuilder.create()
                .texOffs(88, 180).addBox(-15F, -1F, -1.15F, 30F, 23F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.122173F, 0F, 0F));
        PartDefinition rightGore = cowl.addOrReplaceChild("rightGore", CubeListBuilder.create()
                .texOffs(116, 76).addBox(-11.5F, -1F, -1F, 23F, 24F, 2F),
                PartPose.offsetAndRotation(-14F, 2F, 4F, -0.680678F, 0.733038F, 0F));
        PartDefinition rightGoreLap = rightGore.addOrReplaceChild("rightGoreLap", CubeListBuilder.create()
                .texOffs(196, 57).addBox(-13F, -1F, -0.83F, 26F, 24F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.296706F, 0F, 0F));
        rightGoreLap.addOrReplaceChild("rightGoreHem", CubeListBuilder.create()
                .texOffs(88, 180).addBox(-15F, -1F, -1.15F, 30F, 23F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.122173F, 0F, 0F));
        PartDefinition rightFall = cowl.addOrReplaceChild("rightFall", CubeListBuilder.create()
                .texOffs(0, 224).addBox(-11.5F, -1F, -1F, 23F, 24F, 2F),
                PartPose.offsetAndRotation(-15F, 3F, 14F, -0.593412F, 1.27409F, 0F));
        PartDefinition rightFallLap = rightFall.addOrReplaceChild("rightFallLap", CubeListBuilder.create()
                .texOffs(196, 31).addBox(-13F, -1F, -0.83F, 26F, 24F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.20944F, 0F, 0F));
        rightFallLap.addOrReplaceChild("rightFallHem", CubeListBuilder.create()
                .texOffs(66, 157).addBox(-15F, -1F, -1.15F, 30F, 21F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.122173F, 0F, 0F));
        PartDefinition rightWing = cowl.addOrReplaceChild("rightWing", CubeListBuilder.create()
                .texOffs(116, 76).addBox(-11.5F, -1F, -1F, 23F, 24F, 2F),
                PartPose.offsetAndRotation(-14F, 4F, 24F, -0.628319F, 1.797689F, 0F));
        PartDefinition rightWingLap = rightWing.addOrReplaceChild("rightWingLap", CubeListBuilder.create()
                .texOffs(196, 57).addBox(-13F, -1F, -0.83F, 26F, 24F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.226893F, 0F, 0F));
        rightWingLap.addOrReplaceChild("rightWingHem", CubeListBuilder.create()
                .texOffs(66, 157).addBox(-15F, -1F, -1.15F, 30F, 21F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.122173F, 0F, 0F));
        PartDefinition rightTrainVeil = cowl.addOrReplaceChild("rightTrainVeil", CubeListBuilder.create()
                .texOffs(0, 224).addBox(-11.5F, -1F, -1F, 23F, 24F, 2F),
                PartPose.offsetAndRotation(-10F, 5F, 31F, -0.663225F, 2.460914F, 0F));
        PartDefinition rightTrainVeilLap = rightTrainVeil.addOrReplaceChild("rightTrainVeilLap", CubeListBuilder.create()
                .texOffs(196, 31).addBox(-13F, -1F, -0.83F, 26F, 24F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.20944F, 0F, 0F));
        rightTrainVeilLap.addOrReplaceChild("rightTrainVeilHem", CubeListBuilder.create()
                .texOffs(88, 180).addBox(-15F, -1F, -1.15F, 30F, 23F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.122173F, 0F, 0F));
        PartDefinition rightShroud = rightHand.addOrReplaceChild("rightShroud", CubeListBuilder.create()
                .texOffs(120, 240).addBox(-7.5F, -1F, -1F, 15F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 3F, 2.4F, 0F, 0.087266F, 0F));
        PartDefinition rightShroudLap = rightShroud.addOrReplaceChild("rightShroudLap", CubeListBuilder.create()
                .texOffs(64, 63).addBox(-9F, -1F, -0.83F, 18F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 0F, -0.10472F, 0F, 0F));
        rightShroudLap.addOrReplaceChild("rightShroudHem", CubeListBuilder.create()
                .texOffs(152, 195).addBox(-11F, -1F, -1.15F, 22F, 6F, 2F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0.122173F, 0F, 0F));
        PartDefinition mantle = cowl.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(116, 76).addBox(-11.5F, -1F, -1F, 23F, 24F, 2F),
                PartPose.offsetAndRotation(0F, 4F, 34F, -0.645772F, 3.141593F, 0F));
        PartDefinition mantleLap = mantle.addOrReplaceChild("mantleLap", CubeListBuilder.create()
                .texOffs(196, 57).addBox(-13F, -1F, -0.83F, 26F, 24F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.261799F, 0F, 0F));
        mantleLap.addOrReplaceChild("mantleHem", CubeListBuilder.create()
                .texOffs(66, 157).addBox(-15F, -1F, -1.15F, 30F, 21F, 2F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.122173F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
