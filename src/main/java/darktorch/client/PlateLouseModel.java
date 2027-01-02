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
                        .texOffs(0, 0).addBox(-3F, -1F, -4F, 6F, 2F, 9F)
                        .texOffs(30, 0).addBox(-3.5F, -1.65F, -3.5F, 7F, 1F, 8F)
                        .texOffs(0, 11).addBox(-3F, -2.45F, -3F, 6F, 1F, 7F)
                        .texOffs(26, 11).addBox(-2.5F, -2.7F, 0.6F, 1F, 1F, 3F)
                        .texOffs(34, 11).addBox(-2F, -0.6F, 4.2F, 4F, 1F, 1F),
                PartPose.offset(0F, 21.9F, 0F));
        PartDefinition head = thorax.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(44, 11).addBox(-2F, -0.85F, -1.9F, 4F, 2F, 2F),
                PartPose.offset(0F, 0F, -3.7F));
        head.addOrReplaceChild("leftPalp",
                CubeListBuilder.create()
                        .texOffs(56, 11).addBox(-0.5F, -0.45F, -0.95F, 1F, 1F, 1F),
                PartPose.offset(1F, 0.65F, -1.55F));
        root.addOrReplaceChild("leftLeg0",
                CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-0.25F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(8, 19).addBox(1.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(2.6F, 22F, -3F, 0F, 0.4189F, 0F));
        root.addOrReplaceChild("leftLeg1",
                CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-0.25F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(8, 19).addBox(1.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(2.6F, 22F, -0.85F, 0F, 0.1396F, 0F));
        root.addOrReplaceChild("leftLeg2",
                CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-0.25F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(8, 19).addBox(1.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(2.6F, 22F, 1.3F, 0F, -0.1396F, 0F));
        root.addOrReplaceChild("leftLeg3",
                CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-0.25F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(8, 19).addBox(1.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(2.6F, 22F, 3.45F, 0F, -0.4189F, 0F));
        head.addOrReplaceChild("rightPalp",
                CubeListBuilder.create()
                        .texOffs(56, 11).addBox(-0.5F, -0.45F, -0.95F, 1F, 1F, 1F),
                PartPose.offset(-1F, 0.65F, -1.55F));
        root.addOrReplaceChild("rightLeg0",
                CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-2.75F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(8, 19).addBox(-2.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-2.6F, 22F, -3F, 0F, -0.4189F, 0F));
        root.addOrReplaceChild("rightLeg1",
                CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-2.75F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(8, 19).addBox(-2.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-2.6F, 22F, -0.85F, 0F, -0.1396F, 0F));
        root.addOrReplaceChild("rightLeg2",
                CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-2.75F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(8, 19).addBox(-2.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-2.6F, 22F, 1.3F, 0F, 0.1396F, 0F));
        root.addOrReplaceChild("rightLeg3",
                CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-2.75F, -0.45F, -0.5F, 3F, 1F, 1F)
                        .texOffs(8, 19).addBox(-2.7F, 0F, -0.49F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-2.6F, 22F, 3.45F, 0F, 0.4189F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
