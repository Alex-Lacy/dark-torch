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
            .texOffs(0, 0).addBox(-6.0F, -8.0F, -0.7F, 12.0F, 16.0F, 1.0F)
            .texOffs(26, 0).addBox(-4.0F, -7.0F, -0.26F, 8.0F, 13.0F, 1.0F)
            .texOffs(44, 0).addBox(-5.0F, -7.0F, -1.04F, 2.0F, 2.0F, 1.0F)
            .texOffs(50, 0).addBox(3.0F, -7.0F, -1.04F, 2.0F, 2.0F, 1.0F)
            .texOffs(56, 0).addBox(-5.0F, 5.0F, -1.04F, 2.0F, 2.0F, 1.0F)
            .texOffs(62, 0).addBox(3.0F, 5.0F, -1.04F, 2.0F, 2.0F, 1.0F),
            PartPose.offset(0.0F, 16.0F, 0.0F));
        PartDefinition eye = plate.addOrReplaceChild("eye", CubeListBuilder.create()
            .texOffs(68, 0).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 1.0F),
            PartPose.offset(0.0F, -3.0F, -0.1F));
        PartDefinition tongue = plate.addOrReplaceChild("tongue", CubeListBuilder.create(),
            PartPose.offset(0.0F, 3.35F, -0.16F));
        PartDefinition base = tongue.addOrReplaceChild("base", CubeListBuilder.create()
            .texOffs(82, 0).addBox(-1.0F, -0.5F, -5.0F, 2.0F, 1.0F, 5.0F),
            PartPose.offset(0.0F, 0.0F, 0.0F).scaled(1.0F, 1.0F, 0.001F));
        PartDefinition hinge = tongue.addOrReplaceChild("hinge", CubeListBuilder.create(),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition middle = hinge.addOrReplaceChild("middle", CubeListBuilder.create()
            .texOffs(96, 0).addBox(-1.0F, -0.5F, -5.0F, 2.0F, 1.0F, 5.0F),
            PartPose.offset(0.0F, 0.0F, 0.0F).scaled(1.0F, 1.0F, 0.001F));
        PartDefinition curl = hinge.addOrReplaceChild("curl", CubeListBuilder.create(),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition tip = curl.addOrReplaceChild("tip", CubeListBuilder.create()
            .texOffs(110, 0).addBox(-1.0F, -0.5F, -5.0F, 2.0F, 1.0F, 5.0F),
            PartPose.offset(0.0F, 0.0F, 0.0F).scaled(1.0F, 1.0F, 0.001F));
        // Track the end of the tip without scaling the held item along with it.
        curl.addOrReplaceChild("grip", CubeListBuilder.create(),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
