package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PassengerModel extends EntityModel<LivingEntityRenderState> {
    public PassengerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("pack", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-3.5F, -8F, -2.5F, 7F, 8F, 5F)
                .texOffs(24, 32).addBox(-3F, -7.7F, -3.15F, 6F, 5F, 1F)
                .texOffs(38, 32).addBox(-4.5F, -10F, -1.8F, 9F, 3F, 3F)
                .texOffs(14, 38).addBox(-2.5F, -3.1F, -3.5F, 5F, 3F, 2F),
                PartPose.offsetAndRotation(-13.2F, 24F, 4.4F, 0F, 0.15708F, 0F));

        PartDefinition seat = root.addOrReplaceChild("seat", CubeListBuilder.create()
                .texOffs(8, 15).addBox(-4F, -1F, -2F, 8F, 3F, 4F),
                PartPose.offset(0F, 21.8F, 2F));

        PartDefinition chest = seat.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1F, -13F, -1F, 2F, 13F, 2F)
                .texOffs(8, 22).addBox(-4.5F, -11F, -2.5F, 9F, 2F, 5F)
                .texOffs(36, 25).addBox(-4F, -8F, -2.5F, 8F, 2F, 5F)
                .texOffs(0, 29).addBox(-3.5F, -5F, -2.5F, 7F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.10472F, 0F, 0F));

        chest.addOrReplaceChild("skull", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-4F, -7F, -4F, 8F, 7F, 8F)
                .texOffs(38, 38).addBox(-3F, -0.1F, -4.25F, 6F, 1F, 3F),
                PartPose.offsetAndRotation(0F, -12F, 0F, -0.13963F, -0.17453F, 0.06981F));

        PartDefinition leftThigh = seat.addOrReplaceChild("leftThigh", CubeListBuilder.create()
                .texOffs(40, 13).addBox(-1F, 0F, -1F, 2F, 10F, 2F),
                PartPose.offsetAndRotation(2.8F, 0F, -1F, -2.33874F, 0F, -0.10472F));

        PartDefinition leftShin = leftThigh.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(48, 13).addBox(-1.05F, -0.5F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 1.95477F, 0F, 0F));

        leftShin.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-1.5F, -1.46F, -3F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 8.4F, 0F, 0.38397F, 0F, 0F));

        PartDefinition leftArm = chest.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(56, 13).addBox(-1F, -1F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(5.2F, -10F, 0F, -0.62832F, 0F, -0.13963F));

        leftArm.addOrReplaceChild("leftElbow", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-0.96F, -0.5F, -1F, 2F, 6F, 2F)
                .texOffs(28, 38).addBox(-1F, 5.4F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 6F, 0F, -0.85521F, 0F, 0.36652F));

        PartDefinition rightThigh = seat.addOrReplaceChild("rightThigh", CubeListBuilder.create()
                .texOffs(40, 13).addBox(-1F, 0F, -1F, 2F, 10F, 2F),
                PartPose.offsetAndRotation(-2.8F, 0F, -1F, -2.33874F, 0F, 0.10472F));

        PartDefinition rightShin = rightThigh.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(48, 13).addBox(-1.05F, -0.5F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 1.95477F, 0F, 0F));

        rightShin.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-1.5F, -1.46F, -3F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 8.4F, 0F, 0.38397F, 0F, 0F));

        PartDefinition rightArm = chest.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(56, 13).addBox(-1F, -1F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(-5.2F, -10F, 0F, -0.62832F, 0F, 0.13963F));

        rightArm.addOrReplaceChild("rightElbow", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-0.96F, -0.5F, -1F, 2F, 6F, 2F)
                .texOffs(28, 38).addBox(-1F, 5.4F, -1.5F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 6F, 0F, -0.85521F, 0F, -0.36652F));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
