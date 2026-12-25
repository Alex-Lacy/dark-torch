package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LidlessModel extends EntityModel<LivingEntityRenderState> {
    public LidlessModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8F, -3F, -6.15F, 16F, 6F, 13F)
                .texOffs(58, 0).addBox(-6F, 2F, -5F, 12F, 3F, 10F)
                .texOffs(102, 0).addBox(-9F, -5F, -7.2F, 18F, 3F, 14F)
                .texOffs(166, 0).addBox(-6F, -4.8F, 6.7F, 12F, 3F, 3F)
                .texOffs(196, 0).addBox(-7F, -4.65F, -9F, 14F, 3F, 3F),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition eyes = body.addOrReplaceChild("eyes", CubeListBuilder.create(),
                PartPose.offset(0F, -5F, 0F));
        PartDefinition spire0 = eyes.addOrReplaceChild("spire0", CubeListBuilder.create()
                .texOffs(230, 0).addBox(-1F, -0.12F, -0.96F, 2F, 3F, 2F),
                PartPose.offset(-6F, -2F, -5F));
        PartDefinition pupil0 = spire0.addOrReplaceChild("pupil0", CubeListBuilder.create()
                .texOffs(238, 0).addBox(-0.5F, -0.85F, -1.13F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition spire1 = eyes.addOrReplaceChild("spire1", CubeListBuilder.create()
                .texOffs(242, 0).addBox(-1F, -0.12F, -0.96F, 2F, 4F, 2F),
                PartPose.offset(-2F, -3F, -6F));
        PartDefinition pupil1 = spire1.addOrReplaceChild("pupil1", CubeListBuilder.create()
                .texOffs(250, 0).addBox(-0.5F, -0.85F, -1.13F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition spire2 = eyes.addOrReplaceChild("spire2", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-1F, -0.12F, -0.96F, 2F, 3F, 2F),
                PartPose.offset(4F, -2F, -6F));
        PartDefinition pupil2 = spire2.addOrReplaceChild("pupil2", CubeListBuilder.create()
                .texOffs(8, 19).addBox(-0.5F, -0.85F, -1.13F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition spire3 = eyes.addOrReplaceChild("spire3", CubeListBuilder.create()
                .texOffs(12, 19).addBox(-1F, -0.12F, -0.96F, 2F, 5F, 2F),
                PartPose.offset(7F, -4F, -2F));
        PartDefinition pupil3 = spire3.addOrReplaceChild("pupil3", CubeListBuilder.create()
                .texOffs(20, 19).addBox(-0.5F, -0.85F, -1.13F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition spire4 = eyes.addOrReplaceChild("spire4", CubeListBuilder.create()
                .texOffs(24, 19).addBox(-1F, -0.12F, -0.96F, 2F, 6F, 2F),
                PartPose.offset(-4F, -5F, 0F));
        PartDefinition pupil4 = spire4.addOrReplaceChild("pupil4", CubeListBuilder.create()
                .texOffs(32, 19).addBox(-0.5F, -0.85F, -1.13F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition spire5 = eyes.addOrReplaceChild("spire5", CubeListBuilder.create()
                .texOffs(36, 19).addBox(-1F, -0.12F, -0.96F, 2F, 5F, 2F),
                PartPose.offset(1F, -4F, 1F));
        PartDefinition pupil5 = spire5.addOrReplaceChild("pupil5", CubeListBuilder.create()
                .texOffs(44, 19).addBox(-0.5F, -0.85F, -1.13F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition spire6 = eyes.addOrReplaceChild("spire6", CubeListBuilder.create()
                .texOffs(48, 19).addBox(-1F, -0.12F, -0.96F, 2F, 4F, 2F),
                PartPose.offset(-7F, -3F, 4F));
        PartDefinition pupil6 = spire6.addOrReplaceChild("pupil6", CubeListBuilder.create()
                .texOffs(56, 19).addBox(-0.5F, -0.85F, -1.13F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition spire7 = eyes.addOrReplaceChild("spire7", CubeListBuilder.create()
                .texOffs(60, 19).addBox(-1F, -0.12F, -0.96F, 2F, 7F, 2F),
                PartPose.offset(5F, -6F, 5F));
        PartDefinition pupil7 = spire7.addOrReplaceChild("pupil7", CubeListBuilder.create()
                .texOffs(68, 19).addBox(-0.5F, -0.85F, -1.13F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rightLeg0 = body.addOrReplaceChild("rightLeg0", CubeListBuilder.create()
                .texOffs(72, 19).addBox(-10F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-7F, 0F, -4.9F, 0F, -0.59341F, 0.31416F));
        PartDefinition rightLeg0Shin = rightLeg0.addOrReplaceChild("rightLeg0Shin", CubeListBuilder.create()
                .texOffs(98, 19).addBox(-1.55F, -1.8F, -1.55F, 3F, 10F, 3F)
                .texOffs(110, 19).addBox(-0.96F, 7.4F, -0.98F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(-9F, 0F, 0F, 0F, 0F, 0.13963F));
        PartDefinition rightLeg1 = body.addOrReplaceChild("rightLeg1", CubeListBuilder.create()
                .texOffs(118, 19).addBox(-10F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-7F, 0F, 0F, 0F, 0F, 0.31416F));
        PartDefinition rightLeg1Shin = rightLeg1.addOrReplaceChild("rightLeg1Shin", CubeListBuilder.create()
                .texOffs(144, 19).addBox(-1.55F, -1.8F, -1.55F, 3F, 10F, 3F)
                .texOffs(156, 19).addBox(-0.96F, 7.4F, -0.98F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(-9F, 0F, 0F, 0F, 0F, 0.13963F));
        PartDefinition rightLeg2 = body.addOrReplaceChild("rightLeg2", CubeListBuilder.create()
                .texOffs(164, 19).addBox(-10F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(-7F, 0F, 4.9F, 0F, 0.59341F, 0.31416F));
        PartDefinition rightLeg2Shin = rightLeg2.addOrReplaceChild("rightLeg2Shin", CubeListBuilder.create()
                .texOffs(190, 19).addBox(-1.55F, -1.8F, -1.55F, 3F, 10F, 3F)
                .texOffs(202, 19).addBox(-0.96F, 7.4F, -0.98F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(-9F, 0F, 0F, 0F, 0F, 0.13963F));
        PartDefinition rightJaw = body.addOrReplaceChild("rightJaw", CubeListBuilder.create()
                .texOffs(210, 19).addBox(-1.5F, -1.5F, -10F, 3F, 4F, 11F),
                PartPose.offsetAndRotation(-5F, 1F, -5F, 0F, 0.55851F, 0F));
        PartDefinition rightHook = rightJaw.addOrReplaceChild("rightHook", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-1F, -1.2F, -8F, 2F, 3F, 9F)
                .texOffs(22, 34).addBox(0.1F, -1F, -8.1F, 3F, 2F, 2F)
                .texOffs(32, 34).addBox(0.6F, -0.8F, -4.9F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, -9F, 0F, -0.57596F, 0F));
        PartDefinition leftLeg0 = body.addOrReplaceChild("leftLeg0", CubeListBuilder.create()
                .texOffs(38, 34).addBox(0F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(7F, 0F, -4.9F, 0F, 0.59341F, -0.31416F));
        PartDefinition leftLeg0Shin = leftLeg0.addOrReplaceChild("leftLeg0Shin", CubeListBuilder.create()
                .texOffs(64, 34).addBox(-1.55F, -1.8F, -1.55F, 3F, 10F, 3F)
                .texOffs(76, 34).addBox(-0.96F, 7.4F, -0.98F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(9F, 0F, 0F, 0F, 0F, -0.13963F));
        PartDefinition leftLeg1 = body.addOrReplaceChild("leftLeg1", CubeListBuilder.create()
                .texOffs(84, 34).addBox(0F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(7F, 0F, 0F, 0F, 0F, -0.31416F));
        PartDefinition leftLeg1Shin = leftLeg1.addOrReplaceChild("leftLeg1Shin", CubeListBuilder.create()
                .texOffs(110, 34).addBox(-1.55F, -1.8F, -1.55F, 3F, 10F, 3F)
                .texOffs(122, 34).addBox(-0.96F, 7.4F, -0.98F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(9F, 0F, 0F, 0F, 0F, -0.13963F));
        PartDefinition leftLeg2 = body.addOrReplaceChild("leftLeg2", CubeListBuilder.create()
                .texOffs(130, 34).addBox(0F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offsetAndRotation(7F, 0F, 4.9F, 0F, -0.59341F, -0.31416F));
        PartDefinition leftLeg2Shin = leftLeg2.addOrReplaceChild("leftLeg2Shin", CubeListBuilder.create()
                .texOffs(156, 34).addBox(-1.55F, -1.8F, -1.55F, 3F, 10F, 3F)
                .texOffs(168, 34).addBox(-0.96F, 7.4F, -0.98F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(9F, 0F, 0F, 0F, 0F, -0.13963F));
        PartDefinition leftJaw = body.addOrReplaceChild("leftJaw", CubeListBuilder.create()
                .texOffs(176, 34).addBox(-1.5F, -1.5F, -10F, 3F, 4F, 11F),
                PartPose.offsetAndRotation(5F, 1F, -5F, 0F, -0.55851F, 0F));
        PartDefinition leftHook = leftJaw.addOrReplaceChild("leftHook", CubeListBuilder.create()
                .texOffs(204, 34).addBox(-1F, -1.2F, -8F, 2F, 3F, 9F)
                .texOffs(226, 34).addBox(-3.1F, -1F, -8.1F, 3F, 2F, 2F)
                .texOffs(236, 34).addBox(-2.6F, -0.8F, -4.9F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, -9F, 0F, 0.57596F, 0F));
        PartDefinition maw = body.addOrReplaceChild("maw", CubeListBuilder.create()
                .texOffs(0, 49).addBox(-4F, -1F, -2.5F, 8F, 2F, 4F)
                .texOffs(24, 49).addBox(-3.5F, -3F, -2.4F, 1F, 3F, 1F)
                .texOffs(28, 49).addBox(-1.5F, -3F, -2.4F, 1F, 3F, 1F)
                .texOffs(32, 49).addBox(0.5F, -3F, -2.4F, 1F, 3F, 1F)
                .texOffs(36, 49).addBox(2.5F, -3F, -2.4F, 1F, 3F, 1F),
                PartPose.offset(0F, 3.14F, -6F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
