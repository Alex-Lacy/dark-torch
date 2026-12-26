package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ArgusModel extends EntityModel<LivingEntityRenderState> {
    public ArgusModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition frame = root.addOrReplaceChild("frame", CubeListBuilder.create(),
                PartPose.offset(0F, -4F, 0F));

        PartDefinition rightLeg = frame.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(0, 73).addBox(-5F, -3F, -5F, 10F, 17F, 10F, new CubeDeformation(-0.15F)),
                PartPose.offset(-6F, 0F, 0F));

        rightLeg.addOrReplaceChild("rightKnee", CubeListBuilder.create()
                .texOffs(82, 100).addBox(-4F, -1F, -4F, 8F, 14F, 8F)
                .texOffs(138, 123).addBox(-4.5F, 2F, -4.5F, 9F, 5F, 9F)
                .texOffs(194, 100).addBox(-5F, 10F, -8F, 10F, 5F, 13F),
                PartPose.offset(0F, 13F, 0F));

        PartDefinition leftLeg = frame.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(0, 73).addBox(-5F, -3F, -5F, 10F, 17F, 10F, new CubeDeformation(-0.15F)),
                PartPose.offset(6F, 0F, 0F));

        leftLeg.addOrReplaceChild("leftKnee", CubeListBuilder.create()
                .texOffs(82, 100).addBox(-4F, -1F, -4F, 8F, 14F, 8F)
                .texOffs(138, 123).addBox(-4.5F, 2F, -4.5F, 9F, 5F, 9F)
                .texOffs(194, 100).addBox(-5F, 10F, -8F, 10F, 5F, 13F),
                PartPose.offset(0F, 13F, 0F));

        PartDefinition body = frame.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-12F, -25F, -7F, 24F, 28F, 14F)
                .texOffs(114, 100).addBox(-12.5F, -7F, -7.5F, 25F, 5F, 15F)
                .texOffs(240, 140).addBox(-3F, -7F, -8.5F, 6F, 5F, 2F, new CubeDeformation(-0.09F))
                .texOffs(52, 140).addBox(6F, -4F, -9F, 6F, 8F, 3F, new CubeDeformation(-0.08F))
                .texOffs(40, 73).addBox(-13F, -2F, -8F, 26F, 10F, 16F, new CubeDeformation(-0.12F))
                .texOffs(0, 123).addBox(-6F, -2F, -9F, 11F, 15F, 2F)
                .texOffs(88, 0).addBox(-15F, -30F, -9F, 30F, 14F, 19F)
                .texOffs(0, 100).addBox(-12F, -32F, -8F, 24F, 6F, 17F)
                .texOffs(174, 123).addBox(-14F, -21F, -10F, 8F, 8F, 6F)
                .texOffs(58, 123).addBox(-11F, -20F, 5F, 10F, 10F, 6F)
                .texOffs(174, 123).addBox(6F, -21F, -10F, 8F, 8F, 6F)
                .texOffs(58, 123).addBox(1F, -20F, 5F, 10F, 10F, 6F)
                .texOffs(164, 140).addBox(-3F, -20F, -11F, 6F, 6F, 3F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(186, 0).addBox(-8F, -15F, -8F, 16F, 16F, 16F)
                .texOffs(90, 123).addBox(-6F, -18F, -6F, 12F, 4F, 12F)
                .texOffs(0, 140).addBox(-6F, 0F, -9F, 12F, 6F, 6F),
                PartPose.offset(0F, -29F, -4F));

        head.addOrReplaceChild("lids_front", CubeListBuilder.create()
                .texOffs(0, 152).addBox(-5F, -13F, -1F, 10F, 6F, 1F)
                .texOffs(218, 152).addBox(-7.5F, -6.5F, -1F, 7F, 5F, 1F)
                .texOffs(218, 152).addBox(0.5F, -6.5F, -1F, 7F, 5F, 1F)
                .texOffs(52, 159).addBox(-4F, 0F, -2F, 8F, 4F, 1F)
                .texOffs(218, 152).addBox(-13.5F, 2.5F, 2F, 7F, 5F, 1F)
                .texOffs(218, 152).addBox(6.5F, 2.5F, 2F, 7F, 5F, 1F),
                PartPose.offsetAndRotation(0F, 0F, -8F, 0F, 0F, 0F));

        head.addOrReplaceChild("eyes_front", CubeListBuilder.create()
                .texOffs(22, 152).addBox(-5F, -13F, -1.24F, 10F, 6F, 1F, new CubeDeformation(-0.04F))
                .texOffs(234, 152).addBox(-7.5F, -6.5F, -1.24F, 7F, 5F, 1F, new CubeDeformation(-0.04F))
                .texOffs(0, 159).addBox(0.5F, -6.5F, -1.24F, 7F, 5F, 1F, new CubeDeformation(-0.04F))
                .texOffs(70, 159).addBox(-4F, 0F, -2.24F, 8F, 4F, 1F, new CubeDeformation(-0.04F))
                .texOffs(0, 159).addBox(-13.5F, 2.5F, 1.76F, 7F, 5F, 1F, new CubeDeformation(-0.04F))
                .texOffs(234, 152).addBox(6.5F, 2.5F, 1.76F, 7F, 5F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, -8F, 0F, 0F, 0F));

        head.addOrReplaceChild("lids_back", CubeListBuilder.create()
                .texOffs(218, 152).addBox(-7.5F, -13.5F, -1F, 7F, 5F, 1F)
                .texOffs(218, 152).addBox(0.5F, -13.5F, -1F, 7F, 5F, 1F)
                .texOffs(44, 152).addBox(-5.5F, -8F, -1F, 11F, 6F, 1F)
                .texOffs(68, 152).addBox(-12.5F, 3F, -7F, 9F, 6F, 1F)
                .texOffs(0, 152).addBox(1F, 5F, -8F, 10F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 8F, 0F, 3.14159F, 0F));

        head.addOrReplaceChild("eyes_back", CubeListBuilder.create()
                .texOffs(0, 159).addBox(-7.5F, -13.5F, -1.24F, 7F, 5F, 1F, new CubeDeformation(-0.04F))
                .texOffs(234, 152).addBox(0.5F, -13.5F, -1.24F, 7F, 5F, 1F, new CubeDeformation(-0.04F))
                .texOffs(88, 152).addBox(-5.5F, -8F, -1.24F, 11F, 6F, 1F, new CubeDeformation(-0.04F))
                .texOffs(112, 152).addBox(-12.5F, 3F, -7.24F, 9F, 6F, 1F, new CubeDeformation(-0.04F))
                .texOffs(132, 152).addBox(1F, 5F, -8.24F, 10F, 6F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, 8F, 0F, 3.14159F, 0F));

        head.addOrReplaceChild("lids_left", CubeListBuilder.create()
                .texOffs(16, 159).addBox(-7F, -13.5F, -1F, 8F, 5F, 1F)
                .texOffs(182, 140).addBox(1F, -12F, -1F, 6F, 8F, 1F)
                .texOffs(218, 152).addBox(-6.5F, -6.5F, -1F, 7F, 5F, 1F)
                .texOffs(88, 159).addBox(-3.5F, -18F, 1F, 7F, 3F, 1F),
                PartPose.offsetAndRotation(8F, 0F, 0F, 0F, -1.5708F, 0F));

        head.addOrReplaceChild("eyes_left", CubeListBuilder.create()
                .texOffs(34, 159).addBox(-7F, -13.5F, -1.24F, 8F, 5F, 1F, new CubeDeformation(-0.04F))
                .texOffs(196, 140).addBox(1F, -12F, -1.24F, 6F, 8F, 1F, new CubeDeformation(-0.04F))
                .texOffs(0, 159).addBox(-6.5F, -6.5F, -1.24F, 7F, 5F, 1F, new CubeDeformation(-0.04F))
                .texOffs(104, 159).addBox(-3.5F, -18F, 0.76F, 7F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(8F, 0F, 0F, 0F, -1.5708F, 0F));

        head.addOrReplaceChild("lids_right", CubeListBuilder.create()
                .texOffs(218, 152).addBox(-0.5F, -13.5F, -1F, 7F, 5F, 1F)
                .texOffs(70, 140).addBox(-7.5F, -12.5F, -1F, 7F, 9F, 1F)
                .texOffs(218, 152).addBox(-0.5F, -6.5F, -1F, 7F, 5F, 1F)
                .texOffs(88, 159).addBox(-3.5F, -18F, 1F, 7F, 3F, 1F),
                PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 1.5708F, 0F));

        head.addOrReplaceChild("eyes_right", CubeListBuilder.create()
                .texOffs(0, 159).addBox(-0.5F, -13.5F, -1.24F, 7F, 5F, 1F, new CubeDeformation(-0.04F))
                .texOffs(86, 140).addBox(-7.5F, -12.5F, -1.24F, 7F, 9F, 1F, new CubeDeformation(-0.04F))
                .texOffs(234, 152).addBox(-0.5F, -6.5F, -1.24F, 7F, 5F, 1F, new CubeDeformation(-0.04F))
                .texOffs(104, 159).addBox(-3.5F, -18F, 0.76F, 7F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 1.5708F, 0F));

        head.addOrReplaceChild("lids_crown", CubeListBuilder.create()
                .texOffs(102, 140).addBox(-5.5F, -4.5F, -1F, 11F, 9F, 1F),
                PartPose.offsetAndRotation(0F, -18F, 0F, -1.5708F, 0F, 0F));

        head.addOrReplaceChild("eyes_crown", CubeListBuilder.create()
                .texOffs(126, 140).addBox(-5.5F, -4.5F, -1.24F, 11F, 9F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -18F, 0F, -1.5708F, 0F, 0F));

        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(124, 73).addBox(-6F, -5F, -7F, 12F, 11F, 14F, new CubeDeformation(-0.15F))
                .texOffs(208, 73).addBox(-4.5F, 4F, -5F, 9F, 13F, 10F)
                .texOffs(218, 152).addBox(-3.5F, 7F, -5.7F, 7F, 5F, 1F)
                .texOffs(202, 123).addBox(-5F, 1F, 2F, 10F, 7F, 6F),
                PartPose.offset(-20F, -24F, 0F));

        PartDefinition rightElbow = rightArm.addOrReplaceChild("rightElbow", CubeListBuilder.create()
                .texOffs(176, 73).addBox(-4F, -2F, -4F, 8F, 17F, 8F)
                .texOffs(138, 123).addBox(-4.5F, 9F, -4.5F, 9F, 5F, 9F),
                PartPose.offsetAndRotation(0F, 15F, 0F, -1.5708F, 0F, 0F));

        PartDefinition grip = rightElbow.addOrReplaceChild("grip", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 17F, 0F, 1.5708F, 0F, 0F));

        PartDefinition wrist = grip.addOrReplaceChild("wrist", CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition rightHand = wrist.addOrReplaceChild("rightHand", CubeListBuilder.create()
                .texOffs(26, 123).addBox(-4F, -4F, -4F, 8F, 9F, 8F, new CubeDeformation(-0.12F))
                .texOffs(150, 140).addBox(2.5F, -3F, -5F, 3F, 6F, 4F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(124, 73).addBox(-6F, -5F, -7F, 12F, 11F, 14F, new CubeDeformation(-0.15F))
                .texOffs(208, 73).addBox(-4.5F, 4F, -5F, 9F, 13F, 10F)
                .texOffs(218, 152).addBox(-3.5F, 7F, -5.7F, 7F, 5F, 1F)
                .texOffs(202, 123).addBox(-5F, 1F, 2F, 10F, 7F, 6F),
                PartPose.offset(20F, -24F, 0F));

        PartDefinition leftElbow = leftArm.addOrReplaceChild("leftElbow", CubeListBuilder.create()
                .texOffs(176, 73).addBox(-4F, -2F, -4F, 8F, 17F, 8F)
                .texOffs(138, 123).addBox(-4.5F, 9F, -4.5F, 9F, 5F, 9F),
                PartPose.offsetAndRotation(0F, 15F, 0F, -0.41888F, 0F, 0F));

        leftElbow.addOrReplaceChild("leftHand", CubeListBuilder.create()
                .texOffs(26, 123).addBox(-4F, -4F, -4F, 8F, 9F, 8F, new CubeDeformation(-0.12F))
                .texOffs(150, 140).addBox(-5.5F, -3F, -5F, 3F, 6F, 4F),
                PartPose.offset(0F, 17F, 0F));

        PartDefinition crook = rightHand.addOrReplaceChild("crook", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -35F, -1.5F, 3F, 70F, 3F)
                .texOffs(210, 140).addBox(-2F, 31F, -2F, 4F, 5F, 4F)
                .texOffs(240, 100).addBox(-2F, -13F, -2F, 4F, 8F, 4F)
                .texOffs(226, 140).addBox(-0.5F, -39F, -1.5F, 4F, 5F, 3F, new CubeDeformation(-0.08F))
                .texOffs(154, 152).addBox(2.5F, -41F, -1.5F, 10F, 4F, 3F)
                .texOffs(234, 123).addBox(11.5F, -39F, -1.5F, 4F, 9F, 3F, new CubeDeformation(-0.09F))
                .texOffs(180, 152).addBox(11F, -32F, -2F, 5F, 3F, 4F),
                PartPose.offset(0F, 0F, 0F));

        crook.addOrReplaceChild("clapper", CubeListBuilder.create()
                .texOffs(250, 0).addBox(-0.5F, 0F, -0.5F, 1F, 10F, 1F)
                .texOffs(36, 140).addBox(-2F, 9F, -2F, 4F, 8F, 4F)
                .texOffs(198, 152).addBox(-2.5F, 14F, -2.5F, 5F, 2F, 5F),
                PartPose.offset(13.5F, -29F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
