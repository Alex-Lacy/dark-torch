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

public class LanternMothModel extends EntityModel<LivingEntityRenderState> {
    public LanternMothModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition moth = root.addOrReplaceChild("moth", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -0.5F, -1.5F, 1.0F, 1.0F, 4.0F)
                .texOffs(12, 0).addBox(-1.0F, -0.5F, -2.25F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.15F, 0.12F, 0.0F)),
                PartPose.offset(0.0F, 17.0F, 0.0F));
        moth.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-0.5F, -0.5F, -0.1F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F, -0.1F, 0.0F)),
                PartPose.offset(0.0F, 0.0F, 2.3F));
        moth.addOrReplaceChild("leftFeeler", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.33F, -0.33F, 0.0F)),
                PartPose.offsetAndRotation(0.45F, -0.12F, -2.1F, 0.0F, -0.55851F, 0.0F));
        PartDefinition leftHinge = moth.addOrReplaceChild("leftHinge", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.38F, -0.28F, -0.95F, 0.0F, 0.0F, -0.17453F));
        leftHinge.addOrReplaceChild("leftWing", CubeListBuilder.create()
                .texOffs(0, 8).addBox(0.0F, -0.5F, -1.45F, 5.0F, 1.0F, 3.0F, new CubeDeformation(0.0F, -0.455F, 0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.13963F, 0.0F));
        leftHinge.addOrReplaceChild("leftFan", CubeListBuilder.create()
                .texOffs(0, 14).addBox(0.0F, -0.5F, -1.32F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F, -0.455F, 0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.16F, 1.25F, 0.0F, -0.27925F, 0.0F));
        moth.addOrReplaceChild("rightFeeler", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.33F, -0.33F, 0.0F)),
                PartPose.offsetAndRotation(-0.45F, -0.12F, -2.1F, 0.0F, 0.55851F, 0.0F));
        PartDefinition rightHinge = moth.addOrReplaceChild("rightHinge", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-0.38F, -0.28F, -0.95F, 0.0F, 0.0F, 0.17453F));
        rightHinge.addOrReplaceChild("rightWing", CubeListBuilder.create().mirror()
                .texOffs(0, 8).addBox(-5.0F, -0.5F, -1.45F, 5.0F, 1.0F, 3.0F, new CubeDeformation(0.0F, -0.455F, 0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.13963F, 0.0F));
        rightHinge.addOrReplaceChild("rightFan", CubeListBuilder.create().mirror()
                .texOffs(0, 14).addBox(-3.0F, -0.5F, -1.32F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F, -0.455F, 0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.16F, 1.25F, 0.0F, 0.27925F, 0.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }
}
