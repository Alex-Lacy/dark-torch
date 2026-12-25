package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PorcelainArrowModel extends EntityModel<LivingEntityRenderState> {
    public PorcelainArrowModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition bolt = root.addOrReplaceChild("bolt", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -0.5F, -10F, 1F, 1F, 2F)
                .texOffs(6, 0).addBox(-1F, -1F, -8F, 2F, 2F, 2F)
                .texOffs(14, 0).addBox(-2F, -2F, -6F, 4F, 4F, 3F)
                .texOffs(28, 0).addBox(-1.5F, -1.5F, -3F, 3F, 3F, 1F)
                .texOffs(36, 0).addBox(-1F, -1F, -2F, 2F, 2F, 11F)
                .texOffs(62, 0).addBox(-1.5F, -1.5F, 9F, 3F, 3F, 1F),
                PartPose.offset(0F, 8F, 0F));

        PartDefinition fin0 = bolt.addOrReplaceChild("fin0", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-0.5F, -3F, -4.8F, 1F, 1F, 3F)
                .texOffs(78, 0).addBox(-0.5F, -3F, 5F, 1F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition fin1 = bolt.addOrReplaceChild("fin1", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-0.5F, -3F, -4.8F, 1F, 1F, 3F)
                .texOffs(96, 0).addBox(-0.5F, -3F, 5F, 1F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));

        PartDefinition fin2 = bolt.addOrReplaceChild("fin2", CubeListBuilder.create()
                .texOffs(106, 0).addBox(-0.5F, -3F, -4.8F, 1F, 1F, 3F)
                .texOffs(114, 0).addBox(-0.5F, -3F, 5F, 1F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.14159F));

        PartDefinition fin3 = bolt.addOrReplaceChild("fin3", CubeListBuilder.create()
                .texOffs(0, 13).addBox(-0.5F, -3F, -4.8F, 1F, 1F, 3F)
                .texOffs(8, 13).addBox(-0.5F, -3F, 5F, 1F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.71239F));

        PartDefinition cord = bolt.addOrReplaceChild("cord", CubeListBuilder.create()
                .texOffs(18, 13).addBox(-1F, -1F, -0.1F, 2F, 2F, 5F),
                PartPose.offset(0F, 0F, 10F));

        PartDefinition braid = cord.addOrReplaceChild("braid", CubeListBuilder.create()
                .texOffs(32, 13).addBox(-1F, -1F, -0.1F, 2F, 2F, 5F),
                PartPose.offset(0F, 0F, 4.8F));

        PartDefinition lash = braid.addOrReplaceChild("lash", CubeListBuilder.create()
                .texOffs(46, 13).addBox(-1F, -1F, -0.1F, 2F, 2F, 5F),
                PartPose.offset(0F, 0F, 4.8F));

        PartDefinition weight = lash.addOrReplaceChild("weight", CubeListBuilder.create()
                .texOffs(60, 13).addBox(-1F, -1F, -0.1F, 2F, 2F, 5F)
                .texOffs(74, 13).addBox(-1.5F, -1.5F, 4.9F, 3F, 3F, 2F),
                PartPose.offset(0F, 0F, 4.8F));

        return LayerDefinition.create(mesh, 128, 64);
    }
}
