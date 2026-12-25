package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GlimmerBeetleModel extends EntityModel<LivingEntityRenderState> {
    public GlimmerBeetleModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2F, -1F, -3F, 4F, 2F, 6F)
                .texOffs(20, 0).addBox(-1.5F, -1.4F, -4.8F, 3F, 2F, 2F)
                .texOffs(30, 0).addBox(-2.5F, -2F, -3.1F, 5F, 2F, 2F),
                PartPose.offset(0F, 21F, 0F));
        PartDefinition rightCase = body.addOrReplaceChild("rightCase", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(-1.51F, -1F, 1.45F, 0F, 0F, -0.15708F));
        PartDefinition rightFeeler = body.addOrReplaceChild("rightFeeler", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F)
                .texOffs(68, 0).addBox(-0.51F, -1.35F, -3.1F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-1F, -1F, -4.5F, -0.5236F, 0.48869F, 0F));
        PartDefinition rightLeg0 = body.addOrReplaceChild("rightLeg0", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(-1.8F, 0.45F, -2F, 0F, -0.64577F, -0.5236F));
        PartDefinition rightLeg1 = body.addOrReplaceChild("rightLeg1", CubeListBuilder.create()
                .texOffs(82, 0).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(-1.8F, 0.45F, 0F, 0F, 0F, -0.5236F));
        PartDefinition rightLeg2 = body.addOrReplaceChild("rightLeg2", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-5F, -0.5F, -0.5F, 5F, 1F, 1F),
                PartPose.offsetAndRotation(-1.8F, 0.45F, 2F, 0F, 0.69813F, -0.40143F));
        PartDefinition leftCase = body.addOrReplaceChild("leftCase", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(1.51F, -1F, 1.45F, 0F, 0F, 0.15708F));
        PartDefinition leftFeeler = body.addOrReplaceChild("leftFeeler", CubeListBuilder.create()
                .texOffs(120, 0).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F)
                .texOffs(0, 8).addBox(-0.51F, -1.35F, -3.1F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1F, -1F, -4.5F, -0.5236F, -0.48869F, 0F));
        PartDefinition leftLeg0 = body.addOrReplaceChild("leftLeg0", CubeListBuilder.create()
                .texOffs(4, 8).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(1.8F, 0.45F, -2F, 0F, 0.64577F, 0.5236F));
        PartDefinition leftLeg1 = body.addOrReplaceChild("leftLeg1", CubeListBuilder.create()
                .texOffs(14, 8).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(1.8F, 0.45F, 0F, 0F, 0F, 0.5236F));
        PartDefinition leftLeg2 = body.addOrReplaceChild("leftLeg2", CubeListBuilder.create()
                .texOffs(24, 8).addBox(0F, -0.5F, -0.5F, 5F, 1F, 1F),
                PartPose.offsetAndRotation(1.8F, 0.45F, 2F, 0F, -0.69813F, 0.40143F));
        PartDefinition star = body.addOrReplaceChild("star", CubeListBuilder.create()
                .texOffs(36, 8).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, -2.75F, 0.65F));
        PartDefinition ball = root.addOrReplaceChild("ball", CubeListBuilder.create()
                .texOffs(40, 8).addBox(-3F, -3F, -3F, 6F, 6F, 6F)
                .texOffs(64, 8).addBox(-4F, -2F, -2F, 1F, 4F, 4F)
                .texOffs(74, 8).addBox(-2F, -4F, -2F, 4F, 1F, 4F)
                .texOffs(90, 8).addBox(-2F, -2F, -4F, 4F, 4F, 1F)
                .texOffs(100, 8).addBox(3F, -2F, -2F, 1F, 4F, 4F)
                .texOffs(110, 8).addBox(-2F, 3F, -2F, 4F, 1F, 4F)
                .texOffs(0, 20).addBox(-2F, -2F, 3F, 4F, 4F, 1F),
                PartPose.offset(0F, 20F, 9F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
