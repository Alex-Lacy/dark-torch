package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PlateLouseModel extends EntityModel<LivingEntityRenderState> {
    public PlateLouseModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition thorax = root.addOrReplaceChild("thorax",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3F, -1.55F, -3F, 6F, 3F, 7F),
                PartPose.offset(0F, 22F, 0F));
        thorax.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(26, 0).addBox(-2F, -0.43F, -1.96F, 4F, 2F, 2F),
                PartPose.offset(0F, 0F, -3F));
        root.addOrReplaceChild("breastplate",
                CubeListBuilder.create()
                        .texOffs(0, 10).addBox(-4.5F, -1F, -2.6F, 9F, 2F, 7F)
                        .texOffs(32, 10).addBox(-4.46F, -1.06F, -4.55F, 3F, 2F, 2F)
                        .texOffs(32, 10).addBox(1.46F, -1.06F, -4.55F, 3F, 2F, 2F)
                        .texOffs(42, 10).addBox(-1.5F, -1.01F, -3.53F, 3F, 2F, 1F)
                        .texOffs(0, 19).addBox(-3.5F, -1.77F, -1.96F, 7F, 1F, 5F)
                        .texOffs(24, 19).addBox(-0.5F, -2.21F, -1.5F, 1F, 1F, 5F)
                        .texOffs(36, 19).addBox(-3.5F, -1.12F, 4.2F, 7F, 2F, 1F)
                        .texOffs(52, 19).addBox(-3.98F, -1.4F, -4.45F, 2F, 1F, 2F)
                        .texOffs(52, 19).addBox(1.98F, -1.4F, -4.45F, 2F, 1F, 2F)
                        .texOffs(0, 25).addBox(-1.5F, -1.54F, -2.87F, 3F, 1F, 1F),
                PartPose.offset(0F, 21F, 0F));
        root.addOrReplaceChild("leftFeeler",
                CubeListBuilder.create()
                        .texOffs(8, 25).addBox(-0.5F, -0.5F, -2.57F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(0.85F, 22.83F, -3.48F, 0.0873F, -0.384F, 0F));
        thorax.addOrReplaceChild("leftLeg0",
                CubeListBuilder.create()
                        .texOffs(16, 25).addBox(-0.25F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(24, 25).addBox(1.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(2.9F, 0F, -3F, 0F, 0.4189F, 0F));
        thorax.addOrReplaceChild("leftLeg1",
                CubeListBuilder.create()
                        .texOffs(16, 25).addBox(-0.25F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(24, 25).addBox(1.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(2.9F, 0F, -0.85F, 0F, 0.1396F, 0F));
        thorax.addOrReplaceChild("leftLeg2",
                CubeListBuilder.create()
                        .texOffs(16, 25).addBox(-0.25F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(24, 25).addBox(1.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(2.9F, 0F, 1.3F, 0F, -0.1396F, 0F));
        thorax.addOrReplaceChild("leftLeg3",
                CubeListBuilder.create()
                        .texOffs(16, 25).addBox(-0.25F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(24, 25).addBox(1.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(2.9F, 0F, 3.45F, 0F, -0.4189F, 0F));
        root.addOrReplaceChild("rightFeeler",
                CubeListBuilder.create()
                        .texOffs(8, 25).addBox(-0.5F, -0.5F, -2.57F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(-0.85F, 22.83F, -3.48F, 0.0873F, 0.384F, 0F));
        thorax.addOrReplaceChild("rightLeg0",
                CubeListBuilder.create()
                        .texOffs(16, 25).addBox(-2.75F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(24, 25).addBox(-2.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-2.9F, 0F, -3F, 0F, -0.4189F, 0F));
        thorax.addOrReplaceChild("rightLeg1",
                CubeListBuilder.create()
                        .texOffs(16, 25).addBox(-2.75F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(24, 25).addBox(-2.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-2.9F, 0F, -0.85F, 0F, -0.1396F, 0F));
        thorax.addOrReplaceChild("rightLeg2",
                CubeListBuilder.create()
                        .texOffs(16, 25).addBox(-2.75F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(24, 25).addBox(-2.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-2.9F, 0F, 1.3F, 0F, 0.1396F, 0F));
        thorax.addOrReplaceChild("rightLeg3",
                CubeListBuilder.create()
                        .texOffs(16, 25).addBox(-2.75F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(24, 25).addBox(-2.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-2.9F, 0F, 3.45F, 0F, 0.4189F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
