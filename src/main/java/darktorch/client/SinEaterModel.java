package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SinEaterModel extends EntityModel<LivingEntityRenderState> {
    public SinEaterModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
            CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7F, -6F, -6F, 14F, 10F, 12F)
                .texOffs(52, 0).addBox(-7.5F, 1F, -6.5F, 15F, 2F, 13F)
                .texOffs(108, 0).addBox(-8F, -10F, -7F, 16F, 8F, 10F)
                .texOffs(160, 0).addBox(-5F, -4F, -6.8F, 10F, 6F, 2F),
            PartPose.offset(0F, 14F, 0F));
        PartDefinition load = body.addOrReplaceChild("load",
            CubeListBuilder.create()
                .texOffs(184, 0).addBox(-8F, -9F, -5F, 16F, 14F, 14F)
                .texOffs(0, 28).addBox(-9F, -6F, -4F, 18F, 9F, 12F)
                .texOffs(60, 28).addBox(-9.5F, -3F, -4.25F, 19F, 2F, 13F)
                .texOffs(124, 28).addBox(-6F, -12F, -3F, 12F, 4F, 10F)
                .texOffs(168, 28).addBox(-2.5F, -13F, -1F, 5F, 2F, 5F)
                .texOffs(188, 28).addBox(-4F, -15F, -2F, 8F, 2F, 7F)
                .texOffs(218, 28).addBox(-5F, -10F, -5.25F, 2F, 16F, 15F)
                .texOffs(0, 59).addBox(3F, -10F, -5.25F, 2F, 16F, 15F),
            PartPose.offsetAndRotation(0F, -7F, 2F, 0.1571F, 0F, -0.0873F));
        PartDefinition sins = load.addOrReplaceChild("sins",
            CubeListBuilder.create()
                .texOffs(34, 59).addBox(-1F, -5F, -2F, 4F, 6F, 4F)
                .texOffs(50, 59).addBox(2F, -3F, 1.2F, 4F, 5F, 4F)
                .texOffs(66, 59).addBox(1F, -2F, -5.3F, 4F, 5F, 4F)
                .texOffs(82, 59).addBox(-0.3F, -5.6F, -1F, 2F, 2F, 2F)
                .texOffs(90, 59).addBox(3F, -3.6F, 2F, 2F, 2F, 2F)
                .texOffs(98, 59).addBox(2F, -2.6F, -4F, 2F, 2F, 2F),
            PartPose.offsetAndRotation(6F, -9F, 0F, 0F, 0F, 0.2967F));
        PartDefinition head = body.addOrReplaceChild("head",
            CubeListBuilder.create()
                .texOffs(106, 59).addBox(-4F, -4F, -7F, 8F, 8F, 8F)
                .texOffs(138, 59).addBox(-4.5F, -2.3F, -3.8F, 9F, 6F, 5F)
                .texOffs(166, 59).addBox(-3F, 2.8F, -7.3F, 6F, 3F, 4F)
                .texOffs(186, 59).addBox(-1F, -0.5F, -8.4F, 2F, 3F, 2F),
            PartPose.offsetAndRotation(0F, -6F, -7F, 0.192F, 0F, 0F));
        PartDefinition rightBrow = head.addOrReplaceChild("rightBrow",
            CubeListBuilder.create()
                .texOffs(194, 59).addBox(-1.5F, -0.5F, -0.5F, 3F, 1F, 1F),
            PartPose.offsetAndRotation(-2.4F, -1.3F, -7F, 0F, 0F, -0.192F));
        PartDefinition rightStrap = body.addOrReplaceChild("rightStrap",
            CubeListBuilder.create()
                .texOffs(202, 59).addBox(-1F, -1F, -1.35F, 2F, 10F, 2F),
            PartPose.offsetAndRotation(-5.6F, -9F, -6F, 0F, 0F, 0.1571F));
        PartDefinition rightLeg = body.addOrReplaceChild("rightLeg",
            CubeListBuilder.create()
                .texOffs(210, 59).addBox(-2F, -0.8F, -2.5F, 4F, 7F, 5F),
            PartPose.offset(-3.7F, 2F, 0F));
        PartDefinition rightFoot = rightLeg.addOrReplaceChild("rightFoot",
            CubeListBuilder.create()
                .texOffs(228, 59).addBox(-2.5F, 0F, -4F, 5F, 3F, 7F),
            PartPose.offset(0F, 5F, 0F));
        PartDefinition rightArm = body.addOrReplaceChild("rightArm",
            CubeListBuilder.create()
                .texOffs(0, 90).addBox(-2.5F, -2F, -2.5F, 5F, 9F, 5F),
            PartPose.offsetAndRotation(-8F, -6F, -5F, -0.2094F, 0F, 0F));
        PartDefinition rightSleeve = rightArm.addOrReplaceChild("rightSleeve",
            CubeListBuilder.create()
                .texOffs(20, 90).addBox(-2F, 0F, -2F, 4F, 4F, 4F)
                .texOffs(36, 90).addBox(-2.5F, 3F, -2.5F, 5F, 2F, 5F),
            PartPose.offsetAndRotation(0F, 6F, 0F, -0.4014F, 0F, 0F));
        PartDefinition rightHand = rightSleeve.addOrReplaceChild("rightHand",
            CubeListBuilder.create()
                .texOffs(56, 90).addBox(-2F, 0F, -1.5F, 4F, 3F, 3F)
                .texOffs(70, 90).addBox(-1.5F, 2F, -1.1F, 3F, 2F, 2F)
                .texOffs(80, 90).addBox(0.7F, 0.5F, -1.9F, 2F, 2F, 2F),
            PartPose.offset(0F, 5F, 0F));
        PartDefinition leftBrow = head.addOrReplaceChild("leftBrow",
            CubeListBuilder.create()
                .texOffs(88, 90).addBox(-1.5F, -0.5F, -0.5F, 3F, 1F, 1F),
            PartPose.offsetAndRotation(2.4F, -1.3F, -7F, 0F, 0F, 0.192F));
        PartDefinition leftStrap = body.addOrReplaceChild("leftStrap",
            CubeListBuilder.create()
                .texOffs(96, 90).addBox(-1F, -1F, -1.35F, 2F, 10F, 2F),
            PartPose.offsetAndRotation(5.6F, -9F, -6F, 0F, 0F, -0.1571F));
        PartDefinition leftLeg = body.addOrReplaceChild("leftLeg",
            CubeListBuilder.create()
                .texOffs(104, 90).addBox(-2F, -0.8F, -2.5F, 4F, 7F, 5F),
            PartPose.offset(3.7F, 2F, 0F));
        PartDefinition leftFoot = leftLeg.addOrReplaceChild("leftFoot",
            CubeListBuilder.create()
                .texOffs(122, 90).addBox(-2.5F, 0F, -4F, 5F, 3F, 7F),
            PartPose.offset(0F, 5F, 0F));
        PartDefinition leftArm = body.addOrReplaceChild("leftArm",
            CubeListBuilder.create()
                .texOffs(146, 90).addBox(-2.5F, -2F, -2.5F, 5F, 9F, 5F),
            PartPose.offsetAndRotation(8F, -6F, -5F, -0.2094F, 0F, 0F));
        PartDefinition leftSleeve = leftArm.addOrReplaceChild("leftSleeve",
            CubeListBuilder.create()
                .texOffs(166, 90).addBox(-2F, 0F, -2F, 4F, 4F, 4F)
                .texOffs(182, 90).addBox(-2.5F, 3F, -2.5F, 5F, 2F, 5F),
            PartPose.offsetAndRotation(0F, 6F, 0F, -0.4014F, 0F, 0F));
        PartDefinition leftHand = leftSleeve.addOrReplaceChild("leftHand",
            CubeListBuilder.create()
                .texOffs(202, 90).addBox(-2F, 0F, -1.5F, 4F, 3F, 3F)
                .texOffs(216, 90).addBox(-1.5F, 2F, -1.1F, 3F, 2F, 2F)
                .texOffs(226, 90).addBox(-2.7F, 0.5F, -1.9F, 2F, 2F, 2F),
            PartPose.offset(0F, 5F, 0F));
        PartDefinition bread = body.addOrReplaceChild("bread",
            CubeListBuilder.create()
                .texOffs(234, 90).addBox(-2F, -1F, -1.5F, 4F, 2F, 3F),
            PartPose.offset(0F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
