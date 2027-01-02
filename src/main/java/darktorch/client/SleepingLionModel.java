package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SleepingLionModel extends EntityModel<LivingEntityRenderState> {
    public SleepingLionModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-9F, -8F, -13F, 18F, 16F, 34F)
                .texOffs(172, 0).addBox(-8F, -8.6F, 11F, 16F, 15F, 13F)
                .texOffs(104, 0).addBox(-11F, -10F, -17F, 22F, 18F, 12F),
                PartPose.offset(0F, 13F, 0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(172, 28).addBox(-8F, -8F, -10F, 16F, 14F, 11F)
                .texOffs(92, 55).addBox(-7F, -5F, -12F, 14F, 7F, 4F)
                .texOffs(192, 53).addBox(-5F, 3F, -16F, 10F, 4F, 8F)
                .texOffs(230, 17).addBox(-3F, -2F, -16.5F, 6F, 5F, 6F)
                .texOffs(212, 65).addBox(-3F, 0.8F, -17.5F, 6F, 2F, 2F)
                .texOffs(128, 62).addBox(0.005F, 1F, -16.75F, 6F, 4F, 6F)
                .texOffs(128, 62).addBox(-6.005F, 1F, -16.75F, 6F, 4F, 6F),
                PartPose.offsetAndRotation(0F, -2F, -15F, -0.15708F, 0F, 0F));

        head.addOrReplaceChild("leftEar", CubeListBuilder.create()
                .texOffs(66, 63).addBox(-2.5F, -5F, -1F, 5F, 6F, 3F),
                PartPose.offsetAndRotation(8F, -8F, -7F, 0F, 0F, 0.41888F));

        head.addOrReplaceChild("leftBrow", CubeListBuilder.create()
                .texOffs(192, 65).addBox(-3.5F, -1F, -1F, 7F, 2F, 3F),
                PartPose.offsetAndRotation(4F, -3.5F, -12F, 0F, 0F, -0.2618F));

        head.addOrReplaceChild("leftEye", CubeListBuilder.create()
                .texOffs(160, 46).addBox(-2F, -0.35F, -0.2F, 4F, 1F, 1F),
                PartPose.offset(4F, -2F, -12F));

        head.addOrReplaceChild("leftLock0", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F),
                PartPose.offsetAndRotation(4F, -8F, -6F, 0.24435F, -0.24435F, 0.40143F));

        head.addOrReplaceChild("leftLock1", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F)
                .texOffs(228, 62).addBox(-2F, -5F, -0.5F, 4F, 3F, 7F),
                PartPose.offsetAndRotation(9F, -4F, -5F, 0.24435F, -0.24435F, 0.92502F));

        head.addOrReplaceChild("leftLock2", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F),
                PartPose.offsetAndRotation(10F, 1F, -5F, 0.24435F, -0.24435F, 1.41372F));

        head.addOrReplaceChild("leftLock3", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F),
                PartPose.offsetAndRotation(8F, 5F, -4F, 0.24435F, -0.24435F, 2.14675F));

        head.addOrReplaceChild("leftLock4", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F),
                PartPose.offsetAndRotation(5F, 7F, -3F, 0.24435F, -0.24435F, 2.61799F));

        head.addOrReplaceChild("leftLock5", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F),
                PartPose.offsetAndRotation(11F, -4F, 1F, 0.24435F, -0.24435F, 1.13446F));

        head.addOrReplaceChild("leftLock6", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F),
                PartPose.offsetAndRotation(11F, 2F, 2F, 0.24435F, -0.24435F, 1.81514F));

        head.addOrReplaceChild("rightEar", CubeListBuilder.create()
                .texOffs(66, 63).addBox(-2.5F, -5F, -1F, 5F, 6F, 3F),
                PartPose.offsetAndRotation(-8F, -8F, -7F, 0F, 0F, -0.41888F));

        head.addOrReplaceChild("rightBrow", CubeListBuilder.create()
                .texOffs(192, 65).addBox(-3.5F, -1F, -1F, 7F, 2F, 3F),
                PartPose.offsetAndRotation(-4F, -3.5F, -12F, 0F, 0F, 0.2618F));

        head.addOrReplaceChild("rightEye", CubeListBuilder.create()
                .texOffs(160, 46).addBox(-2F, -0.35F, -0.2F, 4F, 1F, 1F),
                PartPose.offset(-4F, -2F, -12F));

        head.addOrReplaceChild("rightLock0", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F),
                PartPose.offsetAndRotation(-4F, -8F, -6F, 0.24435F, 0.24435F, -0.40143F));

        head.addOrReplaceChild("rightLock1", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F)
                .texOffs(228, 62).addBox(-2F, -5F, -0.5F, 4F, 3F, 7F),
                PartPose.offsetAndRotation(-9F, -4F, -5F, 0.24435F, 0.24435F, -0.92502F));

        head.addOrReplaceChild("rightLock2", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F),
                PartPose.offsetAndRotation(-10F, 1F, -5F, 0.24435F, 0.24435F, -1.41372F));

        head.addOrReplaceChild("rightLock3", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F),
                PartPose.offsetAndRotation(-8F, 5F, -4F, 0.24435F, 0.24435F, -2.14675F));

        head.addOrReplaceChild("rightLock4", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F),
                PartPose.offsetAndRotation(-5F, 7F, -3F, 0.24435F, 0.24435F, -2.61799F));

        head.addOrReplaceChild("rightLock5", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F),
                PartPose.offsetAndRotation(-11F, -4F, 1F, 0.24435F, 0.24435F, -1.13446F));

        head.addOrReplaceChild("rightLock6", CubeListBuilder.create()
                .texOffs(38, 50).addBox(-3F, -4F, -3F, 6F, 7F, 8F),
                PartPose.offsetAndRotation(-11F, 2F, 2F, 0.24435F, 0.24435F, -1.81514F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(66, 50).addBox(-2F, -2F, -1F, 4F, 4F, 9F),
                PartPose.offsetAndRotation(0F, 3F, 22F, -0.75049F, 0F, 0F));

        PartDefinition bend = tail.addOrReplaceChild("bend", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 7F, 0.75049F, 0F, 0F));

        PartDefinition sweep = bend.addOrReplaceChild("sweep", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-1.9F, -1.9F, -1F, 4F, 4F, 15F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.43117F, 0F));

        sweep.addOrReplaceChild("tip", CubeListBuilder.create()
                .texOffs(140, 30).addBox(-2F, -2F, -1F, 4F, 4F, 12F)
                .texOffs(228, 50).addBox(-3F, -2.5F, 8F, 6F, 5F, 7F),
                PartPose.offsetAndRotation(0F, 0F, 13F, 0F, 1.44862F, 0F));

        PartDefinition leftFront = body.addOrReplaceChild("leftFront", CubeListBuilder.create()
                .texOffs(226, 28).addBox(-3.5F, -4F, -4F, 7F, 14F, 8F),
                PartPose.offsetAndRotation(7F, -0.02F, -11F, -0.00126F, 0F, 0F));

        PartDefinition leftFrontShin = leftFront.addOrReplaceChild("leftFrontShin", CubeListBuilder.create()
                .texOffs(230, 0).addBox(-3F, -1.3F, -1.94F, 6F, 13F, 4F),
                PartPose.offsetAndRotation(0F, 9F, 0F, -1.615F, 0F, 0F));

        leftFrontShin.addOrReplaceChild("leftFrontPad", CubeListBuilder.create()
                .texOffs(160, 53).addBox(-4F, -2.5F, -5F, 8F, 5F, 8F)
                .texOffs(38, 65).addBox(-4.51F, -1.5F, -7.3F, 3F, 4F, 5F)
                .texOffs(38, 65).addBox(-1.5F, -1.5F, -8F, 3F, 4F, 5F)
                .texOffs(38, 65).addBox(1.51F, -1.5F, -7.3F, 3F, 4F, 5F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 1.61627F, 0F, 0F));

        PartDefinition leftRear = body.addOrReplaceChild("leftRear", CubeListBuilder.create()
                .texOffs(104, 30).addBox(-4.5F, -5F, -5.5F, 9F, 16F, 9F),
                PartPose.offsetAndRotation(8F, -0.02F, 16F, -0.72858F, 0F, 0F));

        PartDefinition leftRearShin = leftRear.addOrReplaceChild("leftRearShin", CubeListBuilder.create()
                .texOffs(140, 46).addBox(-3F, -1.3F, -1.94F, 6F, 12F, 4F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 2.34474F, 0F, 0F));

        leftRearShin.addOrReplaceChild("leftRearPad", CubeListBuilder.create()
                .texOffs(160, 53).addBox(-4F, -2.5F, -5F, 8F, 5F, 8F)
                .texOffs(38, 65).addBox(-4.51F, -1.5F, -7.3F, 3F, 4F, 5F)
                .texOffs(38, 65).addBox(-1.5F, -1.5F, -8F, 3F, 4F, 5F)
                .texOffs(38, 65).addBox(1.51F, -1.5F, -7.3F, 3F, 4F, 5F),
                PartPose.offsetAndRotation(0F, 10F, 0F, -1.61616F, 0F, 0F));

        PartDefinition rightFront = body.addOrReplaceChild("rightFront", CubeListBuilder.create()
                .texOffs(226, 28).addBox(-3.5F, -4F, -4F, 7F, 14F, 8F),
                PartPose.offsetAndRotation(-7F, -0.02F, -11F, -0.00126F, 0F, 0F));

        PartDefinition rightFrontShin = rightFront.addOrReplaceChild("rightFrontShin", CubeListBuilder.create()
                .texOffs(230, 0).addBox(-3F, -1.3F, -1.94F, 6F, 13F, 4F),
                PartPose.offsetAndRotation(0F, 9F, 0F, -1.615F, 0F, 0F));

        rightFrontShin.addOrReplaceChild("rightFrontPad", CubeListBuilder.create()
                .texOffs(160, 53).addBox(-4F, -2.5F, -5F, 8F, 5F, 8F)
                .texOffs(38, 65).addBox(-4.51F, -1.5F, -7.3F, 3F, 4F, 5F)
                .texOffs(38, 65).addBox(-1.5F, -1.5F, -8F, 3F, 4F, 5F)
                .texOffs(38, 65).addBox(1.51F, -1.5F, -7.3F, 3F, 4F, 5F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 1.61627F, 0F, 0F));

        PartDefinition rightRear = body.addOrReplaceChild("rightRear", CubeListBuilder.create()
                .texOffs(104, 30).addBox(-4.5F, -5F, -5.5F, 9F, 16F, 9F),
                PartPose.offsetAndRotation(-8F, -0.02F, 16F, -0.72858F, 0F, 0F));

        PartDefinition rightRearShin = rightRear.addOrReplaceChild("rightRearShin", CubeListBuilder.create()
                .texOffs(140, 46).addBox(-3F, -1.3F, -1.94F, 6F, 12F, 4F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 2.34474F, 0F, 0F));

        rightRearShin.addOrReplaceChild("rightRearPad", CubeListBuilder.create()
                .texOffs(160, 53).addBox(-4F, -2.5F, -5F, 8F, 5F, 8F)
                .texOffs(38, 65).addBox(-4.51F, -1.5F, -7.3F, 3F, 4F, 5F)
                .texOffs(38, 65).addBox(-1.5F, -1.5F, -8F, 3F, 4F, 5F)
                .texOffs(38, 65).addBox(1.51F, -1.5F, -7.3F, 3F, 4F, 5F),
                PartPose.offsetAndRotation(0F, 10F, 0F, -1.61616F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
