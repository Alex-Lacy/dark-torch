package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class CentipedePlateModel extends EntityModel<LivingEntityRenderState> {
    public CentipedePlateModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition thorax = root.addOrReplaceChild("thorax", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-18F, -6F, -15.5F, 36F, 19F, 31F)
                .texOffs(134, 0).addBox(-16F, -5F, -27F, 32F, 20F, 28F)
                .texOffs(134, 48).addBox(-17F, -4F, 0F, 34F, 21F, 25F)
                .texOffs(0, 91).addBox(-16.5F, 11F, -15F, 33F, 8F, 30F),
                PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0F));
        PartDefinition shield = thorax.addOrReplaceChild("shield", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-13F, -3F, -17F, 26F, 5F, 36F),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0.139626F, 0F, 0F));
        shield.addOrReplaceChild("left_eave", CubeListBuilder.create()
                .texOffs(126, 94).addBox(0F, -2.9F, -15F, 12F, 5F, 32F),
                PartPose.offsetAndRotation(12F, 0F, 0F, 0F, 0F, 0.366519F));
        shield.addOrReplaceChild("right_eave", CubeListBuilder.create()
                .texOffs(126, 94).addBox(-12F, -2.9F, -15F, 12F, 5F, 32F),
                PartPose.offsetAndRotation(-12F, 0F, 0F, 0F, 0F, -0.366519F));
        PartDefinition left_leg = thorax.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 129).addBox(-1F, -2.5F, -2.5F, 17F, 5F, 5F)
                .texOffs(214, 94).addBox(0F, -3F, -3F, 5F, 6F, 6F),
                PartPose.offsetAndRotation(16F, 1F, -8F, 0F, 0F, 0.279253F));
        PartDefinition left_knee = left_leg.addOrReplaceChild("left_knee", CubeListBuilder.create()
                .texOffs(214, 106).addBox(-2F, -2F, -2F, 14F, 4F, 4F),
                PartPose.offsetAndRotation(15F, 0F, 0F, 0F, 0F, 1.01229F));
        left_knee.addOrReplaceChild("left_claw", CubeListBuilder.create()
                .texOffs(214, 114).addBox(0F, -1.5F, -1.5F, 5F, 3F, 3F),
                PartPose.offsetAndRotation(11F, 0F, 0F, 0F, 0F, 0.418879F));
        PartDefinition right_leg = thorax.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 129).addBox(-16F, -2.5F, -2.5F, 17F, 5F, 5F)
                .texOffs(214, 94).addBox(-5F, -3F, -3F, 5F, 6F, 6F),
                PartPose.offsetAndRotation(-16F, 1F, -8F, 0F, 0F, -0.279253F));
        PartDefinition right_knee = right_leg.addOrReplaceChild("right_knee", CubeListBuilder.create()
                .texOffs(214, 106).addBox(-12F, -2F, -2F, 14F, 4F, 4F),
                PartPose.offsetAndRotation(-15F, 0F, 0F, 0F, 0F, -1.01229F));
        right_knee.addOrReplaceChild("right_claw", CubeListBuilder.create()
                .texOffs(214, 114).addBox(-5F, -1.5F, -1.5F, 5F, 3F, 3F),
                PartPose.offsetAndRotation(-11F, 0F, 0F, 0F, 0F, -0.418879F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
