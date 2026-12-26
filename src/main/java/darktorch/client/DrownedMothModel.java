package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class DrownedMothModel extends EntityModel<LivingEntityRenderState> {
    public DrownedMothModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -1.5F, -3.0F, 3.0F, 3.0F, 4.0F)
                .texOffs(14, 0).addBox(-1.0F, -1.0F, 1.0F, 2.0F, 2.0F, 4.0F)
                .texOffs(26, 0).addBox(-1.5F, -1.0F, -5.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 18.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftWing = body.addOrReplaceChild("leftWing", CubeListBuilder.create()
                .texOffs(0, 7).addBox(0.0F, -0.5F, -5.0F, 8.0F, 1.0F, 9.0F),
                PartPose.offsetAndRotation(1.0F, -1.0F, 0.0F, 0.0F, 0.0F, -0.55851F));
        PartDefinition leftFan = body.addOrReplaceChild("leftFan", CubeListBuilder.create()
                .texOffs(34, 7).addBox(0.0F, -0.5F, 0.0F, 5.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(1.0F, 0.0F, 4.0F, 0.0F, 0.0F, -0.31416F));
        PartDefinition leftFeelers = body.addOrReplaceChild("leftFeelers", CubeListBuilder.create()
                .texOffs(50, 7).addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(1.0F, -0.7F, -4.0F, -0.45379F, -0.55851F, 0.0F));
        PartDefinition leftFeet = body.addOrReplaceChild("leftFeet", CubeListBuilder.create()
                .texOffs(60, 7).addBox(-0.5F, 0.0F, -2.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(0, 17).addBox(-0.5F, 0.0F, 1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, 1.0F, 0.0F, 0.0F, 0.0F, -0.41888F));
        PartDefinition rightWing = body.addOrReplaceChild("rightWing", CubeListBuilder.create()
                .texOffs(4, 17).addBox(-8.0F, -0.5F, -5.0F, 8.0F, 1.0F, 9.0F),
                PartPose.offsetAndRotation(-1.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.55851F));
        PartDefinition rightFan = body.addOrReplaceChild("rightFan", CubeListBuilder.create()
                .texOffs(38, 17).addBox(-5.0F, -0.5F, 0.0F, 5.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(-1.0F, 0.0F, 4.0F, 0.0F, 0.0F, 0.31416F));
        PartDefinition rightFeelers = body.addOrReplaceChild("rightFeelers", CubeListBuilder.create()
                .texOffs(54, 17).addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(-1.0F, -0.7F, -4.0F, -0.45379F, 0.55851F, 0.0F));
        PartDefinition rightFeet = body.addOrReplaceChild("rightFeet", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-0.5F, 0.0F, -2.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(4, 27).addBox(-0.5F, 0.0F, 1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.41888F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
