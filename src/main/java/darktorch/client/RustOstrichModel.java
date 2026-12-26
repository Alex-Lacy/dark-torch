package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class RustOstrichModel extends EntityModel<LivingEntityRenderState> {
    public RustOstrichModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6F, -8F, -8F, 12F, 11F, 17F)
                .texOffs(58, 0).addBox(-5F, -9F, -6F, 10F, 5F, 13F)
                .texOffs(104, 0).addBox(-4F, -6F, 7F, 8F, 7F, 4F),
                PartPose.offset(0F, 4F, 1F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(128, 0).addBox(-4F, -3F, 0F, 8F, 6F, 7F)
                .texOffs(158, 0).addBox(-2F, -3.6F, 3F, 4F, 4F, 7F),
                PartPose.offsetAndRotation(0F, -5F, 8F, 0.69813F, 0.01745F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(180, 0).addBox(-3.5F, -4F, -4F, 7F, 7F, 8F)
                .texOffs(210, 0).addBox(-1.5F, -11F, -1.5F, 3F, 10F, 3F),
                PartPose.offsetAndRotation(0F, -3.65F, -7F, 0.45379F, 0F, 0F));
        PartDefinition upper = neck.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(222, 0).addBox(-1.5F, -11F, -1.5F, 3F, 12F, 3F),
                PartPose.offsetAndRotation(0F, -10F, 0F, -0.69813F, 0.01745F, 0F));
        neck.addOrReplaceChild("lantern", CubeListBuilder.create()
                .texOffs(234, 0).addBox(-2.5F, -2.5F, -3F, 5F, 5F, 5F)
                .texOffs(0, 28).addBox(-2F, -3.25F, -2.6F, 4F, 1F, 4F)
                .texOffs(16, 28).addBox(-2F, 2.25F, -2.6F, 4F, 1F, 4F),
                PartPose.offsetAndRotation(0F, -10F, -0.5F, -0.43633F, 0F, 0F));
        PartDefinition head = upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(32, 28).addBox(-3F, -4F, -4F, 6F, 5F, 7F)
                .texOffs(58, 28).addBox(-2.5F, -4.5F, -1F, 5F, 3F, 5F)
                .texOffs(78, 28).addBox(-2F, -2F, -8F, 4F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -10F, 0F, 0.29671F, 0F, 0F));
        head.addOrReplaceChild("bill", CubeListBuilder.create()
                .texOffs(96, 28).addBox(-1.5F, 0.05F, -4.5F, 3F, 1F, 5F),
                PartPose.offset(0F, 0F, -3F));
        head.addOrReplaceChild("tuft", CubeListBuilder.create()
                .texOffs(112, 28).addBox(-0.5F, -4F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, -4F, 1F, -0.87266F, 0F, 0.33161F));
        head.addOrReplaceChild("leftEye", CubeListBuilder.create()
                .texOffs(116, 28).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(2.5F, -3F, -3F, 0F, -0.38397F, 0F));
        body.addOrReplaceChild("leftWing", CubeListBuilder.create()
                .texOffs(128, 28).addBox(-2F, -2F, 0F, 4F, 8F, 12F)
                .texOffs(160, 28).addBox(-1.5F, -2.5F, 7F, 3F, 5F, 9F)
                .texOffs(184, 28).addBox(-1.5F, 3F, 9F, 3F, 4F, 6F),
                PartPose.offsetAndRotation(5F, -5F, -4F, -0.13963F, 0.15708F, -0.15708F));
        PartDefinition leftLeg = body.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(202, 28).addBox(-2F, -2F, -2.5F, 4F, 6F, 5F)
                .texOffs(220, 28).addBox(-1F, 3F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(3F, 0F, 0F, -0.5236F, 0F, -0.06981F));
        PartDefinition leftShin = leftLeg.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(228, 28).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F)
                .texOffs(240, 28).addBox(-1F, 0F, -1F, 2F, 12F, 2F),
                PartPose.offsetAndRotation(0F, 8F, 0F, 0.85521F, 0F, 0.06981F));
        leftShin.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-1.5F, -0.25F, -5F, 3F, 2F, 6F)
                .texOffs(18, 48).addBox(-1F, 0.4F, -7F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 12F, 0F, -0.33161F, 0F, 0F));
        head.addOrReplaceChild("rightEye", CubeListBuilder.create()
                .texOffs(28, 48).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(-2.5F, -3F, -3F, 0F, 0.38397F, 0F));
        body.addOrReplaceChild("rightWing", CubeListBuilder.create()
                .texOffs(40, 48).addBox(-2F, -2F, 0F, 4F, 8F, 12F)
                .texOffs(72, 48).addBox(-1.5F, -2.5F, 7F, 3F, 5F, 9F)
                .texOffs(96, 48).addBox(-1.5F, 3F, 9F, 3F, 4F, 6F),
                PartPose.offsetAndRotation(-5F, -5F, -4F, -0.13963F, -0.15708F, 0.15708F));
        PartDefinition rightLeg = body.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(114, 48).addBox(-2F, -2F, -2.5F, 4F, 6F, 5F)
                .texOffs(132, 48).addBox(-1F, 3F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(-3F, 0F, 0F, -0.5236F, 0F, 0.06981F));
        PartDefinition rightShin = rightLeg.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(140, 48).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F)
                .texOffs(152, 48).addBox(-1F, 0F, -1F, 2F, 12F, 2F),
                PartPose.offsetAndRotation(0F, 8F, 0F, 0.85521F, 0F, -0.06981F));
        rightShin.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(160, 48).addBox(-1.5F, -0.25F, -5F, 3F, 2F, 6F)
                .texOffs(178, 48).addBox(-1F, 0.4F, -7F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 12F, 0F, -0.33161F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
