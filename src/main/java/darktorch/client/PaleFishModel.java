package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PaleFishModel extends EntityModel<LivingEntityRenderState> {
    public PaleFishModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
            CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2F, -2.5F, -4F, 4F, 5F, 7F)
                .texOffs(22, 0).addBox(-1.5F, -2F, -6F, 3F, 4F, 3F)
                .texOffs(34, 0).addBox(-1F, -0.1F, -6.3F, 2F, 1F, 1F)
                .texOffs(40, 0).addBox(-0.5F, -4.5F, -2F, 1F, 2F, 7F)
                .texOffs(0, 12).addBox(-0.5F, 2.5F, 0F, 1F, 2F, 5F),
            PartPose.offset(0F, 19F, 0F));
        PartDefinition stem = body.addOrReplaceChild("stem",
            CubeListBuilder.create()
                .texOffs(12, 12).addBox(-1.5F, -1.5F, -0.3F, 3F, 3F, 4F),
            PartPose.offset(0F, 0F, 2.7F));
        PartDefinition veil = stem.addOrReplaceChild("veil",
            CubeListBuilder.create()
                .texOffs(26, 12).addBox(-0.5F, -3F, -0.3F, 1F, 6F, 6F),
            PartPose.offset(0F, 0F, 3.3F));
        PartDefinition rightFin = body.addOrReplaceChild("rightFin",
            CubeListBuilder.create()
                .texOffs(40, 12).addBox(-0.5F, -0.5F, 0F, 1F, 2F, 6F),
            PartPose.offsetAndRotation(-1.9F, 0.4F, -2F, -0.2094F, -0.4189F, 0F));
        PartDefinition leftFin = body.addOrReplaceChild("leftFin",
            CubeListBuilder.create()
                .texOffs(0, 24).addBox(-0.5F, -0.5F, 0F, 1F, 2F, 6F),
            PartPose.offsetAndRotation(1.9F, 0.4F, -2F, -0.2094F, 0.4189F, 0F));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
