package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WheelFireModel extends EntityModel<LivingEntityRenderState> {
    public WheelFireModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition eye = root.addOrReplaceChild("eye", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -3F, -5F, 6F, 6F, 5F)
                .texOffs(22, 0).addBox(-2F, -2F, 0F, 4F, 4F, 3F)
                .texOffs(36, 0).addBox(-1F, -1F, 3F, 2F, 2F, 3F),
                PartPose.offset(0F, 8F, 0F));

        PartDefinition wheel = eye.addOrReplaceChild("wheel", CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition ember0 = wheel.addOrReplaceChild("ember0", CubeListBuilder.create()
                .texOffs(46, 0).addBox(-2F, -5.2F, -2F, 4F, 1F, 3F)
                .texOffs(60, 0).addBox(-1F, -5F, 1F, 2F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition ember1 = wheel.addOrReplaceChild("ember1", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-2F, -5.2F, -1.75F, 4F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7854F));

        PartDefinition ember2 = wheel.addOrReplaceChild("ember2", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-2F, -5.2F, -2F, 4F, 1F, 3F)
                .texOffs(100, 0).addBox(-1F, -5F, 1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));

        PartDefinition ember3 = wheel.addOrReplaceChild("ember3", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-2F, -5.2F, -1.75F, 4F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.35619F));

        PartDefinition ember4 = wheel.addOrReplaceChild("ember4", CubeListBuilder.create()
                .texOffs(0, 11).addBox(-2F, -5.2F, -2F, 4F, 1F, 3F)
                .texOffs(14, 11).addBox(-1F, -5F, 1F, 2F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.14159F));

        PartDefinition ember5 = wheel.addOrReplaceChild("ember5", CubeListBuilder.create()
                .texOffs(26, 11).addBox(-2F, -5.2F, -1.75F, 4F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.92699F));

        PartDefinition ember6 = wheel.addOrReplaceChild("ember6", CubeListBuilder.create()
                .texOffs(40, 11).addBox(-2F, -5.2F, -2F, 4F, 1F, 3F)
                .texOffs(54, 11).addBox(-1F, -5F, 1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.71239F));

        PartDefinition ember7 = wheel.addOrReplaceChild("ember7", CubeListBuilder.create()
                .texOffs(62, 11).addBox(-2F, -5.2F, -1.75F, 4F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.49779F));

        return LayerDefinition.create(mesh, 128, 64);
    }
}
