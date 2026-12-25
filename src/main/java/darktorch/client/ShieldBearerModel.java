package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ShieldBearerModel extends EntityModel<LivingEntityRenderState> {
    public ShieldBearerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-5.0F, -2.0F, -3.0F, 10.0F, 3.0F, 6.0F),
            PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition body = hips.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(32, 0).addBox(-6.0F, -8.0F, -3.5F, 12.0F, 7.0F, 7.0F)
            .texOffs(70, 0).addBox(-4.5F, -10.0F, -4.0F, 9.0F, 3.0F, 8.0F)
            .texOffs(104, 0).addBox(-1.5F, -7.0F, -4.9F, 3.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(114, 0).addBox(-4.0F, -7.0F, -3.9F, 8.0F, 7.0F, 7.0F)
            .texOffs(144, 0).addBox(-3.5F, -8.0F, -3.0F, 7.0F, 2.0F, 6.0F)
            .texOffs(170, 0).addBox(-4.5F, -6.0F, 2.0F, 9.0F, 5.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition rightLeg = hips.addOrReplaceChild("rightLeg", CubeListBuilder.create()
            .texOffs(192, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F)
            .texOffs(208, 0).addBox(-2.5F, 0.12F, -2.88F, 5.0F, 5.0F, 6.0F),
            PartPose.offsetAndRotation(-3.3F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition rightShin = rightLeg.addOrReplaceChild("rightShin", CubeListBuilder.create()
            .texOffs(230, 0).addBox(-1.88F, -1.0F, -1.88F, 4.0F, 5.0F, 4.0F)
            .texOffs(0, 14).addBox(-2.5F, 3.8F, -3.55F, 5.0F, 2.0F, 6.0F)
            .texOffs(22, 14).addBox(-1.5F, -1.2F, -3.0F, 3.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition leftLeg = hips.addOrReplaceChild("leftLeg", CubeListBuilder.create()
            .texOffs(192, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F)
            .texOffs(208, 0).addBox(-2.5F, 0.12F, -2.88F, 5.0F, 5.0F, 6.0F),
            PartPose.offsetAndRotation(3.3F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition leftShin = leftLeg.addOrReplaceChild("leftShin", CubeListBuilder.create()
            .texOffs(230, 0).addBox(-1.88F, -1.0F, -1.88F, 4.0F, 5.0F, 4.0F)
            .texOffs(0, 14).addBox(-2.5F, 3.8F, -3.55F, 5.0F, 2.0F, 6.0F)
            .texOffs(22, 14).addBox(-1.5F, -1.2F, -3.0F, 3.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition train = body.addOrReplaceChild("train", CubeListBuilder.create()
            .texOffs(32, 14).addBox(-4.5F, 0.0F, -1.0F, 9.0F, 9.0F, 2.0F)
            .texOffs(54, 14).addBox(-2.5F, 1.0F, 0.9F, 5.0F, 10.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, -2.0F, 3.6F, 0.29671F, 0.0F, 0.0F));

        PartDefinition crest = body.addOrReplaceChild("crest", CubeListBuilder.create()
            .texOffs(66, 14).addBox(-2.0F, -2.0F, -1.5F, 4.0F, 5.0F, 3.0F),
            PartPose.offsetAndRotation(-3.0F, -7.85F, 4.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition ray0 = crest.addOrReplaceChild("ray0", CubeListBuilder.create()
            .texOffs(80, 14).addBox(-1.5F, -11.0F, -1.0F, 3.0F, 11.0F, 2.0F)
            .texOffs(90, 14).addBox(-1.0F, -12.0F, -1.5F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.40143F));

        PartDefinition ray1 = crest.addOrReplaceChild("ray1", CubeListBuilder.create()
            .texOffs(100, 14).addBox(-1.5F, -13.0F, -1.0F, 3.0F, 13.0F, 2.0F)
            .texOffs(90, 14).addBox(-1.0F, -14.0F, -1.5F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.55F, 0.0F, 0.0F, -0.75049F));

        PartDefinition ray2 = crest.addOrReplaceChild("ray2", CubeListBuilder.create()
            .texOffs(100, 14).addBox(-1.5F, -13.0F, -1.0F, 3.0F, 13.0F, 2.0F)
            .texOffs(90, 14).addBox(-1.0F, -14.0F, -1.5F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 1.1F, 0.0F, 0.0F, -1.09956F));

        PartDefinition ray3 = crest.addOrReplaceChild("ray3", CubeListBuilder.create()
            .texOffs(80, 14).addBox(-1.5F, -11.0F, -1.0F, 3.0F, 11.0F, 2.0F)
            .texOffs(90, 14).addBox(-1.0F, -12.0F, -1.5F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 1.65F, 0.0F, 0.0F, -1.44862F));

        PartDefinition freeArm = body.addOrReplaceChild("freeArm", CubeListBuilder.create()
            .texOffs(208, 0).addBox(-2.5F, -2.0F, -3.0F, 5.0F, 5.0F, 6.0F)
            .texOffs(110, 14).addBox(-1.5F, 2.0F, -2.0F, 3.0F, 5.0F, 4.0F),
            PartPose.offsetAndRotation(-8.0F, -7.0F, 0.0F, 0.20944F, 0.0F, 0.20944F));

        PartDefinition freeHand = freeArm.addOrReplaceChild("freeHand", CubeListBuilder.create()
            .texOffs(124, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F)
            .texOffs(140, 14).addBox(-2.5F, 3.0F, -2.5F, 5.0F, 2.0F, 5.0F)
            .texOffs(160, 14).addBox(-1.5F, 5.0F, -2.3F, 3.0F, 3.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.64577F, 0.0F, -0.17453F));

        PartDefinition guard = body.addOrReplaceChild("guard", CubeListBuilder.create()
            .texOffs(174, 14).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 5.0F, 6.0F)
            .texOffs(198, 14).addBox(-2.0F, -1.0F, -7.5F, 4.0F, 3.0F, 7.0F),
            PartPose.offsetAndRotation(8.0F, -7.0F, 0.0F, 0.5236F, 0.15708F, 0.0F));

        PartDefinition grip = guard.addOrReplaceChild("grip", CubeListBuilder.create()
            .texOffs(220, 14).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 5.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -9.0F, -0.5236F, 0.0F, 0.0F));

        PartDefinition shield = grip.addOrReplaceChild("shield", CubeListBuilder.create()
            .texOffs(0, 29).addBox(-8.5F, -9.0F, -4.5F, 17.0F, 22.0F, 3.0F)
            .texOffs(40, 29).addBox(-5.5F, -11.0F, -4.5F, 11.0F, 2.0F, 3.0F)
            .texOffs(68, 29).addBox(-2.5F, -12.0F, -4.5F, 5.0F, 1.0F, 3.0F)
            .texOffs(84, 29).addBox(-3.5F, -4.0F, -6.0F, 7.0F, 7.0F, 2.0F)
            .texOffs(102, 29).addBox(-2.5F, -3.0F, -7.0F, 5.0F, 5.0F, 1.0F)
            .texOffs(114, 29).addBox(-1.0F, 3.0F, -5.5F, 2.0F, 9.0F, 1.0F)
            .texOffs(120, 29).addBox(-9.0F, 12.6F, -5.0F, 18.0F, 1.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.08727F, 0.0F));

        PartDefinition rightRim = shield.addOrReplaceChild("rightRim", CubeListBuilder.create()
            .texOffs(164, 29).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 22.0F, 4.0F)
            .texOffs(176, 29).addBox(-1.5F, -1.0F, -2.5F, 3.0F, 4.0F, 5.0F),
            PartPose.offsetAndRotation(-9.0F, -9.15F, -3.12F, 0.0F, 0.0F, 0.0F));

        PartDefinition leftRim = shield.addOrReplaceChild("leftRim", CubeListBuilder.create()
            .texOffs(164, 29).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 22.0F, 4.0F)
            .texOffs(176, 29).addBox(-1.5F, -1.0F, -2.5F, 3.0F, 4.0F, 5.0F),
            PartPose.offsetAndRotation(9.0F, -9.15F, -3.12F, 0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 256, 128);
    }
}
