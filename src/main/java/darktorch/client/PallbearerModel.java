package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PallbearerModel extends EntityModel<LivingEntityRenderState> {
    public PallbearerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition carrier = root.addOrReplaceChild("carrier", CubeListBuilder.create(),
            PartPose.offset(0F, 18.5F, 0F));
        PartDefinition shell = carrier.addOrReplaceChild("shell", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-7F, -2F, -4.5F, 14F, 4F, 9F)
            .texOffs(47, 0).addBox(-7.5F, -1.95F, -5F, 15F, 1F, 10F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition face = shell.addOrReplaceChild("face", CubeListBuilder.create()
            .texOffs(98, 0).addBox(-3F, -1F, -3F, 6F, 3F, 3F),
            PartPose.offset(0F, 0F, -4F));
        PartDefinition legs = shell.addOrReplaceChild("legs", CubeListBuilder.create(),
            PartPose.offset(0F, 0F, 0F));

        PartDefinition leftEye = face.addOrReplaceChild("leftEye", CubeListBuilder.create()
            .texOffs(117, 0).addBox(-0.5F, -1F, -0.5F, 1F, 2F, 1F)
            .texOffs(122, 0).addBox(-0.5F, -3F, -0.55F, 1F, 2F, 1F),
            PartPose.offsetAndRotation(1.9F, -1F, -2.2F, 0.0F, 0.0F, 0.08727F));
        PartDefinition leftFore = legs.addOrReplaceChild("leftFore", CubeListBuilder.create()
            .texOffs(0, 14).addBox(-0.45F, -1F, -1F, 4F, 2F, 2F),
            PartPose.offsetAndRotation(5F, 0.71F, -3.45F, 0.0F, 0.27925F, -0.15708F));
        PartDefinition leftForeKnee = leftFore.addOrReplaceChild("leftForeKnee", CubeListBuilder.create()
            .texOffs(13, 14).addBox(-1F, -0.55F, -0.96F, 2F, 4F, 2F),
            PartPose.offsetAndRotation(3.1F, 0F, 0F, 0.0F, 0.0F, -0.36652F));
        PartDefinition leftForeToe = leftForeKnee.addOrReplaceChild("leftForeToe", CubeListBuilder.create()
            .texOffs(22, 14).addBox(-0.5F, -0.42F, -0.5F, 1F, 3F, 1F),
            PartPose.offsetAndRotation(0F, 3.1F, 0F, 0.0F, 0.0F, 0.33161F));
        PartDefinition leftMid = legs.addOrReplaceChild("leftMid", CubeListBuilder.create()
            .texOffs(27, 14).addBox(-0.45F, -1F, -1F, 4F, 2F, 2F),
            PartPose.offsetAndRotation(5F, 0.71F, 0.0F, 0.0F, 0.0F, -0.15708F));
        PartDefinition leftMidKnee = leftMid.addOrReplaceChild("leftMidKnee", CubeListBuilder.create()
            .texOffs(40, 14).addBox(-1F, -0.55F, -0.96F, 2F, 4F, 2F),
            PartPose.offsetAndRotation(3.1F, 0F, 0F, 0.0F, 0.0F, -0.36652F));
        PartDefinition leftMidToe = leftMidKnee.addOrReplaceChild("leftMidToe", CubeListBuilder.create()
            .texOffs(49, 14).addBox(-0.5F, -0.42F, -0.5F, 1F, 3F, 1F),
            PartPose.offsetAndRotation(0F, 3.1F, 0F, 0.0F, 0.0F, 0.33161F));
        PartDefinition leftHind = legs.addOrReplaceChild("leftHind", CubeListBuilder.create()
            .texOffs(54, 14).addBox(-0.45F, -1F, -1F, 4F, 2F, 2F),
            PartPose.offsetAndRotation(5F, 0.71F, 3.45F, 0.0F, -0.27925F, -0.15708F));
        PartDefinition leftHindKnee = leftHind.addOrReplaceChild("leftHindKnee", CubeListBuilder.create()
            .texOffs(67, 14).addBox(-1F, -0.55F, -0.96F, 2F, 4F, 2F),
            PartPose.offsetAndRotation(3.1F, 0F, 0F, 0.0F, 0.0F, -0.36652F));
        PartDefinition leftHindToe = leftHindKnee.addOrReplaceChild("leftHindToe", CubeListBuilder.create()
            .texOffs(76, 14).addBox(-0.5F, -0.42F, -0.5F, 1F, 3F, 1F),
            PartPose.offsetAndRotation(0F, 3.1F, 0F, 0.0F, 0.0F, 0.33161F));
        PartDefinition leftArm = shell.addOrReplaceChild("leftArm", CubeListBuilder.create(),
            PartPose.offsetAndRotation(4.9F, 1.4F, -4.45F, 0.20944F, -0.13963F, 0.0F));
        PartDefinition leftReach = leftArm.addOrReplaceChild("leftReach", CubeListBuilder.create()
            .texOffs(81, 14).addBox(-1F, -1F, -3F, 2F, 2F, 3F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition leftClaw = leftArm.addOrReplaceChild("leftClaw", CubeListBuilder.create()
            .texOffs(92, 14).addBox(-1.5F, -1.5F, -2.6F, 3F, 3F, 3F),
            PartPose.offsetAndRotation(0F, 0F, -2.6F, 0.0F, 0.64577F, 0.0F));
        PartDefinition leftUpper = leftClaw.addOrReplaceChild("leftUpper", CubeListBuilder.create()
            .texOffs(105, 14).addBox(-1F, -0.5F, -1.85F, 2F, 1F, 2F),
            PartPose.offsetAndRotation(-0.45F, -0.88F, -2.25F, -0.17453F, 0.0F, 0.0F));
        PartDefinition leftTipUpper = leftUpper.addOrReplaceChild("leftTipUpper", CubeListBuilder.create()
            .texOffs(114, 14).addBox(-0.5F, -0.5F, -1.65F, 1F, 1F, 2F),
            PartPose.offsetAndRotation(0F, 0F, -1.65F, 0.41888F, 0.0F, 0.0F));
        PartDefinition leftLower = leftClaw.addOrReplaceChild("leftLower", CubeListBuilder.create()
            .texOffs(0, 21).addBox(-1F, -0.5F, -1.85F, 2F, 1F, 2F),
            PartPose.offsetAndRotation(-0.45F, 0.88F, -2.25F, 0.17453F, 0.0F, 0.0F));
        PartDefinition leftTipLower = leftLower.addOrReplaceChild("leftTipLower", CubeListBuilder.create()
            .texOffs(9, 21).addBox(-0.5F, -0.5F, -1.65F, 1F, 1F, 2F),
            PartPose.offsetAndRotation(0F, 0F, -1.65F, -0.41888F, 0.0F, 0.0F));

        PartDefinition rightEye = face.addOrReplaceChild("rightEye", CubeListBuilder.create()
            .texOffs(16, 21).addBox(-0.5F, -1F, -0.5F, 1F, 2F, 1F)
            .texOffs(21, 21).addBox(-0.5F, -3F, -0.55F, 1F, 2F, 1F),
            PartPose.offsetAndRotation(-1.9F, -1F, -2.2F, 0.0F, 0.0F, -0.08727F));
        PartDefinition rightFore = legs.addOrReplaceChild("rightFore", CubeListBuilder.create()
            .texOffs(26, 21).addBox(-3.55F, -1F, -1F, 4F, 2F, 2F),
            PartPose.offsetAndRotation(-5F, 0.71F, -3.45F, 0.0F, -0.27925F, 0.15708F));
        PartDefinition rightForeKnee = rightFore.addOrReplaceChild("rightForeKnee", CubeListBuilder.create()
            .texOffs(39, 21).addBox(-1F, -0.55F, -0.96F, 2F, 4F, 2F),
            PartPose.offsetAndRotation(-3.1F, 0F, 0F, 0.0F, 0.0F, 0.36652F));
        PartDefinition rightForeToe = rightForeKnee.addOrReplaceChild("rightForeToe", CubeListBuilder.create()
            .texOffs(48, 21).addBox(-0.5F, -0.42F, -0.5F, 1F, 3F, 1F),
            PartPose.offsetAndRotation(0F, 3.1F, 0F, 0.0F, 0.0F, -0.33161F));
        PartDefinition rightMid = legs.addOrReplaceChild("rightMid", CubeListBuilder.create()
            .texOffs(53, 21).addBox(-3.55F, -1F, -1F, 4F, 2F, 2F),
            PartPose.offsetAndRotation(-5F, 0.71F, 0.0F, 0.0F, 0.0F, 0.15708F));
        PartDefinition rightMidKnee = rightMid.addOrReplaceChild("rightMidKnee", CubeListBuilder.create()
            .texOffs(66, 21).addBox(-1F, -0.55F, -0.96F, 2F, 4F, 2F),
            PartPose.offsetAndRotation(-3.1F, 0F, 0F, 0.0F, 0.0F, 0.36652F));
        PartDefinition rightMidToe = rightMidKnee.addOrReplaceChild("rightMidToe", CubeListBuilder.create()
            .texOffs(75, 21).addBox(-0.5F, -0.42F, -0.5F, 1F, 3F, 1F),
            PartPose.offsetAndRotation(0F, 3.1F, 0F, 0.0F, 0.0F, -0.33161F));
        PartDefinition rightHind = legs.addOrReplaceChild("rightHind", CubeListBuilder.create()
            .texOffs(80, 21).addBox(-3.55F, -1F, -1F, 4F, 2F, 2F),
            PartPose.offsetAndRotation(-5F, 0.71F, 3.45F, 0.0F, 0.27925F, 0.15708F));
        PartDefinition rightHindKnee = rightHind.addOrReplaceChild("rightHindKnee", CubeListBuilder.create()
            .texOffs(93, 21).addBox(-1F, -0.55F, -0.96F, 2F, 4F, 2F),
            PartPose.offsetAndRotation(-3.1F, 0F, 0F, 0.0F, 0.0F, 0.36652F));
        PartDefinition rightHindToe = rightHindKnee.addOrReplaceChild("rightHindToe", CubeListBuilder.create()
            .texOffs(102, 21).addBox(-0.5F, -0.42F, -0.5F, 1F, 3F, 1F),
            PartPose.offsetAndRotation(0F, 3.1F, 0F, 0.0F, 0.0F, -0.33161F));
        PartDefinition rightArm = shell.addOrReplaceChild("rightArm", CubeListBuilder.create(),
            PartPose.offsetAndRotation(-4.9F, 1.4F, -4.45F, 0.20944F, 0.13963F, 0.0F));
        PartDefinition rightReach = rightArm.addOrReplaceChild("rightReach", CubeListBuilder.create()
            .texOffs(107, 21).addBox(-1F, -1F, -3F, 2F, 2F, 3F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition rightClaw = rightArm.addOrReplaceChild("rightClaw", CubeListBuilder.create()
            .texOffs(0, 28).addBox(-1.5F, -1.5F, -2.6F, 3F, 3F, 3F),
            PartPose.offsetAndRotation(0F, 0F, -2.6F, 0.0F, -0.64577F, 0.0F));
        PartDefinition rightUpper = rightClaw.addOrReplaceChild("rightUpper", CubeListBuilder.create()
            .texOffs(13, 28).addBox(-1F, -0.5F, -1.85F, 2F, 1F, 2F),
            PartPose.offsetAndRotation(0.45F, -0.88F, -2.25F, -0.17453F, 0.0F, 0.0F));
        PartDefinition rightTipUpper = rightUpper.addOrReplaceChild("rightTipUpper", CubeListBuilder.create()
            .texOffs(22, 28).addBox(-0.5F, -0.5F, -1.65F, 1F, 1F, 2F),
            PartPose.offsetAndRotation(0F, 0F, -1.65F, 0.41888F, 0.0F, 0.0F));
        PartDefinition rightLower = rightClaw.addOrReplaceChild("rightLower", CubeListBuilder.create()
            .texOffs(29, 28).addBox(-1F, -0.5F, -1.85F, 2F, 1F, 2F),
            PartPose.offsetAndRotation(0.45F, 0.88F, -2.25F, 0.17453F, 0.0F, 0.0F));
        PartDefinition rightTipLower = rightLower.addOrReplaceChild("rightTipLower", CubeListBuilder.create()
            .texOffs(38, 28).addBox(-0.5F, -0.5F, -1.65F, 1F, 1F, 2F),
            PartPose.offsetAndRotation(0F, 0F, -1.65F, -0.41888F, 0.0F, 0.0F));

        PartDefinition coffin = carrier.addOrReplaceChild("coffin", CubeListBuilder.create()
            .texOffs(45, 28).addBox(-12F, 5F, -4.5F, 24F, 1F, 9F)
            .texOffs(0, 39).addBox(-12F, 0F, -4.5F, 24F, 5F, 1F)
            .texOffs(51, 39).addBox(-12F, 0F, 3.5F, 24F, 5F, 1F)
            .texOffs(102, 39).addBox(11F, 0F, -3.5F, 1F, 5F, 7F)
            .texOffs(119, 39).addBox(10.18F, 4.1F, -4.68F, 2F, 2F, 2F)
            .texOffs(0, 52).addBox(10.18F, 4.1F, 2.68F, 2F, 2F, 2F)
            .texOffs(9, 52).addBox(4.8F, -0.06F, -5F, 2F, 6F, 1F)
            .texOffs(16, 52).addBox(4.8F, -0.06F, 4F, 2F, 6F, 1F)
            .texOffs(23, 52).addBox(-12F, 0F, -3.5F, 1F, 5F, 7F)
            .texOffs(40, 52).addBox(-12.18F, 4.1F, -4.68F, 2F, 2F, 2F)
            .texOffs(49, 52).addBox(-12.18F, 4.1F, 2.68F, 2F, 2F, 2F)
            .texOffs(58, 52).addBox(-6.8F, -0.06F, -5F, 2F, 6F, 1F)
            .texOffs(65, 52).addBox(-6.8F, -0.06F, 4F, 2F, 6F, 1F),
            PartPose.offset(0F, -8F, 0F));
        PartDefinition lid = coffin.addOrReplaceChild("lid", CubeListBuilder.create()
            .texOffs(0, 65).addBox(-12F, -2F, -9F, 24F, 2F, 9F)
            .texOffs(67, 65).addBox(10.18F, -2.09F, -9.18F, 2F, 2F, 2F)
            .texOffs(76, 65).addBox(10.18F, -2.09F, -1.82F, 2F, 2F, 2F)
            .texOffs(85, 65).addBox(4.8F, -2.06F, -9.5F, 2F, 2F, 10F)
            .texOffs(110, 65).addBox(-12.18F, -2.09F, -9.18F, 2F, 2F, 2F)
            .texOffs(119, 65).addBox(-12.18F, -2.09F, -1.82F, 2F, 2F, 2F)
            .texOffs(0, 78).addBox(-6.8F, -2.06F, -9.5F, 2F, 2F, 10F),
            PartPose.offset(0F, 0F, 4.5F));
        PartDefinition flower = lid.addOrReplaceChild("flower", CubeListBuilder.create()
            .texOffs(25, 78).addBox(0F, -0.35F, -0.5F, 5F, 1F, 1F),
            PartPose.offsetAndRotation(-1.5F, -2.7F, -5.5F, 0.0F, -0.41888F, 0.0F));
        PartDefinition bloom = flower.addOrReplaceChild("bloom", CubeListBuilder.create()
            .texOffs(38, 78).addBox(-1.5F, -1F, -0.5F, 3F, 1F, 1F)
            .texOffs(47, 78).addBox(-0.5F, -1.04F, -1.5F, 1F, 1F, 3F),
            PartPose.offsetAndRotation(0F, -0.5F, 0F, 0.55851F, 0.0F, -0.27925F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
