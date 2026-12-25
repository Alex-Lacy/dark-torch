package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class MillSheepModel extends EntityModel<LivingEntityRenderState> {
    public MillSheepModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6F, -6F, -8F, 12F, 12F, 16F)
                .texOffs(56, 0).addBox(-5F, -5F, 7F, 10F, 10F, 3F)
                .texOffs(82, 0).addBox(-5F, -5F, -9F, 10F, 10F, 3F),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-3.5F, -4.7F, -5F, 7F, 8F, 6F),
                PartPose.offset(0F, 0F, -6F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(26, 28).addBox(-3F, -3F, -5F, 6F, 6F, 6F)
                .texOffs(50, 28).addBox(-2F, 1.12F, -6F, 4F, 2F, 2F),
                PartPose.offset(0F, -2F, -5F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(62, 28).addBox(-2F, 1.15F, -2.8F, 4F, 1F, 3F),
                PartPose.offset(0F, 2F, -3F));
        PartDefinition earRight = head.addOrReplaceChild("earRight", CubeListBuilder.create()
                .texOffs(76, 28).addBox(-3F, 0F, -1F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(-2.6F, -1F, -2F, 0F, 0F, -0.40143F));
        PartDefinition earLeft = head.addOrReplaceChild("earLeft", CubeListBuilder.create()
                .texOffs(86, 28).addBox(0F, 0F, -1F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(2.6F, -1F, -2F, 0F, 0F, 0.40143F));
        PartDefinition basin = head.addOrReplaceChild("basin", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-5F, -1F, -4F, 10F, 1F, 8F)
                .texOffs(36, 42).addBox(-4F, -3.94F, -3F, 8F, 3F, 6F)
                .texOffs(64, 42).addBox(-3F, -4.88F, -2F, 6F, 1F, 4F),
                PartPose.offsetAndRotation(0F, -3F, -2F, 0F, 0F, -0.10472F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(84, 42).addBox(-1.5F, 0F, -1F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(0F, -2F, 9F, 0.43633F, 0F, 0F));
        PartDefinition foreRight = body.addOrReplaceChild("foreRight", CubeListBuilder.create()
                .texOffs(96, 42).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F)
                .texOffs(108, 42).addBox(-1.5F, 7F, -1.8F, 3F, 2F, 3F)
                .texOffs(0, 52).addBox(-2F, 0F, -2F, 4F, 4F, 4F),
                PartPose.offset(-3.6F, 3F, -5.3F));
        PartDefinition hindRight = body.addOrReplaceChild("hindRight", CubeListBuilder.create()
                .texOffs(16, 52).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F)
                .texOffs(28, 52).addBox(-1.5F, 7F, -1.8F, 3F, 2F, 3F)
                .texOffs(40, 52).addBox(-2F, 0F, -2F, 4F, 4F, 4F),
                PartPose.offset(-3.6F, 3F, 5.3F));
        PartDefinition foreLeft = body.addOrReplaceChild("foreLeft", CubeListBuilder.create()
                .texOffs(56, 52).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F)
                .texOffs(68, 52).addBox(-1.5F, 7F, -1.8F, 3F, 2F, 3F)
                .texOffs(80, 52).addBox(-2F, 0F, -2F, 4F, 4F, 4F),
                PartPose.offset(3.6F, 3F, -5.3F));
        PartDefinition hindLeft = body.addOrReplaceChild("hindLeft", CubeListBuilder.create()
                .texOffs(96, 52).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F)
                .texOffs(108, 52).addBox(-1.5F, 7F, -1.8F, 3F, 2F, 3F)
                .texOffs(0, 62).addBox(-2F, 0F, -2F, 4F, 4F, 4F),
                PartPose.offset(3.6F, 3F, 5.3F));
        PartDefinition lath = body.addOrReplaceChild("lath", CubeListBuilder.create()
                .texOffs(16, 62).addBox(-1F, -20F, -0.5F, 2F, 21F, 1F)
                .texOffs(22, 62).addBox(-0.5F, -22.93F, -0.44F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-4F, -4F, -1F, 0.05236F, 0F, -0.10472F));
        PartDefinition standard = body.addOrReplaceChild("standard", CubeListBuilder.create()
                .texOffs(26, 62).addBox(-0.5F, -17F, -0.5F, 1F, 18F, 1F),
                PartPose.offsetAndRotation(4F, -4F, 3F, -0.08727F, 0F, 0.10472F));
        PartDefinition cloth = standard.addOrReplaceChild("cloth", CubeListBuilder.create()
                .texOffs(30, 62).addBox(0F, 0F, -0.5F, 9F, 6F, 1F)
                .texOffs(50, 62).addBox(8.94F, 0F, -0.44F, 3F, 2F, 1F)
                .texOffs(58, 62).addBox(8.94F, 4F, -0.43F, 2F, 2F, 1F)
                .texOffs(64, 62).addBox(1F, 5.94F, -0.44F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0.4F, -16F, 0F, 0F, -0.45379F, 0F));
        PartDefinition reed = body.addOrReplaceChild("reed", CubeListBuilder.create()
                .texOffs(72, 62).addBox(-0.5F, -10F, -0.5F, 1F, 11F, 1F),
                PartPose.offsetAndRotation(-4F, -4F, 5F, -0.45379F, 0F, -0.41888F));
        return LayerDefinition.create(mesh, 128, 256);
    }
}
