package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class FurnaceGhastModel extends EntityModel<LivingEntityRenderState> {
    public FurnaceGhastModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0.0F, 8.2F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -5.0F, -7.0F, 16.0F, 9.0F, 14.0F)
                .texOffs(0, 23).addBox(-6.0F, -7.0F, -5.0F, 12.0F, 2.0F, 10.0F)
                .texOffs(60, 0).addBox(-7.0F, 4.0F, -6.0F, 14.0F, 2.0F, 12.0F)
                .texOffs(0, 35).addBox(-5.0F, 6.0F, -4.0F, 10.0F, 2.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition vent = head.addOrReplaceChild("vent", CubeListBuilder.create(),
                PartPose.offset(0.0F, -7.0F, 0.0F));
        vent.addOrReplaceChild("chimney", CubeListBuilder.create()
                .texOffs(36, 35).addBox(-4.0F, -4.0F, -3.0F, 8.0F, 4.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        vent.addOrReplaceChild("lid", CubeListBuilder.create()
                .texOffs(44, 23).addBox(-6.0F, -6.0F, -5.0F, 12.0F, 2.0F, 10.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        vent.addOrReplaceChild("grate", CubeListBuilder.create()
                .texOffs(82, 35).addBox(-4.0F, -6.25F, -3.0F, 8.0F, 1.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition mouth = head.addOrReplaceChild("mouth", CubeListBuilder.create(),
                PartPose.offset(0.0F, 1.0F, -7.0F));
        mouth.addOrReplaceChild("throat", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-5.0F, -2.0F, -1.0F, 10.0F, 4.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        mouth.addOrReplaceChild("upperJaw", CubeListBuilder.create()
                .texOffs(98, 45).addBox(-6.0F, -3.0F, -1.5F, 12.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        mouth.addOrReplaceChild("lowerJaw", CubeListBuilder.create()
                .texOffs(98, 45).addBox(-6.0F, 2.0F, -1.5F, 12.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("weight", CubeListBuilder.create()
                .texOffs(50, 45).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(24, 45).addBox(-2.0F, 3.0F, -2.0F, 4.0F, 2.0F, 4.0F)
                .texOffs(0, 51).addBox(-1.0F, 5.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        head.addOrReplaceChild("leftFlue", CubeListBuilder.create()
                .texOffs(88, 23).addBox(-1.5F, -6.0F, -2.0F, 3.0F, 7.0F, 4.0F)
                .texOffs(110, 35).addBox(-2.0F, -7.0F, -2.5F, 4.0F, 2.0F, 5.0F)
                .texOffs(58, 45).addBox(-1.0F, -9.0F, -1.5F, 2.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(8.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.29671F));

        PartDefinition leftTail = head.addOrReplaceChild("leftTail", CubeListBuilder.create()
                .texOffs(64, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(90, 45).addBox(-1.0F, 6.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(3.6F, 5.0F, 4.6F, 0.50615F, 0.0F, -0.22689F));

        leftTail.addOrReplaceChild("leftTip", CubeListBuilder.create()
                .texOffs(68, 45).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(16, 51).addBox(-0.5F, 3.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.43633F, 0.0F, 0.0F));

        PartDefinition leftCord = head.addOrReplaceChild("leftCord", CubeListBuilder.create()
                .texOffs(72, 35).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 5.0F, 3.0F)
                .texOffs(76, 45).addBox(-1.5F, 5.0F, -2.0F, 3.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(5.0F, 5.0F, -2.6F, 0.0F, 0.0F, -0.36652F));

        leftCord.addOrReplaceChild("leftCurl", CubeListBuilder.create()
                .texOffs(40, 45).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 3.0F, 3.0F)
                .texOffs(8, 51).addBox(-1.0F, 3.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.83776F));

        head.addOrReplaceChild("rightFlue", CubeListBuilder.create()
                .texOffs(88, 23).addBox(-1.5F, -6.0F, -2.0F, 3.0F, 7.0F, 4.0F)
                .texOffs(110, 35).addBox(-2.0F, -7.0F, -2.5F, 4.0F, 2.0F, 5.0F)
                .texOffs(58, 45).addBox(-1.0F, -9.0F, -1.5F, 2.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(-8.0F, 1.0F, 1.0F, 0.0F, 0.0F, -0.29671F));

        PartDefinition rightTail = head.addOrReplaceChild("rightTail", CubeListBuilder.create()
                .texOffs(64, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(90, 45).addBox(-1.0F, 6.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-3.6F, 5.0F, 4.6F, 0.50615F, 0.0F, 0.22689F));

        rightTail.addOrReplaceChild("rightTip", CubeListBuilder.create()
                .texOffs(68, 45).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(16, 51).addBox(-0.5F, 3.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.43633F, 0.0F, 0.0F));

        PartDefinition rightCord = head.addOrReplaceChild("rightCord", CubeListBuilder.create()
                .texOffs(72, 35).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 5.0F, 3.0F)
                .texOffs(76, 45).addBox(-1.5F, 5.0F, -2.0F, 3.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(-5.0F, 5.0F, -2.6F, 0.0F, 0.0F, 0.36652F));

        rightCord.addOrReplaceChild("rightCurl", CubeListBuilder.create()
                .texOffs(40, 45).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 3.0F, 3.0F)
                .texOffs(8, 51).addBox(-1.0F, 3.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, -0.83776F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
