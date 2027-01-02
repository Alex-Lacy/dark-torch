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

public class CentipedeTailModel extends EntityModel<LivingEntityRenderState> {
    public CentipedeTailModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition rump = root.addOrReplaceChild("rump", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-15.5F, -5F, -10F, 31F, 17F, 28F)
                .texOffs(0, 148).addBox(-12.5F, 10F, 1F, 25F, 7F, 21F),
                PartPose.offsetAndRotation(0F, 3F, -32F, 0F, 0F, 0F));
        PartDefinition fan = rump.addOrReplaceChild("fan", CubeListBuilder.create()
                .texOffs(118, 0).addBox(-18F, -4F, -2F, 36F, 17F, 25F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        fan.addOrReplaceChild("fan_tile", CubeListBuilder.create()
                .texOffs(114, 115).addBox(-21F, -3F, -12F, 42F, 8F, 25F),
                PartPose.offsetAndRotation(0F, -5F, 10F, 0.15708F, 0F, 0F));
        PartDefinition taper = fan.addOrReplaceChild("taper", CubeListBuilder.create()
                .texOffs(118, 42).addBox(-13F, -3.7F, -2F, 26F, 15F, 25F),
                PartPose.offsetAndRotation(0F, 0F, 20F, 0F, 0F, 0F));
        taper.addOrReplaceChild("taper_tile", CubeListBuilder.create()
                .texOffs(0, 115).addBox(-16F, -3F, -12F, 32F, 8F, 25F),
                PartPose.offsetAndRotation(0F, -4F, 10F, 0.15708F, 0F, 0F));
        PartDefinition sting = taper.addOrReplaceChild("sting", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-7F, -3.4F, -2F, 14F, 13F, 25F),
                PartPose.offsetAndRotation(0F, 0F, 20F, 0F, 0F, 0F));
        sting.addOrReplaceChild("sting_tile", CubeListBuilder.create()
                .texOffs(78, 82).addBox(-10F, -3F, -12F, 20F, 8F, 25F),
                PartPose.offsetAndRotation(0F, -3F, 10F, 0.15708F, 0F, 0F));
        PartDefinition left_leg = sting.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(174, 148).addBox(-3F, -3F, -2F, 6F, 6F, 7F)
                .texOffs(0, 176).addBox(-2F, -2F, 4F, 4F, 4F, 31F),
                PartPose.offsetAndRotation(6F, 6.2F, 16F, 0F, 0.558505F, 0F));
        PartDefinition left_knee = left_leg.addOrReplaceChild("left_knee", CubeListBuilder.create()
                .texOffs(70, 176).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 27F),
                PartPose.offsetAndRotation(0F, 0F, 34F, -0.314159F, -0.750492F, 0F));
        left_knee.addOrReplaceChild("left_spur", CubeListBuilder.create()
                .texOffs(130, 176).addBox(-1F, -1F, 0F, 2F, 2F, 14F)
                .texOffs(162, 176).addBox(-0.5F, -0.5F, 13F, 1F, 1F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 25F, 0.0349066F, -0.331613F, 0F));
        PartDefinition right_leg = sting.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(174, 148).addBox(-3F, -3F, -2F, 6F, 6F, 7F)
                .texOffs(0, 176).addBox(-2F, -2F, 4F, 4F, 4F, 31F),
                PartPose.offsetAndRotation(-6F, 6.2F, 16F, 0F, -0.558505F, 0F));
        PartDefinition right_knee = right_leg.addOrReplaceChild("right_knee", CubeListBuilder.create()
                .texOffs(70, 176).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 27F),
                PartPose.offsetAndRotation(0F, 0F, 34F, -0.314159F, 0.750492F, 0F));
        right_knee.addOrReplaceChild("right_spur", CubeListBuilder.create()
                .texOffs(130, 176).addBox(-1F, -1F, 0F, 2F, 2F, 14F)
                .texOffs(162, 176).addBox(-0.5F, -0.5F, 13F, 1F, 1F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 25F, 0.0349066F, 0.331613F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
