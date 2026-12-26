package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class EnchanterModel extends EntityModel<LivingEntityRenderState> {
    public EnchanterModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -2.0F, -2.5F, 8.0F, 4.0F, 5.0F)
                .texOffs(26, 0).addBox(-2.0F, -1.8F, -3.0F, 3.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition chest = body.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-3.0F, -8.0F, -2.0F, 6.0F, 8.0F, 4.0F)
                .texOffs(54, 0).addBox(-5.0F, -11.0F, -2.5F, 10.0F, 5.0F, 5.0F)
                .texOffs(84, 0).addBox(-1.0F, -10.9F, -3.0F, 2.0F, 8.0F, 1.0F)
                .texOffs(90, 0).addBox(-5.1F, -12.0F, -3.1F, 4.0F, 2.0F, 6.0F)
                .texOffs(0, 12).addBox(1.1F, -12.0F, -3.1F, 5.0F, 2.0F, 6.0F)
                .texOffs(22, 12).addBox(-2.0F, -14.2F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.15708F, 0.0F, 0.0F));
        PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(38, 12).addBox(-5.0F, -9.0F, -3.0F, 5.0F, 9.0F, 6.0F)
                .texOffs(60, 12).addBox(0.0F, -10.0F, -3.0F, 5.0F, 9.0F, 6.0F)
                .texOffs(82, 12).addBox(-3.0F, -1.9F, -2.8F, 6.0F, 3.0F, 5.0F)
                .texOffs(104, 12).addBox(-1.0F, -5.0F, -6.0F, 2.0F, 4.0F, 3.0F)
                .texOffs(114, 12).addBox(-7.1F, -6.0F, -0.85F, 2.0F, 4.0F, 2.0F)
                .texOffs(0, 27).addBox(5.0F, -9.0F, 0.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(8, 27).addBox(2.9F, -12.0F, 0.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(16, 27).addBox(4.9F, -12.0F, 0.1F, 3.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -13.0F, -1.0F, -0.15708F, 0.0F, -0.13963F));
        PartDefinition ear = head.addOrReplaceChild("ear", CubeListBuilder.create()
                .texOffs(26, 27).addBox(-6.0F, -1.0F, -1.5F, 6.0F, 2.0F, 3.0F)
                .texOffs(44, 27).addBox(-7.0F, 0.0F, -1.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, -6.0F, 0.0F, 0.0F, 0.0F, 0.40143F));
        PartDefinition mouth = head.addOrReplaceChild("mouth", CubeListBuilder.create()
                .texOffs(54, 27).addBox(-2.0F, -0.5F, -0.25F, 4.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.6F, -3.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftEye = head.addOrReplaceChild("leftEye", CubeListBuilder.create()
                .texOffs(64, 27).addBox(-2.0F, -2.0F, -0.6F, 4.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(2.6F, -6.6F, -3.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftBrow = head.addOrReplaceChild("leftBrow", CubeListBuilder.create()
                .texOffs(74, 27).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(2.6F, -8.0F, -3.7F, 0.0F, 0.0F, 0.20944F));
        PartDefinition leftThigh = body.addOrReplaceChild("leftThigh", CubeListBuilder.create()
                .texOffs(84, 27).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F)
                .texOffs(96, 27).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(2.4F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftShin = leftThigh.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(112, 27).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(0, 37).addBox(-1.5F, 6.0F, -2.5F, 3.0F, 3.0F, 4.0F)
                .texOffs(14, 37).addBox(-1.5F, 3.0F, -1.5F, 4.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftArm = chest.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(28, 37).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 11.0F, 3.0F)
                .texOffs(40, 37).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(56, 37).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(6.5F, -9.0F, 0.0F, 0.0F, 0.0F, -0.12217F));
        PartDefinition leftElbow = leftArm.addOrReplaceChild("leftElbow", CubeListBuilder.create()
                .texOffs(72, 37).addBox(-1.45F, 0.15F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(84, 37).addBox(-2.0F, 7.0F, -2.0F, 4.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.34907F, 0.0F, 0.0F));
        PartDefinition leftHand = leftElbow.addOrReplaceChild("leftHand", CubeListBuilder.create()
                .texOffs(100, 37).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 4.0F, 2.0F)
                .texOffs(112, 37).addBox(-1.9F, 4.0F, -1.0F, 1.0F, 3.0F, 2.0F)
                .texOffs(118, 37).addBox(-0.5F, 4.0F, -1.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(0, 51).addBox(0.9F, 4.0F, -1.0F, 1.0F, 2.0F, 2.0F)
                .texOffs(6, 51).addBox(-3.0F, 1.0F, -1.0F, 1.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightEye = head.addOrReplaceChild("rightEye", CubeListBuilder.create()
                .texOffs(12, 51).addBox(-2.0F, -2.0F, -0.6F, 4.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-2.6F, -4.5F, -3.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightBrow = head.addOrReplaceChild("rightBrow", CubeListBuilder.create()
                .texOffs(22, 51).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-2.6F, -6.0F, -3.7F, 0.0F, 0.0F, -0.20944F));
        PartDefinition rightThigh = body.addOrReplaceChild("rightThigh", CubeListBuilder.create()
                .texOffs(32, 51).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F)
                .texOffs(44, 51).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-2.4F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightShin = rightThigh.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(60, 51).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(68, 51).addBox(-1.5F, 6.0F, -2.5F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightArm = chest.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(82, 51).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 11.0F, 3.0F)
                .texOffs(94, 51).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(110, 51).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(-6.5F, -9.0F, 0.0F, 0.0F, 0.0F, 0.12217F));
        PartDefinition rightElbow = rightArm.addOrReplaceChild("rightElbow", CubeListBuilder.create()
                .texOffs(0, 65).addBox(-1.45F, 0.15F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(12, 65).addBox(-2.0F, 7.0F, -2.0F, 4.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.34907F, 0.0F, 0.0F));
        PartDefinition rightHand = rightElbow.addOrReplaceChild("rightHand", CubeListBuilder.create()
                .texOffs(28, 65).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 4.0F, 2.0F)
                .texOffs(40, 65).addBox(-1.9F, 4.0F, -1.0F, 1.0F, 3.0F, 2.0F)
                .texOffs(46, 65).addBox(-0.5F, 4.0F, -1.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(52, 65).addBox(0.9F, 4.0F, -1.0F, 1.0F, 2.0F, 2.0F)
                .texOffs(58, 65).addBox(2.0F, 1.0F, -1.0F, 1.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
