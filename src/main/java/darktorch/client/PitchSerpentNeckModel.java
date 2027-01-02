package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PitchSerpentNeckModel extends EntityModel<LivingEntityRenderState> {
    public PitchSerpentNeckModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("segment",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -3.5F, -4F, 7F, 7F, 8F)
                        .texOffs(54, 0).addBox(-3F, 2.8F, -2.9F, 6F, 1F, 6F)
                        .texOffs(30, 0).addBox(-4F, -4F, -1.6F, 8F, 7F, 4F)
                        .texOffs(78, 0).addBox(-2.5F, -4.6F, -0.5F, 5F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
