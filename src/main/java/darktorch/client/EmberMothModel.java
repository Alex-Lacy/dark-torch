package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class EmberMothModel extends EntityModel<LivingEntityRenderState> {
    public EmberMothModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -1.5F, -1.9F, 3.0F, 3.0F, 3.0F)
                .texOffs(12, 0).addBox(-1.0F, -1.0F, -2.4F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 22.45F, 0.0F));
        PartDefinition abdomen = body.addOrReplaceChild("abdomen", CubeListBuilder.create()
                .texOffs(18, 0).addBox(-1.0F, -1.0F, -0.3F, 2.0F, 2.0F, 4.0F)
                .texOffs(30, 0).addBox(-0.5F, -0.55F, 3.45F, 1.0F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 1.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-1.5F, -1.2F, -2.15F, 3.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, -1.81F));
        PartDefinition leftFeeler = head.addOrReplaceChild("leftFeeler", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.78F, -0.82F, -1.78F, -0.59341F, -0.55851F, 0.0F));
        PartDefinition leftWing = body.addOrReplaceChild("leftWing", CubeListBuilder.create()
                .texOffs(0, 6).addBox(0.0F, -0.5F, -3.46F, 6.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(1.05F, -0.55F, 0.0F, 0.0F, 0.0F, -0.20944F));
        PartDefinition leftFan = body.addOrReplaceChild("leftFan", CubeListBuilder.create()
                .texOffs(22, 6).addBox(0.0F, -0.5F, 0.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(0.82F, -0.43F, 1.59F, 0.0F, 0.0F, -0.13963F));
        PartDefinition rightFeeler = head.addOrReplaceChild("rightFeeler", CubeListBuilder.create()
                .texOffs(38, 6).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(-0.78F, -0.82F, -1.78F, -0.59341F, 0.55851F, 0.0F));
        PartDefinition rightWing = body.addOrReplaceChild("rightWing", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-6.0F, -0.5F, -3.46F, 6.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(-1.05F, -0.55F, 0.0F, 0.0F, 0.0F, 0.20944F));
        PartDefinition rightFan = body.addOrReplaceChild("rightFan", CubeListBuilder.create()
                .texOffs(22, 12).addBox(-4.0F, -0.5F, 0.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(-0.82F, -0.43F, 1.59F, 0.0F, 0.0F, 0.13963F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
