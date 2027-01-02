package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BrollybatModel extends EntityModel<LivingEntityRenderState> {
    public BrollybatModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hook = root.addOrReplaceChild("hook", CubeListBuilder.create()
                .texOffs(96, 12).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F)
                .texOffs(10, 22).addBox(-3.55F, -0.1F, -0.6F, 4.0F, 1.0F, 1.0F)
                .texOffs(6, 22).addBox(-3.65F, 0.6F, -0.48F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition mantle = hook.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(80, 12).addBox(-2.0F, -0.55F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 5.0F, 0.0F));
        mantle.addOrReplaceChild("eye", CubeListBuilder.create()
                .texOffs(100, 12).addBox(-2.5F, -0.5F, -2.5F, 5.0F, 2.0F, 5.0F),
                PartPose.offset(0.0F, 3.0F, 0.0F));
        mantle.addOrReplaceChild("leftEar", CubeListBuilder.create()
                .texOffs(120, 12).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(1.5F, 2.0F, -0.63F, 0.0F, 0.0F, -0.488692F));
        mantle.addOrReplaceChild("rightEar", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(-1.5F, 2.0F, -0.63F, 0.0F, 0.0F, 0.488692F));
        PartDefinition spoke0 = mantle.addOrReplaceChild("spoke0", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition rib0 = spoke0.addOrReplaceChild("rib0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, 0.0F, -0.97F, 1.0F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -1.8F, -0.15708F, 0.0F, 0.0F));
        rib0.addOrReplaceChild("web0", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.5F, 0.1F, -0.34F, 9.0F, 9.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F).scaled(0.36F, 1.0F, 1.0F));
        PartDefinition spoke1 = mantle.addOrReplaceChild("spoke1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.785398F, 0.0F));
        PartDefinition rib1 = spoke1.addOrReplaceChild("rib1", CubeListBuilder.create()
                .texOffs(4, 0).addBox(-0.5F, 0.0F, -0.97F, 1.0F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -1.8F, -0.15708F, 0.0F, 0.0F));
        rib1.addOrReplaceChild("web1", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-4.5F, 0.1F, -0.34F, 9.0F, 9.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F).scaled(0.36F, 1.0F, 1.0F));
        PartDefinition spoke2 = mantle.addOrReplaceChild("spoke2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.570796F, 0.0F));
        PartDefinition rib2 = spoke2.addOrReplaceChild("rib2", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-0.5F, 0.0F, -0.97F, 1.0F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -1.8F, -0.15708F, 0.0F, 0.0F));
        rib2.addOrReplaceChild("web2", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-4.5F, 0.1F, -0.34F, 9.0F, 9.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F).scaled(0.36F, 1.0F, 1.0F));
        PartDefinition spoke3 = mantle.addOrReplaceChild("spoke3", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.356194F, 0.0F));
        PartDefinition rib3 = spoke3.addOrReplaceChild("rib3", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-0.5F, 0.0F, -0.97F, 1.0F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -1.8F, -0.15708F, 0.0F, 0.0F));
        rib3.addOrReplaceChild("web3", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-4.5F, 0.1F, -0.34F, 9.0F, 9.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F).scaled(0.36F, 1.0F, 1.0F));
        PartDefinition spoke4 = mantle.addOrReplaceChild("spoke4", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.141593F, 0.0F));
        PartDefinition rib4 = spoke4.addOrReplaceChild("rib4", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-0.5F, 0.0F, -0.97F, 1.0F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -1.8F, -0.15708F, 0.0F, 0.0F));
        rib4.addOrReplaceChild("web4", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-4.5F, 0.1F, -0.34F, 9.0F, 9.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F).scaled(0.36F, 1.0F, 1.0F));
        PartDefinition spoke5 = mantle.addOrReplaceChild("spoke5", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.926991F, 0.0F));
        PartDefinition rib5 = spoke5.addOrReplaceChild("rib5", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-0.5F, 0.0F, -0.97F, 1.0F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -1.8F, -0.15708F, 0.0F, 0.0F));
        rib5.addOrReplaceChild("web5", CubeListBuilder.create()
                .texOffs(20, 12).addBox(-4.5F, 0.1F, -0.34F, 9.0F, 9.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F).scaled(0.36F, 1.0F, 1.0F));
        PartDefinition spoke6 = mantle.addOrReplaceChild("spoke6", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 4.712389F, 0.0F));
        PartDefinition rib6 = spoke6.addOrReplaceChild("rib6", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-0.5F, 0.0F, -0.97F, 1.0F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -1.8F, -0.15708F, 0.0F, 0.0F));
        rib6.addOrReplaceChild("web6", CubeListBuilder.create()
                .texOffs(40, 12).addBox(-4.5F, 0.1F, -0.34F, 9.0F, 9.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F).scaled(0.36F, 1.0F, 1.0F));
        PartDefinition spoke7 = mantle.addOrReplaceChild("spoke7", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 5.497787F, 0.0F));
        PartDefinition rib7 = spoke7.addOrReplaceChild("rib7", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-0.5F, 0.0F, -0.97F, 1.0F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -1.8F, -0.15708F, 0.0F, 0.0F));
        rib7.addOrReplaceChild("web7", CubeListBuilder.create()
                .texOffs(60, 12).addBox(-4.5F, 0.1F, -0.34F, 9.0F, 9.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F).scaled(0.36F, 1.0F, 1.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
