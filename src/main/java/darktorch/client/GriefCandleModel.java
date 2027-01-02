package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GriefCandleModel extends EntityModel<LivingEntityRenderState> {
    public GriefCandleModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition pool = root.addOrReplaceChild("pool", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-5.0F, -1.0F, -5.0F, 10.0F, 1.0F, 9.0F)
            .texOffs(38, 0).addBox(-3.0F, -1.05F, -6.0F, 6.0F, 1.0F, 4.0F)
            .texOffs(58, 0).addBox(-6.0F, -1.09F, -3.0F, 3.0F, 1.0F, 5.0F)
            .texOffs(74, 0).addBox(3.5F, -1.13F, -2.0F, 3.0F, 1.0F, 5.0F),
            PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition lap = root.addOrReplaceChild("lap", CubeListBuilder.create()
            .texOffs(90, 0).addBox(-4.0F, -3.0F, -4.0F, 8.0F, 3.0F, 7.0F)
            .texOffs(0, 10).addBox(-3.5F, -4.0F, -4.35F, 3.0F, 3.0F, 4.0F)
            .texOffs(14, 10).addBox(0.5F, -3.8F, -4.25F, 3.0F, 3.0F, 4.0F)
            .texOffs(28, 10).addBox(-2.0F, -3.5F, -4.52F, 4.0F, 3.0F, 2.0F)
            .texOffs(40, 10).addBox(-4.5F, -2.0F, 0.85F, 9.0F, 2.0F, 3.0F),
            PartPose.offset(0.0F, 23.4F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(64, 10).addBox(-3.0F, -6.0F, -1.5F, 6.0F, 7.0F, 4.0F)
            .texOffs(84, 10).addBox(-2.5F, -7.0F, -1.0F, 5.0F, 2.0F, 3.0F)
            .texOffs(100, 10).addBox(-3.5F, -6.5F, 1.0F, 7.0F, 7.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 20.5F, 1.0F, 0.226893F, 0.0F, 0.0F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create()
            .texOffs(0, 21).addBox(-3.0F, -5.0F, -1.0F, 6.0F, 5.0F, 4.0F)
            .texOffs(20, 21).addBox(-2.5F, -6.0F, -1.5F, 5.0F, 2.0F, 4.0F)
            .texOffs(38, 21).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 1.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.15708F, 0.0F, 0.0F));
        PartDefinition leftVeil = hood.addOrReplaceChild("leftVeil", CubeListBuilder.create()
            .texOffs(50, 21).addBox(-0.75F, -0.4F, -1.6F, 2.0F, 6.0F, 3.0F)
            .texOffs(60, 21).addBox(-0.45F, 4.0F, -1.42F, 1.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(2.6F, -4.6F, -0.5F, 0.0F, 0.0F, -0.069813F));
        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
            .texOffs(66, 21).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 3.0F),
            PartPose.offsetAndRotation(3.2F, -5.0F, -0.5F, -0.698132F, 0.0F, -0.122173F));
        PartDefinition leftHand = leftArm.addOrReplaceChild("leftHand", CubeListBuilder.create()
            .texOffs(76, 21).addBox(-0.85F, -0.4F, -1.15F, 2.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.366519F, 0.0F, 0.925025F));
        PartDefinition rightVeil = hood.addOrReplaceChild("rightVeil", CubeListBuilder.create()
            .texOffs(84, 21).addBox(-0.75F, -0.4F, -1.6F, 2.0F, 6.0F, 3.0F)
            .texOffs(94, 21).addBox(-0.45F, 4.0F, -1.42F, 1.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(-2.6F, -4.6F, -0.5F, 0.0F, 0.0F, 0.069813F));
        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
            .texOffs(100, 21).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 3.0F),
            PartPose.offsetAndRotation(-3.2F, -5.0F, -0.5F, -0.698132F, 0.0F, 0.122173F));
        PartDefinition rightHand = rightArm.addOrReplaceChild("rightHand", CubeListBuilder.create()
            .texOffs(110, 21).addBox(-0.85F, -0.4F, -1.15F, 2.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.366519F, 0.0F, -0.925025F));
        PartDefinition flame = hood.addOrReplaceChild("flame", CubeListBuilder.create()
            .texOffs(118, 21).addBox(-1.5F, -3.0F, -1.0F, 3.0F, 3.0F, 2.0F)
            .texOffs(0, 30).addBox(-0.55F, -4.5F, -0.8F, 1.0F, 2.0F, 1.0F),
            PartPose.offset(0.0F, -0.8F, -1.85F));
        PartDefinition tear = hood.addOrReplaceChild("tear", CubeListBuilder.create()
            .texOffs(4, 30).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
            PartPose.offset(-1.0F, -0.7F, -2.9F));
        PartDefinition trail = lap.addOrReplaceChild("trail", CubeListBuilder.create()
            .texOffs(8, 30).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 3.0F, 1.0F),
            PartPose.offset(-1.0F, -3.6F, -4.68F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
