package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ShiningArmModel extends EntityModel<LivingEntityRenderState> {
    public ShiningArmModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition shoulder = root.addOrReplaceChild("shoulder",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2F, -7.5F, -2F, 4F, 8F, 4F),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition elbow = shoulder.addOrReplaceChild("elbow",
                CubeListBuilder.create()
                        .texOffs(16, 0).addBox(-1.5F, -7.45F, -1.5F, 3F, 8F, 3F),
                PartPose.offset(0F, -7F, 0F));
        PartDefinition secondElbow = elbow.addOrReplaceChild("secondElbow",
                CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-1F, -6.55F, -1F, 2F, 7F, 2F),
                PartPose.offset(0F, -7F, 0F));
        PartDefinition orbit = secondElbow.addOrReplaceChild("orbit",
                CubeListBuilder.create(),
                PartPose.offset(0F, -3.36F, 0F));
        PartDefinition arc0 = orbit.addOrReplaceChild("arc0",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.5F, -0.5F, 2.72F, 3F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arc1 = orbit.addOrReplaceChild("arc1",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.5F, -0.5F, 2.72F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.785398F, 0F));
        PartDefinition arc2 = orbit.addOrReplaceChild("arc2",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.5F, -0.5F, 2.72F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition arc3 = orbit.addOrReplaceChild("arc3",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.5F, -0.5F, 2.72F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.35619F, 0F));
        PartDefinition arc4 = orbit.addOrReplaceChild("arc4",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.5F, -0.5F, 2.72F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.14159F, 0F));
        PartDefinition arc5 = orbit.addOrReplaceChild("arc5",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.5F, -0.5F, 2.72F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.92699F, 0F));
        PartDefinition arc6 = orbit.addOrReplaceChild("arc6",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.5F, -0.5F, 2.72F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.71239F, 0F));
        PartDefinition arc7 = orbit.addOrReplaceChild("arc7",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.5F, -0.5F, 2.72F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.49779F, 0F));
        PartDefinition wrist = secondElbow.addOrReplaceChild("wrist",
                CubeListBuilder.create(),
                PartPose.offset(0F, -6.2F, 0F));
        PartDefinition palm = wrist.addOrReplaceChild("palm",
                CubeListBuilder.create()
                        .texOffs(44, 0).addBox(-3F, -3.1F, -1F, 6F, 4F, 2F)
                        .texOffs(60, 0).addBox(-4.5F, -5F, -1.04F, 9F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition digit0 = palm.addOrReplaceChild("digit0",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-3.81F, -5F, 0.49F));
        PartDefinition digit0a = digit0.addOrReplaceChild("digit0a",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit0b = digit0a.addOrReplaceChild("digit0b",
                CubeListBuilder.create()
                        .texOffs(86, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit0tip = digit0b.addOrReplaceChild("digit0tip",
                CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -2F, 0F));
        PartDefinition digit1 = palm.addOrReplaceChild("digit1",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-2.54F, -5F, 0.49F));
        PartDefinition digit1a = digit1.addOrReplaceChild("digit1a",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit1b = digit1a.addOrReplaceChild("digit1b",
                CubeListBuilder.create()
                        .texOffs(86, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit1tip = digit1b.addOrReplaceChild("digit1tip",
                CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -2F, 0F));
        PartDefinition digit2 = palm.addOrReplaceChild("digit2",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-1.27F, -5F, 0.49F));
        PartDefinition digit2a = digit2.addOrReplaceChild("digit2a",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit2b = digit2a.addOrReplaceChild("digit2b",
                CubeListBuilder.create()
                        .texOffs(86, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit2tip = digit2b.addOrReplaceChild("digit2tip",
                CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -2F, 0F));
        PartDefinition digit3 = palm.addOrReplaceChild("digit3",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(0F, -5F, 0.49F));
        PartDefinition digit3a = digit3.addOrReplaceChild("digit3a",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit3b = digit3a.addOrReplaceChild("digit3b",
                CubeListBuilder.create()
                        .texOffs(86, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit3tip = digit3b.addOrReplaceChild("digit3tip",
                CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -2F, 0F));
        PartDefinition digit4 = palm.addOrReplaceChild("digit4",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(1.27F, -5F, 0.49F));
        PartDefinition digit4a = digit4.addOrReplaceChild("digit4a",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit4b = digit4a.addOrReplaceChild("digit4b",
                CubeListBuilder.create()
                        .texOffs(86, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit4tip = digit4b.addOrReplaceChild("digit4tip",
                CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -2F, 0F));
        PartDefinition digit5 = palm.addOrReplaceChild("digit5",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(2.54F, -5F, 0.49F));
        PartDefinition digit5a = digit5.addOrReplaceChild("digit5a",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit5b = digit5a.addOrReplaceChild("digit5b",
                CubeListBuilder.create()
                        .texOffs(86, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit5tip = digit5b.addOrReplaceChild("digit5tip",
                CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -2F, 0F));
        PartDefinition digit6 = palm.addOrReplaceChild("digit6",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(3.81F, -5F, 0.49F));
        PartDefinition digit6a = digit6.addOrReplaceChild("digit6a",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit6b = digit6a.addOrReplaceChild("digit6b",
                CubeListBuilder.create()
                        .texOffs(86, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition digit6tip = digit6b.addOrReplaceChild("digit6tip",
                CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -2F, 0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
