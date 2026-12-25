package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SwordCrowModel extends EntityModel<LivingEntityRenderState> {
    public SwordCrowModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-2.5F, -2.0F, -4.0F, 5.0F, 5.0F, 8.0F),
            PartPose.offsetAndRotation(0.0F, 18.5F, 0.0F, -0.19199F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(26, 0).addBox(-2.0F, -2.5F, -2.6F, 4.0F, 4.0F, 5.0F),
            PartPose.offsetAndRotation(0.0F, -2.0F, -3.0F, 0.19199F, 0.0F, 0.0F));
        head.addOrReplaceChild("bill", CubeListBuilder.create()
            .texOffs(210, 0).addBox(-1.0F, -0.6F, -3.0F, 2.0F, 1.0F, 3.0F)
            .texOffs(238, 0).addBox(-0.5F, -0.3F, -4.0F, 1.0F, 1.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -2.4F, 0.08727F, 0.0F, 0.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(220, 0).addBox(-0.98F, 0.0F, -3.0F, 2.0F, 1.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 0.51F, -2.45F, 0.03491F, 0.0F, 0.0F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(44, 0).addBox(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 6.0F)
            .texOffs(104, 0).addBox(-1.0F, -0.65F, 2.0F, 2.0F, 1.0F, 5.0F),
            PartPose.offsetAndRotation(0.0F, -0.8F, 3.0F, -0.08727F, 0.0F, 0.0F));
        body.addOrReplaceChild("leftLeg", CubeListBuilder.create()
            .texOffs(230, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F)
            .texOffs(150, 0).addBox(-0.53F, 2.94F, -2.2F, 1.0F, 1.0F, 4.0F),
            PartPose.offsetAndRotation(1.3F, 1.5F, -0.4F, 0.19199F, 0.0F, 0.0F));
        PartDefinition leftWing = body.addOrReplaceChild("leftWing", CubeListBuilder.create()
            .texOffs(64, 0).addBox(-2.0F, -0.6F, -0.5F, 4.0F, 1.0F, 6.0F),
            PartPose.offsetAndRotation(2.35F, -0.2F, -3.0F, 0.0F, 0.0F, -1.48353F));
        leftWing.addOrReplaceChild("leftHand", CubeListBuilder.create()
            .texOffs(118, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 5.0F)
            .texOffs(160, 0).addBox(-0.5F, -0.57F, 2.0F, 1.0F, 1.0F, 4.0F)
            .texOffs(170, 0).addBox(-2.45F, -0.46F, 0.1F, 1.0F, 1.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 0.06F, 4.6F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("rightLeg", CubeListBuilder.create()
            .texOffs(234, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F)
            .texOffs(180, 0).addBox(-0.53F, 2.94F, -2.2F, 1.0F, 1.0F, 4.0F),
            PartPose.offsetAndRotation(-1.3F, 1.5F, -0.4F, 0.19199F, 0.0F, 0.0F));
        PartDefinition rightWing = body.addOrReplaceChild("rightWing", CubeListBuilder.create()
            .texOffs(84, 0).addBox(-2.0F, -0.6F, -0.5F, 4.0F, 1.0F, 6.0F),
            PartPose.offsetAndRotation(-2.35F, -0.2F, -3.0F, 0.0F, 0.0F, 1.48353F));
        rightWing.addOrReplaceChild("rightHand", CubeListBuilder.create()
            .texOffs(134, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 5.0F)
            .texOffs(190, 0).addBox(-0.5F, -0.57F, 2.0F, 1.0F, 1.0F, 4.0F)
            .texOffs(200, 0).addBox(1.45F, -0.46F, 0.1F, 1.0F, 1.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 0.06F, 4.6F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 32);
    }
}
