package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PottersHandGreatModel extends EntityModel<LivingEntityRenderState> {
    public PottersHandGreatModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition palm = root.addOrReplaceChild("palm",
                CubeListBuilder.create().texOffs(0, 0).addBox(-24F, -6F, -12F, 48F, 12F, 34F),
                PartPose.offset(0F, 2F, 0F));
        PartDefinition wrist = palm.addOrReplaceChild("wrist",
                CubeListBuilder.create().texOffs(164, 0).addBox(-17F, -6F, 0F, 34F, 12F, 12F),
                PartPose.offset(0F, 0F, 22F));
        wrist.addOrReplaceChild("tear0",
                CubeListBuilder.create().texOffs(164, 24).addBox(0F, 0F, 0F, 7F, 9F, 5F),
                PartPose.offset(-17F, -6F, 12F));
        wrist.addOrReplaceChild("tear1",
                CubeListBuilder.create().texOffs(188, 24).addBox(0F, 0F, 0F, 5F, 6F, 11F),
                PartPose.offset(-10F, -6F, 12F));
        wrist.addOrReplaceChild("tear2",
                CubeListBuilder.create().texOffs(220, 24).addBox(0F, 0F, 0F, 8F, 10F, 4F),
                PartPose.offset(-5F, -4F, 12F));
        wrist.addOrReplaceChild("tear3",
                CubeListBuilder.create().texOffs(220, 38).addBox(0F, 0F, 0F, 10F, 12F, 8F),
                PartPose.offset(3F, -6F, 12F));
        wrist.addOrReplaceChild("tear4",
                CubeListBuilder.create().texOffs(164, 38).addBox(0F, 0F, 0F, 4F, 8F, 3F),
                PartPose.offset(13F, -3F, 12F));
        wrist.addOrReplaceChild("tear5",
                CubeListBuilder.create().texOffs(178, 42).addBox(0F, 0F, 0F, 3F, 4F, 7F),
                PartPose.offset(-10F, 2F, 12F));

        PartDefinition little = palm.addOrReplaceChild("little",
                CubeListBuilder.create().texOffs(0, 46).addBox(-5F, -2F, -11F, 10F, 10F, 12F),
                PartPose.offset(-18F, -3F, -12F));
        PartDefinition littleFold = little.addOrReplaceChild("littleFold",
                CubeListBuilder.create().texOffs(44, 46).addBox(-4F, -1.5F, -8F, 8F, 8F, 9F),
                PartPose.offset(0F, 0.5F, -11F));
        littleFold.addOrReplaceChild("littleTip",
                CubeListBuilder.create().texOffs(78, 46).addBox(-3F, -1.25F, -7F, 6F, 6F, 8F),
                PartPose.offset(0F, 0.75F, -8F));

        PartDefinition ring = palm.addOrReplaceChild("ring",
                CubeListBuilder.create().texOffs(106, 46).addBox(-5F, -2F, -15F, 10F, 10F, 16F),
                PartPose.offset(-6F, -3F, -12F));
        PartDefinition ringFold = ring.addOrReplaceChild("ringFold",
                CubeListBuilder.create().texOffs(158, 54).addBox(-4F, -1.5F, -11F, 8F, 8F, 12F),
                PartPose.offset(0F, 0.5F, -15F));
        ringFold.addOrReplaceChild("ringTip",
                CubeListBuilder.create().texOffs(198, 58).addBox(-3F, -1.25F, -9F, 6F, 6F, 10F),
                PartPose.offset(0F, 0.75F, -11F));

        PartDefinition middle = palm.addOrReplaceChild("middle",
                CubeListBuilder.create().texOffs(44, 64).addBox(-5F, -2F, -16F, 10F, 10F, 17F),
                PartPose.offset(6F, -3F, -12F));
        PartDefinition middleFold = middle.addOrReplaceChild("middleFold",
                CubeListBuilder.create().texOffs(0, 68).addBox(-4F, -1.5F, -12F, 8F, 8F, 13F),
                PartPose.offset(0F, 0.5F, -16F));
        middleFold.addOrReplaceChild("middleTip",
                CubeListBuilder.create().texOffs(98, 72).addBox(-3F, -1.25F, -10F, 6F, 6F, 11F),
                PartPose.offset(0F, 0.75F, -12F));

        PartDefinition index = palm.addOrReplaceChild("index",
                CubeListBuilder.create().texOffs(132, 74).addBox(-5F, -2F, -14F, 10F, 10F, 15F),
                PartPose.offset(18F, -3F, -12F));
        PartDefinition indexFold = index.addOrReplaceChild("indexFold",
                CubeListBuilder.create().texOffs(182, 74).addBox(-4F, -1.5F, -11F, 8F, 8F, 12F),
                PartPose.offset(0F, 0.5F, -14F));
        indexFold.addOrReplaceChild("indexTip",
                CubeListBuilder.create().texOffs(222, 74).addBox(-3F, -1.25F, -9F, 6F, 6F, 10F),
                PartPose.offset(0F, 0.75F, -11F));

        PartDefinition thumb = palm.addOrReplaceChild("thumb",
                CubeListBuilder.create().texOffs(0, 92).addBox(-6F, -2F, -11F, 12F, 10F, 12F),
                PartPose.offsetAndRotation(24F, -3F, 9F, 0F, -1.5708F, 0F));
        PartDefinition thumbFold = thumb.addOrReplaceChild("thumbFold",
                CubeListBuilder.create().texOffs(48, 92).addBox(-5F, -1.5F, -9F, 10F, 8F, 10F),
                PartPose.offset(0F, 0.5F, -11F));
        thumbFold.addOrReplaceChild("thumbTip",
                CubeListBuilder.create().texOffs(88, 92).addBox(-4F, -1.25F, -9F, 8F, 6F, 10F),
                PartPose.offset(0F, 0.75F, -9F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
