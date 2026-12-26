package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AtalantaModel extends EntityModel<LivingEntityRenderState> {
    public AtalantaModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -2F, -2.5F, 7F, 4F, 5F),
                PartPose.offset(0F, 4F, 0F));

        PartDefinition chest = body.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-3F, -6F, -2F, 6F, 6F, 4F)
                .texOffs(44, 0).addBox(-4F, -9F, -2.5F, 8F, 5F, 5F)
                .texOffs(70, 0).addBox(-3.47F, -2.7F, -2.55F, 7F, 2F, 5F)
                .texOffs(94, 0).addBox(-1F, -2.65F, -3F, 2F, 2F, 1F)
                .texOffs(100, 0).addBox(-1.5F, -11F, -1.5F, 3F, 3F, 3F)
                .texOffs(0, 10).addBox(-4.5F, -9.6F, -3F, 9F, 2F, 6F)
                .texOffs(30, 10).addBox(-3.7F, -9.4F, -3.3F, 2F, 2F, 1F),
                PartPose.offset(0F, -1F, 0F));

        PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(36, 10).addBox(-3.5F, -6.5F, -4F, 7F, 6F, 7F)
                .texOffs(64, 10).addBox(-3.97F, -7.4F, -4.2F, 8F, 2F, 8F)
                .texOffs(96, 10).addBox(-3.6F, -5.65F, 2.3F, 7F, 5F, 2F)
                .texOffs(114, 10).addBox(-4F, -5.6F, -3.01F, 1F, 4F, 6F)
                .texOffs(0, 23).addBox(3.01F, -5.6F, -3.02F, 1F, 3F, 6F)
                .texOffs(14, 23).addBox(-4.1F, -6.15F, -4.4F, 8F, 1F, 8F)
                .texOffs(46, 23).addBox(-1.5F, -8F, 1F, 3F, 2F, 3F)
                .texOffs(58, 23).addBox(-2F, -10F, 0F, 4F, 3F, 5F)
                .texOffs(76, 23).addBox(-2.1F, -9F, 0.1F, 4F, 1F, 5F)
                .texOffs(94, 23).addBox(-3.6F, -5.7F, -4.3F, 1F, 4F, 1F)
                .texOffs(98, 23).addBox(2.6F, -5.7F, -4.35F, 1F, 2F, 1F),
                PartPose.offset(0F, -10F, 0F));

        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(102, 23).addBox(-2.5F, 0F, -3.05F, 5F, 1F, 4F)
                .texOffs(120, 23).addBox(-1.5F, -0.88F, -3.02F, 3F, 1F, 1F),
                PartPose.offset(0F, -1.1F, -1F));

        PartDefinition ties = head.addOrReplaceChild("ties", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-0.9F, -0.5F, 0F, 2F, 1F, 5F)
                .texOffs(14, 32).addBox(-0.6F, 0.1F, 0.1F, 1F, 1F, 7F),
                PartPose.offset(0F, -7F, 4F));

        PartDefinition sash = body.addOrReplaceChild("sash", CubeListBuilder.create()
                .texOffs(30, 32).addBox(-2F, 0F, 0F, 3F, 7F, 1F)
                .texOffs(38, 32).addBox(1.1F, 0.1F, 0F, 2F, 5F, 1F),
                PartPose.offset(-1F, -2F, 2.6F));

        PartDefinition rightThigh = body.addOrReplaceChild("rightThigh", CubeListBuilder.create()
                .texOffs(44, 32).addBox(-1.51F, 0F, -1.51F, 3F, 10F, 3F)
                .texOffs(56, 32).addBox(-2F, -0.4F, -2F, 4F, 4F, 4F),
                PartPose.offset(-2.05F, 0F, 0F));

        PartDefinition rightShin = rightThigh.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(72, 32).addBox(-1.45F, 0F, -1.4F, 3F, 5F, 3F)
                .texOffs(84, 32).addBox(-1F, 4F, -1F, 2F, 5F, 2F)
                .texOffs(92, 32).addBox(-1.49F, 2F, -1.48F, 3F, 2F, 3F),
                PartPose.offset(0F, 9F, 0F));

        PartDefinition rightFoot = rightShin.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(104, 32).addBox(-1.5F, 0F, -3.5F, 3F, 2F, 5F),
                PartPose.offset(0F, 9F, 0F));

        PartDefinition rightArm = chest.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-1.48F, -0.5F, -1.48F, 3F, 7F, 3F)
                .texOffs(12, 45).addBox(-2F, -1F, -2F, 4F, 3F, 4F),
                PartPose.offsetAndRotation(-5.25F, -8.3F, 0F, 0.139626F, 0F, 0F));

        PartDefinition rightElbow = rightArm.addOrReplaceChild("rightElbow", CubeListBuilder.create()
                .texOffs(28, 45).addBox(-1F, 0F, -1F, 2F, 6F, 2F)
                .texOffs(36, 45).addBox(-1.49F, 3F, -1.49F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 6F, 0F, -1.570796F, 0F, 0F));

        PartDefinition rightHand = rightElbow.addOrReplaceChild("rightHand", CubeListBuilder.create()
                .texOffs(48, 45).addBox(-1.5F, -1.45F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 1.43117F, 0F, 0F));

        PartDefinition leftThigh = body.addOrReplaceChild("leftThigh", CubeListBuilder.create()
                .texOffs(60, 45).addBox(-1.51F, 0F, -1.51F, 3F, 10F, 3F)
                .texOffs(72, 45).addBox(-2F, -0.4F, -2F, 4F, 4F, 4F),
                PartPose.offset(2.05F, 0F, 0F));

        PartDefinition leftShin = leftThigh.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(88, 45).addBox(-1.45F, 0F, -1.4F, 3F, 5F, 3F)
                .texOffs(100, 45).addBox(-1F, 4F, -1F, 2F, 5F, 2F)
                .texOffs(108, 45).addBox(-1.49F, 2F, -1.48F, 3F, 2F, 3F),
                PartPose.offset(0F, 9F, 0F));

        PartDefinition leftFoot = leftShin.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(0, 58).addBox(-1.5F, 0F, -3.5F, 3F, 2F, 5F),
                PartPose.offset(0F, 9F, 0F));

        PartDefinition leftArm = chest.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(16, 58).addBox(-1.48F, -0.5F, -1.48F, 3F, 7F, 3F)
                .texOffs(28, 58).addBox(-2F, -1F, -2F, 4F, 3F, 4F),
                PartPose.offset(5.25F, -8.3F, 0F));

        PartDefinition leftElbow = leftArm.addOrReplaceChild("leftElbow", CubeListBuilder.create()
                .texOffs(44, 58).addBox(-1F, 0F, -1F, 2F, 6F, 2F)
                .texOffs(52, 58).addBox(-1.49F, 3F, -1.49F, 3F, 2F, 3F),
                PartPose.offset(0F, 6F, 0F));

        PartDefinition leftHand = leftElbow.addOrReplaceChild("leftHand", CubeListBuilder.create()
                .texOffs(64, 58).addBox(-1.5F, -1.45F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, 6F, 0F));

        PartDefinition spear = rightHand.addOrReplaceChild("spear", CubeListBuilder.create()
                .texOffs(76, 58).addBox(-0.49F, -14.2F, -0.495F, 1F, 36F, 1F)
                .texOffs(80, 58).addBox(-1F, 20.5F, -1F, 2F, 2F, 2F)
                .texOffs(88, 58).addBox(-0.98F, -4F, -0.99F, 2F, 8F, 2F)
                .texOffs(96, 58).addBox(-1F, -15.5F, -1F, 2F, 3F, 2F)
                .texOffs(104, 58).addBox(-2.5F, -15F, -0.47F, 5F, 1F, 1F)
                .texOffs(116, 58).addBox(-1.5F, -19F, -0.52F, 3F, 4F, 1F)
                .texOffs(124, 58).addBox(-0.5F, -21F, -0.53F, 1F, 2F, 1F)
                .texOffs(0, 95).addBox(-0.5F, -18F, -0.8F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition apple = leftHand.addOrReplaceChild("apple", CubeListBuilder.create()
                .texOffs(4, 95).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F)
                .texOffs(16, 95).addBox(-0.48F, -2.4F, -0.48F, 1F, 1F, 1F)
                .texOffs(20, 95).addBox(0.45F, -2.1F, -0.5F, 2F, 1F, 1F),
                PartPose.offset(0F, -2.4F, -0.7F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
