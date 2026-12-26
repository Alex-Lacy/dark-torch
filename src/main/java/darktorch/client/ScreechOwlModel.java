package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ScreechOwlModel extends EntityModel<LivingEntityRenderState> {
    public ScreechOwlModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -6F, -3.5F, 8F, 12F, 8F)
                .texOffs(32, 0).addBox(-3.04F, -4F, 3F, 6F, 9F, 3F),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-3F, 0F, -1F, 6F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 2F, 4F, 0.94F, 0F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(66, 0).addBox(-5.5F, -8F, -4F, 11F, 8F, 9F)
                .texOffs(106, 0).addBox(-3F, -6.08F, -4.7F, 6F, 6F, 1F)
                .texOffs(120, 0).addBox(-1F, -4F, -6F, 2F, 3F, 2F),
                PartPose.offset(0F, -5F, -0.62F));
        PartDefinition chin = head.addOrReplaceChild("chin", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-0.96F, -0.6F, -1.6F, 2F, 1F, 2F),
                PartPose.offset(0F, -1F, -4F));
        PartDefinition rightDisc = head.addOrReplaceChild("rightDisc", CubeListBuilder.create()
                .texOffs(8, 20).addBox(-2.5F, -3F, -0.55F, 5F, 6F, 2F)
                .texOffs(22, 20).addBox(-1.5F, -2F, -0.9F, 3F, 3F, 1F)
                .texOffs(30, 20).addBox(-3F, -3.35F, -1F, 6F, 1F, 2F),
                PartPose.offsetAndRotation(-2.8F, -4F, -4.64F, 0F, 0F, 0.15F));
        PartDefinition rightPlume = head.addOrReplaceChild("rightPlume", CubeListBuilder.create()
                .texOffs(46, 20).addBox(-1F, -2F, -2F, 2F, 3F, 4F),
                PartPose.offsetAndRotation(-4F, -7F, 0F, 0F, 0F, -0.45F));
        PartDefinition rightWing = body.addOrReplaceChild("rightWing", CubeListBuilder.create()
                .texOffs(58, 20).addBox(-1.5F, 0F, -3.5F, 3F, 9F, 8F),
                PartPose.offsetAndRotation(-4.6F, -4F, 0.8F, 0.23F, 0F, 0F));
        PartDefinition rightTips = rightWing.addOrReplaceChild("rightTips", CubeListBuilder.create()
                .texOffs(80, 20).addBox(-1F, 0F, -2F, 2F, 6F, 6F)
                .texOffs(96, 20).addBox(-0.8F, 1F, 1.2F, 2F, 6F, 4F),
                PartPose.offsetAndRotation(0F, 7.3F, 0F, 0.34F, 0F, 0F));
        PartDefinition rightHand = body.addOrReplaceChild("rightHand", CubeListBuilder.create()
                .texOffs(108, 20).addBox(-1.5F, -1F, -1.5F, 3F, 3F, 3F)
                .texOffs(0, 37).addBox(-1.49F, 1.9F, -2F, 3F, 2F, 3F),
                PartPose.offset(-2.1F, 4F, -1F));
        PartDefinition rightFinger0 = rightHand.addOrReplaceChild("rightFinger0", CubeListBuilder.create()
                .texOffs(12, 37).addBox(-0.49F, 0F, -0.5F, 1F, 3F, 1F)
                .texOffs(16, 37).addBox(-0.495F, 2.55F, -0.36F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-1.04F, 3.3F, -1.75F, -1.32F, 0F, 0F));
        PartDefinition rightFinger1 = rightHand.addOrReplaceChild("rightFinger1", CubeListBuilder.create()
                .texOffs(20, 37).addBox(-0.49F, 0F, -0.5F, 1F, 4F, 1F)
                .texOffs(24, 37).addBox(-0.495F, 3.55F, -0.36F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 3.3F, -1.75F, -1.32F, 0F, 0F));
        PartDefinition rightFinger2 = rightHand.addOrReplaceChild("rightFinger2", CubeListBuilder.create()
                .texOffs(28, 37).addBox(-0.49F, 0F, -0.5F, 1F, 3F, 1F)
                .texOffs(32, 37).addBox(-0.495F, 2.55F, -0.36F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1.04F, 3.3F, -1.75F, -1.32F, 0F, 0F));
        PartDefinition rightThumb = rightHand.addOrReplaceChild("rightThumb", CubeListBuilder.create()
                .texOffs(36, 37).addBox(-0.51F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 3F, 0.8F, 0.82F, 0F, 0F));
        PartDefinition leftDisc = head.addOrReplaceChild("leftDisc", CubeListBuilder.create()
                .texOffs(40, 37).addBox(-2.5F, -3F, -0.55F, 5F, 6F, 2F)
                .texOffs(54, 37).addBox(-1.5F, -2F, -0.9F, 3F, 3F, 1F)
                .texOffs(62, 37).addBox(-3F, -3.35F, -1F, 6F, 1F, 2F),
                PartPose.offsetAndRotation(2.8F, -4F, -4.56F, 0F, 0F, -0.15F));
        PartDefinition leftPlume = head.addOrReplaceChild("leftPlume", CubeListBuilder.create()
                .texOffs(78, 37).addBox(-1F, -2F, -2F, 2F, 3F, 4F),
                PartPose.offsetAndRotation(4F, -7F, 0F, 0F, 0F, 0.45F));
        PartDefinition leftWing = body.addOrReplaceChild("leftWing", CubeListBuilder.create()
                .texOffs(90, 37).addBox(-1.5F, 0F, -3.5F, 3F, 9F, 8F),
                PartPose.offsetAndRotation(4.6F, -4F, 0.8F, 0.23F, 0F, 0F));
        PartDefinition leftTips = leftWing.addOrReplaceChild("leftTips", CubeListBuilder.create()
                .texOffs(112, 37).addBox(-1F, 0F, -2F, 2F, 6F, 6F)
                .texOffs(0, 54).addBox(-0.8F, 1F, 1.2F, 2F, 6F, 4F),
                PartPose.offsetAndRotation(0F, 7.3F, 0F, 0.34F, 0F, 0F));
        PartDefinition leftHand = body.addOrReplaceChild("leftHand", CubeListBuilder.create()
                .texOffs(12, 54).addBox(-1.5F, -1F, -1.5F, 3F, 3F, 3F)
                .texOffs(24, 54).addBox(-1.49F, 1.9F, -2F, 3F, 2F, 3F),
                PartPose.offset(2.1F, 4F, -1F));
        PartDefinition leftFinger0 = leftHand.addOrReplaceChild("leftFinger0", CubeListBuilder.create()
                .texOffs(36, 54).addBox(-0.49F, 0F, -0.5F, 1F, 3F, 1F)
                .texOffs(40, 54).addBox(-0.495F, 2.55F, -0.36F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-1.04F, 3.3F, -1.75F, -1.32F, 0F, 0F));
        PartDefinition leftFinger1 = leftHand.addOrReplaceChild("leftFinger1", CubeListBuilder.create()
                .texOffs(44, 54).addBox(-0.49F, 0F, -0.5F, 1F, 4F, 1F)
                .texOffs(48, 54).addBox(-0.495F, 3.55F, -0.36F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 3.3F, -1.75F, -1.32F, 0F, 0F));
        PartDefinition leftFinger2 = leftHand.addOrReplaceChild("leftFinger2", CubeListBuilder.create()
                .texOffs(52, 54).addBox(-0.49F, 0F, -0.5F, 1F, 3F, 1F)
                .texOffs(56, 54).addBox(-0.495F, 2.55F, -0.36F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1.04F, 3.3F, -1.75F, -1.32F, 0F, 0F));
        PartDefinition leftThumb = leftHand.addOrReplaceChild("leftThumb", CubeListBuilder.create()
                .texOffs(60, 54).addBox(-0.51F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 3F, 0.8F, 0.82F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
