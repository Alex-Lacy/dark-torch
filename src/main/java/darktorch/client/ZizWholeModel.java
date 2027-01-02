package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ZizWholeModel extends EntityModel<LivingEntityRenderState> {
    public ZizWholeModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-18.0F, -18.0F, -22.0F, 36.0F, 36.0F, 48.0F)
                .texOffs(0, 173).addBox(-16.0F, -21.5F, -20.5F, 32.0F, 19.0F, 49.0F)
                .texOffs(0, 0).addBox(-14.0F, -9.5F, 6.0F, 28.0F, 27.0F, 34.0F),
                PartPose.offsetAndRotation(0.0F, -66.0F, 0.0F, -0.10472F, 0.0F, 0.0F));
        PartDefinition breast = root.addOrReplaceChild("breast", CubeListBuilder.create()
                .texOffs(0, 89).addBox(-18.5F, -17.5F, -29.0F, 37.0F, 39.0F, 30.0F)
                .texOffs(0, 89).addBox(-15.5F, 2.5F, -23.0F, 31.0F, 25.0F, 38.0F)
                .texOffs(0, 89).addBox(-14.0F, -14.5F, -34.0F, 28.0F, 27.0F, 16.0F),
                PartPose.offsetAndRotation(0.0F, -66.0F, -5.0F, 0.20944F, 0.0F, 0.0F));

        // The neck doubles back at the ruff. Keep its joint axes level for the turn.
        PartDefinition neck = root.addOrReplaceChild("neck", CubeListBuilder.create(),
                PartPose.offset(0.0F, -70.0F, -24.0F));
        PartDefinition ruff = neck.addOrReplaceChild("ruff", CubeListBuilder.create()
                .texOffs(0, 89).addBox(-11.0F, -13.5F, -11.5F, 22.0F, 27.0F, 23.0F),
                PartPose.offsetAndRotation(0.0F, -0.0F, -8.0F, -2.034444F, 0.0F, 0.0F));
        PartDefinition rise = neck.addOrReplaceChild("rise", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.5F, -12.5F, -6.5F, 15.0F, 25.0F, 13.0F),
                PartPose.offsetAndRotation(0.0F, -13.0F, -16.0F, 2.944197F, 0.0F, 0.0F));
        PartDefinition hackle = neck.addOrReplaceChild("hackle", CubeListBuilder.create()
                .texOffs(0, 173).addBox(-6.0F, -12.5F, -4.5F, 12.0F, 25.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, -12.0F, -10.0F, 2.944197F, 0.0F, 0.0F));
        PartDefinition arch = neck.addOrReplaceChild("arch", CubeListBuilder.create(),
                PartPose.offset(0.0F, -22.0F, -14.0F));
        PartDefinition crown = arch.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, -11.5F, -6.5F, 14.0F, 23.0F, 13.0F),
                PartPose.offsetAndRotation(0.0F, -2.5F, -7.0F, -1.841743F, 0.0F, 0.0F));
        PartDefinition bend = arch.addOrReplaceChild("bend", CubeListBuilder.create(),
                PartPose.offset(0.0F, -5.0F, -15.0F));
        PartDefinition slope = bend.addOrReplaceChild("slope", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.5F, -11.5F, -6.5F, 13.0F, 23.0F, 13.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, -7.0F, -0.86217F, 0.0F, 0.0F));
        PartDefinition throat = bend.addOrReplaceChild("throat", CubeListBuilder.create()
                .texOffs(0, 89).addBox(-6.0F, -13.0F, -6.5F, 12.0F, 26.0F, 13.0F),
                PartPose.offsetAndRotation(0.0F, 20.0F, -17.0F, -0.291457F, 0.0F, 0.0F));
        PartDefinition mane = bend.addOrReplaceChild("mane", CubeListBuilder.create()
                .texOffs(0, 173).addBox(-5.0F, -11.5F, -4.0F, 10.0F, 23.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 18.5F, -21.0F, -0.339293F, 0.0F, 0.0F));
        PartDefinition head = bend.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(168, 122).addBox(-8.0F, -7.5F, -14.0F, 16.0F, 15.0F, 18.0F)
                .texOffs(0, 89).addBox(-7.0F, 1.0F, -13.5F, 14.0F, 8.0F, 17.0F)
                .texOffs(168, 70).addBox(-5.0F, -4.5F, -25.5F, 10.0F, 9.0F, 13.0F),
                PartPose.offsetAndRotation(0.0F, 30.0F, -20.0F, 0.174533F, 0.0F, 0.0F));
        PartDefinition hook = head.addOrReplaceChild("hook", CubeListBuilder.create()
                .texOffs(168, 96).addBox(-4.0F, -6.5F, -2.5F, 8.0F, 13.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, -26.0F, 0.331613F, 0.0F, 0.0F));
        PartDefinition crest0 = head.addOrReplaceChild("crest0", CubeListBuilder.create()
                .texOffs(0, 173).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 4.0F, 24.0F),
                PartPose.offsetAndRotation(-5.3F, -7.0F, -13.0F, 0.331613F, -0.331613F, 0.0F));
        PartDefinition crest1 = head.addOrReplaceChild("crest1", CubeListBuilder.create()
                .texOffs(0, 173).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 4.0F, 24.0F),
                PartPose.offsetAndRotation(0.0F, -7.0F, -13.0F, 0.680678F, 0.0F, 0.0F));
        PartDefinition crest2 = head.addOrReplaceChild("crest2", CubeListBuilder.create()
                .texOffs(0, 173).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 4.0F, 24.0F),
                PartPose.offsetAndRotation(5.3F, -7.0F, -13.0F, 0.331613F, 0.331613F, 0.0F));

        // Long primaries hang below each folded wing, with staggered broken tips.
        PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -64.0F, 26.0F, 1.32645F, 0.0F, 0.0F));
        PartDefinition streamer0 = tail.addOrReplaceChild("streamer0", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 50.0F, 6.0F),
                PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, -0.139626F, 0.0F, -0.139626F));
        PartDefinition streamer1 = tail.addOrReplaceChild("streamer1", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 60.0F, 6.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, -0.069813F, 0.0F, -0.069813F));
        PartDefinition streamer2 = tail.addOrReplaceChild("streamer2", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 70.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition streamer3 = tail.addOrReplaceChild("streamer3", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 60.0F, 6.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, -0.069813F, 0.0F, 0.069813F));
        PartDefinition streamer4 = tail.addOrReplaceChild("streamer4", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 50.0F, 6.0F),
                PartPose.offsetAndRotation(12.0F, 0.0F, 0.0F, -0.139626F, 0.0F, 0.139626F));
        PartDefinition leftWing = root.addOrReplaceChild("leftWing", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.5F, -16.0F, -6.5F, 15.0F, 32.0F, 49.0F)
                .texOffs(0, 173).addBox(-6.5F, -8.0F, 12.0F, 13.0F, 30.0F, 44.0F)
                .texOffs(0, 0).addBox(0.0F, -15.0F, -5.5F, 10.0F, 22.0F, 35.0F),
                PartPose.offsetAndRotation(21.0F, -75.0F, -14.0F, -0.349066F, 0.0F, 0.0F));
        PartDefinition leftPinion0 = leftWing.addOrReplaceChild("leftPinion0", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 36.0F, 10.0F),
                PartPose.offsetAndRotation(3.3F, -2.0F, 1.0F, 0.837758F, 0.0F, 0.0F));
        PartDefinition leftPinion1 = leftWing.addOrReplaceChild("leftPinion1", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 48.0F, 10.0F),
                PartPose.offsetAndRotation(4.08F, -2.0F, 6.8F, 0.90059F, 0.0F, 0.0F));
        PartDefinition leftPinion2 = leftWing.addOrReplaceChild("leftPinion2", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 40.0F, 10.0F),
                PartPose.offsetAndRotation(4.86F, -2.0F, 12.6F, 0.963422F, 0.0F, 0.0F));
        PartDefinition leftPinion3 = leftWing.addOrReplaceChild("leftPinion3", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 62.0F, 10.0F),
                PartPose.offsetAndRotation(5.64F, -2.0F, 18.4F, 1.026254F, 0.0F, 0.0F));
        PartDefinition leftPinion4 = leftWing.addOrReplaceChild("leftPinion4", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 49.0F, 10.0F),
                PartPose.offsetAndRotation(6.42F, -2.0F, 24.2F, 1.089085F, 0.0F, 0.0F));
        PartDefinition leftPinion5 = leftWing.addOrReplaceChild("leftPinion5", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 72.0F, 10.0F),
                PartPose.offsetAndRotation(7.2F, -2.0F, 30.0F, 1.151917F, 0.0F, 0.0F));
        PartDefinition leftPinion6 = leftWing.addOrReplaceChild("leftPinion6", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 57.0F, 10.0F),
                PartPose.offsetAndRotation(7.98F, -2.0F, 35.8F, 1.214749F, 0.0F, 0.0F));
        PartDefinition leftCovert0 = leftWing.addOrReplaceChild("leftCovert0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -1.5F, -6.0F, 5.0F, 29.0F, 12.0F),
                PartPose.offsetAndRotation(9.0F, -10.0F, 0.0F, 0.593412F, 0.0F, 0.0F));
        PartDefinition leftCovert1 = leftWing.addOrReplaceChild("leftCovert1", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -1.5F, -6.0F, 5.0F, 29.0F, 12.0F),
                PartPose.offsetAndRotation(9.48F, -10.0F, 9.0F, 0.663225F, 0.0F, 0.0F));
        PartDefinition leftCovert2 = leftWing.addOrReplaceChild("leftCovert2", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -1.5F, -6.0F, 5.0F, 29.0F, 12.0F),
                PartPose.offsetAndRotation(9.96F, -10.0F, 18.0F, 0.733038F, 0.0F, 0.0F));
        PartDefinition leftCovert3 = leftWing.addOrReplaceChild("leftCovert3", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -1.5F, -6.0F, 5.0F, 29.0F, 12.0F),
                PartPose.offsetAndRotation(10.44F, -10.0F, 27.0F, 0.802851F, 0.0F, 0.0F));

        // Left feathered thigh, backward hock and grasping foot
        PartDefinition thigh_left = root.addOrReplaceChild("thigh_left", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -23.0F, -7.5F, 16.0F, 26.0F, 19.0F)
                .texOffs(0, 173).addBox(-6.5F, -11.0F, -8.5F, 13.0F, 16.0F, 15.0F),
                PartPose.offsetAndRotation(14.0F, -35.655F, 8.0F, -0.20944F, 0.0F, 0.0F));
        PartDefinition leftLeg = thigh_left.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-5.0F, 0.0F, -5.5F, 10.0F, 30.0F, 11.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.593412F, 0.0F, 0.0F));
        PartDefinition shank_left = leftLeg.addOrReplaceChild("shank_left", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-4.5F, -0.5F, -5.0F, 9.0F, 31.0F, 10.0F)
                .texOffs(168, 0).addBox(-6.0F, -5.5F, -6.0F, 12.0F, 11.0F, 14.0F),
                PartPose.offsetAndRotation(0.0F, 29.0F, 0.0F, -0.767945F, 0.0F, 0.0F));
        PartDefinition leftFoot = shank_left.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-6.5F, -4.5F, -7.0F, 13.0F, 9.0F, 14.0F),
                PartPose.offsetAndRotation(0.0F, 30.0F, 0.0F, 0.383972F, 0.0F, 0.0F));
        PartDefinition leftSpur = leftFoot.addOrReplaceChild("leftSpur", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-2.5F, -2.5F, -2.0F, 5.0F, 5.0F, 10.0F),
                PartPose.offset(0.0F, 1.0F, 5.0F));
        PartDefinition leftToe0 = leftFoot.addOrReplaceChild("leftToe0", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-2.5F, -2.5F, -13.0F, 5.0F, 5.0F, 13.0F)
                .texOffs(168, 96).addBox(-2.0F, -0.85F, -17.0F, 4.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(-3.5F, 1.53F, -3.0F, 0.0F, 0.488692F, 0.0F));
        PartDefinition leftToe1 = leftFoot.addOrReplaceChild("leftToe1", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-2.5F, -2.5F, -17.0F, 5.0F, 5.0F, 17.0F)
                .texOffs(168, 96).addBox(-2.0F, -0.85F, -21.0F, 4.0F, 4.0F, 6.0F),
                PartPose.offset(0.0F, 1.8F, -3.0F));
        PartDefinition leftToe2 = leftFoot.addOrReplaceChild("leftToe2", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-2.5F, -2.5F, -13.0F, 5.0F, 5.0F, 13.0F)
                .texOffs(168, 96).addBox(-2.0F, -0.85F, -17.0F, 4.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(3.5F, 1.53F, -3.0F, 0.0F, -0.488692F, 0.0F));
        PartDefinition rightWing = root.addOrReplaceChild("rightWing", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.5F, -16.0F, -6.5F, 15.0F, 32.0F, 49.0F)
                .texOffs(0, 173).addBox(-6.5F, -8.0F, 12.0F, 13.0F, 30.0F, 44.0F)
                .texOffs(0, 0).addBox(-10.0F, -15.0F, -5.5F, 10.0F, 22.0F, 35.0F),
                PartPose.offsetAndRotation(-21.0F, -75.0F, -14.0F, -0.349066F, 0.0F, 0.0F));
        PartDefinition rightPinion0 = rightWing.addOrReplaceChild("rightPinion0", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 36.0F, 10.0F),
                PartPose.offsetAndRotation(-3.3F, -2.0F, 1.0F, 0.837758F, 0.0F, 0.0F));
        PartDefinition rightPinion1 = rightWing.addOrReplaceChild("rightPinion1", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 48.0F, 10.0F),
                PartPose.offsetAndRotation(-4.08F, -2.0F, 6.8F, 0.90059F, 0.0F, 0.0F));
        PartDefinition rightPinion2 = rightWing.addOrReplaceChild("rightPinion2", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 40.0F, 10.0F),
                PartPose.offsetAndRotation(-4.86F, -2.0F, 12.6F, 0.963422F, 0.0F, 0.0F));
        PartDefinition rightPinion3 = rightWing.addOrReplaceChild("rightPinion3", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 62.0F, 10.0F),
                PartPose.offsetAndRotation(-5.64F, -2.0F, 18.4F, 1.026254F, 0.0F, 0.0F));
        PartDefinition rightPinion4 = rightWing.addOrReplaceChild("rightPinion4", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 49.0F, 10.0F),
                PartPose.offsetAndRotation(-6.42F, -2.0F, 24.2F, 1.089085F, 0.0F, 0.0F));
        PartDefinition rightPinion5 = rightWing.addOrReplaceChild("rightPinion5", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 72.0F, 10.0F),
                PartPose.offsetAndRotation(-7.2F, -2.0F, 30.0F, 1.151917F, 0.0F, 0.0F));
        PartDefinition rightPinion6 = rightWing.addOrReplaceChild("rightPinion6", CubeListBuilder.create()
                .texOffs(168, 162).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 57.0F, 10.0F),
                PartPose.offsetAndRotation(-7.98F, -2.0F, 35.8F, 1.214749F, 0.0F, 0.0F));
        PartDefinition rightCovert0 = rightWing.addOrReplaceChild("rightCovert0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -1.5F, -6.0F, 5.0F, 29.0F, 12.0F),
                PartPose.offsetAndRotation(-9.0F, -10.0F, 0.0F, 0.593412F, 0.0F, 0.0F));
        PartDefinition rightCovert1 = rightWing.addOrReplaceChild("rightCovert1", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -1.5F, -6.0F, 5.0F, 29.0F, 12.0F),
                PartPose.offsetAndRotation(-9.48F, -10.0F, 9.0F, 0.663225F, 0.0F, 0.0F));
        PartDefinition rightCovert2 = rightWing.addOrReplaceChild("rightCovert2", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -1.5F, -6.0F, 5.0F, 29.0F, 12.0F),
                PartPose.offsetAndRotation(-9.96F, -10.0F, 18.0F, 0.733038F, 0.0F, 0.0F));
        PartDefinition rightCovert3 = rightWing.addOrReplaceChild("rightCovert3", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -1.5F, -6.0F, 5.0F, 29.0F, 12.0F),
                PartPose.offsetAndRotation(-10.44F, -10.0F, 27.0F, 0.802851F, 0.0F, 0.0F));

        // Right feathered thigh, backward hock and grasping foot
        PartDefinition thigh_right = root.addOrReplaceChild("thigh_right", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -23.0F, -7.5F, 16.0F, 26.0F, 19.0F)
                .texOffs(0, 173).addBox(-6.5F, -11.0F, -8.5F, 13.0F, 16.0F, 15.0F),
                PartPose.offsetAndRotation(-14.0F, -35.655F, -8.0F, -0.20944F, 0.0F, 0.0F));
        PartDefinition rightLeg = thigh_right.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-5.0F, 0.0F, -5.5F, 10.0F, 30.0F, 11.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.593412F, 0.0F, 0.0F));
        PartDefinition shank_right = rightLeg.addOrReplaceChild("shank_right", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-4.5F, -0.5F, -5.0F, 9.0F, 31.0F, 10.0F)
                .texOffs(168, 0).addBox(-6.0F, -5.5F, -6.0F, 12.0F, 11.0F, 14.0F),
                PartPose.offsetAndRotation(0.0F, 29.0F, 0.0F, -0.767945F, 0.0F, 0.0F));
        PartDefinition rightFoot = shank_right.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-6.5F, -4.5F, -7.0F, 13.0F, 9.0F, 14.0F),
                PartPose.offsetAndRotation(0.0F, 30.0F, 0.0F, 0.383972F, 0.0F, 0.0F));
        PartDefinition rightSpur = rightFoot.addOrReplaceChild("rightSpur", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-2.5F, -2.5F, -2.0F, 5.0F, 5.0F, 10.0F),
                PartPose.offset(0.0F, 1.0F, 5.0F));
        PartDefinition rightToe0 = rightFoot.addOrReplaceChild("rightToe0", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-2.5F, -2.5F, -13.0F, 5.0F, 5.0F, 13.0F)
                .texOffs(168, 96).addBox(-2.0F, -0.85F, -17.0F, 4.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(-3.5F, 1.53F, -3.0F, 0.0F, 0.488692F, 0.0F));
        PartDefinition rightToe1 = rightFoot.addOrReplaceChild("rightToe1", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-2.5F, -2.5F, -17.0F, 5.0F, 5.0F, 17.0F)
                .texOffs(168, 96).addBox(-2.0F, -0.85F, -21.0F, 4.0F, 4.0F, 6.0F),
                PartPose.offset(0.0F, 1.8F, -3.0F));
        PartDefinition rightToe2 = rightFoot.addOrReplaceChild("rightToe2", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-2.5F, -2.5F, -13.0F, 5.0F, 5.0F, 13.0F)
                .texOffs(168, 96).addBox(-2.0F, -0.85F, -17.0F, 4.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(3.5F, 1.53F, -3.0F, 0.0F, -0.488692F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
