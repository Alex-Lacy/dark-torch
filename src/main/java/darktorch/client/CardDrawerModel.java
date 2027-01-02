package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class CardDrawerModel extends EntityModel<LivingEntityRenderState> {
    public CardDrawerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("drawer", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-8F, -8F, -1F, 16F, 16F, 2F)
                .texOffs(0, 0).addBox(-7F, -5.9F, 0.95F, 14F, 13F, 14F)
                .texOffs(0, 45).addBox(-6F, -7.56F, 1.4F, 12F, 3F, 13F)
                .texOffs(56, 4).addBox(-5.7F, -8F, 3.5F, 3F, 1F, 1F)
                .texOffs(56, 4).addBox(-1.7F, -8F, 7.5F, 3F, 1F, 1F)
                .texOffs(56, 4).addBox(2.3F, -8F, 11.5F, 3F, 1F, 1F)
                .texOffs(36, 27).addBox(-5F, -5F, -1.55F, 10F, 5F, 1F)
                .texOffs(56, 0).addBox(-4F, 1F, -3F, 2F, 2F, 2F)
                .texOffs(56, 0).addBox(2F, 1F, -3F, 2F, 2F, 2F)
                .texOffs(36, 33).addBox(-4F, 1.5F, -4F, 8F, 2F, 1F),
                PartPose.offset(0F, 16F, -7F));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
