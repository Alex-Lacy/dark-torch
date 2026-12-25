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

public class DisputerYoungerModel extends EntityModel<LivingEntityRenderState> {
    public DisputerYoungerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -2F, -2.5F, 8F, 4F, 5F, new CubeDeformation(-0.08F)), // cloth
                PartPose.offset(0F, 3F, 0F));

        PartDefinition body = hips.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-4F, -12F, -2.5F, 8F, 11F, 5F) // robe
                .texOffs(52, 0).addBox(-5F, -14F, -3F, 10F, 6F, 6F) // stone
                .texOffs(84, 0).addBox(-3.5F, -15F, -3.5F, 7F, 2F, 7F) // gold
                .texOffs(112, 0).addBox(-2F, -17F, -2F, 4F, 3F, 4F, new CubeDeformation(0.035F)) // stone
                .texOffs(128, 0).addBox(-4.5F, -3F, -3F, 9F, 2F, 6F, new CubeDeformation(0.03F)) // gold
                .texOffs(158, 0).addBox(-2.5F, -13F, -4F, 5F, 5F, 1F) // sun
                .texOffs(170, 0).addBox(-0.5F, -11F, -4.8F, 1F, 7F, 1F) // gold
                .texOffs(174, 0).addBox(-1.5F, -3F, -4F, 3F, 3F, 1F), // sun
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.07F, -0.157F, 0.035F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(182, 0).addBox(-4F, -9F, -3.5F, 8F, 9F, 7F, new CubeDeformation(0.04F)) // face
                .texOffs(212, 0).addBox(-0.5F, -4F, -4.4F, 1F, 2F, 1F) // stone
                .texOffs(216, 0).addBox(-4.5F, -8F, 1.5F, 9F, 9F, 3F), // locks
                PartPose.offsetAndRotation(0F, -15F, 0F, -0.017F, 0.209F, -0.087F));

        PartDefinition crown = head.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-5.5F, -2F, -4.5F, 11F, 3F, 1F) // diadem
                .texOffs(24, 16).addBox(-5.5F, -2F, 3.6F, 11F, 3F, 1F) // diadem
                .texOffs(48, 16).addBox(-1.5F, -6F, -4.5F, 3F, 4F, 1F, new CubeDeformation(0.03F)) // gold
                .texOffs(56, 16).addBox(-0.5F, -8F, -4.5F, 1F, 3F, 1F, new CubeDeformation(0.06F)) // gold
                .texOffs(60, 16).addBox(-1.5F, -5F, 3.5F, 3F, 3F, 1F, new CubeDeformation(0.03F)), // gold
                PartPose.offsetAndRotation(0F, -7F, 0F, 0.052F, 0F, -0.105F));

        PartDefinition gem = crown.addOrReplaceChild("gem", CubeListBuilder.create()
                .texOffs(68, 16).addBox(-1F, -3F, -5.5F, 2F, 3F, 1F), // ruby
                PartPose.offset(0F, 0F, 0F));

        PartDefinition rightArc = crown.addOrReplaceChild("rightArc", CubeListBuilder.create()
                .texOffs(74, 16).addBox(-0.5F, -1F, -3.5F, 1F, 3F, 7F, new CubeDeformation(0.01F)) // gold
                .texOffs(90, 16).addBox(-0.5F, -5F, -1.5F, 1F, 5F, 3F, new CubeDeformation(0.04F)) // gold
                .texOffs(98, 16).addBox(-0.5F, -7F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.08F)) // gold
                .texOffs(102, 16).addBox(-0.5F, -4F, -3.5F, 1F, 4F, 1F, new CubeDeformation(0.02F)) // gold
                .texOffs(106, 16).addBox(-0.5F, -4F, 2.5F, 1F, 4F, 1F, new CubeDeformation(0.02F)), // gold
                PartPose.offsetAndRotation(-5F, -1F, 0F, 0F, 0F, -0.14F));

        PartDefinition rightCurl = head.addOrReplaceChild("rightCurl", CubeListBuilder.create()
                .texOffs(110, 16).addBox(-1F, 0F, -1.5F, 2F, 6F, 3F) // locks
                .texOffs(120, 16).addBox(-0.5F, 3F, -2.1F, 1F, 3F, 1F), // gold
                PartPose.offset(-3.6F, -5F, 1F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(124, 16).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F) // stone
                .texOffs(136, 16).addBox(-2F, -2F, -2.5F, 4F, 4F, 5F) // cloth
                .texOffs(154, 16).addBox(-2.5F, 1F, -3F, 5F, 1F, 6F, new CubeDeformation(0.04F)) // gold
                .texOffs(176, 16).addBox(-2.5F, -3F, -3F, 5F, 2F, 6F) // stone
                .texOffs(198, 16).addBox(-1.5F, -3.6F, -2F, 3F, 1F, 4F), // gold
                PartPose.offsetAndRotation(-6F, -12F, 0F, 0.15F, -0.058F, 0.737F));

        PartDefinition rightElbow = right_arm.addOrReplaceChild("rightElbow", CubeListBuilder.create()
                .texOffs(212, 16).addBox(-1.5F, -1F, -1.5F, 3F, 8F, 3F) // stone
                .texOffs(224, 16).addBox(-2F, 4F, -2F, 4F, 2F, 4F) // gold
                .texOffs(240, 16).addBox(-1.5F, 6.5F, -2F, 3F, 4F, 4F, new CubeDeformation(0.06F)), // hand
                PartPose.offsetAndRotation(0F, 8F, 0F, -1.618F, 0.152F, 0F));

        PartDefinition rightLeg = hips.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-2F, 0F, -2F, 4F, 10F, 4F) // robe
                .texOffs(16, 28).addBox(-2.3F, -0.5F, -2.5F, 4F, 8F, 5F), // trim
                PartPose.offsetAndRotation(-2.25F, 0F, 0F, -0.084F, 0F, 0.07F));

        PartDefinition rightKnee = rightLeg.addOrReplaceChild("rightKnee", CubeListBuilder.create()
                .texOffs(34, 28).addBox(-1.5F, -1F, -1.5F, 3F, 11F, 3F) // stone
                .texOffs(46, 28).addBox(-2F, -1F, -2F, 4F, 2F, 4F, new CubeDeformation(0.05F)) // gold
                .texOffs(62, 28).addBox(-2F, 7F, -2F, 4F, 1F, 4F), // gold
                PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));

        PartDefinition rightFoot = rightKnee.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(78, 28).addBox(-2F, -1F, -4F, 4F, 3F, 6F), // shoe
                PartPose.offsetAndRotation(0F, 9F, 0F, 0.084F, 0F, -0.07F));

        PartDefinition rightTail = body.addOrReplaceChild("rightTail", CubeListBuilder.create()
                .texOffs(98, 28).addBox(-2F, 0F, -0.5F, 4F, 14F, 1F) // trim
                .texOffs(108, 28).addBox(-1.5F, 1F, 0.1F, 3F, 3F, 1F), // sun
                PartPose.offsetAndRotation(-2.1F, -12F, 3.5F, 0.21F, 0F, 0.157F));

        PartDefinition rightHem = rightTail.addOrReplaceChild("rightHem", CubeListBuilder.create()
                .texOffs(116, 28).addBox(-2F, 0F, -0.5F, 4F, 13F, 1F) // trim
                .texOffs(126, 28).addBox(-1F, 13F, -0.5F, 2F, 2F, 1F, new CubeDeformation(0.03F)), // gold
                PartPose.offsetAndRotation(0F, 14F, 0F, -0.102F, 0F, -0.052F));

        PartDefinition leftArc = crown.addOrReplaceChild("leftArc", CubeListBuilder.create()
                .texOffs(132, 28).addBox(-0.5F, -1F, -3.5F, 1F, 3F, 7F, new CubeDeformation(0.01F)) // gold
                .texOffs(148, 28).addBox(-0.5F, -5F, -1.5F, 1F, 5F, 3F, new CubeDeformation(0.04F)) // gold
                .texOffs(156, 28).addBox(-0.5F, -7F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.08F)) // gold
                .texOffs(160, 28).addBox(-0.5F, -4F, -3.5F, 1F, 4F, 1F, new CubeDeformation(0.02F)) // gold
                .texOffs(164, 28).addBox(-0.5F, -4F, 2.5F, 1F, 4F, 1F, new CubeDeformation(0.02F)), // gold
                PartPose.offsetAndRotation(5F, -1F, 0F, 0F, 0F, 0.14F));

        PartDefinition leftCurl = head.addOrReplaceChild("leftCurl", CubeListBuilder.create()
                .texOffs(168, 28).addBox(-1F, 0F, -1.5F, 2F, 6F, 3F) // locks
                .texOffs(178, 28).addBox(-0.5F, 3F, -2.1F, 1F, 3F, 1F), // gold
                PartPose.offset(3.6F, -5F, 1F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(182, 28).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F) // stone
                .texOffs(194, 28).addBox(-2F, -2F, -2.5F, 4F, 4F, 5F) // cloth
                .texOffs(212, 28).addBox(-2.5F, 1F, -3F, 5F, 1F, 6F, new CubeDeformation(0.04F)) // gold
                .texOffs(234, 28).addBox(-2.5F, -3F, -3F, 5F, 2F, 6F) // stone
                .texOffs(0, 43).addBox(-1.5F, -3.6F, -2F, 3F, 1F, 4F), // gold
                PartPose.offsetAndRotation(6F, -12F, 0F, -0.393F, -0.031F, -0.154F));

        PartDefinition leftElbow = left_arm.addOrReplaceChild("leftElbow", CubeListBuilder.create()
                .texOffs(14, 43).addBox(-1.5F, -1F, -1.5F, 3F, 8F, 3F) // stone
                .texOffs(26, 43).addBox(-2F, 4F, -2F, 4F, 2F, 4F) // gold
                .texOffs(42, 43).addBox(-1.5F, 6.5F, -2F, 3F, 4F, 4F, new CubeDeformation(0.06F)), // hand
                PartPose.offsetAndRotation(0F, 8F, 0F, -1.297F, 0.423F, 0F));

        PartDefinition leftLeg = hips.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(56, 43).addBox(-2F, 0F, -2F, 4F, 10F, 4F) // robe
                .texOffs(72, 43).addBox(-1.7F, -0.5F, -2.5F, 4F, 8F, 5F), // trim
                PartPose.offsetAndRotation(2.25F, 0F, 0F, 0.084F, 0F, -0.07F));

        PartDefinition leftKnee = leftLeg.addOrReplaceChild("leftKnee", CubeListBuilder.create()
                .texOffs(90, 43).addBox(-1.5F, -1F, -1.5F, 3F, 11F, 3F) // stone
                .texOffs(102, 43).addBox(-2F, -1F, -2F, 4F, 2F, 4F, new CubeDeformation(0.05F)) // gold
                .texOffs(118, 43).addBox(-2F, 7F, -2F, 4F, 1F, 4F), // gold
                PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));

        PartDefinition leftFoot = leftKnee.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(134, 43).addBox(-2F, -1F, -4F, 4F, 3F, 6F), // shoe
                PartPose.offsetAndRotation(0F, 9F, 0F, -0.084F, 0F, 0.07F));

        PartDefinition leftTail = body.addOrReplaceChild("leftTail", CubeListBuilder.create()
                .texOffs(154, 43).addBox(-2F, 0F, -0.5F, 4F, 14F, 1F) // trim
                .texOffs(164, 43).addBox(-1.5F, 1F, 0.1F, 3F, 3F, 1F), // sun
                PartPose.offsetAndRotation(2.1F, -12F, 3.5F, 0.153F, 0F, -0.157F));

        PartDefinition leftHem = leftTail.addOrReplaceChild("leftHem", CubeListBuilder.create()
                .texOffs(172, 43).addBox(-2F, 0F, -0.5F, 4F, 13F, 1F) // trim
                .texOffs(182, 43).addBox(-1F, 13F, -0.5F, 2F, 2F, 1F, new CubeDeformation(0.03F)), // gold
                PartPose.offsetAndRotation(0F, 14F, 0F, 0.002F, 0F, 0.052F));

        PartDefinition staff = root.addOrReplaceChild("staff", CubeListBuilder.create()
                .texOffs(188, 43).addBox(-0.5F, -16F, -0.5F, 1F, 27F, 1F) // shaft
                .texOffs(192, 43).addBox(-1F, 10F, -1F, 2F, 2F, 2F) // gold
                .texOffs(200, 43).addBox(-1.5F, -15F, -1.5F, 3F, 2F, 3F) // gold
                .texOffs(212, 43).addBox(-1.5F, -21F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.02F)) // light
                .texOffs(224, 43).addBox(-0.5F, -23F, -0.5F, 1F, 9F, 1F, new CubeDeformation(0.04F)), // light
                PartPose.offsetAndRotation(-11F, -3F, -9F, 0.14F, 0F, -0.122F));

        PartDefinition westRay = staff.addOrReplaceChild("westRay", CubeListBuilder.create()
                .texOffs(228, 43).addBox(-0.5F, -7F, -1F, 1F, 7F, 2F) // gold
                .texOffs(234, 43).addBox(-1.1F, -9F, -0.5F, 1F, 4F, 1F), // gold
                PartPose.offsetAndRotation(-2F, -14F, 0F, 0F, 0F, -0.192F));

        PartDefinition eastRay = staff.addOrReplaceChild("eastRay", CubeListBuilder.create()
                .texOffs(238, 43).addBox(-0.5F, -7F, -1F, 1F, 7F, 2F) // gold
                .texOffs(244, 43).addBox(0.1F, -9F, -0.5F, 1F, 4F, 1F), // gold
                PartPose.offsetAndRotation(2F, -14F, 0F, 0F, 0F, 0.192F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
