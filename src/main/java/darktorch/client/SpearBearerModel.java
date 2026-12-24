package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SpearBearerModel extends EntityModel<LivingEntityRenderState> {
    public SpearBearerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-5.0F, -2.0F, -3.0F, 10.0F, 3.0F, 6.0F),
            PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition body = hips.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(32, 0).addBox(-4.0F, -10.0F, -2.5F, 8.0F, 9.0F, 5.0F)
            .texOffs(58, 0).addBox(-4.5F, -12.0F, -4.0F, 9.0F, 3.0F, 8.0F)
            .texOffs(92, 0).addBox(-1.5F, -9.0F, -4.9F, 3.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(102, 0).addBox(-4.0F, -7.0F, -3.9F, 8.0F, 7.0F, 7.0F)
            .texOffs(132, 0).addBox(-3.5F, -8.0F, -3.0F, 7.0F, 2.0F, 6.0F)
            .texOffs(158, 0).addBox(-4.5F, -6.0F, 2.0F, 9.0F, 5.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition rightLeg = hips.addOrReplaceChild("rightLeg", CubeListBuilder.create()
            .texOffs(180, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F)
            .texOffs(196, 0).addBox(-2.5F, 0.12F, -2.88F, 5.0F, 5.0F, 6.0F),
            PartPose.offsetAndRotation(-2.65F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition rightShin = rightLeg.addOrReplaceChild("rightShin", CubeListBuilder.create()
            .texOffs(218, 0).addBox(-1.88F, -1.0F, -1.88F, 4.0F, 8.0F, 4.0F)
            .texOffs(234, 0).addBox(-2.5F, 6.8F, -3.55F, 5.0F, 2.0F, 6.0F)
            .texOffs(0, 14).addBox(-1.5F, -1.2F, -3.0F, 3.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition leftLeg = hips.addOrReplaceChild("leftLeg", CubeListBuilder.create()
            .texOffs(180, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F)
            .texOffs(196, 0).addBox(-2.5F, 0.12F, -2.88F, 5.0F, 5.0F, 6.0F),
            PartPose.offsetAndRotation(2.65F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition leftShin = leftLeg.addOrReplaceChild("leftShin", CubeListBuilder.create()
            .texOffs(218, 0).addBox(-1.88F, -1.0F, -1.88F, 4.0F, 8.0F, 4.0F)
            .texOffs(234, 0).addBox(-2.5F, 6.8F, -3.55F, 5.0F, 2.0F, 6.0F)
            .texOffs(0, 14).addBox(-1.5F, -1.2F, -3.0F, 3.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition train = body.addOrReplaceChild("train", CubeListBuilder.create()
            .texOffs(10, 14).addBox(-4.5F, 0.0F, -1.0F, 9.0F, 14.0F, 2.0F)
            .texOffs(32, 14).addBox(-2.5F, 1.0F, 0.9F, 5.0F, 15.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, -2.0F, 3.6F, 0.29671F, 0.0F, 0.0F));

        PartDefinition crest = body.addOrReplaceChild("crest", CubeListBuilder.create()
            .texOffs(44, 14).addBox(-2.0F, -2.0F, -1.5F, 4.0F, 5.0F, 3.0F),
            PartPose.offsetAndRotation(3.0F, -9.85F, 4.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition ray0 = crest.addOrReplaceChild("ray0", CubeListBuilder.create()
            .texOffs(58, 14).addBox(-1.5F, -11.0F, -1.0F, 3.0F, 11.0F, 2.0F)
            .texOffs(68, 14).addBox(-1.0F, -12.0F, -1.5F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.17453F));

        PartDefinition ray1 = crest.addOrReplaceChild("ray1", CubeListBuilder.create()
            .texOffs(78, 14).addBox(-1.5F, -12.0F, -1.0F, 3.0F, 12.0F, 2.0F)
            .texOffs(68, 14).addBox(-1.0F, -13.0F, -1.5F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.55F, 0.0F, 0.0F, 0.5236F));

        PartDefinition ray2 = crest.addOrReplaceChild("ray2", CubeListBuilder.create()
            .texOffs(78, 14).addBox(-1.5F, -12.0F, -1.0F, 3.0F, 12.0F, 2.0F)
            .texOffs(68, 14).addBox(-1.0F, -13.0F, -1.5F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 1.1F, 0.0F, 0.0F, 0.87266F));

        PartDefinition ray3 = crest.addOrReplaceChild("ray3", CubeListBuilder.create()
            .texOffs(88, 14).addBox(-1.5F, -10.0F, -1.0F, 3.0F, 10.0F, 2.0F)
            .texOffs(68, 14).addBox(-1.0F, -11.0F, -1.5F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 1.65F, 0.0F, 0.0F, 1.22173F));

        PartDefinition freeArm = body.addOrReplaceChild("freeArm", CubeListBuilder.create()
            .texOffs(196, 0).addBox(-2.5F, -2.0F, -3.0F, 5.0F, 5.0F, 6.0F)
            .texOffs(98, 14).addBox(-1.5F, 2.0F, -2.0F, 3.0F, 5.0F, 4.0F),
            PartPose.offsetAndRotation(6.0F, -9.0F, 0.0F, 0.20944F, 0.0F, -0.20944F));

        PartDefinition freeHand = freeArm.addOrReplaceChild("freeHand", CubeListBuilder.create()
            .texOffs(112, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F)
            .texOffs(128, 14).addBox(-2.5F, 3.0F, -2.5F, 5.0F, 2.0F, 5.0F)
            .texOffs(148, 14).addBox(-1.5F, 5.0F, -2.3F, 3.0F, 3.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.64577F, 0.0F, 0.17453F));

        PartDefinition guard = body.addOrReplaceChild("guard", CubeListBuilder.create()
            .texOffs(162, 14).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 5.0F, 5.0F)
            .texOffs(182, 14).addBox(-1.5F, -1.0F, -7.5F, 3.0F, 3.0F, 7.0F),
            PartPose.offsetAndRotation(-8.0F, -9.0F, 0.0F, 0.73304F, 0.0F, 0.0F));

        PartDefinition grip = guard.addOrReplaceChild("grip", CubeListBuilder.create()
            .texOffs(202, 14).addBox(-2.0F, -1.0F, -5.0F, 4.0F, 4.0F, 6.0F)
            .texOffs(222, 14).addBox(-2.5F, -2.2F, -6.0F, 5.0F, 5.0F, 2.0F)
            .texOffs(236, 14).addBox(-2.0F, -1.0F, -8.5F, 4.0F, 4.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, -1.88496F, 0.0F, 0.0F));

        PartDefinition spear = grip.addOrReplaceChild("spear", CubeListBuilder.create()
            .texOffs(0, 30).addBox(-1.0F, -1.0F, -14.0F, 2.0F, 2.0F, 28.0F)
            .texOffs(60, 30).addBox(-1.5F, -1.5F, 12.5F, 3.0F, 3.0F, 3.0F)
            .texOffs(72, 30).addBox(-1.5F, -1.5F, -15.0F, 3.0F, 3.0F, 4.0F)
            .texOffs(86, 30).addBox(-2.5F, -0.5F, -21.0F, 5.0F, 1.0F, 6.0F)
            .texOffs(108, 30).addBox(-1.5F, -1.0F, -24.0F, 3.0F, 2.0F, 4.0F)
            .texOffs(122, 30).addBox(-0.5F, -0.5F, -26.5F, 1.0F, 1.0F, 3.0F)
            .texOffs(130, 30).addBox(-0.5F, -1.6F, -22.0F, 1.0F, 1.0F, 8.0F),
            PartPose.offsetAndRotation(-1.7F, 1.0F, -7.0F, 0.31416F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 256, 128);
    }
}
