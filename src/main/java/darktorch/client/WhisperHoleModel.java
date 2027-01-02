package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WhisperHoleModel extends EntityModel<LivingEntityRenderState> {
    public WhisperHoleModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition plate = root.addOrReplaceChild("plate", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.0F, -7.0F, 0.0F, 8.0F, 14.0F, 1.0F)
            .texOffs(18, 0).addBox(-3.0F, -8.0F, -0.08F, 6.0F, 2.0F, 1.0F)
            .texOffs(32, 0).addBox(-3.0F, 6.0F, -0.09F, 6.0F, 2.0F, 1.0F)
            .texOffs(46, 0).addBox(-1.0F, -6.8F, -0.5F, 2.0F, 2.0F, 1.0F)
            .texOffs(52, 0).addBox(-1.0F, 4.9F, -0.52F, 2.0F, 2.0F, 1.0F)
            .texOffs(58, 0).addBox(-3.0F, -4.5F, -0.24F, 6.0F, 5.0F, 1.0F)
            .texOffs(72, 0).addBox(-2.0F, 0.4F, -0.25F, 4.0F, 4.0F, 1.0F),
            PartPose.offset(0.0F, 16.0F, 0.0F));
        PartDefinition eye = plate.addOrReplaceChild("eye", CubeListBuilder.create()
            .texOffs(82, 0).addBox(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 1.0F),
            PartPose.offset(0.0F, -2.0F, 0.12F));
        PartDefinition tongue = plate.addOrReplaceChild("tongue", CubeListBuilder.create(),
            PartPose.offset(0.0F, 1.6F, 0.36F));
        PartDefinition base = tongue.addOrReplaceChild("base", CubeListBuilder.create()
            .texOffs(92, 0).addBox(-1.0F, -0.5F, -5.0F, 2.0F, 1.0F, 5.0F),
            PartPose.offset(0.0F, 0.0F, 0.0F).scaled(1.0F, 1.0F, 0.001F));
        PartDefinition hinge = tongue.addOrReplaceChild("hinge", CubeListBuilder.create(),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition middle = hinge.addOrReplaceChild("middle", CubeListBuilder.create()
            .texOffs(106, 0).addBox(-1.0F, -0.5F, -5.0F, 2.0F, 1.0F, 5.0F),
            PartPose.offset(0.0F, 0.0F, 0.0F).scaled(1.0F, 1.0F, 0.001F));
        PartDefinition curl = hinge.addOrReplaceChild("curl", CubeListBuilder.create(),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition tip = curl.addOrReplaceChild("tip", CubeListBuilder.create()
            .texOffs(0, 15).addBox(-1.0F, -0.5F, -5.0F, 2.0F, 1.0F, 5.0F),
            PartPose.offset(0.0F, 0.0F, 0.0F).scaled(1.0F, 1.0F, 0.001F));
        PartDefinition key = plate.addOrReplaceChild("key", CubeListBuilder.create()
            .texOffs(14, 15).addBox(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 1.0F)
            .texOffs(22, 15).addBox(-0.5F, 1.4F, -0.45F, 1.0F, 4.0F, 1.0F)
            .texOffs(26, 15).addBox(0.4F, 3.3F, -0.37F, 1.0F, 2.0F, 1.0F),
            PartPose.offset(0.0F, 1.5F, 0.13F).withScale(0.001F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
