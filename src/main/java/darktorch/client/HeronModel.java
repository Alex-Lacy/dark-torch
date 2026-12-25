package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HeronModel extends EntityModel<LivingEntityRenderState> {
    public HeronModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -3F, -5F, 6F, 6F, 11F)
                .texOffs(34, 0).addBox(-2.5F, -2.5F, -6F, 5F, 6F, 6F)
                .texOffs(56, 0).addBox(-2F, -2.6F, 5.5F, 4F, 3F, 5F),
                PartPose.offset(0F, 10F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-1.5F, -7.5F, -1.5F, 3F, 8F, 3F),
                PartPose.offsetAndRotation(0F, -1F, -5F, -0.4363F, 0F, 0F));
        PartDefinition throat = neck.addOrReplaceChild("throat", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-1F, -8.4F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -7F, 0F, 1.0472F, 0F, 0F));
        PartDefinition head = throat.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-2F, -2F, -3F, 4F, 4F, 6F)
                .texOffs(0, 17).addBox(-1.5F, -2.55F, -2.4F, 3F, 1F, 5F)
                .texOffs(16, 17).addBox(-1F, -0.55F, -9F, 2F, 2F, 6F)
                .texOffs(32, 17).addBox(-0.5F, -0.45F, -12F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, -8F, 0F, -0.6109F, 0F, 0F));
        head.addOrReplaceChild("plume", CubeListBuilder.create()
                .texOffs(42, 17).addBox(-1F, 0F, 0F, 2F, 1F, 5F)
                .texOffs(56, 17).addBox(-0.5F, 0.12F, 4.8F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(0F, -1.5F, 2F, -0.16F, 0F, 0F));
        PartDefinition leftLeg = body.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(64, 17).addBox(-1F, -1F, -1F, 2F, 5F, 2F)
                .texOffs(72, 17).addBox(-0.5F, 3.5F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(1.62F, 1F, 1F));
        PartDefinition leftShin = leftLeg.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(76, 17).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                PartPose.offset(0F, 6.5F, 0F));
        leftShin.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(80, 17).addBox(-1F, 0F, -2.9F, 2F, 1F, 4F),
                PartPose.offset(0F, 5.5F, 0F));
        PartDefinition leftWing = body.addOrReplaceChild("leftWing", CubeListBuilder.create()
                .texOffs(92, 17).addBox(-0.3F, -0.9F, -2F, 8F, 2F, 6F)
                .texOffs(0, 25).addBox(1F, -0.5F, 3.8F, 6F, 1F, 1F),
                PartPose.offsetAndRotation(3.18F, -0.7F, -3.9F, -1.5708F, -1.5708F, 0F));
        leftWing.addOrReplaceChild("leftFan", CubeListBuilder.create()
                .texOffs(14, 25).addBox(-0.25F, -0.6F, -1.8F, 5F, 1F, 5F)
                .texOffs(34, 25).addBox(4.6F, -0.48F, -1.6F, 2F, 1F, 2F)
                .texOffs(42, 25).addBox(4.55F, -0.45F, 0.5F, 1F, 1F, 2F),
                PartPose.offset(7.6F, 0F, 0F));
        PartDefinition rightLeg = body.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(64, 17).addBox(-1F, -1F, -1F, 2F, 5F, 2F)
                .texOffs(72, 17).addBox(-0.5F, 3.5F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-1.62F, 1F, 1F));
        PartDefinition rightShin = rightLeg.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(76, 17).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                PartPose.offset(0F, 6.5F, 0F));
        rightShin.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(80, 17).addBox(-1F, 0F, -2.9F, 2F, 1F, 4F),
                PartPose.offset(0F, 5.5F, 0F));
        PartDefinition rightWing = body.addOrReplaceChild("rightWing", CubeListBuilder.create()
                .texOffs(92, 17).addBox(-7.7F, -0.9F, -2F, 8F, 2F, 6F)
                .texOffs(0, 25).addBox(-7F, -0.5F, 3.8F, 6F, 1F, 1F),
                PartPose.offsetAndRotation(-3.18F, -0.7F, -3.9F, -1.5708F, 1.5708F, 0F));
        rightWing.addOrReplaceChild("rightFan", CubeListBuilder.create()
                .texOffs(14, 25).addBox(-4.75F, -0.6F, -1.8F, 5F, 1F, 5F)
                .texOffs(34, 25).addBox(-6.6F, -0.48F, -1.6F, 2F, 1F, 2F)
                .texOffs(42, 25).addBox(-5.55F, -0.45F, 0.5F, 1F, 1F, 2F),
                PartPose.offset(-7.6F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
