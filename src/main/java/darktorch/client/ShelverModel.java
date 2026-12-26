package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ShelverModel extends EntityModel<LivingEntityRenderState> {
    public ShelverModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(140, 48).addBox(-10F, -5F, -6F, 20F, 6F, 12F)
                .texOffs(0, 28).addBox(-13F, -8F, -8F, 26F, 4F, 16F)
                .texOffs(168, 28).addBox(-11F, -24.89F, 5.16F, 22F, 17F, 2F)
                .texOffs(84, 28).addBox(-13F, -28F, -8F, 26F, 4F, 16F)
                .texOffs(0, 85).addBox(-12F, -17F, -7.89F, 24F, 2F, 15F),
                PartPose.offset(0F, 11F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-12F, -12F, -7F, 24F, 12F, 14F)
                .texOffs(144, 162).addBox(-10F, -13F, -6.1F, 20F, 2F, 12F)
                .texOffs(52, 205).addBox(-11F, -10.1F, -8F, 22F, 9F, 2F)
                .texOffs(0, 217).addBox(-8F, -2.9F, -8.3F, 16F, 4F, 3F),
                PartPose.offset(0F, -27F, 0F));
        PartDefinition letter = head.addOrReplaceChild("letter", CubeListBuilder.create()
                .texOffs(196, 205).addBox(-3F, -3.5F, -1F, 6F, 7F, 1F),
                PartPose.offset(7F, -6.5F, -8F));
        PartDefinition word = head.addOrReplaceChild("word", CubeListBuilder.create()
                .texOffs(210, 205).addBox(-3F, -3.5F, -1F, 6F, 7F, 1F)
                .texOffs(224, 205).addBox(-10F, -3.5F, -1F, 6F, 7F, 1F),
                PartPose.offset(0F, -6.5F, -8F));
        PartDefinition postRight = body.addOrReplaceChild("postRight", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2F, -16F, -7F, 4F, 16F, 12F)
                .texOffs(202, 85).addBox(-2.5F, -14F, -7.5F, 5F, 12F, 3F),
                PartPose.offset(-9.9F, -7.96F, 0.08F));
        PartDefinition crestRight = head.addOrReplaceChild("crestRight", CubeListBuilder.create()
                .texOffs(200, 191).addBox(-2F, -4F, -4F, 4F, 5F, 8F),
                PartPose.offsetAndRotation(-9F, -11F, 1F, 0F, 0F, -0.19F));
        PartDefinition legRight = body.addOrReplaceChild("legRight", CubeListBuilder.create()
                .texOffs(204, 48).addBox(-4F, -1F, -4F, 8F, 10F, 8F)
                .texOffs(0, 48).addBox(-5F, 2F, -6.15F, 10F, 8F, 11F)
                .texOffs(0, 67).addBox(-5.15F, 9F, -8.12F, 10F, 4F, 14F),
                PartPose.offset(-6.12F, 0F, 0F));
        PartDefinition armRight = body.addOrReplaceChild("armRight", CubeListBuilder.create()
                .texOffs(140, 0).addBox(-5F, -4F, -6.07F, 10F, 11F, 12F)
                .texOffs(42, 48).addBox(-3F, 5F, -4F, 6F, 11F, 8F)
                .texOffs(218, 85).addBox(-4F, 11F, -5F, 8F, 5F, 10F),
                PartPose.offset(-17.23F, -25F, 0.12F));
        PartDefinition wristRight = armRight.addOrReplaceChild("wristRight", CubeListBuilder.create()
                .texOffs(0, 102).addBox(-3F, 0F, -3F, 6F, 9F, 6F)
                .texOffs(48, 67).addBox(-4.09F, 4F, -4F, 8F, 10F, 8F)
                .texOffs(78, 85).addBox(-4.5F, 13F, -5.06F, 9F, 6F, 10F)
                .texOffs(100, 205).addBox(-3.5F, 14F, -5.5F, 9F, 6F, 4F)
                .texOffs(126, 205).addBox(0F, 11F, -2F, 6F, 5F, 5F),
                PartPose.offset(0F, 14F, 0F));
        PartDefinition budRight = body.addOrReplaceChild("budRight", CubeListBuilder.create()
                .texOffs(0, 205).addBox(-3F, -5F, -4.21F, 6F, 5F, 7F)
                .texOffs(38, 217).addBox(-2F, -6F, -3F, 4F, 2F, 4F)
                .texOffs(70, 217).addBox(-2F, -5.1F, -5F, 4F, 4F, 1F),
                PartPose.offsetAndRotation(-3.55F, -8F, 0F, 0F, -0.12F, -0.04F));
        PartDefinition postLeft = body.addOrReplaceChild("postLeft", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-2F, -16F, -7F, 4F, 16F, 12F)
                .texOffs(24, 102).addBox(-2.5F, -14F, -7.5F, 5F, 12F, 3F),
                PartPose.offset(9.9F, -7.96F, 0.08F));
        PartDefinition crestLeft = head.addOrReplaceChild("crestLeft", CubeListBuilder.create()
                .texOffs(224, 191).addBox(-2F, -4F, -4F, 4F, 5F, 8F),
                PartPose.offsetAndRotation(9F, -11F, 1F, 0F, 0F, 0.19F));
        PartDefinition legLeft = body.addOrReplaceChild("legLeft", CubeListBuilder.create()
                .texOffs(80, 67).addBox(-4F, -1F, -4F, 8F, 10F, 8F)
                .texOffs(70, 48).addBox(-5F, 2F, -6.15F, 10F, 8F, 11F)
                .texOffs(112, 67).addBox(-5.15F, 9F, -8.12F, 10F, 4F, 14F),
                PartPose.offset(6.12F, 0F, 0F));
        PartDefinition armLeft = body.addOrReplaceChild("armLeft", CubeListBuilder.create()
                .texOffs(184, 0).addBox(-5F, -4F, -6.07F, 10F, 11F, 12F)
                .texOffs(112, 48).addBox(-3F, 5F, -4F, 6F, 11F, 8F)
                .texOffs(40, 102).addBox(-4F, 11F, -5F, 8F, 5F, 10F),
                PartPose.offset(17.23F, -25F, 0.12F));
        PartDefinition wristLeft = armLeft.addOrReplaceChild("wristLeft", CubeListBuilder.create()
                .texOffs(76, 102).addBox(-3F, 0F, -3F, 6F, 9F, 6F)
                .texOffs(160, 67).addBox(-4.09F, 4F, -4F, 8F, 10F, 8F)
                .texOffs(116, 85).addBox(-4.5F, 13F, -5.06F, 9F, 6F, 10F)
                .texOffs(148, 205).addBox(-5.5F, 14F, -5.5F, 9F, 6F, 4F)
                .texOffs(174, 205).addBox(-6F, 11F, -2F, 6F, 5F, 5F),
                PartPose.offset(0F, 14F, 0F));
        PartDefinition budLeft = body.addOrReplaceChild("budLeft", CubeListBuilder.create()
                .texOffs(26, 205).addBox(-3F, -5F, -4.21F, 6F, 5F, 7F)
                .texOffs(54, 217).addBox(-2F, -6F, -3F, 4F, 2F, 4F)
                .texOffs(80, 217).addBox(-2F, -5.1F, -5F, 4F, 4F, 1F),
                PartPose.offsetAndRotation(3.55F, -8F, 0F, 0F, 0.12F, 0.04F));
        PartDefinition spine0 = body.addOrReplaceChild("spine0", CubeListBuilder.create()
                .texOffs(100, 102).addBox(-1.5F, -6F, -5.4F, 3F, 6F, 9F),
                PartPose.offset(-6F, -17.06F, -1F));
        PartDefinition spine1 = body.addOrReplaceChild("spine1", CubeListBuilder.create()
                .texOffs(154, 85).addBox(-1.5F, -7F, -4.4F, 3F, 7F, 9F),
                PartPose.offset(-2.92F, -17.06F, -1F));
        PartDefinition spine2 = body.addOrReplaceChild("spine2", CubeListBuilder.create()
                .texOffs(124, 102).addBox(-1.5F, -6F, -3.4F, 3F, 6F, 9F),
                PartPose.offset(0.16F, -17.06F, -1F));
        PartDefinition spine3 = body.addOrReplaceChild("spine3", CubeListBuilder.create()
                .texOffs(178, 85).addBox(-1.5F, -7F, -5.4F, 3F, 7F, 9F),
                PartPose.offset(3.24F, -17.06F, -1F));
        PartDefinition spine4 = body.addOrReplaceChild("spine4", CubeListBuilder.create()
                .texOffs(148, 102).addBox(-1.5F, -6F, -4.4F, 3F, 6F, 9F),
                PartPose.offset(6.32F, -17.06F, -1F));
        PartDefinition stack = body.addOrReplaceChild("stack", CubeListBuilder.create(),
                PartPose.offset(0F, -17F, -20F));
        PartDefinition volume0 = stack.addOrReplaceChild("volume0", CubeListBuilder.create()
                .texOffs(172, 102).addBox(-13F, -1F, -7F, 26F, 1F, 14F)
                .texOffs(0, 177).addBox(-12F, -3F, -6F, 24F, 2F, 12F)
                .texOffs(0, 117).addBox(-13F, -4F, -7F, 26F, 1F, 14F)
                .texOffs(90, 217).addBox(-13F, -3F, -7.06F, 26F, 2F, 1F),
                PartPose.offsetAndRotation(-0.7F, 0F, 0F, 0F, -0.065F, 0F));
        PartDefinition volume1 = stack.addOrReplaceChild("volume1", CubeListBuilder.create()
                .texOffs(80, 117).addBox(-12F, -1F, -7F, 24F, 1F, 14F)
                .texOffs(72, 177).addBox(-11F, -3F, -6F, 22F, 2F, 12F)
                .texOffs(156, 117).addBox(-12F, -4F, -7F, 24F, 1F, 14F)
                .texOffs(144, 217).addBox(-12F, -3F, -7.06F, 24F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -4.02F, 0F, 0F, 0F, 0F));
        PartDefinition volume2 = stack.addOrReplaceChild("volume2", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-13F, -1F, -7F, 26F, 1F, 14F)
                .texOffs(140, 177).addBox(-12F, -3F, -6F, 24F, 2F, 12F)
                .texOffs(80, 132).addBox(-13F, -4F, -7F, 26F, 1F, 14F)
                .texOffs(194, 217).addBox(-13F, -3F, -7.06F, 26F, 2F, 1F),
                PartPose.offsetAndRotation(0.7F, -8.04F, 0F, 0F, 0.065F, 0F));
        PartDefinition volume3 = stack.addOrReplaceChild("volume3", CubeListBuilder.create()
                .texOffs(160, 132).addBox(-11.5F, -1F, -7F, 23F, 1F, 14F)
                .texOffs(0, 191).addBox(-10.5F, -3F, -6F, 21F, 2F, 12F)
                .texOffs(0, 147).addBox(-11.5F, -4F, -7F, 23F, 1F, 14F)
                .texOffs(0, 224).addBox(-11.5F, -3F, -7.06F, 23F, 2F, 1F),
                PartPose.offsetAndRotation(-0.7F, -12.06F, 0F, 0F, -0.065F, 0F));
        PartDefinition volume4 = stack.addOrReplaceChild("volume4", CubeListBuilder.create()
                .texOffs(74, 147).addBox(-12.5F, -1F, -7F, 25F, 1F, 14F)
                .texOffs(66, 191).addBox(-11.5F, -3F, -6F, 23F, 2F, 12F)
                .texOffs(152, 147).addBox(-12.5F, -4F, -7F, 25F, 1F, 14F)
                .texOffs(48, 224).addBox(-12.5F, -3F, -7.06F, 25F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -16.08F, 0F, 0F, 0F, 0F));
        PartDefinition volume5 = stack.addOrReplaceChild("volume5", CubeListBuilder.create()
                .texOffs(0, 162).addBox(-11F, -1F, -7F, 22F, 1F, 14F)
                .texOffs(136, 191).addBox(-10F, -3F, -6F, 20F, 2F, 12F)
                .texOffs(72, 162).addBox(-11F, -4F, -7F, 22F, 1F, 14F)
                .texOffs(100, 224).addBox(-11F, -3F, -7.06F, 22F, 2F, 1F),
                PartPose.offsetAndRotation(0.7F, -20.1F, 0F, 0F, 0.065F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
