package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WheelMiteModel extends EntityModel<LivingEntityRenderState> {
    public WheelMiteModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition ring = root.addOrReplaceChild("ring", CubeListBuilder.create(),
                PartPose.offset(0F, 19.5F, 0F));
        PartDefinition stone0 = ring.addOrReplaceChild("stone0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0F, -3.5F, 0F, 0F, 0F, 0F));
        PartDefinition stone1 = ring.addOrReplaceChild("stone1", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0.09F, -2.47487F, -2.47487F, 0.7854F, 0F, 0F));
        PartDefinition stone2 = ring.addOrReplaceChild("stone2", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 0F, -3.5F, 1.5708F, 0F, 0F));
        PartDefinition stone3 = ring.addOrReplaceChild("stone3", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0.09F, 2.47487F, -2.47487F, 2.35619F, 0F, 0F));
        PartDefinition stone4 = ring.addOrReplaceChild("stone4", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 3.5F, 0F, 3.14159F, 0F, 0F));
        PartDefinition stone5 = ring.addOrReplaceChild("stone5", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0.09F, 2.47487F, 2.47487F, 3.92699F, 0F, 0F));
        PartDefinition stone6 = ring.addOrReplaceChild("stone6", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 3.5F, 4.71239F, 0F, 0F));
        PartDefinition stone7 = ring.addOrReplaceChild("stone7", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0.09F, -2.47487F, 2.47487F, 5.49779F, 0F, 0F));
        PartDefinition eye = stone0.addOrReplaceChild("eye", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-0.5F, -1.15F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
