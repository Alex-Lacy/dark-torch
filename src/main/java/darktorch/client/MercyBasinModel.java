package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class MercyBasinModel extends EntityModel<LivingEntityRenderState> {
    public MercyBasinModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition plinth = root.addOrReplaceChild("plinth", CubeListBuilder.create()
            .texOffs(0, 19).addBox(-19F, 15F, -7F, 38F, 2F, 14F)
            .texOffs(0, 0).addBox(-20F, 12F, -8F, 20F, 3F, 16F)
            .texOffs(64, 50).addBox(0F, 12F, 5F, 12F, 3F, 3F)
            .texOffs(68, 39).addBox(0F, 14.5F, -5F, 12F, 1F, 10F)
            .texOffs(56, 0).addBox(0F, 12F, -8F, 4F, 3F, 3F)
            .texOffs(56, 0).addBox(8F, 12F, -8F, 4F, 3F, 3F)
            .texOffs(108, 0).addBox(4F, 13F, -8F, 4F, 2F, 3F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        root.addOrReplaceChild("back", CubeListBuilder.create()
            .texOffs(0, 35).addBox(-18F, -11F, 0F, 36F, 11F, 3F)
            .texOffs(0, 61).addBox(-20F, -13F, -1F, 40F, 2F, 5F)
            .texOffs(94, 0).addBox(-19.85F, -12F, -0.5F, 3F, 13F, 4F)
            .texOffs(94, 0).addBox(16.85F, -12F, -0.5F, 3F, 13F, 4F),
            PartPose.offsetAndRotation(0F, 13F, 7F, -0.139626F, 0F, 0F));

        root.addOrReplaceChild("water", CubeListBuilder.create()
            .texOffs(0, 49).addBox(-6F, -1F, -5F, 12F, 1F, 10F),
            PartPose.offsetAndRotation(6F, 13.8F, 0F, 0F, 0F, 0F));

        root.addOrReplaceChild("ring1", CubeListBuilder.create()
            .texOffs(34, 50).addBox(-5F, -1F, -5F, 10F, 1F, 10F),
            PartPose.offsetAndRotation(6F, 15.73F, 0F, 0F, 0F, 0F));

        root.addOrReplaceChild("ring2", CubeListBuilder.create()
            .texOffs(34, 50).addBox(-5F, -1F, -5F, 10F, 1F, 10F),
            PartPose.offsetAndRotation(6F, 15.76F, 0F, 0F, 0F, 0F));

        PartDefinition spill = root.addOrReplaceChild("spill", CubeListBuilder.create()
            .texOffs(108, 5).addBox(-1.5F, -1F, -4F, 3F, 1F, 4F),
            PartPose.offsetAndRotation(6F, 13.81F, -5F, 0F, 0F, 0F));

        spill.addOrReplaceChild("fall", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-1F, 0F, -0.5F, 2F, 11F, 1F),
            PartPose.offsetAndRotation(0F, -0.8F, -3.6F, 0F, 0F, 0F));

        root.addOrReplaceChild("drop", CubeListBuilder.create()
            .texOffs(6, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F),
            PartPose.offsetAndRotation(6F, -6F, 0F, 0F, 0F, 0F));

        plinth.addOrReplaceChild("stoneBlock0", CubeListBuilder.create()
            .texOffs(104, 29).addBox(0F, 0F, 0F, 8F, 14F, 2F),
            PartPose.offsetAndRotation(-16F, 24F, -7F, 1.5707964F, 0F, 0F));

        plinth.addOrReplaceChild("stoneBlock1", CubeListBuilder.create()
            .texOffs(103, 12).addBox(0F, 0F, 0F, 6F, 12F, 5F),
            PartPose.offsetAndRotation(-15F, 22F, -6F, 1.5707964F, 0F, 0F));

        plinth.addOrReplaceChild("stoneBlock2", CubeListBuilder.create()
            .texOffs(104, 29).addBox(0F, 0F, 0F, 8F, 14F, 2F),
            PartPose.offsetAndRotation(8F, 24F, -7F, 1.5707964F, 0F, 0F));

        plinth.addOrReplaceChild("stoneBlock3", CubeListBuilder.create()
            .texOffs(103, 12).addBox(0F, 0F, 0F, 6F, 12F, 5F),
            PartPose.offsetAndRotation(9F, 22F, -6F, 1.5707964F, 0F, 0F));

        plinth.addOrReplaceChild("stoneBlock6", CubeListBuilder.create()
            .texOffs(72, 0).addBox(0F, 0F, 0F, 8F, 16F, 3F),
            PartPose.offsetAndRotation(12F, 15F, -8F, 1.5707964F, 0F, 0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
