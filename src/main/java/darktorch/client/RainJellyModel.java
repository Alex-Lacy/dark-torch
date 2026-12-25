package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class RainJellyModel extends EntityModel<LivingEntityRenderState> {
    public RainJellyModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition drifter = root.addOrReplaceChild("drifter", CubeListBuilder.create(),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition bell = drifter.addOrReplaceChild("bell", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -6F, -3F, 6F, 2F, 6F)
                .texOffs(24, 0).addBox(-5F, -4.2F, -5F, 10F, 3F, 10F)
                .texOffs(64, 0).addBox(-6.5F, -1.4F, -6.5F, 13F, 3F, 13F),
                PartPose.offset(0F, 0F, 0F));
        drifter.addOrReplaceChild("heart", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2F, -3F, -2F, 4F, 6F, 4F)
                .texOffs(16, 16).addBox(-1.5F, 2.75F, -1.5F, 3F, 2F, 3F)
                .texOffs(28, 16).addBox(-0.5F, 4.5F, -0.5F, 1F, 5F, 1F)
                .texOffs(32, 16).addBox(-1F, 9F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition west = drifter.addOrReplaceChild("west", CubeListBuilder.create()
                .texOffs(40, 16).addBox(-1F, -0.25F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(4.6F, 1F, 0F, 0F, 0F, -0.23F));
        west.addOrReplaceChild("westTip", CubeListBuilder.create()
                .texOffs(48, 16).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F)
                .texOffs(52, 16).addBox(-1F, 7.6F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 7.5F, 0F, 0F, 0F, 0.35F));
        PartDefinition east = drifter.addOrReplaceChild("east", CubeListBuilder.create()
                .texOffs(40, 16).addBox(-1F, -0.25F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(-4.6F, 1F, 0F, 0F, 0F, 0.23F));
        east.addOrReplaceChild("eastTip", CubeListBuilder.create()
                .texOffs(48, 16).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F)
                .texOffs(52, 16).addBox(-1F, 7.6F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 7.5F, 0F, 0F, 0F, -0.35F));
        PartDefinition north = drifter.addOrReplaceChild("north", CubeListBuilder.create()
                .texOffs(60, 16).addBox(-1F, -0.25F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(0F, 1F, 4.6F, 0.23F, 0F, 0F));
        north.addOrReplaceChild("northTip", CubeListBuilder.create()
                .texOffs(68, 16).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F)
                .texOffs(52, 16).addBox(-1F, 5.6F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 5.5F, 0F, -0.35F, 0F, 0F));
        PartDefinition south = drifter.addOrReplaceChild("south", CubeListBuilder.create()
                .texOffs(60, 16).addBox(-1F, -0.25F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(0F, 1F, -4.6F, -0.23F, 0F, 0F));
        south.addOrReplaceChild("southTip", CubeListBuilder.create()
                .texOffs(68, 16).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F)
                .texOffs(52, 16).addBox(-1F, 5.6F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 5.5F, 0F, 0.35F, 0F, 0F));
        bell.addOrReplaceChild("leftFront", CubeListBuilder.create()
                .texOffs(72, 16).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(4.8F, 1F, -4.8F, -0.2F, 0F, -0.2F));
        bell.addOrReplaceChild("leftBack", CubeListBuilder.create()
                .texOffs(72, 16).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(4.8F, 1F, 4.8F, 0.2F, 0F, -0.2F));
        bell.addOrReplaceChild("rightFront", CubeListBuilder.create()
                .texOffs(72, 16).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(-4.8F, 1F, -4.8F, -0.2F, 0F, 0.2F));
        bell.addOrReplaceChild("rightBack", CubeListBuilder.create()
                .texOffs(72, 16).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(-4.8F, 1F, 4.8F, 0.2F, 0F, 0.2F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
