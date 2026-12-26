package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HairyOneModel extends EntityModel<LivingEntityRenderState> {
    public HairyOneModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5F, -5F, -5F, 10F, 8F, 10F),
                PartPose.offset(0F, 7.32F, 4F));
        PartDefinition spine = body.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-5.5F, -14F, -5F, 11F, 13F, 10F)
                .texOffs(82, 0).addBox(-6F, -16F, -5.5F, 12F, 8F, 12F)
                .texOffs(130, 0).addBox(-4F, -17F, -2F, 8F, 4F, 9F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.69813F, 0F, 0F));
        PartDefinition mantle = spine.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(164, 0).addBox(-5.5F, -4F, -6F, 11F, 10F, 10F)
                .texOffs(206, 0).addBox(-4.5F, -3F, -10F, 9F, 11F, 6F)
                .texOffs(236, 0).addBox(-3F, 6F, -9F, 6F, 5F, 4F),
                PartPose.offsetAndRotation(0F, -12F, 0F, -0.69813F, 0F, 0F));
        mantle.addOrReplaceChild("throat", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-4F, -4F, -1F, 8F, 8F, 2F),
                PartPose.offset(0F, 3F, -8.15F));
        PartDefinition head = mantle.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 23).addBox(-4F, -5F, -6F, 8F, 8F, 8F)
                .texOffs(52, 23).addBox(-2F, -5.3F, -6.3F, 4F, 5F, 5F)
                .texOffs(70, 23).addBox(-3F, -0.85F, -9F, 6F, 4F, 5F)
                .texOffs(92, 23).addBox(-2.5F, 1F, -11F, 5F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -3F, -7F, 0.20944F, 0F, -0.12217F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(110, 23).addBox(-2F, 0F, -5.5F, 4F, 2F, 6F)
                .texOffs(130, 23).addBox(-1.5F, 1F, -5F, 3F, 5F, 2F),
                PartPose.offset(0F, 3F, -5F));
        head.addOrReplaceChild("leftEye", CubeListBuilder.create()
                .texOffs(140, 23).addBox(-1.5F, -1F, -0.7F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(3F, -2F, -6F, 0F, -0.48869F, -0.22689F));
        head.addOrReplaceChild("leftEar", CubeListBuilder.create()
                .texOffs(150, 23).addBox(-1F, -0.5F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(3F, -2F, 0F, 0F, 0F, -1.09956F));
        PartDefinition leftHorn = head.addOrReplaceChild("leftHorn", CubeListBuilder.create()
                .texOffs(158, 23).addBox(-1.5F, -7F, -1.5F, 3F, 8F, 3F),
                PartPose.offsetAndRotation(3F, -3.55F, -1F, -0.45379F, 0F, 0.66323F));
        PartDefinition leftHook = leftHorn.addOrReplaceChild("leftHook", CubeListBuilder.create()
                .texOffs(170, 23).addBox(-1F, -6F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, -6F, 0F, -0.95993F, 0F, -0.31416F));
        leftHook.addOrReplaceChild("leftTip", CubeListBuilder.create()
                .texOffs(178, 23).addBox(-0.5F, -4F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, -5.5F, 0F, -0.87266F, 0F, -0.20944F));
        mantle.addOrReplaceChild("leftLock", CubeListBuilder.create()
                .texOffs(182, 23).addBox(-1.5F, -2F, -2.4F, 3F, 9F, 4F)
                .texOffs(196, 23).addBox(-1F, 6F, -2F, 2F, 5F, 3F),
                PartPose.offsetAndRotation(4F, 0F, -8F, 0.06981F, 0F, -0.15708F));
        PartDefinition leftThigh = body.addOrReplaceChild("leftThigh", CubeListBuilder.create()
                .texOffs(206, 23).addBox(-2.5F, -2F, -3F, 5F, 11F, 6F)
                .texOffs(228, 23).addBox(-2F, 3F, -3.5F, 4F, 7F, 3F),
                PartPose.offsetAndRotation(3F, 0F, 0F, -0.55851F, 0F, -0.10472F));
        PartDefinition leftShin = leftThigh.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(242, 23).addBox(-1.5F, -1F, -1.5F, 3F, 6F, 3F)
                .texOffs(0, 40).addBox(-1F, 4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, 8F, 0F, 0.94248F, 0F, 0.10472F));
        leftShin.addOrReplaceChild("leftHoof", CubeListBuilder.create()
                .texOffs(8, 40).addBox(-2F, -0.5F, -3F, 4F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 8F, 0F, -0.38397F, 0F, 0F));
        PartDefinition leftArm = mantle.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(26, 40).addBox(-3F, -3F, -3.5F, 6F, 9F, 7F)
                .texOffs(52, 40).addBox(-2.5F, 4F, -2.5F, 5F, 8F, 5F)
                .texOffs(72, 40).addBox(-2F, 6F, 1F, 4F, 7F, 3F),
                PartPose.offsetAndRotation(6F, 0F, 0F, 0.22689F, 0F, -0.20944F));
        PartDefinition leftWrist = leftArm.addOrReplaceChild("leftWrist", CubeListBuilder.create()
                .texOffs(86, 40).addBox(-1.5F, -1F, -2F, 3F, 11F, 4F)
                .texOffs(100, 40).addBox(-2F, -1.2F, -2.5F, 4F, 6F, 5F)
                .texOffs(118, 40).addBox(-2F, 9F, -2.5F, 4F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -0.54105F, 0F, 0.2618F));
        leftWrist.addOrReplaceChild("leftDigits", CubeListBuilder.create()
                .texOffs(136, 40).addBox(-1.89F, 0F, -2F, 1F, 4F, 2F)
                .texOffs(142, 40).addBox(-0.11F, 0F, -2F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.41888F, 0F, 0F));
        head.addOrReplaceChild("rightEye", CubeListBuilder.create()
                .texOffs(150, 40).addBox(-1.5F, -1F, -0.7F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(-3F, -2F, -6F, 0F, 0.48869F, 0.22689F));
        head.addOrReplaceChild("rightEar", CubeListBuilder.create()
                .texOffs(160, 40).addBox(-1F, -0.5F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(-3F, -2F, 0F, 0F, 0F, 1.09956F));
        PartDefinition rightHorn = head.addOrReplaceChild("rightHorn", CubeListBuilder.create()
                .texOffs(168, 40).addBox(-1.5F, -7F, -1.5F, 3F, 8F, 3F),
                PartPose.offsetAndRotation(-3F, -3.55F, -1F, -0.45379F, 0F, -0.66323F));
        PartDefinition rightHook = rightHorn.addOrReplaceChild("rightHook", CubeListBuilder.create()
                .texOffs(180, 40).addBox(-1F, -6F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, -6F, 0F, -0.95993F, 0F, 0.31416F));
        rightHook.addOrReplaceChild("rightTip", CubeListBuilder.create()
                .texOffs(188, 40).addBox(-0.5F, -4F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, -5.5F, 0F, -0.87266F, 0F, 0.20944F));
        mantle.addOrReplaceChild("rightLock", CubeListBuilder.create()
                .texOffs(192, 40).addBox(-1.5F, -2F, -2.4F, 3F, 9F, 4F)
                .texOffs(206, 40).addBox(-1F, 6F, -2F, 2F, 3F, 3F),
                PartPose.offsetAndRotation(-4F, 0F, -8F, 0.06981F, 0F, 0.15708F));
        PartDefinition rightThigh = body.addOrReplaceChild("rightThigh", CubeListBuilder.create()
                .texOffs(216, 40).addBox(-2.5F, -2F, -3F, 5F, 11F, 6F)
                .texOffs(238, 40).addBox(-2F, 3F, -3.5F, 4F, 7F, 3F),
                PartPose.offsetAndRotation(-3F, 0F, 0F, -0.55851F, 0F, 0.10472F));
        PartDefinition rightShin = rightThigh.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-1.5F, -1F, -1.5F, 3F, 6F, 3F)
                .texOffs(12, 57).addBox(-1F, 4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, 8F, 0F, 0.94248F, 0F, -0.10472F));
        rightShin.addOrReplaceChild("rightHoof", CubeListBuilder.create()
                .texOffs(20, 57).addBox(-2F, -0.5F, -3F, 4F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 8F, 0F, -0.38397F, 0F, 0F));
        PartDefinition rightArm = mantle.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(38, 57).addBox(-3F, -3F, -3.5F, 6F, 9F, 7F)
                .texOffs(64, 57).addBox(-2.5F, 4F, -2.5F, 5F, 8F, 5F)
                .texOffs(84, 57).addBox(-2F, 6F, 1F, 4F, 7F, 3F),
                PartPose.offsetAndRotation(-6F, 0F, 0F, 0.59341F, 0F, 0.20944F));
        PartDefinition rightWrist = rightArm.addOrReplaceChild("rightWrist", CubeListBuilder.create()
                .texOffs(98, 57).addBox(-1.5F, -1F, -2F, 3F, 11F, 4F)
                .texOffs(112, 57).addBox(-2F, -1.2F, -2.5F, 4F, 6F, 5F)
                .texOffs(130, 57).addBox(-2F, 9F, -2.5F, 4F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -1.44862F, 0F, -0.2618F));
        rightWrist.addOrReplaceChild("rightDigits", CubeListBuilder.create()
                .texOffs(148, 57).addBox(-1.89F, 0F, -2F, 1F, 4F, 2F)
                .texOffs(154, 57).addBox(-0.11F, 0F, -2F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.41888F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
